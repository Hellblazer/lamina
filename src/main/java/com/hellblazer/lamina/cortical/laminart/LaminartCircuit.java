// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.kernel.Signal;
import com.hellblazer.lamina.cortical.layer.EquilibriumLayer;
import com.hellblazer.lamina.cortical.layer.Layer;
import com.hellblazer.lamina.cortical.layer.Layer23;
import com.hellblazer.lamina.cortical.layer.Shunt;
import com.hellblazer.lamina.cortical.module.AreaPair;
import com.hellblazer.lamina.cortical.module.CorticalModule;
import com.hellblazer.lamina.cortical.module.Projection;
import com.hellblazer.lamina.cortical.pathway.Habituated;
import com.hellblazer.lamina.cortical.pathway.Hill;
import com.hellblazer.lamina.cortical.pathway.Linear;
import com.hellblazer.lamina.cortical.pathway.Masking;
import com.hellblazer.lamina.cortical.pathway.Product;
import com.hellblazer.lamina.cortical.pathway.RateGate;
import com.hellblazer.lamina.cortical.pathway.Rectified;
import com.hellblazer.lamina.cortical.pathway.Source;
import com.hellblazer.lamina.cortical.pathway.SparseRows;
import com.hellblazer.lamina.cortical.pathway.Term;
import com.hellblazer.lamina.cortical.pathway.Total;
import com.hellblazer.lamina.cortical.pathway.WeightedSum;

/**
 * LAMINART on the laminar kit (RDR-095): Raizada & Grossberg 2001. V1 (eqs 1-21): the front end
 * ({@link LaminartFrontEnd}: retina, LGN, simple and complex cells), layer 6 x and the layer 4 pyramids y at
 * equilibrium (eqs 15 and 18, K55), the layer 4 interneurons m (eq 19, additive), the layer 2/3 pyramids z (eq 20)
 * and interneurons s (eq 21, additive). V2 (eqs 22-23, Phase 3): the same m, z, s, x and y with its own H kernel and
 * T+ scaled by 0.625, x and y fed by V1's F(z) (V12), and V1's x fed by V2's x (eq 14's V21 term). Stepped in stages
 * (K57). Kernels enter as data ({@link LaminartKernels}, one set per area). Built with no V2 kernels, the circuit is
 * V1 alone (Phase 2): the pair's upper area is empty and eq 14's V21 term is absent.
 *
 * <p>Slab layout per member, each variable {@code [cell][batch]} from its offset (offsets below are per member and
 * are multiplied by the batch). V1 state: v+ (n plane cells), v- (n), m, z, s, x, y, C (each nk = n K cells); V1
 * scratch: A (n), B (n), sum W- m, sum W+ m, sum H F(z), sum T+ s, sum T- s (each nk). V2 state: m, z, s, x, y; V2
 * scratch: sum W- m, sum W+ m, sum H F(z), sum T+ s, sum T- s. Input, shared by both areas: [u+]+ (n), [u-]+ (n), att
 * replicated over orientation (nk).
 */
public final class LaminartCircuit {

