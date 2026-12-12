// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import com.hellblazer.lamina.cortical.kg14.Kg14Circuit;
import com.hellblazer.lamina.cortical.kg14.Kg14Description;
import com.hellblazer.lamina.cortical.kg14.Kg14Params;
import com.hellblazer.lamina.cortical.kg14.Kg14Selection;
import com.hellblazer.lamina.cortical.kernel.Kernels;

import java.util.Arrays;
import java.util.SplittableRandom;

/**
 * Cued recall of a stored list (lamina-qio): KG14's field runs with the item working memory empty; one of its chunk cells is cued, its
 * activity {@code c_j} through LIST PARSE's {@code f1} (eq 4) drives eq 3's term {@code Σ_j f1(c_j) M_ji} into layer 6 with the rows of
 * {@link ListStore}, and the motor circuit ({@link ListParsePerformanceCircuit}, unchanged) performs what layer 6 holds. The cell that learned
 * a row is the cell that reads it: rows are indexed by KG14 chunk, and nothing in recall maps an item set to a cell.
 *
 * <p>KG14's field is the circuit's own ({@link Kg14Circuit}, the learner's frozen weights, the printed masking pool); it receives no item
 * input, so its chunk cells are driven by the cue and by their own eq 6 terms only. LIST PARSE's storage side is the item layers 4 and 6
 * (eqs 2 and 3) and its chunk layer is not used: the performance circuit is built over one inert cell and no top-down term, and eq 3's
 * term is added to layer 6 here, by operator splitting at the step: {@code Y_i += dt (1 - Y_i) Σ_j f1(c_j) M_ji}, the term's place in eq 3's
 * shunting drive. Layer 6 does not feed KG14's field back (the print's bottom-up filter from layer 6 to the chunks is not used here), so the
 * field's trajectory depends on the cue alone; several readouts of one field's trajectory (M and M = 0; the two noise readings) share one run
 * of it. That open loop is a premise of every record of the bar, and {@code ListStoreTest#theFieldDoesNotDependOnLayer6} fails if layer 6
 * reaches the field by any route. Closing the loop is lamina-uii (docs/research/cortical-stack/ROADMAP.md, item 3), and the bar has to be rerun
 * when it is closed.
 *
 * <p>The cue is an external excitatory input {@code I} to the cell's eq 6, inside the factor {@code (1 - c)} with the bottom-up and
 * self-excitation drives: {@code 4 dc_J/dt += (1 - c_J) I}, added by operator splitting before the circuit steps. It is written to the
 * module's current state array each step: the module ping-pongs two arrays, and an array held across steps receives the cue on alternate
 * steps only. The cue is held for {@code cueUnits} and then released; the volition signal V_m rises at {@code volitionOn} and is held
 * through the run, because releasing it reopens the gate and layer 6 reloads F (a second performance, review finding 6). The interface
 * noise of A.2 (zero-mean Gaussian, one draw per item) enters five time units after V_m rises, the print's timing, as in the performance
 * harness.
 *
 * @param cueGain       the cue input {@code I}, in the units of eq 6's drives
 * @param cueUnits      time units the cue is held, from 0
 * @param volitionOn    time at which V_m rises
 * @param runUnits      length of the run after V_m rises
 * @param noiseSd       standard deviation of the interface noise, 0 for none
 * @param stepsPerUnit  Euler steps per time unit
 * @param motor         the motor constants
 * @param params        the item layers' constants (eqs 2 and 3) and f1's half-activation point
 */
