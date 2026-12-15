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
        long window = client.getWindow().handle();
        int heldModifiers = heldModifiers(window);
        for (int i = 0; i < bindings.size(); i++) {
            SmartKeyBinding binding = bindings.get(i);
            if (binding == null || !binding.enabled || binding.action == null) continue;
            if (binding.keyCode < 0 && binding.mouseButton < 0) continue;
            boolean keyDown = binding.keyCode < 0
                    || GLFW.glfwGetKey(window, binding.keyCode) == GLFW.GLFW_PRESS;
            boolean mouseDown = binding.mouseButton < 0
                    || GLFW.glfwGetMouseButton(window, binding.mouseButton) == GLFW.GLFW_PRESS;
            // Exact modifier match, so "K" and "Shift + K" can be used for different actions.
            boolean down = keyDown && mouseDown && heldModifiers == (binding.modifiers & 0x0F);
            boolean wasDown = previousStates.getOrDefault(i, false);
            if (down && !wasDown) execute(client, binding);
            previousStates.put(i, down);
        }
    }

    private static int heldModifiers(long window) {
        int mask = 0;
        if (isDown(window, GLFW.GLFW_KEY_LEFT_SHIFT, GLFW.GLFW_KEY_RIGHT_SHIFT)) mask |= GLFW.GLFW_MOD_SHIFT;
        if (isDown(window, GLFW.GLFW_KEY_LEFT_CONTROL, GLFW.GLFW_KEY_RIGHT_CONTROL)) mask |= GLFW.GLFW_MOD_CONTROL;
        if (isDown(window, GLFW.GLFW_KEY_LEFT_ALT, GLFW.GLFW_KEY_RIGHT_ALT)) mask |= GLFW.GLFW_MOD_ALT;
        if (isDown(window, GLFW.GLFW_KEY_LEFT_SUPER, GLFW.GLFW_KEY_RIGHT_SUPER)) mask |= GLFW.GLFW_MOD_SUPER;
        return mask;
    }

    private static boolean isDown(long window, int leftKey, int rightKey) {
        return GLFW.glfwGetKey(window, leftKey) == GLFW.GLFW_PRESS
                || GLFW.glfwGetKey(window, rightKey) == GLFW.GLFW_PRESS;
    }

    private void execute(Minecraft client, SmartKeyBinding binding) {
        int current = client.player.getInventory().getSelectedSlot();
        switch (binding.action) {
            case SELECT_HOTBAR_SLOT -> client.player.getInventory().setSelectedSlot(
                    Math.max(0, Math.min(8, binding.hotbarSlot)));
            case USE_MAIN_HAND -> client.gameMode.useItem(client.player, InteractionHand.MAIN_HAND);
            case NEXT_HOTBAR_SLOT -> client.player.getInventory().setSelectedSlot((current + 1) % 9);
            case PREVIOUS_HOTBAR_SLOT -> client.player.getInventory().setSelectedSlot((current + 8) % 9);
            case RUN_MACRO -> MacroEngine.getInstance().startByName(binding.macroName);
            case CANCEL_MACRO -> MacroEngine.getInstance().cancel();
        }
    }
}
