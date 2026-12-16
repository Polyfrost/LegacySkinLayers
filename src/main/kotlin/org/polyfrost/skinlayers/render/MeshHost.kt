package org.polyfrost.skinlayers.render

interface MeshHost {
    fun attach(mesh: CompiledMesh?, offset: MeshOffset?): Boolean

    fun geometry(): Any?
}
