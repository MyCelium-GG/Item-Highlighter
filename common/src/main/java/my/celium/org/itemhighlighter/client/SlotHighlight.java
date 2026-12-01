package my.celium.org.itemhighlighter.client;

import my.celium.org.itemhighlighter.Highlight;
import my.celium.org.itemhighlighter.HighlightEffect;
import my.celium.org.itemhighlighter.HighlightStore;
import my.celium.org.itemhighlighter.ItemHighlighterMod;
import my.celium.org.itemhighlighter.SlotStyle;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/**
 * The highlight look, shared by the hotbar, every container and the menu's preview. Drawn before
 * the item, so the icon, its count and its durability bar stay as vanilla draws them. Client only.
 */
public final class SlotHighlight {
    private static final int SIZE = 16;
    /** Border pixels of a 16 x 16 square without its corners, clockwise from the top left. */
    private static final int SIDE = SIZE - 2;
    private static final Identifier GLOW = Identifier.fromNamespaceAndPath(ItemHighlighterMod.ID, "glow");

    private SlotHighlight() {
    }

    /** Draws a stack's highlight, if it has one, in the 16 x 16 slot at {@code (x, y)}. Never throws. */
    public static void draw(GuiGraphicsExtractor gfx, ItemStack stack, int x, int y) {
        try {
            if (!ItemHighlighterMod.isModEnabled() || !ItemHighlighterMod.hotbarHighlight.get()) {
                return;
            }
            Highlight highlight = HighlightStore.of(stack);
            if (highlight != null) {
                draw(gfx, highlight, ItemHighlighterMod.slotStyle.get(), x, y);
            }
        } catch (RuntimeException e) {
            // Cosmetic: never break the frame.
        }
    }

    /** Draws a highlight in the 16 x 16 slot at {@code (x, y)}. */
    static void draw(GuiGraphicsExtractor gfx, Highlight highlight, SlotStyle style, int x, int y) {
        long now = ItemHighlighterMod.effectTime();
        HighlightEffect effect = highlight.effect();
        float strength = effect.strength(now);
        int tint = effect.tint(highlight.rgb(), now);
        switch (style) {
            case GLOW -> gfx.blitSprite(RenderPipelines.GUI_TEXTURED, GLOW, x, y, SIZE, SIZE, argb(tint, strength));
            case FILL -> gfx.fill(x, y, x + SIZE, y + SIZE, argb(tint, 0.7f * strength));
            case FRAME -> gfx.fill(x + 1, y + 1, x + SIZE - 1, y + SIZE - 1, argb(tint, 0.18f * strength));
        }
        if (style != SlotStyle.FILL || effect.varies()) {
            border(gfx, highlight, now, x, y, strength);
        }
    }

    /** One pixel around the slot's inside, corners left open so it reads as rounded. */
    private static void border(GuiGraphicsExtractor gfx, Highlight highlight, long now, int x, int y, float strength) {
        int total = SIDE * 4;
        int from = 0;
        int color = colorAt(highlight, 0, total, now);
        for (int pixel = 1; pixel <= total; pixel++) {
            int next = pixel == total ? -1 : colorAt(highlight, pixel, total, now);
            if (next != color || pixel % SIDE == 0) {
                run(gfx, x, y, from, pixel, argb(color, strength));
                from = pixel;
                color = next;
            }
        }
    }

    private static int colorAt(Highlight highlight, int pixel, int total, long now) {
        return highlight.effect().border(highlight.rgb(), pixel * HighlightEffect.SEGMENTS / total, now);
    }

    /** Fills border pixels {@code from} to {@code to} (exclusive), which lie on one side. */
    private static void run(GuiGraphicsExtractor gfx, int x, int y, int from, int to, int argb) {
        int a = from % SIDE;
        int b = a + to - from;
        int far = SIZE - 1;
        switch (from / SIDE) {
            case 0 -> gfx.fill(x + 1 + a, y, x + 1 + b, y + 1, argb);
            case 1 -> gfx.fill(x + far, y + 1 + a, x + SIZE, y + 1 + b, argb);
            case 2 -> gfx.fill(x + far - b, y + far, x + far - a, y + SIZE, argb);
            default -> gfx.fill(x, y + far - b, x + 1, y + far - a, argb);
        }
    }

    private static int argb(int rgb, float alpha) {
        return Math.round(Math.max(0f, Math.min(1f, alpha)) * 255) << 24 | rgb & 0xFFFFFF;
    }
}
