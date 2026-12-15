package dev.nova;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.EntityHitResult;

/** Client-side audio feedback and per-category volume control. */
public final class NovaAudioModules {
    private static final Map<String, SoundSource> SOURCES = new LinkedHashMap<>();
    private static final Map<String, Double> ORIGINALS = new LinkedHashMap<>();
    private static float previousHealth = -1.0F;
    private static boolean lowHealthLatched;
    private static boolean listenerRegistered;
    private static SoundInstance activeMusicInstance;
    private static String activeMusicId = "";
    private NovaAudioModules() {}

    static {
        SOURCES.put("music", SoundSource.MUSIC);
        SOURCES.put("records", SoundSource.RECORDS);
        SOURCES.put("weather", SoundSource.WEATHER);
        SOURCES.put("blocks", SoundSource.BLOCKS);
        SOURCES.put("hostile", SoundSource.HOSTILE);
        SOURCES.put("neutral", SoundSource.NEUTRAL);
        SOURCES.put("players", SoundSource.PLAYERS);
        SOURCES.put("ambient", SoundSource.AMBIENT);
        SOURCES.put("voice", SoundSource.VOICE);
    }

    public static void initialize() {
        ClientPreAttackCallback.EVENT.register((client, player, clickCount) -> {
            if (clickCount > 0 && NovaClient.isEnabled("hit-sounds")
                    && client.hitResult instanceof EntityHitResult) play(1.25F);
            return false;
        });
    }

    public static void tick(Minecraft client) {
        if (!listenerRegistered && client.getSoundManager() != null) {
            client.getSoundManager().addListener((sound, soundSet, range) -> {
                if (sound.getSource() == SoundSource.MUSIC) {
                    activeMusicInstance = sound;
                    activeMusicId = sound.getIdentifier().toString();
                }
            });
            listenerRegistered = true;
        }
        if (activeMusicInstance != null && !client.getSoundManager().isActive(activeMusicInstance)) {
            activeMusicInstance = null;
            activeMusicId = "";
        }
        applyVolumes(client);
        if (client.player == null) {
            previousHealth = -1.0F;
            lowHealthLatched = false;
            return;
        }

        float health = client.player.getHealth();
        if (previousHealth >= 0.0F && health < previousHealth - 0.05F
                && NovaClient.isEnabled("damage-cue")) {
            play(0.75F);
        }
        if (health <= 5.0F && !lowHealthLatched && NovaClient.isEnabled("low-health-alert")) {
            play(0.55F);
            lowHealthLatched = true;
        } else if (health > 7.0F) {
            lowHealthLatched = false;
        }
        previousHealth = health;
    }

    private static void applyVolumes(Minecraft client) {
        if (NovaClient.CONFIG == null || client.options == null) return;
        boolean masterEnabled = NovaClient.isEnabled("master-mixer");
        boolean groupsEnabled = NovaClient.isEnabled("sound-groups");
        boolean mufflerEnabled = NovaClient.isEnabled("sound-muffler");

        manageSource(client, "master", SoundSource.MASTER, masterEnabled, mufflerEnabled);
        for (var entry : SOURCES.entrySet()) {
            manageSource(client, entry.getKey(), entry.getValue(), groupsEnabled, mufflerEnabled);
        }
    }

    private static void manageSource(Minecraft client, String group, SoundSource source,
                                     boolean volumeControl, boolean muffler) {
        boolean active = volumeControl || (muffler && NovaClient.CONFIG.mutedSoundGroups.contains(group));
        var option = client.options.getSoundSourceOptionInstance(source);
        if (!active) {
            Double original = ORIGINALS.remove(group);
            if (original != null) option.set(original);
            return;
        }
        double original = ORIGINALS.computeIfAbsent(group, ignored -> option.get());
        double target = volumeControl
                ? NovaClient.CONFIG.soundVolumes.getOrDefault(group, original) : original;
        if (muffler && NovaClient.CONFIG.mutedSoundGroups.contains(group)) target = 0.0;
        option.set(Math.max(0.0, Math.min(1.0, target)));
    }

    public static boolean setVolume(String group, double level) {
        if (!isKnownGroup(group)) return false;
        NovaClient.CONFIG.soundVolumes.put(group.toLowerCase(), Math.max(0.0, Math.min(1.0, level)));
        NovaClient.CONFIG.save();
        return true;
    }

    public static boolean setMuted(String group, boolean muted) {
        if (!isKnownGroup(group) || "master".equalsIgnoreCase(group)) return false;
        String key = group.toLowerCase();
        if (muted) {
            if (!NovaClient.CONFIG.mutedSoundGroups.contains(key)) NovaClient.CONFIG.mutedSoundGroups.add(key);
        } else {
            NovaClient.CONFIG.mutedSoundGroups.remove(key);
        }
        NovaClient.CONFIG.save();
        return true;
    }

    public static boolean isKnownGroup(String group) {
        if (group == null) return false;
        String key = group.toLowerCase();
        return "master".equals(key) || SOURCES.containsKey(key);
    }

    public static List<String> hudLines(Minecraft client) {
        List<String> lines = new ArrayList<>();
        if (NovaClient.isEnabled("now-playing") && !activeMusicId.isBlank()) {
            lines.add("Music  " + activeMusicId);
        }
        if (NovaClient.isEnabled("master-mixer") || NovaClient.isEnabled("sound-groups")) {
            if (NovaClient.isEnabled("master-mixer")) {
                double level = client.options.getSoundSourceOptionInstance(SoundSource.MASTER).get();
                lines.add("Volume  Master " + Math.round(level * 100.0) + "%");
            }
            if (NovaClient.isEnabled("sound-groups")) {
                for (var entry : SOURCES.entrySet()) {
                    double level = client.options.getSoundSourceOptionInstance(entry.getValue()).get();
                    lines.add("Volume  " + entry.getKey() + " " + Math.round(level * 100.0) + "%");
                }
            }
        }
        if (NovaClient.isEnabled("sound-muffler") && !NovaClient.CONFIG.mutedSoundGroups.isEmpty()) {
            lines.add("Muted  " + String.join(", ", NovaClient.CONFIG.mutedSoundGroups));
        }
        return lines;
    }

    public static void playUiClick() {
        if (NovaClient.isEnabled("ui-click-sound")) play(1.0F);
    }
    public static void playChatSound() { play(1.35F); }
    public static void playMentionSound() { play(0.65F); }

    private static void play(float pitch) {
        Minecraft client = Minecraft.getInstance();
        if (client == null || client.getSoundManager() == null) return;
        client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, pitch));
    }
}
