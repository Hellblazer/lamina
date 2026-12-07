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
import com.hellblazer.lamina.cortical.pathway.RateGate;
import com.hellblazer.lamina.cortical.pathway.Rectified;
import com.hellblazer.lamina.cortical.pathway.Source;
import com.hellblazer.lamina.cortical.pathway.Term;
import com.hellblazer.lamina.cortical.pathway.Total;
import com.hellblazer.lamina.cortical.pathway.WeightedSum;

/**
 * LAMINART's V1 on the laminar kit (RDR-095 Phase 2): Raizada & Grossberg 2001, eqs 1-21. The front end
 * ({@link LaminartFrontEnd}: retina, LGN, simple and complex cells), layer 6 x and the layer 4 pyramids y at
 * equilibrium (eqs 15 and 18, K55), the layer 4 interneurons m (eq 19, additive), the layer 2/3 pyramids z (eq 20)
 * and interneurons s (eq 21, additive), stepped in stages (K57). Kernels enter as data ({@link LaminartKernels}).
 * One area: no V2 exists, so eq 14's V21 x_V2 term is absent, and the pair's upper area is empty.
 *
 * <p>Slab layout per member, each variable {@code [cell][batch]} from its offset (offsets below are per member and
 * are multiplied by the batch): state v+ (n plane cells), v- (n), m, z, s, x, y, C (each nk = n K cells); scratch A
 * (n), B (n), sum W- m, sum W+ m, sum H F(z), sum T+ s, sum T- s (each nk); input [u+]+ (n), [u-]+ (n), att
 * replicated over orientation (nk).
 */
public final class LaminartCircuit {

    // eqs 13-15
    static final float ALPHA = .5f; // eq 14 p. 23
    static final float PHI = 2f; // eq 14 p. 23
    static final float THETA_F = .2f; // eq 13 p. 22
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
    static final float ATT_SD = 1.5f; // Fig 4 p. 26
    static final float ATT_TWO_VAR = 2f * ATT_SD * ATT_SD; // Fig 4 p. 26: the Gaussian exp(-d^2 / (2 sd^2))
    // T[r][k], r the source orientation, k the target
    static final float[][] T_PLUS = {{.9032f, .1282f}, // eq 20 p. 26
                                     {.1384f, .8443f}}; // eq 20 p. 26
    static final float[][] T_MINUS = {{.2719f, .0388f}, // eq 21 p. 26
                                      {.0428f, .2506f}}; // eq 21 p. 26

    private final LaminartLattice lattice;
    private final int batch;
    private final int n;
    private final int nk;
    private final LaminartFrontEnd frontEnd;
    private final CorticalModule v1;
    private final AreaPair pair;
    private final float[] input;
    // per-member offsets
    private final int vPlus, vMinus, m, z, s, x, y, c;
    private final int a, bSum, wMinusM, wPlusM, hF, tPlusS, tMinusS;
    private final int uPlus, uMinus, att;

