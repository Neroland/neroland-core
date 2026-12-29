package za.co.neroland.nerolandcore.telemetry;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Registration failures another mod started are dropped; every failure of our own is still reported. */
class RegistrationKnockOnTest {

    private static final String FORGE = "net.minecraftforge.registries.GameData";
    private static final String NEOFORGE = "net.neoforged.neoforge.registries.GameData";
    private static final String OTHER = "com.example.othermod.ModBlocks";
    private static final String OURS = "za.co.neroland.nerocolonies.registry.NeroColoniesBlockEntities";
    private static final String MISSING = "Registry Object not present: nerocolonies:colony_beacon";

    @BeforeEach
    void forget() {
        RegistrationKnockOn.reset();
    }

    private static <T extends Throwable> T at(T t, String... classes) {
        StackTraceElement[] frames = new StackTraceElement[classes.length];
        for (int i = 0; i < classes.length; i++) {
            frames[i] = new StackTraceElement(classes[i],
                    classes[i].endsWith("GameData") ? "postRegisterEvents" : "run", null, 1);
        }
        t.setStackTrace(frames);
        return t;
    }

    /** The loader's own exception around one mod's failure. */
    private static Throwable modFailure(Throwable cause, String loader) {
        return at(new RuntimeException("encountered an error", cause), "net.minecraftforge.fml.ModContainer", loader);
    }

    private static Throwable combined(String loader, Throwable... causes) {
        RuntimeException all = at(new RuntimeException(), loader);
        for (Throwable cause : causes) {
            all.addSuppressed(modFailure(cause, loader));
        }
        return all;
    }

    private static Throwable foreign(String loader) {
        return at(new IllegalArgumentException("Cannot get property"), OTHER, loader);
    }

    private static Throwable ours(String message, String loader) {
        return at(new NullPointerException(message), OURS, loader);
    }

    @Test
    void combinedFailureStartedByAnotherModIsDropped() {
        Throwable all = combined(FORGE, foreign(FORGE), ours(MISSING, FORGE));
        assertTrue(RegistrationKnockOn.matches(all));
        assertTrue(RegistrationKnockOn.matches(new RuntimeException("wrapped", all)));
        assertTrue(RegistrationKnockOn.matches(combined(NEOFORGE, foreign(NEOFORGE),
                ours("Trying to access unbound value: ResourceKey[minecraft:block / nerocolonies:colony_beacon]",
                        NEOFORGE))));
    }

    @Test
    void combinedFailureWeStartedIsReported() {
        assertFalse(RegistrationKnockOn.matches(combined(FORGE, ours(MISSING, FORGE))));
        assertFalse(RegistrationKnockOn.matches(combined(FORGE, ours(MISSING, FORGE), foreign(FORGE))));
    }

    @Test
    void ourOwnBugAfterAnotherModsFailureIsReported() {
        assertFalse(RegistrationKnockOn.matches(
                combined(FORGE, foreign(FORGE), ours(MISSING, FORGE), ours("Block id not set", FORGE))));
        RegistrationKnockOn.observe(foreign(FORGE));
        assertFalse(RegistrationKnockOn.matches(ours("Block id not set", FORGE)));
        assertFalse(RegistrationKnockOn.matches(ours(null, FORGE)));
    }

    @Test
    void singleFailureIsDroppedOnlyAfterAnotherModsFailure() {
        assertFalse(RegistrationKnockOn.matches(ours(MISSING, FORGE)));
        RegistrationKnockOn.observe(foreign(FORGE));
        RegistrationKnockOn.observe(ours(MISSING, FORGE));
        assertTrue(RegistrationKnockOn.matches(ours(MISSING, FORGE)));
    }

    @Test
    void singleFailureIsReportedWhenOursCameFirst() {
        RegistrationKnockOn.observe(ours("Block id not set", FORGE));
        RegistrationKnockOn.observe(foreign(FORGE));
        assertFalse(RegistrationKnockOn.matches(ours(MISSING, FORGE)));
    }

    @Test
    void failuresOutsideRegistrationAreUntouched() {
        RegistrationKnockOn.observe(at(new IllegalStateException("tick"), OTHER));
        assertFalse(RegistrationKnockOn.matches(ours(MISSING, FORGE)));
        RegistrationKnockOn.observe(foreign(FORGE));
        assertFalse(RegistrationKnockOn.matches(at(new NullPointerException(MISSING), OURS)));
        assertFalse(RegistrationKnockOn.matches(null));
    }
}
