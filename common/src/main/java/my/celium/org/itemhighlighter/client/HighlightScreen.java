package my.celium.org.itemhighlighter.client;

import my.celium.org.itemhighlighter.compat.ClientCompat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.joml.Matrix3x2fStack;

import com.mojang.blaze3d.platform.InputConstants;

import my.celium.org.client.MycelScreens;
import my.celium.org.itemhighlighter.Highlight;
import my.celium.org.itemhighlighter.HighlightColor;
import my.celium.org.itemhighlighter.HighlightEffect;
import my.celium.org.itemhighlighter.HighlightKeys;
import my.celium.org.itemhighlighter.HighlightStore;
import my.celium.org.itemhighlighter.ItemHighlighterMod;
import my.celium.org.itemhighlighter.SlotStyle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import my.celium.org.itemhighlighter.compat.CompatScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * The highlight menu, in the look of a vanilla container: your highlighted items (or every item) in
 * a grid of slots on the left, the selected item with its colors and effect on the right. Whatever
 * you pick applies right away. Client only.
 */
public final class HighlightScreen extends CompatScreen {
    private static final int MAX_W = 342;
    private static final int MAX_H = 204;
    private static final int PAD = 8;
    private static final int GAP = 4;
    private static final int BUTTON_H = 20;
    private static final int FIELD_H = 16;
    private static final int CELL = 18;
    private static final int COLUMNS = 7;
    private static final int PREVIEW = 36;
    private static final int SWATCH = 12;
    private static final int PALETTE_COLS = 8;
    private static final int PALETTE_ROWS = 3;
    private static final int HUE_H = 8;
    private static final int HEX_W = 54;
    private static final int EFFECT_GAP = 4;

    private enum Drag {
        NONE, SQUARE, HUE, SCROLLER
    }

    /** Slot styles plus off, for the one button that sets both. */
    private enum SlotLook {
        GLOW, FRAME, FILL, OFF
    }

    private record Entry(String key, ItemStack stack) {
    }

    private record Rect(int x, int y, int w, int h) {
        boolean contains(double px, double py) {
            return px >= x && py >= y && px < x + w && py < y + h;
        }

        Rect grow(int by) {
            return new Rect(x - by, y - by, w + by * 2, h + by * 2);
        }

        int right() {
            return x + w;
        }

        int bottom() {
            return y + h;
        }
    }

    private final AbstractContainerScreen<?> parent;
    private final List<Entry> shown = new ArrayList<>();
    private List<Entry> allItems;
    private boolean showAll;
    private String query = "";
    private int scroll;

    private EditBox hex;
    private Button mineTab;
    private Button allTab;
    private Button removeButton;
    private final List<EffectButton> effectButtons = new ArrayList<>();

    private String selectedKey = "";
    private ItemStack selectedStack = ItemStack.EMPTY;
    /** The selected item's highlight, or what it would get while it has none. */
    private Highlight current;
    private float hue;
    private float saturation;
    private float value;
    private Drag dragging = Drag.NONE;
    private boolean updatingHex;

    /** The window, centred and sized to the screen in {@link #init()}. */
    private int px;
    private int py;
    private int pw;
    private int ph;
    private int cols = COLUMNS;

    HighlightScreen(AbstractContainerScreen<?> parent, ItemStack item) {
        super(Component.literal("Item Highlighter"));
        this.parent = parent;
        this.current = HighlightStore.lastUsed();
        if (item != null && !item.isEmpty()) {
            select(HighlightKeys.keyFor(item), item);
        } else {
            for (String key : HighlightStore.entries().keySet()) {
                ItemStack stack = stackForKey(key);
                if (!stack.isEmpty()) {
                    select(key, stack);
                    break;
                }
            }
        }
        showAll = !selected() && HighlightStore.entries().isEmpty();
    }

    private static ItemStack stackForKey(String key) {
        Identifier id = Identifier.tryParse(HighlightKeys.displayId(key));
        if (id == null) {
            return ItemStack.EMPTY;
        }
        Item item = BuiltInRegistries.ITEM.getValue(id);
        return item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
    }

