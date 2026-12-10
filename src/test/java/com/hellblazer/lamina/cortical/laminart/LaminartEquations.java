// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartData.Kernel;

/**
 * Double-precision copy of LAMINART, Raizada & Grossberg (Visual Cognition 2001, CAS/CNS TR-2000-008), eqs 1-23
 * (printed pp. 20-25), V1 and V2, written from the page images. Test-side only, no production import: the RDR-095
 * Phase 0 Step 3 instrument for the stiffness measure and the FP32 bound (T2 dyad_rdr/095-phase0).
 *
 * <p>Every ODE is printed as (1/delta) dx/dt = rate, so dx/dt = delta * rate. Integrated: the LGN v (eqs 4-5), the
 * layer 4 interneurons m (eq 19), the layer 2/3 pyramids z (eq 20) and interneurons s (eq 21). Solved at equilibrium:
 * layer 6 x (eq 15) and the layer 4 pyramids y (eq 18), in V2 by eqs 22-23 ("solved at equilibrium" as V1, p. 25).
 * Step order K57: reductions from t, explicit Euler for v, m, z, s, then S and C from v(t+dt), then x_V2, x_V1, y_V2,
 * y_V1 at equilibrium from the new values.
 *
 * <p>Readings (class I unless marked): eq 3 with (q - j)^2; eq 7 with x_pqk; eq 10's (i, j) is (column, row), so
 * k = 1 (theta 0) is vertical; eq 21 sums over r (class T); bin 0 of every kernel is 0; the unshown horizontal W
 * kernels are the vertical ones rotated; cross-orientation bipole kernels are 0; Gaussians are summed over the
 * lattice only. Orientation index 0 is the paper's k = 1 (vertical), 1 is k = 2 (horizontal).
 *
 * <p>{@code fp32} rounds every assignment and every accumulation step to float: the FP32 twin of the same code.
 */
public final class LaminartEquations {

    static final int K = 2;

    // eqs 1-3, p. 20
    static final double SIGMA1 = 1;
    // eqs 4-7, p. 21
    static final double DELTA_V = 1.25, C1 = 1.5, C2 = .075;
    // eqs 8-12, p. 22
    static final double SIGMA2 = .5, GAMMA = 10;
    // eqs 13-15, pp. 22-23
    static final double ALPHA = .5, PHI = 2, THETA_F = .2, V21 = 1;
    // eqs 16-19, pp. 23-24
    static final double MU = 2, NU = 1.1, NEXP = 6, ETA_PLUS = 2.1, ETA_MINUS = 1.5, DELTA_M = .01875;
    // eqs 20-21, p. 25
    static final double DELTA_Z = .0125, DELTA_S = 2.5, LAMBDA = 1.5, PSI = .5, A_EXCIT = 3, A_INHIB = .5;
    // eqs 22-23, p. 25
    static final double V12_6 = 1, V12_4 = 5;
    // T, p. 26: T[r][k], r the source orientation, k the target
    static final double[][] T_PLUS = {{.9032, .1282}, {.1384, .8443}};
    static final double[][] T_MINUS = {{.2719, .0388}, {.0428, .2506}};
    static final double T_PLUS_V2_SCALE = .625; // p. 26

    /**
     * Named mutations of the copy, for mutation tests that run through the real comparison: a mutated copy against
     * unmutated production must fail. EQ17_SIGN flips eq 17's drive in eq 18; Y_NO_FACTOR drops eq 17's (1 - y)
     * factor (y = (P - Q) / (1 + Q), lamina-9jj's reading); DROP_V12X, DROP_V12Y and DROP_V21 drop eq 22's V12^6,
     * eq 23's V12^4 and eq 14's V21 terms.
     */
    public enum Mutation { EQ17_SIGN, Y_NO_FACTOR, DROP_V12X, DROP_V12Y, DROP_V21 }

    /** The mutations in force; empty for the faithful copy. */
    final java.util.EnumSet<Mutation> mutations = java.util.EnumSet.noneOf(Mutation.class);

    /** Populations whose rates are measured. */
    public enum Pop { V, M, Z, S }

    /**
     * The parameters RDR-096 varies, as values of the copy and not as constants: V2's T+ scale (p. 26), eq 14's V21,
     * eq 23's V12^4, eq 20's lambda, and the kernel draw (0 for the kernel reading given by the {@link Bin}, 1 to 8
     * for {@link LaminartData#kernelDraw}; a draw has no bin, so a circuit with a seed must be built with
     * {@link Bin#CENTRE}, which the constructor enforces so that a seed-3 run cannot be mistaken for another reading).
     * {@link #PRINTED} holds the constants' own values, so the copy built with it
     * is the printed model. Each wither changes the one value it names.
     */
    public record Params(double tPlusV2Scale, double v21, double v12Y, double lambda, int kernelSeed) {
        public static final Params PRINTED = new Params(T_PLUS_V2_SCALE, V21, V12_4, LAMBDA, 0);

        public Params {
            if (kernelSeed < 0) throw new IllegalArgumentException("kernel seed must be 0 (the Bin reading) or positive: " + kernelSeed);
        }

        public Params withTPlusV2Scale(double v) { return new Params(v, v21, v12Y, lambda, kernelSeed); }
        public Params withV21(double v) { return new Params(tPlusV2Scale, v, v12Y, lambda, kernelSeed); }
        public Params withV12Y(double v) { return new Params(tPlusV2Scale, v21, v, lambda, kernelSeed); }
        public Params withLambda(double v) { return new Params(tPlusV2Scale, v21, v12Y, v, kernelSeed); }
        public Params withKernelSeed(int v) { return new Params(tPlusV2Scale, v21, v12Y, lambda, v); }
    }

