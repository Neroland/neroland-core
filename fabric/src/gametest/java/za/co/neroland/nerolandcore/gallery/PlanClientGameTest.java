package za.co.neroland.nerolandcore.gallery;

import java.util.List;
import java.util.Map;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import za.co.neroland.nerolandcore.plan.Placement;
import za.co.neroland.nerolandcore.plan.Plan;
import za.co.neroland.nerolandcore.plan.PlanBlocks;
import za.co.neroland.nerolandcore.plan.PlanCode;
import za.co.neroland.nerolandcore.plan.PlanLimits;
import za.co.neroland.nerolandcore.plan.PlanProblem;
import za.co.neroland.nerolandcore.plan.PlanResult;

/**
 * The world side of plans with the real blocks: {@code :fabric:26.4.1:testPlans}. Builds a small room, draws it, shares
 * it as a code, builds the code again turned four ways and compares every block.
 */
@SuppressWarnings("UnstableApiUsage")
public final class PlanClientGameTest implements FabricClientGameTest {

    @Override
    public void runTest(ClientGameTestContext context) {
        if (!Boolean.getBoolean("neroland.plans.test")) {
            return;
        }
        text();
        turning();
        materials();
        try (TestSingleplayerContext game = context.worldBuilder().create()) {
            game.getServer().runOnServer(server -> room(server.overworld()));
        }
        System.out.println("[plans] passed");
    }

