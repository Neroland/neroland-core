package za.co.neroland.nerolandcore.plan;

import java.util.Locale;

/** Why there is no {@link Plan}. Each has a sentence for players in Core's lang file. */
public enum PlanProblem {
    /** There is no block in it that a plan can hold. */
    EMPTY,
    /** The text is no plan code at all. */
    NOT_A_CODE,
    /** It starts like a plan code, but part of it is missing or changed. */
    DAMAGED,
    /** It was made by a newer version of Neroland Core. */
    NEWER_VERSION,
    /** It is wider, longer or higher than allowed, or too long to share as text. */
    TOO_LARGE,
    TOO_MANY_BLOCKS,
    /** It has more than {@link Plan#MAX_KINDS} different blocks. */
    TOO_MANY_KINDS,
    /** Part of the place is not loaded. */
    NOT_LOADED;

    public String langKey() {
        return "plan.nerolandcore.problem." + name().toLowerCase(Locale.ROOT);
    }
}