    /**
     * RDR-097's switches of the copy, each off by default; {@link #OFF} is the printed model and builds the copy that
     * the constructors naming no options build. {@code LaminartRdr097InertnessTest} enforces that Figs 4 and 5 give readout
     * and run-record text equal at nine digits to the committed RDR-096 records and saved states equal to a relative 1e-9;
     * identity of the full state to the copy at fe88c6b was a manual hash check, recorded in
     * docs/laminart/rdr-097/ledger.md, and no test enforces it.
     *
     * <ul>
     * <li>{@code hV2Scale}: one factor on every tap of V2's layer 2/3 H kernels; 1 leaves the taps as printed.
     * <li>{@code reflect}: a kernel tap that falls outside the grid reads the cell mirrored across the grid's edge, the
     * edge cell itself not repeated (index -1 reads 1, index n reads n - 2; a reach past the opposite edge folds again).
     * It applies to the layer 2/3 H kernels (eq 20), the layer 4 W kernels (eqs 19 and 18) and the simple-cell kernels
     * of eqs 8-9. It does not apply to the retina (eqs 1-2) or the LGN (eq 7), which stay zero outside the grid.
     * <li>{@code symmetrisedW}: each W kernel is replaced by the mean of itself and its left-right, up-down and
     * both-axes mirror images, so that it equals each of them exactly.
     * <li>{@code tPlusV1Scale}: one factor on the four entries of V1's T+ matrix; 1 leaves them as printed. V2's T+ is
     * not affected: it is {@code Params.tPlusV2Scale} times the printed T+, never times the scaled V1 matrix.
     * <li>{@code hV1Scale}: one factor on every tap of V1's layer 2/3 H kernels; 1 leaves the taps as printed. The same
     * taps drive V1's interneurons (eq 21), as {@code hV2Scale}'s do for V2, so the factor scales that drive too. V2's H
     * kernels are not affected.
     * <li>{@code wMinusScale} (RDR-098): one factor on every tap of the W- kernels (eq 19), all four r-k pairs, in V1 and
     * V2; 1 leaves the taps as printed. It multiplies the kernel after the {@code symmetrisedW} mean is built. The W+
     * kernels (eq 18), H, T+ and the kernel draw are not affected.
     * <li>{@code layer4NoBottomUp} (RDR-098 Phase 1 step 4): V1's bottom-up term c is removed from eq 18 (the layer 4 pyramids'
     * drive, {@code p = c + eta+ x}) and kept in eq 15 (layer 6), so layer 4 is driven only through layer 6 (G&amp;R 2000, Fig
     * 4b). V2's eq 23 has no c term and is not affected. false leaves eq 18 as printed, bit for bit.
     * </ul>
     *
     * {@link #toString()} names {@code tPlusV1Scale} and {@code hV1Scale} only when one of them is not 1, and
     * {@code wMinusScale} only when it is not 1, and {@code layer4NoBottomUp} only when it is on, so that with all of them
     * off the text is the three-switch text of the committed RDR-097 run records, which {@code Rdr097Runner} compares as
     * the run's circuit fingerprint.
     */
    public record Options(double hV2Scale, boolean reflect, boolean symmetrisedW, double tPlusV1Scale, double hV1Scale,
                          double wMinusScale, boolean layer4NoBottomUp) {
        public static final Options OFF = new Options(1, false, false, 1, 1, 1, false);

        public Options {
            if (!Double.isFinite(hV2Scale) || hV2Scale < 0) throw new IllegalArgumentException("H_V2 scale must be finite and not negative: " + hV2Scale);
            if (!Double.isFinite(tPlusV1Scale) || tPlusV1Scale < 0) throw new IllegalArgumentException("V1 T+ scale must be finite and not negative: " + tPlusV1Scale);
            if (!Double.isFinite(hV1Scale) || hV1Scale < 0) throw new IllegalArgumentException("H_V1 scale must be finite and not negative: " + hV1Scale);
            if (!Double.isFinite(wMinusScale) || wMinusScale < 0) throw new IllegalArgumentException("W- scale must be finite and not negative: " + wMinusScale);
        }

        /** The three older switches, the V1 T+ scale, the H_V1 scale and the W- scale at 1, eq 18 as printed. */
        public Options(double hV2Scale, boolean reflect, boolean symmetrisedW) { this(hV2Scale, reflect, symmetrisedW, 1, 1, 1, false); }

        /** The five RDR-097 switches, the W- scale at 1, eq 18 as printed. */
        public Options(double hV2Scale, boolean reflect, boolean symmetrisedW, double tPlusV1Scale, double hV1Scale) {
            this(hV2Scale, reflect, symmetrisedW, tPlusV1Scale, hV1Scale, 1, false);
        }

        /** The six RDR-098 Phase 0 switches, eq 18 as printed. */
        public Options(double hV2Scale, boolean reflect, boolean symmetrisedW, double tPlusV1Scale, double hV1Scale, double wMinusScale) {
            this(hV2Scale, reflect, symmetrisedW, tPlusV1Scale, hV1Scale, wMinusScale, false);
        }

        public Options withHV2Scale(double v) { return new Options(v, reflect, symmetrisedW, tPlusV1Scale, hV1Scale, wMinusScale, layer4NoBottomUp); }
        public Options withReflect(boolean v) { return new Options(hV2Scale, v, symmetrisedW, tPlusV1Scale, hV1Scale, wMinusScale, layer4NoBottomUp); }
        public Options withSymmetrisedW(boolean v) { return new Options(hV2Scale, reflect, v, tPlusV1Scale, hV1Scale, wMinusScale, layer4NoBottomUp); }
        public Options withTPlusV1Scale(double v) { return new Options(hV2Scale, reflect, symmetrisedW, v, hV1Scale, wMinusScale, layer4NoBottomUp); }
        public Options withHV1Scale(double v) { return new Options(hV2Scale, reflect, symmetrisedW, tPlusV1Scale, v, wMinusScale, layer4NoBottomUp); }
        public Options withWMinusScale(double v) { return new Options(hV2Scale, reflect, symmetrisedW, tPlusV1Scale, hV1Scale, v, layer4NoBottomUp); }
        public Options withLayer4NoBottomUp(boolean v) { return new Options(hV2Scale, reflect, symmetrisedW, tPlusV1Scale, hV1Scale, wMinusScale, v); }

        @Override
        public String toString() {
            String base = "Options[hV2Scale=" + hV2Scale + ", reflect=" + reflect + ", symmetrisedW=" + symmetrisedW;
            if (tPlusV1Scale != 1 || hV1Scale != 1) base += ", tPlusV1Scale=" + tPlusV1Scale + ", hV1Scale=" + hV1Scale;
            if (wMinusScale != 1) base += ", wMinusScale=" + wMinusScale;
            if (layer4NoBottomUp) base += ", layer4NoBottomUp=true";
            return base + "]";
        }
    }

