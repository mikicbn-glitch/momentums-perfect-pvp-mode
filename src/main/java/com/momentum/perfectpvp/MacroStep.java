package com.momentum.perfectpvp;

/** One editable macro instruction. Delay is measured in Minecraft ticks (20 ticks/second). */
public final class MacroStep {
    public enum Action {
        WAIT,
        SELECT_HOTBAR_SLOT,
        USE_MAIN_HAND
    }

    public Action action = Action.WAIT;
    /** Delay before this instruction is executed. */
    public int delayTicks = 0;
    /** Zero-based hotbar slot, used only by SELECT_HOTBAR_SLOT. */
    public int hotbarSlot = 0;
    /**
     * Optional item requirement (registry id such as "minecraft:ender_pearl").
     * Empty means no requirement. If the item is missing when the step runs, the macro is cancelled.
     */
    public String requireItem = "";

    public MacroStep() {}

    public MacroStep(Action action, int delayTicks, int hotbarSlot) {
        this(action, delayTicks, hotbarSlot, "");
    }

    public MacroStep(Action action, int delayTicks, int hotbarSlot, String requireItem) {
        this.action = action == null ? Action.WAIT : action;
        this.delayTicks = Math.max(0, Math.min(1200, delayTicks));
        this.hotbarSlot = Math.max(0, Math.min(8, hotbarSlot));
        this.requireItem = requireItem == null ? "" : requireItem;
    }

    public MacroStep copy() {
        return new MacroStep(action, delayTicks, hotbarSlot, requireItem);
    }

    public String actionName() {
        return switch (action == null ? Action.WAIT : action) {
            case WAIT -> "Bekle";
            case SELECT_HOTBAR_SLOT -> "Hotbar seç";
            case USE_MAIN_HAND -> "Ana eli kullan";
        };
    }
}
