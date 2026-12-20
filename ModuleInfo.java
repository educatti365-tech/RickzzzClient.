package com.rickzz.client.module;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.util.HashMap;
import java.util.Map;

/** Ícone (item do jogo) e explicação curta de cada função, mostrados no menu. */
public final class ModuleInfo {
    private static final Map<String, Item> ICONS = new HashMap<>();
    private static final Map<String, String> DESCS = new HashMap<>();
    private static final Map<String, ItemStack> STACKS = new HashMap<>();

    private ModuleInfo() {}

    private static void put(String id, Item icon, String desc) {
        ICONS.put(id, icon);
        DESCS.put(id, desc);
    }

    static {
        put("wings", Items.ELYTRA, "Asas 3D nas suas costas (anjo ou morcego).");
        put("crown", Items.GOLDEN_HELMET, "Coroa sobre a cabeça, com joia.");
        put("hat", Items.LEATHER_HELMET, "Chapéus: cartola, boné, bruxa e gorro.");
        put("gloves", Items.LEATHER, "Luvas com efeitos (arco-íris, neon, pulsante).");
        put("nails", Items.PRISMARINE_SHARD, "Unhas pontudas nas mãos.");
        put("tail", Items.STRING, "Rabo de raposa, gato, demônio ou dragão.");
        put("cape", Items.WHITE_BANNER, "Capa do Rickzz Client nas costas.");
        put("particles", Items.FIREWORK_STAR, "Aura de partículas em volta de você.");
        put("autoclicker", Items.IRON_SWORD, "Clica sozinho enquanto você segura o mouse. Tem tecla para teia.");
        put("fireworkkey", Items.FIREWORK_ROCKET, "Usa o foguete com uma tecla, sem trocar a espada.");
        put("hitbox", Items.BARRIER, "Hitbox colorida: linha, cor, grossura e preenchimento.");
        put("targetrender", Items.TARGET, "Símbolo girando no meio do jogador, para ajudar na mira.");
        put("hitdistance", Items.SPYGLASS, "Mostra a distância até o jogador e do último hit.");
        put("damage", Items.NETHERITE_SWORD, "Número do dano que você causou em cada hit.");
        put("hitsound", Items.NOTE_BLOCK, "Som limpo toda vez que você acerta alguém.");
        put("killeffect", Items.BLAZE_POWDER, "Efeitos de jogo e anime quando você mata.");
        put("killphysics", Items.SKELETON_SKULL, "O corpo de quem você mata é lançado com física.");
        put("healthbar", Items.GOLDEN_APPLE, "Barra de vida estilo Undertale em cima do inimigo.");
        put("cps", Items.CLOCK, "Cliques por segundo (esquerdo / direito).");
        put("fps", Items.COMPASS, "Mostra seus FPS.");
        put("ping", Items.REPEATER, "Mostra seu ping.");
        put("ram", Items.COMPARATOR, "Quanta RAM o jogo está usando.");
        put("targethud", Items.PLAYER_HEAD, "Cartão com cabeça, vida, item e distância de quem você olha.");
        put("potions", Items.POTION, "Efeitos de poção limpos e arredondados.");
        put("hotbar", Items.CHEST, "Hotbar personalizada: clean, com efeitos ou cor própria.");
        put("crosshair", Items.TARGET, "Mira customizada com vários tipos.");
        put("totem", Items.TOTEM_OF_UNDYING, "Aviso na tela quando alguém usa o totem.");
        put("aspect", Items.PAINTING, "Estica a tela (visual ratio).");
        put("viewmodel", Items.ITEM_FRAME, "Muda tamanho e lugar dos itens nas mãos.");
        put("zoom", Items.SPYGLASS, "Zoom segurando uma tecla.");
        put("blockoutline", Items.GLASS, "Cor e opacidade do contorno do bloco.");
        put("itemphysics", Items.APPLE, "Itens no chão deitados, com física ao cair.");
        put("hudstyle", Items.BEACON, "Fundo do menu (fotos), fontes e espadas 3D.");
        put("visualclean", Items.WATER_BUCKET, "Sem balanço, sem tremor ao tomar dano, fogo baixo e sem chuva.");
    }

    public static ItemStack icon(String id) {
        return STACKS.computeIfAbsent(id, k -> new ItemStack(ICONS.getOrDefault(k, Items.PAPER)));
    }

    public static String desc(String id) {
        return DESCS.getOrDefault(id, "");
    }
}
