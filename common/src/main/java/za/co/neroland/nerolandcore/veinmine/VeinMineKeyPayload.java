package za.co.neroland.nerolandcore.veinmine;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import za.co.neroland.nerolandcore.NerolandCoreCommon;

/**
 * Client → server: the sender now holds (or let go of) the Vein Mine key. Sent only when it changes. The server
 * keeps the answer in memory for the sender alone and checks every other rule itself.
 *
 * <p><b>Privacy (POPIA/GDPR):</b> one boolean; no identity beyond the connection it arrives on.
 *
 * @since 1.34.0
 */
@org.jetbrains.annotations.ApiStatus.Internal
public record VeinMineKeyPayload(boolean held) implements CustomPacketPayload {

    public static final Type<VeinMineKeyPayload> TYPE =
            //? if >=1.20.5 {
            new Type<>(Identifier.fromNamespaceAndPath(NerolandCoreCommon.MOD_ID, "vein_mine_key"));
            //?} else {
            /*new Type<>(Identifier.fromNamespaceAndPath(NerolandCoreCommon.MOD_ID, "vein_mine_key"), VeinMineKeyPayload.class);
            *///?}

    public static final StreamCodec<RegistryFriendlyByteBuf, VeinMineKeyPayload> STREAM_CODEC =
            StreamCodec.of(VeinMineKeyPayload::write, VeinMineKeyPayload::read);

    private static void write(RegistryFriendlyByteBuf buf, VeinMineKeyPayload payload) {
        buf.writeBoolean(payload.held);
    }

    private static VeinMineKeyPayload read(RegistryFriendlyByteBuf buf) {
        return new VeinMineKeyPayload(buf.readBoolean());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