    private void select(String key, ItemStack stack) {
        selectedKey = key;
        selectedStack = stack.copyWithCount(1);
        Highlight stored = HighlightStore.get(key);
        show(stored != null ? stored : HighlightStore.lastUsed());
        syncHsv();
        updateWidgets();
    }

    private boolean selected() {
        return !selectedStack.isEmpty();
    }

    private boolean highlighted() {
        return selected() && HighlightStore.get(selectedKey) != null;
    }

    /** Shows a highlight in the color controls without saving it. */
    private void show(Highlight highlight) {
        current = highlight;
        if (hex != null && !updatingHex) {
            updatingHex = true;
            hex.setValue(HighlightColor.toHex(current.rgb()));
            updatingHex = false;
        }
    }

    private void syncHsv() {
        float[] hsv = HighlightColor.toHsv(current.rgb());
        hue = hsv[0];
        saturation = hsv[1];
        value = hsv[2];
    }

    private void pick(int rgb) {
        show(current.recolored(rgb));
        syncHsv();
        save();
    }

    private void save() {
        if (selected()) {
            HighlightStore.set(selectedKey, current);
            updateWidgets();
            refresh();
        }
    }

    // ---------------------------------------------------------------- layout

    private int leftX() {
        return px + PAD;
    }

    /** The slots and the creative-style scrollbar beside them. */
    private int leftW() {
        return cols * CELL + 2 + VanillaUi.SCROLLER_W + 2;
    }

    private int tabY() {
        return py + 18;
    }

    private int searchY() {
        return tabY() + BUTTON_H + GAP;
    }

    private Rect grid() {
        int top = searchY() + FIELD_H + GAP;
        int rows = Math.max(1, (py + ph - PAD - top) / CELL);
        return new Rect(leftX(), top, cols * CELL, rows * CELL);
    }

    private Rect scrollbar() {
        Rect g = grid();
        return new Rect(g.right() + 2, g.y(), VanillaUi.SCROLLER_W + 2, g.h());
    }

    private int rightX() {
        return leftX() + leftW() + PAD;
    }

    private int rightEnd() {
        return px + pw - PAD;
    }

    private int rightW() {
        return rightEnd() - rightX();
    }

    private Rect preview() {
        return new Rect(rightX(), tabY(), PREVIEW, PREVIEW);
    }

    private Rect palette() {
        return new Rect(rightX() + 1, preview().bottom() + 7, PALETTE_COLS * SWATCH, PALETTE_ROWS * SWATCH);
    }

    private Rect square() {
        Rect p = palette();
        int x = p.right() + 7;
        return new Rect(x, p.y(), Math.max(12, rightEnd() - 1 - x), p.h() - HUE_H - 4);
    }

    private Rect hueBar() {
        Rect s = square();
        return new Rect(s.x(), s.bottom() + 4, s.w(), HUE_H);
    }

    private int hexY() {
        return palette().bottom() + 7;
    }

    // ---------------------------------------------------------------- widgets

