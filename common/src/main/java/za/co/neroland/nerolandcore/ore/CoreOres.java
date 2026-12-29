package za.co.neroland.nerolandcore.ore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.UnaryOperator;

import net.minecraft.ChatFormatting;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
//? if >=1.21.2 {
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
//?}
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
//? if >=26.4 {
import net.minecraft.world.level.block.sounds.BlockSoundSets;
//?} else {
/*import net.minecraft.world.level.block.SoundType;
*///?}
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.MapColor;

import za.co.neroland.nerolandcore.registry.ModBlocks;
import za.co.neroland.nerolandcore.registry.ModItems;
import za.co.neroland.nerolandcore.registry.PropertiesCompat;
import za.co.neroland.nerolandcore.registry.RegistrationProvider.RegistryEntry;

/**
 * Every Neroland ore, and the raw material each one drops, registered under the {@code nerolandcore}
 * namespace. Core owns the blocks and items only; it generates none of them. The mod each ore comes from
 * (its <em>home mod</em>) keeps placing it in the world: Nerospace on its planets, NeroEvents in meteor
 * craters. NeroPower's Pallurite has no ore block, so only its dust lives here.
 *
 * <p>Before 1.25.0 these ids lived in their home mods. {@link za.co.neroland.nerolandcore.registry.LegacyIds}
 * maps the old ids onto these, so existing worlds keep their ores and stored items. Without its home mod an
 * ore can be turned into a vanilla material in the Ore Reclaimer.
 *
 * <p>Reference these entries (or the {@code c:ores/*}, {@code c:raw_materials/*} and {@code c:gems/*} tags)
 * rather than the registry ids.
 *
 * @since 1.25.0
 */
public final class CoreOres {

    /** Home mod id of every ore and raw material here, keyed by registry path. */
    private static final Map<String, String> HOME_MODS = new LinkedHashMap<>();
    private static final List<RegistryEntry<? extends ItemLike>> CREATIVE = new ArrayList<>();

    // --- Nerospace: Overworld and Greenxertz -----------------------------------------------------------
    public static final RegistryEntry<NeroOreBlock> NEROSIUM_ORE = ore("nerosium_ore", "nerospace", OreHost.NEROSIUM,
            //? if >=26.4 {
            p -> p.mapColor(MapColor.STONE).strength(3.0F, 3.0F).sound(BlockSoundSets.STONE));
            //?} else {
            /*p -> p.mapColor(MapColor.STONE).strength(3.0F, 3.0F).sound(SoundType.STONE));
            *///?}
    public static final RegistryEntry<NeroOreBlock> DEEPSLATE_NEROSIUM_ORE = ore("deepslate_nerosium_ore", "nerospace",
            //? if >=26.4 {
            p -> p.mapColor(MapColor.DEEPSLATE).strength(4.5F, 3.0F).sound(BlockSoundSets.DEEPSLATE));
            //?} else {
            /*p -> p.mapColor(MapColor.DEEPSLATE).strength(4.5F, 3.0F).sound(SoundType.DEEPSLATE));
            *///?}
    public static final RegistryEntry<Block> RAW_NEROSIUM_BLOCK = block("raw_nerosium_block", "nerospace", Block::new,
            p -> p.mapColor(MapColor.COLOR_LIGHT_BLUE).strength(5.0F, 6.0F).requiresCorrectToolForDrops()
                    //? if >=26.4 {
                    .sound(BlockSoundSets.METAL));
                    //?} else {
                    /*.sound(SoundType.METAL));
                    *///?}
    public static final RegistryEntry<NeroOreBlock> NEROSTEEL_ORE = ore("nerosteel_ore", "nerospace", OreHost.NEROSTEEL,
            //? if >=26.4 {
            p -> p.mapColor(MapColor.STONE).strength(3.0F, 3.0F).sound(BlockSoundSets.STONE));
            //?} else {
            /*p -> p.mapColor(MapColor.STONE).strength(3.0F, 3.0F).sound(SoundType.STONE));
            *///?}
    public static final RegistryEntry<NeroOreBlock> XERTZ_QUARTZ_ORE = ore("xertz_quartz_ore", "nerospace", OreHost.OVERWORLD_STONES,
            //? if >=26.4 {
            p -> p.mapColor(MapColor.STONE).strength(3.0F, 3.0F).sound(BlockSoundSets.NETHER_ORE));
            //?} else {
            /*p -> p.mapColor(MapColor.STONE).strength(3.0F, 3.0F).sound(SoundType.NETHER_ORE));
            *///?}
    public static final RegistryEntry<DrippingOreBlock> AMBER_SAP_ORE = block("amber_sap_ore", "nerospace",
            DrippingOreBlock::new, p -> p.mapColor(MapColor.COLOR_ORANGE).strength(2.5F, 2.5F)
                    //? if >=26.4 {
                    .requiresCorrectToolForDrops().sound(BlockSoundSets.WOOD));
                    //?} else {
                    /*.requiresCorrectToolForDrops().sound(SoundType.WOOD));
                    *///?}

