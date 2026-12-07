// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.module;

import com.hellblazer.lamina.cortical.layer.EquilibriumLayer;
import com.hellblazer.lamina.cortical.layer.Layer;
import com.hellblazer.lamina.cortical.pathway.MaskingPass;
import com.hellblazer.lamina.cortical.pathway.Masking;
import com.hellblazer.lamina.cortical.pathway.Source;
import com.hellblazer.lamina.cortical.pathway.SumPass;
import com.hellblazer.lamina.cortical.pathway.Total;
import com.hellblazer.lamina.cortical.pathway.TotalPass;
import com.hellblazer.lamina.cortical.pathway.WeightedSum;

import java.util.ArrayList;
import java.util.List;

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
    private final TotalPass[] totals;
    private final SumPass[] sums;
    private final MaskingPass[] maskings;
    private final Layer[] layers;
    private final float[] reductionTmp;
    // K57: the descriptions (for the staged step's term graph), the layers split by form, and the phase-A' subset
    private final Total[] totalDefs;
    private final WeightedSum[] sumDefs;
    private final Masking[] maskingDefs;
    private final Layer[] integrated;
    private final EquilibriumLayer[] equilibria;
    private int[] primeTotals = new int[0];
    private int[] primeSums = new int[0];
    private int[] primeMaskings = new int[0];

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
        this.totals = new TotalPass[totals.length];
        int widest = 1;
        for (int t = 0; t < totals.length; t++) {
            this.totals[t] = new TotalPass(totals[t], batch);
            widest = Math.max(widest, this.totals[t].tmpSize());
        }
        this.sums = new SumPass[sums.length];
        for (int w = 0; w < sums.length; w++) {
            this.sums[w] = new SumPass(sums[w], batch);
            widest = Math.max(widest, this.sums[w].tmpSize());
        }
        this.maskings = new MaskingPass[maskings.length];
        for (int m = 0; m < maskings.length; m++) {
            this.maskings[m] = maskings[m].compile(batch);
            widest = Math.max(widest, this.maskings[m].tmpSize());
        }
        this.layers = layers.clone();
        this.reductionTmp = new float[widest];
        this.totalDefs = totals.clone();
        this.sumDefs = sums.clone();
        this.maskingDefs = maskings.clone();
        List<Layer> in = new ArrayList<>();
        List<EquilibriumLayer> eq = new ArrayList<>();
        for (Layer l : layers) {
            if (l instanceof EquilibriumLayer e) {
                eq.add(e);
            } else {
                in.add(l);
            }
        }
        this.integrated = in.toArray(new Layer[0]);
        this.equilibria = eq.toArray(new EquilibriumLayer[0]);
    }

    public int stateSize() { return stateSize; }

    public int batch() { return batch; }

    /** The current slab. Zero-copy: callers read it in place and must not hold it across {@link #swap}. */
    public float[] state() { return cur; }

    /**
     * The layers, in construction order (a copy). Integrated layers step in this order; equilibrium populations are
     * evaluated in the staged step's derived order ({@link AreaPair#equilibriumOrder}).
     */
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
        for (TotalPass t : totals) {
            t.run(table, reductionTmp);
        }
        for (SumPass w : sums) {
            w.run(table, reductionTmp);
        }
        for (MaskingPass m : maskings) {
            m.run(table, reductionTmp);
        }
    }

    /**
     * Phase B: every integrated layer writes the next slab. Equilibrium populations are not stepped here; the
     * staged step evaluates them ({@link AreaPair}, K57). With none, this is every layer, as before. Package-private
     * so that a module is stepped only through {@link AreaPair}, which evaluates its equilibria.
     */
    void phaseB(float dt) {
        for (Layer l : integrated) {
            l.step(table, next, batch, dt);
        }
    }

    /** The equilibrium populations, in layer order (a copy). */
    public EquilibriumLayer[] equilibria() { return equilibria.clone(); }

    /** The reductions phase A' recomputes (K57), as their descriptions, in phase-A order; empty unless staged. */
    public List<Object> primeReductions() {
        List<Object> out = new ArrayList<>();
        for (int t : primeTotals) out.add(totalDefs[t]);
        for (int w : primeSums) out.add(sumDefs[w]);
        for (int m : primeMaskings) out.add(maskingDefs[m]);
        return out;
    }

    Total[] totalDefs() { return totalDefs; }

    WeightedSum[] sumDefs() { return sumDefs; }

    /** The weighted sums, in construction order (a copy of the array; the sums are shared). */
    public WeightedSum[] sums() { return sumDefs.clone(); }

    Masking[] maskingDefs() { return maskingDefs; }

    float[] next() { return next; }

    void prime(int[] totals, int[] sums, int[] maskings) {
        this.primeTotals = totals.clone();
        this.primeSums = sums.clone();
        this.primeMaskings = maskings.clone();
    }

    /** Wire the table to the next slabs (this area's and the other's): phase A' and the equilibrium stage read t+dt. */
    void bindNext(CorticalModule other, float[] input) {
        table[Source.CUR] = next;
        table[Source.SCRATCH] = scratch;
        table[Source.OTHER_CUR] = other.next;
        table[Source.OTHER_SCRATCH] = other.scratch;
        table[Source.INPUT] = input;
    }

    /** Phase A': the reductions an equilibrium population reads, recomputed from the bound slabs (K57 stage 3). */
    void phaseAPrime() {
        for (int t : primeTotals) {
            totals[t].run(table, reductionTmp);
        }
        for (int w : primeSums) {
            sums[w].run(table, reductionTmp);
        }
        for (int m : primeMaskings) {
            maskings[m].run(table, reductionTmp);
        }
    }

    /** Equilibrium population k, evaluated from the bound slabs into the bound own slab (K57 stage 5, and t = 0). */
    void equilibrium(int k, float dt) {
        equilibria[k].step(table, table[Source.CUR], batch, dt);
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
