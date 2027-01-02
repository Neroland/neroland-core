package za.co.neroland.nerolandcore.command;

import java.util.List;
import java.util.function.Predicate;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;

import net.minecraft.commands.CommandSourceStack;

/**
 * The wrappers Core puts around commands and tab completion, which may belong to any mod. They only hand the call on, so
 * a failure below one of them is the other mod's: telemetry does not count this class as Core code unless the failure
 * happened in it ({@code NerolandCoreTelemetry.touchesNeroland}). Keep every wrapper here, and keep real work out.
 */
final class PassThrough {

    private PassThrough() {
    }

    /** {@code command}, refused as an unknown command when the source fails any of {@code checks}. */
    static <S> Command<S> guarded(Command<S> command, List<Predicate<S>> checks) {
        return context -> {
            for (Predicate<S> check : checks) {
                if (!check.test(context.getSource())) {
                    throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownCommand().create();
                }
            }
            return command.run(context);
        };
    }

    /** {@code provider} in the form the running Minecraft line accepts. */
    static SuggestionProvider<CommandSourceStack> suggest(SuggestionProvider<CommandSourceStack> provider) {
        //? if >=26.4 {
        return net.minecraft.commands.suggestions.SuggestionProviders.serverOnly((server, context, builder) ->
                provider.getSuggestions(CommandArguments.withSourceStack(server, context), builder));
        //?} else {
        /*return provider;
        *///?}
    }
}
