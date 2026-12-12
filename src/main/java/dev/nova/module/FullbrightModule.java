package dev.nova.module;

import net.minecraft.client.Minecraft;

/** Fullbright changes only the lightmap render state; it never edits potion effects. */
public final class FullbrightModule extends Module {
    private static volatile boolean active;

    public FullbrightModule() { super("Fullbright"); }

    @Override public void onEnable(Minecraft mc) { active = true; }

    @Override public void onDisable(Minecraft mc) { active = false; }

    public static boolean isActive() { return active; }
}
