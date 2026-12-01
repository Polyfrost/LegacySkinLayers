package org.polyfrost.skinlayers.mesh

/** Quads of one layer, split by whether their texel is fully opaque. Either array may be empty. */
class LayerQuads(val solid: FloatArray, val translucent: FloatArray)
