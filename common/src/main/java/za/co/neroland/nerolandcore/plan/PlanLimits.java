package za.co.neroland.nerolandcore.plan;

/**
 * How large a {@link Plan} a mod works with. Nothing larger than {@link #LARGEST} can be read or written at all.
 *
 * @param width  the most blocks from west to east, and from north to south
 * @param height the most blocks from bottom to top
 * @param blocks the most blocks in it, air not counted
 */
public record PlanLimits(int width, int height, int blocks) {

    /** The most any plan may hold: 48 blocks each way. */
    public static final PlanLimits LARGEST = new PlanLimits(48, 48, 48 * 48 * 48);
    /** A room: 32 by 32 on the ground, 16 high, 1,024 blocks. */
    public static final PlanLimits ROOM = new PlanLimits(32, 16, 1024);

    public PlanLimits {
        width = Math.max(1, Math.min(48, width));
        height = Math.max(1, Math.min(48, height));
        blocks = Math.max(1, Math.min(48 * 48 * 48, blocks));
    }

    public boolean fits(int sizeX, int sizeY, int sizeZ) {
        return sizeX >= 1 && sizeX <= width && sizeZ >= 1 && sizeZ <= width && sizeY >= 1 && sizeY <= height;
    }
}
