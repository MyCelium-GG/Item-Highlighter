package my.celium.org.itemhighlighter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HighlightEffectTest {
    @Test
    void idsRoundTrip() {
        for (HighlightEffect effect : HighlightEffect.values()) {
            assertEquals(effect, HighlightEffect.byId(effect.id()));
        }
        assertEquals(HighlightEffect.SOLID, HighlightEffect.byId(null));
        assertEquals(HighlightEffect.SOLID, HighlightEffect.byId("from_the_future"));
    }

    @Test
    void colorsStayPackedAtAnyTime() {
        for (HighlightEffect effect : HighlightEffect.values()) {
            for (long millis = -5000; millis < 20000; millis += 37) {
                for (int segment = 0; segment < HighlightEffect.SEGMENTS; segment++) {
                    assertEquals(0, effect.border(0xFFA657, segment, millis) & 0xFF000000);
                }
                assertEquals(0, effect.outline(0xFFA657, millis) & 0xFF000000);
                float strength = effect.strength(millis);
                assertTrue(strength >= 0.4f && strength <= 1f);
            }
        }
    }

    @Test
    void solidKeepsTheColor() {
        assertEquals(0xFFA657, HighlightEffect.SOLID.border(0xFFA657, 3, 123));
        assertEquals(0xFFA657, HighlightEffect.SOLID.outline(0xFFA657, 123));
    }

    @Test
    void candyCaneIsEvenlyStriped() {
        int red = 0;
        for (int i = 0; i < HighlightEffect.SEGMENTS; i++) {
            if (HighlightEffect.CANDY_CANE.border(0, i, 700) == HighlightEffect.CANDY_RED) {
                red++;
            }
        }
        assertEquals(HighlightEffect.SEGMENTS / 2, red);
    }

    @Test
    void bulbsTakeTurns() {
        assertNotEquals(HighlightEffect.LIGHTS.border(0, 0, 0), HighlightEffect.LIGHTS.border(0, 0, 600));
        assertEquals(HighlightEffect.LIGHTS.border(0, 0, 0), HighlightEffect.LIGHTS.border(0, 0, 1200));
    }
}
