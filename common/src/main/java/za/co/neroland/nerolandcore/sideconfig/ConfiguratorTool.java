package za.co.neroland.nerolandcore.sideconfig;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;

/**
 * A handheld configurator that can interact with targets belonging to other mods. Core's own is
 * {@link ConfiguratorItem}; a block entity takes part by implementing {@link Target},
 * {@link PowerReadout} or {@link Tunable}.
 */
public interface ConfiguratorTool {

    interface PowerReadout {
        void showPower(ServerPlayer player, long tick);
    }

    interface Target {
        InteractionResult configure(UseOnContext context);
    }

    /**
     * A block entity with one extra setting the Configurator copies and pastes alongside its side config,
     * such as NeroTech's overclock preset. Copy stores {@link #configuratorTuning()} on the tool; paste hands
     * it back through {@link #applyConfiguratorTuning(int)} on any block entity that implements this,
     * whatever its type. The value is the implementer's own encoding (an ordinal, say), and must be zero or
     * more: a negative value means "nothing to copy". Called on the server only.
     *
     * @since 1.33.0
     */
    interface Tunable {
        /** The setting to copy, zero or more; negative when there is nothing to copy. */
        int configuratorTuning();

        /** Applies a copied setting. Clamp or ignore a value this block does not know. */
        void applyConfiguratorTuning(int tuning);
    }

    static InteractionResult useTarget(UseOnContext context) {
        var level = context.getLevel();
        var pos = context.getClickedPos();
        var entity = level.getBlockEntity(pos);
        if (level instanceof ServerLevel serverLevel && context.getPlayer() instanceof ServerPlayer player
                && !player.mayInteract(serverLevel, pos)) {
            return InteractionResult.FAIL;
        }
        if (entity instanceof Target target) {
            InteractionResult result = target.configure(context);
            if (result != InteractionResult.PASS) {
                return result;
            }
        }
        if (context.isSecondaryUseActive() && entity instanceof PowerReadout readout) {
            if (context.getPlayer() instanceof ServerPlayer player) {
                readout.showPower(player, level.getGameTime());
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    static InteractionResult useMachine(UseOnContext context) {
        var level = context.getLevel();
        var pos = context.getClickedPos();
        if (!(level.getBlockEntity(pos) instanceof SideConfigured machine)
                || machine.sideConfig().config().channels().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (context.getPlayer() instanceof ServerPlayer player) {
            var side = context.getClickedFace();
            var config = machine.sideConfig().config();
            Channel channel = config.has(Channel.ITEM) ? Channel.ITEM
                    : config.has(Channel.ENERGY) ? Channel.ENERGY : config.channels().keySet().iterator().next();
            SideMode mode = context.isSecondaryUseActive()
                    ? Configurator.read(level, pos, side, channel) : Configurator.cycle(level, pos, side, channel);
            if (mode != null) {
                //? if >=1.21.6 {
                player.sendSystemMessage(Component.translatable("item.nerolandcore.configurator.face",
                        channel.lowerName(), side.getName(), mode.lowerName()), true);
                //?} else {
                /*player.displayClientMessage(Component.translatable("item.nerolandcore.configurator.face",
                        channel.lowerName(), side.getName(), mode.lowerName()), true);
                *///?}
            }
        }
        return InteractionResult.SUCCESS;
    }
}
