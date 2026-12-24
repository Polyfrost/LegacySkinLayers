package org.polyfrost.skinlayers.mixin;

import net.minecraft.client.Minecraft;
import org.polyfrost.skinlayers.SkullLayerBinder;
import org.polyfrost.skinlayers.skin.SkinMeshCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Inject(method = "tick()V", at = @At("HEAD"))
    private void legacy_skin_layers$tick(CallbackInfo ci) {
        SkinMeshCache.tick();
        SkullLayerBinder.tick();
    }
}
