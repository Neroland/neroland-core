package za.co.neroland.nerolandcore.client.mesh;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.texture.OverlayTexture;

/**
 * Writes a {@link QuadMesh} into a vertex consumer of any entity render type, on every Minecraft line. Client only.
 *
 * <p>Works the same from a block entity or entity renderer: from 1.21.9 inside
 * {@code collector.submitCustomGeometry(poseStack, type, (pose, consumer) -> ...)}, below with
 * {@code buffers.getBuffer(type)} and {@code poseStack.last()}.
 *
 * @since 1.38.0
 */
public final class QuadMeshRenderer {

    /** Full block and sky light. */
    public static final int FULL_BRIGHT = 0x00F000F0;

    /** A tint that changes nothing. */
    public static final int NO_TINT = 0xFFFFFFFF;

    private QuadMeshRenderer() {
    }

    /** Draws the mesh with its own normals, so the game shades it like a model. */
    public static void draw(QuadMesh mesh, PoseStack.Pose pose, VertexConsumer consumer, int tint, int light) {
        for (int quad = 0; quad < mesh.size(); quad++) {
            quad(mesh, quad, pose, consumer, multiply(mesh.colour(quad), tint), light,
                    mesh.normal(quad, 0), mesh.normal(quad, 1), mesh.normal(quad, 2));
        }
    }

    /** One quad of the mesh in {@code argb}. */
    public static void quad(QuadMesh mesh, int quad, PoseStack.Pose pose, VertexConsumer consumer, int argb,
            int light, float nx, float ny, float nz) {
        for (int corner = 0; corner < 4; corner++) {
            vertex(consumer, pose, mesh.position(quad, corner, 0), mesh.position(quad, corner, 1),
                    mesh.position(quad, corner, 2), mesh.uv(quad, corner, 0), mesh.uv(quad, corner, 1), argb, light,
                    nx, ny, nz);
        }
    }

    /** Two ARGB colours multiplied channel by channel. */
    public static int multiply(int a, int b) {
        if (b == NO_TINT) {
            return a;
        }
        return channel(a, b, 24) | channel(a, b, 16) | channel(a, b, 8) | channel(a, b, 0);
    }

    private static int channel(int a, int b, int shift) {
        return ((a >>> shift & 0xFF) * (b >>> shift & 0xFF) + 127) / 255 << shift;
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z, float u,
            float v, int argb, int light, float nx, float ny, float nz) {
        int a = argb >>> 24;
        int r = argb >> 16 & 0xFF;
        int g = argb >> 8 & 0xFF;
        int b = argb & 0xFF;
        //? if >=1.21 {
        consumer.addVertex(pose, x, y, z).setColor(r, g, b, a).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light).setNormal(pose, nx, ny, nz);
        //?} else if >=1.20.5 {
        /*consumer.vertex(pose.pose(), x, y, z).color(r, g, b, a).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(light).normal(pose, nx, ny, nz).endVertex();
        *///?} else {
        /*consumer.vertex(pose.pose(), x, y, z).color(r, g, b, a).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(light).normal(pose.normal(), nx, ny, nz).endVertex();
        *///?}
    }
}
