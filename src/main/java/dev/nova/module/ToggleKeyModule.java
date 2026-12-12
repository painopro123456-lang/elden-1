package dev.nova.module;

import java.util.function.Function;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

/** Toggle-mode wrapper for vanilla sprint and sneak bindings. */
public class ToggleKeyModule extends Module {
    private final Function<Minecraft, KeyMapping> key;
    private boolean toggled;

    public ToggleKeyModule(String name, Function<Minecraft, KeyMapping> key) {
        super(name);
        this.key = key;
    }

    @Override public void onTick(Minecraft mc) {
        KeyMapping mapping = key.apply(mc);
        if (mc.gui.screen() != null || !mc.isWindowActive()) {
            mapping.setDown(false);
            return;
        }
        // KeyMapping queues physical presses, so this catches a tap even when
        // the key is released before the next client tick.
        while (mapping.consumeClick()) toggled = !toggled;
        mapping.setDown(toggled);
    }

    @Override public void onEnable(Minecraft mc) {
        toggled = false;
        key.apply(mc).setDown(false);
    }

    @Override public void onDisable(Minecraft mc) {
        reset(mc);
    }

    /** Releases the vanilla binding when leaving a world without disabling the module. */
    public void reset(Minecraft mc) {
        toggled = false;
        key.apply(mc).setDown(false);
    }
}
