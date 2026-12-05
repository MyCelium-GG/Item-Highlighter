package my.celium.org.itemhighlighter.mixin;

import my.celium.org.itemhighlighter.ModGate;
import my.celium.org.itemhighlighter.client.SlotHighlight;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The highlight under every container slot's item (this copy: 26.1 to 26.3, the screen draws its slots). */
@Mixin(AbstractContainerScreen.class)
abstract class SlotGlowMixin {
    @Inject(method = "extractSlot", at = @At("HEAD"))
    private void itemhighlighter$glow(GuiGraphicsExtractor graphics, Slot slot, int mouseX, int mouseY, CallbackInfo info) {
        if (ModGate.on()) {
            SlotHighlight.draw(graphics, slot.getItem(), slot.x, slot.y);
        }
    }
}
