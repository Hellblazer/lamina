// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.kg14.Kg14GainRefit.C3;
import com.hellblazer.lamina.cortical.kg14.Kg14GainRefit.Cand;
import com.hellblazer.lamina.cortical.kg14.Kg14GainRefit.Family;
import com.hellblazer.lamina.cortical.kg14.Kg14GainRefit.Kind;
import com.hellblazer.lamina.cortical.kg14.Kg14GainRefit.Outcome;
import com.hellblazer.lamina.cortical.kg14.Kg14GainRefit.Point;
import com.hellblazer.lamina.cortical.kg14.Kg14GainRefit.Results;
import com.hellblazer.lamina.cortical.kg14.Kg14GainRefit.RunResult;
import com.hellblazer.lamina.cortical.kg14.Kg14GainRefit.Score;
import com.hellblazer.lamina.cortical.kg14.Kg14GainRefit.StageCPoint;
import com.hellblazer.lamina.cortical.kg14.Kg14GainRefit.Stepped;
import com.hellblazer.lamina.cortical.kg14.Kg14ScaleStudy.Geometry;
import com.hellblazer.lamina.cortical.kg14.Kg14ScaleStudy.Stats;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The scorers, rules and outcome selection of the lamina-mh4 gain re-fit harness
 * (docs/masking-field/kg14-gain-refit/PROTOCOL.md, sections 2 to 9), on hand-made states and tiny kit runs. Each
 * test has a case that must fail the check it exercises, so a scorer that passes everything is caught.
 */
class Kg14GainRefitHarnessTest {

    static final Geometry G4 = new Geometry(Kg14Fixture.field(0, 4));
    static final double V = -0.2137e-4;

    // ------------------------------------------------------------------------------------------ helpers

    /** The chunks whose item set is exactly {@code items}. */
    static int[] chunks(Geometry g, int... items) {
        int m = 0;
        for (int i : items) m |= 1 << i;
        List<Integer> out = new ArrayList<>();
        for (int j = 0; j < g.nc; j++) if (g.mask[j] == m) out.add(j);
        return out.stream().mapToInt(Integer::intValue).toArray();
    }

    /** A 64-chunk state shaped like Fig 6A: item-1 chunks above zero and falling with size, the rest at the T1 value. */
    static double[] fig6a(Geometry g) {
        double[] c = new double[g.nc];
        double[] bySize = {0, 13.8e-4, 11.0e-4, 7.7e-4, 6.0e-4};
        for (int j = 0; j < g.nc; j++) c[j] = (g.mask[j] & 1) != 0 ? bySize[g.size[j]] : V;
        return c;
    }

    /** A Fig 6D-shaped state: one {1,2} chunk at .986, everything else at zero. */
    static double[] fig6d(Geometry g) {
        double[] c = new double[g.nc];
        c[chunks(g, 0, 1)[1]] = .986;
        return c;
    }

    static double[] fifteen(double v) {
        double[] a = new double[15];
        Arrays.fill(a, v);
        return a;
    }

    static Stats stats(int argmax, boolean superAbove, boolean argmaxSuper) {
        return new Stats(0, 0, superAbove, argmaxSuper, argmax, 1, 0);
    }

    // ------------------------------------------------------------------------------------------ section 4, the grid

    @Test
    void gridHasThe1276Points() {
        List<Point> grid = Kg14GainRefit.grid();
        assertEquals(1276, grid.size());
        Map<Kind, Integer> count = new HashMap<>();
        Set<String> distinct = new HashSet<>();
        for (int q = 0; q < grid.size(); q++) {
            Point p = grid.get(q);
            assertEquals(q, p.id());
            count.merge(p.kind(), 1, Integer::sum);
            distinct.add(p.gains().f() + "/" + p.gains().l() + "/" + p.gains().h());
            assertEquals(1f, p.gains().e());
        }
        assertEquals(11, count.get(Kind.ZERO));
        assertEquals(11 * 17, count.get(Kind.L_ONLY));
        assertEquals(11 * 17, count.get(Kind.H_ONLY));
        assertEquals(11 * 81, count.get(Kind.MIXED));
        assertEquals(1276, distinct.size(), "L = a/F and H = b/F, as floats, are distinct for every point");
        assertTrue(Kg14GainRefit.checkGrid(grid).isEmpty());
    }

    @Test
    void gridDefectsAreCaught() {
        List<Point> dup = new ArrayList<>(Kg14GainRefit.grid());
        dup.set(5, dup.get(4)); // a repeated point
        assertFalse(Kg14GainRefit.checkGrid(dup).isEmpty());
        assertFalse(Kg14GainRefit.checkGrid(Kg14GainRefit.grid().subList(0, 1275)).isEmpty());
    }

    @Test
    void fAndAAndBValuesAreThePrintedOnes() {
        double[] f = Kg14GainRefit.fValues();
        assertEquals(11, f.length);
        double[] printed = {.0030, .0053, .0095, .0169, .030, .053, .095, .3, 1, 3, 10};
        for (int k = 0; k < 11; k++) assertEquals(printed[k], f[k], printed[k] * .01, "F " + k);
        assertEquals(.003, f[0], 1e-12);
        assertEquals(10, f[10]);
        List<Point> grid = Kg14GainRefit.grid();
        Point lFirst = Kg14GainRefit.at(0, 0, -1), lLast = Kg14GainRefit.at(0, 16, -1);
        assertEquals(.001, lFirst.a(), 1e-12);
        assertEquals(.1, lLast.a(), 1e-12);
        assertEquals(0, lFirst.b());
        Point hFirst = Kg14GainRefit.at(0, -1, 0), hLast = Kg14GainRefit.at(0, -1, 16);
        assertEquals(10, hFirst.b(), 1e-9);
        assertEquals(1000, hLast.b(), 1e-6);
        assertEquals(0, hFirst.a());
        // L = a / F and H = b / F as the floats the kit receives
        Point p = Kg14GainRefit.at(3, 8, 8);
        assertEquals((float) (p.a() / p.f()), p.gains().l());
        assertEquals((float) (p.b() / p.f()), p.gains().h());
        assertEquals(grid.get(p.id()), p);
        // the mixed grid is the quarter-decade subset of the pure arms
        for (Point m : grid) {
            if (m.kind() != Kind.MIXED) continue;
            assertEquals(Kg14GainRefit.pureL(m).a(), m.a());
            assertEquals(Kg14GainRefit.pureH(m).b(), m.b());
        }
    }

