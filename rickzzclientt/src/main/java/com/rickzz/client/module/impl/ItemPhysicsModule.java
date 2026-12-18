package com.rickzz.client.module.impl;

import com.rickzz.client.module.Category;
import com.rickzz.client.module.Module;
import com.rickzz.client.module.Setting;

/** Itens no chão ficam deitados, parados, sem flutuar nem girar (o render é feito no mixin). */
public class ItemPhysicsModule extends Module {
    public final Setting.Bool layFlat = bool("flat", "Deitar itens no chão", true);
    public final Setting.Bool noBob = bool("nobob", "Parar de flutuar", true);
    public final Setting.Bool noSpin = bool("nospin", "Parar de girar", true);

    public ItemPhysicsModule() {
        super("itemphysics", "Física de Itens", Category.OTHER);
    }
}
