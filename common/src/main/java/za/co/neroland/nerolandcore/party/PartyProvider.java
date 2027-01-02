package za.co.neroland.nerolandcore.party;

import java.util.Set;
import java.util.UUID;

import net.minecraft.server.MinecraftServer;

/**
 * The mod that keeps parties. Register it with {@link Parties#setProvider}.
 *
 * @since 1.46.0
 */
@FunctionalInterface
public interface PartyProvider {

    /**
     * The other members of this player's party, online or not and without the player. Empty when they are in no party.
     * Asked on the server thread, and often: answer from memory.
     */
    Set<UUID> membersOf(MinecraftServer server, UUID player);
}
