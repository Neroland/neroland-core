package za.co.neroland.nerolandcore.veinmine;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import za.co.neroland.nerolandcore.config.CoreConfig;
import za.co.neroland.nerolandcore.network.CoreNetwork;

/**
 * Vein mining: a player holding the Vein Mine key who breaks a block in {@link VeinMineTags#VEIN_MINEABLE} starts
 * a vein. The touching blocks of the same kind then break one at a time, every few ticks, through the player's own
 * {@code ServerPlayerGameMode.destroyBlock}, so tool wear, drops, statistics, hunger and every loader's and claim
 * mod's break checks apply to each block exactly as if the player broke it by hand. Each extra block costs food
 * exhaustion (the hunger bar) and gives one XP; the player's level (from {@link VeinMineState}) sets how large, fast and cheap
 * a vein is ({@link VeinRules}).
 *
 * <p>A vein stops when the player lets go of the key, gets too hungry (food at or below {@code veinMiningMinFoodLevel}), changes dimension or walks away, when
 * the tool would break on the next block, or when a block is no longer there. Server thread only.
 *
 * <p><b>Privacy (POPIA/GDPR):</b> who holds the key and the running veins live in memory only; nothing here is
 * logged. The only stored datum is the XP in {@link VeinMineState}.
 *
 * @since 1.34.0
 */
public final class VeinMining {

    /** A vein stops once its player is further than this from the next block. */
    private static final double MAX_DISTANCE_SQR = 24.0D * 24.0D;

    private static final Set<UUID> HELD = new HashSet<>();
    private static final Map<UUID, Job> JOBS = new HashMap<>();
    /** True while a vein breaks one of its own blocks, so that break does not start another vein. */
    private static boolean breaking;

    private VeinMining() {
    }

    private static final class Job {
        final ServerLevel level;
        final Block block;
        final List<Long> positions;
        final int interval;
        final float cost;
        final int startLevel;
        int next;
        int wait;
        int mined;

        Job(ServerLevel level, Block block, List<Long> positions, int interval, float cost, int startLevel) {
            this.level = level;
            this.startLevel = startLevel;
            this.block = block;
            this.positions = positions;
            this.interval = interval;
            this.cost = cost;
            this.wait = interval;
        }
    }

    /** Called from {@link CoreNetwork#init()}. */
    public static void registerPayloads() {
        CoreNetwork.serverbound(VeinMineKeyPayload.TYPE, VeinMineKeyPayload.STREAM_CODEC, VeinMining::onKey);
    }

    private static void onKey(VeinMineKeyPayload payload, ServerPlayer player) {
        if (payload.held()) {
            HELD.add(player.getUUID());
        } else {
            HELD.remove(player.getUUID());
        }
    }

    /** Whether {@code player} holds the Vein Mine key, as their client last said. */
    public static boolean holdsKey(ServerPlayer player) {
        return HELD.contains(player.getUUID());
    }

    /** The player's current vein mining level. */
    public static int level(MinecraftServer server, UUID player) {
        return VeinRules.levelFor(VeinMineState.get(server).xp(player), CoreConfig.VEIN_MINING_XP_PER_LEVEL.get(),
                CoreConfig.VEIN_MINING_MAX_LEVEL.get());
    }

    /** Most blocks one vein breaks at {@code level}. */
    public static int maxBlocks(int level) {
        return VeinRules.maxBlocks(level, CoreConfig.VEIN_MINING_MAX_LEVEL.get(),
                CoreConfig.VEIN_MINING_BLOCKS_AT_FIRST_LEVEL.get(), CoreConfig.VEIN_MINING_BLOCKS_AT_MAX_LEVEL.get());
    }

