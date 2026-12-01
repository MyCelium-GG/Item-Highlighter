package my.celium.org.itemhighlighter;

import java.util.Locale;

/** What a highlighted slot looks like. */
public enum SlotStyle {
    /** A soft glow with a bright edge. */
    GLOW,
    /** Only the bright edge. */
    FRAME,
    /** An evenly tinted slot. */
    FILL;

    /** The last part of its language key. */
    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }
}
