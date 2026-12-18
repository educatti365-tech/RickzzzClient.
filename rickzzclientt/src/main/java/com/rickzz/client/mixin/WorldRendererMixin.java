package com.rickzz.client.mixin;

import com.rickzz.client.module.ModuleManager;
import com.rickzz.client.module.impl.VisualCleanModule;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public abstract class WorldRendererMixin {
    private static boolean rickzz$noRain() {
        VisualCleanModule m = ModuleManager.get(VisualCleanModule.class);
        return m != null && m.enabled && m.noRain.value;
    }

    /** Sem chuva/neve desenhadas. */
    @Inject(method = "renderWeather", at = @At("HEAD"), cancellable = true)
    private void rickzz$weather(CallbackInfo ci) {
        if (rickzz$noRain()) ci.cancel();
    }

    /** Sem respingos e som de chuva. */
    @Inject(method = "tickRainSplashing", at = @At("HEAD"), cancellable = true)
    private void rickzz$splash(CallbackInfo ci) {
        if (rickzz$noRain()) ci.cancel();
    }
}
