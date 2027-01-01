package za.co.neroland.nerolandcore.plan;

/**
 * Where a {@link Plan} stands in the world and which way it is turned. Plain Java. Directions are Minecraft's 2D
 * numbers: 0 south, 1 west, 2 north, 3 east.
 *
 * @param turns   quarter turns clockwise, seen from above
 * @param originX the lowest world x it covers
 * @param width   its size from west to east once turned
 * @param depth   its size from north to south once turned
 */
public record Placement(int turns, int originX, int originY, int originZ, int width, int height, int depth) {

    /** Turned by {@code turns}, with its lowest corner at the origin given. */
    public static Placement at(Plan plan, int originX, int originY, int originZ, int turns) {
        int turned = Math.floorMod(turns, 4);
        boolean across = (turned & 1) == 1;
        return new Placement(turned, originX, originY, originZ, across ? plan.sizeZ() : plan.sizeX(), plan.sizeY(),
                across ? plan.sizeX() : plan.sizeZ());
    }

    /**
     * In front of somebody who stands or clicks at a block and looks {@code towards}: the plan's front looks back at
     * them, its nearest row begins at that block, and it lies evenly to both sides.
     *
     * @param extra quarter turns the player added
     */
    public static Placement ahead(Plan plan, int x, int y, int z, int towards, int extra) {
        Placement size = at(plan, 0, 0, 0, towards + 2 - plan.front() + extra);
        int look = Math.floorMod(towards, 4);
        int originX = switch (look) {
            case 1 -> x - size.width + 1;
            case 3 -> x;
            default -> x - (size.width - 1) / 2;
        };
        int originZ = switch (look) {
            case 0 -> z;
            case 2 -> z - size.depth + 1;
            default -> z - (size.depth - 1) / 2;
        };
        return size.moved(originX, y, originZ);
    }

    public Placement moved(int byX, int byY, int byZ) {
        return new Placement(turns, originX + byX, originY + byY, originZ + byZ, width, height, depth);
    }

    /** The world x of the plan's column ({@code x}, {@code z}). */
    public int worldX(int x, int z) {
        return originX + switch (turns) {
            case 1 -> width - 1 - z;
            case 2 -> width - 1 - x;
            case 3 -> z;
            default -> x;
        };
    }

    /** The world z of the plan's column ({@code x}, {@code z}). */
    public int worldZ(int x, int z) {
        return originZ + switch (turns) {
            case 1 -> x;
            case 2 -> depth - 1 - z;
            case 3 -> depth - 1 - x;
            default -> z;
        };
    }

    public int worldY(int y) {
        return originY + y;
    }

    public boolean contains(int x, int y, int z) {
        return x >= originX && x < originX + width && y >= originY && y < originY + height
                && z >= originZ && z < originZ + depth;
    }

    /** The plan's front once turned. */
    public int front(Plan plan) {
        return (plan.front() + turns) & 3;
    }
}