    /**
     * The levers of lamina-n9v (the capability search), each at its printed value in {@link #DEFAULT}, so a copy built with
     * the default is the printed model bit for bit ({@code LaminartCapabilityTest} checks it against the plain constructor).
     * {@code wPlusScale} scales the W+ taps (G&amp;W's C3), {@code tMinusScale} the four T- entries, {@code psi} is eq 20's psi,
     * {@code gammaF} is eq 13's Gamma, {@code aExcit} and {@code aInhib} are the direct attention gains into z (eq 20) and
     * s (eq 21), {@code attX} the attention gain into layer 6's x (eqs 15 and 22), and {@code cGain} scales the complex-cell output C of eq 12 (the bottom-up gain into layers 6 and 4), {@code phi} is eq 14's and eq 22's phi (layer 2/3 feedback into layer 6), {@code speed} multiplies delta_m and delta_z (a screening device: the fixed points do not move, the approach to them is faster; the confirmations run at 1), {@code wrap} makes the layer 2/3 H,
     * layer 4 W and simple-cell kernels read the opposite edge instead of zero (G&amp;W's wrap-around), which overrides
     * {@link Options#reflect()}.
     */
    public record Extras(double wPlusScale, double tMinusScale, double psi, double gammaF, double aExcit, double aInhib,
                         double attX, boolean wrap, double cGain, double speed, double phi) {
        public static final Extras DEFAULT = new Extras(1, 1, PSI, THETA_F, A_EXCIT, A_INHIB, 1, false, 1, 1, PHI);

        public Extras withWPlusScale(double v) { return new Extras(v, tMinusScale, psi, gammaF, aExcit, aInhib, attX, wrap, cGain, speed, phi); }
        public Extras withTMinusScale(double v) { return new Extras(wPlusScale, v, psi, gammaF, aExcit, aInhib, attX, wrap, cGain, speed, phi); }
        public Extras withPsi(double v) { return new Extras(wPlusScale, tMinusScale, v, gammaF, aExcit, aInhib, attX, wrap, cGain, speed, phi); }
        public Extras withGammaF(double v) { return new Extras(wPlusScale, tMinusScale, psi, v, aExcit, aInhib, attX, wrap, cGain, speed, phi); }
        public Extras withAExcit(double v) { return new Extras(wPlusScale, tMinusScale, psi, gammaF, v, aInhib, attX, wrap, cGain, speed, phi); }
        public Extras withAInhib(double v) { return new Extras(wPlusScale, tMinusScale, psi, gammaF, aExcit, v, attX, wrap, cGain, speed, phi); }
        public Extras withAttX(double v) { return new Extras(wPlusScale, tMinusScale, psi, gammaF, aExcit, aInhib, v, wrap, cGain, speed, phi); }
        public Extras withCGain(double v) { return new Extras(wPlusScale, tMinusScale, psi, gammaF, aExcit, aInhib, attX, wrap, v, speed, phi); }
        public Extras withSpeed(double v) { return new Extras(wPlusScale, tMinusScale, psi, gammaF, aExcit, aInhib, attX, wrap, cGain, v, phi); }
        public Extras withPhi(double v) { return new Extras(wPlusScale, tMinusScale, psi, gammaF, aExcit, aInhib, attX, wrap, cGain, speed, v); }
        public Extras withWrap(boolean v) { return new Extras(wPlusScale, tMinusScale, psi, gammaF, aExcit, aInhib, attX, v, cGain, speed, phi); }

        @Override
        public String toString() {
            if (equals(DEFAULT)) return "Extras[default]";
            var sb = new StringBuilder("Extras[");
            if (wPlusScale != 1) sb.append("wPlusScale=").append(wPlusScale).append(' ');
            if (tMinusScale != 1) sb.append("tMinusScale=").append(tMinusScale).append(' ');
            if (psi != PSI) sb.append("psi=").append(psi).append(' ');
            if (gammaF != THETA_F) sb.append("gammaF=").append(gammaF).append(' ');
            if (aExcit != A_EXCIT) sb.append("aExcit=").append(aExcit).append(' ');
            if (aInhib != A_INHIB) sb.append("aInhib=").append(aInhib).append(' ');
            if (attX != 1) sb.append("attX=").append(attX).append(' ');
            if (wrap) sb.append("wrap ");
            if (cGain != 1) sb.append("cGain=").append(cGain).append(' ');
            if (speed != 1) sb.append("speed=").append(speed).append(' ');
            if (phi != PHI) sb.append("phi=").append(phi).append(' ');
            return sb.toString().trim() + "]";
        }
    }

    record Tap(int da, int db, double w) {}

