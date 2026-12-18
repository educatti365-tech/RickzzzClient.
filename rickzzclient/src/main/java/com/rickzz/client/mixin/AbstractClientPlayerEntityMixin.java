package com.rickzz.client.mixin;

import com.rickzz.client.module.ModuleManager;
import com.rickzz.client.module.impl.CapeModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayerEntity.class)
public abstract class AbstractClientPlayerEntityMixin {
    @Inject(method = "getCapeTexture", at = @At("HEAD"), cancellable = true)
    private void rickzz$cape(CallbackInfoReturnable<Identifier> cir) {
        if ((Object) this != MinecraftClient.getInstance().player) return;
        CapeModule m = ModuleManager.get(CapeModule.class);
        if (m != null && m.enabled) cir.setReturnValue(m.getTexture());
    }
}
