// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.artphone;

import com.hellblazer.lamina.cortical.kernel.Signal;
import com.hellblazer.lamina.cortical.layer.Layer;
import com.hellblazer.lamina.cortical.layer.Layer4;
import com.hellblazer.lamina.cortical.layer.Layer6;
import com.hellblazer.lamina.cortical.layer.Shunt;
import com.hellblazer.lamina.cortical.module.AreaPair;
import com.hellblazer.lamina.cortical.module.CorticalModule;
import com.hellblazer.lamina.cortical.module.Projection;
import com.hellblazer.lamina.cortical.pathway.Gated;
import com.hellblazer.lamina.cortical.pathway.Habituated;
import com.hellblazer.lamina.cortical.pathway.Linear;
import com.hellblazer.lamina.cortical.pathway.Masking;
import com.hellblazer.lamina.cortical.pathway.Modulatory;
import com.hellblazer.lamina.cortical.pathway.OffSurround;
import com.hellblazer.lamina.cortical.pathway.Product;
import com.hellblazer.lamina.cortical.pathway.RateGate;
import com.hellblazer.lamina.cortical.pathway.Rectified;
import com.hellblazer.lamina.cortical.pathway.Source;
import com.hellblazer.lamina.cortical.pathway.SparseRows;
import com.hellblazer.lamina.cortical.pathway.Term;
import com.hellblazer.lamina.cortical.pathway.Total;
import com.hellblazer.lamina.cortical.pathway.WeightedSum;

import java.util.Arrays;

/**
 * ARTPHONE, the speech categorization circuit of Grossberg, Boardman and Cohen (1997, Journal of Experimental
 * Psychology: Human Perception and Performance 23, 481-503) on the kit (RDR-108). Item cells w and chunk cells u
 * excite each other through two habituative transmitters, and a gain that follows the input rate r sets the speed of
 * both. Equations (pp. 490-491), in words where the shunting form is meant:
 *
 * <pre>
 * eq 1  item w_j:  g(r) times the shunt with decay alpha, ceiling beta, excitation I_j + u_j z_ju,
 *                  inhibition kappa times the sum of the other inputs
 * eq 2  g(r) = chi + phi r^eta
 * eq 3  chunk u_j: g(r) times the shunt with decay delta, ceiling beta, excitation w_j^+ z_jw,
 *                  w_j^+ = max(w_j - gamma, 0)
 * eq 4  dz_jw/dt = zeta (1 - z_jw) - h(w_j^+) z_jw
 * eq 5  dz_ju/dt = zeta (1 - z_ju) - h(u_j) z_ju
 * eq 6  h(x) = lambda x + mu x^2
 * eq 9  dr/dt = w(t) (-nu r + I),  I the total input
 * eq 10 w(t) = 1 while the input is on and for tau after it (kept by {@link ArtphoneProtocol.Window})
 * </pre>
 *
 * <p>The kit roles: the item layer is a {@link Layer4} with drives {@link Linear} (the input) and {@link Gated} (the
 * chunk through z_ju) and an {@link OffSurround} of the other inputs; the chunk layer is a {@link Layer6} with the
 * {@link Gated} drive of the rectified item signal through z_jw, which a {@link WeightedSum} with identity weights
 * writes to scratch; the gates are {@link Habituated} records; the rate estimate is a one-cell additive
 * {@link Layer6} under a {@link RateGate} on the window; the gain is a {@link RateGate} with bias chi and slope phi
 * on r^6, built by three {@link Total}s of {@link Product} terms.
 *
 * <p>State per member, {@code 4 items + 1} values: w, u, z_jw, z_ju (one per item) and r. The input buffer is
 * {@code [channel][batch]}: the items' inputs and then one channel for the window of eq 10. The upper module carries
 * no population; a circuit on the kit steps through an {@link AreaPair}.
 */
public final class ArtphoneCircuit {

    private static final int S_ITOT = 0;
    private static final int S_R2 = 1;
    private static final int S_R4 = 2; // engineering: scratch slot
    private static final int S_R6 = 3; // engineering: scratch slot
    private static final int S_WPLUS = 4; // engineering: scratch slot of the first w^+, one per item

    private final ArtphoneParams params;
    private final int items, batch;
    private final int uAt, zjwAt, zjuAt, rAt;
    private final float[] input;
    private final AreaPair areas;

