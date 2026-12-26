package za.co.neroland.nerolandcore.mixin;

import com.mojang.datafixers.DataFixer;
import com.mojang.serialization.Dynamic;

import net.minecraft.nbt.Tag;
import net.minecraft.util.datafix.DataFixTypes;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import za.co.neroland.nerolandcore.data.NestedDataUpgrade;

/**
 * After vanilla has upgraded a chunk, player, entity or structure from an older Minecraft version, upgrades what the
 * Nero mods keep inside it ({@link NestedDataUpgrade}). Every upgrade of game data goes through this one method; it
 * does nothing for data that is already current.
 */
@Mixin(DataFixTypes.class)
public abstract class DataFixTypesMixin {

    @Inject(method = "update(Lcom/mojang/datafixers/DataFixer;Lcom/mojang/serialization/Dynamic;II)Lcom/mojang/serialization/Dynamic;",
            at = @At("RETURN"))
    private <T> void nerolandcore$upgradeNestedData(DataFixer fixer, Dynamic<T> data, int from, int to,
            CallbackInfoReturnable<Dynamic<T>> result) {
        if (from < to && result.getReturnValue().getValue() instanceof Tag tag) {
            NestedDataUpgrade.upgradeWithin(fixer, tag, from, to);
        }
    }
}
