package my.celium.org.itemhighlighter;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import my.celium.org.Mycel;
import my.celium.org.data.MycelDataFile;
import my.celium.org.logging.MycelLog;
import net.minecraft.world.item.ItemStack;

/**
 * Persistent client storage for highlighted items.
 *
 * <p>Keys are item registry ids (e.g. {@code "minecraft:diamond_sword"}), so
 * every stack of that item highlights at once - or, when
 * {@code matchComponents} is enabled, exact per-stack keys (see
 * {@link HighlightKeys}) so only identical items match. Colors and effects are
 * saved in separate maps, so older versions still read the colors. Lives in
 * {@code config/itemhighlighter_data.json} (alongside Mycel's own config
 * dir), so highlights survive restarts. Small enough to rewrite wholesale on
 * every mutation. {@link MycelDataFile} keeps a broken file aside instead of
 * letting the next save overwrite it.
 */
public final class HighlightStore {
    static final String FILE_NAME = "itemhighlighter_data.json";
    /** Maximum highlighted items kept; oldest entries are dropped first. */
    static final int MAX_ENTRIES = 256;

    private static final Map<String, Highlight> DATA = new LinkedHashMap<>();
    /** How many keys each item id has, so most stacks are ruled out without building their key. */
    private static final Map<String, Integer> TYPES = new HashMap<>();
    private static MycelDataFile file;
    private static Highlight lastUsed;

    private HighlightStore() {
    }

    private static final class Root {
        Map<String, Integer> highlights = new LinkedHashMap<>();
        Map<String, String> effects = new LinkedHashMap<>();
    }

    /** Loads from Mycel's config dir (client). */
    public static synchronized void load() {
        try {
            load(Mycel.getConfigDir());
        } catch (RuntimeException e) {
            MycelLog.warnMod(ItemHighlighterMod.ID, "Could not locate config dir: {}", e.toString());
        }
    }

    /** Loads from an explicit directory (used by tests). */
    public static synchronized void load(Path dir) {
        DATA.clear();
        TYPES.clear();
        lastUsed = null;
        file = dir == null ? null : MycelDataFile.at(ItemHighlighterMod.META, dir.resolve(FILE_NAME));
        if (file == null) {
            return;
        }
        Root root = file.read(Root.class, Root::new);
        if (root.highlights != null) {
            for (Map.Entry<String, Integer> entry : root.highlights.entrySet()) {
                if (entry.getKey() != null && !entry.getKey().isBlank() && entry.getValue() != null
                        && entry.getValue() >= 0 && entry.getValue() <= 0xFFFFFF) {
                    String effect = root.effects == null ? null : root.effects.get(entry.getKey());
                    put(entry.getKey(), new Highlight(entry.getValue(), HighlightEffect.byId(effect)));
                }
            }
        }
    }

    /** Highlight of a storage key, or {@code null} when unhighlighted. */
    public static synchronized Highlight get(String key) {
        return key == null ? null : DATA.get(key);
    }

    /** Highlight of a stack, or {@code null}. Cheap for stacks of items that have none. */
    public static synchronized Highlight of(ItemStack stack) {
        if (DATA.isEmpty() || stack == null || stack.isEmpty()) {
            return null;
        }
        if (!TYPES.containsKey(HighlightKeys.typeId(stack))) {
            return null;
        }
        return DATA.get(HighlightKeys.keyFor(stack));
    }

    /** Highlights (or recolors) an item. Persists. */
    public static synchronized void setColor(String key, int rgb) {
        Highlight current = get(key);
        set(key, current == null ? new Highlight(rgb, HighlightEffect.SOLID) : current.recolored(rgb));
    }

    /** Highlights an item, or changes how it is highlighted. Persists. */
    public static synchronized void set(String key, Highlight highlight) {
        if (key == null || key.isBlank() || highlight == null) {
            return;
        }
        // Recoloring keeps the item's place; only a new item can push one out.
        while (!DATA.containsKey(key) && DATA.size() > MAX_ENTRIES - 1) {
            drop(DATA.keySet().iterator().next());
        }
        HighlightStats.count(DATA.containsKey(key) ? "recolor" : "highlight");
        put(key, highlight);
        lastUsed = highlight;
        save();
    }

    /** Removes an item's highlight. Returns whether one existed. Persists. */
    public static synchronized boolean remove(String key) {
        if (key == null || !drop(key)) {
            return false;
        }
        HighlightStats.count("clear");
        save();
        return true;
    }

    /** The highlight picked last, for the quick toggle; the default color until one is picked. */
    public static synchronized Highlight lastUsed() {
        return lastUsed != null ? lastUsed
                : new Highlight(ItemHighlighterMod.effectiveDefaultColor(), HighlightEffect.SOLID);
    }

    private static void put(String key, Highlight highlight) {
        if (DATA.put(key, highlight) == null) {
            TYPES.merge(HighlightKeys.displayId(key), 1, Integer::sum);
        }
    }

    private static boolean drop(String key) {
        if (DATA.remove(key) == null) {
            return false;
        }
        TYPES.computeIfPresent(HighlightKeys.displayId(key), (id, count) -> count > 1 ? count - 1 : null);
        return true;
    }

    /** Snapshot of storage key to highlight for every highlighted item. */
    public static synchronized Map<String, Highlight> entries() {
        return new LinkedHashMap<>(DATA);
    }

    /** Forgets everything (used by tests). Does not touch disk. */
    static synchronized void clearForTesting() {
        DATA.clear();
        TYPES.clear();
        lastUsed = null;
        file = null;
    }

    private static void save() {
        if (file == null) {
            return;
        }
        Root root = new Root();
        DATA.forEach((key, highlight) -> {
            root.highlights.put(key, highlight.rgb());
            if (highlight.effect() != HighlightEffect.SOLID) {
                root.effects.put(key, highlight.effect().id());
            }
        });
        file.write(root);
    }
}