    // --- Nerospace: Luna ---------------------------------------------------------------------------------
    public static final RegistryEntry<NeroOreBlock> ILMENITE_ORE = ore("ilmenite_ore", "nerospace", OreHost.ILMENITE,
            //? if >=26.4 {
            p -> p.mapColor(MapColor.STONE).strength(3.0F, 3.0F).sound(BlockSoundSets.STONE));
            //?} else {
            /*p -> p.mapColor(MapColor.STONE).strength(3.0F, 3.0F).sound(SoundType.STONE));
            *///?}
    public static final RegistryEntry<NeroOreBlock> CHEESE_ORE = ore("cheese_ore", "nerospace", OreHost.CHEESE,
            //? if >=26.4 {
            p -> p.mapColor(MapColor.STONE).strength(3.0F, 3.0F).sound(BlockSoundSets.STONE));
            //?} else {
            /*p -> p.mapColor(MapColor.STONE).strength(3.0F, 3.0F).sound(SoundType.STONE));
            *///?}

    // --- Nerospace: Mars ---------------------------------------------------------------------------------
    public static final RegistryEntry<NeroOreBlock> HEMATITE_ORE = ore("hematite_ore", "nerospace", OreHost.HEMATITE,
            //? if >=26.4 {
            p -> p.mapColor(MapColor.TERRACOTTA_RED).strength(3.0F, 3.0F).sound(BlockSoundSets.STONE));
            //?} else {
            /*p -> p.mapColor(MapColor.TERRACOTTA_RED).strength(3.0F, 3.0F).sound(SoundType.STONE));
            *///?}

    // --- Nerospace: Cindara, Glacira, Nyxara --------------------------------------------------------------
    public static final RegistryEntry<NeroOreBlock> CINDRITE_ORE = ore("cindrite_ore", "nerospace", OreHost.OVERWORLD_STONES,
            //? if >=26.4 {
            p -> p.mapColor(MapColor.COLOR_BLACK).strength(3.5F, 3.0F).sound(BlockSoundSets.STONE));
            //?} else {
            /*p -> p.mapColor(MapColor.COLOR_BLACK).strength(3.5F, 3.0F).sound(SoundType.STONE));
            *///?}
    public static final RegistryEntry<NeroOreBlock> GLACITE_ORE = ore("glacite_ore", "nerospace", OreHost.OVERWORLD_STONES,
            //? if >=26.4 {
            p -> p.mapColor(MapColor.ICE).strength(3.5F, 3.0F).sound(BlockSoundSets.STONE));
            //?} else {
            /*p -> p.mapColor(MapColor.ICE).strength(3.5F, 3.0F).sound(SoundType.STONE));
            *///?}
    public static final RegistryEntry<NeroOreBlock> VOIDGLASS_ORE = ore("voidglass_ore", "nerospace", OreHost.VOIDGLASS,
            //? if >=26.4 {
            p -> p.mapColor(MapColor.COLOR_PURPLE).strength(3.5F, 3.5F).sound(BlockSoundSets.STONE).lightLevel(s -> 1));
            //?} else {
            /*p -> p.mapColor(MapColor.COLOR_PURPLE).strength(3.5F, 3.5F).sound(SoundType.STONE).lightLevel(s -> 1));
            *///?}

