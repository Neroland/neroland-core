package za.co.neroland.nerolandcore.veinmine;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.LongPredicate;

/**
 * Finds a vein: the blocks touching {@code origin} (faces, edges and corners) that {@code matches} accepts, nearest
 * first, breadth first. Positions are packed longs ({@code BlockPos.asLong}) and the predicate does the world
 * reads, so the walk itself is pure and tested on a plain JVM.
 *
 * @since 1.34.0
 */
public final class VeinScan {

    /** Never look at more positions than this for one vein, however large it may grow. */
    static final int MAX_VISITED = 8192;

    private static final int PACKED_X_LENGTH = 26;
    private static final int PACKED_Z_LENGTH = 26;
    private static final int PACKED_Y_LENGTH = 12;
    private static final long X_MASK = (1L << PACKED_X_LENGTH) - 1L;
    private static final long Y_MASK = (1L << PACKED_Y_LENGTH) - 1L;
    private static final long Z_MASK = (1L << PACKED_Z_LENGTH) - 1L;
    private static final int Z_OFFSET = PACKED_Y_LENGTH;
    private static final int X_OFFSET = PACKED_Y_LENGTH + PACKED_Z_LENGTH;

    private VeinScan() {
    }

    /**
     * The vein's other blocks, nearest first, at most {@code limit} of them ({@code origin} itself is not in the
     * list).
     */
    public static List<Long> scan(long origin, int limit, LongPredicate matches) {
        List<Long> found = new ArrayList<>();
        if (limit <= 0) {
            return found;
        }
        Set<Long> seen = new HashSet<>();
        ArrayDeque<Long> queue = new ArrayDeque<>();
        seen.add(origin);
        queue.add(origin);
        while (!queue.isEmpty() && found.size() < limit && seen.size() < MAX_VISITED) {
            long at = queue.poll();
            int x = x(at);
            int y = y(at);
            int z = z(at);
            for (int dx = -1; dx <= 1 && found.size() < limit; dx++) {
                for (int dy = -1; dy <= 1 && found.size() < limit; dy++) {
                    for (int dz = -1; dz <= 1 && found.size() < limit; dz++) {
                        if (dx == 0 && dy == 0 && dz == 0) {
                            continue;
                        }
                        long next = pack(x + dx, y + dy, z + dz);
                        if (!seen.add(next)) {
                            continue;
                        }
                        if (matches.test(next)) {
                            found.add(next);
                            queue.add(next);
                        }
                    }
                }
            }
        }
        return found;
    }

    /** Same packing as {@code BlockPos.asLong}. */
    public static long pack(int x, int y, int z) {
        long packed = 0L;
        packed |= ((long) x & X_MASK) << X_OFFSET;
        packed |= ((long) y & Y_MASK);
        packed |= ((long) z & Z_MASK) << Z_OFFSET;
        return packed;
    }

    static int x(long packed) {
        return (int) (packed << (64 - X_OFFSET - PACKED_X_LENGTH) >> (64 - PACKED_X_LENGTH));
    }

    static int y(long packed) {
        return (int) (packed << (64 - PACKED_Y_LENGTH) >> (64 - PACKED_Y_LENGTH));
    }

    static int z(long packed) {
        return (int) (packed << (64 - Z_OFFSET - PACKED_Z_LENGTH) >> (64 - PACKED_Z_LENGTH));
    }
}
