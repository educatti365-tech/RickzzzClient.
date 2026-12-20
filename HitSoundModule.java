package com.rickzz.client.module.impl;

import com.rickzz.client.module.Category;
import com.rickzz.client.module.Module;
import com.rickzz.client.module.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

import java.util.List;

/** Toca um som limpo toda vez que você acerta alguém. */
public class HitSoundModule extends Module {
    private static final SoundEvent[] SOUNDS = {
            SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP,
            SoundEvents.ENTITY_ARROW_HIT_PLAYER,
            SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME,
            SoundEvents.ENTITY_FIREWORK_ROCKET_TWINKLE,
            SoundEvents.ENTITY_PLAYER_LEVELUP,
            SoundEvents.ENTITY_PLAYER_ATTACK_CRIT,
            SoundEvents.ENTITY_ITEM_PICKUP
    };

    public final Setting.Mode sound = mode("sound", "Som",
            List.of("Ding (XP)", "Hitmarker", "Cristal", "Brilho", "Level Up", "Crítico", "Coleta"), 0);
    public final Setting.Num volume = num("volume", "Volume", 0.8, 0.0, 2.0, 0.05);
    public final Setting.Num pitch = num("pitch", "Tom (agudo/grave)", 1.0, 0.5, 2.0, 0.05);
    public final Setting.Action test = action("Testar som", this::play);

    public HitSoundModule() {
        super("hitsound", "Sons de Hit", Category.PVP);
    }

    public void play() {
        MinecraftClient.getInstance().getSoundManager().play(
                PositionedSoundInstance.master(SOUNDS[sound.index], (float) pitch.value, (float) volume.value));
    }
}
