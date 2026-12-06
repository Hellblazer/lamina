// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.DoubleAccumulator;

/**
 * Selectivity of the LIST PARSE masking field (Grossberg &amp; Pearson 2008, Eq 5) on K&amp;G 2014-style
 * fields: does the winner code the list that was presented?
 *
 * <p><b>Protocol</b> (the Fig 13 protocol of {@link ListParseFigure13Test}): the circuit at its defaults
 * (b = .7, e = .05, F = 1.25, feedback off, learning on), {@code dt = 5e-5}, items of .1 for 1 time unit
 * 5 apart, the self-rate check on. A list of length N is read at {@code t = 5N} (the end of the last
 * item's window) and again at {@code t = 5N + 5} to see whether the winner holds. The winner is the
 * largest C and counts only if it is positive.
 *
 * <p><b>Prefix sharing.</b> The working memory is not driven by the field (feedback off), but both are
 * integrated together; the state at {@code t = 5N} of a list is the state of every longer list that begins
 * with it. The runner therefore integrates the tree of lists once, copying state at each node (exact:
 * same operations, same floats, as running each list from rest), 2.5 times cheaper than 325 separate runs.
 * Branches run in parallel; each has its own circuit.
 *
 * <p>Fields: <b>S</b> = every non-empty subset of the items (one chunk per set); <b>P</b> = every ordered
 * sequence of length 1..n (one chunk per sequence). <b>learned</b> = {@code W} set to the Eq (6) instar
 * fixed point of the chunk's own sequence, {@code W_ij = d1 X_i / (d1 X_i + h1 Σ_{k≠i, k∈j} X_k)}, with
 * {@code X} the layer 4 pattern at the end of the sequence's last window (surround over the chunk's own
 * items, the default reading): the weights Eq (6) would converge to, not a fitted value.
 *
 * <p>Tests moved to {@link ListParseSubject}: 0; legacy-only: 8. The split is decided in code by
 * {@link ListParseSplitTest} (RDR-094 Step 2).
 *
 * @author Hal Hildebrand
 */
@Tag("slow") // long closed-loop experiment runs: excluded from the default build (pom surefire.excludedGroups)
class ListParseSelectivityTest {

    static final float DT = 5e-5f;
    static final int PER = 20_000;                 // steps per time unit
    static final float B = ListParseWorkingMemory.PUBLISHED_B;

    // ------------------------------------------------------------------ fields

    static List<int[]> subsets(int n) {
        var out = new ArrayList<int[]>();
        for (int size = 1; size <= n; size++) {
            for (int mask = 1; mask < (1 << n); mask++) {
                if (Integer.bitCount(mask) != size) continue;
                var s = new int[size];
                int q = 0;
                for (int i = 0; i < n; i++) if ((mask >> i & 1) != 0) s[q++] = i;
                out.add(s);
            }
        }
        return out;
    }

    static List<int[]> sequences(int n, int minLen, int maxLen) {
        var out = new ArrayList<int[]>();
        for (int len = minLen; len <= maxLen; len++) permute(n, len, new int[len], 0, 0, out);
        return out;
    }

    private static void permute(int n, int len, int[] cur, int depth, int used, List<int[]> out) {
        if (depth == len) { out.add(cur.clone()); return; }
        for (int i = 0; i < n; i++) {
            if ((used >> i & 1) != 0) continue;
            cur[depth] = i;
            permute(n, len, cur, depth + 1, used | 1 << i, out);
        }
    }

    static int mask(int[] items) {
        int m = 0;
        for (int i : items) m |= 1 << i;
        return m;
    }

    /** Layer 4 at the end of {@code seq}'s last window, working memory alone (feedback off). */
    static float[] stored(int n, int[] seq) {
        var wm = new ListParseWorkingMemory(n);
        var in = new float[n];
        for (int s = 0; s < 5 * seq.length * PER; s++) {
            Arrays.fill(in, 0f);
            int k = s / (5 * PER);
            if (k < seq.length && s % (5 * PER) < PER) in[seq[k]] = 0.1f;
            wm.step(in, DT);
        }
        return wm.x().clone();
    }

