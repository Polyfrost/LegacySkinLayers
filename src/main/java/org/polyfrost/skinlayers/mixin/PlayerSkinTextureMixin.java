package org.polyfrost.skinlayers.mixin;

import org.polyfrost.skinlayers.skin.SkinTextureImageAccess;
import java.awt.image.BufferedImage;
import net.minecraft.client.texture.PlayerSkinTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerSkinTexture.class)
public abstract class PlayerSkinTextureMixin implements SkinTextureImageAccess {
    @Unique
    private static final int SKIN_SIZE = 64;

    @Shadow
    private BufferedImage field_6550;

    @Unique
    private volatile BufferedImage skinLayers$image;

    @Inject(method = "method_6994", at = @At("HEAD"))
    private void skinLayers$keepImage(BufferedImage image, CallbackInfo ci) {
        this.skinLayers$image = image != null && image.getWidth() == SKIN_SIZE && image.getHeight() == SKIN_SIZE ? image : null;
    }

    @Override
    public BufferedImage image() {
        BufferedImage image = this.skinLayers$image;
        return image != null ? image : this.field_6550;
    }
}
