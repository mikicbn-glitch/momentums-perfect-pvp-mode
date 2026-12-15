package com.momentum.perfectpvp;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Persistent client configuration. Unknown/missing values fall back to safe defaults. */
public final class MomentumConfig {
    public static final int MAX_BINDINGS = 64;
    public static final int MAX_MACROS = 16;
    public static final int MAX_STEPS = 128;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir()
            .resolve("momentums_perfect_pvp_mode.json");

    public boolean smartKeysEnabled = true;
    public boolean trainingToolsEnabled = true;
    public int defaultStepTicks = 2;
    public int trainingRange = 6;
    /** Shows CPS / hit accuracy / distance on the action bar while training tools are enabled. */
    public boolean trainingHud = false;
    /** Index into TrainingTools.SCENARIOS. */
    public int scenario = 0;
    /** 0 = mannequin, 1 = armor stand. */
    public int dummyType = 0;
    public int dummyDistance = 3;
    public boolean dummyInvulnerable = false;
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
            loaded.sanitize();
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
        sanitize();
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(this), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            System.err.println("[Momentum] Config kaydedilemedi: " + exception.getMessage());
        }
    }

    public void resetKeys() {
        smartBindings = new ArrayList<>();
        save();
    }

    public void resetMacros() {
        macros = new ArrayList<>();
        save();
    }

    public void resetAll() {
        smartKeysEnabled = true;
        trainingToolsEnabled = true;
        defaultStepTicks = 2;
        trainingRange = 6;
        trainingHud = false;
        scenario = 0;
        dummyType = 0;
        dummyDistance = 3;
        dummyInvulnerable = false;
        smartBindings = new ArrayList<>();
        macros = new ArrayList<>();
        save();
    }

    public void sanitize() {
        defaultStepTicks = Math.max(0, Math.min(40, defaultStepTicks));
        trainingRange = Math.max(1, Math.min(32, trainingRange));
        scenario = Math.max(0, Math.min(TrainingTools.SCENARIOS.length - 1, scenario));
        dummyType = Math.max(0, Math.min(1, dummyType));
        dummyDistance = Math.max(1, Math.min(8, dummyDistance));

        if (smartBindings == null) smartBindings = new ArrayList<>();
        smartBindings.removeIf(binding -> binding == null);
        for (SmartKeyBinding binding : smartBindings) {
            if (binding.action == null) binding.action = SmartKeyBinding.Action.SELECT_HOTBAR_SLOT;
            // GLFW_KEY_UNKNOWN (-1) means "no keyboard key"; other out-of-range values are invalid.
            if (binding.keyCode < 32 || binding.keyCode > 348) binding.keyCode = -1;
            binding.modifiers &= 0x0F;
            if (binding.mouseButton < -1 || binding.mouseButton > 7) binding.mouseButton = -1;
            binding.hotbarSlot = Math.max(0, Math.min(8, binding.hotbarSlot));
            if (binding.name == null || binding.name.isBlank()) binding.name = "Kombinasyon";
            if (binding.macroName == null) binding.macroName = "";
        }
        smartBindings.removeIf(binding -> !binding.isValid());
        if (smartBindings.size() > MAX_BINDINGS) {
            smartBindings = new ArrayList<>(smartBindings.subList(0, MAX_BINDINGS));
        }

        if (macros == null) macros = new ArrayList<>();
        macros.removeIf(macro -> macro == null);
        if (macros.size() > MAX_MACROS) macros = new ArrayList<>(macros.subList(0, MAX_MACROS));
        Set<String> seen = new HashSet<>();
        for (MacroPreset macro : macros) {
            if (macro.name == null || macro.name.isBlank()) macro.name = "Makro";
            macro.name = macro.name.trim();
            if (macro.name.length() > 24) macro.name = macro.name.substring(0, 24);
            String base = macro.name;
            int suffix = 2;
            while (!seen.add(macro.name.toLowerCase(Locale.ROOT))) {
                macro.name = base + " (" + suffix++ + ")";
            }
            if (macro.steps == null) macro.steps = new ArrayList<>();
            if (macro.steps.size() > MAX_STEPS) {
                macro.steps = new ArrayList<>(macro.steps.subList(0, MAX_STEPS));
            }
            macro.steps.removeIf(step -> step == null);
            for (MacroStep step : macro.steps) {
                if (step.action == null) step.action = MacroStep.Action.WAIT;
                step.delayTicks = Math.max(0, Math.min(1200, step.delayTicks));
                step.hotbarSlot = Math.max(0, Math.min(8, step.hotbarSlot));
                if (step.requireItem == null) step.requireItem = "";
            }
        }
    }
}
