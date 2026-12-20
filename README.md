# GlyphShift — Minecraft 1.21.4 (Fabric)

Client-side font control panel with three independent character groups: digits/symbols, Cyrillic, and Latin. Each group has the same numbered set of 60 style presets. Preset 1 is a bold pixel-HUD look inspired by the supplied scoreboard reference.

## Features

- Open the CS-style panel with **Right Shift** by default.
- Change the key in **Options → Controls → Key Binds → GlyphShift**.
- Three independently saved tabs: **Digits**, **Русский**, **English**.
- 60 aligned presets in every tab, arranged over two pages.
- Click a style card to save it and reload resources using Minecraft's built-in reload overlay.
- Click **...** on a card to open an alphabet/symbol preview for that style.
- **VANILLA** resets the active character group; **ALL VANILLA** resets all groups.
- A generated resource pack is written to `.minecraft/resourcepacks/GlyphShift_Active` and settings to `.minecraft/config/glyphshift.json`.
- Saved non-vanilla selections are restored automatically on the next client start.
- No TTF/OTF files are bundled. Bitmap atlases are created locally using Java logical fonts.

## Build

Requirements: Java 21. From this folder run one of these commands:

Windows:

```bat
gradlew.bat --no-daemon clean build
```

Linux/macOS:

```bash
./gradlew --no-daemon clean build
```

On the first run, the included bootstrap script downloads Gradle 8.12.1 if it is not installed locally. Gradle also needs network access to download Fabric/Minecraft dependencies. The built mod jar will be in `build/libs/`. This source archive does not include a prebuilt jar; build it with the command above.

## Install

1. Install Fabric Loader for Minecraft 1.21.4.
2. Put the built `GlyphShift-1.21.4-1.0.0.jar` into `.minecraft/mods/` together with Fabric API for 1.21.4.
3. Start Minecraft and press Right Shift.
4. Change the opening key through the normal Controls settings if needed.

The mod is client-side; it does not need to be installed on a server.

## Notes

The resource reload is a normal Minecraft asset reload, not a full application restart. The game stays open and the current world is not intentionally disconnected. Presets are rendered locally through Java's logical font families, so their exact appearance can vary slightly between operating systems. If a Java runtime lacks the desktop/AWT module, bitmap generation may fail and the mod will log a readable error.
