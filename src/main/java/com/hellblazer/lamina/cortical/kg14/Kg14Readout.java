// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import java.util.Arrays;

/**
 * Eq 11's selection (p. 012), learning off: a list's winner is the chunk with the largest c at the end of the
 * first step whose end has some {@code c > 0.2}; no crossing by {@link Kg14Params#T_END} is no winner. This is
 * the probe's {@code simulate_euler} readout. An exact tie for the largest c goes to the lowest chunk index, as
 * {@code np.argmax} does. Lists run as members of one batch, each from rest.
 */
public final class Kg14Readout {

    /**
     * One list's selection.
     *
     * @param winner chunk index, or -1 for none
     * @param step   steps taken when it crossed (its time is {@code step * dt}), or the horizon if none
     */
    public record Pick(int winner, int step) {}

    /**
     * Called around each step: {@link #before} with the state the step reads, {@link #after} with the state it
     * wrote and the circuit's phase-A sums of the state it read. {@code winner[b]} is -1 for a member still
     * open during this step; the array is the readout's own and is not to be written.
     */
    public interface StepObserver {
        StepObserver NONE = new StepObserver() {};

        default void before(int step) {}

        default void after(int step, int[] winner) {}
    }

    private Kg14Readout() {}

    /** Present {@code lists[b]} to member b (lists.length at most the batch) from rest and read each winner. */
    public static Pick[] select(Kg14Circuit circuit, int[][] lists, double dt) {
        return select(circuit, lists, dt, StepObserver.NONE);
    }

    /** {@link #select(Kg14Circuit, int[][], double)} with an observer of every step. */
    public static Pick[] select(Kg14Circuit circuit, int[][] lists, double dt, StepObserver observer) {
        int batch = circuit.batch(), n = circuit.items(), nc = circuit.chunks();
        if (lists.length > batch) {
            throw new IllegalArgumentException(lists.length + " lists for batch " + batch);
        }
        for (int b = 0; b < lists.length; b++) {
            if (lists[b] == null) {
                throw new IllegalArgumentException("list " + b + " is null");
            }
            for (int item : lists[b]) {
                if (item < 0 || item >= n) {
                    throw new IllegalArgumentException("list " + b + " item " + item + " outside [0, " + n + ")");
                }
            }
        }
        int steps = Kg14Protocol.steps(dt);
        float[] input = circuit.input();
        Arrays.fill(input, 0f);
        circuit.reset();
        int[] winner = new int[lists.length], at = new int[lists.length];
        Arrays.fill(winner, -1);
        Arrays.fill(at, steps);
        int open = lists.length;
        float[] c;
        for (int s = 0; s < steps && open > 0; s++) {
            for (int b = 0; b < lists.length; b++) {
                if (winner[b] < 0) {
                    Kg14Protocol.write(lists[b], s, dt, input, n, b, batch);
                }
            }
            observer.before(s);
            circuit.step((float) dt);
            observer.after(s, winner);
            c = circuit.upper().state();
            for (int b = 0; b < lists.length; b++) {
                if (winner[b] >= 0) {
                    continue;
                }
                int arg = 0;
                float max = c[b];
                for (int j = 1; j < nc; j++) {
                    float v = c[j * batch + b];
                    if (v > max) {
                        max = v;
                        arg = j;
                    }
                }
                if (max > Kg14Params.THRESHOLD) {
                    winner[b] = arg;
                    at[b] = s + 1;
                    open--;
                }
            }
        }
        Pick[] out = new Pick[lists.length];
        for (int b = 0; b < lists.length; b++) {
            out[b] = new Pick(winner[b], at[b]);
        }
        return out;
    }
}
