package com.rickzz.client.module.impl;

import com.rickzz.client.module.Category;
import com.rickzz.client.module.Module;
import com.rickzz.client.module.Setting;
import com.rickzz.client.render.UiFonts;

import java.util.List;

/** Aparência do client: foto de fundo do menu, fontes e espadas 3D. */
public class HudStyleModule extends Module {
    public static final List<String> BACKGROUNDS = List.of(
            "Última Ceia (sem fundo)", "Paisagem (tinta)", "Árvore noturna", "Galáxia", "Anime", "Nenhuma");

    public final Setting.Mode background = mode("bg", "Foto de fundo do menu", BACKGROUNDS, 0);
    public final Setting.Num photoOpacity = num("photoopacity", "Visibilidade da foto (%)", 40, 5, 100, 5);
    public final Setting.Num panelOpacity = num("panelopacity", "Opacidade da janela (%)", 85, 40, 100, 5);
    public final Setting.Mode menuFont = mode("menufont", "Letras do menu", UiFonts.NAMES, 1);
    public final Setting.Mode hudFont = mode("hudfont", "Letras do HUD (CPS, FPS...)", UiFonts.NAMES, 1);

    public final Setting.Bool swords3d = bool("swords3d", "Espadas 3D", false);
    public final Setting.Mode swordStyle = mode("swordstyle", "Modelo da espada",
            List.of("Clássica", "Katana", "Cristal", "Lâmina de energia", "Serrilhada"), 0);
    public final Setting.Mode swordColorMode = mode("swordcolormode", "Cor da espada",
            List.of("Cor do material", "Cor personalizada"), 0);
    public final Setting.Color swordColor = color("swordcolor", "Cor personalizada", 0x00E5FF, false);
    public final Setting.Bool swordGlow = bool("swordglow", "Brilho (neon)", false);
    public final Setting.Num swordSize = num("swordsize", "Tamanho da espada", 1.0, 0.6, 1.6, 0.05);
    public final Setting.Bool swordOthers = bool("swordothers", "Também nos outros jogadores", true);

    public HudStyleModule() {
        super("hudstyle", "HUD (aparência e espadas 3D)", Category.OTHER);
        alwaysOn = true;
        enabled = true;
    }
}
