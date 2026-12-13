package com.momentum.perfectpvp;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Runs user-configured, non-attack key chords on the client. */
public final class SmartKeyEngine {
    private final Map<Integer, Boolean> previousStates = new HashMap<>();

    public void tick(Minecraft client, List<SmartKeyBinding> bindings) {
        if (client.player == null || client.gameMode == null || client.screen != null
                || !MomentumsPerfectPvpModeClient.isSmartKeysEnabled() || bindings == null) {
            previousStates.clear();
            return;
        }
        previousStates.keySet().removeIf(index -> index < 0 || index >= bindings.size());
        long window = client.getWindow().getWindow();
        for (int i = 0; i < bindings.size(); i++) {
            SmartKeyBinding binding = bindings.get(i);
            if (binding == null || !binding.enabled || binding.action == null) continue;
            boolean keyDown = GLFW.glfwGetKey(window, binding.keyCode) == GLFW.GLFW_PRESS;
            boolean mouseDown = binding.mouseButton < 0
                    || GLFW.glfwGetMouseButton(window, binding.mouseButton) == GLFW.GLFW_PRESS;
            boolean modifiersDown = modifierDown(window, binding.modifiers);
            boolean down = keyDown && mouseDown && modifiersDown;
            boolean wasDown = previousStates.getOrDefault(i, false);
            if (down && !wasDown) execute(client, binding);
            previousStates.put(i, down);
        }
    }

    private boolean modifierDown(long window, int modifiers) {
        return isModifierDown(window, modifiers, GLFW.GLFW_MOD_SHIFT,
                    GLFW.GLFW_KEY_LEFT_SHIFT, GLFW.GLFW_KEY_RIGHT_SHIFT)
                && isModifierDown(window, modifiers, GLFW.GLFW_MOD_CONTROL,
                    GLFW.GLFW_KEY_LEFT_CONTROL, GLFW.GLFW_KEY_RIGHT_CONTROL)
                && isModifierDown(window, modifiers, GLFW.GLFW_MOD_ALT,
                    GLFW.GLFW_KEY_LEFT_ALT, GLFW.GLFW_KEY_RIGHT_ALT)
                && isModifierDown(window, modifiers, GLFW.GLFW_MOD_SUPER,
                    GLFW.GLFW_KEY_LEFT_SUPER, GLFW.GLFW_KEY_RIGHT_SUPER);
    }

    private boolean isModifierDown(long window, int mask, int flag, int leftKey, int rightKey) {
        if ((mask & flag) == 0) return true;
        return GLFW.glfwGetKey(window, leftKey) == GLFW.GLFW_PRESS
                || GLFW.glfwGetKey(window, rightKey) == GLFW.GLFW_PRESS;
    }

    private void execute(Minecraft client, SmartKeyBinding binding) {
        switch (binding.action) {
            case SELECT_HOTBAR_SLOT -> client.player.getInventory().setSelectedSlot(
                    Math.max(0, Math.min(8, binding.hotbarSlot)));
            case USE_MAIN_HAND -> client.gameMode.useItem(client.player, InteractionHand.MAIN_HAND);
        }
    }
}
