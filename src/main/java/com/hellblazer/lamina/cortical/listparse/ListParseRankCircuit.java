// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import com.hellblazer.lamina.cortical.kernel.Kernels;
import com.hellblazer.lamina.cortical.kernel.Signal;
import com.hellblazer.lamina.cortical.layer.Layer;
import com.hellblazer.lamina.cortical.layer.Layer6;
import com.hellblazer.lamina.cortical.layer.Shunt;
import com.hellblazer.lamina.cortical.module.AreaPair;
import com.hellblazer.lamina.cortical.module.CorticalModule;
import com.hellblazer.lamina.cortical.module.Projection;
import com.hellblazer.lamina.cortical.pathway.Habituated;
import com.hellblazer.lamina.cortical.pathway.HillOfGated;
import com.hellblazer.lamina.cortical.pathway.Linear;
import com.hellblazer.lamina.cortical.pathway.Masking;
import com.hellblazer.lamina.cortical.pathway.Modulatory;
import com.hellblazer.lamina.cortical.pathway.OffSurround;
import com.hellblazer.lamina.cortical.pathway.RateGate;
import com.hellblazer.lamina.cortical.pathway.Source;
import com.hellblazer.lamina.cortical.pathway.Term;
import com.hellblazer.lamina.cortical.pathway.Total;
import com.hellblazer.lamina.cortical.pathway.WeightedSum;

import static com.hellblazer.lamina.cortical.pathway.Source.cur;
import static com.hellblazer.lamina.cortical.pathway.Source.scratch;

/**
 * The item-order-rank front end of LIST PARSE (lamina-gq5): it turns a plain item input into the input of a working
 * memory with one cell per (item, rank), without a rank code supplied from outside. A repeated item then has a cell for
 * each of its ranks and stops merging into one (the P4 failure of {@link ListParsePerformanceCircuit}).
 *
 * <p>Two areas, one simultaneous explicit Euler step like the storage and motor circuits:
 * <ul>
 *   <li>Onset area (lower), Grossberg &amp; Repin 2003 (SpaN) Appendix A.1, one detector per item cell: the item activity
 *       x ({@code dx/dt = -A x + I}, eq A1, additive: a {@link Layer6} at {@code e = 0}), the habituative transmitter z
 *       ({@code dz/dt = B (1 - z) - C [x]+ z}, eq A2, a kit {@link Habituated} gate on x), and the count y
 *       ({@code dy/dt = kappa sum_i h([x_i z_i - Y]+)}, eq A3, a {@link Total} of {@link HillOfGated} terms into an
 *       integrator, {@code h(w) = w / (e + w)}). The product {@code x z} overshoots at an onset and falls as z depletes, so
 *       each item leaves one transient and y goes up by one count step per onset; h saturates, so the step does not depend on
 *       the pulse's amplitude ({@link RankParams}). The printed threshold Y is {@code x(0) z(0) = 0} with no tonic input.</li>
 *   <li>Rank area (upper): the rank map {@link RankMap} (eqs A4 and A6) over y: one active node between onsets, the rank
 *       of the next item.</li>
 * </ul>
 *
 * <p>The cue enters the working memory through {@link #drive}: the input to the cell (i, r) is
 * {@code g [x_i z_i - Y]+ [p_r]+}, the item's onset transient times the rank cell (lisTELOS eq 12's bottom-up term
 * {@code 2 mu W_i P_r f5(P_i)}, with the onset cell and the counting cell each replaced by their SpaN equations; see
 * {@link RankParams}). Cell (i, r) is {@code i + items * r}, the layout of the hand-coded rank input it replaces.
 *
 * <p>Per-member state: the onset slab {@code [x][z][y]} then the rank slab {@code [p]}, each {@code [variable][cell][batch]}.
 * No learning and no hand-supplied code: the rank of an item is the number of onsets before it. The print has no learning
 * rule for the counting cells either (SpaN's map is fixed, lisTELOS's counter is algorithmic).
 */
public final class ListParseRankCircuit {

    private final int items;
    private final int ranks;
    private final int batch;
    private final RankParams params;
    private final AreaPair areas;
    private final RankMap map;
    private final float[] input;
    private final float[] rest;

    private static final int X_AT = 0; // engineering: slab layout
    private final int zAt;
    private final int yAt;

