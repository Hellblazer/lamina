// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse.spike;

import com.hellblazer.lamina.cortical.kernel.Kernels;
import com.hellblazer.lamina.cortical.kg14.Kg14Circuit;
import com.hellblazer.lamina.cortical.kg14.Kg14Description;
import com.hellblazer.lamina.cortical.kg14.Kg14Params;
import com.hellblazer.lamina.cortical.kg14.Kg14Selection;
import com.hellblazer.lamina.cortical.kg14.ListRecallStudy;
import com.hellblazer.lamina.cortical.listparse.ListParseDescription;
import com.hellblazer.lamina.cortical.listparse.ListParseParams;
import com.hellblazer.lamina.cortical.listparse.ListParsePerformanceCircuit;
import com.hellblazer.lamina.cortical.listparse.ListRecall;
import com.hellblazer.lamina.cortical.listparse.MotorParams;
import com.hellblazer.lamina.stats.SeedStreams;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.SplittableRandom;

/**
 * Spike A2 for RDR-103 (lamina-uii): spike A's gated read-back performs one item. Does the gradient fail to load before the gate closes (timing),
 * or does it load and then fail to be held by LIST PARSE's own layers 4 and 6 once the read-back stops? A copy of {@code ListRecall.run} (as
 * {@link GateRecallSpike}) with one readout (the learned rows, interface noise 5 units after V_m, the standard reading) and these arms of the
 * read-back factor {@code rb(t)} on {@code Y_i += dt (1 - Y_i) rb sum_J f1(c_J) M_Ji}:
 * <ul>
 *   <li>control: rb = 1 throughout (ListRecall's own);</li>
 *   <li>gated: rb = z_J per chunk (the gate of spike A);</li>
 *   <li>cut at z01: rb = 1 until the time the shadow gate z of the member's cued chunk first falls under .01, 0 after (no gate, an open-loop hold test);</li>
 *   <li>cut at 1, 5 and 10 units: rb = 1 until then, 0 after.</li>
 * </ul>
 * The shadow gate z of the cued chunk is integrated in every arm from c, which the read-back does not touch (the field is open loop), so its
 * crossing times are the same in every arm. Y and X of the list's items are kept at the events (z crosses .5, z crosses .01, V_m rises, the
 * first performed item) and every .5 unit to 60.
 */
public final class GateLoadHoldSpike {

    enum Arm { CONTROL, GATED, CUT_Z01, CUT_1, CUT_5, CUT_10 }

    static final int CAPACITY = 40; // engineering: as ListRecall
    static final float SERIES_STEP = .5f, SERIES_END = 60f; // engineering: every half unit through the performance window
    static final String[] EVENTS = {"z50", "z01", "Vm", "first_perf"};

    /** Y and X of the member's list items (list order) at one time. */
    record Snap(float t, float[] y, float[] x) {}

    record Out(int[][] performed, Snap[][] events, Snap[][] series, float[] tz50, float[] tz01, float[] tFirstPerf) {}

    private final ListRecall r;

    GateLoadHoldSpike(ListRecall r) {
        this.r = r;
    }

