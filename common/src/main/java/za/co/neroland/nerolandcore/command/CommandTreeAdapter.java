package za.co.neroland.nerolandcore.command;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;

/**
 * Makes a command tree load on Minecraft 26.4, which builds its parse and suggestion trees only from permission
 * checks and its own suggestion types: any other {@code .requires(...)} predicate or a plain Brigadier
 * {@code SuggestionProvider} throws while the world's commands load, and the world never finishes creating.
 *
 * <p>Each node whose requirement the tree cannot hold gets the tree-safe "always" requirement instead, and the original
 * predicate moves into execution: the node's command, and every command below it, first checks it against the
 * running source and fails as an unknown command when it does not pass, exactly as a hidden node did. The node does
 * show in tab completion now. Plain suggestion providers are wrapped with {@link CommandArguments#suggest}'s
 * equivalent. Core runs this over the finished dispatcher on 26.4 only ({@code CommandsMixin}); it is a safety net,
 * and mods should still use permission checks and {@link CommandArguments#suggest} where they can.
 */
public final class CommandTreeAdapter {

    private static final Field REQUIREMENT = field(CommandNode.class, "requirement");
    private static final Field COMMAND = field(CommandNode.class, "command");
    private static final Field SUGGESTIONS = field(ArgumentCommandNode.class, "customSuggestions");

    private CommandTreeAdapter() {
    }

    /** What a tree can hold, as the running Minecraft line sees it. */
    public interface TreeRules<S> {
        /** True when the tree accepts this requirement as it is. */
        boolean keepsRequirement(Predicate<S> requirement);

        /** The requirement that replaces one the tree does not accept. */
        Predicate<S> alwaysPass();

        /** The provider to use in place of one the tree does not accept, or the same one. */
        SuggestionProvider<S> suggestions(SuggestionProvider<S> provider);
    }

    /** Adapts every node under {@code root} in place; returns how many requirements moved into execution. */
    public static <S> int adapt(CommandNode<S> root, TreeRules<S> rules) {
        Counter moved = new Counter();
        walk(root, List.of(), rules, moved, new IdentityHashMap<>());
        return moved.count;
    }

    private static <S> void walk(CommandNode<S> node, List<Predicate<S>> inherited, TreeRules<S> rules, Counter moved,
            Map<CommandNode<S>, Boolean> seen) {
        if (seen.put(node, Boolean.TRUE) != null) {
            return;
        }
        for (CommandNode<S> child : List.copyOf(node.getChildren())) {
            List<Predicate<S>> checks = inherited;
            Predicate<S> requirement = child.getRequirement();
            if (!rules.keepsRequirement(requirement)) {
                checks = new ArrayList<>(inherited);
                checks.add(requirement);
                set(REQUIREMENT, child, rules.alwaysPass());
                moved.count++;
            }
            if (!checks.isEmpty() && child.getCommand() != null) {
                set(COMMAND, child, guarded(child.getCommand(), List.copyOf(checks)));
            }
            if (child instanceof ArgumentCommandNode<S, ?> argument && argument.getCustomSuggestions() != null) {
                SuggestionProvider<S> replacement = rules.suggestions(argument.getCustomSuggestions());
                if (replacement != argument.getCustomSuggestions()) {
                    set(SUGGESTIONS, argument, replacement);
                }
            }
            walk(child, checks, rules, moved, seen);
        }
    }

    private static <S> Command<S> guarded(Command<S> command, List<Predicate<S>> checks) {
        return context -> {
            for (Predicate<S> check : checks) {
                if (!check.test(context.getSource())) {
                    throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownCommand().create();
                }
            }
            return command.run(context);
        };
    }

    /** A {@link TreeRules} from its three parts. */
    public static <S> TreeRules<S> rules(Predicate<Predicate<S>> keeps, Predicate<S> alwaysPass,
            UnaryOperator<SuggestionProvider<S>> suggestions) {
        return new TreeRules<>() {
            @Override
            public boolean keepsRequirement(Predicate<S> requirement) {
                return keeps.test(requirement);
            }

            @Override
            public Predicate<S> alwaysPass() {
                return alwaysPass;
            }

            @Override
            public SuggestionProvider<S> suggestions(SuggestionProvider<S> provider) {
                return suggestions.apply(provider);
            }
        };
    }

    private static Field field(Class<?> owner, String name) {
        try {
            Field f = owner.getDeclaredField(name);
            f.setAccessible(true);
            return f;
        } catch (ReflectiveOperationException | RuntimeException e) {
            throw new IllegalStateException("Brigadier " + owner.getSimpleName() + "." + name + " is not reachable", e);
        }
    }

    private static void set(Field field, Object target, Object value) {
        try {
            field.set(target, value);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Could not adapt command node " + field.getName(), e);
        }
    }

    private static final class Counter {
        int count;
    }
}
