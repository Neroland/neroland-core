package za.co.neroland.nerolandcore.repair;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Implemented by a block, or by a block entity, that takes repairs from the Field Repair Kit
 * ({@code nerolandcore:field_repair_kit}). The block decides what a repair is worth: one kit is one call.
 *
 * <p>When both the block entity and the block implement this, the block entity answers.
 *
 * <p>Land claims are checked before the call. Anything else that may refuse a player (an owner, a lock) belongs in
 * the implementation, which answers {@link Result#REFUSED}.
 *
 * <p><b>Blocks that open a screen</b> on plain right-click must let the kit through: return {@code PASS} (or the
 * line's "try the item" result) from the use handler while {@link FieldRepairKitItem#isKit} is true for the held
 * stack. Otherwise the kit reaches the block only on a sneak-use.
 *
 * @since 1.38.0
 */
public interface FieldRepairable {

    /** What one kit did. */
    enum Result {
        /** Something was mended; the kit is used up. */
        REPAIRED,
        /** Nothing is damaged; the kit is kept and the player is told so. */
        NOT_NEEDED,
        /** This player may not repair this; the kit is kept and the player is told so. */
        REFUSED
    }

    /**
     * Repairs the block at {@code pos} by one kit's worth. Server side only. The kit is taken only for
     * {@link Result#REPAIRED}, so change nothing before answering anything else.
     */
    Result fieldRepair(ServerLevel level, BlockPos pos, BlockState state, ServerPlayer player);
}
