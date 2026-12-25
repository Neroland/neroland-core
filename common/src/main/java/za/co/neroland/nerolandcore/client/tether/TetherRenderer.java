package za.co.neroland.nerolandcore.client.tether;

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
import net.minecraft.world.phys.Vec3;

import za.co.neroland.nerolandcore.NerolandCoreCommon;
import za.co.neroland.nerolandcore.client.mesh.QuadMesh;
import za.co.neroland.nerolandcore.client.mesh.QuadMeshRenderer;

/**
 * Draws the line of a tether as a braided cord. Client only; {@code tether.TetherRules} is the server's half.
 *
 * <p>The pose is at the first end; the other end is given relative to it:
 * <pre>{@code
 * QuadMesh line = TetherRenderer.line(toOtherEnd, lineLength, TetherRenderer.WIDTH);
 * TetherRenderer.submit(line, tint, light, poseStack, collector);
 * }</pre>
 * The last argument is the renderer's {@code MultiBufferSource} below 1.21.9. A mod with its own collector shim for
 * those lines can use {@link #renderType} and {@link #draw} instead.
 *
 * @since 1.38.0
 */
public final class TetherRenderer {

    /** A usual thickness, one pixel and a half. */
    public static final float WIDTH = 1.5F / 16;

    /** The braided cord, in greys, so a tint gives the colour. */
    public static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(NerolandCoreCommon.MOD_ID, "textures/entity/tether.png");

    private TetherRenderer() {
    }

    /** The render type to draw a line with. */
    public static RenderType renderType() {
        //? if >=1.21.11 {
        return RenderTypes.entitySolid(TEXTURE);
        //?} else {
        /*return RenderType.entitySolid(TEXTURE);
        *///?}
    }

    /**
     * The line from the origin to {@code to}, hanging as far as a line of {@code lineLength} does over that distance.
     */
    public static QuadMesh line(Vec3 to, double lineLength, float width) {
        double distance = to.length();
        return TetherShape.cord(TetherShape.curve(to.x, to.y, to.z, TetherShape.sag(distance, lineLength),
                TetherShape.segments(distance)), width);
    }

    //? if >=1.21.9 {
    /** Submits a line at the current pose in {@code tint}, lit by {@code light} (packed). */
    public static void submit(QuadMesh line, int tint, int light, PoseStack poseStack,
            SubmitNodeCollector collector) {
        if (!line.isEmpty()) {
            collector.submitCustomGeometry(poseStack, renderType(),
                    (pose, consumer) -> draw(line, pose, consumer, tint, light));
        }
    }
    //?} else {
    /*// Draws a line at the current pose in {@code tint}, lit by {@code light} (packed).
    public static void submit(QuadMesh line, int tint, int light, PoseStack poseStack, MultiBufferSource buffers) {
        if (!line.isEmpty()) {
            draw(line, poseStack.last(), buffers.getBuffer(renderType()), tint, light);
        }
    }
    *///?}

    /** Writes a line in {@code tint} (ARGB), lit by {@code light} (packed). */
    public static void draw(QuadMesh line, PoseStack.Pose pose, VertexConsumer consumer, int tint, int light) {
        QuadMeshRenderer.draw(line, pose, consumer, tint | 0xFF000000, light);
    }
}
