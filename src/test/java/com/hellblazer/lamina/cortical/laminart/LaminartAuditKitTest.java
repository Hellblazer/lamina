// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartData.Kernel;
import com.hellblazer.lamina.cortical.layer.Layer;
import com.hellblazer.lamina.cortical.module.CorticalModule;
import com.hellblazer.lamina.cortical.pathway.WeightedSum;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Audit of the production LAMINART port ({@link LaminartCircuit}) against the FP64 copy ({@link LaminartEquations}):
 * the checks the expression tests do not make. The expression tests compare kit and copy one step and along a
 * trajectory from a random state; these ask where the two could agree with each other and still share an error, or
 * differ only off the compared path.
 *
 * <ul>
 * <li>Mirror equivariance: with every kernel mirror-symmetric, the kit run on an image and on its mirror images (top to
 * bottom, left to right, both) must give mirrored states. A one-cell shift, a transpose or an asymmetric index anywhere
 * in the kit (lattice rows, ping-pong, projections, batch stride) breaks it by far more than rounding. The copy is run
 * the same way for comparison.
 * <li>W orientation: a single unit of m gives sum W+ m at target t equal to the kernel element at (source - target +
 * centre), a correlation, in both the kit and the copy.
 * <li>Boundary: both pad with zeros; the copy's reflecting switch has no kit counterpart.
 * <li>Slab writers and stage order: each state value has one writer per step (layers, or the chain for C), the
 * equilibrium order is x_V2, x_V1, y_V2, y_V1, and phase A' recomputes only the two sums W+ m.
 * <li>Non-finite values: the kit and the copy propagate a NaN differently.
 * </ul>
 */
class LaminartAuditKitTest {

    static final int K = 2;
    static final float DT = .1f;

    // ---------------------------------------------------------------- kernels

    /** Kernel {@code k} mirrored top to bottom (rows reversed). */
    static Kernel flipRows(Kernel k) {
        int n = k.n();
        var out = new double[n * n];
        for (int a = 0; a < n; a++) for (int b = 0; b < n; b++) out[(n - 1 - a) * n + b] = k.at(a, b);
        return new Kernel(n, out);
    }

    /** Kernel {@code k} mirrored left to right (columns reversed). */
    static Kernel flipCols(Kernel k) {
        int n = k.n();
        var out = new double[n * n];
        for (int a = 0; a < n; a++) for (int b = 0; b < n; b++) out[a * n + (n - 1 - b)] = k.at(a, b);
        return new Kernel(n, out);
    }

    /** Largest |k - its top-to-bottom mirror| and |k - its left-to-right mirror|. */
    static double[] asymmetry(Kernel k) {
        Kernel ud = flipRows(k), lr = flipCols(k);
        double a = 0, b = 0;
        for (int i = 0; i < k.w().length; i++) {
            a = Math.max(a, Math.abs(k.w()[i] - ud.w()[i]));
            b = Math.max(b, Math.abs(k.w()[i] - lr.w()[i]));
        }
        return new double[] {a, b};
    }

    /** The four oriented W kernels as the copy builds them, [r][k], with {@code each} applied to the two printed ones. */
    static Kernel[][] wSet(String base, Bin bin, java.util.function.UnaryOperator<Kernel> each) {
        Kernel r1k1 = each.apply(LaminartData.kernel(base + "-r1-k1", bin));
        Kernel r2k1 = each.apply(LaminartData.kernel(base + "-r2-k1", bin));
        Kernel[][] out = new Kernel[K][K];
        out[0][0] = r1k1;
        out[1][0] = r2k1;
        out[1][1] = r1k1.rot90();
        out[0][1] = r2k1.rot90();
        return out;
    }

    static LaminartKernels kit(Kernel[][] wp, Kernel[][] wm, Kernel[] h) {
        return new LaminartKernels(wp[0][0].n() / 2, (r, k, dr, dc) -> LaminartV1ExpressionTest.at(wp[r][k], dr, dc),
                                   (r, k, dr, dc) -> LaminartV1ExpressionTest.at(wm[r][k], dr, dc), h[0].n() / 2,
                                   (r, k, dr, dc) -> LaminartV1ExpressionTest.at(h[k], dr, dc));
    }

    static Kernel[] hSet(boolean v2) {
        String h = v2 ? "h-v2" : "h-v1";
        return new Kernel[] {LaminartData.kernel(h + "-r1-k1", Bin.CENTRE), LaminartData.kernel(h + "-r2-k2", Bin.CENTRE)};
    }

