package za.co.neroland.nerolandcore.map;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;

/**
 * One body on a system chart (Core 1.27.0): a star, planet, moon or station drawn on a solar-system view,
 * usually standing for a dimension. Part of a {@link MapSystem} returned by {@link MapLayerProvider#system}.
 *
 * <p>Validation: {@code id}, {@code kind} and {@code icon} are non-null and {@code parent} is not the body
 * itself ({@link IllegalArgumentException}). {@code orbit} is clamped to {@code 0..MAX_ORBIT} and
 * {@code size} to {@code 1..MAX_SIZE}. The id's namespace must be the provider's mod id
 * ({@link MapLayerRegistry#system} drops anything else); the parent may belong to another mod.
 *
 * <p><b>Scoping.</b> Public world bodies may be listed for every viewer. {@code visited} is for <b>this</b>
 * viewer only, and a {@link Kind#STATION} follows the normal scoping rule: the viewer's own or one they are a
 * member of, never another player's.
 *
 * @param id        stable body id, namespaced by the providing mod (e.g. {@code nerospace:cindara})
 * @param dimension the dimension it stands for, or {@code null} for a body with none (a star)
 * @param parent    the body it orbits, or {@code null} for a root
 * @param orbit     orbit slot around its parent, {@code 0..MAX_ORBIT}, innermost first
 * @param size      relative drawn size, {@code 1..MAX_SIZE}
 * @param kind      what it is
 * @param icon      icon id resolved by the consumer's atlas
 * @param label     optional label (same privacy rule as {@link MapLabel})
 * @param visited   {@code true} when this viewer has been there
 */
public record MapBody(Identifier id, @Nullable ResourceKey<Level> dimension, @Nullable Identifier parent, int orbit,
        int size, Kind kind, Identifier icon, @Nullable MapLabel label, boolean visited) {

    /** Highest orbit slot. */
    public static final int MAX_ORBIT = 63;
    /** Largest relative size. */
    public static final int MAX_SIZE = 16;

    /** What a body is. */
    public enum Kind {
        /** A star; usually no dimension. */
        STAR,
        /** A planet. */
        PLANET,
        /** A moon. */
        MOON,
        /** A station; scoped like any owned thing. */
        STATION,
        /** Anything else (an asteroid belt, a gate). */
        OTHER
    }

    public MapBody {
        if (id == null || kind == null || icon == null) {
            throw new IllegalArgumentException("A map body needs an id, a kind and an icon");
        }
        if (id.equals(parent)) {
            throw new IllegalArgumentException("A map body cannot orbit itself");
        }
        orbit = Math.max(0, Math.min(MAX_ORBIT, orbit));
        size = Math.max(1, Math.min(MAX_SIZE, size));
    }

    /** The owning mod id: the body id's namespace. */
    public String modId() {
        return id.getNamespace();
    }
}
