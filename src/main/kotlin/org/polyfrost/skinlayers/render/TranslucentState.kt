package org.polyfrost.skinlayers.render

import com.mojang.blaze3d.platform.GlStateManager
import org.lwjgl.opengl.GL11

/**
 * Blend state for semi-transparent skin overlay pixels, matching vanilla's translucent entity path.
 * Entity rendering keeps blending off and an alpha cutoff of 0.1, which draws such pixels fully opaque.
 *
 * Reads the previous state from GlStateManager's cache instead of querying GL, so it costs no driver round trip.
 */
object TranslucentState {
    private const val MIN_ALPHA = 1f / 255f

    private var blend = false
    private var srcRgb = 0
    private var dstRgb = 0
    private var srcAlpha = 0
    private var dstAlpha = 0
    private var depthMask = true
    private var alphaFunc = 0
    private var alphaRef = 0f

    @JvmStatic
    fun begin() {
        val blendState = GlStateManager.BLEND
        blend = blendState.capState.cachedState
        srcRgb = blendState.srcFactorRGB
        dstRgb = blendState.dstFactorRGB
        srcAlpha = blendState.srcFactorAlpha
        dstAlpha = blendState.dstFactorAlpha
        depthMask = GlStateManager.DEPTH.mask
        alphaFunc = GlStateManager.ALPHA_TEST.func
        alphaRef = GlStateManager.ALPHA_TEST.ref

        GlStateManager.enableBlend()
        GlStateManager.blendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO)
        GlStateManager.depthMask(false)
        GlStateManager.alphaFunc(GL11.GL_GREATER, MIN_ALPHA)
    }

    @JvmStatic
    fun end() {
        GlStateManager.alphaFunc(alphaFunc, alphaRef)
        GlStateManager.depthMask(depthMask)
        GlStateManager.blendFuncSeparate(srcRgb, dstRgb, srcAlpha, dstAlpha)
        if (!blend) GlStateManager.disableBlend()
    }
}
