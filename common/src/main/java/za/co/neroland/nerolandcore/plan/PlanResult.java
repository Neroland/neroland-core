package za.co.neroland.nerolandcore.plan;

import org.jetbrains.annotations.Nullable;

/**
 * A plan, or why there is none: exactly one of the two is null.
 *
 * @param leftOut how many blocks were left out, because a plan cannot hold them (0 when read from a code)
 */
public record PlanResult(@Nullable Plan plan, @Nullable PlanProblem problem, int leftOut) {

    public PlanResult {
        if ((plan == null) == (problem == null)) {
            throw new IllegalArgumentException("either a plan or a problem");
        }
    }

    public static PlanResult of(Plan plan, int leftOut) {
        return new PlanResult(plan, null, leftOut);
    }

    public static PlanResult none(PlanProblem problem) {
        return new PlanResult(null, problem, 0);
    }

    public static PlanResult none(PlanProblem problem, int leftOut) {
        return new PlanResult(null, problem, leftOut);
    }
}
