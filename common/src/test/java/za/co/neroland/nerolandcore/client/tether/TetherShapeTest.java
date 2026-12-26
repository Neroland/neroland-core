package za.co.neroland.nerolandcore.client.tether;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import za.co.neroland.nerolandcore.client.mesh.QuadMesh;

class TetherShapeTest {

    private static double length(float[] points) {
        double sum = 0;
        for (int i = 3; i < points.length; i += 3) {
            sum += Math.sqrt(Math.pow(points[i] - points[i - 3], 2) + Math.pow(points[i + 1] - points[i - 2], 2)
                    + Math.pow(points[i + 2] - points[i - 1], 2));
        }
        return sum;
    }

    @Test
    void aTautLineIsStraight() {
        assertEquals(0, TetherShape.sag(10, 10));
        assertEquals(0, TetherShape.sag(12, 10));
        assertEquals(0, TetherShape.sag(Double.NaN, 10));
        assertArrayEquals(new float[] {0, 0, 0, 1, 2, 3, 2, 4, 6}, TetherShape.curve(2, 4, 6, 0, 2));
    }

    @Test
    void aSlackLineHangsAboutAsLongAsItIs() {
        for (double distance : new double[] {0.01, 2, 5, 8, 9.5}) {
            double drawn = length(TetherShape.curve(distance, 0, 0, TetherShape.sag(distance, 10), 32));
            assertEquals(10, drawn, 0.05, "over " + distance);
        }
        assertEquals(5, TetherShape.sag(0, 10), 1.0E-4);
    }

    @Test
    void everySideOfTheCordLooksOutwards() {
        double[][] ends = {{6, 0, 0}, {0, 0, -6}, {3, 5, 2}, {0, 7, 0}, {0, -7, 0}};
        for (double[] end : ends) {
            float[] points = TetherShape.curve(end[0], end[1], end[2], 0.5, 8);
            QuadMesh cord = TetherShape.cord(points, 0.1F);
            assertEquals(32, cord.size());
            for (int quad = 0; quad < cord.size(); quad++) {
                int p = quad / 4 * 3;
                double out = 0;
                for (int axis = 0; axis < 3; axis++) {
                    double side = (cord.position(quad, 0, axis) + cord.position(quad, 1, axis)
                            + cord.position(quad, 2, axis) + cord.position(quad, 3, axis)) / 4;
                    out += (side - (points[p + axis] + points[p + 3 + axis]) / 2.0) * cord.normal(quad, axis);
                }
                assertTrue(out > 0.02, "end " + end[0] + "," + end[1] + "," + end[2] + " quad " + quad + " " + out);
            }
        }
    }

    @Test
    void piecesAreCapped() {
        assertEquals(4, TetherShape.segments(0.5));
        assertEquals(TetherShape.MAX_SEGMENTS, TetherShape.segments(500));
        assertTrue(TetherShape.cord(new float[] {0, 0, 0}, 0.1F).isEmpty());
    }
}
