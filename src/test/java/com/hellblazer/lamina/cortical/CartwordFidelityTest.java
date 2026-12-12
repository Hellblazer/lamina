// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical;

import com.hellblazer.lamina.cortical.cartword.CartwordCircuit;
import com.hellblazer.lamina.cortical.cartword.CartwordProtocol;
import com.hellblazer.lamina.cortical.cartword.GateParams;
import com.hellblazer.lamina.cortical.cartword.LowerParams;
import com.hellblazer.lamina.cortical.cartword.UpperParams;
import com.hellblazer.lamina.dynamics.fidelity.OdeFidelityChecker;
import com.hellblazer.lamina.dynamics.fidelity.OdeFidelityChecker.Sample;
import com.hellblazer.lamina.dynamics.fidelity.OdeFidelityChecker.Subject;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-093 Phase 1: the production circuit's step against the analytic RHS of eqs 4-20 at 1e-3, over seeded
 * random states (thresholds on both sides, negative chunk activity, partly depleted gates) and states the
 * circuit reaches under Figs 3 and 6, at reading A (OR-8 self term {@code |J| f2([C]+) Z^L}, OR-18
 * Z^L depleted by {@code [C - gamma_L]+}) and, against its own equations, at the printed alternatives; and
 * deliberately wrong terms the check must catch.
 */
class CartwordFidelityTest {

    /**
     * Checker step. The production step is one explicit Euler map, exact at any dt; 0.1 rather than the
     * checker's 0.05 because gates sit just below 1, where one FP32 ulp (5.96e-8) of the stored state over
     * dt = 0.05 is 1.19e-6, above the 1e-6 absolute floor. At 0.1 that storage rounding is 6e-7.
     */
    static final float DT = 0.1f;

    static Subject subject(CartwordCircuit c) {
        return new Subject() {
            @Override public int stateSize() { return CartwordCircuit.MEMBER_STATE; }
            @Override public void load(float[] state) { c.load(0, state); }
            @Override public void step(float[] input, float dt) {
                System.arraycopy(input, 0, c.input(), 0, input.length);
                c.step(dt);
            }
            @Override public void read(float[] out) { c.read(0, out); }
        };
    }

    static int[] activitySlots() {
        int[] v = {CartwordEquations.F, CartwordEquations.E, CartwordEquations.CI, CartwordEquations.Y,
                   CartwordEquations.X};
        int[] out = new int[v.length * 5 + 7];
        int n = 0;
        for (int base : v) for (int i = 0; i < 5; i++) out[n++] = base + i;
        for (int j = 0; j < 7; j++) out[n++] = CartwordEquations.CL + j;
        return out;
    }

