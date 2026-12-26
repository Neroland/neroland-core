package za.co.neroland.nerolandcore.client.hologram;

/**
 * How a hologram looks this frame: a tint over the mesh's own colours, and a brighter band that sweeps up through it.
 * Pure; every quad has one brightness, so the band is as fine as the mesh.
 *
 * @param tint      ARGB, multiplied with each quad's colour; the alpha is the hologram's strength
 * @param bandY     height of the band's centre, in the mesh's own units
 * @param bandWidth how far the band reaches above and below its centre; 0 for no band
 * @since 1.38.0
 */
public record HologramStyle(int tint, float bandY, float bandWidth) {

    /** The part of full brightness that a quad outside the band has. */
    static final float OUTSIDE_BAND = 0.72F;

    /** A steady hologram without a band. */
    public static HologramStyle steady(int tint) {
        return new HologramStyle(tint, 0, 0);
    }

    /**
     * A hologram with a band that rises from {@code minY} to {@code maxY} once every {@code periodTicks}. Pass a
     * {@code time} that does not move (0) for a player who asked for less motion.
     */
    public static HologramStyle sweeping(int tint, float minY, float maxY, float time, float periodTicks) {
        float height = Math.max(0, maxY - minY);
        float width = Math.max(0.05F, height * 0.15F);
        float turn = periodTicks > 0 ? time / periodTicks : 0;
        turn -= (float) Math.floor(turn);
        // Starts and ends outside the mesh, so the band never jumps in view.
        return new HologramStyle(tint, minY - width + turn * (height + 2 * width), width);
    }

    /** Brightness of a quad at height {@code y}, 0 to 1. */
    public float brightness(float y) {
        if (this.bandWidth <= 0) {
            return 1;
        }
        float away = Math.abs(y - this.bandY) / this.bandWidth;
        return away >= 1 ? OUTSIDE_BAND : 1 - (1 - OUTSIDE_BAND) * away;
    }
}
