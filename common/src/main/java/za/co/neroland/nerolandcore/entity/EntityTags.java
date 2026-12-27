package za.co.neroland.nerolandcore.entity;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

/** The shared entity type tags under {@code neroland:} (Core 1.39.0). */
public final class EntityTags {

    /**
     * {@code neroland:raiders}: mobs that come to attack a base. Vanilla's raiders, NeroCreatures' pirates and rogue
     * machines and NeroEvents' Scavengers. A mod adds its own raiders to the tag in its own data.
     */
    public static final TagKey<EntityType<?>> RAIDERS =
            TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("neroland", "raiders"));

    private EntityTags() {
    }
}
