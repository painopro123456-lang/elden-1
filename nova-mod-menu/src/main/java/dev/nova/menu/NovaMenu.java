package dev.nova.menu;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;\nimport net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

public final class NovaMenu implements ClientModInitializer {
    public static final ModuleRegistry MODULES = ModuleRegistry.get();
    private static KeyMapping openMenu;
    private static KeyMapping openHudEditor;

    @Override
    public void onInitializeClient() {
        MODULES.registerDefaults();
        openMenu = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.nova_menu.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, KeyMapping.Category.MISC
        ));
        openHudEditor = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.nova_menu.hud_editor", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_ALT, KeyMapping.Category.MISC
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            MODULES.tick(client);
            while (openHudEditor.consumeClick()) {
                if (client.gui.screen() == null) client.gui.setScreen(new HudEditorScreen());
            }
            while (openMenu.consumeClick()) {
                if (client.gui.screen() == null) client.gui.setScreen(new NovaScreen());
                else if (client.gui.screen() instanceof NovaScreen) client.gui.setScreen(null);
            }
        });
        NovaHud.register();\n        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> MODULES.restoreClientOptions());
    }
}
