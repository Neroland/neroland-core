package za.co.neroland.nerolandcore.client.veinmine;

import net.minecraft.client.Minecraft;

import za.co.neroland.nerolandcore.platform.Services;
import za.co.neroland.nerolandcore.veinmine.VeinMineKeyPayload;
import za.co.neroland.nerolandcore.veinmine.VeinMineSession;
import za.co.neroland.nerolandcore.telemetry.pack.PackReports;

/**
 * Client tick for vein mining: tells the server when the Vein Mine key goes down or up (only on a change, and
 * only to a server that runs Neroland Core). Each loader calls {@link #tick()} once per
 * client tick. Client only.
 *
 * @since 1.34.0
 */
public final class VeinMineClient {

    private static boolean sentHeld;
    private static Object lastConnection;

    private VeinMineClient() {
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            PackReports.joinedWorld(); // also on a server without Neroland Core
        }
        Object connection = mc.getConnection();
        if (connection != lastConnection) {
            lastConnection = connection;
            sentHeld = false;
            if (connection == null) {
                // Only on leaving: the next server's config sync may already have arrived.
                VeinMineSession.clear();
            }
        }
        if (connection == null || mc.player == null || !VeinMineSession.coreServer()) {
            // Nothing is sent until the server has sent Core's config sync: a server without Neroland Core never
            // does, and has no channel for the key.
            return;
        }
        //? if <26.2 {
        /*boolean noScreen = mc.screen == null;
        *///?} else {
        boolean noScreen = mc.gui.screen() == null;
        //?}
        boolean held = noScreen && VeinMineKeys.VEIN_MINE.isDown();
        if (held != sentHeld) {
            sentHeld = held;
            Services.NETWORK.sendToServer(new VeinMineKeyPayload(held));
        }
    }
}