    /** Layer 6 at the end of {@code seq}'s last window, working memory alone (feedback off). */
    static float[] storedY(int n, int[] seq) {
        var wm = new ListParseWorkingMemory(n);
        var in = new float[n];
        for (int s = 0; s < 5 * seq.length * PER; s++) {
            Arrays.fill(in, 0f);
            int k = s / (5 * PER);
            if (k < seq.length && s % (5 * PER) < PER) in[seq[k]] = 0.1f;
            wm.step(in, DT);
        }
        return wm.y().clone();
    }

    /**
     * Eqs (6) and (8) integrated in double alongside the production trajectory, as drift from the starting
     * weights: {@code shW}, {@code shM} (row-major [chunk*nItems+item]) hold {@code W - baseW}, {@code M - baseM}.
     * Reads the production state at time t and does not feed back into it, so drift below the float32
     * resolution of .001 stays visible. Same rates as {@link ListParseMaskingField#step}.
     */
    static void shadowStep(ListParseMaskingField f, int[][] members, float[] x, float[] y, float[] baseW,
                           float[] baseM, double[] shW, double[] shM, double dt) {
        var p = f.params();
        int n = f.getItemCount();
        var in = p.inputFromLayer6() ? y : x;
        double sumAll = 0;
        if (p.surroundAllItems()) for (int i = 0; i < n; i++) sumAll += in[i];
        double h3 = Math.pow(p.f2Half(), 3);
        for (int j = 0; j < members.length; j++) {
            double c = f.c()[j];
            if (c <= 0) continue;
            double gate = c * c * c / (h3 + c * c * c);
            double connected = 0;
            for (int i : members[j]) connected += in[i];
            double total = p.surroundAllItems() ? sumAll : connected;
            int row = j * n;
            for (int i : members[j]) {
                double w = baseW[row + i] + shW[row + i];
                shW[row + i] += dt * p.a1() * gate * ((1 - w) * p.d1() * in[i] - p.h1() * w * (total - in[i]));
            }
            for (int i = 0; i < n; i++) {
                double m = baseM[row + i] + shM[row + i];
                shM[row + i] += dt * p.a2() * gate * (y[i] - m);
            }
        }
    }

    /** {@code W_ij = d1 X_i / (d1 X_i + h1 Σ_{k≠i, k∈J} X_k)} for each chunk's own items; row j, item i. */
    static float[][] instarFixedPoints(int n, List<int[]> chunks, ListParseMaskingField.Params p) {
        var w = new float[chunks.size()][n];
        for (int j = 0; j < chunks.size(); j++) {
            var seq = chunks.get(j);
            var x = stored(n, seq);
            double sum = 0;
            for (int i : seq) sum += x[i];
            for (int i : seq) w[j][i] = (float) (p.d1() * x[i] / (p.d1() * x[i] + p.h1() * (sum - x[i])));
        }
        return w;
    }

    // ------------------------------------------------------------------ the tree runner

    /** C at the end of the last window and 5 time units later, one list. */
    record Read(float[] c, float[] cLater) {}

    static final class Experiment {
        final String name;
        final int nItems;
        final List<int[]> chunks;
        final float[][] initialW;                  // null: W = .001 as constructed
        final float[][] initialM;                  // null: M = .001 as constructed
        final boolean feedback;                    // the Eq (3) top-down term into layer 6
        /** Per list at t = 5N: peak f2, peak C, peak feedback, max |W - W0|, max |M - M0|. */
        final Map<List<Integer>, double[]> stats = new ConcurrentHashMap<>();
        private float[] baseW, baseM;
        private int[][] members;
        ListParseMaskingField.Params params = ListParseMaskingField.Params.published();
        final Map<List<Integer>, Read[]> reads = new ConcurrentHashMap<>();
        final DoubleAccumulator maxRateDt = new DoubleAccumulator(Math::max, 0);
        long millis;
        float dt = DT;                             // the step; steps per time unit follow
        int per = PER;

