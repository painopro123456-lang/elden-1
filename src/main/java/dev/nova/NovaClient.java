package dev.nova;

import com.mojang.blaze3d.platform.InputConstants;
import dev.nova.module.Module;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public class NovaClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        Config.load(Minecraft.getInstance());
        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> {
            for (Module module : Modules.ALL) {
                if (module instanceof dev.nova.module.ZoomModule zoom) zoom.restore(mc);
                if (module instanceof dev.nova.module.FullbrightModule fullbright) fullbright.restore(mc);
            }
        });
        var category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("nova", "main"));
        var open = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.nova.open", InputConstants.Type.KEYSYM, InputConstants.KEY_RSHIFT, category));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.consumeClick()) mc.gui.setScreen(new NovaScreen());
            if (mc.player == null) return;
            for (Module m : Modules.ALL) if (m.enabled) m.onTick(mc);
        });
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("nova", "hud"), (g, delta) -> hud(g));
    }

    private static void hud(GuiGraphicsExtractor g) {
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.gui.hud.isHidden()) return;
        Clicks.poll(mc);
        int x = 4, y = 4, widest = 0;
        for (Module m : Modules.ALL) {
            String text = m.enabled ? m.hudText(mc) : null;
            if (text == null) continue;
            if (y + 13 > g.guiHeight() - 40) {
                x += widest + 12;
                y = 4;
                widest = 0;
            }
            widest = Math.max(widest, mc.font.width(text));
            g.fill(x, y, x + 8 + mc.font.width(text), y + 13, 0xB0111A2E);
            g.text(mc.font, text, x + 4, y + 3, 0xFFFFFFFF, true);
            y += 15;
        }
    }
}