    /** One area's kit kernels at CENTRE: W printed, or symmetrised as the copy's switch does. */
    static LaminartKernels kernels(boolean v2, boolean symmetrisedW) {
        java.util.function.UnaryOperator<Kernel> each = symmetrisedW ? LaminartEquations::symmetrised : k -> k;
        return kit(wSet("w-plus", Bin.CENTRE, each), wSet("w-minus", Bin.CENTRE, each), hSet(v2));
    }

    // ---------------------------------------------------------------- the kernel data the symmetry tests rest on

    /**
     * The facts the mirror tests rest on, at CENTRE: both areas' H kernels equal their mirror images exactly, so a
     * symmetric-kernel run needs only W symmetrised (as the copy's switch does); the printed W kernels are not
     * mirror-symmetric (one grey level, RDR-097 research-4). The horizontal plane's W+ (the quarter turn of the vertical
     * one) is asymmetric top to bottom by the vertical one's left-right asymmetry.
     */
    @Test
    void hKernelsAreMirrorSymmetricAndWKernelsAreNot() {
        for (boolean v2 : new boolean[] {false, true}) {
            for (Kernel h : hSet(v2)) {
                double[] a = asymmetry(h);
                assertEquals(0, a[0], 0, "H top-bottom, v2 " + v2);
                assertEquals(0, a[1], 0, "H left-right, v2 " + v2);
            }
        }
        Kernel[][] wp = wSet("w-plus", Bin.CENTRE, k -> k);
        double[] vertical = asymmetry(wp[0][0]), horizontal = asymmetry(wp[1][1]);
        System.out.printf("W+ r1k1 (vertical) asymmetry: top-bottom %.3e, left-right %.3e%n", vertical[0], vertical[1]);
        System.out.printf("W+ r2k2 (horizontal, rot90) asymmetry: top-bottom %.3e, left-right %.3e%n", horizontal[0], horizontal[1]);
        assertTrue(vertical[0] > 0 || vertical[1] > 0, "printed W+ is not mirror-symmetric");
        assertEquals(vertical[1], horizontal[0], 0, "the quarter turn carries left-right asymmetry to top-bottom");
        assertEquals(vertical[0], horizontal[1], 0, "and top-bottom to left-right");
        for (Kernel[] row : wSet("w-plus", Bin.CENTRE, LaminartEquations::symmetrised)) {
            for (Kernel k : row) {
                double[] a = asymmetry(k);
                assertEquals(0, a[0] + a[1], 0, "symmetrised W is exactly mirror-symmetric, rotated or not");
            }
        }
    }

    // ---------------------------------------------------------------- mirror equivariance

    static final int MR = 12, MC = 21; // engineering: non-square, wider than W (13) and H (17)
    static final float AR = 3f, AC = 4f, PEAK = .2f; // engineering: attention off every axis of symmetry
    static final int STEPS = 2000; // engineering: t = 200, z (delta .0125) well past its first rise

