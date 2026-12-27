package za.co.neroland.nerolandcore.freight;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/**
 * One end of a freight run (Core 1.39.0): a square of ground in one dimension, from the bottom of the world to
 * the top. A provider looks for its own station, pad or berth inside it.
 *
 * <p>The caller asks only for ground it has authority over, for example a colony's own claim. A provider never
 * uses equipment outside the place.
 *
 * @param dimension the dimension the place is in
 * @param centre    the middle of the square; its height is only a hint
 * @param radius    blocks from the centre to each side, 0 to {@link #MAX_RADIUS}
 */
public record FreightPlace(ResourceKey<Level> dimension, BlockPos centre, int radius) {

    /** The largest radius a place may have. */
    public static final int MAX_RADIUS = 512;

    public static final Codec<FreightPlace> CODEC = RecordCodecBuilder.create(in -> in.group(
            ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(FreightPlace::dimension),
            BlockPos.CODEC.fieldOf("centre").forGetter(FreightPlace::centre),
            Codec.INT.fieldOf("radius").forGetter(FreightPlace::radius)
    ).apply(in, FreightPlace::new));

    public FreightPlace {
        centre = centre.immutable();
        radius = Math.max(0, Math.min(MAX_RADIUS, radius));
    }

    /** Whether a block position in {@code where} lies in this place, at any height. */
    public boolean contains(ResourceKey<Level> where, BlockPos pos) {
        return this.dimension.equals(where)
                && Math.abs(pos.getX() - this.centre.getX()) <= this.radius
                && Math.abs(pos.getZ() - this.centre.getZ()) <= this.radius;
    }

    /** Whether the two places share ground. */
    public boolean overlaps(FreightPlace other) {
        int reach = this.radius + other.radius;
        return this.dimension.equals(other.dimension)
                && Math.abs(this.centre.getX() - other.centre.getX()) <= reach
                && Math.abs(this.centre.getZ() - other.centre.getZ()) <= reach;
    }
}
