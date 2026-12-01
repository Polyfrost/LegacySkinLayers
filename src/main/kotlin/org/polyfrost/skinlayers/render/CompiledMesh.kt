package org.polyfrost.skinlayers.render

import org.polyfrost.skinlayers.mesh.LayerQuads
import org.polyfrost.skinlayers.mesh.QuadBuffer
import net.minecraft.client.render.Tessellator
import net.minecraft.client.render.VertexFormats
import net.minecraft.client.util.GlAllocationUtils
import org.lwjgl.opengl.GL11

import com.mojang.blaze3d.platform.GlStateManager

class CompiledMesh(private val quads: LayerQuads) {
    private var displayLists = 0
    private var compiledScale = Float.NaN

    fun render(scale: Float) {
        if (displayLists == 0 || compiledScale != scale) compile(scale)
        if (quads.solid.isNotEmpty()) GlStateManager.callList(displayLists)
        if (quads.translucent.isNotEmpty()) {
            TranslucentState.begin()
            GlStateManager.callList(displayLists + 1)
            TranslucentState.end()
        }
    }

    fun dispose() {
        if (displayLists != 0) {
            GlAllocationUtils.deleteLists(displayLists, 2)
            displayLists = 0
            compiledScale = Float.NaN
        }
    }

    private fun compile(scale: Float) {
        if (displayLists == 0) displayLists = GlAllocationUtils.genLists(2)
        compileList(displayLists, quads.solid, scale)
        compileList(displayLists + 1, quads.translucent, scale)
        compiledScale = scale
    }

    private fun compileList(list: Int, data: FloatArray, scale: Float) {
        GL11.glNewList(list, GL11.GL_COMPILE)
        if (data.isNotEmpty()) emit(data, scale)
        GL11.glEndList()
    }

    private fun emit(data: FloatArray, scale: Float) {
        val tessellator = Tessellator.getInstance()
        val builder = tessellator.buffer
        builder.begin(GL11.GL_QUADS, VertexFormats.POSITION_TEXTURE_NORMAL)

        for (quad in data.indices step QuadBuffer.STRIDE) {
            val nx = data[quad]
            val ny = data[quad + 1]
            val nz = data[quad + 2]
            for (corner in 0 until 4) {
                val v = quad + 3 + corner * 5
                builder
                    .vertex(
                        (data[v] * scale).toDouble(),
                        (data[v + 1] * scale).toDouble(),
                        (data[v + 2] * scale).toDouble(),
                    )
                    .texture(data[v + 3].toDouble(), data[v + 4].toDouble())
                    .normal(nx, ny, nz)
                    .next()
            }
        }

        tessellator.draw()
    }
}
