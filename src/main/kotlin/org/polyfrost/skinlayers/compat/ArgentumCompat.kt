package org.polyfrost.skinlayers.compat

import net.minecraft.client.render.model.ModelPart
import net.minecraft.resources.ResourceLocation
import java.lang.invoke.MethodHandle
import java.lang.invoke.MethodHandles
import java.lang.invoke.MethodType
import java.nio.FloatBuffer
import java.util.function.Function

object ArgentumCompat {
    private val lookup = MethodHandles.publicLookup()

    private val geometryClass: Class<*>? = try {
        Class.forName("dev.rdh.argentum.api.render.instancing.ModelPartGeometry")
    } catch (_: ClassNotFoundException) {
        null
    }

    private val create: MethodHandle? = find {
        val type = MethodType.methodType(Void.TYPE, FloatBuffer::class.java, Int::class.javaPrimitiveType, Boolean::class.javaPrimitiveType)
        MethodHandles.insertArguments(lookup.findConstructor(it, type), 2, false)
            .asType(MethodType.methodType(Any::class.java, FloatBuffer::class.java, Int::class.javaPrimitiveType))
    }

    private val setSourceHandle: MethodHandle? = find {
        lookup.findStatic(it, "setSource", MethodType.methodType(Void.TYPE, ModelPart::class.java, Function::class.java))
    }

    private val releaseHandle: MethodHandle? = find {
        lookup.findStatic(it, "release", MethodType.methodType(Void.TYPE, it))
            .asType(MethodType.methodType(Void.TYPE, Any::class.java))
    }

    val pending: Any? = find { lookup.findStaticGetter(it, "PENDING", it) }?.invoke()

    val available: Boolean = create != null && setSourceHandle != null && releaseHandle != null && pending != null

    private inline fun find(block: (Class<*>) -> MethodHandle): MethodHandle? {
        val geometry = geometryClass ?: return null
        return try {
            block(geometry)
        } catch (_: ReflectiveOperationException) {
            null
        }
    }

    fun geometry(vertices: FloatBuffer, vertexCount: Int): Any? {
        val create = create.takeIf { available } ?: return null
        return create.invokeExact(vertices, vertexCount)
    }

    fun setSource(part: ModelPart, source: Function<ResourceLocation, Any?>?) {
        val setSource = setSourceHandle.takeIf { available } ?: return
        setSource.invokeExact(part, source)
    }

    fun release(geometry: Any) {
        val release = releaseHandle.takeIf { available } ?: return
        release.invokeExact(geometry)
    }
}