    /** A circuit at rest: every activity and r at 0, every transmitter at 1. */
    public ArtphoneCircuit(ArtphoneParams p, int items, int batch) {
        if (items < 1 || batch < 1) {
            throw new IllegalArgumentException("items " + items + ", batch " + batch);
        }
        this.params = p;
        this.items = items;
        this.batch = batch;
        this.uAt = items;
        this.zjwAt = uAt + items;
        this.zjuAt = zjwAt + items;
        this.rAt = zjuAt + items;
        int channels = items + 1;
        this.input = new float[channels * batch];
        int n = items;
        Source in = Source.input(0), itemTotal = Source.scratch(S_ITOT * batch), window = Source.input(n * batch);
        Source w = Source.cur(0), u = Source.cur(uAt * batch), r = Source.cur(rAt * batch);
        Source r2 = Source.scratch(S_R2 * batch), r4 = Source.scratch(S_R4 * batch);
        Source wPlus = Source.scratch(S_WPLUS * batch);
        // eq 2: the gain on the item and chunk layers, one per member
        RateGate gain = new RateGate(Source.scratch(S_R6 * batch), p.chi(), p.phi());

        Linear bottomUp = new Linear(1f, in);
        Habituated zjw = new Habituated(p.zeta(), p.lambda(), p.mu(), zjwAt * batch, w,
                                        Signal.thresholdLinear(p.gamma()));
        Habituated zju = new Habituated(p.zeta(), p.lambda(), p.mu(), zjuAt * batch, u, Signal.IDENTITY);
        Layer4 item = new Layer4(0, n, new Shunt(p.alpha(), p.beta(), 0f, 1f),
                                 new Term[] {bottomUp, new Gated(1f, u, zjuAt * batch)},
                                 new OffSurround(p.kappa(), itemTotal, new Term[] {bottomUp}),
                                 new Habituated[] {zjw}, gain);
        Layer6 chunk = new Layer6(uAt * batch, n, new Shunt(p.delta(), p.beta(), 0f, 1f),
                                  new Term[] {new Gated(1f, wPlus, zjwAt * batch)}, new Modulatory[0],
                                  new OffSurround[0], new Habituated[] {zju}, gain);
        // eq 9, additive in the total input: e = 0 and a ceiling of 1
        Layer6 rate = new Layer6(rAt * batch, 1, new Shunt(p.nu(), 1f, 0f, 1f, 0f),
                                 new Term[] {new Linear(1f, itemTotal)}, new Modulatory[0], new OffSurround[0],
                                 new Habituated[0], new RateGate(window, 0f, 1f));

        Total[] totals = {
            new Total(new Term[] {bottomUp}, n, S_ITOT * batch),
            new Total(new Term[] {new Product(1f, r, r)}, 1, S_R2 * batch),
            new Total(new Term[] {new Product(1f, r2, r2)}, 1, S_R4 * batch),
            new Total(new Term[] {new Product(1f, r4, r2)}, 1, S_R6 * batch)};
        WeightedSum[] sums = {new WeightedSum(new Rectified(1f, w, p.gamma()), identity(n), S_WPLUS * batch)};
        CorticalModule lower = new CorticalModule(rAt + 1, S_WPLUS + n, batch, totals, sums, new Masking[0],
                                                  new Layer[] {item, chunk, rate});
        CorticalModule upper = new CorticalModule(0, 0, batch, new Total[0], new WeightedSum[0], new Masking[0],
                                                  new Layer[0]);
        this.areas = new AreaPair(lower, upper,
                                  new Projection(new Term[0], new Term[0], new Habituated[0], new Habituated[0]));
        reset();
    }

    private static SparseRows identity(int n) {
        int[] start = new int[n + 1];
        int[] column = new int[n];
        float[] value = new float[n];
        for (int i = 0; i < n; i++) {
            column[i] = i;
            value[i] = 1f;
            start[i + 1] = i + 1;
        }
        return new SparseRows(n, n, start, column, value);
    }

    public ArtphoneParams params() { return params; }

    public int items() { return items; }

    public int batch() { return batch; }

    public CorticalModule lower() { return areas.lower(); }

    public CorticalModule upper() { return areas.upper(); }

    /**
     * The input buffer {@code [channel][batch]}: channels {@code 0 .. items - 1} are the item inputs and channel
     * {@code items} is the window of eq 10. Write it before each {@link #step}.
     */
    public float[] input() { return input; }

    /** Per-member state size: {@code [w][u][z_jw][z_ju][r]}. */
    public int memberState() { return rAt + 1; }

    /** Every member at rest, r included, and every input off. */
    public void reset() {
        for (int b = 0; b < batch; b++) {
            resetSeries(b);
        }
        Arrays.fill(input, 0f);
    }

    /** The start of a trial in member b: activities at 0, transmitters at 1; r carries over. */
    public void resetTrial(int b) {
        float[] state = areas.lower().state();
        for (int i = 0; i < items; i++) {
            int cell = i * batch + b;
            state[cell] = 0f;
            state[uAt * batch + cell] = 0f;
            state[zjwAt * batch + cell] = 1f;
            state[zjuAt * batch + cell] = 1f;
        }
    }

    /** The start of a series in member b: a trial reset with r at 0. */
    public void resetSeries(int b) {
        resetTrial(b);
        areas.lower().state()[rAt * batch + b] = 0f;
    }

    /** One simultaneous explicit Euler step of length {@code dt} model units. */
    public void step(float dt) {
        areas.step(input, dt);
    }

    /** One step at the parameters' own dt. */
    public void step() {
        areas.step(input, params.dt());
    }

    /** Load member b from a {@link #memberState()} vector. */
    public void load(int b, float[] state) {
        areas.lower().load(b, state, 0);
    }

    /** Read member b into a {@link #memberState()} vector. */
    public void read(int b, float[] out) {
        areas.lower().read(b, out, 0);
    }

    /** Item activity w_i of member b. */
    public float w(int i, int b) { return areas.lower().state()[i * batch + b]; }

    /** Chunk activity u_i of member b. */
    public float u(int i, int b) { return areas.lower().state()[uAt * batch + i * batch + b]; }

    /** The transmitter on item i's signal to its chunk. */
    public float zjw(int i, int b) { return areas.lower().state()[zjwAt * batch + i * batch + b]; }

    /** The transmitter on chunk i's signal to its item. */
    public float zju(int i, int b) { return areas.lower().state()[zjuAt * batch + i * batch + b]; }

    /** The rate estimate of member b. */
    public float r(int b) { return areas.lower().state()[rAt * batch + b]; }
}
