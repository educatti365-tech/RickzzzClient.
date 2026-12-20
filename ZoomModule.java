package com.rickzz.client.module.impl;

import com.rickzz.client.module.Category;
import com.rickzz.client.module.Module;
import com.rickzz.client.module.Setting;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

/** Segure a tecla pra dar zoom. */
public class ZoomModule extends Module {
    public final Setting.Key key = key("key", "Tecla do zoom (segurar)", GLFW.GLFW_KEY_C);
    public final Setting.Num level = num("level", "Nível do zoom", 4.0, 1.5, 10.0, 0.5);
    public final Setting.Bool smooth = bool("smooth", "Zoom suave", true);

    private boolean active = false;
    private double current = 1.0;

    public ZoomModule() {
        super("zoom", "Zoom", Category.OTHER);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        active = enabled && mc.player != null && mc.currentScreen == null && key.isDown(mc);
    }

    /** Fator atual de zoom (1.0 = sem zoom). Chamado pelo mixin do FOV. */
    public double factor() {
        double target = active ? level.value : 1.0;
        if (smooth.value) current += (target - current) * 0.25;
        else current = target;
        if (Math.abs(current - target) < 0.001) current = target;
        return current;
    }
}
