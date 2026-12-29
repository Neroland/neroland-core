package za.co.neroland.nerolandcore.wood;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Living Stairs (Core 1.41.0). Burns like other wood; see {@link WoodFire} for the
 * methods below.
 */
public class LivingWoodStairBlock extends StairBlock {

    public LivingWoodStairBlock(BlockState base, Properties properties) {
        super(base, properties);
    }

    public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
        return WoodFire.BURN;
    }

    public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
        return WoodFire.IGNITE;
    }

    public int getBurnOdds(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
        return WoodFire.BURN;
    }

    public int getIgniteOdds(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
        return WoodFire.IGNITE;
    }
}
