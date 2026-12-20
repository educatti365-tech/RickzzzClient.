package com.rickzz.client.module.impl;

import com.rickzz.client.module.Category;
import com.rickzz.client.module.Module;
import com.rickzz.client.module.Setting;

import java.util.List;

public class WingsModule extends Module {
    public final Setting.Mode shape = mode("shape", "Forma", List.of("Anjo", "Morcego"), 0);
    public final Setting.Color color = color("color", "Cor", 0xFFFFFF, false);
    public final Setting.Num size = num("size", "Tamanho", 1.0, 0.5, 2.0, 0.1);
    public final Setting.Bool flap = bool("flap", "Bater as asas", true);
    public final Setting.Num speed = num("speed", "Velocidade das batidas", 1.0, 0.5, 3.0, 0.1);
    public final Setting.Bool glow = bool("glow", "Brilho (neon)", false);

    public WingsModule() {
        super("wings", "Asas", Category.COSMETICS);
    }
}