        /** The same configuration, not yet run, at step {@code step}. */
        Experiment again(String newName, float step) {
            return new Experiment(newName, nItems, chunks, initialW, initialM, feedback).withParams(params).withDt(step);
        }

        /** Masking-field constants other than the published ones (set before {@link #run}). */
        Experiment withParams(ListParseMaskingField.Params p) {
            this.params = p;
            return this;
        }

        /** Run at step {@code dt} (a time unit is then {@code round(1/dt)} steps). */
        Experiment withDt(float step) {
            this.dt = step;
            this.per = Math.round(1f / step);
            return this;
        }

        Experiment(String name, int nItems, List<int[]> chunks, float[][] initialW) {
            this(name, nItems, chunks, initialW, null, false);
        }

        Experiment(String name, int nItems, List<int[]> chunks, float[][] initialW, float[][] initialM,
                   boolean feedback) {
            this.name = name;
            this.nItems = nItems;
            this.chunks = chunks;
            this.initialW = initialW;
            this.initialM = initialM;
            this.feedback = feedback;
        }

        ListParseCircuit fresh() {
            var circ = new ListParseCircuit(new ListParseWorkingMemory(nItems, ListParseWorkingMemory.PUBLISHED_E,
                                                                       ListParseWorkingMemory.PUBLISHED_F, B),
                                            new ListParseMaskingField(nItems, chunks.toArray(new int[0][]), params),
                                            feedback);
            var f = circ.field();
            if (initialW != null) {
                for (int j = 0; j < chunks.size(); j++) {
                    for (int i : chunks.get(j)) f.w()[j * nItems + i] = initialW[j][i];
                }
            }
            if (initialM != null) {
                for (int j = 0; j < chunks.size(); j++) {
                    for (int i = 0; i < nItems; i++) f.m()[j * nItems + i] = initialM[j][i];
                }
            }
            return circ;
        }

        ListParseCircuit copy(ListParseCircuit from) {
            var to = fresh();
            System.arraycopy(from.memory().x(), 0, to.memory().x(), 0, nItems);
            System.arraycopy(from.memory().y(), 0, to.memory().y(), 0, nItems);
            System.arraycopy(from.field().c(), 0, to.field().c(), 0, chunks.size());
            System.arraycopy(from.field().w(), 0, to.field().w(), 0, from.field().w().length);
            System.arraycopy(from.field().m(), 0, to.field().m(), 0, from.field().m().length);
            return to;
        }

        /** Five time units: item {@code item} for the first one (or none, when negative), then silence. */
        void window(ListParseCircuit c, int item) { window(c, item, new double[3], null, null); }

        /**
         * As above; {@code peak} = running max of f2, C and the top-down feedback, updated in place;
         * {@code shW}, {@code shM}, when not null, the double shadow drift of W and M ({@link #shadowStep}).
         */
        void window(ListParseCircuit c, int item, double[] peak, double[] shW, double[] shM) {
            var in = new float[nItems];
            var f = c.field();
            var fb = new float[nItems];
            double rate = 0;
            for (int s = 0; s < 5 * per; s++) {
                Arrays.fill(in, 0f);
                if (item >= 0 && s < per) in[item] = 0.1f;
                if (s % 100 == 0) {
                    for (int j = 0; j < f.getChunkCount(); j++) {
                        rate = Math.max(rate, ListParseFigure13Test.selfRateStep(f, j, f.c()[j], dt));
                        peak[0] = Math.max(peak[0], f.f2(f.c()[j]));
                        peak[1] = Math.max(peak[1], f.c()[j]);
                    }
                    f.feedback(fb);
                    for (float v : fb) peak[2] = Math.max(peak[2], v);
                }
                if (shW != null) shadowStep(f, members, c.memory().x(), c.memory().y(), baseW, baseM, shW, shM, dt);
                c.step(in, dt);
            }
            maxRateDt.accumulate(rate);
        }

