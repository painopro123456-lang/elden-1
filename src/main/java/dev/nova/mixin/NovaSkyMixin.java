package dev.nova.mixin;

import dev.nova.NovaClient;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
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

        try {
            // 26.2 stores skyColor as an RGB int; 26.3 stores it as a Vector3fc.
            Field colorField = state.getClass().getField("skyColor");
            Object value = colorField.get(state);
            if (value instanceof Number packed) {
                int base = packed.intValue();
                int r = (base >> 16) & 255;
                int g = (base >> 8) & 255;
                int b = base & 255;
                int tintedR = (int) (r * 0.78F + 42 * 0.22F);
                int tintedG = (int) (g * 0.78F + 126 * 0.22F);
                int tintedB = (int) (b * 0.78F + 210 * 0.22F);
                colorField.setInt(state, (tintedR << 16) | (tintedG << 8) | tintedB);
                return;
            }

            if (value != null) {
                Method xMethod = value.getClass().getMethod("x");
                Method yMethod = value.getClass().getMethod("y");
                Method zMethod = value.getClass().getMethod("z");
                float r = ((Number) xMethod.invoke(value)).floatValue();
                float g = ((Number) yMethod.invoke(value)).floatValue();
                float b = ((Number) zMethod.invoke(value)).floatValue();
                org.joml.Vector3f tinted = new org.joml.Vector3f(
                        r * 0.78F + (42.0F / 255.0F) * 0.22F,
                        g * 0.78F + (126.0F / 255.0F) * 0.22F,
                        b * 0.78F + (210.0F / 255.0F) * 0.22F
                );
                colorField.set(state, tinted);
            }
        } catch (ReflectiveOperationException exception) {
            System.err.println("[Nova] Could not apply custom sky tint: " + exception.getMessage());
        }
    }
}
