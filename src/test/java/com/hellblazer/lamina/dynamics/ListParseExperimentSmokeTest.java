// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static com.hellblazer.lamina.dynamics.ListParseClosedLoopTest.P;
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
 * patterns they state for any n, with the same protocol (b = .7, dt = 5e-5, self-rate check):
 * <ul>
 *   <li>W uniform at .001, loop open or closed with M = .001: set-correct is 0 for N <= n-2 and every list
 *       for N >= n-1 (superset misses), and f2 stays under 1e-5 so learning stays off;</li>
 *   <li>W at the instar fixed point W*: only the singletons are set-correct, the gate opens, and with the loop
 *       closed M moves to about 1;</li>
 *   <li>W*, sequence field, loop open: the first item's singleton wins (primacy);</li>
 *   <li>the W* regime's set-correct counts do not depend on dt, compared at two stable steps.</li>
 * </ul>
 * The slow class's recency result (closed loop W*: the last item's singleton wins for lists of three or more)
 * does not hold at n = 3, where [0,1,2] goes to the first item's singleton, so it is not checked here.
 *
 * <p>Tests moved to {@link ListParseSubject}: 0; legacy-only: 3. The split is decided in code by
 * {@link ListParseSplitTest} (RDR-094 Step 2).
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
            expect(open, new int[] {0, 6, 6});
            if (!seq) {
                expect(loop, new int[] {0, 6, 6});
            }
            assertTrue(loop.peakF2() < 1e-5 && loop.peakC() < 1e-5, kind + " loop, W uniform: f2 stays under 1e-5");
        }
    }

    @Test
    @DisplayName("P3, W = W*: singletons only; primacy with the loop open; M moves to Y")
    void instarFixedPoint() {
        var chunks = sequences(N, 1, N);
        var wStar = instarFixedPoints(N, chunks, P);
        var mStar = outstarFixedPoints(N, chunks);
        var openW = report(new Experiment("P3-open-W*", N, chunks, wStar), N, true, null);
        var loopW = report(new Experiment("P3-loop-W*", N, chunks, wStar, null, true), N, true, openW.exp());
        var loopMW = report(new Experiment("P3-loop-M*-W*", N, chunks, wStar, mStar, true), N, true, openW.exp());
        for (Summary s : new Summary[] {openW, loopW, loopMW}) {
            expect(s, new int[] {N, 0, 0});
            assertTrue(s.peakF2() > .99, s.exp().name + ": the gate is open");
        }
        for (Summary s : new Summary[] {loopW, loopMW}) {
            assertTrue(s.dM() > .9, s.exp().name + ": M moves to Y, about 1 (" + s.dM() + ")");
        }
        for (var list : sequences(N, 2, N)) {
            assertEquals(show(new int[] {list[0]}), show(openW.exp().chunks.get(argmax(openW.exp().read(list).c()))),
                         "open W*: the first item's singleton wins " + show(list));
        }
    }

    @Test
    @DisplayName("S3, W = W*: set-correct counts the same at dt 5e-5/17 and 5e-5/34")
    void dtIndependence() {
        // at 5e-5 the W* field is Euler-unstable (self-rate*dt about 8.4); /17 and /34 bring it near .5 and .25
        var chunks = subsets(N);
        var wStar = instarFixedPoints(N, chunks, P);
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
