package za.co.neroland.nerolandcore.client.tether;

import za.co.neroland.nerolandcore.client.mesh.QuadMesh;

/**
 * The shape of a hanging line: a four-sided cord along a curve that sags as far as its slack allows. Pure.
 *
 * @since 1.38.0
 */
public final class TetherShape {

    /** Most pieces a line is drawn in. */
    public static final int MAX_SEGMENTS = 32;

    private TetherShape() {
    }

    /**
     * How far the middle of a line of {@code lineLength} hangs below the straight line between ends {@code distance}
     * apart: 0 when taut, at most half the line.
     */
    public static double sag(double distance, double lineLength) {
        if (!(lineLength > distance) || !(distance >= 0)) {
            return 0;
        }
        // No closed form: narrow it down between a straight line and one folded in half.
        double low = 0;
        double high = lineLength / 2;
        for (int i = 0; i < 20; i++) {
            double middle = (low + high) / 2;
            if (length(distance, middle) < lineLength) {
                low = middle;
            } else {
                high = middle;
            }
        }
        return high;
    }

    /** Length of a parabola over {@code distance} that hangs {@code sag} deep. */
    private static double length(double distance, double sag) {
        double slope = 4 * sag;
        if (distance < 1.0E-6 || slope < 1.0E-6) {
            return Math.max(distance, 2 * sag);
        }
        double end = Math.sqrt(distance * distance + slope * slope);
        return end / 2 + distance * distance / (2 * slope) * Math.log((slope + end) / distance);
    }

    /** How many pieces to draw a line of this length in: two a block, at least 4, at most {@link #MAX_SEGMENTS}. */
    public static int segments(double distance) {
        return (int) Math.max(4, Math.min(MAX_SEGMENTS, Math.ceil(distance * 2)));
    }

    /**
     * The points of the curve from the origin to (dx, dy, dz), as x, y, z triples; {@code segments + 1} of them.
     */
    public static float[] curve(double dx, double dy, double dz, double sag, int segments) {
        int pieces = Math.max(1, Math.min(MAX_SEGMENTS, segments));
        float[] out = new float[(pieces + 1) * 3];
        for (int i = 0; i <= pieces; i++) {
            double t = (double) i / pieces;
            out[i * 3] = (float) (dx * t);
            out[i * 3 + 1] = (float) (dy * t - 4 * sag * t * (1 - t));
            out[i * 3 + 2] = (float) (dz * t);
        }
        return out;
    }

    /** The cord along {@code points}, {@code width} thick, white. Its texture runs along the line, one per piece. */
    public static QuadMesh cord(float[] points, float width) {
        int pieces = points.length / 3 - 1;
        QuadMesh.Builder out = QuadMesh.builder(Math.max(0, pieces) * 4);
        if (pieces < 1) {
            return out.build();
        }
        float[] ring = new float[12];
        float[] next = new float[12];
        ring(points, 0, pieces, width / 2, ring);
        for (int i = 0; i < pieces; i++) {
            ring(points, i + 1, pieces, width / 2, next);
            for (int side = 0; side < 4; side++) {
                int a = side * 3;
                int b = (side + 1) % 4 * 3;
                float u0 = side / 4.0F;
                out.quad(ring[b], ring[b + 1], ring[b + 2], next[b], next[b + 1], next[b + 2],
                        next[a], next[a + 1], next[a + 2], ring[a], ring[a + 1], ring[a + 2],
                        u0 + 0.25F, 0, u0, 1, 0xFFFFFFFF);
            }
            float[] swap = ring;
            ring = next;
            next = swap;
        }
        return out.build();
    }

    /** Four corners around point {@code i}, square to the curve there. */
    private static void ring(float[] points, int i, int last, float half, float[] out) {
        int before = Math.max(0, i - 1) * 3;
        int after = Math.min(last, i + 1) * 3;
        double tx = points[after] - points[before];
        double ty = points[after + 1] - points[before + 1];
        double tz = points[after + 2] - points[before + 2];
        double flat = Math.sqrt(tx * tx + tz * tz);
        double length = Math.sqrt(flat * flat + ty * ty);
        // Sideways, level with the ground; any level direction will do for a line straight up.
        double sx = flat > 1.0E-6 ? -tz / flat : 1;
        double sz = flat > 1.0E-6 ? tx / flat : 0;
        // Up: square to both.
        double ux = 0;
        double uy = 1;
        double uz = 0;
        if (length > 1.0E-6) {
            ux = -sz * ty / length;
            uy = (sz * tx - sx * tz) / length;
            uz = sx * ty / length;
        }
        int p = i * 3;
        for (int corner = 0; corner < 4; corner++) {
            double s = corner == 0 || corner == 3 ? -half : half;
            double u = corner < 2 ? half : -half;
            out[corner * 3] = (float) (points[p] + sx * s + ux * u);
            out[corner * 3 + 1] = (float) (points[p + 1] + uy * u);
            out[corner * 3 + 2] = (float) (points[p + 2] + sz * s + uz * u);
        }
    }
}
