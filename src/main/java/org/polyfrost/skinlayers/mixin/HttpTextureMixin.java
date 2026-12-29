package org.polyfrost.skinlayers.mixin;

import net.minecraft.client.renderer.texture.HttpTexture;
import org.objectweb.asm.Opcodes;
import org.polyfrost.skinlayers.skin.SkinHost;
import org.polyfrost.skinlayers.skin.SkinImages;
import org.polyfrost.skinlayers.skin.SkinLookup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.awt.image.BufferedImage;

@Mixin(HttpTexture.class)
public abstract class HttpTextureMixin implements SkinHost {
    @Shadow
    private BufferedImage image;

    @Unique
    private SkinLookup legacy_skin_layers$skin = SkinLookup.Pending.INSTANCE;

    @Override
    public SkinLookup legacy_skin_layers$skin() {
        return this.legacy_skin_layers$skin;
    }

    // Sarcio frees the image after the upload, and reading it back from the GPU stalls the frame
    @Inject(
            method = "upload",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/renderer/texture/HttpTexture;uploaded:Z",
                    opcode = Opcodes.PUTFIELD
            )
    )
    private void legacy_skin_layers$keepSkin(CallbackInfo ci) {
        this.legacy_skin_layers$skin = SkinImages.fromImage(this.image);
    }
}
