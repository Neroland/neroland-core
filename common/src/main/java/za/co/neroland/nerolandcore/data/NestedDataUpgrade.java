package za.co.neroland.nerolandcore.data;

import java.util.List;
import java.util.Set;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixer;
import com.mojang.serialization.Dynamic;

//? if >=1.20.5 {
import net.minecraft.core.registries.BuiltInRegistries;
//?}
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;
//? if >=1.20.5 {
import net.minecraft.resources.Identifier;
//?}
import net.minecraft.util.datafix.fixes.References;

import za.co.neroland.nerolandcore.NerolandCoreCommon;

/**
 * Carries what the Nero mods save through a Minecraft upgrade.
 *
 * <p>When a world is opened on a newer Minecraft version, vanilla rewrites its old data, but only the places it knows.
 * Items inside a mod's block, a mod's item component or a mod's saved-data file keep their old form, which the new
 * version cannot read: stacks shrink to one item and lose their enchantments, or vanish. Contents kept on an item
 * before 1.20.5 (in its tag) end up in {@code minecraft:custom_data}, where no mod looks for them.
 *
 * <p>This runs right after vanilla's own rewrite ({@code DataFixTypesMixin}) and over saved-data files
 * ({@link SavedDataRecovery}). It finds everything that belongs to a Nero mod (any key or id that starts with
 * {@code nero}), hands each item stack, block state and carried vanilla block entity in there to vanilla's own data
 * fixer, and moves old item tags to the component of the same id. Data that is not a Nero mod's is left alone.
 *
 * @since 1.38.2
 */
public final class NestedDataUpgrade {

    private static final String PREFIX = "nero";
    private static final String CUSTOM_DATA = "minecraft:custom_data";
    /** The last data version with item tags; the next one introduced item components. */
    private static final int LAST_TAG_VERSION = 3817;
    /** Data nested deeper than this is left as it is (vanilla's own NBT depth limit is 512). */
    private static final int MAX_DEPTH = 128;

    private final DataFixer fixer;
    private final int from;
    private final int to;

    private NestedDataUpgrade(DataFixer fixer, int from, int to) {
        this.fixer = fixer;
        this.from = from;
        this.to = to;
    }

    /** The data version of the running game. */
    public static int currentVersion() {
        return NbtUtils.getDataVersion(NbtUtils.addCurrentDataVersion(new CompoundTag()), -1);
    }

    /**
     * Upgrades the Nero mods' data inside {@code root} (a chunk, a player, an entity, a structure), which vanilla
     * has already upgraded. Changes {@code root} in place.
     */
    public static void upgradeWithin(DataFixer fixer, Tag root, int from, int to) {
        if (from < to) {
            new NestedDataUpgrade(fixer, from, to).walk(root, 0);
        }
    }

    /**
     * Upgrades data that belongs to a Nero mod as a whole, such as the content of its saved-data file. Changes
     * {@code data} in place where it can; use the returned tag.
     */
    public static Tag upgradeOwned(DataFixer fixer, Tag data, int from, int to) {
        return from < to ? new NestedDataUpgrade(fixer, from, to).owned(data, 0) : data;
    }

    // --- Data vanilla knows: look for what belongs to a Nero mod ------------------------------

    private void walk(Tag tag, int depth) {
        if (depth > MAX_DEPTH) {
            return;
        }
        if (tag instanceof ListTag list) {
            for (int i = 0; i < list.size(); i++) {
                Tag child = list.get(i);
                if (!(child instanceof CompoundTag) && !(child instanceof ListTag)) {
                    return; // lists hold one kind of tag, and plain values hold nothing to upgrade
                }
                this.walk(child, depth + 1);
            }
        } else if (tag instanceof CompoundTag compound) {
            //? if >=1.20.5 {
            this.moveCustomData(compound);
            //?}
            // A Nero block entity or entity. A Nero item stack is vanilla's shape, which vanilla has upgraded.
            boolean ours = isOurs(string(compound, "id")) && !isStack(compound);
            for (String key : keys(compound)) {
                Tag child = compound.get(key);
                if (child == null) {
                    continue;
                }
                if (ours || isOurs(key)) {
                    replace(compound, key, child, this.owned(child, depth + 1));
                } else {
                    this.walk(child, depth + 1);
                }
            }
        }
    }

    //? if >=1.20.5 {
    /** Moves a Nero mod's old item tag out of {@code minecraft:custom_data} into the component of the same id. */
    private void moveCustomData(CompoundTag stack) {
        if (!(stack.get("components") instanceof CompoundTag components)
                || !(components.get(CUSTOM_DATA) instanceof CompoundTag custom)) {
            return;
        }
        for (String key : keys(custom)) {
            Tag value = custom.get(key);
            if (value == null || !isOurs(key) || components.get(key) != null) {
                continue;
            }
            Identifier id = Identifier.tryParse(key);
            if (id != null && BuiltInRegistries.DATA_COMPONENT_TYPE.containsKey(id)) {
                components.put(key, value);
                custom.remove(key);
            }
        }
        if (custom.isEmpty()) {
            components.remove(CUSTOM_DATA);
        }
    }
    //?}

