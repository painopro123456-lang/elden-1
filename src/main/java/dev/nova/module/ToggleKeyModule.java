package dev.nova.module;

import java.util.function.Function;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

/** Holds a vanilla key down (toggle sprint / sneak). */
public class ToggleKeyModule extends Module {
    private final Function<Minecraft, KeyMapping> key;
    public ToggleKeyModule(String name, Function<Minecraft, KeyMapping> key) {
        super(name);
        this.key = key;
    }
    @Override public void onTick(Minecraft mc) {
        key.apply(mc).setDown(mc.gui.screen() == null);
    }
    @Override public void onDisable(Minecraft mc) { key.apply(mc).setDown(false); }
}
