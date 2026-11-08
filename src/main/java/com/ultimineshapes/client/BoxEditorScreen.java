package com.ultimineshapes.client;

import com.ultimineshapes.BoxSettings;
import com.ultimineshapes.BoxSettings.HAlign;
import com.ultimineshapes.BoxSettings.VAlign;
import dev.ftb.mods.ftbultimine.config.FTBUltimineServerConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Editor for the Custom Box slots. Changes are saved and sent to the server when the screen closes.
 *
 * Layout (260 px wide):
 *   [slot tabs]
 *   Name  [__________]
 *   Length  [-][ 8][+]        Block you hit
 *   Width   [-][ 1][+]          [ ][ ][ ]
 *   Height  [-][ 8][+]          [ ][ ][ ]
 *                               [X][ ][ ]   (X = chosen spot)
 *   [ Mines: Every block / Same type only ]
 *   8 x 1 x 8 = 64 blocks
 *   [Done]
 */
public class BoxEditorScreen extends Screen {
    private static final int PANEL_W = 260;
    private static final String[] AXIS_LABELS = {"Length", "Width", "Height"};
    private static final String[] AXIS_HINTS = {"away from you", "sideways", "up"};

    private static int selected = 0;

    private final List<BoxSettings> boxes;
    private final EditBox[] sizeFields = new EditBox[3];
    private int left;
    private int top;

    public BoxEditorScreen() {
        super(Component.literal("Custom Box Editor"));
        this.boxes = new ArrayList<>(ClientBoxes.all());
        if (selected >= boxes.size()) {
            selected = 0;
        }
    }

    private BoxSettings current() {
        return boxes.get(selected);
    }

    private void update(BoxSettings s) {
        boxes.set(selected, s);
    }

