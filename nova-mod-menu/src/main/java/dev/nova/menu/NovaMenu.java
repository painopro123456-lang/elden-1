package dev.nova.menu;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class NovaMenu implements ClientModInitializer {
    public static final ModuleRegistry MODULES = ModuleRegistry.get();
    private static KeyBinding openMenu;
    private static KeyBinding openHudEditor;

    @Override
    public void onInitializeClient() {
        MODULES.registerDefaults();
        openMenu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.nova_menu.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT,
            "key.categories.misc"
        ));
        openHudEditor = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.nova_menu.hud_editor", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_ALT, "key.categories.misc"));
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> MODULES.restoreClientOptions());
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            MODULES.tick(client);
            while (openHudEditor.wasPressed()) { if (client.currentScreen == null) client.setScreen(new HudEditorScreen()); }
            while (openMenu.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new NovaScreen());
                else if (client.currentScreen instanceof NovaScreen) client.setScreen(null);
            }
        });
        HudRenderCallback.EVENT.register((drawContext, tickCounter) ->
            NovaHud.render(drawContext));
    }
}
