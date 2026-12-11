package za.co.neroland.nerolandcore.stamina;

/**
 * The local player's stamina as the server last sent it. Plain fields and no client classes, so the clientbound
 * handler that fills it is safe to declare from common code. Read by the stamina bar on the HUD.
 *
 * @since 1.34.0
 */
public final class ClientStamina {

    private static volatile float value = -1.0F;
    private static volatile float max = -1.0F;

    private ClientStamina() {
    }

    static void accept(StaminaSyncPayload payload) {
        value = payload.tenths() / 10.0F;
        max = payload.maxTenths() / 10.0F;
    }

    /** Forget the values (leaving a world). */
    public static void clear() {
        value = -1.0F;
        max = -1.0F;
    }

    /** The current value, or {@code -1} before the server has sent one. */
    public static float value() {
        return value;
    }

    /** The pool's size, or {@code -1} before the server has sent one. */
    public static float max() {
        return max;
    }

    /** The fill fraction 0..1, or 1 when nothing is known. */
    public static float fraction() {
        float m = max;
        return m <= 0.0F ? 1.0F : Math.max(0.0F, Math.min(1.0F, value / m));
    }
}
