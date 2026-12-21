package za.co.neroland.nerolandcore.registry;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.jetbrains.annotations.Nullable;

/**
 * Block, item and block-entity ids that moved into Neroland Core from another Nero mod, so a world saved
 * before the move still loads them. Every moved entry keeps its path and only changes namespace:
 * {@code nerospace:hematite_ore} becomes {@code nerolandcore:hematite_ore}.
 *
 * <ul>
 *   <li>Nerospace storage blocks (Core 1.0): Battery, Fluid Tank, Gas Tank, Item Store, their Creative
 *       variants and the Trash Can. Blocks, items and block-entity types.</li>
 *   <li>Every Nero ore and the raw material it drops (Core 1.25.0): Nerospace's planet ores, NeroEvents'
 *       Embedded Meteor Ore and NeroPower's Pallurite Dust. Blocks and items.</li>
 *   <li>The shared machine tools (Core 1.33.0): the Configurator and the Speed, Efficiency, Range and
 *       Capacity Modules from NeroTech, NeroColonies, NeroAgriculture, Nerospace, NeroLogistics and
 *       NeroSecurity, plus Nerospace's copy of the Sentry test block. Items (and that one block).</li>
 *   <li>Renamed on the move (Core 1.36.0): Nerospace's Void Shard, which was the same material as Core's Void
 *       Crystal Shard, becomes {@code nerolandcore:void_crystal_shard}. See {@link #blockOrItem}.</li>
 * </ul>
 *
 * <p>The table is consulted by {@code MappedRegistryLegacyAliasMixin} on every loader, by NeoForge's
 * registry aliases and by Forge's missing-mappings event. An old id is only redirected while nothing is
 * registered under it, so an older home mod that still registers its own copy is left alone.
 *
 * <p>Most entries keep their path. The few that are renamed on the way in live in a separate table, and
 * {@link #blockOrItemAliases()} merges both for the loader code.
 *
 * <p>Plain strings only, so the table can be unit-tested without Minecraft.
 *
 * @since 1.25.0
 */
public final class LegacyIds {

    public static final String CORE = "nerolandcore";

    private static final List<String> STORAGE = List.of(
            "battery", "fluid_tank", "gas_tank", "item_store",
            "creative_battery", "creative_fluid_tank", "creative_gas_tank", "creative_item_store",
            "trash_can");

    private static final List<String> NEROSPACE_ORES = List.of(
            "nerosium_ore", "deepslate_nerosium_ore", "raw_nerosium_block", "nerosteel_ore",
            "xertz_quartz_ore", "amber_sap_ore", "ilmenite_ore", "cheese_ore", "hematite_ore",
            "cindrite_ore", "glacite_ore", "voidglass_ore", "brine_salt_ore", "vent_sulfide_ore",
            "europium_ore",
            "raw_nerosium", "raw_nerosteel", "xertz_quartz", "amber_sap", "raw_ilmenite", "moon_cheese",
            "raw_hematite", "cindrite", "glacite", "voidglass", "brine_salt", "raw_vent_sulfide",
            "raw_europium");

    private static final List<String> MODULES = List.of(
            "speed_module", "efficiency_module", "range_module", "capacity_module");

    private static final Map<String, Set<String>> BLOCKS_AND_ITEMS = new LinkedHashMap<>();
    private static final Map<String, Set<String>> BLOCK_ENTITY_TYPES = new LinkedHashMap<>();
    /** Old namespace → old path → Core path, for blocks and items whose path changed on the move. */
    private static final Map<String, Map<String, String>> RENAMED_BLOCKS_AND_ITEMS = new LinkedHashMap<>();

    static {
        Set<String> nerospace = new LinkedHashSet<>(STORAGE);
        nerospace.addAll(NEROSPACE_ORES);
        // 1.33.0: shared machine tools.
        nerospace.addAll(List.of("configurator", "speed_module", "efficiency_module", "sentry_test"));
        BLOCKS_AND_ITEMS.put("nerospace", Set.copyOf(nerospace));
        BLOCKS_AND_ITEMS.put("neroevents", Set.of("embedded_meteor_ore"));
        BLOCKS_AND_ITEMS.put("neropower", Set.of("pallurite_dust"));
        Set<String> nerotech = new LinkedHashSet<>(List.of("configurator"));
        nerotech.addAll(MODULES);
        BLOCKS_AND_ITEMS.put("nerotech", Set.copyOf(nerotech));
        BLOCKS_AND_ITEMS.put("nerocolonies", Set.copyOf(MODULES));
        BLOCKS_AND_ITEMS.put("neroagriculture", Set.of("speed_module", "efficiency_module"));
        BLOCKS_AND_ITEMS.put("nerologistics", Set.of("configurator"));
        BLOCKS_AND_ITEMS.put("nerosecurity", Set.of("range_module"));
        BLOCK_ENTITY_TYPES.put("nerospace", Set.copyOf(STORAGE));
        // 1.36.0: Nerospace's Void Shard was a second Void Crystal Shard.
        RENAMED_BLOCKS_AND_ITEMS.put("nerospace", Map.of("void_shard", "void_crystal_shard"));
    }

