package com.wwoqkx.glyphshift.gui;

import com.wwoqkx.glyphshift.GlyphShiftClient;
import com.wwoqkx.glyphshift.config.GlyphShiftConfig;
import com.wwoqkx.glyphshift.font.FontPackManager;
import com.wwoqkx.glyphshift.font.FontPreset;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.concurrent.CompletionException;

/** CS-style compact font control panel. */
public final class FontStudioScreen extends Screen {
    private static final int[] ACCENTS = {0xFF39B6FF, 0xFFFF4C74, 0xFFB56CFF};
    private static final int COLUMNS = 5;
    private static final int PER_PAGE = 30;
    private final Screen parent;
    private int activeTab = 0;
    private int page = 0;
    private String status = "READY";
    private boolean applying = false;

    public FontStudioScreen(Screen parent) {
        super(Text.literal("GlyphShift Font Studio"));
        this.parent = parent;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        Layout l = layout();

        // Outer frame and panels.
        context.fill(l.panelX, l.panelY, l.panelX + l.panelW, l.panelY + l.panelH, 0xF20B1019);
        context.fill(l.panelX, l.panelY, l.panelX + l.panelW, l.panelY + 3, 0xFF39B6FF);
        context.fill(l.panelX + 12, l.panelY + 12, l.panelX + 151, l.panelY + l.panelH - 12, 0xD9141C2A);
        context.fill(l.panelX + 160, l.panelY + 12, l.panelX + l.panelW - 12, l.panelY + l.panelH - 12, 0xA5101722);

        // Left brand column.
        draw(context, "GLYPHSHIFT", l.panelX + 23, l.panelY + 26, 0xFFFFFFFF, true);
        draw(context, "FONT CONTROL", l.panelX + 23, l.panelY + 42, 0xFF7D91A9, false);
        context.fill(l.panelX + 23, l.panelY + 63, l.panelX + 139, l.panelY + 64, 0xFF344459);
        draw(context, "LOCAL CLIENT", l.panelX + 23, l.panelY + 79, 0xFF7D91A9, false);
        draw(context, "60 PRESETS", l.panelX + 23, l.panelY + 95, 0xFFB9C8D8, false);
        draw(context, "3 FONT GROUPS", l.panelX + 23, l.panelY + 111, 0xFFB9C8D8, false);
        draw(context, "NO SERVER MOD", l.panelX + 23, l.panelY + 127, 0xFFB9C8D8, false);
        context.fill(l.panelX + 23, l.panelY + l.panelH - 67, l.panelX + 139, l.panelY + l.panelH - 66, 0xFF344459);
        draw(context, "KEYBIND", l.panelX + 23, l.panelY + l.panelH - 53, 0xFF7D91A9, false);
        draw(context, "EDIT IN CONTROLS", l.panelX + 23, l.panelY + l.panelH - 37, 0xFFB9C8D8, false);
        draw(context, "DEFAULT: RIGHT SHIFT", l.panelX + 23, l.panelY + l.panelH - 23, 0xFF718198, false);

        // Main heading.
        draw(context, "FONT LAB  /  RESOURCE PACK ENGINE", l.contentX, l.panelY + 21, 0xFFFFFFFF, true);
        draw(context, "Choose one of 60 matching styles for each character group", l.contentX, l.panelY + 38, 0xFF8799AF, false);
        int accent = ACCENTS[activeTab];

        // Tabs.
        String[] tabs = {"01  DIGITS", "02  РУССКИЙ", "03  ENGLISH"};
        for (int i = 0; i < tabs.length; i++) {
            int x = l.contentX + i * 126;
            boolean selected = activeTab == i;
            context.fill(x, l.panelY + 57, x + 118, l.panelY + 83,
                    selected ? 0xFF263B53 : 0xFF182332);
            if (selected) context.fill(x, l.panelY + 57, x + 118, l.panelY + 59, accent);
            drawCentered(context, tabs[i], x + 59, l.panelY + 66, selected ? 0xFFFFFFFF : 0xFF8998AA, selected);
        }

        // Current selection and vanilla shortcut.
        int current = GlyphShiftClient.CONFIG.get(activeTab);
        String selectedText = current == 0 ? "ACTIVE: VANILLA" : String.format("ACTIVE: #%02d  %s", current, FontPreset.name(current));
        draw(context, selectedText, l.vanillaX - 150, l.panelY + 65, 0xFFB7C7D8, true);
        drawButton(context, l.vanillaX, l.panelY + 57, 108, 26, "VANILLA", current == 0, 0xFF41C98A, mouseX, mouseY);

        // Preset cards.
        for (int slot = 0; slot < PER_PAGE; slot++) {
            int presetId = page * PER_PAGE + slot + 1;
            int col = slot % COLUMNS;
            int row = slot / COLUMNS;
            int x = l.gridX + col * (l.cardW + l.cardGap);
            int y = l.gridY + row * (l.cardH + l.cardGap);
            boolean selected = current == presetId;
            boolean hovered = inside(mouseX, mouseY, x, y, l.cardW, l.cardH);
            int border = selected ? accent : hovered ? 0xFF55728F : 0xFF2B3A4D;
            context.fill(x, y, x + l.cardW, y + l.cardH, selected ? 0xFF22364C : hovered ? 0xFF1C2A3A : 0xFF141E2B);
            context.fill(x, y, x + l.cardW, y + 1, border);
            context.fill(x, y + l.cardH - 1, x + l.cardW, y + l.cardH, border);
            context.fill(x, y, x + 1, y + l.cardH, border);
            context.fill(x + l.cardW - 1, y, x + l.cardW, y + l.cardH, border);

            String number = String.format("%02d", presetId);
            draw(context, number, x + 7, y + 7, selected ? 0xFFFFFFFF : accent, true);
            String name = FontPreset.name(presetId);
            String compact = name.length() > 11 ? name.substring(0, 11) : name;
            draw(context, compact, x + 28, y + 7, 0xFFE0E8F2, false);
            String sample = switch (activeTab) {
                case 0 -> "012345";
                case 1 -> "Аа Бб Ёё";
                default -> "Aa Bb Cc";
            };
            draw(context, sample, x + 7, y + 22, 0xFF91A5BA, false);
            int dotsX = x + l.cardW - 22;
            context.fill(dotsX - 3, y + 4, dotsX + 17, y + l.cardH - 4, 0xFF26364A);
            drawCentered(context, "...", dotsX + 7, y + 13, 0xFFB7C7D8, true);
        }

        // Page controls and footer.
        drawButton(context, l.prevX, l.pageY, 66, 24, "< BACK", page == 0, 0xFF64748B, mouseX, mouseY);
        drawCentered(context, "PAGE " + (page + 1) + " / 2    ·    " + (page * 30 + 1) + "–" + (page * 30 + 30), l.pageTextX, l.pageY + 8, 0xFF91A3B8, false);
        drawButton(context, l.nextX, l.pageY, 66, 24, "NEXT >", page == 1, 0xFF64748B, mouseX, mouseY);

        context.fill(l.contentX, l.footerY - 8, l.panelX + l.panelW - 22, l.footerY - 7, 0xFF2D3D50);
        draw(context, applying ? "RELOADING RESOURCE PACK..." : status, l.contentX, l.footerY + 4,
                applying ? 0xFFFFCB69 : 0xFF92A4B9, true);
        drawButton(context, l.resetX, l.footerY - 3, 118, 28, "ALL VANILLA", false, 0xFFDF667B, mouseX, mouseY);
        drawButton(context, l.closeX, l.footerY - 3, 84, 28, "CLOSE", false, 0xFF64748B, mouseX, mouseY);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != GLFW.GLFW_MOUSE_BUTTON_1) return super.mouseClicked(mouseX, mouseY, button);
        if (applying) return true; // Avoid overlapping resource reloads from rapid clicks.
        Layout l = layout();

