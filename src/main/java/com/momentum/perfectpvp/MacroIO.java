package com.momentum.perfectpvp;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/** Macro import/export through plain JSON files in the config folder. */
public final class MacroIO {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private MacroIO() {}

    private static Path dir() {
        return FabricLoader.getInstance().getConfigDir().resolve("momentums_perfect_pvp_mode_macros");
    }

    public static String folderName() {
        return "config/momentums_perfect_pvp_mode_macros";
    }

    /** Writes the macro as one JSON file. Returns the file name, or null on failure. */
    public static String export(MacroPreset macro) {
        if (macro == null) return null;
        String fileName = macro.name.replaceAll("[^A-Za-z0-9_-]", "_");
        if (fileName.isBlank()) fileName = "makro";
        fileName = fileName + ".json";
        try {
            Files.createDirectories(dir());
            Files.writeString(dir().resolve(fileName), GSON.toJson(macro), StandardCharsets.UTF_8);
            return fileName;
        } catch (IOException exception) {
            System.err.println("[Momentum] Makro disa aktarilamadi: " + exception.getMessage());
            return null;
        }
    }

    /** Imports every *.json macro in the folder whose name is not already present. */
    public static int importAll(MomentumConfig config) {
        Path directory = dir();
        try {
            if (!Files.isDirectory(directory)) {
                Files.createDirectories(directory);
                return 0;
            }
        } catch (IOException exception) {
            return 0;
        }
        int imported = 0;
        List<Path> files;
        try (Stream<Path> stream = Files.list(directory)) {
            files = stream.filter(path -> path.toString().endsWith(".json")).sorted().toList();
        } catch (IOException exception) {
            return 0;
        }
        for (Path file : files) {
            if (config.macros.size() >= MomentumConfig.MAX_MACROS) break;
            try {
                MacroPreset preset = GSON.fromJson(
                        Files.readString(file, StandardCharsets.UTF_8), MacroPreset.class);
                if (preset == null || preset.steps == null || preset.name == null) continue;
                if (nameExists(config, preset.name)) continue;
                config.macros.add(preset);
                imported++;
            } catch (Exception exception) {
                System.err.println("[Momentum] Makro dosyasi okunamadi: " + file.getFileName());
            }
        }
        config.save();
        return imported;
    }

    public static boolean nameExists(MomentumConfig config, String name) {
        for (MacroPreset macro : config.macros) {
            if (macro.name != null && macro.name.equalsIgnoreCase(name)) return true;
        }
        return false;
    }

    public static String uniqueName(MomentumConfig config, String base) {
        String candidate = base;
        int suffix = 2;
        while (nameExists(config, candidate)) candidate = base + " " + suffix++;
        return candidate;
    }
}
