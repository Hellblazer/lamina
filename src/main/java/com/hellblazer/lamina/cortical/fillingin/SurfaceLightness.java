// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.fillingin;

import com.hellblazer.lamina.cortical.lightness.BhlawAnchoring;
import com.hellblazer.lamina.cortical.lightness.LightnessFrontEnd;
import com.hellblazer.lamina.cortical.lightness.LightnessParams;

/**
 * Surface filling-in on the lightness front end, after the anchored filling-in lightness model (Grossberg and Hong
 * 2006): the multiple-scale output M of the front end (A18) is the surface-feature input of the filling-in cells
 * (eq 4), gated by a boundary signal (eqs 6, 7), and the filled-in activity is anchored to white by the BHLAW
 * shortcut (A27-A31) to give the surface lightness.
 *
 * <pre>
 *   S, M    from the front end (A4, A18)
 *   Y       the boundary, from S by {@link LightnessBoundary} (interim) or supplied by the caller (a LAMINART boundary)
 *   r       {@link BoundaryGate}(Y)                      (eqs 6, 7)
 *   F       equilibrium of eq 4 with X = M                {@link SurfaceFillIn}
 *   lightness = anchor(F)                                 (A27-A31 on F in place of M)
 * </pre>
 *
 * <p>The anchoring is the front end's own class on the filled-in activity, so the lightness of this stage and the
 * lightness of the front end ({@link LightnessFrontEnd#lightness}) differ only by the filling-in. Buffers
 * preallocated; no call allocates.
 */
public final class SurfaceLightness {

    private final LightnessBoundary edges;
    private final BoundaryGate gate;
    private final SurfaceFillIn fill;
    private final BhlawAnchoring anchoring;
    private final float[] boundary, lightness;

    public SurfaceLightness(LightnessParams lp, FillingInParams fp, int rows, int cols) {
        this.edges = new LightnessBoundary(lp, rows, cols);
        this.gate = new BoundaryGate(fp, rows, cols);
        this.fill = new SurfaceFillIn(gate);
        this.anchoring = new BhlawAnchoring(lp, rows, cols);
        this.boundary = new float[gate.boundaryCells()];
        this.lightness = new float[rows * cols];
    }

    /** The boundary lattice (zero-copy): the caller may edit it between {@link #computeBoundary} and {@link #fill}. */
    public float[] boundary() { return boundary; }

    /** The interim boundary from the front end's retinal signal S. */
    public void computeBoundary(float[] s) { edges.compute(s, boundary); }

    /**
     * The LAMINART boundary (V2 layer 2/3, departure D1 lifted) from {@code image}, the input of the kit circuit that
     * {@code source} drives; replaces {@link #computeBoundary}'s interim boundary.
     */
    public void computeBoundary(LaminartBoundary source, float[] image) { source.compute(image, boundary); }

    /** Fill in {@code pooled} (M) under the current boundary and anchor the result. Returns the solver iterations. */
    public int fill(float[] pooled) {
        gate.gate(boundary);
        fill.load(pooled);
        fill.reset();
        int it = fill.equilibrium();
        anchoring.shortcut(fill.activity(), lightness);
        return it;
    }

    /** The whole stage on a processed front end: interim boundary from S, fill-in of M, anchoring. */
    public int process(LightnessFrontEnd frontEnd) {
        computeBoundary(frontEnd.retinal());
        return fill(frontEnd.pooled());
    }

    /** The whole stage with the LAMINART boundary, driven by {@code laminartInput} (the same size as the front end's image). */
    public int process(LightnessFrontEnd frontEnd, LaminartBoundary source, float[] laminartInput) {
        computeBoundary(source, laminartInput);
        return fill(frontEnd.pooled());
    }

    /** F, the filled-in surface activity (zero-copy). */
    public float[] filled() { return fill.activity(); }

    /** The anchored lightness of F (zero-copy). */
    public float[] lightness() { return lightness; }

    public SurfaceFillIn cells() { return fill; }

    public BoundaryGate gate() { return gate; }

    public BhlawAnchoring anchoring() { return anchoring; }
}
