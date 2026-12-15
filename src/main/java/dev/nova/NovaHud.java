package dev.nova;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.BlockHitResult;
import org.lwjgl.glfw.GLFW;

public final class NovaHud {
    private static final int TEXT = 0xFFF0F3FA;
    private static final int MUTED = 0xFF9AA5B8;
    private static final int PANEL = 0xC9101520;
    private static final int EDGE = 0x4438BDF8;
    private NovaHud() {}

    public static void render(GuiGraphicsExtractor graphics, DeltaTracker tickCounter) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null || client.gui.hud.isHidden()
                || client.gui.screen() != null) return;
        Font font = client.font;
        Player player = client.player;
        List<String> lines = buildLines(client, player);
        if (!lines.isEmpty()) {
            int panelWidth = 0;
            for (String line : lines) panelWidth = Math.max(panelWidth, font.width(line));
            panelWidth = Math.min(300, panelWidth + 18);
            int panelHeight = lines.size() * 12 + 12;
            graphics.fill(7, 7, 7 + panelWidth, 7 + panelHeight, PANEL);
            graphics.fill(7, 7, 9, 7 + panelHeight, 0xFF38BDF8);
            graphics.fill(9, 7, 7 + panelWidth, 8, EDGE);
            int y = 13;
            for (String line : lines) { graphics.text(font, line, 15, y, TEXT); y += 12; }
        }
        if (NovaClient.isEnabled("armor")) renderArmor(graphics, font, player, graphics.guiHeight());
        if (NovaClient.isEnabled("keystrokes")) renderKeystrokes(graphics, font, client, graphics.guiHeight());
        if (NovaClient.isEnabled("crosshair")) renderCrosshair(graphics, graphics.guiWidth(), graphics.guiHeight());
        if (NovaClient.isEnabled("cps")) {
            String cps = "L " + NovaClient.getCps(GLFW.GLFW_MOUSE_BUTTON_LEFT)
                    + "   R " + NovaClient.getCps(GLFW.GLFW_MOUSE_BUTTON_RIGHT) + " CPS";
            int w = font.width(cps) + 14;
            int x = (graphics.guiWidth() - w) / 2;
            int y = graphics.guiHeight() / 2 + 24;
            graphics.fill(x, y, x + w, y + 18, PANEL);
            graphics.text(font, cps, x + 7, y + 5, TEXT);
        }
    }

    private static List<String> buildLines(Minecraft client, Player player) {
        List<String> lines = new ArrayList<>();
        if (NovaClient.isEnabled("fps")) lines.add("FPS  " + client.getFps());
        if (NovaClient.isEnabled("ping")) {
            int ping = -1;
            if (client.getConnection() != null) {
                PlayerInfo info = client.getConnection().getPlayerInfo(player.getUUID());
                if (info != null) ping = info.getLatency();
            }
            lines.add("Ping  " + (ping < 0 ? "—" : ping + " ms"));
        }
        if (NovaClient.isEnabled("coords")) lines.add(String.format("XYZ  %.1f  %.1f  %.1f", player.getX(), player.getY(), player.getZ()));
        if (NovaClient.isEnabled("chunk-coordinates")) {
            BlockPos pos = player.blockPosition();
            lines.add("Chunk  " + Math.floorDiv(pos.getX(), 16) + " / " + Math.floorDiv(pos.getZ(), 16));
        }
        if (NovaClient.isEnabled("direction")) lines.add("Facing  " + direction(player.getYRot()));
        if (NovaClient.isEnabled("speedometer")) lines.add(String.format("Speed  %.2f b/s", player.getDeltaMovement().horizontalDistance() * 20.0));
        if (NovaClient.isEnabled("health-text")) lines.add(String.format("Health  %.1f", player.getHealth()));
        if (NovaClient.isEnabled("hunger-info")) lines.add("Food  " + player.getFoodData().getFoodLevel());
        if (NovaClient.isEnabled("xp-progress")) lines.add("XP  " + player.experienceLevel + " (" + Math.round(player.experienceProgress * 100) + "%)");
        if (NovaClient.isEnabled("held-item")) {
            ItemStack held = player.getMainHandItem();
            lines.add("Held  " + (held.isEmpty() ? "Empty" : held.getHoverName().getString() + " x" + held.getCount()));
        }
        if (NovaClient.isEnabled("item-counter")) {
            ItemStack held = player.getMainHandItem();
            lines.add("Held count  " + (held.isEmpty() ? 0 : countItem(player, held.getItem())));
        }
        if (NovaClient.isEnabled("arrow-counter")) lines.add("Arrows  " + countArrows(player));
        if (NovaClient.isEnabled("totem-counter")) lines.add("Totems  " + countItem(player, Items.TOTEM_OF_UNDYING));
        if (NovaClient.isEnabled("memory-usage")) {
            Runtime runtime = Runtime.getRuntime();
            long used = (runtime.totalMemory() - runtime.freeMemory()) / (1024L * 1024L);
            lines.add("Memory  " + used + " MB");
        }
        if (NovaClient.isEnabled("day")) lines.add("World day  " + (client.level.getGameTime() / 24000L + 1));
        if (NovaClient.isEnabled("time-of-day")) {
            long time = Math.floorMod(client.level.getGameTime(), 24000L);
            int hour = (int) ((time / 1000L + 6L) % 24L);
            int minute = (int) ((time % 1000L) * 60L / 1000L);
            lines.add(String.format("World time  %02d:%02d", hour, minute));
        }
        if (NovaClient.isEnabled("clock")) lines.add("Local time  " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        if (NovaClient.isEnabled("light")) lines.add("Block light  " + client.level.getBrightness(LightLayer.BLOCK, player.blockPosition()));
        if (NovaClient.isEnabled("biome")) {
            String biome = client.level.getBiome(player.blockPosition()).unwrapKey()
                    .map(key -> key.identifier().getPath()).orElse("unknown");
            lines.add("Biome  " + biome);
        }
        if (NovaClient.isEnabled("spawn-distance")) lines.add("Spawn distance  " + player.blockPosition().distManhattan(client.level.getRespawnData().pos()) + " blocks");
        if (NovaClient.isEnabled("height-limit")) lines.add("Build height remaining  " + ((client.level.getMaxY() + 1) - player.blockPosition().getY()));
        if (NovaClient.isEnabled("nether-coordinates")) lines.add(String.format("Nether XYZ  %.1f  %.1f", player.getX() / 8.0, player.getZ() / 8.0));
        if (NovaClient.isEnabled("block-info") && client.hitResult instanceof BlockHitResult hit) {
            lines.add("Block  " + client.level.getBlockState(hit.getBlockPos()).getBlock().getName().getString());
        }
        if (NovaClient.isEnabled("server-address")) {
            var server = client.getCurrentServer();
            lines.add("Server  " + (server == null ? "Singleplayer" : server.ip));
        }
        if (NovaClient.isEnabled("player-count") && client.getConnection() != null) lines.add("Players  " + client.getConnection().getOnlinePlayers().size());
        if (NovaClient.isEnabled("playtime")) {
            long totalSeconds = NovaClient.getPlayTicks() / 20L;
            lines.add(String.format("Session  %02d:%02d:%02d", totalSeconds / 3600, (totalSeconds / 60) % 60, totalSeconds % 60));
        }
        if (NovaClient.isEnabled("death-coordinates")) lines.add("Last death  " + NovaClient.CONFIG.lastDeath);
        return lines;
    }

    private static int countItem(Player player, net.minecraft.world.item.Item item) {
        int count = 0;
        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) if (stack.is(item)) count += stack.getCount();
        ItemStack offhand = player.getInventory().getItem(Inventory.SLOT_OFFHAND);
        if (offhand.is(item)) count += offhand.getCount();
        return count;
    }
    private static int countArrows(Player player) {
        int count = 0;
        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) if (stack.getItem() instanceof ArrowItem) count += stack.getCount();
        return count;
    }
    private static String direction(float yaw) {
        String[] directions = {"South", "West", "North", "East"};
        int index = Math.floorMod((int) Math.floor(yaw / 90.0F + 0.5F), 4);
        return directions[index];
    }
    private static void renderArmor(GuiGraphicsExtractor graphics, Font font, Player player, int screenHeight) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        int x = 8, y = screenHeight - 30;
        for (EquipmentSlot slot : slots) {
            ItemStack stack = player.getItemBySlot(slot);
            graphics.fill(x, y, x + 24, y + 24, PANEL);
            graphics.fill(x, y, x + 24, y + 1, EDGE);
            if (!stack.isEmpty()) {
                graphics.fakeItem(stack, x + 3, y + 3);
                if (stack.isDamageableItem()) {
                    int remaining = Math.max(0, stack.getMaxDamage() - stack.getDamageValue());
                    int percent = Math.round(remaining * 100.0F / stack.getMaxDamage());
                    String label = percent + "%";
                    graphics.text(font, label, x + 12 - font.width(label) / 2, y + 24, percent <= 25 ? 0xFFFF7777 : TEXT);
                }
            } else graphics.text(font, "—", x + 12 - font.width("—") / 2, y + 8, MUTED);
            x += 27;
        }
    }
    private static void renderKeystrokes(GuiGraphicsExtractor graphics, Font font, Minecraft client, int screenHeight) {
        int left = 8, top = screenHeight - 84;
        drawKey(graphics, font, left + 22, top, "W", client.options.keyUp.isDown());
        drawKey(graphics, font, left, top + 22, "A", client.options.keyLeft.isDown());
        drawKey(graphics, font, left + 22, top + 22, "S", client.options.keyDown.isDown());
        drawKey(graphics, font, left + 44, top + 22, "D", client.options.keyRight.isDown());
        drawKey(graphics, font, left, top + 44, "LMB", client.options.keyAttack.isDown());
        drawKey(graphics, font, left + 44, top + 44, "RMB", client.options.keyUse.isDown());
        drawKey(graphics, font, left + 22, top + 44, "J", client.options.keyJump.isDown());
    }
    private static void drawKey(GuiGraphicsExtractor graphics, Font font, int x, int y, String label, boolean down) {
        int color = down ? 0xFF38BDF8 : PANEL;
        graphics.fill(x, y, x + 20, y + 20, color);
        graphics.fill(x, y, x + 20, y + 1, down ? 0xFFBDEEFF : EDGE);
        graphics.text(font, label, x + 10 - font.width(label) / 2, y + 6, down ? 0xFF09131E : TEXT);
    }
    private static void renderCrosshair(GuiGraphicsExtractor graphics, int width, int height) {
        int x = width / 2, y = height / 2;
        graphics.fill(x - 5, y, x - 2, y + 1, 0xFFFFFFFF);
        graphics.fill(x + 2, y, x + 5, y + 1, 0xFFFFFFFF);
        graphics.fill(x, y - 5, x + 1, y - 2, 0xFFFFFFFF);
        graphics.fill(x, y + 2, x + 1, y + 5, 0xFFFFFFFF);
        graphics.fill(x, y, x + 1, y + 1, 0xFFFFFFFF);
    }
}
