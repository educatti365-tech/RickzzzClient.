package com.rickzz.client.module.impl;

import com.rickzz.client.module.Category;
import com.rickzz.client.module.HudModule;
import com.rickzz.client.module.ModuleManager;
import com.rickzz.client.module.Setting;
import net.minecraft.client.MinecraftClient;

import java.util.List;

public class FpsModule extends HudModule {
    public final Setting.Mode format = mode("format", "Formato", List.of("FPS: 110", "110", "110 FPS"), 0);

    public FpsModule() {
        super("fps", "Indicador de FPS", Category.HUD, 1, 8);
    }

    @Override
    protected String text(MinecraftClient mc) {
        int f = ModuleManager.fps();
        return switch (format.index) {
            case 0 -> "FPS: " + f;
            case 2 -> f + " FPS";
            default -> String.valueOf(f);
        };
    }
}
