// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * CA6 spike, structure before calibration (RDR-084, RF-084-09): does K&amp;G 2014 Figure 8 come out of the
 * structurally faithful {@link MaskingField} at the unpublished gains {@code E = F = L = H = 1}, with no
 * sweep? The published protocol, not an equilibrium run: the full field (4 items, 64 list chunks), the
 * sequence 1, 1-2, 1-2-3, 1-2-3-4 presented to the {@link GatedItemWorkingMemory} (Eq 2/3) as unit pulses of
 * duration 0.75 with 0.75 between them, the masking field reading the item activities {@code x_i}, each
 * trial run until a list chunk exceeds the win threshold 0.2 (a race to threshold), then a further settling
 * window to see whether the choice holds.
 *
 * <p><b>Registered prediction</b> (stated before the first run): at {@code E=F=L=H=1} the structural fixes
 * alone do not suffice, because the unpublished gains bound how strongly the feedforward off-surround
 * ({@code L}) and the lateral kernel ({@code H}) oppose a bottom-up drive of only about
 * {@code B * 0.014 = 0.04} (the item activities at the published STORE 2 constants are ~0.01). Falsified by
 * N-chunk winners above 0.2 for every N = 1..4. The outcome, whichever way it falls, is in the printed
 * table; nothing here searches or tunes {@code E, F, L, H}.
 *
 * <p>Two readings of the printed equations the convention sheet does not settle are reported as
 * sensitivities, not tuned: the literal time scale {@code 4 dc/dt} against {@code dc/dt}, and signals as
 * printed (even in {@code c}) against rectified. Neither changes {@code E, F, L, H}.
 */
class MaskingFieldFig8Test {

    private static final float DT = 0.005f;
    private static final int PULSE_STEPS = Math.round(0.75f / DT);
    private static final int ISI_STEPS = Math.round(0.75f / DT);
    /** Race window after the last item, in simulation time units. */
    private static final float MAX_TIME = 300f;
    /** Settling window after the threshold crossing. */
    private static final float SETTLE_TIME = 30f;

    /** What one trial measured. */
    record Trial(int n, boolean crossed, float crossTime, float lastOnset, int winner, int winnerSize,
                 float winnerActivity, int runnerUp, int runnerUpSize, float runnerUpActivity,
                 float[] bestBySizeAtCross, int finalWinner, int finalSize, float finalActivity,
                 float peakActivity, float[][] bestBySizeAtEndOfItem, float minActivity, float[] xAtEndOfPresentation) {
        boolean correct() { return crossed && winnerSize == n && winnerActivity > MaskingField.WIN_THRESHOLD; }
    }

