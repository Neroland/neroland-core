package za.co.neroland.nerolandcore.veinmine;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

import za.co.neroland.nerolandcore.NerolandCoreCommon;

/**
 * Block tag {@code nerolandcore:vein_mineable}: the blocks a vein may start from and spread through (ores and logs
 * by default). Mods and data packs add their own ores to it.
 *
 * @since 1.34.0
 */
public final class VeinMineTags {

    public static final TagKey<Block> VEIN_MINEABLE =
            TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(NerolandCoreCommon.MOD_ID, "vein_mineable"));

    private VeinMineTags() {
    }
}
