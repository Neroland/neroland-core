package za.co.neroland.nerolandcore.registry;

import java.util.List;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
//? if >=26.3 {
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
//?}

import za.co.neroland.nerolandcore.NerolandCoreCommon;
import za.co.neroland.nerolandcore.registry.RegistrationProvider.RegistryEntry;
import za.co.neroland.nerolandcore.upgrade.UpgradeModuleItem;
import za.co.neroland.nerolandcore.upgrade.UpgradeType;

/**
 * Neroland Core's shared material items + block items, registered cross-loader
 * through {@link RegistrationProvider}. The four backbone materials and their
 * derived forms live here — the single source of truth other mods reference by
 * tag (see the {@code c:} and {@code neroland:} tag set).
 */
@org.jetbrains.annotations.ApiStatus.Internal
public final class ModItems {

    public static final RegistrationProvider<Item> ITEMS =
            RegistrationProvider.get(Registries.ITEM, NerolandCoreCommon.MOD_ID);

    // --- Block items --------------------------------------------------------
    public static final RegistryEntry<BlockItem> NERO_ALLOY_BLOCK_ITEM = blockItem("nero_alloy_block", ModBlocks.NERO_ALLOY_BLOCK);
    public static final RegistryEntry<BlockItem> STARSTEEL_BLOCK_ITEM = blockItem("starsteel_block", ModBlocks.STARSTEEL_BLOCK);
    public static final RegistryEntry<BlockItem> FERRONICKEL_BLOCK_ITEM = blockItem("ferronickel_block", ModBlocks.FERRONICKEL_BLOCK);
    public static final RegistryEntry<BlockItem> IRIDIUM_BLOCK_ITEM = blockItem("iridium_block", ModBlocks.IRIDIUM_BLOCK);
    public static final RegistryEntry<BlockItem> VOID_CRYSTAL_BLOCK_ITEM = blockItem("void_crystal_block", ModBlocks.VOID_CRYSTAL_BLOCK);
    public static final RegistryEntry<BlockItem> PLASMA_GLASS_BLOCK_ITEM = blockItem("plasma_glass_block", ModBlocks.PLASMA_GLASS_BLOCK);
    public static final RegistryEntry<BlockItem> PLASMA_GLASS_PANE_ITEM = blockItem("plasma_glass_pane", ModBlocks.PLASMA_GLASS_PANE);

    // --- Living wood (1.41.0) ----
    public static final RegistryEntry<BlockItem> LIVING_PLANKS_ITEM = woodItem("living_planks", ModBlocks.LIVING_PLANKS, false);
    public static final RegistryEntry<BlockItem> LIVING_STAIRS_ITEM = woodItem("living_stairs", ModBlocks.LIVING_STAIRS, false);
    public static final RegistryEntry<BlockItem> LIVING_SLAB_ITEM = woodItem("living_slab", ModBlocks.LIVING_SLAB, true);

    /** Give-only Sentry diagnostic block item — intentionally NOT added to the creative tab (obtain via /give). */
    public static final RegistryEntry<BlockItem> SENTRY_TEST_ITEM = blockItem("sentry_test", ModBlocks.SENTRY_TEST);

    // --- Storage block items (moved from Nerospace; usable by every Nero mod) ----
    public static final RegistryEntry<BlockItem> BATTERY_ITEM = blockItem("battery", ModBlocks.BATTERY);
    public static final RegistryEntry<BlockItem> FLUID_TANK_ITEM = blockItem("fluid_tank", ModBlocks.FLUID_TANK);
    public static final RegistryEntry<BlockItem> GAS_TANK_ITEM = blockItem("gas_tank", ModBlocks.GAS_TANK);
    public static final RegistryEntry<BlockItem> ITEM_STORE_ITEM = blockItem("item_store", ModBlocks.ITEM_STORE);
    public static final RegistryEntry<BlockItem> CREATIVE_BATTERY_ITEM = blockItem("creative_battery", ModBlocks.CREATIVE_BATTERY);
    public static final RegistryEntry<BlockItem> CREATIVE_FLUID_TANK_ITEM = blockItem("creative_fluid_tank", ModBlocks.CREATIVE_FLUID_TANK);
    public static final RegistryEntry<BlockItem> CREATIVE_GAS_TANK_ITEM = blockItem("creative_gas_tank", ModBlocks.CREATIVE_GAS_TANK);
    public static final RegistryEntry<BlockItem> CREATIVE_ITEM_STORE_ITEM = blockItem("creative_item_store", ModBlocks.CREATIVE_ITEM_STORE);
    public static final RegistryEntry<BlockItem> TRASH_CAN_ITEM = blockItem("trash_can", ModBlocks.TRASH_CAN);
    public static final RegistryEntry<za.co.neroland.nerolandcore.reclaim.OreReclaimerBlockItem> ORE_RECLAIMER_ITEM =
            ITEMS.register("ore_reclaimer", key -> new za.co.neroland.nerolandcore.reclaim.OreReclaimerBlockItem(
                    ModBlocks.ORE_RECLAIMER.get(), PropertiesCompat.item(key)));