    static List<Sample> samples() {
        List<Sample> out = new ArrayList<>();
        Random r = new Random(93);
        int[] slots = activitySlots();
        for (int k = 0; k < 32; k++) {
            float[] s = new float[CartwordEquations.SIZE];
            for (int i = 0; i < 30; i++) s[i] = 0.05f + 0.85f * r.nextFloat(); // F, E, C^I
            for (int i = 15; i < 30; i++) s[i] = 0.2f + 0.8f * r.nextFloat(); // lower gates
            for (int i = 30; i < 40; i++) s[i] = 0.05f + 0.85f * r.nextFloat(); // Y, X
            for (int i = 40; i < 55; i++) s[i] = 0.2f + 0.8f * r.nextFloat(); // upper item gates
            for (int j = 0; j < 7; j++) s[55 + j] = -0.5f + 1.4f * r.nextFloat(); // C^L
            for (int j = 0; j < 7; j++) s[62 + j] = 0.2f + 0.8f * r.nextFloat(); // Z^L
            float[] in = new float[5];
            for (int i = 0; i < 5; i++) in[i] = r.nextBoolean() ? 0.1f * r.nextFloat() : 0f;
            out.add(new Sample("random-" + k, s, in, slots));
        }
        // Fig 5 holds the only reached states with Y_i = 0 under nonzero top-down td_i (item 2), where H(Y) bites
        // G closed (every C^L <= gamma_L, some in (0, gamma_L]) while Y_i > gamma_Y: where eq 4's H(G) bites
        for (int k = 0; k < 8; k++) {
            float[] s = new float[CartwordEquations.SIZE];
            for (int i = 0; i < 30; i++) s[i] = 0.05f + 0.85f * r.nextFloat();
            for (int i = 15; i < 30; i++) s[i] = 0.2f + 0.8f * r.nextFloat();
            for (int i = 30; i < 35; i++) s[i] = 0.55f + 0.4f * r.nextFloat(); // Y above gamma_Y
            for (int i = 35; i < 40; i++) s[i] = 0.05f + 0.85f * r.nextFloat();
            for (int i = 40; i < 55; i++) s[i] = 0.2f + 0.8f * r.nextFloat();
            for (int j = 0; j < 7; j++) s[55 + j] = (j % 2 == 0) ? 0.01f + 0.18f * r.nextFloat() : -0.5f + 0.5f * r.nextFloat();
            for (int j = 0; j < 7; j++) s[62 + j] = 0.2f + 0.8f * r.nextFloat();
            out.add(new Sample("g-closed-" + k, s, new float[5], slots));
        }
        CartwordProtocol[][] protos = {{CartwordProbeTest.protocol("3")}, {CartwordProbeTest.protocol("5")}, {CartwordProbeTest.protocol("6")}};
        String[] names = {"fig3", "fig5", "fig6"};
        for (int p = 0; p < protos.length; p++) {
            CartwordCircuit c = CartwordRuns.readingA(1);
            float at = 0;
            for (float t : new float[] {30, 75, 120, 200, 300, 600}) {
                CartwordRuns.run(c, protos[p], at, t);
                at = t;
                float[] s = new float[CartwordCircuit.MEMBER_STATE];
                c.read(0, s);
                float[] in = new float[5];
                protos[p][0].write(t, in, 0, 1);
                out.add(new Sample(names[p] + "@" + (int) t, s, in, slots));
            }
        }
        return out;
    }

    @Test
    void everyComponentMatchesTheEquations() {
        var report = OdeFidelityChecker.check(subject(CartwordRuns.readingA(1)), new CartwordEquations(), samples(), DT);
        assertTrue(report.passed(), report.summary());
        assertEquals(CartwordCircuit.MEMBER_STATE * report.samples(), report.components());
    }

    @Test
    void selfInclusiveXSurroundIsCaught() {
        var report = OdeFidelityChecker.check(subject(CartwordRuns.readingA(1)),
                                              new CartwordEquations(CartwordEquations.Mutation.X_SURROUND_INCLUDES_SELF),
                                              samples(), DT);
        assertFalse(report.passed());
        assertTrue(report.violations().stream().allMatch(v -> v.component() >= CartwordEquations.X
                                                              && v.component() < CartwordEquations.X + 5),
                   report.summary());
    }

    @Test
    void primingWithoutHeavisideIsCaught() {
        var report = OdeFidelityChecker.check(subject(CartwordRuns.readingA(1)),
                                              new CartwordEquations(CartwordEquations.Mutation.Y_PRIMING_WITHOUT_H),
                                              samples(), DT);
        assertFalse(report.passed());
        assertTrue(report.violations().stream().allMatch(v -> v.component() >= CartwordEquations.Y
                                                              && v.component() < CartwordEquations.Y + 5),
                   report.summary());
    }

    /** OR-13 / Gap 2: an item never presented stays exactly 0 in every item population, at every step. */
    @Test
    void neverDrivenItemsStayExactlyZero() {
        CartwordProtocol[] protos = {CartwordProbeTest.protocol("3"), CartwordProbeTest.protocol("5")};
        int[][] silent = {{3, 4}, {1, 3, 4}};
        int[] lowerVars = {CartwordCircuit.F, CartwordCircuit.E, CartwordCircuit.CI};
        int[] upperVars = {CartwordCircuit.Y, CartwordCircuit.X};
        for (int p = 0; p < protos.length; p++) {
            CartwordCircuit c = CartwordRuns.readingA(1);
            long n = CartwordRuns.steps(protos[p], 600);
            for (long s = 0; s < n; s++) {
                protos[p].write(protos[p].ms(s), c.input(), 0, 1);
                c.step(protos[p].dt());
                for (int i : silent[p]) {
                    for (int v : lowerVars) assertEquals(0f, c.lowerAt(v + i, 0), "fig " + p + " step " + s + " item " + (i + 1));
                    for (int v : upperVars) assertEquals(0f, c.upperAt(v + i, 0), "fig " + p + " step " + s + " item " + (i + 1));
                }
            }
        }
    }

