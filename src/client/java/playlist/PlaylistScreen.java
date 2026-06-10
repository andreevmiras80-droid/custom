package playlist;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;

import java.util.ArrayList;
import java.util.List;

public class PlaylistScreen extends Screen {

    // ── Данные ────────────────────────────────────────────────────────────────
    private static final List<String> LABELS = new ArrayList<>();
    private static final List<SoundEvent> SOUNDS = new ArrayList<>();
    private static final java.util.Map<SoundEvent, Long> DURATIONS = new java.util.HashMap<>();

    static {
        LABELS.add("Battle Broken Sky");    SOUNDS.add(CustomPlaylist.BATTLE_MUSIC);
        LABELS.add("Chaos Construct");      SOUNDS.add(CustomPlaylist.CHAOS_CONSTRUCT);
        LABELS.add("Playing With Fire");    SOUNDS.add(CustomPlaylist.PLAYING_WITH_FIRE);
        LABELS.add("Decisive Battle");      SOUNDS.add(CustomPlaylist.DECISIVE_BATTLE);
        LABELS.add("Void Swordfight");      SOUNDS.add(CustomPlaylist.VOID_SWORDFIGHT);
        LABELS.add("Above The Law");        SOUNDS.add(CustomPlaylist.ABOVE_THE_LAW);
        LABELS.add("Mechanical God");       SOUNDS.add(CustomPlaylist.MECHANICAL_GOD);
        LABELS.add("Playful Massacre");     SOUNDS.add(CustomPlaylist.PLAYFUL_MASSACRE);
        LABELS.add("The Great Massacre");   SOUNDS.add(CustomPlaylist.THE_GREAT_MASSACRE);
        LABELS.add("Tiny Sand Rat");        SOUNDS.add(CustomPlaylist.TINY_SAND_RAT);

        DURATIONS.put(CustomPlaylist.BATTLE_MUSIC,       3 * 60_000L + 30_000L);
        DURATIONS.put(CustomPlaylist.CHAOS_CONSTRUCT,    4 * 60_000L);
        DURATIONS.put(CustomPlaylist.PLAYING_WITH_FIRE,  3 * 60_000L + 45_000L);
        DURATIONS.put(CustomPlaylist.DECISIVE_BATTLE,    4 * 60_000L + 10_000L);
        DURATIONS.put(CustomPlaylist.VOID_SWORDFIGHT,    3 * 60_000L + 55_000L);
        DURATIONS.put(CustomPlaylist.ABOVE_THE_LAW,      2 * 60_000L + 26_000L);
        DURATIONS.put(CustomPlaylist.MECHANICAL_GOD,     60_000L + 59_000L);
        DURATIONS.put(CustomPlaylist.PLAYFUL_MASSACRE,   2 * 60_000L + 11_000L);
        DURATIONS.put(CustomPlaylist.THE_GREAT_MASSACRE, 4 * 60_000L + 45_000L);
        DURATIONS.put(CustomPlaylist.TINY_SAND_RAT,      60_000L + 57_000L);
    }

    // ── Цвета ─────────────────────────────────────────────────────────────────
    private static final int COL_BG          = 0xFF1A1410;
    private static final int COL_HEADER_BG   = 0xFF231A0A;
    private static final int COL_BORDER      = 0xFF3A2A10;
    private static final int COL_GOLD        = 0xFFFFD700;
    private static final int COL_GOLD_DIM    = 0xFFA07830;
    private static final int COL_ACTIVE_BG   = 0xFF2D1F08;
    private static final int COL_ACTIVE_BRD  = 0xFFFFD700;
    private static final int COL_ROW_HOVER   = 0xFF221808;
    private static final int COL_TEXT        = 0xFFCCCCCC;
    private static final int COL_TEXT_DIM    = 0xFF666666;
    private static final int COL_BTN_BG      = 0xFF2A1F08;
    private static final int COL_BTN_BRD     = 0xFF4A3510;
    private static final int COL_BTN_HOVER   = 0xFF3A2A10;
    private static final int COL_BAR_BG      = 0xFF2A1F08;
    private static final int COL_BAR_FILL    = 0xFFFFD700;

    // ── Размеры ───────────────────────────────────────────────────────────────
    private static final int HEADER_H  = 28;
    // BOTTOM_H = 2 ряда кнопок (22+4+22) + отступы (6+6) + прогресс-бар (20) = 80
    private static final int BOTTOM_H  = 80;
    private static final int ROW_H     = 30;
    private static final int COL_GAP   = 6;
    private static final int PAD_X     = 10;

    private int winX, winY, winW, winH, listH, colW;

    private final List<SongRowWidget> songWidgets = new ArrayList<>();
    private final List<CtrlButton>    ctrlButtons = new ArrayList<>();

    // ══════════════════════════════════════════════════════════════════════════
    // SongRowWidget
    // ══════════════════════════════════════════════════════════════════════════
    private class SongRowWidget extends AbstractWidget {
        private final int index;

