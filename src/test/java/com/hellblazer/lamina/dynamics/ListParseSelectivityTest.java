// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics;

import com.hellblazer.lamina.cortical.listparse.ListParseDescription;
import com.hellblazer.lamina.cortical.listparse.ListParseParams;
import com.hellblazer.lamina.cortical.pathway.Precision;
import com.hellblazer.lamina.dynamics.ListParseSubject.Impl;
import com.hellblazer.lamina.dynamics.ListParseSubject.Kit;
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
 * <p><b>Lists run alone.</b> Each list runs from rest on a fresh circuit with naive weights, in parallel with the
 * others, and is read at {@code t = 5N} and {@code 5N + 5}. (The legacy runner shared prefixes by copying state at
 * each node of the tree of lists; a kit circuit with a law carries its weight compensation inside the law, so a
 * copy of a learning circuit is not offered and each list is integrated whole.)
 *
 * <p>Fields: <b>S</b> = every non-empty subset of the items (one chunk per set); <b>P</b> = every ordered
 * sequence of length 1..n (one chunk per sequence). <b>learned</b> = {@code W} set to the Eq (6) instar
 * fixed point of the chunk's own sequence, {@code W_ij = d1 X_i / (d1 X_i + h1 Σ_{k≠i, k∈j} X_k)}, with
 * {@code X} the layer 4 pattern at the end of the sequence's last window (surround over the chunk's own
 * items, the legacy reading; the kit's eq 6 sums over every item, so these are not its fixed points): the weights the
 * own-items reading would converge to, not a fitted value.
 *
 * <p>The circuit is the kit circuit with eqs 6 and 8 attached (RDR-099 Phase 4): {@link Experiment} builds it with
 * the law in {@link Precision#COMPENSATED}, the production state, and runs each list on its own from naive weights.
 * Each list is a path of windows, so the peaks and the double shadow follow the path as the shared tree did.
 *
 * @author Hal Hildebrand
 */
@Tag("slow") // long closed-loop experiment runs: excluded from the default build (pom surefire.excludedGroups)
@org.junit.jupiter.api.extension.ExtendWith(ListParseSubject.InertChunks.class) // every working-memory subject keeps its chunk at exactly 0
class ListParseSelectivityTest {

    static final float DT = 5e-5f;
    static final int PER = 20_000;                 // steps per time unit
    static final float B = ListParseParams.B;
    /** A zero M cannot be a tap of the kit's sparse M; entries of M* that are 0 are set to this (engineering: 27 orders under M = .001). */
    static final float M_FLOOR = 1e-30f;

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
        var wm = runAlone(n, seq);
        return wm.x();
    }

    /** Layer 6 at the end of {@code seq}'s last window, working memory alone (feedback off). */
    static float[] storedY(int n, int[] seq) {
        return runAlone(n, seq).y();
    }

    private static Kit runAlone(int n, int[] seq) {
        var wm = Impl.workingMemory(n, B);
        var in = new float[n];
        for (int s = 0; s < 5 * seq.length * PER; s++) {
            Arrays.fill(in, 0f);
            int k = s / (5 * PER);
            if (k < seq.length && s % (5 * PER) < PER) in[seq[k]] = 0.1f;
            wm.step(in, DT);
        }
        return wm;
    }

    /**
     * Eqs (6) and (8) integrated in double alongside the production trajectory, as drift from the starting
     * weights: {@code shW}, {@code shM} (row-major [chunk*nItems+item]) hold {@code W - baseW}, {@code M - baseM}.
     * Reads the production state at time t and does not feed back into it, so drift below the float32
     * resolution of .001 stays visible. The same rates as the law: eq 6 sums over every item k != i (G08 as
     * printed), eq 8 follows Y, both gated by f2 of eq 7 on {@code [C]+}.
     */
    static void shadowStep(Kit f, int[][] members, float[] x, float[] y, float[] baseW, float[] baseM, double[] shW,
                           double[] shM, double dt) {
        int n = x.length;
        double sumAll = 0;
        for (int i = 0; i < n; i++) sumAll += x[i];
        double h3 = Math.pow(ListParseParams.F2_HALF, 3);
        for (int j = 0; j < members.length; j++) {
            double c = f.c(j);
            if (c <= 0) continue;
            double gate = c * c * c / (h3 + c * c * c);
            int row = j * n;
            for (int i : members[j]) {
                double w = baseW[row + i] + shW[row + i];
                shW[row + i] += dt * ListParseParams.INSTAR_RATE * gate
                                * ((1 - w) * ListParseParams.INSTAR_GAIN * x[i]
                                   - ListParseParams.INSTAR_COMPETITION * w * (sumAll - x[i]));
            }
            for (int i = 0; i < n; i++) {
                double m = baseM[row + i] + shM[row + i];
                shM[row + i] += dt * ListParseParams.OUTSTAR_RATE * gate * (y[i] - m);
            }
        }
    }

    /**
     * {@code W_ij = d1 X_i / (d1 X_i + h1 Σ_{k≠i, k∈J} X_k)} for each chunk's own items; row j, item i. This is the
     * own-items fixed point of the legacy reading, not the kit's: the kit's eq 6 sums its competition over every item
     * ({@code Σ_{k≠i}}, as printed), so with the gate open W moves off these values once items outside the chunk are on.
     */
    static float[][] instarFixedPoints(int n, List<int[]> chunks) {
        var w = new float[chunks.size()][n];
        for (int j = 0; j < chunks.size(); j++) {
            var seq = chunks.get(j);
            var x = stored(n, seq);
            double sum = 0;
            for (int i : seq) sum += x[i];
            for (int i : seq) w[j][i] = (float) (ListParseParams.INSTAR_GAIN * x[i] / (ListParseParams.INSTAR_GAIN * x[i] + ListParseParams.INSTAR_COMPETITION * (sum - x[i])));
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
        /** Per list at t = 5N: peak f2, peak C, peak feedback, max |W - W0|, max |M - M0|, double shadow of both. */
        final Map<List<Integer>, double[]> stats = new ConcurrentHashMap<>();
        private float[] baseW, baseM;
        private int[][] members;
        ListParseParams params = ListParseParams.published();
        Precision precision = Precision.COMPENSATED;
        boolean law = true;                        // false: the frozen circuit, no eqs 6 and 8 (the bit-identical frozen path)
        final Map<List<Integer>, Read[]> reads = new ConcurrentHashMap<>();
        final DoubleAccumulator maxRateDt = new DoubleAccumulator(Math::max, 0);
        long millis;
        float dt = DT;                             // the step; steps per time unit follow
        int per = PER;

        /** The same configuration, not yet run, at step {@code step}. */
        Experiment again(String newName, float step) {
            return new Experiment(newName, nItems, chunks, initialW, initialM, feedback).withParams(params)
                                                                                         .withPrecision(precision)
                                                                                         .withLaw(law)
                                                                                         .withDt(step);
        }

        /** Constants other than the published ones (set before {@link #run}). */
        Experiment withParams(ListParseParams p) {
            this.params = p;
            return this;
        }

        /** The precision of the law's weights: COMPENSATED is the production state, PLAIN_FP32 the absorbing path. */
        Experiment withPrecision(Precision p) {
            this.precision = p;
            return this;
        }

        /** With {@code false}, the circuit is built with no law: W and M stay at their starting values. */
        Experiment withLaw(boolean attached) {
            this.law = attached;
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

        /** The circuit with eqs 6 and 8 attached (unless {@link #withLaw}), from naive weights or the given W and M. */
        Kit fresh() {
            int nc = chunks.size();
            int[][] ch = chunks.toArray(new int[0][]);
            var p = params.withTopDown(feedback);
            var base = ListParseDescription.of(nItems, ch, p);
            float[] w = base.w(), m = base.m();
            if (initialW != null) {
                for (int j = 0; j < nc; j++) for (int i : ch[j]) w[i * nc + j] = initialW[j][i];
            }
            if (initialM != null) {
                for (int j = 0; j < nc; j++) {
                    for (int i = 0; i < nItems; i++) m[j * nItems + i] = initialM[j][i] == 0f ? M_FLOOR : initialM[j][i];
                }
            }
            var d = new ListParseDescription(nItems, ch, w, m, p);
            return law ? Impl.learning(d, precision) : Impl.build(d);
        }

        /** Five time units: item {@code item} for the first one (or none, when negative), then silence. */
        void window(Kit c, int item) { window(c, item, new double[3], null, null); }

        /**
         * As above; {@code peak} = running max of f2, C and the top-down feedback, updated in place;
         * {@code shW}, {@code shM}, when not null, the double shadow drift of W and M ({@link #shadowStep}).
         */
        void window(Kit c, int item, double[] peak, double[] shW, double[] shM) {
            var in = new float[nItems];
            var fb = new float[nItems];
            var x = new float[nItems];
            var y = new float[nItems];
            double rate = 0;
            for (int s = 0; s < 5 * per; s++) {
                Arrays.fill(in, 0f);
                if (item >= 0 && s < per) in[item] = 0.1f;
                if (s % 100 == 0) {
                    for (int j = 0; j < chunks.size(); j++) {
                        double cj = c.c(j);
                        rate = Math.max(rate, ListParseFigure13Test.selfRateStep(c, j, cj, dt));
                        peak[0] = Math.max(peak[0], c.f2(cj));
                        peak[1] = Math.max(peak[1], cj);
                    }
                    c.feedback(fb);
                    for (float v : fb) peak[2] = Math.max(peak[2], v);
                }
                if (shW != null) {
                    var state = c.circuit().lower().state(); // batch 1: X is state[0, n), Y state[n, 2n); the module swaps its arrays each step
                    System.arraycopy(state, 0, x, 0, nItems);
                    System.arraycopy(state, nItems, y, 0, nItems);
                    shadowStep(c, members, x, y, baseW, baseM, shW, shM, dt);
                }
                try {
                    c.step(in, dt);
                } catch (IllegalStateException e) { // the kit's Euler guard (rateCheck): this step is unstable
                    maxRateDt.accumulate(Math.max(rate, eulerStep(e)));
                    throw new Unstable();
                }
            }
            maxRateDt.accumulate(rate);
        }

        /** The {@code rate*dt} the kit's guard reports in its message ("Euler step 8.4 at offset ..."). */
        private static double eulerStep(IllegalStateException e) {
            try {
                return Math.abs(Double.parseDouble(e.getMessage().split(" ")[2]));
            } catch (RuntimeException ex) {
                return 1.5001;
            }
        }

        /** Thrown inside a run when the kit's Euler guard refuses a step; the run is then unstable at its dt. */
        static final class Unstable extends RuntimeException {
            Unstable() { super(null, null, false, false); }
        }

        /** The starting weights, the baseline for drift. */
        void prepare() {
            var root = fresh();
            baseW = toFloat(root.w());
            baseM = toFloat(root.m());
            members = chunks.toArray(new int[0][]);
        }

        private static float[] toFloat(double[] a) {
            var f = new float[a.length];
            for (int q = 0; q < a.length; q++) f[q] = (float) a[q];
            return f;
        }

        /**
         * Runs every list of length 1..maxLen on a fresh circuit, in parallel. A list whose step the kit's Euler guard
         * refuses ends the run: {@link #maxRateDt} then holds the step the guard saw (at least 1.5) and {@link #reads}
         * is incomplete, so the caller reruns at a smaller dt before it scores.
         */
        void run(int maxLen) {
            long t0 = System.nanoTime();
            prepare();
            var unstable = new java.util.concurrent.atomic.AtomicBoolean();
            sequences(nItems, 1, maxLen).parallelStream().forEach(list -> {
                if (unstable.get()) return;
                try {
                    var c = fresh();
                    var pk = new double[3];
                    var shW = new double[baseW.length];
                    var shM = new double[baseM.length];
                    for (int item : list) window(c, item, pk, shW, shM);
                    double dw = 0, dm = 0;
                    var w = c.w();
                    var m = c.m();
                    for (int q = 0; q < baseW.length; q++) dw = Math.max(dw, Math.abs(w[q] - baseW[q]));
                    for (int q = 0; q < baseM.length; q++) dm = Math.max(dm, Math.abs(m[q] - baseM[q]));
                    double sw = 0, sm = 0;
                    for (double v : shW) sw = Math.max(sw, Math.abs(v));
                    for (double v : shM) sm = Math.max(sm, Math.abs(v));
                    stats.put(key(list), new double[] {pk[0], pk[1], pk[2], dw, dm, sw, sm});
                    var first = c.c();
                    window(c, -1);
                    reads.put(key(list), new Read[] {new Read(first, c.c())});
                } catch (Unstable u) {
                    unstable.set(true);
                }
            });
            millis = (System.nanoTime() - t0) / 1_000_000;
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
        assertPositive(sc, 4);
        // the winner holds 5 time units later for every list but one at N = 2 (11 of 12; the legacy circuit held all 12)
        for (int n = 1; n <= 4; n++) assertEquals(n == 2 ? 11 : sc.tally()[n][0], sc.tally()[n][4], "N=" + n + ": the same winner 5 time units later");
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

    /** Largest winner size per N for the P4 field (items 4): N = 1 is won by a pair, N = 2 and 3 by a chunk of size N or N + 1. */
    static final int[] P4_MAX_SIZE = {0, 2, 3, 4, 4};
    /** The same for S5. N = 1 is won by a pair or a triple (3 of the 5 singletons: size N + 2), N >= 2 by size N or N + 1. */
    static final int[] S5_MAX_SIZE = {0, 3, 3, 4, 4, 5};

    /**
     * What holds under the pinned set-correct counts, whichever way rounding breaks the tie among the permutation chunks
     * (RDR-099 Phase 4, lamina-3xh). For every list the winner is positive, contains every item of the list (so it is a
     * superset of the list and contains its first item, and every miss is a containing superset), and is no larger than
     * {@code maxSize[N]}. Measured on the kit with uniform W, loop open and closed, and for P4 with the chunks enumerated
     * forward and in reverse, where the N = 3 set-correct count moves from 10 to 17 and these properties do not.
     */
    static void assertWinnersContainTheList(Experiment e, int maxLen, int[] maxSize) {
        for (var list : sequences(e.nItems, 1, maxLen)) {
            int n = list.length;
            var r = e.read(list);
            int w = argmax(r.c());
            var win = e.chunks.get(w);
            assertTrue(r.c()[w] > 0f, e.name + ": the winner of " + show(list) + " is positive");
            assertEquals(mask(list), mask(win) & mask(list),
                         e.name + ": the winner of " + show(list) + " contains the list's items (and so its first item): " + show(win));
            assertTrue(win.length <= maxSize[n], e.name + ": the winner of " + show(list) + " has at most " + maxSize[n] + " items: " + show(win));
        }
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
        // The permutations of one set differ by FP32 rounding (ties() prints the spread), and which of them, and so which
        // size, wins at N = 2 and 3 is that rounding. Measured on the kit circuit (RDR-099 Phase 4): the winner holds for
        // all 12 lists at N = 2 (the legacy circuit: 10 of 12); set-correct per N is 0, 4, 10, 24 (legacy 0, 0, 24, 24);
        // 2 of the 12 N = 2 winners are the list's own order (legacy 0).
        assertEquals(12, sc.tally()[2][4], "N=2: the winner holds for all 12 lists");
        assertEquals(24, sc.tally()[3][4]);
        assertEquals(24, sc.tally()[4][4]);
        assertArrayEquals(new int[]{0, 4, 10, 24}, setHits(sc, 4), "set-correct per N=1..4");
        assertEquals(sc.misses(), sc.missesSupersets());
        assertEquals(0, sc.orderHits(1), "N=1: no chunk of the list's own order can win");
        assertEquals(2, sc.orderHits(2), "N=2: 2 of 12 winners are the list's own order, by rounding");
        assertWinnersContainTheList(e, 4, P4_MAX_SIZE);
    }

    @Test
    @DisplayName("P4-learned: sequence field, W at the Eq (6) instar fixed point, 64 lists")
    void p4Learned() {
        var chunks = sequences(4, 1, 4);
        var e = new Experiment("P4-learned", 4, chunks, instarFixedPoints(4, chunks));
        e.run(4);
        var sc = score(e, 4, true);
        assertStable(e);
        assertPositive(sc, 4);
        // With the gate open eq 6 moves W, so the winner does not hold: on the kit it is the same 5 time units later only
        // for N = 1 (the legacy circuit held every winner; the list's own chunk wins at +5 for N = 2 and 3 here).
        assertEquals(4, sc.tally()[1][4], "N=1: the same winner 5 time units later");
        for (int n = 2; n <= 4; n++) assertEquals(0, sc.tally()[n][4], "N=" + n + ": the winner changes within 5 time units");
        assertArrayEquals(new int[]{4, 0, 0, 0}, setHits(sc, 4), "set-correct per N=1..4");
        assertEquals(sc.misses(), sc.missesShorter(), "every miss is a shorter chunk");
        // the winner is the first item's singleton for N = 2 (on the kit not for N = 3 and 4: [0,1,2] -> [2], [0,1,2,3] -> [0,2,3])
        for (var list : sequences(4, 2, 2)) {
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
        // N = 3: 4 of 60 on the kit, where the legacy circuit gave 0 (rounding breaks a symmetric tie between supersets)
        assertArrayEquals(new int[]{0, 0, 4, 120, 120}, setHits(sc, 5), "set-correct per N=1..5 (of 5, 20, 60, 120, 120)");
        assertEquals(sc.misses(), sc.missesSupersets());
        assertWinnersContainTheList(e, 5, S5_MAX_SIZE);
    }

    @Test
    @DisplayName("P5-learned: 325 sequences, W at the Eq (6) instar fixed point, 325 lists (held out; heavy)")
    @EnabledIfSystemProperty(named = "selectivity.p5", matches = "true")
    void p5Learned() {
        var chunks = sequences(5, 1, 5);
        var e = new Experiment("P5-learned", 5, chunks, instarFixedPoints(5, chunks));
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
                var cs = circ.c();
                for (int j : group) { lo = Math.min(lo, cs[j]); hi = Math.max(hi, cs[j]); if (cs[j] > 0) pos++; }
                System.out.println(String.format("   t=%5.1f max %.4e min %.4e positive %2d of 24 winner %s", (s + 1) / (double) PER,
                                                 hi, lo, pos, show(chunks.get(argmax(cs)))));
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
        // The legacy circuit gave the same counts for both enumerations (0, 0, 24, 24). On the kit the counts depend on the
        // enumeration order at N = 3: 10 forward (p4), 17 reversed. N = 1, 2 and 4 agree.
        assertArrayEquals(new int[]{0, 4, 17, 24}, setHits(sc, 4), "reversed enumeration: set-correct counts");
        assertEquals(10, setHits(score(fwd, 4, true, false), 4)[2], "forward enumeration, N=3: set-correct");
        assertTrue(differ > 0, "the winning permutation depends on the enumeration order: it is rounding, not list order");
        // what rounding does not move: both enumerations answer a chunk that contains the list, of at most the same size
        assertWinnersContainTheList(rev, 4, P4_MAX_SIZE);
        assertWinnersContainTheList(fwd, 4, P4_MAX_SIZE);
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
        System.out.println("== Eq (6) convergence at the P4 uniform-W amplitudes (list = the chunk's own sequence 0..N-1)");
        double fewest = Double.MAX_VALUE;
        for (int n = 1; n <= 4; n++) {
            var seq = new int[n];
            for (int i = 0; i < n; i++) seq[i] = i;
            int idx = -1;
            for (int j = 0; j < chunks.size(); j++) if (Arrays.equals(chunks.get(j), seq)) idx = j;
            var e = new Experiment("tmp", 4, chunks, null);
            var circ = e.fresh();
            var in = new float[4];
            double[] lam = new double[n];
            double peakGate = 0, cPeak = 0;
            for (int s = 0; s < (5 * n + 5) * PER; s++) {
                Arrays.fill(in, 0f);
                int k = s / (5 * PER);
                if (k < n && s % (5 * PER) < PER) in[seq[k]] = 0.1f;
                var x = circ.x();
                double cj = Math.max(circ.c(idx), 0);
                double gate = Math.pow(cj, 3) / (Math.pow(ListParseParams.F2_HALF, 3) + Math.pow(cj, 3));
                peakGate = Math.max(peakGate, gate);
                cPeak = Math.max(cPeak, cj);
                double sum = 0;
                for (int i : seq) sum += x[i];
                for (int q = 0; q < n; q++) lam[q] += DT * gate * (ListParseParams.INSTAR_GAIN * x[seq[q]] + ListParseParams.INSTAR_COMPETITION * (sum - x[seq[q]]));
                circ.step(in, DT);
            }
            var xs = stored(4, seq);
            double sum = 0;
            for (int i : seq) sum += xs[i];
            var sb = new StringBuilder(String.format("   N=%d own chunk peak C %.2e peak f2 %.2e; per presentation (%d time units):",
                                                     n, cPeak, peakGate, 5 * n + 5));
            double slowest = Double.MAX_VALUE, fastest = 0;
            for (int q = 0; q < n; q++) {
                double wStar = ListParseParams.INSTAR_GAIN * xs[seq[q]] / (ListParseParams.INSTAR_GAIN * xs[seq[q]] + ListParseParams.INSTAR_COMPETITION * (sum - xs[seq[q]]));
                sb.append(String.format(" [item %d W*=%.3f Lambda=%.2e]", seq[q], wStar, lam[q]));
                slowest = Math.min(slowest, lam[q]);
                fastest = Math.max(fastest, lam[q]);
            }
            double w0 = ListParseParams.INITIAL_WEIGHT;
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
