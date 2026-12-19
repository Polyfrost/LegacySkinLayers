package org.polyfrost.skinlayers.mixin;

import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerRenderer;
import net.minecraft.client.render.model.entity.PlayerModel;
import org.polyfrost.skinlayers.PlayerLayerBinder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererMixin {
    @Shadow
    public abstract PlayerModel getModel();

    @Inject(method = "setModelStatus(Lnet/minecraft/client/entity/living/player/ClientPlayerEntity;)V", at = @At("RETURN"))
    private void legacy_skin_layers$bindLayers(ClientPlayerEntity player, CallbackInfo ci) {
        PlayerModel model = getModel();
        PlayerLayerBinder.bind(model, player, model.thinArms);
    }

    @Inject(method = "renderRightArm(Lnet/minecraft/client/entity/living/player/ClientPlayerEntity;)V", at = @At("HEAD"))
    private void legacy_skin_layers$beginRightArm(ClientPlayerEntity player, CallbackInfo ci) {
        PlayerLayerBinder.setFirstPerson(true);
    }

    @Inject(method = "renderRightArm(Lnet/minecraft/client/entity/living/player/ClientPlayerEntity;)V", at = @At("RETURN"))
    private void legacy_skin_layers$endRightArm(ClientPlayerEntity player, CallbackInfo ci) {
        PlayerLayerBinder.setFirstPerson(false);
    }

    @Inject(method = "renderLeftArm(Lnet/minecraft/client/entity/living/player/ClientPlayerEntity;)V", at = @At("HEAD"))
    private void legacy_skin_layers$beginLeftArm(ClientPlayerEntity player, CallbackInfo ci) {
        PlayerLayerBinder.setFirstPerson(true);
    }

    @Inject(method = "renderLeftArm(Lnet/minecraft/client/entity/living/player/ClientPlayerEntity;)V", at = @At("RETURN"))
    private void legacy_skin_layers$endLeftArm(ClientPlayerEntity player, CallbackInfo ci) {
        PlayerLayerBinder.setFirstPerson(false);
    }
}
