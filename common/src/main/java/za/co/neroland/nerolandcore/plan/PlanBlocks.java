package za.co.neroland.nerolandcore.plan;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Predicate;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GameMasterBlock;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.SlabType;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.NerolandCoreCommon;

/**
 * Reads blocks into a {@link Plan} and back: which blocks a plan can hold, what of a block state counts, which way a
 * block looks once turned and what it is made of. A plan may come from a stranger's share code, so nothing in it is
 * trusted: a block that is unknown or not allowed is left out.
 *
 * <p>A door, a bed or any other block of two halves is one block in a plan: its lower half, or the foot of a bed.
 * {@link #parts} gives both halves back.
 */
public final class PlanBlocks {

    /** Blocks no plan ever holds. A mod adds its own, such as a block that stands for something valuable. */
    public static final TagKey<Block> NEVER = TagKey.create(Registries.BLOCK,
            Identifier.fromNamespaceAndPath(NerolandCoreCommon.MOD_ID, "never_in_plans"));

    private static final Rotation[] TURNS = {Rotation.NONE, Rotation.CLOCKWISE_90, Rotation.CLOCKWISE_180,
        Rotation.COUNTERCLOCKWISE_90};

    /**
     * One half of a block, or all of it.
     *
     * @param offset from the place in the plan
     */
    public record Part(BlockPos offset, BlockState state) {
    }

    private PlanBlocks() {
    }

    // --- one block -----------------------------------------------------------------------------------

    /**
     * Whether a plan can hold this block: one item places it and any player may. False for the upper half of a door
     * and the head of a bed, which come with the other half. Lichen and resin clumps take an item for each face they
     * cover, so a copy would give items away.
     */
    public static boolean copies(BlockState state) {
        Block block = state.getBlock();
        return !state.isAir() && !(block instanceof GameMasterBlock) && !(block instanceof MultifaceBlock)
                && !state.is(NEVER) && block.defaultDestroyTime() >= 0
                && block.asItem() instanceof BlockItem item
                && (item.getBlock() == block || item instanceof StandingAndWallBlockItem)
                && !isSecondHalf(state);
    }

    /** Whether this is the upper half of a tall block or the head of a bed. */
    public static boolean isSecondHalf(BlockState state) {
        for (Property<?> property : state.getProperties()) {
            Object value = state.getValue(property);
            if (value == DoubleBlockHalf.UPPER || value == BedPart.HEAD) {
                return true;
            }
        }
        return false;
    }

    /** The one or two blocks that {@code state} is once placed, the one from the plan first. */
    public static List<Part> parts(BlockState state) {
        Part first = new Part(BlockPos.ZERO, state);
        for (Property<?> property : state.getProperties()) {
            Object value = state.getValue(property);
            if (value == DoubleBlockHalf.LOWER) {
                return List.of(first, new Part(BlockPos.ZERO.above(), with(state, property, "upper")));
            }
            if (value == BedPart.FOOT) {
                Direction facing = facing(state);
                return facing == null ? List.of(first)
                        : List.of(first, new Part(BlockPos.ZERO.relative(facing), with(state, property, "head")));
            }
        }
        return List.of(first);
    }

    private static @Nullable Direction facing(BlockState state) {
        for (Property<?> property : state.getProperties()) {
            if ("facing".equals(property.getName()) && state.getValue(property) instanceof Direction side) {
                return side;
            }
        }
        return null;
    }

    private static boolean kept(String namespace, Property<?> property, Object value) {
        return PlanProperties.kept(namespace, property.getName()) && !(value instanceof DoubleBlockHalf)
                && (!"type".equals(property.getName()) || value instanceof SlabType || value instanceof ChestType
                        || PlanProperties.own(namespace, property.getName()));
    }

    /** {@code id} or {@code id[property=value,...]}, with only the properties that count. */
    public static String text(BlockState state) {
        Identifier id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        Map<String, String> values = new TreeMap<>();
        BlockState plain = state.getBlock().defaultBlockState();
        for (Property<?> property : state.getProperties()) {
            Object value = state.getValue(property);
            if (kept(id.getNamespace(), property, value) && !value.equals(plain.getValue(property))) {
                values.put(property.getName(), valueName(state, property));
            }
        }
        StringBuilder out = new StringBuilder(id.toString());
        if (!values.isEmpty()) {
            out.append('[');
            values.forEach((name, value) -> out.append(out.charAt(out.length() - 1) == '[' ? "" : ",")
                    .append(name).append('=').append(value));
            out.append(']');
        }
        return out.toString();
    }