        /** A fresh circuit; records its starting weights as the baseline for drift. */
        ListParseCircuit prepare() {
            var root = fresh();
            baseW = root.field().w().clone();
            baseM = root.field().m().clone();
            members = chunks.toArray(new int[0][]);
            return root;
        }

        void run(int maxLen) {
            long t0 = System.nanoTime();
            var root = prepare();
            expand(root, new int[0], maxLen, new double[3], new double[baseW.length], new double[baseM.length]);
            millis = (System.nanoTime() - t0) / 1_000_000;
        }

        private void expand(ListParseCircuit at, int[] prefix, int maxLen, double[] peakIn, double[] shWIn, double[] shMIn) {
            var tasks = new ArrayList<Runnable>();
            for (int item = 0; item < nItems; item++) {
                if ((mask(prefix) >> item & 1) != 0) continue;
                final int it = item;
                tasks.add(() -> {
                    var c = copy(at);
                    var pk = peakIn.clone();
                    var shW = shWIn.clone();
                    var shM = shMIn.clone();
                    window(c, it, pk, shW, shM);
                    var p = Arrays.copyOf(prefix, prefix.length + 1);
                    p[prefix.length] = it;
                    double dw = 0, dm = 0;
                    for (int q = 0; q < baseW.length; q++) dw = Math.max(dw, Math.abs(c.field().w()[q] - baseW[q]));
                    for (int q = 0; q < baseM.length; q++) dm = Math.max(dm, Math.abs(c.field().m()[q] - baseM[q]));
                    double sw = 0, sm = 0;
                    for (double v : shW) sw = Math.max(sw, Math.abs(v));
                    for (double v : shM) sm = Math.max(sm, Math.abs(v));
                    stats.put(key(p), new double[]{pk[0], pk[1], pk[2], dw, dm, sw, sm});
                    var first = c.field().c().clone();
                    var later = copy(c);
                    window(later, -1);
                    reads.put(key(p), new Read[]{new Read(first, later.field().c().clone())});
                    if (p.length < maxLen) expand(c, p, maxLen, pk, shW, shM);
                });
            }
            tasks.parallelStream().forEach(Runnable::run);
        }

        Read read(int[] list) { return reads.get(key(list))[0]; }
    }

    static List<Integer> key(int[] list) {
        var k = new ArrayList<Integer>();
        for (int i : list) k.add(i);
        return k;
    }

    static int argmax(float[] c) {
        int b = 0;
        for (int j = 1; j < c.length; j++) if (c[j] > c[b]) b = j;
        return b;
    }

    // ------------------------------------------------------------------ analysis

    static String show(int[] a) { return Arrays.toString(a).replace(" ", ""); }

    /** Per-N counts: lists, positive, set-correct, set-correct at +5, winner held, order-correct. */
    record Score(int[][] tally, int misses, int missesSupersets, int missesShorter, int missesSameSize,
                 double[] ampMin, double[] ampMax) {
        int setHits(int n) { return tally[n][2]; }
        int orderHits(int n) { return tally[n][5]; }
    }

    /** Score one experiment; prints the per-N rates, the amplitudes and the confusions. */
    static Score score(Experiment e, int maxLen, boolean ordered) { return score(e, maxLen, ordered, true); }