    // eqs 13-15
    static final float ALPHA = .5f; // eq 14 p. 23
    static final float PHI = 2f; // eq 14 p. 23
    static final float THETA_F = .2f; // eq 14 p. 23: Gamma of eq 13, printed with eq 14's parameters
    static final float V21 = 1f; // eq 14 p. 23
    // eqs 16-19
    static final float MU = 2f; // eq 16 p. 23
    static final float NU = 1.1f; // eq 16 p. 23
    static final int NEXP = 6; // eq 16 p. 23
    static final float ETA_PLUS = 2.1f; // eq 17 p. 24
    static final float ETA_MINUS = 1.5f; // eq 19 p. 24
    static final float DELTA_M = .01875f; // eq 19 p. 24
    // eqs 20-21
    static final float DELTA_Z = .0125f; // eq 20 p. 25
    static final float DELTA_S = 2.5f; // eq 21 p. 25
    static final float LAMBDA = 1.5f; // eq 20 p. 25
    static final float PSI = .5f; // eq 20 p. 25
    static final float A_EXCIT = 3f; // eq 20 p. 25
    static final float A_INHIB = .5f; // eq 21 p. 25
    // eqs 22-23
    static final float V12_6 = 1f; // eq 22 p. 25
    static final float V12_4 = 5f; // eq 23 p. 25
    static final float T_PLUS_V2_SCALE = .625f; // eq 20 p. 26: V2's T+ is V1's times 0.625, stated in the text under the T table
    static final float A_M = 2.5f; // engineering: RDR-101, Bhatt 2007 A.28's A_m: the competition gain of a K = 12 circuit built with no CrossOrientation
    static final int POOL_RADIUS = 2; // engineering: RDR-101, Li 1998 A.6's "within distance 2"
    /** The grid points within POOL_RADIUS of a cell on an unbounded lattice: the divisor of Li 1998 A.6's mean. */
    static final int POOL_CELLS = poolCells();
    static final float ATT_SD = 1.5f; // Fig 4 p. 26: sd 1.5 is text on p. 26, not Fig 4 (Fig 4 is not on p. 26); the tag form has no text; every attentional simulation (Figs 4, 5)
    static final float ATT_TWO_VAR = 2f * ATT_SD * ATT_SD; // Fig 4 p. 26: the Gaussian exp(-d^2 / (2 sd^2)); sd is text on p. 26, not Fig 4
    // T[r][k], r the source orientation, k the target
    static final float[][] T_PLUS = {{.9032f, .1282f}, // eq 20 p. 26
                                     {.1384f, .8443f}}; // eq 20 p. 26
    static final float[][] T_MINUS = {{.2719f, .0388f}, // eq 21 p. 26
                                      {.0428f, .2506f}}; // eq 21 p. 26