        // Category tabs.
        for (int i = 0; i < 3; i++) {
            int x = l.contentX + i * 126;
            if (inside(mouseX, mouseY, x, l.panelY + 57, 118, 26)) {
                activeTab = i;
                page = 0;
                return true;
            }
        }

        // Vanilla for the current category.
        if (inside(mouseX, mouseY, l.vanillaX, l.panelY + 57, 108, 26)) {
            GlyphShiftClient.CONFIG.set(activeTab, 0);
            GlyphShiftClient.CONFIG.save();
            applyPack();
            return true;
        }

        // The 60 numbered style cards. Main area selects; the small ... area opens alphabet preview.
        for (int slot = 0; slot < PER_PAGE; slot++) {
            int presetId = page * PER_PAGE + slot + 1;
            int col = slot % COLUMNS;
            int row = slot / COLUMNS;
            int x = l.gridX + col * (l.cardW + l.cardGap);
            int y = l.gridY + row * (l.cardH + l.cardGap);
            if (!inside(mouseX, mouseY, x, y, l.cardW, l.cardH)) continue;
            GlyphShiftClient.CONFIG.set(activeTab, presetId);
            GlyphShiftClient.CONFIG.save();
            if (mouseX >= x + l.cardW - 27) {
                openAlphabetPreview(presetId);
            } else {
                applyPack();
            }
            return true;
        }

