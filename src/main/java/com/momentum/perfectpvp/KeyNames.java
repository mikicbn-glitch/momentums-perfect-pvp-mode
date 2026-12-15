package com.momentum.perfectpvp;

import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/** Human readable (Turkish) names for GLFW key codes and mouse buttons. */
public final class KeyNames {
    /** Keys offered by the "<" / ">" buttons, so a chord can be built without a physical keyboard. */
    private static final int[] CYCLE = buildCycle();

    private KeyNames() {}

    private static int[] buildCycle() {
        List<Integer> keys = new ArrayList<>();
        for (int k = GLFW.GLFW_KEY_A; k <= GLFW.GLFW_KEY_Z; k++) keys.add(k);
        for (int k = GLFW.GLFW_KEY_0; k <= GLFW.GLFW_KEY_9; k++) keys.add(k);
        for (int k = GLFW.GLFW_KEY_F1; k <= GLFW.GLFW_KEY_F12; k++) keys.add(k);
        int[] extra = {
                GLFW.GLFW_KEY_SPACE, GLFW.GLFW_KEY_TAB, GLFW.GLFW_KEY_UP, GLFW.GLFW_KEY_DOWN,
                GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_RIGHT, GLFW.GLFW_KEY_INSERT, GLFW.GLFW_KEY_DELETE,
                GLFW.GLFW_KEY_HOME, GLFW.GLFW_KEY_END, GLFW.GLFW_KEY_PAGE_UP, GLFW.GLFW_KEY_PAGE_DOWN,
                GLFW.GLFW_KEY_GRAVE_ACCENT, GLFW.GLFW_KEY_MINUS, GLFW.GLFW_KEY_EQUAL,
                GLFW.GLFW_KEY_LEFT_BRACKET, GLFW.GLFW_KEY_RIGHT_BRACKET, GLFW.GLFW_KEY_BACKSLASH,
                GLFW.GLFW_KEY_SEMICOLON, GLFW.GLFW_KEY_APOSTROPHE, GLFW.GLFW_KEY_COMMA,
                GLFW.GLFW_KEY_PERIOD, GLFW.GLFW_KEY_SLASH, GLFW.GLFW_KEY_CAPS_LOCK
        };
        for (int k : extra) keys.add(k);
        for (int k = GLFW.GLFW_KEY_KP_0; k <= GLFW.GLFW_KEY_KP_9; k++) keys.add(k);
        int[] out = new int[keys.size()];
        for (int i = 0; i < out.length; i++) out[i] = keys.get(i);
        return out;
    }

    /** Returns the next/previous key in the cycle list (dir = +1 or -1). */
    public static int nextKey(int current, int dir) {
        int index = -1;
        for (int i = 0; i < CYCLE.length; i++) if (CYCLE[i] == current) { index = i; break; }
        if (index < 0) return dir > 0 ? CYCLE[0] : CYCLE[CYCLE.length - 1];
        return CYCLE[(index + dir + CYCLE.length) % CYCLE.length];
    }

