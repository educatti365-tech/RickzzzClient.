package com.rickzz.client.mixin;

import com.rickzz.client.module.ModuleManager;
import com.rickzz.client.module.impl.VisualCleanModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameOverlayRenderer.class)
public abstract class InGameOverlayRendererMixin {
    /** Fogo baixo: o fogo na tela fica mais pra baixo. */
    @Inject(method = "renderFireOverlay", at = @At("HEAD"))
    private static void rickzz$lowFire(MinecraftClient client, MatrixStack matrices, CallbackInfo ci) {
        VisualCleanModule m = ModuleManager.get(VisualCleanModule.class);
        if (m != null && m.enabled && m.lowFire.value) matrices.translate(0f, -(float) m.fireDrop.value, 0f);
    }
}
