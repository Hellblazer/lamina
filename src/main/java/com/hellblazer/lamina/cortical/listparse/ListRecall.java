// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import java.util.SplittableRandom;

/**
 * Cued recall of a stored list (lamina-qio): a chunk cell is cued with the item working memory empty, its learned row of M reads the
 * list back into layer 6 through eq 3's {@code Σ_j f1(C_j) M_ji}, and the motor circuit ({@link ListParsePerformanceCircuit}, unchanged)
 * performs what layer 6 holds.
 *
 * <p>The cue is an external excitatory input {@code I} to the chunk's shunting equation, {@code dC_j/dt += I (1 - C_j)}, added at the step
 * by operator splitting before the circuit steps (the eq 5 rate has no input slot of its own; the cell's own terms are the circuit's). It is
 * written to the module's current state array each step: the module ping-pongs two arrays, and an array held across steps receives the cue on
 * alternate steps only. Its amplitude is set against the cell's masking: {@code I = cueGain * 2 m_J}, {@code m_J} the cell's own masking weight
 * {@code J (1 + J) / Σ_k K (1 + K∧J)} (eq 5). Below about {@code .75 * 2 m_J} the cell stays under f1's knee and nothing is read back; from there to
 * four times that every list of the capability study was replayed (docs/list-store-recall/README.md). The cue is held for {@code cueUnits} and then
 * released; the volition signal V_m rises at {@code volitionOn} and is held through the run, because releasing it reopens the gate and layer 6
 * reloads F (a second performance, review finding 6). The interface noise of A.2 (zero-mean Gaussian, one draw per item) enters five time units after
 * V_m rises, the print's timing, as in the performance harness.
 *
 * @param cueGain       cue amplitude in units of {@code 2 m_J}
 * @param cueUnits      time units the cue is held, from 0
 * @param volitionOn    time at which V_m rises
 * @param runUnits      length of the run after V_m rises
 * @param noiseSd       standard deviation of the interface noise, 0 for none
 * @param noiseHeld     the noise is on from step 0 (the performance study's {@code held} reading, the harsher one) instead of five units after V_m
 * @param stepsPerUnit  Euler steps per time unit
 * @param motor         the motor constants
 */
public record ListRecall(float cueGain, float cueUnits, float volitionOn, float runUnits, float noiseSd, boolean noiseHeld,
                         int stepsPerUnit, MotorParams motor) {

    /** The printed interface noise standard deviation (A.2, the performance harness). */
    public static final float NOISE_SD = 0.015f; // engineering: the interface noise of A.2 (Sections 5.1 to 5.2), as the performance harness uses it
    /** Units after V_m rises at which the noise enters (A.2: five time units after the cue). */
    public static final int NOISE_DELAY = 5; // engineering: A.2's five time units after the cue, as the performance harness
    private static final int CAPACITY = 40; // engineering: performances kept per cue, far above the 5 of a list

    /** The defaults the capability study declared: cue 2 x 2 m_J held 15 units, V_m at 10, 12 units per item plus 40 of run. */
    public static ListRecall standard(MotorParams motor) {
        return new ListRecall(2f, 15f, 10f, 0f, NOISE_SD, false, 2000, motor); // engineering: the declared configuration, docs/list-store-recall/README.md
    }

    public ListRecall withNoise(float sd) { return new ListRecall(cueGain, cueUnits, volitionOn, runUnits, sd, noiseHeld, stepsPerUnit, motor); }

    public ListRecall withHeldNoise(boolean held) { return new ListRecall(cueGain, cueUnits, volitionOn, runUnits, noiseSd, held, stepsPerUnit, motor); }

    public ListRecall withCue(float gain, float units) { return new ListRecall(gain, units, volitionOn, runUnits, noiseSd, noiseHeld, stepsPerUnit, motor); }

    public ListRecall withSteps(int spu) { return new ListRecall(cueGain, cueUnits, volitionOn, runUnits, noiseSd, noiseHeld, spu, motor); }

    /** A cell's own masking weight {@code m_J} (self term of eq 5's masking). */
    public static double ownMasking(ListParseDescription d, int cell) {
        int size = d.chunkSize(cell);
        return (double) size * (1 + size) / d.maskingDenominator(cell);
    }

    /**
     * Cue cell {@code cells[b]} in member b of a batch, working memory empty, and return the items each member performed, in order.
     *
     * @param seed the noise stream; member b draws its item noise from {@code seed + b}
     */
    public int[][] run(ListParseDescription d, int[] cells, long seed) {
        int batch = cells.length, n = d.items();
        var pc = new ListParsePerformanceCircuit(d, motor, batch, CAPACITY);
        pc.reset();
        float dt = 1f / stepsPerUnit;
        int longest = 0;
        for (int c : cells) {
            longest = Math.max(longest, d.chunkSize(c));
        }
        float total = volitionOn + (runUnits > 0 ? runUnits : 12f * longest + 40f); // engineering: a list of L performs in about 8 units per item; 12 per item and 40 more is a wide margin
        long end = Math.round(total * stepsPerUnit), cueEnd = Math.round(cueUnits * stepsPerUnit);
        long von = Math.round(volitionOn * stepsPerUnit), noiseAt = noiseHeld ? 0L : von + (long) NOISE_DELAY * stepsPerUnit;
        float[] amp = new float[batch];
        for (int b = 0; b < batch; b++) {
            amp[b] = (float) (cueGain * 2 * ownMasking(d, cells[b])); // eq 5 p. 097: the 2 of 2 m_J
        }
        float[][] noise = new float[batch][n];
        if (noiseSd > 0f) {
            for (int b = 0; b < batch; b++) {
                var rng = new SplittableRandom(seed + b);
                for (int i = 0; i < n; i++) {
                    noise[b][i] = noiseSd * (float) gaussian(rng);
                }
            }
        }
        for (long s = 0; s < end; s++) {
            java.util.Arrays.fill(pc.input(), 0f);
            for (int b = 0; b < batch; b++) {
                pc.setVolition(b, s >= von ? 1f : 0f);
                if (noiseSd > 0f && s == noiseAt) {
                    for (int i = 0; i < n; i++) {
                        pc.setNoise(i, b, noise[b][i]);
                    }
                }
                if (s < cueEnd) {
                    float[] up = pc.storage().upper().state(); // [cell][batch]; re-read each step, the module may swap its buffers
                    int at = cells[b] * batch + b;
                    float c = up[at];
                    up[at] = c + dt * amp[b] * (1f - c); // I (1 - C_j), by splitting
                }
            }
            pc.step(dt);
        }
        int[][] out = new int[batch][];
        for (int b = 0; b < batch; b++) {
            int k = Math.min(pc.selections(b), CAPACITY);
            out[b] = new int[k];
            for (int q = 0; q < k; q++) {
                out[b][q] = pc.selectedItem(b, q);
            }
        }
        return out;
    }

    private static double gaussian(SplittableRandom r) {
        double u1 = 1 - r.nextDouble(), u2 = r.nextDouble();
        return Math.sqrt(-2 * Math.log(u1)) * Math.cos(2 * Math.PI * u2); // engineering: Box-Muller
    }
}
