package za.co.neroland.nerolandcore.client.hologram;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

//? if >=1.21.11 {
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
//?} else {
/*import net.minecraft.client.renderer.RenderType;
*///?}
//? if >=1.21.9 {
import net.minecraft.client.renderer.SubmitNodeCollector;
//?} else {
/*import net.minecraft.client.renderer.MultiBufferSource;
*///?}
import net.minecraft.resources.Identifier;

import za.co.neroland.nerolandcore.NerolandCoreCommon;
import za.co.neroland.nerolandcore.client.mesh.QuadMesh;
import za.co.neroland.nerolandcore.client.mesh.QuadMeshRenderer;

/**
 * Draws a {@link QuadMesh} as a hologram: see-through, glowing in the dark, seen from both sides. Client only.
 *
 * <p>From a block entity or entity renderer, one call on every Minecraft line:
 * {@code HologramRenderer.submit(mesh, style, HologramRenderer.SCANLINES, poseStack, collector)}, where the last
 * argument is the renderer's {@code MultiBufferSource} below 1.21.9. A mod with its own collector shim for those lines
 * can use {@link #renderType} and {@link #draw} instead.
 *
 * <p>Build the mesh once and keep it in a {@link HologramCache}. A renderer must still cull by distance.
 *
 * @since 1.38.0
 */
public final class HologramRenderer {

    /** Plain white: the mesh's own colours, for icons and small shapes. */
    public static final Identifier PLAIN = texture("hologram_plain");

    /** Fine horizontal lines, across the whole height of each face. */
    public static final Identifier SCANLINES = texture("hologram_scanlines");

    private HologramRenderer() {
    }

    /** The render type to draw with, for one of the textures here or a mod's own. */
    public static RenderType renderType(Identifier texture) {
        //? if >=1.21.11 {
        return RenderTypes.entityTranslucentEmissive(texture);
        //?} else {
        /*return RenderType.entityTranslucentEmissive(texture);
        *///?}
    }

    //? if >=1.21.9 {
    /** Submits the mesh at the current pose, with one of the textures here or a mod's own. */
    public static void submit(QuadMesh mesh, HologramStyle style, Identifier texture, PoseStack poseStack,
            SubmitNodeCollector collector) {
        if (!mesh.isEmpty()) {
            collector.submitCustomGeometry(poseStack, renderType(texture),
                    (pose, consumer) -> draw(mesh, style, pose, consumer));
        }
    }
    //?} else {
    /*// Draws the mesh at the current pose, with one of the textures here or a mod's own.
    public static void submit(QuadMesh mesh, HologramStyle style, Identifier texture, PoseStack poseStack,
            MultiBufferSource buffers) {
        if (!mesh.isEmpty()) {
            draw(mesh, style, poseStack.last(), buffers.getBuffer(renderType(texture)));
        }
    }
    *///?}

    /** Writes the mesh in {@code style}. */
    public static void draw(QuadMesh mesh, HologramStyle style, PoseStack.Pose pose, VertexConsumer consumer) {
        for (int quad = 0; quad < mesh.size(); quad++) {
            float y = (mesh.position(quad, 0, 1) + mesh.position(quad, 2, 1)) / 2;
            int tint = QuadMeshRenderer.multiply(style.tint(), alpha(style.brightness(y)));
            QuadMeshRenderer.quad(mesh, quad, pose, consumer, QuadMeshRenderer.multiply(mesh.colour(quad), tint),
                    QuadMeshRenderer.FULL_BRIGHT, 0, 1, 0);
        }
    }

    private static int alpha(float brightness) {
        return Math.round(brightness * 255) << 24 | 0xFFFFFF;
    }

    private static Identifier texture(String name) {
        return Identifier.fromNamespaceAndPath(NerolandCoreCommon.MOD_ID, "textures/effect/" + name + ".png");
    }
}
