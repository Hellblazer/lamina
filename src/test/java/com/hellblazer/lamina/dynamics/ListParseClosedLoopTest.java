// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics;

import com.hellblazer.lamina.cortical.listparse.ListParseParams;
import com.hellblazer.lamina.cortical.pathway.Precision;
import com.hellblazer.lamina.dynamics.ListParseSubject.Impl;
import com.hellblazer.lamina.dynamics.ListParseSubject.Kit;
import com.hellblazer.lamina.dynamics.fidelity.OdeFidelityChecker;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static com.hellblazer.lamina.dynamics.ListParseSelectivityTest.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;

/**
 * {@link ListParseSelectivityTest} with the printed top-down loop closed: the Eq (3) term
 * {@code Σ_j f1(C_j) M_ji} into layer 6, with learning (Eqs 6 and 8) on. Same protocol (b = .7, dt = 5e-5,
 * self-rate check, read at {@code t = 5N} and {@code 5N + 5}); the working memory is the same, the circuit
 * is the kit circuit with eqs 6 and 8 attached and the top-down term on.
 *
 * <p><b>Prediction</b> (recorded before the run): closing the loop from uniform {@code M = .001} changes
 * nothing, because every chunk sends the same pattern to layer 6; the superset misses stay, and f2 stays
 * under 1e-5, so learning stays off. Falsified by set-correct above 0 at {@code N <= n-2}, a winner at
 * {@code C >= 1e-5}, or W or M moving measurably.
 *
 * <p><b>Outstar fixed point</b> ({@code M*}): Eq (8) gives {@code M_ji -> Y_i}; {@code M*_ji} is the layer 6
 * pattern {@code Y_i} at the end of chunk j's own sequence's last window (working memory alone), for every
 * item i, the weights Eq (8) would converge to if the chunk had been active during that sequence. For a
 * subset chunk the sequence is its items in ascending order. The same is done for {@code W} (the Eq 6
 * instar fixed point of {@link ListParseSelectivityTest#instarFixedPoints}).
 *
 * <p><b>Drift</b> is reported twice: in the law's weights and in double, integrating Eqs (6) and (8) alongside
 * the production trajectory ({@link ListParseSelectivityTest#shadowStep}); the double shadow reads the production
 * state and does not feed back. The production weights are the compensated pair, exact value {@code hi - lo}, so
 * they follow the shadow; the PLAIN_FP32 path is where an increment below half an ulp of .001, about 6e-11, is
 * absorbed and the weight does not move. The absorption assertions run on that path ({@code absorbing}) and the
 * production weights are held to the shadow within 1e-3 relative beside them.
 *
 * @author Hal Hildebrand
 */
@Tag("slow") // long closed-loop experiment runs: excluded from the default build (pom surefire.excludedGroups)
@org.junit.jupiter.api.extension.ExtendWith(ListParseSubject.InertChunks.class) // every working-memory subject keeps its chunk at exactly 0
class ListParseClosedLoopTest {

    /** The absorbing path: eqs 6 and 8 in plain FP32, where an increment under half an ulp of the weight is dropped. */
    static Experiment absorbing(Experiment e) {
        return e.withPrecision(Precision.PLAIN_FP32);
    }

    /** The production weights (exact hi - lo) follow the double shadow: drift within 1e-3 relative. */
    static void assertFollowsShadow(Summary s, String what) {
        assertTrue(s.dWd() > 0 && s.dMd() > 0, what + ": the shadow drift is live: W " + s.dWd() + " M " + s.dMd());
        assertEquals(s.dWd(), s.dW(), 1e-3 * s.dWd(), what + ": production W drift " + s.dW() + " vs shadow " + s.dWd());
        assertEquals(s.dMd(), s.dM(), 1e-3 * s.dMd(), what + ": production M drift " + s.dM() + " vs shadow " + s.dMd());
    }

    /** M* for every chunk: the layer 6 pattern at the end of the chunk's own sequence. */
    static float[][] outstarFixedPoints(int n, List<int[]> chunks) {
        var m = new float[chunks.size()][];
        for (int j = 0; j < chunks.size(); j++) m[j] = storedY(n, chunks.get(j));
        return m;
    }

    record Summary(Experiment exp, int[] set, int[] order, int[] lists, double winnerMin, double winnerMax,
                   double peakC, double peakF2, double peakFb, double dW, double dM, double dWd, double dMd, double rate,
                   int winnersDiffer, int setDiffer, int heldDiffer, double maxRelDc, Score score) {}