    @Test
    void ungatedTopDownIsCaught() {
        for (var m : new CartwordEquations.Mutation[] {CartwordEquations.Mutation.G_ALWAYS_OPEN,
                                                        CartwordEquations.Mutation.G_THRESHOLD_ZERO}) {
            var report = OdeFidelityChecker.check(subject(CartwordRuns.readingA(1)), new CartwordEquations(m), samples(), DT);
            assertFalse(report.passed(), m.toString());
            assertTrue(report.violations().stream().allMatch(v -> v.component() >= CartwordEquations.F
                                                                  && v.component() < CartwordEquations.F + 5),
                       m + ": " + report.summary());
        }
    }

    @Test
    void unrectifiedChunkSelfSignalIsCaught() {
        var report = OdeFidelityChecker.check(subject(CartwordRuns.readingA(1)),
                                              new CartwordEquations(CartwordEquations.Mutation.CL_SELF_UNRECTIFIED),
                                              samples(), DT);
        assertFalse(report.passed());
        assertTrue(report.violations().stream().allMatch(v -> v.component() >= CartwordEquations.CL
                                                              && v.component() < CartwordEquations.CL + 7),
                   report.summary());
    }

    /** The printed alternatives of OR-8 and OR-18 are still selectable, and match their own equations. */
    @Test
    void printedReadingsMatchTheirEquations() {
        CartwordCircuit printed = new CartwordCircuit(1, LowerParams.published(), UpperParams.printed(),
                                                      GateParams.published());
        var report = OdeFidelityChecker.check(subject(printed), CartwordEquations.printed(), samples(), DT);
        assertTrue(report.passed(), report.summary());
        // and they differ from reading A: the printed circuit against A's equations is caught, in C^L and Z^L only
        var wrong = OdeFidelityChecker.check(subject(new CartwordCircuit(1, LowerParams.published(), UpperParams.printed(),
                                                                         GateParams.published())),
                                             new CartwordEquations(), samples(), DT);
        assertFalse(wrong.passed());
        assertTrue(wrong.violations().stream().allMatch(v -> v.component() >= CartwordEquations.CL), wrong.summary());
    }

    /** OR-8: the printed self term f2([C Z]+) in place of A's |J| f2([C]+) Z is caught, in C^L only. */
    @Test
    void transmitterInsideTheSelfSignalIsCaught() {
        var report = OdeFidelityChecker.check(subject(CartwordRuns.readingA(1)),
                                              new CartwordEquations(CartwordEquations.Mutation.SELF_GATE_INSIDE),
                                              samples(), DT);
        assertFalse(report.passed());
        assertTrue(report.violations().stream().allMatch(v -> v.component() >= CartwordEquations.CL
                                                              && v.component() < CartwordEquations.CL + 7),
                   report.summary());
    }

    /** OR-18: Z^L depleted by the raw C^L, or by [C]+ with no threshold, is caught, in Z^L only. */
    @Test
    void unthresholdedChunkGateDriveIsCaught() {
        for (var m : new CartwordEquations.Mutation[] {CartwordEquations.Mutation.ZL_DRIVED_BY_RAW_C,
                                                        CartwordEquations.Mutation.ZL_THRESHOLD_ZERO}) {
            var report = OdeFidelityChecker.check(subject(CartwordRuns.readingA(1)), new CartwordEquations(m), samples(), DT);
            assertFalse(report.passed(), m.toString());
            assertTrue(report.violations().stream().allMatch(v -> v.component() >= CartwordEquations.ZL),
                       m + ": " + report.summary());
        }
    }
}
