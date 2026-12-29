package za.co.neroland.nerolandcore.wood;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/** The shared tags for living trees under {@code neroland:} (Core 1.41.0). */
public final class LivingWoodTags {

    /** {@code neroland:living_wood}: blocks built from living wood. */
    public static final TagKey<Block> LIVING_WOOD = TagKey.create(Registries.BLOCK, id("living_wood"));

    /** {@code neroland:living_wood} for items. */
    public static final TagKey<Item> LIVING_WOOD_ITEMS = TagKey.create(Registries.ITEM, id("living_wood"));

    /**
     * {@code neroland:living_logs}: logs and wood that can be made into Living Planks. Core ships it empty; a mod that
     * grows living trees adds its logs.
     */
    public static final TagKey<Item> LIVING_LOGS = TagKey.create(Registries.ITEM, id("living_logs"));

    /** {@code neroland:heartsap}: the sap of living trees. */
    public static final TagKey<Item> HEARTSAP = TagKey.create(Registries.ITEM, id("heartsap"));

    private LivingWoodTags() {
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("neroland", path);
    }
}
