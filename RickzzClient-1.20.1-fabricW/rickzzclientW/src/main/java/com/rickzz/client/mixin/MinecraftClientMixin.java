package com.rickzz.client.mixin;

import com.rickzz.client.ClickTracker;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {
    @Inject(method = "doAttack", at = @At("HEAD"))
    private void rickzz$countLeft(CallbackInfoReturnable<Boolean> cir) {
        ClickTracker.left();
    }

    @Inject(method = "doItemUse", at = @At("HEAD"))
    private void rickzz$countRight(CallbackInfo ci) {
        ClickTracker.right();
    }
}
