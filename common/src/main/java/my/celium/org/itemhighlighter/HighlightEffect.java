package my.celium.org.itemhighlighter;

import java.util.Locale;

/**
 * How a highlight is colored over time. Everything here is a pure function of the item's color, a
 * position around the slot's border and the time in milliseconds. Safe for headless tests.
 */
public enum HighlightEffect {
    /** The item's own color. */
    SOLID,
    /** The item's own color, fading in and out. */
    PULSE,
    /** Every hue, travelling around the slot. */
    RAINBOW,
    /** Red and white stripes travelling around the slot. */
    CANDY_CANE,
    /** A string of red, gold, green and blue bulbs that take turns lighting up. */
    LIGHTS;

    /** How many parts the border is drawn in; stripes and bulbs divide it evenly. */
    public static final int SEGMENTS = 32;

    static final int CANDY_RED = 0xD8232F;
    static final int CANDY_WHITE = 0xFFF6F0;
    private static final int PINE = 0x3F8F4A;
    private static final int[] BULBS = {0xFF3B3B, 0xFFC83A, 0x3FD65A, 0x4AA8FF};
    private static final int SEGMENTS_PER_STRIPE = 4;
    private static final int SEGMENTS_PER_BULB = 2;
    private static final long PULSE_MS = 1800;
    private static final long RAINBOW_MS = 4000;
    private static final long CANDY_MS = 1600;
    private static final long BULB_MS = 600;

    /** The name in the save file and the language keys. */
    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** The effect saved as {@code id}; {@link #SOLID} when there is none by that name. */
    public static HighlightEffect byId(String id) {
        for (HighlightEffect effect : values()) {
            if (effect.id().equals(id)) {
                return effect;
            }
        }
        return SOLID;
    }

    /** Whether the item's own color shows. The others bring their own colors. */
    public boolean usesColor() {
        return this == SOLID || this == PULSE;
    }

    /** Whether the border has more than one color at a time. */
    public boolean varies() {
        return !usesColor();
    }

    /** Packed color of border part {@code segment} (clockwise from the top left). */
    public int border(int rgb, int segment, long millis) {
        int s = Math.floorMod(segment, SEGMENTS);
        return switch (this) {
            case SOLID, PULSE -> rgb & 0xFFFFFF;
            case RAINBOW -> HighlightColor.hsv((float) s / SEGMENTS - phase(millis, RAINBOW_MS), 0.75f, 1f);
            case CANDY_CANE -> {
                int shift = (int) (phase(millis, CANDY_MS) * SEGMENTS_PER_STRIPE * 2);
                yield Math.floorMod(s - shift, SEGMENTS_PER_STRIPE * 2) < SEGMENTS_PER_STRIPE ? CANDY_RED : CANDY_WHITE;
            }
            case LIGHTS -> {
                int bulb = s / SEGMENTS_PER_BULB;
                int lit = BULBS[bulb % BULBS.length];
                boolean on = Math.floorMod(bulb + Math.floorDiv(millis, BULB_MS), 2) == 0;
                yield on ? lit : scale(lit, 0.45f);
            }
        };
    }

    /** One packed color for the whole item: the tint behind it and its tooltip line. */
    public int tint(int rgb, long millis) {
        return switch (this) {
            case SOLID, PULSE -> rgb & 0xFFFFFF;
            case RAINBOW -> HighlightColor.hsv(phase(millis, RAINBOW_MS), 0.75f, 1f);
            case CANDY_CANE -> CANDY_RED;
            case LIGHTS -> PINE;
        };
    }

    /** How strongly the highlight shows right now, from 0.4 to 1. */
    public float strength(long millis) {
        return this == PULSE ? 0.4f + 0.6f * wave(millis, PULSE_MS) : 1f;
    }

    /** The world outline, which has one color at a time and cannot be see-through. */
    public int outline(int rgb, long millis) {
        return switch (this) {
            case CANDY_CANE -> mix(CANDY_RED, CANDY_WHITE, wave(millis, CANDY_MS * 2));
            case LIGHTS -> {
                long step = BULB_MS * 2;
                int bulb = (int) Math.floorMod(Math.floorDiv(millis, step), (long) BULBS.length);
                yield mix(BULBS[bulb], BULBS[(bulb + 1) % BULBS.length], phase(millis, step));
            }
            default -> scale(tint(rgb, millis), strength(millis));
        };
    }

    private static float phase(long millis, long period) {
        return (float) Math.floorMod(millis, period) / period;
    }

    /** 1 at the start of every period, 0 halfway through, smooth in between. */
    private static float wave(long millis, long period) {
        return 0.5f + 0.5f * (float) Math.cos(phase(millis, period) * Math.PI * 2);
    }

    static int scale(int rgb, float by) {
        return mix(0, rgb, by);
    }

    static int mix(int from, int to, float amount) {
        int out = 0;
        for (int shift = 16; shift >= 0; shift -= 8) {
            int a = (from >> shift) & 0xFF;
            int b = (to >> shift) & 0xFF;
            out |= Math.round(a + (b - a) * amount) << shift;
        }
        return out;
    }
}
