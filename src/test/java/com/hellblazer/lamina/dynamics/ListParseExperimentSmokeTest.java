// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static com.hellblazer.lamina.dynamics.ListParseClosedLoopTest.Summary;
import static com.hellblazer.lamina.dynamics.ListParseClosedLoopTest.expect;
import static com.hellblazer.lamina.dynamics.ListParseClosedLoopTest.outstarFixedPoints;
import static com.hellblazer.lamina.dynamics.ListParseClosedLoopTest.report;
import static com.hellblazer.lamina.dynamics.ListParseSelectivityTest.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The list-parse experiments of {@link ListParseSelectivityTest} and {@link ListParseClosedLoopTest}, scaled
 * down to three items so they run in the default build. Those two classes are tagged slow (about ten minutes
 * on 16 cores) and pin the measured counts at four and five items; this class checks, at n = 3, the
 * patterns they state for any n, with the same protocol (b = .7, dt = 5e-5, self-rate check), on the kit circuit
 * under the printed all-items eq 6 (RDR-099 Phase 4; {@code docs/masking-field/listparse-selectivity.md},
 * "Kit under the printed law"):
 * <ul>
 *   <li>W uniform at .001, loop open or closed with M = .001: the subset field is set-correct for no list at N = 1 and
 *       every list for N >= n-1 (superset misses). The sequence field is set-correct for every list only at N = n; at
 *       N = n-1 = 2 it is 0 of 6, because rounding breaks a symmetric tie among the permutation chunks and a size-3
 *       chunk then wins. f2 stays under 1e-5, so learning stays off;</li>
 *   <li>W at the instar fixed point W* (the own-items fixed point, not the kit's): only the singletons are set-correct
 *       with M uniform; with M at M* and the loop closed the N = 2 lists are set-correct too ({N, 6, 0}). The gate opens,
 *       and with the loop closed M moves to Y by more than .8 (.86 and .93 measured);</li>
 *   <li>W*, sequence field, loop open: the winner opens with the list's first item. It is the first item's singleton at
 *       N = 2 and the prefix of the first two items at N = 3 (primacy, not pinned to one chunk);</li>
 *   <li>the W* regime's set-correct counts do not depend on dt, compared at two stable steps.</li>
 * </ul>
 * The slow class's closed-loop W* winners (the legacy circuit: the last item's singleton for lists of three or more)
 * are not checked here: on the kit they are not the list's items at all (RDR-099 Phase 4 record).
 */
class ListParseExperimentSmokeTest {

    static final int N = 3;

    @Test
    @DisplayName("S3 and P3, W uniform: superset misses for N <= n-2, loop open and closed")
    void uniformWeights() {
        for (boolean seq : new boolean[] {false, true}) {
            var kind = seq ? "P3" : "S3";
            var chunks = seq ? sequences(N, 1, N) : subsets(N);
            var open = report(new Experiment(kind + "-open", N, chunks, null), N, seq, null);
            var loop = report(new Experiment(kind + "-loop", N, chunks, null, null, true), N, seq, open.exp());
            // S3 {0, 6, 6}. P3 {0, 0, 6} on the kit; the legacy circuit gave {0, 6, 6} (RDR-099 Phase 4): the 6 orderings of
            // each item set tie exactly in the legacy sums and differ by FP32 summation order in the kit, and at
            // C ~ 1e-7 rounding breaks that symmetric tie, so at N = 2 a size-3 chunk wins.
            expect(open, seq ? new int[] {0, 0, 6} : new int[] {0, 6, 6});
            if (!seq) {
                expect(loop, new int[] {0, 6, 6});
            }
            assertTrue(loop.peakF2() < 1e-5 && loop.peakC() < 1e-5, kind + " loop, W uniform: f2 stays under 1e-5");
        }
    }

    @Test
    @DisplayName("P3, W = W*: singletons only; the winner opens with the first item with the loop open; M moves to Y")
    void instarFixedPoint() {
        var chunks = sequences(N, 1, N);
        var wStar = instarFixedPoints(N, chunks);
        var mStar = outstarFixedPoints(N, chunks);
        var openW = report(new Experiment("P3-open-W*", N, chunks, wStar), N, true, null);
        var loopW = report(new Experiment("P3-loop-W*", N, chunks, wStar, null, true), N, true, openW.exp());
        var loopMW = report(new Experiment("P3-loop-M*-W*", N, chunks, wStar, mStar, true), N, true, openW.exp());
        for (Summary s : new Summary[] {openW, loopW}) {
            expect(s, new int[] {N, 0, 0});
            assertTrue(s.peakF2() > .99, s.exp().name + ": the gate is open");
        }
        // With M at M* too, the kit's N = 2 lists are set-correct ({N, 6, 0}); the legacy circuit gave {N, 0, 0}, the
        // first item's singleton. The kit's eq 6 sums its competition over every item as printed, where the legacy sum
        // ran over the chunk's own items, so with the gate open W moves away from W* once items outside the chunk are on
        // (RDR-099 Phase 4).
        expect(loopMW, new int[] {N, 6, 0});
        assertTrue(loopMW.peakF2() > .99, loopMW.exp().name + ": the gate is open");
        for (Summary s : new Summary[] {loopW, loopMW}) {
            // the legacy circuit moved M by more than .9; the kit moves it by .86 (M*-W*) and .93 (W*)
            assertTrue(s.dM() > .8, s.exp().name + ": M moves to Y, about 1 (" + s.dM() + ")");
        }
        // Primacy: the winner opens with the list's first item. The legacy circuit's winner was the first item's
        // singleton for every list; on the kit it is the singleton for N = 2 and the prefix of the first two items for
        // N = 3, because eq 6's competition sums over every item as printed and erodes the singleton's W once the
        // later items are on (RDR-099 Phase 4).
        for (var list : sequences(N, 2, N)) {
            var winner = openW.exp().chunks.get(argmax(openW.exp().read(list).c()));
            assertEquals(list[0], winner[0], "open W*: the winner opens with the first item " + show(list) + " -> " + show(winner));
            assertTrue(winner.length < list.length, "open W*: a shorter chunk wins " + show(list) + " -> " + show(winner));
        }
    }

    @Test
    @DisplayName("S3, W = W*: set-correct counts the same at dt 5e-5/17 and 5e-5/34")
    void dtIndependence() {
        // at 5e-5 the W* field is Euler-unstable (self-rate*dt about 8.4); /17 and /34 bring it near .5 and .25
        var chunks = subsets(N);
        var wStar = instarFixedPoints(N, chunks);
        var a = new Experiment("S3-open-W*", N, chunks, wStar).again("S3-open-W* dt/17", DT / 17);
        var b = a.again("S3-open-W* dt/34", DT / 34);
        a.run(N);
        b.run(N);
        assertTrue(a.maxRateDt.get() < 1.5 && b.maxRateDt.get() < 1.5,
                   "both steps stable: " + a.maxRateDt.get() + ", " + b.maxRateDt.get());
        assertEquals(Arrays.toString(setHits(score(a, N, false, false), N)),
                     Arrays.toString(setHits(score(b, N, false, false), N)),
                     "the W* regime's set-correct counts do not depend on dt");
    }
}
