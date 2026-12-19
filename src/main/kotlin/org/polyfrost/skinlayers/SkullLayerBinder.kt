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

    private val ready = ConcurrentHashMap<ResourceLocation, Any>()
    private val flat: MutableSet<ResourceLocation> = ConcurrentHashMap.newKeySet()
    private val queued: MutableSet<ResourceLocation> = ConcurrentHashMap.newKeySet()

    private var enabled = LayersToggle.isEnabled()
    private var enableSkulls = SkinLayersConfig.enableSkulls.get()
    private var skullVoxelSize = SkinLayersConfig.skullVoxelSize.get()

    private val source = Function<ResourceLocation, Any?> { skin ->
        when {
            !LayersToggle.isEnabled() || !SkinLayersConfig.enableSkulls.get() -> null
            itemRender && !SkinLayersConfig.enableSkullsItems.get() && Minecraft.getInstance().isSameThread -> null
            skin == zombieTexture || skin in flat -> null
            else -> ready[skin] ?: ArgentumCompat.pending.also { request(skin) }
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

        val head = build(skinOf(profile)) ?: return
        overlay.`legacy_skin_layers$attach`(head, MeshOffset.SKULL)
    }

    @JvmStatic
    fun clear(overlay: ModelPart?) {
        overlay?.`legacy_skin_layers$attach`(null, null)
    }

    fun evicted(skin: ResourceLocation) {
        ready.remove(skin)
    }

    @JvmStatic
    fun tick() {
        if (!ArgentumCompat.available) return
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
        if (!queued.add(skin)) return
        Minecraft.getInstance().executeTask(
            Runnable {
                queued.remove(skin)
                build(skin)
            }
        )
    }

    private fun build(skin: ResourceLocation): CompiledMesh? {
        if (Minecraft.getInstance().textureManager.getTexture(skin) == null) return null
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
        head.geometry(MeshOffset.SKULL)?.let { ready[skin] = it }
        return head
    }

    private fun rebuildPlacedSkulls() {
        ready.clear()
        val world = Minecraft.getInstance().level ?: return
        for (blockEntity in world.blockEntities) {
            if (blockEntity is SkullBlockEntity && blockEntity.type == PLAYER_SKULL) world.notifyBlockChanged(blockEntity.pos)
        }
    }

    private fun skinOf(profile: GameProfile): ResourceLocation {
        val provider = Minecraft.getInstance().skinManager
        val skin = provider.getTextures(profile)?.get(MinecraftProfileTexture.Type.SKIN)

        return if (skin != null) {
            provider.register(skin, MinecraftProfileTexture.Type.SKIN)
        } else {
            DefaultSkinUtils.getDefaultSkin(Player.getUuid(profile))
        }
    }
}
