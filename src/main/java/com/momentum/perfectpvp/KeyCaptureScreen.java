package com.momentum.perfectpvp;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Builds a chord: press a keyboard key (modifiers you hold are included), click an empty area
 * with a mouse button, or use the "<" / ">" and toggle buttons (handy without a keyboard).
 */
public final class KeyCaptureScreen extends Screen {
    private final SmartKeyBinding work;
    private final Consumer<SmartKeyBinding> onSave;
    private final Supplier<Screen> onCancel;
    private String warning = "";
    private int px, py, pw, ph;

    public KeyCaptureScreen(SmartKeyBinding initial, Consumer<SmartKeyBinding> onSave, Supplier<Screen> onCancel) {
        super(Component.literal("Tuş kombinasyonu"));
        this.work = initial == null ? new SmartKeyBinding() : initial;
        this.onSave = onSave;
        this.onCancel = onCancel;
    }

    @Override
    protected void init() {
        pw = Math.min(width - 8, 290);
        ph = Math.min(height - 8, 156);
        px = (width - pw) / 2;
        py = (height - ph) / 2;
        int x = px + 8;
        int w = pw - 16;
        int y = py + 44;

        // Keyboard key row.
        addRenderableWidget(Button.builder(Component.literal("<"), b -> {
            work.keyCode = KeyNames.nextKey(work.keyCode, -1);
            rebuildWidgets();
        }).bounds(x, y, 22, 18).build());
        addRenderableWidget(Button.builder(Component.literal(
                "Tuş: " + (work.keyCode >= 32 ? KeyNames.key(work.keyCode) + "  (tıkla: sil)" : "yok")), b -> {
            work.keyCode = -1;
            rebuildWidgets();
        }).bounds(x + 24, y, w - 48, 18).build());
        addRenderableWidget(Button.builder(Component.literal(">"), b -> {
            work.keyCode = KeyNames.nextKey(work.keyCode, 1);
            rebuildWidgets();
        }).bounds(x + w - 22, y, 22, 18).build());

        // Mouse button row.
        y += 20;
        addRenderableWidget(Button.builder(Component.literal("<"), b -> {
            work.mouseButton = stepMouse(work.mouseButton, -1);
            rebuildWidgets();
        }).bounds(x, y, 22, 18).build());
        addRenderableWidget(Button.builder(Component.literal(
                "Fare: " + (work.mouseButton >= 0 ? KeyNames.mouse(work.mouseButton) : "yok")), b -> {
            work.mouseButton = -1;
            rebuildWidgets();
        }).bounds(x + 24, y, w - 48, 18).build());
        addRenderableWidget(Button.builder(Component.literal(">"), b -> {
            work.mouseButton = stepMouse(work.mouseButton, 1);
            rebuildWidgets();
        }).bounds(x + w - 22, y, 22, 18).build());

        // Modifier toggles.
        y += 20;
        int third = (w - 4) / 3;
        modifierButton(x, y, third, "Shift", GLFW.GLFW_MOD_SHIFT);
        modifierButton(x + third + 2, y, third, "Ctrl", GLFW.GLFW_MOD_CONTROL);
        modifierButton(x + 2 * (third + 2), y, third, "Alt", GLFW.GLFW_MOD_ALT);

        // Save / cancel.
        y += 20;
        int half = (w - 2) / 2;
        addRenderableWidget(Button.builder(Component.literal("Kaydet"), b -> save())
                .bounds(x, y, half, 18).build());
        addRenderableWidget(Button.builder(Component.literal("İptal"), b -> cancel())
                .bounds(x + half + 2, y, half, 18).build());
    }

    private void modifierButton(int x, int y, int width, String name, int flag) {
        boolean on = (work.modifiers & flag) != 0;
        addRenderableWidget(Button.builder(Component.literal(name + ": " + (on ? "açık" : "kapalı")), b -> {
            work.modifiers ^= flag;
            rebuildWidgets();
        }).bounds(x, y, width, 18).build());
    }

    private static int stepMouse(int current, int dir) {
        int next = current + dir;
        if (next < -1) next = 7;
        if (next > 7) next = -1;
        return next;
    }

    private void save() {
        if (!work.isValid()) {
            warning = "Önce bir tuş veya fare tuşu seç.";
            return;
        }
        onSave.accept(work.copy());
    }

    private void cancel() {
        minecraft.setScreen(onCancel.get());
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            cancel();
            return true;
        }
        if (key < 32 || key > 348) return true;
        warning = "";
        if (key == GLFW.GLFW_KEY_LEFT_SHIFT || key == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            work.modifiers |= GLFW.GLFW_MOD_SHIFT;
        } else if (key == GLFW.GLFW_KEY_LEFT_CONTROL || key == GLFW.GLFW_KEY_RIGHT_CONTROL) {
            work.modifiers |= GLFW.GLFW_MOD_CONTROL;
        } else if (key == GLFW.GLFW_KEY_LEFT_ALT || key == GLFW.GLFW_KEY_RIGHT_ALT) {
            work.modifiers |= GLFW.GLFW_MOD_ALT;
        } else if (key == GLFW.GLFW_KEY_LEFT_SUPER || key == GLFW.GLFW_KEY_RIGHT_SUPER) {
            work.modifiers |= GLFW.GLFW_MOD_SUPER;
        } else {
            work.keyCode = key;
            work.modifiers |= event.modifiers() & 0x0F;
        }
        rebuildWidgets();
        return true;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) return true;
        int button = event.button();
        if (button >= 0 && button <= 7) {
            work.mouseButton = button;
            warning = "";
            rebuildWidgets();
        }
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(px, py, px + pw, py + ph, 0xE61A1D27);
        g.drawCenteredString(font, "Tuş kombinasyonu yakala", width / 2, py + 6, 0xFFFFFFFF);
        g.drawCenteredString(font, "Bir tuşa bas ya da boş alana fare tuşuyla tıkla", width / 2, py + 17, 0xFFB9C7D8);
        g.drawCenteredString(font, "Kombinasyon: " + KeyNames.chord(work), width / 2, py + 30, 0xFFFFFFFF);

        int y = py + 44 + 4 * 20 + 1;
        if (!warning.isBlank()) {
            g.drawCenteredString(font, warning, width / 2, y, 0xFFFF8A80);
        } else {
            List<String> names = work.isValid() ? Conflicts.names(work) : List.of();
            if (!names.isEmpty()) {
                String text = "Oyundaki çakışma: " + String.join(", ", names);
                g.drawCenteredString(font, text.length() > 48 ? text.substring(0, 47) + "…" : text,
                        width / 2, y, 0xFFFFD080);
            }
        }
        super.render(g, mouseX, mouseY, delta);
    }
}