    /** Section 4, readings: out0 at (a, b, F) is the point (0, b, F) and the kit runs it as L = 0, exactly. */
    @Test
    void out0IsTheHOnlyTwin() {
        for (Point p : Kg14GainRefit.grid()) {
            Point t = Kg14GainRefit.twin(p);
            assertEquals(p.f(), t.f());
            assertEquals(p.jb(), t.jb());
            assertEquals(-1, t.ja());
            assertEquals(Kg14GainRefit.out0(p), t.gains(), "out0 gains of " + p.name());
            assertEquals(0f, Kg14GainRefit.out0(p).l());
            assertTrue(t.kind() == Kind.H_ONLY || t.kind() == Kind.ZERO);
        }
        assertEquals(Kind.ZERO, Kg14GainRefit.twin(Kg14GainRefit.at(2, 4, -1)).kind(), "an L-only point's twin is the zero point");
        assertSame(Kg14GainRefit.at(2, -1, 6), Kg14GainRefit.twin(Kg14GainRefit.at(2, -1, 6)));
    }

    private static void assertSame(Object a, Object b) { assertEquals(a, b); }

    /** The kit's out0 is L = 0: eq 6 with the feedforward term dropped equals eq 6 at L = 0, term for term. */
    @Test
    void kitOut0IsLEqualsZero() {
        Kg14Params withL = new Kg14Params(1f, .1f, .05f, 100f), noL = Kg14GainRefit.out0(Kg14GainRefit.at(5, 4, 8));
        Kg14Description d = Kg14Fixture.field(0, 4);
        Kg14Description dL = new Kg14Description(4, d.sets(), d.orders(), d.w(), withL);
        Kg14Description d0 = new Kg14Description(4, d.sets(), d.orders(), d.w(), new Kg14Params(1f, .1f, 0f, 100f));
        Kg14Equations out0 = new Kg14Equations(dL, Kg14Equations.Mutation.C_FEEDFORWARD_OUT0), lZero = new Kg14Equations(d0);
        float[] s = new float[out0.stateSize()];
        java.util.Random rng = new java.util.Random(7);
        for (int q = 0; q < s.length; q++) s[q] = rng.nextFloat() * .3f;
        float[] in = {1, 0, 0, 0};
        double[] a = new double[s.length], b = new double[s.length];
        out0.rhs(s, in, a);
        lZero.rhs(s, in, b);
        assertArrayEquals(a, b, 0.0);
        Kg14Equations out1 = new Kg14Equations(dL);
        double[] c = new double[s.length];
        out1.rhs(s, in, c);
        assertFalse(Arrays.equals(a, c), "the out1 reading differs where the feedforward term is not zero");
        assertEquals(0f, noL.l());
    }

    // ------------------------------------------------------------------------------------------ families

    @Test
    void familiesFollowTheta() {
        assertNull(Kg14GainRefit.family(Kind.ZERO, Double.NaN));
        assertEquals(Family.L_ONLY, Kg14GainRefit.family(Kind.L_ONLY, Double.NaN));
        assertEquals(Family.H_ONLY, Kg14GainRefit.family(Kind.H_ONLY, Double.NaN));
        assertEquals(Family.MIXED_L, Kg14GainRefit.family(Kind.MIXED, .5), "theta = .5 is L-heavy");
        assertEquals(Family.MIXED_L, Kg14GainRefit.family(Kind.MIXED, .93));
        assertEquals(Family.MIXED_H, Kg14GainRefit.family(Kind.MIXED, .4999));
        assertEquals(Family.MIXED_H, Kg14GainRefit.family(Kind.MIXED, .02));
        assertThrows(IllegalStateException.class, () -> Kg14GainRefit.family(Kind.MIXED, Double.NaN));
        assertEquals(.5, Kg14GainRefit.theta(-1e-5, -1e-5), 1e-15);
        assertEquals(.75, Kg14GainRefit.theta(-3e-5, -1e-5), 1e-12);
        assertEquals(.25, Kg14GainRefit.theta(-1e-5, -3e-5), 1e-12);
    }

    // ------------------------------------------------------------------------------------------ T1

    @Test
    void t1BandBindsEveryOneOfTheFifteenChunksOnBothSides() {
        assertTrue(Kg14GainRefit.t1(fifteen(V)));
        assertTrue(Kg14GainRefit.t1(fifteen(Kg14GainRefit.T1_LOW)), "the lower edge is in");
        assertTrue(Kg14GainRefit.t1(fifteen(Kg14GainRefit.T1_HIGH)), "the upper edge is in");
        assertEquals(-0.312e-4, Kg14GainRefit.T1_LOW);
        assertEquals(-0.115e-4, Kg14GainRefit.T1_HIGH);
        for (int q = 0; q < 15; q++) {
            double[] deep = fifteen(V), shallow = fifteen(V);
            deep[q] = Kg14GainRefit.T1_LOW - 1e-9; // CHOSEN's failure: too much inhibition
            shallow[q] = Kg14GainRefit.T1_HIGH + 1e-9; // no inhibition at rest
            assertFalse(Kg14GainRefit.t1(deep), "chunk " + q + " too deep");
            assertFalse(Kg14GainRefit.t1(shallow), "chunk " + q + " too shallow");
        }
        assertFalse(Kg14GainRefit.t1(fifteen(-2719e-4)), "CHOSEN under out1");
        assertFalse(Kg14GainRefit.t1(fifteen(0)), "the zero control");
        assertFalse(Kg14GainRefit.t1(fifteen(Double.NaN)));
        assertThrows(IllegalArgumentException.class, () -> Kg14GainRefit.t1(new double[12]));
    }

    @Test
    void theFifteenChunksAreTheNonItemOneOnesAtSixtyFour() {
        int[] t = Kg14GainRefit.nonItemOne(G4);
        assertArrayEquals(new int[] {1, 2, 3, 10, 11, 12, 13, 14, 15, 34, 35, 36, 37, 38, 39}, t);
        for (int j : t) assertEquals(0, G4.mask[j] & 1);
        assertEquals(12, Kg14GainRefit.twoAndThreeChunks(G4).length);
        assertEquals(49, Kg14GainRefit.itemOne(G4).length);
    }

    // ------------------------------------------------------------------------------------------ T2

