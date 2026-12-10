// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.layer.Layer;
import com.hellblazer.lamina.dynamics.fidelity.OdeFidelityChecker;
import com.hellblazer.lamina.dynamics.fidelity.OdeFidelityChecker.Sample;
import com.hellblazer.lamina.dynamics.fidelity.Subjects;
import org.junit.jupiter.api.Test;

import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-094 Step 3 gates on the KG14 selective field that run in seconds: A0 fidelity of eqs 2, 3, 6 and 7 on
 * the production class against {@link Kg14Equations} (double, independent); STORE 2 against the legacy
 * values written in at the deletion commit; the chunk enumeration and weights against the probe; the sums, the gate
 * placement, the protocol; batch members bit-identical to single runs; no allocation in a step; and every
 * list over 4 items (64 chunks) selected exactly, as the probe selects it.
 */
class Kg14KitTest {

    static final float DT = OdeFidelityChecker.DEFAULT_DT;
    static final double STEP = Math.scalb(1.0, -8); // engineering: the time step the RDR-094 rule chose (Kg14SelectivityTest)

    /**
     * The regime the field runs in (STORE 2 holds the x total near 1 - .7): x in [.012, .08]; y in [0, .08];
     * Z in [.2, 1]; each chunk in one regime: active [.02, .4] (one in sixteen, so the masking stays the size
     * it has on a trajectory), the f transition [1e-4, 1e-2], 0, or negative [-.3, -.01] (the rectifiers of f
     * and g are read); input silent or one item at 1. The activity slots are the x cells.
     */
    static List<Sample> samples(Kg14Description d, long seed, int count) {
        Random r = new Random(seed);
        int n = d.items(), nc = d.chunkCount();
        int[] slots = new int[n];
        for (int i = 0; i < n; i++) slots[i] = i;
        List<Sample> out = new ArrayList<>();
        for (int k = 0; k < count; k++) {
            float[] s = new float[3 * n + nc];
            for (int i = 0; i < n; i++) {
                s[i] = 0.012f + 0.068f * r.nextFloat();
                s[n + i] = 0.08f * r.nextFloat();
                s[2 * n + i] = 0.2f + 0.8f * r.nextFloat();
            }
            for (int j = 0; j < nc; j++) {
                int regime = r.nextInt(16);
                if (regime == 0) s[3 * n + j] = 0.02f + 0.38f * r.nextFloat();
                else if (regime < 6) s[3 * n + j] = (float) (1e-4 * Math.pow(1e2, r.nextDouble()));
                else if (regime < 11) s[3 * n + j] = 0f;
                else s[3 * n + j] = -(0.01f + 0.29f * r.nextFloat());
            }
            float[] in = new float[n];
            if (r.nextBoolean()) in[r.nextInt(n)] = 1f;
            if (!OdeFidelityChecker.coupled(s, slots)) {
                k--;
                continue;
            }
            out.add(new Sample("s" + k, s, in, slots));
        }
        return out;
    }

    @Test
    void a0EquationsTwoThreeSixSevenOnTheProductionClass() {
        int examined = 0;
        for (int n : new int[] {4, 5}) {
            for (int seed = 0; seed < 2; seed++) {
                Kg14Description d = Kg14Fixture.field(seed, n);
                var report = OdeFidelityChecker.check(Subjects.kg14(new Kg14Circuit(d, 1)), new Kg14Equations(d),
                                                      samples(d, 2026_12_06L + seed, 40), DT);
                assertTrue(report.passed(), n + " items, seed " + seed + "\n" + report.summary());
                examined += report.components();
            }
        }
        assertEquals(2 * 40 * (3 * 4 + 64) + 2 * 40 * (3 * 5 + 205), examined);
    }

    /** Gains where inhibition does not dominate eq 6, so the A0 check sees its decay and excitation terms. */
    static final Kg14Params LOW = new Kg14Params(1f, 0.3f, 1f, 30f);

    /**
     * Other gains: the description keeps the record it was given, and the circuit reads E, F, L and H from it,
     * not from the chosen point (the reference reads the record too, so the record itself is pinned here).
     */
    @Test
    void a0AtOtherGains() {
        for (int n : new int[] {4, 5}) {
            Kg14Description base = Kg14Fixture.field(1, n);
            for (Kg14Params p : List.of(LOW, new Kg14Params(2f, 0.3f, 0f, 100f), new Kg14Params(0.5f, 3f, 50f, 0f))) {
                Kg14Description d = Kg14Description.of(n, Kg14Fixture.r(1, n), p);
                assertEquals(p, d.params());
                assertArrayEquals(base.w(), d.w());
                var report = OdeFidelityChecker.check(Subjects.kg14(new Kg14Circuit(d, 1)), new Kg14Equations(d),
                                                      samples(d, 77L, 40), DT);
                assertTrue(report.passed(), n + " items, " + p + "\n" + report.summary());
            }
        }
    }

