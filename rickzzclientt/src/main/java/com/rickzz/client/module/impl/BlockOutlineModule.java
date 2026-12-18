package com.rickzz.client.module.impl;

import com.rickzz.client.module.Category;
import com.rickzz.client.module.Module;
import com.rickzz.client.module.Setting;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.block.ShapeContext;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.shape.VoxelShape;

/** Troca a cor do contorno do bloco que você está olhando. */
public class BlockOutlineModule extends Module {
    public final Setting.Color color = color("color", "Cor", 0x00E5FF, false);
    public final Setting.Num opacity = num("opacity", "Opacidade (%)", 90, 10, 100, 5);

    public BlockOutlineModule() {
        super("blockoutline", "Contorno de Bloco", Category.OTHER);
    }

    /** Retorna false pra cancelar o contorno padrão do jogo. */
    public boolean render(WorldRenderContext ctx, WorldRenderContext.BlockOutlineContext bo) {
        if (!enabled) return true;

        VoxelShape shape = bo.blockState().getOutlineShape(ctx.world(), bo.blockPos(), ShapeContext.of(bo.entity()));
        int c = color.get();
        final float r = ((c >> 16) & 255) / 255f;
        final float g = ((c >> 8) & 255) / 255f;
        final float b = (c & 255) / 255f;
        final float a = (float) (opacity.value / 100.0);
        final double ox = bo.blockPos().getX() - bo.cameraX();
        final double oy = bo.blockPos().getY() - bo.cameraY();
        final double oz = bo.blockPos().getZ() - bo.cameraZ();
        final MatrixStack.Entry e = ctx.matrixStack().peek();
        final VertexConsumer vc = bo.vertexConsumer();

        shape.forEachEdge((x1, y1, z1, x2, y2, z2) -> {
            float dx = (float) (x2 - x1), dy = (float) (y2 - y1), dz = (float) (z2 - z1);
            float len = MathHelper.sqrt(dx * dx + dy * dy + dz * dz);
            if (len == 0f) len = 1f;
            dx /= len; dy /= len; dz /= len;
            vc.vertex(e.getPositionMatrix(), (float) (x1 + ox), (float) (y1 + oy), (float) (z1 + oz))
                    .color(r, g, b, a).normal(e.getNormalMatrix(), dx, dy, dz).next();
            vc.vertex(e.getPositionMatrix(), (float) (x2 + ox), (float) (y2 + oy), (float) (z2 + oz))
                    .color(r, g, b, a).normal(e.getNormalMatrix(), dx, dy, dz).next();
        });
        return false;
    }
}
