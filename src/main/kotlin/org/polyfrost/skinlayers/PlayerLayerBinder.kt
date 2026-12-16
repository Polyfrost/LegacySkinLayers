package org.polyfrost.skinlayers

import org.polyfrost.skinlayers.compat.ArgentumCompat
import org.polyfrost.skinlayers.render.CompiledMesh
import org.polyfrost.skinlayers.render.MeshHost
import org.polyfrost.skinlayers.config.SkinLayersConfig
import org.polyfrost.skinlayers.render.MeshOffset
import org.polyfrost.skinlayers.skin.SkinMeshCache
import org.polyfrost.skinlayers.skin.SkinMeshes
import net.minecraft.client.MinecraftClient
import net.minecraft.client.network.AbstractClientPlayerEntity
import net.minecraft.client.render.entity.model.PlayerEntityModel
import net.minecraft.client.render.model.ModelPart
import net.minecraft.item.Items
import net.minecraft.util.Identifier
import java.util.Collections
import java.util.WeakHashMap
import java.util.function.Function

object PlayerLayerBinder {
    private const val PLAYER_SKULL_META = 3
    private const val HELMET_SLOT = 3

    private val sourced: MutableSet<ModelPart> = Collections.newSetFromMap(WeakHashMap())

    @JvmStatic
    var firstPerson: Boolean = false

    @JvmStatic
    fun bind(model: PlayerEntityModel, player: AbstractClientPlayerEntity, slim: Boolean) {
        val meshes = meshesFor(player, slim)

        attach(model.hat, meshes?.head?.takeIf { SkinLayersConfig.enableHat.get() && !wearsMobHead(player) }, MeshOffset.HEAD)
        attach(model.jacket, meshes?.body?.takeIf { SkinLayersConfig.enableJacket.get() }, MeshOffset.BODY)
        attach(model.leftSleeve, meshes?.leftArm?.takeIf { SkinLayersConfig.enableLeftSleeve.get() }, armOffset(mirrored = false, slim = slim))
        attach(model.rightSleeve, meshes?.rightArm?.takeIf { SkinLayersConfig.enableRightSleeve.get() }, armOffset(mirrored = true, slim = slim))
        attach(model.leftPants, meshes?.leftLeg?.takeIf { SkinLayersConfig.enableLeftPants.get() }, MeshOffset.LEG)
        attach(model.rightPants, meshes?.rightLeg?.takeIf { SkinLayersConfig.enableRightPants.get() }, MeshOffset.LEG)
    }

    private fun meshesFor(player: AbstractClientPlayerEntity, slim: Boolean): SkinMeshes? {
        val client = MinecraftClient.getInstance()
        if (client.world == null) return null

        if (!firstPerson) {
            val camera = client.cameraEntity ?: return null
            val lod = SkinLayersConfig.renderDistanceLOD.get().toDouble()
            if (player.squaredDistanceTo(camera) > lod * lod) return null
        }

        return SkinMeshCache.forPlayer(player.skinTexture, slim)
    }

    private fun armOffset(mirrored: Boolean, slim: Boolean) =
        MeshOffset.arm(mirrored = mirrored, slim = slim, firstPerson = firstPerson)

    private fun attach(part: ModelPart?, mesh: CompiledMesh?, offset: MeshOffset) {
        if (part == null) return
        val host = part as MeshHost
        host.attach(mesh, if (mesh != null) offset else null)
        if (ArgentumCompat.available && sourced.add(part)) {
            ArgentumCompat.setSource(part, Function { host.geometry() })
        }
    }

    private val AbstractClientPlayerEntity.skinTexture: Identifier
        get() = capeId

    private fun wearsMobHead(player: AbstractClientPlayerEntity): Boolean {
        val helmet = player.getArmorSlot(HELMET_SLOT) ?: return false
        return helmet.item === Items.SKULL && helmet.data != PLAYER_SKULL_META
    }
}
