package za.co.neroland.nerolandcore.map;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.ApiStatus;

import za.co.neroland.nerolandcore.NerolandCoreCommon;
import za.co.neroland.nerolandcore.event.ListenerGuard;
import za.co.neroland.nerolandcore.event.SourceIds;

/**
 * The static registry of map-layer providers (Core 1.19.0), and the <b>only</b> way a consumer runs one.
 * Mirrors {@code NeroLinkRegistry}: keyed by mod id, a second registration replaces the first with a WARN,
 * one INFO line per registration, thread-safe maps.
 *
 * <p>{@link #register} snapshots {@code provider.layers()} once; {@link #layers()}, {@link #layer} and
 * {@link #query} use that snapshot and never call {@code layers()} again. {@link #query} builds a sink from
 * that provider's layers only, catches a {@link RuntimeException} (reported through {@code ListenerGuard}:
 * class and top frame, once per class), discards partial output, seals the sink and returns copies.
 *
 * <p>Since Core 1.27.0 the same holds for fields ({@link #queryField}, snapshotted from
 * {@code provider.fields()} at registration), ranges ({@link #ranges}) and the system chart
 * ({@link #system}): every call is guarded, a throwing provider yields an empty or failed answer, and output
 * outside the provider's namespace or caps is dropped.
 *
 * <p>Core never calls {@link #query} itself. There is deliberately no {@code unregister}: one mod must not
 * be able to drop another's layers.
 */
public final class MapLayerRegistry {

    /** Most layers one provider may declare. */
    public static final int MAX_LAYERS_PER_PROVIDER = 16;
    /** Most fields one provider may declare (Core 1.27.0). */
    public static final int MAX_FIELDS_PER_PROVIDER = 8;

    private static final Map<String, Registered> PROVIDERS = new ConcurrentHashMap<>();

    private MapLayerRegistry() {
    }

    private record Registered(MapLayerProvider provider, List<MapLayerInfo> layers, List<MapFieldInfo> fields) {
    }

    /**
     * Register {@code provider} under its {@link MapLayerProvider#modId()}. Throws
     * {@link IllegalArgumentException} when the mod id does not match {@code [a-z0-9_.-]{1,64}}, when it
     * declares more than {@link #MAX_LAYERS_PER_PROVIDER} layers, when a layer's namespace is not the mod
     * id, or when two layers share an id. Since Core 1.27.0 the same rules apply to {@code provider.fields()}
     * (at most {@link #MAX_FIELDS_PER_PROVIDER}). Re-registering a mod id replaces the earlier provider (WARN).
     */
    public static void register(MapLayerProvider provider) {
        if (provider == null) {
            throw new IllegalArgumentException("Cannot register a null map layer provider");
        }
        List<MapLayerInfo> layers = validate(provider);
        List<MapFieldInfo> fields = validateFields(provider);
        String modId = provider.modId();
        if (PROVIDERS.put(modId, new Registered(provider, layers, fields)) != null) {
            NerolandCoreCommon.LOGGER.warn("[Neroland Core] Map layer provider for '{}' replaced.", modId);
        }
        NerolandCoreCommon.LOGGER.info("[Neroland Core] Map layer provider '{}' registered ({} layer(s)).", modId,
                layers.size());
    }

    /** The provider registered for {@code modId}, if any. */
    public static Optional<MapLayerProvider> provider(String modId) {
        Registered r = modId == null ? null : PROVIDERS.get(modId);
        return r == null ? Optional.empty() : Optional.of(r.provider());
    }

    /** Every registered provider; a snapshot copy. */
    public static List<MapLayerProvider> providers() {
        List<MapLayerProvider> out = new ArrayList<>();
        for (Registered r : PROVIDERS.values()) {
            out.add(r.provider());
        }
        return out;
    }

    /** Every registered layer, from the registration snapshots; a snapshot copy. */
    public static List<MapLayerInfo> layers() {
        List<MapLayerInfo> out = new ArrayList<>();
        for (Registered r : PROVIDERS.values()) {
            out.addAll(r.layers());
        }
        return out;
    }

    /** The registered layer with {@code id}, if any. */
    public static Optional<MapLayerInfo> layer(Identifier id) {
        if (id == null) {
            return Optional.empty();
        }
        Registered r = PROVIDERS.get(id.getNamespace());
        if (r == null) {
            return Optional.empty();
        }
        for (MapLayerInfo info : r.layers()) {
            if (info.id().equals(id)) {
                return Optional.of(info);
            }
        }
        return Optional.empty();
    }

    /**
     * Run {@code modId}'s provider for {@code viewer} (server thread). Unknown mod id or a null argument
     * returns {@link MapQueryResult#empty()}. {@code bounds} wider than {@link MapBounds#MAX_SPAN} are
     * shrunk about their centre. A provider that throws yields a {@link MapQueryResult#failed() failed}
     * result with nothing in it.
     */
    public static MapQueryResult query(String modId, MapViewer viewer, ResourceKey<Level> dimension,
            MapBounds bounds) {
        Registered r = modId == null ? null : PROVIDERS.get(modId);
        if (r == null || viewer == null || dimension == null || bounds == null) {
            return MapQueryResult.empty();
        }
        return run(r.provider(), r.layers(), viewer, dimension, bounds);
    }

