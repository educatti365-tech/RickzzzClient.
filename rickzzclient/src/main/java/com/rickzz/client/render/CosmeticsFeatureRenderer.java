package com.rickzz.client.render;

import com.rickzz.client.module.ModuleManager;
import com.rickzz.client.module.impl.CrownModule;
import com.rickzz.client.module.impl.GlovesModule;
import com.rickzz.client.module.impl.HatModule;
import com.rickzz.client.module.impl.NailsModule;
import com.rickzz.client.module.impl.TailModule;
import com.rickzz.client.module.impl.WingsModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * Desenha coroa, asas e rabo no SEU personagem (só você vê).
 * Tudo é feito com caixas coloridas, sem precisar de modelos externos.
 * No espaço do modelo: +Y é pra baixo, +Z é pras costas, 1 unidade = 1 bloco.
 */
public class CosmeticsFeatureRenderer
        extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {

    private static final Identifier WHITE = new Identifier("rickzzclient", "textures/misc/white.png");

    public CosmeticsFeatureRenderer(
            FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> context) {
        super(context);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vcp, int light,
                       AbstractClientPlayerEntity player, float limbAngle, float limbDistance,
                       float tickDelta, float animationProgress, float headYaw, float headPitch) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (player != mc.player || player.isInvisible() || player.isSpectator()) return;

        CrownModule crown = ModuleManager.get(CrownModule.class);
        HatModule hat = ModuleManager.get(HatModule.class);
        WingsModule wings = ModuleManager.get(WingsModule.class);
        TailModule tail = ModuleManager.get(TailModule.class);
        boolean c = crown != null && crown.enabled;
        boolean hh = hat != null && hat.enabled;
        boolean w = wings != null && wings.enabled;
        boolean t = tail != null && tail.enabled;
        boolean hands = handsEnabled();
        if (!c && !hh && !w && !t && !hands) return;

        VertexConsumer vc = vcp.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE));
        PlayerEntityModel<AbstractClientPlayerEntity> model = getContextModel();

        if (c || hh) {
            matrices.push();
            model.head.rotate(matrices);
            if (c) renderCrown(matrices, vc, light, crown);
            if (hh) renderHat(matrices, vc, light, hat);
            matrices.pop();
        }
        if (w || t) {
            matrices.push();
            model.body.rotate(matrices);
            if (w) renderWings(matrices, vc, light, wings, animationProgress);
            if (t) renderTail(matrices, vc, light, tail, animationProgress);
            matrices.pop();
        }
        if (hands) {
            matrices.push();
            model.rightArm.rotate(matrices);
            renderHand(matrices, vc, light, true, animationProgress);
            matrices.pop();
            matrices.push();
            model.leftArm.rotate(matrices);
            renderHand(matrices, vc, light, false, animationProgress);
            matrices.pop();
        }
    }

    private static boolean handsEnabled() {
        GlovesModule g = ModuleManager.get(GlovesModule.class);
        NailsModule n = ModuleManager.get(NailsModule.class);
        return (g != null && g.enabled) || (n != null && n.enabled);
    }

    /** Luvas e unhas na mão em primeira pessoa (chamado pelo mixin do renderer do jogador). */
    public static void renderFirstPersonArm(MatrixStack m, VertexConsumerProvider vcp, int light, ModelPart arm, boolean right) {
        if (!handsEnabled()) return;
        VertexConsumer vc = vcp.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE));
        m.push();
        arm.rotate(m);
        renderHand(m, vc, light, right, System.currentTimeMillis() / 50f);
        m.pop();
    }

    // ------------------------------------------------------------ luvas e unhas

    private static void renderHand(MatrixStack m, VertexConsumer vc, int light, boolean right, float time) {
        float cx = right ? -0.0625f : 0.0625f;
        GlovesModule g = ModuleManager.get(GlovesModule.class);
        if (g != null && g.enabled) {
            int col = g.color.get();
            int cuff = g.cuff.get();
            int lt = light;
            switch (g.effect.index) {
                case 1 -> {
                    col = MathHelper.hsvToRgb(((System.currentTimeMillis() / 12) % 360) / 360f, 0.7f, 1f);
                    cuff = MathHelper.hsvToRgb((((System.currentTimeMillis() / 12) + 120) % 360) / 360f, 0.7f, 1f);
                }
                case 2 -> lt = 0xF000F0;
                case 3 -> col = shade(col, 0.65f + 0.35f * (float) Math.sin(time * 0.3f));
                default -> { }
            }
            box(m, vc, lt, cx - 0.15f, 0.30f, -0.15f, cx + 0.15f, 0.64f, 0.15f, col);
            box(m, vc, lt, cx - 0.165f, 0.30f, -0.165f, cx + 0.165f, 0.37f, 0.165f, cuff);
        }
        NailsModule n = ModuleManager.get(NailsModule.class);
        if (n != null && n.enabled) {
            int col = n.color.get();
            int lt = n.glow.value ? 0xF000F0 : light;
            float len = (float) n.length.value;
            float[] zs = {-0.105f, -0.035f, 0.035f, 0.105f};
            for (float z : zs) {
                box(m, vc, lt, cx - 0.02f, 0.64f, z - 0.02f, cx + 0.02f, 0.64f + len * 0.55f, z + 0.02f, col);
                box(m, vc, lt, cx - 0.01f, 0.64f + len * 0.55f, z - 0.01f, cx + 0.01f, 0.64f + len, z + 0.01f, shade(col, 1.1f));
            }
        }
    }

    // ------------------------------------------------------------ chapéus

    private void renderHat(MatrixStack m, VertexConsumer vc, int light, HatModule h) {
        int c = h.color.get();
        int a = h.accent.get();
        switch (h.style.index) {
            case 0 -> { // cartola
                box(m, vc, light, -0.36f, -0.56f, -0.36f, 0.36f, -0.52f, 0.36f, c);
                box(m, vc, light, -0.22f, -0.84f, -0.22f, 0.22f, -0.56f, 0.22f, c);
                box(m, vc, light, -0.225f, -0.62f, -0.225f, 0.225f, -0.57f, 0.225f, a);
            }
            case 1 -> { // boné
                box(m, vc, light, -0.28f, -0.64f, -0.28f, 0.28f, -0.52f, 0.28f, c);
                box(m, vc, light, -0.03f, -0.67f, -0.03f, 0.03f, -0.64f, 0.03f, a);
                box(m, vc, light, -0.22f, -0.56f, -0.46f, 0.22f, -0.53f, -0.28f, shade(c, 0.8f));
            }
            case 2 -> { // bruxa
                box(m, vc, light, -0.38f, -0.56f, -0.38f, 0.38f, -0.52f, 0.38f, c);
                box(m, vc, light, -0.24f, -0.72f, -0.24f, 0.24f, -0.56f, 0.24f, c);
                box(m, vc, light, -0.17f, -0.86f, -0.17f, 0.17f, -0.72f, 0.17f, c);
                box(m, vc, light, -0.10f, -0.98f, -0.08f, 0.10f, -0.86f, 0.12f, c);
                box(m, vc, light, -0.05f, -1.06f, 0.00f, 0.05f, -0.98f, 0.20f, c);
                box(m, vc, light, -0.245f, -0.64f, -0.245f, 0.245f, -0.58f, 0.245f, a);
            }
            default -> { // gorro
                box(m, vc, light, -0.29f, -0.72f, -0.29f, 0.29f, -0.50f, 0.29f, c);
                box(m, vc, light, -0.30f, -0.58f, -0.30f, 0.30f, -0.51f, 0.30f, a);
                box(m, vc, light, -0.06f, -0.80f, -0.06f, 0.06f, -0.72f, 0.06f, a);
            }
        }
    }

    // ------------------------------------------------------------ coroa

    private void renderCrown(MatrixStack m, VertexConsumer vc, int light, CrownModule c) {
        int col = c.color.get();
        float yTop = -0.66f, yBottom = -0.52f, e = 0.29f, th = 0.03f;

        box(m, vc, light, -e, yTop, -e, e, yBottom, -e + th, col);
        box(m, vc, light, -e, yTop, e - th, e, yBottom, e, col);
        box(m, vc, light, -e, yTop, -e, -e + th, yBottom, e, col);
        box(m, vc, light, e - th, yTop, -e, e, yBottom, e, col);

        float h = c.style.index == 1 ? 0.2f : 0.12f;
        float sw = 0.07f;
        float p = e - 0.035f;
        float[][] spikes = {
                {-p, -p, h + 0.04f}, {p, -p, h + 0.04f}, {-p, p, h + 0.04f}, {p, p, h + 0.04f},
                {0, -p, h}, {0, p, h}, {-p, 0, h}, {p, 0, h}
        };
        for (float[] s : spikes) {
            box(m, vc, light, s[0] - sw / 2, yTop - s[2], s[1] - sw / 2, s[0] + sw / 2, yTop, s[1] + sw / 2, shade(col, 0.95f));
        }
        if (c.jewel.value) {
            box(m, vc, light, -0.035f, -0.64f, -e - 0.012f, 0.035f, -0.57f, -e + 0.02f, 0xE0245E);
        }
    }

    // ------------------------------------------------------------ asas

    private void renderWings(MatrixStack m, VertexConsumer vc, int light, WingsModule w, float time) {
        boolean bat = w.shape.index == 1;
        float sc = (float) w.size.value;
        float flap = w.flap.value ? (float) Math.sin(time * 0.18f * w.speed.value) * 16f : 3f;
        int lt = w.glow.value ? 0xF000F0 : light;
        int base = w.color.get();

        float[] len = bat
                ? new float[]{1.0f, 0.95f, 0.85f, 0.7f, 0.55f}
                : new float[]{0.55f, 0.75f, 0.85f, 0.8f, 0.7f, 0.55f, 0.4f};
        float phi0 = bat ? -45f : -40f;
        float dphi = bat ? 25f : 15f;
        float width = bat ? 0.16f : 0.1f;

        for (int s = -1; s <= 1; s += 2) {
            m.push();
            m.translate(s * 0.1f, 0.14f, 0.14f);
            m.scale(sc, sc, sc);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-s * (28f + flap)));
            for (int i = 0; i < len.length; i++) {
                m.push();
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((phi0 + dphi * i) * s));
                float l = len[i];
                float x1 = s > 0 ? 0f : -l;
                float x2 = s > 0 ? l : 0f;
                box(m, vc, lt, x1, -width / 2, 0f, x2, width / 2, 0.025f, shade(base, 1f - i * 0.04f));
                m.pop();
            }
            m.pop();
        }
    }

    // ------------------------------------------------------------ rabo

    private void renderTail(MatrixStack m, VertexConsumer vc, int light, TailModule t, float time) {
        int style = t.style.index; // 0 raposa, 1 gato, 2 demônio, 3 dragão
        int base = t.color.get();
        int n = (int) t.segments.value;
        float sway = (float) t.sway.value;
        float curl = style == 1 ? 11f : style == 0 ? 7f : style == 2 ? 6f : 5f;

        m.push();
        m.translate(0f, 0.62f, 0.13f);
        m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-22f));
        for (int i = 0; i < n; i++) {
            float f = i / (float) n;
            float thick = switch (style) {
                case 0 -> 0.15f * (1f - Math.abs(f - 0.45f) * 0.9f);
                case 1 -> 0.05f;
                case 2 -> 0.045f;
                default -> 0.12f * (1f - f * 0.7f);
            };
            float len = 0.11f;
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float) Math.sin(time * 0.12f + i * 0.5f) * 6f * sway));
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(curl));
            int col = (style == 0 && i >= n - 2) ? 0xFFFFFF : shade(base, 1f - f * 0.15f);
            box(m, vc, light, -thick / 2, -thick / 2, 0f, thick / 2, thick / 2, len, col);
            if (style == 3) {
                box(m, vc, light, -0.015f, -thick / 2 - 0.04f, 0.02f, 0.015f, -thick / 2, 0.07f, shade(base, 0.6f));
            }
            m.translate(0f, 0f, len - 0.005f);
        }
        if (style == 2) {
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(45f));
            box(m, vc, light, -0.05f, -0.05f, 0f, 0.05f, 0.05f, 0.025f, base);
        }
        m.pop();
    }

    // ------------------------------------------------------------ geometria

    private static int shade(int rgb, float f) {
        int r = Math.min(255, (int) (((rgb >> 16) & 255) * f));
        int g = Math.min(255, (int) (((rgb >> 8) & 255) * f));
        int b = Math.min(255, (int) ((rgb & 255) * f));
        return (r << 16) | (g << 8) | b;
    }

    private static void box(MatrixStack m, VertexConsumer vc, int light,
                            float x1, float y1, float z1, float x2, float y2, float z2, int rgb) {
        MatrixStack.Entry e = m.peek();
        Matrix4f pm = e.getPositionMatrix();
        Matrix3f nm = e.getNormalMatrix();
        float r = ((rgb >> 16) & 255) / 255f;
        float g = ((rgb >> 8) & 255) / 255f;
        float b = (rgb & 255) / 255f;

        quad(vc, pm, nm, light, r, g, b, x1, y1, z1, x2, y1, z1, x2, y2, z1, x1, y2, z1, 0, 0, -1);
        quad(vc, pm, nm, light, r, g, b, x1, y1, z2, x1, y2, z2, x2, y2, z2, x2, y1, z2, 0, 0, 1);
        quad(vc, pm, nm, light, r, g, b, x1, y1, z1, x1, y2, z1, x1, y2, z2, x1, y1, z2, -1, 0, 0);
        quad(vc, pm, nm, light, r, g, b, x2, y1, z1, x2, y1, z2, x2, y2, z2, x2, y2, z1, 1, 0, 0);
        quad(vc, pm, nm, light, r, g, b, x1, y1, z1, x1, y1, z2, x2, y1, z2, x2, y1, z1, 0, -1, 0);
        quad(vc, pm, nm, light, r, g, b, x1, y2, z1, x2, y2, z1, x2, y2, z2, x1, y2, z2, 0, 1, 0);
    }

    private static void quad(VertexConsumer vc, Matrix4f pm, Matrix3f nm, int light, float r, float g, float b,
                             float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz,
                             float nx, float ny, float nz) {
        v(vc, pm, nm, light, r, g, b, ax, ay, az, 0f, 0f, nx, ny, nz);
        v(vc, pm, nm, light, r, g, b, bx, by, bz, 1f, 0f, nx, ny, nz);
        v(vc, pm, nm, light, r, g, b, cx, cy, cz, 1f, 1f, nx, ny, nz);
        v(vc, pm, nm, light, r, g, b, dx, dy, dz, 0f, 1f, nx, ny, nz);
    }

    private static void v(VertexConsumer vc, Matrix4f pm, Matrix3f nm, int light, float r, float g, float b,
                          float x, float y, float z, float u, float vv, float nx, float ny, float nz) {
        vc.vertex(pm, x, y, z).color(r, g, b, 1f).texture(u, vv)
                .overlay(OverlayTexture.DEFAULT_UV).light(light).normal(nm, nx, ny, nz).next();
    }
}
