package za.co.neroland.nerolandcore.mixin.forge;

import net.minecraft.world.level.block.entity.BlockEntity;

import org.spongepowered.asm.mixin.Mixin;
//? if >=1.21.6 && <1.21.11 {
/*import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueOutput;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
*///?}

/**
 * Lets a block entity without a level be saved on MinecraftForge for Minecraft 1.21.6 to 1.21.10 (MC-NERORUINS-2,
 * MC-NERORUINS-3). Forge writes a block entity's capabilities there with {@code this.level.registryAccess()}, but a
 * block entity in a chunk that is still being generated has no level. When any mod attaches a capability to it, saving
 * throws and the whole chunk is lost. Older and newer Forge versions take the registries from the save call instead.
 *
 * <p>Vanilla's method is empty and Forge's only line is the capability one, so returning early leaves out nothing else.
 * The capabilities of a block nobody has loaded yet are still the ones it was created with, and it gets them again
 * when the chunk loads. Added by {@link za.co.neroland.nerolandcore.registry.CoreMixinPlugin} on those versions only;
 * elsewhere this class is empty and unused.
 *
 * @since 1.39.1
 */
@Mixin(BlockEntity.class)
public abstract class BlockEntityCapsSaveMixin {

    //? if >=1.21.6 && <1.21.11 {
    /*@Shadow
    @Nullable
    protected Level level;

    @Inject(method = "saveAdditional", at = @At("HEAD"), cancellable = true)
    private void nerolandcore$skipCapsWithoutLevel(ValueOutput output, CallbackInfo ci) {
        if (this.level == null) {
            ci.cancel();
        }
    }
    *///?}
}