    @Override
    protected void init() {
        pw = Math.min(MAX_W, width - 8);
        ph = Math.min(MAX_H, height - 8);
        px = (width - pw) / 2;
        py = (height - ph) / 2;
        cols = pw >= MAX_W ? COLUMNS : COLUMNS - 1;

        int tabW = (leftW() - 2) / 2;
        mineTab = addRenderableWidget(Button.builder(Component.literal(tr("screen.tab.mine")), b -> showTab(false))
                .bounds(leftX(), tabY(), tabW, BUTTON_H).build());
        allTab = addRenderableWidget(Button.builder(Component.literal(tr("screen.tab.all")), b -> showTab(true))
                .bounds(leftX() + leftW() - tabW, tabY(), tabW, BUTTON_H).build());

        EditBox search = new EditBox(font, leftX() + 1, searchY(), leftW() - 2, FIELD_H, Component.translatable("itemhighlighter.screen.search"));
        search.setMaxLength(64);
        search.setValue(query);
        // The hint is not clipped to the box, so it must fit.
        search.setHint(Component.literal(VanillaUi.fit(font, tr("screen.search_hint"), leftW() - 12)));
        search.setResponder(text -> {
            query = text;
            scroll = 0;
            refresh();
        });
        addRenderableWidget(search);

        hex = new EditBox(font, rightX() + 1, hexY() + 1, HEX_W, FIELD_H, Component.translatable("itemhighlighter.screen.hex_color"));
        hex.setMaxLength(7);
        hex.setValue(HighlightColor.toHex(current.rgb()));
        hex.setTooltip(Tooltip.create(Component.translatable("itemhighlighter.screen.hex_color")));
        hex.setResponder(this::onHexTyped);
        addRenderableWidget(hex);

        effectButtons.clear();
        HighlightEffect[] effects = HighlightEffect.values();
        for (int i = 0; i < effects.length; i++) {
            HighlightEffect effect = effects[i];
            int x = rightEnd() - (effects.length - i) * (EffectButton.SIZE + EFFECT_GAP) + EFFECT_GAP;
            effectButtons.add(addRenderableWidget(new EffectButton(x, hexY(), effect, () -> current, () -> {
                current = new Highlight(current.rgb(), effect);
                save();
            })));
        }

        int bottom = py + ph - PAD - BUTTON_H;
        int half = (rightW() - GAP) / 2;
        int secondX = rightEnd() - half;
        addRenderableWidget(CycleButton.<SlotLook>builder(HighlightScreen::lookName, slotLook())
                .withValues(SlotLook.values())
                .create(rightX(), bottom - BUTTON_H - GAP, half, BUTTON_H, Component.translatable("itemhighlighter.screen.slots"),
                        (button, look) -> setSlotLook(look)))
                .setTooltip(Tooltip.create(Component.translatable("itemhighlighter.config.hotbarHighlight.desc")));
        addRenderableWidget(CycleButton.onOffBuilder(ItemHighlighterMod.worldGlow.get())
                .create(secondX, bottom - BUTTON_H - GAP, half, BUTTON_H, Component.translatable("itemhighlighter.screen.world"),
                        (button, on) -> {
                            ItemHighlighterMod.worldGlow.set(on);
                            ItemHighlighterMod.config.save();
                        }))
                .setTooltip(Tooltip.create(Component.translatable("itemhighlighter.config.worldGlow.desc")));
        removeButton = addRenderableWidget(Button.builder(Component.literal(tr("screen.remove")), b -> removeSelected())
                .bounds(rightX(), bottom, half, BUTTON_H).build());
        addRenderableWidget(Button.builder(Component.translatable(parent != null ? "gui.back" : "gui.done"), b -> onClose())
                .bounds(secondX, bottom, half, BUTTON_H).build());
        updateWidgets();
        refresh();
    }

    private static Component lookName(SlotLook look) {
        return look == SlotLook.OFF ? CommonComponents.OPTION_OFF
                : Component.translatable("itemhighlighter.style." + SlotStyle.valueOf(look.name()).id());
    }

    private static SlotLook slotLook() {
        return ItemHighlighterMod.hotbarHighlight.get() ? SlotLook.valueOf(ItemHighlighterMod.slotStyle.get().name()) : SlotLook.OFF;
    }

    private static void setSlotLook(SlotLook look) {
        ItemHighlighterMod.hotbarHighlight.set(look != SlotLook.OFF);
        if (look != SlotLook.OFF) {
            ItemHighlighterMod.slotStyle.set(SlotStyle.valueOf(look.name()));
        }
        ItemHighlighterMod.config.save();
    }

    private void showTab(boolean all) {
        showAll = all;
        scroll = 0;
        updateWidgets();
        refresh();
    }

