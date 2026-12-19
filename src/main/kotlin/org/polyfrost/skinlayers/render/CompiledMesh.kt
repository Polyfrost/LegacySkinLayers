package org.polyfrost.skinlayers.render

import com.mojang.blaze3d.platform.GlStateManager
import org.polyfrost.skinlayers.compat.ArgentumCompat
import org.polyfrost.skinlayers.mesh.QuadBuffer
import net.minecraft.client.render.vertex.Tesselator
import net.minecraft.client.render.vertex.DefaultVertexFormat
import net.minecraft.client.render.platform.MemoryTracker
import org.lwjgl.BufferUtils
import org.lwjgl.opengl.GL11
import java.nio.FloatBuffer

class CompiledMesh(private val quads: FloatArray) {
    private class Placed(val placement: MeshOffset.Placement, val geometry: Any)

    private var displayList = 0
    private var compiledScale = Float.NaN
    private val placed = HashMap<MeshOffset, Placed>()
    private var disposed = false

    fun geometry(offset: MeshOffset): Any? {
        if (!ArgentumCompat.available || disposed) return null
        val placement = offset.placement()
        placed[offset]?.let { if (it.placement === placement) return it.geometry else ArgentumCompat.release(it.geometry) }
        val geometry = ArgentumCompat.geometry(place(placement), quads.size / QuadBuffer.STRIDE * 4) ?: return null
        placed[offset] = Placed(placement, geometry)
        return geometry
    }

    fun bake(offset: MeshOffset): Any? {
        if (!ArgentumCompat.available) return null
        return ArgentumCompat.geometry(place(offset.placement()), quads.size / QuadBuffer.STRIDE * 4)
    }

    private fun place(placement: MeshOffset.Placement): FloatBuffer {
        val buffer = BufferUtils.createFloatBuffer(quads.size / QuadBuffer.STRIDE * 4 * 12)
        for (quad in quads.indices step QuadBuffer.STRIDE) {
            for (corner in 0 until 4) {
                val v = quad + 3 + corner * 5
                buffer.put(placement.x(quads[v])).put(placement.y(quads[v + 1])).put(placement.z(quads[v + 2]))
                    .put(quads[v + 3]).put(quads[v + 4])
                    .put(quads[quad]).put(quads[quad + 1]).put(quads[quad + 2])
                    .put(1f).put(1f).put(1f).put(1f)
            }
        }
        buffer.flip()
        return buffer
    }

    fun render(scale: Float) {
        if (displayList == 0 || compiledScale != scale) compile(scale)
        GlStateManager.callList(displayList)
    }

    fun dispose() {
        disposed = true
        placed.values.forEach { ArgentumCompat.release(it.geometry) }
        placed.clear()
        if (displayList != 0) {
            MemoryTracker.releaseLists(displayList, 1)
            displayList = 0
            compiledScale = Float.NaN
        }
    }

    private fun compile(scale: Float) {
        if (displayList == 0) displayList = MemoryTracker.getLists(1)
        GL11.glNewList(displayList, GL11.GL_COMPILE)
        emit(scale)
        GL11.glEndList()
        compiledScale = scale
    }

    private fun emit(scale: Float) {
        val tessellator = Tesselator.getInstance()
        val builder = tessellator.buffer
        builder.begin(GL11.GL_QUADS, DefaultVertexFormat.POSITION_TEX_NORMAL)

        for (quad in quads.indices step QuadBuffer.STRIDE) {
            val nx = quads[quad]
            val ny = quads[quad + 1]
            val nz = quads[quad + 2]
            for (corner in 0 until 4) {
                val v = quad + 3 + corner * 5
                builder
                    .vertex(
                        (quads[v] * scale).toDouble(),
                        (quads[v + 1] * scale).toDouble(),
                        (quads[v + 2] * scale).toDouble(),
                    )
                    .texture(quads[v + 3].toDouble(), quads[v + 4].toDouble())
                    .normal(nx, ny, nz)
                    .nextVertex()
            }
        }

        tessellator.end()
    }
}
