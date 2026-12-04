package za.co.neroland.nerolandcore.map;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * The capped sink a {@link MapLayerProvider} writes one field's values into (Core 1.27.0). Built by
 * {@link MapLayerRegistry#queryField} for exactly one of the provider's registered {@link MapFieldInfo
 * fields}, so a provider cannot write into another mod's field.
 *
 * <p>A chunk is refused (returns {@code false}, never thrown) when its value is NaN or infinite, the chunk
 * does not intersect the query bounds, the chunk was already given, or {@link #MAX_CHUNKS_PER_QUERY} chunks
 * are already in (which also marks the result truncated). Accepted values are clamped into the field's
 * {@code [min, max]}. When a field can exceed the cap, emit the chunks nearest the viewer first and stop once
 * {@link #isFull()} says so.
 *
 * <p>Once the query returns the sink is sealed: every method returns {@code false} and nothing more is
 * recorded. Not thread-safe; one sink per query.
 */
public final class MapFieldSink {

    /** Most chunks one field query may return. */
    public static final int MAX_CHUNKS_PER_QUERY = 4_096;

    private final MapFieldInfo field;
    private final MapBounds bounds;
    private final Set<Long> seen = new HashSet<>();
    private long[] chunks = new long[64];
    private float[] values = new float[64];
    private int size;
    private int rejected;
    private boolean truncated;
    private boolean sealed;

    private MapFieldSink(MapFieldInfo field, MapBounds bounds) {
        this.field = field;
        this.bounds = bounds;
    }

    static MapFieldSink create(MapFieldInfo field, MapBounds bounds) {
        return new MapFieldSink(field, bounds);
    }

    /** The field this sink collects. */
    public MapFieldInfo field() {
        return field;
    }

    /** Offer one chunk's value; {@code false} when it was refused (see the class javadoc). Never throws. */
    public boolean chunk(int chunkX, int chunkZ, float value) {
        if (sealed) {
            return false;
        }
        if (!Float.isFinite(value) || !bounds.intersects(chunkBounds(chunkX, chunkZ))) {
            return reject();
        }
        long packed = MapArea.Chunks.pack(chunkX, chunkZ);
        if (seen.contains(packed)) {
            return reject();
        }
        if (size >= MAX_CHUNKS_PER_QUERY) {
            truncated = true;
            return reject();
        }
        if (size == chunks.length) {
            int grown = Math.min(MAX_CHUNKS_PER_QUERY, chunks.length * 2);
            chunks = Arrays.copyOf(chunks, grown);
            values = Arrays.copyOf(values, grown);
        }
        seen.add(packed);
        chunks[size] = packed;
        values[size] = field.clamp(value);
        size++;
        return true;
    }

    /**
     * {@code true} when the sink takes no more chunks. A sealed sink answers {@code false} here too, like every
     * other method; it is only sealed after the query has returned.
     */
    public boolean isFull() {
        return !sealed && size >= MAX_CHUNKS_PER_QUERY;
    }

    /** How many chunks were refused so far. */
    public int rejected() {
        return rejected;
    }

    private boolean reject() {
        if (rejected < Integer.MAX_VALUE) {
            rejected++;
        }
        return false;
    }

    private static MapBounds chunkBounds(int chunkX, int chunkZ) {
        long minX = (long) chunkX << 4;
        long minZ = (long) chunkZ << 4;
        return new MapBounds(sat(minX), sat(minZ), sat(minX + 15), sat(minZ + 15));
    }

    private static int sat(long v) {
        return (int) Math.max(Integer.MIN_VALUE, Math.min(Integer.MAX_VALUE, v));
    }

    void seal() {
        sealed = true;
    }

    MapFieldResult result(long elapsedNanos) {
        return new MapFieldResult(Arrays.copyOf(chunks, size), Arrays.copyOf(values, size), truncated, false,
                elapsedNanos);
    }
}
