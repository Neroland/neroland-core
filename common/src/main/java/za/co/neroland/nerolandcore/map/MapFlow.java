package za.co.neroland.nerolandcore.map;

/**
 * The state of something that moves along a {@link MapLine} or a {@link MapBodyLink} (Core 1.27.0): a
 * logistics duct, a power line, a cargo route. A consumer may animate a flowing line and dim an idle one.
 * It describes the thing, never who uses it.
 */
public enum MapFlow {

    /** Goods, power or traffic are moving now. */
    FLOWING,

    /** Nothing is moving, and nothing is wrong. */
    IDLE,

    /** Something should move but cannot (blocked, unpowered, out of fuel). */
    STALLED
}
