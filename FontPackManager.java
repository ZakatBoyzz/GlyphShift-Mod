package com.wwoqkx.glyphshift.font;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.GsonBuilder;
import com.wwoqkx.glyphshift.GlyphShiftClient;
import com.wwoqkx.glyphshift.config.GlyphShiftConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.ResourcePackManager;
import net.minecraft.text.Text;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/** Writes a tiny generated resource pack and asks vanilla to reload resources. */
public final class FontPackManager {
    public static final String PACK_FOLDER = "GlyphShift_Active";
    public static final String PACK_ID = "file/" + PACK_FOLDER;
    private static final int PACK_FORMAT = 46; // Minecraft Java 1.21.4

    private FontPackManager() {}

    public static CompletableFuture<Void> apply(MinecraftClient client, GlyphShiftConfig config) {
        try {
            writePack(client.runDirectory.toPath(), config);
            ResourcePackManager manager = client.getResourcePackManager();
            manager.scanPacks();
            if (manager.getProfile(PACK_ID) == null) {
                throw new IOException("Minecraft did not discover the generated resource pack: " + PACK_ID);
            }

            List<String> enabled = new ArrayList<>();
            enabled.add(PACK_ID); // keep GlyphShift above other packs so its selected glyphs win
            for (String id : manager.getEnabledIds()) {
                if (!PACK_ID.equals(id)) enabled.add(id);
            }
            manager.setEnabledProfiles(enabled);
            return client.reloadResources();
        } catch (Exception exception) {
            GlyphShiftClient.LOGGER.error("Could not apply GlyphShift font pack", exception);
            if (client.player != null) {
                client.player.sendMessage(Text.literal("§cGlyphShift: не удалось применить шрифт: " + safeMessage(exception)), false);
            }
            return CompletableFuture.failedFuture(exception);
        }
    }

    public static void writePack(Path runDirectory, GlyphShiftConfig config) throws IOException {
        Path root = runDirectory.resolve("resourcepacks").resolve(PACK_FOLDER);
        Path fontJson = root.resolve("assets").resolve("minecraft").resolve("font").resolve("default.json");
        Path textureRoot = root.resolve("assets").resolve("glyphshift").resolve("textures").resolve("font");
        Files.createDirectories(fontJson.getParent());
        Files.createDirectories(textureRoot);

        JsonObject metadata = new JsonObject();
        JsonObject pack = new JsonObject();
        pack.addProperty("pack_format", PACK_FORMAT);
        pack.addProperty("description", "GlyphShift — generated font settings");
        metadata.add("pack", pack);
        Files.writeString(root.resolve("pack.mcmeta"), new GsonBuilder().setPrettyPrinting().create().toJson(metadata), StandardCharsets.UTF_8);

        JsonArray providers = new JsonArray();
        addProvider(providers, textureRoot, "digits", config.digits, FontAtlasGenerator.DIGITS);
        addProvider(providers, textureRoot, "cyrillic", config.russian, FontAtlasGenerator.CYRILLIC);
        addProvider(providers, textureRoot, "latin", config.english, FontAtlasGenerator.LATIN);

        // Preserve vanilla spacing, Mojangles, and Unicode fallback for every character we do not replace.
        providers.add(reference("minecraft:include/space"));
        JsonObject vanilla = reference("minecraft:include/default");
        JsonObject filter = new JsonObject();
        filter.addProperty("uniform", false);
        vanilla.add("filter", filter);
        providers.add(vanilla);
        providers.add(reference("minecraft:include/unifont"));

        JsonObject defaultFont = new JsonObject();
        defaultFont.add("providers", providers);
        Files.writeString(fontJson, new GsonBuilder().setPrettyPrinting().create().toJson(defaultFont), StandardCharsets.UTF_8);
    }

    private static void addProvider(JsonArray providers, Path textureRoot, String category, int presetId,
                                    String chars) throws IOException {
        if (presetId == 0) return; // Vanilla for this character group.
        Path png = textureRoot.resolve(category + ".png");
        FontAtlasGenerator.writeAtlas(png, presetId, chars);

        JsonObject provider = new JsonObject();
        provider.addProperty("type", "bitmap");
        provider.addProperty("file", "glyphshift:font/" + category + ".png");
        provider.addProperty("height", 12);
        provider.addProperty("ascent", 10);
        JsonArray rows = new JsonArray();
        for (String row : FontAtlasGenerator.charRows(chars)) rows.add(row);
        provider.add("chars", rows);
        providers.add(provider);
    }

    private static JsonObject reference(String id) {
        JsonObject reference = new JsonObject();
        reference.addProperty("type", "reference");
        reference.addProperty("id", id);
        return reference;
    }

    private static String safeMessage(Exception exception) {
        String message = exception.getMessage();
        return message == null || message.isBlank() ? exception.getClass().getSimpleName() : message;
    }
}