    /**
     * {@code modId}'s positionless dimension badges for {@code viewer}, guarded like {@link #query}: a
     * throwing provider yields none, badges whose id namespace is not {@code modId} are dropped, duplicates
     * by id are dropped, and at most {@link MapDimensionBadge#MAX_PER_PROVIDER} are kept.
     */
    public static List<MapDimensionBadge> dimensionBadges(String modId, MapViewer viewer) {
        Registered r = modId == null ? null : PROVIDERS.get(modId);
        if (r == null || viewer == null) {
            return List.of();
        }
        return badges(r.provider(), viewer);
    }

    /** Every registered field, from the registration snapshots; a snapshot copy (Core 1.27.0). */
    public static List<MapFieldInfo> fields() {
        List<MapFieldInfo> out = new ArrayList<>();
        for (Registered r : PROVIDERS.values()) {
            out.addAll(r.fields());
        }
        return out;
    }

    /** The registered field with {@code id}, if any (Core 1.27.0). */
    public static Optional<MapFieldInfo> field(Identifier id) {
        if (id == null) {
            return Optional.empty();
        }
        Registered r = PROVIDERS.get(id.getNamespace());
        return r == null ? Optional.empty() : findField(r.fields(), id);
    }

    /**
     * Run {@code modId}'s provider for one of its fields (Core 1.27.0; server thread), guarded like
     * {@link #query}. An unknown mod id, a field that mod did not register, or a null argument returns
     * {@link MapFieldResult#empty()}. Bounds wider than {@link MapBounds#MAX_SPAN} are shrunk about their
     * centre. A provider that throws yields a {@link MapFieldResult#failed() failed} result with nothing in it.
     */
    public static MapFieldResult queryField(String modId, MapViewer viewer, Identifier field,
            ResourceKey<Level> dimension, MapBounds bounds) {
        Registered r = modId == null ? null : PROVIDERS.get(modId);
        if (r == null || viewer == null || field == null || dimension == null || bounds == null) {
            return MapFieldResult.empty();
        }
        Optional<MapFieldInfo> info = findField(r.fields(), field);
        if (info.isEmpty()) {
            return MapFieldResult.empty();
        }
        return runField(r.provider(), info.get(), viewer, dimension, bounds);
    }

    /**
     * {@code modId}'s travel ranges for {@code viewer} (Core 1.27.0), guarded like {@link #query}: nothing for
     * an offline viewer or a throwing provider; ranges whose id namespace is not {@code modId} or whose
     * dimension is not the viewer's current dimension are dropped, duplicates by id are dropped, and at most
     * {@link MapRange#MAX_PER_PROVIDER} are kept.
     */
    public static List<MapRange> ranges(String modId, MapViewer viewer) {
        Registered r = modId == null ? null : PROVIDERS.get(modId);
        if (r == null || viewer == null) {
            return List.of();
        }
        return rangesOf(r.provider(), viewer);
    }

    /**
     * {@code modId}'s system chart for {@code viewer} (Core 1.27.0), guarded like {@link #query}: a throwing
     * provider or a null answer yields {@link MapSystem#empty()}, bodies whose id namespace is not
     * {@code modId} are dropped, and the caps of {@link MapSystem} hold.
     */
    public static MapSystem system(String modId, MapViewer viewer) {
        Registered r = modId == null ? null : PROVIDERS.get(modId);
        if (r == null || viewer == null) {
            return MapSystem.empty();
        }
        return systemOf(r.provider(), viewer);
    }

    // ---- shared with MapLayerConformance ------------------------------------------------------------

    static List<MapLayerInfo> validate(MapLayerProvider provider) {
        String modId = provider.modId();
        if (!SourceIds.isValidSourceModId(modId)) {
            throw new IllegalArgumentException("A map layer provider's mod id must match [a-z0-9_.-]{1,64}");
        }
        List<MapLayerInfo> declared = provider.layers();
        List<MapLayerInfo> layers = declared == null ? List.of() : List.copyOf(declared);
        if (layers.size() > MAX_LAYERS_PER_PROVIDER) {
            throw new IllegalArgumentException("Map layer provider '" + modId + "' declares more than "
                    + MAX_LAYERS_PER_PROVIDER + " layers");
        }
        Set<Identifier> seen = new HashSet<>();
        for (MapLayerInfo info : layers) {
            if (!modId.equals(info.modId())) {
                throw new IllegalArgumentException("Map layer '" + info.id() + "' is not in namespace '" + modId + "'");
            }
            if (!seen.add(info.id())) {
                throw new IllegalArgumentException("Map layer '" + info.id() + "' is declared twice");
            }
        }
        return layers;
    }

