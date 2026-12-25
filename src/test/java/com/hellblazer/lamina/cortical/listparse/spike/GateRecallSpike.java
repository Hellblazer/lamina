// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse.spike;

import com.hellblazer.lamina.cortical.kg14.Kg14Circuit;
import com.hellblazer.lamina.cortical.kg14.Kg14Description;
import com.hellblazer.lamina.cortical.kg14.Kg14Params;
import com.hellblazer.lamina.cortical.kg14.Kg14Selection;
import com.hellblazer.lamina.cortical.kg14.ListRecallStudy;
import com.hellblazer.lamina.cortical.kernel.Kernels;
import com.hellblazer.lamina.cortical.listparse.ListParseDescription;
import com.hellblazer.lamina.cortical.listparse.ListParseParams;
import com.hellblazer.lamina.cortical.listparse.ListParsePerformanceCircuit;
import com.hellblazer.lamina.cortical.listparse.ListRecall;
import com.hellblazer.lamina.cortical.listparse.ListStore;
import com.hellblazer.lamina.cortical.listparse.MotorParams;
import com.hellblazer.lamina.stats.SeedStreams;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.SplittableRandom;

/**
 * Spike A for RDR-103 (lamina-uii), Critical Assumption 7: a per-chunk habituative gate of GM00's eq A5 form, with KG14's constants, in the
 * recall read-back of {@link ListRecall}. This is a copy of {@code ListRecall.run} with the gate added by operator splitting; nothing in
 * {@code src/main} changes. With the gate off ({@link Mode#CONTROL}) the copy must give the sequences {@code ListRecall.run} gives, and the
 * study checks that on every draw.
 *
 * <p>The gate of chunk J: {@code dz_J/dt = eps (1 - z_J) - z_J (lambda [c_J]+ + mu [c_J]+^2)}, z(0) = 1, KG14's constants
 * ({@link Kg14Params#EPS}, {@link Kg14Params#LAMBDA}, {@link Kg14Params#MU}), integrated by Euler at the recall step alongside the cue.
 * {@link Mode#READBACK}: the read-back of eq 3's term becomes {@code Y_i += dt (1 - Y_i) sum_J f1(c_J) z_J M_Ji}. {@link Mode#SELF}: the
 * self-excitation of eq 6, {@code R D |J| f(c_J)}, is multiplied by z_J (by adding {@code dt/4 (1 - c)(z - 1) R D |J| f(c)} to the state
 * after the step, from the state the step read, which is the explicit Euler of the gated term), and the read-back is ungated.
 * {@link Mode#BOTH}: both, the RDR's design.
 */
public final class GateRecallSpike {

    public enum Mode { CONTROL, READBACK, SELF, BOTH }

    private static final int CAPACITY = 40; // engineering: performances kept per cue, as ListRecall
    /** Times, in time units from 0, at which z of the cued chunk is sampled for the record. */
    static final float[] SAMPLE = {.1f, .25f, .5f, 1f, 2f, 3f, 4f, 5f, 10f, 15f, 20f};
    static final float Y_THRESHOLD = .165f; // engineering: the level Y must reach before the cue ends (RDR-102 review finding 6)

    /** What one run measured per member: the performed sequences per readout and, for readout 0 (M), the timings and z samples. */
    public record Out(int[][][] performed, float[] tz50, float[] tz01, float[] tYFirst, float[] tYAll, float[][] zAt, float[] cMax, float[][] yAtVm) {}

    private final ListRecall r;

    public GateRecallSpike(ListRecall r) {
        this.r = r;
    }