    // --- Nerospace: Europa -------------------------------------------------------------------------------
    public static final RegistryEntry<NeroOreBlock> BRINE_SALT_ORE = ore("brine_salt_ore", "nerospace", OreHost.BRINE_SALT,
            //? if >=26.4 {
            p -> p.mapColor(MapColor.LAPIS).strength(3.0F, 3.0F).sound(BlockSoundSets.GLASS));
            //?} else {
            /*p -> p.mapColor(MapColor.LAPIS).strength(3.0F, 3.0F).sound(SoundType.GLASS));
            *///?}
    public static final RegistryEntry<NeroOreBlock> VENT_SULFIDE_ORE = ore("vent_sulfide_ore", "nerospace",
            //? if >=26.4 {
            p -> p.mapColor(MapColor.COLOR_BLACK).strength(3.5F, 3.5F).sound(BlockSoundSets.BASALT));
            //?} else {
            /*p -> p.mapColor(MapColor.COLOR_BLACK).strength(3.5F, 3.5F).sound(SoundType.BASALT));
            *///?}
    public static final RegistryEntry<NeroOreBlock> EUROPIUM_ORE = ore("europium_ore", "nerospace",
            //? if >=26.4 {
            p -> p.mapColor(MapColor.COLOR_BLACK).strength(3.0F, 3.0F).sound(BlockSoundSets.BASALT).lightLevel(s -> 2));
            //?} else {
            /*p -> p.mapColor(MapColor.COLOR_BLACK).strength(3.0F, 3.0F).sound(SoundType.BASALT).lightLevel(s -> 2));
            *///?}

    // --- NeroEvents: meteor craters ----------------------------------------------------------------------
    public static final RegistryEntry<NeroOreBlock> EMBEDDED_METEOR_ORE = ore("embedded_meteor_ore", "neroevents",
            //? if >=26.4 {
            p -> p.mapColor(MapColor.COLOR_BLACK).strength(3.0F, 6.0F).sound(BlockSoundSets.BASALT));
            //?} else {
            /*p -> p.mapColor(MapColor.COLOR_BLACK).strength(3.0F, 6.0F).sound(SoundType.BASALT));
            *///?}

    // --- Nerospace: Titan (since 1.26.0) ----------------------------------------------------------------
    public static final RegistryEntry<NeroOreBlock> CLATHRATE_ORE = ore("clathrate_ore", "nerospace",
            //? if >=26.4 {
            p -> p.mapColor(MapColor.ICE).strength(3.0F, 3.0F).sound(BlockSoundSets.GLASS));
            //?} else {
            /*p -> p.mapColor(MapColor.ICE).strength(3.0F, 3.0F).sound(SoundType.GLASS));
            *///?}

