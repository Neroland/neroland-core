package za.co.neroland.nerolandcore.command;

import com.mojang.brigadier.arguments.ArgumentType;

/**
 * Plain command arguments (text, numbers, booleans) that load on every Minecraft line. Minecraft 26.4 accepts only its
 * own serializable argument types, and a raw Brigadier {@code StringArgumentType}, {@code IntegerArgumentType} and so on
 * crash the world load there; earlier lines keep Brigadier's. Values are read back with Brigadier's own getters
 * ({@code StringArgumentType.getString}, {@code IntegerArgumentType.getInteger}, ...), which work on both.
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
}