    /**
     * Run, score and print one configuration. If the self-rate check fails at dt = 5e-5 (rate*dt >= 1.5) the
     * configuration is rerun at a step that brings it near .5 and the rerun is the result. {@code open} is the
     * open-loop run on the same chunks, or null.
     */
    static Summary report(Experiment e, int maxLen, boolean ordered, Experiment open) {
        e.run(maxLen);
        while (e.maxRateDt.get() >= 1.5) {
            int k = (int) Math.ceil(e.maxRateDt.get() / 0.5);
            System.out.println(String.format("== %s: UNSTABLE at dt %.1e (max self-rate*dt %.3f); rerun at dt/%d",
                                             e.name, e.dt, e.maxRateDt.get(), k));
            e = e.again(e.name + "@dt/" + k, e.dt / k);
            e.run(maxLen);
        }
        var sc = score(e, maxLen, ordered, false);
        double peakC = 0, peakF2 = 0, peakFb = 0, dw = 0, dm = 0, dwd = 0, dmd = 0;
        for (var v : e.stats.values()) {
            peakF2 = Math.max(peakF2, v[0]);
            peakC = Math.max(peakC, v[1]);
            peakFb = Math.max(peakFb, v[2]);
            dw = Math.max(dw, v[3]);
            dm = Math.max(dm, v[4]);
            dwd = Math.max(dwd, v[5]);
            dmd = Math.max(dmd, v[6]);
        }
        var set = new int[maxLen];
        var order = new int[maxLen];
        var lists = new int[maxLen];
        double lo = Double.MAX_VALUE, hi = 0;
        for (int n = 1; n <= maxLen; n++) {
            set[n - 1] = sc.setHits(n);
            order[n - 1] = sc.orderHits(n);
            lists[n - 1] = sc.tally()[n][0];
            lo = Math.min(lo, sc.ampMin()[n]);
            hi = Math.max(hi, sc.ampMax()[n]);
        }
        // what wins, per N: the exact set / a longer chunk containing the list / the first item's singleton /
        // another shorter chunk / a chunk of the same size and another set
        for (int n = 1; n <= maxLen; n++) {
            int exact = 0, superset = 0, first = 0, last = 0, anySingle = 0, shorter = 0, same = 0, other = 0;
            var shortSizes = new java.util.TreeMap<Integer, Integer>();
            var hist = new java.util.TreeMap<String, Integer>();
            for (var list : sequences(e.nItems, n, n)) {
                var r = e.read(list);
                int w = argmax(r.c());
                var win = e.chunks.get(w);
                hist.merge(show(win), 1, Integer::sum);
                if (mask(win) == mask(list)) exact++;
                else if (win.length > n && (mask(win) & mask(list)) == mask(list)) superset++;
                else if (win.length > n) other++;
                else if (win.length == n) same++;
                else if (win.length == 1 && win[0] == list[0]) first++;
                else if (win.length == 1 && win[0] == list[n - 1]) last++;
                else if (win.length == 1) anySingle++;
                else { shorter++; shortSizes.merge(win.length, 1, Integer::sum); }
            }
            System.out.println(String.format("   N=%d winners: exact set %d, containing superset %d, other longer %d, same size other set %d,"
                                             + " first item's singleton %d, last item's singleton %d, another item's singleton %d,"
                                             + " shorter multi-item %d %s", n, exact, superset, other, same, first, last, anySingle,
                                             shorter, shorter > 0 ? "by size " + shortSizes : ""));
            if (hist.size() <= 12) System.out.println("      winning chunks " + hist);
        }
        int differ = 0, setDiffer = 0, heldDiffer = 0;
        double rel = 0;
        if (open != null) {
            for (var list : sequences(e.nItems, 1, maxLen)) {
                var r = e.read(list);
                var o = open.read(list);
                int w = argmax(r.c()), wo = argmax(o.c());
                if (w != wo) differ++;
                if (mask(e.chunks.get(w)) != mask(open.chunks.get(wo))) setDiffer++;
                else if (w == wo) rel = Math.max(rel, Math.abs(r.c()[w] - o.c()[w]) / Math.abs(o.c()[w]));
                if (argmax(r.cLater()) != argmax(o.cLater())) heldDiffer++;
            }
        }
        System.out.println(String.format("   set-correct per N %s of %s%s", Arrays.toString(set), Arrays.toString(lists),
                                         ordered ? "  order-correct per N " + Arrays.toString(order) : ""));
        System.out.println(String.format("   winner C %.2e..%.2e  peak C (any chunk, any t <= 5N) %.2e  peak f2 %.2e  peak feedback %.2e",
                                         lo, hi, peakC, peakF2, peakFb));
        System.out.println(String.format("   drift float32: W %.2e M %.2e   double: W %.2e M %.2e", dw, dm, dwd, dmd));
        if (open != null) {
            System.out.println(String.format("   against open loop %s: winner chunk differs for %d lists, winner item set for %d (winner at +5"
                                             + " differs for %d); max relative change in the winner C where the chunk is the same %.2e",
                                             open.name, differ, setDiffer, heldDiffer, rel));
        }
        return new Summary(e, set, order, lists, lo, hi, peakC, peakF2, peakFb, dw, dm, dwd, dmd, e.maxRateDt.get(), differ,
                           setDiffer, heldDiffer, rel, sc);
    }

