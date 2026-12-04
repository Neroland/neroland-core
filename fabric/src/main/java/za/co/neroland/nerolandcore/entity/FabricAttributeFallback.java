package za.co.neroland.nerolandcore.entity;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;

import za.co.neroland.nerolandcore.NerolandCoreCommon;

/**
 * Default attributes Neroland Core could not hand to Fabric API because the vanilla
 * {@code DefaultAttributes} map had been made read-only. Fabric API swaps that map for a
 * mutable one when the class loads; some other mod in a large pack can swap it back to an
 * immutable copy, after which {@code FabricDefaultAttributeRegistry.register} throws
 * {@link UnsupportedOperationException} for every entity a mod declares.
 *
 * <p>Entries land here only in that case, and {@code DefaultAttributesFallbackMixin} answers
 * {@code DefaultAttributes.getSupplier}/{@code hasSupplier} from this map, so the entities
 * still spawn. Entity types and attribute values only: no player data.
 */
public final class FabricAttributeFallback {

    private static final Map<EntityType<?>, AttributeSupplier> SUPPLIERS = new ConcurrentHashMap<>();
    private static final AtomicBoolean WARNED = new AtomicBoolean();

    private FabricAttributeFallback() {
    }

    static void put(EntityType<? extends LivingEntity> type, AttributeSupplier supplier) {
        SUPPLIERS.put(type, supplier);
        if (WARNED.compareAndSet(false, true)) {
            NerolandCoreCommon.LOGGER.warn("[Neroland Core] Another mod made the default entity attribute map "
                    + "read-only; Neroland Core serves the attributes of mods that use it from its own fallback.");
        }
    }

    /** The fallback attributes for {@code type}, or {@code null} when Fabric API holds them. */
    public static AttributeSupplier get(EntityType<?> type) {
        return SUPPLIERS.get(type);
    }
}
