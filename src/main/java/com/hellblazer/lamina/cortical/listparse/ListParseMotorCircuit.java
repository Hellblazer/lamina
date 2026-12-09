// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import com.hellblazer.lamina.cortical.layer.Layer;
import com.hellblazer.lamina.cortical.layer.Layer6;
import com.hellblazer.lamina.cortical.layer.Shunt;
import com.hellblazer.lamina.cortical.module.AreaPair;
import com.hellblazer.lamina.cortical.module.CorticalModule;
import com.hellblazer.lamina.cortical.module.Projection;
import com.hellblazer.lamina.cortical.pathway.Habituated;
import com.hellblazer.lamina.cortical.pathway.Linear;
import com.hellblazer.lamina.cortical.pathway.Modulatory;
import com.hellblazer.lamina.cortical.pathway.OffSurround;
import com.hellblazer.lamina.cortical.pathway.Product;
import com.hellblazer.lamina.cortical.pathway.RateGate;
import com.hellblazer.lamina.cortical.pathway.Rectified;
import com.hellblazer.lamina.cortical.pathway.Source;
import com.hellblazer.lamina.cortical.pathway.Term;
import com.hellblazer.lamina.cortical.pathway.Total;
import com.hellblazer.lamina.cortical.pathway.WeightedSum;
import com.hellblazer.lamina.cortical.pathway.Masking;

import static com.hellblazer.lamina.cortical.pathway.Source.cur;
import static com.hellblazer.lamina.cortical.pathway.Source.otherCur;
import static com.hellblazer.lamina.cortical.pathway.Source.scratch;

/**
 * LIST PARSE motor working memory, trajectory generator and motor volition (Grossberg &amp; Pearson 2008, A.6-A.9, eqs
 * 9-21) on the laminar kit: two areas joined by an {@link AreaPair}, stepped as the storage side is, one simultaneous
 * explicit Euler step. The cognitive working memory's layer 6 gradient Y and the volitional signal V_m are the pair's
 * external input, {@code [item][batch]} for Y then {@code [batch]} for V_m.
 *
 * <ul>
 *   <li>Plan area (lower): F ({@link MotorPlanField}, eq 9), Q (eq 13), S ({@link PlanSelectionField}, eq 14) and T
 *       (eq 15).</li>
 *   <li>Trajectory and volition area (upper): D (eq 16), P ({@link PresentPosition}, eq 17), G (eq 18), A and B
 *       (eqs 19 and 20, the sum of the outflow velocities {@code G sum_i [D_i]+} a {@link Total}), R (eq 21).</li>
 * </ul>
 *
 * <p>Q, T, D, G, A, B and R are linear or shunting leaky integrators and are {@link Layer6} populations over kit
 * terms ({@link Linear}, {@link Rectified}, {@link Product}), the additive ones at {@code e = 0}; only F, S and P
 * need a role of their own. Per-member state is the plan slab {@code [F][Q][S][T]} then the trajectory slab
 * {@code [D][P][G][A][B][R]}; each slab is {@code [variable][cell][batch]}. The step reads the area states of one
 * time point.
 */
public final class ListParseMotorCircuit {

    private final int items;
    private final int batch;
    private final MotorParams params;
    private final AreaPair areas;
    private final float[] input;

    // plan area cell offsets of the variables
    private static final int F_AT = 0; // engineering: slab layout
    private final int qAt;
    private final int sAt;
    private final int tAt;
    // trajectory area cell offsets
    private static final int D_AT = 0; // engineering: slab layout
    private final int pAt;
    private final int gAt;
    private final int aAt;
    private final int bAt;
    private final int rAt;