    final boolean fp32;
    final Params params;
    /** The RDR-097 switches; {@link Options#OFF} for the printed model. */
    final Options options;
    /** The lamina-n9v levers; {@link Extras#DEFAULT} for the printed model. */
    final Extras ex;
    /** The kernel reading when {@code params.kernelSeed()} is 0; CENTRE with a seed. */
    final Bin bin;
    /** False for V1 alone (Phase 2): V2 is never stepped, so x_V2 stays 0 and eq 14's V21 term vanishes. */
    final boolean withV2;
    final int rows, cols, n;
    final Area v1, v2;
    // retina and LGN (V1 only)
    final double[] uPlus, uMinus, vPlus, vMinus, vPlusN, vMinusN, cellA, cellB;
    final double[] att;
    private final Tap[] g1;
    final Tap[][] doogPos, doogNeg;

    // measurements
    public final double[] maxLambdaDt = new double[4], maxRateDt = new double[4];
    public double maxDxDt;
    public double t;
    /**
     * The per-cell rate trace: for each grid cell (index row * cols + col), the largest |dx/dt| of the last step over
     * every population of both areas at that cell (the LGN's v+ and v-, and m, z and s of each orientation plane of V1
     * and, when stepped, V2). Its largest value is {@link #maxDxDt}; read it with {@link #cellDxDt()}.
     */
    private final double[] cellRate;

    final class Area {
        final boolean isV1;
        final double[] m, z, s, x, y, c, mN, zN, sN;
        final double[] wMinusM, wPlusM, hF, tpS, tmS;
        final Tap[][][] wPlus, wMinus; // [r][k]
        final Tap[][] h; // [k], same-orientation only
        final double[][] tPlus;

        Area(boolean isV1, Bin bin) {
            this.isV1 = isV1;
            int nk = n * K;
            m = new double[nk]; z = new double[nk]; s = new double[nk]; x = new double[nk]; y = new double[nk];
            c = new double[nk]; mN = new double[nk]; zN = new double[nk]; sN = new double[nk];
            wMinusM = new double[nk]; wPlusM = new double[nk]; hF = new double[nk]; tpS = new double[nk]; tmS = new double[nk];
            wPlus = wSet("w-plus", bin, ex.wPlusScale());
            wMinus = wSet("w-minus", bin, options.wMinusScale());
            double hScale = isV1 ? options.hV1Scale() : options.hV2Scale();
            h = new Tap[][] {taps(kernel(isV1 ? "h-v1-r1-k1" : "h-v2-r1-k1", bin), hScale),
                             taps(kernel(isV1 ? "h-v1-r2-k2" : "h-v2-r2-k2", bin), hScale)};
            double sc = isV1 ? options.tPlusV1Scale() : params.tPlusV2Scale();
            tPlus = new double[K][K];
            for (int r = 0; r < K; r++) for (int k = 0; k < K; k++) tPlus[r][k] = sc * T_PLUS[r][k];
        }

        /** @param scale one factor on every tap, applied after the symmetrised mean is built; 1 leaves the taps as they are */
        private Tap[][][] wSet(String base, Bin bin, double scale) {
            // the symmetrised mean commutes with the quarter turn that makes the other plane's kernel, so the two
            // printed kernels are symmetrised and the rest follow
            Kernel r1k1 = wKernel(base + "-r1-k1", bin), r2k1 = wKernel(base + "-r2-k1", bin);
            var out = new Tap[K][K][];
            out[0][0] = taps(r1k1, scale);
            out[1][0] = taps(r2k1, scale);
            out[1][1] = taps(r1k1.rot90(), scale);
            out[0][1] = taps(r2k1.rot90(), scale);
            return out;
        }
    }

    /** A W kernel: as read, or symmetrised when the switch is on. */
    private Kernel wKernel(String name, Bin bin) {
        var k = kernel(name, bin);
        return options.symmetrisedW() ? symmetrised(k) : k;
    }

    /**
     * The mean of a kernel and its left-right, up-down and both-axes mirror images, as a kernel. The mean of each
     * group of four is computed once, from the group's top-left member, and written to all four places, so that the
     * result equals each of its mirror images to the last bit and not only to rounding.
     */
    static Kernel symmetrised(Kernel k) {
        int n = k.n();
        var out = new double[n * n];
        for (int a = 0; a <= (n - 1) / 2; a++) for (int b = 0; b <= (n - 1) / 2; b++) {
            int a2 = n - 1 - a, b2 = n - 1 - b;
            double m = (k.at(a, b) + k.at(a, b2) + k.at(a2, b) + k.at(a2, b2)) / 4;
            out[a * n + b] = m;
            out[a * n + b2] = m;
            out[a2 * n + b] = m;
            out[a2 * n + b2] = m;
        }
        return new Kernel(n, out);
    }

    /** One kernel file at the reading in force: the draw when the parameters name one, else the {@link Bin}. */
    private Kernel kernel(String name, Bin bin) {
        return params.kernelSeed() > 0 ? LaminartData.kernelDraw(name, params.kernelSeed()) : LaminartData.kernel(name, bin);
    }

    /**
     * @param input  the raster I (rows x cols), already scaled by the figure's input strength
     * @param attPeak attention peak (0 for none); centred at (attRow, attCol), sd 1.5 (pp. 25-26)
     */
    public LaminartEquations(int rows, int cols, double[] input, double attPeak, double attRow, double attCol, Bin bin, boolean fp32) {
        this(rows, cols, input, attPeak, attRow, attCol, bin, fp32, true);
    }

    /** @param withV2 false for V1 alone: V2's state stays 0 */
    public LaminartEquations(int rows, int cols, double[] input, double attPeak, double attRow, double attCol, Bin bin,
                             boolean fp32, boolean withV2) {
        this(rows, cols, input, attPeak, attRow, attCol, bin, fp32, withV2, Params.PRINTED);
    }

