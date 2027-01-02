package za.co.neroland.nerolandcore.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import za.co.neroland.nerolandcore.client.servers.PackServerPresence;

/**
 * Lets {@link PackServerPresence} finish the status line of Simple Discord Rich Presence. Without that mod there is no
 * such class and nothing happens; if the mod changes the method, its own line simply stays ({@code require = 0}).
 */
@Pseudo
@Mixin(targets = "com.sunekaer.sdrp.discord.State", remap = false)
public abstract class SdrpStateMixin {

    @ModifyArg(method = "createPresence", remap = false, require = 0, expect = 0, at = @At(value = "INVOKE", remap = false,
            target = "Lcom/jagrosh/discordipc/entities/RichPresence$Builder;setState(Ljava/lang/String;)Lcom/jagrosh/discordipc/entities/RichPresence$Builder;"))
    private String nerolandcore$namePackServer(String status) {
        return PackServerPresence.describe(status);
    }
}
