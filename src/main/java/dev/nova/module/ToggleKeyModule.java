package dev.nova.module;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.Function;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

/**
 * Toggle-mode wrapper for vanilla sprint and sneak bindings.
 * A physical press flips the stored state; releasing the physical key does
 * not immediately undo it. Disabling the module always releases the mapping.
 */
public class ToggleKeyModule extends Module {
    private final Function<Minecraft, KeyMapping> key;
    private boolean toggled;
    private boolean wasPhysicallyDown;

    public ToggleKeyModule(String name, Function<Minecraft, KeyMapping> key) {
        super(name);
        this.key = key;
    }

    @Override public void onTick(Minecraft mc) {
        KeyMapping mapping = key.apply(mc);
        if (mc.gui.screen() != null || !mc.isWindowActive()) {
            mapping.setDown(false);
            wasPhysicallyDown = false;
            return;
        }

        int code = mapping.getKey().getValue();
        boolean physicallyDown = code >= 0
                && InputConstants.isKeyDown(mc.getWindow(), code);

        if (physicallyDown && !wasPhysicallyDown) {
            toggled = !toggled;
        }
        wasPhysicallyDown = physicallyDown;
        mapping.setDown(toggled);
    }

    @Override public void onEnable(Minecraft mc) {
        toggled = false;
        wasPhysicallyDown = false;
        key.apply(mc).setDown(false);
    }

    @Override public void onDisable(Minecraft mc) {
        toggled = false;
        wasPhysicallyDown = false;
        key.apply(mc).setDown(false);
    }
}
