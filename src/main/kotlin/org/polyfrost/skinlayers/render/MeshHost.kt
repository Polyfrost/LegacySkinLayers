package org.polyfrost.skinlayers.render

/**
 * Injected into `ModelPart`, whose mixin implements both methods.
 */
// detekt's pattern rejects the legacy_skin_layers$ prefix that mixin-lint requires for this mod ID
@Suppress("FunctionNaming")
interface MeshHost {
    fun `legacy_skin_layers$attach`(mesh: CompiledMesh?, offset: MeshOffset?): Unit = throw UnsupportedOperationException()

    fun `legacy_skin_layers$geometry`(): Any? = throw UnsupportedOperationException()
}
