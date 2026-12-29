package za.co.neroland.nerolandcore.ore;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * An ore that is found in more than one rock and shows the one it is in ({@link OreHost}).
 *
 * @since 1.40.0
 */
public abstract class HostedOreBlock extends NeroOreBlock {

    protected HostedOreBlock(Properties properties) {
        // Vanilla makes the first value of each property the default: here the ore's first rock.
        super(properties);
    }

    /** The rocks of this ore. Asked while the block is still being constructed, so never from a field set there. */
    public abstract EnumProperty<OreHost> hostProperty();

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(hostProperty());
    }
}
