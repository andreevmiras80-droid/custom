package playlist;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

public class MusicHUD {

    // ── Длительности песен ────────────────────────────────────────────────────
    private static final java.util.Map<String, Long> SONG_DURATIONS = new java.util.HashMap<>();
    static {
        SONG_DURATIONS.put("battle_broken_sky",    3 * 60_000L + 30_000L);
        SONG_DURATIONS.put("chaos_construct",       4 * 60_000L);
        SONG_DURATIONS.put("playing_with_fire",     3 * 60_000L + 45_000L);
        SONG_DURATIONS.put("decisive_battle",       4 * 60_000L + 10_000L);
        SONG_DURATIONS.put("void_swordfight",       3 * 60_000L + 55_000L);
        SONG_DURATIONS.put("above_the_law",         2 * 60_000L + 26_000L);
        SONG_DURATIONS.put("mechanical_god",        1 * 60_000L + 59_000L);
        SONG_DURATIONS.put("playful_massacre",      2 * 60_000L + 11_000L);
        SONG_DURATIONS.put("the_great_massacre",    4 * 60_000L + 45_000L);
        SONG_DURATIONS.put("tiny_sand_rat",         1 * 60_000L + 57_000L);
    }

    // ── Цвета (та же тёмно-золотая тема) ──────────────────────────────────────
    private static final int COL_BG         = 0xCC1A1410; // полупрозрачный фон
    private static final int COL_BORDER     = 0xFF3A2A10;
    private static final int COL_GOLD       = 0xFFFFD700;
    private static final int COL_GOLD_DIM   = 0xFFA07830;
    private static final int COL_TEXT       = 0xFFCCCCCC;
    private static final int COL_TEXT_DIM   = 0xFF666666;
    private static final int COL_BAR_BG     = 0xFF2A1F08;
    private static final int COL_BAR_FILL   = 0xFFFFD700;
    private static final int COL_BTN_BG     = 0xFF2A1F08;
    private static final int COL_BTN_HOVER  = 0xFF3A2A10;
    private static final int COL_BTN_BRD    = 0xFF4A3510;

    // ── Название песни (5 сек показ при смене) ────────────────────────────────
    private static String currentSongName  = null;
    private static long   songShownAt      = 0;
    private static final long SHOW_DURATION_MS = 5000;

    // ── Эквалайзер ────────────────────────────────────────────────────────────
    // 5 столбиков, каждый со своей фазой и скоростью
    private static final int   EQ_BARS      = 5;
    private static final float[] EQ_PHASE   = new float[EQ_BARS];
    private static final float[] EQ_SPEED   = { 0.07f, 0.11f, 0.09f, 0.13f, 0.08f };
    private static final float[] EQ_AMP     = { 0.9f,  0.7f,  1.0f,  0.6f,  0.85f };

    // ── Мини-плеер: кнопки (область клика, обновляется каждый кадр) ──────────
    // Храним координаты кнопок для обработки кликов через HudRenderCallback
    private static int btnPrevX, btnPrevY, btnNextX, btnNextY, btnStopX, btnStopY;
    private static int btnW = 16, btnH = 10;

    // ── Размеры мини-плеера ───────────────────────────────────────────────────
    private static final int PLAYER_W  = 140;
    private static final int PLAYER_H  = 48;
    private static final int PLAYER_PAD = 8; // отступ от края экрана

    public static void showSong(String songName) {
        if (!PlaylistSettings.isShowSongTitle()) return;
        currentSongName = songName;
        songShownAt     = System.currentTimeMillis();
    }

