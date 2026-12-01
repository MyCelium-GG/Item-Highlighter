package my.celium.org.itemhighlighter.mixin;

import my.celium.org.itemhighlighter.ModGate;
import my.celium.org.itemhighlighter.client.SlotHighlight;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The highlight under hotbar and offhand items. The class that draws the hotbar differs between
 * Minecraft lines; this is the 26.3 copy (one per line in common/src/mc).
 */
@Mixin(Hud.class)
abstract class HotbarMixin {
    @Inject(method = "extractSlot", at = @At("HEAD"))
    private void itemhighlighter$glow(GuiGraphicsExtractor graphics, int x, int y, DeltaTracker deltaTracker, Player player,
            ItemStack itemStack, int seed, CallbackInfo info) {
        if (ModGate.on()) {
            SlotHighlight.draw(graphics, itemStack, x, y);
        }
    }
}
