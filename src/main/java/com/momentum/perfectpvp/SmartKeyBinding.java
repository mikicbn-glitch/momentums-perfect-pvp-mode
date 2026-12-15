package com.momentum.perfectpvp;

/**
 * A configurable chord: optional modifiers (Shift/Ctrl/Alt/Super) + optional keyboard key
 * + optional mouse button. At least one of key or mouse button must be set.
 */
public final class SmartKeyBinding {
    public enum Action {
        SELECT_HOTBAR_SLOT,
        USE_MAIN_HAND,
        NEXT_HOTBAR_SLOT,
        PREVIOUS_HOTBAR_SLOT,
        RUN_MACRO,
        CANCEL_MACRO
    }

    public String name = "Kombinasyon";
    /** GLFW key code, or -1 for "no keyboard key" (mouse-only chord). */
    public int keyCode = -1;
    /** -1 means keyboard-only; otherwise a GLFW mouse button code (0-7). */
    public int mouseButton = -1;
    /** GLFW modifier mask: Shift, Control, Alt and Super. */
    public int modifiers = 0;
    public Action action = Action.SELECT_HOTBAR_SLOT;
    /** Zero-based hotbar slot, used by SELECT_HOTBAR_SLOT. */
    public int hotbarSlot = 0;
    /** Macro name, used by RUN_MACRO. */
    public String macroName = "";
    public boolean enabled = true;

    public SmartKeyBinding() {}

    public SmartKeyBinding(int keyCode, int mouseButton, int modifiers, Action action, int hotbarSlot) {
        this.keyCode = keyCode;
        this.mouseButton = mouseButton;
        this.modifiers = modifiers & 0x0F;
        this.action = action == null ? Action.SELECT_HOTBAR_SLOT : action;
        this.hotbarSlot = Math.max(0, Math.min(8, hotbarSlot));
    }

    public boolean isValid() {
        return (keyCode >= 32 && keyCode <= 348) || (mouseButton >= 0 && mouseButton <= 7);
    }

    public boolean sameChord(SmartKeyBinding other) {
        return other != null && keyCode == other.keyCode
                && mouseButton == other.mouseButton && modifiers == other.modifiers;
    }

    public SmartKeyBinding copy() {
        SmartKeyBinding copy = new SmartKeyBinding(keyCode, mouseButton, modifiers, action, hotbarSlot);
        copy.name = name;
        copy.macroName = macroName == null ? "" : macroName;
        copy.enabled = enabled;
        return copy;
    }

    public String actionLabel() {
        if (action == null) return "?";
        return switch (action) {
            case SELECT_HOTBAR_SLOT -> "Hotbar " + (hotbarSlot + 1);
            case USE_MAIN_HAND -> "Ana eli kullan";
            case NEXT_HOTBAR_SLOT -> "Sonraki hotbar";
            case PREVIOUS_HOTBAR_SLOT -> "Önceki hotbar";
            case RUN_MACRO -> "Makro: " + (macroName == null || macroName.isBlank() ? "?" : macroName);
            case CANCEL_MACRO -> "Makroyu iptal et";
        };
    }
}
