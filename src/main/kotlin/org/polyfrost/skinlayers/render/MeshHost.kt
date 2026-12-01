package org.polyfrost.skinlayers.render

interface MeshHost {
    fun attach(mesh: CompiledMesh?, offset: MeshOffset?)

    /** Whether the part's own flat boxes have semi-transparent texels and need blending when no mesh is attached. */
    fun setFlatTranslucent(translucent: Boolean)
}