    static List<MapFieldInfo> validateFields(MapLayerProvider provider) {
        String modId = provider.modId();
        List<MapFieldInfo> declared = provider.fields();
        List<MapFieldInfo> fields = declared == null ? List.of() : List.copyOf(declared);
        if (fields.size() > MAX_FIELDS_PER_PROVIDER) {
            throw new IllegalArgumentException("Map layer provider '" + modId + "' declares more than "
                    + MAX_FIELDS_PER_PROVIDER + " fields");
        }
        Set<Identifier> seen = new HashSet<>();
        for (MapFieldInfo info : fields) {
            if (!modId.equals(info.modId())) {
                throw new IllegalArgumentException("Map field '" + info.id() + "' is not in namespace '" + modId + "'");
            }
            if (!seen.add(info.id())) {
                throw new IllegalArgumentException("Map field '" + info.id() + "' is declared twice");
            }
        }
        return fields;
    }

    private static Optional<MapFieldInfo> findField(List<MapFieldInfo> fields, Identifier id) {
        for (MapFieldInfo info : fields) {
            if (info.id().equals(id)) {
                return Optional.of(info);
            }
        }
        return Optional.empty();
    }

    static MapFieldResult runField(MapLayerProvider provider, MapFieldInfo field, MapViewer viewer,
            ResourceKey<Level> dimension, MapBounds bounds) {
        MapBounds clamped = bounds.clampSpan();
        MapFieldSink sink = MapFieldSink.create(field, clamped);
        long start = System.nanoTime();
        try {
            provider.queryField(viewer, field.id(), dimension, clamped, sink);
        } catch (RuntimeException failure) {
            sink.seal();
            ListenerGuard.report("MapLayerProvider", provider, failure);
            return MapFieldResult.failure(System.nanoTime() - start);
        } finally {
            sink.seal();
        }
        return sink.result(System.nanoTime() - start);
    }

    static List<MapRange> rangesOf(MapLayerProvider provider, MapViewer viewer) {
        Optional<ResourceKey<Level>> here = viewer.dimension();
        if (!viewer.online() || here.isEmpty()) {
            return List.of();
        }
        List<MapRange> raw;
        try {
            raw = provider.ranges(viewer);
        } catch (RuntimeException failure) {
            ListenerGuard.report("MapLayerProvider", provider, failure);
            return List.of();
        }
        if (raw == null || raw.isEmpty()) {
            return List.of();
        }
        Map<Identifier, MapRange> kept = new LinkedHashMap<>();
        for (MapRange range : raw) {
            if (kept.size() == MapRange.MAX_PER_PROVIDER) {
                break;
            }
            if (range != null && provider.modId().equals(range.modId()) && here.get().equals(range.dimension())) {
                kept.putIfAbsent(range.id(), range);
            }
        }
        return List.copyOf(kept.values());
    }

    static MapSystem systemOf(MapLayerProvider provider, MapViewer viewer) {
        MapSystem raw;
        try {
            raw = provider.system(viewer);
        } catch (RuntimeException failure) {
            ListenerGuard.report("MapLayerProvider", provider, failure);
            return MapSystem.empty();
        }
        return raw == null ? MapSystem.empty() : raw.onlyNamespace(provider.modId());
    }

    static MapQueryResult run(MapLayerProvider provider, List<MapLayerInfo> layers, MapViewer viewer,
            ResourceKey<Level> dimension, MapBounds bounds) {
        MapBounds clamped = bounds.clampSpan();
        MapLayerSink sink = MapLayerSink.create(layers, dimension, clamped);
        long start = System.nanoTime();
        try {
            provider.query(viewer, dimension, clamped, sink);
        } catch (RuntimeException failure) {
            sink.seal();
            ListenerGuard.report("MapLayerProvider", provider, failure);
            return MapQueryResult.failure(System.nanoTime() - start);
        } finally {
            sink.seal();
        }
        return sink.result(System.nanoTime() - start);
    }

    static List<MapDimensionBadge> badges(MapLayerProvider provider, MapViewer viewer) {
        List<MapDimensionBadge> raw;
        try {
            raw = provider.dimensionBadges(viewer);
        } catch (RuntimeException failure) {
            ListenerGuard.report("MapLayerProvider", provider, failure);
            return List.of();
        }
        if (raw == null || raw.isEmpty()) {
            return List.of();
        }
        Map<Identifier, MapDimensionBadge> kept = new LinkedHashMap<>();
        for (MapDimensionBadge badge : raw) {
            if (kept.size() == MapDimensionBadge.MAX_PER_PROVIDER) {
                break;
            }
            if (badge != null && provider.modId().equals(badge.id().getNamespace())) {
                kept.putIfAbsent(badge.id(), badge);
            }
        }
        return List.copyOf(kept.values());
    }

    /** Test support: drop every registration. Never called in production. */
    @ApiStatus.Internal
    static void clearForTest() {
        PROVIDERS.clear();
    }
}
