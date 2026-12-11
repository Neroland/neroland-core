package za.co.neroland.nerolandcore.sideconfig;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;

import org.jetbrains.annotations.Nullable;

/**
 * The Configurator's per-stack state, stored in the {@code nerolandcore:configurator_state} data component
 * (stack NBT before 1.20.5): the tool's mode, the selected channel, an optional copied machine configuration
 * ("clipboard") and an optional pending link source. Immutable: every change returns a new value, as data
 * components require.
 *
 * <p>Routing modes, a block-entity type id, a tuning number, a block position and a dimension id only. No
 * player data (POPIA/GDPR).
 *
 * @param copyPaste  {@code true} in copy/paste mode, {@code false} in configure mode
 * @param channel    the selected channel: {@link #AUTO_CHANNEL}, or a {@link Channel#VALUES} index
 * @param clipboard  the copied configuration, if any
 * @param linkSource the first end of a pending link another mod's {@link ConfiguratorTool.Target} keeps
 * @since 1.33.0
 */
public record ConfiguratorState(boolean copyPaste, int channel, Optional<Snapshot> clipboard,
        Optional<Link> linkSource) {

    /** No channel selected: the Configurator picks one per machine (items, else power, else the first). */
    public static final int AUTO_CHANNEL = -1;

    /** Fresh tool: configure mode, automatic channel, empty clipboard, no pending link (component absent). */
    public static final ConfiguratorState DEFAULT =
            new ConfiguratorState(false, AUTO_CHANNEL, Optional.empty(), Optional.empty());

    public static final Codec<ConfiguratorState> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.BOOL.optionalFieldOf("copy_paste", false).forGetter(ConfiguratorState::copyPaste),
            Codec.INT.optionalFieldOf("channel", AUTO_CHANNEL).forGetter(ConfiguratorState::channel),
            Snapshot.CODEC.optionalFieldOf("clipboard").forGetter(ConfiguratorState::clipboard),
            Link.CODEC.optionalFieldOf("link_source").forGetter(ConfiguratorState::linkSource)
    ).apply(inst, ConfiguratorState::new));

    /** The selected channel, or {@code null} for automatic (also for an out-of-range stored value). */
    @Nullable
    public Channel selectedChannel() {
        return this.channel >= 0 && this.channel < Channel.VALUES.length ? Channel.VALUES[this.channel] : null;
    }

    /** Switch between configure and copy/paste mode, keeping everything else. */
    public ConfiguratorState toggled() {
        return new ConfiguratorState(!this.copyPaste, this.channel, this.clipboard, this.linkSource);
    }

    /** The next channel in the cycle automatic, items, fluids, gas, power, automatic. */
    public ConfiguratorState withNextChannel() {
        return withChannel(nextChannel(this.channel));
    }

    /** Select {@code channel}, or automatic for {@code null}. */
    public ConfiguratorState withChannel(@Nullable Channel channel) {
        return withChannel(channel == null ? AUTO_CHANNEL : channel.ordinal());
    }

    private ConfiguratorState withChannel(int channel) {
        return new ConfiguratorState(this.copyPaste, channel, this.clipboard, this.linkSource);
    }

    /** Replace the clipboard with a freshly copied snapshot. */
    public ConfiguratorState withClipboard(Snapshot snapshot) {
        return new ConfiguratorState(this.copyPaste, this.channel, Optional.of(snapshot), this.linkSource);
    }

    /** Remember the first end of a pending link. */
    public ConfiguratorState withLinkSource(Link source) {
        return new ConfiguratorState(this.copyPaste, this.channel, this.clipboard, Optional.of(source));
    }

    /** Forget the pending link. */
    public ConfiguratorState withoutLinkSource() {
        return new ConfiguratorState(this.copyPaste, this.channel, this.clipboard, Optional.empty());
    }

    /**
     * The channel index after {@code current} in the cycle automatic, items, fluids, gas, power, automatic. An
     * out-of-range value restarts the cycle at automatic.
     */
    public static int nextChannel(int current) {
        if (current < AUTO_CHANNEL || current >= Channel.VALUES.length - 1) {
            return AUTO_CHANNEL;
        }
        return current + 1;
    }

    /**
     * The first end of a pending link: a block position plus the dimension it was taken in, so a stored source
     * never matches a block at the same coordinates in another world. Block data only.
     */
    public record Link(int x, int y, int z, String dimension) {

        public static final Codec<Link> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                Codec.INT.fieldOf("x").forGetter(Link::x),
                Codec.INT.fieldOf("y").forGetter(Link::y),
                Codec.INT.fieldOf("z").forGetter(Link::z),
                Codec.STRING.fieldOf("dimension").forGetter(Link::dimension)
        ).apply(inst, Link::new));

        public static Link of(BlockPos pos, String dimension) {
            return new Link(pos.getX(), pos.getY(), pos.getZ(), dimension);
        }

        public BlockPos toPos() {
            return new BlockPos(this.x, this.y, this.z);
        }
    }

    /**
     * A copied machine configuration: the source block-entity type id, Core's packed per-channel modes, and the
     * source's {@link ConfiguratorTool.Tunable} tuning, or {@link #NO_TUNING} when it had none.
     */
    public record Snapshot(String typeKey, Map<String, Integer> packed, int tuning) {

        /** The source machine had no tuning to copy. */
        public static final int NO_TUNING = -1;

        public static final Codec<Snapshot> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                Codec.STRING.fieldOf("type_key").forGetter(Snapshot::typeKey),
                Codec.unboundedMap(Codec.STRING, Codec.INT).fieldOf("packed").forGetter(Snapshot::packed),
                Codec.INT.optionalFieldOf("tuning", NO_TUNING).forGetter(Snapshot::tuning)
        ).apply(inst, Snapshot::new));

        /** Pack {@link Configurator#snapshot} output plus a tuning into serialisable form. */
        public static Snapshot of(String typeKey, Map<Channel, Integer> packed, int tuning) {
            Map<String, Integer> keyed = new HashMap<>();
            packed.forEach((channel, modes) -> keyed.put(channel.lowerName(), modes));
            return new Snapshot(typeKey, Map.copyOf(keyed), tuning);
        }

        /** Unpack into the {@link Channel}-keyed map {@link Configurator#apply} expects. */
        public Map<Channel, Integer> toPacked() {
            Map<Channel, Integer> out = new EnumMap<>(Channel.class);
            for (Channel channel : Channel.VALUES) {
                Integer modes = this.packed.get(channel.lowerName());
                if (modes != null) {
                    out.put(channel, modes);
                }
            }
            return out;
        }
    }
}