    // --- Data of a Nero mod: upgrade the vanilla things inside it -----------------------------

    private Tag owned(Tag tag, int depth) {
        if (depth > MAX_DEPTH) {
            return tag;
        }
        if (tag instanceof ListTag list) {
            for (int i = 0; i < list.size(); i++) {
                Tag child = list.get(i);
                if (!(child instanceof CompoundTag) && !(child instanceof ListTag)) {
                    return list;
                }
                Tag upgraded = this.owned(child, depth + 1);
                if (upgraded != child) {
                    list.set(i, upgraded);
                }
            }
            return list;
        }
        if (!(tag instanceof CompoundTag compound)) {
            return tag;
        }
        if (isStack(compound)) {
            return this.upgradeStack(compound, depth);
        }
        if (isBlockState(compound)) {
            return this.fix(References.BLOCK_STATE, compound, this.from);
        }
        if (isVanillaBlockEntity(compound)) {
            Tag upgraded = this.fix(References.BLOCK_ENTITY, compound, this.from);
            this.walk(upgraded, depth + 1);
            return upgraded;
        }
        for (String key : keys(compound)) {
            Tag child = compound.get(key);
            if (child != null) {
                replace(compound, key, child, this.owned(child, depth + 1));
            }
        }
        return compound;
    }

    private Tag upgradeStack(CompoundTag stack, int depth) {
        // A capital "Count" was last written before item components, whatever the file around it says: a world that
        // was opened on a newer version before this upgrade existed still holds such stacks.
        int version = stack.get("Count") != null ? Math.min(this.from, LAST_TAG_VERSION) : this.from;
        Tag upgraded = this.fix(References.ITEM_STACK, stack, version);
        //? if >=1.20.5 {
        // Before item components an empty slot was saved as no items of air; now it is saved as nothing.
        if (version <= LAST_TAG_VERSION && upgraded instanceof CompoundTag empty
                && "minecraft:air".equals(string(empty, "id"))) {
            empty.remove("id");
            empty.remove("count");
        }
        //?}
        this.walk(upgraded, depth + 1);
        return upgraded;
    }

    private Tag fix(DSL.TypeReference type, CompoundTag tag, int version) {
        try {
            return this.fixer.update(type, new Dynamic<Tag>(NbtOps.INSTANCE, tag), version, this.to).getValue();
        } catch (RuntimeException failure) {
            // One unreadable entry never costs the rest. The entry itself is not logged: it is world data.
            NerolandCoreCommon.LOGGER.warn("[Neroland Core] Could not upgrade saved {} data ({})", type.typeName(),
                    failure.getClass().getSimpleName());
            return tag;
        }
    }

    // --- Shapes -------------------------------------------------------------------------------

    private static boolean isOurs(String id) {
        return id != null && id.regionMatches(true, 0, PREFIX, 0, PREFIX.length());
    }

    /** An item stack: {@code Count} before item components, {@code count} since. */
    private boolean isStack(CompoundTag tag) {
        return string(tag, "id") != null && tag.get("x") == null && (tag.get("Count") instanceof NumericTag
                || this.from > LAST_TAG_VERSION && tag.get("count") instanceof NumericTag);
    }

    private static boolean isBlockState(CompoundTag tag) {
        String name = string(tag, "Name");
        return name != null && name.indexOf(':') > 0 && (tag.size() == 1
                || tag.size() == 2 && tag.get("Properties") instanceof CompoundTag)
                // The form Minecraft 26.4 writes; a state without properties is a plain string there.
                || tag.size() == 2 && string(tag, "id") != null && tag.get("properties") instanceof CompoundTag;
    }

    private static boolean isVanillaBlockEntity(CompoundTag tag) {
        String id = string(tag, "id");
        return id != null && id.startsWith("minecraft:") && tag.get("x") instanceof NumericTag
                && tag.get("y") instanceof NumericTag && tag.get("z") instanceof NumericTag;
    }

    private static String string(CompoundTag tag, String key) {
        Tag value = tag.get(key);
        return value == null ? null : NbtOps.INSTANCE.getStringValue(value).result().orElse(null);
    }

    private static List<String> keys(CompoundTag tag) {
        //? if >=1.21.5 {
        Set<String> keys = tag.keySet();
        //?} else {
        /*Set<String> keys = tag.getAllKeys();
        *///?}
        return List.copyOf(keys);
    }

    private static void replace(CompoundTag parent, String key, Tag before, Tag after) {
        if (after != before) {
            parent.put(key, after);
        }
    }
}
