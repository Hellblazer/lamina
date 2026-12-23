// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.store;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import com.hellblazer.lamina.cortical.layer.Layer;
import com.hellblazer.lamina.cortical.layer.Layer4;
import com.hellblazer.lamina.cortical.layer.Shunt;
import com.hellblazer.lamina.cortical.module.AreaPair;
import com.hellblazer.lamina.cortical.module.CorticalModule;
import com.hellblazer.lamina.cortical.module.Projection;
import com.hellblazer.lamina.cortical.pathway.Habituated;
import com.hellblazer.lamina.cortical.pathway.Linear;
import com.hellblazer.lamina.cortical.pathway.Masking;
import com.hellblazer.lamina.cortical.pathway.OffSurround;
import com.hellblazer.lamina.cortical.pathway.RateGate;
import com.hellblazer.lamina.cortical.pathway.Source;
import com.hellblazer.lamina.cortical.pathway.Term;
import com.hellblazer.lamina.cortical.pathway.Total;
import com.hellblazer.lamina.cortical.pathway.WeightedSum;

/**
 * RDR-107 Phase 2: the fidelity targets of STORE 1 and STORE 2 (Bradski, Carpenter and Grossberg 1994) on the
 * production {@link StoreCircuit}. Every target, tolerance and falsifier below was declared in RDR-107 before any
 * run; a miss is reported as a miss and no tolerance is widened here.
 *
 * <ul>
 * <li>Step 3, relaxation: at each of the twelve Fig. 4 grid points, at the end of every input and every interval,
 * the largest rate magnitude over F1 and F2 divided by the largest activity over F1 and F2 is below 1e-3. This is
 * the condition the paper's analysis assumes (p. 472). The rate is read by taking one more step from a copy of the
 * state and then restoring the copy, so no equation is repeated here.</li>
 * <li>Step 3, step size (OR-2): the profile after the last input, each x_i divided by the sum of x, moves by less
 * than 1e-3 in its largest absolute difference when dt halves from 0.01 to 0.005.</li>
 * <li>Target 1, eq 6 p. 473: at B = 0, the total activity at the end of inputs 20 to 30 of a 30-item run is within
 * 2 percent of S = 0.5 [1 + (1 + 4A)^(1/2)].</li>
 * <li>Target 2, eq 11 p. 474: at A = 1.1, B = 0, each ratio x_k / x_(k+1) with k below i - 1 changes by less than
 * 1 percent between the end of input i and the end of input i + 1, for i from 3 to 29, and every ratio is
 * finite.</li>
 * <li>Target 3, eq 23 and Fig. 4 p. 474: on eleven panels the bow position J (OR-5: the first j in 1 to 6 with x_j
 * below x_(j+1), both read at the end of input j + 1, or none) is the position the figure marks. The twelfth
 * panel, A = 0.3 with B = 0.7, is a tie in the printed equations and is tested as one: the relative difference of
 * x_1 and x_2 at the end of input 2 is below 1e-4.</li>
 * <li>Step 7, STORE 0, eq 4 p. 472 and Fig. 3a p. 473: at A = 0.3 with inputs of 0.75, J is 4. The one-layer module
 * is built here; the production circuit has no STORE 0 form.</li>
 * </ul>
 *
 * <p>The eq 16 recursion's prediction is printed beside each panel and is not scored.
 */
class StoreFidelityTest {

    /** The state of F1 at the end of each input of one run, and how far from rest the run was at its boundaries. */
    private record Run(float[][] xAtInput, double worstRelax, String worstAt) {

        double total(int input) {
            double s = 0;
            for (float v : xAtInput[input - 1]) {
                s += v;
            }
            return s;
        }

        /** x_k at the end of input i, both counted from 1 as the paper does. */
        float x(int k, int input) { return xAtInput[input - 1][k - 1]; }

        /** OR-5: the first j in 1 to presented - 1 with x_j below x_(j+1) at the end of input j + 1; 0 for none. */
        int bow() {
            for (int j = 1; j < xAtInput.length; j++) {
                if (x(j, j + 1) < x(j + 1, j + 1)) {
                    return j;
                }
            }
            return 0;
        }
    }

