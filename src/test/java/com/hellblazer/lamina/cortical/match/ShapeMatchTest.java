// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.match;

import com.hellblazer.lamina.cortical.pathway.SparseRows;
import org.junit.jupiter.api.Test;

import java.lang.management.ManagementFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * lamina-63u, the shape match ({@link MatchKind#SHAPE}) against hand computations. The field of {@link MatchResetTest}: three items,
 * two chunks, chunk 0 over items 0 to 2 with W = (.5, .3, .2), chunk 1 over items 0 and 1 with W = (.2, .8); and a one-chunk field of
 * four items with an ascending template.
 */
class ShapeMatchTest {

    static final float DT = 1f / 256;
    static final float THETA = MatchResetTest.THETA;

    static MatchParams shape(float rho) {
        return new MatchParams(rho, 1f, .03f, 100f, 0f, 64f, THETA, 0.01f, MatchKind.SHAPE);
    }

    static MatchParams overlap(float rho) {
        return new MatchParams(rho, 1f, .03f, 100f, 0f, 64f, THETA, 0.01f);
    }

    static double h(double c) { return MatchResetTest.h(c); }

    /** One chunk over four items, the template rising (.22, .24, .26, .28). */
    static SparseRows rising() {
        return new SparseRows(1, 4, new int[] {0, 4}, new int[] {0, 1, 2, 3}, new float[] {.22f, .24f, .26f, .28f});
    }

    /** The default is the overlap, and the old constructor is the overlap. */
    @Test
    void overlapIsTheDefault() {
        assertEquals(MatchKind.OVERLAP, MatchParams.kg14(.5f).kind());
        assertEquals(MatchKind.OVERLAP, MatchResetTest.params(.5f, .03f, 1f, 0f, 1f).kind());
        assertEquals(MatchKind.SHAPE, MatchParams.kg14(.5f, MatchKind.SHAPE).kind());
        assertEquals(MatchKind.SHAPE, MatchParams.kg14(.5f).withKind(MatchKind.SHAPE).withVigilance(.7f).kind());
    }

    /**
     * x = (.5, .3, .2) against chunk 1's template (.2, .8, 0) over S = {0, 1, 2}: mean of x and of V both 1/3; deviations
     * dx = (1/6, -1/30, -2/15), dv = (-2/15, 7/15, -1/3); r = sum dx dv / sqrt(sum dx^2 sum dv^2) = (1/150) / sqrt(7/150 * 26/75).
     */
    @Test
    void correlationIsTheHandComputation() {
        double[] dx = {1.0 / 6, -1.0 / 30, -2.0 / 15}, dv = {-2.0 / 15, 7.0 / 15, -1.0 / 3};
        double cxv = 0, cxx = 0, cvv = 0;
        for (int i = 0; i < 3; i++) {
            cxv += dx[i] * dv[i];
            cxx += dx[i] * dx[i];
            cvv += dv[i] * dv[i];
        }
        double r = cxv / Math.sqrt(cxx * cvv);
        assertEquals(Math.sqrt(11250.0 / 182) / 150, r, 1e-12, "the hand value itself: sum dx dv = 1/150, sum dx^2 = 7/150, sum dv^2 = 26/75");
        assertEquals(.052414, r, 1e-6);
        MatchReset m = new MatchReset(MatchResetTest.weights(), shape(.9f));
        float[] x = {.5f, .3f, .2f}, c = {0f, 1f};
        double H = h(1);
        assertEquals(1 - H + H * r, m.matchOf(x, 0, 1f, c, 0), 1e-6);
        assertEquals(1, m.winner());
    }

    /** The same pattern against its own template correlates 1; reversed, -1, which the cut at 0 turns into m = 0 at full gain. */
    @Test
    void ownShapeIsOneAndReversedIsZero() {
        MatchReset m = new MatchReset(MatchResetTest.weights(), shape(.9f));
        float[] c = {50f, 0f};
        assertEquals(1.0, m.matchOf(new float[] {.5f, .3f, .2f}, 0, 1f, c, 0), 1e-4);
        assertEquals(0.0, m.matchOf(new float[] {.2f, .3f, .5f}, 0, 1f, c, 0), 1e-4);
        MatchReset half = new MatchReset(MatchResetTest.weights(), shape(.9f));
        // at H = h(.3), the reversed order: m = 1 - H + H (-1) = 1 - 2H
        double H = h(.3);
        assertEquals(Math.max(0, 1 - 2 * H), half.matchOf(new float[] {.2f, .3f, .5f}, 0, 1f, new float[] {.3f, 0f}, 0), 1e-6);
    }

    /** Neither the scale of the pattern nor the scale of the template matters to r. */
    @Test
    void correlationIsScaleFree() {
        SparseRows big = new SparseRows(1, 3, new int[] {0, 3}, new int[] {0, 1, 2}, new float[] {1.0f, .6f, .4f});
        SparseRows one = new SparseRows(1, 3, new int[] {0, 3}, new int[] {0, 1, 2}, new float[] {.5f, .3f, .2f});
        float[] c = {1f};
        float a = new MatchReset(big, shape(.9f)).matchOf(new float[] {.3f, .4f, .3f}, 0, 1f, c, 0);
        float b = new MatchReset(one, shape(.9f)).matchOf(new float[] {.03f, .04f, .03f}, 0, .1f, c, 0);
        assertEquals(b, a, 1e-5);
    }

    /**
     * The point of the match: a pattern and a template that are the same up to a swap of two neighbours overlap at .92 (the pattern is
     * nearly flat) and pass vigilance .9; their correlation is -1 and fails it. The overlap node stays at 0; the shape node fires, the
     * gate charges and the chunk is shut.
     */
    @Test
    void overlapPassesWhereShapeFails() {
        float[] x = {.28f, .26f, .24f, .22f}; // falling; the template rises
        float[] c = {50f};
        assertEquals(.92, new MatchReset(rising(), overlap(.9f)).matchOf(x, 0, 1f, c, 0), 1e-4, "the overlap: .22 + .24 + .24 + .22");
        assertEquals(0.0, new MatchReset(rising(), shape(.9f)).matchOf(x, 0, 1f, c, 0), 1e-4, "the shape: r = -1, cut at 0");
        MatchReset o = new MatchReset(rising(), overlap(.9f)), s = new MatchReset(rising(), shape(.9f));
        float[] co = {50f}, cs = {50f};
        for (int k = 0; k < 2560; k++) {
            o.step(x, 0, co, 0, DT);
            s.step(x, 0, cs, 0, DT);
        }
        assertEquals(0f, o.arousal(), 0f, "the overlap passes");
        assertEquals(0f, o.gate(0), 0f);
        assertEquals(50f, co[0], 0f);
        assertTrue(s.gate(0) > .5f, "the shape match shut the chunk: " + s.gate(0));
        assertTrue(cs[0] < 1e-3f, "and took it down: " + cs[0]);
    }

    /** The own order, the same stuff: pattern equal to the template up to a small multiple of a deviation passes. */
    @Test
    void ownOrderPassesBothMatches() {
        float[] x = {.22f, .24f, .26f, .28f};
        float[] c = {50f};
        MatchReset s = new MatchReset(rising(), shape(.9f));
        assertEquals(1.0, s.matchOf(x, 0, 1f, c, 0), 1e-4);
        for (int k = 0; k < 1000; k++) {
            s.step(x, 0, c, 0, DT);
        }
        assertEquals(0f, s.arousal(), 0f);
        assertEquals(0f, s.gate(0), 0f);
    }

    /** n < 2, no chunk, a flat pattern, a flat template: the degenerate cases of the class comment. */
    @Test
    void degenerateCases() {
        // no chunk: m = 1
        MatchReset s = new MatchReset(MatchResetTest.weights(), shape(1f));
        assertEquals(1f, s.matchOf(new float[] {.4f, .1f, .5f}, 0, 1f, new float[] {0f, 0f}, 0), 0f);
        // one active item against a one-tap template: n = 1, r = 1
        SparseRows single = new SparseRows(1, 3, new int[] {0, 1}, new int[] {1}, new float[] {.7f});
        assertEquals(1.0, new MatchReset(single, shape(1f)).matchOf(new float[] {0f, .5f, 0f}, 0, .5f, new float[] {50f}, 0), 1e-4);
        // a flat pattern against a shaped template: r = 0, so m = 1 - H
        MatchReset flat = new MatchReset(MatchResetTest.weights(), shape(1f));
        assertEquals(1 - h(1), flat.matchOf(new float[] {1f / 3, 1f / 3, 1f / 3}, 0, 1f, new float[] {1f, 0f}, 0), 1e-6);
        // a flat pattern against a flat template: r = 1, so m = 1
        SparseRows even = new SparseRows(1, 3, new int[] {0, 3}, new int[] {0, 1, 2}, new float[] {.4f, .4f, .4f});
        assertEquals(1.0, new MatchReset(even, shape(1f)).matchOf(new float[] {.2f, .2f, .2f}, 0, .6f, new float[] {50f}, 0), 1e-4);
        // an item the template holds and the list lacks counts: x = (.5, .5, 0) against W = (.5, .3, .2) correlates below 1
        float r = new MatchReset(MatchResetTest.weights(), shape(1f)).matchOf(new float[] {.5f, .5f, 0f}, 0, 1f, new float[] {50f, 0f}, 0);
        assertTrue(r < .9f, "the missing item costs: " + r);
    }

    /** Vigilance 0 is no search for the shape match too: c is bit for bit what it was. */
    @Test
    void zeroVigilanceChangesNothing() {
        MatchReset s = new MatchReset(rising(), MatchParams.kg14(0f, MatchKind.SHAPE));
        float[] x = {.28f, .26f, .24f, .22f}, c = {.9f};
        for (int k = 0; k < 2000; k++) {
            s.step(x, 0, c, 0, DT);
        }
        assertEquals(.9f, c[0], 0f);
        assertEquals(0f, s.arousal(), 0f);
        assertEquals(0, s.shut(0f));
    }

    @Test
    void shapeStepAllocatesNothing() {
        MatchReset r = new MatchReset(rising(), MatchParams.kg14(.95f, MatchKind.SHAPE));
        float[] x = {.28f, .26f, .24f, .22f}, c = {1f};
        for (int k = 0; k < 20000; k++) { // warm up
            r.step(x, 0, c, 0, DT);
            c[0] = 1f;
        }
        var bean = (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
        long id = Thread.currentThread().threadId();
        long before = bean.getThreadAllocatedBytes(id);
        for (int k = 0; k < 20000; k++) {
            r.step(x, 0, c, 0, DT);
            c[0] = 1f;
        }
        assertTrue(bean.getThreadAllocatedBytes(id) - before < 4096, "allocated " + (bean.getThreadAllocatedBytes(id) - before));
    }
}