    public ListParseMotorCircuit(int items, int batch, MotorParams params) {
        if (items < 1 || batch < 1) {
            throw new IllegalArgumentException("items " + items + ", batch " + batch);
        }
        this.items = items;
        this.batch = batch;
        this.params = params;
        int n = items, B = batch;
        this.qAt = n;
        this.sAt = 2 * n; // engineering: slab layout
        this.tAt = 3 * n; // engineering: slab layout
        this.pAt = n;
        this.gAt = 2 * n; // engineering: slab layout
        this.aAt = 2 * n + 1; // engineering: slab layout
        this.bAt = 2 * n + 2; // engineering: slab layout
        this.rAt = 2 * n + 3; // engineering: slab layout
        int rows = n + 1; // Y rows, then the V_m row
        this.input = new float[rows * B]; // Y [item][batch], then V_m [batch]
        int vmAt = n * B;

        // ---- plan area: F, Q, S, T ----
        Layer fLayer = new MotorPlanField(F_AT * B, n, qAt * B, sAt * B, tAt * B, gAt * B, 0, B, params);
        Layer qLayer = leaky(qAt * B, n, 1f, 1f, 1f, 0f, new Term[] {new Linear(1f, cur(F_AT * B))}); // eq 13
        Layer sLayer = new PlanSelectionField(sAt * B, n, F_AT * B, rAt * B, B, params.competitionFloor());
        Layer tLayer = leaky(tAt * B, n, MotorParams.T_DECAY, 1f, 1f, 1f, // eq 15: shunting, floor 0
                             new Term[] {new Rectified(MotorParams.T_DRIVE, cur(sAt * B), MotorParams.S_THRESHOLD)});
        CorticalModule plan = new CorticalModule(4 * n, 1, B, // engineering: slab layout
                                                 new Total[0], new WeightedSum[0], new Masking[0],
                                                 new Layer[] {fLayer, qLayer, sLayer, tLayer});

        // ---- trajectory and volition area: D, P, G, A, B, R ----
        int sumD = 0; // scratch: sum_i [D_i]+
        Layer dLayer = leaky(D_AT * B, n, 1f, 1f, 1f, 0f, // eq 16: -D + [T]+ - P
                             new Term[] {new Rectified(1f, otherCur(tAt * B), 0f), new Linear(-1f, cur(pAt * B))});
        Layer pLayer = new PresentPosition(pAt * B, n, D_AT * B, gAt * B);
        Layer gLayer = leaky(gAt * B, 1, 1f, 1f, 1f, 0f, new Term[] {new Linear(1f, Source.input(vmAt))}); // eq 18
        Term velocity = new Product(1f, scratch(sumD * B), cur(gAt * B)); // G sum_i [D_i]+
        Layer aLayer = leaky(aAt * B, 1, params.rateDecay(), 1f, 1f / MotorParams.PHI, 0f, new Term[] {velocity}); // eq 19
        Layer bLayer = leaky(bAt * B, 1, params.rateDecay(), 1f, 1f / MotorParams.THETA, 0f, new Term[] {velocity}); // eq 20
        Layer rLayer = leaky(rAt * B, 1, 1f, 1f, 1f, 0f, // eq 21: -R + V_m + 10 (B - A)
                             new Term[] {new Linear(1f, Source.input(vmAt)),
                                         new Linear(MotorParams.REHEARSAL_GAIN, cur(bAt * B)),
                                         new Linear(-MotorParams.REHEARSAL_GAIN, cur(aAt * B))});
        Total velocitySum = new Total(new Term[] {new Rectified(1f, cur(D_AT * B), 0f)}, n, sumD * B);
        CorticalModule trajectory = new CorticalModule(2 * n + 4, 1, B, // engineering: slab layout
                                                       new Total[] {velocitySum}, new WeightedSum[0],
                                                       new Masking[0],
                                                       new Layer[] {dLayer, pLayer, gLayer, aLayer, bLayer, rLayer});
        this.areas = new AreaPair(plan, trajectory, new Projection(new Term[0], new Term[0], new Habituated[0],
                                                                    new Habituated[0]));
    }

    /**
     * A leaky integrator over kit terms: {@code timeScale dx/dt = -decay x + (1 - e x) P - (x + floor) 0}. With
     * {@code e = 0} the drive is additive (eqs 13, 16, 18-21); with {@code e = 1} and floor 0 it is the shunting
     * form of eq 15.
     */
    private static Layer leaky(int offset, int cells, float decay, float ceiling, float timeScale, float e, Term[] drives) {
        return new Layer6(offset, cells, new Shunt(decay, ceiling, 0f, timeScale, e), drives, new Modulatory[0],
                          new OffSurround[0], new Habituated[0], RateGate.none(cur(offset)));
    }

    public MotorParams params() { return params; }

    public int items() { return items; }

    public int batch() { return batch; }

    /** The external input: Y {@code [item][batch]} then V_m {@code [batch]} (at index {@code items * batch}). Write it before each step. */
    public float[] input() { return input; }

    /** Set member b's volitional signal V_m. */
    public void setVolition(int b, float vm) { input[items * batch + b] = vm; }

    public CorticalModule plan() { return areas.lower(); }

    public CorticalModule trajectory() { return areas.upper(); }

    /** One simultaneous explicit Euler step of both areas. */
    public void step(float dt) { areas.step(input, dt); }

    /** Every motor variable 0. */
    public void reset() {
        java.util.Arrays.fill(areas.lower().state(), 0f);
        java.util.Arrays.fill(areas.upper().state(), 0f);
    }

    public float f(int i, int b) { return areas.lower().state()[F_AT * batch + i * batch + b]; }

    public float q(int i, int b) { return areas.lower().state()[qAt * batch + i * batch + b]; }

    public float s(int i, int b) { return areas.lower().state()[sAt * batch + i * batch + b]; }

    public float t(int i, int b) { return areas.lower().state()[tAt * batch + i * batch + b]; }

    public float d(int i, int b) { return areas.upper().state()[D_AT * batch + i * batch + b]; }

    public float p(int i, int b) { return areas.upper().state()[pAt * batch + i * batch + b]; }

    public float g(int b) { return areas.upper().state()[gAt * batch + b]; }

    public float a(int b) { return areas.upper().state()[aAt * batch + b]; }

    public float bEstimator(int b) { return areas.upper().state()[bAt * batch + b]; }

    public float r(int b) { return areas.upper().state()[rAt * batch + b]; }

    /** Cognitive-to-motor gate {@code 1 - f4(G)} of eq 9 for member b: 1 open, 0 closed. */
    public float gate(int b) {
        return MotorParams.gate(g(b), params.gateExponent(), params.f4H2());
    }
}
