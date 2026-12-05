package za.co.neroland.nerolandcore.map;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.link.LinkAlert;

/**
 * A located, transient alert (Core 1.27.0): "this thing needs you, here", such as a stalled duct, a reactor
 * running hot or a breached hull, raised through {@link MapAlerts} so a map consumer can pin it for a while.
 * Unlike {@link LinkAlert} it is never stored: it lives as long as the consumer shows it, at most
 * {@code ttlSeconds}.
 *
 * <p>Validation ({@link IllegalArgumentException}): {@code id} matches {@link MapMarker#ID_PATTERN};
 * {@code moduleId} matches {@link MapCard#ID_PATTERN}; {@code severity} and {@code dimension} are non-null.
 * {@code ttlSeconds} is clamped to {@code MIN_TTL..MAX_TTL}.
 *
 * <p><b>Privacy.</b> The position is the thing's, never a player's. The label follows {@link MapLabel}'s
 * rule.
 *
 * @param id         stable id within the module, so a later raise replaces and a clear removes it
 * @param moduleId   the raising mod's link module id (e.g. {@code nerologistics})
 * @param severity   how urgent it is
 * @param dimension  where the thing is
 * @param x          block x of the thing
 * @param y          block y of the thing
 * @param z          block z of the thing
 * @param icon       icon id, or {@code null} for the consumer's default for the severity
 * @param label      optional label
 * @param ttlSeconds how long a consumer may show it, in seconds
 */
public record MapAlert(String id, String moduleId, LinkAlert.Severity severity, ResourceKey<Level> dimension, int x,
        int y, int z, @Nullable Identifier icon, @Nullable MapLabel label, int ttlSeconds) {

    /** Shortest time to live, in seconds. */
    public static final int MIN_TTL = 5;
    /** Longest time to live, in seconds. */
    public static final int MAX_TTL = 600;

    public MapAlert {
        if (id == null || !MapMarker.ID.matcher(id).matches()) {
            throw new IllegalArgumentException("A map alert id must match " + MapMarker.ID_PATTERN);
        }
        if (moduleId == null || !MapCard.ID.matcher(moduleId).matches()) {
            throw new IllegalArgumentException("A map alert module id must match " + MapCard.ID_PATTERN);
        }
        if (severity == null || dimension == null) {
            throw new IllegalArgumentException("A map alert needs a severity and a dimension");
        }
        ttlSeconds = Math.max(MIN_TTL, Math.min(MAX_TTL, ttlSeconds));
    }

    /** An alert at {@code pos} with no icon or label. */
    public static MapAlert of(String id, String moduleId, LinkAlert.Severity severity, ResourceKey<Level> dimension,
            BlockPos pos, int ttlSeconds) {
        return new MapAlert(id, moduleId, severity, dimension, pos.getX(), pos.getY(), pos.getZ(), null, null,
                ttlSeconds);
    }

    /** A copy with {@code newLabel}. */
    public MapAlert withLabel(@Nullable MapLabel newLabel) {
        return new MapAlert(id, moduleId, severity, dimension, x, y, z, icon, newLabel, ttlSeconds);
    }

    /** A copy with {@code newIcon}. */
    public MapAlert withIcon(@Nullable Identifier newIcon) {
        return new MapAlert(id, moduleId, severity, dimension, x, y, z, newIcon, label, ttlSeconds);
    }
}