    // --- Nerospace: the solar system (since 1.29.0) ------------------------------------------------------
    /** Cinnabar Ore: Mercury's ore. */
    public static final RegistryEntry<NeroOreBlock> CINNABAR_ORE = ore("cinnabar_ore", "nerospace",
            //? if >=26.4 {
            p -> p.mapColor(MapColor.COLOR_RED).strength(3.0F, 3.0F).sound(BlockSoundSets.STONE));
            //?} else {
            /*p -> p.mapColor(MapColor.COLOR_RED).strength(3.0F, 3.0F).sound(SoundType.STONE));
            *///?}
    /** Tesserite Ore: Venus's ore. */
    public static final RegistryEntry<NeroOreBlock> TESSERITE_ORE = ore("tesserite_ore", "nerospace",
            //? if >=26.4 {
            p -> p.mapColor(MapColor.COLOR_ORANGE).strength(3.0F, 3.0F).sound(BlockSoundSets.STONE));
            //?} else {
            /*p -> p.mapColor(MapColor.COLOR_ORANGE).strength(3.0F, 3.0F).sound(SoundType.STONE));
            *///?}
    /** Jovium Ore: Jupiter's ore. */
    public static final RegistryEntry<NeroOreBlock> JOVIUM_ORE = ore("jovium_ore", "nerospace",
            //? if >=26.4 {
            p -> p.mapColor(MapColor.TERRACOTTA_ORANGE).strength(3.0F, 3.0F).sound(BlockSoundSets.STONE));
            //?} else {
            /*p -> p.mapColor(MapColor.TERRACOTTA_ORANGE).strength(3.0F, 3.0F).sound(SoundType.STONE));
            *///?}
    /** Cronium Ore: Saturn's ore. */
    public static final RegistryEntry<NeroOreBlock> CRONIUM_ORE = ore("cronium_ore", "nerospace",
            //? if >=26.4 {
            p -> p.mapColor(MapColor.TERRACOTTA_YELLOW).strength(3.0F, 3.0F).sound(BlockSoundSets.STONE));
            //?} else {
            /*p -> p.mapColor(MapColor.TERRACOTTA_YELLOW).strength(3.0F, 3.0F).sound(SoundType.STONE));
            *///?}
    /** Caelite Ore: Uranus's ore. */
    public static final RegistryEntry<NeroOreBlock> CAELITE_ORE = ore("caelite_ore", "nerospace",
            //? if >=26.4 {
            p -> p.mapColor(MapColor.COLOR_CYAN).strength(3.0F, 3.0F).sound(BlockSoundSets.STONE));
            //?} else {
            /*p -> p.mapColor(MapColor.COLOR_CYAN).strength(3.0F, 3.0F).sound(SoundType.STONE));
            *///?}
    /** Abyssite Ore: Neptune's ore. */
    public static final RegistryEntry<NeroOreBlock> ABYSSITE_ORE = ore("abyssite_ore", "nerospace",
            //? if >=26.4 {
            p -> p.mapColor(MapColor.COLOR_BLUE).strength(3.0F, 3.0F).sound(BlockSoundSets.STONE));
            //?} else {
            /*p -> p.mapColor(MapColor.COLOR_BLUE).strength(3.0F, 3.0F).sound(SoundType.STONE));
            *///?}
    /** Charonite Ore: Pluto's ore. */
    public static final RegistryEntry<NeroOreBlock> CHARONITE_ORE = ore("charonite_ore", "nerospace",
            //? if >=26.4 {
            p -> p.mapColor(MapColor.COLOR_PURPLE).strength(3.0F, 3.0F).sound(BlockSoundSets.STONE));
            //?} else {
            /*p -> p.mapColor(MapColor.COLOR_PURPLE).strength(3.0F, 3.0F).sound(SoundType.STONE));
            *///?}
    /** Ganymedite Ore: Ganymede's ore. */
    public static final RegistryEntry<NeroOreBlock> GANYMEDITE_ORE = ore("ganymedite_ore", "nerospace",
            //? if >=26.4 {
            p -> p.mapColor(MapColor.COLOR_GRAY).strength(3.0F, 3.0F).sound(BlockSoundSets.STONE));
            //?} else {
            /*p -> p.mapColor(MapColor.COLOR_GRAY).strength(3.0F, 3.0F).sound(SoundType.STONE));
            *///?}
    /** Callistite Ore: Callisto's ore. */
    public static final RegistryEntry<NeroOreBlock> CALLISTITE_ORE = ore("callistite_ore", "nerospace",
            //? if >=26.4 {
            p -> p.mapColor(MapColor.COLOR_BROWN).strength(3.0F, 3.0F).sound(BlockSoundSets.STONE));
            //?} else {
            /*p -> p.mapColor(MapColor.COLOR_BROWN).strength(3.0F, 3.0F).sound(SoundType.STONE));
            *///?}
    /** Ferronickel Ore: the asteroid belt's iron-nickel rock (since 1.38.0). */
    public static final RegistryEntry<NeroOreBlock> FERRONICKEL_ORE = ore("ferronickel_ore", "nerospace",
            //? if >=26.4 {
            p -> p.mapColor(MapColor.METAL).strength(3.0F, 3.0F).sound(BlockSoundSets.STONE));
            //?} else {
            /*p -> p.mapColor(MapColor.METAL).strength(3.0F, 3.0F).sound(SoundType.STONE));
            *///?}
    /** Iridium Ore: the belt's rare, dense ore (since 1.38.0). */
    public static final RegistryEntry<NeroOreBlock> IRIDIUM_ORE = ore("iridium_ore", "nerospace",
            //? if >=26.4 {
            p -> p.mapColor(MapColor.COLOR_BLACK).strength(4.5F, 6.0F).sound(BlockSoundSets.STONE));
            //?} else {
            /*p -> p.mapColor(MapColor.COLOR_BLACK).strength(4.5F, 6.0F).sound(SoundType.STONE));
            *///?}
    /** Volatile Ice: frozen gases in the belt, glowing faintly (since 1.38.0). */
    public static final RegistryEntry<NeroOreBlock> VOLATILE_ICE = ore("volatile_ice", "nerospace",
            //? if >=26.4 {
            p -> p.mapColor(MapColor.ICE).strength(1.5F, 1.5F).lightLevel(s -> 3).sound(BlockSoundSets.GLASS));
            //?} else {
            /*p -> p.mapColor(MapColor.ICE).strength(1.5F, 1.5F).lightLevel(s -> 3).sound(SoundType.GLASS));
            *///?}

