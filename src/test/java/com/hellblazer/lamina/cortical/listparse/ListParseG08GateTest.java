// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import com.hellblazer.lamina.dynamics.ListParseCircuit;
import com.hellblazer.lamina.dynamics.ListParseMaskingField;
import com.hellblazer.lamina.dynamics.ListParseWorkingMemory;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-099 Phase 0 Step 2 (lamina-fs7.2): G08's learning gate measured on G08's own start, weights frozen.
 *
 * <p>The production {@link ListParseKitCircuit} is driven over one presentation of the Fig 13 list by the A.2
 * protocol (six items, input .1 for 1 time unit, items 5 units apart, dt 5e-5, from rest, OR-1), under each
 * OR-6 reading: top-down term of eq 3 off (primary), and on with the frozen uniform M. Along the production
 * trajectory C, X and Y are read from the slabs before each step (the left-point rule) and the integrals of
 * the learning laws are accumulated in double. No learning law exists in the production class yet; the
 * integrands are computed here, each term named by equation and page.
 *
 * <ul>
 *   <li>eq 6 p. 098: {@code dW_ki/dt = a1 f2(C_k) [(1 - W_ki) d1 X_i - W_ki h1 sum_{l != i} X_l]},
 *       a1 = d1 = 1, h1 = 2 (OR-5), the sum over every item l != i as printed (owner decision 2026-12-09; the
 *       earlier run summed over the chunk's own items, g08_gate.out). With the gate and X read from the trajectory the
 *       integrated rate over the presentation is A_ki - W B_ki, with A_ki = int f2(C_k) d1 X_i dt and
 *       B_ki = int f2(C_k) (d1 X_i + h1 sum_{l != i} X_l) dt. The presentation-averaged fixed point is
 *       W* = A / B and one presentation closes the fraction 1 - exp(-B) of the distance to it.</li>
 *   <li>eq 7: {@code f2(C) = C^3 / ((1e-5)^3 + C^3)}, applied to the rectified C. C goes negative for the
 *       suppressed chunks (to about -2e-3) and there the printed f2 is about +1, since the negative cube
 *       dominates the denominator: a raw C would open the gate on exactly the chunks that lose. [C]+ is used,
 *       the legacy field's {@code rectifyF2} default (as {@code ListParseFigure13Test.weightsUnmoved} does).</li>
 *   <li>eq 8 p. 098: {@code dM_ji/dt = a2 f2(C_j) [Y_i - M_ji]}, a2 = 1 (OR-5), top-down-on reading only.
 *       Am_ji = int f2(C_j) Y_i dt, Bm_j = int f2(C_j) dt.</li>
 * </ul>
 *
 * <p>Checkpoint 0 of the G08 check: the winner in each window m = 1..6 (the 5 units after item m), read as
 * {@code ListParseFigure13Test.winnerSequence} reads it (argmax of C at 5m - 0.1 and at 5(m-1) + 2.5). Under
 * top-down off it must be chunk m in window m (control (i)). Under top-down on it is recorded as found and
 * becomes the reference GE2 is scored against.
 *
 * <p>The RDR's prediction (discovery 2) that every presentations-to-99% count exceeds 1e5 is recorded in the
 * output and not asserted: this is an estimate and the outcome is final only after Phase 3.
 */
class ListParseG08GateTest {

    static final int N = 6; // Fig 13: six items, six prefix chunks
    static final double A1 = 1, D1 = 1, H1 = 2; // eq 6 p. 098 with OR-5: a1 = d1 = 1, h1 = 2
    static final double A2 = 1; // eq 8 p. 098, OR-5
    static final double F2_HALF = 1e-5; // eq 7 p. 098: half-point of f2
    static final double W0 = ListParseParams.INITIAL_WEIGHT; // eq 6 p. 098: W = M = .001
    static final int PRESENTATIONS = 100; // control (g): the reference change after 100 presentations
    /**
     * target/ by default so a build leaves the tracked record alone; -Drdr099.g08.out=docs/masking-field/rdr-099/g08_gate_printed.out
     * regenerates the printed-sum record. g08_gate.out is the own-items record written before the 2026-12-09 decision.
     */
    static final Path OUT = Path.of(System.getProperty("rdr099.g08.out", "target/g08_gate.out"));

    /** One run of the protocol: checkpoint-0 winners and the eq 6 / eq 8 integrals. */
    record Run(boolean topDown, int stepsPerUnit, int[] endWinner, int[] midWinner, double[][] endC, double[][] a,
               double[][] b, double[][] am, double[] bm, double peakGate) {}

    static Run drive(boolean topDown, int stepsPerUnit) {
        ListParseParams p = ListParseParams.published().withTopDown(topDown);
        ListParseDescription d = ListParseDescription.prefixes(N, p);
        ListParseProtocol proto = ListParseProtocol.serial(0, 1, 2, 3, 4, 5).withStepsPerUnit(stepsPerUnit);
        ListParseKitCircuit circuit = new ListParseKitCircuit(d, 1);
        circuit.reset(); // OR-1: from rest
        float dt = proto.dt();
        double dtD = 1.0 / stepsPerUnit; // the integral's weight; the circuit steps with the float dt
        double f2Cube = F2_HALF * F2_HALF * F2_HALF;
        double[][] a = new double[N][N], b = new double[N][N], am = new double[N][N];
        double[] bm = new double[N];
        int[] endWinner = new int[N], midWinner = new int[N];
        double[][] endC = new double[N][N];
        double peak = 0;
        long steps = proto.steps();
        double[] x = new double[N], y = new double[N];
        for (long s = 0; s < steps; s++) {
            // checkpoint 0: window m is [5(m-1), 5m]; read at 5m - 0.1 and 5(m-1) + 2.5 (winnerSequence)
            for (int m = 1; m <= N; m++) {
                if (s == (long) (5 * m) * stepsPerUnit - stepsPerUnit / 10) {
                    endWinner[m - 1] = argmaxC(circuit);
                    for (int j = 0; j < N; j++) endC[m - 1][j] = circuit.c(j, 0);
                }
                if (s == (long) (5 * (m - 1)) * stepsPerUnit + stepsPerUnit * 5 / 2) {
                    midWinner[m - 1] = argmaxC(circuit);
                }
            }
            for (int i = 0; i < N; i++) {
                x[i] = circuit.x(i, 0);
                y[i] = circuit.y(i, 0);
            }
            for (int j = 0; j < N; j++) {
                double cj = Math.max(circuit.c(j, 0), 0); // [C]+: eq 7 on the rectified C
                double c3 = cj * cj * cj;
                double g = c3 / (f2Cube + c3); // eq 7 p. 098
                peak = Math.max(peak, g);
                accumulate(g, x, d.chunks()[j], a[j], b[j], dtD);
                bm[j] += g * dtD; // eq 8: coefficient of M
                for (int i = 0; i < N; i++) am[j][i] += g * y[i] * dtD; // eq 8: gated Y_i
            }
            proto.write(s, circuit.input(), N, 0, 1);
            circuit.step(dt);
        }
        return new Run(topDown, stepsPerUnit, endWinner, midWinner, endC, a, b, am, bm, peak);
    }

    /**
     * One step of the eq 6 integrals for one chunk: with gate g and item activities x (every item), adds g d1 x_i dt
     * to A_i and g (d1 x_i + h1 sum_{l != i} x_l) dt to B_i for the chunk's members i, the sum over every item l != i
     * as printed, so that dW_i/dt integrates to A_i - W B_i.
     */
    static void accumulate(double g, double[] x, int[] members, double[] a, double[] b, double dtD) {
        double sum = 0;
        for (double xl : x) sum += xl;
        for (int i : members) {
            a[i] += g * D1 * x[i] * dtD; // eq 6: gated increase, (1 - W) d1 X_i
            b[i] += g * (D1 * x[i] + H1 * (sum - x[i])) * dtD; // eq 6: coefficient of W
        }
    }

    static int argmaxC(ListParseKitCircuit c) {
        int best = 0;
        for (int j = 1; j < N; j++) if (c.c(j, 0) > c.c(best, 0)) best = j;
        return best;
    }

    /** Exact first-order closure after n presentations, (W* - W0)(1 - exp(-n B)); a1 and a2 are 1. */
    static double change(double wStar, double bRate, int n) {
        return (wStar - W0) * (1 - Math.exp(-n * bRate));
    }

    static String report(Run r, Run half) {
        StringBuilder sb = new StringBuilder();
        Formatter f = new Formatter(sb);
        String reading = r.topDown ? "top-down ON (eq 3 top-down term live with frozen uniform M; OR-6 second reading)"
                                   : "top-down OFF (OR-6 primary reading)";
        f.line("== reading: %s", reading);
        f.line("   dt %.3e (%d steps per time unit), one presentation of the Fig 13 list, A.2 protocol, from rest",
               1.0 / r.stepsPerUnit, r.stepsPerUnit);
        f.line("   peak gate f2([C]+) over the presentation: %.3e (half-point of f2 is %.0e)", r.peakGate, F2_HALF);
        f.line("-- checkpoint 0: window winners (chunk number, 1-based)");
        StringBuilder end = new StringBuilder(), mid = new StringBuilder();
        for (int m = 0; m < N; m++) {
            end.append(' ').append(r.endWinner[m] + 1);
            mid.append(' ').append(r.midWinner[m] + 1);
        }
        f.line("   window m = 1..6, argmax C at 5m-0.1:        %s", end);
        f.line("   window m = 1..6, argmax C at 5(m-1)+2.5:    %s", mid);
        for (int m = 0; m < N; m++) {
            StringBuilder c = new StringBuilder();
            for (int j = 0; j < N; j++) c.append(String.format(Locale.ROOT, " %10.3f", r.endC[m][j] * 1e7));
            f.line("   C x1e-7 at 5m-0.1, m=%d |%s", m + 1, c);
        }
        f.line("-- eq 6 p. 098, chunk k = 2..6 (a1 = d1 = 1, h1 = 2, gate f2 eq 7): per chunk, items i in the chunk");
        f.line("   reduction over i: min and max of each figure; 'presentations to 99%%' is ln(100)/B, worst = max over i");
        f.line("   100-presentation change DW = (W* - W0)(1 - exp(-100 B)), W0 = %.3f; first-order 100(A - W0 B) alongside",
               W0);
        for (int j = 1; j < N; j++) {
            int[] members = chunkOf(j);
            double wMin = 1e300, wMax = -1e300, bMin = 1e300, bMax = -1e300, dMin = 1e300, dMax = -1e300;
            double fMin = 1e300, fMax = -1e300;
            for (int i : members) {
                double bi = r.b[j][i], ai = r.a[j][i], ws = ai / bi;
                double dw = change(ws, bi, PRESENTATIONS);
                wMin = Math.min(wMin, ws);
                wMax = Math.max(wMax, ws);
                bMin = Math.min(bMin, bi);
                bMax = Math.max(bMax, bi);
                dMin = Math.min(dMin, dw);
                dMax = Math.max(dMax, dw);
                fMin = Math.min(fMin, PRESENTATIONS * (ai - W0 * bi));
                fMax = Math.max(fMax, PRESENTATIONS * (ai - W0 * bi));
            }
            f.line("   k=%d  W*: %.6f..%.6f   rate B (1 - exp(-B) closed per presentation ~ B): %.4e..%.4e",
                   j + 1, wMin, wMax, bMin, bMax);
            f.line("        presentations to 99%%: %.4e (best, item with largest B) .. %.4e (worst)",
                   Math.log(100) / bMax, Math.log(100) / bMin);
            f.line("        DW after %d presentations: %.4e..%.4e (exact closure)  %.4e..%.4e (first order)",
                   PRESENTATIONS, dMin, dMax, fMin, fMax);
        }
        f.line("   per item (k, i, A, B, W*, presentations to 99%%, DW100 exact, DW100 first order):");
        for (int j = 1; j < N; j++) {
            for (int i : chunkOf(j)) {
                double ai = r.a[j][i], bi = r.b[j][i], ws = ai / bi;
                f.line("     k=%d i=%d  A %.6e  B %.6e  W* %.6f  n99 %.6e  DW100 %.6e  DW100(1st) %.6e",
                       j + 1, i + 1, ai, bi, ws, Math.log(100) / bi, change(ws, bi, PRESENTATIONS),
                       PRESENTATIONS * (ai - W0 * bi));
            }
        }
        if (r.topDown) {
            f.line("-- eq 8 p. 098, chunk j = 1..6, items i = 1..6 (M is a full block; a2 = 1, OR-5)");
            f.line("   Bm_j = int f2(C_j) dt; M*_ji = Am_ji / Bm_j; n99 = ln(100)/Bm_j; DM100 = (M* - M0)(1 - exp(-100 Bm))");
            for (int j = 0; j < N; j++) {
                double bmj = r.bm[j];
                f.line("   j=%d  Bm %.6e  n99 %.6e", j + 1, bmj, Math.log(100) / bmj);
                for (int i = 0; i < N; i++) {
                    double ms = r.am[j][i] / bmj;
                    f.line("     i=%d  Am %.6e  M* %.6f  DM100 %.6e%s", i + 1, r.am[j][i], ms,
                           change(ms, bmj, PRESENTATIONS), i > j ? "   (item i not a prefix member before window i)" : "");
                }
            }
        }
        if (half != null) {
            double worstB = 0, worstDw = 0;
            for (int j = 1; j < N; j++) {
                for (int i : chunkOf(j)) {
                    worstB = Math.max(worstB, rel(r.b[j][i], half.b[j][i]));
                    worstDw = Math.max(worstDw, rel(change(r.a[j][i] / r.b[j][i], r.b[j][i], PRESENTATIONS),
                                                    change(half.a[j][i] / half.b[j][i], half.b[j][i], PRESENTATIONS)));
                }
            }
            f.line("-- dt/2 check (control (h) belongs to Phase 3; recorded, not asserted): max relative difference "
                   + "of B %.3e, of DW100 %.3e (dt %.3e vs %.3e)", worstB, worstDw, 1.0 / r.stepsPerUnit,
                   1.0 / half.stepsPerUnit);
            StringBuilder hw = new StringBuilder();
            for (int m = 0; m < N; m++) hw.append(' ').append(half.endWinner[m] + 1);
            f.line("   dt/2 window winners (5m-0.1):%s", hw);
        }
        return sb.toString();
    }

    static int[] chunkOf(int j) {
        int[] m = new int[j + 1];
        for (int i = 0; i <= j; i++) m[i] = i;
        return m;
    }

    static double rel(double u, double v) { return Math.abs(u - v) / Math.max(Math.abs(v), 1e-300); }

    /** Tiny printf-to-lines helper (Locale.ROOT, newline-terminated). */
    static final class Formatter {
        private final StringBuilder sb;
        Formatter(StringBuilder sb) { this.sb = sb; }
        void line(String fmt, Object... args) { sb.append(String.format(Locale.ROOT, fmt, args)).append('\n'); }
    }

    @Test
    void g08GateOnItsOwnStart() throws IOException {
        Run off = drive(false, ListParseProtocol.STEPS_PER_UNIT);
        Run on = drive(true, ListParseProtocol.STEPS_PER_UNIT);
        Run offHalf = drive(false, 2 * ListParseProtocol.STEPS_PER_UNIT);
        Run onHalf = drive(true, 2 * ListParseProtocol.STEPS_PER_UNIT);

        StringBuilder sb = new StringBuilder();
        sb.append("RDR-099 Phase 0 Step 2 (lamina-fs7.2, rerun lamina-fs7.7): G08 eq 6 / eq 8 learning gate on G08's own start, weights frozen\n");
        sb.append("Production class ListParseKitCircuit, Fig 13 field (prefix chunks), W = M = .001 frozen, batch 1,\n");
        sb.append("A.2 protocol (items 1 time unit at .1, 5 apart), left-point rule, integrals in double.\n");
        sb.append("Eq 6 sum: over every item l != i, as printed (owner decision 2026-12-09); g08_gate.out is the own-items sum.\n");
        sb.append("f2 = [C]+^3 / ((1e-5)^3 + [C]+^3) (eq 7, rectified C). The RDR prediction that every n99 exceeds 1e5\n");
        sb.append("(discovery 2) is recorded here, not asserted. Outcome final only after Phase 3.\n\n");
        sb.append(report(off, offHalf)).append('\n').append(report(on, onHalf));
        Files.createDirectories(OUT.getParent());
        Files.writeString(OUT, sb.toString(), StandardCharsets.UTF_8);
        System.out.println(sb);

        // control (i) / checkpoint 0, top-down off: chunk m is the winner of window m, at the end and the middle
        for (int m = 1; m <= N; m++) {
            assertEquals(m - 1, off.endWinner[m - 1], "top-down off, end of window " + m);
            assertEquals(m - 1, off.midWinner[m - 1], "top-down off, middle of window " + m);
        }
        // the integrals are live (non-vacuous), and W* is a weight between 0 and 1
        int examined = 0;
        for (Run r : new Run[] {off, on}) {
            assertTrue(r.peakGate > 0, "gate open somewhere");
            for (int j = 1; j < N; j++) {
                for (int i : chunkOf(j)) {
                    assertTrue(r.a[j][i] > 0, "A " + r.topDown + " k=" + (j + 1) + " i=" + (i + 1));
                    assertTrue(r.b[j][i] > 0, "B " + r.topDown + " k=" + (j + 1) + " i=" + (i + 1));
                    double ws = r.a[j][i] / r.b[j][i];
                    assertTrue(ws > 0 && ws < 1, "W* " + ws);
                    examined++;
                }
            }
        }
        assertEquals(2 * (2 + 3 + 4 + 5 + 6), examined);
        // eq 8 under top-down on: the gate integral is positive for every chunk, and Am is positive at every item:
        // a prefix member i <= j has Y_i > 0 while chunk j's gate is open, and a non-member's Y_i is small but
        // positive (the data show all 36 entries positive)
        for (int j = 0; j < N; j++) {
            assertTrue(on.bm[j] > 0, "Bm j=" + (j + 1));
            for (int i = 0; i < N; i++) assertTrue(on.am[j][i] > 0, "Am j=" + (j + 1) + " i=" + (i + 1));
        }
        // the top-down reading is live: A differs from the top-down-off A in at least one item (measured up to 2.1e-4
        // relative; the assert needs 1e-6, far above double round-off and below the measured difference)
        double maxDiff = 0;
        for (int j = 0; j < N; j++) {
            for (int i : chunkOf(j)) maxDiff = Math.max(maxDiff, rel(on.a[j][i], off.a[j][i]));
        }
        assertTrue(maxDiff > 1e-6, "top-down on and off give the same A: " + maxDiff);
    }

    /**
     * Eq 6's integrand on a pinned input: constant X and constant gate, so the integrals are exact and the
     * presentation-averaged fixed point is eq 6's own fixed point d1 X_i / (d1 X_i + h1 sum_{l != i} X_l), the sum over
     * every item including one outside the chunk (item 3, X = .15). A wrong coefficient (h1, the sum's range, d1, the
     * gate) moves it by tens of percent.
     */
    @Test
    void eq6IntegrandAgainstItsFixedPoint() {
        double[] x = {.3, .2, .1, .15, 0, 0};
        int[] members = {0, 1, 2};
        double g = .7, dtD = 1e-3;
        int steps = 2000; // T = 2
        double[] a = new double[N], b = new double[N];
        for (int s = 0; s < steps; s++) accumulate(g, x, members, a, b, dtD);
        double sum = .75; // every item, the one outside the chunk included
        for (int i : members) {
            double fixedPoint = D1 * x[i] / (D1 * x[i] + H1 * (sum - x[i]));
            assertEquals(fixedPoint, a[i] / b[i], 1e-12, "W* item " + (i + 1));
            // the first-order change at W0 is T g [(1 - W0) d1 x_i - W0 h1 (sum - x_i)] = A - W0 B
            double rate = g * ((1 - W0) * D1 * x[i] - W0 * H1 * (sum - x[i]));
            assertEquals(steps * dtD * rate, a[i] - W0 * b[i], 1e-12, "first-order change item " + (i + 1));
        }
        // chunk members only: an item outside the chunk gets nothing
        assertEquals(0, a[3], 0);
        assertEquals(0, b[5], 0);
        // the own-items sum (.6) would give a different fixed point at item 0: .3 / (.3 + 2 (.3)) = 1/3, against .3 / (.3 + 2 (.45)) = .25
        assertEquals(.25, a[0] / b[0], 1e-12);
    }

    /**
     * Cross-check against the legacy double accumulation in {@code ListParseFigure13Test.weightsUnmoved} (legacy
     * {@link ListParseCircuit}, top-down off, same protocol, dt 5e-5, 30 time units): the legacy drift of W and of M
     * from .001 is the first-order change A - W0 B, Am - W0 Bm of this test, apart from the legacy's W moving by at most
     * 7e-5 during the window (which changes the W B term by under 1e-9 relative to A). The two circuits are separate
     * implementations in FP32 and the measured relative difference is 3e-6 (W) and 4e-6 (M); the tolerance is 1e-3,
     * 250 times that and far below what a wrong gate, a missing d1 X_i, a wrong window or a wrong Y term does (tens of
     * percent). The A - W0 B figure is dominated by A (W0 B is about 1e-3 of it), so the h1 coefficient is held by
     * {@link #eq6IntegrandAgainstItsFixedPoint}, not here.
     */
    @Test
    void firstOrderChangeMatchesLegacyDrift() {
        Run off = drive(false, ListParseProtocol.STEPS_PER_UNIT);
        var circ = ListParseCircuit.prefixes(N, ListParseWorkingMemory.PUBLISHED_B,
                                             ListParseMaskingField.Params.published());
        var f = circ.field();
        var in = new float[N];
        double[][] wd = new double[N][N], md = new double[N][N];
        for (var r : wd) Arrays.fill(r, W0);
        for (var r : md) Arrays.fill(r, W0);
        double dt = 5e-5f;
        for (int s = 0; s < 30 * 20_000; s++) {
            var x = circ.memory().x();
            var y = circ.memory().y();
            for (int j = 0; j < N; j++) {
                double cj = Math.max(f.c()[j], 0);
                double g = Math.pow(cj, 3) / (1e-15 + Math.pow(cj, 3));
                double sum = 0;
                for (int i = 0; i < N; i++) sum += x[i]; // eq 6's sum over every item l != i
                for (int i = 0; i <= j; i++) wd[j][i] += dt * g * ((1 - wd[j][i]) * x[i] - 2 * wd[j][i] * (sum - x[i]));
                for (int i = 0; i < N; i++) md[j][i] += dt * g * (y[i] - md[j][i]);
            }
            int k = s / (5 * 20_000);
            Arrays.fill(in, 0f);
            if (k < N && s % (5 * 20_000) < 20_000) in[k] = 0.1f;
            circ.step(in, 5e-5f);
        }
        double legacyW = 0, legacyM = 0, kitW = 0, kitM = 0;
        for (int j = 0; j < N; j++) {
            for (int i = 0; i <= j; i++) {
                legacyW = Math.max(legacyW, Math.abs(wd[j][i] - W0));
                kitW = Math.max(kitW, Math.abs(off.a[j][i] - W0 * off.b[j][i]));
            }
            for (int i = 0; i < N; i++) {
                legacyM = Math.max(legacyM, Math.abs(md[j][i] - W0));
                kitM = Math.max(kitM, Math.abs(off.am[j][i] - W0 * off.bm[j]));
            }
        }
        System.out.println(String.format(Locale.ROOT,
                "legacy double drift max|W-.001| %.4e vs kit A - W0 B %.4e (rel %.2e); max|M-.001| %.4e vs Am - W0 Bm %.4e (rel %.2e)",
                legacyW, kitW, rel(kitW, legacyW), legacyM, kitM, rel(kitM, legacyM)));
        assertTrue(legacyW > 1e-9 && legacyM > 1e-9, "the legacy drift is live");
        assertEquals(legacyW, kitW, 1e-3 * legacyW, "eq 6 first-order change against the legacy drift");
        assertEquals(legacyM, kitM, 1e-3 * legacyM, "eq 8 first-order change against the legacy drift");
    }
}
