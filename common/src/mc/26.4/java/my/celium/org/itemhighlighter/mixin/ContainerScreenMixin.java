package my.celium.org.itemhighlighter.mixin;

import my.celium.org.itemhighlighter.ModGate;
import my.celium.org.itemhighlighter.client.HighlightClient;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Every container: the highlight key over the hovered slot (this copy: 26.4, slots are widgets). */
@Mixin(AbstractContainerScreen.class)
abstract class ContainerScreenMixin {
    @Shadow
    protected abstract SlotWidget getHoveredSlot();

    @Unique
    private Slot itemhighlighter$hoveredSlot() {
        SlotWidget widget = getHoveredSlot();
        return widget == null ? null : widget.slot();
    }

    /** Runs after search boxes had their chance at the key, so typing never opens the menu. */
    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void itemhighlighter$key(KeyEvent event, CallbackInfoReturnable<Boolean> info) {
        if (ModGate.on() && HighlightClient.keyPressed((AbstractContainerScreen<?>) (Object) this, itemhighlighter$hoveredSlot(), event)) {
            info.setReturnValue(true);
        }
    }
}
