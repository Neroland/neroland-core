package za.co.neroland.nerolandcore.map;

import java.util.Arrays;
import java.util.Objects;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/**
 * A shaped region on a map layer (Core 1.19.0): a {@link Rect}, {@link Circle}, {@link Chunks chunk set} or
 * simple {@link Polygon}. Block coordinates. Since Core 1.27.0 every shape may carry an optional height
 * band ({@link #hasHeight()}, {@link #minY()}, {@link #maxY()}, set with {@link #withHeight}), so a consumer
 * can show one floor of a multi-floor structure; the constructors and factories without a height mean "no
 * height", and the sink's bounds check stays horizontal.
 *
 * <p>Validation: ids follow {@link MapMarker#ID_PATTERN}; layer and dimension are non-null; every shape's
 * {@link #bounds()} spans at most {@link MapBounds#MAX_SPAN} blocks per axis; polygon vertex and chunk
 * counts are checked. Those are programmer errors and throw {@link IllegalArgumentException}. A circle's
 * radius is data-derived and clamped. A null style becomes {@code MapAreaStyle.of(0, 0)}. A height band needs
 * {@code minY <= maxY}; without one, {@code minY()} is {@link Integer#MIN_VALUE} and {@code maxY()} is
 * {@link Integer#MAX_VALUE}, so "contains y" checks still work.
 *
 * <p>Areas share their layer's per-query cap with markers, and the sink also budgets the total chunks and
 * vertices per layer ({@link MapLayerSink#MAX_CHUNKS_PER_LAYER}, {@link MapLayerSink#MAX_VERTICES_PER_LAYER}).
 */
public sealed interface MapArea permits MapArea.Rect, MapArea.Circle, MapArea.Chunks, MapArea.Polygon {

    /** Stable id within the layer (markers and areas share one id space per layer). */
    String id();

    /** The layer this area belongs to. */
    Identifier layer();

    /** The dimension it is in. */
    ResourceKey<Level> dimension();

    /** How it is drawn. */
    MapAreaStyle style();

    /** The enclosing box, used for the sink's bounds check and proximity. */
    MapBounds bounds();

    /** {@code true} when this area carries a height band (Core 1.27.0). */
    boolean hasHeight();

    /** The lowest block y of the band, or {@link Integer#MIN_VALUE} without one (Core 1.27.0). */
    int minY();

    /** The highest block y of the band, or {@link Integer#MAX_VALUE} without one (Core 1.27.0). */
    int maxY();

    /**
     * A copy of this area limited to block y {@code minY..maxY}, inclusive (Core 1.27.0). Throws
     * {@link IllegalArgumentException} when {@code minY > maxY}.
     */
    MapArea withHeight(int minY, int maxY);

    private static void requireHeight(boolean hasHeight, int minY, int maxY) {
        if (hasHeight && minY > maxY) {
            throw new IllegalArgumentException("A map area's height band needs minY <= maxY");
        }
    }

    private static String heightText(boolean hasHeight, int minY, int maxY) {
        return hasHeight ? ", y=" + minY + ".." + maxY : "";
    }

    private static MapAreaStyle orDefault(MapAreaStyle style) {
        return style == null ? MapAreaStyle.of(0, 0) : style;
    }

    private static void requireSpan(MapBounds b, String what) {
        if (b.spanX() > MapBounds.MAX_SPAN || b.spanZ() > MapBounds.MAX_SPAN) {
            throw new IllegalArgumentException("A map " + what + " may span at most " + MapBounds.MAX_SPAN
                    + " blocks per axis");
        }
    }

    /** An axis-aligned rectangle, inclusive; corners are normalised. */
    record Rect(String id, Identifier layer, ResourceKey<Level> dimension, MapAreaStyle style, int minX, int minZ,
            int maxX, int maxZ, boolean hasHeight, int minY, int maxY) implements MapArea {

        public Rect {
            MapMarker.requireItem(id, layer, dimension, "area");
            style = MapArea.orDefault(style);
            MapArea.requireHeight(hasHeight, minY, maxY);
            if (!hasHeight) {
                minY = Integer.MIN_VALUE;
                maxY = Integer.MAX_VALUE;
            }
            MapBounds b = new MapBounds(minX, minZ, maxX, maxZ);
            minX = b.minX();
            minZ = b.minZ();
            maxX = b.maxX();
            maxZ = b.maxZ();
            MapArea.requireSpan(b, "rect");
        }

        /** The Core 1.19.0 constructor: a rectangle with no height band. */
        public Rect(String id, Identifier layer, ResourceKey<Level> dimension, MapAreaStyle style, int minX,
                int minZ, int maxX, int maxZ) {
            this(id, layer, dimension, style, minX, minZ, maxX, maxZ, false, Integer.MIN_VALUE, Integer.MAX_VALUE);
        }

        @Override
        public MapBounds bounds() {
            return new MapBounds(minX, minZ, maxX, maxZ);
        }

        @Override
        public Rect withHeight(int newMinY, int newMaxY) {
            return new Rect(id, layer, dimension, style, minX, minZ, maxX, maxZ, true, newMinY, newMaxY);
        }
    }

