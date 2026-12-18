package com.rickzz.client.module.impl;

import com.rickzz.client.module.Category;
import com.rickzz.client.module.Module;
import com.rickzz.client.module.Setting;

import java.util.List;

public class TailModule extends Module {
    public final Setting.Mode style = mode("style", "Estilo", List.of("Raposa", "Gato", "Demônio", "Dragão"), 0);
    public final Setting.Color color = color("color", "Cor", 0xFF851B, false);
    public final Setting.Num segments = num("segments", "Tamanho (segmentos)", 9, 5, 14, 1);
    public final Setting.Num sway = num("sway", "Balanço", 1.0, 0.0, 2.0, 0.1);

    public TailModule() {
        super("tail", "Rabo", Category.COSMETICS);
    }
}