    /**
     * The levers of lamina-n9v (the capability setting, docs/laminart/capability/README.md), one factor or value each.
     * {@link #PRINT} holds the printed constants, and a circuit built with it is the printed circuit bit for bit (every
     * factor is exactly 1 and every value is the constant's own). {@code wPlusScale} and {@code wMinusScale} scale every tap
     * of the W+ (eq 18) and W- (eq 19) kernels, {@code hV1Scale} and {@code hV2Scale} every tap of the layer 2/3 H kernel
     * of that area (eq 20, and eq 21's drive), {@code tPlusV1Scale} the V1 T+ matrix, {@code tPlusV2Scale} V2's T+ as a factor
     * on the printed matrix (printed 0.625), {@code tMinusScale} the T- matrix of both areas, {@code psi} eq 20's psi,
     * {@code gamma} eq 13's Gamma (printed 0.2: every F, in both areas), {@code lambda} eq 20's lambda, {@code phi} eq 14's
     * and eq 22's phi, {@code cGain} a factor on the complex-cell output C of eq 12.
     */
    public record Options(float wPlusScale, float wMinusScale, float hV1Scale, float hV2Scale, float tPlusV1Scale,
                          float tPlusV2Scale, float tMinusScale, float psi, float gamma, float lambda, float phi,
                          float cGain) {
        public static final Options PRINT = new Options(1f, 1f, 1f, 1f, 1f, T_PLUS_V2_SCALE, 1f, PSI, THETA_F, LAMBDA, PHI, 1f);

        public Options {
            for (float v : new float[] {wPlusScale, wMinusScale, hV1Scale, hV2Scale, tPlusV1Scale, tPlusV2Scale, tMinusScale,
                                        psi, gamma, lambda, phi, cGain}) {
                if (!Float.isFinite(v) || v < 0f) throw new IllegalArgumentException("an option must be finite and not negative: " + v);
            }
        }

        public Options withWPlusScale(float v) { return new Options(v, wMinusScale, hV1Scale, hV2Scale, tPlusV1Scale, tPlusV2Scale, tMinusScale, psi, gamma, lambda, phi, cGain); }
        public Options withWMinusScale(float v) { return new Options(wPlusScale, v, hV1Scale, hV2Scale, tPlusV1Scale, tPlusV2Scale, tMinusScale, psi, gamma, lambda, phi, cGain); }
        public Options withHV1Scale(float v) { return new Options(wPlusScale, wMinusScale, v, hV2Scale, tPlusV1Scale, tPlusV2Scale, tMinusScale, psi, gamma, lambda, phi, cGain); }
        public Options withHV2Scale(float v) { return new Options(wPlusScale, wMinusScale, hV1Scale, v, tPlusV1Scale, tPlusV2Scale, tMinusScale, psi, gamma, lambda, phi, cGain); }
        public Options withTPlusV1Scale(float v) { return new Options(wPlusScale, wMinusScale, hV1Scale, hV2Scale, v, tPlusV2Scale, tMinusScale, psi, gamma, lambda, phi, cGain); }
        public Options withTPlusV2Scale(float v) { return new Options(wPlusScale, wMinusScale, hV1Scale, hV2Scale, tPlusV1Scale, v, tMinusScale, psi, gamma, lambda, phi, cGain); }
        public Options withTMinusScale(float v) { return new Options(wPlusScale, wMinusScale, hV1Scale, hV2Scale, tPlusV1Scale, tPlusV2Scale, v, psi, gamma, lambda, phi, cGain); }
        public Options withPsi(float v) { return new Options(wPlusScale, wMinusScale, hV1Scale, hV2Scale, tPlusV1Scale, tPlusV2Scale, tMinusScale, v, gamma, lambda, phi, cGain); }
        public Options withGamma(float v) { return new Options(wPlusScale, wMinusScale, hV1Scale, hV2Scale, tPlusV1Scale, tPlusV2Scale, tMinusScale, psi, v, lambda, phi, cGain); }
        public Options withLambda(float v) { return new Options(wPlusScale, wMinusScale, hV1Scale, hV2Scale, tPlusV1Scale, tPlusV2Scale, tMinusScale, psi, gamma, v, phi, cGain); }
        public Options withPhi(float v) { return new Options(wPlusScale, wMinusScale, hV1Scale, hV2Scale, tPlusV1Scale, tPlusV2Scale, tMinusScale, psi, gamma, lambda, v, cGain); }
        public Options withCGain(float v) { return new Options(wPlusScale, wMinusScale, hV1Scale, hV2Scale, tPlusV1Scale, tPlusV2Scale, tMinusScale, psi, gamma, lambda, phi, v); }
    }

    /**
     * The cross-orientation controls of RDR-101 at K = 12: {@code competitionGain} is A_m, the gain of eq 20's orientation
     * competition m (Bhatt 2007 A.28; Step 5), and {@code normalizationGain} is the fallback pooled normalization N's gain,
     * 0 (off) or 2.0 (Li 1998 A.6). A circuit at K = 2 takes {@code null}: it is the printed circuit, and a non-null cross there
     * throws. At K = 12 a null cross throws too; the controls off are {@code new CrossOrientation(0f, 0f)}.
     */
    public record CrossOrientation(float competitionGain, float normalizationGain) {
        public CrossOrientation {
            if (!Float.isFinite(competitionGain) || competitionGain < 0f || !Float.isFinite(normalizationGain) || normalizationGain < 0f) {
                throw new IllegalArgumentException("a gain must be finite and not negative: " + competitionGain + ", " + normalizationGain);
            }
        }
    }

    /** One area's m, z, s, x, y state offsets and its five scratch reductions, in cells per member. */
    private record Area(int m, int z, int s, int x, int y, int wMinusM, int wPlusM, int hF, int tPlusS, int tMinusS, int comp, int pool) {
        /**
         * Five state variables from {@code state} and five reductions from {@code scratch}, each nk cells; at K = 12 two more
         * after them: the orientation competition m of eq 20 and the fallback's pooled mean.
         */
        static Area at(int state, int scratch, int nk) {
            int z = state + nk, s = z + nk, x = s + nk, y = x + nk;
            int wPlus = scratch + nk, h = wPlus + nk, tPlus = h + nk, tMinus = tPlus + nk;
            return new Area(state, z, s, x, y, scratch, wPlus, h, tPlus, tMinus, tMinus + nk, tMinus + nk + nk);
        }
    }

