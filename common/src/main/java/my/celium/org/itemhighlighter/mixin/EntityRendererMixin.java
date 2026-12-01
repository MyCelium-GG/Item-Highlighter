package my.celium.org.itemhighlighter.mixin;

import my.celium.org.itemhighlighter.ModGate;
import my.celium.org.itemhighlighter.client.WorldHighlight;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Outlines highlighted dropped items and item frames, in any color and without touching the entity. */
@Mixin(EntityRenderer.class)
abstract class EntityRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;F)V",
            at = @At("TAIL"))
    private void itemhighlighter$outline(Entity entity, EntityRenderState state, float partialTicks, CallbackInfo info) {
        if (ModGate.on()) {
            int color = WorldHighlight.outlineFor(entity);
            if (color != EntityRenderState.NO_OUTLINE) {
                state.outlineColor = color;
            }
        }
    }
}
