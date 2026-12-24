package org.polyfrost.skinlayers.mixin;

import net.minecraft.client.render.entity.BlockEntityItemRenderer;
import net.minecraft.world.item.ItemStack;
import org.polyfrost.skinlayers.SkullLayerBinder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntityItemRenderer.class)
public abstract class BlockEntityItemRendererMixin {
    @Inject(method = "render(Lnet/minecraft/world/item/ItemStack;)V", at = @At("HEAD"))
    private void legacy_skin_layers$beginItem(ItemStack itemStack, CallbackInfo ci) {
        SkullLayerBinder.setItemRender(true);
    }

    @Inject(method = "render(Lnet/minecraft/world/item/ItemStack;)V", at = @At("RETURN"))
    private void legacy_skin_layers$endItem(ItemStack itemStack, CallbackInfo ci) {
        SkullLayerBinder.setItemRender(false);
    }
}