    static Score score(Experiment e, int maxLen, boolean ordered, boolean showConfusions) {
        var tally = new int[maxLen + 1][6];
        var confusions = new TreeMap<String, Integer>();
        var category = new TreeMap<String, Integer>();
        var ampMin = new double[maxLen + 1];
        var ampMax = new double[maxLen + 1];
        Arrays.fill(ampMin, Double.MAX_VALUE);
        int misses = 0, supersets = 0, shorter = 0, same = 0;
        var lists = sequences(e.nItems, 1, maxLen);
        for (var list : lists) {
            int n = list.length;
            var r = e.read(list);
            int w = argmax(r.c()), w2 = argmax(r.cLater());
            var t = tally[n];
            t[0]++;
            boolean pos = r.c()[w] > 0f;
            if (pos) t[1]++;
            boolean hit = pos && mask(e.chunks.get(w)) == mask(list);
            if (hit) t[2]++;
            if (r.cLater()[w2] > 0f && mask(e.chunks.get(w2)) == mask(list)) t[3]++;
            if (w == w2) t[4]++;
            else confusions.merge("N=" + n + " " + show(list) + " winner changes by +5: " + show(e.chunks.get(w)) + " -> "
                                  + show(e.chunks.get(w2)), 1, Integer::sum);
            if (ordered && pos && Arrays.equals(e.chunks.get(w), list)) t[5]++;
            if (pos) { ampMin[n] = Math.min(ampMin[n], r.c()[w]); ampMax[n] = Math.max(ampMax[n], r.c()[w]); }
            if (!hit) {
                misses++;
                var win = e.chunks.get(w);
                boolean superset = (mask(win) & mask(list)) == mask(list);
                String cat;
                if (!pos) cat = "no positive winner";
                else if (win.length < n) { cat = "shorter winner (a smaller chunk steals the list)"; shorter++; }
                else if (win.length > n) { cat = "longer winner (a larger chunk steals the list)" + (superset ? ", superset of the list" : ", not a superset"); if (superset) supersets++; }
                else { cat = "same size, wrong set"; same++; }
                category.merge("N=" + n + " " + cat, 1, Integer::sum);
                confusions.merge("N=" + n + " " + show(list) + " -> " + show(win), 1, Integer::sum);
            }
        }
        System.out.println(String.format("== %s: %d chunks, %d lists, %d ms, max self-rate*dt %.3f", e.name, e.chunks.size(),
                                         lists.size(), e.millis, e.maxRateDt.get()));
        for (int n = 1; n <= maxLen; n++) {
            var t = tally[n];
            System.out.println(String.format("   N=%d lists %3d positive %3d set-correct %3d (%.1f%%) at +5: %3d held: %3d winner C %.2e..%.2e%s",
                                             n, t[0], t[1], t[2], 100.0 * t[2] / t[0], t[3], t[4], ampMin[n], ampMax[n],
                                             ordered ? String.format(" order-correct %3d (%.1f%%, chance %.1f%%)", t[5],
                                                                     100.0 * t[5] / t[0], 100.0 / factorial(n)) : ""));
        }
        category.forEach((k, v) -> System.out.println("   miss " + k + ": " + v));
        if (showConfusions) confusions.forEach((k, v) -> System.out.println("   confusion " + k + (v > 1 ? " x" + v : "")));
        return new Score(tally, misses, supersets, shorter, same, ampMin, ampMax);
    }

    static int factorial(int n) { return n <= 1 ? 1 : n * factorial(n - 1); }

    // ------------------------------------------------------------------ experiments

    @Test
    @DisplayName("S4: subset field, W = .001, 64 lists")
    void s4() {
        var e = new Experiment("S4", 4, subsets(4), null);
        e.run(4);
        var sc = score(e, 4, false);
        assertStable(e);
        assertAllPositiveAndHeld(sc, 4);
        // measured: a subset field picks the right set only when the list is nearly the whole alphabet
        assertArrayEquals(new int[]{0, 0, 24, 24}, setHits(sc, 4), "set-correct per N=1..4 (of 4, 12, 24, 24)");
        assertEquals(sc.misses(), sc.missesSupersets(), "every miss is a longer chunk that contains the list");
    }

    @Test
    @Disabled("The coordinator's prediction (uniform W selects by item set: a winner of the wrong size or set falsifies it) "
              + "is falsified for N <= n-2. Measured at dt 5e-5, b .7: S4 set-correct 0/4, 0/12, 24/24, 24/24 for N=1..4; "
              + "S5 0/5, 0/20, 0/60, 120/120, 120/120. Every miss is a longer chunk containing the list.")
    @DisplayName("Prediction: uniform W selects the chunk with the list's item set, every list (falsified)")
    void predictionSetSelectivity() {
        var e = new Experiment("S4", 4, subsets(4), null);
        e.run(4);
        var sc = score(e, 4, false);
        assertArrayEquals(new int[]{4, 12, 24, 24}, setHits(sc, 4));
    }