    private static final Map<StoreParams, Run> RUNS = new ConcurrentHashMap<>();

    private static Run run(StoreParams p) {
        return RUNS.computeIfAbsent(p, StoreFidelityTest::simulate);
    }

    private static Run simulate(StoreParams p) {
        StoreCircuit c = new StoreCircuit(p, 1);
        c.reset();
        int n = c.items();
        float[] s = new float[c.memberState()], probe = new float[c.memberState()];
        float[][] xAtInput = new float[p.presented()][n];
        double worst = 0;
        String worstAt = "no boundary: every rate is below float resolution";
        for (int i = 0; i < p.presented(); i++) {
            c.present(i);
            c.read(0, s);
            System.arraycopy(s, 0, xAtInput[i], 0, n);
            double r = relativeRate(c, p, s, probe);
            if (r > worst) {
                worst = r;
                worstAt = "end of input " + (i + 1);
            }
            c.interval();
            c.read(0, s);
            r = relativeRate(c, p, s, probe);
            if (r > worst) {
                worst = r;
                worstAt = "end of the interval after input " + (i + 1);
            }
        }
        return new Run(xAtInput, worst, worstAt);
    }

    /**
     * The largest rate magnitude over F1 and F2 divided by the largest activity over F1 and F2, with the input left
     * as the phase that just ended set it. Takes one step from {@code s} and restores {@code s}.
     */
    private static double relativeRate(StoreCircuit c, StoreParams p, float[] s, float[] probe) {
        c.step(p.dt());
        c.read(0, probe);
        c.load(0, s);
        double rate = 0, activity = 0;
        for (int k = 0; k < s.length; k++) {
            rate = Math.max(rate, Math.abs((double) probe[k] - s[k]) / p.dt());
            activity = Math.max(activity, Math.abs(s[k]));
        }
        assertTrue(activity > 0 && Double.isFinite(rate), "activity " + activity + ", rate " + rate);
        return rate / activity;
    }

    static Stream<Arguments> grid() {
        List<Arguments> g = new ArrayList<>();
        for (float a : StoreParams.FIG4_A) {
            for (float b : StoreParams.FIG4_B) {
                g.add(Arguments.of(a, b));
            }
        }
        return g.stream();
    }

    // ---- Step 3 ----

    @ParameterizedTest(name = "A = {0}, B = {1}")
    @MethodSource("grid")
    void relaxation(float a, float b) {
        Run r = run(StoreParams.fig4(a, b));
        System.out.printf("StoreFidelityTest relaxation A=%s B=%s: worst rate/activity %.3g (%s)%n", a, b,
                          r.worstRelax(), r.worstAt());
        assertTrue(r.worstRelax() < 1e-3,
                   "A " + a + ", B " + b + ": rate over activity " + r.worstRelax() + " (" + r.worstAt() + ")");
    }

    /** The relaxation check is not vacuous: at half the duration the slowest grid point is caught (RDR-107 OR-3). */
    @Test
    void relaxationCheckSeesAnUnrelaxedRun() {
        StoreParams slowest = StoreParams.fig4(0.01f, 0f);
        float half = StoreParams.RELAXED / 2;
        Run r = run(new StoreParams(slowest.a(), slowest.b(), half, half, slowest.items(), slowest.dt(), slowest.presented()));
        System.out.printf("StoreFidelityTest relaxation at half the duration, A=0.01 B=0: worst rate/activity %.3g (%s)%n",
                          r.worstRelax(), r.worstAt());
        assertTrue(r.worstRelax() >= 1e-3, "an input of " + half + " leaves the slowest point unrelaxed: " + r.worstRelax());
    }

    @ParameterizedTest(name = "A = {0}, B = {1}")
    @MethodSource("grid")
    void profileHoldsWhenTheStepHalves(float a, float b) {
        StoreParams p = StoreParams.fig4(a, b);
        Run full = run(p), half = run(p.withDt(StoreParams.DT / 2));
        int last = p.presented();
        double worst = 0;
        for (int k = 1; k <= p.items(); k++) {
            worst = Math.max(worst, Math.abs(full.x(k, last) / full.total(last) - half.x(k, last) / half.total(last)));
        }
        System.out.printf("StoreFidelityTest halving A=%s B=%s: largest profile difference %.3g%n", a, b, worst);
        assertTrue(worst < 1e-3, "A " + a + ", B " + b + ": normalized profile moves " + worst + " when dt halves");
    }

