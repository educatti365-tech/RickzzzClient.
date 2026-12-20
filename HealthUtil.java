package com.rickzz.client.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardCriterion;
import net.minecraft.scoreboard.ScoreboardObjective;

/** Lê a vida de um jogador. Alguns servidores escondem a vida real e mostram só pelo placar (embaixo do nome / tab). */
public final class HealthUtil {
    private HealthUtil() {}

    public static float health(LivingEntity e, boolean useScoreboard) {
        float hp = e.getHealth();
        if (!useScoreboard || !(e instanceof PlayerEntity)) return hp;
        try {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.world == null) return hp;
            Scoreboard sb = mc.world.getScoreboard();
            ScoreboardObjective obj = sb.getObjectiveForSlot(2);
            if (obj == null || obj.getCriterion() != ScoreboardCriterion.HEALTH) obj = sb.getObjectiveForSlot(0);
            if (obj != null && obj.getCriterion() == ScoreboardCriterion.HEALTH) {
                String name = e.getEntityName();
                if (sb.playerHasObjective(name, obj)) return sb.getPlayerScore(name, obj).getScore();
            }
        } catch (Exception ignored) {
            // se algo der errado, usa a vida normal
        }
        return hp;
    }
}