    @Override
    protected void init() {
        left = width / 2 - PANEL_W / 2;
        top = Math.max(4, height / 2 - 112);

        addSlotTabs();

        EditBox name = new EditBox(font, left + 50, top + 42, PANEL_W - 50, 18, Component.literal("Name"));
        name.setMaxLength(BoxSettings.MAX_NAME);
        name.setValue(current().name());
        name.setResponder(v -> update(current().withName(v)));
        name.setTooltip(Tooltip.create(Component.literal("Name shown in Ultimine's shape list")));
        addRenderableWidget(name);

        for (int axis = 0; axis < 3; axis++) {
            addSizeRow(axis, top + 72 + axis * 24);
        }

        addAnchorGrid(left + 180, top + 72);

        addRenderableWidget(CycleButton.booleanBuilder(
                        Component.literal("Every block"),
                        Component.literal("Same type only"))
                .withInitialValue(current().matchAll())
                .withTooltip(all -> Tooltip.create(Component.literal(all
                        ? "Mines everything in the box (Ultimine still skips blocks harder than the one you hit)."
                        : "Only mines blocks of the same type as the one you hit, e.g. stone, deepslate, andesite and cobblestone count as one type.")))
                .create(left, top + 148, PANEL_W, 20, Component.literal("Mines"),
                        (button, all) -> update(current().withMatchAll(all))));

        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(width / 2 - 50, top + 200, 100, 20).build());
    }

    private void addSlotTabs() {
        int n = boxes.size();
        int tabW = PANEL_W / n;
        for (int i = 0; i < n; i++) {
            int slot = i;
            String full = ClientBoxes.displayName(boxes.get(i), i);
            String label = n <= 3 ? font.plainSubstrByWidth(full, tabW - 10) : String.valueOf(i + 1);
            Button tab = Button.builder(Component.literal(label), b -> select(slot))
                    .bounds(left + i * tabW, top + 14, tabW - 2, 20)
                    .tooltip(Tooltip.create(Component.literal(full)))
                    .build();
            tab.active = i != selected;
            addRenderableWidget(tab);
        }
    }

    private void addSizeRow(int axis, int y) {
        int x = left + 78;
        addRenderableWidget(Button.builder(Component.literal("-"),b -> nudge(axis, -step()))
                .bounds(x, y, 20, 20)
                .tooltip(Tooltip.create(Component.literal("-1 (hold Shift for -5)")))
                .build());

        EditBox field = new EditBox(font, x + 23, y + 1, 30, 18, Component.literal(AXIS_LABELS[axis]));
        field.setMaxLength(2);
        field.setFilter(s -> s.matches("\\d{0,2}"));
        field.setValue(String.valueOf(current().size(axis)));
        field.setResponder(v -> {
            if (!v.isEmpty()) {
                update(current().withSize(axis, Integer.parseInt(v)));
            }
        });
        sizeFields[axis] = field;
        addRenderableWidget(field);

        addRenderableWidget(Button.builder(Component.literal("+"),b -> nudge(axis, step()))
                .bounds(x + 56, y, 20, 20)
                .tooltip(Tooltip.create(Component.literal("+1 (hold Shift for +5)")))
                .build());
    }

    private void addAnchorGrid(int x, int y) {
        VAlign[] rows = VAlign.values();   // TOP, CENTER, BOTTOM
        HAlign[] cols = HAlign.values();   // LEFT, CENTER, RIGHT
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                VAlign v = rows[r];
                HAlign h = cols[c];
                boolean chosen = current().vAlign() == v && current().hAlign() == h;
                String where = v == VAlign.CENTER && h == HAlign.CENTER ? "Middle" : v.label() + " " + h.label().toLowerCase();
                addRenderableWidget(Button.builder(Component.literal(chosen ? "X" : ""), b -> {
                            update(current().withAnchor(h, v));
                            rebuild();
                        })
                        .bounds(x + c * 22, y + r * 22, 20, 20)
                        .tooltip(Tooltip.create(Component.literal(where
                                + "\nThe block you hit is this spot on the front of the box."
                                + "\nUp/down is ignored when you hit a floor or ceiling.")))
                        .build());
            }
        }
    }

    private static int step() {
        return hasShiftDown() ? 5 : 1;
    }

    private void nudge(int axis, int delta) {
        update(current().withSize(axis, current().size(axis) + delta));
        sizeFields[axis].setValue(String.valueOf(current().size(axis)));
    }

    private void select(int slot) {
        selected = slot;
        rebuild();
    }

    private void rebuild() {
        clearWidgets();
        setFocused(null);
        init();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        super.render(g, mouseX, mouseY, partialTick);

        g.drawCenteredString(font, title, width / 2, top, 0xFFFFFF);
        g.drawString(font, "Name", left, top + 47, 0xE0E0E0);

        for (int axis = 0; axis < 3; axis++) {
            int y = top + 72 + axis * 24;
            g.drawString(font, AXIS_LABELS[axis], left, y + 2, 0xE0E0E0);
            g.drawString(font, AXIS_HINTS[axis], left, y + 11, 0x808080);
        }
        g.drawString(font, "Block you hit", left + 180, top + 62, 0xE0E0E0);

        BoxSettings s = current();
        String size = s.length() + " x " + s.width() + " x " + s.height() + " = " + s.volume() + " blocks";
        g.drawCenteredString(font, size, width / 2, top + 174, 0xFFFFFF);

        int max = maxBlocks();
        if (max > 0 && s.volume() > max) {
            g.drawCenteredString(font, Component.literal("Ultimine's block limit is " + max + ": only the nearest " + max + " get mined")
                    .withStyle(ChatFormatting.YELLOW), width / 2, top + 186, 0xFFFFFF);
        }
    }

    private static int maxBlocks() {
        try {
            return FTBUltimineServerConfig.MAX_BLOCKS.get();
        } catch (RuntimeException e) {
            return -1;
        }
    }

    @Override
    public void removed() {
        ClientBoxes.setAll(boxes);
        super.removed();
    }
}