    private static <T extends Comparable<T>> String valueName(BlockState state, Property<T> property) {
        return property.getName(state.getValue(property));
    }

    /** The block state {@code text} names; null when this game has no such block or a plan may not hold it. */
    public static @Nullable BlockState state(String text) {
        Block block = block(text).orElse(null);
        if (block == null) {
            return null;
        }
        BlockState state = block.defaultBlockState();
        String namespace = BuiltInRegistries.BLOCK.getKey(block).getNamespace();
        int open = text.indexOf('[');
        if (open >= 0 && text.endsWith("]")) {
            for (String pair : text.substring(open + 1, text.length() - 1).split(",")) {
                int equals = pair.indexOf('=');
                Property<?> property = equals < 0 ? null
                        : block.getStateDefinition().getProperty(pair.substring(0, equals));
                if (property != null && kept(namespace, property, state.getValue(property))) {
                    state = with(state, property, pair.substring(equals + 1));
                }
            }
        }
        Property<?> persistent = block.getStateDefinition().getProperty("persistent");
        if (persistent != null) {
            state = with(state, persistent, "true"); // leaves somebody placed do not wither
        }
        return copies(state) ? state : null;
    }

    private static String id(String text) {
        int open = text.indexOf('[');
        return open < 0 ? text : text.substring(0, open);
    }

    private static Optional<Block> block(String text) {
        Identifier id = Identifier.tryParse(id(text));
        return id == null ? Optional.empty() : BuiltInRegistries.BLOCK.getOptional(id);
    }

    private static <T extends Comparable<T>> BlockState with(BlockState state, Property<T> property, String value) {
        return property.getValue(value).map(v -> state.setValue(property, v)).orElse(state);
    }

    /** {@code state} after {@code turns} quarter turns clockwise, also for a block that does not know how to turn. */
    public static BlockState turned(BlockState state, int turns) {
        Rotation rotation = TURNS[turns & 3];
        BlockState out = state.rotate(rotation);
        if (rotation == Rotation.NONE || out != state) {
            return out;
        }
        for (Property<?> property : state.getProperties()) {
            Object value = state.getValue(property);
            if ("facing".equals(property.getName()) && value instanceof Direction side
                    && side.getAxis() != Direction.Axis.Y) {
                return with(state, property, rotation.rotate(side).getName());
            }
            if ("axis".equals(property.getName()) && (turns & 1) == 1 && value instanceof Direction.Axis axis
                    && axis != Direction.Axis.Y) {
                return with(state, property, axis == Direction.Axis.X ? "z" : "x");
            }
        }
        return out;
    }

    /** Whether the block in the world is the one the plan wants, standing the right way round. */
    public static boolean stands(BlockState world, BlockState wanted) {
        if (world == wanted) {
            return true;
        }
        if (world.getBlock() != wanted.getBlock()) {
            return false;
        }
        for (Property<?> property : wanted.getProperties()) {
            Object value = wanted.getValue(property);
            if (PlanProperties.stands(property.getName()) && !(value instanceof ChestType)
                    && !world.getValue(property).equals(value)) {
                return false;
            }
        }
        return count(world) >= count(wanted);
    }

    /** {@code world} with the looks and colours its mod keeps taken from {@code wanted}, a state of the same block. */
    public static BlockState looksOf(BlockState world, BlockState wanted) {
        if (world.getBlock() != wanted.getBlock()) {
            return world;
        }
        String namespace = BuiltInRegistries.BLOCK.getKey(world.getBlock()).getNamespace();
        BlockState out = world;
        for (Property<?> property : wanted.getProperties()) {
            if (PlanProperties.own(namespace, property.getName())) {
                out = with(out, property, valueName(wanted, property));
            }
        }
        return out;
    }

    /** How many of its item a block takes: two for a double slab, four for four candles. */
    public static int count(BlockState state) {
        for (Property<?> property : state.getProperties()) {
            Object value = state.getValue(property);
            if (value == SlabType.DOUBLE) {
                return 2;
            }
            if (value instanceof Integer number && PlanProperties.counts(property.getName())) {
                return Math.max(1, number);
            }
        }
        return 1;
    }

    // --- a whole plan --------------------------------------------------------------------------------

