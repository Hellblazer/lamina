// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Params;
import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import static com.hellblazer.lamina.cortical.laminart.LaminartEquations.*;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-096 Phase 1 Step 0: V2's T+ scale, eq 14's V21, eq 23's V12^4 and eq 20's lambda are parameters of the FP64 copy
 * ({@link Params}), not constants. The printed values reproduce the printed model: bit for bit against the same code
 * path in one JVM, and within a stated tolerance against the values of the code before the parameters existed
 * (pins/constant-path.txt; the tolerance and why bit patterns are not pinned are below). Each parameter changes only what it names, checked by which integrated populations differ
 * after one step from one seeded state, and which derived layers follow.
 */
class LaminartParamsTest {

    static String sha(double[]... arrays) {
        try {
            var md = MessageDigest.getInstance("SHA-256");
            for (var a : arrays) {
                var bb = ByteBuffer.allocate(8 * a.length);
                for (double v : a) bb.putLong(Double.doubleToLongBits(v));
                md.update(bb.array());
            }
            return HexFormat.of().formatHex(md.digest());
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    // The constant path, as numbers. The pins of an earlier draft were SHA-256 of the bit patterns; they failed on Linux x86
    // (chas) because Math.exp and Math.pow round differently there than on aarch64 (the retina and the DoG kernels are built
    // with them). What is portable is (a) the same code path run twice in one JVM, bit for bit, and (b) the values the
    // pre-Params code produced, compared within a tolerance: pins/constant-path.txt holds state(), the three measurement
    // arrays, maxDxDt and t, generated from lamina 9f30fe0 (the code before Params existed) on macOS aarch64.
    //
    // Tolerance: relative 1e-9 with an absolute floor of 1e-12. Each Math.exp or Math.pow call differs by at most 1 ulp
    // (1.1e-16 relative) between platforms; the runs are 200 to 300 explicit Euler steps of contractive dynamics at lambda dt
    // <= 0.5. Moving every Math.exp and Math.pow result by one ulp (random sign) in the pre-Params code changed the state by
    // at most 3.2e-13 relative, so 1e-9 is at least 3 orders above platform jitter and, see the tolerance test below, far below the effect of the smallest parameter change that
    // matters (a 1e-6 relative change of any parameter moves the state by more than 1e-9).
    static final double REL_TOL = 1e-9, ABS_TOL = 1e-12;

    static java.util.Map<String, double[]> constantPath() {
        var out = new java.util.HashMap<String, double[]>();
        for (var l : LaminartData.lines("pins/constant-path.txt")) {
            var f = l.trim().split(" ");
            var v = new double[f.length - 1];
            for (int i = 1; i < f.length; i++) v[i - 1] = Double.parseDouble(f[i]);
            out.put(f[0], v);
        }
        return out;
    }

    /** The largest |got - want| - (ABS_TOL + REL_TOL |want|) over the arrays; at most 0 when all are within tolerance. */
    static double excess(double[] want, double[] got) {
        assertEquals(want.length, got.length);
        double mx = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < want.length; i++) mx = Math.max(mx, Math.abs(got[i] - want[i]) - (ABS_TOL + REL_TOL * Math.abs(want[i])));
        return mx;
    }

    static void assertConstantPath(String name, LaminartEquations eq) {
        var pin = constantPath();
        assertTrue(excess(pin.get(name + ".state"), eq.state()) <= 0, name + " state");
        assertTrue(excess(pin.get(name + ".lambda-dt"), eq.maxLambdaDt) <= 0, name + " max lambda dt");
        assertTrue(excess(pin.get(name + ".rate-dt"), eq.maxRateDt) <= 0, name + " max rate dt");
        assertTrue(excess(pin.get(name + ".dxdt-t"), new double[] {eq.maxDxDt, eq.t}) <= 0, name + " max dx/dt and t");
    }

    static LaminartEquations fig1(boolean explicitParams) {
        var st = LaminartStimuli.FIG1_LOW_FLANKERS;
        var eq = explicitParams ? st.build(Bin.CENTRE, false, Params.PRINTED, LaminartStimuli.FIG1_PAD, st.attPeak)
                                : st.build(Bin.CENTRE, false);
        for (int i = 0; i < 300; i++) eq.step(LaminartGateRuns.DT);
        return eq;
    }

    static LaminartEquations small(Params p) {
        var eq = new LaminartEquations(5, 7, LaminartEquationsStepTest.raster(), .8, 1.5, 2.5, Bin.CENTRE, false, true, p);
        for (int i = 0; i < 200; i++) eq.step(.1);
        return eq;
    }

    static void assertSameRun(LaminartEquations a, LaminartEquations b) {
        assertArrayEquals(a.state(), b.state());
        assertArrayEquals(a.maxLambdaDt, b.maxLambdaDt);
        assertArrayEquals(a.maxRateDt, b.maxRateDt);
        assertEquals(a.maxDxDt, b.maxDxDt, 0);
        assertEquals(a.t, b.t, 0);
    }

    @Test
    void theDefaultConstructorAndTheExplicitPrintedParamsAreOneRunBitForBit() {
        assertSameRun(fig1(false), fig1(true));
        var lit = small(Params.PRINTED.withTPlusV2Scale(.625)); // the literal .625 is the constant
        var dflt = new LaminartEquations(5, 7, LaminartEquationsStepTest.raster(), .8, 1.5, 2.5, Bin.CENTRE, false);
        for (int i = 0; i < 200; i++) dflt.step(.1);
        assertSameRun(dflt, lit);
        assertSameRun(dflt, small(Params.PRINTED));
    }

    @Test
    void theParameterPathReproducesTheValuesOfTheCodeBeforeParamsOnFig1() {
        assertConstantPath("fig1", fig1(false));
        assertConstantPath("fig1", fig1(true));
    }

    @Test
    void theParameterPathReproducesTheValuesOfTheCodeBeforeParamsWithAttention() {
        assertConstantPath("small", small(Params.PRINTED));
    }

    @Test
    void theToleranceSeesTheSmallestChangeThatMatters() {
        var pin = constantPath();
        // non-vacuity of the pin and its tolerance: a 1e-6 relative move of each parameter, and a kernel draw, leaves it
        for (var p : new Params[] {Params.PRINTED.withTPlusV2Scale(.625 * (1 + 1e-6)), Params.PRINTED.withV21(1 + 1e-6),
                                   Params.PRINTED.withV12Y(5 * (1 + 1e-6)), Params.PRINTED.withLambda(1.5 * (1 + 1e-6)),
                                   Params.PRINTED.withKernelSeed(1)}) {
            assertTrue(excess(pin.get("small.state"), small(p).state()) > 0, p.toString());
        }
    }

    @Test
    void printedParamsHoldTheConstants() {
        var p = Params.PRINTED;
        assertEquals(.625, p.tPlusV2Scale(), 0);
        assertEquals(1, p.v21(), 0);
        assertEquals(5, p.v12Y(), 0);
        assertEquals(1.5, p.lambda(), 0);
        assertEquals(0, p.kernelSeed());
        assertEquals(T_PLUS_V2_SCALE, p.tPlusV2Scale(), 0);
        assertEquals(V21, p.v21(), 0);
        assertEquals(V12_4, p.v12Y(), 0);
        assertEquals(LAMBDA, p.lambda(), 0);
    }

    @Test
    void eachWitherChangesOneFieldOnly() {
        var p = Params.PRINTED;
        assertEquals(new Params(1, 1, 5, 1.5, 0), p.withTPlusV2Scale(1));
        assertEquals(new Params(.625, 2, 5, 1.5, 0), p.withV21(2));
        assertEquals(new Params(.625, 1, 6, 1.5, 0), p.withV12Y(6));
        assertEquals(new Params(.625, 1, 5, 2, 0), p.withLambda(2));
        assertEquals(new Params(.625, 1, 5, 1.5, 3), p.withKernelSeed(3));
    }

    // --- each parameter changes only what it names: one step from one seeded state ---

    /** The step test's seeded state (a 5 x 7 lattice, attention off-centre, random m, z, s, x, y, v), before its step. */
    static LaminartEquations seeded(Params params, boolean fp32) {
        var eq = new LaminartEquations(LaminartEquationsStepTest.ROWS, LaminartEquationsStepTest.COLS,
                                       LaminartEquationsStepTest.raster(), .8, 1.5, 2.5, Bin.CENTRE, fp32, true, params);
        int n = LaminartEquationsStepTest.N, nk = LaminartEquationsStepTest.NK;
        var rnd = new java.util.Random(95);
        for (double[] a : new double[][] {eq.vPlus, eq.vMinus}) for (int i = 0; i < n; i++) a[i] = .6 * rnd.nextDouble() - .1;
        for (var a : new LaminartEquations.Area[] {eq.v1, eq.v2}) {
            for (double[] arr : new double[][] {a.m, a.z, a.s, a.x}) for (int c = 0; c < nk; c++) arr[c] = .8 * rnd.nextDouble();
            for (int c = 0; c < nk; c++) a.y[c] = -.4 + rnd.nextDouble();
        }
        return eq;
    }

    static Map<String, double[]> named(LaminartEquations eq) {
        var m = new LinkedHashMap<String, double[]>();
        m.put("vPlus", eq.vPlus);
        m.put("vMinus", eq.vMinus);
        for (var e : Map.of("1", eq.v1, "2", eq.v2).entrySet()) {
            var a = e.getValue();
            for (var f : Map.of("m", a.m, "z", a.z, "s", a.s, "x", a.x, "y", a.y, "c", a.c, "hF", a.hF).entrySet()) {
                m.put(f.getKey() + e.getKey(), f.getValue());
            }
        }
        return m;
    }

    static final Set<String> INTEGRATED = Set.of("vPlus", "vMinus", "m1", "z1", "s1", "m2", "z2", "s2");

    /** The names of the arrays that differ after one step from the same seeded state, split into integrated and derived. */
    static Set<String> differing(Params variant, boolean integrated) {
        var a = seeded(Params.PRINTED, false);
        var b = seeded(variant, false);
        a.step(.1);
        b.step(.1);
        var na = named(a);
        var nb = named(b);
        var out = new TreeSet<String>();
        for (var k : na.keySet()) {
            if (INTEGRATED.contains(k) != integrated) continue;
            if (!java.util.Arrays.equals(na.get(k), nb.get(k))) out.add(k);
        }
        return out;
    }

    @Test
    void theSeededStepIsTheStepTestsState() {
        // guard on the fixture: the step test's seeded state, so this test names the same cells
        var eq = seeded(Params.PRINTED, false);
        int neg = 0;
        for (double v : eq.v1.y) if (v < 0) neg++;
        assertTrue(neg > LaminartEquationsStepTest.NK / 5 && neg < LaminartEquationsStepTest.NK * 4 / 5);
        assertTrue(eq.att[2] > .3);
    }

    @Test
    void theTPlusScaleChangesOnlyV2sLayer23Pyramids() {
        var p = Params.PRINTED.withTPlusV2Scale(1);
        assertEquals(Set.of("z2"), differing(p, true));
        // then the layers that read z2: x2 (eq 22), y2 (eq 23), x1 (eq 15 by V21) and y1 (eq 18)
        assertEquals(Set.of("x1", "y1", "x2", "y2"), differing(p, false));
        var eq = new LaminartEquations(5, 7, LaminartEquationsStepTest.raster(), 0, 0, 0, Bin.CENTRE, false, true, p);
        for (int r = 0; r < K; r++) for (int k = 0; k < K; k++) {
            assertEquals(T_PLUS[r][k], eq.v2.tPlus[r][k], 0, "V2 scale 1 is T+ itself");
            assertEquals(T_PLUS[r][k], eq.v1.tPlus[r][k], 0, "tPlusV2Scale never scales V1");
        }
        var printed = new LaminartEquations(5, 7, LaminartEquationsStepTest.raster(), 0, 0, 0, Bin.CENTRE, false);
        for (int r = 0; r < K; r++) for (int k = 0; k < K; k++) {
            assertEquals(.625 * T_PLUS[r][k], printed.v2.tPlus[r][k], 0, "the printed V2 T+ is .625 T+");
        }
    }

    @Test
    void lambdaChangesOnlyTheLayer23PyramidsOfBothAreas() {
        var p = Params.PRINTED.withLambda(3);
        assertEquals(Set.of("z1", "z2"), differing(p, true));
        assertEquals(Set.of("x1", "y1", "x2", "y2"), differing(p, false));
    }

    @Test
    void v21ChangesOnlyV1sLayer6AndHenceLayer4() {
        var p = Params.PRINTED.withV21(2);
        assertEquals(Set.of(), differing(p, true));
        assertEquals(Set.of("x1", "y1"), differing(p, false));
    }

    @Test
    void v12FourChangesOnlyV2sLayer4() {
        var p = Params.PRINTED.withV12Y(7);
        assertEquals(Set.of(), differing(p, true));
        assertEquals(Set.of("y2"), differing(p, false));
    }

    @Test
    void theMutationsStillActAsBeforeUnderTheParameters() {
        // DROP_V21 is V21 = 0 (eq 14's term dropped), whatever V21 is set to
        var a = seeded(Params.PRINTED.withV21(0), false);
        var b = seeded(Params.PRINTED.withV21(9), false);
        b.mutations.add(Mutation.DROP_V21);
        a.step(.1);
        b.step(.1);
        assertArrayEquals(a.state(), b.state(), "DROP_V21 overrides the parameter");
    }

    @Test
    void v21AndV12YAreReadOnlyWhereThePrintedModelReadsThem() {
        // V1 alone never steps V2: x2 stays 0, so V21 changes nothing there
        var one = new LaminartEquations(5, 7, LaminartEquationsStepTest.raster(), .8, 1.5, 2.5, Bin.CENTRE, false, false,
                                        Params.PRINTED.withV21(5).withV12Y(1));
        var ref = new LaminartEquations(5, 7, LaminartEquationsStepTest.raster(), .8, 1.5, 2.5, Bin.CENTRE, false, false);
        for (int i = 0; i < 50; i++) {
            one.step(.1);
            ref.step(.1);
        }
        assertArrayEquals(ref.state(), one.state());
    }

    // --- the stimulus parameters: the Fig 1 pad and the attention peak ---

    @Test
    void theFig1PadIsAParameterWhoseDefaultIsFour() {
        var st = LaminartStimuli.FIG1_LOW_FLANKERS;
        assertEquals(4, LaminartStimuli.FIG1_PAD);
        assertArrayEquals(st.input().image(), st.input(4).image());
        var bare = st.input(0);
        assertEquals(26, bare.rows());
        assertEquals(8, bare.cols());
        for (int pad : new int[] {2, 4, 6}) {
            var in = st.input(pad);
            assertEquals(bare.rows() + 2 * pad, in.rows());
            assertEquals(bare.cols() + 2 * pad, in.cols());
            int lit = 0;
            for (int i = 0; i < bare.rows(); i++) for (int j = 0; j < bare.cols(); j++) {
                assertEquals(bare.image()[i * bare.cols() + j], in.image()[(i + pad) * in.cols() + j + pad], 0);
                if (bare.image()[i * bare.cols() + j] != 0) lit++;
            }
            assertTrue(lit > 20, "the raster has input: " + lit);
        }
        // a Figure 3 to 5 raster has no pad
        assertArrayEquals(LaminartStimuli.FIG3A.input().image(), LaminartStimuli.FIG3A.input(9).image());
    }

    @Test
    void theAttentionPeakIsAParameterWhoseDefaultIsTheStimulus() {
        var st = LaminartStimuli.FIG4;
        var on = st.build(Bin.CENTRE, false, Params.PRINTED, LaminartStimuli.FIG1_PAD, st.attPeak);
        var off = st.build(Bin.CENTRE, false, Params.PRINTED, LaminartStimuli.FIG1_PAD, 0);
        var dflt = st.build(Bin.CENTRE, false);
        assertArrayEquals(dflt.att, on.att);
        assertTrue(on.att[5 * on.cols + 5] > 0);
        for (double v : off.att) assertEquals(0, v, 0);
        assertArrayEquals(on.uPlus, off.uPlus, "attention does not touch the retina");
    }

    @Test
    void aNegativeSeedIsRefusedAndASeedNeedsTheCentreBin() {
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class, () -> Params.PRINTED.withKernelSeed(-1));
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class, () -> new Params(.625, 1, 5, 1.5, -4));
        // a draw has no bin: with a seed the bin must be CENTRE (the one the copy records), so a seed run cannot be read as FLOOR
        for (var bin : new Bin[] {Bin.FLOOR, Bin.CEILING, Bin.ZERO_AT_HALF}) {
            org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
                    () -> new LaminartEquations(5, 7, LaminartEquationsStepTest.raster(), 0, 0, 0, bin, false, true,
                                                Params.PRINTED.withKernelSeed(2)));
        }
        var ok = new LaminartEquations(5, 7, LaminartEquationsStepTest.raster(), 0, 0, 0, Bin.CENTRE, false, true,
                                       Params.PRINTED.withKernelSeed(2));
        assertEquals(Bin.CENTRE, ok.bin);
        // seed 0 takes any bin
        assertEquals(Bin.FLOOR, new LaminartEquations(5, 7, LaminartEquationsStepTest.raster(), 0, 0, 0, Bin.FLOOR, false).bin);
    }
}