    // ---- Target 1 ----

    @ParameterizedTest(name = "A = {0}: S = {1}")
    @CsvSource({"1.1, 1.6619", "0.3, 1.2416", "0.09, 1.0831", "0.01, 1.0099"})
    void totalActivityReachesTheEquationSixAsymptote(float a, double printed) {
        double s = 0.5 * (1 + Math.sqrt(1 + 4 * (double) a));
        assertEquals(printed, s, 5e-5, "the RDR's value of eq 6 at A " + a);
        Run r = run(StoreParams.asymptote(a));
        double worst = 0;
        for (int i = 20; i <= 30; i++) {
            double miss = Math.abs(r.total(i) - s) / s;
            worst = Math.max(worst, miss);
            assertTrue(miss < 0.02, "A " + a + ": S_" + i + " = " + r.total(i) + ", eq 6 gives " + s);
        }
        System.out.printf("StoreFidelityTest target 1 A=%s: S_30 = %.6f, eq 6 = %.6f, worst relative miss over inputs 20 to 30 %.3g%n",
                          a, r.total(30), s, worst);
    }

    // ---- Target 2 ----

    @Test
    void earlierRatiosAreInvariant() {
        Run r = run(StoreParams.asymptote(1.1f));
        double worst = 0;
        String worstAt = "";
        for (int i = 3; i <= 29; i++) {
            for (int k = 1; k < i - 1; k++) {
                double before = (double) r.x(k, i) / r.x(k + 1, i), after = (double) r.x(k, i + 1) / r.x(k + 1, i + 1);
                assertTrue(Double.isFinite(before) && Double.isFinite(after),
                           "ratio x_" + k + "/x_" + (k + 1) + " at inputs " + i + " and " + (i + 1) + ": " + before + ", " + after);
                double change = Math.abs(after - before) / Math.abs(before);
                if (change > worst) {
                    worst = change;
                    worstAt = "x_" + k + "/x_" + (k + 1) + " between inputs " + i + " and " + (i + 1);
                }
                assertTrue(change < 0.01, "ratio x_" + k + "/x_" + (k + 1) + " moved " + change + " between inputs " + i
                                          + " and " + (i + 1) + ": " + before + " to " + after);
            }
        }
        System.out.printf("StoreFidelityTest target 2: worst ratio change %.3g (%s)%n", worst, worstAt);
    }

    // ---- Target 3 ----

    /** The eq 16 recursion's bow position, reported and not scored: the first i with S_i at or above 1 - B. */
    private static int predictedBow(float a, float b, int items) {
        double s = 0;
        for (int i = 1; i < items; i++) {
            s = 0.5 * (-b + Math.sqrt((double) b * b + 4 * (a + s)));
            if (s >= 1 - (double) b) {
                return i;
            }
        }
        return 0;
    }

    @ParameterizedTest(name = "A = {0}, B = {1}: J = {2} (0 is none)")
    @CsvSource({"1.1, 0, 1", "1.1, 0.35, 1", "1.1, 0.7, 1", "0.3, 0, 3", "0.3, 0.35, 2", "0.09, 0, 5", "0.09, 0.35, 5",
                "0.09, 0.7, 3", "0.01, 0, 0", "0.01, 0.35, 0", "0.01, 0.7, 0"})
    void bowIsWhereFigureFourMarksIt(float a, float b, int marked) {
        Run r = run(StoreParams.fig4(a, b));
        int j = r.bow();
        assertTrue(r.x(StoreParams.FIG4_ITEMS, StoreParams.FIG4_ITEMS) > 0f, "the last item is stored");
        System.out.printf("StoreFidelityTest target 3 A=%s B=%s: simulated J %d, Fig. 4 %d, eq 16 %d (0 is none)%n", a, b, j,
                          marked, predictedBow(a, b, StoreParams.FIG4_ITEMS));
        assertEquals(marked, j, "A " + a + ", B " + b + ": bow position (0 is none); eq 16 predicts "
                                + predictedBow(a, b, StoreParams.FIG4_ITEMS));
    }