    @Test
    void t2aChecksEachOfItsThreeParts() {
        double[] c = fig6a(G4);
        assertTrue(Kg14GainRefit.t2a(G4, c));
        double[] zeroItemOne = c.clone();
        zeroItemOne[chunks(G4, 0, 2)[0]] = 0; // an item-1 chunk at zero
        assertFalse(Kg14GainRefit.t2a(G4, zeroItemOne));
        double[] negativeItemOne = c.clone();
        negativeItemOne[chunks(G4, 0, 1, 2, 3)[5]] = -1e-5;
        assertFalse(Kg14GainRefit.t2a(G4, negativeItemOne));
        double[] flat = c.clone(); // 3-chunks as large as 2-chunks: not strictly decreasing
        for (int j = 0; j < G4.nc; j++) if ((G4.mask[j] & 1) != 0 && G4.size[j] == 3) flat[j] = 11.0e-4;
        assertFalse(Kg14GainRefit.t2a(G4, flat));
        double[] inverted = c.clone(); // 4-chunks above 3-chunks
        for (int j : chunks(G4, 0, 1, 2, 3)) inverted[j] = 9e-4;
        assertFalse(Kg14GainRefit.t2a(G4, inverted));
        double[] notArgmax = c.clone(); // the singleton below a 2-chunk
        notArgmax[0] = 10.9e-4;
        assertFalse(Kg14GainRefit.t2a(G4, notArgmax));
        double[] outside = c.clone(); // a chunk without item 1 above the singleton
        outside[chunks(G4, 1)[0]] = 14e-4;
        assertFalse(Kg14GainRefit.t2a(G4, outside));
    }

    @Test
    void t2bAndCNeedAOneTwoLeaderAboveTheSingleton() {
        int[] pair = chunks(G4, 0, 1);
        double[] c = new double[G4.nc];
        c[0] = 1.3e-3;
        c[pair[0]] = 3.35e-3;
        assertTrue(Kg14GainRefit.t2bc(G4, c));
        c[pair[0]] = 1.3e-3; // a tie goes to the lower index, the singleton
        assertFalse(Kg14GainRefit.t2bc(G4, c));
        c[pair[0]] = 1.2e-3;
        assertFalse(Kg14GainRefit.t2bc(G4, c), "the singleton leads");
        double[] other = new double[G4.nc];
        other[0] = 1.3e-3;
        other[chunks(G4, 0, 2)[0]] = 3.35e-3; // the leader is a {1,3} chunk
        assertFalse(Kg14GainRefit.t2bc(G4, other));
        double[] three = new double[G4.nc];
        three[chunks(G4, 0, 1, 2)[2]] = 3.35e-3; // the leader is a {1,2,3} chunk
        assertFalse(Kg14GainRefit.t2bc(G4, three));
        double[] second = new double[G4.nc];
        second[pair[1]] = 1.46e-2; // either {1,2} chunk counts
        assertTrue(Kg14GainRefit.t2bc(G4, second));
    }

    @Test
    void t2dNeedsTheWinnerAndAQuenchedField() {
        double[] c = fig6d(G4);
        assertTrue(Kg14GainRefit.t2d(G4, c));
        assertEquals(.018, Kg14GainRefit.T2D_LIMIT);
        double[] edge = c.clone();
        edge[20] = .018;
        edge[21] = -.018;
        assertTrue(Kg14GainRefit.t2d(G4, edge), "the band edges are in");
        double[] up = c.clone();
        up[7] = .0181;
        assertFalse(Kg14GainRefit.t2d(G4, up));
        double[] down = c.clone();
        down[7] = -.0181;
        assertFalse(Kg14GainRefit.t2d(G4, down));
        double[] twin = c.clone();
        twin[chunks(G4, 0, 1)[0]] = .5; // the other {1,2} chunk is not quenched
        assertFalse(Kg14GainRefit.t2d(G4, twin));
        double[] wrong = new double[G4.nc];
        wrong[chunks(G4, 0, 2)[0]] = .986; // the winner is a {1,3} chunk
        assertFalse(Kg14GainRefit.t2d(G4, wrong));
        double[] weak = c.clone(); // a winner below .2 still gates T2d (that is R-T2, reported)
        weak[chunks(G4, 0, 1)[1]] = .1;
        assertTrue(Kg14GainRefit.t2d(G4, weak), "winner identity and quench only; c > .2 by 6D is R-T2");
    }

    // ------------------------------------------------------------------------------------------ snapshots

    @Test
    void snapshotsAreLinearBetweenStepEnds() {
        double[] prev = {0, 2, -4}, cur = {1, 4, 4};
        assertArrayEquals(prev, Kg14GainRefit.interp(prev, cur, 0), 0);
        assertArrayEquals(cur, Kg14GainRefit.interp(prev, cur, 1), 0);
        assertArrayEquals(new double[] {.25, 2.5, -2}, Kg14GainRefit.interp(prev, cur, .25), 1e-15);
        double dt = Math.scalb(1.0, -8);
        // t = 1.4859 lies in the step that ends at 381 dt = 1.48828125, its start 380 dt = 1.484375
        assertEquals((1.4859 - 380 * dt) / dt, Kg14GainRefit.weight(1.4859, 380, dt), 1e-12);
        assertEquals(.4, Kg14GainRefit.weight(1.4859, 380, dt), .01);
        assertEquals(1.0, Kg14GainRefit.weight(380 * dt + dt, 380, dt), 0, "a time on a step end is that end");
        assertEquals(.5, Kg14GainRefit.weight(5.0 + dt / 2, 1280, dt), 1e-12);
    }

    // ------------------------------------------------------------------------------------------ trial scorers

    @Test
    void trialScorersSeparateRightSizeFromExactAndSupersetsFromSubsets() {
        int[] list = {0, 1};
        int[] pair = chunks(G4, 0, 1);
        int exact = G4.exact(list), other = pair[0] == exact ? pair[1] : pair[0];
        Stats clean = stats(exact, false, false);
        Score ok = Kg14GainRefit.score(G4, list, exact, clean, clean);
        assertTrue(ok.s() && ok.a() && ok.x() && ok.p());
        assertEquals("exact", ok.kind());
        Score perm = Kg14GainRefit.score(G4, list, other, clean, clean);
        assertTrue(perm.s() && perm.a() && perm.x());
        assertFalse(perm.p(), "the other order of the same set is right size, P-only miss");
        assertEquals("permutation", perm.kind());
        int otherSet = chunks(G4, 0, 2)[0];
        Score os = Kg14GainRefit.score(G4, list, otherSet, clean, clean);
        assertTrue(os.s());
        assertFalse(os.x());
        assertFalse(os.p());
        assertEquals("other-set", os.kind());
        int sup = chunks(G4, 0, 1, 2)[0];
        Score su = Kg14GainRefit.score(G4, list, sup, clean, clean);
        assertFalse(su.s());
        assertEquals("superset", su.kind());
        Score sb = Kg14GainRefit.score(G4, list, 0, clean, clean);
        assertFalse(sb.s());
        assertEquals("subset", sb.kind());
        Score ws = Kg14GainRefit.score(G4, list, chunks(G4, 2)[0], clean, clean);
        assertFalse(ws.s());
        assertEquals("wrong-size", ws.kind());
        Score none = Kg14GainRefit.score(G4, list, -1, clean, clean);
        assertFalse(none.s() || none.a() || none.p() || none.x());
        assertEquals("none", none.kind());
    }