    /** Image mirrored: {@code ud} top to bottom, {@code lr} left to right. */
    static double[] mirror(double[] im, int rows, int cols, boolean ud, boolean lr) {
        double[] out = new double[im.length];
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) {
            out[(ud ? rows - 1 - r : r) * cols + (lr ? cols - 1 - c : c)] = im[r * cols + c];
        }
        return out;
    }

    /** A cell index of a variable with {@code planes} planes, mirrored, then shifted {@code shift} rows (clipped). */
    static int mirrorCell(int i, int rows, int cols, boolean ud, boolean lr, int shift) {
        int n = rows * cols, k = i / n, r = (i % n) / cols, c = i % cols;
        int r2 = Math.min(rows - 1, Math.max(0, (ud ? rows - 1 - r : r) + shift)), c2 = lr ? cols - 1 - c : c;
        return k * n + r2 * cols + c2;
    }

    /** One member's state of both areas, by variable: V1 v+, v-, m, z, s, x, y, C, then V2 m, z, s, x, y. */
    static float[][] kitState(LaminartCircuit circ, LaminartLattice lat, int b) {
        int batch = circ.batch(), n = lat.planeCells(), nk = lat.cells();
        int[] o1 = circ.stateOffsets(), o2 = circ.v2StateOffsets();
        float[][] out = new float[o1.length + o2.length][];
        for (int v = 0; v < o1.length; v++) {
            int cells = v < 2 ? n : nk;
            out[v] = new float[cells];
            for (int i = 0; i < cells; i++) out[v][i] = circ.v1().state()[(o1[v] + i) * batch + b];
        }
        for (int v = 0; v < o2.length; v++) {
            out[o1.length + v] = new float[nk];
            for (int i = 0; i < nk; i++) out[o1.length + v][i] = circ.v2().state()[(o2[v] + i) * batch + b];
        }
        return out;
    }

    /** Largest |b - mirror(a)| over every variable, and the largest |a| (the scale). */
    static double[] residual(float[][] a, float[][] b, boolean ud, boolean lr, int shift) {
        double mx = 0, scale = 0;
        for (int v = 0; v < a.length; v++) {
            for (int i = 0; i < a[v].length; i++) {
                int j = mirrorCell(i, MR, MC, ud, lr, shift);
                mx = Math.max(mx, Math.abs(b[v][j] - a[v][i]));
                scale = Math.max(scale, Math.abs(a[v][i]));
            }
        }
        return new double[] {mx, scale};
    }

    /** The kit, V1 and V2, batch 4: the image and its three mirror images, attention mirrored with it. */
    static LaminartCircuit mirrorRun(boolean symmetrisedW) {
        var lat = new LaminartLattice(MR, MC, K);
        var circ = new LaminartCircuit(lat, 4, kernels(false, symmetrisedW), kernels(true, symmetrisedW));
        double[] im = LaminartV1ExpressionTest.image(11, MR * MC);
        for (int b = 0; b < 4; b++) {
            boolean ud = (b & 1) != 0, lr = (b & 2) != 0;
            circ.stimulus(LaminartV1ExpressionTest.f(mirror(im, MR, MC, ud, lr)), b, PEAK, ud ? MR - 1 - AR : AR,
                          lr ? MC - 1 - AC : AC);
        }
        for (int s = 0; s < STEPS; s++) circ.step(DT);
        return circ;
    }

    /**
     * With every kernel mirror-symmetric the kit is equivariant under both mirrors and their product, to FP32 rounding,
     * in every state variable of both areas. A one-row shift of the comparison is seen at once, so a shift or a
     * transpose in the kit could not pass. With the printed W kernels the top-bottom residual is the kernels' asymmetry,
     * far above rounding: the measure is not vacuous.
     */
    @Test
    void kitIsMirrorEquivariantWithSymmetricKernels() {
        var lat = new LaminartLattice(MR, MC, K);
        var sym = mirrorRun(true);
        float[][] base = kitState(sym, lat, 0);
        double worst = 0, scale = 0;
        for (int b = 1; b < 4; b++) {
            boolean ud = (b & 1) != 0, lr = (b & 2) != 0;
            double[] r = residual(base, kitState(sym, lat, b), ud, lr, 0);
            System.out.printf("kit, symmetrised W, member %d (ud %b, lr %b): max |mirror residual| %.3e, state scale %.3e%n",
                              b, ud, lr, r[0], r[1]);
            worst = Math.max(worst, r[0]);
            scale = r[1];
        }
        double[] shifted = residual(base, kitState(sym, lat, 1), true, false, 1);
        System.out.printf("kit, symmetrised W, top-bottom compared one row shifted: %.3e%n", shifted[0]);
        var printed = mirrorRun(false);
        double[] pr = residual(kitState(printed, lat, 0), kitState(printed, lat, 1), true, false, 0);
        double[] pl = residual(kitState(printed, lat, 0), kitState(printed, lat, 2), false, true, 0);
        System.out.printf("kit, printed W: top-bottom residual %.3e, left-right residual %.3e%n", pr[0], pl[0]);

        assertTrue(scale > .1, "the run is active: state scale " + scale);
        assertTrue(worst < 1e-5, "kit equivariant to rounding: " + worst);
        assertTrue(shifted[0] > 1e3 * worst, "a one-row shift is visible: " + shifted[0]);
        assertTrue(pr[0] > 1e2 * worst, "the printed W breaks top-bottom symmetry far above rounding: " + pr[0]);
    }

    /** The copy, run the same way in FP64 with its symmetrised-W switch: equivariant to double rounding. */
    @Test
    void copyIsMirrorEquivariantWithSymmetricKernels() {
        double[] im = LaminartV1ExpressionTest.image(11, MR * MC);
        var opts = new LaminartEquations.Options(1, false, true);
        LaminartEquations[] eq = new LaminartEquations[2];
        for (int b = 0; b < 2; b++) {
            boolean ud = b == 1;
            eq[b] = new LaminartEquations(MR, MC, mirror(im, MR, MC, ud, false), PEAK, ud ? MR - 1 - AR : AR, AC, Bin.CENTRE,
                                          false, true, LaminartEquations.Params.PRINTED, opts);
            for (int s = 0; s < STEPS / 4; s++) eq[b].step(DT);
        }
        double[] a = eq[0].state(), c = eq[1].state();
        int n = MR * MC;
        double mx = 0, scale = 0;
        for (int i = 0; i < a.length; i++) {
            int block = i < 2 * n ? i / n : 2 + (i - 2 * n) / (n * K);
            int off = i < 2 * n ? block * n : 2 * n + (block - 2) * n * K;
            int j = off + mirrorCell(i - off, MR, MC, true, false, 0);
            mx = Math.max(mx, Math.abs(c[j] - a[i]));
            scale = Math.max(scale, Math.abs(a[i]));
        }
        System.out.printf("copy, symmetrised W, top-bottom: max |mirror residual| %.3e, state scale %.3e%n", mx, scale);
        assertTrue(scale > .1, "active");
        assertTrue(mx < 1e-12, "copy equivariant to double rounding: " + mx);
    }

    // ---------------------------------------------------------------- W orientation and boundary, by impulse

    static final int IR = 9, IC = 10; // engineering: small non-square lattice for the impulse tests

    /** Kit V1 alone with m = 1 at (plane r0, row, col) and 0 elsewhere; returns sum W+ m after phase A, [k*n + cell]. */
    static float[] kitWPlus(int r0, int row, int col) {
        var lat = new LaminartLattice(IR, IC, K);
        var circ = new LaminartCircuit(lat, 1, kernels(false, false));
        circ.stimulus(new float[IR * IC], 0, 0f, 0f, 0f);
        circ.v1().state()[circ.stateOffsets()[2] + lat.index(row, col, r0)] = 1f;
        circ.solve();
        float[] out = new float[lat.cells()];
        System.arraycopy(circ.v1().scratch(), circ.scratchOffsets()[3], out, 0, out.length);
        return out;
    }

    /** The copy's sum W+ m for the same impulse, with the reflecting switch on or off. */
    static double[] copyWPlus(int r0, int row, int col, boolean reflect) {
        var eq = new LaminartEquations(IR, IC, new double[IR * IC], 0, 0, 0, Bin.CENTRE, false, false,
                                       LaminartEquations.Params.PRINTED, new LaminartEquations.Options(1, reflect, false));
        eq.v1.m[r0 * IR * IC + row * IC + col] = 1;
        eq.loadState(eq); // rebuilds C and the equilibria, so sum W+ m, from the state just written
        return eq.v1.wPlusM.clone();
    }

    /**
     * A unit of m in the vertical plane at (4, 5): in both kit and copy, sum W+ m at target (k, r, c) is the kernel
     * [0][k] element at (source - target + centre), the copy's tap reading, to FP32 rounding of the tap. The
     * convolution reading (target - source + centre) differs, since the printed W is not point-symmetric, so the check
     * tells the two apart.
     */
    @Test
    void wOrientationIsTheSameCorrelationInKitAndCopy() {
        int r0 = 0, row = 4, col = 5, n = IR * IC;
        float[] kit = kitWPlus(r0, row, col);
        double[] copy = copyWPlus(r0, row, col, false);
        Kernel[][] wp = wSet("w-plus", Bin.CENTRE, k -> k);
        boolean convolutionDiffers = false;
        for (int k = 0; k < K; k++) for (int r = 0; r < IR; r++) for (int c = 0; c < IC; c++) {
            int t = k * n + r * IC + c;
            double corr = LaminartV1ExpressionTest.at(wp[r0][k], row - r, col - c);
            double conv = LaminartV1ExpressionTest.at(wp[r0][k], r - row, c - col);
            assertEquals((float) corr, kit[t], 0f, "kit at " + t);
            assertEquals(corr, copy[t], 0, "copy at " + t);
            if (Math.abs(corr - conv) > 1e-6) convolutionDiffers = true;
        }
        assertTrue(convolutionDiffers, "the printed W is not point-symmetric, so the orientation is tested");
    }

    /**
     * An impulse one row in from the top edge: at a target on the top row the kit and the copy (switch off) read only
     * the tap that reaches the impulse; the copy's reflecting switch adds the tap that reads it mirrored across the
     * edge. The kit has no reflecting boundary: RDR-097's reflect lever is a copy-only setting.
     */
    @Test
    void boundaryIsZeroPaddingInKitAndCopy() {
        int r0 = 1, row = 1, col = 5, n = IR * IC; // horizontal plane, row 1
        float[] kit = kitWPlus(r0, row, col);
        double[] zero = copyWPlus(r0, row, col, false), reflect = copyWPlus(r0, row, col, true);
        Kernel[][] wp = wSet("w-plus", Bin.CENTRE, k -> k);
        double moved = 0;
        // columns 2 to 6: no tap (radius 6) of these targets mirrors across a side edge onto column 5
        for (int k = 0; k < K; k++) for (int c = 2; c <= 6; c++) {
            int t = k * n + c; // target row 0
            double direct = LaminartV1ExpressionTest.at(wp[r0][k], row, col - c); // source minus target: +1 row
            double mirrored = LaminartV1ExpressionTest.at(wp[r0][k], -row, col - c); // the tap at -1, mirrored to row 1
            assertEquals((float) direct, kit[t], 0f, "kit, zero padding, at " + t);
            assertEquals(direct, zero[t], 0, "copy, zero padding, at " + t);
            assertEquals(direct + mirrored, reflect[t], 1e-15, "copy, reflecting, at " + t);
            moved = Math.max(moved, Math.abs(mirrored));
        }
        assertTrue(moved > 0, "the mirrored tap is nonzero, so the boundaries are told apart");
    }

    // ---------------------------------------------------------------- slab writers and stage order

    /**
     * Every state value of both areas is written once per step: by exactly one layer, except V1's C, which no layer
     * writes and the chain (eqs 8-12) writes. CorticalStructureTest makes the one-writer check on cARTWORD only.
     */
    @Test
    void everyLaminartStateValueHasOneWriter() {
        var lat = new LaminartLattice(IR, IC, K);
        var circ = new LaminartCircuit(lat, 1, kernels(false, false), kernels(true, false));
        int c = circ.stateOffsets()[7], nk = lat.cells();
        for (CorticalModule m : List.of(circ.v1(), circ.v2())) {
            int[] writers = new int[m.stateSize()];
            for (Layer l : m.layers()) {
                for (int i = 0; i < l.cells(); i++) writers[l.offset() + i]++;
                for (var h : l.gates()) for (int i = 0; i < l.cells(); i++) writers[h.gate() + i]++;
            }
            for (int s = 0; s < writers.length; s++) {
                boolean chain = m == circ.v1() && s >= c && s < c + nk;
                assertEquals(chain ? 0 : 1, writers[s], (m == circ.v1() ? "V1" : "V2") + " slot " + s);
            }
        }
        assertEquals(c + nk, circ.v1().stateSize(), "C is the last V1 variable");
    }

    /** The staged order is x_V2, x_V1, y_V2, y_V1, and phase A' recomputes only the two sums W+ m (eqs 18, 23). */
    @Test
    void stagedOrderAndPhaseAPrimeAreTheCopys() {
        var lat = new LaminartLattice(IR, IC, K);
        var circ = new LaminartCircuit(lat, 1, kernels(false, false), kernels(true, false));
        var e1 = circ.v1().equilibria();
        var e2 = circ.v2().equilibria();
        assertEquals(circ.stateOffsets()[5], e1[0].offset(), "V1 x");
        assertEquals(circ.stateOffsets()[6], e1[1].offset(), "V1 y");
        assertEquals(circ.v2StateOffsets()[3], e2[0].offset(), "V2 x");
        assertEquals(circ.v2StateOffsets()[4], e2[1].offset(), "V2 y");
        List<Layer> order = circ.pair().equilibriumOrder();
        assertEquals(4, order.size());
        assertSame(e2[0], order.get(0), "x_V2 first");
        assertSame(e1[0], order.get(1), "x_V1 second");
        assertSame(e2[1], order.get(2), "y_V2 third");
        assertSame(e1[1], order.get(3), "y_V1 last");
        // V1 sums: A, B (eqs 6-7), then W-, W+, H, T+, T-; V2: W-, W+, H, T+, T-
        WeightedSum[] s1 = circ.v1().sums(), s2 = circ.v2().sums();
        assertEquals(List.of(s1[3]), circ.v1().primeReductions(), "V1 phase A' is sum W+ m");
        assertEquals(List.of(s2[1]), circ.v2().primeReductions(), "V2 phase A' is sum W+ m");
        assertEquals(circ.scratchOffsets()[3], s1[3].out(), "the V1 sum is the one at the W+ m offset");
        assertEquals(circ.v2ScratchOffsets()[1], s2[1].out(), "and V2's");
    }

    // ---------------------------------------------------------------- non-finite values

    /**
     * A NaN in V1 z at the corner cell (plane 0, row 0, column 0). The kit under surefire (rateCheck on, pom.xml) throws
     * at the first non-finite Euler step, naming that cell. With rateCheck off (any run outside surefire) the ungated
     * rate's factor {@code 1 + 0 * z(corner)} (RateGate.none reads the layer's own first cell) would be NaN for every cell
     * of the population; that path cannot be shown here, as the flag is a static final set by the pom. The copy runs
     * on, with the NaN held to the one cell: its rectifier {@code pos} maps NaN to 0, so F(NaN) = 0 and nothing reads
     * it. Divergence diagnostics read on one do not carry to the other.
     */
    @Test
    void aNaNIsCaughtByTheKitAndConfinedToOneCellByTheCopy() {
        int rows = 12, cols = 51, n = rows * cols; // the Fig 4 lattice
        var lat = new LaminartLattice(rows, cols, K);
        var circ = new LaminartCircuit(lat, 1, kernels(false, false));
        double[] im = LaminartV1ExpressionTest.image(5, n);
        circ.stimulus(LaminartV1ExpressionTest.f(im), 0, 0f, 0f, 0f);
        var eq = new LaminartEquations(rows, cols, im, 0, 0, 0, Bin.CENTRE, false, false);
        for (int s = 0; s < 20; s++) {
            circ.step(DT);
            eq.step(DT);
        }
        int z = circ.stateOffsets()[3];
        circ.v1().state()[z] = Float.NaN;
        eq.v1.z[0] = Double.NaN;
        var thrown = org.junit.jupiter.api.Assertions.assertThrows(IllegalStateException.class, () -> circ.step(DT));
        assertTrue(thrown.getMessage().contains("offset " + z + " cell 0 "), thrown.getMessage());
        for (int s = 0; s < 50; s++) eq.step(DT);
        int nanCells = 0;
        for (double[] arr : new double[][] {eq.v1.m, eq.v1.z, eq.v1.s, eq.v1.x, eq.v1.y, eq.vPlus, eq.vMinus}) {
            for (double v : arr) if (Double.isNaN(v)) nanCells++;
        }
        assertEquals(1, nanCells, "copy: after 50 steps the NaN is still the one z cell");
        assertTrue(Double.isNaN(eq.maxDxDt), "the copy's rate trace does report it");
    }

    /** Batch members of the mirror run are independent: member 0 equals the same image run alone, bit for bit. */
    @Test
    void mirrorRunMembersAreIndependent() {
        var lat = new LaminartLattice(MR, MC, K);
        var alone = new LaminartCircuit(lat, 1, kernels(false, true), kernels(true, true));
        var batch = new LaminartCircuit(lat, 2, kernels(false, true), kernels(true, true));
        double[] im = LaminartV1ExpressionTest.image(11, MR * MC);
        alone.stimulus(LaminartV1ExpressionTest.f(im), 0, PEAK, AR, AC);
        batch.stimulus(LaminartV1ExpressionTest.f(im), 0, PEAK, AR, AC);
        batch.stimulus(LaminartV1ExpressionTest.f(mirror(im, MR, MC, true, true)), 1, PEAK, MR - 1 - AR, MC - 1 - AC);
        for (int s = 0; s < 200; s++) {
            alone.step(DT);
            batch.step(DT);
        }
        float[][] a = kitState(alone, lat, 0), b = kitState(batch, lat, 0);
        for (int v = 0; v < a.length; v++) {
            for (int i = 0; i < a[v].length; i++) assertEquals(a[v][i], b[v][i], 0f, "var " + v + " cell " + i);
        }
    }
}
