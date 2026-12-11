package za.co.neroland.nerolandcore.stamina;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import za.co.neroland.nerolandcore.NerolandCoreCommon;

/**
 * Server → client: the receiving player's own stamina, in tenths of a point. Sent only to that player, only
 * while the value changes.
 *
 * <p><b>Privacy (POPIA/GDPR):</b> two numbers about the receiver; no identity, position or other player.
 *
 * @since 1.34.0
 */
@org.jetbrains.annotations.ApiStatus.Internal
public record StaminaSyncPayload(int tenths, int maxTenths) implements CustomPacketPayload {

    public static final Type<StaminaSyncPayload> TYPE =
            //? if >=1.20.5 {
            new Type<>(Identifier.fromNamespaceAndPath(NerolandCoreCommon.MOD_ID, "stamina_sync"));
            //?} else {
            /*new Type<>(Identifier.fromNamespaceAndPath(NerolandCoreCommon.MOD_ID, "stamina_sync"), StaminaSyncPayload.class);
            *///?}

    public static final StreamCodec<RegistryFriendlyByteBuf, StaminaSyncPayload> STREAM_CODEC =
            StreamCodec.of(StaminaSyncPayload::write, StaminaSyncPayload::read);

    private static void write(RegistryFriendlyByteBuf buf, StaminaSyncPayload payload) {
        buf.writeVarInt(Math.max(0, payload.tenths));
        buf.writeVarInt(Math.max(0, payload.maxTenths));
    }

    private static StaminaSyncPayload read(RegistryFriendlyByteBuf buf) {
        return new StaminaSyncPayload(buf.readVarInt(), buf.readVarInt());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
