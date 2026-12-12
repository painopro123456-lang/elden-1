package dev.nova.mixin;

import dev.nova.module.FullbrightModule;
import net.minecraft.client.renderer.state.LightmapRenderState;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Applies a white night-vision contribution to the lightmap without adding a potion effect. */
@Mixin(LightmapRenderStateExtractor.class)
public abstract class LightmapRenderStateExtractorMixin {
    private static final Vector3f NOVA_WHITE = new Vector3f(1.0F, 1.0F, 1.0F);

    @Inject(method = "extract", at = @At("TAIL"))
    private void nova$applyFullbright(LightmapRenderState state, float partialTick, CallbackInfo ci) {
        if (FullbrightModule.isActive()) {
            state.nightVisionEffectIntensity = 1.0F;
            state.nightVisionColor = NOVA_WHITE;
        }
    }
}
