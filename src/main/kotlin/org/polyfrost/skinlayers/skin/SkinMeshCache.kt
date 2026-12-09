package org.polyfrost.skinlayers.skin

import org.polyfrost.skinlayers.SkinLayers
import org.polyfrost.skinlayers.SkullLayerBinder
import org.polyfrost.skinlayers.config.SkinLayersConfig
import org.polyfrost.skinlayers.mesh.SkinPixels
import net.minecraft.util.Identifier

object SkinMeshCache {
    private const val CAPACITY = 64

    private data class Key(val skin: Identifier, val slim: Boolean)

    private class Cache<K>(private val evicted: (K) -> Unit = {}) : LinkedHashMap<K, SkinMeshes>(32, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<K, SkinMeshes>): Boolean {
            if (size <= CAPACITY) return false
            eldest.value.dispose()
            evicted(eldest.key)
            return true
        }
    }

    private val players = Cache<Key>()
    private val skulls = Cache<Identifier>(SkullLayerBinder::evicted)
    private val unusable = HashSet<Identifier>()

    fun forPlayer(skin: Identifier, slim: Boolean): SkinMeshes? {
        if (!SkinLayersConfig.enabled.get()) return null
        val key = Key(skin, slim)
        players[key]?.let { return it }
        val pixels = pixels(skin) ?: return null
        return SkinMeshes.build(pixels, slim).also { players[key] = it }
    }

    fun forSkull(skin: Identifier): SkinMeshes? {
        if (!SkinLayersConfig.enabled.get()) return null
        skulls[skin]?.let { return it }
        val pixels = pixels(skin) ?: return null
        return SkinMeshes.buildSkull(pixels).also { skulls[skin] = it }
    }

    fun isUnusable(skin: Identifier): Boolean = skin in unusable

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
