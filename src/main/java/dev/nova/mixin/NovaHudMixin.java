package dev.nova.mixin;
import dev.nova.NovaClient;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Hud.class)
public abstract class NovaHudMixin {
    @Inject(method="extractCrosshair", at=@At("HEAD"), cancellable=true)
    private void nova$hideVanillaCrosshair(GuiGraphicsExtractor graphics, DeltaTracker tickCounter, CallbackInfo ci) {
        if (NovaClient.isEnabled("crosshair")) ci.cancel();
    }
}
