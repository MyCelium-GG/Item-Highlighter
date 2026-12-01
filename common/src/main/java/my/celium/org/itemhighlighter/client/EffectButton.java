package my.celium.org.itemhighlighter.client;

import java.util.function.Supplier;

import my.celium.org.itemhighlighter.Highlight;
import my.celium.org.itemhighlighter.HighlightEffect;
import my.celium.org.itemhighlighter.ItemHighlighterMod;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;

/** A slot that shows one effect live, in the color being edited. Client only. */
final class EffectButton extends AbstractButton {
    static final int SIZE = 18;

    private final HighlightEffect effect;
    private final Supplier<Highlight> current;
    private final Runnable action;

    EffectButton(int x, int y, HighlightEffect effect, Supplier<Highlight> current, Runnable action) {
        super(x, y, SIZE, SIZE, Component.translatable("itemhighlighter.effect." + effect.id()));
        this.effect = effect;
        this.current = current;
        this.action = action;
        setTooltip(Tooltip.create(getMessage()));
    }

    @Override
    public void onPress(InputWithModifiers input) {
        action.run();
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float a) {
        VanillaUi.slot(gfx, getX(), getY());
        SlotHighlight.draw(gfx, new Highlight(current.get().rgb(), effect), ItemHighlighterMod.slotStyle.get(), getX() + 1, getY() + 1);
        if (isHoveredOrFocused()) {
            gfx.fill(getX() + 1, getY() + 1, getX() + SIZE - 1, getY() + SIZE - 1, VanillaUi.HOVER);
        }
        if (current.get().effect() == effect) {
            gfx.outline(getX() - 1, getY() - 1, SIZE + 2, SIZE + 2, 0xFFFFFFFF);
            gfx.outline(getX(), getY(), SIZE, SIZE, 0xFF000000);
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