    static void expect(Summary s, int[] set) {
        assertEquals(Arrays.toString(set), Arrays.toString(s.set()), s.exp().name + ": set-correct per N");
        assertTrue(s.rate() < 1.5, s.exp().name + ": Euler self-rate*dt " + s.rate());
    }

    /** Pins {@code "[list]->[winner]"} pairs: the winner of each list is exactly that chunk. */
    static void pinWinners(Experiment e, String... pins) {
        for (String pin : pins) {
            var parts = pin.split("->");
            var items = parts[0].replaceAll("[\\[\\]]", "").split(",");
            var list = new int[items.length];
            for (int q = 0; q < list.length; q++) list[q] = Integer.parseInt(items[q]);
            assertEquals(parts[1], show(e.chunks.get(argmax(e.read(list).c()))), e.name + ": the winner of " + parts[0]);
        }
    }

    static void expectOrder(Summary s, int[] order) {
        assertEquals(Arrays.toString(order), Arrays.toString(s.order()), s.exp().name + ": order-correct per N");
    }

    // ------------------------------------------------------------------ run 1: loop closed, M = .001

    @Test
    @DisplayName("Run 1: S4 and P4, loop closed, M = .001, against open loop")
    void run1() {
        int n = 4;
        var s = sequencesOrSubsets(false, n);
        var so = report(new Experiment("S4-open", n, s, null), n, false, null);
        var sl = report(new Experiment("S4-loop", n, s, null, null, true), n, false, so.exp());
        expect(so, new int[]{0, 0, 24, 24});
        expect(sl, new int[]{0, 0, 24, 24});
        // on the kit the loop changes the winner of one N = 3 list, rounding breaks a symmetric tie among the supersets (the legacy circuit: none)
        assertEquals(1, sl.winnersDiffer(), "S4: the loop changes one winner");
        assertTrue(sl.maxRelDc() < 1e-3, "S4: winner C moves by " + sl.maxRelDc());
        // the weights of the production state follow the shadow; in plain FP32 the increments are absorbed, W does not move
        var slPlain = report(absorbing(new Experiment("S4-loop-plain", n, s, null, null, true)), n, false, null);
        assertTrue(sl.peakF2() < 1e-5 && sl.peakC() < 1e-5 && slPlain.dW() == 0f, "S4: f2 under 1e-5, no float W drift (plain FP32)");
        assertFollowsShadow(sl, "S4 loop");
        var q = sequencesOrSubsets(true, n);
        var po = report(new Experiment("P4-open", n, q, null), n, true, null);
        var pl = report(new Experiment("P4-loop", n, q, null, null, true), n, true, po.exp());
        // P4 on the kit (RDR-099 Phase 4). The permutations of a set differ by FP32 rounding, so the counts below are the
        // kit's; the legacy circuit gave set-correct 0, 0, 24, 24 open and 0, 0, 2, 24 closed, order-correct 0, 0, 12, 0 open
        // and 0, 0, 0, 4 closed, and 27 changed item sets.
        expect(po, new int[]{0, 4, 10, 24});
        expectOrder(po, new int[]{0, 2, 4, 1});
        expect(pl, new int[]{0, 4, 11, 24});
        expectOrder(pl, new int[]{0, 1, 1, 2});
        assertEquals(pl.score().misses(), pl.score().missesSupersets(), "P4 loop: every miss is a containing superset");
        assertEquals(15, pl.setDiffer(), "P4: the loop changes the winner's item set for 15 of 64 lists");
        // beside the pinned counts: every winner contains its list and has at most N + 1 items, open and closed
        assertWinnersContainTheList(po.exp(), n, P4_MAX_SIZE);
        assertWinnersContainTheList(pl.exp(), n, P4_MAX_SIZE);
        // Kit peaks: C 2.42e-7, f2 1.42e-5 (the legacy circuit stayed under 1e-5 and its float W did not move at all). At that f2
        // the law's increments reach half an ulp of W = .001, so plain FP32 absorbs only part of the P4 drift (50 reset
        // presentations: float W 1.0e-3 against the shadow's 1.1e-3) and "no float W drift" is not a P4 property of the kit; the
        // S4 plain-FP32 assertion above holds. The production weights follow the shadow instead (compensated companion below).
        assertTrue(pl.peakF2() < 2e-5 && pl.peakC() < 3e-7, "P4: f2 under 2e-5, C under 3e-7");
        assertFollowsShadow(pl, "P4 loop");
    }

    static List<int[]> sequencesOrSubsets(boolean sequences, int n) {
        return sequences ? sequences(n, 1, n) : subsets(n);
    }

    // ------------------------------------------------------------------ run 2: loop closed, M at the outstar fixed point

