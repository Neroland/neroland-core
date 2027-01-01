package za.co.neroland.nerolandcore.telemetry.pack;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

/** Real files of failed starts (shortened), and the ones that must never be sent. */
class PackReportReaderTest {

    private static final String NEOFORGE_LOG = """
            [01Jan2027 11:34:40.100] [main/INFO] [net.neoforged.fml.startup.Entrypoint/]: Starting
            [01Jan2027 11:34:42.184] [ForkJoinPool.commonPool-worker-1/ERROR] [net.neoforged.fml.loading.ModSorter/LOADING]: Missing or unsupported mandatory dependencies:
            \tMod ID: 'shwgconfig', Requested by: 'smooth_swapping', Expected range: '*', Actual version: '[MISSING]'
            [01Jan2027 11:34:42.383] [main/ERROR] [net.neoforged.fml.startup.Entrypoint/]: Failed to start FML: net.neoforged.fml.ModLoadingException: Loading errors encountered:
            """;
    private static final String FABRIC_LOG = """
            [11:34:40] [main/WARN]: Mod resolution failed
            [11:34:40] [main/INFO]: Immediate reason: [HARD_DEP_NO_CANDIDATE smooth_swapping 2.0.0 {depends shwgconfig @ [*]}, ROOT_FORCELOAD_SINGLE smooth_swapping 2.0.0]
            [11:34:40] [main/INFO]: Reason: [HARD_DEP smooth_swapping 2.0.0 {depends shwgconfig @ [*]}]
            [11:34:40] [main/ERROR]: Incompatible mods found!
            net.fabricmc.loader.impl.FormattedException: Some of your mods are incompatible with the game or each other!
            \tat net.fabricmc.loader.impl.FormattedException.ofLocalized(FormattedException.java:51)
            """;
    private static final String NEOFORGE_CRASH = """
            ---- Minecraft Crash Report ----
            // I'm sorry, Dave.

            Time: 2027-01-01 11:38:00
            Description: Bootstrap

            net.neoforged.fml.ModLoadingException: Loading errors encountered:
            \t- Broken (brokentest) has failed to load correctly
            \t  java.lang.IllegalStateException: Could not read C:\\Users\\Jane Doe\\mods\\x.json at play.example.com:25565 for Tester

            \tat net.neoforged.fml.ModLoader.waitForFuture(ModLoader.java:253) ~[loader-12.0.17.jar:12.0] {}
            \tat TRANSFORMER/neoforge@26.3.0.119/net.neoforged.neoforge.internal.CommonModLoader.begin(CommonModLoader.java:49) ~[neoforge-26.3.0.119-universal.jar:?] {}


            A detailed walkthrough of the error, its code path and all known details is as follows:
            """;

    private final PackReportReader reader = new PackReportReader(new PackScrubber(List.of("Tester")));

    private static String crash(String description, String trace) {
        return "---- Minecraft Crash Report ----\n\nTime: 2027-01-01 11:38:00\nDescription: " + description + "\n\n" + trace
                + "\n\n\nA detailed walkthrough of the error, its code path and all known details is as follows:\n"
                + "-- System Details --\n";
    }

    @Test
    void readsTheMissingLibraryOnBothLoaders() {
        PackReport neoforge = reader.log(NEOFORGE_LOG, 1);
        PackReport fabric = reader.log(FABRIC_LOG, 1);
        assertNotNull(neoforge);
        assertNotNull(fabric);
        assertEquals("shwgconfig", neoforge.tags().get("missing_mod"));
        assertEquals("smooth_swapping", neoforge.tags().get("needed_by"));
        assertEquals("smooth_swapping needs shwgconfig *, which is missing", neoforge.problems().get(0).value());
        assertEquals(neoforge.fingerprint(), fabric.fingerprint());
        assertEquals("startup", fabric.kind());
    }

    @Test
    void chatCannotPretendToBeTheLoader() {
        assertNull(reader.log("[11:34:40] [Render thread/INFO]: [CHAT] <A> [main/ERROR]: Incompatible mods found!\n", 1));
        assertNull(reader.log("[11:34:40] [main/INFO]: all fine\n[11:34:41] [main/ERROR]: Something else\n", 1));
        assertNull(reader.log("", 1));
    }

    @Test
    void readsAModThatFailsToLoad() {
        PackReport report = reader.crash(NEOFORGE_CRASH, 1, false);
        assertNotNull(report);
        assertEquals("brokentest", report.tags().get("failed_mod"));
        assertEquals(List.of("mod-loading", "brokentest"), report.fingerprint());
        String value = report.problems().get(0).value();
        for (String personal : List.of("Jane", "example.com", "Tester")) {
            assertFalse(value.contains(personal), value);
        }
        assertEquals("net.neoforged.neoforge.internal.CommonModLoader", report.problems().get(0).frames().get(1).module());
        assertEquals(49, report.problems().get(0).frames().get(1).line());
    }

