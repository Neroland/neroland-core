package za.co.neroland.nerolandcore.client.mesh;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class QuadMeshTest {

    @Test
    void everyFaceOfABoxLooksOutwards() {
        QuadMesh box = QuadMesh.builder(6).box(0, 0, 0, 2, 3, 4, QuadMesh.ALL_FACES, 0xFF112233).build();
        assertEquals(6, box.size());
        assertFalse(box.truncated());
        float[] middle = {1, 1.5F, 2};
        for (int quad = 0; quad < 6; quad++) {
            float out = 0;
            for (int axis = 0; axis < 3; axis++) {
                float centre = (box.position(quad, 0, axis) + box.position(quad, 2, axis)) / 2;
                out += (centre - middle[axis]) * box.normal(quad, axis);
            }
            assertTrue(out > 0.9F, "face " + quad);
            assertEquals(0xFF112233, box.colour(quad));
        }
    }

    @Test
    void sideFacesHaveTheTopOfTheTextureOnTop() {
        QuadMesh box = QuadMesh.builder(6)
                .box(0, 0, 0, 1, 1, 1, QuadMesh.ALL_FACES & ~(QuadMesh.UP | QuadMesh.DOWN), -1).build();
        for (int quad = 0; quad < box.size(); quad++) {
            for (int corner = 0; corner < 4; corner++) {
                assertEquals(1 - box.position(quad, corner, 1), box.uv(quad, corner, 1));
            }
        }
    }

    @Test
    void theCapHoldsAndIsReported() {
        QuadMesh.Builder builder = QuadMesh.builder(40);
        for (int i = 0; i < 100; i++) {
            builder.box(i, 0, 0, i + 1, 1, 1, QuadMesh.ALL_FACES, -1);
        }
        assertTrue(builder.full());
        QuadMesh mesh = builder.build();
        assertEquals(40, mesh.size());
        assertTrue(mesh.truncated());
        assertTrue(QuadMesh.EMPTY.isEmpty());
    }

    @Test
    void edgesAreTwelveLinesOfFourSides() {
        QuadMesh mesh = QuadMesh.builder(100).edges(0, 0, 0, 1, 1, 1, 0.1F, -1).build();
        assertEquals(48, mesh.size());
        float lowest = 1;
        float highest = 0;
        for (int quad = 0; quad < mesh.size(); quad++) {
            for (int corner = 0; corner < 4; corner++) {
                lowest = Math.min(lowest, mesh.position(quad, corner, 1));
                highest = Math.max(highest, mesh.position(quad, corner, 1));
            }
        }
        assertEquals(-0.05F, lowest, 1.0E-6F);
        assertEquals(1.05F, highest, 1.0E-6F);
    }

    @Test
    void aFinishedMeshDoesNotChange() {
        QuadMesh.Builder builder = QuadMesh.builder(10).box(0, 0, 0, 1, 1, 1, QuadMesh.UP, -1);
        QuadMesh first = builder.build();
        builder.box(0, 0, 0, 1, 1, 1, QuadMesh.DOWN, 0);
        assertEquals(1, first.size());
        assertEquals(-1, first.colour(0));
    }

    @Test
    void coloursMultiplyByChannel() {
        assertEquals(0x80FF4020, QuadMeshRenderer.multiply(0x80FF4020, QuadMeshRenderer.NO_TINT));
        assertEquals(0x80800000, QuadMeshRenderer.multiply(0xFFFF4020, 0x80800000));
    }
}
