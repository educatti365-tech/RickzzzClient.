package com.rickzz.client.render;

import com.rickzz.client.module.ModuleManager;
import com.rickzz.client.module.impl.HudStyleModule;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.List;

/** Fontes do client (a do Minecraft e as nossas). */
public final class UiFonts {
    public static final List<String> NAMES = List.of("Padrão do Minecraft", "Limpa", "Negrito", "Mono", "Serifa");
    private static final String[] IDS = {null, "clean", "bold", "mono", "serif"};

    private UiFonts() {}

    public static Text text(String s, int font) {
        if (font <= 0 || font >= IDS.length) return Text.literal(s);
        return Text.literal(s).setStyle(Style.EMPTY.withFont(new Identifier("rickzzclient", IDS[font])));
    }

    /** Texto no estilo escolhido para o HUD. */
    public static Text hud(String s) {
        HudStyleModule m = ModuleManager.get(HudStyleModule.class);
        return text(s, m == null ? 0 : m.hudFont.index);
    }

    /** Texto no estilo escolhido para o menu. */
    public static Text menu(String s) {
        HudStyleModule m = ModuleManager.get(HudStyleModule.class);
        return text(s, m == null ? 1 : m.menuFont.index);
    }
}
