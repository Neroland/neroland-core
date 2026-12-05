package za.co.neroland.nerolandcore.map;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * A marker card (Core 1.27.0): when a player selects a {@link MapMarker}, a consumer may show one section of
 * a NeroLink module ({@code za.co.neroland.nerolandcore.link}) for the thing under it, and offer some of that
 * module's actions. The card is only a pointer: a module id, one of its snapshot sections, a few parameters
 * passed to that snapshot and the action ids worth offering.
 *
 * <p><b>No data path of its own.</b> A consumer shows the card by asking {@code NeroLinkRegistry} on the
 * server <b>as the viewer</b> (the viewer's own UUID as the snapshot's player id), so the card shows exactly
 * what the module already shows that player and nothing more. An action offered on a card stays subject to
 * that handler's own checks (ownership, gates, claims, rate limits); listing it here grants nothing.
 *
 * <p>Validation ({@link IllegalArgumentException}, a programmer error): {@code moduleId}, {@code section},
 * every parameter key and every action id match {@link #ID_PATTERN}; at most {@link #MAX_PARAMS} parameters
 * and {@link #MAX_ACTIONS} actions; a parameter value is non-null and is {@linkplain MapLabel#sanitise
 * sanitised} and clamped to {@link #MAX_PARAM_VALUE} code points. Duplicate action ids are dropped.
 *
 * <p><b>Privacy.</b> No parameter may carry a player's name or UUID; name the thing (a station id, a
 * controller position key), never a person.
 *
 * @param moduleId the link module id, e.g. {@code nerologistics}
 * @param section  one of that module's snapshot sections
 * @param params   up to {@link #MAX_PARAMS} parameters passed to the snapshot; immutable, in insertion order
 * @param actions  up to {@link #MAX_ACTIONS} action ids of that module worth offering on the card
 */
public record MapCard(String moduleId, String section, Map<String, String> params, List<String> actions) {

    /** Module ids, section names, parameter keys and action ids. */
    public static final String ID_PATTERN = "[a-z0-9_.-]{1,64}";
    /** Most parameters on one card. */
    public static final int MAX_PARAMS = 4;
    /** Longest parameter value, in code points. */
    public static final int MAX_PARAM_VALUE = 64;
    /** Most actions on one card. */
    public static final int MAX_ACTIONS = 4;

    static final Pattern ID = Pattern.compile(ID_PATTERN);

    public MapCard {
        require(moduleId, "card module id");
        require(section, "card section");
        Map<String, String> cleanParams = new LinkedHashMap<>();
        if (params != null) {
            if (params.size() > MAX_PARAMS) {
                throw new IllegalArgumentException("A map card carries at most " + MAX_PARAMS + " parameters");
            }
            for (Map.Entry<String, String> e : params.entrySet()) {
                require(e.getKey(), "card parameter key");
                if (e.getValue() == null) {
                    throw new IllegalArgumentException("A map card parameter needs a value");
                }
                cleanParams.put(e.getKey(), MapLabel.sanitise(e.getValue(), MAX_PARAM_VALUE));
            }
        }
        params = Collections.unmodifiableMap(cleanParams);
        List<String> cleanActions = new ArrayList<>();
        if (actions != null) {
            for (String action : actions) {
                require(action, "card action id");
                if (!cleanActions.contains(action)) {
                    cleanActions.add(action);
                }
            }
            if (cleanActions.size() > MAX_ACTIONS) {
                throw new IllegalArgumentException("A map card offers at most " + MAX_ACTIONS + " actions");
            }
        }
        actions = List.copyOf(cleanActions);
    }

    /** A card showing {@code section} of {@code moduleId}, with no parameters and no actions. */
    public static MapCard of(String moduleId, String section) {
        return new MapCard(moduleId, section, Map.of(), List.of());
    }

    /** A copy with one more parameter (replacing a parameter of the same key). */
    public MapCard withParam(String key, String value) {
        Map<String, String> next = new LinkedHashMap<>(params);
        next.put(key, value);
        return new MapCard(moduleId, section, next, actions);
    }

    /** A copy offering one more action. */
    public MapCard withAction(String actionId) {
        List<String> next = new ArrayList<>(actions);
        next.add(actionId);
        return new MapCard(moduleId, section, params, next);
    }

    private static void require(String value, String what) {
        if (value == null || !ID.matcher(value).matches()) {
            throw new IllegalArgumentException("Invalid map " + what + ": must match " + ID_PATTERN);
        }
    }
}
