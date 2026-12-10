package za.co.neroland.nerolandcore.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;

import net.minecraft.commands.CommandSourceStack;

import org.junit.jupiter.api.Test;

class CommandArgumentsTest {

    @Test
    void stringsReadTheirOwnShape() throws CommandSyntaxException {
        assertEquals("alpha", CommandArguments.word().parse(new StringReader("alpha beta")));
        assertEquals("alpha beta", CommandArguments.string().parse(new StringReader("\"alpha beta\" gamma")));
        assertEquals("alpha beta gamma", CommandArguments.greedyString().parse(new StringReader("alpha beta gamma")));
    }

    @Test
    void numbersAndBooleansParse() throws CommandSyntaxException {
        assertEquals(7, CommandArguments.integer(0, 10).parse(new StringReader("7")));
        assertEquals(-3L, CommandArguments.longArg().parse(new StringReader("-3")));
        assertEquals(2.5, CommandArguments.doubleArg(0.0).parse(new StringReader("2.5")));
        assertEquals(0.5F, CommandArguments.floatArg(0.0F, 1.0F).parse(new StringReader("0.5")));
        assertEquals(true, CommandArguments.bool().parse(new StringReader("true")));
    }

    @Test
    void boundsAreEnforced() {
        assertThrows(CommandSyntaxException.class, () -> CommandArguments.integer(0, 10).parse(new StringReader("11")));
        assertThrows(CommandSyntaxException.class, () -> CommandArguments.integer(1).parse(new StringReader("0")));
        assertThrows(CommandSyntaxException.class, () -> CommandArguments.longArg(5L).parse(new StringReader("4")));
        assertThrows(CommandSyntaxException.class, () -> CommandArguments.doubleArg(0.0, 1.0).parse(new StringReader("1.5")));
        assertThrows(CommandSyntaxException.class, () -> CommandArguments.bool().parse(new StringReader("maybe")));
    }
    @Test
    void suggestionProvidersAreAcceptedByTheCommandTree() {
        SuggestionProvider<CommandSourceStack> raw = (context, builder) -> builder.buildFuture();
        SuggestionProvider<CommandSourceStack> wrapped = CommandArguments.suggest(raw);
        //? if >=26.4 {
        /*assertThrows(UnsupportedOperationException.class,
                () -> net.minecraft.commands.suggestions.CustomSuggestion.castOrThrow(raw));
        assertSame(net.minecraft.commands.suggestions.AskServer.INSTANCE,
                net.minecraft.commands.suggestions.CustomSuggestion.castOrThrow(wrapped).suggestion().serializable());
        *///?} else {
        assertSame(raw, wrapped);
        //?}
    }
}