    private void updateWidgets() {
        if (removeButton == null) {
            return;
        }
        removeButton.active = highlighted();
        mineTab.active = showAll;
        allTab.active = !showAll;
        ClientCompat.setVisible(hex, selected());
        effectButtons.forEach(button -> ClientCompat.setVisible(button, selected()));
    }

    private void onHexTyped(String text) {
        if (updatingHex) {
            return;
        }
        String raw = text.trim();
        Integer parsed = HighlightColor.parse(raw.startsWith("#") ? raw : "#" + raw);
        if (parsed != null) {
            updatingHex = true;
            pick(parsed);
            updatingHex = false;
        }
    }

    private void removeSelected() {
        if (selected() && HighlightStore.remove(selectedKey)) {
            updateWidgets();
            refresh();
        }
    }

    private void refresh() {
        shown.clear();
        String wanted = query.trim().toLowerCase(Locale.ROOT);
        for (Entry entry : showAll ? allItems() : mine()) {
            if (wanted.isEmpty() || entry.key().contains(wanted)
                    || entry.stack().getHoverName().getString().toLowerCase(Locale.ROOT).contains(wanted)) {
                shown.add(entry);
            }
        }
        scroll = Math.max(0, Math.min(scroll, maxScroll()));
    }

    /** The highlighted items, and the selected one even before it has a highlight. */
    private List<Entry> mine() {
        List<Entry> out = new ArrayList<>();
        if (selected() && !highlighted()) {
            out.add(new Entry(selectedKey, selectedStack));
        }
        for (String key : HighlightStore.entries().keySet()) {
            ItemStack stack = key.equals(selectedKey) ? selectedStack : stackForKey(key);
            if (!stack.isEmpty()) {
                out.add(new Entry(key, stack));
            }
        }
        return out;
    }

    private List<Entry> allItems() {
        if (allItems == null) {
            allItems = new ArrayList<>();
            for (Item item : BuiltInRegistries.ITEM) {
                if (item != Items.AIR) {
                    ItemStack stack = new ItemStack(item);
                    allItems.add(new Entry(HighlightKeys.typeId(stack), stack));
                }
            }
        }
        return allItems;
    }

    private int maxScroll() {
        int rows = (shown.size() + cols - 1) / cols;
        return Math.max(0, rows - grid().h() / CELL);
    }

    // ---------------------------------------------------------------- drawing

    /** The world (dimmed and blurred as usual), then the grey window under the widgets. */
    @Override
    protected void extractBg(GuiGraphicsExtractor gfx, int mx, int my, float a) {
        super.extractBg(gfx, mx, my, a);
        VanillaUi.panel(gfx, px, py, pw, ph);
        VanillaUi.label(gfx, font, title.getString(), leftX(), py + 7, VanillaUi.LABEL, leftW());
        String count = VanillaUi.fit(font, tr("screen.count", HighlightStore.entries().size()), rightW());
        gfx.text(font, count, rightEnd() - font.width(count), py + 7, VanillaUi.DIM, false);
    }

    @Override
    protected void extract(GuiGraphicsExtractor gfx, int mx, int my, float a) {
        extractWidgets(gfx, mx, my, a);
        drawGrid(gfx, mx, my);
        if (selected()) {
            drawSelected(gfx);
            drawPalette(gfx, mx, my);
            drawPicker(gfx);
            String effect = I18n.get("itemhighlighter.effect." + current.effect().id());
            VanillaUi.label(gfx, font, tr("screen.effect", effect), rightX(), hexY() + EffectButton.SIZE + 6, VanillaUi.LABEL, rightW());
        } else {
            Rect box = new Rect(rightX(), tabY(), rightW(), hexY() + BUTTON_H + 14 - tabY());
            VanillaUi.inset(gfx, box.x(), box.y(), box.w(), box.h(), VanillaUi.BODY);
            wrapped(gfx, tr("screen.nothing_selected", keyName()), box.x() + 6, box.y() + 6, box.w() - 12, VanillaUi.LABEL);
        }
    }

