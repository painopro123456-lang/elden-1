package dev.nova.mixin;

import dev.nova.NovaClient;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keeps dropped item stacks flat and still instead of bobbing and spinning. */
@Mixin(ItemEntityRenderer.class)
public abstract class NovaItemPhysicsMixin {
    @Inject(method = "extractRenderState", at = @At("RETURN"))
    private void nova$flattenDroppedItem(ItemEntity entity, ItemEntityRenderState state,
                                         float partialTicks, CallbackInfo ci) {
        if (!NovaClient.isEnabled("item-physics")) return;
        state.bobOffset = 0.0F;
        state.ageInTicks = 0.0F;
    }
}
