package za.co.neroland.nerolandcore.sideconfig;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.mojang.serialization.JsonOps;

/** The Configurator's stack state: the channel cycle, mode toggling and the codec. Pure JVM, no bootstrap. */
class ConfiguratorStateTest {

    @Test
    void channelCyclesAutoThenEveryChannelThenAuto() {
        ConfiguratorState state = ConfiguratorState.DEFAULT;
        assertNull(state.selectedChannel());
        state = state.withNextChannel();
        assertEquals(Channel.ITEM, state.selectedChannel());
        state = state.withNextChannel();
        assertEquals(Channel.FLUID, state.selectedChannel());
        state = state.withNextChannel();
        assertEquals(Channel.GAS, state.selectedChannel());
        state = state.withNextChannel();
        assertEquals(Channel.ENERGY, state.selectedChannel());
        state = state.withNextChannel();
        assertNull(state.selectedChannel());
        assertEquals(ConfiguratorState.AUTO_CHANNEL, state.channel());
    }

    @Test
    void outOfRangeChannelReadsAsAutoAndRestartsTheCycle() {
        assertEquals(ConfiguratorState.AUTO_CHANNEL, ConfiguratorState.nextChannel(99));
        assertEquals(ConfiguratorState.AUTO_CHANNEL, ConfiguratorState.nextChannel(-7));
        assertNull(new ConfiguratorState(false, 42, Optional.empty(), Optional.empty()).selectedChannel());
    }

    @Test
    void toggleKeepsChannelClipboardAndLink() {
        ConfiguratorState state = ConfiguratorState.DEFAULT.withChannel(Channel.GAS)
                .withLinkSource(new ConfiguratorState.Link(1, 2, 3, "minecraft:overworld"));
        ConfiguratorState toggled = state.toggled();
        assertTrue(toggled.copyPaste());
        assertEquals(Channel.GAS, toggled.selectedChannel());
        assertEquals(state.linkSource(), toggled.linkSource());
        assertFalse(toggled.toggled().copyPaste());
        assertTrue(toggled.withoutLinkSource().linkSource().isEmpty());
    }

    @Test
    void codecRoundTripsEveryField() {
        Map<Channel, Integer> packed = new EnumMap<>(Channel.class);
        packed.put(Channel.ITEM, 1234);
        packed.put(Channel.ENERGY, 56);
        ConfiguratorState state = ConfiguratorState.DEFAULT.toggled().withChannel(Channel.FLUID)
                .withClipboard(ConfiguratorState.Snapshot.of("nerolandcore:battery", packed, 2))
                .withLinkSource(new ConfiguratorState.Link(-4, 70, 9, "minecraft:the_nether"));
        var json = ConfiguratorState.CODEC.encodeStart(JsonOps.INSTANCE, state).result().orElseThrow();
        ConfiguratorState decoded = ConfiguratorState.CODEC.parse(JsonOps.INSTANCE, json).result().orElseThrow();
        assertEquals(state, decoded);
        assertEquals(packed, decoded.clipboard().orElseThrow().toPacked());
        assertEquals(2, decoded.clipboard().orElseThrow().tuning());
    }

    @Test
    void emptyObjectDecodesToTheDefault() {
        var json = new com.google.gson.JsonObject();
        assertEquals(ConfiguratorState.DEFAULT,
                ConfiguratorState.CODEC.parse(JsonOps.INSTANCE, json).result().orElseThrow());
    }
}
