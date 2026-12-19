package org.polyfrost.skinlayers.render

/**
 * Injected into `ModelPart`, whose mixin implements both methods.
 */
interface MeshHost {
    fun `legacy_skin_layers$attach`(mesh: CompiledMesh?, offset: MeshOffset?): Unit = throw UnsupportedOperationException()

    fun `legacy_skin_layers$geometry`(): Any? = throw UnsupportedOperationException()
}
