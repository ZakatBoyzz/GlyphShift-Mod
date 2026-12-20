package com.wwoqkx.glyphshift.font;

import java.awt.Font;

/** A deterministic, platform-safe bitmap-font preset. No external font files are bundled. */
public record FontPreset(int id, String name, String family, int style,
                         float scaleX, float scaleY, float tracking, int size, Effect effect) {
    public enum Effect { NORMAL, PIXEL, OUTLINE, SHADOW, DOUBLE }

    private static final String[] NAMES = {
            "PIXEL HUD", "CS CLEAN", "MONO TECH", "BOLD PANEL", "COMPACT", "NEON GRID",
            "CLASSIC UI", "WIDE DISPLAY", "NARROW PRO", "SQUARE ONE", "ARCADE", "TERMINAL",
            "PRO HUD", "SOFT EDGE", "SHARP TYPE", "DENSE HUD", "SLIM LINE", "HEAVY MODE",
            "ITALIC PRO", "SERIF ELITE", "CYBER", "MINIMAL", "BLOCK TEXT", "SPEED",
            "FUTURE", "DIGITAL", "WAVE", "VECTOR", "MATRIX", "LEGACY",
            "STREET", "CLEAN CUT", "BOLD CORE", "MICRO", "WIDE CORE", "NOVA",
            "RANKED", "SPECTRUM", "PULSE", "STATIC", "HARDLINE", "LITE",
            "MONOLITH", "RAPID", "CAPSULE", "VORTEX", "ECHO", "ZERO",
            "OVERDRIVE", "NIGHT UI", "CHROME", "PIXEL PLUS", "CONSOLE", "PRIME",
            "HYPER", "VECTOR X", "DARKROOM", "AURORA", "OMEGA", "FINAL FORM"
    };

    private static final String[] FAMILIES = {
            Font.SANS_SERIF, Font.SERIF, Font.MONOSPACED
    };
    private static final float[] WIDTHS = {0.68f, 0.76f, 0.84f, 0.94f, 1.06f, 1.18f};
    private static final float[] HEIGHTS = {0.78f, 0.88f, 0.98f, 1.10f, 1.20f};
    private static final float[] TRACKING = {-0.045f, -0.015f, 0.025f, 0.075f};
    private static final int[] SIZES = {12, 13, 14, 15, 16};
    private static final Effect[] EFFECTS = {
            Effect.NORMAL, Effect.OUTLINE, Effect.SHADOW, Effect.PIXEL, Effect.DOUBLE
    };

    public static FontPreset of(int id) {
        if (id < 1 || id > 60) throw new IllegalArgumentException("Preset id must be from 1 to 60");
        if (id == 1) {
            return new FontPreset(1, NAMES[0], Font.MONOSPACED, Font.BOLD,
                    0.96f, 1.04f, 0.0f, 15, Effect.PIXEL);
        }
        int n = id - 1;
        int family = n % FAMILIES.length;
        int styleVariant = (n / 3) % 4;
        int style = switch (styleVariant) {
            case 1 -> Font.BOLD;
            case 2 -> Font.ITALIC;
            case 3 -> Font.BOLD | Font.ITALIC;
            default -> Font.PLAIN;
        };
        float width = WIDTHS[(n / 2) % WIDTHS.length];
        float height = HEIGHTS[(n / 4) % HEIGHTS.length];
        float tracking = TRACKING[(n / 7) % TRACKING.length];
        int size = SIZES[(n / 9) % SIZES.length];
        Effect effect = EFFECTS[(n / 11) % EFFECTS.length];
        return new FontPreset(id, NAMES[n], FAMILIES[family], style, width, height, tracking, size, effect);
    }

    public static String name(int id) {
        return id == 0 ? "VANILLA" : of(id).name();
    }
}