    // --- Nero Alloy (industrial metal) -------------------------------------
    public static final RegistryEntry<Item> NERO_ALLOY_NUGGET = item("nero_alloy_nugget");
    public static final RegistryEntry<Item> NERO_ALLOY_INGOT = item("nero_alloy_ingot");
    public static final RegistryEntry<Item> NERO_ALLOY_DUST = item("nero_alloy_dust");
    public static final RegistryEntry<Item> NERO_ALLOY_PLATE = item("nero_alloy_plate");

    // --- Starsteel (space-era metal) ---------------------------------------
    public static final RegistryEntry<Item> STARSTEEL_NUGGET = item("starsteel_nugget");
    public static final RegistryEntry<Item> STARSTEEL_INGOT = item("starsteel_ingot");
    public static final RegistryEntry<Item> STARSTEEL_DUST = item("starsteel_dust");
    public static final RegistryEntry<Item> STARSTEEL_PLATE = item("starsteel_plate");

    // --- Ferronickel (the belt's tough structural metal, 1.38.0) ---------
    public static final RegistryEntry<Item> FERRONICKEL_NUGGET = item("ferronickel_nugget");
    public static final RegistryEntry<Item> FERRONICKEL_INGOT = item("ferronickel_ingot");
    public static final RegistryEntry<Item> FERRONICKEL_DUST = item("ferronickel_dust");
    public static final RegistryEntry<Item> FERRONICKEL_PLATE = item("ferronickel_plate");

    // --- Iridium (the belt's rare, heat-proof metal, 1.38.0) -------------
    public static final RegistryEntry<Item> IRIDIUM_NUGGET = item("iridium_nugget");
    public static final RegistryEntry<Item> IRIDIUM_INGOT = item("iridium_ingot");
    public static final RegistryEntry<Item> IRIDIUM_DUST = item("iridium_dust");
    public static final RegistryEntry<Item> IRIDIUM_PLATE = item("iridium_plate");

    // --- Void Crystal (late/alien gem) -------------------------------------
    public static final RegistryEntry<Item> VOID_CRYSTAL_SHARD = item("void_crystal_shard");
    public static final RegistryEntry<Item> VOID_CRYSTAL = item("void_crystal");
    public static final RegistryEntry<Item> VOID_CRYSTAL_DUST = item("void_crystal_dust");

    // --- Plasma Glass (ingredient form; block + pane registered in ModBlocks) ----
    public static final RegistryEntry<Item> PLASMA_GLASS = item("plasma_glass");

    // --- Heartsap (1.41.0): the glowing sap of living trees ----------------
    public static final RegistryEntry<Item> HEARTSAP = item("heartsap");

    // --- Shared machine tools (1.33.0; moved from the content mods) ----------
    /** The side-config wrench every Nero machine answers to. Single-stack tool. */
    public static final RegistryEntry<za.co.neroland.nerolandcore.sideconfig.ConfiguratorItem> CONFIGURATOR =
            ITEMS.register("configurator", key -> new za.co.neroland.nerolandcore.sideconfig.ConfiguratorItem(
                    PropertiesCompat.item(key).stacksTo(1)));
    public static final RegistryEntry<UpgradeModuleItem> SPEED_MODULE = module("speed_module", UpgradeType.SPEED);
    public static final RegistryEntry<UpgradeModuleItem> EFFICIENCY_MODULE =
            module("efficiency_module", UpgradeType.EFFICIENCY);
    public static final RegistryEntry<UpgradeModuleItem> RANGE_MODULE = module("range_module", UpgradeType.RANGE);
    public static final RegistryEntry<UpgradeModuleItem> CAPACITY_MODULE =
            module("capacity_module", UpgradeType.CAPACITY);
    /** Mends any block that takes repairs (1.38.0). */
    public static final RegistryEntry<za.co.neroland.nerolandcore.repair.FieldRepairKitItem> FIELD_REPAIR_KIT =
            ITEMS.register("field_repair_kit", key -> new za.co.neroland.nerolandcore.repair.FieldRepairKitItem(
                    PropertiesCompat.item(key).stacksTo(16)));

