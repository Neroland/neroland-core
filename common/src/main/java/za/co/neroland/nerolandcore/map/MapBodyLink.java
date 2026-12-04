package za.co.neroland.nerolandcore.map;

import net.minecraft.resources.Identifier;

import org.jetbrains.annotations.Nullable;

/**
 * A link between two {@link MapBody bodies} on a system chart (Core 1.27.0): a cargo route, a jump lane, a
 * beamed power link. The ends are body ids and may belong to other mods.
 *
 * <p>Validation ({@link IllegalArgumentException}): {@code id} matches {@link MapMarker#ID_PATTERN};
 * {@code from} and {@code to} are non-null and differ. A null flow becomes {@link MapFlow#IDLE}.
 *
 * <p><b>Scoping.</b> A link follows the normal scoping rule: only the viewer's own routes or ones they are a
 * member of, never another player's.
 *
 * @param id       stable within the provider's system
 * @param from     the body it starts at
 * @param to       the body it ends at
 * @param flow     what moves along it now
 * @param directed {@code true} when travel runs from {@code from} to {@code to}
 * @param label    optional label (same privacy rule as {@link MapLabel})
 * @param argb     colour, or {@code 0} for the consumer's default
 */
public record MapBodyLink(String id, Identifier from, Identifier to, MapFlow flow, boolean directed,
        @Nullable MapLabel label, int argb) {

    public MapBodyLink {
        if (id == null || !MapMarker.ID.matcher(id).matches()) {
            throw new IllegalArgumentException("A map body link id must match " + MapMarker.ID_PATTERN);
        }
        if (from == null || to == null || from.equals(to)) {
            throw new IllegalArgumentException("A map body link needs two different ends");
        }
        flow = flow == null ? MapFlow.IDLE : flow;
    }

    /** An undirected, idle link with no label. */
    public static MapBodyLink of(String id, Identifier from, Identifier to) {
        return new MapBodyLink(id, from, to, MapFlow.IDLE, false, null, 0);
    }
}