    /**
     * Each wrong reading fails, in its own population only: the check is not vacuous. Every mutant must fail
     * at the low-inhibition gains, where the decay and excitation terms of eq 6 are a visible share of its
     * rate; at the chosen gains a mutant that fails also fails only in its own population.
     */
    @Test
    void a0RejectsEachWrongReading() {
        int n = 5, all = 3 * n + 205;
        record Case(Kg14Equations.Mutation m, int from, int to) {}
        List<Case> cases = new ArrayList<>();
        for (Kg14Equations.Mutation m : Kg14Equations.Mutation.values()) {
            if (m == Kg14Equations.Mutation.NONE) continue;
            String name = m.name();
            int from = name.startsWith("X_") ? 0 : name.startsWith("Y_") ? n : name.startsWith("Z_") ? 2 * n : 3 * n;
            int to = name.startsWith("X_") ? n : name.startsWith("Y_") ? 2 * n : name.startsWith("Z_") ? 3 * n : all;
            cases.add(new Case(m, from, to));
        }
        assertEquals(16, cases.size());
        for (Kg14Params gains : List.of(LOW, Kg14Params.CHOSEN)) {
            Kg14Description d = Kg14Description.of(n, Kg14Fixture.r(0, n), gains);
            for (Case c : cases) {
                var report = OdeFidelityChecker.check(Subjects.kg14(new Kg14Circuit(d, 1)),
                                                      new Kg14Equations(d, c.m()), samples(d, 2026_12_06L, 40), DT);
                if (gains == LOW) assertFalse(report.passed(), c.m() + " passed at " + gains);
                assertTrue(report.violations().stream().allMatch(v -> v.component() >= c.from() && v.component() < c.to()),
                           c.m() + " at " + gains + "\n" + report.summary());
            }
        }
    }

    /**
     * {@link Kg14Equations#selfRate}, which the time-step rule's bound reads, is the derivative of eq 6's rate
     * in c_J: a central difference of {@link Kg14Equations#rhs} in c_J, at both gain points, chunks away from
     * the rectifier's kink at 0.
     */
    @Test
    void selfRateIsTheJacobianDiagonalOfEquationSix() {
        int checked = 0;
        for (Kg14Params gains : List.of(LOW, Kg14Params.CHOSEN)) {
            Kg14Description d = Kg14Description.of(5, Kg14Fixture.r(3, 5), gains);
            Kg14Equations ref = new Kg14Equations(d);
            int n = 5, nc = d.chunkCount();
            double[] up = new double[ref.stateSize()], down = new double[ref.stateSize()];
            for (Sample sample : samples(d, 41L, 10)) {
                float[] s = sample.state().clone();
                for (int j = 0; j < nc; j++) {
                    float c = s[3 * n + j];
                    float h = 1e-3f; // engineering: central-difference step; f, g curve on a scale of .75 and 1
                    if (Math.abs(c) < 4 * h) continue;
                    double[] sum = ref.sums(s, j);
                    double analytic = ref.selfRate(j, c, sum[0], sum[1], sum[2]);
                    s[3 * n + j] = c + h;
                    double cu = s[3 * n + j];
                    ref.rhs(s, sample.input(), up);
                    s[3 * n + j] = c - h;
                    double cd = s[3 * n + j];
                    ref.rhs(s, sample.input(), down);
                    s[3 * n + j] = c;
                    double fd = (up[3 * n + j] - down[3 * n + j]) / (cu - cd);
                    assertEquals(fd, analytic, 1e-3 * Math.abs(fd) + 1e-4, gains + " chunk " + j + " c " + c);
                    checked++;
                }
            }
        }
        assertTrue(checked > 400, "chunks checked " + checked);
    }

