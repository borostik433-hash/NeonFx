package ua.killfx;

import net.fabricmc.loader.api.FabricLoader;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public class Config {
    public static boolean enabled = true, onlyMine = false;
    public static int quality = 2; // 1 низко, 2 норм, 3 много
    public static Effect effect = Effect.LIGHTNING;

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("neonfx.properties"); }

    public static void load() {
        if (!Files.exists(file())) return;
        try (Reader r = Files.newBufferedReader(file())) {
            Properties p = new Properties();
            p.load(r);
            enabled = Boolean.parseBoolean(p.getProperty("enabled", "true"));
            onlyMine = Boolean.parseBoolean(p.getProperty("onlyMine", "false"));
            quality = Math.clamp(Integer.parseInt(p.getProperty("quality", "2")), 1, 3);
            effect = Effect.valueOf(p.getProperty("effect", "LIGHTNING"));
        } catch (IOException | IllegalArgumentException ignored) { }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("enabled", String.valueOf(enabled));
        p.setProperty("onlyMine", String.valueOf(onlyMine));
        p.setProperty("quality", String.valueOf(quality));
        p.setProperty("effect", effect.name());
        try (Writer w = Files.newBufferedWriter(file())) { p.store(w, "NeonFX"); }
        catch (IOException ignored) { }
    }
}