    private void drawGrid(GuiGraphicsExtractor gfx, int mx, int my) {
        Rect g = grid();
        for (int y = g.y(); y < g.bottom(); y += CELL) {
            for (int x = g.x(); x < g.right(); x += CELL) {
                VanillaUi.slot(gfx, x, y);
            }
        }
        Rect bar = scrollbar();
        VanillaUi.scrollbar(gfx, bar.x(), bar.y(), bar.h(), scroll, maxScroll());
        if (shown.isEmpty()) {
            String text = tr(query.isBlank() ? "screen.empty" : "screen.no_match", keyName());
            VanillaUi.inset(gfx, g.x(), g.y(), g.w(), g.h(), VanillaUi.BODY);
            wrapped(gfx, text, g.x() + 5, g.y() + 6, g.w() - 10, VanillaUi.LABEL);
            return;
        }
        int hovered = cellAt(mx, my);
        SlotStyle style = ItemHighlighterMod.slotStyle.get();
        int first = scroll * cols;
        int last = Math.min(shown.size(), first + g.w() / CELL * (g.h() / CELL));
        for (int i = first; i < last; i++) {
            Entry entry = shown.get(i);
            int x = g.x() + (i - first) % cols * CELL + 1;
            int y = g.y() + (i - first) / cols * CELL + 1;
            boolean isSelected = entry.key().equals(selectedKey);
            Highlight highlight = HighlightStore.get(entry.key());
            if (highlight != null) {
                SlotHighlight.draw(gfx, isSelected ? current : highlight, style, x, y);
            }
            gfx.item(entry.stack(), x, y);
            if (isSelected) {
                gfx.outline(x - 1, y - 1, CELL, CELL, 0xFFFFFFFF);
            }
            if (i == hovered) {
                gfx.fill(x, y, x + 16, y + 16, VanillaUi.HOVER);
                gfx.setTooltipForNextFrame(font, entry.stack(), mx, my);
            }
        }
    }

    private int cellAt(double mx, double my) {
        Rect g = grid();
        if (!g.contains(mx, my)) {
            return -1;
        }
        int index = (scroll + (int) (my - g.y()) / CELL) * cols + (int) (mx - g.x()) / CELL;
        return index < shown.size() ? index : -1;
    }

    /** The selected item in a double-size slot, drawn exactly as it will look. */
    private void drawSelected(GuiGraphicsExtractor gfx) {
        Rect p = preview();
        Matrix3x2fStack pose = gfx.pose();
        pose.pushMatrix();
        pose.translate(p.x(), p.y());
        pose.scale(2f, 2f);
        VanillaUi.slot(gfx, 0, 0);
        SlotHighlight.draw(gfx, current, ItemHighlighterMod.slotStyle.get(), 1, 1);
        gfx.item(selectedStack, 1, 1);
        pose.popMatrix();
        int x = p.right() + 6;
        int room = rightEnd() - x;
        VanillaUi.label(gfx, font, selectedStack.getHoverName().getString(), x, p.y() + 3, VanillaUi.LABEL, room);
        String id = HighlightKeys.displayId(selectedKey) + (HighlightKeys.isExactKey(selectedKey) ? " (" + tr("exact") + ")" : "");
        VanillaUi.label(gfx, font, id, x, p.y() + 14, VanillaUi.DIM, room);
        VanillaUi.label(gfx, font, tr(highlighted() ? "screen.highlighted" : "screen.pick_color"), x, p.y() + 25,
                highlighted() ? VanillaUi.GOOD : VanillaUi.DIM, room);
    }