    @Test
    void theAbsentHalfNeedsBothTheStepAndTheHorizon() {
        int[] list = {0, 1};
        int exact = G4.exact(list);
        assertTrue(Kg14GainRefit.score(G4, list, exact, stats(exact, false, false), stats(exact, false, false)).a());
        Score pickSuper = Kg14GainRefit.score(G4, list, exact, stats(exact, true, false), stats(exact, false, false));
        assertFalse(pickSuper.a(), "a superset above .2 at the pick step");
        assertFalse(pickSuper.aPick());
        assertTrue(pickSuper.s(), "S holds; the trial fails on A alone");
        Score endSuper = Kg14GainRefit.score(G4, list, exact, stats(exact, false, false), stats(chunks(G4, 0, 1, 2)[0], false, true));
        assertFalse(endSuper.a(), "the argmax at t = 30 is a superset");
        assertFalse(endSuper.aEnd());
        assertTrue(endSuper.s());
    }

    @Test
    void aPassesTriviallyForAFourItemListBecauseNoSupersetExists() {
        int[] list = {0, 1, 2, 3};
        float[] c = new float[G4.nc];
        int exact = G4.exact(list);
        c[exact] = .3f;
        float[] lo = new float[3 * 4];
        Arrays.fill(lo, 1f);
        Stats st = Kg14ScaleStudy.stats(G4, list, lo, c, exact, -1);
        assertFalse(st.superAbove());
        assertFalse(st.argmaxSuper());
        assertTrue(Kg14GainRefit.score(G4, list, exact, st, st).a());
    }

    @Test
    void failureKindsAreCountedByName() {
        Map<String, Integer> kinds = Kg14GainRefit.countKinds(List.of("exact", "superset", "superset", "none", "permutation"));
        assertEquals(2, kinds.get("superset"));
        assertEquals(1, kinds.get("none"));
        assertEquals("none=1 permutation=1 superset=2", Kg14GainRefit.kindText(kinds), "exact is not a failure and names sort");
    }

    // ------------------------------------------------------------------------------------------ the step rule

    @Test
    void theStepRuleReRunsAtHalfAndQuarterAndThenFails() {
        List<Double> ran = new ArrayList<>();
        Stepped<Double> ok = Kg14GainRefit.stepRule(dt -> { ran.add(dt); return .5; }, r -> r);
        assertEquals(List.of(Math.scalb(1.0, -8)), ran);
        assertFalse(ok.unstable());
        assertEquals(Math.scalb(1.0, -8), ok.dt());
        ran.clear();
        Stepped<Double> second = Kg14GainRefit.stepRule(dt -> { ran.add(dt); return dt > Math.scalb(1.0, -9) ? 1.5 : 1.49; }, r -> r);
        assertEquals(List.of(Math.scalb(1.0, -8), Math.scalb(1.0, -9)), ran, "1.5 reaches the rule");
        assertEquals(Math.scalb(1.0, -9), second.dt());
        assertFalse(second.unstable());
        ran.clear();
        Stepped<Double> third = Kg14GainRefit.stepRule(dt -> { ran.add(dt); return dt > Math.scalb(1.0, -10) ? 3.0 : 1.2; }, r -> r);
        assertEquals(3, ran.size());
        assertEquals(Math.scalb(1.0, -10), third.dt());
        assertFalse(third.unstable());
        ran.clear();
        Stepped<Double> bad = Kg14GainRefit.stepRule(dt -> { ran.add(dt); return 2.0; }, r -> r);
        assertTrue(bad.unstable(), "still 1.5 or more at 2^-10: FAIL-unstable");
        assertEquals(Math.scalb(1.0, -10), bad.dt());
        assertEquals(3, ran.size(), "it is not rerun at a smaller step");
        assertEquals(3, bad.attempts());
        assertTrue(Kg14GainRefit.stepRule(dt -> Double.NaN, r -> r).unstable(), "a NaN rate is not stable");
    }

    // ------------------------------------------------------------------------------------------ caps and selection

    static Cand cand(int id, int fk, Family fam, double t1, double ab) { return new Cand(id, fk, fam, t1, ab); }

    @Test
    void noCapWhenFourHundredOrFewerPass() {
        List<Cand> few = new ArrayList<>();
        for (int q = 0; q < 400; q++) few.add(cand(q, q % 11, Family.values()[q % 4], V, q));
        assertEquals(400, Kg14GainRefit.roundRobin(few, 400).size());
        assertEquals(few, Kg14GainRefit.roundRobin(few, 400));
    }

    @Test
    void roundRobinTakesEveryCellThenTheNearestOfEach() {
        List<Cand> many = new ArrayList<>();
        int id = 0;
        // 11 F x 4 families; 12 candidates in every cell with t1 values spaced around -0.214e-4
        for (int fk = 0; fk < 11; fk++) {
            for (Family fam : Family.values()) {
                for (int q = 0; q < 12; q++) many.add(cand(id++, fk, fam, -0.214e-4 + (q - 6) * 1e-7, id));
            }
        }
        List<Cand> got = Kg14GainRefit.roundRobin(many, 400);
        assertEquals(400, got.size());
        // 44 cells, 9 full turns = 396, then 4 of the next turn, in cell order (F ascending, family order)
        Map<String, Integer> perCell = new HashMap<>();
        for (Cand c : got) perCell.merge(c.fk() + "/" + c.family(), 1, Integer::sum);
        assertEquals(44, perCell.size(), "every cell is represented");
        int tens = 0;
        for (int n : perCell.values()) {
            assertTrue(n == 9 || n == 10);
            if (n == 10) tens++;
        }
        assertEquals(4, tens);
        for (Family fam : Family.values()) assertEquals(10, perCell.get("0/" + fam) == null ? 0 : perCell.get("0/" + fam), "the first cells take the extra turn");
        // the first pass takes cell 0's nearest: q = 6 has t1 = -0.214e-4 exactly
        assertEquals(-0.214e-4, got.get(0).meanT1(), 1e-15);
        assertEquals(0, got.get(0).fk());
        assertEquals(Family.L_ONLY, got.get(0).family());
        assertEquals(Family.H_ONLY, got.get(1).family());
        assertEquals(Family.MIXED_L, got.get(2).family());
        assertEquals(Family.MIXED_H, got.get(3).family());
        assertEquals(1, got.get(4).fk());
    }

