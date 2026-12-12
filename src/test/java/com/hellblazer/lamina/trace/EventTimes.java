// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.trace;

import java.util.function.IntToDoubleFunction;

/**
 * Event times read from a sampled trace, with the crossing located by linear interpolation between the two samples
 * that bracket it.
 * <p>
 * Taking the first sample past the level as the event time is wrong by up to one sample interval h, and two runs
 * that differ by less than h read as equal (or as one h apart). Interpolating between the bracketing samples moves
 * the error to order h squared for a smooth trace, so a dt against dt/2 comparison measures the integrator rather
 * than the sampling grid. {@code EventTimesTest} checks the order.
 * <p>
 * Sample i is at time {@code t0 + i * h}. An overtaking (a passes b) is a level crossing of {@code a - b} at 0: pass
 * the difference as the trace.
 */
public final class EventTimes {

    private EventTimes() {
    }

    /** The time at which the line through (t0, v0) and (t1, v1) reaches {@code level}. */
    public static double crossing(double t0, double v0, double t1, double v1, double level) {
        if (v1 == v0) return t1;
        return t0 + (level - v0) / (v1 - v0) * (t1 - t0);
    }

    /**
     * First time in samples {@code [from, to)} at which the trace rises above {@code level}, interpolated between the
     * last sample at or below it and the first above it. If sample {@code from} is already above, its own time is
     * returned: the crossing lies before the window and is not located. NaN if the trace never rises above.
     */
    public static double firstAbove(IntToDoubleFunction v, int from, int to, double t0, double h, double level) {
        for (int i = from; i < to; i++) {
            double cur = v.applyAsDouble(i);
            if (cur > level) {
                if (i == from) return t0 + i * h;
                return crossing(t0 + (i - 1) * h, v.applyAsDouble(i - 1), t0 + i * h, cur, level);
            }
        }
        return Double.NaN;
    }

    /**
     * First upward transition through {@code level} into a sample of {@code [from, to)}: the first i with
     * {@code v(i-1) <= level < v(i)}, interpolated between the two. Unlike {@link #firstAbove}, the sample before the
     * window is read, and a trace already above at {@code from} waits for its next rise. NaN if there is none.
     */
    public static double rise(IntToDoubleFunction v, int from, int to, double t0, double h, double level) {
        for (int i = Math.max(1, from); i < to; i++) {
            double prev = v.applyAsDouble(i - 1), cur = v.applyAsDouble(i);
            if (prev <= level && cur > level) return crossing(t0 + (i - 1) * h, prev, t0 + i * h, cur, level);
        }
        return Double.NaN;
    }

    /**
     * First downward transition through {@code level} into a sample of {@code [from, to)}: the first i with
     * {@code v(i-1) > level >= v(i)}, interpolated between the two. NaN if there is none.
     */
    public static double fall(IntToDoubleFunction v, int from, int to, double t0, double h, double level) {
        for (int i = Math.max(1, from); i < to; i++) {
            double prev = v.applyAsDouble(i - 1), cur = v.applyAsDouble(i);
            if (prev > level && cur <= level) return crossing(t0 + (i - 1) * h, prev, t0 + i * h, cur, level);
        }
        return Double.NaN;
    }

    /**
     * First time in samples {@code [from, to)} at which the trace falls to {@code level} or below, interpolated between
     * the last sample above it and the first at or below it. If sample {@code from} is already at or below, its own
     * time is returned. NaN if the trace never falls that far.
     */
    public static double firstAtOrBelow(IntToDoubleFunction v, int from, int to, double t0, double h, double level) {
        for (int i = from; i < to; i++) {
            double cur = v.applyAsDouble(i);
            if (cur <= level) {
                if (i == from) return t0 + i * h;
                return crossing(t0 + (i - 1) * h, v.applyAsDouble(i - 1), t0 + i * h, cur, level);
            }
        }
        return Double.NaN;
    }
}
