package com.rickzz.client.module.impl;

import com.rickzz.client.module.Category;
import com.rickzz.client.module.Module;
import com.rickzz.client.module.Setting;

/** Tira balanço da câmera/itens, tremor de dano e chuva; abaixa o fogo. (Os mixins leem estas opções.) */
public class VisualCleanModule extends Module {
    public final Setting.Bool noBob = bool("nobob", "Sem balanço ao andar (visão e itens)", true);
    public final Setting.Bool noHurt = bool("nohurt", "Sem tremor ao tomar dano", true);
    public final Setting.Bool lowFire = bool("lowfire", "Fogo baixo", true);
    public final Setting.Num fireDrop = num("firedrop", "Quanto abaixar o fogo", 0.4, 0.0, 1.0, 0.05);
    public final Setting.Bool noRain = bool("norain", "Sem chuva", true);

    public VisualCleanModule() {
        super("visualclean", "Visual Limpo", Category.OTHER);
    }
}
