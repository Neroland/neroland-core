package za.co.neroland.nerolandcore.client.servers;

import java.util.Locale;

import org.jetbrains.annotations.Nullable;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * A server that the modpack wants in the Multiplayer list, and the rules for putting it there. Pure: no Minecraft
 * class, no file and no network.
 *
 * @param name    the name shown in the list
 * @param address the address players connect to, such as {@code play.example.com} or {@code play.example.com:25570}
 * @since 1.42.0
 */
record PackServer(String name, String address) {

    private static final int MAX_NAME = 64;
    private static final int MAX_ADDRESS = 255;
    /** The longest status line Discord takes. */
    private static final int MAX_PRESENCE = 128;

    /** The player's server list, as far as the rules need it. */
    interface Listing {

        int size();

        PackServer get(int index);

        void set(int index, PackServer server);

        void add(PackServer server);
    }

    /** Reads {@code {"name": "...", "address": "..."}}; null when it is not a usable server. */
    @Nullable
    static PackServer parse(String json) {
        try {
            JsonElement root = JsonParser.parseString(json);
            if (!root.isJsonObject()) {
                return null;
            }
            String name = text(root.getAsJsonObject(), "name");
            String address = text(root.getAsJsonObject(), "address");
            if (name.isEmpty() || name.length() > MAX_NAME || name.chars().anyMatch(Character::isISOControl)
                    || address.isEmpty() || address.length() > MAX_ADDRESS
                    || address.chars().anyMatch(c -> c <= ' ' || c >= 127)) {
                return null;
            }
            return new PackServer(name, address);
        } catch (RuntimeException notJson) {
            return null;
        }
    }

    private static String text(JsonObject object, String key) {
        JsonElement value = object.get(key);
        return value != null && value.isJsonPrimitive() ? value.getAsString().trim() : "";
    }

    String toJson() {
        JsonObject object = new JsonObject();
        object.addProperty("name", this.name);
        object.addProperty("address", this.address);
        return object.toString();
    }

    /**
     * Brings the list up to date with the pack.
     *
     * <ul>
     *   <li>The first time, the server goes at the end of the list, unless the player already has its address.</li>
     *   <li>When the pack changes the server, the entry with the old address follows. A name the player gave it stays.</li>
     *   <li>An entry the player deleted never comes back, and no other entry is ever changed.</li>
     * </ul>
     *
     * @param handled what the pack asked for when the list was last brought up to date; null the first time
     * @return true when the list changed and has to be saved
     */
    boolean apply(@Nullable PackServer handled, Listing list) {
        if (this.equals(handled)) {
            return false;
        }
        int present = find(list, this.address);
        if (handled == null) {
            if (present >= 0) {
                return false;
            }
            list.add(this);
            return true;
        }
        int old = find(list, handled.address);
        if (old < 0 || present >= 0 && present != old) {
            return false;
        }
        PackServer entry = list.get(old);
        list.set(old, new PackServer(entry.name.equals(handled.name) ? this.name : entry.name, this.address));
        return true;
    }

    /** True when {@code other} is this server's address, however the player typed it. */
    boolean isAt(@Nullable String other) {
        return other != null && normalise(other).equals(normalise(this.address));
    }

    /** The line with the server's name, or the original one when Discord would refuse the longer line. */
    static String fitPresence(String named, String original) {
        return named.length() > MAX_PRESENCE ? original : named;
    }

    private static int find(Listing list, String address) {
        String wanted = normalise(address);
        for (int i = 0; i < list.size(); i++) {
            if (normalise(list.get(i).address).equals(wanted)) {
                return i;
            }
        }
        return -1;
    }

    private static String normalise(String address) {
        String lower = address.trim().toLowerCase(Locale.ROOT);
        return lower.endsWith(":25565") ? lower.substring(0, lower.length() - 6) : lower;
    }
}
