package dev.nova.mixin;

import dev.nova.NovaClient;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import org.joml.Vector3f;
import org.joml.Vector3fc;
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
        Vector3fc base = state.skyColor;
        float tintedR = base.x() * 0.78F + (42.0F / 255.0F) * 0.22F;
        float tintedG = base.y() * 0.78F + (126.0F / 255.0F) * 0.22F;
        float tintedB = base.z() * 0.78F + (210.0F / 255.0F) * 0.22F;
        state.skyColor = new Vector3f(tintedR, tintedG, tintedB);
    }
}
