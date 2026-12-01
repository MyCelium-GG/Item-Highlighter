package my.celium.org.itemhighlighter;

/**
 * How one item is highlighted.
 *
 * @param rgb    packed {@code 0xRRGGBB}
 * @param effect how that color moves
 */
public record Highlight(int rgb, HighlightEffect effect) {
    public Highlight {
        rgb &= 0xFFFFFF;
        effect = effect == null ? HighlightEffect.SOLID : effect;
    }

    /** The same highlight in a color the player picked, dropping an effect that would hide it. */
    public Highlight recolored(int newRgb) {
        return new Highlight(newRgb, effect.usesColor() ? effect : HighlightEffect.SOLID);
    }
}