        SongRowWidget(int index, int x, int y, int w, int h) {
            super(x, y, w, h, Component.literal(LABELS.get(index)));
            this.index = index;
        }

        @Override
        public void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
            boolean isActive  = PlaylistManager.getCurrentSoundEvent() == SOUNDS.get(index);
            boolean isHovered = this.isHovered();
            int x1 = getX(), y1 = getY(), x2 = x1 + getWidth(), y2 = y1 + getHeight();

            if (isActive) {
                g.fill(x1, y1, x2, y2, COL_ACTIVE_BG);
                drawBorder(g, x1, y1, x2, y2, COL_ACTIVE_BRD);
            } else if (isHovered) {
                g.fill(x1, y1, x2, y2, COL_ROW_HOVER);
            }

            int midY = y1 + getHeight() / 2;

            g.drawString(Minecraft.getInstance().font, Component.literal("▶"),
                    x1 + 6, midY + (isActive ? -8 : -4),
                    isActive ? COL_GOLD : COL_TEXT_DIM, false);

            String displayLabel = trimLabel(LABELS.get(index), getWidth() - 42);
            g.drawString(Minecraft.getInstance().font, Component.literal(displayLabel),
                    x1 + 18, midY + (isActive ? -8 : -4),
                    isActive ? COL_GOLD : (isHovered ? 0xFFFFFFFF : COL_TEXT), false);

            if (isActive) {
                g.drawString(Minecraft.getInstance().font, Component.literal("играет"),
                        x1 + 18, midY + 2, COL_GOLD_DIM, false);
            }

            Long dur = DURATIONS.get(SOUNDS.get(index));
            if (dur != null) {
                String durStr = formatTime(dur / 1000);
                int dw = Minecraft.getInstance().font.width(durStr);
                g.drawString(Minecraft.getInstance().font, Component.literal(durStr),
                        x2 - dw - 4, midY - 4,
                        isActive ? COL_GOLD_DIM : COL_TEXT_DIM, false);
            }
        }

        @Override
        public void onClick(double mx, double my) {
            PlaylistManager.stop();
            PlaylistManager.playSpecific(SOUNDS.get(index));
            rebuildSongWidgets();
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput o) { defaultButtonNarrationText(o); }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // CtrlButton
    // ══════════════════════════════════════════════════════════════════════════
    private static class CtrlButton extends AbstractWidget {
        private final Runnable action;
        private final String label;

        CtrlButton(int x, int y, int w, int h, String label, Runnable action) {
            super(x, y, w, h, Component.literal(label));
            this.label  = label;
            this.action = action;
        }

        @Override
        public void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
            int bg = isHovered() ? COL_BTN_HOVER : COL_BTN_BG;
            g.fill(getX(), getY(), getX() + getWidth(), getY() + getHeight(), bg);
            drawBorder(g, getX(), getY(), getX() + getWidth(), getY() + getHeight(), COL_BTN_BRD);
            int tw = Minecraft.getInstance().font.width(label);
            g.drawString(Minecraft.getInstance().font, Component.literal(label),
                    getX() + (getWidth() - tw) / 2,
                    getY() + (getHeight() - 8) / 2,
                    COL_TEXT, false);
        }

        @Override public void onClick(double mx, double my) { action.run(); }
        @Override protected void updateWidgetNarration(NarrationElementOutput o) { defaultButtonNarrationText(o); }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // PlaylistScreen
    // ══════════════════════════════════════════════════════════════════════════
    public PlaylistScreen() {
        super(Component.literal("Плейлист"));
    }

    @Override
    protected void init() {
        winW  = Math.max(340, Math.min(560, (int)(this.width * 0.70f)));
        int rows = (LABELS.size() + 1) / 2; // 5 строк
        listH = rows * ROW_H;
        winH  = HEADER_H + listH + BOTTOM_H;
        winX  = (this.width  - winW) / 2;
        winY  = (this.height - winH) / 2;
        colW  = (winW - PAD_X * 2 - COL_GAP) / 2;

        rebuildSongWidgets();
        buildCtrlButtons();
    }

    private void rebuildSongWidgets() {
        for (SongRowWidget w : songWidgets) this.removeWidget(w);
        songWidgets.clear();

        int listTop = winY + HEADER_H;
        int leftX   = winX + PAD_X;
        int rightX  = winX + PAD_X + colW + COL_GAP;

        for (int i = 0; i < LABELS.size(); i++) {
            boolean isLeft = (i % 2 == 0);
            int col = i / 2;
            int x   = isLeft ? leftX : rightX;
            int y   = listTop + col * ROW_H + 2;

            SongRowWidget w = new SongRowWidget(i, x, y, colW, ROW_H - 4);
            songWidgets.add(w);
            this.addRenderableWidget(w);
        }
    }

