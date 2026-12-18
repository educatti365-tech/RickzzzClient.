package com.rickzz.client.module.impl;

import com.rickzz.client.module.Category;
import com.rickzz.client.module.Module;
import com.rickzz.client.module.Setting;
import net.minecraft.util.Identifier;

import java.util.List;

/** Capa cosmética (só você enxerga, é client-side). */
public class CapeModule extends Module {
    private static final Identifier[] TEXTURES = {
            new Identifier("rickzzclient", "textures/cape/cyan.png"),
            new Identifier("rickzzclient", "textures/cape/blue.png"),
            new Identifier("rickzzclient", "textures/cape/dark.png")
    };

    public final Setting.Mode style = mode("style", "Estilo", List.of("Ciano", "Azul", "Escura"), 0);

    public CapeModule() {
        super("cape", "Capa Rickzz", Category.COSMETICS);
    }

    public Identifier getTexture() {
        return TEXTURES[style.index];
    }
}
