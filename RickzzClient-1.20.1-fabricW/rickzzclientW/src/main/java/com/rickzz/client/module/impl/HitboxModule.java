package com.rickzz.client.module.impl;

import com.rickzz.client.module.Category;
import com.rickzz.client.module.Module;
import com.rickzz.client.module.Setting;
import com.rickzz.client.render.Draw3D;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.List;

/** Hitbox própria: linha com cor e grossura, e a caixa inteira preenchida (opcional). É só visual. */
public class HitboxModule extends Module {
    public final Setting.Mode scope = mode("scope", "Mostrar em", List.of("Jogadores", "Todos os seres vivos"), 0);
    public final Setting.Bool outline = bool("outline", "Linhas (contorno)", true);
    public final Setting.Color lineColor = color("line", "Cor da linha", 0x00E5FF, false);
    public final Setting.Num thickness = num("thick", "Grossura da linha", 2, 1, 10, 1);
    public final Setting.Bool fill = bool("fill", "Pintar a hitbox inteira", false);
    public final Setting.Color fillColor = color("fillcolor", "Cor do preenchimento", 0x00E5FF, false);
    public final Setting.Num fillOpacity = num("fillopacity", "Opacidade do preenchimento (%)", 25, 5, 80, 5);

    public HitboxModule() {
        super("hitbox", "Hitbox", Category.PVP);
    }

    public void render(WorldRenderContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!enabled || mc.world == null || mc.player == null) return;
        float td = ctx.tickDelta();

        Draw3D.begin(ctx, true);
        for (Entity e : mc.world.getEntities()) {
            boolean player = e instanceof PlayerEntity;
            if (!player && !(scope.index == 1 && e instanceof LivingEntity)) continue;
            if (e == mc.player && mc.options.getPerspective().isFirstPerson()) continue;
            if (e.squaredDistanceTo(mc.player) > 4096) continue;

            Vec3d shift = e.getLerpedPos(td).subtract(e.getPos());
            Box b = e.getBoundingBox().offset(shift);
            if (fill.value) Draw3D.box(b, Draw3D.argb(fillColor.get(), fillOpacity.value / 100.0));
            if (outline.value) Draw3D.edges(b, thickness.value * 0.004, Draw3D.argb(lineColor.get(), 1.0));
        }
        Draw3D.end();
    }
}