    static int[] setHits(Score sc, int maxLen) {
        var h = new int[maxLen];
        for (int n = 1; n <= maxLen; n++) h[n - 1] = sc.setHits(n);
        return h;
    }

    static void assertStable(Experiment e) {
        assertTrue(e.maxRateDt.get() < 1.5, e.name + ": Euler self-rate*dt " + e.maxRateDt.get() + " must stay under 1.5");
    }

    static void assertAllPositiveAndHeld(Score sc, int maxLen) {
        for (int n = 1; n <= maxLen; n++) {
            assertEquals(sc.tally()[n][0], sc.tally()[n][1], "N=" + n + ": the winner is positive for every list");
            assertEquals(sc.tally()[n][0], sc.tally()[n][4], "N=" + n + ": the same winner 5 time units later");
        }
    }

    static void assertPositive(Score sc, int maxLen) {
        for (int n = 1; n <= maxLen; n++) {
            assertEquals(sc.tally()[n][0], sc.tally()[n][1], "N=" + n + ": the winner is positive for every list");
        }
    }

    @Test
    @DisplayName("P4: sequence field, W = .001, 64 lists")
    void p4() {
        var e = new Experiment("P4", 4, sequences(4, 1, 4), null);
        e.run(4);
        var sc = score(e, 4, true);
        ties(e, 4);
        assertStable(e);
        assertPositive(sc, 4);
        assertEquals(10, sc.tally()[2][4], "N=2: the winner holds for 10 of 12 lists; the other 2 change chunk by +5");
        assertEquals(24, sc.tally()[3][4]);
        assertEquals(24, sc.tally()[4][4]);
        assertArrayEquals(new int[]{0, 0, 24, 24}, setHits(sc, 4), "set-correct per N=1..4");
        assertEquals(sc.misses(), sc.missesSupersets());
        assertEquals(0, sc.orderHits(1) + sc.orderHits(2), "N=1,2: no chunk of the list's own order can win");
    }

    @Test
    @DisplayName("P4-learned: sequence field, W at the Eq (6) instar fixed point, 64 lists")
    void p4Learned() {
        var chunks = sequences(4, 1, 4);
        var e = new Experiment("P4-learned", 4, chunks, instarFixedPoints(4, chunks, ListParseMaskingField.Params.published()));
        e.run(4);
        var sc = score(e, 4, true);
        assertStable(e);
        assertAllPositiveAndHeld(sc, 4);
        assertArrayEquals(new int[]{4, 0, 0, 0}, setHits(sc, 4), "set-correct per N=1..4");
        assertEquals(sc.misses(), sc.missesShorter(), "every miss is a shorter chunk: the first item's singleton");
        for (var list : sequences(4, 2, 4)) {
            var w = e.chunks.get(argmax(e.read(list).c()));
            assertArrayEquals(new int[]{list[0]}, w, "the winner for " + show(list) + " is its first item's singleton");
        }
    }

    @Test
    @DisplayName("S5: subset field, W = .001, 325 lists (held out)")
    void s5() {
        var e = new Experiment("S5", 5, subsets(5), null);
        e.run(5);
        var sc = score(e, 5, false);
        assertStable(e);
        assertAllPositiveAndHeld(sc, 5);
        assertArrayEquals(new int[]{0, 0, 0, 120, 120}, setHits(sc, 5), "set-correct per N=1..5 (of 5, 20, 60, 120, 120)");
        assertEquals(sc.misses(), sc.missesSupersets());
    }

    @Test
    @DisplayName("P5-learned: 325 sequences, W at the Eq (6) instar fixed point, 325 lists (held out; heavy)")
    @EnabledIfSystemProperty(named = "selectivity.p5", matches = "true")
    void p5Learned() {
        var chunks = sequences(5, 1, 5);
        var e = new Experiment("P5-learned", 5, chunks, instarFixedPoints(5, chunks, ListParseMaskingField.Params.published()));
        e.run(5);
        score(e, 5, true);
        assertStable(e);
    }

