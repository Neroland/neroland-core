package za.co.neroland.nerolandcore.telemetry.pack;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Nothing personal is left in a text that goes out. */
class PackScrubberTest {

    private final PackScrubber scrubber = new PackScrubber(List.of("JaneBuilds", "jdoe", "", "ab"));

    @ParameterizedTest
    @ValueSource(strings = {
        "Could not read C:\\Users\\Jane Doe\\mods\\x.json at play.example.com:25565 for JaneBuilds",
        "C:/Users/Jane Doe/curseforge/minecraft/Instances/Neroland 2/config/a.toml: bad",
        "open '/home/jane/My Games/mods/x.jar' failed",
        "/Users/jane/Library/Application Support/minecraft/mods/x.jar",
        "D:\\Jane Doe\\x.json",
        "\\\\JANE-PC\\Shared\\mods\\x.jar",
        "user.home=C:\\Users\\Jane",
        "Connection to /203.0.113.7:25565 refused",
        "jane.doe@example.com wrote this",
        "https://example.com/jane?token=abc was not found",
        "Entity ServerPlayer['Jane'/24, l='ServerLevel[Jane Home]', x=1.5, y=64.0, z=-3.2]",
        "profile 8c3f5f0e-1111-4222-8333-abcdefabcdef or 8c3f5f0e111142228333abcdefabcdef",
        "saves/Jane Home/level.dat is broken",
        "fe80:0:0:0:12:34ff:fe56:789a is down",
        "logged in as JDOE"})
    void leavesNobodyInIt(String text) {
        String clean = scrubber.scrub(text).toLowerCase(java.util.Locale.ROOT);
        for (String personal : List.of("jane", "doe", "example.com", "203.0", "8c3f5f0e", "fe80", "abc")) {
            assertFalse(clean.contains(personal), clean);
        }
    }

    @Test
    void takesPositionsOut() {
        assertFalse(scrubber.scrub("at BlockPos{x=120, y=64, z=-431}").contains("431"));
        assertFalse(scrubber.scrub("at (120, 64, -431)").contains("431"));
    }

    @Test
    void keepsWhatHelps() {
        String text = "Mixin apply for mod sodium failed sodium.mixins.json:core.MixinFoo from mod sodium -> "
                + "net.minecraft.client.Minecraft: java.lang.NoSuchMethodError void init(II)V";
        assertEquals(text, scrubber.scrub(text));
        assertEquals("smooth_swapping needs shwgconfig *, which is missing",
                scrubber.scrub("smooth_swapping needs shwgconfig *, which is missing"));
    }

    @Test
    void capsLongTexts() {
        assertTrue(scrubber.scrub("word ".repeat(100_000)).length() <= PackScrubber.MAX_LENGTH + 3);
        assertEquals("", scrubber.scrub(null));
    }
}