    /**
     * Called by {@code ServerPlayerGameModeMixin} after {@code player} broke {@code state} at {@code pos} by hand.
     * Starts a vein when every rule allows it; otherwise does nothing.
     */
    public static void onBlockBroken(ServerPlayer player, ServerLevel level, BlockPos pos, BlockState state) {
        if (breaking || !CoreConfig.VEIN_MINING_ENABLED.get() || !HELD.contains(player.getUUID())
                || player.isCreative() || player.isSpectator() || JOBS.containsKey(player.getUUID())
                || !qualifies(state) || !toolFits(player.getMainHandItem(), state)) {
            return;
        }
        MinecraftServer server = level.getServer();
        int maxLevel = CoreConfig.VEIN_MINING_MAX_LEVEL.get();
        int lvl = level(server, player.getUUID());
        float cost = VeinRules.hungerCost(lvl, maxLevel, CoreConfig.VEIN_MINING_HUNGER_COST_AT_FIRST_LEVEL.get(),
                CoreConfig.VEIN_MINING_HUNGER_COST_AT_MAX_LEVEL.get());
        if (!fedEnough(player)) {
            return;
        }
        Block block = state.getBlock();
        List<Long> positions = VeinScan.scan(pos.asLong(), maxBlocks(lvl) - 1, packed -> {
            BlockPos at = BlockPos.of(packed);
            return level.isLoaded(at) && level.getBlockState(at).is(block);
        });
        if (positions.isEmpty()) {
            return;
        }
        int interval = VeinRules.ticksPerBlock(lvl, maxLevel, CoreConfig.VEIN_MINING_TICKS_PER_BLOCK_AT_FIRST_LEVEL.get(),
                CoreConfig.VEIN_MINING_TICKS_PER_BLOCK_AT_MAX_LEVEL.get());
        JOBS.put(player.getUUID(), new Job(level, block, positions, interval, cost, lvl));
    }

    /** The player is above the configured food level, so the vein may go on. */
    private static boolean fedEnough(ServerPlayer player) {
        return player.getFoodData().getFoodLevel() > CoreConfig.VEIN_MINING_MIN_FOOD_LEVEL.get();
    }

    /** Whether a vein may start from and spread through {@code state}. */
    static boolean qualifies(BlockState state) {
        if (state.isAir() || state.hasBlockEntity()) {
            return false;
        }
        return CoreConfig.VEIN_MINING_ANY_BLOCK.get() || state.is(VeinMineTags.VEIN_MINEABLE);
    }

    /** The held tool would drop {@code state} and survive one more block. */
    private static boolean toolFits(ItemStack tool, BlockState state) {
        if (state.requiresCorrectToolForDrops() && !tool.isCorrectToolForDrops(state)) {
            return false;
        }
        return !tool.isDamageableItem() || tool.getMaxDamage() - tool.getDamageValue() > 1;
    }

    /** End-of-server-tick: advance every running vein. */
    public static void tick(MinecraftServer server) {
        if (JOBS.isEmpty()) {
            if (!HELD.isEmpty() && server.getTickCount() % 100 == 0) {
                HELD.removeIf(id -> server.getPlayerList().getPlayer(id) == null);
            }
            return;
        }
        Iterator<Map.Entry<UUID, Job>> it = JOBS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Job> entry = it.next();
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            Job job = entry.getValue();
            if (player == null || !step(player, job)) {
                it.remove();
                if (player != null) {
                    finish(server, player, job);
                }
            }
        }
    }

    /** One tick of a vein; {@code false} once it is over. */
    private static boolean step(ServerPlayer player, Job job) {
        if (!CoreConfig.VEIN_MINING_ENABLED.get() || !HELD.contains(player.getUUID()) || player.isRemoved()
                || player.level() != job.level || player.isCreative() || player.isSpectator()) {
            return false;
        }
        if (--job.wait > 0) {
            return true;
        }
        job.wait = job.interval;
        while (job.next < job.positions.size()) {
            BlockPos pos = BlockPos.of(job.positions.get(job.next++));
            if (!job.level.isLoaded(pos)) {
                continue;
            }
            BlockState state = job.level.getBlockState(pos);
            if (!state.is(job.block)) {
                continue;
            }
            if (player.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) > MAX_DISTANCE_SQR
                    || !toolFits(player.getMainHandItem(), state) || !fedEnough(player)) {
                return false;
            }
            boolean broken;
            breaking = true;
            try {
                broken = player.gameMode.destroyBlock(pos);
            } finally {
                breaking = false;
            }
            if (broken) {
                job.mined++;
                player.causeFoodExhaustion(job.cost);
                VeinMineState.get(job.level.getServer()).addXp(player.getUUID(), 1L);
            }
            return job.next < job.positions.size();
        }
        return false;
    }

    private static void finish(MinecraftServer server, ServerPlayer player, Job job) {
        if (job.mined <= 0) {
            return;
        }
        int after = level(server, player.getUUID());
        if (after > job.startLevel) {
            tell(player, Component.translatable("message.nerolandcore.vein_mining.level_up", after, maxBlocks(after)));
        }
    }

    private static void tell(ServerPlayer player, Component message) {
        //? if >=1.21.6 {
        player.sendSystemMessage(message, true);
        //?} else {
        /*player.displayClientMessage(message, true);
        *///?}
    }

    /** Drops a player's key state and running vein (they left, or their data was erased). */
    public static void forget(UUID player) {
        HELD.remove(player);
        JOBS.remove(player);
    }
}