    // --- Block items (creative order follows the blocks above) ------------------------------------------
    public static final RegistryEntry<BlockItem> NEROSIUM_ORE_ITEM = blockItem("nerosium_ore", NEROSIUM_ORE);
    public static final RegistryEntry<BlockItem> DEEPSLATE_NEROSIUM_ORE_ITEM =
            blockItem("deepslate_nerosium_ore", DEEPSLATE_NEROSIUM_ORE);
    public static final RegistryEntry<BlockItem> RAW_NEROSIUM_BLOCK_ITEM = blockItem("raw_nerosium_block", RAW_NEROSIUM_BLOCK);
    public static final RegistryEntry<BlockItem> NEROSTEEL_ORE_ITEM = blockItem("nerosteel_ore", NEROSTEEL_ORE);
    public static final RegistryEntry<BlockItem> XERTZ_QUARTZ_ORE_ITEM = blockItem("xertz_quartz_ore", XERTZ_QUARTZ_ORE);
    public static final RegistryEntry<BlockItem> AMBER_SAP_ORE_ITEM = blockItem("amber_sap_ore", AMBER_SAP_ORE);
    public static final RegistryEntry<BlockItem> ILMENITE_ORE_ITEM = blockItem("ilmenite_ore", ILMENITE_ORE);
    public static final RegistryEntry<BlockItem> CHEESE_ORE_ITEM = blockItem("cheese_ore", CHEESE_ORE);
    public static final RegistryEntry<BlockItem> HEMATITE_ORE_ITEM = blockItem("hematite_ore", HEMATITE_ORE);
    public static final RegistryEntry<BlockItem> CINDRITE_ORE_ITEM = blockItem("cindrite_ore", CINDRITE_ORE);
    public static final RegistryEntry<BlockItem> GLACITE_ORE_ITEM = blockItem("glacite_ore", GLACITE_ORE);
    public static final RegistryEntry<BlockItem> VOIDGLASS_ORE_ITEM = blockItem("voidglass_ore", VOIDGLASS_ORE);
    public static final RegistryEntry<BlockItem> BRINE_SALT_ORE_ITEM = blockItem("brine_salt_ore", BRINE_SALT_ORE);
    public static final RegistryEntry<BlockItem> VENT_SULFIDE_ORE_ITEM = blockItem("vent_sulfide_ore", VENT_SULFIDE_ORE);
    public static final RegistryEntry<BlockItem> EUROPIUM_ORE_ITEM = blockItem("europium_ore", EUROPIUM_ORE);
    public static final RegistryEntry<BlockItem> EMBEDDED_METEOR_ORE_ITEM =
            blockItem("embedded_meteor_ore", EMBEDDED_METEOR_ORE);
    public static final RegistryEntry<BlockItem> CLATHRATE_ORE_ITEM = blockItem("clathrate_ore", CLATHRATE_ORE);
    public static final RegistryEntry<BlockItem> CINNABAR_ORE_ITEM = blockItem("cinnabar_ore", CINNABAR_ORE);
    public static final RegistryEntry<BlockItem> TESSERITE_ORE_ITEM = blockItem("tesserite_ore", TESSERITE_ORE);
    public static final RegistryEntry<BlockItem> JOVIUM_ORE_ITEM = blockItem("jovium_ore", JOVIUM_ORE);
    public static final RegistryEntry<BlockItem> CRONIUM_ORE_ITEM = blockItem("cronium_ore", CRONIUM_ORE);
    public static final RegistryEntry<BlockItem> CAELITE_ORE_ITEM = blockItem("caelite_ore", CAELITE_ORE);
    public static final RegistryEntry<BlockItem> ABYSSITE_ORE_ITEM = blockItem("abyssite_ore", ABYSSITE_ORE);
    public static final RegistryEntry<BlockItem> CHARONITE_ORE_ITEM = blockItem("charonite_ore", CHARONITE_ORE);
    public static final RegistryEntry<BlockItem> GANYMEDITE_ORE_ITEM = blockItem("ganymedite_ore", GANYMEDITE_ORE);
    public static final RegistryEntry<BlockItem> CALLISTITE_ORE_ITEM = blockItem("callistite_ore", CALLISTITE_ORE);
    public static final RegistryEntry<BlockItem> FERRONICKEL_ORE_ITEM = blockItem("ferronickel_ore", FERRONICKEL_ORE);
    public static final RegistryEntry<BlockItem> IRIDIUM_ORE_ITEM = blockItem("iridium_ore", IRIDIUM_ORE);
    public static final RegistryEntry<BlockItem> VOLATILE_ICE_ITEM = blockItem("volatile_ice", VOLATILE_ICE);

