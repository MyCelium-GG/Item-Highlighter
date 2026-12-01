package my.celium.org.itemhighlighter.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/**
 * Drawing in the look of vanilla's own containers: the grey bevelled panel, recessed boxes, slots
 * and the creative-inventory scroller. Text colours are the ones that read
 * on the grey panel (vanilla's container label grey and darker status colours). Client only.
 */
final class VanillaUi {
    static final int BODY = 0xFFC6C6C6;
    static final int LIGHT = 0xFFFFFFFF;
    static final int SHADOW = 0xFF555555;
    static final int EDGE = 0xFF000000;
    static final int SLOT_DARK = 0xFF373737;
    static final int SLOT_FILL = 0xFF8B8B8B;

    /** Container labels ("Inventory", "Brewing Stand"). */
    static final int LABEL = 0xFF404040;
    static final int DIM = 0xFF6B6B6B;
    static final int GOOD = 0xFF2E6B1F;
    /** Hover and selection tint over grey, like vanilla's slot highlight. */
    static final int HOVER = 0x80FFFFFF;

    static final int SCROLLER_W = 12;
    static final int SCROLLER_H = 15;
    private static final Identifier SLOT = Identifier.withDefaultNamespace("container/slot");
    private static final Identifier SCROLLER = Identifier.withDefaultNamespace("container/creative_inventory/scroller");
    private static final Identifier SCROLLER_OFF =
            Identifier.withDefaultNamespace("container/creative_inventory/scroller_disabled");

    private VanillaUi() {
    }

    /** The grey container panel with the bevelled edge that every vanilla inventory has. */
    static void panel(GuiGraphicsExtractor gfx, int x, int y, int w, int h) {
        gfx.fill(x + 1, y, x + w - 1, y + 1, EDGE);
        gfx.fill(x + 1, y + h - 1, x + w - 1, y + h, EDGE);
        gfx.fill(x, y + 1, x + 1, y + h - 1, EDGE);
        gfx.fill(x + w - 1, y + 1, x + w, y + h - 1, EDGE);
        gfx.fill(x + 1, y + 1, x + w - 1, y + h - 1, BODY);
        gfx.fill(x + 1, y + 1, x + w - 3, y + 3, LIGHT);
        gfx.fill(x + 1, y + 1, x + 3, y + h - 3, LIGHT);
        gfx.fill(x + 3, y + h - 3, x + w - 1, y + h - 1, SHADOW);
        gfx.fill(x + w - 3, y + 3, x + w - 1, y + h - 1, SHADOW);
    }

    /** A recessed area (dark top-left edge, light bottom-right), filled with {@code fill}. */
    static void inset(GuiGraphicsExtractor gfx, int x, int y, int w, int h, int fill) {
        gfx.fill(x, y, x + w, y + h, fill);
        gfx.fill(x, y, x + w - 1, y + 1, SLOT_DARK);
        gfx.fill(x, y, x + 1, y + h - 1, SLOT_DARK);
        gfx.fill(x + 1, y + h - 1, x + w, y + h, LIGHT);
        gfx.fill(x + w - 1, y + 1, x + w, y + h, LIGHT);
    }

    /** An empty inventory slot, 18 x 18, from vanilla's own sprite. */
    static void slot(GuiGraphicsExtractor gfx, int x, int y) {
        gfx.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT, x, y, 18, 18);
    }

    /** The creative inventory's scrollbar: a recessed 14 px track with the scroller in it. */
    static void scrollbar(GuiGraphicsExtractor gfx, int x, int top, int height, int scroll, int maxScroll) {
        inset(gfx, x, top, SCROLLER_W + 2, height, SLOT_FILL);
        int travel = height - 2 - SCROLLER_H;
        int y = top + 1 + (maxScroll <= 0 ? 0 : travel * scroll / maxScroll);
        gfx.blitSprite(RenderPipelines.GUI_TEXTURED, maxScroll > 0 ? SCROLLER : SCROLLER_OFF, x + 1, y,
                SCROLLER_W, SCROLLER_H);
    }

    /** Label-style text: no shadow, cut with "..." when wider than {@code room}. */
    static void label(GuiGraphicsExtractor gfx, Font font, String text, int x, int y, int color, int room) {
        gfx.text(font, fit(font, text, room), x, y, color, false);
    }

    static String fit(Font font, String text, int room) {
        if (font.width(text) <= room) {
            return text;
        }
        return font.plainSubstrByWidth(text, Math.max(0, room - font.width("..."))) + "...";
    }
}