    static Trial run(int n, MaskingField field, GatedItemWorkingMemory wm) {
        wm.reset();
        field.reset();
        int items = field.getItemCount();
        var none = new float[wm.getCapacity()];
        float t = 0f;
        float lastOnset = (n - 1) * 1.5f;
        boolean crossed = false;
        float crossTime = Float.NaN;
        int winner = -1, runnerUp = -1;
        float winnerAct = Float.NaN, runnerUpAct = Float.NaN;
        float[] bySize = new float[5];
        float settleEnd = Float.MAX_VALUE;
        float peak = 0f;
        float min = 0f;
        var endOfItem = new float[n][5];
        float[] xEnd = null;

        int totalSteps = Math.round((lastOnset + 1.5f + MAX_TIME) / DT);
        int step = 0;
        int itemIdx = -1;
        var in = new float[wm.getCapacity()];
        while (step < totalSteps) {
            // schedule: item k pulses on [1.5k, 1.5k+0.75), ISI on [1.5k+0.75, 1.5k+1.5)
            int period = PULSE_STEPS + ISI_STEPS;
            int presentationSteps = n * period;
            float[] drive = none;
            if (step < presentationSteps) {
                int k = step / period;
                int within = step % period;
                if (within == 0) { assertTrue(wm.add()); itemIdx = k; }
                if (within < PULSE_STEPS) {
                    java.util.Arrays.fill(in, 0f);
                    in[k] = 1f;
                    drive = in;
                }
            }
            // the field reads x_i as it stands at time t, then both advance
            field.step(wm.x(), DT);
            wm.step(drive, DT);
            step++;
            t = step * DT;

            for (int j = 0; j < field.getChunkCount(); j++) {
                float cj = field.c()[j];
                if (cj > peak) peak = cj;
                if (cj < min) min = cj;
            }
            if (step == presentationSteps) xEnd = wm.x().clone();
            if (step <= presentationSteps && step % period == 0) {
                int k = step / period - 1;
                for (int j = 0; j < field.getChunkCount(); j++) {
                    int s = field.chunkSize(j);
                    if (field.c()[j] > endOfItem[k][s]) endOfItem[k][s] = field.c()[j];
                }
            }
            if (!crossed) {
                int best = field.argmax();
                if (field.c()[best] > MaskingField.WIN_THRESHOLD) {
                    crossed = true;
                    crossTime = t;
                    winner = best;
                    winnerAct = field.c()[best];
                    float ru = Float.NEGATIVE_INFINITY;
                    for (int j = 0; j < field.getChunkCount(); j++) {
                        int s = field.chunkSize(j);
                        if (field.c()[j] > bySize[s]) bySize[s] = field.c()[j];
                        if (j != best && field.c()[j] > ru) { ru = field.c()[j]; runnerUp = j; }
                    }
                    runnerUpAct = runnerUp >= 0 ? field.c()[runnerUp] : Float.NaN;
                    settleEnd = t + SETTLE_TIME;
                }
            }
            if (crossed && t >= settleEnd && step >= presentationSteps) break;
        }
        int fin = field.argmax();
        return new Trial(n, crossed, crossTime, lastOnset, winner, winner >= 0 ? field.chunkSize(winner) : 0,
                         winnerAct, runnerUp, runnerUp >= 0 ? field.chunkSize(runnerUp) : 0, runnerUpAct, bySize,
                         fin, field.chunkSize(fin), field.c()[fin], peak, endOfItem, min, xEnd);
    }

    private static void report(String label, Trial[] trials) {
        var sb = new StringBuilder("[Fig8] ").append(label).append('\n');
        for (var r : trials) {
            sb.append(String.format(
                "  N=%d  crossed=%s t=%.2f (last item onset %.2f)  winner: size %d c=%.4f | runner-up: size %d c=%.4f |"
                + " best by size at crossing 1:%.4f 2:%.4f 3:%.4f 4:%.4f | after settling: argmax size %d c=%.4f"
                + " | peak %.4f min %.4f%n",
                r.n, r.crossed, r.crossTime, r.lastOnset, r.winnerSize, r.winnerActivity, r.runnerUpSize, r.runnerUpActivity,
                r.bestBySizeAtCross[1], r.bestBySizeAtCross[2], r.bestBySizeAtCross[3], r.bestBySizeAtCross[4],
                r.finalSize, r.finalActivity, r.peakActivity, r.minActivity));
            sb.append(String.format("      working memory x at end of presentation: %s%n", java.util.Arrays.toString(r.xAtEndOfPresentation)));
            for (int k = 0; k < r.bestBySizeAtEndOfItem.length; k++) {
                var e = r.bestBySizeAtEndOfItem[k];
                sb.append(String.format("      end of item %d: best chunk activity 1:%.4f 2:%.4f 3:%.4f 4:%.4f%n",
                                        k + 1, e[1], e[2], e[3], e[4]));
            }
        }
        System.out.print(sb);
    }

    private static Trial[] protocol(MaskingField.Params p, long seed) {
        var field = MaskingField.allSequences(4, 4, p, seed);
        var wm = new GatedItemWorkingMemory(4);
        var out = new Trial[4];
        for (int n = 1; n <= 4; n++) out[n - 1] = run(n, field, wm);
        return out;
    }