    /**
     * STORE 2 (eqs 2 and 3, four items, eq 1 protocol, step 2^-8) against the x and y the legacy
     * legacy gated item working memory (4 items) held at five steps, written in at the commit that deleted it (RDR-099
     * Phase 4; lamina develop cc4e5e9, the class run by this protocol with its slots claimed): steps 384, 768, 1152
     * and 1536 are the ends of the four pulse-and-interval pairs, 2304 the end of the 3 time units of retention.
     * x and y agree within the A0 tolerance; while no item is on x does not move at all.
     */
    @Test
    void store2AgreesWithTheLegacyValuesAtTheDeletionCommit() {
        int[] marks = {384, 768, 1152, 1536, 2304};
        float[][] legacyX = {
            {0.0058326046f, 0.0f, 0.0f, 0.0f},
            {0.0067408285f, 0.0058197235f, 0.0f, 0.0f},
            {0.007834011f, 0.0066987886f, 0.005804883f, 0.0f},
            {0.009063621f, 0.0077494816f, 0.00665072f, 0.0057879006f},
            {0.009063621f, 0.0077494816f, 0.00665072f, 0.0057879006f}};
        float[][] legacyY = {
            {0.005700432f, 0.0f, 0.0f, 0.0f},
            {0.0067172516f, 0.005687842f, 0.0f, 0.0f},
            {0.007808704f, 0.0066758795f, 0.005673337f, 0.0f},
            {0.009035183f, 0.0077251527f, 0.0066285715f, 0.0056567397f},
            {0.009063598f, 0.00774947f, 0.006650708f, 0.005787889f}};
        int n = 4;
        int[] list = {0, 1, 2, 3};
        Kg14Circuit kit = new Kg14Circuit(Kg14Fixture.field(0, n), 1);
        float[] before = new float[n];
        int steps = (int) Math.round((list.length * (Kg14Params.ALPHA + Kg14Params.BETA) + 3) / STEP); // engineering: 3 time units of retention after the last item
        assertEquals(marks[marks.length - 1], steps);
        int gapSteps = 0, m = 0;
        for (int s = 0; s < steps; s++) {
            Kg14Protocol.write(list, s, STEP, kit.input(), n, 0, 1);
            boolean silent = Kg14Protocol.itemAt(list, s, STEP) < 0;
            for (int i = 0; i < n; i++) before[i] = kit.x(i, 0);
            kit.step((float) STEP);
            for (int i = 0; i < n; i++) {
                if (silent) assertEquals(before[i], kit.x(i, 0), "x" + i + " moved with no input, step " + s);
            }
            if (s + 1 == marks[m]) {
                for (int i = 0; i < n; i++) {
                    assertClose(legacyX[m][i], kit.x(i, 0), "x" + i + " step " + (s + 1));
                    assertClose(legacyY[m][i], kit.y(i, 0), "y" + i + " step " + (s + 1));
                }
                m++;
            }
            if (silent) gapSteps++;
        }
        assertEquals(marks.length, m);
        assertTrue(gapSteps > 0 && kit.x(3, 0) > 0f && kit.y(3, 0) > 0f, "the protocol stored all four items");
    }

    private static void assertClose(float expected, float actual, String what) {
        double err = Math.abs((double) actual - expected);
        assertTrue(err <= Math.max(OdeFidelityChecker.ABS_TOL, OdeFidelityChecker.REL_TOL * Math.abs(expected)),
                   what + ": legacy " + expected + " kit " + actual);
    }

    /** The chunk enumeration and the eq 8 weights are the probe's: every probe winner's set and order. */
    @Test
    void enumerationAndWeightsAreTheProbes() {
        int checked = 0;
        for (int n = 4; n <= 9; n++) {
            Kg14Description[] fields = new Kg14Description[5];
            for (Kg14Fixture.Trial t : Kg14Fixture.picks(n)) {
                if (fields[t.seed()] == null) fields[t.seed()] = Kg14Fixture.field(t.seed(), n);
                Kg14Description d = fields[t.seed()];
                if (t.winner() < 0) continue;
                assertArrayEquals(t.set(), d.sets()[t.winner()], n + "/" + t.seed() + " chunk " + t.winner());
                assertArrayEquals(t.order(), d.order(t.winner()), n + "/" + t.seed() + " chunk " + t.winner());
                checked++;
            }
            assertEquals(chunkCount(n), Kg14Fixture.field(0, n).chunkCount());
        }
        assertEquals(320 + 1025 + 80, checked, "every probe trial has a winner");
    }