    /**
     * Draws the blocks between two corners. Reads loaded chunks only, and nothing but the blocks: no contents, no
     * owner, no entity. Water and lava are passed over; any other block a plan cannot hold is counted as left out.
     *
     * @param front the side of the place that is its front, a 2D direction number
     * @param allow which blocks the calling mod wants; one it refuses is left out
     */
    public static PlanResult capture(Level level, BlockPos a, BlockPos b, int front, PlanLimits limits,
            Predicate<BlockState> allow) {
        int x0 = Math.min(a.getX(), b.getX());
        int y0 = Math.min(a.getY(), b.getY());
        int z0 = Math.min(a.getZ(), b.getZ());
        // As long, because two far corners are further apart than an int can say.
        long sizeX = Math.abs((long) a.getX() - b.getX()) + 1;
        long sizeY = Math.abs((long) a.getY() - b.getY()) + 1;
        long sizeZ = Math.abs((long) a.getZ() - b.getZ()) + 1;
        if (sizeX > limits.width() || sizeZ > limits.width() || sizeY > limits.height()) {
            return PlanResult.none(PlanProblem.TOO_LARGE);
        }
        Plan.Builder builder = new Plan.Builder();
        int leftOut = 0;
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int y = 0; y < sizeY; y++) {
            for (int z = 0; z < sizeZ; z++) {
                for (int x = 0; x < sizeX; x++) {
                    at.set(x0 + x, y0 + y, z0 + z);
                    if (!level.isLoaded(at)) {
                        return PlanResult.none(PlanProblem.NOT_LOADED);
                    }
                    BlockState state = level.getBlockState(at);
                    if (state.isAir() || state.getFluidState().createLegacyBlock() == state) {
                        continue;
                    }
                    if (isSecondHalf(state)) {
                        if (!firstHalfInside(state, x, y, z, sizeX, sizeY, sizeZ)) {
                            leftOut++;
                        }
                    } else if (copies(state) && allow.test(state)
                            && inside(parts(state), x, y, z, sizeX, sizeY, sizeZ)) {
                        builder.add(x, y, z, text(state));
                    } else {
                        leftOut++;
                    }
                }
            }
        }
        PlanResult made = builder.build(front, limits);
        return made.plan() == null ? PlanResult.none(made.problem(), leftOut) : PlanResult.of(made.plan(), leftOut);
    }

    private static boolean inside(List<Part> parts, int x, int y, int z, long sizeX, long sizeY, long sizeZ) {
        for (Part part : parts) {
            if (!within(x + part.offset().getX(), sizeX) || !within(y + part.offset().getY(), sizeY)
                    || !within(z + part.offset().getZ(), sizeZ)) {
                return false;
            }
        }
        return true;
    }

    private static boolean firstHalfInside(BlockState second, int x, int y, int z, long sizeX, long sizeY,
            long sizeZ) {
        for (Property<?> property : second.getProperties()) {
            if (second.getValue(property) == BedPart.HEAD) {
                Direction facing = facing(second);
                return facing != null && within(x - facing.getStepX(), sizeX) && within(y - facing.getStepY(), sizeY)
                        && within(z - facing.getStepZ(), sizeZ);
            }
        }
        return y > 0;
    }

    private static boolean within(int value, long size) {
        return value >= 0 && value < size;
    }

    /** The states of {@link Plan#blocks}, in the same order; null for one that is not installed or not allowed. */
    public static List<@Nullable BlockState> states(Plan plan) {
        List<@Nullable BlockState> states = new ArrayList<>(plan.blocks().size());
        for (String text : plan.blocks()) {
            states.add(state(text));
        }
        return states;
    }

    /** The ids of the blocks this game does not have, sorted: most often a mod that is not installed. */
    public static List<String> missing(Plan plan) {
        TreeSet<String> missing = new TreeSet<>();
        for (String text : plan.blocks()) {
            if (block(text).isEmpty()) {
                missing.add(id(text));
            }
        }
        return List.copyOf(missing);
    }

    /** What a plan is made of, in the order it is needed from the ground up. Blocks this game lacks are not in it. */
    public static Map<Item, Integer> materials(Plan plan) {
        Map<Item, Integer> out = new LinkedHashMap<>();
        List<@Nullable BlockState> states = states(plan);
        for (Plan.Cell cell : plan.cells()) {
            BlockState state = states.get(cell.block());
            if (state != null) {
                out.merge(state.getBlock().asItem(), count(state), Integer::sum);
            }
        }
        return out;
    }
}
