package za.co.neroland.nerolandcore.map;

import java.util.Arrays;

/**
 * What one {@link MapLayerRegistry#queryField} returned (Core 1.27.0): chunk positions packed like
 * {@link MapArea.Chunks#pack} and one value per chunk, already clamped into the field's range. The arrays are
 * cloned in and out; use {@link #size()}, {@link #chunkX}, {@link #chunkZ} and {@link #value} to read without
 * copying. Equality compares contents.
 *
 * @param chunks       packed chunk positions, in the order the provider emitted them
 * @param values       one value per chunk, same order
 * @param truncated    {@code true} when the provider offered more than {@link MapFieldSink#MAX_CHUNKS_PER_QUERY}
 * @param failed       {@code true} when the provider threw: its partial output was discarded
 * @param elapsedNanos wall time the provider took
 */
public record MapFieldResult(long[] chunks, float[] values, boolean truncated, boolean failed, long elapsedNanos) {

    private static final MapFieldResult EMPTY = new MapFieldResult(new long[0], new float[0], false, false, 0L);

    public MapFieldResult {
        chunks = chunks == null ? new long[0] : chunks.clone();
        values = values == null ? new float[0] : values.clone();
        if (chunks.length != values.length) {
            throw new IllegalArgumentException("A map field result needs one value per chunk");
        }
        elapsedNanos = Math.max(0L, elapsedNanos);
    }

    /** An empty, non-failed result (unknown mod or field, null argument). */
    public static MapFieldResult empty() {
        return EMPTY;
    }

    /** A failed result: nothing returned, the provider's exception already reported. */
    static MapFieldResult failure(long elapsedNanos) {
        return new MapFieldResult(new long[0], new float[0], false, true, elapsedNanos);
    }

    /** A copy of the packed chunk positions. */
    @Override
    public long[] chunks() {
        return chunks.clone();
    }

    /** A copy of the values. */
    @Override
    public float[] values() {
        return values.clone();
    }

    /** Number of chunks, without copying. */
    public int size() {
        return chunks.length;
    }

    /** {@code true} when nothing was returned. */
    public boolean isEmpty() {
        return chunks.length == 0;
    }

    /** The chunk x of entry {@code i}. */
    public int chunkX(int i) {
        return MapArea.Chunks.chunkX(chunks[i]);
    }

    /** The chunk z of entry {@code i}. */
    public int chunkZ(int i) {
        return MapArea.Chunks.chunkZ(chunks[i]);
    }

    /** The packed chunk position of entry {@code i}. */
    public long packed(int i) {
        return chunks[i];
    }

    /** The value of entry {@code i}. */
    public float value(int i) {
        return values[i];
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof MapFieldResult r && Arrays.equals(chunks, r.chunks) && Arrays.equals(values, r.values)
                && truncated == r.truncated && failed == r.failed && elapsedNanos == r.elapsedNanos;
    }

    @Override
    public int hashCode() {
        int h = Arrays.hashCode(chunks);
        h = 31 * h + Arrays.hashCode(values);
        h = 31 * h + Boolean.hashCode(truncated);
        h = 31 * h + Boolean.hashCode(failed);
        return 31 * h + Long.hashCode(elapsedNanos);
    }

    @Override
    public String toString() {
        return "MapFieldResult[chunks=" + chunks.length + ", truncated=" + truncated + ", failed=" + failed
                + ", elapsedNanos=" + elapsedNanos + "]";
    }
}
