// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.store;

/**
 * The parameters of one STORE run (Bradski, Carpenter and Grossberg 1994, Biological Cybernetics 71, 469-480;
 * RDR-107).
 *
 * <p>{@code a} is the input strength A of eq 2 (p. 472) and {@code b} the decay B of eq 7 (p. 473); B = 0 is
 * STORE 1 and B above 0 is the paper's STORE 2. {@code alpha} is how long each input stays on and {@code beta}
 * the silent interval after it (eq 1, with the bound read as OR-1). The paper prints neither for its Fig. 4, nor
 * a step; the values here are the open readings OR-2 and OR-3 of RDR-107.
 *
 * @param a         input strength A, above 0
 * @param b         decay B, 0 or more
 * @param alpha     input duration, above 0
 * @param beta      interval after each input, above 0
 * @param items     the number of F1 and F2 cells, one per item
 * @param dt        the explicit Euler step, above 0
 * @param presented the run length: how many of the items a run presents, in order, from 1 to {@code items}
 */
public record StoreParams(float a, float b, float alpha, float beta, int items, float dt, int presented) {

    /** The input strengths of the Fig. 4 rows. */
    public static final float[] FIG4_A = {1.1f, 0.3f, 0.09f, 0.01f}; // Fig 4 p. 474
    /** The decays of the Fig. 4 columns; the first is STORE 1. */
    public static final float[] FIG4_B = {0f, 0.35f, 0.7f}; // Fig 4 p. 474
    /** Fig. 4 presents seven inputs. */
    public static final int FIG4_ITEMS = 7; // Fig 4 p. 474
    /** Input duration and interval: long enough for F1 and F2 to relax at the slowest grid point. */
    public static final float RELAXED = 50f; // OR-3
    /** The step; the paper prints no method or step. */
    public static final float DT = 0.01f; // OR-2
    /** Items in the run that reads the eq 6 asymptote. */
    public static final int ASYMPTOTE_ITEMS = 30; // OR-4

    public StoreParams {
        if (!(a > 0f) || !(b >= 0f) || !(alpha > 0f) || !(beta > 0f) || !(dt > 0f)
            || !Float.isFinite(a + b + alpha + beta + dt)) {
            throw new IllegalArgumentException("A " + a + ", B " + b + ", alpha " + alpha + ", beta " + beta + ", dt " + dt);
        }
        if (items < 1 || presented < 1 || presented > items) {
            throw new IllegalArgumentException("items " + items + ", presented " + presented);
        }
        if (Math.round(alpha / dt) < 1 || Math.round(beta / dt) < 1) {
            throw new IllegalArgumentException("alpha " + alpha + " or beta " + beta + " is under one step of " + dt);
        }
    }

    /** One panel of the Fig. 4 grid: seven items at the readings OR-2 and OR-3. */
    public static StoreParams fig4(float a, float b) {
        return new StoreParams(a, b, RELAXED, RELAXED, FIG4_ITEMS, DT, FIG4_ITEMS);
    }

    /** The STORE 1 run that reads the eq 6 asymptote (OR-4). */
    public static StoreParams asymptote(float a) {
        return new StoreParams(a, 0f, RELAXED, RELAXED, ASYMPTOTE_ITEMS, DT, ASYMPTOTE_ITEMS);
    }

    /** The same run at another step, for the halving check of OR-2. */
    public StoreParams withDt(float step) {
        return new StoreParams(a, b, alpha, beta, items, step, presented);
    }

    /** Steps in one input. */
    public int inputSteps() { return Math.round(alpha / dt); }

    /** Steps in one interval. */
    public int intervalSteps() { return Math.round(beta / dt); }
}
