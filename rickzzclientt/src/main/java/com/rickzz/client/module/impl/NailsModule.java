package com.rickzz.client.module.impl;

import com.rickzz.client.module.Category;
import com.rickzz.client.module.Module;
import com.rickzz.client.module.Setting;

public class NailsModule extends Module {
    public final Setting.Color color = color("color", "Cor", 0xFF69B4, false);
    public final Setting.Num length = num("length", "Comprimento", 0.12, 0.04, 0.25, 0.01);
    public final Setting.Bool glow = bool("glow", "Brilho (neon)", true);

    public NailsModule() {
        super("nails", "Unhas Pontudas", Category.COSMETICS);
    }
}