    /** @param params the varied parameters; {@link Params#PRINTED} is the printed model */
    public LaminartEquations(int rows, int cols, double[] input, double attPeak, double attRow, double attCol, Bin bin,
                             boolean fp32, boolean withV2, Params params) {
        this(rows, cols, input, attPeak, attRow, attCol, bin, fp32, withV2, params, Options.OFF);
    }

    /** @param options RDR-097's switches; {@link Options#OFF} is the printed model */
    public LaminartEquations(int rows, int cols, double[] input, double attPeak, double attRow, double attCol, Bin bin,
                             boolean fp32, boolean withV2, Params params, Options options) {
        this(rows, cols, input, attPeak, attRow, attCol, bin, fp32, withV2, params, options, Extras.DEFAULT);
    }

    /** @param extras the capability search's levers; {@link Extras#DEFAULT} is the printed model */
    public LaminartEquations(int rows, int cols, double[] input, double attPeak, double attRow, double attCol, Bin bin,
                             boolean fp32, boolean withV2, Params params, Options options, Extras extras) {
        if (params.kernelSeed() > 0 && bin != Bin.CENTRE) {
            throw new IllegalArgumentException("a kernel draw (seed " + params.kernelSeed() + ") has no bin: build it with Bin.CENTRE, not " + bin);
        }
        this.params = params;
        this.options = options;
        this.ex = extras;
        this.bin = bin;
        this.fp32 = fp32;
        this.withV2 = withV2;
        this.rows = rows;
        this.cols = cols;
        n = rows * cols;
        cellRate = new double[n];
        g1 = gaussian(SIGMA1, 4);
        // eq 10: D^(k) for k = 1..2K, theta = pi (k - 1) / K, delta = sigma2 / 2; (i, j) = (col, row)
        doogPos = new Tap[2 * K][];
        doogNeg = new Tap[2 * K][];
        for (int k = 0; k < 2 * K; k++) {
            double th = Math.PI * k / K;
            doogPos[k] = doog(th, +1);
            doogNeg[k] = doog(th, -1);
        }
        // eqs 1-2: retina at equilibrium, computed once per stimulus
        uPlus = new double[n];
        uMinus = new double[n];
        var blur = new double[n];
        conv(input, 0, g1, blur, 0, false);
        for (int i = 0; i < n; i++) {
            uPlus[i] = r(input[i] - blur[i]);
            uMinus[i] = r(-input[i] + blur[i]);
        }
        vPlus = new double[n]; vMinus = new double[n]; vPlusN = new double[n]; vMinusN = new double[n];
        cellA = new double[n]; cellB = new double[n];
        att = new double[n];
        if (attPeak != 0) {
            for (int i = 0; i < rows; i++) for (int j = 0; j < cols; j++) {
                double d2 = (i - attRow) * (i - attRow) + (j - attCol) * (j - attCol);
                att[i * cols + j] = r(attPeak * Math.exp(-d2 / (2 * 1.5 * 1.5)));
            }
        }
        v1 = new Area(true, bin);
        v2 = new Area(false, bin);
        simpleCells(); // C from v(0) = 0
        equilibria();
    }

    double r(double v) { return fp32 ? (double) (float) v : v; }

    static double pos(double v) { return v > 0 ? v : 0; }

    /** eq 13: F(z, Gamma) = max(z - Gamma, 0). */
    static double bigF(double z) { return pos(z - THETA_F); }

    /** eq 13 with this copy's Gamma ({@link Extras#gammaF()}); the printed 0.2 by default. */
    double bigFx(double z) { return pos(z - ex.gammaF()); }

    /** eq 16: f(w) = mu w^n / (nu^n + w^n). */
    double f(double w) {
        double wn = r(Math.pow(w, NEXP));
        return r(MU * wn / r(Math.pow(NU, NEXP) + wn));
    }

    private Tap[] gaussian(double sigma, int radius) {
        var out = new java.util.ArrayList<Tap>();
        for (int a = -radius; a <= radius; a++) for (int b = -radius; b <= radius; b++) {
            out.add(new Tap(a, b, r(Math.exp(-(a * a + b * b) / (2 * sigma * sigma)) / (2 * Math.PI * sigma * sigma))));
        }
        return out.toArray(Tap[]::new);
    }

    /** [sign * D^(k)]+ taps; da is the row offset (y), db the column offset (x). */
    private Tap[] doog(double th, int sign) {
        double dl = SIGMA2 / 2, s2 = SIGMA2 * SIGMA2, norm = 1 / (2 * Math.PI * s2);
        var out = new java.util.ArrayList<Tap>();
        int rad = 3;
        for (int a = -rad; a <= rad; a++) for (int b = -rad; b <= rad; b++) {
            double dx = b, dy = a; // source minus target, x = column, y = row
            double g1v = norm * Math.exp(-((dx + dl * Math.cos(th)) * (dx + dl * Math.cos(th)) + (dy + dl * Math.sin(th)) * (dy + dl * Math.sin(th))) / (2 * s2));
            double g2v = norm * Math.exp(-((dx - dl * Math.cos(th)) * (dx - dl * Math.cos(th)) + (dy - dl * Math.sin(th)) * (dy - dl * Math.sin(th))) / (2 * s2));
            double d = sign * (g1v - g2v);
            if (d > 0) out.add(new Tap(a, b, r(d)));
        }
        return out.toArray(Tap[]::new);
    }

    /** The taps of a kernel with every weight times {@code scale}; scale 1 is the weights as they are. */
    private Tap[] taps(Kernel k, double scale) {
        int c = k.n() / 2;
        var out = new java.util.ArrayList<Tap>();
        for (int a = 0; a < k.n(); a++) for (int b = 0; b < k.n(); b++) {
            double w = scale == 1 ? k.at(a, b) : k.at(a, b) * scale;
            if (w != 0) out.add(new Tap(a - c, b - c, r(w)));
        }
        return out.toArray(Tap[]::new);
    }

