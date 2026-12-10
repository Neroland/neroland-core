package za.co.neroland.nerolandcore.command;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;

import net.minecraft.commands.CommandSourceStack;

/**
 * Plain command arguments (text, numbers, booleans) that load on every Minecraft line. Minecraft 26.4 accepts only its
 * own serializable argument types, and a raw Brigadier {@code StringArgumentType}, {@code IntegerArgumentType} and so on
 * crash the world load there; earlier lines keep Brigadier's. Values are read back with Brigadier's own getters
 * ({@code StringArgumentType.getString}, {@code IntegerArgumentType.getInteger}, ...), which work on both. The same goes
 * for custom tab completion: wrap every {@code .suggests(...)} provider in {@link #suggest}.
 */
public final class CommandArguments {

    private CommandArguments() {
    }

    /** One unquoted word. */
    public static ArgumentType<String> word() {
        //? if >=26.4 {
        /*return net.minecraft.commands.arguments.StringArgument.word();
        *///?} else {
        return com.mojang.brigadier.arguments.StringArgumentType.word();
        //?}
    }

    /** One word, or a quoted phrase. */
    public static ArgumentType<String> string() {
        //? if >=26.4 {
        /*return net.minecraft.commands.arguments.StringArgument.string();
        *///?} else {
        return com.mojang.brigadier.arguments.StringArgumentType.string();
        //?}
    }

    /** The rest of the command line. */
    public static ArgumentType<String> greedyString() {
        //? if >=26.4 {
        /*return net.minecraft.commands.arguments.StringArgument.greedyString();
        *///?} else {
        return com.mojang.brigadier.arguments.StringArgumentType.greedyString();
        //?}
    }

    public static ArgumentType<Integer> integer() {
        return integer(Integer.MIN_VALUE, Integer.MAX_VALUE);
    }

    public static ArgumentType<Integer> integer(int min) {
        return integer(min, Integer.MAX_VALUE);
    }

    public static ArgumentType<Integer> integer(int min, int max) {
        //? if >=26.4 {
        /*return net.minecraft.commands.arguments.IntegerArgument.integer(min, max);
        *///?} else {
        return com.mojang.brigadier.arguments.IntegerArgumentType.integer(min, max);
        //?}
    }

    public static ArgumentType<Long> longArg() {
        return longArg(Long.MIN_VALUE, Long.MAX_VALUE);
    }

    public static ArgumentType<Long> longArg(long min) {
        return longArg(min, Long.MAX_VALUE);
    }

    public static ArgumentType<Long> longArg(long min, long max) {
        //? if >=26.4 {
        /*return net.minecraft.commands.arguments.LongArgument.longArg(min, max);
        *///?} else {
        return com.mojang.brigadier.arguments.LongArgumentType.longArg(min, max);
        //?}
    }

    public static ArgumentType<Double> doubleArg() {
        return doubleArg(-Double.MAX_VALUE, Double.MAX_VALUE);
    }

    public static ArgumentType<Double> doubleArg(double min) {
        return doubleArg(min, Double.MAX_VALUE);
    }

    public static ArgumentType<Double> doubleArg(double min, double max) {
        //? if >=26.4 {
        /*return net.minecraft.commands.arguments.DoubleArgument.doubleArg(min, max);
        *///?} else {
        return com.mojang.brigadier.arguments.DoubleArgumentType.doubleArg(min, max);
        //?}
    }

    public static ArgumentType<Float> floatArg() {
        return floatArg(-Float.MAX_VALUE, Float.MAX_VALUE);
    }

    public static ArgumentType<Float> floatArg(float min) {
        return floatArg(min, Float.MAX_VALUE);
    }

    public static ArgumentType<Float> floatArg(float min, float max) {
        //? if >=26.4 {
        /*return net.minecraft.commands.arguments.FloatArgument.floatArg(min, max);
        *///?} else {
        return com.mojang.brigadier.arguments.FloatArgumentType.floatArg(min, max);
        //?}
    }

    public static ArgumentType<Boolean> bool() {
        //? if >=26.4 {
        /*return net.minecraft.commands.arguments.BooleanArgument.bool();
        *///?} else {
        return com.mojang.brigadier.arguments.BoolArgumentType.bool();
        //?}
    }
    /**
     * A custom tab-completion provider that loads on every line. Minecraft 26.4 rejects a plain Brigadier
     * {@code SuggestionProvider} when it builds the command tree, and runs suggestions against a suggestion context
     * instead of a {@code CommandSourceStack}; there the provider runs on the server with the asking player's
     * command source. Earlier lines get the provider unchanged.
     */
    public static SuggestionProvider<CommandSourceStack> suggest(SuggestionProvider<CommandSourceStack> provider) {
        //? if >=26.4 {
        /*return net.minecraft.commands.suggestions.SuggestionProviders.serverOnly(
                (server, context, builder) -> provider.getSuggestions(withSourceStack(server, context), builder));
        *///?} else {
        return provider;
        //?}
    }

    //? if >=26.4 {
    /*@SuppressWarnings({"unchecked", "rawtypes"})
    public static void adaptTree(com.mojang.brigadier.CommandDispatcher<CommandSourceStack> dispatcher) {
        java.util.function.Predicate<CommandSourceStack> defaultRequirement = net.minecraft.commands.Commands.literal("_").getRequirement();
        java.util.function.Predicate<CommandSourceStack> alwaysPass =
                (java.util.function.Predicate) net.minecraft.server.permissions.PermissionProviderCheck.ALWAYS_PASS;
        CommandTreeAdapter.adapt(dispatcher.getRoot(), CommandTreeAdapter.<CommandSourceStack>rules(
                requirement -> requirement == defaultRequirement
                        || requirement instanceof net.minecraft.server.permissions.PermissionProviderCheck,
                alwaysPass,
                provider -> provider instanceof net.minecraft.commands.suggestions.CustomSuggestion.BrigadierWrapper
                        ? provider : suggest(provider)));
    }
    *///?}

    //? if >=26.4 {
    /*@SuppressWarnings({"unchecked", "rawtypes"})
    static com.mojang.brigadier.context.CommandContext<CommandSourceStack> withSourceStack(
            net.minecraft.server.MinecraftServer server, com.mojang.brigadier.context.CommandContext<?> context) {
        Object source = context.getSource();
        if (source instanceof CommandSourceStack) {
            return (com.mojang.brigadier.context.CommandContext<CommandSourceStack>) context;
        }
        CommandSourceStack stack = source instanceof net.minecraft.commands.suggestions.SuggestionContext suggestion
                && suggestion.entity() instanceof net.minecraft.server.level.ServerPlayer player
                ? player.createCommandSourceStack()
                : server.createCommandSourceStack();
        return ((com.mojang.brigadier.context.CommandContext) context).copyFor(stack);
    }
    *///?}
}
