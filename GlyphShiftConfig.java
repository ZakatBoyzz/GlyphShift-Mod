package com.wwoqkx.glyphshift.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.wwoqkx.glyphshift.GlyphShiftClient;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.StandardCopyOption;

/** Persistent independent selections for the three character groups. 0 means vanilla. */
public final class GlyphShiftConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public int digits = 0;
    public int russian = 0;
    public int english = 0;

    public int get(int tab) {
        return switch (tab) {
            case 0 -> digits;
            case 1 -> russian;
            case 2 -> english;
            default -> 0;
        };
    }

    public void set(int tab, int value) {
        int safe = Math.max(0, Math.min(60, value));
        switch (tab) {
            case 0 -> digits = safe;
            case 1 -> russian = safe;
            case 2 -> english = safe;
            default -> throw new IllegalArgumentException("Unknown font tab: " + tab);
        }
    }

    public void reset() {
        digits = 0;
        russian = 0;
        english = 0;
    }

    public static GlyphShiftConfig load() {
        Path file = configPath();
        if (!Files.isRegularFile(file)) return new GlyphShiftConfig();
        try {
            GlyphShiftConfig loaded = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), GlyphShiftConfig.class);
            if (loaded == null) return new GlyphShiftConfig();
            loaded.digits = clamp(loaded.digits);
            loaded.russian = clamp(loaded.russian);
            loaded.english = clamp(loaded.english);
            return loaded;
        } catch (Exception exception) {
            GlyphShiftClient.LOGGER.warn("Could not read GlyphShift config; using defaults", exception);
            return new GlyphShiftConfig();
        }
    }

    public void save() {
        Path file = configPath();
        try {
            Files.createDirectories(file.getParent());
            Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
            Files.writeString(temporary, GSON.toJson(this), StandardCharsets.UTF_8);
            try {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            GlyphShiftClient.LOGGER.error("Could not save GlyphShift config", exception);
        }
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(60, value));
    }

    private static Path configPath() {
        return net.minecraft.client.MinecraftClient.getInstance().runDirectory.toPath()
                .resolve("config").resolve("glyphshift.json");
    }
}