    /** dst[off..] (+)= sum over taps of w * src[source cell], zero outside the lattice. */
    private void conv(double[] src, int srcOff, Tap[] taps, double[] dst, int dstOff, boolean accumulate) {
        for (int i = 0; i < rows; i++) for (int j = 0; j < cols; j++) {
            double acc = accumulate ? dst[dstOff + i * cols + j] : 0;
            for (var t : taps) {
                int p = i + t.da, q = j + t.db;
                if (p < 0 || p >= rows || q < 0 || q >= cols) continue;
                acc = r(acc + r(t.w * src[srcOff + p * cols + q]));
            }
            dst[dstOff + i * cols + j] = acc;
        }
    }

    /**
     * The convolution at the sites that the reflecting boundary covers (layer 2/3 H, layer 4 W, simple cells of eqs
     * 8-9): {@link #conv} unless the switch is on. The retina and LGN call {@link #conv} directly.
     */
    void convSite(double[] src, int srcOff, Tap[] taps, double[] dst, int dstOff, boolean accumulate) {
        if (ex.wrap()) convWrap(src, srcOff, taps, dst, dstOff, accumulate);
        else if (options.reflect()) convReflect(src, srcOff, taps, dst, dstOff, accumulate);
        else conv(src, srcOff, taps, dst, dstOff, accumulate);
    }

    /** As {@link #conv} with a tap outside the lattice reading the mirrored cell: every tap contributes. */
    private void convReflect(double[] src, int srcOff, Tap[] taps, double[] dst, int dstOff, boolean accumulate) {
        for (int i = 0; i < rows; i++) for (int j = 0; j < cols; j++) {
            double acc = accumulate ? dst[dstOff + i * cols + j] : 0;
            for (var t : taps) {
                int p = mirror(i + t.da, rows), q = mirror(j + t.db, cols);
                acc = r(acc + r(t.w * src[srcOff + p * cols + q]));
            }
            dst[dstOff + i * cols + j] = acc;
        }
    }

    /** As {@link #conv} with a tap outside the lattice reading the cell on the opposite edge (G&amp;W's wrap-around). */
    private void convWrap(double[] src, int srcOff, Tap[] taps, double[] dst, int dstOff, boolean accumulate) {
        for (int i = 0; i < rows; i++) for (int j = 0; j < cols; j++) {
            double acc = accumulate ? dst[dstOff + i * cols + j] : 0;
            for (var t : taps) {
                int p = Math.floorMod(i + t.da, rows), q = Math.floorMod(j + t.db, cols);
                acc = r(acc + r(t.w * src[srcOff + p * cols + q]));
            }
            dst[dstOff + i * cols + j] = acc;
        }
    }

    /**
     * An index mirrored across the edges of 0..n-1, the edge cell not repeated: -1 is 1, n is n - 2. A reach past the
     * opposite edge folds again (period 2 (n - 1)); a single cell has nothing to mirror.
     */
    static int mirror(int p, int n) {
        if (p >= 0 && p < n) return p;
        if (n == 1) return 0;
        int period = 2 * (n - 1);
        int m = Math.floorMod(p, period);
        return m < n ? m : period - m;
    }

    /** One K57 step. */
    public void step(double dt) {
        maxDxDt = 0;
        java.util.Arrays.fill(cellRate, 0);
        // stage 1: reductions from the state at t
        var xSum = new double[n];
        for (int i = 0; i < n; i++) xSum[i] = r(v1.x[i] + v1.x[n + i]);
        for (int i = 0; i < n; i++) cellA[i] = r(C1 * xSum[i]); // eq 6
        conv(xSum, 0, g1, cellB, 0, false); // eq 7, x_pqk
        for (int i = 0; i < n; i++) cellB[i] = r(C2 * cellB[i]);
        reductions(v1);
        if (withV2) reductions(v2);
        // stage 2: Euler from t
        for (int i = 0; i < n; i++) { // eqs 4-5
            vPlusN[i] = lgn(vPlus[i], uPlus[i], cellA[i], cellB[i], dt, i);
            vMinusN[i] = lgn(vMinus[i], uMinus[i], cellA[i], cellB[i], dt, i);
        }
        integrate(v1, dt);
        if (withV2) integrate(v2, dt);
        System.arraycopy(vPlusN, 0, vPlus, 0, n);
        System.arraycopy(vMinusN, 0, vMinus, 0, n);
        for (var a : withV2 ? new Area[] {v1, v2} : new Area[] {v1}) {
            System.arraycopy(a.mN, 0, a.m, 0, a.m.length);
            System.arraycopy(a.zN, 0, a.z, 0, a.z.length);
            System.arraycopy(a.sN, 0, a.s, 0, a.s.length);
        }
        // stages 3-5: S and C from v(t+dt), then the equilibria from the new values
        simpleCells();
        equilibria();
        t += dt;
    }

    private double lgn(double v, double u, double a, double b, double dt, int cell) {
        double p = r(pos(u) * r(1 + a));
        double rate = r(r(-v + r((1 - v) * p)) - r((1 + v) * b));
        record(Pop.V, DELTA_V * (1 + p + b), rate * DELTA_V, dt, cell);
        return r(v + r(dt * r(DELTA_V * rate)));
    }

