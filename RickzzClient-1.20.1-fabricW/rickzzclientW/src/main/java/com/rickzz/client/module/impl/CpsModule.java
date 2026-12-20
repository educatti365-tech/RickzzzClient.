package com.rickzz.client.module.impl;

import com.rickzz.client.ClickTracker;
import com.rickzz.client.module.Category;
import com.rickzz.client.module.HudModule;
import com.rickzz.client.module.Setting;
import net.minecraft.client.MinecraftClient;

import java.util.List;

public class CpsModule extends HudModule {
    public final Setting.Mode format = mode("format", "Formato", List.of("CPS: 15/0", "15/0", "15/0 CPS"), 0);
    public final Setting.Mode separator = mode("sep", "Separador", List.of("/", "|", "-"), 0);
    public final Setting.Bool showRight = bool("showRight", "Mostrar clique direito", true);

    public CpsModule() {
        super("cps", "Indicador de CPS", Category.HUD, 1, 2);
    }

    @Override
    protected String text(MinecraftClient mc) {
        String n = String.valueOf(ClickTracker.leftCps());
        if (showRight.value) n += separator.current() + ClickTracker.rightCps();
        return switch (format.index) {
            case 0 -> "CPS: " + n;
            case 2 -> n + " CPS";
            default -> n;
        };
    }
}
