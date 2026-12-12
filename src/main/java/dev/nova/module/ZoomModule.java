package dev.nova.module;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

/** Hold C to zoom. Uses the FOV option, so no mixin is needed. */
public class ZoomModule extends Module {
    private Integer previous;
    public ZoomModule() { super("Zoom"); }

    @Override public void onTick(Minecraft mc) {
        boolean held = mc.gui.screen() == null
                && GLFW.glfwGetKey(mc.getWindow().handle(), InputConstants.KEY_C) == GLFW.GLFW_PRESS;
        if (held && previous == null) {
            previous = mc.options.fov().get();
            mc.options.fov().set(30);
        } else if (!held) {
            onDisable(mc);
        }
    }
    @Override public void onDisable(Minecraft mc) {
        if (previous != null) {
            mc.options.fov().set(previous);
            previous = null;
        }
    }

    /** Restores the user's setting during client shutdown, even if C is still held. */
    public void restore(Minecraft mc) {
        onDisable(mc);
    }
}
