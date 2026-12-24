// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import com.hellblazer.lamina.cortical.kg14.Kg14Description;
import com.hellblazer.lamina.cortical.kg14.Kg14Gates;
import com.hellblazer.lamina.cortical.kg14.Kg14Params;
import com.hellblazer.lamina.cortical.kg14.ListRecallStudy;
import com.hellblazer.lamina.cortical.kg14.ResonantListStudy;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

/**
 * Measurement for lamina-tj7.16: the loop's item gates Z^X in the store, single precision (production) beside an open-loop double accumulator fed
 * the same X at every step. The draw is that of {@code ResonantListModesTest#theB1ControlCountsEveryRowOnceAndSeparatesYDeliveredFromTheRowChanging}:
 * seed 100, n = 5, k = 2, g_X = .02, run there at 500 steps per unit; 2,000 and 20,000 are the other resolutions the bead names. Each committed
 * chunk's presentation is replayed step by step on the finished b1 rows, and its row is checked bit for bit against {@link ResonantList#store}, so
 * the replay is the production store. The double accumulator does not feed back into the loop.
 */
class ResonantListGatePrecisionTest {

    private static final int N = 5, K = 2, SEED = 100;
    private static final float GX = 0.02f;

    @Tag("slow")
    @Test
    void measuresTheStoreGatesInFloatAndInDouble() throws Exception {
        var t = ListRecallStudy.train(N, SEED, ResonantListStudy.listsOfRun3(N, K, SEED));
        System.out.println("tj7.16 lists " + Arrays.deepToString(t.lists()) + " committed " + Arrays.deepToString(t.committed()));
        for (int spu : new int[] {500, 2000, 20_000}) {
            measure(t, spu);
        }
    }

    private static void measure(ListRecallStudy.Trained t, int spu) throws Exception {
        var recall = ListRecall.standard(MotorParams.working()).withSteps(spu);
        var loop = new ResonantList(recall, GX, new ResonantList.Options(true, Kg14Gates.ON, true));
        var b1 = new ListStore(t.items(), ListParseParams.published());
        var log = b1.learnResonantDraw(loop, t.frozen(), t.lists(), t.committed(), ListRecallStudy::window, spu, ListRecallStudy.TD_PASSES,
                                       ListRecallStudy.TD_TOLERANCE);
        float[] rows = b1.rows(t.chunks(), false);
        var all = new Extremes();
        var passes = new ArrayList<Integer>();
        for (var row : log) {
            passes.add(row.row().passes());
            int[] list = t.lists()[row.list()];
            var window = ListRecallStudy.window(list.length);
            float[] replayed = replay(loop, recall, t.frozen(), list, rows, window, spu, all);
            assertArrayEquals(loop.store(t.frozen(), row.chunk(), list, rows, window, spu, null), replayed, 0f, "the replay is the store, chunk " + row.chunk());
        }
        System.out.println(String.format(Locale.ROOT,
                "tj7.16 spu %d rows %d passes %s | X min %.6g max %.6g smallest positive %.6g | float Z min %.9g max %.9g | double Z min %.9g max %.9g | max |float-double| %.6g"
                + " | positive-X updates %d, of which float Z unchanged %d",
                spu, log.size(), passes, all.xMin, all.xMax, all.xLeastPositive, all.fMin, all.fMax, all.dMin, all.dMax, all.gap, all.positive, all.stuck));
    }

    private static final class Extremes {
        float xMin = Float.MAX_VALUE, xMax = -Float.MAX_VALUE, xLeastPositive = Float.MAX_VALUE, fMin = 1f, fMax = 1f;
        double dMin = 1.0, dMax = 1.0, gap;
        long positive, stuck;
    }

    /** {@link ResonantList#store} without a trace, operation for operation, with the double accumulator beside Z^X. */
    private static float[] replay(ResonantList loop, ListRecall recall, Kg14Description field, int[] list, float[] m, ListStore.Window window, int spu,
                                  Extremes out) throws Exception {
        int n = field.items();
        int[] set = list.clone();
        Arrays.sort(set);
        var lp = new ListParseKitCircuit(ListParseDescription.of(n, new int[][] {set}, recall.params().withTopDown(false)), 1);
        lp.reset();
        var e = loop.new Engine(field, 1);
        Field gates = ResonantList.Engine.class.getDeclaredField("zx");
        gates.setAccessible(true);
        float[] zx = (float[]) gates.get(e);
        double[] zd = new double[n];
        Arrays.fill(zd, 1.0);
        float[] before = new float[n];
        var protocol = new ListParseProtocol(list, ListParseProtocol.AMPLITUDE, ListParseProtocol.DURATION, ListParseProtocol.IOI, spu);
        float dt = protocol.dt();
        long from = Math.round(window.from() * spu), to = Math.round(window.to() * spu), presented = protocol.steps();
        float[] row = new float[n], lo = new float[n];
        long open = 0;
        for (long s = 0; s < to; s++) {
            if (s < presented) {
                protocol.write(s, lp.input(), n, 0, 1);
            } else {
                Arrays.fill(lp.input(), 0f);
            }
            if (s >= from) {
                open++;
                float rate = 1f / open;
                for (int i = 0; i < n; i++) {
                    float inc = rate * (lp.y(i, 0) - row[i]) - lo[i];
                    float sum = row[i] + inc;
                    lo[i] = (sum - row[i]) - inc;
                    row[i] = sum;
                }
            }
            e.computeF1();
            float[] lower = lp.lower().state();
            e.readBack(lower, m, dt, e.readBackGated(), true, 0);
            for (int i = 0; i < n; i++) {
                float x = lower[i]; // X is the first block of the lower slab, batch 1
                double sig = (double) GX * Math.max(x, 0f);
                zd[i] += (double) dt * (Kg14Params.EPS * (1.0 - zd[i]) - zd[i] * (Kg14Params.LAMBDA * sig + Kg14Params.MU * sig * sig));
                before[i] = zx[i];
                out.xMin = Math.min(out.xMin, x);
                out.xMax = Math.max(out.xMax, x);
                if (x > 0f) {
                    out.xLeastPositive = Math.min(out.xLeastPositive, x);
                }
            }
            e.loopStep(lower, dt);
            for (int i = 0; i < n; i++) {
                if (lower[i] > 0f) {
                    out.positive++;
                    out.stuck += zx[i] == before[i] ? 1 : 0;
                }
                out.fMin = Math.min(out.fMin, zx[i]);
                out.fMax = Math.max(out.fMax, zx[i]);
                out.dMin = Math.min(out.dMin, zd[i]);
                out.dMax = Math.max(out.dMax, zd[i]);
                out.gap = Math.max(out.gap, Math.abs(zx[i] - zd[i]));
            }
            e.kg.step(dt);
            lp.step(dt);
        }
        for (int i = 0; i < n; i++) {
            row[i] = Math.max(row[i], ListStore.TAP_FLOOR);
        }
        return row;
    }
}
