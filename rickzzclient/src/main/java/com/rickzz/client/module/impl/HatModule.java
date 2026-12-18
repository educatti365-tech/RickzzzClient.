package com.rickzz.client.module.impl;

import com.rickzz.client.module.Category;
import com.rickzz.client.module.Module;
import com.rickzz.client.module.Setting;

import java.util.List;

public class HatModule extends Module {
    public final Setting.Mode style = mode("style", "Estilo", List.of("Cartola", "Boné", "Bruxa", "Gorro"), 0);
    public final Setting.Color color = color("color", "Cor", 0x202028, false);
    public final Setting.Color accent = color("accent", "Cor do detalhe", 0x00E5FF, false);

    public HatModule() {
        super("hat", "Chapéu", Category.COSMETICS);
    }
}
