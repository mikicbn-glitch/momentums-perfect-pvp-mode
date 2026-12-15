package com.momentum.perfectpvp;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Edits one chord: key capture, action, slot / macro, on-off and delete. */
public final class BindingEditScreen extends MenuScreen {
    private final int index;

    public BindingEditScreen(int index) {
        super(Tab.KEYS, SmartKeysScreen::new);
        this.index = index;
    }

    private SmartKeyBinding binding() {
        List<SmartKeyBinding> list = cfg().smartBindings;
        return index >= 0 && index < list.size() ? list.get(index) : null;
    }

    @Override
    protected void buildContent() {
        MomentumConfig c = cfg();
        SmartKeyBinding b = binding();
        if (b == null) return;

        button(0, 0, 1, "Tuş: " + KeyNames.chord(b) + "  (değiştir)", x ->
                minecraft.setScreen(new KeyCaptureScreen(b.copy(), this::applyChord,
                        () -> new BindingEditScreen(index))));

        button(1, 0, 1, "Eylem: " + b.actionLabel(), x -> {
            SmartKeyBinding.Action[] all = SmartKeyBinding.Action.values();
            b.action = all[(b.action.ordinal() + 1) % all.length];
            if (b.action == SmartKeyBinding.Action.RUN_MACRO
                    && (b.macroName == null || b.macroName.isBlank()) && !c.macros.isEmpty()) {
                b.macroName = c.macros.get(0).name;
            }
            c.save();
            rebuildWidgets();
        });

        if (b.action == SmartKeyBinding.Action.SELECT_HOTBAR_SLOT) {
            stepper(2, "Hotbar yuvası: " + (b.hotbarSlot + 1),
                    () -> { b.hotbarSlot = (b.hotbarSlot + 8) % 9; c.save(); },
                    () -> { b.hotbarSlot = (b.hotbarSlot + 1) % 9; c.save(); });
        } else if (b.action == SmartKeyBinding.Action.RUN_MACRO) {
            if (c.macros.isEmpty()) {
                button(2, 0, 1, "Makro yok - Makro sekmesinde oluştur", x -> { }).active = false;
            } else {
                button(2, 0, 1, "Makro: " + (b.macroName.isBlank() ? "?" : b.macroName) + "  (değiştir)", x -> {
                    int at = -1;
                    for (int i = 0; i < c.macros.size(); i++) {
                        if (c.macros.get(i).name.equalsIgnoreCase(b.macroName)) at = i;
                    }
                    b.macroName = c.macros.get((at + 1) % c.macros.size()).name;
                    c.save();
                    rebuildWidgets();
                });
            }
        }

        button(3, 0, 2, "Durum: " + onOff(b.enabled), x -> {
            b.enabled = !b.enabled;
            c.save();
            x.setMessage(Component.literal("Durum: " + onOff(b.enabled)));
        });
        button(3, 1, 2, "Sil", x -> {
            if (confirm("del" + index)) {
                MomentumsPerfectPvpModeClient.removeSmartBinding(index);
                go(new SmartKeysScreen(), "Kombinasyon silindi");
            } else {
                x.setMessage(Component.literal("Emin misin? Tekrar bas"));
            }
        });
    }

    private void applyChord(SmartKeyBinding picked) {
        MomentumConfig c = cfg();
        SmartKeyBinding b = binding();
        if (b == null) {
            go(new SmartKeysScreen(), "");
            return;
        }
        for (int i = 0; i < c.smartBindings.size(); i++) {
            if (i != index && c.smartBindings.get(i).sameChord(picked)) {
                go(new BindingEditScreen(index), "Bu kombinasyon başka satırda kullanılıyor");
                return;
            }
        }
        b.keyCode = picked.keyCode;
        b.mouseButton = picked.mouseButton;
        b.modifiers = picked.modifiers;
        c.save();
        go(new BindingEditScreen(index), "Kombinasyon güncellendi");
    }

    @Override
    protected void renderContent(GuiGraphics g) {
        SmartKeyBinding b = binding();
        if (b == null) {
            g.drawString(font, "Kombinasyon bulunamadı.", cx, cy + 4, 0xFFFF8A80);
            return;
        }
        int y = cy + 4 * ROW + 2;
        List<String> names = Conflicts.names(b);
        if (names.isEmpty()) {
            g.drawString(font, "Minecraft tuşlarıyla çakışma yok.", cx, y, 0xFF8BE28B);
        } else {
            g.drawString(font, shorten("Çakışma: " + String.join(", ", names), 46), cx, y, 0xFFFF8A80);
            g.drawString(font, "Bu tuş oyundaki işlevini de tetikler.", cx, y + 11, 0xFFFFD080);
        }
    }

    @Override
    protected String footerText() {
        return "Kombinasyon " + (index + 1) + "/" + cfg().smartBindings.size();
    }
}
