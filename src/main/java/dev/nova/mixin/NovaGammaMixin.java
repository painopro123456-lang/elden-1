package dev.nova.mixin;
import dev.nova.NovaClient;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
@Mixin(LightmapRenderStateExtractor.class)
public abstract class NovaGammaMixin {
    @Redirect(method="extract", at=@At(value="INVOKE", target="Lnet/minecraft/client/OptionInstance;get()Ljava/lang/Object;", ordinal=1))
    private Object nova$overrideGamma(OptionInstance<?> option) {
        return NovaClient.isEnabled("fullbright") ? 15.0 : option.get();
    }
}