    public static void showHitCounter(int current, int required) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            StringBuilder bar = new StringBuilder();
            for (int i = 0; i < required; i++)
                bar.append(i < current ? "§c⚔" : "§7○");
            mc.player.displayClientMessage(
                    Component.literal(bar + " §7(" + current + "/" + required + ")"), true);
        }
    }

    public static void register() {
        HudRenderCallback.EVENT.register((graphics, tickDelta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;

            int screenW = mc.getWindow().getGuiScaledWidth();
            int screenH = mc.getWindow().getGuiScaledHeight();

            // Обновляем фазы эквалайзера каждый кадр
            for (int i = 0; i < EQ_BARS; i++) {
                EQ_PHASE[i] += EQ_SPEED[i];
                if (EQ_PHASE[i] > Math.PI * 2) EQ_PHASE[i] -= (float)(Math.PI * 2);
            }

            // ── Мини-плеер (только когда играет музыка) ───────────────────────
            if (PlaylistManager.isPlaying()) {
                renderMiniPlayer(graphics, mc, screenW);
            }

            // ── Уведомление о смене песни (5 сек) ────────────────────────────
            if (PlaylistSettings.isShowSongTitle() && currentSongName != null) {
                long elapsed = System.currentTimeMillis() - songShownAt;
                if (elapsed < SHOW_DURATION_MS) {
                    renderSongToast(graphics, mc, screenW, elapsed);
                } else {
                    currentSongName = null;
                }
            }

            // ── Прогресс-бар снизу справа ─────────────────────────────────────
            if (PlaylistSettings.isShowProgressBar() && PlaylistManager.isPlaying()) {
                renderProgressBar(graphics, mc, screenW, screenH);
            }
        });
    }

    // ══════════════════════════════════════════════════════════════════════════
    // Мини-плеер
    // ══════════════════════════════════════════════════════════════════════════
    private static void renderMiniPlayer(GuiGraphics g, Minecraft mc, int screenW) {
        int px = screenW - PLAYER_W - PLAYER_PAD;
        int py = PLAYER_PAD;

        // Фон
        g.fill(px, py, px + PLAYER_W, py + PLAYER_H, COL_BG);
        drawBorder(g, px, py, px + PLAYER_W, py + PLAYER_H, COL_BORDER);

        // ── Эквалайзер (слева) ────────────────────────────────────────────────
        int eqX = px + 6;
        int eqY = py + 8;
        int barW = 3;
        int barGap = 2;
        int maxBarH = 14;

        for (int i = 0; i < EQ_BARS; i++) {
            int barH = (int)(4 + (maxBarH - 4) * EQ_AMP[i]
                    * (0.5f + 0.5f * Math.sin(EQ_PHASE[i])));
            int bx = eqX + i * (barW + barGap);
            int by = eqY + maxBarH - barH;
            // Тень
            g.fill(bx + 1, by + 1, bx + barW + 1, eqY + maxBarH + 1, 0x44000000);
            // Столбик (градиент: снизу золотой, сверху тусклый)
            g.fillGradient(bx, by, bx + barW, eqY + maxBarH, COL_GOLD_DIM, COL_GOLD);
        }

        // ── Название песни ────────────────────────────────────────────────────
        net.minecraft.sounds.SoundEvent current = PlaylistManager.getCurrentSoundEvent();
        String songName = current != null
                ? capitalize(current.location().getPath())
                : "—";

        // Обрезаем если не влезает
        int maxNameW = PLAYER_W - 40; // место для эквалайзера и отступов
        if (mc.font.width(songName) > maxNameW) {
            while (songName.length() > 1 && mc.font.width(songName + "…") > maxNameW)
                songName = songName.substring(0, songName.length() - 1);
            songName += "…";
        }

        int textX = px + 6 + EQ_BARS * (barW + barGap) + 4;
        g.drawString(mc.font, Component.literal(songName),
                textX, py + 6, COL_GOLD, false);

        // ── Кнопки ⏮ ⏹ ⏭ ────────────────────────────────────────────────────
        int btnsY   = py + PLAYER_H - btnH - 6;
        int totalBW = btnW * 3 + 4 * 2;
        int btnsX   = px + (PLAYER_W - totalBW) / 2;

        btnPrevX = btnsX;
        btnPrevY = btnsY;
        btnStopX = btnsX + btnW + 4;
        btnStopY = btnsY;
        btnNextX = btnsX + (btnW + 4) * 2;
        btnNextY = btnsY;

        renderHudButton(g, mc, btnPrevX, btnPrevY, "⏮");
        renderHudButton(g, mc, btnStopX, btnStopY, "⏹");
        renderHudButton(g, mc, btnNextX, btnNextY, "⏭");

        // ── Мини прогресс-бар внутри плеера ──────────────────────────────────
        if (current != null) {
            String path = current.location().getPath();
            Long dur    = SONG_DURATIONS.get(path);
            long start  = PlaylistManager.getSongStartTime();
            if (dur != null && start != 0) {
                long elapsed  = System.currentTimeMillis() - start;
                float progress = Math.min(1.0f, (float) elapsed / dur);

                int barX = px + 6;
                int barY = py + PLAYER_H - btnH - 10;
                int barW2 = PLAYER_W - 12;

                g.fill(barX, barY, barX + barW2, barY + 2, COL_BAR_BG);
                g.fill(barX, barY, barX + (int)(barW2 * progress), barY + 2, COL_BAR_FILL);
            }
        }
    }

    private static void renderHudButton(GuiGraphics g, Minecraft mc, int x, int y, String icon) {
        g.fill(x, y, x + btnW, y + btnH, COL_BTN_BG);
        drawBorder(g, x, y, x + btnW, y + btnH, COL_BTN_BRD);
        int tw = mc.font.width(icon);
        g.drawString(mc.font, Component.literal(icon),
                x + (btnW - tw) / 2, y + (btnH - 8) / 2, COL_GOLD, false);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // Уведомление о смене песни (toast)
    // ══════════════════════════════════════════════════════════════════════════
    private static void renderSongToast(GuiGraphics g, Minecraft mc,
                                        int screenW, long elapsed) {
        float alpha = 1.0f;
        if (elapsed < 500) alpha = elapsed / 500f;
        else if (elapsed > SHOW_DURATION_MS - 500)
            alpha = (SHOW_DURATION_MS - elapsed) / 500f;
        alpha = Math.max(0f, Math.min(1f, alpha));
        int a = (int)(alpha * 255);

        // Toast показывается ниже мини-плеера
        String label  = "♪  " + currentSongName;
        int textW     = mc.font.width(label);
        int boxW      = textW + 24;
        int boxH      = 20;
        int toastX    = screenW - boxW - PLAYER_PAD;
        int toastY    = PLAYER_PAD + PLAYER_H + 4;

        int colorLeft  = (a << 24) | 0x7A4A00;
        int colorRight = (a << 24) | 0x1A1200;
        g.fillGradient(toastX, toastY, toastX + boxW, toastY + boxH, colorLeft, colorRight);

        int borderColor = (a << 24) | 0xFFD700;
        g.fill(toastX, toastY,           toastX + boxW, toastY + 1,           borderColor);
        g.fill(toastX, toastY + boxH - 1, toastX + boxW, toastY + boxH,       borderColor);

        int textColor = (a << 24) | 0xFFD700;
        g.drawString(mc.font, Component.literal(label),
                toastX + 8, toastY + 6, textColor, false);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // Прогресс-бар (снизу справа, из старой версии)
    // ══════════════════════════════════════════════════════════════════════════
    private static void renderProgressBar(GuiGraphics g, Minecraft mc,
                                          int screenW, int screenH) {
        net.minecraft.sounds.SoundEvent current = PlaylistManager.getCurrentSoundEvent();
        if (current == null) return;

        String path    = current.location().getPath();
        Long duration  = SONG_DURATIONS.get(path);
        long startTime = PlaylistManager.getSongStartTime();
        if (duration == null || startTime == 0) return;

        long elapsedMs  = System.currentTimeMillis() - startTime;
        float progress  = Math.min(1.0f, (float) elapsedMs / duration);

        int barW = 120, barH = 4;
        int barX = screenW - barW - 10;
        int barY = screenH - 20;

        g.fill(barX - 1, barY - 1, barX + barW + 1, barY + barH + 1, 0x88000000);
        g.fill(barX, barY, barX + barW, barY + barH, 0xFF444444);
        g.fillGradient(barX, barY, barX + (int)(barW * progress), barY + barH,
                COL_GOLD, 0xFFFF8C00);

        long elapsedSec = elapsedMs / 1000;
        long totalSec   = duration / 1000;
        String timeText = formatTime(elapsedSec) + " / " + formatTime(totalSec);
        g.drawString(mc.font, Component.literal("§7" + timeText),
                barX, barY - 10, 0xFFFFFF, false);
    }

    // ── Утилиты ───────────────────────────────────────────────────────────────
    private static void drawBorder(GuiGraphics g, int x1, int y1, int x2, int y2, int color) {
        g.fill(x1,     y1,     x2,     y1 + 1, color);
        g.fill(x1,     y2 - 1, x2,     y2,     color);
        g.fill(x1,     y1,     x1 + 1, y2,     color);
        g.fill(x2 - 1, y1,     x2,     y2,     color);
    }

    private static String capitalize(String input) {
        if (input == null || input.isEmpty()) return "";
        String text = input.replace("_", " ");
        StringBuilder sb = new StringBuilder();
        for (String w : text.split(" "))
            if (!w.isEmpty())
                sb.append(Character.toUpperCase(w.charAt(0))).append(w.substring(1)).append(" ");
        return sb.toString().trim();
    }

    private static String formatTime(long seconds) {
        long m = seconds / 60, s = seconds % 60;
        return m + ":" + (s < 10 ? "0" : "") + s;
    }

    // ── Обработка кликов по кнопкам HUD ──────────────────────────────────────
    // Вызывается из MouseMixin или ClientTickEvents при клике мыши
    public static boolean handleClick(double mouseX, double mouseY) {
        if (!PlaylistManager.isPlaying()) return false;

        if (inBounds(mouseX, mouseY, btnPrevX, btnPrevY)) {
            PlaylistManager.playPrevious(); return true;
        }
        if (inBounds(mouseX, mouseY, btnStopX, btnStopY)) {
            PlaylistManager.stop(); return true;
        }
        if (inBounds(mouseX, mouseY, btnNextX, btnNextY)) {
            PlaylistManager.playNext(); return true;
        }
        return false;
    }

    private static boolean inBounds(double mx, double my, int x, int y) {
        return mx >= x && mx <= x + btnW && my >= y && my <= y + btnH;
    }
}