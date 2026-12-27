package za.co.neroland.nerolandcore.data;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.util.datafix.DataFixers;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** What the Nero mods save survives a world's move to a newer Minecraft version. */
class SavedDataUpgradeTest {

    /** Minecraft 1.19.2: older than every line Core is built for. */
    private static final int OLD = 3120;

    @TempDir
    private Path world;

    /**
     * NeoForge for Minecraft 1.21.10 to 26.3 patches {@link SharedConstants} to ask the running mod loader whether it is
     * in development, so the class cannot be initialised in a plain JVM there. The other lines run these tests.
     */
    @BeforeAll
    static void detectVersion() {
        try {
            SharedConstants.tryDetectVersion();
        } catch (ExceptionInInitializerError e) {
            assumeFalse(e.getCause() instanceof IllegalStateException, "no mod loader is running");
            throw e;
        }
    }

    @Test
    void aStackInAModsBlockIsUpgradedLikeAnyOther() {
        CompoundTag entry = stack("minecraft:grass", 64);
        entry.putInt("slot", 5);
        CompoundTag crate = new CompoundTag();
        crate.putString("id", "nerostorage:freight_crate");
        crate.put("items", list(entry));
        CompoundTag chunk = new CompoundTag();
        chunk.put("block_entities", list(crate));

        upgradeWithin(chunk);

        CompoundTag after = first(crate, "items");
        assertEquals(64, number(after, amountKey()));
        assertEquals(5, number(after, "slot"));
        assertEquals(renamed("minecraft:grass", "minecraft:short_grass"), text(after, "id"));
    }

    @Test
    void anotherModsBlockIsLeftAlone() {
        CompoundTag box = new CompoundTag();
        box.putString("id", "othermod:box");
        box.put("items", list(stack("minecraft:grass", 64)));
        CompoundTag chunk = new CompoundTag();
        chunk.put("block_entities", list(box));
        CompoundTag before = chunk.copy();

        upgradeWithin(chunk);

        assertEquals(before, chunk);
    }

    @Test
    void aModsDataOnAPlayerIsUpgraded() {
        CompoundTag player = new CompoundTag();
        player.put("nerostorage:back_pack", stack("minecraft:stone", 3));

        upgradeWithin(player);

        assertEquals(3, number((CompoundTag) player.get("nerostorage:back_pack"), amountKey()));
    }

    @Test
    void currentDataIsNotTouched() {
        CompoundTag player = new CompoundTag();
        player.put("nerostorage:back_pack", stack("minecraft:stone", 3));
        CompoundTag before = player.copy();
        int now = NestedDataUpgrade.currentVersion();

        NestedDataUpgrade.upgradeWithin(DataFixers.getDataFixer(), player, now, now);

        assertEquals(before, player);
    }

    @Test
    void anOldSavedDataFileIsMovedWithItsBackupAndUpgraded() throws IOException {
        Path old = this.world.resolve("data").resolve("nerostorage_shared_storage.dat");
        Path oldBackup = this.world.resolve("data").resolve("nerostorage_shared_storage_backup.dat");
        Path target = this.world.resolve("new").resolve("nerostorage").resolve("shared_storage.dat");
        Path backup = this.world.resolve("new").resolve("nerostorage_shared_storage_backup.dat");
        save(old, OLD);
        save(oldBackup, null);

        SavedDataUpgrade.prepare(DataFixers.getDataFixer(), target, List.of(old), backup, List.of(oldBackup), "test");

        assertFalse(Files.exists(old));
        assertFalse(Files.exists(oldBackup));
        for (Path file : List.of(target, backup)) {
            CompoundTag root = SavedDataRecovery.readTag(file);
            assertNotNull(root);
            assertEquals(NestedDataUpgrade.currentVersion(), number(root, "DataVersion"));
            assertEquals(64, number(first((CompoundTag) root.get("data"), "items"), amountKey()));
        }
    }

    @Test
    void aStoreAlreadyInUseKeepsWhatItHas() throws IOException {
        Path old = this.world.resolve("nerostorage_shared_storage.dat");
        Path target = this.world.resolve("nerostorage").resolve("shared_storage.dat");
        Path backup = this.world.resolve("nerostorage_shared_storage_backup.dat");
        save(old, OLD);
        save(target, NestedDataUpgrade.currentVersion());
        byte[] before = Files.readAllBytes(target);

        SavedDataUpgrade.prepare(DataFixers.getDataFixer(), target, List.of(old), backup, List.of(), "test");

        assertTrue(Files.exists(old));
        assertArrayEquals(before, Files.readAllBytes(target));
        assertFalse(Files.exists(backup));
    }

    private static void save(Path file, Integer version) throws IOException {
        CompoundTag data = new CompoundTag();
        data.put("items", list(stack("minecraft:stone", 64)));
        CompoundTag root = new CompoundTag();
        root.put("data", data);
        if (version != null) {
            root.putInt("DataVersion", version);
        }
        Files.createDirectories(file.getParent());
        SavedDataUpgrade.write(root, file);
    }

    private static void upgradeWithin(CompoundTag tag) {
        NestedDataUpgrade.upgradeWithin(DataFixers.getDataFixer(), tag, OLD, NestedDataUpgrade.currentVersion());
    }

    private static CompoundTag stack(String id, int count) {
        CompoundTag stack = new CompoundTag();
        stack.putString("id", id);
        stack.putByte("Count", (byte) count);
        return stack;
    }

    private static ListTag list(Tag tag) {
        ListTag list = new ListTag();
        list.add(tag);
        return list;
    }

    private static CompoundTag first(CompoundTag parent, String key) {
        return (CompoundTag) ((ListTag) parent.get(key)).get(0);
    }

    private static int number(CompoundTag tag, String key) {
        return NbtOps.INSTANCE.getNumberValue(tag.get(key)).result().orElseThrow().intValue();
    }

    private static String text(CompoundTag tag, String key) {
        return NbtOps.INSTANCE.getStringValue(tag.get(key)).result().orElseThrow();
    }

    /** Minecraft 1.20.5 writes a stack's amount as {@code count}. */
    private static String amountKey() {
        return NestedDataUpgrade.currentVersion() >= 3837 ? "count" : "Count";
    }

    /** Minecraft 1.20.3 renamed grass. */
    private static String renamed(String before, String after) {
        return NestedDataUpgrade.currentVersion() >= 3698 ? after : before;
    }
}
