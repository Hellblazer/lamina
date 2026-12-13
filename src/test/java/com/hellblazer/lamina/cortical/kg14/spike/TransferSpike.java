// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14.spike;

import com.hellblazer.lamina.cortical.kg14.Kg14Circuit;
import com.hellblazer.lamina.cortical.kg14.Kg14Params;
import com.hellblazer.lamina.cortical.kg14.Kg14Selection;
import com.hellblazer.lamina.cortical.kg14.ListRecallStudy;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.SplittableRandom;

/**
 * Spike C for RDR-103 (lamina-uii), Critical Assumption 10: does KG14's masking alone let the chunk of a longer list overtake the chunk of its
 * prefix, with no habituative gate anywhere? KG14's own field, learning off, the learner's frozen weights ({@code ListRecallStudy.train} on
 * five prefix pairs per draw, ten lists), KG14's own item working memory (STORE 2) driven by the print's pulses (alpha .75, beta .75). No loop
 * from LIST PARSE, no gate: this is the open-loop field of RDR-102 and criterion (c)'s control C1 reduced to what the field does by itself.
 *
 * <p>A pair is P (2 to 4 items) and L = P plus one final item. The probe presents P's items at the print's timing, then the final item with onset
 * {@code |P| * 1.5 + d}: d is silence added to the normal inter-item gap, so d = 0 is L presented in the ordinary way. Read at the final onset
 * (before the final item acts) and 10 units after it: the largest chunk, its class (P's committed chunk, L's, another list's, or none above the
 * threshold .2), and the largest chunk of each of P and L.
 */
public final class TransferSpike {

    static final double DT = ListRecallStudy.DT;
    /** RDR-103 criterion (c)'s grid, with the delays between 1 and 8 added where the prefix chunk is still rising (reported beside the grid). */
    static final double[] DELAYS = {0, .5, 1, 1.5, 2, 2.5, 3, 3.5, 4, 5, 6, 8, 16, 32};
    static final double TIE = 1e-5; // engineering: chunks of one item set that learned together have equal weights and equal c to within float noise
    static final double AFTER = 10; // units after the final onset at which the takeover is read
    static final int PAIRS = 5;
    static final double PERIOD = Kg14Params.ALPHA + Kg14Params.BETA;

    /** Ten lists, P1 L1 P2 L2 ...: all item sets distinct, so that no two lists share a chunk identity. */
    public static int[][] pairs(int n, int seed) {
        return pairs(n, PAIRS, new SplittableRandom(seed * 1_000_003L + 12_345L)); // engineering: a hashed stream, adjacent seeds do not shift each other (lamina-lja)
    }

    /** {@link #pairs(int, int)} from the given stream, which the caller can go on drawing from (RDR-103's calibration draws the foils from it). */
    public static int[][] pairs(int n, int pairs, SplittableRandom rng) {
        while (true) {
            List<int[]> out = new ArrayList<>();
            Set<Integer> seen = new HashSet<>();
            int guard = 0;
            while (out.size() < 2 * pairs && guard++ < 1000) {
                int lp = 2 + rng.nextInt(3);
                int[] all = new int[n];
                Arrays.setAll(all, i -> i);
                for (int i = n - 1; i > 0; i--) {
                    int j = rng.nextInt(i + 1);
                    int t = all[i];
                    all[i] = all[j];
                    all[j] = t;
                }
                int[] p = Arrays.copyOf(all, lp), l = Arrays.copyOf(all, lp + 1);
                int mp = mask(p), ml = mask(l);
                if (seen.contains(mp) || seen.contains(ml)) {
                    continue;
                }
                seen.add(mp);
                seen.add(ml);
                out.add(p);
                out.add(l);
            }
            if (out.size() == 2 * pairs) {
                return out.toArray(int[][]::new);
            }
        }
    }

    private static int mask(int[] l) {
        int m = 0;
        for (int i : l) {
            m |= 1 << i;
        }
        return m;
    }

