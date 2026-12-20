package com.rickzz.client.render;

import com.rickzz.client.module.ModuleManager;
import com.rickzz.client.module.impl.HudStyleModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.ToolMaterials;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** Espadas 3D feitas de caixas (no lugar do sprite plano do jogo). */
public final class SwordRenderer {
    private static final Identifier WHITE = new Identifier("rickzzclient", "textures/misc/white.png");

    private SwordRenderer() {}

    /** Retorna true se desenhou a espada 3D (e o item normal não deve ser desenhado). */
    public static boolean render(LivingEntity entity, ItemStack stack, ModelTransformationMode mode,
                                 boolean left, MatrixStack m, VertexConsumerProvider vcp, int light) {
        HudStyleModule cfg = ModuleManager.get(HudStyleModule.class);
        if (cfg == null || !cfg.swords3d.value) return false;
        if (!(stack.getItem() instanceof SwordItem sword)) return false;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (entity != mc.player && !cfg.swordOthers.value) return false;

        BakedModel model = mc.getItemRenderer().getModel(stack, mc.world, entity, 0);

        int blade;
        if (cfg.swordColorMode.index == 1) blade = cfg.swordColor.get();
        else blade = materialColor(sword.getMaterial());
        int lightBlade = cfg.swordGlow.value || cfg.swordStyle.index == 3 ? 0xF000F0 : light;

        m.push();
        // mesma posição que o item normal teria na mão
        model.getTransformation().getTransformation(mode).apply(left, m);
        m.translate(-0.5f, -0.5f, -0.5f);
        // centro do sprite 16x16, girado 45° para a lâmina ficar em pé (eixo Y)
        m.translate(0.5f, 0.5f, 0.5f);
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-45f));
        float s = (1f / 16f) * (float) cfg.swordSize.value;
        m.scale(s, s, s);

        VertexConsumer vc = vcp.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE));
        draw(m, vc, light, lightBlade, cfg.swordStyle.index, blade);
        m.pop();
        return true;
    }

    private static int materialColor(ToolMaterial mat) {
        if (mat == ToolMaterials.WOOD) return 0x9C7A45;
        if (mat == ToolMaterials.STONE) return 0x8E8E8E;
        if (mat == ToolMaterials.IRON) return 0xDADADA;
        if (mat == ToolMaterials.GOLD) return 0xFFD83A;
        if (mat == ToolMaterials.DIAMOND) return 0x4AEDD9;
        if (mat == ToolMaterials.NETHERITE) return 0x5A4F66;
        return 0xCCCCCC;
    }

    private static int shade(int rgb, float f) {
        int r = Math.min(255, (int) (((rgb >> 16) & 255) * f));
        int g = Math.min(255, (int) (((rgb >> 8) & 255) * f));
        int b = Math.min(255, (int) ((rgb & 255) * f));
        return (r << 16) | (g << 8) | b;
    }

    /** Unidades em "pixels" (1/16 de bloco). Lâmina para cima (+Y), empunhadura para baixo. */
    private static void draw(MatrixStack m, VertexConsumer vc, int light, int lb, int style, int c) {
        int dark = 0x3A2A20;
        int metal = 0x6B6F78;
        switch (style) {
            case 1 -> { // katana
                box(m, vc, light, -1.3f, -11f, -1.3f, 1.3f, -10f, 1.3f, 0x202020);
                for (int i = 0; i < 4; i++) {
                    box(m, vc, light, -1f, -10f + i * 1.8f, -1f, 1f, -8.4f + i * 1.8f, 1f, i % 2 == 0 ? 0x1E1E24 : 0x32323C);
                }
                box(m, vc, light, -2.4f, -2.8f, -1.7f, 2.4f, -1.8f, 1.7f, 0xC9A227);
                box(m, vc, light, -0.9f, -1.8f, -0.6f, 0.9f, 11f, 0.6f, c);
                box(m, vc, lb, 0.5f, -1.8f, -0.45f, 0.9f, 11f, 0.45f, shade(c, 1.25f));
                box(m, vc, lb, -0.6f, 11f, -0.5f, 0.6f, 12.3f, 0.5f, shade(c, 1.2f));
            }
            case 2 -> { // cristal
                box(m, vc, light, -1.2f, -10f, -1.2f, 1.2f, -9f, 1.2f, 0xC9A227);
                box(m, vc, light, -1f, -9f, -1f, 1f, -4f, 1f, dark);
                box(m, vc, light, -3f, -4f, -1f, 3f, -3f, 1f, 0xC9A227);
                box(m, vc, lb, -1.8f, -3f, -1f, 1.8f, 1.5f, 1f, c);
                box(m, vc, lb, -2.4f, 1.5f, -1.3f, 2.4f, 5f, 1.3f, shade(c, 1.15f));
                box(m, vc, lb, -1.6f, 5f, -1f, 1.6f, 8f, 1f, c);
                box(m, vc, lb, -0.9f, 8f, -0.7f, 0.9f, 10.8f, 0.7f, shade(c, 1.3f));
            }
            case 3 -> { // lâmina de energia
                box(m, vc, light, -1.3f, -10f, -1.3f, 1.3f, -9f, 1.3f, metal);
                box(m, vc, light, -1.1f, -9f, -1.1f, 1.1f, -3.5f, 1.1f, 0x24262C);
                box(m, vc, light, -2.2f, -3.5f, -1.6f, 2.2f, -2.2f, 1.6f, metal);
                box(m, vc, lb, -1.7f, -2.2f, -1.7f, 1.7f, 10.8f, 1.7f, c);
                box(m, vc, lb, -0.7f, -2.2f, -0.7f, 0.7f, 11.2f, 0.7f, 0xFFFFFF);
            }
            case 4 -> { // serrilhada
                box(m, vc, light, -1.3f, -10f, -1.3f, 1.3f, -9f, 1.3f, dark);
                box(m, vc, light, -1f, -9f, -1f, 1f, -3.5f, 1f, 0x2A1A14);
                box(m, vc, light, -4f, -3.5f, -1.3f, 4f, -2.3f, 1.3f, metal);
                box(m, vc, light, -1.3f, -2.3f, -0.8f, 1.3f, 9f, 0.8f, c);
                for (int i = 0; i < 5; i++) {
                    float y = -1.2f + i * 2.3f;
                    box(m, vc, light, 1.3f, y, -0.6f, 2.5f, y + 1.3f, 0.6f, shade(c, 0.9f));
                    box(m, vc, light, -2.5f, y + 1.1f, -0.6f, -1.3f, y + 2.4f, 0.6f, shade(c, 0.9f));
                }
                box(m, vc, lb, -0.8f, 9f, -0.6f, 0.8f, 10.5f, 0.6f, shade(c, 1.2f));
            }
            default -> { // clássica
                box(m, vc, light, -1.5f, -10f, -1.5f, 1.5f, -8.5f, 1.5f, metal);
                box(m, vc, light, -1f, -8.5f, -1f, 1f, -3.5f, 1f, dark);
                box(m, vc, light, -4.5f, -3.5f, -1.3f, 4.5f, -2.2f, 1.3f, metal);
                box(m, vc, lb, -1.5f, -2.2f, -0.8f, 1.5f, 8f, 0.8f, c);
                box(m, vc, lb, -0.5f, -2.2f, -1.2f, 0.5f, 8f, 1.2f, shade(c, 1.15f));
                box(m, vc, lb, -1f, 8f, -0.7f, 1f, 9.5f, 0.7f, c);
                box(m, vc, lb, -0.5f, 9.5f, -0.5f, 0.5f, 10.6f, 0.5f, shade(c, 1.15f));
            }
        }
    }

    // ------------------------------------------------------------ geometria

    private static void box(MatrixStack m, VertexConsumer vc, int light,
                            float x1, float y1, float z1, float x2, float y2, float z2, int rgb) {
        MatrixStack.Entry e = m.peek();
        Matrix4f pm = e.getPositionMatrix();
        Matrix3f nm = e.getNormalMatrix();
        float r = ((rgb >> 16) & 255) / 255f, g = ((rgb >> 8) & 255) / 255f, b = (rgb & 255) / 255f;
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
