package org.polyfrost.skinlayers.mixin;

import org.polyfrost.skinlayers.skin.SkinTextureImageAccess;
import java.awt.image.BufferedImage;
import net.minecraft.client.texture.PlayerSkinTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerSkinTexture.class)
public abstract class PlayerSkinTextureMixin implements SkinTextureImageAccess {
    @Unique
    private static final int SKIN_SIZE = 64;

    /**
     * Own reference to the downloaded skin. The texture's field can't be relied on: memory mods such as Sarcio
     * clear it once the image is uploaded, which is usually before the player is first rendered.
     */
    @Unique
    private volatile BufferedImage skinLayers$image;

    @Inject(method = "method_6994", at = @At("HEAD"))
    private void skinLayers$keepImage(BufferedImage image, CallbackInfo ci) {
        this.skinLayers$image = image != null && image.getWidth() == SKIN_SIZE && image.getHeight() == SKIN_SIZE ? image : null;
    }

    @Override
    public BufferedImage image() {
        return this.skinLayers$image;
    }
}
