package com.rickzz.client.module.impl;

import com.rickzz.client.module.Category;
import com.rickzz.client.module.HudModule;
import com.rickzz.client.module.Setting;
import net.minecraft.client.MinecraftClient;

import java.util.List;

public class RamModule extends HudModule {
    public final Setting.Mode format = mode("format", "Formato", List.of("MB usados / máximo", "Porcentagem"), 0);

    public RamModule() {
        super("ram", "Uso de RAM", Category.HUD, 1, 20);
    }

    @Override
    protected String text(MinecraftClient mc) {
        Runtime rt = Runtime.getRuntime();
        long max = rt.maxMemory();
        long used = rt.totalMemory() - rt.freeMemory();
        if (format.index == 1) return "RAM: " + (used * 100L / max) + "%";
        return "RAM: " + (used / 1048576L) + " / " + (max / 1048576L) + " MB";
    }
}
