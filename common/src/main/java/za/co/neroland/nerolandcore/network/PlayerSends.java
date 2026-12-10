package za.co.neroland.nerolandcore.network;

import java.util.function.Consumer;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

import za.co.neroland.nerolandcore.NerolandCoreCommon;
import za.co.neroland.nerolandcore.platform.Services;

/**
 * Server-to-player sends that never let one player break the caller.
 *
 * <p>The server's player list can hold players with no network connection behind them: fake players and
 * AI companions that some mods add. Sending a packet to one of them can throw inside the loader's
 * networking. Every Core send to a player goes through here, so such a player is skipped and the
 * caller (a gate change, a config reload, a join sync) carries on for everyone else.
 *
 * <p>Nothing that identifies a player is logged: only the payload class and a count, at debug level.
 */
public final class PlayerSends {

    private PlayerSends() {
    }

    /**
     * Sends {@code payload} to {@code player} through the loader seam.
     *
     * @return {@code true} if the send went through, {@code false} if it was skipped
     */
    public static boolean send(ServerPlayer player, CustomPacketPayload payload) {
        if (player == null || payload == null) {
            return false;
        }
        try {
            Services.NETWORK.sendToPlayer(player, payload);
            return true;
        } catch (RuntimeException e) {
            NerolandCoreCommon.LOGGER.debug("[Neroland Core] skipped a send of {} to a player without a usable connection ({})",
                    payload.getClass().getSimpleName(), e.getClass().getSimpleName());
            return false;
        }
    }

    /**
     * Runs {@code send} for every player, carrying on past any player whose send throws.
     *
     * @return how many players were skipped because their send threw
     */
    public static <P> int forEach(Iterable<? extends P> players, Consumer<? super P> send) {
        int skipped = 0;
        for (P player : players) {
            try {
                send.accept(player);
            } catch (RuntimeException e) {
                skipped++;
            }
        }
        if (skipped > 0) {
            NerolandCoreCommon.LOGGER.debug("[Neroland Core] skipped {} player(s) without a usable connection", skipped);
        }
        return skipped;
    }
}
