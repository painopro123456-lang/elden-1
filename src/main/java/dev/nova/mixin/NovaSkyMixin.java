package dev.nova.mixin;

import dev.nova.NovaClient;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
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
            Field skyColor = state.getClass().getField("skyColor");
            Object base = skyColor.get(state);
            if (base instanceof Number packed) {
                int color = packed.intValue();
                int r = (color >> 16) & 255;
                int g = (color >> 8) & 255;
                int b = color & 255;
                int tintedR = (int) (r * 0.78F + 42 * 0.22F);
                int tintedG = (int) (g * 0.78F + 126 * 0.22F);
                int tintedB = (int) (b * 0.78F + 210 * 0.22F);
                skyColor.setInt(state, (tintedR << 16) | (tintedG << 8) | tintedB);
            } else if (base != null) {
                Method x = base.getClass().getMethod("x");
                Method y = base.getClass().getMethod("y");
                Method z = base.getClass().getMethod("z");
                float r = ((Number) x.invoke(base)).floatValue();
                float g = ((Number) y.invoke(base)).floatValue();
                float b = ((Number) z.invoke(base)).floatValue();
                Class<?> vectorType = Class.forName("org.joml.Vector3f");
                Constructor<?> constructor = vectorType.getConstructor(float.class, float.class, float.class);
                Object tinted = constructor.newInstance(
                        r * 0.78F + (42.0F / 255.0F) * 0.22F,
                        g * 0.78F + (126.0F / 255.0F) * 0.22F,
                        b * 0.78F + (210.0F / 255.0F) * 0.22F
                );
                skyColor.set(state, tinted);
            }
        } catch (ReflectiveOperationException ignored) {
            // The optional sky tint is skipped if a backend changes its render-state representation.
        }
    }
}
