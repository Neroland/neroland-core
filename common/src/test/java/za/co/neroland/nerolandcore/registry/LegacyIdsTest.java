package za.co.neroland.nerolandcore.registry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;

import org.junit.jupiter.api.Test;

/** Save compatibility for ids that moved into Core: every old id resolves, nothing else does. */
class LegacyIdsTest {

    @Test
    void everyMovedOreKeepsItsPath() {
        for (String ore : Set.of("hematite_ore", "raw_hematite", "nerosium_ore", "deepslate_nerosium_ore",
                "raw_nerosium_block", "cheese_ore", "moon_cheese", "europium_ore", "raw_europium",
                "voidglass_ore", "voidglass", "amber_sap_ore", "brine_salt", "raw_vent_sulfide")) {
            assertEquals(ore, LegacyIds.blockOrItem("nerospace", ore), ore);
        }
        assertEquals("embedded_meteor_ore", LegacyIds.blockOrItem("neroevents", "embedded_meteor_ore"));
        assertEquals("pallurite_dust", LegacyIds.blockOrItem("neropower", "pallurite_dust"));
    }

    @Test
    void storageBlocksStillMapIncludingBlockEntities() {
        assertEquals("battery", LegacyIds.blockOrItem("nerospace", "battery"));
        assertEquals("trash_can", LegacyIds.blockEntityType("nerospace", "trash_can"));
    }

    @Test
    void unmovedIdsAreLeftAlone() {
        assertNull(LegacyIds.blockOrItem("nerospace", "helium3_pocket"));
        assertNull(LegacyIds.blockOrItem("nerospace", "nerosium_ingot"));
        assertNull(LegacyIds.blockOrItem("neropower", "pallurite_pellet"));
        assertNull(LegacyIds.blockOrItem("neroevents", "meteor_slag"));
        assertNull(LegacyIds.blockOrItem("minecraft", "iron_ore"));
        assertNull(LegacyIds.blockEntityType("nerospace", "hematite_ore"));
    }

    @Test
    void movedOresExcludeTheOlderStorageBlocks() {
        assertTrue(LegacyIds.movedOre("nerospace", "raw_hematite"));
        assertTrue(LegacyIds.movedOre("neroevents", "embedded_meteor_ore"));
        assertTrue(LegacyIds.movedOre("neropower", "pallurite_dust"));
        org.junit.jupiter.api.Assertions.assertFalse(LegacyIds.movedOre("nerospace", "battery"));
        org.junit.jupiter.api.Assertions.assertFalse(LegacyIds.movedOre("nerospace", "nerosium_ingot"));
    }

    @Test
    void sharedMachineToolsMoveFromEveryHomeMod() {
        for (String path : Set.of("configurator", "speed_module", "efficiency_module", "range_module",
                "capacity_module")) {
            assertEquals(path, LegacyIds.blockOrItem("nerotech", path), path);
        }
        for (String path : Set.of("speed_module", "efficiency_module", "range_module", "capacity_module")) {
            assertEquals(path, LegacyIds.blockOrItem("nerocolonies", path), path);
        }
        assertEquals("speed_module", LegacyIds.blockOrItem("neroagriculture", "speed_module"));
        assertEquals("efficiency_module", LegacyIds.blockOrItem("neroagriculture", "efficiency_module"));
        assertNull(LegacyIds.blockOrItem("neroagriculture", "range_module"));
        for (String path : Set.of("configurator", "speed_module", "efficiency_module", "sentry_test")) {
            assertEquals(path, LegacyIds.blockOrItem("nerospace", path), path);
        }
        assertNull(LegacyIds.blockOrItem("nerospace", "range_module"));
        assertEquals("configurator", LegacyIds.blockOrItem("nerologistics", "configurator"));
        assertEquals("range_module", LegacyIds.blockOrItem("nerosecurity", "range_module"));
        assertNull(LegacyIds.blockOrItem("nerosecurity", "configurator"));
        // Items only: no block entity moved with them.
        assertNull(LegacyIds.blockEntityType("nerotech", "configurator"));
    }

