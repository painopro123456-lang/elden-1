package dev.nova;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;


public final class NovaClient implements ClientModInitializer {
    public static final String MOD_ID = "nova";
    public static NovaConfig CONFIG;
    private static KeyMapping openMenuKey;
    private static KeyMapping zoomHoldKey;
    private static KeyMapping quickInventoryKey;
    private static boolean shaderRefreshWasEnabled;
    private static final KeyMapping[] NUMPAD_HOTBAR_KEYS = new KeyMapping[9];
    private static boolean zooming;
    private static int savedFov = -1;
    private static final Set<String> LAST_KEY_STATE = new HashSet<>();
    private static final Set<String> FAILED_GUARDS = new HashSet<>();
    private static final ArrayDeque<Long> LEFT_CLICKS = new ArrayDeque<>();
    private static final ArrayDeque<Long> RIGHT_CLICKS = new ArrayDeque<>();
    private static boolean wasDead;
    private static boolean wasInWorld;
    private static boolean lastChunkBordersEnabled;
    private static DebugScreenEntryStatus savedChunkBorderStatus;
    private static long playTicks;
    private static long lastLeftClickNanos;
    private static long lastRightClickNanos;

    @Override
    public void onInitializeClient() {
        NovaModules.load();
        CONFIG = NovaConfig.load();
        runSafely("chat features initialization", NovaChatModules::initialize);
        runSafely("reconnect features initialization", NovaReconnectModules::initialize);
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "main")
        );
        openMenuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.nova.open_menu", NovaPlatform.inputCode("KEY_RSHIFT"), category
        ));
        zoomHoldKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.nova.hold_zoom", NovaPlatform.inputCode("KEY_C"), category
        ));
        quickInventoryKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.nova.quick_inventory", NovaPlatform.inputCode("KEY_I"), category
        ));
        for (int i = 0; i < NUMPAD_HOTBAR_KEYS.length; i++) {
            NUMPAD_HOTBAR_KEYS[i] = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                    "key.nova.hotbar_numpad_" + (i + 1),
                    NovaPlatform.inputCode("KEY_NUMPAD" + (i + 1)), category
            ));
        }
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(MOD_ID, "main_hud"),
                (graphics, tickCounter) -> runSafely("HUD render", () -> NovaHud.render(graphics, tickCounter)));
        ClientTickEvents.END_CLIENT_TICK.register(NovaClient::tick);
        System.out.println("[Nova] Loaded " + NovaModules.all().size() + " catalogue modules; "
                + NovaModules.implementedCount() + " are implemented in this build.");
    }


    /**
     * Isolates optional client features so one incompatible module cannot take
     * down the whole Minecraft client. A failed feature is disabled for this
     * session and logged once; core game ticks continue normally.
     */
    private static void runSafely(String feature, Runnable action) {
        if (FAILED_GUARDS.contains(feature)) return;
        try {
            action.run();
        } catch (RuntimeException | LinkageError exception) {
            if (FAILED_GUARDS.add(feature)) {
                System.err.println("[Nova] Disabled failing feature for this session: " + feature);
                exception.printStackTrace(System.err);
            }
        }
    }

    private static void tick(Minecraft client) {
        boolean currentlyInWorld = client.level != null;
        if (wasInWorld && !currentlyInWorld && isEnabled("memory-tuner")) {
            // A hint to the JVM: reclaim unreachable client resources after leaving a world.
            System.gc();
        }
        wasInWorld = currentlyInWorld;
        runSafely("HUD tick", () -> NovaHud.tick(client));
        runSafely("utility modules", () -> NovaUtilityModules.tick(client));
        runSafely("option modules", () -> NovaOptionModules.tick(client));
        runSafely("audio modules", () -> NovaAudioModules.tick(client));
        runSafely("resource refresh", () -> handleShaderRefresh(client));
        runSafely("quick inventory", () -> handleQuickInventoryKey(client));
        runSafely("chunk border display", () -> syncChunkBorders(client));
        runSafely("hotbar key handling", () -> handleHotbarKeys(client));
        runSafely("screenshot helper", NovaClipboardScreenshot::tick);
        while (openMenuKey.consumeClick()) {
            if (client.gui.screen() == null) client.gui.setScreen(new NovaScreen());
        }
        Player player = client.player;
        if (player == null || client.level == null) {
            wasDead = false;
            restoreZoom(client);
            return;
        }
        runSafely("player state and movement features", () -> {
            playTicks++;
            if (player.getHealth() <= 0.0F && !wasDead) {
                CONFIG.lastDeath = player.blockPosition().toShortString();
                CONFIG.save();
                wasDead = true;
            } else if (player.getHealth() > 0.0F) {
                wasDead = false;
            }
            if (client.gui.screen() == null) {
                runSafely("module keybinds", () -> pollModuleKeybinds(client));
                if (isEnabled("sprint") && player.getDeltaMovement().horizontalDistanceSqr() > 0.00001) {
                    player.setSprinting(true);
                }
            }
            boolean shouldZoom = isEnabled("zoom") && client.gui.screen() == null && zoomHoldKey.isDown();
            if (shouldZoom) {
                if (!zooming) savedFov = client.options.fov().get();
                if (savedFov >= 0) client.options.fov().set(Math.max(30, Math.min(110, (int) (savedFov / 2.5F))));
                zooming = true;
            } else {
                restoreZoom(client);
            }
        });
    }

    private static void handleHotbarKeys(Minecraft client) {
        if (client.player == null || client.gui.screen() != null) return;
        for (int slot = 0; slot < NUMPAD_HOTBAR_KEYS.length; slot++) {
            while (NUMPAD_HOTBAR_KEYS[slot].consumeClick()) {
                if (isEnabled("number-key-swap")) {
                    client.player.getInventory().setSelectedSlot(slot);
                }
            }
        }
    }

    private static void handleShaderRefresh(Minecraft client) {
        boolean enabled = isEnabled("shader-cache");
        if (enabled && !shaderRefreshWasEnabled) {
            client.reloadResourcePacks();
            CONFIG.setEnabled("shader-cache", false);
        }
        shaderRefreshWasEnabled = enabled;
    }

    private static void handleQuickInventoryKey(Minecraft client) {
        while (quickInventoryKey.consumeClick()) {
            if (!isEnabled("quick-swap-keys") || client.player == null) continue;
            if (client.gui.screen() instanceof InventoryScreen) {
                client.gui.setScreen(null);
            } else if (client.gui.screen() == null) {
                client.gui.setScreen(new InventoryScreen(client.player));
            }
        }
    }

    private static void syncChunkBorders(Minecraft client) {
        boolean enabled = isEnabled("chunk-borders");
        if (enabled == lastChunkBordersEnabled) return;

        Identifier entryId = Identifier.fromNamespaceAndPath("minecraft", "chunk_borders");
        if (enabled) {
            savedChunkBorderStatus = client.debugEntries.getStatus(entryId);
            client.debugEntries.setStatus(entryId, DebugScreenEntryStatus.ALWAYS_ON);
        } else if (savedChunkBorderStatus != null) {
            client.debugEntries.setStatus(entryId, savedChunkBorderStatus);
            savedChunkBorderStatus = null;
        }

        client.debugEntries.save();
        client.debugEntries.rebuildCurrentList();
        if (client.levelExtractor != null) {
            client.levelExtractor.debugRenderer.refreshRendererList();
        }
        lastChunkBordersEnabled = enabled;
    }

    private static void restoreZoom(Minecraft client) {
        if (zooming) {
            if (savedFov >= 0) client.options.fov().set(Math.max(30, Math.min(110, savedFov)));
            savedFov = -1;
            zooming = false;
        }
    }

    private static void pollModuleKeybinds(Minecraft client) {
        for (NovaModule module : NovaModules.all()) {
            if (!module.implemented) continue;
            int key = CONFIG.getKeybind(module.id);
            if (key < 0) continue;
            boolean down = NovaPlatform.isKeyDown(client, key);
            boolean wasDown = LAST_KEY_STATE.contains(module.id);
            if (down && !wasDown) CONFIG.setEnabled(module.id, !CONFIG.isEnabled(module.id));
            if (down) LAST_KEY_STATE.add(module.id);
            else LAST_KEY_STATE.remove(module.id);
        }
    }

    public static boolean isEnabled(String moduleId) {
        return CONFIG != null && CONFIG.isEnabled(moduleId);
    }

    public static void setEnabled(String moduleId, boolean value) {
        if (CONFIG != null) CONFIG.setEnabled(moduleId, value);
    }

    public static void recordClick(int button) {
        long now = System.nanoTime();
        ArrayDeque<Long> queue = button == NovaPlatform.inputCode("MOUSE_BUTTON_LEFT") ? LEFT_CLICKS
                : button == NovaPlatform.inputCode("MOUSE_BUTTON_RIGHT") ? RIGHT_CLICKS : null;
        if (queue == null) return;
        queue.addLast(now);
        if (button == NovaPlatform.inputCode("MOUSE_BUTTON_LEFT")) lastLeftClickNanos = now;
        else lastRightClickNanos = now;
        trim(queue, now);
    }

    private static void trim(ArrayDeque<Long> queue, long now) {
        while (!queue.isEmpty() && now - queue.peekFirst() > 1_000_000_000L) queue.removeFirst();
    }

    public static int getCps(int button) {
        long now = System.nanoTime();
        ArrayDeque<Long> queue = button == NovaPlatform.inputCode("MOUSE_BUTTON_LEFT") ? LEFT_CLICKS : RIGHT_CLICKS;
        trim(queue, now);
        return queue.size();
    }

    public static long getPlayTicks() { return playTicks; }
    public static long getLastClickDelayMillis(int button) {
        long last = button == NovaPlatform.inputCode("MOUSE_BUTTON_LEFT") ? lastLeftClickNanos : lastRightClickNanos;
        return last == 0L ? -1L : Math.max(0L, (System.nanoTime() - last) / 1_000_000L);
    }
}
