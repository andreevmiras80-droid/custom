package playlist;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PlaylistManager {

    private static final List<SoundEvent> SONGS = new ArrayList<>();
    private static List<SoundEvent> shuffledQueue = new ArrayList<>();
    private static int currentIndex = 0;

    private static SimpleSoundInstance currentSound = null;
    private static boolean isSongActive             = false;
    private static SoundEvent currentSoundEvent     = null;
    private static long songStartTime               = 0;
    private static int startupCooldown              = 0;
    private static final int STARTUP_COOLDOWN_TICKS = 40;

    // ── Пауза ─────────────────────────────────────────────────────────────────
    private static boolean isPaused      = false;
    private static long    pausedElapsed = 0; // сколько мс прошло до паузы

    static {
        SONGS.add(CustomPlaylist.BATTLE_MUSIC);
        SONGS.add(CustomPlaylist.CHAOS_CONSTRUCT);
        SONGS.add(CustomPlaylist.PLAYING_WITH_FIRE);
        SONGS.add(CustomPlaylist.DECISIVE_BATTLE);
        SONGS.add(CustomPlaylist.VOID_SWORDFIGHT);
        SONGS.add(CustomPlaylist.ABOVE_THE_LAW);
        SONGS.add(CustomPlaylist.MECHANICAL_GOD);
        SONGS.add(CustomPlaylist.PLAYFUL_MASSACRE);
        SONGS.add(CustomPlaylist.THE_GREAT_MASSACRE);
        SONGS.add(CustomPlaylist.TINY_SAND_RAT);
    }

    private static String capitalizeWords(String input) {
        if (input == null || input.isEmpty()) return "";
        String text = input.replace("_", " ");
        StringBuilder sb = new StringBuilder();
        for (String w : text.split(" "))
            if (!w.isEmpty())
                sb.append(Character.toUpperCase(w.charAt(0))).append(w.substring(1)).append(" ");
        return sb.toString().trim();
    }

    private static SimpleSoundInstance createInstance(SoundEvent sound) {
        return new SimpleSoundInstance(
                sound.location(), SoundSource.MASTER,
                PlaylistSettings.getVolume(), 1.0f, RandomSource.create(),
                false, 0, SoundInstance.Attenuation.NONE,
                0, 0, 0, true
        );
    }

    // ── Публичное API ─────────────────────────────────────────────────────────

    public static void playNext() {
        Minecraft mc = Minecraft.getInstance();
        if (currentSound != null) mc.getSoundManager().stop(currentSound);
        if (currentIndex >= shuffledQueue.size()) {
            shuffledQueue = new ArrayList<>(SONGS);
            Collections.shuffle(shuffledQueue);
            currentIndex = 0;
        }
        startSong(mc, shuffledQueue.get(currentIndex++));
    }

    public static void playPrevious() {
        Minecraft mc = Minecraft.getInstance();
        if (currentSound != null) mc.getSoundManager().stop(currentSound);
        currentIndex = Math.max(0, currentIndex - 2);
        if (shuffledQueue.isEmpty()) {
            shuffledQueue = new ArrayList<>(SONGS);
            Collections.shuffle(shuffledQueue);
            currentIndex = 0;
        }
        startSong(mc, shuffledQueue.get(currentIndex++));
    }

    public static void playSpecific(SoundEvent sound) {
        Minecraft mc = Minecraft.getInstance();
        if (currentSound != null) mc.getSoundManager().stop(currentSound);
        int idx = shuffledQueue.indexOf(sound);
        if (idx >= 0) currentIndex = idx + 1;
        startSong(mc, sound);
    }

    public static void stop() {
        Minecraft mc = Minecraft.getInstance();
        if (currentSound != null) { mc.getSoundManager().stop(currentSound); currentSound = null; }
        isSongActive      = false;
        currentSoundEvent = null;
        songStartTime     = 0;
        startupCooldown   = 0;
        isPaused          = false;
        pausedElapsed     = 0;
    }

    /** Пауза — останавливает звук, запоминает позицию */
    public static void pause() {
        if (!isSongActive || isPaused) return;
        isPaused      = true;
        pausedElapsed = System.currentTimeMillis() - songStartTime;
        Minecraft mc  = Minecraft.getInstance();
        if (currentSound != null) { mc.getSoundManager().stop(currentSound); currentSound = null; }
    }

    /** Возобновление — перезапускает звук, восстанавливает позицию прогресс-бара */
    public static void resume() {
        if (!isSongActive || !isPaused || currentSoundEvent == null) return;
        isPaused      = false;
        songStartTime = System.currentTimeMillis() - pausedElapsed;
        Minecraft mc  = Minecraft.getInstance();
        currentSound  = createInstance(currentSoundEvent);
        mc.getSoundManager().play(currentSound);
        startupCooldown = STARTUP_COOLDOWN_TICKS;
    }

    public static boolean isPlaying()               { return isSongActive && !isPaused; }
    public static boolean isPaused()                { return isPaused; }
    public static SoundEvent getCurrentSoundEvent() { return currentSoundEvent; }

    public static long getSongStartTime() {
        // Если на паузе — возвращаем виртуальный startTime чтобы прогресс-бар не двигался
        if (isPaused) return System.currentTimeMillis() - pausedElapsed;
        return songStartTime;
    }

    private static void startSong(Minecraft mc, SoundEvent sound) {
        currentSoundEvent = sound;
        isPaused          = false;
        pausedElapsed     = 0;
        currentSound      = createInstance(sound);
        mc.getSoundManager().play(currentSound);
        isSongActive    = true;
        songStartTime   = System.currentTimeMillis();
        startupCooldown = STARTUP_COOLDOWN_TICKS;
        if (PlaylistSettings.isShowSongTitle())
            MusicHUD.showSong(capitalizeWords(sound.location().getPath()));
    }

    public static void checkAndPlayNext() {
        if (startupCooldown > 0) { startupCooldown--; return; }
        if (isSongActive && !isPaused && currentSound != null
                && !Minecraft.getInstance().getSoundManager().isActive(currentSound)) {
            playNext();
        }
    }
}