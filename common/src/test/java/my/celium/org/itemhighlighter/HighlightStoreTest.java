package my.celium.org.itemhighlighter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** {@link HighlightStore} persists highlights across loads. */
class HighlightStoreTest {
    @TempDir
    Path tempDir;

    @BeforeEach
    void reset() {
        HighlightStore.clearForTesting();
    }

    @Test
    void setGetRemove() {
        assertNull(HighlightStore.get("minecraft:diamond_sword"));
        HighlightStore.setColor("minecraft:diamond_sword", 0xFF55AA);
        assertEquals(0xFF55AA, HighlightStore.get("minecraft:diamond_sword").rgb());
        assertTrue(HighlightStore.remove("minecraft:diamond_sword"));
        assertNull(HighlightStore.get("minecraft:diamond_sword"));
        assertFalse(HighlightStore.remove("minecraft:diamond_sword"));
    }

    @Test
    void recoloringKeepsAnItemsPlace() {
        HighlightStore.setColor("minecraft:diamond", 0x111111);
        HighlightStore.setColor("minecraft:emerald", 0x222222);
        HighlightStore.setColor("minecraft:diamond", 0x333333);
        assertEquals(java.util.List.of("minecraft:diamond", "minecraft:emerald"),
                java.util.List.copyOf(HighlightStore.entries().keySet()));
        assertEquals(0x333333, HighlightStore.get("minecraft:diamond").rgb());
    }

    @Test
    void ignoresBlankIds() {
        HighlightStore.setColor(null, 0xFF55AA);
        HighlightStore.setColor("   ", 0xFF55AA);
        assertTrue(HighlightStore.entries().isEmpty());
    }

    @Test
    void survivesReload() {
        HighlightStore.load(tempDir);
        HighlightStore.setColor("minecraft:torch", 0x00AAAA);
        HighlightStore.setColor("minecraft:ender_pearl", 0x55FFFF);
        HighlightStore.load(tempDir);
        assertEquals(0x00AAAA, HighlightStore.get("minecraft:torch").rgb());
        assertEquals(0x55FFFF, HighlightStore.get("minecraft:ender_pearl").rgb());
    }

    @Test
    void brokenFileIsKeptInsteadOfOverwritten() throws Exception {
        Path data = tempDir.resolve(HighlightStore.FILE_NAME);
        Files.writeString(data, "{ \"highlights\": { broken");
        HighlightStore.load(tempDir);
        HighlightStore.setColor("minecraft:torch", 0x00AAAA);
        assertEquals("{ \"highlights\": { broken", Files.readString(tempDir.resolve(HighlightStore.FILE_NAME + ".broken")));
        assertEquals(0x00AAAA, HighlightStore.get("minecraft:torch").rgb());
    }

    @Test
    void effectsSurviveReload() {
        HighlightStore.load(tempDir);
        HighlightStore.set("minecraft:torch", new Highlight(0x00AAAA, HighlightEffect.CANDY_CANE));
        HighlightStore.setColor("minecraft:ender_pearl", 0x55FFFF);
        HighlightStore.load(tempDir);
        assertEquals(new Highlight(0x00AAAA, HighlightEffect.CANDY_CANE), HighlightStore.get("minecraft:torch"));
        assertEquals(HighlightEffect.SOLID, HighlightStore.get("minecraft:ender_pearl").effect());
    }

    @Test
    void readsFilesFromBeforeEffects() throws Exception {
        Files.writeString(tempDir.resolve(HighlightStore.FILE_NAME), "{ \"highlights\": { \"minecraft:torch\": 43690 } }");
        HighlightStore.load(tempDir);
        assertEquals(new Highlight(0x00AAAA, HighlightEffect.SOLID), HighlightStore.get("minecraft:torch"));
    }

    @Test
    void pickingAColorDropsEffectsThatHideIt() {
        HighlightStore.set("minecraft:torch", new Highlight(0x00AAAA, HighlightEffect.RAINBOW));
        HighlightStore.setColor("minecraft:torch", 0x123456);
        assertEquals(new Highlight(0x123456, HighlightEffect.SOLID), HighlightStore.get("minecraft:torch"));
        HighlightStore.set("minecraft:torch", new Highlight(0x00AAAA, HighlightEffect.PULSE));
        HighlightStore.setColor("minecraft:torch", 0x123456);
        assertEquals(HighlightEffect.PULSE, HighlightStore.get("minecraft:torch").effect());
    }

    @Test
    void quickToggleUsesTheLastHighlight() {
        HighlightStore.set("minecraft:torch", new Highlight(0x00AAAA, HighlightEffect.LIGHTS));
        assertEquals(new Highlight(0x00AAAA, HighlightEffect.LIGHTS), HighlightStore.lastUsed());
    }
}
