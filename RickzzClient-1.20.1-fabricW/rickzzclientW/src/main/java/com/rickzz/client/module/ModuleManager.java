package com.rickzz.client.module;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.rickzz.client.module.impl.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ModuleManager {
    private static final List<Module> MODULES = new ArrayList<>();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private ModuleManager() {}

    private static Path configPath() {
        return FabricLoader.getInstance().getConfigDir().resolve("rickzzclient.json");
    }

    public static void init() {
        // COSMÉTICOS
        MODULES.add(new WingsModule());
        MODULES.add(new CrownModule());
        MODULES.add(new HatModule());
        MODULES.add(new GlovesModule());
        MODULES.add(new NailsModule());
        MODULES.add(new TailModule());
        MODULES.add(new CapeModule());
        MODULES.add(new ParticlesModule());
        // PVP
        MODULES.add(new AutoClickerModule());
        MODULES.add(new FireworkKeyModule());
        MODULES.add(new HitboxModule());
        MODULES.add(new TargetRenderModule());
        MODULES.add(new HitDistanceModule());
        MODULES.add(new DamageNumbersModule());
        MODULES.add(new HitSoundModule());
        MODULES.add(new KillEffectModule());
        MODULES.add(new KillPhysicsModule());
        MODULES.add(new HealthBarModule());
        // HUD
        MODULES.add(new CpsModule());
        MODULES.add(new FpsModule());
        MODULES.add(new PingModule());
        MODULES.add(new RamModule());
        MODULES.add(new TargetHudModule());
        MODULES.add(new PotionEffectsModule());
        MODULES.add(new HotbarModule());
        MODULES.add(new CrosshairModule());
        MODULES.add(new TotemAlertModule());
        // OUTROS
        MODULES.add(new AspectRatioModule());
        MODULES.add(new ViewmodelModule());
        MODULES.add(new ZoomModule());
        MODULES.add(new BlockOutlineModule());
        MODULES.add(new ItemPhysicsModule());
        MODULES.add(new VisualCleanModule());
        MODULES.add(new HudStyleModule());
        load();
    }

    public static List<Module> all() { return MODULES; }

    public static List<Module> byCategory(Category c) {
        List<Module> out = new ArrayList<>();
        for (Module m : MODULES) if (m.category == c) out.add(m);
        return out;
    }

    public static List<Module> search(String query) {
        String q = query.toLowerCase(Locale.ROOT).trim();
        List<Module> out = new ArrayList<>();
        for (Module m : MODULES) if (m.name.toLowerCase(Locale.ROOT).contains(q)) out.add(m);
        return out;
    }

    public static <T extends Module> T get(Class<T> type) {
        for (Module m : MODULES) if (type.isInstance(m)) return type.cast(m);
        return null;
    }

    public static void tick(MinecraftClient mc) {
        for (Module m : MODULES) m.onTick(mc);
    }

    private static int frames = 0, fps = 0;
    private static long lastSecond = 0;

    /** FPS contados por nós mesmos (um quadro por chamada do HUD). */
    public static int fps() { return fps; }

    public static void hud(DrawContext ctx, MinecraftClient mc) {
        frames++;
        long now = System.currentTimeMillis();
        if (now - lastSecond >= 1000) {
            fps = frames;
            frames = 0;
            lastSecond = now;
        }
        if (mc.options.hudHidden) return;
        for (Module m : MODULES) if (m.enabled) m.onHud(ctx, mc);
    }

    public static void save() {
        try {
            JsonObject root = new JsonObject();
            for (Module m : MODULES) {
                JsonObject o = new JsonObject();
                o.addProperty("enabled", m.enabled);
                for (Setting s : m.settings) s.save(o);
                root.add(m.id, o);
            }
            Files.writeString(configPath(), GSON.toJson(root));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void load() {
        Path p = configPath();
        if (!Files.exists(p)) return;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(p)).getAsJsonObject();
            for (Module m : MODULES) {
                if (!root.has(m.id)) continue;
                JsonObject o = root.getAsJsonObject(m.id);
                if (o.has("enabled")) m.enabled = o.get("enabled").getAsBoolean();
                for (Setting s : m.settings) s.load(o);
                if (m.alwaysOn) m.enabled = true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
