package dev.nova;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;

/** One delayed retry after an unexpected multiplayer disconnect. */
public final class NovaReconnectModules {
    private static ServerData pendingServer;
    private static int waitTicks;
    private NovaReconnectModules() {}

    public static void initialize() {
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            if (!NovaClient.isEnabled("auto-reconnect") || client.isLocalServer()) {
                pendingServer = null;
                return;
            }
            ServerData server = client.getCurrentServer();
            if (server == null || server.ip == null || server.ip.isBlank()) {
                pendingServer = null;
                return;
            }
            pendingServer = server;
            waitTicks = 80;
        });
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> pendingServer = null);
        ClientTickEvents.END_CLIENT_TICK.register(NovaReconnectModules::tick);
    }

    private static void tick(Minecraft client) {
        if (pendingServer == null) return;
        if (!NovaClient.isEnabled("auto-reconnect")) {
            pendingServer = null;
            return;
        }
        if (--waitTicks > 0) return;

        // Only retry while Minecraft is showing the disconnect screen.
        // Leaving to the title screen or another menu cancels the retry.
        if (client.gui.screen() instanceof DisconnectedScreen disconnected) {
            ServerData server = pendingServer;
            pendingServer = null; // exactly one retry; no infinite reconnect loop
            ConnectScreen.startConnecting(disconnected, client,
                    ServerAddress.parseString(server.ip), server, false, null);
        } else if (client.gui.screen() != null) {
            pendingServer = null;
        }
    }
}
