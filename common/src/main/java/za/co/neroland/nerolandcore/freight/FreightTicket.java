package za.co.neroland.nerolandcore.freight;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.resources.Identifier;

/**
 * The receipt for an accepted shipment (Core 1.39.0). The sender saves it and collects the goods with it. It names
 * a provider and a shipment number, never a player.
 */
public record FreightTicket(Identifier provider, long number) {

    public static final Codec<FreightTicket> CODEC = RecordCodecBuilder.create(in -> in.group(
            Identifier.CODEC.fieldOf("provider").forGetter(FreightTicket::provider),
            Codec.LONG.fieldOf("number").forGetter(FreightTicket::number)
    ).apply(in, FreightTicket::new));
}
