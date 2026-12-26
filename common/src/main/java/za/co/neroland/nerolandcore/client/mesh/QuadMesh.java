package za.co.neroland.nerolandcore.client.mesh;

import java.util.Arrays;

/**
 * A finished set of flat coloured quads in flat arrays: what a renderer builds once, keeps, and replays every frame.
 * Immutable, so a deferred draw may hold on to it. Pure; {@link QuadMeshRenderer} puts it on screen.
 *
 * <p>The builder has a hard cap chosen by the caller. What does not fit is left out and {@link #truncated} says so:
 * a mesh never grows with what it is asked to show.
 *
 * @since 1.38.0
 */
public final class QuadMesh {

    /** A mesh with nothing in it. */
    public static final QuadMesh EMPTY = builder(0).build();

    /** Face bits for {@link Builder#box}. */
    public static final int DOWN = 1;
    public static final int UP = 2;
    public static final int NORTH = 4;
    public static final int SOUTH = 8;
    public static final int WEST = 16;
    public static final int EAST = 32;
    public static final int ALL_FACES = 63;

    static final int POSITIONS = 12;
    static final int UVS = 8;
    static final int NORMALS = 3;

    private final int size;
    private final float[] positions;
    private final float[] uvs;
    private final float[] normals;
    private final int[] colours;
    private final boolean truncated;

    private QuadMesh(Builder from) {
        this.size = from.size;
        this.positions = Arrays.copyOf(from.positions, from.size * POSITIONS);
        this.uvs = Arrays.copyOf(from.uvs, from.size * UVS);
        this.normals = Arrays.copyOf(from.normals, from.size * NORMALS);
        this.colours = Arrays.copyOf(from.colours, from.size);
        this.truncated = from.truncated;
    }

    /** A builder that keeps at most {@code maxQuads} quads. */
    public static Builder builder(int maxQuads) {
        return new Builder(maxQuads);
    }

    /** How many quads there are. */
    public int size() {
        return this.size;
    }

    public boolean isEmpty() {
        return this.size == 0;
    }

    /** Whether quads were left out because the cap was reached. */
    public boolean truncated() {
        return this.truncated;
    }

    /** Coordinate {@code axis} (0 x, 1 y, 2 z) of corner {@code corner} (0 to 3) of a quad. */
    public float position(int quad, int corner, int axis) {
        return this.positions[quad * POSITIONS + corner * 3 + axis];
    }

    /** Texture coordinate {@code axis} (0 u, 1 v) of a corner. */
    public float uv(int quad, int corner, int axis) {
        return this.uvs[quad * UVS + corner * 2 + axis];
    }

    /** Component {@code axis} of a quad's normal. */
    public float normal(int quad, int axis) {
        return this.normals[quad * NORMALS + axis];
    }

    /** A quad's colour, ARGB. */
    public int colour(int quad) {
        return this.colours[quad];
    }

    /** Collects quads. Not thread-safe. */
    public static final class Builder {

        private final int maxQuads;
        private int size;
        private float[] positions = new float[0];
        private float[] uvs = new float[0];
        private float[] normals = new float[0];
        private int[] colours = new int[0];
        private boolean truncated;

        private Builder(int maxQuads) {
            this.maxQuads = Math.max(0, maxQuads);
        }

        /** Whether the cap is reached: a caller with a long loop may stop here. */
        public boolean full() {
            return this.size >= this.maxQuads;
        }

        /**
         * One quad with the whole texture on it. Corners go anticlockwise seen from the front: top left, bottom left,
         * bottom right, top right.
         */
        public Builder quad(float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3,
                float x4, float y4, float z4, int argb) {
            return quad(x1, y1, z1, x2, y2, z2, x3, y3, z3, x4, y4, z4, 0, 0, 1, 1, argb);
        }

