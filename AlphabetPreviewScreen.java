package com.wwoqkx.glyphshift.gui;

import com.wwoqkx.glyphshift.font.FontPreset;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Alphabet sheet shown from the small ... control on a preset card. */
public final class AlphabetPreviewScreen extends Screen {
    private final Screen parent;
    private final int category;
    private final int presetId;

    public AlphabetPreviewScreen(Screen parent, int category, int presetId) {
        super(Text.literal("GlyphShift alphabet preview"));
        this.parent = parent;
        this.category = category;
        this.presetId = presetId;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int w = Math.min(680, width - 32);
        int h = Math.min(310, height - 32);
        int x = (width - w) / 2;
        int y = (height - h) / 2;
        int accent = category == 0 ? 0xFF39B6FF : category == 1 ? 0xFFFF4C74 : 0xFFB56CFF;

        context.fill(x, y, x + w, y + h, 0xF20B111B);
        context.fill(x, y, x + w, y + 3, accent);
        context.fill(x + 15, y + 44, x + w - 15, y + h - 50, 0xFF121D2A);

        String categoryName = switch (category) {
            case 0 -> "DIGITS & SYMBOLS";
            case 1 -> "РУССКИЙ АЛФАВИТ";
            default -> "ENGLISH ALPHABET";
        };
        draw(context, "GLYPH SHEET  /  " + categoryName, x + 20, y + 18, 0xFFFFFFFF, true);
        draw(context, String.format("PRESET #%02d  ·  %s", presetId, FontPreset.name(presetId)), x + 20, y + 32, 0xFF94A7BD, false);

        String[] lines = switch (category) {
            case 0 -> new String[]{
                    "0123456789",
                    ". , : ; ! ? + - / % ( ) [ ] #",
                    "777 630 003   120 FPS   1.21.4"
            };
            case 1 -> new String[]{
                    "АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯ",
                    "абвгдеёжзийклмнопрстуфхцчшщъыьэюя",
                    "Защита  Игрок  Монеты  Статистика"
            };
            default -> new String[]{
                    "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
                    "abcdefghijklmnopqrstuvwxyz",
                    "Protected  Player  Coins  Statistics"
            };
        };

        int startY = y + 89;
        for (int i = 0; i < lines.length; i++) {
            int color = i == 2 ? 0xFFB8C7D8 : 0xFFFFFFFF;
            String line = lines[i];
            int maxWidth = w - 42;
            while (textRenderer.getWidth(line) > maxWidth && line.length() > 5) {
                line = line.substring(0, line.length() - 1);
            }
            int drawX = x + (w - textRenderer.getWidth(line)) / 2;
            context.drawText(textRenderer, Text.literal(line), drawX, startY + i * 39, color, true);
        }

        String sample = category == 0 ? "PREVIEW: 0123456789" : category == 1 ? "ПРИМЕР: Ёжик съел 123" : "SAMPLE: Quick Brown Fox 123";
        context.drawText(textRenderer, Text.literal(sample), x + 22, y + h - 35, accent, true);
        drawButton(context, x + w - 112, y + h - 43, 90, 26, "BACK", mouseX, mouseY);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_1) {
            int w = Math.min(680, width - 32);
            int h = Math.min(310, height - 32);
            int x = (width - w) / 2;
            int y = (height - h) / 2;
            if (mouseX >= x + w - 112 && mouseX < x + w - 22
                    && mouseY >= y + h - 43 && mouseY < y + h - 17) {
                MinecraftClient.getInstance().setScreen(parent);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void close() {
        MinecraftClient.getInstance().setScreen(parent);
    }

    private void draw(DrawContext context, String value, int x, int y, int color, boolean shadow) {
        context.drawText(textRenderer, Text.literal(value), x, y, color, shadow);
    }

    private void drawButton(DrawContext context, int x, int y, int w, int h, String label, int mouseX, int mouseY) {
        boolean hovered = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
        context.fill(x, y, x + w, y + h, hovered ? 0xFF263A4E : 0xFF182332);
        context.fill(x, y, x + w, y + 1, 0xFF34465A);
        int tx = x + (w - textRenderer.getWidth(label)) / 2;
        context.drawText(textRenderer, Text.literal(label), tx, y + 9, 0xFFB7C5D4, hovered);
    }
}
