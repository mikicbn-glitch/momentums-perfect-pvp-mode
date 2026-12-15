package com.momentum.perfectpvp;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Sequential, single-instance macro runner.
 * It deliberately exposes only waiting, hotbar selection and main-hand item use;
 * it does not automate attacks against entities.
 */
public final class MacroEngine {
    private static final MacroEngine INSTANCE = new MacroEngine();

    private List<MacroStep> steps = List.of();
    private int stepIndex;
    private int ticksRemaining;
    private boolean running;
    private boolean restoreAtEnd = true;
    private String runningName = "";
    private int originalHotbarSlot = -1;

    private MacroEngine() {}

    public static MacroEngine getInstance() {
        return INSTANCE;
    }

    public void registerTickHandler() {
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    public boolean startByName(String name) {
        String wanted = name == null ? "" : name;
        for (MacroPreset preset : MomentumsPerfectPvpModeClient.getConfig().macros) {
            if (preset.name != null && preset.name.equalsIgnoreCase(wanted)) return start(preset);
        }
        say(Minecraft.getInstance(), "Makro bulunamadı: " + wanted);
        return false;
    }

    /** Starts a macro. Refuses (returns false) while another macro is already running. */
    public boolean start(MacroPreset preset) {
        Minecraft client = Minecraft.getInstance();
        if (preset == null || preset.steps == null) return false;
        if (running) {
            say(client, "Makro zaten çalışıyor: " + runningName);
            return false;
        }
        if (client.player == null || client.gameMode == null || client.screen != null) return false;
        if (preset.steps.isEmpty()) {
            say(client, "Makro boş: " + preset.name);
            return false;
        }
        if (preset.steps.size() > MomentumConfig.MAX_STEPS) return false;
        List<MacroStep> safeCopy = new ArrayList<>();
        for (MacroStep step : preset.steps) {
            if (step == null || step.action == null) return false;
            safeCopy.add(step.copy());
        }
        originalHotbarSlot = client.player.getInventory().getSelectedSlot();
        restoreAtEnd = preset.restoreSlot;
        runningName = preset.name == null ? "" : preset.name;
        steps = List.copyOf(safeCopy);
        stepIndex = 0;
        ticksRemaining = steps.get(0).delayTicks;
        running = true;
        return true;
    }

    /** Manual cancel: restores the original hotbar slot. */
    public void cancel() {
        stop("Makro iptal edildi", true);
    }

    public boolean isRunning() {
        return running;
    }

    public static String itemId(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return "";
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    public static String shortId(String id) {
        if (id == null) return "";
        return id.startsWith("minecraft:") ? id.substring("minecraft:".length()) : id;
    }

    private static void say(Minecraft client, String text) {
        if (client != null && client.player != null) {
            client.player.displayClientMessage(Component.literal("[Momentum] " + text), true);
        }
    }

    private void stop(String message, boolean restore) {
        Minecraft client = Minecraft.getInstance();
        boolean wasRunning = running;
        if (restore && originalHotbarSlot >= 0 && client.player != null) {
            client.player.getInventory().setSelectedSlot(originalHotbarSlot);
        }
        originalHotbarSlot = -1;
        running = false;
        steps = List.of();
        stepIndex = 0;
        ticksRemaining = 0;
        if (wasRunning && message != null) say(client, message);
    }

    private boolean requirementMet(Minecraft client, MacroStep step) {
        if (step.requireItem == null || step.requireItem.isBlank()) return true;
        ItemStack stack = step.action == MacroStep.Action.SELECT_HOTBAR_SLOT
                ? client.player.getInventory().getItem(step.hotbarSlot)
                : client.player.getMainHandItem();
        return step.requireItem.equals(itemId(stack));
    }

    private void tick(Minecraft client) {
        if (!running) return;
        if (client.player == null || client.gameMode == null || client.screen != null) {
            stop("Makro durduruldu", true);
            return;
        }

        if (ticksRemaining > 0) {
            ticksRemaining--;
            if (ticksRemaining > 0) return;
        }

        if (stepIndex >= steps.size()) {
            stop(null, restoreAtEnd);
            return;
        }

        MacroStep step = steps.get(stepIndex);
        if (!requirementMet(client, step)) {
            stop("Makro iptal: eksik eşya (" + shortId(step.requireItem) + ")", true);
            return;
        }
        stepIndex++;

        // Execute at most one instruction per client tick, including zero-delay steps.
        switch (step.action) {
            case WAIT -> { /* The configured delay is the action. */ }
            case SELECT_HOTBAR_SLOT ->
                    client.player.getInventory().setSelectedSlot(step.hotbarSlot);
            case USE_MAIN_HAND ->
                    client.gameMode.useItem(client.player, InteractionHand.MAIN_HAND);
        }

        if (stepIndex >= steps.size()) {
            stop(null, restoreAtEnd);
        } else {
            ticksRemaining = steps.get(stepIndex).delayTicks;
        }
    }
}
