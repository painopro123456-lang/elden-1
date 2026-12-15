package dev.nova;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.client.PrioritizeChunkUpdates;
import net.minecraft.sounds.SoundSource;

/**
 * Applies reversible bridges to vanilla options. Each module captures the
 * player's current value once, applies its behaviour while enabled, and
 * restores the captured value when disabled.
 */
public final class NovaOptionModules {
    private static final Map<String, Object> ORIGINALS = new HashMap<>();

    private NovaOptionModules() {}

    public static void tick(Minecraft client) {
        var options = client.options;

        sync("hand-bobbing", NovaClient.isEnabled("hand-view"),
                () -> options.bobView().get(), value -> options.bobView().set(value), false);

        sync("improved-transparency", NovaClient.isEnabled("water-clarity"),
                () -> options.improvedTransparency().get(), value -> options.improvedTransparency().set(value), true);

        sync("cloud-distance", NovaClient.isEnabled("cloud-height"),
                () -> options.cloudRange().get(),
                value -> options.cloudRange().set(value), 16);

        sync("fog-distance", NovaClient.isEnabled("fog-distance"),
                () -> options.renderDistance().get(),
                value -> options.renderDistance().set(value), Math.min(16, options.renderDistance().get()));

        sync("particle-limit", NovaClient.isEnabled("particle-limit"),
                () -> options.particles().get(), value -> options.particles().set(value), ParticleStatus.MINIMAL);

        sync("light-update-tuning", NovaClient.isEnabled("light-update-tuning"),
                () -> options.prioritizeChunkUpdates().get(),
                value -> options.prioritizeChunkUpdates().set(value), PrioritizeChunkUpdates.NEARBY);

        sync("smooth-camera", NovaClient.isEnabled("cinematic-camera") || NovaClient.isEnabled("mouse-smoothing"),
                () -> options.smoothCamera, value -> options.smoothCamera = value, true);

        sync("field-of-view", NovaClient.isEnabled("field-of-view"),
                () -> options.fov().get(), value -> options.fov().set(value), 90);

        sync("damage-tint", NovaClient.isEnabled("damage-tint"),
                () -> options.screenEffectScale().get(),
                value -> options.screenEffectScale().set(value), 0.0);

        sync("screen-shake", NovaClient.isEnabled("screen-shake"),
                () -> options.damageTiltStrength().get(),
                value -> options.damageTiltStrength().set(value), 0.0);

        sync("dynamic-fov", NovaClient.isEnabled("dynamic-fov"),
                () -> options.fovEffectScale().get(),
                value -> options.fovEffectScale().set(value), 0.0);

        sync("item-glint", NovaClient.isEnabled("item-glint"),
                () -> options.glintStrength().get(),
                value -> options.glintStrength().set(value), 1.0);

        sync("block-outline", NovaClient.isEnabled("block-outline"),
                () -> options.highContrastBlockOutline().get(),
                value -> options.highContrastBlockOutline().set(value), true);

        sync("chat-width", NovaClient.isEnabled("chat-width"),
                () -> options.chatWidth().get(),
                value -> options.chatWidth().set(value), 0.6);

        sync("chat-opacity", NovaClient.isEnabled("chat-opacity"),
                () -> options.chatOpacity().get(),
                value -> options.chatOpacity().set(value), 0.8);

        sync("chat-colors", NovaClient.isEnabled("chat-colors"),
                () -> options.chatColors().get(),
                value -> options.chatColors().set(value), true);

        sync("vsync-control", NovaClient.isEnabled("vsync-control"),
                () -> options.enableVsync().get(),
                value -> options.enableVsync().set(value), true);

        sync("menu-fps-limit", NovaClient.isEnabled("menu-fps-limit") && client.gui.screen() != null,
                () -> options.framerateLimit().get(),
                value -> options.framerateLimit().set(value), 30);

        // These two share the view-distance option. Use the tighter cap if both
        // are enabled, and restore the original value when both are disabled.
        boolean smartDistance = NovaClient.isEnabled("smart-view-distance");
        boolean distantDetail = NovaClient.isEnabled("distant-detail");
        boolean distanceActive = smartDistance || distantDetail;
        int distanceCap = smartDistance ? 8 : 12;
        sync("view-distance-cap", distanceActive,
                () -> options.renderDistance().get(),
                value -> options.renderDistance().set(value),
                Math.min(options.renderDistance().get(), distanceCap));

        sync("entity-distance", NovaClient.isEnabled("distant-detail"),
                () -> options.entityDistanceScaling().get(),
                value -> options.entityDistanceScaling().set(value), 0.75);

        sync("sensitivity", NovaClient.isEnabled("mouse-sensitivity"),
                () -> options.sensitivity().get(),
                value -> options.sensitivity().set(value), 0.5);

        sync("scroll-speed", NovaClient.isEnabled("scroll-speed") || NovaClient.isEnabled("hotbar-scroll"),
                () -> options.mouseWheelSensitivity().get(),
                value -> options.mouseWheelSensitivity().set(value), 2.0);

        sync("auto-jump-toggle", NovaClient.isEnabled("auto-jump-toggle"),
                () -> options.autoJump().get(),
                value -> options.autoJump().set(value), true);

        sync("sneak-toggle", NovaClient.isEnabled("sneak-toggle"),
                () -> options.toggleCrouch().get(),
                value -> options.toggleCrouch().set(value), true);

        // The "fast render" and "smooth lighting" modules intentionally share
        // the vanilla ambient-occlusion setting; smooth lighting takes priority.
        boolean aoFeature = NovaClient.isEnabled("fast-render") || NovaClient.isEnabled("smooth-lighting");
        boolean aoValue = NovaClient.isEnabled("smooth-lighting");
        sync("ambient-occlusion", aoFeature,
                () -> options.ambientOcclusion().get(),
                value -> options.ambientOcclusion().set(value), aoValue);

        sync("footstep-volume", NovaClient.isEnabled("footstep-volume"),
                () -> options.getSoundSourceOptionInstance(SoundSource.BLOCKS).get(),
                value -> options.getSoundSourceOptionInstance(SoundSource.BLOCKS).set(value), 0.7);

        sync("ambient-volume", NovaClient.isEnabled("ambient-volume"),
                () -> options.getSoundSourceOptionInstance(SoundSource.AMBIENT).get(),
                value -> options.getSoundSourceOptionInstance(SoundSource.AMBIENT).set(value), 0.7);

        sync("music-pauser", NovaClient.isEnabled("music-pauser") && client.gui.screen() != null,
                () -> options.getSoundSourceOptionInstance(SoundSource.MUSIC).get(),
                value -> options.getSoundSourceOptionInstance(SoundSource.MUSIC).set(value), 0.0);
    }

    private static <T> void sync(String id, boolean enabled, Supplier<T> getter, Consumer<T> setter, T activeValue) {
        if (enabled) {
            if (!ORIGINALS.containsKey(id)) ORIGINALS.put(id, getter.get());
            setter.accept(activeValue);
            return;
        }
        if (ORIGINALS.containsKey(id)) {
            @SuppressWarnings("unchecked")
            T original = (T) ORIGINALS.remove(id);
            setter.accept(original);
        }
    }
}
