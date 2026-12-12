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
import org.lwjgl.glfw.GLFW;

public class NovaClient implements ClientModInitializer {
    private static final int WHITE = 0xFFFFFFFF;
    private static final int KEY_IDLE = 0x99000000;
    private static final int KEY_DOWN = 0xCC287FC1;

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
            if (mc.player == null) {
                for (Module m : Modules.ALL) {
                    if (m instanceof dev.nova.module.ZoomModule zoom) zoom.restore(mc);
                    if (m instanceof dev.nova.module.ToggleKeyModule toggle) toggle.reset(mc);
                }
                return;
            }
            boolean configChanged = false;
            for (Module m : Modules.ALL) {
                if (!m.enabled) continue;
                try {
                    m.onTick(mc);
                } catch (RuntimeException error) {
                    m.enabled = false;
                    try { m.onDisable(mc); } catch (RuntimeException ignored) {}
                    System.err.println("Nova: disabled '" + m.name + "' after a runtime error: " + error);
                    configChanged = true;
                }
            }
            if (configChanged) Config.save();
        });
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("nova", "hud"), (g, delta) -> hud(g));
    }

    private static void hud(GuiGraphicsExtractor g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.gui.hud.isHidden()) return;
        // Compact text HUD with fixed-width columns and safe truncation.
        java.util.List<String> lines = new java.util.ArrayList<>();
        java.util.List<Integer> colors = new java.util.ArrayList<>();
        for (Module module : Modules.ALL) {
            if (!module.enabled || isDrawnSeparately(module.name)) continue;
            String line = module.hudText(mc);
            if (line == null || line.isBlank()) continue;
            lines.add(line);
            colors.add(module.name.endsWith("alert") ? 0xFFFF5555 : WHITE);
        }
        int bottomReserve = enabled("Keystrokes") ? 118 : 12;
        // A familiar compact client array-list: up to four readable columns.
        // Column count is based on screen width, not the number of vertical rows,
        // so enabling many HUDs cannot create dozens of off-screen columns.
        int availableWidth = Math.max(120, g.guiWidth() - 16);
        int maxColumns = Math.max(1, Math.min(4, availableWidth / 128));
        int columns = Math.min(Math.max(1, lines.size()), maxColumns);
        int rowsPerColumn = Math.max(1, (lines.size() + columns - 1) / columns);
        int columnWidth = Math.max(48, availableWidth / columns - 8);
        int columnStep = columnWidth + 8;
        int availableHeight = Math.max(10, g.guiHeight() - bottomReserve - 8);
        int rowStep = Math.max(8, Math.min(10, availableHeight / rowsPerColumn));
        for (int i = 0; i < lines.size(); i++) {
            int column = i / rowsPerColumn;
            String line = lines.get(i);
            int maxTextWidth = columnWidth - 4;
            if (mc.font.width(line) > maxTextWidth) {
                while (!line.isEmpty() && mc.font.width(line + "...") > maxTextWidth) {
                    line = line.substring(0, line.length() - 1);
                }
                line += "...";
            }
            int x = 4 + column * columnStep;
            int y = 4 + (i % rowsPerColumn) * rowStep;
            g.text(mc.font, line, x, y, colors.get(i), true);
        }
        drawArmor(g, mc);
        drawKeystrokes(g, mc);
        if (enabled("CPS")) {
            String cps = Clicks.text();
            // Keep CPS above the full keystrokes widget, including mouse buttons.
            int cpsY = enabled("Keystrokes") ? g.guiHeight() - 118 : g.guiHeight() - 12;
            g.text(mc.font, cps, 8, cpsY, WHITE, true);
        }
    }

    private static boolean isDrawnSeparately(String name) {
        // Armor points is a normal compact text readout. Only the actual
        // equipment durability modules use the icon-and-number ArmorStatus layout.
        return name.equals("CPS") || name.equals("Keystrokes")
                || name.equals("Helmet durability") || name.equals("Chestplate durability")
                || name.equals("Leggings durability") || name.equals("Boots durability")
                || name.equals("Main hand durability") || name.equals("Offhand durability");
    }

    /** Familiar ArmorStatus layout: vanilla item icons with remaining durability below. */
    private static void drawArmor(GuiGraphicsExtractor g, Minecraft mc) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
                EquipmentSlot.FEET, EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND};
        String[] names = {"Helmet durability", "Chestplate durability", "Leggings durability",
                "Boots durability", "Main hand durability", "Offhand durability"};
        int visible = 0;
        for (int i = 0; i < slots.length; i++) {
            ItemStack stack = mc.player.getItemBySlot(slots[i]);
            if (enabled(names[i]) && stack.isDamageableItem()) visible++;
        }

        if (visible > 0) {
            int x = g.guiWidth() - visible * 24 - 4;
            int y = 5;
            for (int i = 0; i < slots.length; i++) {
                ItemStack stack = mc.player.getItemBySlot(slots[i]);
                if (!enabled(names[i]) || !stack.isDamageableItem()) continue;
                g.item(stack, x, y, 0);
                if (stack.isDamageableItem()) {
                    int remaining = stack.getMaxDamage() - stack.getDamageValue();
                    int percent = remaining * 100 / stack.getMaxDamage();
                    int color = percent <= 10 ? 0xFFFF5555 : percent <= 30 ? 0xFFFFCC55 : WHITE;
                    g.centeredText(mc.font, Integer.toString(remaining), x + 8, y + 18, color);
                }
                x += 24;
            }
        }

    }

    /** Standard compact WASD / mouse / space keystrokes display. */
    private static void drawKeystrokes(GuiGraphicsExtractor g, Minecraft mc) {
        if (!enabled("Keystrokes")) return;
        int x = 8, y = g.guiHeight() - 105, size = 22, gap = 2;
        KeyMapping[] keys = {mc.options.keyUp, mc.options.keyLeft, mc.options.keyDown,
                mc.options.keyRight, mc.options.keyJump};
        String[] labels = {"W", "A", "S", "D", "SPACE"};
        int[] columns = {1, 0, 1, 2, 0};
        int[] rows = {0, 1, 1, 1, 2};
        for (int i = 0; i < keys.length; i++) {
            int width = i == 4 ? size * 3 + gap * 2 : size;
            int bx = x + columns[i] * (size + gap);
            int by = y + rows[i] * (size + gap);
            drawKey(g, mc, labels[i], bx, by, width, size, keys[i].isDown());
        }

        int mouseY = y + 3 * (size + gap);
        long window = mc.getWindow().handle();
        drawKey(g, mc, "LMB", x, mouseY, size * 2 + gap, size,
                GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS);
        drawKey(g, mc, "RMB", x + size * 2 + gap * 2, mouseY, size * 2 + gap, size,
                GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS);
    }

    private static void drawKey(GuiGraphicsExtractor g, Minecraft mc, String label,
                                int x, int y, int width, int height, boolean pressed) {
        g.fill(x, y, x + width, y + height, pressed ? KEY_DOWN : KEY_IDLE);
        g.fill(x, y, x + width, y + 1, pressed ? 0xFF70C7FF : 0x88777777);
        g.centeredText(mc.font, label, x + width / 2, y + 7, WHITE);
    }

    private static boolean enabled(String name) {
        for (Module module : Modules.ALL) if (module.name.equals(name)) return module.enabled;
        return false;
    }
}
