// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical;

/**
 * The tolerance and the margin record of the one-step equivalence tests (RDR-099 Phase 1 Step 4, lamina-fs7.8): a
 * kit value, the exact {@code hi - lo} of the compensated pair as a double, agrees with a legacy float when it is
 * within 2 ulps of the float or within 1e-6 absolute. The criterion is the one the RDR pre-declares; the margin it
 * records is how close the run came. Deleted with the equivalence tests in Phase 4, when the legacy classes go.
 */
public final class OneStepEquivalence {

    /** The pre-declared tolerance in ulps of the legacy float (RDR-099 Phase 1 Step 4). */
    public static final double ULPS = 2.0;
    /** The pre-declared absolute tolerance (RDR-099 Phase 1 Step 4). */
    public static final double ABSOLUTE = 1e-6;

    private final String name;
    private int taps;
    private int beyondUlps;
    private int failures;
    private double maxUlps;
    private double maxAbsolute;
    private double minMovement = Double.POSITIVE_INFINITY;
    private int moved;
    private int significant;

    public OneStepEquivalence(String name) {
        this.name = name;
    }

    /** Whether {@code kit} agrees with {@code expected} under the criterion. */
    public static boolean agrees(double kit, float expected) {
        double err = Math.abs(kit - expected);
        return err <= ULPS * Math.ulp(expected) || err <= ABSOLUTE;
    }

    /**
     * Compare one tap and record the margin: {@code kit} is the exact value after the step, {@code expected} the
     * float to match, {@code before} the weight before the step (to record how far the step moved it).
     */
    public void compare(double kit, float expected, float before) {
        taps++;
        double err = Math.abs(kit - expected);
        double ulps = err / Math.ulp(expected);
        maxUlps = Math.max(maxUlps, ulps);
        maxAbsolute = Math.max(maxAbsolute, err);
        if (ulps > ULPS) {
            beyondUlps++;
        }
        if (!agrees(kit, expected)) {
            failures++;
        }
        double move = Math.abs(expected - (double) before);
        if (move > 0) {
            moved++;
            minMovement = Math.min(minMovement, move);
            if (move > ABSOLUTE) {
                significant++;
            }
        }
    }

    public int taps() { return taps; }

    /** Taps outside the criterion. */
    public int failures() { return failures; }

    /** Taps beyond 2 ulps (those that pass only on the 1e-6 absolute bound, or fail). */
    public int beyondUlps() { return beyondUlps; }

    public double maxUlps() { return maxUlps; }

    public double maxAbsolute() { return maxAbsolute; }

    /** Taps the step moved (legacy float differs from the weight before). */
    public int moved() { return moved; }

    /** Taps the step moved by more than the 1e-6 absolute bound, so that bound does not cover the step itself. */
    public int significant() { return significant; }

    /** The smallest nonzero movement of a tap, or infinity when none moved. */
    public double minMovement() { return minMovement; }

    /** One line for the test report: taps, moved, worst margin in ulps and absolute, taps beyond 2 ulps. */
    public String report() {
        return name + ": " + taps + " taps, " + moved + " moved (" + significant + " by more than 1e-6, min " + minMovement + "), max " + maxUlps
               + " ulps, max abs " + maxAbsolute + ", beyond 2 ulps " + beyondUlps + ", failures " + failures;
    }
}