    @Test
    @DisplayName("Run 2: S4 and P4, loop closed, M = M* (Eq 8 fixed point), W uniform and W = W* (Eq 6 fixed point)")
    void run2() {
        int n = 4;
        for (boolean seq : new boolean[]{false, true}) {
            var kind = seq ? "P" : "S";
            var chunks = sequencesOrSubsets(seq, n);
            var mStar = outstarFixedPoints(n, chunks);
            var wStar = instarFixedPoints(n, chunks);
            var open = report(new Experiment(kind + "4-open", n, chunks, null), n, seq, null);
            var loop = report(new Experiment(kind + "4-loop", n, chunks, null, null, true), n, seq, open.exp());
            var loopM = report(new Experiment(kind + "4-loop-M*", n, chunks, null, mStar, true), n, seq, open.exp());
            var openW = report(new Experiment(kind + "4-open-W*", n, chunks, wStar), n, seq, null);
            var loopW = report(new Experiment(kind + "4-loop-W*", n, chunks, wStar, null, true), n, seq, openW.exp());
            var loopMW = report(new Experiment(kind + "4-loop-M*-W*", n, chunks, wStar, mStar, true), n, seq, openW.exp());
            // The kit's values (RDR-099 Phase 4); the legacy circuit's are beside each. P4 open: legacy 0, 0, 24, 24.
            // P4 W*, loop closed: the N = 4 lists answer their own set on the kit (legacy 0 of 24).
            expect(open, seq ? new int[]{0, 4, 10, 24} : new int[]{0, 0, 24, 24});
            expect(openW, new int[]{4, 0, 0, 0});
            expect(loopW, seq ? new int[]{4, 0, 0, 24} : new int[]{4, 0, 0, 0});
            expect(loopMW, seq ? new int[]{4, 0, 0, 24} : new int[]{4, 0, 0, 0});
            if (seq) {
                expect(loop, new int[]{0, 4, 11, 24});      // legacy 0, 0, 2, 24
                expect(loopM, new int[]{0, 4, 16, 24});     // legacy 0, 0, 0, 24
                expectOrder(loopM, new int[]{0, 2, 2, 0});  // legacy 0, 0, 0, 1
                expectOrder(openW, new int[]{4, 0, 0, 0});
                expectOrder(loopMW, new int[]{4, 0, 0, 0});
                // The open-loop W* field answers the first item's singleton at N = 2 (primacy) and the last item's at N = 3 (the
                // legacy circuit answered the first item's at every N >= 2). The closed loop's winners are not singletons on the
                // kit (the legacy circuit: the last item's singleton for N >= 3), so that assertion is retired; the closed-loop
                // set-correct counts above carry the comparison.
                for (var list : sequences(n, 2, 3)) {
                    int pick = list.length == 2 ? list[0] : list[list.length - 1];
                    assertEquals(show(new int[]{pick}), show(openW.exp().chunks.get(argmax(openW.exp().read(list).c()))),
                                 "open W*: the " + (list.length == 2 ? "first" : "last") + " item's singleton wins " + show(list));
                }
                // The closed-loop winners, pinned (RDR-099 Phase 4 follow-up, lamina-3xh). W* with M uniform: at N = 2 the
                // singleton of an item the list does not hold, at N = 3 a size-3 chunk with one absent item swapped in.
                pinWinners(loopW.exp(), "[0,1]->[2]", "[1,0]->[2]", "[1,2]->[0]", "[2,3]->[0]", "[3,2]->[0]", "[3,0]->[1]",
                           "[0,1,2]->[0,3,2]", "[0,2,1]->[3,2,1]", "[1,2,3]->[2,3,0]", "[2,0,1]->[3,1,0]", "[3,2,1]->[3,0,1]");
                for (var list : sequences(n, 2, 3)) {
                    var win = loopW.exp().chunks.get(argmax(loopW.exp().read(list).c()));
                    int absent = 0;
                    for (int i : win) if ((mask(list) >> i & 1) == 0) absent++;
                    var what = "W* loop: the winner of " + show(list) + " is " + show(win);
                    if (list.length == 2) {
                        assertTrue(win.length == 1 && absent == 1, what + ", the singleton of an absent item");
                    } else {
                        assertTrue(win.length == 3 && absent == 1, what + ", three items with exactly one absent");
                    }
                }
                // With M at M* the N = 2 winners are size-3 chunks without the first item, the N = 3 winners size-4 chunks
                pinWinners(loopMW.exp(), "[0,1]->[2,1,3]", "[1,0]->[2,0,3]", "[2,3]->[1,3,0]", "[3,2]->[1,2,0]",
                           "[0,1,2]->[2,1,0,3]", "[1,2,3]->[3,2,1,0]", "[2,1,0]->[0,1,2,3]", "[3,0,2]->[2,0,3,1]");
                for (var list : sequences(n, 2, 3)) {
                    var win = loopMW.exp().chunks.get(argmax(loopMW.exp().read(list).c()));
                    assertEquals(list.length == 2 ? 3 : 4, win.length, "W* M* loop: winner size for " + show(list) + " -> " + show(win));
                    if (list.length == 3) assertEquals(mask(list), mask(win) & mask(list), "W* M* loop: the N = 3 winner contains the list " + show(list) + " -> " + show(win));
                }
                assertWinnersContainTheList(loopM.exp(), n, P4_MAX_SIZE);
            } else {
                expect(loop, new int[]{0, 0, 24, 24});
                expect(loopM, new int[]{0, 0, 24, 24});
            }
            // P4 on the kit peaks at f2 1.4e-5, C 2.4e-7 (the legacy circuit stayed under 1e-5)
            assertTrue(loopM.peakF2() < (seq ? 2e-5 : 1e-5) && loopM.peakC() < (seq ? 3e-7 : 1e-5),
                       kind + "4 loop M*, W uniform: f2 stays under " + (seq ? "2e-5" : "1e-5"));
            for (var r : new Summary[]{loopW, loopMW}) {
                assertTrue(r.peakF2() > .99, "W* regime: the gate is open");
                assertTrue(r.dM() > .9, "W* regime with the loop closed: M moves to Y, about 1 (" + r.dM() + ")");
            }
            assertTrue(loopMW.peakFb() > 1, "M* W* loop: feedback exceeds the item input scale .1 by far");
        }
    }

