package za.co.neroland.nerolandcore.mixin;

import java.util.List;

import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import za.co.neroland.nerolandcore.client.servers.PackServerList;

/** Lets {@link PackServerList} add the modpack's server once the game has read the player's server list. */
@Mixin(ServerList.class)
public abstract class ServerListMixin {

    @Shadow
    @Final
    private List<ServerData> serverList;

    @Shadow
    @Final
    private List<ServerData> hiddenServerList;

    // RETURN, not TAIL: a player without a saved list leaves the method early, and that is every new player.
    @Inject(method = "load", at = @At("RETURN"))
    private void nerolandcore$addPackServer(CallbackInfo ci) {
        PackServerList.afterLoad((ServerList) (Object) this,
                this.serverList.isEmpty() && this.hiddenServerList.isEmpty());
    }
}
