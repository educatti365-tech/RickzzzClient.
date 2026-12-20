package com.rickzz.client.module.impl;

import com.rickzz.client.module.Category;
import com.rickzz.client.module.Module;
import com.rickzz.client.module.Setting;

/** Visual Ratio: estica a imagem do jogo (ex.: 4:3 esticado na tela 16:9). */
public class AspectRatioModule extends Module {
    /** 1.33 = 4:3 esticado, 1.25 = 5:4, 1.00 = 1:1. */
    public final Setting.Num ratio = num("ratio", "Proporção", 1.33, 0.50, 3.00, 0.01);

    public AspectRatioModule() {
        super("aspect", "Visual Ratio (tela esticada)", Category.OTHER);
    }
}
