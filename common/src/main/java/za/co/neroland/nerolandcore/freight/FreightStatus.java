package za.co.neroland.nerolandcore.freight;

/**
 * A shipment's state and timetable (Core 1.39.0). Times are the server's overworld game time; {@link #NO_TIME}
 * means not known.
 */
public record FreightStatus(FreightState state, long departed, long arrives) {

    public static final long NO_TIME = -1L;

    public static final FreightStatus UNKNOWN = new FreightStatus(FreightState.UNKNOWN, NO_TIME, NO_TIME);

    /** How far along the run is, 0 to 1; 0 while it waits or has no timetable. */
    public float progress(long now) {
        if (this.state.collectable()) {
            return 1.0F;
        }
        if (this.state != FreightState.MOVING || this.departed < 0 || this.arrives <= this.departed) {
            return 0.0F;
        }
        return Math.max(0.0F, Math.min(1.0F, (now - this.departed) / (float) (this.arrives - this.departed)));
    }
}
