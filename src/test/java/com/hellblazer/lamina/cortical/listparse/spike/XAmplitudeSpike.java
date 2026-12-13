// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse.spike;

import com.hellblazer.lamina.cortical.kernel.Kernels;
import com.hellblazer.lamina.cortical.kg14.Kg14Circuit;
import com.hellblazer.lamina.cortical.kg14.Kg14Description;
import com.hellblazer.lamina.cortical.kg14.Kg14Params;
import com.hellblazer.lamina.cortical.kg14.Kg14Protocol;
import com.hellblazer.lamina.cortical.kg14.Kg14Selection;
import com.hellblazer.lamina.cortical.kg14.ListRecallStudy;
import com.hellblazer.lamina.cortical.listparse.ListParseDescription;
import com.hellblazer.lamina.cortical.listparse.ListParseKitCircuit;
import com.hellblazer.lamina.cortical.listparse.ListParseParams;
import com.hellblazer.lamina.cortical.listparse.ListParseProtocol;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Spike D for RDR-103 (lamina-uii), Critical Assumption 9: LIST PARSE's layer 4 X, scaled by one gain, in the input range in which KG14's
 * calibrated gains select. Part 1 records the amplitude of X while LIST PARSE stores each list (A.2's pulses, one per 5 units) and of STORE 2's
 * x while KG14's own field stores it (the print's pulses, one per 1.5 units), on RDR-102's trained draws for seeds 11 to 18. Part 2 feeds X, scaled
 * by g, to the frozen field in place of x and counts the lists whose winner is a chunk carrying the list's identity, as
 * {@code ListRecallStudy.train} counts {@code recognized} with x.
 *
 * <p>Two feeds. Replace: x of KG14's item layer is overwritten with {@code g [X]+} before every step, so every path of eq 6 that reads x
 * (the bottom-up sum, the feedforward off-surround, the eq 7 gate on x) sees it. Loop: the form of RDR-103's design, a split update of the chunk
 * cells {@code c_J += dt/4 (1 - c_J) R B sum_{i in J} xs_i Z_i W_iJ} with xs = g [X]+ and a per-item gate Z in eq 7's form used up by xs, the
 * feedforward off-surround left out.
 *
 * <p>Winners are read three ways: the first step at which some chunk exceeds .2 (KG14's eq 11 rule, the one {@code recognized} uses), the largest
 * chunk at the end of the list's presentation window (5 L units) and the same 10 units later; the last two count a chunk only above .2.
 * The calibration rule of RDR-103 for g_X (the mean of the sum of x over the lists at the end of KG14's presentation divided by the mean of the sum
 * of X at the end of LIST PARSE's presentation) is computed in part 1.
 */
public final class XAmplitudeSpike {

    static final int SPU = 2000; // engineering: recall's step, dt 5e-4
    static final double[] MULT = {1. / 64, 1. / 32, 1. / 16, 1. / 8, 1. / 4, 1. / 2, 1, 2, 4, 8}; // multiples of the rule's g_X; the grid starts at 1/64 because a one-seed trial of 1/8 to 8 had its best value at 1/8, the edge
    static final double AFTER = 10;

    record ListRange(int seed, int list, int length, float sumX, float maxX, float minX, float peakX, float sumx, float maxx, float minx, float peakx) {}

    /** LIST PARSE X and KG14 x of every list of a draw, at the end of its presentation. */
    static List<ListRange> ranges(ListRecallStudy.Trained t) {
        int n = t.items(), k = t.lists().length;
        int[] all = new int[n];
        Arrays.setAll(all, i -> i);
        var lp = new ListParseKitCircuit(ListParseDescription.of(n, new int[][] {all}, ListParseParams.published().withTopDown(false)), k);
        lp.reset();
        var protocols = new ListParseProtocol[k];
        long[] endStep = new long[k];
        for (int b = 0; b < k; b++) {
            protocols[b] = new ListParseProtocol(t.lists()[b], ListParseProtocol.AMPLITUDE, ListParseProtocol.DURATION, ListParseProtocol.IOI, SPU);
            endStep[b] = protocols[b].steps(); // 5 L units, one inter-onset interval after the last onset
        }
        long last = Arrays.stream(endStep).max().getAsLong();
        float[] sumX = new float[k], maxX = new float[k], minX = new float[k], peakX = new float[k];
        float dt = 1f / SPU;
        for (long s = 0; s < last; s++) {
            for (int b = 0; b < k; b++) {
                protocols[b].write(s, lp.input(), n, b, k);
            }
            for (int b = 0; b < k; b++) {
                if (s < endStep[b]) {
                    for (int i : t.lists()[b]) {
                        peakX[b] = Math.max(peakX[b], lp.x(i, b));
                    }
                }
                if (s == endStep[b] - 1) { // the state the last presentation step reads: the end of the window
                    minX[b] = Float.POSITIVE_INFINITY;
                    for (int i : t.lists()[b]) {
                        float v = Math.max(lp.x(i, b), 0f);
                        sumX[b] += v;
                        maxX[b] = Math.max(maxX[b], v);
                        minX[b] = Math.min(minX[b], v);
                    }
                }
            }
            lp.step(dt);
        }
        var kg = new Kg14Circuit(t.frozen(), k, Kg14Selection.PRINTED);
        kg.reset();
        double kdt = ListRecallStudy.DT;
        long[] endK = new long[k];
        long lastK = 0;
        for (int b = 0; b < k; b++) {
            endK[b] = Math.round(((t.lists()[b].length - 1) * (Kg14Params.ALPHA + Kg14Params.BETA) + Kg14Params.ALPHA) / kdt); // the end of the last pulse
            lastK = Math.max(lastK, endK[b]);
        }
        float[] sumx = new float[k], maxx = new float[k], minx = new float[k], peakx = new float[k];
        for (long s = 0; s <= lastK; s++) {
            Arrays.fill(kg.input(), 0f);
            for (int b = 0; b < k; b++) {
                Kg14Protocol.write(t.lists()[b], s, kdt, kg.input(), n, b, k);
                for (int i : t.lists()[b]) {
                    if (s <= endK[b]) {
                        peakx[b] = Math.max(peakx[b], kg.x(i, b));
                    }
                }
                if (s == endK[b]) {
                    minx[b] = Float.POSITIVE_INFINITY;
                    for (int i : t.lists()[b]) {
                        float v = Math.max(kg.x(i, b), 0f);
                        sumx[b] += v;
                        maxx[b] = Math.max(maxx[b], v);
                        minx[b] = Math.min(minx[b], v);
                    }
                }
            }
            kg.step((float) kdt);
        }
        List<ListRange> out = new ArrayList<>();
        for (int b = 0; b < k; b++) {
            out.add(new ListRange(t.seed(), b, t.lists()[b].length, sumX[b], maxX[b], minX[b], peakX[b], sumx[b], maxx[b], minx[b], peakx[b]));
        }
        return out;
    }

    /** Recognized lists of one draw under one feed and one gain: first crossing, largest chunk at the window's end, and 10 units later. */
    record Recognition(int first, int atEnd, int after, int lists, int unfinished, int premature) {}

    static Recognition recognize(ListRecallStudy.Trained t, double g, boolean replace) {
        int n = t.items(), k = t.lists().length;
        Kg14Description field = t.frozen();
        int nc = field.chunkCount();
        int[] all = new int[n];
        Arrays.setAll(all, i -> i);
        var lp = new ListParseKitCircuit(ListParseDescription.of(n, new int[][] {all}, ListParseParams.published().withTopDown(false)), k);
        lp.reset();
        var kg = new Kg14Circuit(field, k, Kg14Selection.PRINTED);
        kg.reset();
        var protocols = new ListParseProtocol[k];
        long[] endWindow = new long[k], endAfter = new long[k];
        long last = 0;
        for (int b = 0; b < k; b++) {
            protocols[b] = new ListParseProtocol(t.lists()[b], ListParseProtocol.AMPLITUDE, ListParseProtocol.DURATION, ListParseProtocol.IOI, SPU);
            endWindow[b] = protocols[b].steps();
            endAfter[b] = endWindow[b] + Math.round(AFTER * SPU);
            last = Math.max(last, endAfter[b]);
        }
        float dt = 1f / SPU, gf = (float) g;
        float[] zx = new float[n * k]; // the per-item gate of the loop feed, [item][batch]
        Arrays.fill(zx, 1f);
        int[] first = new int[k], atEnd = new int[k], after = new int[k];
        long[] firstAt = new long[k];
        Arrays.fill(first, -1);
        Arrays.fill(atEnd, -1);
        Arrays.fill(after, -1);
        int[][] sets = field.sets();
        float[] w = field.w();
        float[] xs = new float[n * k];
        float rb = Kg14Params.R * Kg14Params.B;
        for (long s = 0; s < last; s++) {
            for (int b = 0; b < k; b++) {
                protocols[b].write(s, lp.input(), n, b, k);
                for (int i = 0; i < n; i++) {
                    xs[i * k + b] = gf * Math.max(lp.x(i, b), 0f);
                }
            }
            if (replace) {
                float[] low = kg.lower().state();
                System.arraycopy(xs, 0, low, 0, n * k); // x lies first in the lower slab, [item][batch]
            } else {
                float[] c = kg.upper().state();
                for (int b = 0; b < k; b++) {
                    for (int j = 0; j < nc; j++) {
                        float sum = 0f;
                        for (int i : sets[j]) {
                            sum += xs[i * k + b] * zx[i * k + b] * w[i * nc + j];
                        }
                        int at = j * k + b;
                        c[at] += dt / Kg14Params.TIME_SCALE * (1f - c[at]) * rb * sum;
                    }
                }
                for (int q = 0; q < n * k; q++) {
                    zx[q] += dt * Kernels.habituativeRate(zx[q], xs[q], Kg14Params.EPS, Kg14Params.LAMBDA, Kg14Params.MU);
                }
            }
            kg.step(dt);
            lp.step(dt);
            float[] c = kg.upper().state();
            for (int b = 0; b < k; b++) {
                boolean needFirst = first[b] < 0, atW = s + 1 == endWindow[b], atA = s + 1 == endAfter[b];
                if (!needFirst && !atW && !atA) {
                    continue;
                }
                int arg = 0;
                float max = c[b];
                for (int j = 1; j < nc; j++) {
                    float v = c[j * k + b];
                    if (v > max) {
                        max = v;
                        arg = j;
                    }
                }
                if (max > Kg14Params.THRESHOLD) {
                    if (needFirst) {
                        first[b] = arg;
                        firstAt[b] = s + 1;
                    }
                    if (atW) {
                        atEnd[b] = arg;
                    }
                    if (atA) {
                        after[b] = arg;
                    }
                }
            }
        }
        int rf = 0, re = 0, ra = 0, unfinished = 0, premature = 0;
        for (int b = 0; b < k; b++) {
            // the first crossing came before the last item's onset: the list was not complete when the field committed
            premature += first[b] >= 0 && firstAt[b] < (long) (t.lists()[b].length - 1) * ListParseProtocol.IOI * SPU ? 1 : 0;
            rf += first[b] >= 0 && t.tagOf()[first[b]] == b ? 1 : 0;
            re += atEnd[b] >= 0 && t.tagOf()[atEnd[b]] == b ? 1 : 0;
            ra += after[b] >= 0 && t.tagOf()[after[b]] == b ? 1 : 0;
            unfinished += first[b] < 0 ? 1 : 0;
        }
        return new Recognition(rf, re, ra, k, unfinished, premature);
    }

    /** x, open loop, the readings of the loop's runs on KG14's own clock: argmax above .2 at 1.5 L, 1.5 L + 10 and 30 units, counted when it carries the list's identity. */
    public static int[] settledBaseline(ListRecallStudy.Trained t) {
        int[] hit = new int[3];
        for (int[] h : settledHits(t)) {
            for (int q = 0; q < 3; q++) {
                hit[q] += h[q];
            }
        }
        return hit;
    }

    /** {@link #settledBaseline} per list: {@code [list][reading]}, 1 when that list's largest chunk above .2 carries its identity at that reading. */
    public static int[][] settledHits(ListRecallStudy.Trained t) {
        int n = t.items(), k = t.lists().length;
        var kg = new Kg14Circuit(t.frozen(), k, Kg14Selection.PRINTED);
        kg.reset();
        double dt = ListRecallStudy.DT;
        long[] r0 = new long[k], r1 = new long[k];
        for (int b = 0; b < k; b++) {
            r0[b] = Math.round(1.5 * t.lists()[b].length / dt);
            r1[b] = Math.round((1.5 * t.lists()[b].length + AFTER) / dt);
        }
        long last = Kg14Protocol.steps(dt);
        int[][] hit = new int[k][3];
        int nc = t.chunks();
        for (long s = 0; s < last; s++) {
            Arrays.fill(kg.input(), 0f);
            for (int b = 0; b < k; b++) {
                Kg14Protocol.write(t.lists()[b], s, dt, kg.input(), n, b, k);
            }
            kg.step((float) dt);
            float[] c = kg.upper().state();
            for (int b = 0; b < k; b++) {
                int at = s + 1 == r0[b] ? 0 : s + 1 == r1[b] ? 1 : s + 1 == last ? 2 : -1;
                if (at < 0) {
                    continue;
                }
                int arg = 0;
                float max = c[b];
                for (int j = 1; j < nc; j++) {
                    float v = c[j * k + b];
                    if (v > max) {
                        max = v;
                        arg = j;
                    }
                }
                hit[b][at] += max > Kg14Params.THRESHOLD && t.tagOf()[arg] == b ? 1 : 0;
            }
        }
        return hit;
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
        try {
            List<java.util.concurrent.Future<ListRecallStudy.Trained>> tf = new ArrayList<>();
            for (int seed : seeds) {
                tf.add(pool.submit(() -> ListRecallStudy.train(6, seed, ListRecallStudy.lists(6, 10, seed))));
            }
            List<ListRecallStudy.Trained> draws = new ArrayList<>();
            for (var f : tf) {
                draws.add(f.get());
            }
            int baseline = 0, total = 0;
            for (var t : draws) {
                for (boolean r : t.recognized()) {
                    baseline += r ? 1 : 0;
                    total++;
                }
            }
            int[] settled = new int[3];
            for (var t : draws) {
                int[] b = settledBaseline(t);
                for (int q = 0; q < 3; q++) {
                    settled[q] += b[q];
                }
            }
            System.out.printf(Locale.ROOT, "baseline with x, open loop, read where the loop's readouts are read: the largest chunk above .2 at the end of the presentation (1.5 L units) %d, 10 units later %d, at 30 units %d of %d lists%n", settled[0], settled[1], settled[2], total);
            System.out.printf(Locale.ROOT, "trained %d draws, %d unsettled; frozen field with x recognizes %d of %d lists (RDR-102's measure on these seeds)%n", draws.size(), draws.stream().filter(t -> !t.settled()).count(), baseline, total);
            // part 1: ranges
            List<java.util.concurrent.Future<List<ListRange>>> rf = new ArrayList<>();
            for (var t : draws) {
                rf.add(pool.submit(() -> ranges(t)));
            }
            StringBuilder tsv = new StringBuilder("seed\tlist\tlength\tsumX_end\tmaxX_end\tminX_end\tpeakX\tsumx_end\tmaxx_end\tminx_end\tpeakx\n");
            double meanSumX = 0, meanSumx = 0;
            int cnt = 0;
            float minX = Float.MAX_VALUE, maxX = 0, minx = Float.MAX_VALUE, maxx = 0, peakX = 0, peakx = 0;
            for (var f : rf) {
                for (ListRange r : f.get()) {
                    tsv.append(String.format(Locale.ROOT, "%d\t%d\t%d\t%.5g\t%.5g\t%.5g\t%.5g\t%.5g\t%.5g\t%.5g\t%.5g%n", r.seed(), r.list(), r.length(), r.sumX(), r.maxX(), r.minX(), r.peakX(), r.sumx(), r.maxx(), r.minx(), r.peakx()));
                    meanSumX += r.sumX();
                    meanSumx += r.sumx();
                    cnt++;
                    minX = Math.min(minX, r.minX());
                    maxX = Math.max(maxX, r.maxX());
                    minx = Math.min(minx, r.minx());
                    maxx = Math.max(maxx, r.maxx());
                    peakX = Math.max(peakX, r.peakX());
                    peakx = Math.max(peakx, r.peakx());
                }
            }
            meanSumX /= cnt;
            meanSumx /= cnt;
            double g0 = meanSumx / meanSumX;
            Files.writeString(out.resolve("ranges.tsv"), tsv.toString());
            System.out.printf(Locale.ROOT, "LIST PARSE X at the end of the window, over %d lists: item values %.4g to %.4g, peak over time %.4g, mean sum %.4g%n", cnt, minX, maxX, peakX, meanSumX);
            System.out.printf(Locale.ROOT, "KG14 STORE 2 x at the end of the last pulse, over %d lists: item values %.4g to %.4g, peak over time %.4g, mean sum %.4g%n", cnt, minx, maxx, peakx, meanSumx);
            System.out.printf(Locale.ROOT, "g_X by RDR-103's rule (mean sum x over mean sum X) = %.5g%n", g0);
            // part 2: recognition
            StringBuilder gt = new StringBuilder("feed\tmultiple\tg\tseed\trecognized_first\trecognized_at_window_end\trecognized_10_after\tlists\twithout_a_winner\tfirst_crossing_before_last_onset\n");
            double[] sums = new double[2 * MULT.length * 5];
            List<java.util.concurrent.Future<String>> gf = new ArrayList<>();
            List<int[]> idx = new ArrayList<>();
            for (int v = 0; v < 2; v++) {
                for (int m = 0; m < MULT.length; m++) {
                    for (var t : draws) {
                        final int vv = v, mm = m;
                        gf.add(pool.submit(() -> {
                            var r = recognize(t, g0 * MULT[mm], vv == 0);
                            return String.format(Locale.ROOT, "%s\t%.4g\t%.5g\t%d\t%d\t%d\t%d\t%d\t%d\t%d%n", vv == 0 ? "replace" : "loop", MULT[mm], g0 * MULT[mm], t.seed(), r.first(), r.atEnd(), r.after(), r.lists(), r.unfinished(), r.premature());
                        }));
                        idx.add(new int[] {v, m});
                    }
                }
            }
            for (int q = 0; q < gf.size(); q++) {
                String line = gf.get(q).get();
                gt.append(line);
                String[] c = line.trim().split("\t");
                int base = (idx.get(q)[0] * MULT.length + idx.get(q)[1]) * 5;
                sums[base] += Integer.parseInt(c[4]); // first crossing
                sums[base + 1] += Integer.parseInt(c[5]); // at the window's end
                sums[base + 2] += Integer.parseInt(c[6]); // 10 units later
                sums[base + 3] += Integer.parseInt(c[8]); // lists without any chunk above .2 by the end
                sums[base + 4] += Integer.parseInt(c[9]); // first crossing before the last item's onset
            }
            Files.writeString(out.resolve("gains.tsv"), gt.toString());
            System.out.printf(Locale.ROOT, "baseline (x, open loop, first crossing): %d of %d%n", baseline, total);
            System.out.println("feed\tmultiple\tg\tfirst crossing\tat window end\t10 after\twithout a winner\tfirst crossing before the last onset");
            for (int v = 0; v < 2; v++) {
                for (int m = 0; m < MULT.length; m++) {
                    int base = (v * MULT.length + m) * 5;
                    System.out.printf(Locale.ROOT, "%s\t%.4g\t%.5g\t%d\t%d\t%d\t%d\t%d%n", v == 0 ? "replace" : "loop", MULT[m], g0 * MULT[m], (int) sums[base], (int) sums[base + 1], (int) sums[base + 2], (int) sums[base + 3], (int) sums[base + 4]);
                }
            }
        } finally {
            pool.shutdown();
        }
    }
}
