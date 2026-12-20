package com.rickzz.client.module.impl;

import com.rickzz.client.module.Category;
import com.rickzz.client.module.Module;
import com.rickzz.client.module.Setting;
import com.rickzz.client.render.GuiUtil;
import com.rickzz.client.render.HealthUtil;
import com.rickzz.client.render.UiFonts;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.MathHelper;

import java.util.List;
import java.util.Locale;

/** Cartão do jogador que você está olhando: cabeça, nome, vida, item na mão e distância. */
public class TargetHudModule extends Module {
    public final Setting.Num posX = num("x", "Posição X (%)", 60, 0, 100, 1);
    public final Setting.Num posY = num("y", "Posição Y (%)", 55, 0, 100, 1);
    public final Setting.Num scale = num("scale", "Tamanho", 1.0, 0.5, 2.5, 0.1);
    public final Setting.Bool showFace = bool("face", "Mostrar cabeça (skin)", true);
    public final Setting.Bool showName = bool("name", "Mostrar nome", true);
    public final Setting.Bool showBar = bool("bar", "Mostrar barra de vida", true);
    public final Setting.Bool showNums = bool("nums", "Mostrar números da vida", true);
    public final Setting.Bool showItem = bool("item", "Mostrar item na mão", true);
    public final Setting.Bool showDist = bool("dist", "Mostrar distância", true);
    public final Setting.Num hold = num("hold", "Ficar na tela depois de parar de olhar (s)", 3, 0, 10, 0.5);
    public final Setting.Mode bgMode = mode("bgmode", "Fundo", List.of("Transparente", "Cor fixa", "Cor da vida"), 1);
    public final Setting.Color bgColor = color("bgcolor", "Cor do fundo (fixa)", 0x000000, false);
    public final Setting.Num bgOpacity = num("bgopacity", "Opacidade do fundo (%)", 55, 5, 100, 5);
    public final Setting.Num radius = num("radius", "Arredondado", 4, 0, 8, 1);
    public final Setting.Mode barMode = mode("barmode", "Cor da barra", List.of("Verde → vermelho", "Cor fixa"), 0);
    public final Setting.Color barColor = color("barcolor", "Cor fixa da barra", 0x2ECC40, false);
    public final Setting.Color textColor = color("textcolor", "Cor do texto", 0xFFFFFF, false);
    public final Setting.Bool mobs = bool("mobs", "Incluir mobs", false);

    private LivingEntity shown;
    private long lastSeen;
    private float shownHp = -1f;

    public TargetHudModule() {
        super("targethud", "Target HUD", Category.HUD);
    }

    @Override
    public void onHud(DrawContext ctx, MinecraftClient mc) {
        if (mc.player == null) return;
        long now = System.currentTimeMillis();

        HitResult hr = mc.crosshairTarget;
        if (hr instanceof EntityHitResult ehr && ehr.getEntity() instanceof LivingEntity le
                && (le instanceof PlayerEntity || mobs.value)) {
            if (shown != le) shownHp = -1f;
            shown = le;
            lastSeen = now;
        } else if (shown != null && (now - lastSeen > hold.value * 1000 || shown.isRemoved() || shown.isDead())) {
            shown = null;
        }
        if (shown == null) return;

        LivingEntity t = shown;
        TextRenderer tr = mc.textRenderer;
        float max = Math.max(1f, t.getMaxHealth());
        float hp = MathHelper.clamp(HealthUtil.health(t, true), 0f, max);
        if (shownHp < 0) shownHp = hp;
        shownHp += (hp - shownHp) * 0.15f;
        if (Math.abs(hp - shownHp) < 0.05f) shownHp = hp;
        float frac = MathHelper.clamp(shownHp / max, 0f, 1f);

        int face = showFace.value && t instanceof AbstractClientPlayerEntity ? 30 : 0;
        String name = t.getName().getString();
        String nums = (int) Math.ceil(hp) + "/" + (int) Math.ceil(max);
        String dist = String.format(Locale.ROOT, "%.1f m", mc.player.distanceTo(t));
        ItemStack held = t.getMainHandStack();
        boolean item = showItem.value && !held.isEmpty();

        int barW = 90;
        int colW = barW;
        if (showName.value) colW = Math.max(colW, tr.getWidth(UiFonts.hud(name)) + (item ? 20 : 0));
        int lines = 0;
        int colH = 0;
        if (showName.value) colH += 12;
        if (showBar.value) colH += 12;
        if (showDist.value) colH += 11;
        if (colH == 0 && item) colH = 16;
        int pad = 6;
        int w = pad * 2 + (face > 0 ? face + 6 : 0) + colW;
        int h = pad * 2 + Math.max(face, colH);

        float s = (float) scale.value;
        float x = (float) (posX.value / 100.0 * (ctx.getScaledWindowWidth() - w * s));
        float y = (float) (posY.value / 100.0 * (ctx.getScaledWindowHeight() - h * s));

        int barRgb = barMode.index == 0 ? MathHelper.hsvToRgb(frac * 0.33f, 0.8f, 1f) : barColor.get();
        int bgRgb = bgMode.index == 2 ? MathHelper.hsvToRgb(frac * 0.33f, 0.7f, 0.5f) : bgColor.get();
        int tc = textColor.argb();

        MatrixStack ms = ctx.getMatrices();
        ms.push();
        ms.translate(x, y, 0);
        ms.scale(s, s, 1f);

        if (bgMode.index != 0) GuiUtil.roundRect(ctx, 0, 0, w, h, (int) radius.value, (GuiUtil.alpha(bgOpacity.value) << 24) | bgRgb);

        int cx = pad;
        if (face > 0) {
            AbstractClientPlayerEntity p = (AbstractClientPlayerEntity) t;
            ctx.drawTexture(p.getSkinTexture(), pad, pad, face, face, 8f, 8f, 8, 8, 64, 64);
            ctx.drawTexture(p.getSkinTexture(), pad, pad, face, face, 40f, 8f, 8, 8, 64, 64);
            cx = pad + face + 6;
        }
        int cy = pad;
        if (showName.value) {
            ctx.drawText(tr, UiFonts.hud(name), cx, cy + 1, tc, true);
            if (item) {
                ctx.getMatrices().push();
                ctx.getMatrices().translate(cx + colW - 14, cy - 2, 0);
                ctx.getMatrices().scale(0.8f, 0.8f, 1f);
                ctx.drawItem(held, 0, 0);
                ctx.getMatrices().pop();
            }
            cy += 12;
        } else if (item) {
            ctx.drawItem(held, cx, cy);
            cy += 16;
        }
        if (showBar.value) {
            ctx.fill(cx, cy + 1, cx + barW, cy + 9, 0x66000000);
            ctx.fill(cx, cy + 1, cx + Math.round(barW * frac), cy + 9, 0xFF000000 | barRgb);
            if (showNums.value) ctx.drawText(tr, UiFonts.hud(nums), cx + barW / 2 - tr.getWidth(UiFonts.hud(nums)) / 2, cy + 1, tc, true);
            cy += 12;
        }
        if (showDist.value) ctx.drawText(tr, UiFonts.hud(dist), cx, cy, 0xFFB0B8C4, true);
        ms.pop();
    }
}
