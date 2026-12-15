package dev.nova;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.lang.management.ManagementFactory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.phys.AABB;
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

    private static long lastWorldTime = Long.MIN_VALUE;
    private static long lastWorldSampleNanos;
    private static double observedTps = 20.0;
    private static net.minecraft.world.phys.Vec3 previousPosition;
    private static double sessionDistance;
    private static long rainStartedAtNanos;

    public static void tick(Minecraft client) {
        if (client.player == null || client.level == null) {
            previousPosition = null;
            lastWorldTime = Long.MIN_VALUE;
            return;
        }
        long now = System.nanoTime();
        boolean raining = client.level.getRainLevel(1.0F) > 0.01F;
        if (raining && rainStartedAtNanos == 0L) rainStartedAtNanos = now;
        else if (!raining) rainStartedAtNanos = 0L;
        long worldTime = client.level.getGameTime();
        if (lastWorldTime != Long.MIN_VALUE && worldTime > lastWorldTime && lastWorldSampleNanos != 0L) {
            double seconds = (now - lastWorldSampleNanos) / 1_000_000_000.0;
            if (seconds > 0.0) {
                double sample = (worldTime - lastWorldTime) / seconds;
                observedTps = Math.max(0.0, Math.min(20.0, observedTps * 0.75 + sample * 0.25));
            }
        }
        if (worldTime != lastWorldTime) {
            lastWorldTime = worldTime;
            lastWorldSampleNanos = now;
        }
        var current = client.player.position();
        if (previousPosition != null) {
            double step = current.distanceTo(previousPosition);
            if (Double.isFinite(step) && step < 8.0) sessionDistance += step;
        }
        previousPosition = current;
    }

    public static void render(GuiGraphicsExtractor graphics, DeltaTracker tickCounter) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null || client.gui.hud.isHidden()
                || client.gui.screen() != null) return;
        Font font = client.font;
        Player player = client.player;
        NovaMapPreview.render(graphics, client, graphics.guiWidth());

        // Familiar vanilla-style text overlay: shadowed white text, no custom dashboard panel.
        List<String> lines = buildLines(client, player);
        lines.addAll(NovaUtilityModules.hudLines(client, player));
        lines.addAll(NovaInventoryPreview.hudLines(player));
        lines.addAll(NovaChatModules.hudLines(client));
        lines.addAll(NovaAudioModules.hudLines(client));
        int y = 8;
        for (String line : lines) {
            graphics.text(font, line, 9, y + 1, 0x99000000);
            graphics.text(font, line, 8, y, TEXT);
            y += 11;
        }

        if (NovaClient.isEnabled("potion-effects")) renderPotionEffects(graphics, font, player, graphics.guiWidth());
        if (NovaClient.isEnabled("armor")) renderArmor(graphics, font, player, graphics.guiHeight());
        if (NovaClient.isEnabled("keystrokes")) renderKeystrokes(graphics, font, client, graphics.guiHeight());
        if (NovaClient.isEnabled("crosshair")) renderCrosshair(graphics, graphics.guiWidth(), graphics.guiHeight());
        if (NovaClient.isEnabled("cps")) {
            String cps = "LMB " + NovaClient.getCps(GLFW.GLFW_MOUSE_BUTTON_LEFT)
                    + "   RMB " + NovaClient.getCps(GLFW.GLFW_MOUSE_BUTTON_RIGHT) + " CPS";
            int x = (graphics.guiWidth() - font.width(cps)) / 2;
            int yCps = graphics.guiHeight() / 2 + 20;
            graphics.text(font, cps, x + 1, yCps + 1, 0x99000000);
            graphics.text(font, cps, x, yCps, TEXT);
        }
    }

    private static void renderPotionEffects(GuiGraphicsExtractor graphics, Font font, Player player, int width) {
        int y = 8;
        for (MobEffectInstance effect : player.getActiveEffects()) {
            if (!effect.showIcon()) continue;
            String name = Component.translatable(effect.getEffect().value().getDescriptionId()).getString();
            int amplifier = effect.getAmplifier();
            if (amplifier > 0) name += " " + (amplifier + 1);
            int seconds = Math.max(0, effect.getDuration()) / 20;
            String duration = String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
            String line = name + " " + duration;
            int x = width - font.width(line) - 8;
            graphics.text(font, line, x + 1, y + 1, 0x99000000);
            graphics.text(font, line, x, y, TEXT);
            y += 11;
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
        if (NovaClient.isEnabled("cpu-usage")) {
            java.lang.management.OperatingSystemMXBean bean = ManagementFactory.getOperatingSystemMXBean();
            if (bean instanceof com.sun.management.OperatingSystemMXBean cpu) {
                double load = cpu.getCpuLoad();
                if (Double.isFinite(load) && load >= 0.0) lines.add(String.format(Locale.ROOT, "CPU  %.0f%%", load * 100.0));
            }
        }
        if (NovaClient.isEnabled("tps-display")) lines.add(String.format(Locale.ROOT, "Tick rate  %.1f", observedTps));
        if (NovaClient.isEnabled("session-stats")) {
            long totalSeconds = NovaClient.getPlayTicks() / 20L;
            lines.add(String.format(Locale.ROOT, "Session  %.0f blocks  •  %02d:%02d",
                    sessionDistance, totalSeconds / 60, totalSeconds % 60));
        }
        if (NovaClient.isEnabled("entity-count")) {
            int count = client.level.getEntities(player, player.getBoundingBox().inflate(64.0), entity -> true).size();
            lines.add("Entities nearby  " + count);
        }
        if (NovaClient.isEnabled("moon-phase")) {
            String[] phases = {"New moon", "Waxing crescent", "First quarter", "Waxing gibbous",
                    "Full moon", "Waning gibbous", "Last quarter", "Waning crescent"};
            int phase = (int) Math.floorMod(client.level.getGameTime() / 24000L, 8L);
            lines.add("Moon  " + phases[phase]);
        }
        if (NovaClient.isEnabled("rain-timer")) {
            if (rainStartedAtNanos == 0L) {
                lines.add("Rain  Not raining");
            } else {
                long elapsed = Math.max(0L, (System.nanoTime() - rainStartedAtNanos) / 1_000_000_000L);
                lines.add(String.format(Locale.ROOT, "Rain duration  %02d:%02d",
                        elapsed / 60L, elapsed % 60L));
            }
        }
        if (NovaClient.isEnabled("controller-tweaks")) {
            List<String> controllers = new ArrayList<>();
            for (int jid = GLFW.GLFW_JOYSTICK_1; jid <= GLFW.GLFW_JOYSTICK_LAST; jid++) {
                if (GLFW.glfwJoystickPresent(jid)) {
                    String name = GLFW.glfwGetJoystickName(jid);
                    controllers.add(name == null || name.isBlank() ? "Controller " + (jid + 1) : name);
                }
            }
            lines.add("Controllers  " + (controllers.isEmpty() ? "None detected" : String.join(", ", controllers)));
        }
        if (NovaClient.isEnabled("chunk-build-threads")) {
            long workers = Thread.getAllStackTraces().keySet().stream()
                    .filter(thread -> thread.isAlive() && thread.getName().startsWith("Worker-Main"))
                    .count();
            lines.add("Worker threads  " + workers);
        }
        if (NovaClient.isEnabled("day")) lines.add("World day  " + (client.level.getGameTime() / 24000L + 1));
        if (NovaClient.isEnabled("time-of-day")) {
            long time = Math.floorMod(client.level.getGameTime(), 24000L);
            int hour = (int) ((time / 1000L + 6L) % 24L);
            int minute = (int) ((time % 1000L) * 60L / 1000L);
            lines.add(String.format("World time  %02d:%02d", hour, minute));
        }
        if (NovaClient.isEnabled("clock")) lines.add("Local time  " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        if (NovaClient.isEnabled("light") || NovaClient.isEnabled("light-overlay")) {
            lines.add("Block light  " + client.level.getBrightness(LightLayer.BLOCK, player.blockPosition())
                    + "  •  Sky " + client.level.getBrightness(LightLayer.SKY, player.blockPosition()));
        }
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
                    String label = Integer.toString(remaining);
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
        drawKey(graphics, font, left + 22, top + 44, "SPC", client.options.keyJump.isDown());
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