        /** As the shorter form, with the part of the texture from (u0, v0) at the top left to (u1, v1). */
        public Builder quad(float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3,
                float x4, float y4, float z4, float u0, float v0, float u1, float v1, int argb) {
            if (full()) {
                this.truncated = true;
                return this;
            }
            grow();
            int p = this.size * POSITIONS;
            float[] at = this.positions;
            at[p] = x1;
            at[p + 1] = y1;
            at[p + 2] = z1;
            at[p + 3] = x2;
            at[p + 4] = y2;
            at[p + 5] = z2;
            at[p + 6] = x3;
            at[p + 7] = y3;
            at[p + 8] = z3;
            at[p + 9] = x4;
            at[p + 10] = y4;
            at[p + 11] = z4;
            int t = this.size * UVS;
            this.uvs[t] = u0;
            this.uvs[t + 1] = v0;
            this.uvs[t + 2] = u0;
            this.uvs[t + 3] = v1;
            this.uvs[t + 4] = u1;
            this.uvs[t + 5] = v1;
            this.uvs[t + 6] = u1;
            this.uvs[t + 7] = v0;
            // The diagonals' cross product: right for any flat quad, and for one with two corners in one place.
            float ax = x3 - x1;
            float ay = y3 - y1;
            float az = z3 - z1;
            float bx = x4 - x2;
            float by = y4 - y2;
            float bz = z4 - z2;
            float nx = ay * bz - az * by;
            float ny = az * bx - ax * bz;
            float nz = ax * by - ay * bx;
            float length = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
            int n = this.size * NORMALS;
            this.normals[n] = length > 0 ? nx / length : 0;
            this.normals[n + 1] = length > 0 ? ny / length : 1;
            this.normals[n + 2] = length > 0 ? nz / length : 0;
            this.colours[this.size] = argb;
            this.size++;
            return this;
        }

        /** The chosen faces of a box, each with the whole texture on it. */
        public Builder box(float x0, float y0, float z0, float x1, float y1, float z1, int faces, int argb) {
            if ((faces & DOWN) != 0) {
                quad(x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1, argb);
            }
            if ((faces & UP) != 0) {
                quad(x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0, argb);
            }
            if ((faces & NORTH) != 0) {
                quad(x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0, argb);
            }
            if ((faces & SOUTH) != 0) {
                quad(x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1, argb);
            }
            if ((faces & WEST) != 0) {
                quad(x0, y1, z0, x0, y0, z0, x0, y0, z1, x0, y1, z1, argb);
            }
            if ((faces & EAST) != 0) {
                quad(x1, y1, z1, x1, y0, z1, x1, y0, z0, x1, y1, z0, argb);
            }
            return this;
        }

        /** The twelve edges of a box as lines {@code width} thick (48 quads). */
        public Builder edges(float x0, float y0, float z0, float x1, float y1, float z1, float width, int argb) {
            float h = width / 2;
            int sides = ALL_FACES & ~(WEST | EAST);
            int around = ALL_FACES & ~(DOWN | UP);
            int along = ALL_FACES & ~(NORTH | SOUTH);
            for (int i = 0; i < 4; i++) {
                float y = (i & 1) == 0 ? y0 : y1;
                float z = (i & 2) == 0 ? z0 : z1;
                float x = (i & 1) == 0 ? x0 : x1;
                box(x0 - h, y - h, z - h, x1 + h, y + h, z + h, sides, argb);
                box(x - h, y0 - h, z - h, x + h, y1 + h, z + h, around, argb);
                float yy = (i & 2) == 0 ? y0 : y1;
                box(x - h, yy - h, z0 - h, x + h, yy + h, z1 + h, along, argb);
            }
            return this;
        }

        public QuadMesh build() {
            return new QuadMesh(this);
        }

        private void grow() {
            if (this.size < this.colours.length) {
                return;
            }
            int room = Math.min(this.maxQuads, Math.max(16, this.colours.length * 2));
            this.positions = Arrays.copyOf(this.positions, room * POSITIONS);
            this.uvs = Arrays.copyOf(this.uvs, room * UVS);
            this.normals = Arrays.copyOf(this.normals, room * NORMALS);
            this.colours = Arrays.copyOf(this.colours, room);
        }
    }
}