    @Test
    void roundRobinTiesGoToTheSmallerSumAndStopsMidTurn() {
        List<Cand> cells = new ArrayList<>();
        cells.add(cand(0, 0, Family.L_ONLY, -0.214e-4, 5));
        cells.add(cand(1, 0, Family.L_ONLY, -0.214e-4, 2)); // the same distance, smaller a + b
        cells.add(cand(2, 0, Family.H_ONLY, -0.30e-4, 1));
        cells.add(cand(3, 1, Family.L_ONLY, -0.20e-4, 1));
        List<Cand> got = Kg14GainRefit.roundRobin(padTo(cells, 401), 3);
        assertEquals(3, got.size(), "the cap can end a turn early");
        assertEquals(1, got.get(0).id());
        assertEquals(2, got.get(1).id());
        assertEquals(3, got.get(2).id());
    }

    /** The cap only applies above 400 passers; pad with distant candidates in a far cell. */
    private static List<Cand> padTo(List<Cand> base, int total) {
        List<Cand> out = new ArrayList<>(base);
        for (int q = out.size(); q < total; q++) out.add(cand(1000 + q, 10, Family.MIXED_H, -9, 9));
        return out;
    }

    @Test
    void oneRepresentativePerCell() {
        List<Cand> c = List.of(cand(0, 0, Family.L_ONLY, -0.30e-4, 1), cand(1, 0, Family.L_ONLY, -0.22e-4, 9), cand(2, 0, Family.L_ONLY, -0.206e-4, 3),
                               cand(3, 0, Family.H_ONLY, -0.2e-4, 4), cand(4, 3, Family.H_ONLY, -0.2e-4, 4), cand(5, 3, Family.H_ONLY, -0.2e-4, 3));
        List<Cand> reps = Kg14GainRefit.cellRepresentatives(c);
        assertEquals(List.of(1, 3, 5), reps.stream().map(Cand::id).toList(), "nearest -0.214e-4 per cell; the tie goes to the smaller a + b");
    }

    @Test
    void stageCTakesTheMostPassingNeighboursThenTheNearestThenTheLowerF() {
        Cand a = cand(10, 4, Family.L_ONLY, -0.30e-4, 1), b = cand(11, 5, Family.L_ONLY, -0.25e-4, 1), c = cand(12, 6, Family.L_ONLY, -0.2e-4, 1);
        Map<Integer, List<Integer>> nb = new HashMap<>();
        nb.put(10, List.of(11, 99));
        nb.put(11, List.of(10, 12, 98));
        nb.put(12, List.of(11, 97));
        Set<Integer> passers = Set.of(10, 11, 12);
        assertEquals(11, Kg14GainRefit.stageCPoint(List.of(a, b, c), passers, nb::get).id(), "two passing neighbours; 98 and 99 do not pass");
        nb.put(10, List.of(11, 12)); // now a and b have two each
        nb.put(12, List.of(11, 10));
        assertEquals(12, Kg14GainRefit.stageCPoint(List.of(a, b, c), passers, nb::get).id(), "10, 11, 12 all have two; 12 is nearest -0.214e-4");
        Cand d = cand(13, 3, Family.L_ONLY, -0.2e-4, 1);
        nb.put(13, List.of(10, 11));
        assertEquals(13, Kg14GainRefit.stageCPoint(List.of(a, b, c, d), Set.of(10, 11, 12, 13), nb::get).id(), "equal distance to 12: the lower F");
        assertNull(Kg14GainRefit.stageCPoint(List.of(), passers, nb::get));
    }

    @Test
    void gridNeighboursAreOnTheirOwnGrid() {
        Point m = Kg14GainRefit.at(5, 8, 8);
        Set<Integer> expect = Set.of(Kg14GainRefit.at(4, 8, 8).id(), Kg14GainRefit.at(6, 8, 8).id(), Kg14GainRefit.at(5, 6, 8).id(),
                                     Kg14GainRefit.at(5, 10, 8).id(), Kg14GainRefit.at(5, 8, 6).id(), Kg14GainRefit.at(5, 8, 10).id());
        assertEquals(expect, new HashSet<>(Kg14GainRefit.neighbours(m)), "a mixed point steps a quarter decade");
        Point l = Kg14GainRefit.at(0, 0, -1);
        assertEquals(Set.of(Kg14GainRefit.at(1, 0, -1).id(), Kg14GainRefit.at(0, 1, -1).id()), new HashSet<>(Kg14GainRefit.neighbours(l)), "an eighth decade, at the grid's edges");
        Point h = Kg14GainRefit.at(10, -1, 16);
        assertEquals(Set.of(Kg14GainRefit.at(9, -1, 16).id(), Kg14GainRefit.at(10, -1, 15).id()), new HashSet<>(Kg14GainRefit.neighbours(h)));
    }

    // ------------------------------------------------------------------------------------------ outcome selection

    static Results base() {
        return new Results(true, true, true, true, true, 100, C3.PASS, 10, 5, 3, 2, null);
    }

    static StageCPoint sc(boolean fresh, boolean lists, boolean dt, C3 c3) { return new StageCPoint(1, fresh, lists, dt, c3); }

    static Results withC(StageCPoint... pts) {
        Results b = base();
        return new Results(b.d0(), b.c1(), b.c1b(), b.c1c(), b.c2(), b.stageAPassers(), b.c3Controls(), b.meetSelection(), b.b1Passers(), b.b2Ran(),
                           b.b2Passers(), List.of(pts));
    }

    @Test
    void everyPathToO0() {
        Results b = base();
        assertEquals(Outcome.O0, Kg14GainRefit.outcome(new Results(false, true, true, true, true, 100, C3.PASS, 10, 5, 3, 2, null)), "D0");
        assertEquals(Outcome.O0, Kg14GainRefit.outcome(new Results(true, false, true, true, true, 100, C3.PASS, 10, 5, 3, 2, null)), "C1");
        assertEquals(Outcome.O0, Kg14GainRefit.outcome(new Results(true, true, false, true, true, 100, C3.PASS, 10, 5, 3, 2, null)), "C1b");
        assertEquals(Outcome.O0, Kg14GainRefit.outcome(new Results(true, true, true, false, true, 100, C3.PASS, 10, 5, 3, 2, null)), "C1c");
        assertEquals(Outcome.O0, Kg14GainRefit.outcome(new Results(true, true, true, true, false, 100, C3.PASS, 10, 5, 3, 2, null)), "C2");
        assertEquals(Outcome.O0, Kg14GainRefit.outcome(new Results(true, true, true, true, true, 0, C3.PASS, -1, -1, -1, -1, null)), "no Stage A passer");
        assertEquals(Outcome.O0, Kg14GainRefit.outcome(new Results(true, true, true, true, true, 100, C3.FAIL, 10, 5, 3, 2, null)), "C3 at a control fails");
        assertEquals(Outcome.O0, Kg14GainRefit.outcome(new Results(true, true, true, true, true, 100, C3.TIMEOUT, 10, 5, 3, 2, null)), "C3 at a control times out");
        assertEquals(Outcome.O0, Kg14GainRefit.outcome(new Results(false, false, false, false, false, 0, C3.FAIL, -1, -1, -1, -1, null)), "everything at once");
        assertNotNull(b);
    }

