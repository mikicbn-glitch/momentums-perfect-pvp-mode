package com.momentum.perfectpvp;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Supplier;

/**
 * Shared compact, tabbed layout for every Momentum screen. The panel always fits the window
 * (Minecraft GUI sizes on phones are small), and sub screens get a "< Geri" button.
 */
public abstract class MenuScreen extends Screen {
    public enum Tab {
        GENERAL("Genel"), KEYS("Tuşlar"), MACROS("Makro"), TRAINING("Antrenman");

        final String label;

        Tab(String label) {
            this.label = label;
        }
    }

    protected static final int ROW = 22;
    /** Short message shown in the footer; survives screen changes until replaced. */
    protected static String notice = "";

    private final Tab current;
    private final Supplier<Screen> back;
    protected int px, py, pw, ph;
    protected int cx, cy, cw, ch;
    private String armedKey = "";
    private long armedUntil;

    protected MenuScreen(Tab current, Supplier<Screen> back) {
        super(Component.literal("momentum's perfect pvp mode"));
        this.current = current;
        this.back = back;
    }

    protected abstract void buildContent();

    protected void renderContent(GuiGraphics g) {}

    protected String footerText() {
        return "";
    }

    protected static MomentumConfig cfg() {
        return MomentumsPerfectPvpModeClient.getConfig();
    }

    protected static void go(Screen screen, String message) {
        notice = message == null ? "" : message;
        Minecraft.getInstance().setScreen(screen);
    }

    @Override
    protected void init() {
        pw = Math.min(width - 8, 300);
        ph = Math.min(height - 8, 200);
        px = (width - pw) / 2;
        py = (height - ph) / 2;

        Tab[] tabs = Tab.values();
        int tabWidth = (pw - 8) / tabs.length;
        for (int i = 0; i < tabs.length; i++) {
            Tab tab = tabs[i];
            String label = tab == current ? "[" + tab.label + "]" : tab.label;
            Button button = Button.builder(Component.literal(label), b -> openTab(tab))
                    .bounds(px + 4 + i * tabWidth, py + 4, tabWidth - 2, 16).build();
            button.active = back != null || tab != current;
            addRenderableWidget(button);
        }

        cx = px + 8;
        cy = py + 26;
        cw = pw - 16;
        ch = ph - 26 - 26;

        if (back != null) {
            addRenderableWidget(Button.builder(Component.literal("< Geri"), b -> go(back.get(), notice))
                    .bounds(px + 6, py + ph - 22, 50, 18).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Kapat"), b -> onClose())
                .bounds(px + pw - 56, py + ph - 22, 50, 18).build());
        buildContent();
    }

    private void openTab(Tab tab) {
        Screen next = switch (tab) {
            case GENERAL -> new MomentumSettingsScreen();
            case KEYS -> new SmartKeysScreen();
            case MACROS -> new MacroEditorScreen();
            case TRAINING -> new TrainingScreen();
        };
        go(next, "");
    }

    /** Number of 22px rows that fit in the content area (at least 3). */
    protected int contentRows() {
        return Math.max(3, ch / ROW);
    }

    /** Grid button: row index, column, column count. */
    protected Button button(int row, int col, int cols, String label, Button.OnPress action) {
        int gap = 2;
        int width = (cw - gap * (cols - 1)) / cols;
        Button button = Button.builder(Component.literal(label), action)
                .bounds(cx + col * (width + gap), cy + row * ROW, width, 20).build();
        addRenderableWidget(button);
        return button;
    }

    /** "-" [label] "+" row. Both actions rebuild the screen afterwards. */
    protected void stepper(int row, String label, Runnable minus, Runnable plus) {
        int y = cy + row * ROW;
        addRenderableWidget(Button.builder(Component.literal("-"), b -> {
            minus.run();
            rebuildWidgets();
        }).bounds(cx, y, 24, 20).build());
        Button middle = Button.builder(Component.literal(label), b -> { })
                .bounds(cx + 26, y, cw - 52, 20).build();
        middle.active = false;
        addRenderableWidget(middle);
        addRenderableWidget(Button.builder(Component.literal("+"), b -> {
            plus.run();
            rebuildWidgets();
        }).bounds(cx + cw - 24, y, 24, 20).build());
    }

    /** Two-press confirmation: returns true on the second press within three seconds. */
    protected boolean confirm(String key) {
        long now = System.currentTimeMillis();
        if (key.equals(armedKey) && now < armedUntil) {
            armedKey = "";
            return true;
        }
        armedKey = key;
        armedUntil = now + 3000;
        return false;
    }

    protected static String onOff(boolean value) {
        return value ? "Açık" : "Kapalı";
    }

    protected static String shorten(String text, int max) {
        if (text.length() <= max) return text;
        return text.substring(0, Math.max(1, max - 1)) + "…";
    }

    private static String[] wrap(String text, int max) {
        if (text.length() <= max) return new String[]{text};
        int cut = text.lastIndexOf(' ', max);
        if (cut < max / 2) cut = max;
        String first = text.substring(0, cut).trim();
        String rest = text.substring(cut).trim();
        if (rest.length() > max) rest = rest.substring(0, max - 1) + "…";
        return new String[]{first, rest};
    }

    @Override
    public boolean isPauseScreen() {
        // Keep the world running so training dummies appear immediately and stats stay live.
        return false;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(px, py, px + pw, py + ph, 0xE61A1D27);
        g.fill(px + 4, py + ph - 26, px + pw - 4, py + ph - 25, 0x33FFFFFF);
        renderContent(g);

        boolean hasNotice = !notice.isBlank();
        String text = hasNotice ? notice : footerText();
        if (!text.isBlank()) {
            int left = px + (back != null ? 60 : 8);
            int maxChars = Math.max(10, (px + pw - 62 - left) / 6);
            String[] lines = wrap(text, maxChars);
            int color = hasNotice ? 0xFFFFD080 : 0xFFB9C7D8;
            for (int i = 0; i < lines.length && i < 2; i++) {
                g.drawString(font, lines[i], left, py + ph - 22 + i * 10, color);
            }
        }
        super.render(g, mouseX, mouseY, delta);
    }
}
