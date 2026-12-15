package dev.nova.mixin;

import dev.nova.NovaAudioModules;
import dev.nova.NovaClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Plays a local notification only when the local player collects an item. */
@Mixin(ClientPacketListener.class)
public abstract class NovaPickupAlertMixin {
    @Inject(method = "handleTakeItemEntity", at = @At("TAIL"))
    private void nova$notifyPickup(ClientboundTakeItemEntityPacket packet, CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();
        if (NovaClient.isEnabled("hit-sounds") && client.player != null
                && packet.getPlayerId() == client.player.getId()) {
            NovaAudioModules.playPickupAlert();
        }
    }
}