    private void buildCtrlButtons() {
        for (CtrlButton b : ctrlButtons) this.removeWidget(b);
        ctrlButtons.clear();

        int bottomY = winY + HEADER_H + listH;
        int btnH    = 22;
        int btnW    = (winW - PAD_X * 2 - COL_GAP) / 2;
        int leftX   = winX + PAD_X;
        int rightX  = winX + PAD_X + btnW + COL_GAP;
        int row1Y   = bottomY + 6;
        int row2Y   = row1Y + btnH + 4;

        CtrlButton b1 = new CtrlButton(leftX,  row1Y, btnW, btnH, "⏮ Пред",      PlaylistManager::playPrevious);
        CtrlButton b2 = new CtrlButton(rightX, row1Y, btnW, btnH, "⏭ След",      PlaylistManager::playNext);
        CtrlButton b3 = new CtrlButton(leftX,  row2Y, btnW, btnH, "⏹ Стоп",      PlaylistManager::stop);
        CtrlButton b4 = new CtrlButton(rightX, row2Y, btnW, btnH, "⚙ Настройки", () -> this.minecraft.setScreen(new SettingsScreen(this)));

        for (CtrlButton b : new CtrlButton[]{b1, b2, b3, b4}) {
            ctrlButtons.add(b);
            this.addRenderableWidget(b);
        }
    }

    // ── Рендер ────────────────────────────────────────────────────────────────
    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, this.width, this.height, 0x88000000);

        int listTop    = winY + HEADER_H;
        int listBottom = listTop + listH;
        int bottomY    = listBottom;

        // Фон окна
        g.fill(winX, winY, winX + winW, winY + winH, COL_BG);
        drawBorder(g, winX, winY, winX + winW, winY + winH, COL_BORDER);

        // Шапка
        g.fill(winX, winY, winX + winW, winY + HEADER_H, COL_HEADER_BG);
        g.fill(winX, winY + HEADER_H - 1, winX + winW, winY + HEADER_H, COL_BORDER);
        g.drawString(this.font, Component.literal("♪ Плейлист"),
                winX + PAD_X, winY + 10, COL_GOLD, false);
        String cnt = LABELS.size() + " треков";
        g.drawString(this.font, Component.literal(cnt),
                winX + winW - this.font.width(cnt) - PAD_X, winY + 10, COL_TEXT_DIM, false);

        // Вертикальный разделитель между колонками
        int sepX = winX + PAD_X + colW + COL_GAP / 2;
        g.fill(sepX, listTop + 4, sepX + 1, listBottom - 4, COL_BORDER);

        // Строки плейлиста
        for (SongRowWidget w : songWidgets) w.render(g, mouseX, mouseY, delta);

        // Нижняя панель — поверх строк чтобы перекрыть overflow
        g.fill(winX, bottomY, winX + winW, winY + winH, COL_HEADER_BG);
        g.fill(winX, bottomY, winX + winW, bottomY + 1, COL_BORDER);

        // Кнопки управления
        for (CtrlButton b : ctrlButtons) b.render(g, mouseX, mouseY, delta);

        // Прогресс-бар — размещаем строго внутри нижней панели
        SoundEvent current = PlaylistManager.getCurrentSoundEvent();
        if (PlaylistManager.isPlaying() && current != null) {
            Long dur = DURATIONS.get(current);
            long startTime = PlaylistManager.getSongStartTime();
            if (dur != null && startTime != 0) {
                long elapsed   = System.currentTimeMillis() - startTime;
                float progress = Math.min(1.0f, (float) elapsed / dur);

                int btnH  = 22;
                // Прогресс-бар идёт после двух рядов кнопок
                int barY  = bottomY + 6 + btnH + 4 + btnH + 6;
                int barX  = winX + PAD_X;
                int barW  = winW - PAD_X * 2;

                String elStr  = formatTime(elapsed / 1000);
                String totStr = formatTime(dur / 1000);
                g.drawString(this.font, Component.literal(elStr),
                        barX, barY - 9, COL_TEXT_DIM, false);
                g.drawString(this.font, Component.literal(totStr),
                        barX + barW - this.font.width(totStr), barY - 9, COL_TEXT_DIM, false);

                g.fill(barX, barY, barX + barW, barY + 3, COL_BAR_BG);
                g.fill(barX, barY, barX + (int)(barW * progress), barY + 3, COL_BAR_FILL);
            }
        }
    }

    // ── Утилиты ───────────────────────────────────────────────────────────────
    private String trimLabel(String label, int maxPx) {
        if (this.font.width(label) <= maxPx) return label;
        while (label.length() > 1 && this.font.width(label + "...") > maxPx)
            label = label.substring(0, label.length() - 1);
        return label + "...";
    }

    private static void drawBorder(GuiGraphics g, int x1, int y1, int x2, int y2, int color) {
        g.fill(x1,     y1,     x2,     y1 + 1, color);
        g.fill(x1,     y2 - 1, x2,     y2,     color);
        g.fill(x1,     y1,     x1 + 1, y2,     color);
        g.fill(x2 - 1, y1,     x2,     y2,     color);
    }

    private static String formatTime(long s) {
        return (s / 60) + ":" + (s % 60 < 10 ? "0" : "") + (s % 60);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}