    private LegacyIds() {
    }

    /**
     * The Core path a moved block or item id now has, or {@code null} if {@code namespace:path} did not
     * move.
     */
    @Nullable
    public static String blockOrItem(String namespace, String path) {
        Set<String> moved = BLOCKS_AND_ITEMS.get(namespace);
        if (moved != null && moved.contains(path)) {
            return path;
        }
        Map<String, String> renamed = RENAMED_BLOCKS_AND_ITEMS.get(namespace);
        return renamed == null ? null : renamed.get(path);
    }

    /**
     * Whether {@code namespace:path} is an ore or ore drop that moved into Core in 1.25.0 (not one of the older
     * storage blocks). Core registers these but never generates them; their home mod does.
     */
    public static boolean movedOre(String namespace, String path) {
        return switch (namespace) {
            case "nerospace" -> NEROSPACE_ORES.contains(path);
            case "neroevents" -> "embedded_meteor_ore".equals(path);
            case "neropower" -> "pallurite_dust".equals(path);
            default -> false;
        };
    }

    /** As {@link #blockOrItem} for block-entity types. */
    @Nullable
    public static String blockEntityType(String namespace, String path) {
        Set<String> moved = BLOCK_ENTITY_TYPES.get(namespace);
        return moved != null && moved.contains(path) ? path : null;
    }

    /**
     * Whether a registry alias {@code srcNamespace:srcPath -> dstNamespace:dstPath} is one of Core's own legacy
     * redirects: the source is a moved id and the target is the Core id it moved to. A loader uses this to drop
     * such an alias while the old home mod still registers the source id itself (since 1.37.1).
     *
     * @param blockEntityType {@code true} for the block-entity-type registry, {@code false} for blocks and items
     */
    public static boolean isCoreRedirect(boolean blockEntityType, String srcNamespace, String srcPath,
            String dstNamespace, String dstPath) {
        if (!CORE.equals(dstNamespace) || CORE.equals(srcNamespace)) {
            return false;
        }
        String moved = blockEntityType ? blockEntityType(srcNamespace, srcPath) : blockOrItem(srcNamespace, srcPath);
        return moved != null && moved.equals(dstPath);
    }

    /**
     * Old namespace → old path → Core path for every moved block and item, renamed ones included (since
     * 1.36.0). The loader alias code reads this one.
     */
    public static Map<String, Map<String, String>> blockOrItemAliases() {
        Map<String, Map<String, String>> out = new LinkedHashMap<>();
        BLOCKS_AND_ITEMS.forEach((namespace, paths) -> {
            Map<String, String> map = out.computeIfAbsent(namespace, key -> new LinkedHashMap<>());
            paths.forEach(path -> map.put(path, path));
        });
        RENAMED_BLOCKS_AND_ITEMS.forEach((namespace, paths) ->
                out.computeIfAbsent(namespace, key -> new LinkedHashMap<>()).putAll(paths));
        return java.util.Collections.unmodifiableMap(out);
    }

    /** Old namespace → old path → Core path for block-entity types (since 1.36.0; none are renamed). */
    public static Map<String, Map<String, String>> blockEntityTypeAliases() {
        Map<String, Map<String, String>> out = new LinkedHashMap<>();
        BLOCK_ENTITY_TYPES.forEach((namespace, paths) -> {
            Map<String, String> map = out.computeIfAbsent(namespace, key -> new LinkedHashMap<>());
            paths.forEach(path -> map.put(path, path));
        });
        return java.util.Collections.unmodifiableMap(out);
    }

    /** Old namespace → moved block and item paths that kept their path (renamed ones are not listed). */
    public static Map<String, Set<String>> blocksAndItems() {
        return java.util.Collections.unmodifiableMap(BLOCKS_AND_ITEMS);
    }

    /** Old namespace → moved block-entity type paths. */
    public static Map<String, Set<String>> blockEntityTypes() {
        return java.util.Collections.unmodifiableMap(BLOCK_ENTITY_TYPES);
    }
}