    private final LaminartLattice lattice;
    private final int batch;
    private final int n;
    private final int nk;
    private final LaminartFrontEnd frontEnd;
    private final CorticalModule v1;
    private final CorticalModule v2;
    private final AreaPair pair;
    private final float[] input;
    // per-member offsets
    private final int vPlus, vMinus, c, a, bSum;
    private final Area one, two;
    private final int uPlus, uMinus, att;
    private final Signal hill;
    private final Options o;
    private final float[][] tPlus, tMinus; // [source][target]: the printed T at K = 2, else LaminartOrientations
    private final boolean twelve; // K = 12: the orientation competition (eq 20's m) is built
    private final float competitionGain, normalizationGain; // A_m and the fallback's gain; 0 at K = 2

    /** V1 alone (Phase 2). */
    public LaminartCircuit(LaminartLattice lattice, int batch, LaminartKernels kernels) {
        this(lattice, batch, kernels, null);
    }

    /** V1 and V2 (Phase 3); {@code v2Kernels} null for V1 alone. */
    public LaminartCircuit(LaminartLattice lattice, int batch, LaminartKernels v1Kernels, LaminartKernels v2Kernels) {
        this(lattice, batch, v1Kernels, v2Kernels, Options.PRINT);
    }

    /** V1 and V2 with the capability levers of {@code options}; {@link Options#PRINT} is the printed circuit. */
    public LaminartCircuit(LaminartLattice lattice, int batch, LaminartKernels v1Kernels, LaminartKernels v2Kernels,
                           Options options) {
        this(lattice, batch, v1Kernels, v2Kernels, options,
             lattice.orientations() == LaminartOrientations.TWELVE_ORIENTATIONS ? new CrossOrientation(A_M, 0f) : null);
    }

