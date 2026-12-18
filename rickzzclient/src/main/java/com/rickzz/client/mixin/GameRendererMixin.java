package com.rickzz.client.mixin;

import com.rickzz.client.module.ModuleManager;
import com.rickzz.client.module.impl.AspectRatioModule;
import com.rickzz.client.module.impl.VisualCleanModule;
import com.rickzz.client.module.impl.ZoomModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.Window;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Shadow @Final private MinecraftClient client;

    /** Visual Ratio: estica a imagem do jogo. */
    @Inject(method = "getBasicProjectionMatrix", at = @At("RETURN"), cancellable = true)
    private void rickzz$aspectRatio(double fov, CallbackInfoReturnable<Matrix4f> cir) {
        AspectRatioModule m = ModuleManager.get(AspectRatioModule.class);
        if (m == null || !m.enabled) return;

        Window w = client.getWindow();
        float current = (float) w.getFramebufferWidth() / (float) w.getFramebufferHeight();
        float target = (float) m.ratio.value;

        Matrix4f mat = cir.getReturnValue();
        mat.m00(mat.m00() * current / target);
        cir.setReturnValue(mat);
    }

    /** Zoom: diminui o FOV do mundo (a mão não é afetada). */
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void rickzz$zoom(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Double> cir) {
        if (!changingFov) return;
        ZoomModule z = ModuleManager.get(ZoomModule.class);
        if (z == null) return;
        double f = z.factor();
        if (f > 1.0001) cir.setReturnValue(cir.getReturnValue() / f);
    }

    /** Sem balanço da câmera e dos itens ao andar. */
    @Inject(method = "bobView", at = @At("HEAD"), cancellable = true)
    private void rickzz$noBob(CallbackInfo ci) {
        VisualCleanModule m = ModuleManager.get(VisualCleanModule.class);
        if (m != null && m.enabled && m.noBob.value) ci.cancel();
    }

    /** Sem tremor/inclinação da câmera ao tomar dano. */
    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void rickzz$noHurt(CallbackInfo ci) {
        VisualCleanModule m = ModuleManager.get(VisualCleanModule.class);
        if (m != null && m.enabled && m.noHurt.value) ci.cancel();
    }
}
