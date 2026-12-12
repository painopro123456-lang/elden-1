package dev.nova;

import dev.nova.module.Module;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

public final class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("nova.properties");

    public static void load(Minecraft mc) {
        var p = new Properties();
        if (Files.exists(FILE)) {
            try (var in = Files.newInputStream(FILE)) {
                p.load(in);
            } catch (IOException e) {
                System.err.println("Nova: could not load config: " + e);
            }
        }
        for (Module m : Modules.ALL) {
            m.enabled = Boolean.parseBoolean(p.getProperty(m.name, "false"));
            if (m.enabled) {
                try {
                    m.onEnable(mc);
                } catch (RuntimeException error) {
                    m.enabled = false;
                    try { m.onDisable(mc); } catch (RuntimeException ignored) {}
                    System.err.println("Nova: skipped saved module '" + m.name + "' after an activation error: " + error);
                }
            }
        }
        HudLayout.load(p);
    }

    public static void save() {
        var p = new Properties();
        for (Module m : Modules.ALL) p.setProperty(m.name, String.valueOf(m.enabled));
        HudLayout.save(p);
        try {
            Files.createDirectories(FILE.getParent());
        } catch (IOException e) {
            System.err.println("Nova: could not create config directory: " + e);
            return;
        }
        try (var out = Files.newOutputStream(FILE)) {
            p.store(out, "Nova");
        } catch (IOException e) {
            System.err.println("Nova: could not save config: " + e);
        }
    }
}
