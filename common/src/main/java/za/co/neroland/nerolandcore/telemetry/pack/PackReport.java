package za.co.neroland.nerolandcore.telemetry.pack;

import java.util.List;
import java.util.Map;

/**
 * One problem that kept the game from starting, already cleaned of personal data.
 *
 * @param kind        {@code startup} (the loader refused to start), {@code crash} or {@code native}
 * @param time        when it happened, in milliseconds
 * @param problems    the exception and its causes, the outermost first
 * @param tags        more tags, such as the missing mod
 * @param fingerprint what makes two reports the same problem; empty = let Sentry compare the stack traces
 */
record PackReport(String kind, long time, List<Problem> problems, Map<String, String> tags,
        List<String> fingerprint) {

    /** One exception of the chain; {@code frames} as in a Java stack trace, the innermost first. */
    record Problem(String type, String value, List<Frame> frames) {
    }

    /** One line of a stack trace. {@code line} is -1 when it is not known. */
    record Frame(String module, String function, String file, int line) {
    }

    /** Stays the same for the same problem, so one that comes back at every start is sent once. */
    String key() {
        StringBuilder all = new StringBuilder().append(fingerprint);
        if (fingerprint.isEmpty()) { // otherwise the log and the crash report of one start would both be sent
            all.append(kind);
            for (Problem p : problems) {
                all.append('|').append(p.type());
                p.frames().stream().limit(5)
                        .forEach(f -> all.append('|').append(f.module()).append('.').append(f.function()));
            }
            all.append(tags);
        }
        return Long.toHexString(hash(all));
    }

    private static long hash(CharSequence text) {
        long h = 0xcbf29ce484222325L;
        for (int i = 0; i < text.length(); i++) {
            h = (h ^ text.charAt(i)) * 0x100000001b3L;
        }
        return h;
    }
}
