package za.co.neroland.nerolandcore.veinmine;

/**
 * The pure numbers of vein mining: levels from XP, and how big, fast and costly a vein is at a level. Values
 * between level 1 and the highest level grow evenly. No Minecraft types, so it is tested on a plain JVM.
 *
 * <p>XP for level {@code n} to {@code n + 1} is {@code xpPerLevel * n}, so reaching level {@code L} takes
 * {@code xpPerLevel * L * (L - 1) / 2} XP in all (8,700 for level 30 with the defaults).
 *
 * @since 1.34.0
 */
public final class VeinRules {

    private VeinRules() {
    }

    /** Total XP needed to reach {@code level} from level 1. */
    public static long xpToReach(int level, int xpPerLevel) {
        long l = Math.max(1, level);
        return (long) Math.max(1, xpPerLevel) * l * (l - 1) / 2L;
    }

    /** The level {@code xp} total XP gives, capped at {@code maxLevel}. */
    public static int levelFor(long xp, int xpPerLevel, int maxLevel) {
        int level = 1;
        while (level < maxLevel && xp >= xpToReach(level + 1, xpPerLevel)) {
            level++;
        }
        return level;
    }

    /** Where {@code level} sits between level 1 (0) and {@code maxLevel} (1). */
    static double progress(int level, int maxLevel) {
        if (maxLevel <= 1) {
            return 1.0D;
        }
        int clamped = Math.max(1, Math.min(maxLevel, level));
        return (clamped - 1) / (double) (maxLevel - 1);
    }

    /** Most blocks one vein breaks at {@code level}, the first block included (at least 2). */
    public static int maxBlocks(int level, int maxLevel, int atFirst, int atMax) {
        return Math.max(2, (int) Math.round(atFirst + (atMax - atFirst) * progress(level, maxLevel)));
    }

    /** Ticks between two blocks of a vein at {@code level} (at least 1). */
    public static int ticksPerBlock(int level, int maxLevel, int atFirst, int atMax) {
        return Math.max(1, (int) Math.round(atFirst + (atMax - atFirst) * progress(level, maxLevel)));
    }

    /** Food exhaustion one extra block costs at {@code level} (never negative; 4 exhaustion = 1 hunger point). */
    public static float hungerCost(int level, int maxLevel, double atFirst, double atMax) {
        return (float) Math.max(0.0D, atFirst + (atMax - atFirst) * progress(level, maxLevel));
    }
}
