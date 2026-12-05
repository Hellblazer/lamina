// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.dyad.cortical.module;

import com.hellblazer.dyad.cortical.layer.Layer;
import com.hellblazer.dyad.cortical.pathway.Masking;
import com.hellblazer.dyad.cortical.pathway.Source;
import com.hellblazer.dyad.cortical.pathway.Terms;
import com.hellblazer.dyad.cortical.pathway.Total;
import com.hellblazer.dyad.cortical.pathway.WeightedSum;

/**
 * One cortical area: a state slab {@code [variable][cell][batch]} with a ping-pong partner, a scratch slab
 * for phase-A reductions, the reductions, and the layers. A step is phase A (every reduction, reading only
 * current state) then phase B (every layer, writing the next slab); {@link #swap} publishes. The circuit
 * runs phase A of every module before phase B of any, so all derivatives read one time point
 * (simultaneous explicit Euler, OR-4). No allocation after construction.
 */
public final class CorticalModule {

    private final int stateSize;
    private final int batch;
    private float[] cur;
    private float[] next;
    private final float[] scratch;
    private final float[][] table = new float[Source.TABLE_SIZE][];
    private final Total[] totals;
    private final WeightedSum[] sums;
    private final Masking[] maskings;
    private final Layer[] layers;
    private final float[] reductionTmp;

    /**
     * @param stateSize per-member state size (variables x cells); the slab holds stateSize * batch
     * @param scratchSize per-member scratch size
     */
    public CorticalModule(int stateSize, int scratchSize, int batch, Total[] totals, WeightedSum[] sums,
                          Masking[] maskings, Layer[] layers) {
        if (batch < 1) {
            throw new IllegalArgumentException("batch " + batch);
        }
        this.stateSize = stateSize;
        this.batch = batch;
        this.cur = new float[stateSize * batch];
        this.next = new float[stateSize * batch];
        this.scratch = new float[Math.max(1, scratchSize * batch)];
        this.totals = totals.clone();
        this.sums = sums.clone();
        this.maskings = maskings.clone();
        this.layers = layers.clone();
        int widest = 1;
        for (WeightedSum w : sums) {
            widest = Math.max(widest, w.nSrc());
        }
        for (Masking m : maskings) {
            widest = Math.max(widest, m.n());
        }
        this.reductionTmp = new float[widest * batch];
    }

    public int stateSize() { return stateSize; }

    public int batch() { return batch; }

    /** The current slab. Zero-copy: callers read it in place and must not hold it across {@link #swap}. */
    public float[] state() { return cur; }

    /** The layers, in step order (a copy). */
    public Layer[] layers() { return layers.clone(); }

    /** Scratch of the last phase A. */
    public float[] scratch() { return scratch; }

    /** Wire this step's buffer table. */
    public void bind(CorticalModule other, float[] input) {
        table[Source.CUR] = cur;
        table[Source.SCRATCH] = scratch;
        table[Source.OTHER_CUR] = other == null ? null : other.cur;
        table[Source.OTHER_SCRATCH] = other == null ? null : other.scratch;
        table[Source.INPUT] = input;
    }

    /** Phase A: every reduction, reading current state only. Call {@link #bind} first. */
    public void phaseA() {
        for (Total t : totals) {
            Terms.reduce(t, table, batch);
        }
        for (WeightedSum w : sums) {
            Terms.reduce(w, table, batch, reductionTmp);
        }
        for (Masking m : maskings) {
            Terms.reduce(m, table, batch, reductionTmp);
        }
    }

    /** Phase B: every layer writes the next slab. */
    public void phaseB(float dt) {
        for (Layer l : layers) {
            l.step(table, next, batch, dt);
        }
    }

    /** Publish the next slab. */
    public void swap() {
        float[] t = cur;
        cur = next;
        next = t;
    }

    /** Fill every value of one variable for all cells and members. */
    public void fill(int offset, int cells, float v) {
        java.util.Arrays.fill(cur, offset, offset + cells * batch, v);
    }

    /** Load member b's state from a per-member vector laid out {@code [variable][cell]}. */
    public void load(int b, float[] state, int from) {
        for (int s = 0; s < stateSize; s++) {
            cur[s * batch + b] = state[from + s];
        }
    }

    /** Read member b's state into a per-member vector laid out {@code [variable][cell]}. */
    public void read(int b, float[] out, int from) {
        for (int s = 0; s < stateSize; s++) {
            out[from + s] = cur[s * batch + b];
        }
    }
}