    /** The description's W equals the probe's own numbers (eq 8 as kg14.py builds it), entry for entry. */
    @Test
    void weightsAreTheProbes() {
        int[][] fields = {{4, 0}, {5, 2}, {6, 1}};
        for (int[] f : fields) {
            Kg14Description d = Kg14Fixture.field(f[1], f[0]);
            float[] probe = Kg14Fixture.probeWeights(f[0], f[1], d.chunkCount());
            float[] w = d.w();
            int nonzero = 0;
            for (int q = 0; q < w.length; q++) {
                assertEquals(probe[q], w[q], Math.ulp(probe[q]), f[0] + "/" + f[1] + " entry " + q);
                if (w[q] != 0f) nonzero++;
            }
            int expected = 0;
            for (int j = 0; j < d.chunkCount(); j++) expected += d.chunkSize(j);
            assertEquals(expected, nonzero, "every member carries a weight");
        }
        // eq 8's fluctuation coefficients p_|J| = p sqrt((|J|+1)/(|J|-1)), p = 3 / (10 sqrt 3)
        double[] printed = {0, 0, 0.3, Math.sqrt(0.06), Math.sqrt(0.05)};
        for (int size = 2; size <= Kg14Params.MAX_LIST; size++) {
            assertEquals(printed[size], Kg14Params.P * Math.sqrt((size + 1.0) / (size - 1.0)), 1e-15, "p_" + size);
        }
    }

    /** The probe's trials at 4 and 5 items are every ordered list of 1 to 4 items, once per seed. */
    @Test
    void probeTrialsAreEveryOrderedListOnce() {
        for (int n : new int[] {4, 5}) {
            List<Kg14Fixture.Trial> trials = Kg14Fixture.picks(n);
            for (int seed = 0; seed < 5; seed++) {
                int s0 = seed;
                Set<String> lists = new HashSet<>();
                trials.stream().filter(t -> t.seed() == s0).forEach(t -> lists.add(Arrays.toString(t.list())));
                Set<String> all = new HashSet<>();
                for (int[] order : Kg14Fixture.field(seed, n).orders()) all.add(Arrays.toString(order));
                assertEquals(all, lists, n + " items seed " + seed);
                assertEquals(chunkCount(n), trials.stream().filter(t -> t.seed() == s0).count());
            }
        }
    }

    /** Σ_{s=1..4} C(n, s) s!. */
    static int chunkCount(int n) {
        int total = 0;
        for (int s = 1; s <= Kg14Params.MAX_LIST; s++) {
            long falling = 1;
            for (int q = 0; q < s; q++) falling *= n - q;
            total += (int) falling;
        }
        return total;
    }

    /** The s! chunks of each item set carry the s! permutations of r, and so code s! distinct orders. */
    @Test
    void distinctPermutationsPerItemSet() {
        Kg14Description d = Kg14Fixture.field(2, 5);
        double[][] r = Kg14Fixture.r(2, 5);
        int[][] sets = d.sets();
        float[] w = d.w();
        int nc = d.chunkCount();
        var bySet = new java.util.LinkedHashMap<String, List<Integer>>();
        for (int j = 0; j < nc; j++) bySet.computeIfAbsent(Arrays.toString(sets[j]), k -> new ArrayList<>()).add(j);
        int checked = 0;
        for (List<Integer> group : bySet.values()) {
            int s = sets[group.get(0)].length;
            assertEquals(factorial(s), group.size());
            Set<String> orders = new HashSet<>(), weights = new HashSet<>();
            for (int j : group) {
                orders.add(Arrays.toString(d.order(j)));
                double[] wj = new double[s];
                for (int q = 0; q < s; q++) wj[q] = w[sets[j][q] * nc + j];
                double sum = 0;
                for (double v : wj) sum += v;
                assertEquals(1.0, sum, 1e-6, "eq 8 weights of a chunk sum to 1: chunk " + j);
                if (s > 1) {
                    double p = Kg14Params.P * Math.sqrt((s + 1.0) / (s - 1.0));
                    double[] back = new double[s];
                    for (int q = 0; q < s; q++) back[q] = (wj[q] - (1.0 - p) / s) / p;
                    double[] sortedBack = back.clone(), sortedR = r[s].clone();
                    Arrays.sort(sortedBack);
                    Arrays.sort(sortedR);
                    assertArrayEquals(sortedR, sortedBack, 1e-6, "chunk " + j + " weights are a permutation of r");
                }
                weights.add(Arrays.toString(wj));
                boolean[] member = new boolean[d.items()];
                for (int i : sets[j]) member[i] = true;
                for (int i = 0; i < d.items(); i++) {
                    if (!member[i]) assertEquals(0f, w[i * nc + j], "W off the set, chunk " + j);
                }
                checked++;
            }
            assertEquals(group.size(), orders.size(), "orders of " + Arrays.toString(sets[group.get(0)]));
            assertEquals(group.size(), weights.size(), "weights of " + Arrays.toString(sets[group.get(0)]));
        }
        assertEquals(205, checked);
    }

    private static int factorial(int s) {
        int f = 1;
        for (int q = 2; q <= s; q++) f *= q;
        return f;
    }