    // --- Raw materials -----------------------------------------------------------------------------------
    public static final RegistryEntry<Item> RAW_NEROSIUM = item("raw_nerosium", "nerospace");
    public static final RegistryEntry<Item> RAW_NEROSTEEL = item("raw_nerosteel", "nerospace");
    public static final RegistryEntry<Item> XERTZ_QUARTZ = item("xertz_quartz", "nerospace");
    public static final RegistryEntry<Item> AMBER_SAP = item("amber_sap", "nerospace");
    public static final RegistryEntry<Item> RAW_ILMENITE = item("raw_ilmenite", "nerospace");
    /** Moon Cheese: food (4 hunger, Regeneration I for 20 s) with one line of tooltip. */
    public static final RegistryEntry<TooltipItem> MOON_CHEESE = ModItems.ITEMS.register("moon_cheese",
            //? if >=1.21.2 {
            key -> new TooltipItem(PropertiesCompat.item(key).food(cheeseFood(), cheeseConsumable()),
            //?} else {
            /*key -> new TooltipItem(PropertiesCompat.item(key).food(cheeseFood()),
            *///?}
                    "item.nerolandcore.moon_cheese.tooltip", ChatFormatting.GOLD, ChatFormatting.ITALIC));
    public static final RegistryEntry<Item> RAW_HEMATITE = item("raw_hematite", "nerospace");
    public static final RegistryEntry<Item> CINDRITE = item("cindrite", "nerospace");
    public static final RegistryEntry<Item> GLACITE = item("glacite", "nerospace");
    public static final RegistryEntry<Item> VOIDGLASS = item("voidglass", "nerospace");
    public static final RegistryEntry<Item> BRINE_SALT = item("brine_salt", "nerospace");
    public static final RegistryEntry<Item> RAW_VENT_SULFIDE = item("raw_vent_sulfide", "nerospace");
    /** Raw Europium: a decorative gem with one line of tooltip. */
    public static final RegistryEntry<TooltipItem> RAW_EUROPIUM = ModItems.ITEMS.register("raw_europium",
            key -> new TooltipItem(PropertiesCompat.item(key), "item.nerolandcore.raw_europium.tooltip",
                    ChatFormatting.RED, ChatFormatting.ITALIC));
    /** Pallurite Dust: NeroPower's fertile fuel, centrifuged from tuff and fertile sources. */
    public static final RegistryEntry<Item> PALLURITE_DUST = item("pallurite_dust", "neropower");
    /** Methane Clathrate: Titan's raw drop, a chunk of methane-laden ice. */
    public static final RegistryEntry<Item> METHANE_CLATHRATE = item("methane_clathrate", "nerospace");
    public static final RegistryEntry<Item> RAW_CINNABAR = item("raw_cinnabar", "nerospace");
    public static final RegistryEntry<Item> RAW_TESSERITE = item("raw_tesserite", "nerospace");
    public static final RegistryEntry<Item> RAW_JOVIUM = item("raw_jovium", "nerospace");
    public static final RegistryEntry<Item> RAW_CRONIUM = item("raw_cronium", "nerospace");
    public static final RegistryEntry<Item> RAW_CAELITE = item("raw_caelite", "nerospace");
    public static final RegistryEntry<Item> RAW_ABYSSITE = item("raw_abyssite", "nerospace");
    public static final RegistryEntry<Item> RAW_CHARONITE = item("raw_charonite", "nerospace");
    public static final RegistryEntry<Item> RAW_GANYMEDITE = item("raw_ganymedite", "nerospace");
    public static final RegistryEntry<Item> RAW_CALLISTITE = item("raw_callistite", "nerospace");
    public static final RegistryEntry<Item> RAW_FERRONICKEL = item("raw_ferronickel", "nerospace");
    public static final RegistryEntry<Item> RAW_IRIDIUM = item("raw_iridium", "nerospace");
    /** Volatile Ice Shard: Volatile Ice's drop, water and fuel for whoever can melt it. */
    public static final RegistryEntry<Item> VOLATILE_ICE_SHARD = item("volatile_ice_shard", "nerospace");