    public ListParseRankCircuit(int items, int ranks, int batch, RankParams params) {
        if (items < 1 || ranks < 1 || batch < 1) {
            throw new IllegalArgumentException("items " + items + ", ranks " + ranks + ", batch " + batch);
        }
        this.items = items;
        this.ranks = ranks;
        this.batch = batch;
        this.params = params;
        this.zAt = items;
        this.yAt = 2 * items; // engineering: slab layout
        this.input = new float[items * batch];
        this.rest = new float[ranks];
        int n = items, B = batch;
        int sumAt = 0; // scratch: sum_i x_i z_i

        // ---- onset area: x (A1), z (A2), y (A3) ----
        Habituated z = new Habituated(params.recovery(), params.depletion(), 0f, zAt * B, cur(X_AT * B),
                                      Signal.thresholdLinear(0f));
        Layer xLayer = new Layer6(X_AT * B, n, new Shunt(params.onsetDecay(), 1f, 0f, 1f, 0f),
                                  new Term[] {new Linear(params.onsetGain(), Source.input(0))}, new Modulatory[0],
                                  new OffSurround[0], new Habituated[] {z}, RateGate.none(cur(X_AT * B)));
        Layer yLayer = new Layer6(yAt * B, 1, new Shunt(0f, 1f, 0f, 1f, 0f),
                                  new Term[] {new Linear(1f, scratch(sumAt * B))}, new Modulatory[0],
                                  new OffSurround[0], new Habituated[0], RateGate.none(cur(yAt * B)));
        float[] gain = new float[n]; // one coefficient per item cell
        java.util.Arrays.fill(gain, params.countGain());
        Total transients = new Total(new Term[] {new HillOfGated(gain, cur(X_AT * B),
                                                                 Signal.hill(0f, 1, params.onsetHalf(), true), zAt * B)}, n, sumAt * B);
        CorticalModule onset = new CorticalModule(2 * n + 1, 1, B, new Total[] {transients}, new WeightedSum[0], // engineering: slab layout
                                                  new Masking[0], new Layer[] {xLayer, yLayer});

        // ---- rank area: p (A4, A6) ----
        this.map = new RankMap(0, ranks, yAt * B, B, params);
        CorticalModule rank = new CorticalModule(ranks, 1, B, new Total[0], new WeightedSum[0], new Masking[0],
                                                 new Layer[] {map});
        this.areas = new AreaPair(onset, rank, new Projection(new Term[0], new Term[0], new Habituated[0],
                                                              new Habituated[0]));
        reset();
    }

    public RankParams params() { return params; }

    public int items() { return items; }

    public int ranks() { return ranks; }

    public int batch() { return batch; }

    /** The item input {@code [item][batch]}; write it before each step. */
    public float[] input() { return input; }

    public CorticalModule onset() { return areas.lower(); }

    public CorticalModule rank() { return areas.upper(); }

    /** One simultaneous explicit Euler step of both areas. */
    public void step(float dt) { areas.step(input, dt); }

    /**
     * x and y 0, z at its full value (eq A2's initial condition at no tonic input), the map at its rest state for a count
     * of zero (rank 1 active).
     */
    public void reset() {
        java.util.Arrays.fill(areas.lower().state(), 0f);
        areas.lower().fill(zAt * batch, items, 1f);
        map.restState(rest);
        float[] p = areas.upper().state();
        for (int r = 0; r < ranks; r++) {
            for (int b = 0; b < batch; b++) {
                p[r * batch + b] = rest[r];
            }
        }
    }

    /**
     * Write the working-memory input {@code [cell][batch]}, cell {@code i + items * r}: the item's onset transient times
     * the rank cell, scaled by the drive gain. Reads the state at the current time point.
     */
    public void drive(float[] out) {
        float[] onset = areas.lower().state(), p = areas.upper().state();
        float g = params.driveGain();
        for (int r = 0; r < ranks; r++) {
            for (int i = 0; i < items; i++) {
                for (int b = 0; b < batch; b++) {
                    out[(r * items + i) * batch + b] = g * pulse(onset, i, b) * Kernels.rectified(p[r * batch + b], 0f, 0f);
                }
            }
        }
    }

    /** {@code [x z - Y]+} of item i, member b, with the printed threshold Y = 0 (no tonic input). */
    private float pulse(float[] onset, int i, int b) {
        return Kernels.rectified(onset[batch * (X_AT + i) + b] * onset[batch * (zAt + i) + b], 0f, 0f);
    }

    /** x_i of member b. */
    public float x(int i, int b) { return areas.lower().state()[batch * (X_AT + i) + b]; }

    /** z_i of member b. */
    public float z(int i, int b) { return areas.lower().state()[batch * (zAt + i) + b]; }

    /** y of member b: the count of onsets so far, in units of the count step. */
    public float y(int b) { return areas.lower().state()[yAt * batch + b]; }

    /** The onset transient {@code [x_i z_i - Y]+} of item i, member b. */
    public float pulse(int i, int b) { return pulse(areas.lower().state(), i, b); }

    /** The rank cell p_r of member b; rank r is zero-based (cell 0 is the rank of the first item). */
    public float p(int r, int b) { return areas.upper().state()[r * batch + b]; }
}
