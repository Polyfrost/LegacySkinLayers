package org.polyfrost.skinlayers

import org.polyfrost.skinlayers.compat.ArgentumCompat
import org.polyfrost.skinlayers.render.CompiledMesh
import org.polyfrost.skinlayers.config.SkinLayersConfig
import org.polyfrost.skinlayers.render.MeshOffset
import org.polyfrost.skinlayers.skin.SkinMeshCache
import org.polyfrost.skinlayers.skin.SkinMeshes
import net.minecraft.client.Minecraft
import net.minecraft.client.entity.living.player.ClientPlayerEntity
import net.minecraft.client.render.model.entity.PlayerModel
import net.minecraft.client.render.model.ModelPart
import net.minecraft.world.item.Items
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
    fun bind(model: PlayerModel, player: ClientPlayerEntity, slim: Boolean) {
        val meshes = meshesFor(player, slim)

        attach(model.hat, meshes?.head?.takeIf { SkinLayersConfig.enableHat.get() && !wearsMobHead(player) }, MeshOffset.HEAD)
        attach(model.jacket, meshes?.body?.takeIf { SkinLayersConfig.enableJacket.get() }, MeshOffset.BODY)
        attach(model.leftSleeve, meshes?.leftArm?.takeIf { SkinLayersConfig.enableLeftSleeve.get() }, armOffset(mirrored = false, slim = slim))
        attach(model.rightSleeve, meshes?.rightArm?.takeIf { SkinLayersConfig.enableRightSleeve.get() }, armOffset(mirrored = true, slim = slim))
        attach(model.leftPants, meshes?.leftLeg?.takeIf { SkinLayersConfig.enableLeftPants.get() }, MeshOffset.LEG)
        attach(model.rightPants, meshes?.rightLeg?.takeIf { SkinLayersConfig.enableRightPants.get() }, MeshOffset.LEG)
    }

    private fun meshesFor(player: ClientPlayerEntity, slim: Boolean): SkinMeshes? {
        val client = Minecraft.getInstance()
        if (client.level == null) return null

        if (!firstPerson) {
            val camera = client.cameraEntity ?: return null
            val lod = SkinLayersConfig.renderDistanceLOD.get().toDouble()
            if (player.squaredDistanceTo(camera) > lod * lod) return null
        }

        return SkinMeshCache.forPlayer(player.skinTextureLocation, slim)
    }

    private fun armOffset(mirrored: Boolean, slim: Boolean) =
        MeshOffset.arm(mirrored = mirrored, slim = slim, firstPerson = firstPerson)

    private fun attach(part: ModelPart?, mesh: CompiledMesh?, offset: MeshOffset) {
        if (part == null) return
        part.`legacy_skin_layers$attach`(mesh, if (mesh != null) offset else null)
        if (ArgentumCompat.available && sourced.add(part)) {
            ArgentumCompat.setSource(part, Function { part.`legacy_skin_layers$geometry`() })
        }
    }

    private fun wearsMobHead(player: ClientPlayerEntity): Boolean {
        val helmet = player.getArmor(HELMET_SLOT) ?: return false
        return helmet.item === Items.SKULL && helmet.metadata != PLAYER_SKULL_META
    }
}