    @Test
    void o1WhenAStageCPointPassesEverythingC3Included() {
        assertEquals(Outcome.O1, Kg14GainRefit.outcome(withC(sc(true, true, true, C3.PASS))));
        assertEquals(Outcome.O1, Kg14GainRefit.outcome(withC(sc(true, true, false, C3.PASS), sc(true, true, true, C3.PASS))), "one confirmed point is enough");
        assertEquals(Outcome.O1, Kg14GainRefit.outcome(withC(sc(true, true, true, C3.FAIL), sc(true, true, true, C3.PASS))), "O1 before O2v");
    }

    @Test
    void o2WhenNoStageCPointPassesTheThreeChecks() {
        assertEquals(Outcome.O2, Kg14GainRefit.outcome(withC(sc(false, true, true, C3.PASS))), "fresh draw fails");
        assertEquals(Outcome.O2, Kg14GainRefit.outcome(withC(sc(true, false, true, C3.PASS))), "all-list fails");
        assertEquals(Outcome.O2, Kg14GainRefit.outcome(withC(sc(true, true, false, C3.PASS))), "2^-9 fails");
        assertEquals(Outcome.O2, Kg14GainRefit.outcome(withC(sc(false, false, false, C3.FAIL), sc(false, true, true, C3.TIMEOUT))), "C3 does not rescue a failed check");
        assertEquals(Outcome.O2, Kg14GainRefit.outcome(withC(sc(false, true, true, C3.FAIL))));
    }

    @Test
    void o2vWhenThreeChecksPassAndC3FailsOrTimesOut() {
        assertEquals(Outcome.O2V, Kg14GainRefit.outcome(withC(sc(true, true, true, C3.FAIL))));
        assertEquals(Outcome.O2V, Kg14GainRefit.outcome(withC(sc(true, true, true, C3.TIMEOUT))), "a timeout counts as vehicle-dependent");
        assertEquals(Outcome.O2V, Kg14GainRefit.outcome(withC(sc(false, true, true, C3.PASS), sc(true, true, true, C3.FAIL))));
    }

    @Test
    void anUnreadC3AtAStageCPointLeavesTheOutcomePending() {
        assertEquals(Outcome.PENDING, Kg14GainRefit.outcome(withC(sc(true, true, true, C3.NOT_RUN))));
        assertEquals(Outcome.O1, Kg14GainRefit.outcome(withC(sc(true, true, true, C3.NOT_RUN), sc(true, true, true, C3.PASS))));
        assertEquals(Outcome.O2, Kg14GainRefit.outcome(withC(sc(false, true, true, C3.NOT_RUN))), "a failed check ends it whatever C3 says");
    }

    @Test
    void o3O4aO4b() {
        // B1 passers, B2 ran, none passed it
        assertEquals(Outcome.O3, Kg14GainRefit.outcome(new Results(true, true, true, true, true, 100, C3.PASS, 10, 5, 3, 0, null)));
        // Stage A passers, nothing meets selection
        assertEquals(Outcome.O4A, Kg14GainRefit.outcome(new Results(true, true, true, true, true, 100, C3.PASS, 0, 0, -1, -1, null)));
        // selection met, no trajectory
        assertEquals(Outcome.O4B, Kg14GainRefit.outcome(new Results(true, true, true, true, true, 100, C3.PASS, 7, 0, -1, -1, null)));
    }

    @Test
    void pendingWhileAStageHasNotRun() {
        assertEquals(Outcome.PENDING, Kg14GainRefit.outcome(new Results(true, true, true, true, true, -1, C3.NOT_RUN, -1, -1, -1, -1, null)), "controls only");
        assertEquals(Outcome.PENDING, Kg14GainRefit.outcome(new Results(true, true, true, true, true, 100, C3.NOT_RUN, -1, -1, -1, -1, null)), "C3 at the controls not read");
        assertEquals(Outcome.PENDING, Kg14GainRefit.outcome(new Results(true, true, true, true, true, 100, C3.PASS, -1, -1, -1, -1, null)), "B1 not run");
        assertEquals(Outcome.PENDING, Kg14GainRefit.outcome(new Results(true, true, true, true, true, 100, C3.PASS, 10, 5, -1, -1, null)), "B2 not run");
        assertEquals(Outcome.PENDING, Kg14GainRefit.outcome(new Results(true, true, true, true, true, 100, C3.PASS, 10, 5, 3, 2, null)), "Stage C not run");
    }

    @Test
    void c3StatusOfTheControlsIsTheWorstOfFour() {
        // Amendment 1: C3 at CHOSEN gates under out1 only; chosen-out0 is recorded, never gating.
        List<String> all = Kg14GainRefit.C3_CONTROLS;
        assertEquals(4, all.size());
        assertFalse(all.contains("chosen-out0"));
        Map<String, C3> recorded = new HashMap<>();
        for (String w : all) recorded.put(w, C3.PASS);
        recorded.put("chosen-out0", C3.FAIL);
        assertEquals(C3.PASS, Kg14GainRefit.worst(all, recorded), "chosen-out0 does not gate");
        Map<String, C3> ok = new HashMap<>();
        for (String w : all) ok.put(w, C3.PASS);
        assertEquals(C3.PASS, Kg14GainRefit.worst(all, ok));
        Map<String, C3> missing = new HashMap<>(ok);
        missing.remove("band-H");
        assertEquals(C3.NOT_RUN, Kg14GainRefit.worst(all, missing));
        Map<String, C3> slow = new HashMap<>(ok);
        slow.put("zero", C3.TIMEOUT);
        assertEquals(C3.TIMEOUT, Kg14GainRefit.worst(all, slow));
        slow.put("chosen-out1", C3.FAIL);
        assertEquals(C3.FAIL, Kg14GainRefit.worst(all, slow), "a finished disagreement is a failure whatever else timed out");
    }

