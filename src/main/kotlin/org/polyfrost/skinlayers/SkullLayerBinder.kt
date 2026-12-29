package org.polyfrost.skinlayers

import com.mojang.authlib.GameProfile
import com.mojang.authlib.minecraft.MinecraftProfileTexture
import org.polyfrost.skinlayers.compat.ArgentumCompat
import org.polyfrost.skinlayers.config.SkinLayersConfig
import org.polyfrost.skinlayers.render.CompiledMesh
import org.polyfrost.skinlayers.render.MeshOffset
import org.polyfrost.skinlayers.skin.SkinMeshCache
import net.minecraft.block.entity.SkullBlockEntity
import net.minecraft.client.Minecraft
import net.minecraft.client.render.model.ModelPart
import net.minecraft.client.resource.skin.DefaultSkinUtils
import net.minecraft.world.entity.player.Player
import net.minecraft.resources.ResourceLocation
import java.util.concurrent.ConcurrentHashMap
import java.util.function.Function

object SkullLayerBinder {
    private const val PLAYER_SKULL = 3
    private val zombieTexture = ResourceLocation("textures/entity/zombie/zombie.png")

    @JvmStatic
    var itemRender: Boolean = false

    private class Baked(val geometry: Any, @Volatile var used: Long)

    private val ready = ConcurrentHashMap<ResourceLocation, Baked>()
    private val flat: MutableSet<ResourceLocation> = ConcurrentHashMap.newKeySet()
    private val queued: MutableSet<ResourceLocation> = ConcurrentHashMap.newKeySet()

    private val skins = HashMap<String, ResourceLocation>()

    private var level: Any? = null
    private var enabled = LayersToggle.isEnabled()
    private var enableSkulls = SkinLayersConfig.enableSkulls.get()
    private var skullVoxelSize = SkinLayersConfig.skullVoxelSize.get()

    private val source = Function<ResourceLocation, Any?> { skin ->
        when {
            !LayersToggle.isEnabled() || !SkinLayersConfig.enableSkulls.get() -> null

            itemRender && !SkinLayersConfig.enableSkullsItems.get() && Minecraft.getInstance().isSameThread -> null

            skin == zombieTexture || skin in flat -> null

            else -> {
                if (!ready.containsKey(skin)) request(skin)
                ready[skin]?.also { it.used = SkinMeshCache.ticks }?.geometry ?: ArgentumCompat.pending
            }
        }
    }

    @JvmStatic
    fun install(overlay: ModelPart?) {
        if (overlay != null) ArgentumCompat.setSource(overlay, source)
    }

    @JvmStatic
    fun bind(overlay: ModelPart?, profile: GameProfile?) {
        overlay ?: return
        overlay.`legacy_skin_layers$attach`(null, null)

        if (!SkinLayersConfig.enableSkulls.get()) return
        if (itemRender && !SkinLayersConfig.enableSkullsItems.get()) return
        if (profile == null) return

        val head = headOf(skinOf(profile)) ?: return
        overlay.`legacy_skin_layers$attach`(head, MeshOffset.SKULL)
    }

    @JvmStatic
    fun clear(overlay: ModelPart?) {
        overlay?.`legacy_skin_layers$attach`(null, null)
    }

    @JvmStatic
    fun tick() {
        val level = Minecraft.getInstance().level
        if (level !== this.level) {
            this.level = level
            skins.clear()
            queued.clear()
            releaseReady()
        }
        if (!ArgentumCompat.available) return
        buildQueued()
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

    private fun request(skin: ResourceLocation) {
        if (Minecraft.getInstance().isSameThread) build(skin) else queued.add(skin)
    }

    private fun buildQueued() {
        for (skin in queued) {
            queued.remove(skin)
            build(skin)
        }
    }

    private fun build(skin: ResourceLocation) {
        val head = headOf(skin) ?: return
        if (!ready.containsKey(skin)) head.bake(MeshOffset.SKULL)?.let { ready[skin] = Baked(it, SkinMeshCache.ticks) }
    }

    private fun headOf(skin: ResourceLocation): CompiledMesh? {
        if (Minecraft.getInstance().textureManager.getTexture(skin) == null) return null
        val meshes = SkinMeshCache.forSkull(skin)
        if (meshes == null) {
            if (SkinMeshCache.isUnusable(skin)) flat.add(skin)
            return null
        }
        if (meshes.head == null) flat.add(skin)
        return meshes.head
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
        val world = Minecraft.getInstance().level ?: return
        for (blockEntity in world.blockEntities) {
            if (blockEntity is SkullBlockEntity && blockEntity.type == PLAYER_SKULL) world.notifyBlockChanged(blockEntity.pos)
        }
    }

    private fun skinOf(profile: GameProfile): ResourceLocation {
        val client = Minecraft.getInstance()
        val provider = client.skinManager
        val skin = provider.getTextures(profile)?.get(MinecraftProfileTexture.Type.SKIN)

        return if (skin != null) {
            skins[skin.url]?.takeIf { client.textureManager.getTexture(it) != null }
                ?: provider.register(skin, MinecraftProfileTexture.Type.SKIN).also { skins[skin.url] = it }
        } else {
            DefaultSkinUtils.getDefaultSkin(Player.getUuid(profile))
        }
    }
}
