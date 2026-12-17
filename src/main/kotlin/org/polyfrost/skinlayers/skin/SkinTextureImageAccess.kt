package org.polyfrost.skinlayers.skin

import java.awt.image.BufferedImage

interface SkinTextureImageAccess {
    fun image(): BufferedImage?

    /** True once the downloaded skin is on the GPU. Before that the texture holds the default skin. */
    fun uploaded(): Boolean
}