    /**
     * V1 and V2 with the capability levers of {@code options} and the cross-orientation controls of {@code cross} (RDR-101):
     * {@code cross} is null at K = 2, where a non-null one throws {@link IllegalArgumentException}, and required at K = 12,
     * where null throws it too (the shorter constructors pass A_m = {@value #A_M} and no fallback). A_m is {@code competitionGain};
     * the fallback pooled normalization is built only when {@code normalizationGain} is not 0.
     */
    public LaminartCircuit(LaminartLattice lattice, int batch, LaminartKernels v1Kernels, LaminartKernels v2Kernels,
                           Options options, CrossOrientation cross) {
        if (cross != null && lattice.orientations() == LaminartOrientations.PRINT_ORIENTATIONS) {
            throw new IllegalArgumentException("K = 2 is the printed circuit: it takes no cross-orientation controls, got " + cross);
        }
        if (cross == null && lattice.orientations() == LaminartOrientations.TWELVE_ORIENTATIONS) {
            throw new IllegalArgumentException("K = 12 takes its cross-orientation controls: a null CrossOrientation");
        }
        if (lattice.orientations() < T_PLUS.length) {
            throw new IllegalArgumentException("T is " + T_PLUS.length + " x " + T_PLUS.length + ", lattice has "
                                               + lattice.orientations() + " orientations");
        }
        // lamina-jho: K > 2 planes take the K-plane T and kernels of LaminartOrientations (engineering); K = 2 is the print
        this.tPlus = LaminartOrientations.tMatrix(T_PLUS, lattice.orientations());
        this.tMinus = LaminartOrientations.tMatrix(T_MINUS, lattice.orientations());
        this.o = options;
        this.twelve = cross != null;
        this.competitionGain = cross == null ? 0f : cross.competitionGain();
        this.normalizationGain = cross == null ? 0f : cross.normalizationGain();
        this.lattice = lattice;
        this.batch = batch;
        this.n = lattice.planeCells();
        this.nk = lattice.cells();
        this.frontEnd = new LaminartFrontEnd(lattice, batch, options.cGain());
        this.hill = Signal.hill(0f, NEXP, (float) Math.pow(NU, NEXP), false); // eq 16: mu w^n / (nu^n + w^n)

        vPlus = 0;
        vMinus = n;
        int m1 = vMinus + n;
        one = Area.at(m1, n + n, nk);
        c = one.y() + nk;
        a = 0;
        bSum = n;
        two = Area.at(0, 0, nk);
        uPlus = 0;
        uMinus = n;
        att = uMinus + n;
        this.input = new float[att * batch + nk * batch];
        boolean withV2 = v2Kernels != null;

        Layer lgnPlus = frontEnd.lgn(vPlus * batch, in(uPlus), sc(a), sc(bSum));
        Layer lgnMinus = frontEnd.lgn(vMinus * batch, in(uMinus), sc(a), sc(bSum));
        // eq 14 with V21 x_V2 (absent with no V2); eq 15: x = P / (1 + P)
        Term v21 = new Linear(V21, Source.otherCur(two.x() * batch));
        Term[] x1Drives = withV2
                          ? new Term[] {new Linear(ALPHA, cur(c)), new Rectified(o.phi(), cur(one.z()), o.gamma()),
                                        new Linear(1f, in(att)), v21}
                          : new Term[] {new Linear(ALPHA, cur(c)), new Rectified(o.phi(), cur(one.z()), o.gamma()),
                                        new Linear(1f, in(att))};
        // eq 18: y = (P - Q) / (1 + P + Q), P = C + eta+ x, Q = f(sum W+ m)
        Term[] y1Drives = {new Linear(1f, cur(c)), new Linear(ETA_PLUS, cur(one.x()))};
        Layer[] v1Layers = layers(one, x1Drives, y1Drives);
        WeightedSum[] fb = frontEnd.feedback(cur(one.x()), a * batch, bSum * batch);
        WeightedSum[] v1Sums = sums(one, v1Kernels, o.tPlusV1Scale(), o.hV1Scale());
        WeightedSum[] all1 = concat(fb, v1Sums);
        this.v1 = new CorticalModule(c + nk, scratchEnd(one), batch, new Total[0], all1, new Masking[0],
                                     concat(new Layer[] {lgnPlus, lgnMinus}, v1Layers));

        Projection projection;
        if (withV2) {
            // eq 22: x_V2 = P / (1 + P), P = V12^6 F(z_V1) + phi F(z_V2) + att
            Term v12x = new Rectified(V12_6, Source.otherCur(one.z() * batch), o.gamma());
            // eq 23: y_V2 = (P - Q) / (1 + P + Q), P = V12^4 F(z_V1) + eta+ x_V2, Q = f(sum W+ m_V2)
            Term v12y = new Rectified(V12_4, Source.otherCur(one.z() * batch), o.gamma());
            Term[] x2Drives = {v12x, new Rectified(o.phi(), cur(two.z()), o.gamma()), new Linear(1f, in(att))};
            Term[] y2Drives = {v12y, new Linear(ETA_PLUS, cur(two.x()))};
            this.v2 = new CorticalModule(two.y() + nk, scratchEnd(two), batch, new Total[0],
                                         sums(two, v2Kernels, o.tPlusV2Scale(), o.hV2Scale()), new Masking[0],
                                         layers(two, x2Drives, y2Drives));
            projection = new Projection(new Term[] {v12x, v12y}, new Term[] {v21}, new Habituated[0],
                                        new Habituated[0]);
        } else {
            this.v2 = new CorticalModule(0, 0, batch, new Total[0], new WeightedSum[0], new Masking[0], new Layer[0]);
            projection = new Projection(new Term[0], new Term[0], new Habituated[0], new Habituated[0]);
        }
        int cOff = c * batch, vp = vPlus * batch, vm = vMinus * batch;
        this.pair = new AreaPair(v1, v2, projection, (lo, up) -> frontEnd.simpleCells(lo, vp, vm, lo, cOff));
    }

