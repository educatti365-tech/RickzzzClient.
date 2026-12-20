package com.rickzz.client.module.impl;

import com.rickzz.client.module.Category;
import com.rickzz.client.module.Module;
import com.rickzz.client.module.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.hit.HitResult;
import org.lwjgl.glfw.GLFW;

/**
 * Segure o botão esquerdo e ele clica sozinho entre o CPS mínimo e máximo.
 * Segurando a "tecla de quebrar teia" ele segura o ataque (minerar) em vez de clicar,
 * o que quebra teia/blocos normalmente.
 */
public class AutoClickerModule extends Module {
    public final Setting.Num minCps = num("minCps", "CPS mínimo", 8, 1, 20, 1);
    public final Setting.Num maxCps = num("maxCps", "CPS máximo", 12, 1, 20, 1);
    public final Setting.Key webKey = key("webKey", "Tecla: quebrar teia (segurar)", GLFW.GLFW_KEY_V);

    private double accumulator = 0;
    private boolean webHolding = false;

    public AutoClickerModule() {
        super("autoclicker", "AutoClicker", Category.PVP);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (!enabled || mc.player == null) {
            releaseWeb(mc);
            accumulator = 0;
            return;
        }

        // segurando a tecla da teia: mantém o ataque pressionado (minera) e pausa os cliques
        if (mc.currentScreen == null && webKey.isDown(mc)) {
            mc.options.attackKey.setPressed(true);
            webHolding = true;
            accumulator = 0;
            return;
        }
        releaseWeb(mc);

        if (mc.currentScreen != null || !mc.options.attackKey.isPressed()) {
            accumulator = 0;
            return;
        }
        // não spamma clique enquanto você está quebrando bloco
        if (mc.crosshairTarget != null && mc.crosshairTarget.getType() == HitResult.Type.BLOCK) {
            accumulator = 0;
            return;
        }

        double lo = Math.min(minCps.value, maxCps.value);
        double hi = Math.max(minCps.value, maxCps.value);
        double cps = lo + Math.random() * (hi - lo);
        accumulator += cps / 20.0;
        InputUtil.Key key = InputUtil.fromTranslationKey(mc.options.attackKey.getBoundKeyTranslationKey());
        while (accumulator >= 1.0) {
            KeyBinding.onKeyPressed(key);
            accumulator -= 1.0;
        }
    }

    private void releaseWeb(MinecraftClient mc) {
        if (!webHolding) return;
        webHolding = false;
        mc.options.attackKey.setPressed(physicallyDown(mc, mc.options.attackKey));
    }

    private static boolean physicallyDown(MinecraftClient mc, KeyBinding kb) {
        InputUtil.Key k = InputUtil.fromTranslationKey(kb.getBoundKeyTranslationKey());
        long handle = mc.getWindow().getHandle();
        if (k.getCategory() == InputUtil.Type.MOUSE) {
            return GLFW.glfwGetMouseButton(handle, k.getCode()) == GLFW.GLFW_PRESS;
        }
        return InputUtil.isKeyPressed(handle, k.getCode());
    }
}
