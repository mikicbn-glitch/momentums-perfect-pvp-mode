package com.momentum.perfectpvp;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Persistent client configuration. Unknown/missing values fall back to safe defaults. */
public final class MomentumConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir()
            .resolve("momentums_perfect_pvp_mode.json");

    public boolean smartKeysEnabled = true;
    public boolean trainingToolsEnabled = true;
    public int defaultStepTicks = 2;
    public int trainingRange = 6;
    public List<SmartKeyBinding> smartBindings = new ArrayList<>();
    public List<MacroPreset> macros = new ArrayList<>();

    private MomentumConfig() {}

    public static MomentumConfig load() {
        if (!Files.isRegularFile(FILE)) {
            MomentumConfig config = new MomentumConfig();
            config.save();
            return config;
        }
        try {
            MomentumConfig loaded = GSON.fromJson(
                    Files.readString(FILE, StandardCharsets.UTF_8), MomentumConfig.class);
            if (loaded == null) loaded = new MomentumConfig();
            loaded.clamp();
            return loaded;
        } catch (Exception exception) {
            System.err.println("[Momentum] Config okunamadi; varsayilan ayarlar kullaniliyor: "
                    + exception.getMessage());
            MomentumConfig fallback = new MomentumConfig();
            fallback.save();
            return fallback;
        }
    }

    public void save() {
        clamp();
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(this), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            System.err.println("[Momentum] Config kaydedilemedi: " + exception.getMessage());
        }
    }

    private void clamp() {
        defaultStepTicks = Math.max(0, Math.min(40, defaultStepTicks));
        trainingRange = Math.max(1, Math.min(32, trainingRange));
        if (smartBindings == null) smartBindings = new ArrayList<>();
        if (smartBindings.size() > 64) smartBindings = new ArrayList<>(smartBindings.subList(0, 64));
        smartBindings.removeIf(binding -> binding == null);
        if (macros == null) macros = new ArrayList<>();
        if (macros.size() > 16) macros = new ArrayList<>(macros.subList(0, 16));
        macros.removeIf(macro -> macro == null);
        for (MacroPreset macro : macros) {
            if (macro.name == null || macro.name.isBlank()) macro.name = "Yeni makro";
            if (macro.steps == null) macro.steps = new ArrayList<>();
            if (macro.steps.size() > 128) macro.steps = new ArrayList<>(macro.steps.subList(0, 128));
            macro.steps.removeIf(step -> step == null);
            for (MacroStep step : macro.steps) {
                if (step.action == null) step.action = MacroStep.Action.WAIT;
                step.delayTicks = Math.max(0, Math.min(1200, step.delayTicks));
                step.hotbarSlot = Math.max(0, Math.min(8, step.hotbarSlot));
            }
        }
        for (SmartKeyBinding binding : smartBindings) {
            if (binding.action == null) binding.action = SmartKeyBinding.Action.SELECT_HOTBAR_SLOT;
            // GLFW_KEY_UNKNOWN (-1) and values outside the keyboard range are not valid bindings.
            if (binding.keyCode < 32 || binding.keyCode > 348) binding.keyCode = 75;
            binding.modifiers &= 0x0F;
            if (binding.mouseButton < -1 || binding.mouseButton > 7) binding.mouseButton = -1;
            binding.hotbarSlot = Math.max(0, Math.min(8, binding.hotbarSlot));
            if (binding.name == null || binding.name.isBlank()) binding.name = "Yeni kombinasyon";
        }
    }
}
