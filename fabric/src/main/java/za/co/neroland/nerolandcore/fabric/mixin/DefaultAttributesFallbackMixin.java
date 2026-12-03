package za.co.neroland.nerolandcore.fabric.mixin;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import za.co.neroland.nerolandcore.entity.FabricAttributeFallback;

/**
 * Answers {@link DefaultAttributes} lookups from {@link FabricAttributeFallback} for entity types
 * whose attributes could not be written into a read-only vanilla map. Every other type is left
 * to vanilla and Fabric API. {@code require = 0}: a signature that does not match on some line
 * skips the injector instead of failing the launch.
 */
@Mixin(DefaultAttributes.class)
public abstract class DefaultAttributesFallbackMixin {

    @Inject(method = "getSupplier", at = @At("HEAD"), cancellable = true, require = 0)
    private static void nerolandcore$fallbackSupplier(EntityType<? extends LivingEntity> type,
            CallbackInfoReturnable<AttributeSupplier> cir) {
        AttributeSupplier supplier = FabricAttributeFallback.get(type);
        if (supplier != null) {
            cir.setReturnValue(supplier);
        }
    }

    @Inject(method = "hasSupplier", at = @At("HEAD"), cancellable = true, require = 0)
    private static void nerolandcore$fallbackHasSupplier(EntityType<?> type, CallbackInfoReturnable<Boolean> cir) {
        if (FabricAttributeFallback.get(type) != null) {
            cir.setReturnValue(true);
        }
    }
}