    // ------------------------------------------------------------------ run 4: held out, S5

    @Test
    @DisplayName("Run 4 (held out): S5, runs 1 and 2")
    void run4() {
        int n = 5;
        var chunks = subsets(n);
        var mStar = outstarFixedPoints(n, chunks);
        var wStar = instarFixedPoints(n, chunks);
        var open = report(new Experiment("S5-open", n, chunks, null), n, false, null);
        var loop = report(new Experiment("S5-loop", n, chunks, null, null, true), n, false, open.exp());
        var loopM = report(new Experiment("S5-loop-M*", n, chunks, null, mStar, true), n, false, open.exp());
        var openW = report(new Experiment("S5-open-W*", n, chunks, wStar), n, false, null);
        var loopW = report(new Experiment("S5-loop-W*", n, chunks, wStar, null, true), n, false, openW.exp());
        var loopMW = report(new Experiment("S5-loop-M*-W*", n, chunks, wStar, mStar, true), n, false, openW.exp());
        // N = 3: 4 of 60 on the kit open and closed (legacy 0), rounding breaks a symmetric tie among supersets; loop + M* + W*: 2 and 2 at N = 2, 3 (legacy 0)
        expect(open, new int[]{0, 0, 4, 120, 120});
        expect(loop, new int[]{0, 0, 4, 120, 120});
        expect(loopM, new int[]{0, 0, 20, 120, 120});
        expect(openW, new int[]{5, 0, 0, 0, 0});
        expect(loopW, new int[]{5, 0, 0, 0, 0});
        expect(loopMW, new int[]{5, 2, 2, 0, 0});
        assertTrue(loop.peakF2() < 1e-5 && loop.peakC() < 1e-5);
        assertTrue(loopM.peakF2() < 1e-5 && loopM.peakC() < 1e-5);
        // beside the pinned N = 3 count: every winner contains its list, of at most N + 1 items (N = 1: at most 3)
        assertWinnersContainTheList(open.exp(), n, S5_MAX_SIZE);
        assertWinnersContainTheList(loop.exp(), n, S5_MAX_SIZE);
    }

    // ------------------------------------------------------------------ dt check for the closed loop

    @Test
    @DisplayName("dt check: set-correct per N and winners at dt 5e-5 and 2.5e-5, open and closed loop")
    void dtCheck() {
        int n = 4;
        for (boolean seq : new boolean[]{false, true}) {
            var kind = seq ? "P4" : "S4";
            var chunks = sequencesOrSubsets(seq, n);
            var mStar = outstarFixedPoints(n, chunks);
            var wStar = instarFixedPoints(n, chunks);
            var cases = new Object[][]{{kind + "-open", null, null, false}, {kind + "-loop", null, null, true},
                                       {kind + "-loop-M*", null, mStar, true}, {kind + "-loop-M*-W*", wStar, mStar, true}};
            for (var cse : cases) {
                var a = new Experiment(cse[0] + " dt5e-5", n, chunks, (float[][]) cse[1], (float[][]) cse[2], (Boolean) cse[3]);
                var b = a.again(cse[0] + " dt2.5e-5", 2.5e-5f);
                if (cse[1] != null && !seq) { a = a.again(cse[0] + " dt3.6e-6", 5e-5f / 14); b = a.again(cse[0] + " dt1.8e-6", 5e-5f / 28); }
                a.run(n);
                b.run(n);
                int sameChunk = 0, sameSet = 0;
                double rel = 0;
                for (var list : sequences(n, 1, n)) {
                    int wa = argmax(a.read(list).c()), wb = argmax(b.read(list).c());
                    if (wa == wb) {
                        sameChunk++;
                        rel = Math.max(rel, Math.abs(a.read(list).c()[wa] - b.read(list).c()[wb]) / Math.abs(a.read(list).c()[wa]));
                    }
                    if (mask(chunks.get(wa)) == mask(chunks.get(wb))) sameSet++;
                }
                var sa = score(a, n, false, false);
                var sb = score(b, n, false, false);
                System.out.println(String.format("== dt check %s: set-correct per N %s at dt %.1e, %s at dt %.1e; same winner chunk %d of 64"
                                                 + " (max rel dC %.2e), same winner item set %d of 64; max rate*dt %.3f / %.3f",
                                                 cse[0], Arrays.toString(setHits(sa, n)), a.dt, Arrays.toString(setHits(sb, n)), b.dt,
                                                 sameChunk, rel, sameSet, a.maxRateDt.get(), b.maxRateDt.get()));
                if (cse[1] != null) {
                    assertEquals(Arrays.toString(setHits(sa, n)), Arrays.toString(setHits(sb, n)),
                                 cse[0] + ": the W* regime's set-correct counts do not depend on dt");
                }
            }
        }
    }