    /** One area's m, z, s (integrated) and x, y (equilibrium), in that order. */
    private Layer[] layers(Area ar, Term[] xDrives, Term[] yDrives) {
        // eq 19, additive: -m + eta- x - m f(sum W- m)
        Layer layer4m = integrated(ar.m(), new Shunt(1f, 1f, 0f, 1f / DELTA_M, 0f),
                                   new Term[] {new Linear(ETA_MINUS, cur(ar.x()))},
                                   new Term[] {new Hill(MU, sc(ar.wMinusM()), hill)});
        // eq 20: -z + (1 - z)(lambda [y]+ + sum H F(z) + a_excit att) - (z + psi) sum_r T+ s
        Layer layer23z = integrated(ar.z(), new Shunt(1f, 1f, o.psi(), 1f / DELTA_Z),
                                    new Term[] {new Rectified(o.lambda(), cur(ar.y()), 0f), new Linear(1f, sc(ar.hF())),
                                                new Linear(A_EXCIT, in(att))},
                                    z23Inhibition(ar));
        // eq 21, additive: -s + sum H F(z) + a_inhib att - s sum_r T- s
        Layer layer23s = integrated(ar.s(), new Shunt(1f, 1f, 0f, 1f / DELTA_S, 0f),
                                    new Term[] {new Linear(1f, sc(ar.hF())), new Linear(A_INHIB, in(att))},
                                    new Term[] {new Linear(1f, sc(ar.tMinusS()))});
        Layer layer6 = new EquilibriumLayer(ar.x() * batch, nk, new Shunt(1f, 1f, 0f, 1f), xDrives, new Term[0]);
        Layer layer4y = new EquilibriumLayer(ar.y() * batch, nk, new Shunt(1f, 1f, 1f, 1f), yDrives,
                                             new Term[] {new Hill(MU, sc(ar.wPlusM()), hill)});
        return new Layer[] {layer4m, layer23z, layer23s, layer6, layer4y};
    }

    /** The end of one area's scratch: its five reductions, and at K = 12 the competition's and, with the fallback, the pool's. */
    private int scratchEnd(Area ar) { return (twelve ? (normalizationGain != 0f ? ar.pool() : ar.comp()) : ar.tMinusS()) + nk; }

    /**
     * Eq 20's inhibition (z + psi)(sum_r T+_rk s_r + m_k + N): at K = 12 m_k is the orientation competition (Bhatt 2007 A.28,
     * its reduction {@code comp}) and N the fallback (Li 1998 A.6 read as shunting, {@code gain (pool)^2}), each its own term.
     */
    private Term[] z23Inhibition(Area ar) {
        if (!twelve) return new Term[] {new Linear(1f, sc(ar.tPlusS()))};
        return normalizationGain == 0f
               ? new Term[] {new Linear(1f, sc(ar.tPlusS())), new Linear(1f, sc(ar.comp()))}
               : new Term[] {new Linear(1f, sc(ar.tPlusS())), new Linear(1f, sc(ar.comp())),
                             new Product(normalizationGain, sc(ar.pool()), sc(ar.pool()))};
    }