    private void reductions(Area a) {
        var fz = new double[n * K];
        for (int i = 0; i < n * K; i++) fz[i] = r(bigFx(a.z[i]));
        for (int k = 0; k < K; k++) {
            int o = k * n;
            java.util.Arrays.fill(a.wMinusM, o, o + n, 0);
            for (int rr = 0; rr < K; rr++) convSite(a.m, rr * n, a.wMinus[rr][k], a.wMinusM, o, true);
            convSite(fz, o, a.h[k], a.hF, o, false);
            for (int i = 0; i < n; i++) {
                double tp = 0, tm = 0;
                for (int rr = 0; rr < K; rr++) {
                    tp = r(tp + r(a.tPlus[rr][k] * a.s[rr * n + i]));
                    tm = r(tm + r(ex.tMinusScale() * T_MINUS[rr][k] * a.s[rr * n + i]));
                }
                a.tpS[o + i] = tp;
                a.tmS[o + i] = tm;
            }
        }
    }

    private void integrate(Area a, double dt) {
        for (int k = 0; k < K; k++) for (int i = 0; i < n; i++) {
            int c = k * n + i;
            // eq 19 (additive): -m + eta- x - m f(sum W- m)
            double fm = f(a.wMinusM[c]);
            double rm = r(r(-a.m[c] + r(ETA_MINUS * a.x[c])) - r(a.m[c] * fm));
            double dM = DELTA_M * ex.speed(), dZ = DELTA_Z * ex.speed();
            record(Pop.M, dM * (1 + fm), rm * dM, dt, i);
            a.mN[c] = r(a.m[c] + r(dt * r(dM * rm)));
            // eq 20: -z + (1 - z)(lambda [y]+ + sum H F(z) + a_excit att) - (z + psi) sum_r T+ s
            double p = r(r(r(params.lambda() * pos(a.y[c])) + a.hF[c]) + r(ex.aExcit() * att[i]));
            double rz = r(r(-a.z[c] + r((1 - a.z[c]) * p)) - r((a.z[c] + ex.psi()) * a.tpS[c]));
            record(Pop.Z, dZ * (1 + p + a.tpS[c]), rz * dZ, dt, i);
            a.zN[c] = r(a.z[c] + r(dt * r(dZ * rz)));
            // eq 21 (additive, sum over r class T): -s + sum H F(z) + a_inhib att - s sum_r T- s
            double rs = r(r(r(-a.s[c] + a.hF[c]) + r(ex.aInhib() * att[i])) - r(a.s[c] * a.tmS[c]));
            record(Pop.S, DELTA_S * (1 + a.tmS[c]), rs * DELTA_S, dt, i);
            a.sN[c] = r(a.s[c] + r(dt * r(DELTA_S * rs)));
        }
    }

    private Pop worstPop;
    private double worstVal;

    /** The population and |dx/dt| of the largest rate in the last step. */
    public String worst() { return worstPop + " " + worstVal; }

    private void record(Pop p, double lambda, double dxdt, double dt, int cell) {
        int o = p.ordinal();
        // the first NaN rate of a step is the worst (where it began); a NaN anywhere makes maxDxDt NaN
        if (Double.isNaN(dxdt) ? !Double.isNaN(maxDxDt) : Math.abs(dxdt) >= maxDxDt) { worstPop = p; worstVal = dxdt; }
        maxLambdaDt[o] = Math.max(maxLambdaDt[o], lambda * dt);
        maxRateDt[o] = Math.max(maxRateDt[o], Math.abs(dxdt * dt));
        if (Double.isNaN(dxdt) || Double.isNaN(maxDxDt)) maxDxDt = Double.NaN;
        else maxDxDt = Math.max(maxDxDt, Math.abs(dxdt));
        // the same rule per cell: a NaN rate makes the cell's NaN, and it stays NaN
        if (Double.isNaN(dxdt)) cellRate[cell] = Double.NaN;
        else if (!Double.isNaN(cellRate[cell])) cellRate[cell] = Math.max(cellRate[cell], Math.abs(dxdt));
    }

    /** The per-cell rate trace of the last step, a copy: index row * cols + col; see {@link #cellRate}. */
    public double[] cellDxDt() { return cellRate.clone(); }

    /** The per-cell rate trace of the last step at one cell (0-indexed). */
    public double cellDxDt(int row, int col) { return cellRate[row * cols + col]; }

    /** The largest value of the per-cell trace, NaN if any cell is NaN: equal to {@link #maxDxDt} at every step. */
    public double cellDxDtMax() {
        double mx = 0;
        for (double v : cellRate) {
            if (Double.isNaN(v)) return Double.NaN;
            mx = Math.max(mx, v);
        }
        return mx;
    }

    /**
     * Adds {@code delta} to V2's layer 2/3 z in orientation plane {@code k} (0 vertical, 1 horizontal) on grid row
     * {@code row}, columns {@code col0} to {@code col1} inclusive (all 0-indexed), then rebuilds the equilibria from
     * the changed state as {@link #loadState} does. The RDR-097 Phase 0 step 4 perturbation is
     * {@link LaminartReadout#perturbV2Row5}.
     */
    public void addToV2Z(int k, int row, int col0, int col1, double delta) {
        if (k < 0 || k >= K || row < 0 || row >= rows || col0 < 0 || col1 >= cols || col0 > col1) {
            throw new IllegalArgumentException("not a cell range of a " + rows + " x " + cols + " lattice: plane " + k + " row " + row + " cols " + col0 + ".." + col1);
        }
        for (int c = col0; c <= col1; c++) {
            int i = k * n + row * cols + c;
            v2.z[i] = r(v2.z[i] + delta);
        }
        equilibria();
    }

