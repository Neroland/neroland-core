package za.co.neroland.nerolandcore;

import net.minecraft.server.MinecraftServer;

import za.co.neroland.nerolandcore.data.RetentionSchedule;
import za.co.neroland.nerolandcore.veinmine.VeinMining;

/**
 * Core's one end-of-server-tick hook, called by each loader's server tick event: the retention schedule, then running
 * veins.
 *
 * @since 1.34.0
 */
public final class CoreServerTick {

    private CoreServerTick() {
    }

    public static void onServerTick(MinecraftServer server) {
        RetentionSchedule.onServerTick(server);
        if (server == null) {
            return;
        }
        VeinMining.tick(server);
    }
}