    private static void text() {
        BlockState stairs = Blocks.OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.EAST);
        same("minecraft:oak_stairs[facing=east]",
                PlanBlocks.text(stairs.setValue(BlockStateProperties.WATERLOGGED, true)));
        same(stairs, PlanBlocks.state("minecraft:oak_stairs[facing=east]"));
        BlockState hanging = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
        same(hanging, PlanBlocks.state(PlanBlocks.text(hanging)));
        // A stranger's code gives nothing away.
        for (String bad : List.of("minecraft:bedrock", "minecraft:command_block", "minecraft:water", "minecraft:air",
                "minecraft:glow_lichen", "nosuch:block[facing=up]", "Not An Id", "")) {
            same(null, PlanBlocks.state(bad));
        }
        same(Blocks.WHEAT.defaultBlockState(), PlanBlocks.state("minecraft:wheat[age=7]"));
        same(Blocks.OAK_DOOR.defaultBlockState(), PlanBlocks.state("minecraft:oak_door[half=upper,open=true]"));
        same(Blocks.STONE.defaultBlockState(), PlanBlocks.state("minecraft:stone[=,x=]"));
        same(true, PlanBlocks.state("minecraft:oak_leaves").getValue(BlockStateProperties.PERSISTENT));
    }

    private static void turning() {
        BlockState stairs = Blocks.OAK_STAIRS.defaultBlockState();
        same(Direction.EAST, PlanBlocks.turned(stairs, 1).getValue(StairBlock.FACING));
        same(stairs, PlanBlocks.turned(stairs, 4));
        same(false, PlanBlocks.stands(stairs, PlanBlocks.turned(stairs, 1)));
        same(true, PlanBlocks.stands(stairs.setValue(BlockStateProperties.WATERLOGGED, true), stairs));
    }

    private static void materials() {
        Plan plan = new Plan.Builder().add(0, 0, 0, "minecraft:stone_slab[type=double]")
                .add(1, 0, 0, "minecraft:candle[candles=3]").add(2, 0, 0, "minecraft:wall_torch[facing=east]")
                .add(3, 0, 0, "gone:chair[facing=east]").add(4, 0, 0, "gone:chair").add(5, 0, 0, "minecraft:oak_door")
                .build(0, PlanLimits.ROOM).plan();
        Map<Item, Integer> wanted = Map.of(Items.STONE_SLAB, 2, Items.CANDLE, 3, Items.TORCH, 1, Items.OAK_DOOR, 1);
        same(wanted, PlanBlocks.materials(plan));
        same(List.of("gone:chair"), PlanBlocks.missing(plan));
    }

    private static void room(ServerLevel level) {
        BlockPos corner = level.getRespawnData().pos().above(20);
        for (int x = 0; x < 5; x++) {
            for (int z = 0; z < 6; z++) {
                level.setBlock(corner.offset(x, 0, z), Blocks.STONE.defaultBlockState(), Block.UPDATE_ALL);
            }
        }
        place(level, corner.offset(1, 1, 1), PlanBlocks.state("minecraft:oak_door[facing=west,hinge=right]"));
        // Any bed of the game, whatever its colours are called in this version.
        place(level, corner.offset(3, 1, 2), PlanBlocks.state("minecraft:red_bed[facing=south]"));
        place(level, corner.offset(1, 1, 4), PlanBlocks.state("minecraft:chest[facing=east]"));
        place(level, corner.offset(3, 1, 0), PlanBlocks.state("minecraft:oak_stairs[facing=west]"));
        level.setBlock(corner.offset(4, 1, 5), Blocks.BEDROCK.defaultBlockState(), Block.UPDATE_ALL);

        PlanResult drawn = PlanBlocks.capture(level, corner.offset(4, 3, 5), corner, 2, PlanLimits.ROOM, state -> true);
        same(1, drawn.leftOut());
        Plan plan = drawn.plan();
        same(34, plan.cells().size());
        same(1, PlanBlocks.materials(plan).get(Items.OAK_DOOR));

        // Half a door outside the box is no door.
        PlanResult cut = PlanBlocks.capture(level, corner, corner.offset(4, 1, 5), 2, PlanLimits.ROOM, state -> true);
        same(33, cut.plan().cells().size());
        same(2, cut.leftOut());
        same(4, PlanBlocks.capture(level, corner.above(), corner.offset(4, 3, 5), 2, PlanLimits.ROOM,
                state -> !state.is(Blocks.CHEST)).plan().cells().size() + 1);
        same(PlanProblem.TOO_LARGE, PlanBlocks.capture(level, corner, corner.offset(40, 1, 1), 2, PlanLimits.ROOM,
                state -> true).problem());
        same(PlanProblem.NOT_LOADED, PlanBlocks.capture(level, corner.offset(90_000, 0, 0),
                corner.offset(90_002, 1, 1), 2, PlanLimits.ROOM, state -> true).problem());

        Plan shared = PlanCode.decode(PlanCode.encode(plan), PlanLimits.ROOM).plan();
        same(plan, shared);
        for (int turns = 0; turns < 4; turns++) {
            Placement at = Placement.at(shared, corner.getX(), corner.getY() + 8 * (turns + 1), corner.getZ(), turns);
            List<BlockState> states = PlanBlocks.states(shared);
            for (Plan.Cell cell : shared.cells()) {
                place(level, place(at, cell), PlanBlocks.turned(states.get(cell.block()), turns));
            }
            for (Plan.Cell cell : shared.cells()) {
                BlockState wanted = PlanBlocks.turned(states.get(cell.block()), turns);
                for (PlanBlocks.Part part : PlanBlocks.parts(wanted)) {
                    BlockState world = level.getBlockState(place(at, cell).offset(part.offset()));
                    if (!PlanBlocks.stands(world, part.state())) {
                        throw new AssertionError("turned " + turns + ": " + part.state() + " but was " + world);
                    }
                }
            }
        }
    }

    private static BlockPos place(Placement at, Plan.Cell cell) {
        return new BlockPos(at.worldX(cell.x(), cell.z()), at.worldY(cell.y()), at.worldZ(cell.x(), cell.z()));
    }

    private static void place(ServerLevel level, BlockPos pos, BlockState state) {
        for (PlanBlocks.Part part : PlanBlocks.parts(state)) {
            level.setBlock(pos.offset(part.offset()), part.state(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    private static void same(Object wanted, Object got) {
        if (!java.util.Objects.equals(wanted, got)) {
            throw new AssertionError("expected " + wanted + " but was " + got);
        }
    }
}