    /** Eqs 8-12 from the current v, into V1's C. */
    private void simpleCells() {
        var on = new double[n];
        var off = new double[n];
        for (int i = 0; i < n; i++) {
            on[i] = r(pos(vPlus[i]) - pos(vMinus[i])); // ([v+]+ - [v-]+), eq 8
            off[i] = r(-on[i]); // ([v-]+ - [v+]+), eq 9
        }
        var rr = new double[n];
        var ll = new double[n];
        var sk = new double[2 * K][n];
        for (int k = 0; k < 2 * K; k++) {
            convSite(on, 0, doogPos[k], rr, 0, false); // eq 8, [D]+
            convSite(off, 0, doogNeg[k], ll, 0, false); // eq 9, [-D]+
            for (int i = 0; i < n; i++) sk[k][i] = r(GAMMA * pos(r(r(rr[i] + ll[i]) - Math.abs(r(rr[i] - ll[i]))))); // eq 11
        }
        for (int k = 0; k < K; k++) for (int i = 0; i < n; i++) v1.c[k * n + i] = r(ex.cGain() * r(sk[k][i] + sk[k + K][i])); // eq 12
    }

    /** K55 stage: x_V2, x_V1, y_V2, y_V1 at equilibrium, from the current m, z and C. */
    private void equilibria() {
        for (var a : withV2 ? new Area[] {v1, v2} : new Area[] {v1}) {
            for (int k = 0; k < K; k++) {
                int o = k * n;
                java.util.Arrays.fill(a.wPlusM, o, o + n, 0);
                for (int rr = 0; rr < K; rr++) convSite(a.m, rr * n, a.wPlus[rr][k], a.wPlusM, o, true);
            }
        }
        for (int c = 0; c < n * K && withV2; c++) { // eq 22 at equilibrium
            int i = c % n;
            double v12 = mutations.contains(Mutation.DROP_V12X) ? 0 : V12_6;
            double p = r(r(r(v12 * bigFx(v1.z[c])) + r(ex.phi() * bigFx(v2.z[c]))) + r(ex.attX() * att[i]));
            v2.x[c] = r(p / r(1 + p));
        }
        for (int c = 0; c < n * K; c++) { // eq 15
            int i = c % n;
            double v21 = mutations.contains(Mutation.DROP_V21) ? 0 : params.v21();
            double p = r(r(r(r(ALPHA * v1.c[c]) + r(ex.phi() * bigFx(v1.z[c]))) + r(v21 * v2.x[c])) + r(ex.attX() * att[i]));
            v1.x[c] = r(p / r(1 + p));
        }
        for (int c = 0; c < n * K && withV2; c++) { // eq 23 at equilibrium
            double v12 = mutations.contains(Mutation.DROP_V12Y) ? 0 : params.v12Y();
            double p = r(r(v12 * bigFx(v1.z[c])) + r(ETA_PLUS * v2.x[c]));
            double q = f(v2.wPlusM[c]);
            v2.y[c] = r(r(p - q) / r(r(1 + p) + q));
        }
        for (int c = 0; c < n * K; c++) { // eq 18
            double bottomUp = options.layer4NoBottomUp() ? 0 : v1.c[c]; // the switch removes c from eq 18 only; eq 15 above keeps it
            double p = r(bottomUp + r(ETA_PLUS * v1.x[c]));
            if (mutations.contains(Mutation.EQ17_SIGN)) p = -p;
            double q = f(v1.wPlusM[c]);
            v1.y[c] = mutations.contains(Mutation.Y_NO_FACTOR) ? r(r(p - q) / r(1 + q)) : r(r(p - q) / r(r(1 + p) + q));
        }
    }

    /**
     * The largest |value| over the integrated state (the LGN v, and m, z and s of the areas stepped): the divergence
     * test. The shunting populations are bounded by 1 or by the kernels' mass, so a value past the run's bound is growth
     * without limit. NaN if any value is NaN.
     */
    double maxAbsState() {
        double mx = 0;
        for (var arr : new double[][] {vPlus, vMinus, v1.m, v1.z, v1.s}) mx = absMax(mx, arr);
        if (withV2) for (var arr : new double[][] {v2.m, v2.z, v2.s}) mx = absMax(mx, arr);
        return mx;
    }

    private static double absMax(double mx, double[] a) {
        for (double v : a) {
            if (Double.isNaN(v)) return Double.NaN;
            mx = Math.max(mx, Math.abs(v));
        }
        return mx;
    }

    /**
     * The second start of RDR-096's bistability rule: loads another copy's state (the LGN v, and m, z, s of both areas,
     * and its hF), then rebuilds C and the equilibria x and y from it, as the end of {@link #step} does. This copy keeps
     * its own parameters, kernels, input and attention; its time and its measurements are not touched. The two must have
     * the same lattice. After the load, {@link #state()} equals {@code src.state()} and the next step is the one
     * {@code src} would take, when both have the same parameters.
     */
    public void loadState(LaminartEquations src) {
        if (src.rows != rows || src.cols != cols || src.withV2 != withV2) throw new IllegalArgumentException("lattice or area mismatch");
        System.arraycopy(src.vPlus, 0, vPlus, 0, n);
        System.arraycopy(src.vMinus, 0, vMinus, 0, n);
        copyArea(src.v1, v1);
        if (withV2) copyArea(src.v2, v2);
        simpleCells();
        equilibria();
    }

    private static void copyArea(Area from, Area to) {
        System.arraycopy(from.m, 0, to.m, 0, from.m.length);
        System.arraycopy(from.z, 0, to.z, 0, from.z.length);
        System.arraycopy(from.s, 0, to.s, 0, from.s.length);
        System.arraycopy(from.hF, 0, to.hF, 0, from.hF.length);
    }

    /** Every state value of both areas and the LGN, for comparisons. */
    public double[] state() {
        int nk = n * K;
        var out = new double[2 * n + 2 * 7 * nk];
        System.arraycopy(vPlus, 0, out, 0, n);
        System.arraycopy(vMinus, 0, out, n, n);
        int o = 2 * n;
        for (var a : new Area[] {v1, v2}) for (var arr : new double[][] {a.m, a.z, a.s, a.x, a.y, a.c, a.hF}) {
            System.arraycopy(arr, 0, out, o, nk);
            o += nk;
        }
        return out;
    }
}