    /**
     * One reading: the largest chunk and what it is. {@code cls} by the committed chunks, tie-tolerant (P's best within {@link #TIE} of the largest is
     * P, else L's, else another chunk, none at or below .2); {@code setCls} by the leader's item set (the set of P, of L, a larger set containing P,
     * another set, none).
     */
    record Reading(int leader, float c, String cls, String setCls, int tag, float bestP, float bestL) {}

    /** What one member (a pair at a delay, or P alone) read at the final onset and after. */
    record Probe(int seed, int pair, double delay, Reading atOnset, Reading after, double crossAt) {}

    static Reading read(Kg14Circuit k, int b, int[] pc, int[] lc, int[] p, int[] l, ListRecallStudy.Trained t) {
        float[] c = k.upper().state();
        int nc = k.chunks(), batch = k.batch();
        int arg = 0;
        float max = c[b];
        for (int j = 1; j < nc; j++) {
            float v = c[j * batch + b];
            if (v > max) {
                max = v;
                arg = j;
            }
        }
        float bp = Float.NEGATIVE_INFINITY, bl = Float.NEGATIVE_INFINITY;
        for (int j : pc) {
            bp = Math.max(bp, c[j * batch + b]);
        }
        for (int j : lc) {
            bl = Math.max(bl, c[j * batch + b]);
        }
        String cls = max <= Kg14Params.THRESHOLD ? "none" : bp >= max - TIE ? "P" : bl >= max - TIE ? "L" : "other";
        int[] set = t.sets()[arg];
        int[] ps = p.clone(), ls = l.clone();
        Arrays.sort(ps);
        Arrays.sort(ls);
        String setCls;
        if (max <= Kg14Params.THRESHOLD) {
            setCls = "none";
        } else if (Arrays.equals(set, ps)) {
            setCls = "Pset";
        } else if (Arrays.equals(set, ls)) {
            setCls = "Lset";
        } else if (set.length > ps.length && contains(set, ps)) {
            setCls = "Psup";
        } else {
            setCls = "other";
        }
        return new Reading(arg, max, cls, setCls, t.tagOf()[arg], bp, bl);
    }

    private static boolean contains(int[] set, int[] sub) {
        for (int x : sub) {
            if (Arrays.binarySearch(set, x) < 0) {
                return false;
            }
        }
        return true;
    }

    record DrawOut(int seed, int unsettled, int committedPairs, List<Probe> probes, String tsv) {}