    // ------------------------------------------------------------------ mechanism probe

    @Test
    @DisplayName("Probe: layer 4 and 6 at t = 5N for [0,1,2] on P4, loop open and closed (M = .001)")
    void probeUnpresentedItem() {
        var chunks = sequences(4, 1, 4);
        for (boolean loop : new boolean[]{false, true}) {
            var e = new Experiment(loop ? "P4-loop" : "P4-open", 4, chunks, null, null, loop);
            e.prepare();
            var circ = e.fresh();
            for (int item : new int[]{0, 1, 2}) e.window(circ, item);
            System.out.println(String.format("== %s at t=15, list [0,1,2]: X %s  Y %s", e.name, Arrays.toString(circ.x()),
                                             Arrays.toString(circ.y())));
        }
    }

    /**
     * Y3 and X3 at t+5, t+10 .. t+40 after items 0-2 are stored and Y3 is seeded, in the working memory alone:
     * {@code {y, x}}, eight samples each.
     */
    private static float[][] seedTrajectory(double seed) {
        var wm = Impl.workingMemory(4, ListParseParams.B);
        var in = new float[4];
        for (int s = 0; s < 15 * PER; s++) {
            Arrays.fill(in, 0f);
            int k = s / (5 * PER);
            if (s % (5 * PER) < PER) in[k] = 0.1f;
            wm.step(in, DT);
        }
        var y = wm.y();
        y[3] = (float) seed;
        wm.load(wm.x(), y, wm.c());
        var out = new float[2][8];
        Arrays.fill(in, 0f);
        for (int t = 1; t <= 40; t++) {
            for (int s = 0; s < PER; s++) wm.step(in, DT);
            if (t % 5 == 0) {
                out[0][t / 5 - 1] = wm.y()[3];
                out[1][t / 5 - 1] = wm.x()[3];
            }
        }
        return out;
    }

    /**
     * Y3 and X3 (the legacy working memory's values, which this class held the kit to) at t+5 .. t+40 for the two
     * seeds, {@code {Y3, X3}} each. Provenance: the legacy working memory (4 items) run by the same protocol at dt 5e-5
     * on the tree before the RDR-099 Phase 4 deletion (lamina develop cc4e5e9), printed as FP32 literals.
     */
    private static final float[][] LEGACY_SEED_1E_5 = {
        {8.6401E-6f, 1.0529972E-5f, 1.3620188E-5f, 1.7644013E-5f, 2.2731827E-5f, 2.91511E-5f, 3.7264057E-5f, 4.7520545E-5f},
        {1.4959036E-6f, 2.2471115E-6f, 2.960495E-6f, 3.8118144E-6f, 4.8768284E-6f, 6.2206864E-6f, 7.92244E-6f, 1.0080238E-5f}};
    private static final float[][] LEGACY_SEED_1E_3 = {
        {8.6373586E-4f, 0.0010521198f, 0.0013601205f, 0.0017605018f, 0.0022658217f, 0.0029016116f, 0.0037019965f, 0.004710722f},
        {1.495564E-4f, 2.2462974E-4f, 2.9578694E-4f, 3.8053768E-4f, 4.8635853E-4f, 6.1964826E-4f, 7.8784744E-4f, 0.0010001434f}};

