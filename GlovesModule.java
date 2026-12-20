package com.rickzz.client.module.impl;

import com.rickzz.client.module.Category;
import com.rickzz.client.module.Module;
import com.rickzz.client.module.Setting;

import java.util.List;

public class GlovesModule extends Module {
    public final Setting.Color color = color("color", "Cor", 0x20242C, false);
    public final Setting.Color cuff = color("cuff", "Cor do punho", 0x00E5FF, false);
    public final Setting.Mode effect = mode("effect", "Efeito", List.of("Nenhum", "Arco-íris", "Neon (brilho)", "Pulsante"), 2);

    public GlovesModule() {
        super("gloves", "Luvas", Category.COSMETICS);
    }
}