    @Test
    @DisplayName("P4 tie breaking: the permutations of one set start equal and are split by rounding, not by order")
    void p4TieBreaking() {
        // (1) time course of the 24 permutations of {0,1,2,3} when the list [0,1,2,3] is presented
        var chunks = sequences(4, 1, 4);
        var e = new Experiment("P4-trace", 4, chunks, null);
        var circ = e.fresh();
        var f = circ.field();
        var group = new ArrayList<Integer>();
        for (int j = 0; j < chunks.size(); j++) if (chunks.get(j).length == 4) group.add(j);
        var in = new float[4];
        System.out.println("== P4 tie time course, list [0,1,2,3], the 24 permutations of {0,1,2,3}");
        for (int s = 0; s < 25 * PER; s++) {
            Arrays.fill(in, 0f);
            int k = s / (5 * PER);
            if (k < 4 && s % (5 * PER) < PER) in[k] = 0.1f;
            circ.step(in, DT);
            if ((s + 1) % (2 * PER) == 0 || (s + 1) == 25 * PER) {
                float lo = Float.MAX_VALUE, hi = -Float.MAX_VALUE;
                int pos = 0;
                for (int j : group) { lo = Math.min(lo, f.c()[j]); hi = Math.max(hi, f.c()[j]); if (f.c()[j] > 0) pos++; }
                System.out.println(String.format("   t=%5.1f max %.4e min %.4e positive %2d of 24 winner %s", (s + 1) / (double) PER,
                                                 hi, lo, pos, show(chunks.get(argmax(f.c())))));
            }
        }
        // (2) the same lists on the same field with the chunks enumerated in reverse
        var fwd = new Experiment("P4", 4, chunks, null);
        fwd.run(4);
        var rev = new Experiment("P4-reversed", 4, reversed(chunks), null);
        rev.run(4);
        int differ = 0, orderFwd = 0, orderRev = 0, setRev = 0, n34 = 0;
        for (var list : sequences(4, 3, 4)) {
            n34++;
            var wf = fwd.chunks.get(argmax(fwd.read(list).c()));
            var wr = rev.chunks.get(argmax(rev.read(list).c()));
            if (!Arrays.equals(wf, wr)) differ++;
            if (Arrays.equals(wf, list)) orderFwd++;
            if (Arrays.equals(wr, list)) orderRev++;
            if (mask(wr) == mask(list)) setRev++;
        }
        System.out.println(String.format("   N=3,4 (%d lists): winner permutation differs between forward and reversed"
                                         + " enumeration in %d; order-correct forward %d, reversed %d; set-correct reversed %d",
                                         n34, differ, orderFwd, orderRev, setRev));
        var sc = score(rev, 4, true);
        assertArrayEquals(new int[]{0, 0, 24, 24}, setHits(sc, 4), "reversed enumeration: same set-correct counts");
        assertTrue(differ > 0, "the winning permutation depends on the enumeration order: it is rounding, not list order");
    }

    static List<int[]> reversed(List<int[]> a) {
        var r = new ArrayList<>(a);
        java.util.Collections.reverse(r);
        return r;
    }

