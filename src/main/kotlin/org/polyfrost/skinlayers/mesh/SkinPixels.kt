package org.polyfrost.skinlayers.mesh

class SkinPixels(val width: Int, val height: Int, private val argb: IntArray) {
    fun isPresent(texel: Uv): Boolean = alpha(texel.u, texel.v) != 0

    fun isSolid(texel: Uv): Boolean = alpha(texel.u, texel.v) == 0xFF

    /** Whether any texel of the box's texture area is partly transparent, neither fully clear nor fully opaque. */
    fun hasTranslucent(box: BoxLayout): Boolean {
        for (v in box.texV until box.texV + box.depth + box.height) {
            for (u in box.texU until box.texU + 2 * (box.depth + box.width)) {
                val alpha = alpha(u, v)
                if (alpha != 0 && alpha != 0xFF) return true
            }
        }
        return false
    }

    private fun alpha(u: Int, v: Int): Int {
        if (u < 0 || v < 0 || u >= width || v >= height) return 0
        return argb[v * width + u] ushr 24
    }
}