    /** One area's reductions: sum W- m, sum W+ m, sum H F(z) (same orientation at K = 2, every source plane at K = 12), sum T+ s (scaled), sum T- s. */
    private WeightedSum[] sums(Area ar, LaminartKernels kernels, float tPlusScale, float hScale) {
        int wr = kernels.wRadius(), hr = kernels.hRadius();
        double wp = o.wPlusScale(), wm = o.wMinusScale(), hs = hScale, tm = o.tMinusScale();
        boolean crossH = lattice.orientations() == LaminartOrientations.TWELVE_ORIENTATIONS;
        WeightedSum[] five = new WeightedSum[] {
        new WeightedSum(new Linear(1f, cur(ar.m())), lattice.orientedRows(wr, (r, k, dr, dc) -> wm * kernels.wMinus().at(r, k, dr, dc)),
                        ar.wMinusM() * batch),
        new WeightedSum(new Linear(1f, cur(ar.m())), lattice.orientedRows(wr, (r, k, dr, dc) -> wp * kernels.wPlus().at(r, k, dr, dc)),
                        ar.wPlusM() * batch),
        new WeightedSum(new Rectified(1f, cur(ar.z()), o.gamma()), // F(z), eq 13
                        lattice.orientedRows(hr, (r, k, dr, dc) -> r == k || crossH ? hs * kernels.h().at(r, k, dr, dc) : 0), // K = 12: H crosses planes (RDR-101 Step 4)
                        ar.hF() * batch),
        new WeightedSum(new Linear(1f, cur(ar.s())),
                        lattice.orientedRows(0, (r, k, dr, dc) -> tPlusScale * tPlus[r][k]), ar.tPlusS() * batch),
        new WeightedSum(new Linear(1f, cur(ar.s())), lattice.orientedRows(0, (r, k, dr, dc) -> tm * tMinus[r][k]),
                        ar.tMinusS() * batch)};
        if (!twelve) return five;
        // eq 20's m (RDR-101): m_k = A_m sum_{r,p,q} w_m'(r, k) G_1(p - i, q - j) F(z_pqr), Bhatt 2007 A.28 with A.19 (omega_m) and A.3
        double[][] profile = LaminartOrientations.competitionProfile(lattice.orientations(), LaminartOrientations.OMEGA_M);
        double am = competitionGain;
        WeightedSum comp = new WeightedSum(new Rectified(1f, cur(ar.z()), o.gamma()), // F(z), eq 13
                                           lattice.orientedRows(LaminartOrientations.G1_RADIUS,
                                                                (r, k, dr, dc) -> am * profile[r][k] * LaminartOrientations.gaussian1(dr, dc)),
                                           ar.comp() * batch);
        if (normalizationGain == 0f) return concat(five, new WeightedSum[] {comp});
        // the fallback's pool (Li 1998 A.6): the mean over the cells within distance 2 of sum_r F(z), broadcast to every plane
        int r2 = POOL_RADIUS * POOL_RADIUS;
        SparseRows reach = lattice.orientedRows(POOL_RADIUS, (r, k, dr, dc) -> dr * dr + dc * dc <= r2 ? 1.0 : 0.0);
        float[] mean = new float[reach.rows()];
        java.util.Arrays.fill(mean, 1f / POOL_CELLS); // a constant: the stimuli are on black, so a cell beyond the lattice's border holds F(z) = 0 and still counts in the mean (lamina-dph)
        WeightedSum pool = new WeightedSum(new Rectified(1f, cur(ar.z()), o.gamma()), reach, mean, ar.pool() * batch);
        return concat(five, new WeightedSum[] {comp, pool});
    }

    private static int poolCells() {
        int count = 0;
        for (int dr = -POOL_RADIUS; dr <= POOL_RADIUS; dr++) for (int dc = -POOL_RADIUS; dc <= POOL_RADIUS; dc++) if (dr * dr + dc * dc <= POOL_RADIUS * POOL_RADIUS) count++;
        return count;
    }

    private static <T> T[] concat(T[] p, T[] q) {
        T[] out = java.util.Arrays.copyOf(p, p.length + q.length);
        System.arraycopy(q, 0, out, p.length, q.length);
        return out;
    }

    private Layer23 integrated(int offset, Shunt shunt, Term[] drives, Term[] inhibition) {
        return new Layer23(offset * batch, nk, shunt, drives, inhibition, new Habituated[0],
                           RateGate.none(Source.cur(offset * batch)));
    }

    private Source cur(int offset) { return Source.cur(offset * batch); }

