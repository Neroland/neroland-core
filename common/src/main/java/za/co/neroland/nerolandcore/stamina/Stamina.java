package za.co.neroland.nerolandcore.stamina;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import za.co.neroland.nerolandcore.config.CoreConfig;
import za.co.neroland.nerolandcore.network.PlayerSends;

/**
 * Every player's stamina pool: one number per online player, spent by Core's vein mining and open to any Nero
 * mod that wants an effort cost. The pool refills after {@code staminaRegenDelayTicks} of rest at
 * {@code staminaRegenPerSecond}; its size is {@code staminaMax}. The player sees it as a small bar beside the
 * hotbar while it is not full.
 *
 * <p>Server thread only. <b>Privacy (POPIA/GDPR):</b> held in memory only, never saved, exported or logged, and
 * dropped when the player leaves or is erased.
 *
 * @since 1.34.0
 */
public final class Stamina {

    /** Ticks between two sends of a changing value to its player. */
    private static final int SYNC_INTERVAL = 4;

    private static final Map<UUID, Pool> POOLS = new HashMap<>();
    private static long tick;

    private Stamina() {
    }

    private static final class Pool {
        float value;
        long lastSpent = Long.MIN_VALUE / 2;
        int sentTenths = -1;
        int sentMaxTenths = -1;
        long lastSync = Long.MIN_VALUE / 2;

        Pool(float value) {
            this.value = value;
        }
    }

    /** The size of every player's pool. */
    public static float max() {
        return CoreConfig.STAMINA_MAX.get();
    }

    /** {@code player}'s current stamina (a full pool for a player not seen yet). */
    public static float get(ServerPlayer player) {
        return pool(player).value;
    }

    /** Whether {@code player} has at least {@code amount} stamina. */
    public static boolean has(ServerPlayer player, float amount) {
        return StaminaRules.canPay(pool(player).value, amount);
    }

    /**
     * Spends {@code amount} of {@code player}'s stamina if they have it all, and restarts the rest delay.
     *
     * @return {@code true} if it was spent, {@code false} (nothing changed) if they had too little
     */
    public static boolean trySpend(ServerPlayer player, float amount) {
        Pool pool = pool(player);
        if (!StaminaRules.canPay(pool.value, amount)) {
            return false;
        }
        pool.value = Math.max(0.0F, pool.value - Math.max(0.0F, amount));
        pool.lastSpent = tick;
        return true;
    }

    /** Keeps {@code player}'s pool from refilling this tick, as if they had just spent stamina. */
    public static void exert(ServerPlayer player) {
        pool(player).lastSpent = tick;
    }

    /** Sends {@code player} their pool now (on joining), which also tells the client this server runs Core. */
    public static void onJoin(ServerPlayer player) {
        Pool pool = pool(player);
        pool.sentTenths = -1;
        pool.lastSync = Long.MIN_VALUE / 2;
        sync(player, pool, max());
    }

    /** Drops a player's pool (they left, or their data was erased). */
    public static void forget(UUID player) {
        POOLS.remove(player);
    }

    /** End-of-server-tick: refill resting pools, send changed values, drop players who left. */
    public static void tick(MinecraftServer server) {
        tick++;
        if (POOLS.isEmpty()) {
            return;
        }
        float max = max();
        int delay = CoreConfig.STAMINA_REGEN_DELAY_TICKS.get();
        float regen = CoreConfig.STAMINA_REGEN_PER_SECOND.get().floatValue();
        Iterator<Map.Entry<UUID, Pool>> it = POOLS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Pool> entry = it.next();
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            if (player == null) {
                it.remove();
                continue;
            }
            Pool pool = entry.getValue();
            pool.value = StaminaRules.regenerate(pool.value, max, tick - pool.lastSpent, delay, regen);
            sync(player, pool, max);
        }
    }

    private static void sync(ServerPlayer player, Pool pool, float max) {
        int tenths = Math.round(pool.value * 10.0F);
        int maxTenths = Math.round(max * 10.0F);
        if (tenths == pool.sentTenths && maxTenths == pool.sentMaxTenths) {
            return;
        }
        boolean settled = tenths >= maxTenths || tenths == 0;
        if (!settled && tick - pool.lastSync < SYNC_INTERVAL) {
            return;
        }
        pool.sentTenths = tenths;
        pool.sentMaxTenths = maxTenths;
        pool.lastSync = tick;
        PlayerSends.send(player, new StaminaSyncPayload(tenths, maxTenths));
    }

    private static Pool pool(ServerPlayer player) {
        return POOLS.computeIfAbsent(player.getUUID(), id -> new Pool(max()));
    }

    /** Called from {@link za.co.neroland.nerolandcore.network.CoreNetwork#init()}. */
    public static void registerPayloads() {
        za.co.neroland.nerolandcore.network.CoreNetwork.clientbound(StaminaSyncPayload.TYPE,
                StaminaSyncPayload.STREAM_CODEC, ClientStamina::accept);
    }
}
