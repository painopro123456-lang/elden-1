package dev.nova.mixin;

import dev.nova.NovaClient;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.client.renderer.culling.Frustum;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Additional distance culling for non-player entities. */
@Mixin(targets = "net.minecraft.client.renderer.entity.EntityRenderer")
public abstract class NovaEntityCullingMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void nova$cullDistantEntities(Entity entity, Frustum frustum,
                                          double cameraX, double cameraY, double cameraZ,
                                          CallbackInfoReturnable<Boolean> cir) {
        if (!NovaClient.isEnabled("entity-culling") || entity instanceof Player) return;
        double dx = entity.getX() - cameraX;
        double dy = entity.getY() - cameraY;
        double dz = entity.getZ() - cameraZ;
        if (dx * dx + dy * dy + dz * dz > 4096.0D) cir.setReturnValue(false);
    }
}