    @Test
    @DisplayName("Eq (6) at the Fig 13 amplitudes: how long the instar rule takes to reach its fixed point, f2(C) ~ 1e-6")
    void eq6ConvergenceTime() {
        var chunks = sequences(4, 1, 4);
        var p = ListParseMaskingField.Params.published();
        System.out.println("== Eq (6) convergence at the P4 uniform-W amplitudes (list = the chunk's own sequence 0..N-1)");
        double fewest = Double.MAX_VALUE;
        for (int n = 1; n <= 4; n++) {
            var seq = new int[n];
            for (int i = 0; i < n; i++) seq[i] = i;
            int idx = -1;
            for (int j = 0; j < chunks.size(); j++) if (Arrays.equals(chunks.get(j), seq)) idx = j;
            var e = new Experiment("tmp", 4, chunks, null);
            var circ = e.fresh();
            var f = circ.field();
            var in = new float[4];
            double[] lam = new double[n];
            double peakGate = 0, cPeak = 0;
            for (int s = 0; s < (5 * n + 5) * PER; s++) {
                Arrays.fill(in, 0f);
                int k = s / (5 * PER);
                if (k < n && s % (5 * PER) < PER) in[seq[k]] = 0.1f;
                var x = circ.memory().x();
                double cj = Math.max(f.c()[idx], 0);
                double gate = Math.pow(cj, 3) / (Math.pow(p.f2Half(), 3) + Math.pow(cj, 3));
                peakGate = Math.max(peakGate, gate);
                cPeak = Math.max(cPeak, cj);
                double sum = 0;
                for (int i : seq) sum += x[i];
                for (int q = 0; q < n; q++) lam[q] += DT * gate * (p.d1() * x[seq[q]] + p.h1() * (sum - x[seq[q]]));
                circ.step(in, DT);
            }
            var xs = stored(4, seq);
            double sum = 0;
            for (int i : seq) sum += xs[i];
            var sb = new StringBuilder(String.format("   N=%d own chunk peak C %.2e peak f2 %.2e; per presentation (%d time units):",
                                                     n, cPeak, peakGate, 5 * n + 5));
            double slowest = Double.MAX_VALUE, fastest = 0;
            for (int q = 0; q < n; q++) {
                double wStar = p.d1() * xs[seq[q]] / (p.d1() * xs[seq[q]] + p.h1() * (sum - xs[seq[q]]));
                sb.append(String.format(" [item %d W*=%.3f Lambda=%.2e]", seq[q], wStar, lam[q]));
                slowest = Math.min(slowest, lam[q]);
                fastest = Math.max(fastest, lam[q]);
            }
            double w0 = p.wInit();
            // W(n) = W* - (W* - W0) exp(-n Lambda): within 1% of W* after ln(100 (W*-W0)/W*) / Lambda presentations
            double n99 = Math.log(100.0) / slowest;
            fewest = Math.min(fewest, Math.log(100.0) / fastest);
            System.out.println(sb);
            System.out.println(String.format("      presentations to reach 99%% of the way: %.2e (fastest item) .. %.2e (slowest), "
                                             + "= %.2e .. %.2e time units",
                                             Math.log(100.0) / fastest, n99, Math.log(100.0) / fastest * (5 * n + 5), n99 * (5 * n + 5)));
        }
        assertTrue(fewest > 1e5, "Eq (6) at these amplitudes needs more than 1e5 presentations; measured fewest " + fewest);
    }

    /** The permutations of the list's set: equal C to float precision? What breaks the tie? */
    static void ties(Experiment e, int maxLen) {
        var lists = sequences(e.nItems, 1, maxLen);
        var exact = new int[maxLen + 1];
        var total = new int[maxLen + 1];
        var winnerFirst = new int[maxLen + 1];
        var maxSpread = new double[maxLen + 1];
        for (var list : lists) {
            int n = list.length;
            var c = e.read(list).c();
            float lo = Float.MAX_VALUE, hi = -Float.MAX_VALUE;
            int firstInGroup = -1;
            for (int j = 0; j < e.chunks.size(); j++) {
                if (mask(e.chunks.get(j)) != mask(list)) continue;
                if (firstInGroup < 0) firstInGroup = j;
                lo = Math.min(lo, c[j]);
                hi = Math.max(hi, c[j]);
            }
            total[n]++;
            if (lo == hi) exact[n]++;
            if (argmax(c) == firstInGroup) winnerFirst[n]++;
            maxSpread[n] = Math.max(maxSpread[n], (hi - lo) / hi);
        }
        for (int n = 1; n <= maxLen; n++) {
            System.out.println(String.format("   ties N=%d: %d of %d lists have all %d permutations exactly equal; max relative"
                                             + " spread %.2e; winner is the lexicographically first permutation in %d",
                                             n, exact[n], total[n], factorial(n), maxSpread[n], winnerFirst[n]));
        }
    }
}
