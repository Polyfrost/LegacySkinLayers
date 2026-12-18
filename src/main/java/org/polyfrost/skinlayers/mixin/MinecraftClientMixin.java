package org.polyfrost.skinlayers.mixin;

import net.minecraft.client.MinecraftClient;
import org.polyfrost.skinlayers.SkullLayerBinder;
import org.polyfrost.skinlayers.skin.SkinMeshCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {
    @Inject(method = "tick()V", at = @At("HEAD"))
    private void skinLayers$tick(CallbackInfo ci) {
        SkinMeshCache.INSTANCE.tick();
        SkullLayerBinder.tick();
    }
}