    /**
     * @param lists per member, the items of the list that member's chunk was committed to (for the time all of the list's items cross
     *              {@link #Y_THRESHOLD}); null for the unlearned-chunk control member
     */
    public Out run(Kg14Description field, int[] chunks, int[][] lists, ListRecall.Readout[] readouts, long seed, Mode mode) {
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
        }
        int spu = r.stepsPerUnit();
        float dt = 1f / spu;
        float h3 = r.params().f1Cube();
        float cue = r.cueGain() / Kg14Params.TIME_SCALE;
        float total = r.volitionOn() + (r.runUnits() > 0 ? r.runUnits() : 12f * 5 + 40f);
        long end = Math.round((double) total * spu), cueEnd = Math.round((double) r.cueUnits() * spu);
        long von = Math.round((double) r.volitionOn() * spu), noiseOn = von + (long) ListRecall.NOISE_DELAY * spu;
        float noiseSd = r.noiseSd();
        float[][] noise = noise(seed, batch, n, noiseSd);
        boolean gated = mode != Mode.CONTROL, gateRead = mode == Mode.READBACK || mode == Mode.BOTH, gateSelf = mode == Mode.SELF || mode == Mode.BOTH;
        float[] z = new float[nc * batch]; // [chunk][batch], z_J of member b
        Arrays.fill(z, 1f);
        float[] selfCoef = new float[nc];
        for (int j = 0; j < nc; j++) {
            selfCoef[j] = Kg14Params.R * Kg14Params.D * field.chunkSize(j); // eq 6 p. 10, self-excitation on p. 11: R D |J|, as Kg14Circuit builds it
        }
        float h2 = Kg14Params.F0 * Kg14Params.F0;
        int[][] act = new int[batch][nc];
        float[][] f1 = new float[batch][nc], cOld = new float[batch][nc];
        int[] actCount = new int[batch];
        int yAt = n * batch;
        // diagnostics for readout 0
        float[] tz50 = new float[batch], tz01 = new float[batch], tYFirst = new float[batch], tYAll = new float[batch], cMax = new float[batch];
        Arrays.fill(tz50, Float.NaN);
        Arrays.fill(tz01, Float.NaN);
        Arrays.fill(tYFirst, Float.NaN);
        Arrays.fill(tYAll, Float.NaN);
        float[][] zAt = new float[batch][SAMPLE.length];
        float[][] yAtVm = new float[batch][n]; // layer 6 of readout 0 at the step V_m rises: what the cue and the read-back loaded
        long[] sampleStep = new long[SAMPLE.length];
        for (int q = 0; q < SAMPLE.length; q++) {
            sampleStep[q] = Math.round((double) SAMPLE[q] * spu);
        }
        for (long s = 0; s < end; s++) {
            float[] c = kg.upper().state();
            if (s < cueEnd) {
                for (int b = 0; b < batch; b++) {
                    int at = chunks[b] * batch + b;
                    c[at] += dt * cue * (1f - c[at]);
                }
            }
            for (int b = 0; b < batch; b++) {
                int k = 0;
                for (int j = 0; j < nc; j++) {
                    float cj = c[j * batch + b];
                    if (cj > 0f) {
                        act[b][k] = j;
                        cOld[b][k] = cj;
                        f1[b][k++] = Kernels.hill(cj, 3, h3);
                    }
                }
                actCount[b] = k;
            }
            for (int q = 0; q < nr; q++) {
                var pc = pcs[q];
                float[] m = readouts[q].m();
                float[] y = pc.storage().lower().state();
                Arrays.fill(pc.input(), 0f);
                for (int b = 0; b < batch; b++) {
                    pc.setVolition(b, s >= von ? 1f : 0f);
                    if (noiseSd > 0f && s == (readouts[q].noiseHeld() ? 0L : noiseOn)) {
                        for (int i = 0; i < n; i++) {
                            pc.setNoise(i, b, noise[b][i]);
                        }
                    }
                    for (int i = 0; i < n; i++) {
                        float td = 0f;
                        for (int p = 0; p < actCount[b]; p++) {
                            float zj = gateRead ? z[act[b][p] * batch + b] : 1f;
                            td += f1[b][p] * zj * m[act[b][p] * n + i];
                        }
                        int at = yAt + i * batch + b;
                        y[at] += dt * (1f - y[at]) * td;
                    }
                }
                if (q == 0) { // timings of the read-back with the learned rows, at the state after this step's read-back
                    float tNow = (float) ((s + 1) / (double) spu);
                    if (s == von) {
                        for (int b = 0; b < batch; b++) {
                            for (int i = 0; i < n; i++) {
                                yAtVm[b][i] = y[yAt + i * batch + b];
                            }
                        }
                    }
                    for (int b = 0; b < batch; b++) {
                        if (Float.isNaN(tYFirst[b])) {
                            for (int i = 0; i < n; i++) {
                                if (y[yAt + i * batch + b] >= Y_THRESHOLD) {
                                    tYFirst[b] = tNow;
                                    break;
                                }
                            }
                        }
                        if (Float.isNaN(tYAll[b]) && lists[b] != null) {
                            boolean every = true;
                            for (int i : lists[b]) {
                                every &= y[yAt + i * batch + b] >= Y_THRESHOLD;
                            }
                            if (every) {
                                tYAll[b] = tNow;
                            }
                        }
                    }
                }
            }
            // the gate: Euler at the recall step, from the state the step reads
            if (gated) {
                for (int b = 0; b < batch; b++) {
                    for (int j = 0; j < nc; j++) {
                        int at = j * batch + b;
                        float cp = Math.max(c[at], 0f);
                        z[at] += dt * Kernels.habituativeRate(z[at], cp, Kg14Params.EPS, Kg14Params.LAMBDA, Kg14Params.MU);
                    }
                    int cued = chunks[b] * batch + b;
                    float zc = z[cued], tNow = (float) ((s + 1) / (double) spu);
                    if (Float.isNaN(tz50[b]) && zc < .5f) {
                        tz50[b] = tNow;
                    }
                    if (Float.isNaN(tz01[b]) && zc < .01f) {
                        tz01[b] = tNow;
                    }
                }
            }
            for (int b = 0; b < batch; b++) {
                cMax[b] = Math.max(cMax[b], c[chunks[b] * batch + b]);
            }
            for (int q = 0; q < SAMPLE.length; q++) {
                if (s + 1 == sampleStep[q]) {
                    for (int b = 0; b < batch; b++) {
                        zAt[b][q] = z[chunks[b] * batch + b];
                    }
                }
            }
            kg.step(dt);
            if (gateSelf) { // the gated self term: the explicit Euler of dt/4 (1 - c)(z - 1) R D |J| f(c), from the state the step read
                float[] cn = kg.upper().state();
                for (int b = 0; b < batch; b++) {
                    for (int p = 0; p < actCount[b]; p++) {
                        int j = act[b][p], at = j * batch + b;
                        float co = cOld[b][p];
                        float f = Kernels.hill(co, Kg14Params.SIGNAL_EXPONENT, h2);
                        cn[at] += dt / Kg14Params.TIME_SCALE * (1f - co) * (z[at] - 1f) * selfCoef[j] * f;
                    }
                }
            }
            for (int q = 0; q < nr; q++) {
                pcs[q].step(dt);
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
        return new Out(out, tz50, tz01, tYFirst, tYAll, zAt, cMax, yAtVm);
    }

    static long trialSeed(long drawSeed) { return SeedStreams.listRecallTrialSeed(drawSeed); }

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

    private static double gaussian(SplittableRandom rng) {
        double u1 = 1 - rng.nextDouble(), u2 = rng.nextDouble();
        return Math.sqrt(-2 * Math.log(u1)) * Math.cos(2 * Math.PI * u2); // engineering: Box-Muller, as ListRecall
    }

    // ------------------------------------------------------------------------------------------ the study

    /** Per list, per arm: exact (every committed chunk performs the list), held-noise exact, M = 0 cues that performed, and the worst timings over the list's chunks. */
    record ListRow(int seed, int list, int[] items, int chunks, boolean[] exact, boolean[] held, int[] zeroPerforming, float[][] timing, String[] yAtVm, String[] performed) {}

    record DrawResult(int seed, List<ListRow> rows, boolean[] unlearnedPerformed, boolean controlMatches, float[][][] zMean, int unsettled) {}

    static DrawResult drawResult(ListRecallStudy.Trained t, ListRecall rec, Mode[] arms) {
        int k = t.lists().length;
        var store = ListRecallStudy.learnStore(t, ListRecallStudy::window, ListParseParams.published(), null, null);
        int control = ListRecallStudy.controlChunk(t);
        int total = 0;
        for (int[] c : t.committed()) {
            total += c.length;
        }
        int[] members = new int[total + 1];
        int[][] memberList = new int[total + 1][];
        for (int i = 0, q = 0; i < k; i++) {
            for (int j : t.committed()[i]) {
                memberList[q] = t.lists()[i];
                members[q++] = j;
            }
        }
        members[total] = control;
        var readouts = new ListRecall.Readout[] {new ListRecall.Readout(store.rows(t.chunks(), false), false), new ListRecall.Readout(store.rows(t.chunks(), true), false),
                                                 new ListRecall.Readout(store.rows(t.chunks(), false), true)};
        long seed = trialSeed(t.seed());
        // the unchanged recall, for the control check
        int[][][] reference = rec.run(t.frozen(), members, readouts, seed);
        var spike = new GateRecallSpike(rec);
        Out[] outs = new Out[arms.length];
        for (int a = 0; a < arms.length; a++) {
            outs[a] = spike.run(t.frozen(), members, memberList, readouts, seed, arms[a]);
        }
        boolean controlMatches = true;
        for (int a = 0; a < arms.length; a++) {
            if (arms[a] == Mode.CONTROL) {
                controlMatches &= Arrays.deepEquals(outs[a].performed(), reference);
            }
        }
        List<ListRow> rows = new ArrayList<>();
        boolean[] unlearned = new boolean[arms.length];
        float[][][] zMean = new float[arms.length][1][SAMPLE.length];
        for (int a = 0; a < arms.length; a++) {
            unlearned[a] = outs[a].performed()[0][total].length > 0;
            int cnt = 0;
            for (int q = 0; q < total; q++) {
                for (int s = 0; s < SAMPLE.length; s++) {
                    zMean[a][0][s] += outs[a].zAt()[q][s];
                }
                cnt++;
            }
            for (int s = 0; s < SAMPLE.length; s++) {
                zMean[a][0][s] /= cnt;
            }
        }
        for (int i = 0, q0 = 0; i < k; i++) {
            int m = t.committed()[i].length;
            boolean[] ex = new boolean[arms.length], hd = new boolean[arms.length];
            int[] zp = new int[arms.length];
            float[][] timing = new float[arms.length][4];
            for (int a = 0; a < arms.length; a++) {
                ex[a] = m > 0;
                hd[a] = m > 0;
                Arrays.fill(timing[a], Float.NaN);
                float[] worst = {Float.NaN, Float.NaN, Float.NaN, Float.NaN};
                boolean[] never = new boolean[4];
                for (int c = 0; c < m; c++) {
                    int q = q0 + c;
                    ex[a] &= Arrays.equals(outs[a].performed()[0][q], t.lists()[i]);
                    hd[a] &= Arrays.equals(outs[a].performed()[2][q], t.lists()[i]);
                    zp[a] += outs[a].performed()[1][q].length > 0 ? 1 : 0;
                    float[] vals = {outs[a].tz50()[q], outs[a].tz01()[q], outs[a].tYFirst()[q], outs[a].tYAll()[q]};
                    for (int v = 0; v < 4; v++) {
                        if (Float.isNaN(vals[v])) {
                            never[v] = true;
                        } else {
                            worst[v] = Float.isNaN(worst[v]) ? vals[v] : Math.max(worst[v], vals[v]);
                        }
                    }
                }
                for (int v = 0; v < 4; v++) {
                    timing[a][v] = never[v] ? Float.POSITIVE_INFINITY : worst[v]; // a chunk of the list that never crossed makes the list's time infinite
                }
            }
            String[] yv = new String[arms.length], pf = new String[arms.length];
            for (int a = 0; a < arms.length; a++) {
                StringBuilder sb = new StringBuilder("[");
                for (int p = 0; p < t.lists()[i].length; p++) {
                    sb.append(p == 0 ? "" : ",").append(String.format(Locale.ROOT, "%.3f", m > 0 ? outs[a].yAtVm()[q0][t.lists()[i][p]] : Float.NaN));
                }
                yv[a] = sb.append(']').toString();
                pf[a] = m > 0 ? Arrays.toString(outs[a].performed()[0][q0]) : "[]";
            }
            rows.add(new ListRow(t.seed(), i, t.lists()[i], m, ex, hd, zp, timing, yv, pf));
            q0 += m;
        }
        return new DrawResult(t.seed(), rows, unlearned, controlMatches, zMean, t.settled() ? 0 : 1);
    }

    /** {@code gate <out> <threads> <seed>...}: seeds 11 to 18 only; writes gate.tsv, zt.tsv and prints the per-draw lines. */
    public static void main(String[] a) throws Exception {
        Path out = Path.of(a[0]);
        int threads = Integer.parseInt(a[1]);
        int[] seeds = Arrays.stream(a, 2, a.length).mapToInt(Integer::parseInt).toArray();
        for (int s : seeds) {
            if (s < 11 || s > 18) {
                throw new IllegalArgumentException("calibration seeds 11 to 18 only, got " + s);
            }
        }
        Files.createDirectories(out);
        Mode[] arms = Mode.values();
        var pool = java.util.concurrent.Executors.newFixedThreadPool(threads);
        List<java.util.concurrent.Future<DrawResult>> fs = new ArrayList<>();
        ListRecall rec = ListRecall.standard(MotorParams.working());
        try {
            for (int seed : seeds) {
                fs.add(pool.submit(() -> {
                    var t = ListRecallStudy.train(6, seed, ListRecallStudy.lists(6, 10, seed));
                    return drawResult(t, rec, arms);
                }));
            }
            StringBuilder tsv = new StringBuilder("seed\tlist\tlength\tchunks\tlist_items");
            StringBuilder zt = new StringBuilder("seed\tarm");
            for (float s : SAMPLE) {
                zt.append(String.format(Locale.ROOT, "\tz@%.2f", s));
            }
            zt.append('\n');
            for (Mode m : arms) {
                String n = m.name().toLowerCase(Locale.ROOT);
                tsv.append("\texact_").append(n).append("\theld_").append(n).append("\tzeroM_performing_").append(n).append("\tY_at_Vm_").append(n).append("\tperformed_first_chunk_").append(n);
                if (m != Mode.CONTROL) {
                    tsv.append("\ttz50_").append(n).append("\ttz01_").append(n).append("\ttY165first_").append(n).append("\ttY165all_").append(n);
                }
            }
            tsv.append('\n');
            int[] exact = new int[arms.length], held = new int[arms.length], zero = new int[arms.length], unlearnedDraws = new int[arms.length];
            int lists = 0, mismatches = 0;
            for (var f : fs) {
                DrawResult res = f.get();
                if (!res.controlMatches()) {
                    mismatches++;
                }
                for (ListRow row : res.rows()) {
                    lists++;
                    tsv.append(String.format(Locale.ROOT, "%d\t%d\t%d\t%d\t%s", row.seed(), row.list(), row.items().length, row.chunks(), Arrays.toString(row.items())));
                    for (int q = 0; q < arms.length; q++) {
                        exact[q] += row.exact()[q] ? 1 : 0;
                        held[q] += row.held()[q] ? 1 : 0;
                        zero[q] += row.zeroPerforming()[q];
                        tsv.append(String.format(Locale.ROOT, "\t%b\t%b\t%d\t%s\t%s", row.exact()[q], row.held()[q], row.zeroPerforming()[q], row.yAtVm()[q], row.performed()[q]));
                        if (arms[q] != Mode.CONTROL) {
                            for (float v : row.timing()[q]) {
                                tsv.append('\t').append(Float.isInfinite(v) ? "never" : Float.isNaN(v) ? "NA" : String.format(Locale.ROOT, "%.4f", v));
                            }
                        }
                    }
                    tsv.append('\n');
                }
                for (int q = 0; q < arms.length; q++) {
                    unlearnedDraws[q] += res.unlearnedPerformed()[q] ? 1 : 0;
                    zt.append(res.seed()).append('\t').append(arms[q]);
                    for (float v : res.zMean()[q][0]) {
                        zt.append(String.format(Locale.ROOT, "\t%.5f", v));
                    }
                    zt.append('\n');
                }
                System.out.printf(Locale.ROOT, "seed %d: exact %s held %s of %d; control matches ListRecall.run: %b; unsettled %d%n", res.seed(),
                                  Arrays.toString(Arrays.stream(arms).mapToInt(m -> (int) res.rows().stream().filter(r -> r.exact()[m.ordinal()]).count()).toArray()),
                                  Arrays.toString(Arrays.stream(arms).mapToInt(m -> (int) res.rows().stream().filter(r -> r.held()[m.ordinal()]).count()).toArray()),
                                  res.rows().size(), res.controlMatches(), res.unsettled());
            }
            Files.writeString(out.resolve("gate.tsv"), tsv.toString());
            Files.writeString(out.resolve("zt.tsv"), zt.toString());
            for (int q = 0; q < arms.length; q++) {
                System.out.printf(Locale.ROOT, "arm %-8s exact %d of %d; held noise %d of %d; M = 0 cues performing %d; unlearned chunk performed in %d of %d draws%n", arms[q], exact[q], lists, held[q],
                                  lists, zero[q], unlearnedDraws[q], seeds.length);
            }
            System.out.printf(Locale.ROOT, "control equals ListRecall.run in %d of %d draws%n", seeds.length - mismatches, seeds.length);
        } finally {
            pool.shutdown();
        }
    }
}
