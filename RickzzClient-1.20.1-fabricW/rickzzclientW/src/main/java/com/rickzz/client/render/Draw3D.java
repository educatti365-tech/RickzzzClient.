package com.rickzz.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** Desenho 3D simples no mundo (caixas, linhas e retângulos coloridos). */
public final class Draw3D {
    public static Vec3d right = new Vec3d(1, 0, 0);
    public static Vec3d up = new Vec3d(0, 1, 0);
    public static Vec3d forward = new Vec3d(0, 0, 1);

    private static BufferBuilder bb;
    private static Matrix4f pose;
    private static Vec3d cam = Vec3d.ZERO;

    private Draw3D() {}

    public static Vec3d camPos() { return cam; }

    public static void begin(WorldRenderContext ctx, boolean depthTest) {
        pose = ctx.matrixStack().peek().getPositionMatrix();
        Camera camera = ctx.camera();
        cam = camera.getPos();

        float yaw = camera.getYaw() * 0.017453292f;
        float pitch = camera.getPitch() * 0.017453292f;
        forward = new Vec3d(-Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch));
        right = new Vec3d(-Math.cos(yaw), 0, -Math.sin(yaw));
        up = right.crossProduct(forward);

        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);
        if (depthTest) RenderSystem.enableDepthTest();
        else RenderSystem.disableDepthTest();

        bb = Tessellator.getInstance().getBuffer();
        bb.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
    }

    public static void end() {
        BufferRenderer.drawWithGlobalProgram(bb.end());
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    public static int argb(int rgb, double alpha01) {
        int a = Math.max(0, Math.min(255, (int) Math.round(alpha01 * 255)));
        return (a << 24) | (rgb & 0xFFFFFF);
    }

    private static void v(double x, double y, double z, int argb) {
        bb.vertex(pose, (float) (x - cam.x), (float) (y - cam.y), (float) (z - cam.z))
                .color((argb >> 16) & 255, (argb >> 8) & 255, argb & 255, (argb >>> 24) & 255)
                .next();
    }

    public static void quad(Vec3d a, Vec3d b, Vec3d c, Vec3d d, int argb) {
        v(a.x, a.y, a.z, argb);
        v(b.x, b.y, b.z, argb);
        v(c.x, c.y, c.z, argb);
        v(d.x, d.y, d.z, argb);
    }

    /** Caixa maciça (6 faces). */
    public static void box(double x1, double y1, double z1, double x2, double y2, double z2, int argb) {
        quad(new Vec3d(x1, y1, z1), new Vec3d(x2, y1, z1), new Vec3d(x2, y2, z1), new Vec3d(x1, y2, z1), argb);
        quad(new Vec3d(x1, y1, z2), new Vec3d(x1, y2, z2), new Vec3d(x2, y2, z2), new Vec3d(x2, y1, z2), argb);
        quad(new Vec3d(x1, y1, z1), new Vec3d(x1, y2, z1), new Vec3d(x1, y2, z2), new Vec3d(x1, y1, z2), argb);
        quad(new Vec3d(x2, y1, z1), new Vec3d(x2, y1, z2), new Vec3d(x2, y2, z2), new Vec3d(x2, y2, z1), argb);
        quad(new Vec3d(x1, y1, z1), new Vec3d(x1, y1, z2), new Vec3d(x2, y1, z2), new Vec3d(x2, y1, z1), argb);
        quad(new Vec3d(x1, y2, z1), new Vec3d(x2, y2, z1), new Vec3d(x2, y2, z2), new Vec3d(x1, y2, z2), argb);
    }

    public static void box(Box b, int argb) {
        box(b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ, argb);
    }

    /** Só as 12 arestas da caixa, com a grossura {@code t} (em blocos). */
    public static void edges(Box b, double t, int argb) {
        double h = t / 2;
        double[] xs = {b.minX, b.maxX}, ys = {b.minY, b.maxY}, zs = {b.minZ, b.maxZ};
        for (double y : ys) for (double z : zs) box(b.minX - h, y - h, z - h, b.maxX + h, y + h, z + h, argb);
        for (double x : xs) for (double z : zs) box(x - h, b.minY - h, z - h, x + h, b.maxY + h, z + h, argb);
        for (double x : xs) for (double y : ys) box(x - h, y - h, b.minZ - h, x + h, y + h, b.maxZ + h, argb);
    }

    /** Linha virada para a câmera, com largura {@code width} (em blocos). */
    public static void line(Vec3d a, Vec3d b, double width, int argb) {
        Vec3d dir = b.subtract(a);
        Vec3d off = dir.crossProduct(forward);
        if (off.lengthSquared() < 1.0E-10) return;
        off = off.normalize().multiply(width / 2);
        quad(a.add(off), a.subtract(off), b.subtract(off), b.add(off), argb);
    }

    /** Retângulo virado para a câmera, no plano (direita, cima) a partir de {@code c}. */
    public static void billRect(Vec3d c, double x1, double y1, double x2, double y2, int argb) {
        Vec3d a = c.add(right.multiply(x1)).add(up.multiply(y1));
        Vec3d b = c.add(right.multiply(x2)).add(up.multiply(y1));
        Vec3d d = c.add(right.multiply(x2)).add(up.multiply(y2));
        Vec3d e = c.add(right.multiply(x1)).add(up.multiply(y2));
        quad(a, b, d, e, argb);
    }
}
