package za.co.neroland.nerolandcore.repair;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.ore.TooltipItem;
import za.co.neroland.nerolandcore.protection.ClaimChecks;
import za.co.neroland.nerolandcore.sideconfig.ConfiguratorItem;

/**
 * The Field Repair Kit ({@code nerolandcore:field_repair_kit}): used on a {@link FieldRepairable} block it mends one
 * kit's worth and is used up. On any other block it does nothing.
 *
 * <p>Everything is decided on the server; feedback is on the action bar. No player identity is read, stored or
 * logged (POPIA/GDPR).
 *
 * @since 1.38.0
 */
public class FieldRepairKitItem extends TooltipItem {

    public FieldRepairKitItem(Properties properties) {
        super(properties, "item.nerolandcore.field_repair_kit.tooltip", ChatFormatting.GRAY);
    }

    /** Whether {@code stack} is a repair kit, for blocks that let it through their own use handler. */
    public static boolean isKit(ItemStack stack) {
        return stack.getItem() instanceof FieldRepairKitItem;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return tryRepair(context.getLevel(), context.getClickedPos(), context.getPlayer(), context.getItemInHand());
    }

    /**
     * Uses {@code kit} on the block at {@code pos}: the whole behaviour of the item, for a block whose own use handler
     * runs first. {@code PASS} means that the block takes no repairs.
     */
    public static InteractionResult tryRepair(Level level, BlockPos pos, @Nullable Player player, ItemStack kit) {
        BlockState state = level.getBlockState(pos);
        FieldRepairable target = targetAt(level, pos, state);
        if (target == null || player == null || !isKit(kit)) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
            FieldRepairable.Result result = ClaimChecks.mayInteract(serverPlayer, serverLevel, pos)
                    ? target.fieldRepair(serverLevel, pos, state, serverPlayer)
                    : FieldRepairable.Result.REFUSED;
            if (result == FieldRepairable.Result.REPAIRED) {
                if (!player.getAbilities().instabuild) {
                    kit.shrink(1);
                }
                serverLevel.playSound(null, pos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 0.8F, 1.1F);
            }
            ConfiguratorItem.tell(player, Component.translatable(messageKey(result)));
        }
        return InteractionResult.SUCCESS;
    }

    /** The action-bar line for a result. */
    static String messageKey(FieldRepairable.Result result) {
        return switch (result) {
            case REPAIRED -> "message.nerolandcore.repair.done";
            case NOT_NEEDED -> "message.nerolandcore.repair.not_needed";
            case REFUSED -> "message.nerolandcore.repair.refused";
        };
    }

    @Nullable
    private static FieldRepairable targetAt(Level level, BlockPos pos, BlockState state) {
        if (level.getBlockEntity(pos) instanceof FieldRepairable blockEntity) {
            return blockEntity;
        }
        return state.getBlock() instanceof FieldRepairable block ? block : null;
    }
}
