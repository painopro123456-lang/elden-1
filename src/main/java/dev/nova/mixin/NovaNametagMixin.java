package dev.nova.mixin;

import dev.nova.NovaClient;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Gives player name labels a clean cyan tint without changing their text. */
@Mixin(EntityRenderer.class)
public abstract class NovaNametagMixin {
    @Inject(method = "extractNameTags", at = @At("RETURN"))
    private void nova$stylePlayerName(Entity entity, EntityRenderState state,
                                      float partialTicks, CallbackInfo ci) {
        if (!NovaClient.isEnabled("nametag-style") || !(entity instanceof Player) || state.nameTag == null) return;
        Style style = state.nameTag.getStyle().withColor(0xB6E4FF).withBold(true);
        state.nameTag = state.nameTag.copy().withStyle(style);
    }
}