    @Test
    void theTiePanelIsATie() {
        float a = 0.3f, b = 0.7f;
        Run r = run(StoreParams.fig4(a, b));
        double x1 = r.x(1, 2), x2 = r.x(2, 2), difference = Math.abs(x1 - x2) / x2;
        System.out.printf("StoreFidelityTest tie panel A=%s B=%s: x_1 %.9g, x_2 %.9g, relative difference %.3g; J %d (not scored), Fig. 4 prints 2, eq 16 %d%n",
                          a, b, x1, x2, difference, r.bow(), predictedBow(a, b, StoreParams.FIG4_ITEMS));
        assertTrue(difference < 1e-4, "x_1 " + x1 + " and x_2 " + x2 + " at the end of input 2 differ by " + difference);
    }

    // ---- Step 7: STORE 0 ----

    /** STORE 0 (eq 4 p. 472) on its own one-layer module: seven inputs of {@code alpha} each, x read at each input's end. */
    private static Run storeZero(float a, float alpha, float dt) {
        int n = StoreParams.FIG4_ITEMS;
        Source x = Source.cur(0), inputTotal = Source.scratch(0), xTotal = Source.scratch(1);
        // eq 4 p. 472: dx_i/dt = (A I_i + x_i - x_i x) I
        Layer4 f1 = new Layer4(0, n, new Shunt(0f, 1f, 0f, 1f, 0f),
                               new Term[] {new Linear(a, Source.input(0)), new Linear(1f, x)},
                               new OffSurround(1f, xTotal, new Term[0]), new Habituated[0], new RateGate(inputTotal, 0f, 1f));
        CorticalModule lower = new CorticalModule(
            n, 2, 1, new Total[] {new Total(new Term[] {new Linear(1f, Source.input(0))}, n, 0),
                                  new Total(new Term[] {new Linear(1f, x)}, n, 1)},
            new WeightedSum[0], new Masking[0], new Layer[] {f1});
        CorticalModule upper = new CorticalModule(0, 0, 1, new Total[0], new WeightedSum[0], new Masking[0], new Layer[0]);
        AreaPair areas = new AreaPair(lower, upper, new Projection(new Term[0], new Term[0], new Habituated[0], new Habituated[0]));

        float[] input = new float[n];
        float[][] xAtInput = new float[n][n];
        int steps = Math.round(alpha / dt);
        for (int i = 0; i < n; i++) {
            java.util.Arrays.fill(input, 0f);
            input[i] = 1f;
            for (int s = 0; s < steps; s++) {
                areas.step(input, dt);
            }
            System.arraycopy(areas.lower().state(), 0, xAtInput[i], 0, n);
        }
        return new Run(xAtInput, 0, "");
    }

    /**
     * Declared target: J = 4 at dt = 0.01. The margin is thin (x_3 and x_4 differ by about one part in a thousand),
     * so the same run at dt = 0.005 and 0.001 is printed beside it; those two are reported and not asserted.
     */
    @Test
    void storeZeroBowsAtPositionFour() {
        int n = StoreParams.FIG4_ITEMS;
        float a = 0.3f, alpha = 0.75f;
        Run r = storeZero(a, alpha, StoreParams.DT);
        StringBuilder profile = new StringBuilder();
        for (int k = 1; k <= n; k++) {
            profile.append(String.format(" %.4f", r.x(k, n)));
        }
        System.out.printf("StoreFidelityTest STORE 0 A=%s alpha=%s: J %d, Fig. 3a prints 4; x after the last input:%s%n", a, alpha,
                          r.bow(), profile);
        for (float dt : new float[] {StoreParams.DT, 0.005f, 0.001f}) {
            Run f = storeZero(a, alpha, dt);
            System.out.printf("StoreFidelityTest STORE 0 at dt=%s: J %d, x_3/x_4 at the end of input 4 = %.6f%n", dt, f.bow(),
                              (double) f.x(3, 4) / f.x(4, 4));
        }
        assertEquals(4, r.bow(), "STORE 0 bow position at A 0.3, input duration 0.75");
    }
}