    /**
     * The probe prints; it also holds the kit to the values the legacy working memory gave at the deletion commit:
     * Y3 and X3 at every sample agree within the A0 relative tolerance of the kit tests
     * ({@link OdeFidelityChecker#REL_TOL}), so a kit that drifted over 55 time units fails here. Slow-tagged with the class.
     */
    @Test
    @DisplayName("Probe: does a small seed in an unpresented item grow in the working memory alone?")
    void probeWorkingMemorySeed() {
        for (double seed : new double[]{1e-5, 1e-3}) {
            var mine = seedTrajectory(seed);
            var theirs = seed == 1e-5 ? LEGACY_SEED_1E_5 : LEGACY_SEED_1E_3;
            var sb = new StringBuilder(String.format("== WM alone, items 0-2 stored, Y3 seeded %.0e: Y3 after", seed));
            for (int q = 0; q < 8; q++) {
                sb.append(String.format(" t+%d: Y3 %.2e X3 %.2e;", 5 * (q + 1), mine[0][q], mine[1][q]));
            }
            System.out.println(sb);
            for (int v = 0; v < 2; v++) {
                for (int q = 0; q < 8; q++) {
                    assertEquals(theirs[v][q], mine[v][q], Math.abs(theirs[v][q]) * OdeFidelityChecker.REL_TOL,
                                 (v == 0 ? "Y3" : "X3") + " at t+" + 5 * (q + 1) + ", seed " + seed + ": kit vs the legacy value");
                }
            }
        }
    }

    // ------------------------------------------------------------------ run 3: repeated presentation

    /**
     * One list, {@code reps} times, naive weights, loop and learning on. Prints per-presentation peaks (over the
     * presentation and its trailing gap) and the cumulative drift of W and M from their starting values, in the
     * law's weights at {@code precision} and in double (shadow). Returns per presentation: peak C, peak f2, peak
     * feedback, law drift W, M, double drift W, M, the winner's C at the read, the own chunk's C, 1 if the winner is the
     * own chunk.
     */
    static double[][] repeated(String name, int nItems, List<int[]> chunks, int[] list, int reps, boolean resetBetween,
                               int printEvery, Precision precision) {
        return repeated(new Experiment(name, nItems, chunks, null, null, true).withPrecision(precision), list, reps,
                        resetBetween, printEvery);
    }

    /** As above on the given experiment, so a caller can run it frozen ({@link Experiment#withLaw}). */
    static double[][] repeated(Experiment e, int[] list, int reps, boolean resetBetween, int printEvery) {
        var name = e.name;
        var nItems = e.nItems;
        var chunks = e.chunks;
        var precision = e.precision;
        e.prepare();
        var circ = e.fresh();
        var baseW = circ.w();
        var baseM = circ.m();
        var shW = new double[baseW.length];
        var shM = new double[baseM.length];
        int jOwn = -1;
        for (int j = 0; j < chunks.size(); j++) if (Arrays.equals(chunks.get(j), list)) jOwn = j;
        int absent = nItems - 1;                              // an item the list never presents
        var rows = new double[reps][];
        System.out.println("== " + name + ": list " + show(list) + " x " + reps + ", loop on, learning " + (e.law ? "on (" + precision + ")" : "off (frozen)") + ", naive weights,"
                           + (resetBetween ? " memory and C reset between presentations" : " 5-unit gap, state carried over"));
        System.out.println("   pres  winner@5N    C(winner)   C(own)     peakC     peakf2    peakFb    lawW      lawM      doubleW   doubleM"
                           + "   X,Y at start (max)   X,Y item " + absent + " at 5N");
        for (int rep = 1; rep <= reps; rep++) {
            if (resetBetween && rep > 1) circ.reset();
            var xs = circ.x();
            var ys = circ.y();
            var peak = new double[3];
            float[] cAtRead = null;
            double xa = 0, ya = 0;
            for (int k = 0; k < list.length; k++) {
                e.window(circ, list[k], peak, shW, shM);
                if (k == list.length - 1) {
                    cAtRead = circ.c();
                    xa = circ.x(absent);
                    ya = circ.y(absent);
                }
            }
            e.window(circ, -1, peak, shW, shM);
            double dw = 0, dm = 0, dwd = 0, dmd = 0;
            var w = circ.w();
            var m = circ.m();
            for (int q = 0; q < baseW.length; q++) {
                dw = Math.max(dw, Math.abs(w[q] - baseW[q]));
                dwd = Math.max(dwd, Math.abs(shW[q]));
            }
            for (int q = 0; q < baseM.length; q++) {
                dm = Math.max(dm, Math.abs(m[q] - baseM[q]));
                dmd = Math.max(dmd, Math.abs(shM[q]));
            }
            int win = argmax(cAtRead);
            double own = jOwn >= 0 ? cAtRead[jOwn] : Double.NaN;
            rows[rep - 1] = new double[]{peak[1], peak[0], peak[2], dw, dm, dwd, dmd, cAtRead[win], own, win == jOwn ? 1 : 0};
            if (rep == 1 || rep % printEvery == 0 || rep == reps) {
                System.out.println(String.format("   %4d  %-10s %10.2e %10.2e %9.2e %9.2e %9.2e %9.2e %9.2e %9.2e %9.2e   %.2e,%.2e   %.2e,%.2e",
                                                 rep, show(chunks.get(win)), cAtRead[win], own, peak[1], peak[0], peak[2], dw, dm, dwd, dmd,
                                                 maxOf(xs), maxOf(ys), xa, ya));
            }
        }
        System.out.println(String.format("   max self-rate*dt %.3f", e.maxRateDt.get()));
        return rows;
    }