    private Source sc(int offset) { return Source.scratch(offset * batch); }

    private Source in(int offset) { return Source.input(offset * batch); }

    /**
     * Load member b's stimulus: the retina's [u+]+ and [u-]+ from {@code image} (rows x cols, already scaled by the
     * figure's input strength), and attention {@code peak exp(-d^2 / (2 sd^2))} centred at (row, col), replicated over
     * orientation (0 peak for none). The equilibria are solved again from the current state before the next step.
     */
    public void stimulus(float[] image, int b, float peak, float row, float col) {
        pair.invalidate();
        float[] um = new float[n * batch];
        float[] up = new float[n * batch];
        frontEnd.retina(image, b, up, um, 0);
        for (int j = 0; j < n; j++) {
            input[uPlus * batch + j * batch + b] = up[j * batch + b];
            input[uMinus * batch + j * batch + b] = um[j * batch + b];
        }
        attention(lattice, input, att * batch, batch, b, peak, row, col);
    }

    /**
     * Write member b's attention, {@code peak exp(-d^2 / (2 sd^2))} at distance d from (row, col), into
     * {@code input} from {@code from}, [cell][batch], the same value in every orientation's plane (0 for peak 0).
     */
    static void attention(LaminartLattice lattice, float[] input, int from, int batch, int b, float peak, float row,
                          float col) {
        for (int k = 0; k < lattice.orientations(); k++) {
            for (int r = 0; r < lattice.rows(); r++) {
                for (int q = 0; q < lattice.cols(); q++) {
                    float dr = r - row, dc = q - col, d2 = dr * dr + dc * dc;
                    float v = peak == 0f ? 0f : (float) (peak * Math.exp(-d2 / ATT_TWO_VAR));
                    input[from + lattice.index(r, q, k) * batch + b] = v;
                }
            }
        }
    }

    /** Solve the equilibria and the chain from the current state (t = 0); the first step does it if not called. */
    public void solve() { pair.solveEquilibria(input); }

    public void step(float dt) { pair.step(input, dt); }

    public CorticalModule v1() { return v1; }

    /** V2's module; empty (no state) for V1 alone. */
    public CorticalModule v2() { return v2; }

    public AreaPair pair() { return pair; }

    public float[] input() { return input; }

    public int batch() { return batch; }

    /** Per-member offsets of V1's state variables, in cells: v+, v-, m, z, s, x, y, C. */
    public int[] stateOffsets() { return new int[] {vPlus, vMinus, one.m(), one.z(), one.s(), one.x(), one.y(), c}; }

    /** Per-member offsets of V2's state variables, in cells: m, z, s, x, y. */
    public int[] v2StateOffsets() { return new int[] {two.m(), two.z(), two.s(), two.x(), two.y()}; }

    /** Per-member offsets of V2's scratch reductions, in cells: sum W- m, sum W+ m, sum H F(z), T+ s, T- s. */
    public int[] v2ScratchOffsets() {
        return new int[] {two.wMinusM(), two.wPlusM(), two.hF(), two.tPlusS(), two.tMinusS()};
    }

    /**
     * Per-member offsets, in cells, of the K = 12 reductions of eq 20's inhibition: V1's m, V2's m, V1's pooled mean and V2's pooled
     * mean; -1 where the circuit has none (K = 2; the pools without the fallback).
     */
    public int[] competitionScratchOffsets() {
        int pool = twelve && normalizationGain != 0f ? 1 : 0;
        return new int[] {twelve ? one.comp() : -1, twelve ? two.comp() : -1, pool == 1 ? one.pool() : -1, pool == 1 ? two.pool() : -1};
    }

    /** Per-member offsets of V1's scratch reductions, in cells: A, B, sum W- m, sum W+ m, sum H F(z), T+ s, T- s. */
    public int[] scratchOffsets() {
        return new int[] {a, bSum, one.wMinusM(), one.wPlusM(), one.hF(), one.tPlusS(), one.tMinusS()};
    }
}
