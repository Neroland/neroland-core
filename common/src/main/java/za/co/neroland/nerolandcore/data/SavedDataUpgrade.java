package za.co.neroland.nerolandcore.data;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

import com.mojang.datafixers.DataFixer;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;

import za.co.neroland.nerolandcore.NerolandCoreCommon;

/**
 * Brings a saved-data file from an older Minecraft version to the running one, before vanilla first reads it.
 *
 * <ul>
 * <li>Minecraft 26.1 moved saved data from {@code data/<namespace>_<path>.dat} to
 * {@code data/<namespace>/<path>.dat} and moves only its own files. A Nero store left under the old name is moved
 * here, with its backup; otherwise the mod would start again with nothing.</li>
 * <li>The items inside the file are upgraded ({@link NestedDataUpgrade}), which vanilla does not do for a mod.</li>
 * </ul>
 *
 * <p>Works on files only, so it is tested without a server. Logs the store's label, never its content.
 */
final class SavedDataUpgrade {

    private static final String DATA = "data";
    private static final String DATA_VERSION = "DataVersion";

    private SavedDataUpgrade() {
    }

    /**
     * Moves the first of {@code olds} that exists to {@code target}, unless {@code target} is already there: then
     * the world was played on without the old file, and what it has now stays.
     *
     * @return whether a file was moved
     */
    static boolean adopt(Path target, List<Path> olds) throws IOException {
        if (Files.exists(target)) {
            return false;
        }
        for (Path old : olds) {
            if (!old.equals(target) && Files.isRegularFile(old)) {
                Files.createDirectories(target.getParent());
                move(old, target);
                return true;
            }
        }
        return false;
    }

    /**
     * Upgrades the content of {@code file} when an older Minecraft version wrote it, and writes it back. From 1.21.5
     * on, a store an older version had to wrap ({@link SavedDataCompat#WRAPPED_KEY}) is unwrapped too: vanilla reads
     * these files itself and does not know the wrapper.
     *
     * @param unmarked the data version of a file that names none (Core's backups before 1.38.2)
     * @return the data version the file was written with
     */
    static int upgradeFile(DataFixer fixer, Path file, int unmarked) throws IOException {
        if (!Files.isRegularFile(file)) {
            return unmarked;
        }
        CompoundTag root = SavedDataRecovery.readTag(file);
        Tag data = root == null ? null : root.get(DATA);
        if (data == null) {
            return unmarked;
        }
        int current = NestedDataUpgrade.currentVersion();
        int saved = NbtUtils.getDataVersion(root, unmarked);
        //? if >=1.21.5 {
        Tag content = SavedDataCompat.unwrap(data);
        //?} else {
        /*Tag content = data;
        *///?}
        boolean older = saved < current;
        if (older) {
            content = NestedDataUpgrade.upgradeOwned(fixer, content, saved, current);
            root.putInt(DATA_VERSION, current);
        }
        if (older || content != data) {
            root.put(DATA, content);
            write(root, file);
        }
        return saved;
    }

    /** Both steps for one store. Best effort: a failure leaves the files as they are for the normal recovery. */
    static void prepare(DataFixer fixer, Path target, List<Path> olds, Path backup, List<Path> oldBackups,
            String name) {
        try {
            boolean fresh = !Files.exists(target);
            if (adopt(target, olds)) {
                NerolandCoreCommon.LOGGER.info("[Neroland Core] Moved saved data '{}' to where this Minecraft version "
                        + "keeps it", name);
            }
            if (fresh) {
                adopt(backup, oldBackups);
            }
        } catch (IOException | RuntimeException failure) {
            NerolandCoreCommon.LOGGER.warn("[Neroland Core] Could not move saved data '{}' from an older Minecraft "
                    + "version ({})", name, failure.getClass().getSimpleName());
        }
        int version = upgradeQuietly(fixer, target, NestedDataUpgrade.currentVersion(), name);
        upgradeQuietly(fixer, backup, version, name);
    }

    private static int upgradeQuietly(DataFixer fixer, Path file, int unmarked, String name) {
        try {
            return upgradeFile(fixer, file, unmarked);
        } catch (IOException | RuntimeException failure) {
            // An unreadable file is the recovery's business; it reports it.
            NerolandCoreCommon.LOGGER.debug("[Neroland Core] Could not upgrade saved data '{}' ({})", name,
                    failure.getClass().getSimpleName());
            return unmarked;
        }
    }

    /** Writes through a temporary file, so a crash never leaves half a file. */
    static void write(CompoundTag tag, Path file) throws IOException {
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
        try (var output = Files.newOutputStream(tmp)) {
            NbtIo.writeCompressed(tag, output);
        }
        move(tmp, file);
    }

    private static void move(Path from, Path to) throws IOException {
        try {
            Files.move(from, to, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException unsupported) {
            Files.move(from, to, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
