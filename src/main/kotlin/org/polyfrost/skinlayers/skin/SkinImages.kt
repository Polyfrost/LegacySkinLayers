package org.polyfrost.skinlayers.skin

import org.polyfrost.skinlayers.SkinLayers
import org.polyfrost.skinlayers.mesh.SkinPixels
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.texture.HttpTexture
import net.minecraft.resources.ResourceLocation
import java.awt.image.BufferedImage
import javax.imageio.ImageIO

object SkinImages {
    private const val SKIN_SIZE = 64

    fun read(skin: ResourceLocation): SkinLookup {
        val client = Minecraft.getInstance()
        val texture = client.textureManager.getTexture(skin)

        if (texture is HttpTexture) {
            val kept = texture.`legacy_skin_layers$skin`()
            return if (kept == SkinLookup.Pending) texture.image?.let(::fromImage) ?: kept else kept
        }

        val image = runCatching { client.resourceManager.getResource(skin).asStream().use(ImageIO::read) }
            .onFailure { SkinLayers.LOGGER.debug("No readable image behind skin {}", skin, it) }
            .getOrNull() ?: return SkinLookup.Unusable
        return fromImage(image)
    }

    @JvmStatic
    fun fromImage(image: BufferedImage): SkinLookup {
        if (image.width != SKIN_SIZE || image.height != SKIN_SIZE) return SkinLookup.Unusable
        val argb = IntArray(SKIN_SIZE * SKIN_SIZE)
        image.getRGB(0, 0, SKIN_SIZE, SKIN_SIZE, argb, 0, SKIN_SIZE)
        return SkinLookup.Loaded(SkinPixels(SKIN_SIZE, SKIN_SIZE, argb))
    }
}
