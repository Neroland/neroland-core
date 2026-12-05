package za.co.neroland.nerolandcore.map;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;

/**
 * A polyline on a map layer (Core 1.27.0): a duct run, a power line, a road, a cargo route drawn on the
 * ground. Block coordinates, as {@code xz = {x0, z0, x1, z1, ...}} with 2..{@link #MAX_POINTS} points; the
 * array is cloned in and out and equality compares contents.
 *
 * <p>Validation: the id follows {@link MapMarker#ID_PATTERN}; layer and dimension are non-null; the point
 * count is checked and the line's {@link #bounds()} spans at most {@link MapBounds#MAX_SPAN} blocks per axis.
 * Those are programmer errors and throw {@link IllegalArgumentException}. A null flow becomes
 * {@link MapFlow#IDLE}. {@code details} follow {@link MapMarker}'s rule: null entries and anything beyond
 * {@link MapMarker#MAX_DETAILS} are dropped.
 *
 * <p>Lines share their layer's id space and per-query cap with markers and areas, and the sink budgets the
 * total points per layer ({@link MapLayerSink#MAX_LINE_POINTS_PER_LAYER}). A line is accepted when its
 * bounds intersect the query bounds.
 *
 * <p><b>Privacy.</b> A line describes a thing, never a person's movement: no player trail, no last-known
 * path. The label and details follow {@link MapLabel}'s rule.
 *
 * @param id        stable within the layer
 * @param layer     the layer this line belongs to
 * @param dimension the dimension it is in
 * @param xz        the points as x,z pairs
 * @param directed  {@code true} when travel runs from the first point to the last
 * @param flow      what moves along it now
 * @param label     optional label, or {@code null}
 * @param argb      colour, or {@code 0} for the consumer's default
 * @param details   up to {@link MapMarker#MAX_DETAILS} extra lines for a tooltip
 */
public record MapLine(String id, Identifier layer, ResourceKey<Level> dimension, int[] xz, boolean directed,
        MapFlow flow, @Nullable MapLabel label, int argb, List<MapLabel> details) {

    /** Most points in one line. */
    public static final int MAX_POINTS = 64;

    public MapLine {
        MapMarker.requireItem(id, layer, dimension, "line");
        if (xz == null || xz.length % 2 != 0 || xz.length < 4 || xz.length > MAX_POINTS * 2) {
            throw new IllegalArgumentException("A map line has 2.." + MAX_POINTS + " points as x,z pairs");
        }
        xz = xz.clone();
        MapBounds b = boundsOf(xz);
        if (b.spanX() > MapBounds.MAX_SPAN || b.spanZ() > MapBounds.MAX_SPAN) {
            throw new IllegalArgumentException("A map line may span at most " + MapBounds.MAX_SPAN
                    + " blocks per axis");
        }
        flow = flow == null ? MapFlow.IDLE : flow;
        details = MapMarker.cleanDetails(details);
    }

    /** Start a line; add at least two points. */
    public static Builder builder(String id, Identifier layer, ResourceKey<Level> dimension) {
        return new Builder(id, layer, dimension);
    }

    /** A copy of the point array. */
    @Override
    public int[] xz() {
        return xz.clone();
    }

    /** Number of points, without copying. */
    public int points() {
        return xz.length / 2;
    }

    /** The x of point {@code i}. */
    public int x(int i) {
        return xz[checkIndex(i) * 2];
    }

    /** The z of point {@code i}. */
    public int z(int i) {
        return xz[checkIndex(i) * 2 + 1];
    }

    /** The enclosing box, used for the sink's bounds check and proximity. */
    public MapBounds bounds() {
        return boundsOf(xz);
    }

    private int checkIndex(int i) {
        if (i < 0 || i >= points()) {
            throw new IndexOutOfBoundsException("Point " + i + " of " + points());
        }
        return i;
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
        return o instanceof MapLine l && id.equals(l.id) && layer.equals(l.layer) && dimension.equals(l.dimension)
                && Arrays.equals(xz, l.xz) && directed == l.directed && flow == l.flow
                && Objects.equals(label, l.label) && argb == l.argb && details.equals(l.details);
    }

    @Override
    public int hashCode() {
        int h = id.hashCode();
        h = 31 * h + layer.hashCode();
        h = 31 * h + dimension.hashCode();
        h = 31 * h + Arrays.hashCode(xz);
        h = 31 * h + Boolean.hashCode(directed);
        h = 31 * h + flow.hashCode();
        h = 31 * h + Objects.hashCode(label);
        h = 31 * h + argb;
        return 31 * h + details.hashCode();
    }

    @Override
    public String toString() {
        return "MapLine[id=" + id + ", layer=" + layer + ", dimension=" + dimension + ", points=" + points()
                + ", directed=" + directed + ", flow=" + flow + "]";
    }

    /** Fluent construction. */
    public static final class Builder {
        private final String id;
        private final Identifier layer;
        private final ResourceKey<Level> dimension;
        private final List<int[]> points = new ArrayList<>();
        private boolean directed;
        private MapFlow flow = MapFlow.IDLE;
        private @Nullable MapLabel label;
        private int argb;
        private final List<MapLabel> details = new ArrayList<>();

        private Builder(String id, Identifier layer, ResourceKey<Level> dimension) {
            this.id = id;
            this.layer = layer;
            this.dimension = dimension;
        }

        /** Append a point. */
        public Builder point(int x, int z) {
            points.add(new int[] {x, z});
            return this;
        }

        /** {@code true} when travel runs from the first point to the last. */
        public Builder directed(boolean newDirected) {
            this.directed = newDirected;
            return this;
        }

        /** What moves along the line now; {@code null} means {@link MapFlow#IDLE}. */
        public Builder flow(@Nullable MapFlow newFlow) {
            this.flow = newFlow;
            return this;
        }

        /** Label; {@code null} for none. */
        public Builder label(@Nullable MapLabel newLabel) {
            this.label = newLabel;
            return this;
        }

        /** Colour as ARGB; {@code 0} for the consumer's default. */
        public Builder argb(int newArgb) {
            this.argb = newArgb;
            return this;
        }

        /** Add a detail line (beyond {@link MapMarker#MAX_DETAILS} it is dropped). */
        public Builder detail(MapLabel detail) {
            this.details.add(detail);
            return this;
        }

        /** Build the line; throws {@link IllegalArgumentException} for a bad id, layer, dimension or points. */
        public MapLine build() {
            int[] xz = new int[points.size() * 2];
            for (int i = 0; i < points.size(); i++) {
                xz[i * 2] = points.get(i)[0];
                xz[i * 2 + 1] = points.get(i)[1];
            }
            return new MapLine(id, layer, dimension, xz, directed, flow, label, argb, details);
        }
    }
}
