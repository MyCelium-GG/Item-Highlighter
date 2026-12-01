package my.celium.org.itemhighlighter.client;

import com.mojang.blaze3d.platform.InputConstants;

import my.celium.org.client.MycelScreens;
import my.celium.org.itemhighlighter.HighlightKeys;
import my.celium.org.itemhighlighter.HighlightStats;
import my.celium.org.itemhighlighter.HighlightStore;
import my.celium.org.itemhighlighter.ItemHighlighterMod;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * The way into the menu: the highlight key (held item in the world, hovered
 * item in any inventory) and {@code /hl}. Key mappings do not fire while a
 * screen is open, so containers pass their key presses on. Client only.
 */
public final class HighlightClient {

    /** Registered by each loader. */
    public static final KeyMapping OPEN_KEY = new KeyMapping("key.itemhighlighter.open",
            KeyInput.KEYBOARD, InputConstants.KEY_H, KeyMapping.Category.INVENTORY);

    private static boolean menuRequested;
    private static AbstractContainerScreen<?> requestedParent;
    private static ItemStack requestedItem = ItemStack.EMPTY;

    private HighlightClient() {
    }

    /** Opens the menu on the next tick, so it survives the chat screen closing after a command. */
    static void requestMenu(AbstractContainerScreen<?> parent, ItemStack item) {
        requestedParent = parent;
        requestedItem = item == null ? ItemStack.EMPTY : item.copy();
        menuRequested = true;
    }

    /** Runs every client tick on every loader. */
    public static void tick(Minecraft minecraft) {
        if (minecraft == null) {
            return;
        }
        if (minecraft.player == null) {
            menuRequested = false;
            return;
        }
        while (OPEN_KEY.consumeClick()) {
            if (MycelScreens.current() == null) {
                requestMenu(null, minecraft.player.getMainHandItem());
            }
        }
        if (menuRequested) {
            menuRequested = false;
            MycelScreens.open(new HighlightScreen(requestedParent, requestedItem));
            requestedParent = null;
            requestedItem = ItemStack.EMPTY;
        }
    }

    /**
     * The highlight key in a container, over an item: opens the menu on it, or with Shift marks or
     * unmarks it right away with the highlight used last. Returns whether the key was used.
     */
    public static boolean keyPressed(AbstractContainerScreen<?> screen, Slot hovered, KeyEvent event) {
        if (!ItemHighlighterMod.isModEnabled() || hovered == null || !hovered.hasItem()
                || screen.getFocused() instanceof EditBox || !OPEN_KEY.matches(event)) {
            return false;
        }
        if (event.hasShiftDown()) {
            toggle(hovered.getItem());
        } else {
            requestMenu(screen, hovered.getItem());
        }
        return true;
    }

    private static void toggle(ItemStack stack) {
        String key = HighlightKeys.keyFor(stack);
        HighlightStats.count("quick_toggle");
        if (!HighlightStore.remove(key)) {
            HighlightStore.set(key, HighlightStore.lastUsed());
        }
    }
}
