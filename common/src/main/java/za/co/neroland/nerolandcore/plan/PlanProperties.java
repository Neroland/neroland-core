package za.co.neroland.nerolandcore.plan;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Which block state properties a plan writes down. The way a block looks or joins is kept; water, light, growth,
 * power, and whether something is open are not, because they settle by themselves or would give something away. A mod
 * adds the names of its own looks and colours with {@link #keep}. Plain Java.
 */
public final class PlanProperties {

    private static final Set<String> KEPT = Set.of("facing", "axis", "half", "shape", "type", "face", "orientation",
            "north", "east", "south", "west", "up", "down", "delay", "mode", "rotation", "hinge", "hanging",
            "attachment", "vertical_direction", "candles", "pickles", "layers", "flower_amount", "segment_amount");
    /** The way a block stands: the player has to have built it the same way round for it to count. */
    private static final Set<String> STANDS = Set.of("facing", "axis", "half", "type", "face", "orientation", "hinge",
            "hanging", "attachment", "vertical_direction", "rotation");
    /** How many of its item a block with this property is made of. */
    private static final Set<String> COUNTS = Set.of("candles", "pickles", "layers", "flower_amount",
            "segment_amount");

    private static final Map<String, Set<String>> OWN = new ConcurrentHashMap<>();

    private PlanProperties() {
    }

    /**
     * Keeps these properties of the blocks of {@code namespace}. Call it at init, with your own mod id. Only name what
     * costs a player nothing to change: a property that stands for goods or fuel would be copied for free.
     */
    public static void keep(String namespace, String... properties) {
        OWN.merge(namespace, Set.of(properties), (a, b) -> {
            java.util.HashSet<String> both = new java.util.HashSet<>(a);
            both.addAll(b);
            return Set.copyOf(both);
        });
    }

    public static boolean kept(String namespace, String property) {
        return KEPT.contains(property) || own(namespace, property);
    }

    /** Whether the mod of {@code namespace} asked for this property itself: a look or a colour. */
    public static boolean own(String namespace, String property) {
        return OWN.getOrDefault(namespace, Set.of()).contains(property);
    }

    public static boolean stands(String property) {
        return STANDS.contains(property);
    }

    public static boolean counts(String property) {
        return COUNTS.contains(property);
    }
}
