package com.wwoqkx.glyphshift.font;

import javax.imageio.ImageIO;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.awt.font.TextAttribute;

/** Builds small transparent bitmap atlases at runtime using Java logical fonts. */
public final class FontAtlasGenerator {
    public static final int CELL = 16;
    public static final int COLUMNS = 16;

    public static final String DIGITS = "0123456789.,:;!?+-/%()[]#";
    public static final String LATIN = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    public static final String CYRILLIC = "АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯабвгдеёжзийклмнопрстуфхцчшщъыьэюя";

    private FontAtlasGenerator() {}

    public static BufferedImage renderAtlas(int presetId, String chars) {
        if (presetId < 1 || presetId > 60) throw new IllegalArgumentException("Invalid preset id");
        int rows = Math.max(1, (chars.length() + COLUMNS - 1) / COLUMNS);
        BufferedImage image = new BufferedImage(COLUMNS * CELL, rows * CELL, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setComposite(AlphaComposite.Clear);
            g.fillRect(0, 0, image.getWidth(), image.getHeight());
            g.setComposite(AlphaComposite.SrcOver);

            FontPreset preset = FontPreset.of(presetId);
            Font base = new Font(preset.family(), preset.style(), preset.size());
            Map<TextAttribute, ?> attrs = base.getAttributes();
            java.util.HashMap<TextAttribute, Object> changed = new java.util.HashMap<>();
            attrs.forEach(changed::put);
            changed.put(TextAttribute.TRACKING, preset.tracking());
            Font font = base.deriveFont(changed).deriveFont(
                    AffineTransform.getScaleInstance(preset.scaleX(), preset.scaleY()));
            g.setFont(font);
            g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_OFF);
            if (preset.effect() == FontPreset.Effect.PIXEL) {
                g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            } else {
                g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            }

            FontMetrics metrics = g.getFontMetrics(font);
            FontRenderContext frc = g.getFontRenderContext();
            for (int i = 0; i < chars.length(); i++) {
                char value = chars.charAt(i);
                int cellX = (i % COLUMNS) * CELL;
                int cellY = (i / COLUMNS) * CELL;
                String glyphText = String.valueOf(value);
                GlyphVector vector = font.createGlyphVector(frc, glyphText);
                int advance = Math.max(1, metrics.stringWidth(glyphText));
                int x = cellX + Math.max(0, (CELL - Math.min(CELL, advance)) / 2);
                int baseline = cellY + (CELL - metrics.getHeight()) / 2 + metrics.getAscent();
                Shape outline = vector.getOutline(x, baseline);
                // Keep wide or tall glyphs inside their own bitmap cell; otherwise adjacent
                // characters could bleed into one another in Minecraft's bitmap provider.
                Graphics2D cellGraphics = (Graphics2D) g.create();
                try {
                    cellGraphics.clipRect(cellX, cellY, CELL, CELL);
                    drawGlyph(cellGraphics, outline, glyphText, x, baseline, preset.effect());
                } finally {
                    cellGraphics.dispose();
                }
            }
        } finally {
            g.dispose();
        }
        return image;
    }

    private static void drawGlyph(Graphics2D g, Shape outline, String text, int x, int baseline,
                                  FontPreset.Effect effect) {
        switch (effect) {
            case PIXEL -> {
                g.setColor(Color.WHITE);
                g.setStroke(new BasicStroke(1.05f, BasicStroke.CAP_SQUARE, BasicStroke.JOIN_MITER));
                g.draw(outline);
                g.fill(outline);
            }
            case OUTLINE -> {
                g.setColor(Color.WHITE);
                g.setStroke(new BasicStroke(1.35f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(outline);
                g.fill(outline);
            }
            case SHADOW -> {
                g.setColor(new Color(255, 255, 255, 120));
                g.drawString(text, x + 1, baseline + 1);
                g.setColor(Color.WHITE);
                g.drawString(text, x, baseline);
            }
            case DOUBLE -> {
                g.setColor(new Color(255, 255, 255, 150));
                g.drawString(text, x + 1, baseline);
                g.setColor(Color.WHITE);
                g.drawString(text, x, baseline);
            }
            default -> {
                g.setColor(Color.WHITE);
                g.fill(outline);
            }
        }
    }

    public static void writeAtlas(Path target, int presetId, String chars) throws IOException {
        Files.createDirectories(target.getParent());
        BufferedImage image = renderAtlas(presetId, chars);
        if (!ImageIO.write(image, "png", target.toFile())) {
            throw new IOException("PNG writer is not available");
        }
    }

    public static List<String> charRows(String chars) {
        List<String> rows = new ArrayList<>();
        for (int start = 0; start < chars.length(); start += COLUMNS) {
            String row = chars.substring(start, Math.min(chars.length(), start + COLUMNS));
            if (row.length() < COLUMNS) row += "\u0000".repeat(COLUMNS - row.length());
            rows.add(row);
        }
        return rows;
    }
}
