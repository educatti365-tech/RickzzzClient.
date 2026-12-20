package com.rickzz.client.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

public abstract class Module {
    public final String id;
    public final String name;
    public final Category category;
    public boolean enabled = false;
    /** Opções sempre ativas (sem botão de ligar/desligar). */
    public boolean alwaysOn = false;
    public final List<Setting> settings = new ArrayList<>();

    protected Module(String id, String name, Category category) {
        this.id = id;
        this.name = name;
        this.category = category;
    }

    public void toggle() {
        if (!alwaysOn) enabled = !enabled;
    }

    /** Chamado todo tick (mesmo desligado, pra poder limpar estado). */
    public void onTick(MinecraftClient mc) {}

    /** Chamado só quando ligado. */
    public void onHud(DrawContext ctx, MinecraftClient mc) {}

    protected Setting.Num num(String id, String label, double def, double min, double max, double step) {
        Setting.Num s = new Setting.Num(id, label, def, min, max, step);
        settings.add(s);
        return s;
    }

    protected Setting.Bool bool(String id, String label, boolean def) {
        Setting.Bool s = new Setting.Bool(id, label, def);
        settings.add(s);
        return s;
    }

    protected Setting.Mode mode(String id, String label, List<String> modes, int def) {
        Setting.Mode s = new Setting.Mode(id, label, modes, def);
        settings.add(s);
        return s;
    }

    protected Setting.Color color(String id, String label, int rgb, boolean rainbow) {
        Setting.Color s = new Setting.Color(id, label, rgb, rainbow);
        settings.add(s);
        return s;
    }

    protected Setting.Key key(String id, String label, int code) {
        Setting.Key s = new Setting.Key(id, label, code);
        settings.add(s);
        return s;
    }

    protected Setting.Text text(String id, String label, String def) {
        Setting.Text s = new Setting.Text(id, label, def);
        settings.add(s);
        return s;
    }

    protected Setting.Action action(String label, Runnable run) {
        Setting.Action s = new Setting.Action(label, run);
        settings.add(s);
        return s;
    }
}
