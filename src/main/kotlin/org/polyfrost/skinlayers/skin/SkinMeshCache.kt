package org.polyfrost.skinlayers.skin

import org.polyfrost.skinlayers.SkinLayers
import org.polyfrost.skinlayers.LayersToggle
import org.polyfrost.skinlayers.mesh.SkinPixels
import net.minecraft.resources.ResourceLocation

object SkinMeshCache {
    const val CAPACITY = 64
    const val KEEP_TICKS = 20

    private data class Key(val skin: ResourceLocation, val slim: Boolean)

    private class Entry(val meshes: SkinMeshes, var used: Long)

    private class Cache<K> {
        private val entries = LinkedHashMap<K, Entry>(32, 0.75f, true)

        operator fun get(key: K): SkinMeshes? = entries[key]?.also { it.used = ticks }?.meshes

        operator fun set(key: K, meshes: SkinMeshes) {
            entries[key] = Entry(meshes, ticks)
            trim()
        }

        fun trim() {
            val iterator = entries.values.iterator()
            while (entries.size > CAPACITY && iterator.hasNext()) {
                val eldest = iterator.next()
                if (ticks - eldest.used < KEEP_TICKS) return
                iterator.remove()
                eldest.meshes.dispose()
            }
        }
    }

    @Volatile
    var ticks = 0L
        private set
    private val players = Cache<Key>()
    private val skulls = Cache<ResourceLocation>()
    private val unusable = HashSet<ResourceLocation>()

    @JvmStatic
    fun tick() {
        ticks++
        players.trim()
        skulls.trim()
    }

    fun forPlayer(skin: ResourceLocation, slim: Boolean): SkinMeshes? {
        if (!LayersToggle.isEnabled()) return null
        val key = Key(skin, slim)
        players[key]?.let { return it }
        val pixels = pixels(skin) ?: return null
        return SkinMeshes.build(pixels, slim).also { players[key] = it }
    }

    fun forSkull(skin: ResourceLocation): SkinMeshes? {
        if (!LayersToggle.isEnabled()) return null
        skulls[skin]?.let { return it }
        val pixels = pixels(skin) ?: return null
        return SkinMeshes.buildSkull(pixels).also { skulls[skin] = it }
    }

    fun isUnusable(skin: ResourceLocation): Boolean = skin in unusable

    private fun pixels(skin: ResourceLocation): SkinPixels? {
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
