// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse.recallspike;

import com.hellblazer.lamina.cortical.kernel.Kernels;
import com.hellblazer.lamina.cortical.kg14.Kg14Circuit;
import com.hellblazer.lamina.cortical.kg14.Kg14Description;
import com.hellblazer.lamina.cortical.kg14.Kg14Params;
import com.hellblazer.lamina.cortical.kg14.Kg14Selection;
import com.hellblazer.lamina.cortical.listparse.ListParseDescription;
import com.hellblazer.lamina.cortical.listparse.ListParsePerformanceCircuit;
import com.hellblazer.lamina.cortical.listparse.ListRecall;
import com.hellblazer.lamina.stats.SeedStreams;

import java.util.Arrays;
import java.util.SplittableRandom;

/**
 * lamina-qio, RDR-102 critical assumptions 7 and 8 (spike code, test scope): {@link ListRecall#run} copied with two levers, so the shipped
 * recall stays bit-identical. {@link Drive#SPLIT} with {@link CueForm#SHUNT} is the shipped recall step for step
 * ({@code RecallSpikeTest#theBaselineIsTheShippedRecall} compares the performed sequences with {@code ListRecall.run}).
 *
 * <p>{@link Drive#FUSED} puts eq 3's read-back term into the same explicit Euler step as the rest of layer 6's drive: the term is computed from
 * the state at the start of the step and added to the state the step produces, {@code Y' = Y + dt f(Y) + dt (1 - Y) Σ f1 M}, where
 * {@code SPLIT} adds it before the step, {@code Y1 = Y + dt (1 - Y) Σ f1 M; Y' = Y1 + dt f(Y1)}. The two differ by the cross term, order dt^2.
 *
 * <p>The cue forms: {@code SHUNT} is the shipped {@code 4 dc/dt += (1 - c) I}; {@code ADDITIVE} is {@code 4 dc/dt += I}; {@code SURROUND}
 * delivers the cue the way an item's drive reaches eq 6, on-centre to the cued chunk ({@code (1 - c) I}) and through the feedforward
 * off-surround to every other chunk: {@code 4 dc_K/dt -= E (c_K + F) L I}, with E, F, L from the field's {@link Kg14Params}.
 */
final class SpikeRecall {

    enum Drive { SPLIT, FUSED }

    enum CueForm { SHUNT, ADDITIVE, SURROUND }

    /** {@code performed[readout][member][item]}; {@code y[readout][member]} is layer 6 at {@code sampleEvery}-step marks, {@code [sample * items + item]}. */
    record Result(int[][][] performed, float[][][] y, int samples, float[] cuedMax, float[] otherMin) {}

    private static final int CAPACITY = 40; // engineering: as ListRecall

    private SpikeRecall() {}

