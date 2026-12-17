package org.polyfrost.skinlayers.skin

import com.mojang.blaze3d.platform.GlStateManager
import org.polyfrost.skinlayers.SkinLayers
import org.polyfrost.skinlayers.mesh.SkinPixels
import net.minecraft.client.MinecraftClient
import net.minecraft.client.texture.PlayerSkinTexture
import net.minecraft.util.Identifier
import org.lwjgl.BufferUtils
import org.lwjgl.opengl.GL11
import org.lwjgl.opengl.GL12
import java.awt.image.BufferedImage
import javax.imageio.ImageIO

object SkinImages {
    private const val SKIN_SIZE = 64

    fun read(skin: Identifier): SkinLookup {
        val client = MinecraftClient.getInstance()
        val texture = client.textureManager.getTexture(skin)

        if (texture is PlayerSkinTexture) {
            val access = texture as SkinTextureImageAccess
            val image = access.image()
            return when {
                image != null -> fromImage(image)
                // Sarcio frees the image once the skin is uploaded, so read it back from the GPU.
                access.uploaded() -> readBack(client, texture.glId)
                else -> SkinLookup.Pending
            }
        }

        val image = runCatching { client.resourceManager.getResource(skin).inputStream.use(ImageIO::read) }
            .onFailure { SkinLayers.LOGGER.debug("No readable image behind skin {}", skin, it) }
            .getOrNull() ?: return SkinLookup.Unusable
        return fromImage(image)
    }

    private fun fromImage(image: BufferedImage): SkinLookup {
        if (image.width != SKIN_SIZE || image.height != SKIN_SIZE) return SkinLookup.Unusable
        val argb = IntArray(SKIN_SIZE * SKIN_SIZE)
        image.getRGB(0, 0, SKIN_SIZE, SKIN_SIZE, argb, 0, SKIN_SIZE)
        return SkinLookup.Loaded(SkinPixels(SKIN_SIZE, SKIN_SIZE, argb))
    }

    private fun readBack(client: MinecraftClient, glId: Int): SkinLookup {
        if (!client.isOnThread) return SkinLookup.Pending

        val previousTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D)
        GlStateManager.bindTexture(glId)
        try {
            val width = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_WIDTH)
            val height = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_HEIGHT)
            if (width != SKIN_SIZE || height != SKIN_SIZE) return SkinLookup.Unusable

            val buffer = BufferUtils.createIntBuffer(SKIN_SIZE * SKIN_SIZE)
            GL11.glGetTexImage(GL11.GL_TEXTURE_2D, 0, GL12.GL_BGRA, GL12.GL_UNSIGNED_INT_8_8_8_8_REV, buffer)
            val argb = IntArray(SKIN_SIZE * SKIN_SIZE)
            buffer.get(argb)
            return SkinLookup.Loaded(SkinPixels(SKIN_SIZE, SKIN_SIZE, argb))
        } finally {
            GlStateManager.bindTexture(previousTexture)
        }
    }
}
