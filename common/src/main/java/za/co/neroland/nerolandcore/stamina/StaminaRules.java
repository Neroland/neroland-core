package za.co.neroland.nerolandcore.stamina;

/**
 * The pure arithmetic behind {@link Stamina}: how much a pool regains in one tick. No Minecraft types, so it is
 * tested on a plain JVM.
 *
 * @since 1.34.0
 */
public final class StaminaRules {

    private StaminaRules() {
    }

    /**
     * The pool's value after one server tick.
     *
     * @param value          the current value
     * @param max            the pool's size
     * @param ticksSinceUse  ticks since stamina was last spent
     * @param regenDelay     ticks of rest before the pool starts to refill
     * @param regenPerSecond points regained per second once refilling
     */
    public static float regenerate(float value, float max, long ticksSinceUse, int regenDelay, float regenPerSecond) {
        if (max <= 0.0F) {
            return 0.0F;
        }
        float clamped = Math.max(0.0F, Math.min(max, value));
        if (clamped >= max || ticksSinceUse < regenDelay || regenPerSecond <= 0.0F) {
            return clamped;
        }
        return Math.min(max, clamped + regenPerSecond / 20.0F);
    }

    /** Whether {@code cost} can be paid from {@code value}. */
    public static boolean canPay(float value, float cost) {
        return cost <= 0.0F || value + 1.0E-4F >= cost;
    }
}