    static {
        HOME_MODS.put("moon_cheese", "nerospace");
        HOME_MODS.put("raw_europium", "nerospace");
        CREATIVE.add(RAW_NEROSIUM);
        CREATIVE.add(RAW_NEROSTEEL);
        CREATIVE.add(XERTZ_QUARTZ);
        CREATIVE.add(AMBER_SAP);
        CREATIVE.add(RAW_ILMENITE);
        CREATIVE.add(MOON_CHEESE);
        CREATIVE.add(RAW_HEMATITE);
        CREATIVE.add(CINDRITE);
        CREATIVE.add(GLACITE);
        CREATIVE.add(VOIDGLASS);
        CREATIVE.add(BRINE_SALT);
        CREATIVE.add(RAW_VENT_SULFIDE);
        CREATIVE.add(RAW_EUROPIUM);
        CREATIVE.add(PALLURITE_DUST);
        CREATIVE.add(METHANE_CLATHRATE);
        CREATIVE.add(RAW_CINNABAR);
        CREATIVE.add(RAW_TESSERITE);
        CREATIVE.add(RAW_JOVIUM);
        CREATIVE.add(RAW_CRONIUM);
        CREATIVE.add(RAW_CAELITE);
        CREATIVE.add(RAW_ABYSSITE);
        CREATIVE.add(RAW_CHARONITE);
        CREATIVE.add(RAW_GANYMEDITE);
        CREATIVE.add(RAW_CALLISTITE);
        CREATIVE.add(RAW_FERRONICKEL);
        CREATIVE.add(RAW_IRIDIUM);
        CREATIVE.add(VOLATILE_ICE_SHARD);
    }

