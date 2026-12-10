package za.co.neroland.nerolandcore.mixin;

import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Minecraft 26.4: before the finished command dispatcher becomes the parse and suggestion trees, move every
 * requirement and suggestion provider those trees cannot hold into execution ({@code CommandTreeAdapter}), so one
 * mod's custom {@code .requires(...)} no longer stops world creation. Nothing happens on earlier lines, where the
 * target call does not exist ({@code require = 0}).
 */
@Mixin(Commands.class)
public abstract class CommandsMixin {

    //? if >=26.4 {
    /*@ModifyArg(method = "<init>", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/commands/SuggestionBox;fromFullTree(Lcom/mojang/brigadier/CommandDispatcher;)Lnet/minecraft/commands/SuggestionBox;"))
    private CommandDispatcher<CommandSourceStack> nerolandcore$adaptTree(CommandDispatcher<CommandSourceStack> dispatcher) {
        za.co.neroland.nerolandcore.command.CommandArguments.adaptTree(dispatcher);
        return dispatcher;
    }
    *///?}
}
