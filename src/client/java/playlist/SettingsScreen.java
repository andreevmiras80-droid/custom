package playlist;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class SettingsScreen extends Screen {

    private final Screen parent;

    // ── Цвета ─────────────────────────────────────────────────────────────────
    private static final int COL_BG          = 0xFF1A1410;
    private static final int COL_HEADER_BG   = 0xFF231A0A;
    private static final int COL_BORDER      = 0xFF3A2A10;
    private static final int COL_GOLD        = 0xFFFFD700;
    private static final int COL_GOLD_DIM    = 0xFFA07830;
    private static final int COL_TEXT        = 0xFFCCCCCC;
    private static final int COL_TEXT_DIM    = 0xFF888888;
    private static final int COL_ROW_BG      = 0xFF221808;
    private static final int COL_SLIDER_TRK  = 0xFF2A1F08;
    private static final int COL_SLIDER_FILL = 0xFFFFD700;
    private static final int COL_BTN_BG      = 0xFF2A1F08;
    private static final int COL_BTN_BRD     = 0xFF4A3510;
    private static final int COL_BTN_HOVER   = 0xFF3A2A10;
    private static final int COL_ON          = 0xFF44CC44;
    private static final int COL_OFF         = 0xFFCC4444;

    // ── Размеры ───────────────────────────────────────────────────────────────
    private static final int HEADER_H = 28;
    private static final int ROW_H    = 36;
    private static final int ROW_GAP  = 4;
    private static final int COL_GAP  = 8;
    private static final int PAD_X    = 12;
    private static final int BOTTOM_H = 44;

    private int winX, winY, winW, winH, colW;

    public SettingsScreen(Screen parent) {
        super(Component.literal("Настройки плейлиста"));
        this.parent = parent;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // CustomSlider
    // ══════════════════════════════════════════════════════════════════════════
    private static class CustomSlider extends AbstractWidget {

        interface OnChange { void apply(double value); }

        private double value;
        private boolean dragging = false;
        private final String labelPrefix;
        private final OnChange onChange;
        private final java.util.function.Function<Double, String> formatter;

        CustomSlider(int x, int y, int w, int h, String labelPrefix, double init,
                     java.util.function.Function<Double, String> formatter, OnChange onChange) {
            super(x, y, w, h, Component.literal(labelPrefix));
            this.labelPrefix = labelPrefix;
            this.value       = init;
            this.formatter   = formatter;
            this.onChange    = onChange;
        }

        @Override
        public void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            g.fill(x, y, x + w, y + h, COL_ROW_BG);
            drawBorder(g, x, y, x + w, y + h, COL_BORDER);

            g.drawString(Minecraft.getInstance().font, Component.literal(labelPrefix),
                    x + 8, y + 7, isHovered() ? COL_GOLD : COL_TEXT, false);

            String val = formatter.apply(value);
            int vw = Minecraft.getInstance().font.width(val);
            g.drawString(Minecraft.getInstance().font, Component.literal(val),
                    x + w - vw - 8, y + 7, COL_GOLD, false);

            int trY = y + h - 10;
            int trX1 = x + 8, trX2 = x + w - 8;
            int trW  = trX2 - trX1;
            g.fill(trX1, trY, trX2, trY + 4, COL_SLIDER_TRK);
            g.fill(trX1, trY, trX1 + (int)(trW * value), trY + 4, COL_SLIDER_FILL);
            int tx = trX1 + (int)(trW * value) - 3;
            g.fill(tx, trY - 2, tx + 6, trY + 6, COL_SLIDER_FILL);
        }

        @Override
        public boolean mouseClicked(double mx, double my, int btn) {
            if (isMouseOver(mx, my)) { dragging = true; updateValue(mx); return true; }
            return false;
        }

        @Override
        public boolean mouseDragged(double mx, double my, int btn, double dx, double dy) {
            if (dragging) { updateValue(mx); return true; }
            return false;
        }

        @Override
        public boolean mouseReleased(double mx, double my, int btn) {
            dragging = false; return super.mouseReleased(mx, my, btn);
        }

        private void updateValue(double mx) {
            int trX1 = getX() + 8, trX2 = getX() + getWidth() - 8;
            value = Math.max(0.0, Math.min(1.0, (mx - trX1) / (trX2 - trX1)));
            onChange.apply(value);
        }

        @Override public void onClick(double mx, double my) {}
        @Override protected void updateWidgetNarration(NarrationElementOutput o) { defaultButtonNarrationText(o); }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // ToggleButton
    // ══════════════════════════════════════════════════════════════════════════
    private static class ToggleButton extends AbstractWidget {

        private final String label;
        private final Runnable onToggle;
        private final java.util.function.Supplier<Boolean> getState;

        ToggleButton(int x, int y, int w, int h, String label,
                     java.util.function.Supplier<Boolean> getState, Runnable onToggle) {
            super(x, y, w, h, Component.literal(label));
            this.label    = label;
            this.getState = getState;
            this.onToggle = onToggle;
        }

        @Override
        public void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
            boolean state = getState.get();
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            g.fill(x, y, x + w, y + h, isHovered() ? COL_BTN_HOVER : COL_BTN_BG);
            drawBorder(g, x, y, x + w, y + h, COL_BTN_BRD);

            g.drawString(Minecraft.getInstance().font, Component.literal(label),
                    x + 8, y + (h - 8) / 2, COL_TEXT, false);

            String st = state ? "ВКЛ" : "ВЫКЛ";
            int sw = Minecraft.getInstance().font.width(st);
            g.drawString(Minecraft.getInstance().font, Component.literal(st),
                    x + w - sw - 8, y + (h - 8) / 2,
                    state ? COL_ON : COL_OFF, false);

            g.fill(x + w - sw - 16, y + 4, x + w - sw - 15, y + h - 4, COL_BORDER);
        }

        @Override public void onClick(double mx, double my) { onToggle.run(); }
        @Override protected void updateWidgetNarration(NarrationElementOutput o) { defaultButtonNarrationText(o); }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // SaveButton
    // ══════════════════════════════════════════════════════════════════════════
    private class SaveButton extends AbstractWidget {
        SaveButton(int x, int y, int w, int h) {
            super(x, y, w, h, Component.literal("Сохранить"));
        }

        @Override
        public void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            g.fill(x, y, x + w, y + h, isHovered() ? 0xFF2D2200 : COL_BTN_BG);
            drawBorder(g, x, y, x + w, y + h, isHovered() ? COL_GOLD : COL_BTN_BRD);
            String lbl = "✔  Сохранить";
            int lw = Minecraft.getInstance().font.width(lbl);
            g.drawString(Minecraft.getInstance().font, Component.literal(lbl),
                    x + (w - lw) / 2, y + (h - 8) / 2,
                    isHovered() ? COL_GOLD : COL_GOLD_DIM, false);
        }

        @Override
        public void onClick(double mx, double my) {
            PlaylistSettings.save();
            minecraft.setScreen(parent);
        }

        @Override protected void updateWidgetNarration(NarrationElementOutput o) { defaultButtonNarrationText(o); }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // init — 2 колонки: слева слайдеры, справа тоглы
    // ══════════════════════════════════════════════════════════════════════════
    @Override
    protected void init() {
        // Адаптивная ширина
        winW = Math.max(320, Math.min(500, (int)(this.width * 0.60f)));
        // 3 строки в каждой колонке
        int rows = 3;
        winH  = HEADER_H + rows * (ROW_H + ROW_GAP) - ROW_GAP + BOTTOM_H;
        winX  = (this.width  - winW) / 2;
        winY  = (this.height - winH) / 2;
        colW  = (winW - PAD_X * 2 - COL_GAP) / 2;

        int leftX  = winX + PAD_X;
        int rightX = winX + PAD_X + colW + COL_GAP;
        int y0     = winY + HEADER_H + 6;
        int s      = ROW_H + ROW_GAP;

        // ── Левая колонка: слайдеры ───────────────────────────────────────────
        this.addRenderableWidget(new CustomSlider(leftX, y0, colW, ROW_H,
                "⚔ Ударов:",
                (PlaylistSettings.getHitsRequired() - 1) / 9.0,
                v -> String.valueOf((int) Math.round(v * 9) + 1),
                v -> PlaylistSettings.setHitsRequired((int) Math.round(v * 9) + 1)));

        this.addRenderableWidget(new CustomSlider(leftX, y0 + s, colW, ROW_H,
                "⏱ Таймер:",
                (PlaylistSettings.getResetSeconds() - 5) / 55.0,
                v -> ((int) Math.round(v * 55) + 5) + "с",
                v -> PlaylistSettings.setResetSeconds((int) Math.round(v * 55) + 5)));

        this.addRenderableWidget(new CustomSlider(leftX, y0 + s * 2, colW, ROW_H,
                "🔊 Громкость:",
                PlaylistSettings.getVolume(),
                v -> Math.round(v * 100) + "%",
                v -> PlaylistSettings.setVolume((float)(double) v)));

        // ── Правая колонка: тоглы ─────────────────────────────────────────────
        this.addRenderableWidget(new ToggleButton(rightX, y0, colW, ROW_H,
                "⚔ Музыка в бою",
                PlaylistSettings::isCombatMusicEnabled,
                PlaylistSettings::toggle));

        this.addRenderableWidget(new ToggleButton(rightX, y0 + s, colW, ROW_H,
                "♪ Название HUD",
                PlaylistSettings::isShowSongTitle,
                () -> PlaylistSettings.setShowSongTitle(!PlaylistSettings.isShowSongTitle())));

        this.addRenderableWidget(new ToggleButton(rightX, y0 + s * 2, colW, ROW_H,
                "▬ Прогресс-бар",
                PlaylistSettings::isShowProgressBar,
                () -> PlaylistSettings.setShowProgressBar(!PlaylistSettings.isShowProgressBar())));

        // ── Кнопка сохранить на всю ширину ───────────────────────────────────
        int saveY = winY + winH - BOTTOM_H + 10;
        this.addRenderableWidget(new SaveButton(winX + PAD_X, saveY, winW - PAD_X * 2, 24));
    }

    // ── Рендер ────────────────────────────────────────────────────────────────
    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, this.width, this.height, 0x88000000);

        g.fill(winX, winY, winX + winW, winY + winH, COL_BG);
        drawBorder(g, winX, winY, winX + winW, winY + winH, COL_BORDER);

        g.fill(winX, winY, winX + winW, winY + HEADER_H, COL_HEADER_BG);
        g.fill(winX, winY + HEADER_H - 1, winX + winW, winY + HEADER_H, COL_BORDER);
        g.drawString(this.font, Component.literal("⚙ Настройки"),
                winX + PAD_X, winY + 10, COL_GOLD, false);

        // Вертикальный разделитель
        int sepX = winX + PAD_X + colW + COL_GAP / 2;
        int listTop    = winY + HEADER_H + 6;
        int listBottom = winY + winH - BOTTOM_H;
        g.fill(sepX, listTop, sepX + 1, listBottom, COL_BORDER);

        // Разделитель перед сохранить
        g.fill(winX, winY + winH - BOTTOM_H + 6, winX + winW, winY + winH - BOTTOM_H + 7, COL_BORDER);

        super.render(g, mouseX, mouseY, delta);
    }

    // ── Утилиты ───────────────────────────────────────────────────────────────
    private static void drawBorder(GuiGraphics g, int x1, int y1, int x2, int y2, int color) {
        g.fill(x1,     y1,     x2,     y1 + 1, color);
        g.fill(x1,     y2 - 1, x2,     y2,     color);
        g.fill(x1,     y1,     x1 + 1, y2,     color);
        g.fill(x2 - 1, y1,     x2,     y2,     color);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}