    /** A disc; {@code radius} is clamped to {@code 1..MAX_RADIUS}. */
    record Circle(String id, Identifier layer, ResourceKey<Level> dimension, MapAreaStyle style, int centreX,
            int centreZ, int radius, boolean hasHeight, int minY, int maxY) implements MapArea {

        /** Largest radius, in blocks. */
        public static final int MAX_RADIUS = 4096;

        public Circle {
            MapMarker.requireItem(id, layer, dimension, "area");
            style = MapArea.orDefault(style);
            radius = Math.max(1, Math.min(MAX_RADIUS, radius));
            MapArea.requireHeight(hasHeight, minY, maxY);
            if (!hasHeight) {
                minY = Integer.MIN_VALUE;
                maxY = Integer.MAX_VALUE;
            }
        }

        /** The Core 1.19.0 constructor: a disc with no height band. */
        public Circle(String id, Identifier layer, ResourceKey<Level> dimension, MapAreaStyle style, int centreX,
                int centreZ, int radius) {
            this(id, layer, dimension, style, centreX, centreZ, radius, false, Integer.MIN_VALUE, Integer.MAX_VALUE);
        }

        @Override
        public MapBounds bounds() {
            return MapBounds.around(centreX, centreZ, radius);
        }

        @Override
        public Circle withHeight(int newMinY, int newMaxY) {
            return new Circle(id, layer, dimension, style, centreX, centreZ, radius, true, newMinY, newMaxY);
        }
    }

    /**
     * A set of whole chunks, packed with {@link #pack} (x in the low 32 bits, z in the high 32), so callers
     * never need {@code ChunkPos}, whose helpers differ between Minecraft versions. 1..{@link #MAX_CHUNKS}
     * entries; the array is cloned in and out. Equality compares contents.
     */
    record Chunks(String id, Identifier layer, ResourceKey<Level> dimension, MapAreaStyle style, long[] chunks,
            boolean hasHeight, int minY, int maxY) implements MapArea {

        /** Most chunks in one area. */
        public static final int MAX_CHUNKS = 1024;

        public Chunks {
            MapMarker.requireItem(id, layer, dimension, "area");
            style = MapArea.orDefault(style);
            if (chunks == null || chunks.length < 1 || chunks.length > MAX_CHUNKS) {
                throw new IllegalArgumentException("A chunk area holds 1.." + MAX_CHUNKS + " chunks");
            }
            chunks = chunks.clone();
            MapArea.requireSpan(boundsOf(chunks), "chunk area");
            MapArea.requireHeight(hasHeight, minY, maxY);
            if (!hasHeight) {
                minY = Integer.MIN_VALUE;
                maxY = Integer.MAX_VALUE;
            }
        }

        /** The Core 1.19.0 constructor: a chunk set with no height band. */
        public Chunks(String id, Identifier layer, ResourceKey<Level> dimension, MapAreaStyle style, long[] chunks) {
            this(id, layer, dimension, style, chunks, false, Integer.MIN_VALUE, Integer.MAX_VALUE);
        }

        @Override
        public Chunks withHeight(int newMinY, int newMaxY) {
            return new Chunks(id, layer, dimension, style, chunks, true, newMinY, newMaxY);
        }

        /** Pack a chunk position: x in the low 32 bits, z in the high 32. */
        public static long pack(int chunkX, int chunkZ) {
            return (chunkX & 0xFFFFFFFFL) | ((long) chunkZ << 32);
        }

        /** The chunk x of a packed position. */
        public static int chunkX(long packed) {
            return (int) packed;
        }

        /** The chunk z of a packed position. */
        public static int chunkZ(long packed) {
            return (int) (packed >>> 32);
        }

        /** A copy of the packed chunk positions. */
        @Override
        public long[] chunks() {
            return chunks.clone();
        }

        /** Number of chunks, without copying. */
        public int size() {
            return chunks.length;
        }

        @Override
        public MapBounds bounds() {
            return boundsOf(chunks);
        }

        private static MapBounds boundsOf(long[] packed) {
            int minCx = Integer.MAX_VALUE;
            int minCz = Integer.MAX_VALUE;
            int maxCx = Integer.MIN_VALUE;
            int maxCz = Integer.MIN_VALUE;
            for (long p : packed) {
                minCx = Math.min(minCx, chunkX(p));
                maxCx = Math.max(maxCx, chunkX(p));
                minCz = Math.min(minCz, chunkZ(p));
                maxCz = Math.max(maxCz, chunkZ(p));
            }
            return new MapBounds(block(minCx, 0), block(minCz, 0), block(maxCx, 15), block(maxCz, 15));
        }

        private static int block(int chunk, int offset) {
            long v = ((long) chunk << 4) + offset;
            return (int) Math.max(Integer.MIN_VALUE, Math.min(Integer.MAX_VALUE, v));
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Chunks c && id.equals(c.id) && layer.equals(c.layer) && dimension.equals(c.dimension)
                    && style.equals(c.style) && Arrays.equals(chunks, c.chunks) && hasHeight == c.hasHeight
                    && minY == c.minY && maxY == c.maxY;
        }

        @Override
        public int hashCode() {
            int h = id.hashCode();
            h = 31 * h + layer.hashCode();
            h = 31 * h + dimension.hashCode();
            h = 31 * h + style.hashCode();
            h = 31 * h + Arrays.hashCode(chunks);
            return hasHeight ? 31 * h + Objects.hash(minY, maxY) : h;
        }

        @Override
        public String toString() {
            return "Chunks[id=" + id + ", layer=" + layer + ", dimension=" + dimension + ", style=" + style
                    + ", chunks=" + chunks.length + MapArea.heightText(hasHeight, minY, maxY) + "]";
        }
    }

