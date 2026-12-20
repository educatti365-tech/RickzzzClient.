package com.rickzz.client.module.impl;

import com.rickzz.client.CombatTracker;
import com.rickzz.client.module.Category;
import com.rickzz.client.module.Module;
import com.rickzz.client.module.Setting;
import com.rickzz.client.render.Draw3D;
import com.rickzz.client.render.HealthUtil;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Barra de vida estilo Undertale (amarelo sobre vermelho) em cima da cabeça do inimigo. */
public class HealthBarModule extends Module {
    public final Setting.Mode show = mode("show", "Mostrar em", List.of("Só no alvo", "Todos os jogadores"), 0);
    public final Setting.Num width = num("w", "Largura", 1.0, 0.4, 2.5, 0.05);
    public final Setting.Num height = num("h", "Altura", 0.12, 0.04, 0.4, 0.01);
    public final Setting.Num offset = num("offset", "Altura acima da cabeça", 0.35, 0.0, 1.5, 0.05);
    public final Setting.Color fill = color("fill", "Cor da vida", 0xFFDC00, false);
    public final Setting.Color back = color("back", "Cor do fundo da barra", 0xFF4136, false);
    public final Setting.Bool outline = bool("outline", "Contorno preto", true);
    public final Setting.Num outlineSize = num("outlinesize", "Grossura do contorno", 0.02, 0.005, 0.06, 0.005);
    public final Setting.Bool showNumber = bool("number", "Mostrar o número da vida", true);
    public final Setting.Mode numberFormat = mode("numfmt", "Formato do número", List.of("18/20", "18", "18.5"), 0);
    public final Setting.Color numberColor = color("numcolor", "Cor do número", 0xFFFFFF, false);
    public final Setting.Num numberSize = num("numsize", "Tamanho do número", 1.0, 0.5, 2.5, 0.1);
    public final Setting.Bool useBoard = bool("board", "Ler a vida do placar do servidor", true);
    public final Setting.Bool smooth = bool("smooth", "Animação suave", true);
    public final Setting.Num range = num("range", "Distância máxima", 32, 8, 96, 4);

    private final Map<Integer, Float> shown = new HashMap<>();

    public HealthBarModule() {
        super("healthbar", "Barra de Vida (Undertale)", Category.PVP);
    }

    private String number(float hp, float max) {
        return switch (numberFormat.index) {
            case 1 -> String.valueOf((int) Math.ceil(hp));
            case 2 -> String.format(Locale.ROOT, "%.1f", hp);
            default -> (int) Math.ceil(hp) + "/" + (int) Math.ceil(max);
        };
    }

    public void render(WorldRenderContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!enabled || mc.world == null || mc.player == null) return;

        List<LivingEntity> list = new ArrayList<>();
        if (show.index == 0) {
            LivingEntity t = CombatTracker.displayTarget(mc);
            if (t instanceof PlayerEntity && t != mc.player) list.add(t);
        } else {
            for (PlayerEntity p : mc.world.getPlayers()) {
                if (p != mc.player && !p.isInvisible() && p.squaredDistanceTo(mc.player) < range.value * range.value) list.add(p);
            }
        }
        if (list.isEmpty()) return;
        if (shown.size() > 200) shown.clear();

        float td = ctx.tickDelta();
        List<Object[]> labels = new ArrayList<>();

        Draw3D.begin(ctx, true);
        for (LivingEntity e : list) {
            float max = Math.max(1f, e.getMaxHealth());
            float hp = MathHelper.clamp(HealthUtil.health(e, useBoard.value), 0f, max);
            float cur = shown.getOrDefault(e.getId(), hp);
            cur = smooth.value ? cur + (hp - cur) * 0.12f : hp;
            if (Math.abs(hp - cur) < 0.05f) cur = hp;
            shown.put(e.getId(), cur);

            float frac = MathHelper.clamp(cur / max, 0f, 1f);
            Vec3d c = e.getLerpedPos(td).add(0, e.getHeight() + offset.value, 0);
            double w = width.value, h = height.value;

            if (outline.value) {
                double o = outlineSize.value;
                Draw3D.billRect(c, -w / 2 - o, -h / 2 - o, w / 2 + o, h / 2 + o, 0xFF000000);
            }
            Vec3d cBack = c.subtract(Draw3D.forward.multiply(0.002));
            Draw3D.billRect(cBack, -w / 2, -h / 2, w / 2, h / 2, back.argb());
            Vec3d cFill = c.subtract(Draw3D.forward.multiply(0.004));
            Draw3D.billRect(cFill, -w / 2, -h / 2, -w / 2 + w * frac, h / 2, fill.argb());

            if (showNumber.value) {
                labels.add(new Object[]{c.add(0, h / 2 + 0.12, 0), number(hp, max)});
            }
        }
        Draw3D.end();

        // números em cima das barras (texto virado para a câmera)
        if (!labels.isEmpty()) {
            TextRenderer tr = mc.textRenderer;
            Vec3d cam = ctx.camera().getPos();
            MatrixStack ms = ctx.matrixStack();
            VertexConsumerProvider.Immediate imm = VertexConsumerProvider.immediate(Tessellator.getInstance().getBuffer());
            float s = 0.025f * (float) numberSize.value;
            for (Object[] l : labels) {
                Vec3d p = (Vec3d) l[0];
                String txt = (String) l[1];
                ms.push();
                ms.translate(p.x - cam.x, p.y - cam.y, p.z - cam.z);
                ms.multiply(ctx.camera().getRotation());
                ms.scale(-s, -s, s);
                tr.draw(txt, -tr.getWidth(txt) / 2f, -8f, numberColor.argb(), true, ms.peek().getPositionMatrix(),
                        imm, TextRenderer.TextLayerType.NORMAL, 0, 0xF000F0);
                ms.pop();
            }
            imm.draw();
        }
    }
}
