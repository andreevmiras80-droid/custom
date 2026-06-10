package playlist;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.platform.InputConstants;

public class CustomPlaylistClient implements ClientModInitializer {

    private static KeyMapping openPlaylistKey;
    private static KeyMapping shuffleKey;
    private static KeyMapping nextSongKey;
    private static KeyMapping prevSongKey;

    private static boolean wasPausedByMenu = false;

    @Override
    public void onInitializeClient() {
        PlaylistSettings.load();
        MusicHUD.register();

        openPlaylistKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.custom-playlist.open", InputConstants.Type.KEYSYM,
                InputConstants.KEY_G, "key.categories.misc"));

        shuffleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.custom-playlist.shuffle", InputConstants.Type.KEYSYM,
                InputConstants.KEY_B, "key.categories.misc"));

        nextSongKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.custom-playlist.next", InputConstants.Type.KEYSYM,
                InputConstants.KEY_N, "key.categories.misc"));

        prevSongKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.custom-playlist.prev", InputConstants.Type.KEYSYM,
                InputConstants.KEY_V, "key.categories.misc"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {

            // ── Клавиши ───────────────────────────────────────────────────────
            while (openPlaylistKey.consumeClick())
                Minecraft.getInstance().setScreen(new PlaylistScreen());

            while (shuffleKey.consumeClick()) {
                if (PlaylistManager.isPlaying() || PlaylistManager.isPaused())
                    PlaylistManager.stop();
                else
                    PlaylistManager.playNext();
            }

            while (nextSongKey.consumeClick()) PlaylistManager.playNext();
            while (prevSongKey.consumeClick()) PlaylistManager.playPrevious();

            if (client.player == null) return;

            // ── Пауза через isGamePaused() ────────────────────────────────────
            boolean gamePaused = client.isPaused();

            if (gamePaused && !wasPausedByMenu) {
                // Игра встала на паузу — останавливаем музыку
                if (PlaylistManager.isPlaying()) {
                    PlaylistManager.pause();
                    wasPausedByMenu = true;
                }
            } else if (!gamePaused && wasPausedByMenu) {
                // Пауза снята — возобновляем
                if (PlaylistManager.isPaused()) {
                    PlaylistManager.resume();
                }
                wasPausedByMenu = false;
            }

            // ── Авто-следующая + боевой трекер ────────────────────────────────
            PlaylistManager.checkAndPlayNext();
            CombatHitTracker.tick(client);
        });
    }
}
