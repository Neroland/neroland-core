package za.co.neroland.nerolandcore.veinmine;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import za.co.neroland.nerolandcore.NerolandCoreCommon;
import za.co.neroland.nerolandcore.data.SavedDataCompat;
import za.co.neroland.nerolandcore.data.SavedDataRecovery;

/**
 * Each player's vein mining XP (their level follows from it). Stored on the overworld as
 * {@code nerolandcore:vein_mining}, read through {@link SavedDataRecovery}.
 *
 * <p><b>Privacy (POPIA/GDPR):</b> a UUID and one number per player who has vein mined; no names, positions or
 * times. Exported with Core's section of a player's data, erased (and the backup refreshed) on erasure, and
 * purged by the inactivity sweep through the same eraser.
 *
 * @since 1.34.0
 */
@org.jetbrains.annotations.ApiStatus.Internal
public final class VeinMineState extends SavedData {

    public static final Identifier ID = Identifier.fromNamespaceAndPath(NerolandCoreCommon.MOD_ID, "vein_mining");

    public static final SavedDataType<VeinMineState> TYPE =
            SavedDataCompat.type(ID, VeinMineState::new, codec());

    private final Map<UUID, Long> xp = new LinkedHashMap<>();

    public VeinMineState() {
    }

    public static VeinMineState get(MinecraftServer server) {
        return SavedDataRecovery.get(server.overworld(), TYPE, VeinMineState::new, ID.toString());
    }

    /** Erasure: drop the player's row and refresh the recovery backup in the same request. */
    public static void eraseFor(MinecraftServer server, UUID player) {
        if (server == null) {
            return;
        }
        VeinMineState state = get(server);
        state.forget(player);
        SavedDataRecovery.backupNow(server.overworld(), TYPE, state, ID.toString());
    }

    /** {@code player}'s total vein mining XP (0 if they have none). */
    public long xp(UUID player) {
        Long value = xp.get(player);
        return value == null ? 0L : value;
    }

    /** Whether a row exists for {@code player}; for export and conformance probes, never logged. */
    public boolean hasRecord(UUID player) {
        return xp.containsKey(player);
    }

    /** Adds {@code amount} XP to {@code player}. */
    public void addXp(UUID player, long amount) {
        if (amount <= 0L) {
            return;
        }
        xp.merge(player, amount, (a, b) -> Math.min(Long.MAX_VALUE / 2, a + b));
        setDirty();
    }

    /** Sets {@code player}'s XP (operator command); 0 drops the row. */
    public void setXp(UUID player, long amount) {
        if (amount <= 0L) {
            forget(player);
            return;
        }
        xp.put(player, amount);
        setDirty();
    }

    public void forget(UUID player) {
        if (xp.remove(player) != null) {
            setDirty();
        }
    }

    private record Entry(String uuid, long xp) {
        static final Codec<Entry> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                Codec.STRING.fieldOf("uuid").forGetter(Entry::uuid),
                Codec.LONG.fieldOf("xp").forGetter(Entry::xp)
        ).apply(inst, Entry::new));
    }

    private static Codec<VeinMineState> codec() {
        return RecordCodecBuilder.create(inst -> inst.group(
                Entry.CODEC.listOf().optionalFieldOf("players", List.of()).forGetter(VeinMineState::entries)
        ).apply(inst, VeinMineState::fromEntries));
    }

    private List<Entry> entries() {
        List<Entry> out = new ArrayList<>();
        xp.forEach((uuid, value) -> out.add(new Entry(uuid.toString(), value)));
        return out;
    }

    private static VeinMineState fromEntries(List<Entry> entries) {
        VeinMineState state = new VeinMineState();
        for (Entry entry : entries) {
            try {
                if (entry.xp() > 0L) {
                    state.xp.put(UUID.fromString(entry.uuid()), entry.xp());
                }
            } catch (IllegalArgumentException ignored) {
                // skip malformed rows
            }
        }
        return state;
    }
}
