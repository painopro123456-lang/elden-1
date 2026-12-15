package dev.nova.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.nova.NovaClient;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Scales the first-person fire overlay down while preserving vanilla rendering. */
@Mixin(targets = "net.minecraft.client.renderer.ScreenEffectRenderer")
public abstract class NovaFireMixin {
    @Inject(method = "renderFireOverlay", at = @At("HEAD"))
    private static void nova$lowerFire(PoseStack poseStack, SubmitNodeCollector collector,
                                       TextureAtlasSprite sprite, CallbackInfo ci) {
        if (!NovaClient.isEnabled("low-fire")) return;
        poseStack.pushPose();
        poseStack.translate(0.0D, -0.28D, 0.0D);
        poseStack.scale(0.68F, 0.68F, 1.0F);
    }

    @Inject(method = "renderFireOverlay", at = @At("RETURN"))
    private static void nova$restoreFire(PoseStack poseStack, SubmitNodeCollector collector,
                                         TextureAtlasSprite sprite, CallbackInfo ci) {
        if (NovaClient.isEnabled("low-fire")) poseStack.popPose();
    }
}
