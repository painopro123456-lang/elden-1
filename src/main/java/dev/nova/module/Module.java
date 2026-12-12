package dev.nova.module;

import net.minecraft.client.Minecraft;

public abstract class Module {
    public final String name;
    public boolean enabled;

    protected Module(String name) { this.name = name; }

    public void toggle(Minecraft mc) {
        enabled = !enabled;
        if (enabled) onEnable(mc);
        else onDisable(mc);
    }
    public void onEnable(Minecraft mc) {}
    public void onTick(Minecraft mc) {}
    public void onDisable(Minecraft mc) {}
    /** Text shown on the HUD, or null for none. Only called while in a world. */
    public String hudText(Minecraft mc) { return null; }
}