    private void drawPalette(GuiGraphicsExtractor gfx, int mx, int my) {
        Rect r = palette();
        VanillaUi.inset(gfx, r.x() - 1, r.y() - 1, r.w() + 2, r.h() + 2, VanillaUi.SLOT_FILL);
        int hovered = paletteAt(mx, my);
        int picked = -1;
        for (int i = 0; i < HighlightColor.PRESETS.length; i++) {
            int x = r.x() + i % PALETTE_COLS * SWATCH;
            int y = r.y() + i / PALETTE_COLS * SWATCH;
            int rgb = HighlightColor.PRESETS[i].rgb();
            gfx.fill(x, y, x + SWATCH, y + SWATCH, 0xFF000000 | rgb);
            if (rgb == current.rgb() && current.effect().usesColor()) {
                picked = i;
            }
        }
        if (hovered >= 0) {
            ring(gfx, r, hovered, 0xA0FFFFFF);
            HighlightColor.Preset preset = HighlightColor.PRESETS[hovered];
            String key = "itemhighlighter.color." + preset.name().toLowerCase(Locale.ROOT).replace(' ', '_');
            gfx.setTooltipForNextFrame(font, Component.translatable(key).append("  " + HighlightColor.toHex(preset.rgb())), mx, my);
        }
        if (picked >= 0) {
            ring(gfx, r, picked, 0xFFFFFFFF);
        }
    }

    /** A light ring with a dark one inside it, so it shows on every color. */
    private static void ring(GuiGraphicsExtractor gfx, Rect palette, int index, int argb) {
        int x = palette.x() + index % PALETTE_COLS * SWATCH;
        int y = palette.y() + index / PALETTE_COLS * SWATCH;
        gfx.outline(x, y, SWATCH, SWATCH, argb);
        gfx.outline(x + 1, y + 1, SWATCH - 2, SWATCH - 2, 0xA0000000);
    }

    private int paletteAt(double mx, double my) {
        Rect r = palette();
        if (!r.contains(mx, my)) {
            return -1;
        }
        int index = (int) ((my - r.y()) / SWATCH) * PALETTE_COLS + (int) ((mx - r.x()) / SWATCH);
        return index < HighlightColor.PRESETS.length ? index : -1;
    }

    private void drawPicker(GuiGraphicsExtractor gfx) {
        Rect sq = square();
        VanillaUi.inset(gfx, sq.x() - 1, sq.y() - 1, sq.w() + 2, sq.h() + 2, VanillaUi.SLOT_FILL);
        for (int x = 0; x < sq.w(); x++) {
            int top = HighlightColor.hsv(hue, (float) x / (sq.w() - 1), 1f);
            gfx.fillGradient(sq.x() + x, sq.y(), sq.x() + x + 1, sq.bottom(), 0xFF000000 | top, 0xFF000000);
        }
        int markX = sq.x() + Math.round(saturation * (sq.w() - 1));
        int markY = sq.y() + Math.round((1 - value) * (sq.h() - 1));
        gfx.outline(markX - 3, markY - 3, 7, 7, 0xFF000000);
        gfx.outline(markX - 2, markY - 2, 5, 5, 0xFFFFFFFF);
        Rect hb = hueBar();
        VanillaUi.inset(gfx, hb.x() - 1, hb.y() - 1, hb.w() + 2, hb.h() + 2, VanillaUi.SLOT_FILL);
        for (int x = 0; x < hb.w(); x++) {
            gfx.fill(hb.x() + x, hb.y(), hb.x() + x + 1, hb.bottom(), 0xFF000000 | HighlightColor.hsv((float) x / hb.w(), 1, 1));
        }
        int markHue = hb.x() + Math.round(hue * (hb.w() - 1));
        gfx.fill(markHue - 2, hb.y() - 2, markHue + 3, hb.bottom() + 2, 0xFF000000);
        gfx.fill(markHue - 1, hb.y() - 1, markHue + 2, hb.bottom() + 1, 0xFFFFFFFF);
    }

