// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

/**
 * Item presentation (Grossberg &amp; Pearson 2008, Appendix A.2 and Table 3): item {@code list[k]} is a pulse of
 * {@code amplitude} for {@code duration} time units starting at {@code k * ioi}. Time is counted in whole
 * steps of {@code 1 / stepsPerUnit}, so pulse edges land on steps and no time accumulates rounding.
 *
 * @param list         the items in presentation order
 * @param amplitude    pulse magnitude
 * @param duration     pulse length, time units
 * @param ioi          onset to onset, time units
 * @param stepsPerUnit Euler steps per time unit; the step is {@code 1 / stepsPerUnit}
 */
public record ListParseProtocol(int[] list, float amplitude, int duration, int ioi, int stepsPerUnit) {

    public static final float AMPLITUDE = 0.1f; // eq 2 p. 095: A.2 prose on p. 95, not eq 2 (eq 2 is on p. 96); the tag form has no prose; pulse magnitude
    public static final int DURATION = 1; // eq 2 p. 095: A.2 prose on p. 95, not eq 2 (eq 2 is on p. 96); the tag form has no prose; one simulation time unit
    public static final int IOI = 5; // eq 2 p. 095: A.2 prose on p. 95, not eq 2 (eq 2 is on p. 96); the tag form has no prose; items every five time units (500 ms)
    public static final int STEPS_PER_UNIT = 20_000; // engineering: dt 5e-5 (RDR-094 Step 2), Euler stable at rate*dt < 2

    public ListParseProtocol {
        list = list.clone();
        if (duration < 1 || ioi < duration || stepsPerUnit < 1) {
            throw new IllegalArgumentException("duration " + duration + ", ioi " + ioi + ", steps " + stepsPerUnit);
        }
    }

    /** The serial-recall protocol of A.2 at dt 5e-5. */
    public static ListParseProtocol serial(int... list) {
        return new ListParseProtocol(list, AMPLITUDE, DURATION, IOI, STEPS_PER_UNIT);
    }

    @Override public int[] list() { return list.clone(); }

    public ListParseProtocol withStepsPerUnit(int s) {
        return new ListParseProtocol(list, amplitude, duration, ioi, s);
    }

    /** The step size, {@code 1 / stepsPerUnit}. */
    public float dt() { return 1f / stepsPerUnit; }

    /** Steps from the first onset to one inter-onset interval after the last onset. */
    public long steps() { return (long) list.length * ioi * stepsPerUnit; }

    /** Write member b's input at step s into a buffer laid out {@code [item][batch]} over {@code items} items. */
    public void write(long s, float[] input, int items, int b, int batch) {
        for (int i = 0; i < items; i++) {
            input[i * batch + b] = 0f;
        }
        long period = (long) ioi * stepsPerUnit;
        long k = s / period;
        if (k < list.length && s % period < (long) duration * stepsPerUnit) {
            input[list[(int) k] * batch + b] = amplitude;
        }
    }
}