    /** The bottom-up and feedforward sums and the masking equal direct sums over the state the step read. */
    @Test
    void sumsEqualDirectSums() {
        Kg14Description d = Kg14Fixture.field(3, 5);
        Kg14Equations ref = new Kg14Equations(d);
        int n = 5, nc = d.chunkCount();
        int[][] sets = d.sets();
        float[] w = d.w();
        Kg14Circuit c = new Kg14Circuit(d, 1);
        int checked = 0;
        for (Sample s : samples(d, 5L, 20)) {
            c.load(0, s.state());
            System.arraycopy(s.input(), 0, c.input(), 0, n);
            c.step((float) STEP);
            float[] st = s.state();
            double gnum = 0;
            for (int j = 0; j < nc; j++) {
                boolean[] member = new boolean[n];
                double bu = 0, ff = 0;
                for (int i : sets[j]) {
                    member[i] = true;
                    bu += (double) st[i] * st[2 * n + i] * w[i * nc + j];
                }
                for (int k = 0; k < n; k++) if (!member[k]) ff += (double) st[k] * st[2 * n + k];
                double mask = 0;
                for (int k = 0; k < nc; k++) {
                    double g = Math.max(st[3 * n + k], 0.0);
                    g = g * g / (g * g + 1);
                    mask += g * sets[k].length * (1.0 + Kg14Equations.overlap(sets[k], sets[j]));
                }
                mask /= ref.norm(j);
                assertEquals(bu, c.bottomUp(j, 0), 1e-6 * Math.max(1, bu), "bottom-up " + j);
                assertEquals(ff, c.feedforward(j, 0), 1e-6 * Math.max(1, ff), "feedforward " + j);
                assertEquals(mask, c.masking(j, 0), 1e-6, "masking " + j);
                gnum += mask;
                checked++;
            }
            assertTrue(gnum > 0, "some chunk was active, so the masking was read");
        }
        assertEquals(20 * 205, checked);
    }

    /** Z is one slot per item in the lower slab, written by x's layer alone; every slot has one writer. */
    @Test
    void gatePlacementAndOneWriterPerSlot() {
        Kg14Circuit c = new Kg14Circuit(Kg14Fixture.field(0, 4), 3);
        int n = 4, B = 3;
        for (var m : List.of(c.lower(), c.upper())) {
            int[] writers = new int[m.stateSize()];
            for (Layer l : m.layers()) {
                for (int i = 0; i < l.cells(); i++) writers[l.offset() / B + i]++;
                for (var h : l.gates()) for (int i = 0; i < l.cells(); i++) writers[h.gate() / B + i]++;
            }
            for (int s = 0; s < writers.length; s++) assertEquals(1, writers[s], "slot " + s);
        }
        Layer[] lower = c.lower().layers();
        assertEquals(1, lower[0].gates().length, "x's layer carries Z");
        assertEquals(2 * n * B, lower[0].gates()[0].gate(), "Z after x and y");
        assertEquals(0, lower[1].gates().length, "y's layer carries no gate");
        assertEquals(3 * n, c.lower().stateSize());
        for (int i = 0; i < n; i++) for (int b = 0; b < B; b++) assertEquals(1f, c.z(i, b), "Z at rest");
    }

    @Test
    void protocolPulseEdgesAndDyadicSteps() {
        int[] list = {2, 0, 1};
        double dt = Math.scalb(1.0, -4);
        int[] on = new int[3];
        float[] in = new float[3];
        for (long s = 0; s < Kg14Protocol.steps(dt); s++) {
            Kg14Protocol.write(list, s, dt, in, 3, 0, 1);
            double t = s * dt;
            int q = (int) (t / 1.5);
            int expected = q < 3 && t - 1.5 * q < 0.75 ? list[q] : -1;
            for (int i = 0; i < 3; i++) {
                assertEquals(i == expected ? 1f : 0f, in[i], "step " + s + " item " + i);
                if (in[i] != 0f) on[i]++;
            }
        }
        assertArrayEquals(new int[] {12, 12, 12}, on, "each pulse is .75 / 2^-4 steps");
        assertEquals(480, Kg14Protocol.steps(dt));
        assertTrue(Kg14Protocol.dyadic(0.25) && Kg14Protocol.dyadic(STEP));
        for (double bad : new double[] {0.5, 0.3, 0.1, 0, -0.25}) {
            assertFalse(Kg14Protocol.dyadic(bad), "dt " + bad);
            assertThrows(IllegalArgumentException.class, () -> Kg14Protocol.steps(bad));
        }
    }