    /**
     * A simple polygon: {@code xz = {x0, z0, x1, z1, ...}}, 3..{@link #MAX_VERTICES} vertices, implicitly
     * closed. The array is cloned in and out. Equality compares contents.
     */
    record Polygon(String id, Identifier layer, ResourceKey<Level> dimension, MapAreaStyle style, int[] xz,
            boolean hasHeight, int minY, int maxY) implements MapArea {

        /** Most vertices in one polygon. */
        public static final int MAX_VERTICES = 64;

        public Polygon {
            MapMarker.requireItem(id, layer, dimension, "area");
            style = MapArea.orDefault(style);
            if (xz == null || xz.length % 2 != 0 || xz.length < 6 || xz.length > MAX_VERTICES * 2) {
                throw new IllegalArgumentException("A polygon has 3.." + MAX_VERTICES + " vertices as x,z pairs");
            }
            xz = xz.clone();
            MapArea.requireSpan(boundsOf(xz), "polygon");
            MapArea.requireHeight(hasHeight, minY, maxY);
            if (!hasHeight) {
                minY = Integer.MIN_VALUE;
                maxY = Integer.MAX_VALUE;
            }
        }

        /** The Core 1.19.0 constructor: a polygon with no height band. */
        public Polygon(String id, Identifier layer, ResourceKey<Level> dimension, MapAreaStyle style, int[] xz) {
            this(id, layer, dimension, style, xz, false, Integer.MIN_VALUE, Integer.MAX_VALUE);
        }

        @Override
        public Polygon withHeight(int newMinY, int newMaxY) {
            return new Polygon(id, layer, dimension, style, xz, true, newMinY, newMaxY);
        }

        /** A copy of the vertex array. */
        @Override
        public int[] xz() {
            return xz.clone();
        }

        /** Number of vertices, without copying. */
        public int vertices() {
            return xz.length / 2;
        }

        @Override
        public MapBounds bounds() {
            return boundsOf(xz);
        }

        private static MapBounds boundsOf(int[] v) {
            int minX = Integer.MAX_VALUE;
            int minZ = Integer.MAX_VALUE;
            int maxX = Integer.MIN_VALUE;
            int maxZ = Integer.MIN_VALUE;
            for (int i = 0; i < v.length; i += 2) {
                minX = Math.min(minX, v[i]);
                maxX = Math.max(maxX, v[i]);
                minZ = Math.min(minZ, v[i + 1]);
                maxZ = Math.max(maxZ, v[i + 1]);
            }
            return new MapBounds(minX, minZ, maxX, maxZ);
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Polygon p && id.equals(p.id) && layer.equals(p.layer) && dimension.equals(p.dimension)
                    && style.equals(p.style) && Arrays.equals(xz, p.xz) && hasHeight == p.hasHeight
                    && minY == p.minY && maxY == p.maxY;
        }

        @Override
        public int hashCode() {
            int h = id.hashCode();
            h = 31 * h + layer.hashCode();
            h = 31 * h + dimension.hashCode();
            h = 31 * h + style.hashCode();
            h = 31 * h + Arrays.hashCode(xz);
            return hasHeight ? 31 * h + Objects.hash(minY, maxY) : h;
        }

        @Override
        public String toString() {
            return "Polygon[id=" + id + ", layer=" + layer + ", dimension=" + dimension + ", style=" + style
                    + ", vertices=" + vertices() + MapArea.heightText(hasHeight, minY, maxY) + "]";
        }
    }
}
