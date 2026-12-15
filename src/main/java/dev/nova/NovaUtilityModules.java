package dev.nova;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

/** Extra local-only tools. These features never send commands or change server state. */
public final class NovaUtilityModules {
    private static boolean previousStopwatch, previousCountdown, previousWaypoint;
    private static boolean previousBackground, previousRawMouse, previousWindowTitle;
    private static long stopwatchStarted, stopwatchAccumulated, countdownEndsAt;
    private static int savedFrameLimit = -1;
    private static Vec3 waypoint;
    private static String originalWindowTitle;
    private NovaUtilityModules() {}

    public static void tick(Minecraft client) {
        if (client == null || client.getWindow() == null) return;
        long now = System.nanoTime();

        boolean stopwatch = NovaClient.isEnabled("stopwatch");
        if (stopwatch && !previousStopwatch) stopwatchStarted = now;
        if (!stopwatch && previousStopwatch) stopwatchAccumulated += now - stopwatchStarted;
        previousStopwatch = stopwatch;

        boolean countdown = NovaClient.isEnabled("countdown-timer");
        if (countdown && !previousCountdown) countdownEndsAt = now + 60_000_000_000L;
        previousCountdown = countdown;

        boolean waypointEnabled = NovaClient.isEnabled("waypoints");
        if (waypointEnabled && !previousWaypoint && client.player != null) waypoint = client.player.position();
        previousWaypoint = waypointEnabled;

        long window = client.getWindow().handle();
        boolean rawMouse = NovaClient.isEnabled("raw-mouse-input");
        if (rawMouse != previousRawMouse) {
            try {
                if (GLFW.glfwRawMouseMotionSupported()) {
                    GLFW.glfwSetInputMode(window, GLFW.GLFW_RAW_MOUSE_MOTION,
                            rawMouse ? GLFW.GLFW_TRUE : GLFW.GLFW_FALSE);
                }
            } catch (IllegalStateException ignored) {
                // The game window may not be focused during startup or shutdown.
            }
            previousRawMouse = rawMouse;
        }

        boolean unfocused = GLFW.glfwGetWindowAttrib(window, GLFW.GLFW_FOCUSED) == GLFW.GLFW_FALSE;
        boolean lowerBackgroundFps = NovaClient.isEnabled("background-fps") && unfocused;
        if (lowerBackgroundFps && !previousBackground) {
            savedFrameLimit = client.options.framerateLimit().get();
            client.options.framerateLimit().set(15);
        } else if (!lowerBackgroundFps && previousBackground) {
            if (savedFrameLimit >= 0) client.options.framerateLimit().set(savedFrameLimit);
            savedFrameLimit = -1;
        }
        previousBackground = lowerBackgroundFps;

        boolean customTitle = NovaClient.isEnabled("window-title");
        if (customTitle && !previousWindowTitle) originalWindowTitle = GLFW.glfwGetWindowTitle(window);
        if (customTitle) {
            var server = client.getCurrentServer();
            String target = server == null ? "Singleplayer" : server.ip;
            GLFW.glfwSetWindowTitle(window, "Nova Client  |  " + target + "  |  " + client.getFps() + " FPS");
        } else if (previousWindowTitle && originalWindowTitle != null) {
            GLFW.glfwSetWindowTitle(window, originalWindowTitle);
        }
        previousWindowTitle = customTitle;
    }

    public static List<String> hudLines(Minecraft client, Player player) {
        List<String> lines = new ArrayList<>();
        long now = System.nanoTime();
        if (NovaClient.isEnabled("stopwatch")) {
            long elapsed = stopwatchAccumulated + Math.max(0L, now - stopwatchStarted);
            lines.add("Stopwatch  " + formatDuration(elapsed / 1_000_000_000L));
        }
        if (NovaClient.isEnabled("countdown-timer")) {
            long left = Math.max(0L, countdownEndsAt - now);
            lines.add("Countdown  " + formatDuration((left + 999_999_999L) / 1_000_000_000L));
        }
        if (NovaClient.isEnabled("waypoints") && waypoint != null) {
            double distance = player.position().distanceTo(waypoint);
            lines.add(String.format(Locale.ROOT, "Waypoint  %.1f blocks  (%.0f, %.0f, %.0f)",
                    distance, waypoint.x, waypoint.y, waypoint.z));
        }
        if (NovaClient.isEnabled("tooltip-details")) {
            ItemStack held = player.getMainHandItem();
            if (!held.isEmpty()) {
                if (held.isDamageableItem()) {
                    int remaining = Math.max(0, held.getMaxDamage() - held.getDamageValue());
                    int percent = Math.round(remaining * 100.0F / held.getMaxDamage());
                    lines.add("Item detail  " + held.getHoverName().getString() + "  " + percent + "% durability");
                } else {
                    lines.add("Item detail  " + held.getHoverName().getString() + "  x" + held.getCount());
                }
            }
        }
        if (NovaClient.isEnabled("click-delay-display")) {
            long left = NovaClient.getLastClickDelayMillis(GLFW.GLFW_MOUSE_BUTTON_LEFT);
            long right = NovaClient.getLastClickDelayMillis(GLFW.GLFW_MOUSE_BUTTON_RIGHT);
            lines.add("Click delay  LMB " + (left < 0 ? "—" : left + " ms")
                    + "  RMB " + (right < 0 ? "—" : right + " ms"));
        }
        return lines;
    }

    private static String formatDuration(long seconds) {
        long hours = seconds / 3600L, minutes = (seconds / 60L) % 60L, secs = seconds % 60L;
        return String.format(Locale.ROOT, "%02d:%02d:%02d", hours, minutes, secs);
    }
}
