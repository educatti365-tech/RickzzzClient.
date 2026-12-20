package com.rickzz.client;

import com.rickzz.client.gui.ClickGuiScreen;
import com.rickzz.client.module.ModuleManager;
import com.rickzz.client.module.impl.BlockOutlineModule;
import com.rickzz.client.module.impl.HealthBarModule;
import com.rickzz.client.module.impl.HitboxModule;
import com.rickzz.client.module.impl.TargetRenderModule;
import com.rickzz.client.render.CosmeticsFeatureRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class RickzzClient implements ClientModInitializer {
    public static KeyBinding openKey;

    @Override
    public void onInitializeClient() {
        ModuleManager.init();

        // Bind para abrir o client (padrão: RIGHT SHIFT). Dá pra mudar em Controles.
        openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.rickzzclient.open",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.rickzzclient"));

        ClientTickEvents.START_CLIENT_TICK.register(mc -> {
            while (openKey.wasPressed()) {
                if (mc.currentScreen == null) mc.setScreen(new ClickGuiScreen());
            }
            ModuleManager.tick(mc);
            CombatTracker.tick(mc);
        });

        HudRenderCallback.EVENT.register((ctx, tickDelta) ->
                ModuleManager.hud(ctx, MinecraftClient.getInstance()));

        // Contorno de bloco customizado
        WorldRenderEvents.BLOCK_OUTLINE.register((worldCtx, outlineCtx) -> {
            BlockOutlineModule m = ModuleManager.get(BlockOutlineModule.class);
            return m == null || m.render(worldCtx, outlineCtx);
        });

        // Hitbox, Target Render e barra de vida (desenhos 3D no mundo)
        WorldRenderEvents.LAST.register(worldCtx -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.world == null || mc.player == null) return;
            HitboxModule hb = ModuleManager.get(HitboxModule.class);
            if (hb != null && hb.enabled) hb.render(worldCtx);
            TargetRenderModule tr = ModuleManager.get(TargetRenderModule.class);
            if (tr != null && tr.enabled) tr.render(worldCtx);
            HealthBarModule hp = ModuleManager.get(HealthBarModule.class);
            if (hp != null && hp.enabled) hp.render(worldCtx);
        });

        // Cosméticos 3D (asas, coroa, chapéu, rabo, luvas e unhas)
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, renderer, helper, context) -> {
            if (renderer instanceof PlayerEntityRenderer playerRenderer) {
                helper.register(new CosmeticsFeatureRenderer(playerRenderer));
            }
        });

        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> ModuleManager.save());
    }
}
