package za.co.neroland.nerolandcore.demo;

import java.util.List;

import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import za.co.neroland.nerolandcore.NerolandCoreCommon;
import za.co.neroland.nerolandcore.registry.ModBlocks;
import za.co.neroland.nerolandcore.registry.ModItems;

/**
 * Core's own small exhibit (Core 1.20.0): the shared material blocks, the shared storage blocks, and living wood
 * with Heartsap (1.41.0), each on a plinth with its name above it. Registered by Core in common init; it is always first.
 */
public final class CoreDemoModule implements DemoModule {

    private static final DemoFootprint FOOTPRINT = DemoFootprint.of(13, 15);

    @Override
    public String modId() {
        return NerolandCoreCommon.MOD_ID;
    }

    @Override
    public Component displayName() {
        return Component.translatable("demo.nerolandcore.core.name");
    }

    @Override
    public Identifier icon() {
        return Identifier.fromNamespaceAndPath(NerolandCoreCommon.MOD_ID, "textures/block/nero_alloy_block.png");
    }

    @Override
    public int sortOrder() {
        return 0;
    }

    @Override
    public DemoFootprint footprint() {
        return FOOTPRINT;
    }

    @Override
    public List<Component> guide() {
        return List.of(Component.translatable("demo.nerolandcore.core.guide.1"),
                Component.translatable("demo.nerolandcore.core.guide.2"));
    }

    @Override
    public void build(DemoBuildContext ctx) {
        // North row: the shared materials. Middle row: the shared storage blocks. South row: living wood.
        List<Block> materials = List.of(ModBlocks.NERO_ALLOY_BLOCK.get(), ModBlocks.STARSTEEL_BLOCK.get(),
                ModBlocks.FERRONICKEL_BLOCK.get(), ModBlocks.IRIDIUM_BLOCK.get(),
                ModBlocks.VOID_CRYSTAL_BLOCK.get(), ModBlocks.PLASMA_GLASS_BLOCK.get());
        List<Block> storage = List.of(ModBlocks.BATTERY.get(), ModBlocks.FLUID_TANK.get(), ModBlocks.GAS_TANK.get(),
                ModBlocks.ITEM_STORE.get(), ModBlocks.TRASH_CAN.get());
        row(ctx, materials, 1, 3, 2);
        row(ctx, storage, 2, 7, 2);
        ctx.label(ctx.at(6, 5, 1), Component.translatable("demo.nerolandcore.core.label.materials"));
        ctx.label(ctx.at(6, 5, 9), Component.translatable("demo.nerolandcore.core.label.storage"));
        // A second block of planks carries the Heartsap in a frame on its south side.
        List<Block> livingWood = List.of(ModBlocks.LIVING_PLANKS.get(), ModBlocks.LIVING_STAIRS.get(),
                ModBlocks.LIVING_SLAB.get());
        row(ctx, livingWood, 3, 11, 2);
        ctx.set(ctx.at(9, 1, 11), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
        ctx.set(ctx.at(9, 2, 11), ModBlocks.LIVING_PLANKS.get().defaultBlockState());
        ItemStack heartsap = new ItemStack(ModItems.HEARTSAP.get());
        ItemFrame frame = new ItemFrame(ctx.level(), ctx.at(9, 2, 12), Direction.SOUTH);
        frame.setItem(heartsap, false);
        ctx.level().addFreshEntity(frame);
        name(ctx, 9, 11, 1.2D, heartsap.getHoverName());
        ctx.label(ctx.at(6, 5, 13), Component.translatable("demo.nerolandcore.core.label.living_wood"));
    }

    private static void row(DemoBuildContext ctx, List<Block> blocks, int startX, int z, int step) {
        for (int i = 0; i < blocks.size(); i++) {
            int x = startX + i * step;
            ctx.set(ctx.at(x, 1, z), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
            ctx.set(ctx.at(x, 2, z), blocks.get(i).defaultBlockState());
            // High enough that the label stand's eyes clear the block (or the name is drawn dark), and every other
            // name higher still, so neighbours with long names stay readable.
            double lift = i % 2 == 0 ? 0.8D : 1.2D;
            name(ctx, x, z, lift, blocks.get(i).getName());
        }
    }

    private static void name(DemoBuildContext ctx, int x, int z, double lift, Component name) {
        DemoBuildContext.label(ctx.level(), Vec3.atBottomCenterOf(ctx.at(x, 3, z)).add(0.0D, lift, 0.0D), name);
    }
}
