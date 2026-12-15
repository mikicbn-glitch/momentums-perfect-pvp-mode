package com.momentum.perfectpvp;

import java.util.ArrayList;
import java.util.List;

/** Persisted, named, editable macro preset. */
public final class MacroPreset {
    public String name = "Makro";
    public List<MacroStep> steps = new ArrayList<>();
    /** When true the hotbar slot that was selected before the macro started is restored at the end. */
    public boolean restoreSlot = true;

    public MacroPreset() {}

    public MacroPreset(String name, List<MacroStep> steps) {
        this.name = name == null || name.isBlank() ? "Makro" : name;
        this.steps = new ArrayList<>();
        if (steps != null) for (MacroStep step : steps) {
            if (step != null) this.steps.add(step.copy());
        }
    }

    public MacroPreset copy() {
        MacroPreset copy = new MacroPreset(name, steps);
        copy.restoreSlot = restoreSlot;
        return copy;
    }
}
