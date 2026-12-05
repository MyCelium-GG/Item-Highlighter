package my.celium.org.itemhighlighter.mixin;

import my.celium.org.itemhighlighter.ModGate;
import my.celium.org.itemhighlighter.client.SlotHighlight;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The highlight under every container slot's item (this copy: 26.4, slots are widgets). Drawn right
 * before the item, in the same coordinates the item uses.
 */
@Mixin(SlotWidget.class)
abstract class SlotGlowMixin {
    @Shadow
    @Final
    private Slot slot;

    @Inject(method = "extractWidgetRenderState", at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;item(Lnet/minecraft/world/item/ItemStack;III)V"),
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fakeItem(Lnet/minecraft/world/item/ItemStack;III)V")})
    private void itemhighlighter$glow(GuiGraphicsExtractor graphics, CallbackInfo info) {
        if (ModGate.on()) {
            SlotHighlight.draw(graphics, slot.getItem(), slot.x, slot.y);
        }
    }
}
