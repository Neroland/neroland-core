package za.co.neroland.nerolandcore.wood;

/**
 * How fast living wood burns: the numbers of vanilla planks.
 *
 * <p>Fabric takes them through its own registry of flammable blocks. Forge and NeoForge ask the block itself, through
 * methods they add to every block: {@code getFlammability} and {@code getFireSpreadSpeed}, which NeoForge renamed to
 * {@code getBurnOdds} and {@code getIgniteOdds} in Minecraft 26.4. Shared code is compiled without those loaders, so the
 * living wood blocks declare all four without {@code @Override}. Keep their names and parameters exactly as they are.
 */
public final class WoodFire {

    /** How easily a flame beside the block spreads to it. */
    public static final int IGNITE = 5;

    /** How easily the block burns away. */
    public static final int BURN = 20;

    private WoodFire() {
    }
}
