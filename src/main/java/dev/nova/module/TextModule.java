package dev.nova.module;

import java.util.function.Function;
import net.minecraft.client.Minecraft;

/**
 * A HUD readout evaluated once per client tick rather than once per rendered frame.
 * A broken readout is isolated so it cannot take down the rest of the HUD.
 */
public class TextModule extends Module {
    private final Function<Minecraft, String> text;
    private String cachedText;
    private boolean errorLogged;

    public TextModule(String name, Function<Minecraft, String> text) {
        super(name);
        this.text = text;
    }

    @Override public void onTick(Minecraft mc) {
        try {
            cachedText = text.apply(mc);
        } catch (RuntimeException error) {
            cachedText = null;
            if (!errorLogged) {
                errorLogged = true;
                System.err.println("Nova: disabled HUD output for '" + name + "' after an error: " + error);
            }
        }
    }

    @Override public String hudText(Minecraft mc) {
        return cachedText;
    }

    @Override public void onDisable(Minecraft mc) {
        cachedText = null;
    }
}
