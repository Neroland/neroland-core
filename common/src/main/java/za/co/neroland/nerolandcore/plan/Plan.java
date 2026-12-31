package za.co.neroland.nerolandcore.plan;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * A drawing of a piece of building: its blocks and nothing else. It never holds what a block contains, who owns it,
 * who drew it or where it stood. Plain Java, so its rules are tested without the game.
 *
 * @param name   what the player called it, see {@link #cleanName}
 * @param front  the side seen from the front: 0 south, 1 west, 2 north, 3 east (Minecraft's 2D direction numbers)
 * @param blocks the different blocks in it, as {@code id[property=value,...]}
 * @param cells  where they are, ordered by y, then z, then x
 * @param extra  a few words for the mod that made it, such as a purpose or a level. They travel in a share code, so a
 *               stranger may have written them: check them like any other input, and never put a player in them
 */
public record Plan(String name, int sizeX, int sizeY, int sizeZ, int front, List<String> blocks, List<Cell> cells,
        Map<String, String> extra) {

    public static final int MAX_NAME = 32;
    /** The most different blocks in one plan. */
    public static final int MAX_KINDS = 512;
    public static final int MAX_BLOCK_TEXT = 256;
    public static final int MAX_EXTRA = 16;
    public static final int MAX_EXTRA_KEY = 64;
    public static final int MAX_EXTRA_VALUE = 256;

    /**
     * One block.
     *
     * @param block its number in {@link Plan#blocks}
     */
    public record Cell(int x, int y, int z, int block) {
    }

    public Plan {
        name = cleanName(name);
        blocks = List.copyOf(blocks);
        cells = List.copyOf(cells);
        extra = Map.copyOf(extra);
    }

    public Plan withName(String newName) {
        return new Plan(newName, sizeX, sizeY, sizeZ, front, blocks, cells, extra);
    }

    public Plan withFront(int newFront) {
        return new Plan(name, sizeX, sizeY, sizeZ, Math.floorMod(newFront, 4), blocks, cells, extra);
    }

    public Plan withExtra(Map<String, String> newExtra) {
        return new Plan(name, sizeX, sizeY, sizeZ, front, blocks, cells, newExtra);
    }

    public String blockAt(Cell cell) {
        return blocks.get(cell.block);
    }

    /** What is wrong with it for a mod that allows {@code limits}; null when nothing is. */
    public PlanProblem check(PlanLimits limits) {
        if (cells.isEmpty()) {
            return PlanProblem.EMPTY;
        }
        if (!limits.fits(sizeX, sizeY, sizeZ)) {
            return PlanProblem.TOO_LARGE;
        }
        if (cells.size() > limits.blocks()) {
            return PlanProblem.TOO_MANY_BLOCKS;
        }
        if (blocks.size() > MAX_KINDS) {
            return PlanProblem.TOO_MANY_KINDS;
        }
        if (front < 0 || front > 3 || extra.size() > MAX_EXTRA) {
            return PlanProblem.DAMAGED;
        }
        for (String block : blocks) {
            if (block.isEmpty() || block.length() > MAX_BLOCK_TEXT) {
                return PlanProblem.DAMAGED;
            }
        }
        for (Map.Entry<String, String> entry : extra.entrySet()) {
            if (entry.getKey().length() > MAX_EXTRA_KEY || entry.getValue().length() > MAX_EXTRA_VALUE) {
                return PlanProblem.DAMAGED;
            }
        }
        int last = -1;
        for (Cell cell : cells) {
            if (cell.x < 0 || cell.x >= sizeX || cell.y < 0 || cell.y >= sizeY || cell.z < 0 || cell.z >= sizeZ
                    || cell.block < 0 || cell.block >= blocks.size()) {
                return PlanProblem.DAMAGED;
            }
            int index = (cell.y * sizeZ + cell.z) * sizeX + cell.x;
            if (index <= last) {
                return PlanProblem.DAMAGED; // out of order, or two blocks in one place
            }
            last = index;
        }
        return null;
    }

    /** Printable text of at most {@link #MAX_NAME} characters, without colour codes. */
    public static String cleanName(String raw) {
        StringBuilder out = new StringBuilder();
        if (raw != null) {
            raw.strip().codePoints().filter(c -> c != 0xA7 && !Character.isISOControl(c) && Character.isDefined(c)
                    && Character.getType(c) != Character.FORMAT && Character.getType(c) != Character.SURROGATE)
                    .limit(MAX_NAME).forEach(out::appendCodePoint);
        }
        while (out.length() > MAX_NAME) {
            out.setLength(out.offsetByCodePoints(out.length(), -1));
        }
        return out.toString().strip();
    }

    /** Collects a drawing block by block, sharing equal blocks. Cells may come in any order; a later one wins. */
    public static final class Builder {

        private final Map<String, Integer> kinds = new HashMap<>();
        private final List<String> blocks = new ArrayList<>();
        private final TreeMap<Long, Cell> cells = new TreeMap<>();

        /** Coordinates may start anywhere from 0 to 65,535; {@link #build} cuts the plan to what is in it. */
        public Builder add(int x, int y, int z, String block) {
            int kind = kinds.computeIfAbsent(block, text -> {
                blocks.add(text);
                return blocks.size() - 1;
            });
            cells.put((long) y << 32 | (long) z << 16 | x, new Cell(x, y, z, kind));
            return this;
        }

        public int size() {
            return cells.size();
        }

        /** The drawing, cut to the blocks that are in it, or why it is none. */
        public PlanResult build(int front, PlanLimits limits) {
            if (cells.isEmpty()) {
                return PlanResult.none(PlanProblem.EMPTY);
            }
            int x0 = cells.values().stream().mapToInt(Cell::x).min().orElse(0);
            int y0 = cells.values().stream().mapToInt(Cell::y).min().orElse(0);
            int z0 = cells.values().stream().mapToInt(Cell::z).min().orElse(0);
            int x1 = cells.values().stream().mapToInt(Cell::x).max().orElse(0);
            int y1 = cells.values().stream().mapToInt(Cell::y).max().orElse(0);
            int z1 = cells.values().stream().mapToInt(Cell::z).max().orElse(0);
            List<Cell> moved = cells.values().stream()
                    .map(c -> new Cell(c.x - x0, c.y - y0, c.z - z0, c.block)).toList();
            Plan made = new Plan("", x1 - x0 + 1, y1 - y0 + 1, z1 - z0 + 1, Math.floorMod(front, 4), blocks, moved,
                    Map.of());
            PlanProblem problem = made.check(limits);
            return problem == null ? PlanResult.of(made, 0) : PlanResult.none(problem);
        }
    }
}
