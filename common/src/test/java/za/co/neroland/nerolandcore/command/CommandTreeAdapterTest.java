package za.co.neroland.nerolandcore.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.function.Predicate;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;

import org.junit.jupiter.api.Test;

class CommandTreeAdapterTest {

    private static final Predicate<String> ALWAYS = s -> true;
    private static final Predicate<String> OPS_ONLY = "op"::equals;

    private static CommandDispatcher<String> tree(SuggestionProvider<String> suggestions) {
        CommandDispatcher<String> dispatcher = new CommandDispatcher<>();
        dispatcher.register(LiteralArgumentBuilder.<String>literal("demo")
                .executes(ctx -> 1)
                .then(LiteralArgumentBuilder.<String>literal("admin")
                        .requires(OPS_ONLY)
                        .executes(ctx -> 2)
                        .then(RequiredArgumentBuilder.<String, Integer>argument("n", IntegerArgumentType.integer())
                                .suggests(suggestions)
                                .executes(ctx -> 3 + IntegerArgumentType.getInteger(ctx, "n")))));
        return dispatcher;
    }

    private static CommandTreeAdapter.TreeRules<String> rules(SuggestionProvider<String> replacement) {
        Predicate<String> defaultRequirement = LiteralArgumentBuilder.<String>literal("_").getRequirement();
        return CommandTreeAdapter.rules(r -> r == defaultRequirement || r == ALWAYS, ALWAYS, p -> replacement);
    }

    @Test
    void customRequirementMovesIntoExecution() throws CommandSyntaxException {
        CommandDispatcher<String> dispatcher = tree((ctx, b) -> b.buildFuture());
        assertEquals(1, CommandTreeAdapter.adapt(dispatcher.getRoot(), rules((ctx, b) -> b.buildFuture())));

        assertSame(ALWAYS, dispatcher.getRoot().getChild("demo").getChild("admin").getRequirement());
        assertEquals(2, dispatcher.execute("demo admin", "op"));
        assertEquals(10, dispatcher.execute("demo admin 7", "op"));
        assertEquals(1, dispatcher.execute("demo", "player"));
    }

    @Test
    void failingCheckStillRefusesEveryCommandBelowIt() {
        CommandDispatcher<String> dispatcher = tree((ctx, b) -> b.buildFuture());
        CommandTreeAdapter.adapt(dispatcher.getRoot(), rules((ctx, b) -> b.buildFuture()));

        assertThrows(CommandSyntaxException.class, () -> dispatcher.execute("demo admin", "player"));
        assertThrows(CommandSyntaxException.class, () -> dispatcher.execute("demo admin 7", "player"));
    }

    @Test
    void suggestionProvidersAreReplacedAndAcceptedOnesKept() {
        SuggestionProvider<String> original = (ctx, b) -> b.buildFuture();
        SuggestionProvider<String> replacement = (ctx, b) -> b.suggest("x").buildFuture();
        CommandDispatcher<String> dispatcher = tree(original);
        CommandTreeAdapter.adapt(dispatcher.getRoot(), rules(replacement));
        var argument = (com.mojang.brigadier.tree.ArgumentCommandNode<String, ?>)
                dispatcher.getRoot().getChild("demo").getChild("admin").getChild("n");
        assertSame(replacement, argument.getCustomSuggestions());

        CommandDispatcher<String> kept = tree(original);
        CommandTreeAdapter.adapt(kept.getRoot(), CommandTreeAdapter.rules(r -> true, ALWAYS, p -> p));
        var keptArgument = (com.mojang.brigadier.tree.ArgumentCommandNode<String, ?>)
                kept.getRoot().getChild("demo").getChild("admin").getChild("n");
        assertSame(original, keptArgument.getCustomSuggestions());
        assertSame(OPS_ONLY, kept.getRoot().getChild("demo").getChild("admin").getRequirement());
    }
}