    private static RegistryEntry<Item> item(String name) {
        return ITEMS.register(name, key -> new Item(PropertiesCompat.item(key)));
    }

    private static RegistryEntry<UpgradeModuleItem> module(String name, UpgradeType type) {
        return ITEMS.register(name, key -> new UpgradeModuleItem(PropertiesCompat.item(key), type));
    }

    private static RegistryEntry<BlockItem> blockItem(String name, RegistryEntry<? extends Block> block) {
        // 26.x: Item.getDescriptionId() is final and resolves to item.nerolandcore.<id>; BlockItem no
        // longer delegates to the block's key, so each block item needs a mirrored item.nerolandcore.<id>
        // lang entry alongside block.nerolandcore.<id> (see en_us.json).
        return ITEMS.register(name, key -> new BlockItem(block.get(), PropertiesCompat.item(key)));
    }

    /** A wooden block item that burns in a furnace as long as other wood does: a slab half as long as a full block. */
    private static RegistryEntry<BlockItem> woodItem(String name, RegistryEntry<? extends Block> block, boolean slab) {
        //? if >=26.3 {
        // From 26.3 fuel is a property of the item; older lines read it from the planks, stairs and slabs item tags.
        return ITEMS.register(name, key -> new BlockItem(block.get(), PropertiesCompat.item(key).cookingFuel(
                slab ? ContextIntProviders.COOKING_TIME_WOOD_SLABS : ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)));
        //?} else {
        /*return blockItem(name, block);
        *///?}
    }

    /** Every Core item entry, in display order, for the shared {@link CoreCreativeTab}. */
    private static List<RegistryEntry<? extends ItemLike>> creativeOrder() {
        return List.<RegistryEntry<? extends ItemLike>>of(
                // blocks
                NERO_ALLOY_BLOCK_ITEM, STARSTEEL_BLOCK_ITEM, FERRONICKEL_BLOCK_ITEM, IRIDIUM_BLOCK_ITEM,
                VOID_CRYSTAL_BLOCK_ITEM,
                PLASMA_GLASS_BLOCK_ITEM, PLASMA_GLASS_PANE_ITEM,
                LIVING_PLANKS_ITEM, LIVING_STAIRS_ITEM, LIVING_SLAB_ITEM,
                // Nero Alloy
                NERO_ALLOY_NUGGET, NERO_ALLOY_INGOT, NERO_ALLOY_DUST, NERO_ALLOY_PLATE,
                // Starsteel
                STARSTEEL_NUGGET, STARSTEEL_INGOT, STARSTEEL_DUST, STARSTEEL_PLATE,
                // Ferronickel and Iridium
                FERRONICKEL_NUGGET, FERRONICKEL_INGOT, FERRONICKEL_DUST, FERRONICKEL_PLATE,
                IRIDIUM_NUGGET, IRIDIUM_INGOT, IRIDIUM_DUST, IRIDIUM_PLATE,
                // Void Crystal
                VOID_CRYSTAL_SHARD, VOID_CRYSTAL, VOID_CRYSTAL_DUST,
                // Plasma Glass ingredient
                PLASMA_GLASS,
                // Living trees
                HEARTSAP,
                // Storage blocks + their Creative testing variants
                BATTERY_ITEM, FLUID_TANK_ITEM, GAS_TANK_ITEM, ITEM_STORE_ITEM,
                CREATIVE_BATTERY_ITEM, CREATIVE_FLUID_TANK_ITEM, CREATIVE_GAS_TANK_ITEM, CREATIVE_ITEM_STORE_ITEM,
                TRASH_CAN_ITEM, ORE_RECLAIMER_ITEM,
                // Shared machine tools
                CONFIGURATOR, FIELD_REPAIR_KIT, SPEED_MODULE, EFFICIENCY_MODULE, RANGE_MODULE, CAPACITY_MODULE);
    }

    /**
     * Adds every Core item to Core's own Neroland creative tab as <b>lazy</b> suppliers: they resolve at
     * tab-build time (after registration), so this is safe to call during init on the deferred-registration
     * (NeoForge / Forge) loaders. Called from {@link CoreRegistries#init()}.
     */
    public static void addToCreativeTab() {
        creativeOrder().forEach(entry -> CoreCreativeTab.addCore(entry::get));
        // Every Nero ore and its raw material (1.25.0), after Core's own materials and machines.
        za.co.neroland.nerolandcore.ore.CoreOres.creativeOrder().forEach(entry -> CoreCreativeTab.addCore(entry::get));
    }

    private ModItems() {
    }

    /** Force class-load so the static item registrations run. */
    public static void init() {
    }
}