    @Test
    void sharedMachineToolsAreNotOres() {
        org.junit.jupiter.api.Assertions.assertFalse(LegacyIds.movedOre("nerotech", "configurator"));
        org.junit.jupiter.api.Assertions.assertFalse(LegacyIds.movedOre("nerospace", "configurator"));
        org.junit.jupiter.api.Assertions.assertFalse(LegacyIds.movedOre("nerospace", "speed_module"));
        org.junit.jupiter.api.Assertions.assertFalse(LegacyIds.movedOre("nerospace", "sentry_test"));
        org.junit.jupiter.api.Assertions.assertFalse(LegacyIds.movedOre("nerocolonies", "capacity_module"));
        org.junit.jupiter.api.Assertions.assertFalse(LegacyIds.movedOre("nerosecurity", "range_module"));
    }

    @Test
    void tableCoversThirtyOreIds() {
        int ores = 0;
        for (Set<String> paths : LegacyIds.blocksAndItems().values()) {
            ores += paths.size();
        }
        // 9 storage ids + 28 Nerospace ore ids + NeroEvents' meteor ore + NeroPower's Pallurite Dust, then the
        // 1.33.0 machine tools: Nerospace 4, NeroTech 5, NeroColonies 4, NeroAgriculture 2, NeroLogistics 1,
        // NeroSecurity 1.
        assertEquals(39 + 17, ores);
        assertTrue(LegacyIds.blocksAndItems().keySet().containsAll(Set.of("nerospace", "neroevents", "neropower",
                "nerotech", "nerocolonies", "neroagriculture", "nerologistics", "nerosecurity")));
    }

    @Test
    void nerospaceVoidShardBecomesCoresVoidCrystalShard() {
        assertEquals("void_crystal_shard", LegacyIds.blockOrItem("nerospace", "void_shard"));
        assertNull(LegacyIds.blockOrItem("nerospace", "void_crystal"));
        assertNull(LegacyIds.blockEntityType("nerospace", "void_shard"));
        org.junit.jupiter.api.Assertions.assertFalse(LegacyIds.movedOre("nerospace", "void_shard"));
        assertEquals("void_crystal_shard", LegacyIds.blockOrItemAliases().get("nerospace").get("void_shard"));
    }

    @Test
    void aliasTablesCoverEveryMovedId() {
        int aliases = 0;
        for (java.util.Map.Entry<String, java.util.Map<String, String>> namespace
                : LegacyIds.blockOrItemAliases().entrySet()) {
            for (java.util.Map.Entry<String, String> path : namespace.getValue().entrySet()) {
                assertEquals(path.getValue(), LegacyIds.blockOrItem(namespace.getKey(), path.getKey()));
                aliases++;
            }
        }
        assertEquals(39 + 17 + 1, aliases);
        assertEquals("battery", LegacyIds.blockEntityTypeAliases().get("nerospace").get("battery"));
    }

    @Test
    void coreRedirectsAreRecognisedOnlyForMovedIds() {
        assertTrue(LegacyIds.isCoreRedirect(false, "nerosecurity", "range_module", "nerolandcore", "range_module"));
        assertTrue(LegacyIds.isCoreRedirect(false, "nerospace", "void_shard", "nerolandcore", "void_crystal_shard"));
        assertTrue(LegacyIds.isCoreRedirect(true, "nerospace", "battery", "nerolandcore", "battery"));
        org.junit.jupiter.api.Assertions.assertFalse(
                LegacyIds.isCoreRedirect(false, "nerosecurity", "range_module", "othermod", "range_module"));
        org.junit.jupiter.api.Assertions.assertFalse(
                LegacyIds.isCoreRedirect(false, "nerosecurity", "range_module", "nerolandcore", "speed_module"));
        org.junit.jupiter.api.Assertions.assertFalse(
                LegacyIds.isCoreRedirect(false, "nerosecurity", "keycard", "nerolandcore", "keycard"));
        org.junit.jupiter.api.Assertions.assertFalse(
                LegacyIds.isCoreRedirect(true, "nerospace", "hematite_ore", "nerolandcore", "hematite_ore"));
    }
}
