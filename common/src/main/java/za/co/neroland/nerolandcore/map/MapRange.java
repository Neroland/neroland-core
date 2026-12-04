package za.co.neroland.nerolandcore.map;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;

/**
 * How far this viewer can still travel (Core 1.27.0), for example on remaining oxygen, suit battery or fuel.
 * Returned by {@link MapLayerProvider#ranges} for the viewer themselves only; {@link MapLayerRegistry#ranges}
 * returns nothing for an offline viewer, drops ranges whose id namespace is not the provider's mod id or
 * whose dimension is not the viewer's current dimension, and keeps at most {@link #MAX_PER_PROVIDER}.
 *
 * <p>{@code reachBlocks} is the <b>total</b> remaining travel distance, so a consumer that draws a
 * there-and-back ring draws it at half the reach. {@code warnBlocks} is where the consumer starts warning.
 * Both are data-derived and clamped: reach to {@code 0..MAX_REACH}, warn to {@code 0..reach}.
 *
 * <p>{@code safePoints} are places the viewer can top up (an oxygen station, a charger). Only list places
 * the viewer is already entitled to see under the {@link MapLayerProvider scoping rule}: their own or a
 * member's, public ones, or ones they have discovered; never another player's. Null entries and anything
 * beyond {@link #MAX_SAFE_POINTS} are dropped.
 *
 * <p><b>Privacy.</b> A range is centred on the viewer and only ever goes to that viewer. It holds no player
 * id or position: the consumer centres it on the viewer it asked for.
 *
 * @param id          stable range id, namespaced by the providing mod (e.g. {@code nerospace:oxygen})
 * @param dimension   the dimension the range applies to
 * @param reachBlocks total remaining travel distance, in blocks
 * @param warnBlocks  the remaining distance at which the consumer warns, in blocks
 * @param icon        icon id resolved by the consumer's atlas
 * @param label       optional label (same privacy rule as {@link MapLabel})
 * @param argb        ring colour, or {@code 0} for the consumer's default
 * @param safePoints  up to {@link #MAX_SAFE_POINTS} places to top up
 */
public record MapRange(Identifier id, ResourceKey<Level> dimension, int reachBlocks, int warnBlocks,
        Identifier icon, @Nullable MapLabel label, int argb, List<SafePoint> safePoints) {

    /** Longest reach, in blocks. */
    public static final int MAX_REACH = 4_096;
    /** Most safe points on one range; extras are dropped. */
    public static final int MAX_SAFE_POINTS = 8;
    /** Most ranges one provider returns per viewer. */
    public static final int MAX_PER_PROVIDER = 4;

    /**
     * A place the viewer can top up, in block coordinates.
     *
     * @param x block x
     * @param z block z
     */
    public record SafePoint(int x, int z) {
    }

    public MapRange {
        if (id == null || dimension == null || icon == null) {
            throw new IllegalArgumentException("A map range needs an id, a dimension and an icon");
        }
        reachBlocks = Math.max(0, Math.min(MAX_REACH, reachBlocks));
        warnBlocks = Math.max(0, Math.min(reachBlocks, warnBlocks));
        List<SafePoint> clean = new ArrayList<>();
        if (safePoints != null) {
            for (SafePoint point : safePoints) {
                if (point != null && clean.size() < MAX_SAFE_POINTS) {
                    clean.add(point);
                }
            }
        }
        safePoints = List.copyOf(clean);
    }

    /** A range with no label, default colour and no safe points. */
    public static MapRange of(Identifier id, ResourceKey<Level> dimension, int reachBlocks, int warnBlocks,
            Identifier icon) {
        return new MapRange(id, dimension, reachBlocks, warnBlocks, icon, null, 0, List.of());
    }

    /** The owning mod id: the range id's namespace. */
    public String modId() {
        return id.getNamespace();
    }

    /** A copy with {@code newLabel}. */
    public MapRange withLabel(@Nullable MapLabel newLabel) {
        return new MapRange(id, dimension, reachBlocks, warnBlocks, icon, newLabel, argb, safePoints);
    }

    /** A copy with another colour. */
    public MapRange withArgb(int newArgb) {
        return new MapRange(id, dimension, reachBlocks, warnBlocks, icon, label, newArgb, safePoints);
    }

    /** A copy with other safe points. */
    public MapRange withSafePoints(List<SafePoint> newSafePoints) {
        return new MapRange(id, dimension, reachBlocks, warnBlocks, icon, label, argb, newSafePoints);
    }
}
