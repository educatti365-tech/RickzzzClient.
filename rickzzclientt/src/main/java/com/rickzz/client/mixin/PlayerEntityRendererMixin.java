package com.rickzz.client.mixin;

import com.rickzz.client.render.CosmeticsFeatureRenderer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Luvas e unhas também aparecem na mão em primeira pessoa. */
@Mixin(PlayerEntityRenderer.class)
public abstract class PlayerEntityRendererMixin {
    @Inject(method = "renderRightArm", at = @At("TAIL"))
    private void rickzz$rightArm(MatrixStack matrices, VertexConsumerProvider vcp, int light,
                                 AbstractClientPlayerEntity player, CallbackInfo ci) {
        PlayerEntityRenderer self = (PlayerEntityRenderer) (Object) this;
        CosmeticsFeatureRenderer.renderFirstPersonArm(matrices, vcp, light, self.getModel().rightArm, true);
    }

    @Inject(method = "renderLeftArm", at = @At("TAIL"))
    private void rickzz$leftArm(MatrixStack matrices, VertexConsumerProvider vcp, int light,
                                AbstractClientPlayerEntity player, CallbackInfo ci) {
        PlayerEntityRenderer self = (PlayerEntityRenderer) (Object) this;
        CosmeticsFeatureRenderer.renderFirstPersonArm(matrices, vcp, light, self.getModel().leftArm, false);
    }
}