    static DrawOut draw(int seed) {
        int n = 6;
        int[][] lists = pairs(n, seed);
        var t = ListRecallStudy.train(n, seed, lists);
        int nd = DELAYS.length;
        int batch = PAIRS * nd + PAIRS; // each pair at each delay, then each P alone
        var k = new Kg14Circuit(t.frozen(), batch, Kg14Selection.PRINTED);
        k.reset();
        int[][] items = new int[batch][];
        double[][] onset = new double[batch][];
        double[] t0 = new double[batch];
        int[][] pc = new int[batch][], lc = new int[batch][];
        int[] pair = new int[batch];
        double[] delay = new double[batch];
        for (int q = 0; q < PAIRS; q++) {
            int[] p = lists[2 * q], l = lists[2 * q + 1];
            for (int e = 0; e <= nd; e++) {
                int b = e < nd ? q * nd + e : PAIRS * nd + q;
                pair[b] = q;
                pc[b] = t.committed()[2 * q];
                lc[b] = t.committed()[2 * q + 1];
                if (e < nd) { // P, then the final item after the delay
                    items[b] = l;
                    onset[b] = new double[l.length];
                    for (int i = 0; i < p.length; i++) {
                        onset[b][i] = i * PERIOD;
                    }
                    onset[b][p.length] = p.length * PERIOD + DELAYS[e];
                    t0[b] = onset[b][p.length];
                    delay[b] = DELAYS[e];
                } else { // P alone: read where the final item would have come
                    items[b] = p;
                    onset[b] = new double[p.length];
                    for (int i = 0; i < p.length; i++) {
                        onset[b][i] = i * PERIOD;
                    }
                    t0[b] = p.length * PERIOD;
                    delay[b] = -1;
                }
            }
        }
        long[] sAt = new long[batch], sAfter = new long[batch];
        long last = 0;
        for (int b = 0; b < batch; b++) {
            sAt[b] = Math.round(t0[b] / DT);
            sAfter[b] = Math.round((t0[b] + AFTER) / DT);
            last = Math.max(last, sAfter[b]);
        }
        Reading[] at = new Reading[batch], after = new Reading[batch];
        double[] crossAt = new double[batch];
        Arrays.fill(crossAt, Double.NaN);
        float[] in = k.input();
        int nc = t.chunks();
        for (long s = 0; s <= last; s++) {
            double now = s * DT;
            Arrays.fill(in, 0f);
            for (int b = 0; b < batch; b++) {
                for (int i = 0; i < items[b].length; i++) {
                    if (now >= onset[b][i] && now < onset[b][i] + Kg14Params.ALPHA) {
                        in[items[b][i] * batch + b] = 1f;
                    }
                }
                if (s == sAt[b]) {
                    at[b] = read(k, b, pc[b], lc[b], lists[2 * pair[b]], lists[2 * pair[b] + 1], t);
                }
                if (s == sAfter[b]) {
                    after[b] = read(k, b, pc[b], lc[b], lists[2 * pair[b]], lists[2 * pair[b] + 1], t);
                }
                if (s > sAt[b] && s <= sAfter[b] && Double.isNaN(crossAt[b]) && delay[b] >= 0 && lc[b].length > 0 && pc[b].length > 0) {
                    float[] c = k.upper().state();
                    float bp = Float.NEGATIVE_INFINITY, bl = Float.NEGATIVE_INFINITY;
                    for (int j : pc[b]) {
                        bp = Math.max(bp, c[j * batch + b]);
                    }
                    for (int j : lc[b]) {
                        bl = Math.max(bl, c[j * batch + b]);
                    }
                    if (bl > bp && bl > Kg14Params.THRESHOLD) {
                        crossAt[b] = now - t0[b];
                    }
                }
            }
            if (s < last) {
                k.step((float) DT);
            }
        }
        List<Probe> probes = new ArrayList<>();
        StringBuilder tsv = new StringBuilder();
        int committed = 0;
        for (int q = 0; q < PAIRS; q++) {
            boolean ok = t.committed()[2 * q].length > 0 && t.committed()[2 * q + 1].length > 0;
            committed += ok ? 1 : 0;
        }
        for (int b = 0; b < batch; b++) {
            int q = pair[b];
            boolean ok = pc[b].length > 0 && (delay[b] < 0 || lc[b].length > 0);
            probes.add(new Probe(seed, q, delay[b], at[b], after[b], crossAt[b]));
            tsv.append(String.format(Locale.ROOT, "%d\t%d\t%s\t%s\t%s\t%s\t%s\t%s\t%b\t%s\t%.4f\t%d\t%.4f\t%.4f\t%s\t%s\t%.4f\t%d\t%.4f\t%.4f\t%.3f%n", seed, q, Arrays.toString(lists[2 * q]), Arrays.toString(lists[2 * q + 1]),
                                    Arrays.toString(pc[b]), Arrays.toString(lc[b]), delay[b] < 0 ? "Palone" : String.format(Locale.ROOT, "%.1f", delay[b]), at[b].cls(), ok, at[b].setCls(), at[b].c(), at[b].tag(), at[b].bestP(), at[b].bestL(),
                                    after[b].cls(), after[b].setCls(), after[b].c(), after[b].tag(), after[b].bestP(), after[b].bestL(), crossAt[b]));
        }
        return new DrawOut(seed, t.settled() ? 0 : 1, committed, probes, tsv.toString());
    }

