package my.celium.org.itemhighlighter.mixin;

import my.celium.org.itemhighlighter.ModGate;
import my.celium.org.itemhighlighter.client.HighlightClient;
import my.celium.org.itemhighlighter.client.SlotHighlight;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Every container: the highlight under a slot's item, and the highlight key over it. */
@Mixin(AbstractContainerScreen.class)
abstract class ContainerScreenMixin {
    @Shadow
    protected Slot hoveredSlot;

    @Inject(method = "extractSlot", at = @At("HEAD"))
    private void itemhighlighter$glow(GuiGraphicsExtractor graphics, Slot slot, int mouseX, int mouseY, CallbackInfo info) {
        if (ModGate.on()) {
            SlotHighlight.draw(graphics, slot.getItem(), slot.x, slot.y);
        }
    }

    /** Runs after search boxes had their chance at the key, so typing never opens the menu. */
    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void itemhighlighter$key(KeyEvent event, CallbackInfoReturnable<Boolean> info) {
        if (ModGate.on() && HighlightClient.keyPressed((AbstractContainerScreen<?>) (Object) this, hoveredSlot, event)) {
            info.setReturnValue(true);
        }
    }
}
