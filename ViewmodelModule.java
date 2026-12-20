package com.rickzz.client.module.impl;

import com.rickzz.client.module.Category;
import com.rickzz.client.module.Module;
import com.rickzz.client.module.Setting;

/** Tamanho e lugar dos itens na mão principal e na secundária. */
public class ViewmodelModule extends Module {
    public final Setting.Num mainScale = num("main", "Tamanho: mão principal", 1.0, 0.10, 2.00, 0.05);
    public final Setting.Num mainX = num("mainx", "Principal: esquerda ← → direita", 0.0, -1.0, 1.0, 0.02);
    public final Setting.Num mainY = num("mainy", "Principal: baixo ↓ ↑ cima", 0.0, -1.0, 1.0, 0.02);
    public final Setting.Num mainZ = num("mainz", "Principal: longe ← → perto", 0.0, -1.0, 1.0, 0.02);
    public final Setting.Num offScale = num("off", "Tamanho: mão secundária", 1.0, 0.10, 2.00, 0.05);
    public final Setting.Num offX = num("offx", "Secundária: esquerda ← → direita", 0.0, -1.0, 1.0, 0.02);
    public final Setting.Num offY = num("offy", "Secundária: baixo ↓ ↑ cima", 0.0, -1.0, 1.0, 0.02);
    public final Setting.Num offZ = num("offz", "Secundária: longe ← → perto", 0.0, -1.0, 1.0, 0.02);

    public ViewmodelModule() {
        super("viewmodel", "Viewmodel", Category.OTHER);
    }
}
