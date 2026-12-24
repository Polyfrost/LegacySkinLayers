package org.polyfrost.skinlayers.mixin;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.render.block.entity.SkullRenderer;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.model.block.entity.HumanoidSkullModel;
import net.minecraft.client.render.model.block.entity.SkullModel;
import net.minecraft.core.Direction;
import org.jspecify.annotations.Nullable;
import org.polyfrost.skinlayers.SkullLayerBinder;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkullRenderer.class)
public abstract class SkullRendererMixin {
    @Unique
    private static final int PLAYER_SKULL = 3;

    @Final
    @Shadow
    private SkullModel humanoidModel;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void legacy_skin_layers$install(CallbackInfo ci) {
        SkullLayerBinder.install(legacy_skin_layers$overlayPart());
    }

    @Inject(
            method = "render(FFFLnet/minecraft/core/Direction;FILcom/mojang/authlib/GameProfile;I)V",
            at = @At("HEAD")
    )
    private void legacy_skin_layers$bind(
            float x, float y, float z, Direction facing, float rotation,
            int skullType, @Nullable GameProfile profile, int destroyStage, CallbackInfo ci
    ) {
        SkullLayerBinder.bind(legacy_skin_layers$overlayPart(), skullType == PLAYER_SKULL ? profile : null);
    }

    @Inject(
            method = "render(FFFLnet/minecraft/core/Direction;FILcom/mojang/authlib/GameProfile;I)V",
            at = @At("RETURN")
    )
    private void legacy_skin_layers$unbind(
            float x, float y, float z, Direction facing, float rotation,
            int skullType, @Nullable GameProfile profile, int destroyStage, CallbackInfo ci
    ) {
        SkullLayerBinder.clear(legacy_skin_layers$overlayPart());
    }

    @Unique
    private @Nullable ModelPart legacy_skin_layers$overlayPart() {
        return this.humanoidModel instanceof HumanoidSkullModel model ? model.hat : null;
    }
}
