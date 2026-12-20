package com.rickzz.client.module.impl;

import com.rickzz.client.module.Category;
import com.rickzz.client.module.Module;
import com.rickzz.client.module.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import org.lwjgl.glfw.GLFW;

/**
 * Usa o foguete (que está na hotbar) com uma tecla.
 * Atraso 0: troca e volta no mesmo tick, sem aparecer na tela e sem resetar o cooldown da espada.
 * Atraso 1 a 3 (ticks): o foguete aparece na mão, espera o atraso, usa e volta pro item anterior.
 */
public class FireworkKeyModule extends Module {
    public final Setting.Key key = key("key", "Tecla do foguete", GLFW.GLFW_KEY_G);
    public final Setting.Num delay = num("delay", "Atraso (ticks): 0 = instantâneo", 0, 0, 3, 1);

    private int phase = 0;
    private int timer = 0;
    private int savedSlot = 0;
    private boolean wasDown = false;

    public FireworkKeyModule() {
        super("fireworkkey", "Fireworkey", Category.PVP);
    }

    private static int findRocket(PlayerInventory inv) {
        for (int i = 0; i < 9; i++) if (inv.getStack(i).isOf(Items.FIREWORK_ROCKET)) return i;
        return -1;
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (!enabled || mc.player == null || mc.interactionManager == null) {
            phase = 0;
            wasDown = false;
            return;
        }
        boolean down = mc.currentScreen == null && key.isDown(mc);
        boolean pressed = down && !wasDown;
        wasDown = down;

        PlayerInventory inv = mc.player.getInventory();
        if (phase == 0) {
            if (!pressed) return;
            int slot = findRocket(inv);
            if (slot < 0) return;
            int d = (int) delay.value;
            if (d == 0) {
                int old = inv.selectedSlot;
                inv.selectedSlot = slot;
                mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                inv.selectedSlot = old;
            } else {
                savedSlot = inv.selectedSlot;
                inv.selectedSlot = slot;
                timer = d;
                phase = 1;
            }
        } else if (phase == 1) {
            if (--timer <= 0) {
                mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                phase = 2;
                timer = 1;
            }
        } else {
            if (--timer <= 0) {
                inv.selectedSlot = savedSlot;
                phase = 0;
            }
        }
    }
}