    // ------------------------------------------------------------------------------------------ R-T3, the ledger

    @Test
    void slopeOfFigureOnModel() {
        double[] model = {1e-4, 3e-4, 5e-4, 9e-4, 12e-4}, figure = new double[5];
        for (int q = 0; q < 5; q++) figure[q] = .417 * model[q] + 1.1e-4;
        assertEquals(.417, Kg14GainRefit.slope(model, figure), 1e-9);
        assertEquals(-2.0, Kg14GainRefit.slope(new double[] {1, 2, 3}, new double[] {5, 3, 1}), 1e-12);
        assertTrue(Double.isNaN(Kg14GainRefit.slope(new double[] {1, 1}, new double[] {1, 2})), "no spread in the model");
    }

    @Test
    void theFigureValuesComeFromTheDigitizedFile() {
        double[] fig = Kg14GainRefit.figure6A();
        assertEquals(64, fig.length);
        assertEquals(13.79178e-4, fig[0], 1e-8);
        assertTrue(Double.isNaN(fig[3]), "the fourth chunk's gray ring did not digitize");
        assertEquals(-0.2137e-4, fig[10], 1e-8);
    }

    @Test
    void ledgerComparisonUsesTheLargerOfOnePixelAndOnePercent() {
        assertTrue(Kg14GainRefit.agrees(-2718.9e-4, -2719e-4));
        assertTrue(Kg14GainRefit.agrees(-2740e-4, -2719e-4), "1% of 2719e-4 is 27e-4");
        assertFalse(Kg14GainRefit.agrees(-2760e-4, -2719e-4));
        assertTrue(Kg14GainRefit.agrees(-5.116e-4, -5.1e-4));
        assertTrue(Kg14GainRefit.agrees(-5.1e-4 + 0.04e-4, -5.1e-4), "1% of 5.1e-4 is .051e-4");
        assertFalse(Kg14GainRefit.agrees(-4.9e-4, -5.1e-4));
        assertTrue(Kg14GainRefit.agrees(-0.2e-4 - 0.03e-4, -0.2e-4), "below the pixel floor the 1 px, .033e-4, rules");
        assertFalse(Kg14GainRefit.agrees(-0.2e-4 - 0.04e-4, -0.2e-4));
    }

    @Test
    void holdoutComparisonIsAgainstTheScaleStudysNineMisses() {
        List<String> nine = Kg14GainRefit.recordedMisses();
        assertEquals(9, nine.size());
        assertTrue(nine.contains("6/0/0 1/40"), nine.toString());
        assertTrue(nine.contains("9/4/0/9"));
        assertTrue(Kg14GainRefit.holdoutMatches(71, 66, 66, new ArrayList<>(nine)).isEmpty());
        assertFalse(Kg14GainRefit.holdoutMatches(72, 66, 66, new ArrayList<>(nine)).isEmpty());
        assertFalse(Kg14GainRefit.holdoutMatches(71, 65, 66, new ArrayList<>(nine)).isEmpty());
        assertFalse(Kg14GainRefit.holdoutMatches(71, 66, 65, new ArrayList<>(nine)).isEmpty());
        List<String> other = new ArrayList<>(nine);
        other.set(0, "6/0/0 1/41");
        assertFalse(Kg14GainRefit.holdoutMatches(71, 66, 66, other).isEmpty(), "a different pick on a recorded miss");
        other = new ArrayList<>(nine);
        other.remove(0);
        assertFalse(Kg14GainRefit.holdoutMatches(71, 66, 66, other).isEmpty(), "a miss fewer");
    }

    // ------------------------------------------------------------------------------------------ the kit

    static Kg14Circuit circuit(Kg14Params gains, int seed, int n) {
        Kg14Description d = Kg14Fixture.field(seed, n);
        return new Kg14Circuit(new Kg14Description(n, d.sets(), d.orders(), d.w(), gains), 1);
    }

    /** A snapshot is the linear interpolation of the two bracketing step ends, and the run reads the kit's own steps. */
    @Test
    void aRunsSnapshotIsInterpolatedFromItsStepEnds() {
        double dt = Kg14GainRefit.DT;
        Kg14Params gains = Kg14Params.CHOSEN;
        Geometry g = new Geometry(Kg14Fixture.field(0, 4));
        RunResult r = Kg14GainRefit.run(circuit(gains, 0, 4), g, new int[] {0, 1}, dt, 1.4859, new double[] {1.0, 1.4859}, false);
        // the same state by hand: steps 380 and 381
        Kg14Circuit k = circuit(gains, 0, 4);
        int[] list = {0, 1};
        float[] prev = null, cur = null;
        for (int s = 0; s < 381; s++) {
            Kg14Protocol.write(list, s, dt, k.input(), 4, 0, 1);
            if (s == 380) prev = k.upper().state().clone();
            k.step((float) dt);
        }
        cur = k.upper().state().clone();
        double w = (1.4859 - 380 * dt) / dt;
        double[] want = new double[64];
        for (int j = 0; j < 64; j++) want[j] = (1 - w) * prev[j] + w * cur[j];
        assertArrayEquals(want, r.snaps()[1], 0);
        assertEquals(1.0 / dt, 256, 0);
        // t = 1.0 is exactly a step end: the state after 256 steps
        Kg14Circuit k2 = circuit(gains, 0, 4);
        for (int s = 0; s < 256; s++) {
            Kg14Protocol.write(list, s, dt, k2.input(), 4, 0, 1);
            k2.step((float) dt);
        }
        float[] at = k2.upper().state();
        for (int j = 0; j < 64; j++) assertEquals(at[j], r.snaps()[0][j], 0, "chunk " + j);
        assertEquals(381, r.steps());
    }

    /** The run's pick, its step and the winner are the readout's own, on a few trials at 64 and 205 chunks. */
    @Test
    void aRunPicksAsTheReadoutDoes() {
        double dt = Kg14GainRefit.DT;
        for (int[] spec : new int[][] {{4, 0, 1}, {4, 1, 2}, {5, 0, 2}, {5, 2, 1}}) {
            int n = spec[0], seed = spec[1], len = spec[2];
            int[] list = new int[len];
            for (int q = 0; q < len; q++) list[q] = q;
            Geometry g = new Geometry(Kg14Fixture.field(seed, n));
            Kg14Circuit k = circuit(Kg14Params.CHOSEN, seed, n);
            Kg14Readout.Pick ref = Kg14Readout.select(k, new int[][] {list}, dt)[0];
            RunResult r = Kg14GainRefit.run(circuit(Kg14Params.CHOSEN, seed, n), g, list, dt, Kg14Params.T_END, new double[0], true);
            assertEquals(ref.winner(), r.pick(), "pick of " + n + "/" + seed + "/" + len);
            assertEquals(ref.step(), r.at(), "step");
            assertNotNull(r.atEnd(), "the run goes on to the horizon");
        }
    }

