package za.co.neroland.nerolandcore.telemetry;

/**
 * Recognises a Neroland registration failure that <b>another mod</b> started (MC-NEROLAND-CORE-15 and -16).
 *
 * <p>Forge and NeoForge fire one registration event per registry, mod by mod. When a mod throws, the loader abandons
 * that registry for every mod after it and carries on with the next registry. Those mods then ask for entries that were
 * never created and fail with "Registry Object not present" (Forge) or "Trying to access unbound value" (NeoForge), and
 * the loader reports all of it as one exception with each failure suppressed, in the order they happened.
 *
 * <p>The rule is narrow. A failure counts as a knock-on only when the <b>first</b> registration failure holds no
 * Neroland code at all, and every Neroland failure after it is just a missing registry entry. Any other Neroland
 * failure, or one that came first, is still reported.
 *
 * <p>Any Neroland mod may use this for its own reports: pass every logged exception to {@link #observe} and drop a
 * report for which {@link #matches} is true. It keeps one flag in memory and records nothing about the failure.
 */
public final class RegistrationKnockOn {

    private static final String NEROLAND = "za.co.neroland.";
    private static final String REGISTRATION_CLASS = ".registries.GameData";
    private static final String REGISTRATION_METHOD = "postRegisterEvents";
    private static final String FORGE_MISSING = "Registry Object not present";
    private static final String NEOFORGE_MISSING = "Trying to access unbound value";
    private static final int MAX_DEPTH = 32;

    private enum First { NONE, FOREIGN, NEROLAND }

    /** Who caused the first registration failure of this game launch. */
    private static volatile First first = First.NONE;

    private RegistrationKnockOn() {
    }

    /**
     * Notes who failed first. The loader logs each mod's failure as it happens, before the combined exception exists,
     * so this must see every logged exception, other mods' included, and before {@link #matches} is asked about it.
     */
    public static void observe(Throwable logged) {
        if (first == First.NONE && logged != null && duringRegistration(logged)) {
            first = holdsNeroland(logged) ? First.NEROLAND : First.FOREIGN;
        }
    }

    /** True when {@code thrown} is only the consequence of another mod's failed registration. */
    public static boolean matches(Throwable thrown) {
        Throwable t = thrown;
        for (int depth = 0; t != null && depth < MAX_DEPTH; depth++, t = t.getCause()) {
            if (t.getSuppressed().length > 0 && duringRegistration(t)) {
                return combinedMatches(t.getSuppressed());
            }
        }
        return first == First.FOREIGN && thrown != null && duringRegistration(thrown) && missingEntry(thrown);
    }

    private static boolean combinedMatches(Throwable[] failures) {
        if (holdsNeroland(failures[0])) {
            return false;
        }
        for (Throwable failure : failures) {
            if (holdsNeroland(failure) && !missingEntry(failure)) {
                return false;
            }
        }
        return true;
    }

    private static boolean duringRegistration(Throwable t) {
        for (StackTraceElement el : t.getStackTrace()) {
            if (REGISTRATION_METHOD.equals(el.getMethodName()) && el.getClassName().endsWith(REGISTRATION_CLASS)) {
                return true;
            }
        }
        return false;
    }

    /** True when any exception in the cause chain ran through a Neroland mod's code. */
    private static boolean holdsNeroland(Throwable failure) {
        Throwable t = failure;
        for (int depth = 0; t != null && depth < MAX_DEPTH; depth++, t = t.getCause()) {
            for (StackTraceElement el : t.getStackTrace()) {
                if (el.getClassName().startsWith(NEROLAND)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** True when the root cause says a registry entry does not exist. */
    private static boolean missingEntry(Throwable failure) {
        Throwable root = failure;
        for (int depth = 0; root.getCause() != null && depth < MAX_DEPTH; depth++) {
            root = root.getCause();
        }
        String message = root.getMessage();
        return message != null && (message.startsWith(FORGE_MISSING) || message.startsWith(NEOFORGE_MISSING));
    }

    /** Forgets the first failure. For tests. */
    static void reset() {
        first = First.NONE;
    }
}