    static double maxOf(float[] a) {
        double m = -Double.MAX_VALUE;
        for (float v : a) m = Math.max(m, v);
        return m;
    }

    @Test
    @DisplayName("Run 3: [0,1,2] presented 50 times from naive weights, S4 and P4, loop and learning on")
    void run3() {
        var list = new int[]{0, 1, 2};
        var s4 = repeated("S4-repeat", 4, subsets(4), list, 50, false, 1, Precision.COMPENSATED);
        var p4 = repeated("P4-repeat", 4, sequences(4, 1, 4), list, 50, false, 1, Precision.COMPENSATED);
        var s4r = repeated("S4-repeat-reset", 4, subsets(4), list, 50, true, 5, Precision.COMPENSATED);
        var p4r = repeated("P4-repeat-reset", 4, sequences(4, 1, 4), list, 50, true, 5, Precision.COMPENSATED);
        var s4plain = repeated("S4-repeat-plain", 4, subsets(4), list, 50, false, 10, Precision.PLAIN_FP32);
        for (var rows : new double[][][]{s4, p4, s4r, p4r}) {
            for (var r : rows) assertTrue(r[0] < 1e-5, "no chunk reaches C = 1e-5 within 50 presentations");
        }
        // plain float32 absorbs the S4 drift, the double shadow shows it, and the production weights (exact hi - lo)
        // follow the shadow
        assertEquals(0.0, s4plain[49][3], "S4 float W unchanged (plain FP32)");
        assertTrue(s4[49][5] > 1e-4, "S4 double W drift " + s4[49][5]);
        assertEquals(s4[49][5], s4[49][3], 1e-3 * s4[49][5], "S4 production W drift " + s4[49][3] + " vs shadow " + s4[49][5]);
        assertEquals(s4[49][6], s4[49][4], 1e-3 * s4[49][6], "S4 production M drift " + s4[49][4] + " vs shadow " + s4[49][6]);
        // P4 with the loop and state carried over: the gate and the feedback grow with presentations
        assertTrue(p4[49][1] > p4[0][1] && p4[49][2] > 5 * p4[0][2], "P4 peak f2 and feedback grow");
        // With memory reset between presentations the circuit has no state to carry, so on the frozen circuit (no law) every
        // presentation gives the same peak f2: a reset that leaked state would show here. Without the reset the frozen
        // circuit does carry state (the control), so the check can fail.
        var p4frozenReset = repeated(new Experiment("P4-repeat-reset-frozen", 4, sequences(4, 1, 4), null, null, true).withLaw(false),
                                     list, 50, true, 10);
        var p4frozenCarried = repeated(new Experiment("P4-repeat-frozen", 4, sequences(4, 1, 4), null, null, true).withLaw(false),
                                       list, 50, false, 10);
        for (int k = 1; k < 50; k++) {
            assertEquals(p4frozenReset[0][1], p4frozenReset[k][1], 0.0, "P4 frozen, reset: peak f2 constant, presentation " + (k + 1));
        }
        assertEquals(0.0, p4frozenReset[49][3], "P4 frozen: W does not move");
        assertTrue(Math.abs(p4frozenCarried[49][1] - p4frozenCarried[0][1]) > 1e-7,
                   "P4 frozen, carried over: peak f2 differs between presentations (the control): " + p4frozenCarried[0][1] + " to "
                   + p4frozenCarried[49][1]);
        // With the law on and memory reset, peak f2 follows the learned weights (the legacy circuit's float weights did not
        // move, so its peak f2 was constant to 1e-8; on the kit the law moves them and the gate grows with them, 1.3e-5 to
        // 3.0e-5 over the 50 presentations, in plain FP32 as well: 1.3e-5 to 2.7e-5)
        assertTrue(p4r[49][3] > 1e-4 && p4r[49][1] > 1.5 * p4r[0][1],
                   "P4 reset: peak f2 follows the learned weights, " + p4r[0][1] + " to " + p4r[49][1] + " at W drift " + p4r[49][3]);
    }

    @Test
    @DisplayName("Run 3 extended: P4 [0,1,2] with state carried over, more presentations (-Dclosedloop.long=N)")
    @org.junit.jupiter.api.condition.EnabledIfSystemProperty(named = "closedloop.long", matches = "\\d+")
    void run3Extended() {
        int reps = Integer.getInteger("closedloop.long");
        repeated("P4-repeat-long", 4, sequences(4, 1, 4), new int[]{0, 1, 2}, reps, false, 10, Precision.COMPENSATED);
    }
}