    @Test
    void theLogAndTheCrashReportOfOneStartAreOneProblem() {
        String log = "[01Jan2027 11:34:42.383] [main/ERROR] [net.neoforged.fml.startup.Entrypoint/]: Failed to start FML: "
                + NEOFORGE_CRASH.substring(NEOFORGE_CRASH.indexOf("net.neoforged.fml.ModLoadingException"));
        PackReport report = reader.log(log, 1);
        assertNotNull(report);
        assertEquals(reader.crash(NEOFORGE_CRASH, 1, false).key(), report.key());
    }

    @Test
    void readsCausesAndEntrypoints() {
        PackReport report = reader.crash(crash("Initializing game", """
                java.lang.RuntimeException: Could not execute entrypoint stage 'main' due to errors, provided by 'brokentest' at 'brk.Brk'!
                \tat net.fabricmc.loader.impl.FabricLoaderImpl.lambda$invokeEntrypoints$0(FabricLoaderImpl.java:418)
                \tat knot//net.minecraft.client.Minecraft.<init>(Minecraft.java:469)
                Caused by: java.net.ConnectException: play.example.com/203.0.113.7
                \tat knot//brk.Brk.onInitialize(Brk.java:2)
                \t... 6 more
                Caused by: java.lang.NullPointerException: inner
                \t... 8 more"""), 1, true);
        assertNotNull(report);
        assertEquals("brokentest", report.tags().get("failed_mod"));
        assertEquals(3, report.problems().size());
        assertEquals("inner", report.problems().get(2).value());
        assertEquals("", report.problems().get(1).value());
        assertEquals("<init>", report.problems().get(0).frames().get(1).function());
        assertEquals("brk.Brk", report.problems().get(1).frames().get(0).module());
    }

    @Test
    void nothingFromInsideAWorldIsSent() {
        String trace = "java.lang.NullPointerException: x\n\tat com.other.Mod.tick(Mod.java:5)";
        assertNotNull(reader.crash(crash("Rendering overlay", trace), 1, false));
        assertNull(reader.crash(crash("Rendering overlay", trace), 1, true));
        assertNull(reader.crash(crash("Ticking entity", trace) + "-- Affected level --\n", 1, false));
        assertNull(reader.crash(crash("Exception in server tick loop", trace) + "\tServer Running: true\n", 1, false));
        assertNull(reader.crash("not a crash report", 1, false));
    }

    @Test
    void theNeroModsReportTheirOwn() {
        String own = "java.lang.NullPointerException: x\n\tat knot//za.co.neroland.nerotech.Thing.a(Thing.java:5)";
        assertNull(reader.crash(crash("Initializing game", own), 1, false));
        assertNull(reader.crash(crash("Initializing game", """
                java.lang.RuntimeException: Could not execute entrypoint stage 'main' due to errors, provided by 'nerotech' at 'a'!
                \tat net.fabricmc.loader.impl.FabricLoaderImpl.a(FabricLoaderImpl.java:418)"""), 1, false));
        // Another mod's mixin failing while a Nero mod loads a class: the Nero mods leave that one out.
        PackReport mixin = reader.crash(crash("Initializing game", """
                java.lang.RuntimeException: Mixin transformation of net.minecraft.world.entity.Entity failed
                \tat knot//za.co.neroland.nerotech.Thing.a(Thing.java:5)
                Caused by: org.spongepowered.asm.mixin.injection.throwables.InjectionError: Critical injection failure: @Inject in other.mixins.json:EntityMixin from mod othermod failed
                \tat org.spongepowered.asm.mixin.A.b(A.java:1)"""), 1, false);
        assertNotNull(mixin);
        assertEquals("othermod", mixin.tags().get("failed_mod"));
    }

    @Test
    void aNativeCrashOnlyNamesTheLibrary() {
        PackReport report = reader.nativeCrash("""
                #
                # A fatal error has been detected by the Java Runtime Environment:
                #
                #  EXCEPTION_ACCESS_VIOLATION (0xc0000005) at pc=0x00007ffb, pid=1, tid=2
                #
                # Problematic frame:
                # C  [nvoglv64.dll+0x1234]
                #
                Command Line: --username Tester --accessToken secret
                """, 1);
        assertNotNull(report);
        assertEquals("nvoglv64.dll", report.tags().get("library"));
        assertEquals("EXCEPTION_ACCESS_VIOLATION", report.problems().get(0).type());
        assertEquals("Java stopped in nvoglv64.dll", report.problems().get(0).value());
    }

    @Test
    void differentProblemsHaveDifferentKeys() {
        String a = "java.lang.NullPointerException: x\n\tat com.other.Mod.a(Mod.java:5)";
        String b = "java.lang.NullPointerException: x\n\tat com.other.Mod.b(Mod.java:9)";
        PackReport first = reader.crash(crash("Initializing game", a), 1, false);
        assertEquals(first.key(), reader.crash(crash("Initializing game", a.replace(": x", ": y")), 9, false).key());
        assertNotEquals(first.key(), reader.crash(crash("Initializing game", b), 1, false).key());
        assertTrue(first.fingerprint().isEmpty());
    }
}
