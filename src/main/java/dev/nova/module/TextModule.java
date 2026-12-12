package dev.nova.module;

import java.util.function.Function;
import net.minecraft.client.Minecraft;

/** A HUD line. */
public class TextModule extends Module {
    private final Function<Minecraft, String> text;
    public TextModule(String name, Function<Minecraft, String> text) {
        super(name);
        this.text = text;
    }
    @Override public String hudText(Minecraft mc) { return text.apply(mc); }
}
