package com.rickzz.client.module.impl;

import com.rickzz.client.module.Category;
import com.rickzz.client.module.HudModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;

public class PingModule extends HudModule {
    public PingModule() {
        super("ping", "Ping", Category.HUD, 1, 14);
    }

    @Override
    protected String text(MinecraftClient mc) {
        ClientPlayNetworkHandler handler = mc.getNetworkHandler();
        if (handler == null) return null;
        PlayerListEntry entry = handler.getPlayerListEntry(mc.player.getUuid());
        int ping = entry == null ? 0 : entry.getLatency();
        return "Ping: " + ping + " ms";
    }
}
