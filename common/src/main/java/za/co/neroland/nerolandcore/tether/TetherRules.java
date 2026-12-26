package za.co.neroland.nerolandcore.tether;

import net.minecraft.world.phys.Vec3;

/**
 * The physics of a line between two points (a harpoon cable, a grapple): how it holds, reels and snaps. Pure, one
 * step per tick; the caller reads and writes the velocities on the server.
 *
 * <p>A slack line does nothing. A taut one takes away the speed that would stretch it further and adds a pull towards
 * the anchor; speed across the line is kept, so a tethered body swings.
 *
 * <p>Draw the line with {@code client.tether.TetherRenderer}.
 *
 * @since 1.38.0
 */
public final class TetherRules {

    private static final double TINY = 1.0E-6;

    /**
     * One kind of line.
     *
     * @param restLength   length in blocks up to which the line is slack
     * @param breakLength  length at which it snaps; more than {@code restLength}
     * @param acceleration pull per tick, in blocks per tick squared
     * @param maxSpeed     highest speed towards the anchor that the line gives, in blocks per tick
     */
    public record Spec(double restLength, double breakLength, double acceleration, double maxSpeed) {

        public Spec {
            if (!(restLength >= 0) || !(breakLength > restLength) || !(acceleration >= 0) || !(maxSpeed >= 0)) {
                throw new IllegalArgumentException("Not a tether: rest " + restLength + ", break " + breakLength
                        + ", acceleration " + acceleration + ", speed " + maxSpeed);
            }
        }
    }

    private TetherRules() {
    }

    /** The velocity after one tick of holding: unchanged while slack, otherwise held and pulled in. */
    public static Vec3 hold(Vec3 position, Vec3 velocity, Vec3 anchor, Spec spec) {
        double length = position.distanceTo(anchor);
        if (!(length > spec.restLength())) {
            return velocity;
        }
        return pull(position, velocity, anchor, length, spec.acceleration(), spec.maxSpeed());
    }

    /**
     * The velocity after one tick of reeling in: always pulls, whatever the rest length, and never faster than would
     * reach the anchor in this tick.
     */
    public static Vec3 reel(Vec3 position, Vec3 velocity, Vec3 anchor, Spec spec) {
        double length = position.distanceTo(anchor);
        if (!(length > TINY)) {
            return Vec3.ZERO;
        }
        return pull(position, velocity, anchor, length, spec.acceleration(), Math.min(spec.maxSpeed(), length));
    }

    /** Whether the line snaps between these points. A length that is not a number counts as snapped. */
    public static boolean snapped(Vec3 from, Vec3 to, Spec spec) {
        return !(from.distanceTo(to) < spec.breakLength());
    }

    /** Whether a reeled body is within {@code distance} of the anchor. */
    public static boolean arrived(Vec3 position, Vec3 anchor, double distance) {
        return position.distanceTo(anchor) <= distance;
    }

    /** How taut the line is: 0 while slack, 1 at the point of snapping. For colour and sound. */
    public static double tension(Vec3 from, Vec3 to, Spec spec) {
        double over = (from.distanceTo(to) - spec.restLength()) / (spec.breakLength() - spec.restLength());
        return over > 0 ? Math.min(1, over) : 0;
    }

    /**
     * With a body at each end, the part of the pull (0 to 1) that the body of mass {@code mass} takes; the other end
     * takes the rest. The lighter body moves more. An immovable end has an infinite mass.
     */
    public static double share(double mass, double otherMass) {
        double own = Math.max(TINY, mass);
        double other = Math.max(TINY, otherMass);
        if (Double.isInfinite(own)) {
            return Double.isInfinite(other) ? 0.5 : 0;
        }
        return Double.isInfinite(other) ? 1 : other / (own + other);
    }

    private static Vec3 pull(Vec3 position, Vec3 velocity, Vec3 anchor, double length, double acceleration,
            double maxSpeed) {
        Vec3 inward = anchor.subtract(position).scale(1 / length);
        double speed = velocity.dot(inward);
        // Never slow a body that already comes in faster than the line pulls.
        double wanted = Math.max(speed, Math.min(maxSpeed, Math.max(0, speed) + acceleration));
        return velocity.add(inward.scale(wanted - speed));
    }
}