    public LaminartCircuit(LaminartLattice lattice, int batch, LaminartKernels kernels) {
        if (lattice.orientations() != T_PLUS.length) {
            throw new IllegalArgumentException("T is " + T_PLUS.length + " x " + T_PLUS.length + ", lattice has "
                                               + lattice.orientations() + " orientations");
        }
        this.lattice = lattice;
        this.batch = batch;
        this.n = lattice.planeCells();
        this.nk = lattice.cells();
        this.frontEnd = new LaminartFrontEnd(lattice, batch);

        vPlus = 0;
        vMinus = n;
        m = vMinus + n;
        z = m + nk;
        s = z + nk;
        x = s + nk;
        y = x + nk;
        c = y + nk;
        int stateSize = c + nk;
        a = 0;
        bSum = n;
        wMinusM = bSum + n;
        wPlusM = wMinusM + nk;
        hF = wPlusM + nk;
        tPlusS = hF + nk;
        tMinusS = tPlusS + nk;
        int scratchSize = tMinusS + nk;
        uPlus = 0;
        uMinus = n;
        att = uMinus + n;
        this.input = new float[att * batch + nk * batch];

        Signal hill = Signal.hill(0f, NEXP, (float) Math.pow(NU, NEXP), false); // eq 16: mu w^n / (nu^n + w^n)
        Layer lgnPlus = frontEnd.lgn(vPlus * batch, in(uPlus), sc(a), sc(bSum));
        Layer lgnMinus = frontEnd.lgn(vMinus * batch, in(uMinus), sc(a), sc(bSum));
        // eq 19, additive: -m + eta- x - m f(sum W- m)
        Layer layer4m = integrated(m, new Shunt(1f, 1f, 0f, 1f / DELTA_M, 0f), new Term[] {new Linear(ETA_MINUS, cur(x))},
                                   new Term[] {new Hill(MU, sc(wMinusM), hill)});
        // eq 20: -z + (1 - z)(lambda [y]+ + sum H F(z) + a_excit att) - (z + psi) sum_r T+ s
        Layer layer23z = integrated(z, new Shunt(1f, 1f, PSI, 1f / DELTA_Z),
                                    new Term[] {new Rectified(LAMBDA, cur(y), 0f), new Linear(1f, sc(hF)),
                                                new Linear(A_EXCIT, in(att))},
                                    new Term[] {new Linear(1f, sc(tPlusS))});
        // eq 21, additive: -s + sum H F(z) + a_inhib att - s sum_r T- s
        Layer layer23s = integrated(s, new Shunt(1f, 1f, 0f, 1f / DELTA_S, 0f),
                                    new Term[] {new Linear(1f, sc(hF)), new Linear(A_INHIB, in(att))},
                                    new Term[] {new Linear(1f, sc(tMinusS))});
        // eq 15: x = P / (1 + P), P = alpha C + phi F(z) + att (eq 14; no V21 x_V2 in one area)
        Layer layer6 = new EquilibriumLayer(x * batch, nk, new Shunt(1f, 1f, 0f, 1f),
                                            new Term[] {new Linear(ALPHA, cur(c)), new Rectified(PHI, cur(z), THETA_F),
                                                        new Linear(1f, in(att))},
                                            new Term[0]);
        // eq 18: y = (P - Q) / (1 + P + Q), P = C + eta+ x, Q = f(sum W+ m)
        Layer layer4y = new EquilibriumLayer(y * batch, nk, new Shunt(1f, 1f, 1f, 1f),
                                             new Term[] {new Linear(1f, cur(c)), new Linear(ETA_PLUS, cur(x))},
                                             new Term[] {new Hill(MU, sc(wPlusM), hill)});

        WeightedSum[] fb = frontEnd.feedback(cur(x), a * batch, bSum * batch);
        int wr = kernels.wRadius(), hr = kernels.hRadius();
        WeightedSum[] sums = {fb[0], fb[1],
                              new WeightedSum(new Linear(1f, cur(m)), lattice.orientedRows(wr, kernels.wMinus()),
                                              wMinusM * batch),
                              new WeightedSum(new Linear(1f, cur(m)), lattice.orientedRows(wr, kernels.wPlus()),
                                              wPlusM * batch),
                              new WeightedSum(new Rectified(1f, cur(z), THETA_F), // F(z), eq 13
                                              lattice.orientedRows(hr, (r, k, dr, dc) -> r == k ? kernels.h().at(r, k, dr, dc) : 0),
                                              hF * batch),
                              new WeightedSum(new Linear(1f, cur(s)),
                                              lattice.orientedRows(0, (r, k, dr, dc) -> T_PLUS[r][k]), tPlusS * batch),
                              new WeightedSum(new Linear(1f, cur(s)),
                                              lattice.orientedRows(0, (r, k, dr, dc) -> T_MINUS[r][k]), tMinusS * batch)};
        this.v1 = new CorticalModule(stateSize, scratchSize, batch, new Total[0], sums, new Masking[0],
                                     new Layer[] {lgnPlus, lgnMinus, layer4m, layer23z, layer23s, layer6, layer4y});
        CorticalModule none = new CorticalModule(0, 0, batch, new Total[0], new WeightedSum[0], new Masking[0],
                                                 new Layer[0]);
        int cOff = c * batch, vp = vPlus * batch, vm = vMinus * batch;
        this.pair = new AreaPair(v1, none, new Projection(new Term[0], new Term[0], new Habituated[0], new Habituated[0]),
                                 (lo, up) -> frontEnd.simpleCells(lo, vp, vm, lo, cOff));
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
        for (int k = 0; k < lattice.orientations(); k++) {
            for (int r = 0; r < lattice.rows(); r++) {
                for (int q = 0; q < lattice.cols(); q++) {
                    float dr = r - row, dc = q - col, d2 = dr * dr + dc * dc;
                    float v = peak == 0f ? 0f : (float) (peak * Math.exp(-d2 / ATT_TWO_VAR));
                    input[(att + lattice.index(r, q, k)) * batch + b] = v;
                }
            }
        }
    }

    /** Solve the equilibria and the chain from the current state (t = 0); the first step does it if not called. */
    public void solve() { pair.solveEquilibria(input); }

    public void step(float dt) { pair.step(input, dt); }

    public CorticalModule v1() { return v1; }

    public AreaPair pair() { return pair; }

    public float[] input() { return input; }

    public int batch() { return batch; }

    /** Per-member offsets of the state variables, in cells: v+, v-, m, z, s, x, y, C. */
    public int[] stateOffsets() { return new int[] {vPlus, vMinus, m, z, s, x, y, c}; }

    /** Per-member offsets of the scratch reductions, in cells: A, B, sum W- m, sum W+ m, sum H F(z), T+ s, T- s. */
    public int[] scratchOffsets() { return new int[] {a, bSum, wMinusM, wPlusM, hF, tPlusS, tMinusS}; }
}