        if (inside(mouseX, mouseY, l.prevX, l.pageY, 66, 24) && page > 0) {
            page--;
            return true;
        }
        if (inside(mouseX, mouseY, l.nextX, l.pageY, 66, 24) && page < 1) {
            page++;
            return true;
        }
        if (inside(mouseX, mouseY, l.resetX, l.footerY - 3, 118, 28)) {
            GlyphShiftClient.CONFIG.reset();
            GlyphShiftClient.CONFIG.save();
            applyPack();
            return true;
        }
        if (inside(mouseX, mouseY, l.closeX, l.footerY - 3, 84, 28)) {
            returnToParent();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (verticalAmount < 0 && page == 0) page = 1;
        else if (verticalAmount > 0 && page == 1) page = 0;
        else return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        return true;
    }

    private void openAlphabetPreview(int presetId) {
        MinecraftClient client = MinecraftClient.getInstance();
        client.setScreen(new AlphabetPreviewScreen(this, activeTab, presetId));
        applyPack();
    }

    private void applyPack() {
        applying = true;
        status = "APPLYING...";
        FontPackManager.apply(MinecraftClient.getInstance(), GlyphShiftClient.CONFIG)
                .whenComplete((unused, throwable) -> MinecraftClient.getInstance().execute(() -> {
                    applying = false;
                    if (throwable == null) {
                        status = "RESOURCE PACK APPLIED";
                    } else {
                        Throwable cause = throwable instanceof CompletionException && throwable.getCause() != null
                                ? throwable.getCause() : throwable;
                        status = "ERROR — CHECK LOG";
                        GlyphShiftClient.LOGGER.error("GlyphShift reload failed", cause);
                    }
                }));
    }

    private void returnToParent() {
        MinecraftClient.getInstance().setScreen(parent);
    }

    private Layout layout() {
        int panelW = Math.min(900, Math.max(520, width - 24));
        int panelH = Math.min(458, Math.max(390, height - 24));
        int panelX = (width - panelW) / 2;
        int panelY = (height - panelH) / 2;
        int contentX = panelX + 178;
        int gridX = contentX + 3;
        int right = panelX + panelW - 24;
        int gap = 7;
        int cardW = Math.max(72, (right - gridX - gap * (COLUMNS - 1)) / COLUMNS);
        int gridY = panelY + 109;
        int cardH = 36;
        int gridBottom = gridY + 6 * cardH + 5 * gap;
        int pageY = gridBottom + 8;
        int footerY = panelY + panelH - 38;
        return new Layout(panelX, panelY, panelW, panelH, contentX, gridX, gridY,
                right, gap, cardW, cardH, pageY, (gridX + right) / 2,
                gridX, right - 66, right - 108,
                footerY, panelX + panelW - 236, panelX + panelW - 108);
    }

    private void draw(DrawContext context, String value, int x, int y, int color, boolean shadow) {
        context.drawText(textRenderer, Text.literal(value), x, y, color, shadow);
    }

    private void drawCentered(DrawContext context, String value, int centerX, int y, int color, boolean shadow) {
        context.drawText(textRenderer, Text.literal(value), centerX - textRenderer.getWidth(value) / 2, y, color, shadow);
    }

    private void drawButton(DrawContext context, int x, int y, int w, int h, String label,
                            boolean active, int accent, int mouseX, int mouseY) {
        boolean hover = inside(mouseX, mouseY, x, y, w, h);
        int fill = active ? 0xFF263A4E : hover ? 0xFF263449 : 0xFF182332;
        context.fill(x, y, x + w, y + h, fill);
        context.fill(x, y, x + w, y + 1, active ? accent : 0xFF34465A);
        drawCentered(context, label, x + w / 2, y + (h - 8) / 2, active ? 0xFFFFFFFF : 0xFFB7C5D4, active || hover);
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void close() {
        returnToParent();
    }

    private record Layout(int panelX, int panelY, int panelW, int panelH,
                          int contentX, int gridX, int gridY, int gridRight, int cardGap,
                          int cardW, int cardH, int pageY, int pageTextX,
                          int prevX, int nextX, int vanillaX, int footerY,
                          int resetX, int closeX) {}
}
