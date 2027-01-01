package za.co.neroland.nerolandcore.telemetry.pack;

import java.util.Collection;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Takes personal data out of a text before it leaves the computer (POPIA/GDPR): folders, player and account names,
 * ids, addresses, e-mails, world names and positions. Takes too much rather than too little.
 */
final class PackScrubber {

    /** The longest text that is ever sent. */
    static final int MAX_LENGTH = 600;

    private static final Pattern URL = Pattern.compile("(?i)\\b[a-z][a-z0-9+.-]{1,20}://[^\\s'\"<>)\\]]+");
    private static final Pattern EMAIL = Pattern.compile("[\\w.+-]+@[\\w-]+(?:\\.[\\w-]+)+");
    private static final Pattern WORLD = Pattern.compile("(?i)\\b(saves[/\\\\]+)[^/\\\\\\n'\"]+");
    /** Everything up to the last slash, spaces included: a folder is often somebody's whole name. */
    private static final Pattern WINDOWS_PATH = Pattern.compile("(?<![A-Za-z])[A-Za-z]:[/\\\\](?:[^\\n'\"<>|*?]*[/\\\\])?");
    private static final Pattern SHARE_PATH = Pattern.compile("\\\\\\\\[^\\n'\"<>|*?]*\\\\");
    private static final Pattern UNIX_PATH = Pattern.compile(
            "(?<![\\w.])/(?:home|Users|root|mnt|media|opt|var|tmp|run|srv|data|Volumes|private)/(?:[^\\n'\"<>|*?]*/)?");
    /** The account's own folder, which may also be the end of the path. */
    private static final Pattern HOME = Pattern.compile("(?i)((?:[/\\\\]|^)(?:Users|home)[/\\\\]+)[^/\\\\\\n'\"]+");
    private static final Pattern UUID = Pattern.compile(
            "(?i)\\b[0-9a-f]{8}-?[0-9a-f]{4}-?[0-9a-f]{4}-?[0-9a-f]{4}-?[0-9a-f]{12}\\b");
    private static final Pattern IPV4 = Pattern.compile("\\b(?:\\d{1,3}\\.){3}\\d{1,3}(?::\\d{1,5})?\\b(?!\\.\\d)");
    private static final Pattern IPV6 = Pattern.compile("(?i)(?<![\\w:])(?:[0-9a-f]{0,4}:){3,7}[0-9a-f]{0,4}(?![\\w:])");
    private static final Pattern HOST = Pattern.compile("(?i)\\b(?:[a-z0-9-]+\\.)+[a-z]{2,}\\.?:\\d{2,5}\\b");
    private static final Pattern ENTITY = Pattern.compile("\\['[^\\n]*?'/[^\\]\\n]*\\]");
    private static final Pattern POSITION = Pattern.compile(
            "(?i)(?:\\b[xyz]\\s*[=:]\\s*-?\\d+(?:\\.\\d+)?[,;\\s]*){2,3}|[(\\[{]\\s*-?\\d+(?:\\.\\d+)?(?:\\s*[,/ ]\\s*-?\\d+(?:\\.\\d+)?){2}\\s*[)\\]}]");

    private final Pattern names;

    /** @param names the account's and the players' names as far as they are known here */
    PackScrubber(Collection<String> names) {
        StringBuilder any = new StringBuilder();
        for (String name : names) {
            // Shorter ones would eat ordinary words.
            if (name != null && name.trim().length() >= 3) {
                any.append(any.length() == 0 ? "" : "|").append(Pattern.quote(name.trim()));
            }
        }
        this.names = any.length() == 0 ? null
                : Pattern.compile("(?<![A-Za-z0-9_])(?:" + any + ")(?![A-Za-z0-9_])", Pattern.CASE_INSENSITIVE);
    }

    String scrub(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        // Bounds the work on a text from a file; the tail is cut off anyway.
        String s = text.length() > 4 * MAX_LENGTH ? text.substring(0, 4 * MAX_LENGTH) : text;
        s = replace(URL, s, "<address>");
        s = replace(EMAIL, s, "<email>");
        s = WORLD.matcher(s).replaceAll("$1<world>");
        s = HOME.matcher(s).replaceAll("$1user");
        s = replace(WINDOWS_PATH, s, "<folder>/");
        s = replace(SHARE_PATH, s, "<folder>/");
        s = replace(UNIX_PATH, s, "<folder>/");
        s = replace(ENTITY, s, "[<entity>]");
        s = replace(UUID, s, "<id>");
        s = replace(HOST, s, "<address>");
        s = replace(IPV4, s, "<number>");
        s = replace(IPV6, s, "<address>");
        s = replace(POSITION, s, "<position>");
        if (names != null) {
            s = replace(names, s, "<name>");
        }
        return s.length() > MAX_LENGTH ? s.substring(0, MAX_LENGTH) + "..." : s;
    }

    private static String replace(Pattern what, String in, String with) {
        return what.matcher(in).replaceAll(Matcher.quoteReplacement(with));
    }
}
