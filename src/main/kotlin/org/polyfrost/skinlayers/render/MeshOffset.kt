package org.polyfrost.skinlayers.render

import com.mojang.blaze3d.platform.GlStateManager
import org.polyfrost.skinlayers.config.SkinLayersConfig

class MeshOffset(
    private val shape: MeshShape,
    private val mirrored: Boolean = false,
    private val firstPerson: Boolean = false,
    private val skull: Boolean = false,
) {

    data class Placement(
        val scaleX: Float,
        val scaleY: Float,
        val scaleZ: Float,
        val beforeX: Float,
        val beforeY: Float,
        val afterY: Float,
    ) {
        fun x(x: Float) = scaleX * (beforeX + x)
        fun y(y: Float) = afterY + scaleY * (beforeY + y)
        fun z(z: Float) = scaleZ * z
    }

    private var placement: Placement? = null

    fun placement(): Placement {
        val cached = placement
        if (shape == MeshShape.HEAD) {
            val voxelSize = headVoxelSize()
            if (cached != null && cached.scaleX == voxelSize) return cached
            return Placement(
                voxelSize,
                voxelSize,
                voxelSize,
                0f,
                (HEAD_PIVOT - HEAD_DROP) * PIXELS_PER_BLOCK,
                -HEAD_PIVOT * PIXELS_PER_BLOCK,
            ).also { placement = it }
        }
        val scale = limbScale()
        val widthScale = limbWidthScale(scale)
        if (cached != null && cached.scaleX == widthScale && cached.scaleZ == scale) return cached
        val inset = if (mirrored) -shape.inset else shape.inset
        return Placement(widthScale, HEIGHT_SCALE, scale, inset, shape.yOffset, 0f).also { placement = it }
    }

    private fun headVoxelSize() =
        if (skull) SkinLayersConfig.skullVoxelSize.get() else SkinLayersConfig.headVoxelSize.get()

    private fun limbScale() =
        if (firstPerson) SkinLayersConfig.firstPersonPixelScaling.get() else SkinLayersConfig.baseVoxelSize.get()

    private fun limbWidthScale(scale: Float) =
        if (shape == MeshShape.BODY) SkinLayersConfig.bodyVoxelWidthSize.get() else scale

    fun apply() {
        if (shape == MeshShape.HEAD) applyHead() else applyLimb()
    }

    private fun applyHead() {
        val voxelSize = headVoxelSize()
        GlStateManager.translatef(0f, -HEAD_PIVOT, 0f)
        GlStateManager.scalef(voxelSize, voxelSize, voxelSize)
        GlStateManager.translatef(0f, HEAD_PIVOT - HEAD_DROP, 0f)
    }

    private fun applyLimb() {
        val scale = limbScale()
        GlStateManager.scalef(limbWidthScale(scale), HEIGHT_SCALE, scale)

        val inset = if (mirrored) -shape.inset else shape.inset
        GlStateManager.translatef(inset / PIXELS_PER_BLOCK, shape.yOffset / PIXELS_PER_BLOCK, 0f)
    }

    companion object {
        private const val HEIGHT_SCALE = 1.035f
        private const val HEAD_PIVOT = 0.25f
        private const val HEAD_DROP = 0.04f
        private const val PIXELS_PER_BLOCK = 16f

        private const val MIRRORED = 1
        private const val SLIM = 2
        private const val FIRST_PERSON = 4

        val HEAD = MeshOffset(MeshShape.HEAD)
        val SKULL = MeshOffset(MeshShape.HEAD, skull = true)
        val BODY = MeshOffset(MeshShape.BODY)
        val LEG = MeshOffset(MeshShape.LEG)

        private val ARMS = Array(8) { key ->
            MeshOffset(
                shape = if (key and SLIM != 0) MeshShape.SLIM_ARM else MeshShape.ARM,
                mirrored = key and MIRRORED != 0,
                firstPerson = key and FIRST_PERSON != 0,
            )
        }

        fun arm(mirrored: Boolean, slim: Boolean, firstPerson: Boolean): MeshOffset {
            var key = 0
            if (mirrored) key = key or MIRRORED
            if (slim) key = key or SLIM
            if (firstPerson) key = key or FIRST_PERSON
            return ARMS[key]
        }
    }
}
