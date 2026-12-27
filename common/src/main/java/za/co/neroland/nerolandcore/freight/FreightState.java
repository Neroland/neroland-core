package za.co.neroland.nerolandcore.freight;

import java.util.Locale;

import com.mojang.serialization.Codec;

/** Where an accepted shipment is (Core 1.39.0). */
public enum FreightState {
    /** At the origin, waiting for a carrier. It can be recalled. */
    WAITING,
    /** On its way. */
    MOVING,
    /** At the destination, held for collection there. */
    ARRIVED,
    /** Back at the origin, held for collection there. */
    RETURNED,
    /**
     * The provider does not know it, or is not installed at the moment. Keep the ticket: when the provider's mod
     * comes back, so do the goods it saved.
     */
    UNKNOWN;

    /** Saved by lower-case name; a name this version does not know reads as {@link #UNKNOWN}. */
    public static final Codec<FreightState> CODEC =
            Codec.STRING.xmap(FreightState::byName, FreightState::serialName);

    /** Whether the goods can be collected now. */
    public boolean collectable() {
        return this == ARRIVED || this == RETURNED;
    }

    public String serialName() {
        return name().toLowerCase(Locale.ROOT);
    }

    private static FreightState byName(String name) {
        for (FreightState state : values()) {
            if (state.serialName().equals(name)) {
                return state;
            }
        }
        return UNKNOWN;
    }
}
