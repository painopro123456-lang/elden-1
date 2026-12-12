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
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public class NovaClient implements ClientModInitializer {
    private static final int TEXT = 0xFFFFFFFF;
    private static final int BACK = 0x99000000;
    private static final int ACCENT = 0xFF55AAFF;

    @Override public void onInitializeClient() {
        Config.load(Minecraft.getInstance());
        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> {
            for (Module module : Modules.ALL) {
                if (module instanceof dev.nova.module.ZoomModule zoom) zoom.restore(mc);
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
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.gui.hud.isHidden()) return;
        Clicks.poll(mc);

        int left = 4, y = 4;
        for (Module module : Modules.ALL) {
            if (!module.enabled || isSpecialHud(module.name)) continue;
            String line = module.hudText(mc);
            if (line == null || line.isBlank()) continue;
            int width = mc.font.width(line);
            g.fill(left, y, left + width + 8, y + 13, BACK);
            g.fill(left, y, left + 2, y + 13, ACCENT);
            g.text(mc.font, line, left + 5, y + 3, TEXT, true);
            y += 15;
        }

        drawArmor(g, mc);
        drawKeystrokes(g, mc);
    }

    private static boolean isSpecialHud(String name) {
        return name.equals("Keystrokes") || name.equals("Armor points")
                || name.equals("Helmet durability") || name.equals("Chestplate durability")
                || name.equals("Leggings durability") || name.equals("Boots durability")
                || name.equals("Main hand durability") || name.equals("Offhand durability");
    }

    /** Compact vanilla-item row: real equipped stacks, icons and durability. */
    private static void drawArmor(GuiGraphicsExtractor g, Minecraft mc) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
                EquipmentSlot.FEET, EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND};
        String[] modules = {"Helmet durability", "Chestplate durability", "Leggings durability",
                "Boots durability", "Main hand durability", "Offhand durability"};
        int count = 0;
        for (String name : modules) if (enabled(name)) count++;
        if (count == 0) return;

        int x = g.guiWidth() - count * 24 - 5;
        int y = 5;
        for (int i = 0; i < slots.length; i++) {
            if (!enabled(modules[i])) continue;
            ItemStack stack = mc.player.getItemBySlot(slots[i]);
            if (stack.isEmpty()) continue;
            g.item(stack, x, y, 0);
            if (stack.isDamageableItem()) {
                int remaining = stack.getMaxDamage() - stack.getDamageValue();
                int pct = remaining * 100 / stack.getMaxDamage();
                int color = pct <= 10 ? 0xFFFF5555 : pct <= 30 ? 0xFFFFCC55 : TEXT;
                String value = Integer.toString(remaining);
                g.centeredText(mc.font, value, x + 8, y + 18, color);
            }
            x += 24;
        }
    }

    /** Familiar WASD + jump key display, with pressed keys highlighted. */
    private static void drawKeystrokes(GuiGraphicsExtractor g, Minecraft mc) {
        if (!enabled("Keystrokes")) return;
        int x = 8, y = g.guiHeight() - 83, size = 20, gap = 2;
        KeyMapping[] keys = {mc.options.keyUp, mc.options.keyLeft, mc.options.keyDown,
                mc.options.keyRight, mc.options.keyJump};
        String[] labels = {"W", "A", "S", "D", "J"};
        int[] positions = {1, 0, 1, 2, 1};
        int[] rows = {0, 1, 1, 1, 2};
        for (int i = 0; i < keys.length; i++) {
            int bx = x + positions[i] * (size + gap);
            int by = y + rows[i] * (size + gap);
            boolean down = keys[i].isDown();
            g.fill(bx, by, bx + size, by + size, down ? 0xCC2678B8 : BACK);
            g.fill(bx, by, bx + size, by + 1, down ? ACCENT : 0x88777777);
            g.centeredText(mc.font, labels[i], bx + size / 2, by + 6, TEXT);
        }
        int cpsY = y + 3 * (size + gap);
        String cps = Clicks.text();
        g.fill(x, cpsY, x + 3 * size + 2 * gap, cpsY + 13, BACK);
        g.centeredText(mc.font, cps, x + (3 * size + 2 * gap) / 2, cpsY + 3, TEXT);
    }

    private static boolean enabled(String name) {
        for (Module module : Modules.ALL) {
            if (module.name.equals(name)) return module.enabled;
        }
        return false;
    }
}
