// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.store;

import com.hellblazer.lamina.cortical.layer.Layer;
import com.hellblazer.lamina.cortical.layer.Layer4;
import com.hellblazer.lamina.cortical.layer.Layer6;
import com.hellblazer.lamina.cortical.layer.Shunt;
import com.hellblazer.lamina.cortical.module.AreaPair;
import com.hellblazer.lamina.cortical.module.CorticalModule;
import com.hellblazer.lamina.cortical.module.Projection;
import com.hellblazer.lamina.cortical.pathway.Habituated;
import com.hellblazer.lamina.cortical.pathway.Linear;
import com.hellblazer.lamina.cortical.pathway.Masking;
import com.hellblazer.lamina.cortical.pathway.Modulatory;
import com.hellblazer.lamina.cortical.pathway.OffSurround;
import com.hellblazer.lamina.cortical.pathway.RateGate;
import com.hellblazer.lamina.cortical.pathway.Source;
import com.hellblazer.lamina.cortical.pathway.Term;
import com.hellblazer.lamina.cortical.pathway.Total;
import com.hellblazer.lamina.cortical.pathway.WeightedSum;

import java.util.Arrays;

/**
 * The STORE 1 and STORE 2 working memory of Bradski, Carpenter and Grossberg (1994, Biological Cybernetics 71,
 * 469-480) on the kit (RDR-107). Two populations of one cell per item, in one module:
 *
 * <pre>
 * F1, eq 7 p. 473 (eq 2 p. 472 at B = 0):   dx_i/dt = (A I_i + y_i - x_i x - B x_i) I
 * F2, eq 3 p. 472:                          dy_i/dt = (x_i - y_i) I^c,   I^c = 1 - I
 * x = sum of x_k over every cell, cell i included;   I = sum of I_k;   x_i(0) = y_i(0) = 0
 * </pre>
 *
 * <p>F1 is a {@link Layer4} and F2 a {@link Layer6}, each with the additive form of the shunt (e = 0); the
 * laminar names of those roles are labels here, as they are for the item store of KG14, which is the same
 * construction. The inhibition of F1 is the full total of x, read through an off-surround with no terms of its
 * own: a surround that listed x would leave out the cell's own activity and lose the x_i x_i part of eq 2. The
 * factors I and I^c are rate gates over the total of the input, so x moves only while an input is on and y only
 * between inputs. B = 0 is STORE 1. "STORE 2" here is the paper's name for the form with decay B; KG14's
 * documents use the same words for their own item working memory.
 *
 * <p>The upper module carries no population; a circuit on the kit steps through an {@link AreaPair}. STORE 0 and
 * STORE 3 are not built here.
 */
public final class StoreCircuit {

    private static final int S_ITOT = 0;
    private static final int S_XTOT = 1;

    private final StoreParams params;
    private final int batch, items;
    private final int yAt;
    private final float[] input;
    private final AreaPair areas;

    public StoreCircuit(StoreParams p, int batch) {
        if (batch < 1) {
            throw new IllegalArgumentException("batch " + batch);
        }
        this.params = p;
        this.batch = batch;
        this.items = p.items();
        this.yAt = items;
        this.input = new float[items * batch];
        int n = items;
        Source inputTotal = Source.scratch(S_ITOT * batch), xTotal = Source.scratch(S_XTOT * batch);
        Source x = Source.cur(0), y = Source.cur(yAt * batch);

        Layer4 f1 = new Layer4(0, n, new Shunt(p.b(), 1f, 0f, 1f, 0f),
                               new Term[] {new Linear(p.a(), Source.input(0)), new Linear(1f, y)},
                               new OffSurround(1f, xTotal, new Term[0]), new Habituated[0],
                               new RateGate(inputTotal, 0f, 1f));
        Layer6 f2 = new Layer6(yAt * batch, n, new Shunt(1f, 1f, 0f, 1f, 0f), new Term[] {new Linear(1f, x)},
                               new Modulatory[0], new OffSurround[0], new Habituated[0],
                               new RateGate(inputTotal, 1f, -1f));
        CorticalModule lower = new CorticalModule(
            n + n, S_XTOT + 1, batch,
            new Total[] {new Total(new Term[] {new Linear(1f, Source.input(0))}, n, S_ITOT * batch),
                         new Total(new Term[] {new Linear(1f, x)}, n, S_XTOT * batch)},
            new WeightedSum[0], new Masking[0], new Layer[] {f1, f2});
        CorticalModule upper = new CorticalModule(0, 0, batch, new Total[0], new WeightedSum[0], new Masking[0],
                                                  new Layer[0]);
        this.areas = new AreaPair(lower, upper,
                                  new Projection(new Term[0], new Term[0], new Habituated[0], new Habituated[0]));
    }

    public StoreParams params() { return params; }

    public int batch() { return batch; }

    public int items() { return items; }

    public CorticalModule lower() { return areas.lower(); }

    public CorticalModule upper() { return areas.upper(); }

    /** The input buffer {@code [item][batch]}; write it before each {@link #step}. */
    public float[] input() { return input; }

    /** Per-member state size: {@code [x][y]}. */
    public int memberState() { return items + items; }

    /** The printed initial state: every x and y at 0. */
    public void reset() {
        Arrays.fill(areas.lower().state(), 0f);
        Arrays.fill(input, 0f);
    }

    /** One simultaneous explicit Euler step. */
    public void step(float dt) {
        areas.step(input, dt);
    }

    /** Input {@code item} on at 1 in every member, all others off, for the input duration alpha (eq 1). */
    public void present(int item) {
        Arrays.fill(input, 0f);
        Arrays.fill(input, item * batch, item * batch + batch, 1f);
        run(params.inputSteps());
    }

    /** Every input off for the interval beta. */
    public void interval() {
        Arrays.fill(input, 0f);
        run(params.intervalSteps());
    }

    private void run(int steps) {
        float dt = params.dt();
        for (int s = 0; s < steps; s++) {
            areas.step(input, dt);
        }
    }

    /** Load member b from a {@link #memberState()} vector. */
    public void load(int b, float[] state) {
        areas.lower().load(b, state, 0);
    }

    /** Read member b into a {@link #memberState()} vector. */
    public void read(int b, float[] out) {
        areas.lower().read(b, out, 0);
    }

    /** x_i of member b. */
    public float x(int i, int b) { return areas.lower().state()[i * batch + b]; }

    /** y_i of member b. */
    public float y(int i, int b) { return areas.lower().state()[yAt * batch + i * batch + b]; }
}