    static void summary(List<DrawOut> draws, boolean bySet) {
        List<String> labels = new ArrayList<>();
        for (double d : DELAYS) {
            labels.add(String.format(Locale.ROOT, "%.1f", d));
        }
        labels.add("Palone");
        for (int e = 0; e < labels.size(); e++) {
            int pairs = 0;
            int[] on = new int[5], af = new int[5];
            int transfer = 0, holds = 0, displaced = 0;
            for (var d : draws) {
                for (var p : d.probes()) {
                    boolean isAlone = p.delay() < 0;
                    if ((e == DELAYS.length) != isAlone || (!isAlone && Math.abs(p.delay() - DELAYS[e]) > 1e-9)) {
                        continue;
                    }
                    pairs++;
                    String o = bySet ? p.atOnset().setCls() : p.atOnset().cls(), f = bySet ? p.after().setCls() : p.after().cls();
                    on[idx(o)]++;
                    af[idx(f)]++;
                    String pc = bySet ? "Pset" : "P", lc = bySet ? "Lset" : "L";
                    transfer += o.equals(pc) && f.equals(lc) ? 1 : 0;
                    holds += o.equals(pc) && f.equals(pc) ? 1 : 0;
                    displaced += !p.atOnset().setCls().equals("none") && p.after().setCls().equals("Lset") && !p.atOnset().setCls().equals("Lset") ? 1 : 0;
                }
            }
            if (bySet) {
                System.out.printf(Locale.ROOT, "%s\t%d\t%d\t%d\t%d\t%d\t%d\t%d\t%d\t%d\t%d\t%d\t%d\t%d\t%d%n", labels.get(e), pairs, on[0], on[1], on[2], on[3], on[4], af[0], af[1], af[2], af[3], af[4], transfer, holds, displaced);
            } else {
                System.out.printf(Locale.ROOT, "%s\t%d\t%d\t%d\t%d\t%d\t%d\t%d\t%d\t%d%n", labels.get(e), pairs, on[0], on[1], on[3] + on[4], af[0], af[1], af[3] + af[4], transfer, holds);
            }
        }
    }

    /** 0 P or Pset, 1 L or Lset, 2 Psup, 3 other, 4 none. */
    private static int idx(String c) {
        return switch (c) {
            case "P", "Pset" -> 0;
            case "L", "Lset" -> 1;
            case "Psup" -> 2;
            case "other" -> 3;
            default -> 4;
        };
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
            List<java.util.concurrent.Future<DrawOut>> fs = new ArrayList<>();
            for (int seed : seeds) {
                fs.add(pool.submit(() -> draw(seed)));
            }
            StringBuilder tsv = new StringBuilder("seed\tpair\tP\tL\tP_chunks\tL_chunks\tdelay\tleader_at_onset\tboth_committed\tsetclass_at_onset\tc_leader_at_onset\ttag_leader_at_onset\tbestP_at_onset\tbestL_at_onset\t"
                                                  + "leader_after10\tsetclass_after10\tc_leader_after10\ttag_leader_after10\tbestP_after10\tbestL_after10\tcross_time\n");
            List<DrawOut> draws = new ArrayList<>();
            for (var f : fs) {
                var d = f.get();
                draws.add(d);
                tsv.append(d.tsv());
                System.out.printf(Locale.ROOT, "seed %d: unsettled %d, pairs with both lists committed %d of %d%n", d.seed(), d.unsettled(), d.committedPairs(), PAIRS);
            }
            Files.writeString(out.resolve("transfer.tsv"), tsv.toString());
            // summary per delay: by the committed chunks (tie-tolerant) and by the leader's item set
            System.out.println("by committed chunks (a pair without a committed chunk for P or L cannot lead as P or L and counts as a miss)");
            System.out.println("delay\tpairs\tP leads at onset\tL leads at onset\tother/none at onset\tP leads after10\tL leads after10\tother/none after10\ttransfers (P at onset, L after10)\tP holds (P at onset, P after10)");
            summary(draws, false);
            System.out.println("by the leader's item set (Pset = P's items, Lset = L's, Psup = a larger set containing P, other set, none)");
            System.out.println("delay\tpairs\tPset at onset\tLset at onset\tPsup at onset\tother at onset\tnone at onset\tPset after10\tLset after10\tPsup after10\tother after10\tnone after10\ttransfers (Pset at onset, Lset after10)\tholds (Pset at onset, Pset after10)\tany leader at onset displaced by Lset");
            summary(draws, true);
        } finally {
            pool.shutdown();
        }
    }
}
