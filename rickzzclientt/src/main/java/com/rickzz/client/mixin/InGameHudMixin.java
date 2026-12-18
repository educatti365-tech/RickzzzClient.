package com.rickzz.client.mixin;

import com.rickzz.client.module.ModuleManager;
import com.rickzz.client.module.impl.CrosshairModule;
import com.rickzz.client.module.impl.HotbarModule;
import com.rickzz.client.module.impl.PotionEffectsModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class InGameHudMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void rickzz$crosshair(DrawContext context, CallbackInfo ci) {
        CrosshairModule m = ModuleManager.get(CrosshairModule.class);
        if (m == null || !m.enabled) return;
        ci.cancel();
        if (MinecraftClient.getInstance().options.getPerspective().isFirstPerson()) m.draw(context);
    }

    /** Hotbar própria no lugar da hotbar do jogo. */
    @Inject(method = "renderHotbar", at = @At("HEAD"), cancellable = true)
    private void rickzz$hotbar(float tickDelta, DrawContext context, CallbackInfo ci) {
        HotbarModule m = ModuleManager.get(HotbarModule.class);
        if (m == null || !m.enabled) return;
        ci.cancel();
        m.draw(context);
    }

    /** Efeitos de poção próprios no lugar dos do jogo. */
    @Inject(method = "renderStatusEffectOverlay", at = @At("HEAD"), cancellable = true)
    private void rickzz$effects(DrawContext context, CallbackInfo ci) {
        PotionEffectsModule m = ModuleManager.get(PotionEffectsModule.class);
        if (m != null && m.enabled) ci.cancel();
    }
}
