package playlist;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class CombatHitTracker {

    private static final int PENDING_CHECK_MAX = 10;

    private static int hitCount = 0;
    private static int ticksSinceLastHit = 0;
    private static boolean musicWasStartedByCombat = false;
    private static boolean wasAlive = true;

    private static final LivingEntity[] pendingTargets = new LivingEntity[10];
    private static final float[] pendingHpBefore = new float[10];
    private static final int[] pendingTicks = new int[10];
    private static int pendingCount = 0;

    public static void tick(Minecraft mc) {
        if (!PlaylistSettings.isCombatMusicEnabled()) return;
        if (mc.player == null) return;

        int hitsRequired = PlaylistSettings.getHitsRequired();
        int resetTicks   = PlaylistSettings.getResetSeconds() * 20;

        Player player = mc.player;
        boolean isAlive = player.isAlive();

        // Смерть игрока — сброс
        if (wasAlive && !isAlive) {
            reset();
            stopCombatMusic();
            pendingCount = 0;
        }
        wasAlive = isAlive;

        // Ожидающие удары
        int remaining = 0;
        for (int i = 0; i < pendingCount; i++) {
            pendingTicks[i]++;
            float currentHp = pendingTargets[i].getHealth();

            if (currentHp < pendingHpBefore[i]) {
                onConfirmedHit(hitsRequired);
            } else if (pendingTicks[i] < PENDING_CHECK_MAX) {
                pendingTargets[remaining] = pendingTargets[i];
                pendingHpBefore[remaining] = pendingHpBefore[i];
                pendingTicks[remaining] = pendingTicks[i];
                remaining++;
            }
        }
        pendingCount = remaining;

        // Таймер сброса
        if (hitCount > 0 || musicWasStartedByCombat) {
            ticksSinceLastHit++;
            if (ticksSinceLastHit >= resetTicks) {
                reset();
                stopCombatMusic();
            }
        }

        // Счётчик на экране
        if (hitCount > 0 && !PlaylistManager.isPlaying()) {
            MusicHUD.showHitCounter(hitCount, hitsRequired);
        }
    }

    public static void registerPendingHit(LivingEntity target) {
        if (pendingCount >= pendingTargets.length) return;
        pendingTargets[pendingCount] = target;
        pendingHpBefore[pendingCount] = target.getHealth();
        pendingTicks[pendingCount] = 0;
        pendingCount++;
    }

    private static void onConfirmedHit(int hitsRequired) {
        hitCount++;
        ticksSinceLastHit = 0;

        if (hitCount >= hitsRequired) {
            if (!PlaylistManager.isPlaying()) {
                PlaylistManager.playNext();
                musicWasStartedByCombat = true;
            }
            hitCount = 0;
            ticksSinceLastHit = 0;
        }
    }

    private static void stopCombatMusic() {
        if (musicWasStartedByCombat && PlaylistManager.isPlaying()) {
            PlaylistManager.stop();
        }
        musicWasStartedByCombat = false;
    }

    private static void reset() {
        hitCount = 0;
        ticksSinceLastHit = 0;
    }
}