package org.polyfrost.skinlayers.render

import com.mojang.blaze3d.platform.GlStateManager
import org.lwjgl.opengl.GL11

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
