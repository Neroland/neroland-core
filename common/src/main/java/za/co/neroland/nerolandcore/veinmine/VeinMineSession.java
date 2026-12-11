package za.co.neroland.nerolandcore.veinmine;

/**
 * Client-side flag: whether the server this client is connected to runs Neroland Core, learnt from Core's config
 * sync on join. The Vein Mine key is only sent to such a server, since another has no channel for it. Memory only.
 *
 * @since 1.34.0
 */
public final class VeinMineSession {

    private static volatile boolean coreServer;

    private VeinMineSession() {
    }

    /** Called when the server's config sync arrives. */
    public static void markCoreServer() {
        coreServer = true;
    }

    /** Called on leaving a server. */
    public static void clear() {
        coreServer = false;
    }

    public static boolean coreServer() {
        return coreServer;
    }
}