public record ListRecall(float cueGain, float cueUnits, float volitionOn, float runUnits, float noiseSd, int stepsPerUnit,
                         MotorParams motor, ListParseParams params) {

    /** The printed interface noise standard deviation (A.2, the performance harness). */
    public static final float NOISE_SD = 0.015f; // engineering: the interface noise of A.2 (Sections 5.1 to 5.2), as the performance harness uses it
    /** Units after V_m rises at which the noise enters (A.2: five time units after the cue). */
    public static final int NOISE_DELAY = 5; // engineering: A.2's five time units after the cue, as the performance harness
    private static final int CAPACITY = 40; // engineering: performances kept per cue, far above the 5 of a list

    /**
     * One reading of the field's trajectory: a matrix M {@code [chunk][item]} (the rows of {@link ListStore#rows}) and whether the interface
     * noise is on from step 0 ({@code held}, the harsher reading) instead of five units after V_m.
     */
    public record Readout(float[] m, boolean noiseHeld) {}

    /** The defaults the capability study declared: cue held 15 units, V_m at 10, 12 units per item plus 40 of run. */
    public static ListRecall standard(MotorParams motor) {
        return new ListRecall(CUE, 15f, 10f, 0f, NOISE_SD, 2000, motor, ListParseParams.published()); // engineering: the declared configuration, docs/list-store-recall/README.md
    }

    /** The cue input of the declared configuration: inside the plateau of the calibration sweep (1e-5 to 100 replay every list), docs/list-store-recall/README.md. */
    public static final float CUE = 1f; // engineering: the declared cue, 5 decades above the lower edge of the plateau, docs/list-store-recall/README.md

    public ListRecall withNoise(float sd) { return new ListRecall(cueGain, cueUnits, volitionOn, runUnits, sd, stepsPerUnit, motor, params); }

    public ListRecall withCue(float gain, float units) { return new ListRecall(gain, units, volitionOn, runUnits, noiseSd, stepsPerUnit, motor, params); }

    public ListRecall withParams(ListParseParams p) { return new ListRecall(cueGain, cueUnits, volitionOn, runUnits, noiseSd, stepsPerUnit, motor, p); }

    public ListRecall withSteps(int spu) { return new ListRecall(cueGain, cueUnits, volitionOn, runUnits, noiseSd, spu, motor, params); }

    /**
     * Cue KG14 chunk {@code chunks[b]} in member b of a batch, working memory empty, and return per readout the items each member performed,
     * in order: {@code [readout][member][performed]}.
     *
     * @param field    the learner's frozen field (its weights do not enter: no item is presented)
     * @param seed     the noise stream; member b draws its item noise from {@code seed + b}
     */
    public int[][][] run(Kg14Description field, int[] chunks, Readout[] readouts, long seed) {
        return run(field, chunks, readouts, seed, null);
    }

    /**
     * The field's trajectory as {@link #run} drives it, kept for the open-loop guard ({@code ListStoreTest#theFieldDoesNotDependOnLayer6}): per
     * member, the cued cell's {@code c} and the sum of {@code c} over every chunk, at the state before each step (after the cue is written).
     * Allocated by {@code run} when one is passed; {@code run} writes it and reads nothing back.
     */
    static final class FieldTrace {
        float[][] cued, sum;
    }

    /** {@link #run} that also records the field's trajectory into {@code trace} when it is not null (off in every study; the allocation test runs it null). */
    int[][][] run(Kg14Description field, int[] chunks, Readout[] readouts, long seed, FieldTrace trace) {
        int batch = chunks.length, n = field.items(), nc = field.chunkCount(), nr = readouts.length;
        var kg = new Kg14Circuit(field, batch, Kg14Selection.PRINTED);
        kg.reset();
        int[] all = new int[n];
        Arrays.setAll(all, i -> i);
        var d = ListParseDescription.of(n, new int[][] {all}, params.withTopDown(false)); // one inert cell, no top-down term: eq 3's term is added below
        var pcs = new ListParsePerformanceCircuit[nr];
        for (int r = 0; r < nr; r++) {
            pcs[r] = new ListParsePerformanceCircuit(d, motor, batch, CAPACITY);
            pcs[r].reset();
            if (readouts[r].m().length != nc * n) {
                throw new IllegalArgumentException("readout " + r + " has " + readouts[r].m().length + " weights, not " + nc * n);
            }
        }
        float dt = 1f / stepsPerUnit;
        float h3 = params.f1Cube();
        float cue = cueGain / Kg14Params.TIME_SCALE; // 4 dc/dt = ... + (1 - c) I
        float total = volitionOn + (runUnits > 0 ? runUnits : 12f * 5 + 40f); // engineering: a list of 5 performs in about 8 units per item; 12 per item and 40 more is a wide margin
        long end = Math.round((double) total * stepsPerUnit), cueEnd = Math.round((double) cueUnits * stepsPerUnit); // times are double; the step state is float
        long von = Math.round((double) volitionOn * stepsPerUnit), noiseOn = von + (long) NOISE_DELAY * stepsPerUnit;
        float[][] noise = new float[batch][n];
        if (noiseSd > 0f) {
            for (int b = 0; b < batch; b++) {
                var rng = new SplittableRandom(seed + b);
                for (int i = 0; i < n; i++) {
                    noise[b][i] = noiseSd * (float) gaussian(rng);
                }
            }
        }
        if (trace != null) {
            trace.cued = new float[batch][(int) end];
            trace.sum = new float[batch][(int) end];
        }
        int[][] act = new int[batch][nc];
        float[][] f1 = new float[batch][nc]; // every buffer of the step is allocated here, before the loop
        int[] actCount = new int[batch];
        int yAt = n * batch; // Y follows X in the lower slab: [variable][cell][batch]
        for (long s = 0; s < end; s++) {
            float[] c = kg.upper().state(); // [chunk][batch]; re-read each step, the module may swap its buffers
            if (s < cueEnd) {
                for (int b = 0; b < batch; b++) {
                    int at = chunks[b] * batch + b;
                    c[at] += dt * cue * (1f - c[at]);
                }
            }
            if (trace != null) {
                for (int b = 0; b < batch; b++) {
                    float sumC = 0f;
                    for (int j = 0; j < nc; j++) {
                        sumC += c[j * batch + b];
                    }
                    trace.cued[b][(int) s] = c[chunks[b] * batch + b];
                    trace.sum[b][(int) s] = sumC;
                }
            }
            for (int b = 0; b < batch; b++) {
                int k = 0;
                for (int j = 0; j < nc; j++) {
                    float cj = c[j * batch + b];
                    if (cj > 0f) { // f1 acts on [c]+
                        act[b][k] = j; // the kit's Hill in float; h3 = 1e-18 is a normal float, and c^3 underflows only where f1 is below 1e-20
                        f1[b][k++] = Kernels.hill(cj, 3, h3); // eq 4 p. 096: C^3 / (1e-6^3 + C^3)
                    }
                }
                actCount[b] = k;
            }
            for (int r = 0; r < nr; r++) {
                var pc = pcs[r];
                float[] m = readouts[r].m();
                float[] y = pc.storage().lower().state();
                Arrays.fill(pc.input(), 0f);
                for (int b = 0; b < batch; b++) {
                    pc.setVolition(b, s >= von ? 1f : 0f);
                    if (noiseSd > 0f && s == (readouts[r].noiseHeld() ? 0L : noiseOn)) {
                        for (int i = 0; i < n; i++) {
                            pc.setNoise(i, b, noise[b][i]);
                        }
                    }
                    for (int i = 0; i < n; i++) { // eq 3's drive Σ_j f1(c_j) M_ji, in its place in the shunting drive (1 - Y) (...)
                        float td = 0f;
                        for (int q = 0; q < actCount[b]; q++) {
                            td += f1[b][q] * m[act[b][q] * n + i];
                        }
                        int at = yAt + i * batch + b;
                        y[at] += dt * (1f - y[at]) * td;
                    }
                }
            }
            kg.step(dt);
            for (int r = 0; r < nr; r++) {
                pcs[r].step(dt);
            }
        }
        int[][][] out = new int[nr][batch][];
        for (int r = 0; r < nr; r++) {
            for (int b = 0; b < batch; b++) {
                int k = Math.min(pcs[r].selections(b), CAPACITY);
                out[r][b] = new int[k];
                for (int q = 0; q < k; q++) {
                    out[r][b][q] = pcs[r].selectedItem(b, q);
                }
            }
        }
        return out;
    }

    /**
     * The f1 (eq 4) of each cued chunk cell over {@code units} time units, as {@link #run} drives it: KG14's field with no item input, member b's
     * chunk {@code chunks[b]} cued as in {@code run}. {@code [member][step]}, f1 of {@code c} at the state before each step, 0 where {@code c <= 0}.
     * The feed of eq 3's term for the study of the term during learning ({@link ListStore#learnTopDown}); {@code run} is not changed.
     */
    public float[][] cuedF1(Kg14Description field, int[] chunks, float units) {
        int batch = chunks.length;
        var kg = new Kg14Circuit(field, batch, Kg14Selection.PRINTED);
        kg.reset();
        float dt = 1f / stepsPerUnit, h3 = params.f1Cube(), cue = cueGain / Kg14Params.TIME_SCALE;
        long end = Math.round((double) units * stepsPerUnit), cueEnd = Math.round((double) cueUnits * stepsPerUnit);
        float[][] out = new float[batch][(int) end];
        for (long s = 0; s < end; s++) {
            float[] c = kg.upper().state();
            if (s < cueEnd) {
                for (int b = 0; b < batch; b++) {
                    int at = chunks[b] * batch + b;
                    c[at] += dt * cue * (1f - c[at]);
                }
            }
            for (int b = 0; b < batch; b++) {
                float cj = c[chunks[b] * batch + b];
                out[b][(int) s] = cj > 0f ? Kernels.hill(cj, 3, h3) : 0f; // eq 4 p. 096, as run() reads it
            }
            kg.step(dt);
        }
        return out;
    }

    private static double gaussian(SplittableRandom r) {
        double u1 = 1 - r.nextDouble(), u2 = r.nextDouble();
        return Math.sqrt(-2 * Math.log(u1)) * Math.cos(2 * Math.PI * u2); // engineering: Box-Muller
    }
}
