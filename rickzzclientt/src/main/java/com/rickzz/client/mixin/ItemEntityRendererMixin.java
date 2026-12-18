package com.rickzz.client.mixin;

import com.rickzz.client.module.ModuleManager;
import com.rickzz.client.module.impl.ItemPhysicsModule;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.util.math.MathHelper;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
public abstract class ItemEntityRendererMixin {
    @Unique
    private static ItemEntity rickzz$current;

    @Inject(method = "render(Lnet/minecraft/entity/ItemEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At("HEAD"))
    private void rickzz$head(ItemEntity e, float f, float g, MatrixStack m, VertexConsumerProvider v, int i, CallbackInfo ci) {
        rickzz$current = e;
    }

    /** Sem flutuar: o item já fica no chão (também no ar, logo ao dropar). */
    @Redirect(method = "render(Lnet/minecraft/entity/ItemEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/MathHelper;sin(F)F"))
    private float rickzz$sin(float x) {
        ItemPhysicsModule m = ModuleManager.get(ItemPhysicsModule.class);
        if (m != null && m.enabled && m.noBob.value && rickzz$current != null) return -1f;
        return MathHelper.sin(x);
    }

    /** Sem giro vanilla: ângulo fixo por item. */
    @Redirect(method = "render(Lnet/minecraft/entity/ItemEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/ItemEntity;getRotation(F)F"))
    private float rickzz$rot(ItemEntity e, float tickDelta) {
        ItemPhysicsModule m = ModuleManager.get(ItemPhysicsModule.class);
        if (m != null && m.enabled && m.noSpin.value) return (e.getId() % 360) * 0.01745f;
        return e.getRotation(tickDelta);
    }

    /** Deita o item logo ao dropar; no ar ele rola, e no chão fica deitado. */
    @ModifyArg(method = "render(Lnet/minecraft/entity/ItemEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/math/MatrixStack;multiply(Lorg/joml/Quaternionf;)V"),
            index = 0)
    private Quaternionf rickzz$flat(Quaternionf q) {
        ItemPhysicsModule m = ModuleManager.get(ItemPhysicsModule.class);
        ItemEntity e = rickzz$current;
        if (m == null || !m.enabled || !m.layFlat.value || e == null) return q;

        if (!e.isOnGround()) {
            float t = ((System.currentTimeMillis() / 6) % 360) + (e.getId() % 90);
            float rad = (float) Math.toRadians(t);
            return new Quaternionf(q).mul(new Quaternionf().rotateX(rad).rotateZ(rad * 0.7f));
        }
        if (e.getStack().getItem() instanceof BlockItem) return q;
        return new Quaternionf(q).mul(new Quaternionf().rotateX((float) (Math.PI / 2)));
    }
}
