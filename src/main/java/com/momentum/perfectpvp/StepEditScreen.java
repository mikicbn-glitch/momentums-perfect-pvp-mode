package com.momentum.perfectpvp;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Locale;

/** Edits one macro step: type, delay, hotbar slot, optional item requirement, order, delete. */
public final class StepEditScreen extends MenuScreen {
    private final int macroIndex;
    private final int stepIndex;

    public StepEditScreen(int macroIndex, int stepIndex) {
        super(Tab.MACROS, () -> new MacroStepsScreen(macroIndex));
        this.macroIndex = macroIndex;
        this.stepIndex = stepIndex;
    }

    private MacroPreset macro() {
        List<MacroPreset> list = cfg().macros;
        return macroIndex >= 0 && macroIndex < list.size() ? list.get(macroIndex) : null;
    }

    private MacroStep step() {
        MacroPreset macro = macro();
        return macro != null && stepIndex >= 0 && stepIndex < macro.steps.size() ? macro.steps.get(stepIndex) : null;
    }

    @Override
    protected void buildContent() {
        MomentumConfig c = cfg();
        MacroPreset macro = macro();
        MacroStep step = step();
        if (macro == null || step == null) return;

        button(0, 0, 1, "Tür: " + step.actionName() + "  (değiştir)", b -> {
            MacroStep.Action[] all = MacroStep.Action.values();
            step.action = all[(step.action.ordinal() + 1) % all.length];
            c.save();
            rebuildWidgets();
        });

        // Delay row: -5 -1 [label] +1 +5.
        int y = cy + ROW;
        int small = 32;
        int middle = cw - 4 * small - 8;
        delayButton(cx, y, small, "-5", -5, step);
        delayButton(cx + small + 2, y, small, "-1", -1, step);
        Button label = Button.builder(Component.literal(String.format(Locale.ROOT,
                "Gecikme: %dt (%.2f sn)", step.delayTicks, step.delayTicks / 20.0)), b -> { })
                .bounds(cx + 2 * small + 4, y, middle, 20).build();
        label.active = false;
        addRenderableWidget(label);
        delayButton(cx + 2 * small + 6 + middle, y, small, "+1", 1, step);
        delayButton(cx + 3 * small + 8 + middle, y, small, "+5", 5, step);

        if (step.action == MacroStep.Action.SELECT_HOTBAR_SLOT) {
            stepper(2, "Hotbar yuvası: " + (step.hotbarSlot + 1),
                    () -> { step.hotbarSlot = (step.hotbarSlot + 8) % 9; c.save(); },
                    () -> { step.hotbarSlot = (step.hotbarSlot + 1) % 9; c.save(); });
        }

        boolean hasRequirement = step.requireItem != null && !step.requireItem.isBlank();
        button(3, 0, 1, hasRequirement
                ? "Eşya şartı: " + MacroEngine.shortId(step.requireItem) + " - tıkla: sil"
                : "Eşya şartı: yok - tıkla: yuvadakini şart yap", b -> {
            if (step.requireItem != null && !step.requireItem.isBlank()) {
                step.requireItem = "";
                notice = "Eşya şartı kaldırıldı";
            } else {
                ItemStack stack = step.action == MacroStep.Action.SELECT_HOTBAR_SLOT
                        ? minecraft.player.getInventory().getItem(step.hotbarSlot)
                        : minecraft.player.getMainHandItem();
                String id = MacroEngine.itemId(stack);
                if (id.isEmpty()) {
                    notice = "Yuva/el boş; şart eklenmedi";
                } else {
                    step.requireItem = id;
                    notice = "Şart: " + MacroEngine.shortId(id);
                }
            }
            c.save();
            rebuildWidgets();
        });

        button(4, 0, 3, "Yukarı", b -> move(macro, -1));
        button(4, 1, 3, "Aşağı", b -> move(macro, 1));
        button(4, 2, 3, "Sil", b -> {
            if (confirm("step" + stepIndex)) {
                macro.steps.remove(stepIndex);
                c.save();
                go(new MacroStepsScreen(macroIndex), "Adım silindi");
            } else {
                b.setMessage(Component.literal("Emin misin?"));
            }
        });
    }

    private void delayButton(int x, int y, int width, String text, int amount, MacroStep step) {
        addRenderableWidget(Button.builder(Component.literal(text), b -> {
            step.delayTicks = Math.max(0, Math.min(1200, step.delayTicks + amount));
            cfg().save();
            rebuildWidgets();
        }).bounds(x, y, width, 20).build());
    }

    private void move(MacroPreset macro, int direction) {
        int to = stepIndex + direction;
        if (to < 0 || to >= macro.steps.size()) return;
        MacroStep moved = macro.steps.remove(stepIndex);
        macro.steps.add(to, moved);
        cfg().save();
        go(new StepEditScreen(macroIndex, to), "");
    }

    @Override
    protected void renderContent(GuiGraphics g) {
        MacroStep step = step();
        if (step == null) {
            g.drawString(font, "Adım bulunamadı.", cx, cy + 4, 0xFFFF8A80);
            return;
        }
        if (step.action != MacroStep.Action.SELECT_HOTBAR_SLOT) {
            g.drawString(font, "Bu adım türünde yuva seçimi yok.", cx, cy + 2 * ROW + 6, 0xFFB9C7D8);
        }
    }

    @Override
    protected String footerText() {
        MacroPreset macro = macro();
        return macro == null ? "" : macro.name + " - adım " + (stepIndex + 1) + "/" + macro.steps.size();
    }
}
