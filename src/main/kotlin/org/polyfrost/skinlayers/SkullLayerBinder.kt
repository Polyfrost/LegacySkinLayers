package org.polyfrost.skinlayers

import com.mojang.authlib.GameProfile
import com.mojang.authlib.minecraft.MinecraftProfileTexture
import org.polyfrost.skinlayers.compat.ArgentumCompat
import org.polyfrost.skinlayers.config.SkinLayersConfig
import org.polyfrost.skinlayers.render.CompiledMesh
import org.polyfrost.skinlayers.render.MeshHost
import org.polyfrost.skinlayers.render.MeshOffset
import org.polyfrost.skinlayers.skin.SkinMeshCache
import net.minecraft.block.entity.SkullBlockEntity
import net.minecraft.client.MinecraftClient
import net.minecraft.client.render.model.ModelPart
import net.minecraft.client.util.DefaultSkinHelper
import net.minecraft.entity.player.PlayerEntity
import net.minecraft.util.Identifier
import java.util.concurrent.ConcurrentHashMap
import java.util.function.Function

object SkullLayerBinder {
    private const val PLAYER_SKULL = 3
    private val zombieTexture = Identifier("textures/entity/zombie/zombie.png")

    @JvmStatic
    var itemRender: Boolean = false

    private class Baked(val geometry: Any, @Volatile var used: Long)

    private val ready = ConcurrentHashMap<Identifier, Baked>()
    private val flat: MutableSet<Identifier> = ConcurrentHashMap.newKeySet()
    private val queued: MutableSet<Identifier> = ConcurrentHashMap.newKeySet()

    private val skins = HashMap<String, Identifier>()

    private var world: Any? = null
    private var enabled = LayersToggle.isEnabled()
    private var enableSkulls = SkinLayersConfig.enableSkulls.get()
    private var skullVoxelSize = SkinLayersConfig.skullVoxelSize.get()

    private val source = Function<Identifier, Any?> { skin ->
        when {
            !LayersToggle.isEnabled() || !SkinLayersConfig.enableSkulls.get() -> null
            itemRender && !SkinLayersConfig.enableSkullsItems.get() && MinecraftClient.getInstance().isOnThread -> null
            skin == zombieTexture || skin in flat -> null
            else -> ready[skin]?.also { it.used = SkinMeshCache.ticks }?.geometry ?: ArgentumCompat.pending.also { request(skin) }
        }
    }

    @JvmStatic
    fun install(overlay: ModelPart?) {
        if (overlay != null) ArgentumCompat.setSource(overlay, source)
    }

    @JvmStatic
    fun bind(overlay: ModelPart?, profile: GameProfile?) {
        val host = overlay as? MeshHost ?: return
        host.attach(null, null)

        if (!SkinLayersConfig.enableSkulls.get()) return
        if (itemRender && !SkinLayersConfig.enableSkullsItems.get()) return
        if (profile == null) return

        val head = build(skinOf(profile)) ?: return
        host.attach(head, MeshOffset.SKULL)
    }

    @JvmStatic
    fun clear(overlay: ModelPart?) {
        (overlay as? MeshHost)?.attach(null, null)
    }

    @JvmStatic
    fun tick() {
        val world = MinecraftClient.getInstance().world
        if (world !== this.world) {
            this.world = world
            skins.clear()
            releaseReady()
        }
        if (!ArgentumCompat.available) return
        trimReady()
        val enabled = LayersToggle.isEnabled()
        val enableSkulls = SkinLayersConfig.enableSkulls.get()
        val skullVoxelSize = SkinLayersConfig.skullVoxelSize.get()
        if (enabled == this.enabled && enableSkulls == this.enableSkulls && skullVoxelSize == this.skullVoxelSize) return
        this.enabled = enabled
        this.enableSkulls = enableSkulls
        this.skullVoxelSize = skullVoxelSize
        rebuildPlacedSkulls()
    }

    private fun request(skin: Identifier) {
        if (!queued.add(skin)) return
        MinecraftClient.getInstance().submit(Runnable {
            queued.remove(skin)
            build(skin)
        })
    }

    private fun build(skin: Identifier): CompiledMesh? {
        if (MinecraftClient.getInstance().textureManager.getTexture(skin) == null) return null
        val meshes = SkinMeshCache.forSkull(skin)
        if (meshes == null) {
            if (SkinMeshCache.isUnusable(skin)) flat.add(skin)
            return null
        }
        val head = meshes.head
        if (head == null) {
            flat.add(skin)
            return null
        }
        if (!ready.containsKey(skin)) head.bake(MeshOffset.SKULL)?.let { ready[skin] = Baked(it, SkinMeshCache.ticks) }
        return head
    }

    private fun releaseReady() {
        val iterator = ready.values.iterator()
        while (iterator.hasNext()) {
            ArgentumCompat.release(iterator.next().geometry)
            iterator.remove()
        }
    }

    private fun trimReady() {
        if (ready.size <= SkinMeshCache.CAPACITY) return
        val now = SkinMeshCache.ticks
        val stale = ready.entries
            .filter { now - it.value.used >= SkinMeshCache.KEEP_TICKS }
            .sortedBy { it.value.used }
            .take(ready.size - SkinMeshCache.CAPACITY)
        for ((skin, baked) in stale) {
            if (ready.remove(skin, baked)) ArgentumCompat.release(baked.geometry)
        }
    }

    private fun rebuildPlacedSkulls() {
        releaseReady()
        val world = MinecraftClient.getInstance().world ?: return
        for (blockEntity in world.blockEntities) {
            if (blockEntity is SkullBlockEntity && blockEntity.skullType == PLAYER_SKULL) world.onBlockUpdate(blockEntity.pos)
        }
    }

    private fun skinOf(profile: GameProfile): Identifier {
        val client = MinecraftClient.getInstance()
        val provider = client.skinProvider
        val skin = provider.m_22524589(profile)?.get(MinecraftProfileTexture.Type.SKIN)

        return if (skin != null) {
            skins[skin.url]?.takeIf { client.textureManager.getTexture(it) != null }
                ?: provider.m_65195975(skin, MinecraftProfileTexture.Type.SKIN).also { skins[skin.url] = it }
        } else {
            DefaultSkinHelper.getTexture(PlayerEntity.getUuidFromProfile(profile))
        }
    }
}
