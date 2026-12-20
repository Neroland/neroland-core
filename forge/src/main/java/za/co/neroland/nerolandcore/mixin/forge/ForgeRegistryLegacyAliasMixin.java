package za.co.neroland.nerolandcore.mixin.forge;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraftforge.registries.ForgeRegistry;
import net.minecraftforge.registries.RegistryManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import za.co.neroland.nerolandcore.registry.LegacyIds;

/**
 * Drops a stale legacy alias on MinecraftForge. When a world is played without an id's old home mod (or with a
 * version of it that no longer registers the id), Core's missing-mappings remap ({@code ForgeLegacyAliases})
 * makes Forge store an alias such as {@code nerosecurity:range_module -> nerolandcore:range_module} in the world.
 * If that world is later opened with a home mod that still registers the old id, Forge loads the saved alias
 * first and then skips the old id when it adds the mod's entries (it asks {@code containsKey}, which follows
 * aliases). The home mod's own object is then missing, and its creative tab fails with "Registry Object not
 * present".
 *
 * <p>This ignores such an alias whenever the old id is registered by a mod in this game (the frozen registry
 * has it), matching the rule {@link LegacyIds} states for every loader: an old id is only redirected while
 * nothing is registered under it. Any other alias is untouched. Added by
 * {@link za.co.neroland.nerolandcore.registry.CoreMixinPlugin} on Forge only.
 *
 * @since 1.37.1
 */
@Mixin(value = ForgeRegistry.class, remap = false)
public abstract class ForgeRegistryLegacyAliasMixin {

    @Inject(method = "addAlias", at = @At("HEAD"), cancellable = true, remap = false)
    private void nerolandcore$dropStaleLegacyAlias(Identifier src, Identifier dst, CallbackInfo ci) {
        if (src == null || dst == null) {
            return;
        }
        ForgeRegistry<?> self = (ForgeRegistry<?>) (Object) this;
        ResourceKey<?> key = self.getRegistryKey();
        boolean blockEntityType;
        if (Registries.BLOCK.equals(key) || Registries.ITEM.equals(key)) {
            blockEntityType = false;
        } else if (Registries.BLOCK_ENTITY_TYPE.equals(key)) {
            blockEntityType = true;
        } else {
            return;
        }
        if (!LegacyIds.isCoreRedirect(blockEntityType, src.getNamespace(), src.getPath(),
                dst.getNamespace(), dst.getPath())) {
            return;
        }
        ForgeRegistry<?> frozen = RegistryManager.FROZEN.getRegistry(self.getRegistryName());
        if (frozen != null && frozen != self && frozen.getKeys().contains(src)) {
            ci.cancel();
        }
    }
}