    // ---------------------------------------------------------------- input

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) {
            return true;
        }
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) {
            return false;
        }
        double mx = event.x();
        double my = event.y();
        setFocused(null);
        int cell = cellAt(mx, my);
        if (cell >= 0) {
            Entry entry = shown.get(cell);
            select(entry.key(), entry.stack());
            refresh();
            return true;
        }
        if (scrollbar().contains(mx, my) && maxScroll() > 0) {
            dragging = Drag.SCROLLER;
            dragScroller(my);
            return true;
        }
        if (!selected()) {
            return false;
        }
        int preset = paletteAt(mx, my);
        if (preset >= 0) {
            pick(HighlightColor.PRESETS[preset].rgb());
            return true;
        }
        if (square().grow(2).contains(mx, my)) {
            dragging = Drag.SQUARE;
            pickFromSquare(mx, my);
            return true;
        }
        if (hueBar().grow(2).contains(mx, my)) {
            dragging = Drag.HUE;
            pickFromHue(mx);
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        switch (dragging) {
            case SQUARE -> pickFromSquare(event.x(), event.y());
            case HUE -> pickFromHue(event.x());
            case SCROLLER -> dragScroller(event.y());
            default -> {
                return super.mouseDragged(event, dx, dy);
            }
        }
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        Drag was = dragging;
        dragging = Drag.NONE;
        if (was == Drag.SQUARE || was == Drag.HUE) {
            // Saving on release keeps a drag from writing the file every frame.
            save();
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        if (x >= leftX() && x < leftX() + leftW() && y >= grid().y() && y < grid().bottom()) {
            scroll = Math.max(0, Math.min(maxScroll(), scroll + (scrollY > 0 ? -1 : scrollY < 0 ? 1 : 0)));
            return true;
        }
        return super.mouseScrolled(x, y, scrollX, scrollY);
    }

    /** The highlight and inventory keys close the menu too, unless you are typing. */
    @Override
    public boolean keyPressed(KeyEvent event) {
        if (super.keyPressed(event)) {
            return true;
        }
        if (!(getFocused() instanceof EditBox)
                && (HighlightClient.OPEN_KEY.matches(event) || Minecraft.getInstance().options.keyInventory.matches(event))) {
            onClose();
            return true;
        }
        return false;
    }

    private void dragScroller(double my) {
        Rect bar = scrollbar();
        double travel = bar.h() - 2 - VanillaUi.SCROLLER_H;
        double at = (my - bar.y() - 1 - VanillaUi.SCROLLER_H / 2.0) / travel;
        scroll = (int) Math.round(Math.max(0, Math.min(1, at)) * maxScroll());
    }

    private void pickFromSquare(double mx, double my) {
        Rect r = square();
        saturation = (float) Math.max(0, Math.min(1, (mx - r.x()) / (r.w() - 1)));
        value = (float) Math.max(0, Math.min(1, 1 - (my - r.y()) / (r.h() - 1)));
        show(current.recolored(HighlightColor.hsv(hue, saturation, value)));
    }

    private void pickFromHue(double mx) {
        Rect r = hueBar();
        hue = (float) Math.max(0, Math.min(0.999, (mx - r.x()) / r.w()));
        show(current.recolored(HighlightColor.hsv(hue, saturation, value)));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        Minecraft minecraft = Minecraft.getInstance();
        boolean stillOpen = parent != null && minecraft.player != null
                && (minecraft.player.containerMenu == parent.getMenu() || parent instanceof CreativeModeInventoryScreen);
        MycelScreens.open(stillOpen ? parent : null);
    }

    /** A text of this mod in the game's language. */
    private static String tr(String path, Object... args) {
        return I18n.get("itemhighlighter." + path, args);
    }

    /** The key players press to highlight, as shown in Controls (H unless they changed it). */
    private static String keyName() {
        return HighlightClient.OPEN_KEY.getTranslatedKeyMessage().getString();
    }

    /** Draws text wrapped to {@code width}, one line every 11 pixels. */
    private void wrapped(GuiGraphicsExtractor gfx, String text, int x, int y, int width, int color) {
        for (FormattedCharSequence line : font.split(Component.literal(text), width)) {
            gfx.text(font, line, x, y, color, false);
            y += 11;
        }
    }
}
