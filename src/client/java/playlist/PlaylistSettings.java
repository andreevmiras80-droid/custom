package playlist;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.*;
import java.nio.file.Path;

public class PlaylistSettings {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir().resolve("custom-playlist.json");

    private static boolean combatMusicEnabled = true;
    private static float volume = 1.0f;
    private static int hitsRequired = 3;
    private static int resetSeconds = 15;
    private static boolean showSongTitle = true;   // показывать название в HUD
    private static boolean showProgressBar = true; // показывать прогресс-бар

    public static boolean isCombatMusicEnabled()       { return combatMusicEnabled; }
    public static void setCombatMusicEnabled(boolean v) { combatMusicEnabled = v; }
    public static void toggle()                        { combatMusicEnabled = !combatMusicEnabled; }

    public static float getVolume()        { return volume; }
    public static void setVolume(float v)  { volume = Math.max(0f, Math.min(1f, v)); }

    public static int getHitsRequired()      { return hitsRequired; }
    public static void setHitsRequired(int v){ hitsRequired = Math.max(1, Math.min(10, v)); }

    public static int getResetSeconds()      { return resetSeconds; }
    public static void setResetSeconds(int v){ resetSeconds = Math.max(5, Math.min(60, v)); }

    public static boolean isShowSongTitle()          { return showSongTitle; }
    public static void setShowSongTitle(boolean v)   { showSongTitle = v; }

    public static boolean isShowProgressBar()        { return showProgressBar; }
    public static void setShowProgressBar(boolean v) { showProgressBar = v; }

    public static void save() {
        try (Writer w = new FileWriter(CONFIG_PATH.toFile())) {
            GSON.toJson(new Data(), w);
        } catch (IOException e) { e.printStackTrace(); }
    }

    public static void load() {
        File file = CONFIG_PATH.toFile();
        if (!file.exists()) return;
        try (Reader r = new FileReader(file)) {
            Data d = GSON.fromJson(r, Data.class);
            if (d != null) {
                combatMusicEnabled = d.combatMusicEnabled;
                volume             = Math.max(0f, Math.min(1f, d.volume));
                hitsRequired       = Math.max(1, Math.min(10, d.hitsRequired));
                resetSeconds       = Math.max(5, Math.min(60, d.resetSeconds));
                showSongTitle      = d.showSongTitle;
                showProgressBar    = d.showProgressBar;
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    private static class Data {
        boolean combatMusicEnabled = PlaylistSettings.combatMusicEnabled;
        float   volume             = PlaylistSettings.volume;
        int     hitsRequired       = PlaylistSettings.hitsRequired;
        int     resetSeconds       = PlaylistSettings.resetSeconds;
        boolean showSongTitle      = PlaylistSettings.showSongTitle;
        boolean showProgressBar    = PlaylistSettings.showProgressBar;
    }
}