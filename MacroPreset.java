package com.momentum.perfectpvp;

import java.util.ArrayList;
import java.util.List;

/** Persisted editable macro preset. */
public final class MacroPreset {
    public String name = "Yeni makro";
    public List<MacroStep> steps = new ArrayList<>();

    public MacroPreset() {}

    public MacroPreset(String name, List<MacroStep> steps) {
        this.name = name == null || name.isBlank() ? "Yeni makro" : name;
        this.steps = new ArrayList<>();
        if (steps != null) for (MacroStep step : steps) {
            if (step != null) this.steps.add(new MacroStep(step.action, step.delayTicks, step.hotbarSlot));
        }
    }
}
