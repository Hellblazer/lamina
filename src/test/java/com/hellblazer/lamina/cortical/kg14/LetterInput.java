// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.match.ListInput;

import java.util.Arrays;

/**
 * KG14's input cells driven by letters. One counter and winner-take-all field per letter, the position gradient shift of STORE 3 (Bradski, Carpenter
 * and Grossberg 1994, eqs 27 to 32, Table 2 p. 477), picks the cell of that letter's occurrence, and cell {@code letter + letters * r} gets the
 * letter's eq 1 pulse while the field's cell r is above the paper's output threshold T.
 *
 * <p>Off print: the count makes its whole step when the letter starts, where eqs 27 to 29 ramp it over the first .1 of the letter and the first repeat
 * then goes to the old cell (docs/research/corpus/build-order.md). Engineered: the field gates the pulse, where eq 25 passes on
 * [w - T]+, because KG14's eqs 2 and 3 need an input total of 1 during an item; and the clock, set so that a KG14 pulse (.75) lasts the printed 25 units.
 */
final class LetterInput implements ListInput {

    static final double C = 10, D = .01, E = 8, F = 40, T = .5; // Table 2 p. 477
    static final double COUNT = .1, ETA_PLUS = .05, ETA_MINUS = .1; // Table 2 p. 477: one letter's count, and the slopes of the two gradients
    static final double UNITS = 25 / (double) Kg14Params.ALPHA; // Table 2 p. 477: a letter lasts 25; engineering: the clock
    static final double MAX_STEP = .0005; // engineering: at .002 a two-cell field sends a high pulse after a lower one at half length to the old cell; at .0005 it does not

    private final int letters, occurrences;
    private final double[][] w;
    private final double[] count;
    private final boolean[] on;
    private final float[] pulse;
    private float stretch = 1f;
    private float[] amplitude;

    LetterInput(int letters, int occurrences) {
        this.letters = letters;
        this.occurrences = occurrences;
        this.pulse = new float[letters];
        this.w = new double[letters][occurrences];
        this.count = new double[letters];
        this.on = new boolean[letters];
    }

    /**
     * How the next lists are shown: every pulse and gap lasts {@code stretch} times its training length, and the k-th pulse has height {@code amplitude[k]} (null: all 1).
     * The counter's clock does not change with it.
     */
    LetterInput shown(float stretch, float[] amplitude) {
        this.stretch = stretch;
        this.amplitude = amplitude;
        return this;
    }

    private long steps(double units, double dt) {
        return Math.round(units * stretch / dt);
    }

    @Override
    public int lastPulseEnd(int[] list, double dt) {
        return Math.toIntExact((list.length - 1) * steps((double) Kg14Params.ALPHA + Kg14Params.BETA, dt) + steps(Kg14Params.ALPHA, dt));
    }

    @Override
    public void reset() {
        for (double[] cell : w) {
            Arrays.fill(cell, 0);
        }
        Arrays.fill(count, 0);
        Arrays.fill(on, false);
    }

    @Override
    public void write(int[] list, long step, double dt, float[] input) {
        long period = steps((double) Kg14Params.ALPHA + Kg14Params.BETA, dt);
        int k = Math.toIntExact(step / period);
        Arrays.fill(pulse, 0f);
        if (k < list.length && step % period < steps(Kg14Params.ALPHA, dt)) { // Kg14Protocol's pulses when stretch is 1
            pulse[list[k]] = amplitude == null ? 1f : amplitude[k];
        }
        int substeps = (int) Math.ceil(dt * UNITS / MAX_STEP);
        double h = dt * UNITS / substeps;
        for (int q = 0; q < letters; q++) {
            boolean now = pulse[q] > 0;
            if (now && !on[q]) {
                count[q] += COUNT;
            }
            on[q] = now;
            for (int s = 0; s < substeps; s++) {
                step(w[q], pulse[q], count[q], h);
            }
            for (int r = 0; r < occurrences; r++) {
                input[q + letters * r] = w[q][r] > T ? pulse[q] : 0f;
            }
        }
    }

    /** One Euler step of eq 32, with the gradients of eqs 30 and 31. */
    private static void step(double[] w, double input, double count, double h) {
        double total = 0;
        for (double v : w) {
            total += F * v * v;
        }
        for (int r = 0; r < w.length; r++) {
            double f = F * w[r] * w[r], up = Math.max(input - ETA_PLUS * (r + 1), 0), down = E * Math.max(count - ETA_MINUS * (r + 1), 0);
            w[r] += h * C * (-D * w[r] + (input - w[r]) * (f + up) - w[r] * (total - f + down));
        }
    }
}