    @Test
    void aRunToTheHorizonKeepsTheEndStateAndStopsOnlyThere() {
        double dt = Kg14GainRefit.DT;
        Geometry g = new Geometry(Kg14Fixture.field(0, 4));
        RunResult r = Kg14GainRefit.run(circuit(Kg14Params.CHOSEN, 0, 4), g, new int[] {0, 1}, dt, Kg14Params.T_END, new double[0], true);
        assertEquals(7680, r.steps());
        assertNotNull(r.atPick());
        assertNotNull(r.atEnd());
        assertTrue(r.pick() >= 0);
        assertTrue(r.maxRate() > 0 && r.maxRate() < Kg14GainRefit.RATE_LIMIT);
    }

    /** The meter's largest self-rate x dt is the reference's own selfRate, term for term. */
    @Test
    void theRateMeterAgreesWithTheReference() {
        double dt = Kg14GainRefit.DT;
        Kg14Params gains = new Kg14Params(1f, .03f, .3f, 40f);
        Kg14Description d = Kg14Fixture.field(0, 4);
        Kg14Description dg = new Kg14Description(4, d.sets(), d.orders(), d.w(), gains);
        Geometry g = new Geometry(dg);
        Kg14Circuit k = new Kg14Circuit(dg, 1);
        Kg14Equations ref = new Kg14Equations(dg);
        Kg14GainRefit.Meter meter = new Kg14GainRefit.Meter(g, gains, dt);
        double expect = 0;
        int[] list = {0, 1};
        for (int s = 0; s < 700; s++) {
            Kg14Protocol.write(list, s, dt, k.input(), 4, 0, 1);
            meter.before(k.upper().state());
            float[] before = k.upper().state().clone();
            k.step((float) dt);
            meter.after(k);
            for (int j = 0; j < 64; j++) {
                expect = Math.max(expect, Math.abs(ref.selfRate(j, before[j], k.bottomUp(j, 0), k.feedforward(j, 0), k.masking(j, 0))) * dt);
            }
        }
        assertTrue(expect > 0);
        assertEquals(expect, meter.max(), expect * 1e-9);
    }

    // ------------------------------------------------------------------------------------------ C2 and Stage A on a few points

    /** C2: at a = b = 0 the fifteen chunks stay at zero and fail T1 on the shallow side. */
    @Test
    void zeroControlStaysAtZeroAndFailsT1() {
        double dt = Kg14GainRefit.DT;
        Point zero = Kg14GainRefit.at(3, -1, -1);
        Kg14GainRefit.ASeed s = Kg14GainRefit.stageASeed(zero.gains(), 0, dt);
        for (double v : s.v15()) assertEquals(0.0, v);
        assertFalse(s.t1(), "zero is shallower than the band");
        assertEquals(15, s.v15().length);
    }

    /** The CHOSEN gains fail T1 by a large factor on the deep side; a band-centre gain passes it. */
    @Test
    void chosenFailsT1AndABandPointPasses() {
        double dt = Kg14GainRefit.DT;
        Kg14GainRefit.ASeed chosen = Kg14GainRefit.stageASeed(Kg14Params.CHOSEN, 0, dt);
        assertFalse(chosen.t1());
        double mean = Arrays.stream(chosen.v15()).average().orElseThrow();
        assertTrue(Kg14GainRefit.agrees(mean, -2719e-4), "the ledger's out1 value, got " + mean);
        assertTrue(chosen.t2a(), "T2a holds at CHOSEN: it does not test the gains");
        // L-only, F = 1, a = .0135: the ledger's slope puts the band at roughly a in [.0074, .020]
        Kg14Params band = new Kg14Params(1f, 1f, .0135f, 0f);
        Kg14GainRefit.ASeed in = Kg14GainRefit.stageASeed(band, 0, dt);
        assertTrue(in.t1(), Arrays.toString(in.v15()));
        assertTrue(in.t2a());
        assertTrue(chosen.rate() < Kg14GainRefit.RATE_LIMIT);
    }

    @Test
    void stageAOnAFewPointsWritesRowsAndFindsPassers(@TempDir Path dir) {
        List<Point> pts = List.of(Kg14GainRefit.at(9, -1, -1), Kg14GainRefit.at(9, 8, -1), Kg14GainRefit.at(9, -1, 8), Kg14GainRefit.at(9, 8, 8));
        Kg14GainRefit.Gate gate = Kg14GainRefit.stageA(dir, pts);
        assertEquals(20, Kg14ScaleStudy.readTsv(dir.resolve("stage-a.tsv")).size(), "four points, five seeds");
        Map<String, String> row = Kg14ScaleStudy.readTsv(dir.resolve("stage-a.tsv")).get(5);
        assertEquals(Integer.toString(pts.get(1).id()), row.get("point"));
        assertEquals("L-only", row.get("family"));
        assertEquals("0", row.get("seed"));
        for (int q = 1; q <= 15; q++) assertNotNull(row.get("v" + q));
        Map<String, String> mixed = Kg14ScaleStudy.readTsv(dir.resolve("stage-a.tsv")).get(15);
        assertTrue(mixed.get("family").startsWith("mixed"), mixed.toString());
        double theta = Double.parseDouble(mixed.get("theta"));
        assertTrue(theta > 0 && theta < 1);
        // the zero control row never passes; which others do depends on the gains, but the passers are read back from the file
        Set<Integer> passers = Kg14GainRefit.stageAPassers(dir);
        assertFalse(passers.contains(pts.get(0).id()));
        assertTrue(gate.info().stream().anyMatch(l -> l.contains("passers")));
    }

    // ------------------------------------------------------------------------------------------ D0

    @Test
    void d0PassesOnTheCommittedFixtures(@TempDir Path dir) {
        Kg14GainRefit.Gate gate = Kg14GainRefit.d0(dir);
        assertTrue(gate.passed(), String.join("\n", gate.lines()));
        assertTrue(Kg14ScaleStudy.readLines(dir.resolve("static-checks.txt")).contains("D0 GATE PASS"));
    }

    @Test
    void labelsCarryTheStandingConditionVerbatim() {
        assertEquals("T1 passes are conditional on the printed time scale; H-arm passes also on the item-1 overshoot", Kg14GainRefit.CONDITION);
    }
}
