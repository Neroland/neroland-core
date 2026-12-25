package za.co.neroland.nerolandcore.gallery;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelSubmitContext;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.world.phys.Vec3;

import za.co.neroland.nerolandcore.client.hologram.HologramRenderer;
import za.co.neroland.nerolandcore.client.hologram.HologramStyle;
import za.co.neroland.nerolandcore.client.mesh.QuadMesh;
import za.co.neroland.nerolandcore.client.mesh.QuadMeshRenderer;
import za.co.neroland.nerolandcore.client.tether.TetherRenderer;

/**
 * DEV ONLY: draws a sample hologram and a sample tether at a fixed place, because Core has no block of its own that
 * uses them. The {@code hologram_and_tether} gallery shot looks at it.
 */
public final class GalleryHologramScene implements ClientModInitializer {

    private static final int SIZE = 12;
    private static final double CELL = 4.0 / SIZE;
    private static final Vec3 TABLE = new Vec3(-1.5, 201.05, -39.5);
    private static final Vec3 POST_A = new Vec3(-4.5, 203.5, -39.5);
    private static final Vec3 POST_B = new Vec3(5.5, 203.5, -39.5);

    private final QuadMesh land = land();
    private final QuadMesh line = TetherRenderer.line(POST_B.subtract(POST_A), 11.0, TetherRenderer.WIDTH);

    @Override
    public void onInitializeClient() {
        if (Boolean.getBoolean("neroland.gallery.capture")) {
            LevelRenderEvents.COLLECT_SUBMITS.register(this::submit);
        }
    }

    private void submit(LevelSubmitContext context) {
        Vec3 camera = context.levelState().cameraRenderState.pos;
        PoseStack pose = context.poseStack();
        pose.pushPose();
        pose.translate(TABLE.x - camera.x, TABLE.y - camera.y, TABLE.z - camera.z);
        HologramRenderer.submit(land, HologramStyle.steady(0xD0FFFFFF), HologramRenderer.SCANLINES, pose,
                context.submitNodeCollector());
        pose.popPose();
        pose.pushPose();
        pose.translate(POST_A.x - camera.x, POST_A.y - camera.y, POST_A.z - camera.z);
        TetherRenderer.submit(line, QuadMeshRenderer.NO_TINT, QuadMeshRenderer.FULL_BRIGHT, pose,
                context.submitNodeCollector());
        pose.popPose();
    }

    /** A small made-up island, one box per cell. */
    private static QuadMesh land() {
        QuadMesh.Builder mesh = QuadMesh.builder(SIZE * SIZE * 5 + 48);
        for (int x = 0; x < SIZE; x++) {
            for (int z = 0; z < SIZE; z++) {
                double dx = (x + 0.5) / SIZE - 0.5;
                double dz = (z + 0.5) / SIZE - 0.5;
                double height = 1.3 * Math.exp(-14 * (dx * dx + dz * dz)) + 0.15 * Math.sin(x * 1.1) * Math.cos(z * 0.9);
                float top = (float) Math.max(0.06, height);
                int colour = height < 0.06 ? 0x903A7BFF : height < 0.7 ? 0xB04DE8C2 : 0xC0E8F6FF;
                mesh.box((float) (x * CELL), 0, (float) (z * CELL), (float) ((x + 1) * CELL), top,
                        (float) ((z + 1) * CELL), QuadMesh.ALL_FACES & ~QuadMesh.DOWN, colour);
            }
        }
        mesh.edges(0, 0, 0, 4, 1.8F, 4, 0.03F, 0xFFB07CFF);
        return mesh.build();
    }
}
