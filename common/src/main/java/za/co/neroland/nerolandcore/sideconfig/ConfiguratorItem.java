package za.co.neroland.nerolandcore.sideconfig;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.ore.TooltipItem;
import za.co.neroland.nerolandcore.registry.ModDataComponents;

/**
 * The Configurator ({@code nerolandcore:configurator}): the one wrench for Core's universal machine side
 * configuration, shared by every Nero mod. Every handler routes into {@link Configurator}, so validation and
 * the routing model stay in one place.
 *
 * <p>Controls (all server side, feedback on the action bar):
 * <ul>
 *   <li><b>Right-click a block</b>: first the block entity's own {@link ConfiguratorTool.Target} hook (and the
 *       sneak {@link ConfiguratorTool.PowerReadout}), through {@link ConfiguratorTool#useTarget}; a hook that
 *       answers anything but {@code PASS} wins.</li>
 *   <li><b>Configure mode, right-click a machine face</b>: cycle that face's mode ({@link Configurator#cycle});
 *       <b>sneak + right-click</b> reads it ({@link Configurator#read}).</li>
 *   <li><b>Copy/paste mode</b>: right-click copies the machine's whole side config, plus its
 *       {@link ConfiguratorTool.Tunable} setting when it has one; sneak + right-click pastes onto any machine.
 *       Each copied channel lands only where the target declares that channel ({@link Configurator#apply}), and
 *       the setting lands on any {@code Tunable} target. A paste with nothing compatible says so.</li>
 *   <li><b>Right-click the air</b> (or a block nothing above handles): select the channel, cycling automatic,
 *       items, fluids, gas, power. <b>Sneak + right-click the air</b>: toggle configure and copy/paste mode.</li>
 * </ul>
 *
 * <p><b>Channel:</b> cycle and read use the selected channel when the machine declares it, else the machine's
 * item channel, else its power channel, else its first declared channel.
 *
 * <p><b>Machine blocks that open a GUI</b> on plain right-click must let the wrench through, by returning
 * {@code PASS} (or the line's "try the item" result) from their use handler while a
 * {@link ConfiguratorTool} is held; otherwise only the sneak interactions reach this item.
 *
 * <p>Other mods' {@code Target} hooks may keep the first end of a pending link on the stack through
 * {@link #linkSource(ItemStack)} and {@link #setLinkSource(ItemStack, ConfiguratorState.Link)}, read the
 * selected channel through {@link #selectedChannel(ItemStack)} and answer the player through
 * {@link #tell(Player, Component)}.
 *
 * <p>Reads and writes world routing data and the stack only; no player identity is read, stored or logged
 * (POPIA/GDPR).
 *
 * @since 1.33.0
 */
public class ConfiguratorItem extends TooltipItem implements ConfiguratorTool {

    private static final String KEY = "item.nerolandcore.configurator";

    public ConfiguratorItem(Properties properties) {
        super(properties, KEY + ".tooltip", ChatFormatting.GRAY);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        InteractionResult targetResult = ConfiguratorTool.useTarget(context);
        if (targetResult != InteractionResult.PASS) {
            return targetResult;
        }
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        SideConfigComponent comp = componentAt(level, pos);
        if (comp == null) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        ItemStack stack = context.getItemInHand();
        ConfiguratorState state = state(stack);
        if (state.copyPaste()) {
            return context.isSecondaryUseActive()
                    ? paste(context, level, pos, state)
                    : copy(context, level, pos, state);
        }
        Direction side = context.getClickedFace();
        Channel channel = targetChannel(comp, state.selectedChannel());
        if (context.isSecondaryUseActive()) {
            SideMode mode = channel == null ? null : Configurator.read(level, pos, side, channel);
            if (mode == null || channel == null) {
                tell(context.getPlayer(), Component.translatable(KEY + ".not_configurable"));
            } else {
                tell(context.getPlayer(), Component.translatable(KEY + ".read",
                        channelName(channel), side.getName(), mode.lowerName()));
            }
            return InteractionResult.SUCCESS;
        }
        SideMode next = channel == null ? null : Configurator.cycle(level, pos, side, channel);
        if (next == null || channel == null) {
            tell(context.getPlayer(), Component.translatable(KEY + ".not_configurable"));
        } else {
            tell(context.getPlayer(), Component.translatable(KEY + ".cycled",
                    channelName(channel), side.getName(), next.lowerName()));
        }
        return InteractionResult.SUCCESS;
    }