    static Result run(ListRecall r, Kg14Description field, int[] chunks, ListRecall.Readout[] readouts, long seed, Drive drive, CueForm form, int sampleEvery) {
        int batch = chunks.length, n = field.items(), nc = field.chunkCount(), nr = readouts.length;
        var kg = new Kg14Circuit(field, batch, Kg14Selection.PRINTED);
        kg.reset();
        int[] all = new int[n];
        Arrays.setAll(all, i -> i);
        var d = ListParseDescription.of(n, new int[][] {all}, r.params().withTopDown(false));
        var pcs = new ListParsePerformanceCircuit[nr];
        for (int q = 0; q < nr; q++) {
            pcs[q] = new ListParsePerformanceCircuit(d, r.motor(), batch, CAPACITY);
            pcs[q].reset();
            if (readouts[q].m().length != nc * n) {
                throw new IllegalArgumentException("readout " + q + " has " + readouts[q].m().length + " weights, not " + nc * n);
            }
        }
        int spu = r.stepsPerUnit();
        float dt = 1f / spu;
        float h3 = r.params().f1Cube();
        float cue = r.cueGain() / Kg14Params.TIME_SCALE; // 4 dc/dt = ... + I
        Kg14Params kp = field.params();
        float surround = kp.e() * kp.l() * r.cueGain() / Kg14Params.TIME_SCALE; // engineering: E L I / 4 of the off-surround form, per (c + F)
        float total = r.volitionOn() + (r.runUnits() > 0 ? r.runUnits() : 12f * 5 + 40f); // engineering: as ListRecall
        long end = Math.round((double) total * spu), cueEnd = Math.round((double) r.cueUnits() * spu);
        long von = Math.round((double) r.volitionOn() * spu), noiseOn = von + (long) ListRecall.NOISE_DELAY * spu;
        float[][] noise = noise(seed, batch, n, r.noiseSd());
        int samples = (int) ((end + sampleEvery - 1) / sampleEvery);
        float[][][] y = new float[nr][batch][samples * n];
        int[][] act = new int[batch][nc];
        float[][] f1 = new float[batch][nc];
        int[] actCount = new int[batch];
        float[] yPrev = new float[n * batch], td = new float[n * batch];
        int yAt = n * batch;
        float[] cuedMax = new float[batch], otherMin = new float[batch]; // the largest c of the cued cell and the smallest c of any other cell, over the run (diagnostic: the forms act on c)
        Arrays.fill(cuedMax, -Float.MAX_VALUE);
        Arrays.fill(otherMin, Float.MAX_VALUE);
        for (long s = 0; s < end; s++) {
            float[] c = kg.upper().state();
            if (s < cueEnd) {
                for (int b = 0; b < batch; b++) {
                    int at = chunks[b] * batch + b;
                    switch (form) {
                        case SHUNT -> c[at] += dt * cue * (1f - c[at]);
                        case ADDITIVE -> c[at] += dt * cue;
                        case SURROUND -> {
                            for (int j = 0; j < nc; j++) {
                                int q = j * batch + b;
                                c[q] += j == chunks[b] ? dt * cue * (1f - c[q]) : -dt * surround * (c[q] + kp.f());
                            }
                        }
                    }
                }
            }
            for (int b = 0; b < batch; b++) {
                int k = 0;
                for (int j = 0; j < nc; j++) {
                    float cj = c[j * batch + b];
                    if (j == chunks[b]) {
                        cuedMax[b] = Math.max(cuedMax[b], cj);
                    } else {
                        otherMin[b] = Math.min(otherMin[b], cj);
                    }
                    if (cj > 0f) {
                        act[b][k] = j;
                        f1[b][k++] = Kernels.hill(cj, 3, h3);
                    }
                }
                actCount[b] = k;
            }
            boolean sample = s % sampleEvery == 0;
            for (int q = 0; q < nr; q++) {
                var pc = pcs[q];
                float[] m = readouts[q].m();
                float[] ys = pc.storage().lower().state();
                if (sample) {
                    int at = (int) (s / sampleEvery) * n;
                    for (int b = 0; b < batch; b++) {
                        for (int i = 0; i < n; i++) {
                            y[q][b][at + i] = ys[yAt + i * batch + b];
                        }
                    }
                }
                Arrays.fill(pc.input(), 0f);
                for (int b = 0; b < batch; b++) {
                    pc.setVolition(b, s >= von ? 1f : 0f);
                    if (r.noiseSd() > 0f && s == (readouts[q].noiseHeld() ? 0L : noiseOn)) {
                        for (int i = 0; i < n; i++) {
                            pc.setNoise(i, b, noise[b][i]);
                        }
                    }
                    for (int i = 0; i < n; i++) {
                        float t = 0f;
                        for (int p = 0; p < actCount[b]; p++) {
                            t += f1[b][p] * m[act[b][p] * n + i];
                        }
                        int at = yAt + i * batch + b;
                        if (drive == Drive.SPLIT) {
                            ys[at] += dt * (1f - ys[at]) * t;
                        } else {
                            yPrev[i * batch + b] = ys[at];
                            td[i * batch + b] = t;
                        }
                    }
                }
                if (drive == Drive.FUSED) {
                    // the step below reads and writes layer 6 without the term; the term joins the state the step produces
                    pcs[q].step(dt);
                    float[] after = pcs[q].storage().lower().state();
                    for (int i = 0; i < n; i++) {
                        for (int b = 0; b < batch; b++) {
                            int k = i * batch + b;
                            after[yAt + k] += dt * (1f - yPrev[k]) * td[k];
                        }
                    }
                }
            }
            kg.step(dt);
            if (drive == Drive.SPLIT) {
                for (int q = 0; q < nr; q++) {
                    pcs[q].step(dt);
                }
            }
        }
        int[][][] out = new int[nr][batch][];
        for (int q = 0; q < nr; q++) {
            for (int b = 0; b < batch; b++) {
                int k = Math.min(pcs[q].selections(b), CAPACITY);
                out[q][b] = new int[k];
                for (int p = 0; p < k; p++) {
                    out[q][b][p] = pcs[q].selectedItem(b, p);
                }
            }
        }
        return new Result(out, y, samples, cuedMax, otherMin);
    }

    /** The held noise of each member, [member][item]; all zero when {@code sd} is not positive. */
    static float[][] noise(long seed, int batch, int n, float sd) {
        float[][] noise = new float[batch][n];
        if (sd > 0f) {
            for (int b = 0; b < batch; b++) {
                var rng = new SplittableRandom(SeedStreams.consecutiveSeed(seed, b));
                for (int i = 0; i < n; i++) {
                    noise[b][i] = sd * (float) gaussian(rng);
                }
            }
        }
        return noise;
    }

    private static double gaussian(SplittableRandom r) {
        double u1 = 1 - r.nextDouble(), u2 = r.nextDouble();
        return Math.sqrt(-2 * Math.log(u1)) * Math.cos(2 * Math.PI * u2); // engineering: Box-Muller, as ListRecall
    }
}
