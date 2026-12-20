package com.rickzz.client.mixin;

import com.rickzz.client.module.ModuleManager;
import com.rickzz.client.module.impl.ViewmodelModule;
import com.rickzz.client.render.SwordRenderer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void rickzz$viewmodel(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
                                  float swingProgress, ItemStack item, float equipProgress,
                                  MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
                                  CallbackInfo ci) {
        ViewmodelModule m = ModuleManager.get(ViewmodelModule.class);
        if (m == null || !m.enabled) return;

        boolean main = hand == Hand.MAIN_HAND;
        float scale = (float) (main ? m.mainScale.value : m.offScale.value);
        float ox = (float) (main ? m.mainX.value : m.offX.value);
        float oy = (float) (main ? m.mainY.value : m.offY.value);
        float oz = (float) (main ? m.mainZ.value : m.offZ.value);

        // lugar do item (x: direita, y: cima, z: pra perto de você)
        if (ox != 0f || oy != 0f || oz != 0f) matrices.translate(ox, oy, oz);

        if (scale != 1.0f) {
            Arm arm = main ? player.getMainArm() : player.getMainArm().getOpposite();
            float side = arm == Arm.RIGHT ? 1.0f : -1.0f;
            // escala em volta da posição aproximada do item na tela (e não do centro da câmera)
            matrices.translate(0.56f * side, -0.52f, -0.72f);
            matrices.scale(scale, scale, scale);
            matrices.translate(-0.56f * side, 0.52f, 0.72f);
        }
    }

    /** Espadas 3D: troca o sprite plano da espada (mão, 1ª e 3ª pessoa) pelo modelo 3D. */
    @Inject(method = "renderItem", at = @At("HEAD"), cancellable = true)
    private void rickzz$sword3d(LivingEntity entity, ItemStack stack, ModelTransformationMode mode, boolean leftHanded,
                                MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        if (SwordRenderer.render(entity, stack, mode, leftHanded, matrices, vertexConsumers, light)) ci.cancel();
    }
}
