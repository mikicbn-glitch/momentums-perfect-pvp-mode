package com.momentum.perfectpvp;

/** A configurable keyboard + optional mouse chord. GLFW key/button codes are stored as integers. */
public final class SmartKeyBinding {
    public enum Action { SELECT_HOTBAR_SLOT, USE_MAIN_HAND }

    public String name = "Yeni kombinasyon";
    public int keyCode = 75; // K
    /** -1 means keyboard-only; otherwise a GLFW mouse button code. */
    public int mouseButton = -1;
    /** GLFW modifier mask: Shift, Control, Alt and Super. */
    public int modifiers = 0;
    public Action action = Action.SELECT_HOTBAR_SLOT;
    /** Zero-based hotbar slot. */
    public int hotbarSlot = 0;
    public boolean enabled = true;

    public SmartKeyBinding() {}

    public SmartKeyBinding(String name, int keyCode, int mouseButton, Action action, int hotbarSlot) {
        this(name, keyCode, mouseButton, 0, action, hotbarSlot);
    }

    public SmartKeyBinding(String name, int keyCode, int mouseButton, int modifiers, Action action, int hotbarSlot) {
        this.name = name == null || name.isBlank() ? "Yeni kombinasyon" : name;
        this.keyCode = Math.max(32, Math.min(348, keyCode));
        this.mouseButton = mouseButton < -1 || mouseButton > 7 ? -1 : mouseButton;
        this.modifiers = modifiers & 0x0F;
        this.action = action == null ? Action.SELECT_HOTBAR_SLOT : action;
        this.hotbarSlot = Math.max(0, Math.min(8, hotbarSlot));
    }
}
