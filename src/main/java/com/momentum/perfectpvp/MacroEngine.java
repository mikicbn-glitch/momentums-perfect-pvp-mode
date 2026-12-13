package com.momentum.perfectpvp;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;

import java.util.ArrayList;
import java.util.List;

/**
 * Sequential, single-instance macro runner.
 * It deliberately exposes only inventory selection and main-hand item use;
 * it does not automate attacks against entities.
 */
public final class MacroEngine {
    private static final int MAX_STEPS = 128;
    private static final MacroEngine INSTANCE = new MacroEngine();

    private List<MacroStep> steps = List.of();
    private int stepIndex;
    private int ticksRemaining;
    private boolean running;
    private int originalHotbarSlot = -1;

    private MacroEngine() {}

    public static MacroEngine getInstance() {
        return INSTANCE;
    }

    public void registerTickHandler() {
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    public boolean start(List<MacroStep> requestedSteps) {
        Minecraft client = Minecraft.getInstance();
        if (running || requestedSteps == null || requestedSteps.isEmpty()
                || requestedSteps.size() > MAX_STEPS || client.player == null
                || client.gameMode == null || client.screen != null) {
            return false;
        }
        List<MacroStep> safeCopy = new ArrayList<>();
        for (MacroStep step : requestedSteps) {
            if (step == null || step.action == null) return false;
            safeCopy.add(new MacroStep(step.action, step.delayTicks, step.hotbarSlot));
        }
        originalHotbarSlot = client.player.getInventory().getSelectedSlot();
        steps = List.copyOf(safeCopy);
        stepIndex = 0;
        ticksRemaining = steps.get(0).delayTicks;
        running = true;
        return true;
    }

    public void cancel() {
        Minecraft client = Minecraft.getInstance();
        if (originalHotbarSlot >= 0 && client.player != null) {
            client.player.getInventory().setSelectedSlot(originalHotbarSlot);
        }
        originalHotbarSlot = -1;
        running = false;
        steps = List.of();
        stepIndex = 0;
        ticksRemaining = 0;
    }

    public boolean isRunning() {
        return running;
    }

    private void tick(Minecraft client) {
        if (!running) return;
        if (client.player == null || client.gameMode == null || client.screen != null) {
            cancel();
            return;
        }

        if (ticksRemaining > 0) {
            ticksRemaining--;
            if (ticksRemaining > 0) return;
        }

        // Execute at most one instruction per client tick, including zero-delay steps.
        if (stepIndex >= steps.size()) {
            cancel();
            return;
        }

        MacroStep step = steps.get(stepIndex++);
        switch (step.action) {
            case WAIT -> { /* The configured delay is the action. */ }
            case SELECT_HOTBAR_SLOT ->
                    client.player.getInventory().setSelectedSlot(step.hotbarSlot);
            case USE_MAIN_HAND ->
                    client.gameMode.useItem(client.player, InteractionHand.MAIN_HAND);
        }

        if (stepIndex >= steps.size()) {
            cancel();
        } else {
            ticksRemaining = steps.get(stepIndex).delayTicks;
        }
    }
}
