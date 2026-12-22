package org.polyfrost.skinlayers.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.platform.GlStateManager;
import net.minecraft.client.render.model.ModelPart;
import org.jspecify.annotations.Nullable;
import org.polyfrost.skinlayers.render.CompiledMesh;
import org.polyfrost.skinlayers.render.MeshHost;
import org.polyfrost.skinlayers.render.MeshOffset;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ModelPart.class)
public abstract class ModelPartMixin implements MeshHost {
    @Unique
    private static final float DEGREES_PER_RADIAN = 57.295776F;

    @Shadow
    public float x;
    @Shadow
    public float y;
    @Shadow
    public float z;

    @Shadow
    public float rotationX;
    @Shadow
    public float rotationY;
    @Shadow
    public float rotationZ;

    @Shadow
    public float translateX;
    @Shadow
    public float translateY;
    @Shadow
    public float translateZ;

    @Shadow
    public boolean visible;
    @Shadow
    public boolean invisible;

    @Unique
    private @Nullable CompiledMesh legacy_skin_layers$mesh;
    @Unique
    private @Nullable MeshOffset legacy_skin_layers$offset;

    @Override
    public void legacy_skin_layers$attach(@Nullable CompiledMesh mesh, @Nullable MeshOffset offset) {
        this.legacy_skin_layers$mesh = mesh;
        this.legacy_skin_layers$offset = offset;
    }

    @Override
    public @Nullable Object legacy_skin_layers$geometry() {
        CompiledMesh mesh = this.legacy_skin_layers$mesh;
        MeshOffset offset = this.legacy_skin_layers$offset;
        return mesh == null || offset == null ? null : mesh.geometry(offset);
    }

    @WrapMethod(method = "render(F)V")
    private void legacy_skin_layers$inline$renderMesh(float scale, Operation<Void> original) {
        CompiledMesh mesh = this.legacy_skin_layers$mesh;
        MeshOffset offset = this.legacy_skin_layers$offset;
        if (mesh == null || offset == null) {
            original.call(scale);
            return;
        }

        if (this.invisible || !this.visible) {
            return;
        }

        GlStateManager.translatef(this.translateX, this.translateY, this.translateZ);
        GlStateManager.pushMatrix();
        GlStateManager.translatef(this.x * scale, this.y * scale, this.z * scale);
        if (this.rotationZ != 0.0F) {
            GlStateManager.rotatef(this.rotationZ * DEGREES_PER_RADIAN, 0.0F, 0.0F, 1.0F);
        }
        if (this.rotationY != 0.0F) {
            GlStateManager.rotatef(this.rotationY * DEGREES_PER_RADIAN, 0.0F, 1.0F, 0.0F);
        }
        if (this.rotationX != 0.0F) {
            GlStateManager.rotatef(this.rotationX * DEGREES_PER_RADIAN, 1.0F, 0.0F, 0.0F);
        }

        offset.apply();
        mesh.render(scale);

        GlStateManager.popMatrix();
        GlStateManager.translatef(-this.translateX, -this.translateY, -this.translateZ);
    }
}
