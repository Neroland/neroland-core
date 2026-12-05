package za.co.neroland.nerolandcore.map;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.resources.Identifier;

/**
 * One provider's contribution to a system chart (Core 1.27.0): {@link MapBody bodies} and the
 * {@link MapBodyLink links} between them, for one viewer. A consumer merges every provider's system into one
 * chart, joining bodies to parents by id.
 *
 * <p>Both lists are immutable copies: null entries are dropped, a repeated id keeps its first entry, and
 * anything beyond {@link #MAX_BODIES} bodies or {@link #MAX_LINKS} links is dropped.
 *
 * @param bodies the bodies, at most {@link #MAX_BODIES}
 * @param links  the links, at most {@link #MAX_LINKS}
 */
public record MapSystem(List<MapBody> bodies, List<MapBodyLink> links) {

    /** Most bodies one provider returns. */
    public static final int MAX_BODIES = 64;
    /** Most links one provider returns. */
    public static final int MAX_LINKS = 128;

    private static final MapSystem EMPTY = new MapSystem(List.of(), List.of());

    public MapSystem {
        Map<Identifier, MapBody> keptBodies = new LinkedHashMap<>();
        if (bodies != null) {
            for (MapBody body : bodies) {
                if (keptBodies.size() == MAX_BODIES) {
                    break;
                }
                if (body != null) {
                    keptBodies.putIfAbsent(body.id(), body);
                }
            }
        }
        bodies = List.copyOf(keptBodies.values());
        Map<String, MapBodyLink> keptLinks = new LinkedHashMap<>();
        if (links != null) {
            for (MapBodyLink link : links) {
                if (keptLinks.size() == MAX_LINKS) {
                    break;
                }
                if (link != null) {
                    keptLinks.putIfAbsent(link.id(), link);
                }
            }
        }
        links = List.copyOf(keptLinks.values());
    }

    /** No bodies and no links. */
    public static MapSystem empty() {
        return EMPTY;
    }

    /** {@code true} when there are no bodies and no links. */
    public boolean isEmpty() {
        return bodies.isEmpty() && links.isEmpty();
    }

    /** A copy keeping only the bodies whose id namespace is {@code modId}; links are kept as they are. */
    MapSystem onlyNamespace(String modId) {
        List<MapBody> kept = new ArrayList<>();
        for (MapBody body : bodies) {
            if (modId.equals(body.id().getNamespace())) {
                kept.add(body);
            }
        }
        return kept.size() == bodies.size() ? this : new MapSystem(kept, links);
    }
}
