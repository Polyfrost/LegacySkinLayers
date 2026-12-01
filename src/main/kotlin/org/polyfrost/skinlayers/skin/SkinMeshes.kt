package org.polyfrost.skinlayers.skin

import org.polyfrost.skinlayers.config.SkinLayersConfig
import org.polyfrost.skinlayers.mesh.BoxLayout
import org.polyfrost.skinlayers.mesh.LayerMesher
import org.polyfrost.skinlayers.mesh.SkinPixels
import org.polyfrost.skinlayers.render.CompiledMesh

class SkinMeshes(
    val head: CompiledMesh?,
    val body: CompiledMesh? = null,
    val leftArm: CompiledMesh? = null,
    val rightArm: CompiledMesh? = null,
    val leftLeg: CompiledMesh? = null,
    val rightLeg: CompiledMesh? = null,
) {
    fun dispose() {
        head?.dispose()
        body?.dispose()
        leftArm?.dispose()
        rightArm?.dispose()
        leftLeg?.dispose()
        rightLeg?.dispose()
    }

    companion object {
        private const val HEAD_PIVOT = 0.6f
        private const val ARM_PIVOT = -2f

        private val HEAD = BoxLayout(8, 8, 8, 32, 0)
        private val BODY = BoxLayout(8, 12, 4, 16, 32)
        private val LEFT_LEG = BoxLayout(4, 12, 4, 0, 48)
        private val RIGHT_LEG = BoxLayout(4, 12, 4, 0, 32)

        const val HAT = 1
        const val JACKET = 1 shl 1
        const val LEFT_SLEEVE = 1 shl 2
        const val RIGHT_SLEEVE = 1 shl 3
        const val LEFT_PANTS = 1 shl 4
        const val RIGHT_PANTS = 1 shl 5

        private fun leftArm(slim: Boolean) = BoxLayout(if (slim) 3 else 4, 12, 4, 48, 48)
        private fun rightArm(slim: Boolean) = BoxLayout(if (slim) 3 else 4, 12, 4, 40, 32)

        fun build(pixels: SkinPixels, slim: Boolean): SkinMeshes = SkinMeshes(
            head = mesh(pixels, HEAD, topPivot = false, pivotOffset = HEAD_PIVOT),
            body = mesh(pixels, BODY, topPivot = true),
            leftArm = mesh(pixels, leftArm(slim), topPivot = true, pivotOffset = ARM_PIVOT),
            rightArm = mesh(pixels, rightArm(slim), topPivot = true, pivotOffset = ARM_PIVOT),
            leftLeg = mesh(pixels, LEFT_LEG, topPivot = true),
            rightLeg = mesh(pixels, RIGHT_LEG, topPivot = true),
        )

        /** Bit set of the overlay parts whose texture has semi-transparent texels. */
        fun translucentParts(pixels: SkinPixels, slim: Boolean): Int {
            var parts = 0
            if (pixels.hasTranslucent(HEAD)) parts = parts or HAT
            if (pixels.hasTranslucent(BODY)) parts = parts or JACKET
            if (pixels.hasTranslucent(leftArm(slim))) parts = parts or LEFT_SLEEVE
            if (pixels.hasTranslucent(rightArm(slim))) parts = parts or RIGHT_SLEEVE
            if (pixels.hasTranslucent(LEFT_LEG)) parts = parts or LEFT_PANTS
            if (pixels.hasTranslucent(RIGHT_LEG)) parts = parts or RIGHT_PANTS
            return parts
        }

        fun buildSkull(pixels: SkinPixels): SkinMeshes =
            SkinMeshes(head = mesh(pixels, HEAD, topPivot = false, pivotOffset = HEAD_PIVOT))

        private fun mesh(
            pixels: SkinPixels,
            box: BoxLayout,
            topPivot: Boolean,
            pivotOffset: Float = 0f,
        ): CompiledMesh? {
            val quads = LayerMesher(pixels, box, SkinLayersConfig.fastRender.get()).build(topPivot, pivotOffset)
            return quads?.let(::CompiledMesh)
        }
    }
}
