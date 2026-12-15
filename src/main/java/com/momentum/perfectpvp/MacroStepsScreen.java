package com.momentum.perfectpvp;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Edits one macro: name, step list, add step, copy / export / delete. */
public final class MacroStepsScreen extends MenuScreen {
    private static int stepPage;
    private final int macroIndex;
    private int pages = 1;

    public MacroStepsScreen(int macroIndex) {
        super(Tab.MACROS, MacroEditorScreen::new);
        this.macroIndex = macroIndex;
    }

    private MacroPreset macro() {
        List<MacroPreset> list = cfg().macros;
        return macroIndex >= 0 && macroIndex < list.size() ? list.get(macroIndex) : null;
    }

    @Override
    protected void buildContent() {
        MomentumConfig c = cfg();
        MacroPreset macro = macro();
        if (macro == null) return;

        // Row 0: name + start.
        EditBox nameBox = new EditBox(font, cx, cy, cw - 54, 20, Component.literal("Makro adı"));
        nameBox.setMaxLength(24);
        nameBox.setValue(macro.name);
        nameBox.setResponder(value -> rename(macro, value));
        addRenderableWidget(nameBox);
        addRenderableWidget(Button.builder(Component.literal("Başlat"), b -> {
            minecraft.setScreen(null);
            MacroEngine.getInstance().start(macro);
        }).bounds(cx + cw - 52, cy, 52, 20).build());

        // Steps.
        int perPage = Math.max(2, contentRows() - 3);
        pages = Math.max(1, (macro.steps.size() + perPage - 1) / perPage);
        stepPage = Math.max(0, Math.min(stepPage, pages - 1));
        int first = stepPage * perPage;
        int last = Math.min(macro.steps.size(), first + perPage);
        for (int i = first; i < last; i++) {
            final int stepIndex = i;
            MacroStep step = macro.steps.get(i);
            int y = cy + (1 + i - first) * ROW;
            addRenderableWidget(Button.builder(Component.literal(shorten(stepLabel(i, step), 44)),
                    b -> go(new StepEditScreen(macroIndex, stepIndex), "")).bounds(cx, y, cw, 20).build());
        }

        // Pager + add step + restore-slot toggle.
        int y = cy + (1 + perPage) * ROW;
        int middle = (cw - 52 - 2) / 2;
        addRenderableWidget(Button.builder(Component.literal("<"), b -> {
            stepPage = Math.max(0, stepPage - 1);
            rebuildWidgets();
        }).bounds(cx, y, 22, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+ Adım ekle"), b -> addStep(macro))
                .bounds(cx + 24, y, middle, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Yuva geri: " + onOff(macro.restoreSlot)), b -> {
            macro.restoreSlot = !macro.restoreSlot;
            cfg().save();
            b.setMessage(Component.literal("Yuva geri: " + onOff(macro.restoreSlot)));
        }).bounds(cx + 26 + middle, y, middle, 20).build());
        addRenderableWidget(Button.builder(Component.literal(">"), b -> {
            stepPage = Math.min(pages - 1, stepPage + 1);
            rebuildWidgets();
        }).bounds(cx + cw - 22, y, 22, 20).build());

        // Copy / export / delete.
        int row = 2 + perPage;
        button(row, 0, 3, "Kopyala", b -> copyMacro(macro));
        button(row, 1, 3, "Dışa aktar", b -> {
            String file = MacroIO.export(macro);
            notice = file == null ? "Dışa aktarılamadı" : MacroIO.folderName() + "/" + file;
            rebuildWidgets();
        });
        button(row, 2, 3, "Sil", b -> {
            if (confirm("macro" + macroIndex)) {
                MacroEngine.getInstance().cancel();
                c.macros.remove(macro);
                c.save();
                go(new MacroEditorScreen(), "Makro silindi");
            } else {
                b.setMessage(Component.literal("Emin misin?"));
            }
        });
    }

    private String stepLabel(int i, MacroStep step) {
        StringBuilder sb = new StringBuilder((i + 1) + ". " + step.actionName());
        if (step.action == MacroStep.Action.SELECT_HOTBAR_SLOT) sb.append(" ").append(step.hotbarSlot + 1);
        sb.append(" | ").append(step.delayTicks).append(" tick");
        if (step.requireItem != null && !step.requireItem.isBlank()) {
            sb.append(" | ").append(MacroEngine.shortId(step.requireItem));
        }
        return sb.toString();
    }

    private void addStep(MacroPreset macro) {
        if (macro.steps.size() >= MomentumConfig.MAX_STEPS) {
            notice = "En fazla " + MomentumConfig.MAX_STEPS + " adım";
            rebuildWidgets();
            return;
        }
        MacroStep.Action next = MacroStep.Action.SELECT_HOTBAR_SLOT;
        if (!macro.steps.isEmpty()
                && macro.steps.get(macro.steps.size() - 1).action == MacroStep.Action.SELECT_HOTBAR_SLOT) {
            next = MacroStep.Action.USE_MAIN_HAND;
        }
        macro.steps.add(new MacroStep(next, MomentumsPerfectPvpModeClient.getDefaultStepTicks(), 0));
        cfg().save();
        go(new StepEditScreen(macroIndex, macro.steps.size() - 1), "Adım eklendi");
    }

    private void copyMacro(MacroPreset macro) {
        MomentumConfig c = cfg();
        if (c.macros.size() >= MomentumConfig.MAX_MACROS) {
            notice = "En fazla " + MomentumConfig.MAX_MACROS + " makro";
            rebuildWidgets();
            return;
        }
        MacroPreset copy = macro.copy();
        copy.name = MacroIO.uniqueName(c, macro.name + " kopya");
        c.macros.add(copy);
        c.save();
        go(new MacroStepsScreen(c.macros.size() - 1), "Kopyalandı");
    }

    private void rename(MacroPreset macro, String value) {
        String name = value == null ? "" : value.trim();
        if (name.isEmpty()) {
            notice = "Ad boş olamaz";
            return;
        }
        for (MacroPreset other : cfg().macros) {
            if (other != macro && other.name.equalsIgnoreCase(name)) {
                notice = "Bu isim başka makroda kullanılıyor";
                return;
            }
        }
        String old = macro.name;
        macro.name = name;
        for (SmartKeyBinding binding : cfg().smartBindings) {
            if (binding.action == SmartKeyBinding.Action.RUN_MACRO && old.equalsIgnoreCase(binding.macroName)) {
                binding.macroName = name;
            }
        }
        cfg().save();
        notice = "";
    }

    @Override
    protected String footerText() {
        MacroPreset macro = macro();
        return macro == null ? "Makro bulunamadı"
                : macro.steps.size() + "/" + MomentumConfig.MAX_STEPS + " adım - sayfa " + (stepPage + 1) + "/" + pages;
    }
}
