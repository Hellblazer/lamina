// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics;

import com.hellblazer.lamina.cortical.listparse.ListParseParams;
import com.hellblazer.lamina.dynamics.ListParseSubject.Impl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static com.hellblazer.lamina.dynamics.ListParseMotorMemory.*;
import static com.hellblazer.lamina.dynamics.ListParseSerialRecall.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Solver tests for {@link ListParseMotorMemory}, Grossberg &amp; Pearson (2008) Eqs (9)–(21), driven
 * by the working memory of either circuit ({@link ListParseSubject.Impl#workingMemory}), against Figure 15 (6 items, 5-unit IOIs, recall cue at the
 * 35th time unit, line 2491 of the technical report).
 *
 * <p>Figure 15 selection times after the cue, read at 600 dpi (±0.2 units): +3.05, 7.16, 11.25,
 * 15.52, 19.94, 24.07 (T2 {@code ART_seminar/gp08-motor-wm-fig15-check}).
 *
 * <p>Tests moved to {@link ListParseSubject}: 3; legacy-free: 2; legacy-only: 0. The split is decided in
 * code by {@link ListParseSplitTest} (RDR-094 Step 2).
 */
@ExtendWith(ListParseSubject.WeightsUnchanged.class)
class ListParseMotorMemorySolverTest {

    private static final int   STEPS_PER_STU = 500;
    private static final float[] FIG_15_SELECT = {3.05f, 7.16f, 11.25f, 15.52f, 19.94f, 24.07f};

    record Performance(int[] order, float[] times) {}

    /** Present {@code length} items (onsets 0, 5, ...), cue at {@code cue}, perform for {@code tail}. */
    static Performance perform(Impl impl, int length, float cue, float tail, float rateDecay) {
        var cog = impl.workingMemory(length, ListParseParams.B);
        var motor = new ListParseMotorMemory(length, rateDecay);
        float dt = 1f / STEPS_PER_STU;
        int ioi = Math.round(SERIAL_IOI * STEPS_PER_STU);
        int pulse = Math.round(PULSE_DURATION * STEPS_PER_STU);
        long cueStep = Math.round(cue * STEPS_PER_STU);
        long end = cueStep + Math.round(tail * STEPS_PER_STU);
        float[] in = new float[length];
        List<Float> times = new ArrayList<>();
        int seen = 0;
        for (long st = 0; st < end; st++) {
            Arrays.fill(in, 0f);
            long item = st / ioi;
            if (item < length && st - item * ioi < pulse) in[(int) item] = PULSE_MAGNITUDE;
            cog.step(in, dt);
            motor.step(cog.y(), st >= cueStep ? 1f : 0f, dt);
            if (motor.selectedCount() > seen) {
                seen = motor.selectedCount();
                times.add((st + 1 - cueStep) / (float) STEPS_PER_STU);
            }
        }
        float[] t = new float[times.size()];
        for (int i = 0; i < t.length; i++) t[i] = times.get(i);
        return new Performance(motor.selected(), t);
    }

    @Test
    @DisplayName("A0: step() is Eqs (9)-(21) term by term")
    void stepMatchesEquations() {
        var rng = new Random(11L);
        int n = 5;
        for (int trial = 0; trial < 30; trial++) {
            var m = new ListParseMotorMemory(n);
            float[][] st = {m.f(), m.q(), m.s(), m.t(), m.d(), m.p()};
            for (var v : st) for (int i = 0; i < n; i++) v[i] = rng.nextFloat() * 1.2f - 0.1f;
            // scalar state through a few volition steps from zero is not settable; drive it
            float[] y = new float[n];
            for (int i = 0; i < n; i++) y[i] = rng.nextFloat() * 0.5f;
            float vm = rng.nextBoolean() ? 1f : 0f;
            double dt = 0.001;
            double g = m.g(), a = m.a(), b = m.b(), r = m.r();
            double[] F = toD(m.f()), Q = toD(m.q()), S = toD(m.s()), T = toD(m.t()), D = toD(m.d()), P = toD(m.p());
            double gate = 1 - g * g / (.02 * .02 + g * g);
            double vel = 0;
            for (int i = 0; i < n; i++) vel += Math.max(D[i], 0);
            vel *= g;
            double[] eF = new double[n], eS = new double[n], eT = new double[n], eD = new double[n], eP = new double[n], eQ = new double[n];
            for (int i = 0; i < n; i++) {
                double in = 100 * Math.max(S[i] - .5, 0), ex = (1 + g) * f3d(F[i]) + gate * f5d(y[i]);
                double sumS = 0;
                for (int k = 0; k < n; k++) {
                    if (k == i) continue;
                    in += (1 + g) * f3d(Q[k]) + gate * f5d(y[k]);
                    sumS += Math.max(S[k] - .5, 0);
                }
                eF[i] = F[i] + dt * (-.1 * F[i] + (1 - F[i]) * ex - F[i] * in) / 2;
                eQ[i] = Q[i] + dt * (F[i] - Q[i]);
                eS[i] = S[i] + dt * (-.1 * S[i] + (1 - S[i]) * (Math.max(r, 0) * F[i] + Math.max(S[i] - .5, 0)) - 20 * S[i] * sumS);
                eT[i] = T[i] + dt * (-.5 * T[i] + (1 - T[i]) * 100 * Math.max(S[i] - .5, 0));
                eD[i] = D[i] + dt * (-D[i] + Math.max(T[i], 0) - P[i]);
                eP[i] = P[i] + dt * Math.max(D[i], 0) * g;
            }
            double eA = a + dt * 3 * (-1 * a + vel), eB = b + dt * (-1 * b + vel);
            double eG = g + dt * (-g + vm), eR = r + dt * (-r + vm + 10 * (b - a));
            m.step(y, vm, (float) dt);
            for (int i = 0; i < n; i++) {
                assertEquals(eF[i], m.f()[i], 1e-6, "F" + i);
                assertEquals(eQ[i], m.q()[i], 1e-6, "Q" + i);
                assertEquals(eS[i], m.s()[i], 1e-6, "S" + i);
                assertEquals(eT[i], m.t()[i], 1e-6, "T" + i);
                assertEquals(eD[i], m.d()[i], 1e-6, "D" + i);
                assertEquals(eP[i], m.p()[i], 1e-6, "P" + i);
            }
            assertEquals(eA, m.a(), 1e-6);
            assertEquals(eB, m.b(), 1e-6);
            assertEquals(eG, m.g(), 1e-6);
            assertEquals(eR, m.r(), 1e-6);
        }
    }

    private static double[] toD(float[] v) {
        double[] o = new double[v.length];
        for (int i = 0; i < v.length; i++) o[i] = v[i];
        return o;
    }

    private static double f3d(double z) {
        if (z <= 0) return 0;
        double zp = Math.pow(z, 1.2);
        return zp / (Math.pow(.8, 1.2) + zp);
    }

    private static double f5d(double z) {
        return Math.max(z - .165, 0);
    }

    @ParameterizedTest
    @EnumSource(Impl.class)
    @DisplayName("Figure 15: six items performed in order, intervals within 0.5 units of the figure")
    void figure15(Impl impl) {
        var perf = perform(impl, 6, 35f, 35f, CORRECTED_RATE_DECAY);
        assertArrayEquals(new int[] {0, 1, 2, 3, 4, 5}, perf.order(), Arrays.toString(perf.times()));
        for (int i = 1; i < 6; i++) {
            float model = perf.times()[i] - perf.times()[i - 1];
            float fig = FIG_15_SELECT[i] - FIG_15_SELECT[i - 1];
            assertEquals(fig, model, 0.5f, "interval " + i + " " + Arrays.toString(perf.times()));
        }
    }

    @ParameterizedTest
    @EnumSource(Impl.class)
    @DisplayName("Known discrepancy: first selection is ~1.5 units later than Figure 15's +3.05")
    void firstSelectionLatency(Impl impl) {
        var perf = perform(impl, 6, 35f, 35f, CORRECTED_RATE_DECAY);
        // The figure's own F and S panels disagree under Eq 14; no stated variation closes this.
        assertEquals(4.54f, perf.times()[0], 0.15f);
    }

    @ParameterizedTest
    @EnumSource(Impl.class)
    @DisplayName("Printed rate decay .1 selects items 6+ units apart, not the stated ~5 (typo evidence)")
    void printedDecayIsTooSlow(Impl impl) {
        var perf = perform(impl, 6, 35f, 60f, PRINTED_RATE_DECAY);
        for (int i = 1; i < perf.times().length; i++) {
            assertTrue(perf.times()[i] - perf.times()[i - 1] > 6f, Arrays.toString(perf.times()));
        }
    }

    @Test
    @DisplayName("The GO signal closes the cognitive-to-motor gate within 0.25 units of the cue")
    void gateClosesFast() {
        var m = new ListParseMotorMemory(1);
        float[] y = {0f};
        float dt = 1f / STEPS_PER_STU;
        for (int st = 0; st < Math.round(0.25f * STEPS_PER_STU); st++) m.step(y, 1f, dt);
        assertTrue(1f - ListParseMotorMemory.f4(m.g()) < 0.01f, "gate " + (1f - ListParseMotorMemory.f4(m.g())));
    }
}