    /** Three members, three lists: each member bit-identical to its own single run at every step. */
    @Test
    void batchMembersAreBitIdenticalToSingleRunsAtEveryStep() {
        Kg14Description d = Kg14Fixture.field(1, 4);
        int[][] lists = {{0, 1, 2, 3}, {3, 1}, {2}};
        int M = lists.length;
        Kg14Circuit batched = new Kg14Circuit(d, M);
        Kg14Circuit[] singles = new Kg14Circuit[M];
        for (int m = 0; m < M; m++) singles[m] = new Kg14Circuit(d, 1);
        float[] a = new float[batched.memberState()], b = new float[batched.memberState()];
        boolean differ = false;
        int steps = (int) Math.round(12 / STEP); // engineering: past the last pulse and into the chunk race
        for (int s = 0; s < steps; s++) {
            for (int m = 0; m < M; m++) {
                Kg14Protocol.write(lists[m], s, STEP, batched.input(), 4, m, M);
                Kg14Protocol.write(lists[m], s, STEP, singles[m].input(), 4, 0, 1);
                singles[m].step((float) STEP);
            }
            batched.step((float) STEP);
            for (int m = 0; m < M; m++) {
                batched.read(m, a);
                singles[m].read(0, b);
                if (!Arrays.equals(a, b)) assertArrayEquals(b, a, 0f, "member " + m + " step " + s);
            }
            batched.read(0, a);
            batched.read(1, b);
            differ |= !Arrays.equals(a, b);
        }
        assertTrue(differ, "members never differed, so the test would not see a cross-member read");
        float top = 0;
        for (int j = 0; j < d.chunkCount(); j++) top = Math.max(top, batched.c(j, 0));
        assertTrue(top > 0.01f, "chunks driven: " + top);
    }

    static float[] sink;

