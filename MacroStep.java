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

    public MacroStep() {}

    public MacroStep(Action action, int delayTicks, int hotbarSlot) {
        this.action = action == null ? Action.WAIT : action;
        this.delayTicks = Math.max(0, Math.min(1200, delayTicks));
        this.hotbarSlot = Math.max(0, Math.min(8, hotbarSlot));
    }
}
