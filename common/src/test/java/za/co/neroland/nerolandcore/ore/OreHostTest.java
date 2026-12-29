package za.co.neroland.nerolandcore.ore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.imageio.ImageIO;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.junit.jupiter.api.Test;

import net.minecraft.world.level.block.state.properties.EnumProperty;

/** Every rock of an ore needs its own look, or the ore shows as a missing model there. */
class OreHostTest {

    private static final Map<String, EnumProperty<OreHost>> ORES = Map.ofEntries(
            Map.entry("nerosium_ore", OreHost.NEROSIUM), Map.entry("nerosteel_ore", OreHost.NEROSTEEL),
            Map.entry("xertz_quartz_ore", OreHost.OVERWORLD_STONES), Map.entry("cindrite_ore", OreHost.OVERWORLD_STONES),
            Map.entry("glacite_ore", OreHost.OVERWORLD_STONES), Map.entry("amber_sap_ore", OreHost.OVERWORLD_STONES),
            Map.entry("ilmenite_ore", OreHost.ILMENITE), Map.entry("cheese_ore", OreHost.CHEESE),
            Map.entry("hematite_ore", OreHost.HEMATITE), Map.entry("voidglass_ore", OreHost.VOIDGLASS),
            Map.entry("brine_salt_ore", OreHost.BRINE_SALT));

    @Test
    void everyRockHasItsModel() throws IOException {
        for (Map.Entry<String, EnumProperty<OreHost>> ore : ORES.entrySet()) {
            Collection<OreHost> hosts = ore.getValue().getPossibleValues();
            Map<String, String> expected = new LinkedHashMap<>();
            for (OreHost host : hosts) {
                // The first rock is the default, and the item shows the model without a suffix.
                String suffix = expected.isEmpty() ? "" : "_" + host.getSerializedName();
                expected.put("host=" + host.getSerializedName(), "nerolandcore:block/" + ore.getKey() + suffix);
            }
            Map<String, String> actual = new LinkedHashMap<>();
            json("blockstates/" + ore.getKey()).getAsJsonObject("variants").entrySet().forEach(variant ->
                    actual.put(variant.getKey(), variant.getValue().getAsJsonObject().get("model").getAsString()));
            assertEquals(expected, actual, ore.getKey());
            for (String model : expected.values()) {
                String name = model.substring("nerolandcore:block/".length());
                json("models/block/" + name);
                String texture = "/assets/nerolandcore/textures/block/" + name + ".png";
                try (InputStream in = OreHostTest.class.getResourceAsStream(texture)) {
                    assertNotNull(in, texture);
                    BufferedImage image = ImageIO.read(in);
                    assertEquals(image.getHeight() > image.getWidth(),
                            OreHostTest.class.getResource(texture + ".mcmeta") != null, "frames of " + name);
                }
            }
        }
    }

    private static JsonObject json(String path) throws IOException {
        try (InputStream in = OreHostTest.class.getResourceAsStream("/assets/nerolandcore/" + path + ".json")) {
            assertNotNull(in, path);
            return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }
}