    public static String key(int code) {
        if (code >= GLFW.GLFW_KEY_A && code <= GLFW.GLFW_KEY_Z) return String.valueOf((char) code);
        if (code >= GLFW.GLFW_KEY_0 && code <= GLFW.GLFW_KEY_9) return String.valueOf((char) code);
        if (code >= GLFW.GLFW_KEY_F1 && code <= GLFW.GLFW_KEY_F25) return "F" + (code - GLFW.GLFW_KEY_F1 + 1);
        if (code >= GLFW.GLFW_KEY_KP_0 && code <= GLFW.GLFW_KEY_KP_9) return "Num " + (code - GLFW.GLFW_KEY_KP_0);
        return switch (code) {
            case GLFW.GLFW_KEY_SPACE -> "Boşluk";
            case GLFW.GLFW_KEY_APOSTROPHE -> "'";
            case GLFW.GLFW_KEY_COMMA -> ",";
            case GLFW.GLFW_KEY_MINUS -> "-";
            case GLFW.GLFW_KEY_PERIOD -> ".";
            case GLFW.GLFW_KEY_SLASH -> "/";
            case GLFW.GLFW_KEY_SEMICOLON -> ";";
            case GLFW.GLFW_KEY_EQUAL -> "=";
            case GLFW.GLFW_KEY_LEFT_BRACKET -> "[";
            case GLFW.GLFW_KEY_BACKSLASH -> "\\";
            case GLFW.GLFW_KEY_RIGHT_BRACKET -> "]";
            case GLFW.GLFW_KEY_GRAVE_ACCENT -> "`";
            case GLFW.GLFW_KEY_ESCAPE -> "Esc";
            case GLFW.GLFW_KEY_ENTER -> "Enter";
            case GLFW.GLFW_KEY_TAB -> "Tab";
            case GLFW.GLFW_KEY_BACKSPACE -> "Geri sil";
            case GLFW.GLFW_KEY_INSERT -> "Insert";
            case GLFW.GLFW_KEY_DELETE -> "Delete";
            case GLFW.GLFW_KEY_RIGHT -> "Sağ ok";
            case GLFW.GLFW_KEY_LEFT -> "Sol ok";
            case GLFW.GLFW_KEY_DOWN -> "Aşağı ok";
            case GLFW.GLFW_KEY_UP -> "Yukarı ok";
            case GLFW.GLFW_KEY_PAGE_UP -> "Page Up";
            case GLFW.GLFW_KEY_PAGE_DOWN -> "Page Down";
            case GLFW.GLFW_KEY_HOME -> "Home";
            case GLFW.GLFW_KEY_END -> "End";
            case GLFW.GLFW_KEY_CAPS_LOCK -> "Caps Lock";
            case GLFW.GLFW_KEY_SCROLL_LOCK -> "Scroll Lock";
            case GLFW.GLFW_KEY_NUM_LOCK -> "Num Lock";
            case GLFW.GLFW_KEY_PRINT_SCREEN -> "Print Screen";
            case GLFW.GLFW_KEY_PAUSE -> "Pause";
            case GLFW.GLFW_KEY_KP_DECIMAL -> "Num .";
            case GLFW.GLFW_KEY_KP_DIVIDE -> "Num /";
            case GLFW.GLFW_KEY_KP_MULTIPLY -> "Num *";
            case GLFW.GLFW_KEY_KP_SUBTRACT -> "Num -";
            case GLFW.GLFW_KEY_KP_ADD -> "Num +";
            case GLFW.GLFW_KEY_KP_ENTER -> "Num Enter";
            case GLFW.GLFW_KEY_LEFT_SHIFT -> "Sol Shift";
            case GLFW.GLFW_KEY_LEFT_CONTROL -> "Sol Ctrl";
            case GLFW.GLFW_KEY_LEFT_ALT -> "Sol Alt";
            case GLFW.GLFW_KEY_RIGHT_SHIFT -> "Sağ Shift";
            case GLFW.GLFW_KEY_RIGHT_CONTROL -> "Sağ Ctrl";
            case GLFW.GLFW_KEY_RIGHT_ALT -> "Sağ Alt";
            case GLFW.GLFW_KEY_MENU -> "Menü";
            default -> "Tuş " + code;
        };
    }

    public static String mouse(int button) {
        return switch (button) {
            case 0 -> "Sol tık";
            case 1 -> "Sağ tık";
            case 2 -> "Orta tık";
            default -> "Fare " + (button + 1);
        };
    }

    public static String modifiers(int mask) {
        StringBuilder sb = new StringBuilder();
        if ((mask & GLFW.GLFW_MOD_CONTROL) != 0) sb.append("Ctrl + ");
        if ((mask & GLFW.GLFW_MOD_ALT) != 0) sb.append("Alt + ");
        if ((mask & GLFW.GLFW_MOD_SHIFT) != 0) sb.append("Shift + ");
        if ((mask & GLFW.GLFW_MOD_SUPER) != 0) sb.append("Süper + ");
        return sb.toString();
    }

    public static String chord(int keyCode, int mouseButton, int modifiers) {
        StringBuilder sb = new StringBuilder(modifiers(modifiers));
        boolean hasKey = keyCode >= 32;
        if (hasKey) sb.append(key(keyCode));
        if (mouseButton >= 0) {
            if (hasKey) sb.append(" + ");
            sb.append(mouse(mouseButton));
        }
        String text = sb.toString();
        if (text.endsWith(" + ")) text = text.substring(0, text.length() - 3);
        return text.isEmpty() ? "Atanmadı" : text;
    }

    public static String chord(SmartKeyBinding binding) {
        return chord(binding.keyCode, binding.mouseButton, binding.modifiers);
    }
}
