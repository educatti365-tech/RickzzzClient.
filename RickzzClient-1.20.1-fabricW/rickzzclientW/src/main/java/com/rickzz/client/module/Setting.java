package com.rickzz.client.module;

import com.google.gson.JsonObject;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.math.MathHelper;

import java.util.List;
import java.util.Locale;

public abstract class Setting {
    public final String id;
    public final String label;

    protected Setting(String id, String label) {
        this.id = id;
        this.label = label;
    }

    public void save(JsonObject o) {}
    public void load(JsonObject o) {}

    /** Slider numérico. */
    public static class Num extends Setting {
        public double value;
        public final double min, max, step;

        public Num(String id, String label, double def, double min, double max, double step) {
            super(id, label);
            this.min = min; this.max = max; this.step = step;
            this.value = def;
        }

        public void set(double v) {
            v = Math.round(v / step) * step;
            this.value = Math.max(min, Math.min(max, v));
        }

        public String display() {
            return step >= 1 ? String.valueOf((int) Math.round(value))
                    : String.format(Locale.ROOT, "%.2f", value);
        }

        @Override public void save(JsonObject o) { o.addProperty(id, value); }
        @Override public void load(JsonObject o) { if (o.has(id)) set(o.get(id).getAsDouble()); }
    }

    /** Liga/desliga. */
    public static class Bool extends Setting {
        public boolean value;

        public Bool(String id, String label, boolean def) {
            super(id, label);
            this.value = def;
        }

        @Override public void save(JsonObject o) { o.addProperty(id, value); }
        @Override public void load(JsonObject o) { if (o.has(id)) value = o.get(id).getAsBoolean(); }
    }

    /** Lista de opções (clica pra trocar). */
    public static class Mode extends Setting {
        public final List<String> modes;
        public int index;

        public Mode(String id, String label, List<String> modes, int def) {
            super(id, label);
            this.modes = modes;
            this.index = def;
        }

        public String current() { return modes.get(index); }
        public void next() { index = (index + 1) % modes.size(); }

        @Override public void save(JsonObject o) { o.addProperty(id, index); }
        @Override public void load(JsonObject o) {
            if (o.has(id)) {
                int i = o.get(id).getAsInt();
                if (i >= 0 && i < modes.size()) index = i;
            }
        }
    }

    /** Cor: paleta de cores + arco-íris. */
    public static class Color extends Setting {
        public static final int[] PALETTE = {
                0x00E5FF, 0xFFFFFF, 0x2ECC40, 0xFF4136, 0xFFDC00,
                0xFF851B, 0x8B5CF6, 0xFF69B4, 0x3B82F6
        };
        public int rgb;
        public boolean rainbow;

        public Color(String id, String label, int rgb, boolean rainbow) {
            super(id, label);
            this.rgb = rgb;
            this.rainbow = rainbow;
        }

        public int get() {
            if (rainbow) {
                float hue = ((System.currentTimeMillis() / 12) % 360) / 360f;
                return MathHelper.hsvToRgb(hue, 0.75f, 1f) & 0xFFFFFF;
            }
            return rgb & 0xFFFFFF;
        }

        public int argb() { return 0xFF000000 | get(); }

        @Override public void save(JsonObject o) {
            o.addProperty(id, rgb);
            o.addProperty(id + "_rainbow", rainbow);
        }

        @Override public void load(JsonObject o) {
            if (o.has(id)) rgb = o.get(id).getAsInt();
            if (o.has(id + "_rainbow")) rainbow = o.get(id + "_rainbow").getAsBoolean();
        }
    }

    /** Tecla configurável (clica e aperta a tecla). */
    public static class Key extends Setting {
        public int code;

        public Key(String id, String label, int code) {
            super(id, label);
            this.code = code;
        }

        public String name() {
            if (code < 0) return "Nenhuma";
            try {
                return InputUtil.fromKeyCode(code, -1).getLocalizedText().getString();
            } catch (Exception e) {
                return "Tecla " + code;
            }
        }

        public boolean isDown(MinecraftClient mc) {
            return code >= 0 && InputUtil.isKeyPressed(mc.getWindow().getHandle(), code);
        }

        @Override public void save(JsonObject o) { o.addProperty(id, code); }
        @Override public void load(JsonObject o) { if (o.has(id)) code = o.get(id).getAsInt(); }
    }

    /** Botão que executa uma ação (ex.: testar som). Não é salvo. */
    public static class Action extends Setting {
        public final Runnable run;

        public Action(String label, Runnable run) {
            super("action_" + label, label);
            this.run = run;
        }
    }

    /** Texto editável (clica e digita). */
    public static class Text extends Setting {
        public String value;

        public Text(String id, String label, String def) {
            super(id, label);
            this.value = def;
        }

        @Override public void save(JsonObject o) { o.addProperty(id, value); }
        @Override public void load(JsonObject o) { if (o.has(id)) value = o.get(id).getAsString(); }
    }
}
