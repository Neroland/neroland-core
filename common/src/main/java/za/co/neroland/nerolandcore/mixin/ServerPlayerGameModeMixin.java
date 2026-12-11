package za.co.neroland.nerolandcore.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import za.co.neroland.nerolandcore.veinmine.VeinMining;

/**
 * Vein mining (1.34.0): remembers the block a player is about to break and, once {@code destroyBlock} reports it
 * broken, hands it to {@link VeinMining#onBlockBroken}. Every loader's break event and claim check has already run
 * by then, so a vein only ever starts from a block the player was allowed to break.
 */
@Mixin(ServerPlayerGameMode.class)
public abstract class ServerPlayerGameModeMixin {

    @Shadow
    protected ServerLevel level;

    @Shadow
    @Final
    protected ServerPlayer player;

    @Unique
    private BlockState nerolandcore$veinState;

    @Inject(method = "destroyBlock", at = @At("HEAD"))
    private void nerolandcore$rememberState(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        this.nerolandcore$veinState = this.level.getBlockState(pos);
    }

    @Inject(method = "destroyBlock", at = @At("RETURN"))
    private void nerolandcore$startVein(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        BlockState state = this.nerolandcore$veinState;
        this.nerolandcore$veinState = null;
        if (state != null && Boolean.TRUE.equals(cir.getReturnValue())) {
            VeinMining.onBlockBroken(this.player, this.level, pos, state);
        }
    }
}