    Out run(Kg14Description field, int[] chunks, int[][] lists, float[] m, long seed, Arm arm) {
        int batch = chunks.length, n = field.items(), nc = field.chunkCount();
        var kg = new Kg14Circuit(field, batch, Kg14Selection.PRINTED);
        kg.reset();
        int[] all = new int[n];
        Arrays.setAll(all, i -> i);
        var d = ListParseDescription.of(n, new int[][] {all}, r.params().withTopDown(false));
        var pc = new ListParsePerformanceCircuit(d, r.motor(), batch, CAPACITY);
        pc.reset();
        int spu = r.stepsPerUnit();
        float dt = 1f / spu, h3 = r.params().f1Cube(), cue = r.cueGain() / Kg14Params.TIME_SCALE;
        float total = r.volitionOn() + (r.runUnits() > 0 ? r.runUnits() : 12f * 5 + 40f);
        long end = Math.round((double) total * spu), cueEnd = Math.round((double) r.cueUnits() * spu);
        long von = Math.round((double) r.volitionOn() * spu), noiseOn = von + (long) ListRecall.NOISE_DELAY * spu;
        float noiseSd = r.noiseSd();
        float[][] noise = noise(seed, batch, n, noiseSd);
        float[] z = new float[nc * batch];
        Arrays.fill(z, 1f);
        float[] tz50 = new float[batch], tz01 = new float[batch], tFirst = new float[batch];
        Arrays.fill(tz50, Float.NaN);
        Arrays.fill(tz01, Float.NaN);
        Arrays.fill(tFirst, Float.NaN);
        float[] cutAt = new float[batch]; // the time rb goes to 0; infinity for control and gated
        Arrays.fill(cutAt, Float.POSITIVE_INFINITY);
        if (arm == Arm.CUT_1 || arm == Arm.CUT_5 || arm == Arm.CUT_10) {
            Arrays.fill(cutAt, arm == Arm.CUT_1 ? 1f : arm == Arm.CUT_5 ? 5f : 10f);
        }
        int seriesLen = (int) (SERIES_END / SERIES_STEP) + 1;
        long seriesEvery = Math.round((double) SERIES_STEP * spu);
        Snap[][] events = new Snap[batch][EVENTS.length], series = new Snap[batch][seriesLen];
        int[][] act = new int[batch][nc];
        float[][] f1 = new float[batch][nc];
        int[] actCount = new int[batch];
        int[] seen = new int[batch];
        int yAt = n * batch;
        var st = pc.storage();
        for (long s = 0; s < end; s++) {
            float tNow = s / (float) spu; // time at the start of this step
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
                        f1[b][k++] = Kernels.hill(cj, 3, h3);
                    }
                }
                actCount[b] = k;
            }
            float[] y = st.lower().state();
            Arrays.fill(pc.input(), 0f);
            for (int b = 0; b < batch; b++) {
                pc.setVolition(b, s >= von ? 1f : 0f);
                if (s == noiseOn) {
                    for (int i = 0; i < n; i++) {
                        pc.setNoise(i, b, noise[b][i]);
                    }
                }
                boolean open = tNow < cutAt[b];
                for (int i = 0; i < n; i++) {
                    float td = 0f;
                    for (int p = 0; p < actCount[b]; p++) {
                        float rb = arm == Arm.GATED ? z[act[b][p] * batch + b] : open ? 1f : 0f;
                        td += f1[b][p] * rb * m[act[b][p] * n + i];
                    }
                    int at = yAt + i * batch + b;
                    y[at] += dt * (1f - y[at]) * td;
                }
            }
            // the shadow gate of every chunk, Euler at the recall step from the state the step reads, in every arm
            for (int b = 0; b < batch; b++) {
                for (int j = 0; j < nc; j++) {
                    int at = j * batch + b;
                    float cp = Math.max(c[at], 0f);
                    z[at] += dt * Kernels.habituativeRate(z[at], cp, Kg14Params.EPS, Kg14Params.LAMBDA, Kg14Params.MU);
                }
                float zc = z[chunks[b] * batch + b], t1 = (s + 1) / (float) spu;
                if (Float.isNaN(tz50[b]) && zc < .5f) {
                    tz50[b] = t1;
                    events[b][0] = snap(st, lists[b], b, t1);
                }
                if (Float.isNaN(tz01[b]) && zc < .01f) {
                    tz01[b] = t1;
                    events[b][1] = snap(st, lists[b], b, t1);
                    if (arm == Arm.CUT_Z01) {
                        cutAt[b] = t1;
                    }
                }
                if (s + 1 == von) {
                    events[b][2] = snap(st, lists[b], b, t1);
                }
                if (seriesEvery > 0 && (s + 1) % seriesEvery == 0 && (s + 1) / seriesEvery < seriesLen) {
                    series[b][(int) ((s + 1) / seriesEvery)] = snap(st, lists[b], b, t1);
                }
            }
            kg.step(dt);
            pc.step(dt);
            for (int b = 0; b < batch; b++) {
                if (seen[b] == 0 && pc.selections(b) > 0) {
                    seen[b] = 1;
                    tFirst[b] = (s + 1) / (float) spu;
                    events[b][3] = snap(st, lists[b], b, tFirst[b]);
                }
            }
        }
        int[][] out = new int[batch][];
        for (int b = 0; b < batch; b++) {
            int k = Math.min(pc.selections(b), CAPACITY);
            out[b] = new int[k];
            for (int p = 0; p < k; p++) {
                out[b][p] = pc.selectedItem(b, p);
            }
        }
        return new Out(out, events, series, tz50, tz01, tFirst);
    }

    private static Snap snap(com.hellblazer.lamina.cortical.listparse.ListParseKitCircuit st, int[] list, int b, float t) {
        float[] y = new float[list.length], x = new float[list.length];
        for (int q = 0; q < list.length; q++) {
            y[q] = st.y(list[q], b);
            x[q] = st.x(list[q], b);
        }
        return new Snap(t, y, x);
    }

    /** Y of the list's items strictly decreasing in list order: the primacy gradient that encodes order. */
    static boolean primacy(float[] v) {
        for (int q = 1; q < v.length; q++) {
            if (!(v[q - 1] > v[q])) {
                return false;
            }
        }
        return true;
    }

    static long trialSeed(long drawSeed) { return SeedStreams.listRecallTrialSeed(drawSeed); }

    /** The held noise of each member, [member][item]. */
    static float[][] noise(long seed, int batch, int n, float sd) {
        float[][] noise = new float[batch][n];
        for (int b = 0; b < batch; b++) {
            var rng = new SplittableRandom(SeedStreams.consecutiveSeed(seed, b));
            for (int i = 0; i < n; i++) {
                noise[b][i] = sd * (float) gaussian(rng);
            }
        }
        return noise;
    }

    private static double gaussian(SplittableRandom rng) {
        double u1 = 1 - rng.nextDouble(), u2 = rng.nextDouble();
        return Math.sqrt(-2 * Math.log(u1)) * Math.cos(2 * Math.PI * u2);
    }

    private static String fmt(float[] v) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < v.length; i++) {
            sb.append(i == 0 ? "" : ",").append(String.format(Locale.ROOT, "%.3f", v[i]));
        }
        return sb.append(']').toString();
    }

    record Draw(int seed, String events, String series, int[] exact, boolean controlMatches, String summary) {}

    static Draw draw(ListRecallStudy.Trained t, ListRecall rec) {
        var store = ListRecallStudy.learnStore(t, ListRecallStudy::window, ListParseParams.published(), null, null);
        int k = t.lists().length, total = 0;
        for (int[] c : t.committed()) {
            total += c.length;
        }
        int[] members = new int[total];
        int[][] memberList = new int[total][];
        int[] first = new int[k]; // member index of each list's first committed chunk
        Arrays.fill(first, -1);
        for (int i = 0, q = 0; i < k; i++) {
            for (int j : t.committed()[i]) {
                if (first[i] < 0) {
                    first[i] = q;
                }
                memberList[q] = t.lists()[i];
                members[q++] = j;
            }
        }
        float[] m = store.rows(t.chunks(), false);
        long seed = trialSeed(t.seed());
        var spike = new GateLoadHoldSpike(rec);
        Arm[] arms = Arm.values();
        Out[] outs = new Out[arms.length];
        for (int a = 0; a < arms.length; a++) {
            outs[a] = spike.run(t.frozen(), members, memberList, m, seed, arms[a]);
        }
        int[][][] ref = rec.run(t.frozen(), members, new ListRecall.Readout[] {new ListRecall.Readout(m, false)}, seed);
        boolean match = Arrays.deepEquals(outs[0].performed(), ref[0]);
        StringBuilder ev = new StringBuilder(), se = new StringBuilder(), sum = new StringBuilder();
        int[] exact = new int[arms.length];
        for (int i = 0; i < k; i++) {
            if (first[i] < 0) {
                continue;
            }
            for (int a = 0; a < arms.length; a++) {
                int q = first[i];
                Out o = outs[a];
                boolean ex = true;
                for (int c = 0; c < t.committed()[i].length; c++) {
                    ex &= Arrays.equals(o.performed()[first[i] + c], t.lists()[i]);
                }
                exact[a] += ex ? 1 : 0;
                for (int e = 0; e < EVENTS.length; e++) {
                    Snap sn = o.events()[q][e];
                    ev.append(String.format(Locale.ROOT, "%d\t%d\t%s\t%b\t%s\t%s\t", t.seed(), i, arms[a], ex, Arrays.toString(t.lists()[i]), EVENTS[e]));
                    if (sn == null) {
                        ev.append("never\t\t\t\t\n");
                    } else {
                        ev.append(String.format(Locale.ROOT, "%.4f\t%s\t%s\t%b\t%b%n", sn.t(), fmt(sn.y()), fmt(sn.x()), primacy(sn.y()), primacy(sn.x())));
                    }
                }
                ev.append(String.format(Locale.ROOT, "%d\t%d\t%s\t%b\t%s\tperformed\t%s%n", t.seed(), i, arms[a], ex, Arrays.toString(t.lists()[i]), Arrays.toString(o.performed()[q])));
                if (t.seed() == 11) {
                    for (int p = 0; p < o.series()[q].length; p++) {
                        Snap sn = o.series()[q][p];
                        if (sn != null) {
                            se.append(String.format(Locale.ROOT, "%d\t%d\t%s\t%.2f\t%s\t%s\t%b%n", t.seed(), i, arms[a], sn.t(), fmt(sn.y()), fmt(sn.x()), primacy(sn.y())));
                        }
                    }
                }
            }
        }
        return new Draw(t.seed(), ev.toString(), se.toString(), exact, match, sum.toString());
    }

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
        var pool = java.util.concurrent.Executors.newFixedThreadPool(threads);
        ListRecall rec = ListRecall.standard(MotorParams.working());
        try {
            List<java.util.concurrent.Future<Draw>> fs = new ArrayList<>();
            for (int seed : seeds) {
                fs.add(pool.submit(() -> draw(ListRecallStudy.train(6, seed, ListRecallStudy.lists(6, 10, seed)), rec)));
            }
            StringBuilder ev = new StringBuilder("seed\tlist\tarm\texact\tlist_items\tevent\tt\tY_list_order\tX_list_order\tprimacy_Y\tprimacy_X\n");
            StringBuilder se = new StringBuilder("seed\tlist\tarm\tt\tY_list_order\tX_list_order\tprimacy_Y\n");
            Arm[] arms = Arm.values();
            int[] exact = new int[arms.length];
            int lists = 0, mismatch = 0;
            for (var f : fs) {
                Draw d = f.get();
                ev.append(d.events());
                se.append(d.series());
                for (int q = 0; q < arms.length; q++) {
                    exact[q] += d.exact()[q];
                }
                mismatch += d.controlMatches() ? 0 : 1;
                System.out.printf(Locale.ROOT, "seed %d: exact (first committed chunk's performance, all of a list's chunks) %s; control equals ListRecall.run: %b%n", d.seed(), Arrays.toString(d.exact()), d.controlMatches());
            }
            Files.writeString(out.resolve("events.tsv"), ev.toString());
            Files.writeString(out.resolve("series.tsv"), se.toString());
            for (int q = 0; q < arms.length; q++) {
                System.out.printf(Locale.ROOT, "arm %-8s exact %d of %d%n", arms[q], exact[q], seeds.length * 10);
            }
            System.out.printf(Locale.ROOT, "control equals ListRecall.run in %d of %d draws%n", seeds.length - mismatch, seeds.length);
        } finally {
            pool.shutdown();
        }
    }
}