    private CoreOres() {
    }

    /** Force class-load so the static registrations run. Blocks register before their items. */
    public static void init() {
    }

    /** Registry path → home mod id for every ore and raw material here. */
    public static Map<String, String> homeMods() {
        return Collections.unmodifiableMap(HOME_MODS);
    }

    /** Every ore item, in creative-tab order. */
    public static List<RegistryEntry<? extends ItemLike>> creativeOrder() {
        return Collections.unmodifiableList(CREATIVE);
    }

    static FoodProperties cheeseFood() {
        //? if >=1.21.2 {
        return new FoodProperties.Builder().nutrition(4).saturationModifier(0.6F).alwaysEdible().build();
        //?} else if >=1.20.5 {
        /*return new FoodProperties.Builder().nutrition(4).saturationModifier(0.6F).alwaysEdible().fast()
                .effect(new MobEffectInstance(MobEffects.REGENERATION, 400, 0), 1.0F).build();
        *///?} else {
        /*return new FoodProperties.Builder().nutrition(4).saturationMod(0.6F).alwaysEat().fast()
                .effect(new MobEffectInstance(MobEffects.REGENERATION, 400, 0), 1.0F).build();
        *///?}
    }

    //? if >=1.21.2 {
    static Consumable cheeseConsumable() {
        return Consumables.defaultFood().consumeSeconds(0.8F)
                .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.REGENERATION, 400, 0)))
                .build();
    }
    //?}

    private static RegistryEntry<NeroOreBlock> ore(String name, String homeMod,
            UnaryOperator<BlockBehaviour.Properties> props) {
        return block(name, homeMod, NeroOreBlock::new, p -> props.apply(p).requiresCorrectToolForDrops());
    }

    /** An ore that is found in more than one rock. */
    private static RegistryEntry<NeroOreBlock> ore(String name, String homeMod, EnumProperty<OreHost> hosts,
            UnaryOperator<BlockBehaviour.Properties> props) {
        return block(name, homeMod, p -> new HostedOreBlock(p) {
            // A captured variable is in place before the super constructor asks for it.
            @Override
            public EnumProperty<OreHost> hostProperty() {
                return hosts;
            }
        }, p -> props.apply(p).requiresCorrectToolForDrops());
    }

    private static <B extends Block> RegistryEntry<B> block(String name, String homeMod,
            Function<BlockBehaviour.Properties, B> factory, UnaryOperator<BlockBehaviour.Properties> props) {
        HOME_MODS.put(name, homeMod);
        return ModBlocks.BLOCKS.register(name, key -> factory.apply(props.apply(PropertiesCompat.block(key))));
    }

    private static RegistryEntry<BlockItem> blockItem(String name, RegistryEntry<? extends Block> block) {
        // 26.x: each block item needs a mirrored item.nerolandcore.<id> lang entry (see ModItems).
        RegistryEntry<BlockItem> entry = ModItems.ITEMS.register(name,
                key -> new BlockItem(block.get(), PropertiesCompat.item(key)));
        CREATIVE.add(entry);
        return entry;
    }

    private static RegistryEntry<Item> item(String name, String homeMod) {
        HOME_MODS.put(name, homeMod);
        return ModItems.ITEMS.register(name, key -> new Item(PropertiesCompat.item(key)));
    }
}
