package dev.nova.mixin;
import dev.nova.NovaClient;
import dev.nova.NovaPlatform;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import com.mojang.blaze3d.platform.InputConstants;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(MouseHandler.class)
public abstract class NovaMouseMixin {
    @Inject(method="onButton", at=@At("HEAD"))
    private void nova$recordCps(long window, MouseButtonInfo info, int action, CallbackInfo ci) {
        if (action == NovaPlatform.inputCode("PRESS")) NovaClient.recordClick(info.button());
    }
}
