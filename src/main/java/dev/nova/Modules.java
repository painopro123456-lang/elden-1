package dev.nova;

import dev.nova.module.*;
import dev.nova.module.Module;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public final class Modules {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    public static final List<Module> ALL = join(List.of(
        new TextModule("FPS", mc -> mc.getFps() + " FPS"),
        new TextModule("Coordinates", mc -> "X %d  Y %d  Z %d".formatted(
                mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ())),
        new TextModule("CPS", mc -> Clicks.text()),
        new TextModule("Keystrokes", Modules::keys),
        new TextModule("Ping", Modules::ping),
        new TextModule("Clock", mc -> LocalTime.now().format(TIME)),
        new TextModule("Direction", mc -> "Facing " + mc.player.getDirection().getName()),
        new TextModule("Biome", mc -> mc.level.getBiome(mc.player.blockPosition()).unwrapKey()
                .map(k -> k.identifier().getPath().replace('_', ' ')).orElse("unknown")),
        new ToggleKeyModule("Toggle sprint", mc -> mc.options.keySprint),
        new ToggleKeyModule("Toggle sneak", mc -> mc.options.keyShift),
        new ZoomModule(),
        new FullbrightModule()
    ), HudModules.all());

    private static List<Module> join(List<Module> a, List<Module> b) {
        var all = new java.util.ArrayList<>(a);
        all.addAll(b);
        return List.copyOf(all);
    }

    private static String ping(Minecraft mc) {
        var connection = mc.getConnection();
        var info = connection == null ? null : connection.getPlayerInfo(mc.player.getUUID());
        return info == null ? null : info.getLatency() + " ms";
    }
    private static String keys(Minecraft mc) {
        var o = mc.options;
        return key(o.keyUp, "W") + key(o.keyLeft, "A") + key(o.keyDown, "S")
                + key(o.keyRight, "D") + key(o.keyJump, "SPACE");
    }
    private static String key(KeyMapping k, String label) {
        return k.isDown() ? "[" + label + "] " : " " + label + "  ";
    }
}
