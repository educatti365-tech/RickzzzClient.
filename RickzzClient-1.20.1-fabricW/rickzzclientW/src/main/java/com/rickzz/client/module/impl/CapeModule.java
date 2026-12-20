package com.rickzz.client.module.impl;

import com.rickzz.client.module.Category;
import com.rickzz.client.module.Module;
import com.rickzz.client.module.Setting;
import net.minecraft.util.Identifier;

import java.util.List;

/** Capa de verdade (fina, igual à do Minecraft), só você vê. Tem estilos com as suas fotos. */
public class CapeModule extends Module {
    private static final String[] FILES = {"cyan", "blue", "dark", "ink", "tree", "galaxy", "anime"};
    private static final Identifier[] TEXTURES = new Identifier[FILES.length];

    static {
        for (int i = 0; i < FILES.length; i++) {
            TEXTURES[i] = new Identifier("rickzzclient", "textures/cape/" + FILES[i] + ".png");
        }
    }

    public final Setting.Mode style = mode("style", "Estilo", List.of(
            "Rickzz (ciano)", "Rickzz (azul)", "Escura", "Paisagem (tinta)", "Árvore noturna", "Galáxia", "Anime"), 0);

    public CapeModule() {
        super("cape", "Capa Rickzz", Category.COSMETICS);
    }

    public Identifier getTexture() {
        return TEXTURES[style.index];
    }
}
