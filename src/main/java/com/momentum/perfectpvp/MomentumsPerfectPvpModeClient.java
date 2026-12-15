package com.momentum.perfectpvp;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

/** Client entrypoint for Momentum's Perfect PvP Mode. */
public final class MomentumsPerfectPvpModeClient implements ClientModInitializer {
    public static final String MOD_ID = "momentums_perfect_pvp_mode";

    private static KeyMapping openMenuKey;
    private static MomentumConfig config;
    private static final SmartKeyEngine SMART_KEY_ENGINE = new SmartKeyEngine();

    @Override
    public void onInitializeClient() {
        config = MomentumConfig.load();
        MacroEngine.getInstance().registerTickHandler();

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "controls"));

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.momentums_perfect_pvp_mode.open_menu",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new MomentumSettingsScreen());
                }
            }
            SMART_KEY_ENGINE.tick(client, config.smartBindings);
            TrainingTools.tick(client);
        });
    }

    public static MomentumConfig getConfig() {
        return config;
    }

    /** Adds a chord unless it is invalid, a duplicate, or the list is full. */
    public static boolean addSmartBinding(SmartKeyBinding binding) {
        if (binding == null || config == null || config.smartBindings == null
                || !binding.isValid() || config.smartBindings.size() >= MomentumConfig.MAX_BINDINGS) {
            return false;
        }
        for (SmartKeyBinding existing : config.smartBindings) {
            if (existing != null && existing.sameChord(binding)) return false;
        }
        config.smartBindings.add(binding);
        config.save();
        return true;
    }

    public static void removeSmartBinding(int index) {
        if (index >= 0 && index < config.smartBindings.size()) {
            config.smartBindings.remove(index);
            config.save();
        }
    }

    public static boolean isSmartKeysEnabled() {
        return config.smartKeysEnabled;
    }

    public static void setSmartKeysEnabled(boolean enabled) {
        config.smartKeysEnabled = enabled;
        config.save();
    }

    public static boolean isTrainingToolsEnabled() {
        return config.trainingToolsEnabled;
    }

    public static void setTrainingToolsEnabled(boolean enabled) {
        config.trainingToolsEnabled = enabled;
        config.save();
    }

    public static int getDefaultStepTicks() {
        return config.defaultStepTicks;
    }

    public static void setDefaultStepTicks(int ticks) {
        config.defaultStepTicks = Math.max(0, Math.min(40, ticks));
        config.save();
    }

    public static int getTrainingRange() {
        return config.trainingRange;
    }

    public static void setTrainingRange(int range) {
        config.trainingRange = Math.max(1, Math.min(32, range));
        config.save();
    }
}
