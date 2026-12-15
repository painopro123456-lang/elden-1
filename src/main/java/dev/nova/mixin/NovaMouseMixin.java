package dev.nova.mixin;
import dev.nova.NovaClient;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(MouseHandler.class)
public abstract class NovaMouseMixin {
    @Inject(method="onButton", at=@At("HEAD"))
    private void nova$recordCps(long window, MouseButtonInfo info, int action, CallbackInfo ci) {
        if (action == 1) NovaClient.recordClick(info.button());
    }
}