    @Test
    void stepDoesNotAllocate() {
        var mx = (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
        assertTrue(mx.isThreadAllocatedMemorySupported() && mx.isThreadAllocatedMemoryEnabled(),
                   "per-thread allocation counter unavailable: a zero would mean nothing");
        long tid = Thread.currentThread().threadId();
        long t0 = mx.getThreadAllocatedBytes(tid);
        sink = new float[1024];
        assertTrue(mx.getThreadAllocatedBytes(tid) - t0 >= 4096, "the counter missed a 4 KB allocation");
        Kg14Description d = Kg14Fixture.field(0, 4);
        int[] list = {0, 1, 2, 3};
        int M = 3, steps = 4096; // engineering: 16 time units at 2^-8, every pulse
        for (Kg14Selection sel : new Kg14Selection[] {Kg14Selection.PRINTED, Kg14Selection.sizeNormalized(), Kg14Selection.softmaxPool()}) {
            for (int pass = 0; pass < 4; pass++) drive(new Kg14Circuit(d, M, sel), list, steps);
            Kg14Circuit c = new Kg14Circuit(d, M, sel);
            long before = mx.getThreadAllocatedBytes(tid);
            drive(c, list, steps);
            long bytes = mx.getThreadAllocatedBytes(tid) - before;
            assertEquals(0L, bytes, "bytes allocated by " + steps + " steps, " + sel);
            assertTrue(c.x(0, 0) > 0f && c.y(3, 2) > 0f, "items driven");
        }
    }

    private static void drive(Kg14Circuit c, int[] list, int steps) {
        for (int s = 0; s < steps; s++) {
            for (int b = 0; b < c.batch(); b++) Kg14Protocol.write(list, s, STEP, c.input(), c.items(), b, c.batch());
            c.step((float) STEP);
        }
    }

    /**
     * The readout is eq 11's rule (p. 012): the first step whose end has some c above 0.2, its argmax, the
     * time {@code step * dt}; written here as a plain loop over the circuit and compared member by member.
     */
    @Test
    void readoutIsTheFirstCrossingAndItsArgmax() {
        Kg14Description d = Kg14Fixture.field(0, 4);
        int[][] lists = {{0}, {2, 1}, {3, 0, 2}, {1, 3, 0, 2}};
        var picks = Kg14Readout.select(new Kg14Circuit(d, lists.length), lists, STEP);
        for (int b = 0; b < lists.length; b++) {
            Kg14Circuit c = new Kg14Circuit(d, 1);
            int winner = -1, at = -1;
            for (int s = 0; s < Kg14Protocol.steps(STEP) && winner < 0; s++) {
                Kg14Protocol.write(lists[b], s, STEP, c.input(), 4, 0, 1);
                c.step((float) STEP);
                int arg = 0;
                for (int j = 1; j < d.chunkCount(); j++) if (c.c(j, 0) > c.c(arg, 0)) arg = j;
                if (c.c(arg, 0) > 0.2f) {
                    winner = arg;
                    at = s + 1;
                }
            }
            assertTrue(winner >= 0, "list " + b + " crossed");
            assertEquals(winner, picks[b].winner(), "list " + b);
            assertEquals(at, picks[b].step(), "list " + b);
            assertTrue(d.exact(winner, lists[b]), "list " + b);
        }
    }

    /** No item, no crossing by t = 30: no winner, and the step is the horizon. */
    @Test
    void noCrossingIsNoWinner() {
        Kg14Description d = Kg14Fixture.field(0, 4);
        var picks = Kg14Readout.select(new Kg14Circuit(d, 2), new int[][] {{}, {1}}, STEP);
        assertEquals(-1, picks[0].winner());
        assertEquals(Kg14Protocol.steps(STEP), picks[0].step());
        assertEquals(30.0, picks[0].step() * STEP);
        assertTrue(picks[1].winner() >= 0, "the other member still crossed");
        assertThrows(IllegalArgumentException.class,
                     () -> Kg14Readout.select(new Kg14Circuit(d, 1), new int[][] {{0}, {1}}, STEP));
    }

    /**
     * An exact tie for the largest c goes to the lowest chunk index, as the probe's {@code np.argmax} does. The
     * observer writes the tie into c after the first step and before the readout looks.
     */
    @Test
    void readoutTieGoesToTheLowestIndex() {
        Kg14Description d = Kg14Fixture.field(0, 4);
        var circuit = new Kg14Circuit(d, 1);
        var picks = Kg14Readout.select(circuit, new int[][] {{0}}, STEP, new Kg14Readout.StepObserver() {
            @Override
            public void after(int step, int[] winner) {
                if (step == 0) {
                    float[] c = circuit.upper().state();
                    java.util.Arrays.fill(c, 0f);
                    c[2] = 0.5f;
                    c[5] = 0.5f;
                }
            }
        });
        assertEquals(2, picks[0].winner());
        assertEquals(1, picks[0].step());
    }

    @Test
    void refusals() {
        assertThrows(IllegalArgumentException.class, () -> new Kg14Params(0f, 1f, 1f, 1f));
        assertThrows(IllegalArgumentException.class, () -> new Kg14Params(1f, -1f, 1f, 1f));
        assertThrows(IllegalArgumentException.class, () -> new Kg14Params(1f, 1f, Float.NaN, 1f));
        assertThrows(IllegalArgumentException.class, () -> new Kg14Params(1f, 1f, 1f, Float.POSITIVE_INFINITY));
        double[][] r = Kg14Fixture.r(0, 4);
        assertThrows(IllegalArgumentException.class, () -> Kg14Description.of(3, r, Kg14Params.CHOSEN));
        double[][] off = {null, null, {0.5, 0.6}, r[3], r[4]};
        assertThrows(IllegalArgumentException.class, () -> Kg14Description.of(4, off, Kg14Params.CHOSEN));
        double[][] shortR = {null, null, r[2], {1.0}, r[4]};
        assertThrows(IllegalArgumentException.class, () -> Kg14Description.of(4, shortR, Kg14Params.CHOSEN));
        double[][] nan = {null, null, {Double.NaN, Double.NaN}, r[3], r[4]};
        assertThrows(IllegalArgumentException.class, () -> Kg14Description.of(4, nan, Kg14Params.CHOSEN));
        double[][] negative = {null, null, {1.5, -0.5}, r[3], r[4]};
        assertThrows(IllegalArgumentException.class, () -> Kg14Description.of(4, negative, Kg14Params.CHOSEN));
        double[][] nullRow = {null, null, r[2], null, r[4]};
        assertThrows(IllegalArgumentException.class, () -> Kg14Description.of(4, nullRow, Kg14Params.CHOSEN));
        double[][] fewRows = {null, null, r[2], r[3]};
        assertThrows(IllegalArgumentException.class, () -> Kg14Description.of(4, fewRows, Kg14Params.CHOSEN));

        // the canonical constructor
        Kg14Description d = Kg14Fixture.field(0, 4);
        int[][] sets = d.sets(), orders = d.orders();
        float[] w = d.w();
        int nc = d.chunkCount(), last = nc - 1;
        assertThrows(NullPointerException.class, () -> new Kg14Description(4, sets, orders, w, null));
        assertThrows(IllegalArgumentException.class, () -> new Kg14Description(0, sets, orders, w, d.params()));
        assertThrows(IllegalArgumentException.class,
                     () -> new Kg14Description(4, sets, java.util.Arrays.copyOf(orders, last), w, d.params()));
        int[][] outside = d.sets();
        outside[0] = new int[] {4};
        assertThrows(IllegalArgumentException.class, () -> new Kg14Description(4, outside, orders, w, d.params()));
        int[][] unsorted = d.sets(), unsortedOrders = d.orders();
        int pair = java.util.stream.IntStream.range(0, nc).filter(j -> d.chunkSize(j) == 2).findFirst().orElseThrow();
        unsorted[pair] = new int[] {unsorted[pair][1], unsorted[pair][0]};
        assertThrows(IllegalArgumentException.class,
                     () -> new Kg14Description(4, unsorted, unsortedOrders, w, d.params()));
        int[][] notPerm = d.orders();
        notPerm[pair] = new int[] {notPerm[pair][0], notPerm[pair][0]};
        assertThrows(IllegalArgumentException.class, () -> new Kg14Description(4, sets, notPerm, w, d.params()));
        assertThrows(IllegalArgumentException.class,
                     () -> new Kg14Description(4, sets, orders, java.util.Arrays.copyOf(w, w.length - 1), d.params()));
        float[] offSet = d.w();
        int item = sets[0][0] == 0 ? 1 : 0;
        offSet[item * nc] = 0.5f;
        assertThrows(IllegalArgumentException.class, () -> new Kg14Description(4, sets, orders, offSet, d.params()));
        float[] nanW = d.w();
        nanW[sets[0][0] * nc] = Float.NaN;
        assertThrows(IllegalArgumentException.class, () -> new Kg14Description(4, sets, orders, nanW, d.params()));
        assertEquals(d.items(), new Kg14Description(4, sets, orders, w, d.params()).items(), "valid input accepted");

        // circuit and readout
        assertThrows(IllegalArgumentException.class, () -> new Kg14Circuit(d, 0));
        assertThrows(IllegalArgumentException.class,
                     () -> Kg14Readout.select(new Kg14Circuit(d, 1), new int[][] {{4}}, STEP));
        assertThrows(IllegalArgumentException.class,
                     () -> Kg14Readout.select(new Kg14Circuit(d, 1), new int[][] {{-1}}, STEP));
        assertThrows(IllegalArgumentException.class,
                     () -> Kg14Readout.select(new Kg14Circuit(d, 1), new int[][] {null}, STEP));
    }

    /** The production r generator: on the simplex, fixed by its seed, different across seeds. */
    @Test
    void seededFieldsAreOnTheSimplexAndReproducible() {
        Kg14Description a = Kg14Description.seeded(5, 11L, Kg14Params.CHOSEN);
        Kg14Description b = Kg14Description.seeded(5, 11L, Kg14Params.CHOSEN);
        Kg14Description other = Kg14Description.seeded(5, 12L, Kg14Params.CHOSEN);
        assertArrayEquals(a.w(), b.w());
        assertFalse(Arrays.equals(a.w(), other.w()));
        assertEquals(205, a.chunkCount());
        float[] w = a.w();
        for (int j = 0; j < a.chunkCount(); j++) {
            double sum = 0;
            for (int i = 0; i < 5; i++) sum += w[i * 205 + j];
            assertEquals(1.0, sum, 1e-6, "chunk " + j);
        }
    }

    /** The Euler-step guard is on in this JVM, so a step that moves an activity by more than 1.5 throws. */
    @Test
    void rateCheckIsOn() {
        assertTrue(Boolean.getBoolean("lamina.cortical.rateCheck"), "surefire must set lamina.cortical.rateCheck");
    }

    /**
     * Minimum viable validation, hard: every ordered list of 1 to 4 of 4 items (64 chunks), seeds 0-4, 320
     * trials, each winner exact and the probe's own chunk; and eq 6's self-derivative times dt below 1.5.
     */
    @Test
    void sixtyFourChunksSelectEveryListExactlyAsTheProbe() {
        var run = Kg14SelectivityTest.run(4, STEP);
        assertEquals(320, run.trials());
        assertEquals(320, run.exact(), run.misses());
        assertEquals(320, run.agree(), run.misses());
        assertTrue(run.maxRateDt() < 1.5, "max self-rate * dt " + run.maxRateDt());
        assertTrue(run.maxRateDt() > 0, "the bound was measured");
        assertTrue(run.maxTimeGap() < Kg14SelectivityTest.TIME_GAP, "crossing time against the probe's: " + run.maxTimeGap());
    }
}
