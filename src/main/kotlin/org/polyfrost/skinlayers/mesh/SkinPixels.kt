package org.polyfrost.skinlayers.mesh

import java.util.BitSet

class SkinPixels(val width: Int, val height: Int, argb: IntArray) {
    private val present = BitSet(argb.size)
    private val solid = BitSet(argb.size)

    init {
        for (i in argb.indices) {
            val alpha = argb[i] ushr 24
            present[i] = alpha != 0
            solid[i] = alpha == 0xFF
        }
    }

    fun isPresent(texel: Uv): Boolean = texel in present

    fun isSolid(texel: Uv): Boolean = texel in solid

    private operator fun BitSet.contains(texel: Uv): Boolean =
        texel.u in 0 until width && texel.v in 0 until height && get(texel.v * width + texel.u)
}
