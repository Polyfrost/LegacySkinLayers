package org.polyfrost.skinlayers.skin

import org.polyfrost.skinlayers.SkinLayers
import org.polyfrost.skinlayers.mesh.SkinPixels
import net.minecraft.util.Identifier

object SkinMeshCache {
    private const val CAPACITY = 64
    private const val TRANSLUCENCY_CAPACITY = 512

    private data class Key(val skin: Identifier, val slim: Boolean)

    private class Cache<K> : LinkedHashMap<K, SkinMeshes>(32, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<K, SkinMeshes>): Boolean {
            if (size <= CAPACITY) return false
            eldest.value.dispose()
            return true
        }
    }

    private val players = Cache<Key>()
    private val skulls = Cache<Identifier>()
    private val unusable = HashSet<Identifier>()

    private val translucency = object : LinkedHashMap<Key, Int>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Key, Int>) = size > TRANSLUCENCY_CAPACITY
    }

    fun forPlayer(skin: Identifier, slim: Boolean): SkinMeshes? {
        val key = Key(skin, slim)
        players[key]?.let { return it }
        val pixels = pixels(skin) ?: return null
        return SkinMeshes.build(pixels, slim).also { players[key] = it }
    }

    fun forSkull(skin: Identifier): SkinMeshes? {
        skulls[skin]?.let { return it }
        val pixels = pixels(skin) ?: return null
        return SkinMeshes.buildSkull(pixels).also { skulls[skin] = it }
    }

    /**
     * Bit set of [SkinMeshes] overlay parts with semi-transparent texels. Kept apart from the mesh cache so
     * players past the 3d layer distance can be checked without building meshes for them.
     */
    fun translucentParts(skin: Identifier, slim: Boolean): Int {
        val key = Key(skin, slim)
        translucency[key]?.let { return it }
        val pixels = pixels(skin) ?: return 0
        return SkinMeshes.translucentParts(pixels, slim).also { translucency[key] = it }
    }

    private fun pixels(skin: Identifier): SkinPixels? {
        if (skin in unusable) return null
        return when (val lookup = SkinImages.read(skin)) {
            is SkinLookup.Loaded -> lookup.pixels
            SkinLookup.Pending -> null
            SkinLookup.Unusable -> {
                SkinLayers.LOGGER.debug("Skin {} cannot be turned into 3d layers", skin)
                unusable.add(skin)
                null
            }
        }
    }
}