    /** Away from a configurable machine: plain use selects the channel, sneak use toggles the mode. */
    //? if >=1.21.2 {
    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
    //?} else {
    /*// Before 1.21.2 Item.use returns the held stack with the result.
    @Override
    public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level level, Player player,
            InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        return useResult(level, player, hand) == InteractionResult.PASS
                ? net.minecraft.world.InteractionResultHolder.pass(held)
                : net.minecraft.world.InteractionResultHolder.sidedSuccess(held, level.isClientSide());
    }

    private InteractionResult useResult(Level level, Player player, InteractionHand hand) {
    *///?}
        if (!level.isClientSide()) {
            ItemStack stack = player.getItemInHand(hand);
            ConfiguratorState current = state(stack);
            if (player.isSecondaryUseActive()) {
                ConfiguratorState toggled = current.toggled();
                setState(stack, toggled);
                tell(player, Component.translatable(toggled.copyPaste()
                        ? KEY + ".mode.copy_paste" : KEY + ".mode.configure"));
            } else {
                ConfiguratorState next = current.withNextChannel();
                setState(stack, next);
                Channel channel = next.selectedChannel();
                tell(player, Component.translatable(KEY + ".channel",
                        channel == null ? Component.translatable(KEY + ".channel.auto") : channelName(channel)));
            }
        }
        return InteractionResult.SUCCESS;
    }

    // --- copy / paste -----------------------------------------------------------------------------------

    private InteractionResult copy(UseOnContext context, Level level, BlockPos pos, ConfiguratorState state) {
        Map<Channel, Integer> packed = Configurator.snapshot(level, pos);
        if (packed == null) {
            tell(context.getPlayer(), Component.translatable(KEY + ".not_configurable"));
            return InteractionResult.SUCCESS;
        }
        String typeKey = typeKey(level, pos);
        int tuning = ConfiguratorState.Snapshot.NO_TUNING;
        if (level.getBlockEntity(pos) instanceof ConfiguratorTool.Tunable tunable) {
            tuning = Math.max(ConfiguratorState.Snapshot.NO_TUNING, tunable.configuratorTuning());
        }
        setState(context.getItemInHand(), state.withClipboard(ConfiguratorState.Snapshot.of(typeKey, packed, tuning)));
        tell(context.getPlayer(), Component.translatable(KEY + ".copied", typeKey));
        return InteractionResult.SUCCESS;
    }

    /**
     * Paste onto a machine of any type: each copied channel is applied only where the target declares it, and
     * a copied tuning lands on any {@link ConfiguratorTool.Tunable} target. Nothing compatible still reports
     * the mismatch, so a paste that does nothing never looks like one that worked.
     */
    private InteractionResult paste(UseOnContext context, Level level, BlockPos pos, ConfiguratorState state) {
        Optional<ConfiguratorState.Snapshot> clipboard = state.clipboard();
        if (clipboard.isEmpty()) {
            tell(context.getPlayer(), Component.translatable(KEY + ".paste_empty"));
            return InteractionResult.SUCCESS;
        }
        ConfiguratorState.Snapshot snapshot = clipboard.get();
        SideConfigComponent comp = componentAt(level, pos);
        Map<Channel, Integer> compatible = new EnumMap<>(Channel.class);
        if (comp != null) {
            for (Map.Entry<Channel, Integer> entry : snapshot.toPacked().entrySet()) {
                if (comp.config().has(entry.getKey())) {
                    compatible.put(entry.getKey(), entry.getValue());
                }
            }
        }
        boolean applied = !compatible.isEmpty() && Configurator.apply(level, pos, compatible);
        if (snapshot.tuning() >= 0 && level.getBlockEntity(pos) instanceof ConfiguratorTool.Tunable tunable) {
            tunable.applyConfiguratorTuning(snapshot.tuning());
            applied = true;
        }
        tell(context.getPlayer(), applied
                ? Component.translatable(KEY + ".pasted", typeKey(level, pos))
                : Component.translatable(KEY + ".paste_mismatch", snapshot.typeKey()));
        return InteractionResult.SUCCESS;
    }

    // --- public helpers for other mods' Target hooks ------------------------------------------------------

    /** The stack's Configurator state; {@link ConfiguratorState#DEFAULT} when it has none. */
    public static ConfiguratorState state(ItemStack stack) {
        //? if >=1.20.5 {
        ConfiguratorState state = stack.get(ModDataComponents.CONFIGURATOR_STATE.get());
        //?} else {
        /*ConfiguratorState state = ModDataComponents.CONFIGURATOR_STATE.read(stack);
        *///?}
        return state == null ? ConfiguratorState.DEFAULT : state;
    }

    /** Stores {@code state} on the stack. */
    public static void setState(ItemStack stack, ConfiguratorState state) {
        //? if >=1.20.5 {
        stack.set(ModDataComponents.CONFIGURATOR_STATE.get(), state);
        //?} else {
        /*ModDataComponents.CONFIGURATOR_STATE.write(stack, state);
        *///?}
    }

    /** The channel the player selected on this stack, or {@code null} for automatic. */
    @Nullable
    public static Channel selectedChannel(ItemStack stack) {
        return state(stack).selectedChannel();
    }

    /** The first end of a pending link kept on this stack, if any. */
    public static Optional<ConfiguratorState.Link> linkSource(ItemStack stack) {
        return state(stack).linkSource();
    }

    /** Keeps {@code source} as the first end of a pending link, or forgets it for {@code null}. */
    public static void setLinkSource(ItemStack stack, @Nullable ConfiguratorState.Link source) {
        ConfiguratorState current = state(stack);
        setState(stack, source == null ? current.withoutLinkSource() : current.withLinkSource(source));
    }

    /** Action-bar feedback to {@code player} (server side only), so wrenching in bulk does not flood the chat. */
    public static void tell(@Nullable Player player, Component message) {
        if (player instanceof ServerPlayer serverPlayer) {
            //? if >=1.21.6 {
            serverPlayer.sendSystemMessage(message, true);
            //?} else {
            /*serverPlayer.displayClientMessage(message, true);
            *///?}
        }
    }

    /** The translated name of {@code channel}, as the Configurator shows it. */
    public static Component channelName(Channel channel) {
        return Component.translatable(KEY + ".channel." + channel.lowerName());
    }

    // --- internals ------------------------------------------------------------------------------------------

    /** The selected channel when the machine declares it; else items, else power, else the first declared. */
    @Nullable
    static Channel targetChannel(SideConfigComponent comp, @Nullable Channel selected) {
        if (selected != null && comp.config().has(selected)) {
            return selected;
        }
        if (comp.config().has(Channel.ITEM)) {
            return Channel.ITEM;
        }
        if (comp.config().has(Channel.ENERGY)) {
            return Channel.ENERGY;
        }
        var it = comp.config().channels().keySet().iterator();
        return it.hasNext() ? it.next() : null;
    }

    @Nullable
    private static SideConfigComponent componentAt(Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof SideConfigured configured ? configured.sideConfig() : null;
    }

    /** The block-entity type id, the same key the Side Config widget uses. */
    private static String typeKey(Level level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be == null) {
            return "nerolandcore:machine";
        }
        Identifier id = BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(be.getType());
        return id == null ? "nerolandcore:machine" : id.toString();
    }
}
