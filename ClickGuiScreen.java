package com.rickzz.client.gui;

import com.rickzz.client.RickzzClient;
import com.rickzz.client.module.Category;
import com.rickzz.client.module.Module;
import com.rickzz.client.module.ModuleInfo;
import com.rickzz.client.module.ModuleManager;
import com.rickzz.client.module.Setting;
import com.rickzz.client.module.impl.HudStyleModule;
import com.rickzz.client.render.GuiUtil;
import com.rickzz.client.render.UiFonts;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.joml.Quaternionf;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class ClickGuiScreen extends Screen {
    private static final String[] BG_FILES = {"background", "bg_ink", "bg_tree", "bg_galaxy", "bg_anime"};
    private static final int[][] BG_DIM = {{735, 490}, {1024, 473}, {1024, 471}, {1024, 576}, {736, 414}};
    private static final Identifier[] BG_TEX = new Identifier[BG_FILES.length];

    static {
        for (int i = 0; i < BG_FILES.length; i++) {
            BG_TEX[i] = new Identifier("rickzzclient", "textures/gui/" + BG_FILES[i] + ".png");
        }
    }

    private static final int CYAN = 0xFF00E5FF;
    private static final int GREEN = 0xFF2ECC40;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int MUTED = 0xFF9AA4B2;
    private static final int PANEL2 = 0xB0171A22;
    private static final int SIDE = 0xB00D0F14;
    private static final int LINE = 0xFF2A303C;

    private static final int SIDEBAR_W = 104;
    private static final int TOP_H = 30;
    private static final int CW = 170;
    private static final int PREVIEW_W = 150;

    private static Category lastCategory = Category.PVP;

    private Category current = lastCategory;
    private Module selected = null;
    private String query = "";
    private boolean searchFocused = false;
    private Setting.Key listening = null;
    private Setting.Text editing = null;
    private float scroll = 0;
    private int contentHeight = 0, viewTop = 0, viewBottom = 0;
    private boolean clipMode = false;

    private float previewAngle = 0;
    private boolean previewAuto = true;
    private boolean previewDrag = false;
    private int prevX, prevY, prevW, prevH;

    private final List<Hit> hits = new ArrayList<>();
    private Hit dragging = null;

    public ClickGuiScreen() {
        super(Text.literal("Rickzz Client"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    // ------------------------------------------------------------ texto (fonte limpa)

    private static Text t(String s) {
        return UiFonts.menu(s);
    }

    private int tw(String s) {
        return textRenderer.getWidth(t(s));
    }

    private void txt(DrawContext ctx, String s, int x, int y, int color) {
        ctx.drawText(textRenderer, t(s), x, y, color, false);
    }

    private String fit(String s, int maxW) {
        if (tw(s) <= maxW) return s;
        String r = s;
        while (r.length() > 1 && tw(r + "…") > maxW) r = r.substring(0, r.length() - 1);
        return r + "…";
    }

    // ------------------------------------------------------------ render

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        hits.clear();
        clipMode = false;
        prevW = 0;

        // o mundo continua visível atrás; só escurece um pouco
        ctx.fill(0, 0, width, height, 0x55000000);

        int ww = Math.min(width - 24, 580);
        int wh = Math.min(height - 24, 340);
        int wx = (width - ww) / 2;
        int wy = (height - wh) / 2;
        HudStyleModule style = ModuleManager.get(HudStyleModule.class);
        int panelAlpha = style == null ? 216 : GuiUtil.alpha(style.panelOpacity.value);
        GuiUtil.roundRect(ctx, wx, wy, ww, wh, 6, (panelAlpha << 24) | 0x101218);

        // foto de fundo escolhida (em "HUD" dentro de OUTROS)
        int bgi = style == null ? 0 : style.background.index;
        if (bgi < BG_TEX.length) {
            int tw = BG_DIM[bgi][0], th = BG_DIM[bgi][1];
            float sc = Math.max((float) ww / tw, (float) wh / th);
            int rw = Math.min(tw, Math.round(ww / sc));
            int rh = Math.min(th, Math.round(wh / sc));
            float u = (tw - rw) / 2f;
            float v = (th - rh) / 2f;
            float op = style == null ? 0.4f : (float) (style.photoOpacity.value / 100.0);
            ctx.setShaderColor(1f, 1f, 1f, op);
            ctx.drawTexture(BG_TEX[bgi], wx, wy, ww, wh, u, v, rw, rh, tw, th);
            ctx.setShaderColor(1f, 1f, 1f, 1f);
        }
        GuiUtil.roundRing(ctx, wx, wy, ww, wh, 6, 1, LINE);

        // topo: título no meio + busca
        ctx.fill(wx + 6, wy + TOP_H, wx + ww - 6, wy + TOP_H + 1, LINE);
        MatrixStack ms = ctx.getMatrices();
        ms.push();
        ms.translate(wx + ww / 2f, wy + 8, 0);
        ms.scale(1.5f, 1.5f, 1f);
        ctx.drawCenteredTextWithShadow(textRenderer, t("Rickzz Client").copy().formatted(Formatting.BOLD), 0, 0, CYAN);
        ms.pop();

        int sbw = 110, sbx = wx + ww - sbw - 10, sby = wy + 7;
        GuiUtil.roundRect(ctx, sbx, sby, sbw, 16, 5, PANEL2);
        GuiUtil.roundRing(ctx, sbx, sby, sbw, 16, 5, 1, searchFocused ? CYAN : LINE);
        boolean blink = (System.currentTimeMillis() / 500) % 2 == 0;
        String shown = query.isEmpty() && !searchFocused ? "Buscar..." : query + (searchFocused && blink ? "|" : "");
        txt(ctx, fit(shown, sbw - 10), sbx + 6, sby + 4, query.isEmpty() ? MUTED : WHITE);
        hits.add(new Hit(sbx, sby, sbw, 16, () -> searchFocused = true, null, false));

        // barra lateral
        int sx = wx + 1, sy = wy + TOP_H + 2;
        ctx.fill(sx + SIDEBAR_W, sy + 2, sx + SIDEBAR_W + 1, wy + wh - 8, LINE);
        int ty = sy + 8;
        for (Category c : Category.values()) {
            boolean sel = query.isEmpty() && c == current;
            if (sel) {
                GuiUtil.roundRect(ctx, sx + 8, ty, SIDEBAR_W - 16, 22, 5, 0x3300E5FF);
                ctx.fill(sx + 8, ty + 5, sx + 10, ty + 17, CYAN);
            }
            txt(ctx, c.label, sx + 20, ty + 7, sel ? CYAN : MUTED);
            hits.add(new Hit(sx + 8, ty, SIDEBAR_W - 16, 22, () -> {
                current = c;
                lastCategory = c;
                selected = null;
                query = "";
                searchFocused = false;
                scroll = 0;
            }, null, false));
            ty += 26;
        }
        txt(ctx, "v1.2 · 1.20.1", sx + 12, wy + wh - 16, 0xFF5B6472);

        // conteúdo (com rolagem)
        boolean preview = query.isEmpty()
                ? (selected != null ? selected.category == Category.COSMETICS : current == Category.COSMETICS)
                : (selected != null && selected.category == Category.COSMETICS);
        int cx = wx + SIDEBAR_W + 12;
        int cy = wy + TOP_H + 8;
        int cwid = ww - SIDEBAR_W - 24 - (preview ? PREVIEW_W + 8 : 0);
        int chgt = wh - TOP_H - 16;
        viewTop = cy;
        viewBottom = cy + chgt;

        scroll = MathHelper.clamp(scroll, 0, Math.max(0, contentHeight - chgt));
        ctx.enableScissor(cx - 2, viewTop, cx + cwid + 2, viewBottom);
        clipMode = true;
        int y = cy - (int) scroll;
        if (selected == null) y = renderList(ctx, cx, y, cwid);
        else y = renderSettings(ctx, cx, y, cwid);
        contentHeight = y + (int) scroll - cy;
        clipMode = false;
        ctx.disableScissor();

        if (contentHeight > chgt) {
            int barH = Math.max(14, chgt * chgt / contentHeight);
            int barY = viewTop + (int) ((chgt - barH) * (scroll / (contentHeight - chgt)));
            ctx.fill(cx + cwid + 3, barY, cx + cwid + 5, barY + barH, 0x8800E5FF);
        }

        if (preview) renderPreview(ctx, cx + cwid + 8, cy, PREVIEW_W, chgt);

        super.render(ctx, mx, my, delta);
    }

    /** Como você fica com os cosméticos ligados (grande, gira e dá pra arrastar). */
    private void renderPreview(DrawContext ctx, int x, int y, int w, int h) {
        prevX = x; prevY = y; prevW = w; prevH = h;
        GuiUtil.roundRect(ctx, x, y, w, h, 6, PANEL2);
        GuiUtil.roundRing(ctx, x, y, w, h, 6, 1, LINE);
        txt(ctx, "Prévia", x + 10, y + 8, CYAN);

        int bw = (w - 20 - 8) / 3;
        int by = y + 22;
        button(ctx, x + 10, by, bw, 15, "Frente", 0x44000000, 0xFF6B7280, () -> {
            previewAuto = false;
            previewAngle = 0;
        });
        button(ctx, x + 10 + bw + 4, by, bw, 15, "Costas", 0x44000000, 0xFF6B7280, () -> {
            previewAuto = false;
            previewAngle = 180;
        });
        button(ctx, x + 10 + 2 * (bw + 4), by, bw, 15, previewAuto ? "Parar" : "Girar", 0x44000000, 0xFF6B7280,
                () -> previewAuto = !previewAuto);

        int cxm = x + w / 2;
        int feet = y + h - 48;
        // luz de fundo e chão do palco
        GuiUtil.roundRect(ctx, x + 12, y + 44, w - 24, Math.max(10, h - 96), 16, 0x0C00E5FF);
        GuiUtil.roundRect(ctx, x + 28, y + 62, w - 56, Math.max(10, h - 132), 14, 0x0E00E5FF);
        GuiUtil.roundRect(ctx, cxm - 48, feet - 3, 96, 10, 5, 0x66000000);
        GuiUtil.roundRing(ctx, cxm - 48, feet - 3, 96, 10, 5, 1, 0x7700E5FF);

        if (client != null && client.player != null) {
            var p = client.player;
            float ang = previewAuto ? (System.currentTimeMillis() / 18 % 360) : previewAngle;
            if (previewAuto) previewAngle = ang;
            int avail = feet - (y + 48);
            int size = Math.max(20, Math.min(78, (int) (avail / 1.95)));

            float bodyYaw = p.bodyYaw, yaw = p.getYaw(), pitch = p.getPitch();
            float prevHead = p.prevHeadYaw, head = p.headYaw;
            p.bodyYaw = 180f;
            p.setYaw(180f);
            p.setPitch(0f);
            p.headYaw = 180f;
            p.prevHeadYaw = 180f;
            Quaternionf q = new Quaternionf().rotateZ((float) Math.PI).rotateY((float) Math.toRadians(ang));
            InventoryScreen.drawEntity(ctx, cxm, feet, size, q, null, p);
            p.bodyYaw = bodyYaw;
            p.setYaw(yaw);
            p.setPitch(pitch);
            p.prevHeadYaw = prevHead;
            p.headYaw = head;
        }

        // lista do que está equipado
        List<String> eq = new ArrayList<>();
        for (Module m : ModuleManager.byCategory(Category.COSMETICS)) if (m.enabled) eq.add(m.name);
        txt(ctx, "Equipado (" + eq.size() + ")", x + 10, y + h - 30, MUTED);
        txt(ctx, fit(eq.isEmpty() ? "nada ainda" : String.join(" · ", eq), w - 20), x + 10, y + h - 18,
                eq.isEmpty() ? MUTED : WHITE);
        txt(ctx, "arraste para girar", x + w / 2 - tw("arraste para girar") / 2, y + 41, 0xFF5B6472);
    }

    private int renderList(DrawContext ctx, int cx, int y, int cwid) {
        List<Module> list = query.isEmpty() ? ModuleManager.byCategory(current) : ModuleManager.search(query);
        if (list.isEmpty()) {
            txt(ctx, "Nada encontrado.", cx + 4, y + 6, MUTED);
            return y + 24;
        }
        for (Module m : list) {
            GuiUtil.roundRect(ctx, cx, y, cwid, 38, 5, PANEL2);
            ctx.drawItem(ModuleInfo.icon(m.id), cx + 9, y + 11);
            int bx = cx + cwid - 8 - 52;
            int textMax = bx - 12 - (m.alwaysOn ? 0 : 34) - (cx + 34) - 6;
            txt(ctx, fit(m.name, textMax), cx + 34, y + 9, WHITE);
            txt(ctx, fit(ModuleInfo.desc(m.id), textMax), cx + 34, y + 22, MUTED);
            hits.add(new Hit(cx, y, cwid, 38, () -> {
                selected = m;
                scroll = 0;
            }, null, clipMode));

            button(ctx, bx, y + 11, 52, 16, "CONFIG", 0x44000000, 0xFF6B7280, () -> {
                selected = m;
                scroll = 0;
            });
            if (!m.alwaysOn) toggle(ctx, bx - 12 - 34, y + 11, m.enabled, m::toggle);
            y += 44;
        }
        return y;
    }

    private int renderSettings(DrawContext ctx, int cx, int y, int cwid) {
        button(ctx, cx, y, 64, 18, "< VOLTAR", 0x44000000, 0xFF6B7280, () -> {
            selected = null;
            scroll = 0;
        });
        ctx.drawItem(ModuleInfo.icon(selected.id), cx + 72, y + 1);
        txt(ctx, selected.name, cx + 92, y + 5, CYAN);
        final Module sm = selected;
        if (!sm.alwaysOn) toggle(ctx, cx + cwid - 34 - 4, y + 1, sm.enabled, sm::toggle);
        y += 24;
        txt(ctx, fit(ModuleInfo.desc(selected.id), cwid - 8), cx + 4, y, MUTED);
        y += 14;
        ctx.fill(cx, y, cx + cwid, y + 1, LINE);
        y += 8;

        if (selected.settings.isEmpty()) {
            txt(ctx, "Esse item não tem opções extras.", cx + 4, y + 4, MUTED);
            return y + 24;
        }

        for (Setting s : selected.settings) {
            int cxr = cx + cwid - CW - 4;
            if (!(s instanceof Setting.Action)) {
                String label = s.label;
                if (s instanceof Setting.Num sn) label += ": " + sn.display();
                txt(ctx, fit(label, cxr - cx - 10), cx + 4, y + 7, WHITE);
            }

            if (s instanceof Setting.Bool b) {
                toggle(ctx, cx + cwid - 34 - 4, y + 4, b.value, () -> b.value = !b.value);
            } else if (s instanceof Setting.Mode md) {
                button(ctx, cxr, y + 2, CW, 18, md.current(), 0x66000000, CYAN, md::next);
            } else if (s instanceof Setting.Num n) {
                slider(ctx, cxr, y + 2, CW, 18, n);
            } else if (s instanceof Setting.Color col) {
                swatches(ctx, cxr, y + 4, col);
            } else if (s instanceof Setting.Key k) {
                String label = listening == k ? "Pressione uma tecla..." : k.name();
                button(ctx, cxr, y + 2, CW, 18, label, 0x66000000, listening == k ? GREEN : CYAN, () -> {
                    listening = k;
                    editing = null;
                });
            } else if (s instanceof Setting.Text tx) {
                boolean on = editing == tx;
                boolean blink = (System.currentTimeMillis() / 500) % 2 == 0;
                String label = tx.value + (on && blink ? "|" : "");
                button(ctx, cxr, y + 2, CW, 18, fit(label, CW - 10), 0x66000000, on ? GREEN : CYAN, () -> {
                    editing = tx;
                    listening = null;
                });
            } else if (s instanceof Setting.Action a) {
                button(ctx, cxr, y + 2, CW, 18, a.label, 0x66000000, CYAN, a.run);
            }
            y += 26;
        }
        return y;
    }

    // ------------------------------------------------------------ widgets

    private void button(DrawContext ctx, int x, int y, int w, int h, String label, int fill, int border, Runnable click) {
        GuiUtil.roundRect(ctx, x, y, w, h, 4, fill);
        GuiUtil.roundRing(ctx, x, y, w, h, 4, 1, border);
        ctx.drawCenteredTextWithShadow(textRenderer, t(label), x + w / 2, y + (h - 8) / 2, WHITE);
        hits.add(new Hit(x, y, w, h, click, null, clipMode));
    }

    /** Verde quando ligado, transparente (só a borda) quando desligado. */
    private void toggle(DrawContext ctx, int x, int y, boolean on, Runnable click) {
        if (on) GuiUtil.roundRect(ctx, x, y, 34, 16, 8, GREEN);
        else GuiUtil.roundRing(ctx, x, y, 34, 16, 8, 1, 0xAAFFFFFF);
        int kx = on ? x + 34 - 14 : x + 2;
        GuiUtil.roundRect(ctx, kx, y + 2, 12, 12, 6, WHITE);
        hits.add(new Hit(x, y, 34, 16, click, null, clipMode));
    }

    private void slider(DrawContext ctx, int x, int y, int w, int h, Setting.Num n) {
        int ty = y + h / 2 - 2;
        GuiUtil.roundRect(ctx, x, ty, w, 4, 2, 0x44FFFFFF);
        double pct = (n.value - n.min) / (n.max - n.min);
        int kx = (int) (x + pct * w);
        if (kx > x) GuiUtil.roundRect(ctx, x, ty, kx - x, 4, 2, CYAN);
        GuiUtil.roundRect(ctx, kx - 3, y + 3, 7, h - 6, 3, WHITE);
        hits.add(new Hit(x, y, w, h, null, n, clipMode));
    }

    private void swatches(DrawContext ctx, int x, int y, Setting.Color col) {
        int[] pal = Setting.Color.PALETTE;
        for (int i = 0; i < pal.length; i++) {
            int sx = x + i * 17;
            int c = pal[i];
            GuiUtil.roundRect(ctx, sx, y, 13, 13, 3, 0xFF000000 | c);
            boolean sel = !col.rainbow && (col.rgb & 0xFFFFFF) == c;
            GuiUtil.roundRing(ctx, sx - 1, y - 1, 15, 15, 4, 1, sel ? WHITE : 0x44FFFFFF);
            hits.add(new Hit(sx, y, 13, 13, () -> {
                col.rgb = c;
                col.rainbow = false;
            }, null, clipMode));
        }
        int rx = x + pal.length * 17;
        int[] rb = {0xFF4136, 0xFFDC00, 0x2ECC40, 0x3B82F6};
        for (int i = 0; i < 4; i++) ctx.fill(rx + i * 3 + (i == 3 ? 1 : 0), y, rx + i * 3 + 4, y + 13, 0xFF000000 | rb[i]);
        GuiUtil.roundRing(ctx, rx - 1, y - 1, 15, 15, 4, 1, col.rainbow ? WHITE : 0x44FFFFFF);
        hits.add(new Hit(rx, y, 13, 13, () -> col.rainbow = true, null, clipMode));
    }

    // ------------------------------------------------------------ input

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        searchFocused = false;
        editing = null;
        if (button == 0) {
            for (int i = hits.size() - 1; i >= 0; i--) {
                Hit h = hits.get(i);
                if (!h.contains(mx, my)) continue;
                if (h.clip && (my < viewTop || my > viewBottom)) continue;
                if (h.slider != null) {
                    dragging = h;
                    h.applySlider(mx);
                } else if (h.click != null) {
                    h.click.run();
                }
                return true;
            }
        }
        if (button == 0 && mx >= prevX && mx <= prevX + prevW && my >= prevY && my <= prevY + prevH && prevW > 0) {
            previewDrag = true;
            previewAuto = false;
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging != null) {
            dragging.applySlider(mx);
            return true;
        }
        if (previewDrag) {
            previewAngle += (float) dx * 1.6f;
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = null;
        previewDrag = false;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double amount) {
        scroll -= (float) amount * 18f;
        return true;
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (chr < 32 || chr == 127) return super.charTyped(chr, modifiers);
        if (editing != null) {
            if (editing.value.length() < 40) editing.value += chr;
            return true;
        }
        if (searchFocused && query.length() < 24) {
            query += chr;
            selected = null;
            scroll = 0;
            return true;
        }
        return super.charTyped(chr, modifiers);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (listening != null) {
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE || keyCode == GLFW.GLFW_KEY_DELETE) listening.code = -1;
            else if (keyCode != GLFW.GLFW_KEY_ESCAPE) listening.code = keyCode;
            listening = null;
            return true;
        }
        if (editing != null) {
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE) {
                if (!editing.value.isEmpty()) editing.value = editing.value.substring(0, editing.value.length() - 1);
            } else if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_ENTER) {
                editing = null;
            }
            return true;
        }
        if (searchFocused) {
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE) {
                if (!query.isEmpty()) query = query.substring(0, query.length() - 1);
                scroll = 0;
            } else if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_ENTER) {
                searchFocused = false;
            }
            return true;
        }
        // a mesma tecla que abre, fecha
        if (RickzzClient.openKey != null && RickzzClient.openKey.matchesKey(keyCode, scanCode)) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() {
        ModuleManager.save();
        super.close();
    }

    // ------------------------------------------------------------ hit box

    private static class Hit {
        final int x, y, w, h;
        final Runnable click;
        final Setting.Num slider;
        final boolean clip;

        Hit(int x, int y, int w, int h, Runnable click, Setting.Num slider, boolean clip) {
            this.x = x; this.y = y; this.w = w; this.h = h;
            this.click = click;
            this.slider = slider;
            this.clip = clip;
        }

        boolean contains(double mx, double my) {
            return mx >= x && mx <= x + w && my >= y && my <= y + h;
        }

        void applySlider(double mx) {
            double p = Math.max(0, Math.min(1, (mx - x) / w));
            slider.set(slider.min + p * (slider.max - slider.min));
        }
    }
}
