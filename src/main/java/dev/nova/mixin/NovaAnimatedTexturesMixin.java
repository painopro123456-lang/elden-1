package dev.nova.mixin;

import dev.nova.NovaClient;
import net.minecraft.client.renderer.texture.TextureAtlas;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Pauses animated atlas frames while the performance module is enabled. */
@Mixin(TextureAtlas.class)
public abstract class NovaAnimatedTexturesMixin {
    @Inject(method = "tickAnimatedSprites", at = @At("HEAD"), cancellable = true)
    private void nova$pauseAnimatedTextures(CallbackInfo ci) {
        if (NovaClient.isEnabled("animated-textures")) ci.cancel();
    }
}
