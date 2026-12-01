package my.celium.org.itemhighlighter.client;

import my.celium.org.itemhighlighter.Highlight;
import my.celium.org.itemhighlighter.HighlightStore;
import my.celium.org.itemhighlighter.ItemHighlighterMod;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

/** The outline around highlighted dropped items and item frames. Client only. */
public final class WorldHighlight {
    private WorldHighlight() {
    }

    /** Opaque outline color for an entity, or 0 for none. Runs for every visible entity, every frame. */
    public static int outlineFor(Entity entity) {
        ItemStack stack = displayedItem(entity);
        if (stack == null || stack.isEmpty()) {
            return 0;
        }
        try {
            if (!ItemHighlighterMod.isModEnabled() || !ItemHighlighterMod.worldGlow.get()) {
                return 0;
            }
            Highlight highlight = HighlightStore.of(stack);
            return highlight == null ? 0
                    : 0xFF000000 | highlight.effect().outline(highlight.rgb(), ItemHighlighterMod.effectTime());
        } catch (RuntimeException e) {
            // Cosmetic: never break the frame.
            return 0;
        }
    }

    /** The item an entity shows: frame contents or dropped stack. */
    private static ItemStack displayedItem(Entity entity) {
        if (entity instanceof ItemFrame frame) {
            return frame.getItem();
        }
        return entity instanceof ItemEntity item ? item.getItem() : null;
    }
}
