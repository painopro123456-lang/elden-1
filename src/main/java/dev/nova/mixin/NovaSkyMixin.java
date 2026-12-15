package dev.nova.mixin;

import dev.nova.NovaClient;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Applies a restrained blue tint while preserving the base day/night sky brightness. */
@Mixin(SkyRenderer.class)
public abstract class NovaSkyMixin {
    @Inject(method = "extractRenderState", at = @At("RETURN"))
    private void nova$tintSky(ClientLevel level, float partialTicks, Camera camera,
                              SkyRenderState state, CallbackInfo ci) {
        if (!NovaClient.isEnabled("custom-sky")) return;
        int base = state.skyColor;
        int r = (base >> 16) & 255;
        int g = (base >> 8) & 255;
        int b = base & 255;
        int tintedR = (int) (r * 0.78F + 42 * 0.22F);
        int tintedG = (int) (g * 0.78F + 126 * 0.22F);
        int tintedB = (int) (b * 0.78F + 210 * 0.22F);
        state.skyColor = (tintedR << 16) | (tintedG << 8) | tintedB;
    }
}
