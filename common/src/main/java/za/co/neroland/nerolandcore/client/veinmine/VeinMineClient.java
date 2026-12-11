package za.co.neroland.nerolandcore.client.veinmine;

import net.minecraft.client.Minecraft;

import za.co.neroland.nerolandcore.platform.Services;
import za.co.neroland.nerolandcore.stamina.ClientStamina;
import za.co.neroland.nerolandcore.veinmine.VeinMineKeyPayload;

/**
 * Client tick for vein mining: tells the server when the Vein Mine key goes down or up (only on a change, and
 * only to a server that runs Neroland Core), and forgets the stamina bar on leaving one. Each loader calls {@link #tick()} once per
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
        Object connection = mc.getConnection();
        if (connection != lastConnection) {
            lastConnection = connection;
            sentHeld = false;
            if (connection == null) {
                // Only on leaving: the next server's join value may already have arrived.
                ClientStamina.clear();
            }
        }
        if (connection == null || mc.player == null || ClientStamina.max() < 0.0F) {
            // Nothing is sent until the server has sent a stamina value: a server without Neroland Core never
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

    /** Whether the Vein Mine key is held right now (for the HUD). */
    public static boolean held() {
        return sentHeld;
    }
}
