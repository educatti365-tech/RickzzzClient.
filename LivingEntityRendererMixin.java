package com.rickzz.client.mixin;

import com.rickzz.client.module.impl.KillPhysicsModule;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    /** Gira o corpo do jogador morto (física de kill). */
    @Inject(method = "setupTransforms", at = @At("TAIL"))
    private void rickzz$ragdoll(LivingEntity entity, MatrixStack matrices, float animationProgress,
                                float bodyYaw, float tickDelta, CallbackInfo ci) {
        float a = KillPhysicsModule.angle(entity, tickDelta);
        if (a == 0f) return;
        float h = entity.getHeight() / 2f;
        matrices.translate(0f, h, 0f);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(a));
        matrices.translate(0f, -h, 0f);
    }
}
