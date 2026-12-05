package za.co.neroland.nerolandcore.map;

import net.minecraft.resources.Identifier;

import org.jetbrains.annotations.Nullable;

/**
 * Declares one map field a {@link MapLayerProvider} offers (Core 1.27.0): a scalar value per chunk for a heat
 * map, such as pollution, radiation, ore richness or terraform stage. Read once at registration, like
 * {@link MapLayerInfo}; the id's namespace must be the provider's mod id.
 *
 * <p>Validation (all {@link IllegalArgumentException}): {@code id} and {@code ramp} non-null;
 * {@code titleKey} and a non-null {@code unitKey} match {@code [a-z0-9_.-]{1,128}}; {@code min} and
 * {@code max} are finite with {@code min < max}; {@code schema >= 1}.
 *
 * <p><b>A field describes the world, never a person.</b> A provider reads existing in-memory state only,
 * never loads a chunk, and never returns a value that could be traced to one player's presence or activity
 * (for example per-player pollution attribution). Every viewer is given the same values.
 *
 * @param id           field id, e.g. {@code nerotech:pollution}; its namespace is the owning mod id
 * @param titleKey     lang key for the field's name
 * @param unitKey      lang key for the unit, or {@code null} for a unitless value
 * @param min          the lowest value; values below it are clamped up
 * @param max          the highest value; values above it are clamped down
 * @param ramp         the colour ramp a consumer draws with
 * @param measuredOnly a hint: a consumer shows values only where this viewer has taken a reading
 *                     ({@link MapEvents#onFieldMeasured})
 * @param schema       bumped when the meaning of the values changes; at least 1
 */
public record MapFieldInfo(Identifier id, String titleKey, @Nullable String unitKey, float min, float max,
        Ramp ramp, boolean measuredOnly, int schema) {

    /** The colour ramp a consumer draws a field with; the consumer owns the actual colours. */
    public enum Ramp {
        /** Cool to hot. */
        HEAT,
        /** Clean to poisoned. */
        TOXIC,
        /** Safe to irradiated. */
        RADIATION,
        /** Poor to rich. */
        RESOURCE,
        /** Barren to lush. */
        GROWTH
    }

    public MapFieldInfo {
        if (id == null || ramp == null) {
            throw new IllegalArgumentException("A map field needs an id and a ramp");
        }
        MapLabel.requireKey(titleKey, "map field title key");
        if (unitKey != null) {
            MapLabel.requireKey(unitKey, "map field unit key");
        }
        if (!Float.isFinite(min) || !Float.isFinite(max) || !(min < max)) {
            throw new IllegalArgumentException("A map field needs finite min < max");
        }
        if (schema < 1) {
            throw new IllegalArgumentException("A map field's schema starts at 1");
        }
    }

    /** A field with no unit, shown everywhere (not measured-only), schema 1. */
    public static MapFieldInfo of(Identifier id, String titleKey, float min, float max, Ramp ramp) {
        return new MapFieldInfo(id, titleKey, null, min, max, ramp, false, 1);
    }

    /** The owning mod id: the field id's namespace. */
    public String modId() {
        return id.getNamespace();
    }

    /** {@code value} clamped into {@code [min, max]}. */
    public float clamp(float value) {
        return Math.max(min, Math.min(max, value));
    }

    /** A copy with a unit lang key ({@code null} for none). */
    public MapFieldInfo withUnit(@Nullable String newUnitKey) {
        return new MapFieldInfo(id, titleKey, newUnitKey, min, max, ramp, measuredOnly, schema);
    }

    /** A copy with the measured-only hint set. */
    public MapFieldInfo withMeasuredOnly(boolean newMeasuredOnly) {
        return new MapFieldInfo(id, titleKey, unitKey, min, max, ramp, newMeasuredOnly, schema);
    }

    /** A copy with another schema number. */
    public MapFieldInfo withSchema(int newSchema) {
        return new MapFieldInfo(id, titleKey, unitKey, min, max, ramp, measuredOnly, newSchema);
    }
}
