package com.rickzz.client.module.impl;

import com.rickzz.client.module.Category;
import com.rickzz.client.module.Module;
import com.rickzz.client.module.Setting;

import java.util.List;

public class CrownModule extends Module {
    public final Setting.Mode style = mode("style", "Estilo", List.of("Clássica", "Pontuda"), 0);
    public final Setting.Color color = color("color", "Cor", 0xFFDC00, false);
    public final Setting.Bool jewel = bool("jewel", "Joia na frente", true);

    public CrownModule() {
        super("crown", "Coroa", Category.COSMETICS);
    }
}