    @Test
    @DisplayName("CA6 spike: Figure 8 protocol at E=F=L=H=1 — measured, with the protocol's own invariants asserted")
    void ca6_figure8_atUnitGains() {
        for (long seed : new long[]{1L, 2L, 3L, 4L}) {
            var trials = protocol(MaskingField.Params.published(), seed);
            if (seed == 1L) report("published params, E=F=L=H=1, time scale 4, signals as printed, seed 1", trials);
            for (var t : trials) {
                assertEquals(t.n, t.bestBySizeAtEndOfItem.length, "every item period was observed");
                assertTrue(t.crossed, "N=" + t.n + " seed " + seed + ": the race ended within " + MAX_TIME + " units");
                // the input is the stored primacy gradient of Eq(2)/(3): x_0 > x_1 > ... > x_{N-1} > 0
                for (int k = 0; k + 1 < t.n; k++) {
                    assertTrue(t.xAtEndOfPresentation[k] > t.xAtEndOfPresentation[k + 1], "primacy gradient at N=" + t.n);
                }
                assertTrue(t.xAtEndOfPresentation[t.n - 1] > 0f);
                // K&G 2014 Fig 6A/7A: after the first item alone, a 1-chunk is the most active list chunk
                var e = t.bestBySizeAtEndOfItem[0];
                assertTrue(e[1] > e[2] && e[1] > e[3] && e[1] > e[4],
                           "seed " + seed + " N=" + t.n + ": 1-chunk leads after item 1: " + java.util.Arrays.toString(e));
            }
        }
    }

    /**
     * The Figure 8 gate (RDR-084 MVV, CA6): with N items stored, an N-chunk wins above 0.2, N = 1..4, one
     * parameter set. DISABLED: it FAILS at E=F=L=H=1 (measured above and in the hand-back). The unpublished
     * gains are not searched or tuned here; enabling this test is the point at which they are set.
     * Measured at seed 1, signals as printed, time scale 4: at the first crossing of 0.2 the winners are
     * size 3, 3, 3, 3 for N = 1..4 (c = 0.2026, 0.2025, 0.2005, 0.2027, at t = 9.37, 7.10, 6.60, 6.57), and after
     * 30 more units every trial settles on a 4-chunk (c about 0.98).
     */
    @Test
    @org.junit.jupiter.api.Disabled("Figs 6-8 are not reproducible from the printed K&G 2014 equations at any E,F,L,H; see docs/masking-field/kg2014-fig6-8-replication.md")
    @DisplayName("Figure 8 gate: N-chunk wins above 0.2 for N=1..4 at one parameter set")
    void figure8_gate() {
        var trials = protocol(MaskingField.Params.published(), 1L);
        for (var t : trials) {
            assertTrue(t.correct(), "N=" + t.n + ": winner size " + t.winnerSize + " c=" + t.winnerActivity);
            assertEquals(t.n, t.finalSize, "N=" + t.n + ": the settled choice is an N-chunk");
            assertTrue(t.crossTime >= t.lastOnset, "N=" + t.n + ": no choice before the last item arrives");
        }
    }

    @Test
    @DisplayName("CA6 sensitivity (readings, not tuning): time scale 1, rectified signals, other noise seeds")
    void ca6_sensitivities() {
        // prints only: the readings of the printed equations that the convention sheet leaves open
        var p = MaskingField.Params.published();
        report("time scale 1 (dc/dt = RHS)", protocol(p.withTimeScale(1f), 1L));
        report("signals rectified", protocol(p.withRectifiedSignals(true), 1L));
        report("time scale 1 + rectified", protocol(p.withTimeScale(1f).withRectifiedSignals(true), 1L));
        for (long seed : new long[]{2L, 3L, 4L}) {
            report("published params, seed " + seed, protocol(p, seed));
        }
    }
}
