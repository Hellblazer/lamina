// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.fillingin;

import com.hellblazer.lamina.cortical.lightness.BhlawAnchoring;
import com.hellblazer.lamina.cortical.lightness.LightnessFrontEnd;
import com.hellblazer.lamina.cortical.lightness.LightnessParams;

/**
 * Surface filling-in driven by the multiple-scale output M of Hong and Grossberg (2004, A18, p. 803).
 * The use of a pooled input follows Grossberg and Hong (2006) in concept (docs/fillingin/README.md).
 * Lamina uses M as the surface-feature input X of Fang and Grossberg's filling-in cells (2009, eq 4, p. 22 of the
 * preprint), gated by their boundary signal (eqs 6 and 7, p. 23). Lamina then applies the BHLAW shortcut to the
 * filled-in activity, an engineering departure from the shortcut's published input M (2004, A27-A31, p. 804).
 *
 * <p>The boundary is LAMINART's by default: V2 layer 2/3 of the {@code core5-cg4} circuit, driven by S times
 * {@link LaminartBoundary#INPUT_GAIN}, read at {@link LaminartBoundary#OUTPUT_GAIN} and settled to the cap
 * {@link LaminartBoundary#CAP_T} ({@link LaminartBoundary#core5Cg4}); that is the setting, gain set and cap that held F1 to
 * F3 in docs/fillingin/README.md. It is engineered (the setting moves levers off print, the gains were fitted on held-out
 * squares). It costs thousands of circuit steps per display, and a circuit's memory per stage (1.4 GB at 200 x 200).
 * {@link #lightnessContrast} is the explicit option for the lightness stage's own edge signal (departure D1), which costs
 * one conjugate-gradient solve and does not close low-contrast walls.
 *
 * <pre>
 *   S, M    from the front end (A4, A18)
 *   Y       the boundary: LAMINART V2 from S x gain (the default), {@link LightnessBoundary} from S (the option), or supplied by the caller
 *   r       {@link BoundaryGate}(Y)                      (eqs 6, 7)
 *   F       equilibrium of eq 4 with X = M                {@link SurfaceFillIn}
 *   lightness = anchor(F)                                 (engineering: A27-A31 applied to F)
 * </pre>
 *
 * <p>The anchoring is the front end's own class on the filled-in activity, so the lightness of this stage and the
 * lightness of the front end ({@link LightnessFrontEnd#lightness}) differ only by the filling-in. Buffers
 * preallocated; with the lightness-contrast boundary no call allocates, and with the LAMINART boundary only the
 * circuit's settle allocates (a scratch of two planes per call of {@link LaminartBoundary#advance}). Not thread safe.
 */
public final class SurfaceLightness {

    private final LightnessBoundary edges; // null when the boundary is LAMINART's
    private final LaminartBoundary laminart; // null when the boundary is the lightness contrast
    private final float inputGain;
    private final float[] laminartInput;
    private final BoundaryGate gate;
    private final SurfaceFillIn fill;
    private final BhlawAnchoring anchoring;
    private final float[] boundary, lightness;

    /** The stage with the default boundary: LAMINART at {@code core5-cg4}, gains and cap as recorded ({@link LaminartBoundary#core5Cg4}). */
    public SurfaceLightness(LightnessParams lp, FillingInParams fp, int rows, int cols) {
        this(lp, fp, rows, cols, LaminartBoundary.core5Cg4(rows, cols), LaminartBoundary.INPUT_GAIN);
    }

    /** The stage with the lightness stage's own edge signal as the boundary (departure D1): no circuit, one solve per display. */
    public static SurfaceLightness lightnessContrast(LightnessParams lp, FillingInParams fp, int rows, int cols) {
        return new SurfaceLightness(lp, fp, rows, cols, null, 0f);
    }

    /**
     * The stage with {@code source} as its boundary, driven by S times {@code inputGain}; {@code source} null is the lightness
     * contrast.
     */
    public SurfaceLightness(LightnessParams lp, FillingInParams fp, int rows, int cols, LaminartBoundary source, float inputGain) {
        this.edges = source == null ? new LightnessBoundary(lp, rows, cols) : null;
        this.laminart = source;
        this.inputGain = inputGain;
        this.laminartInput = source == null ? null : new float[rows * cols];
        this.gate = new BoundaryGate(fp, rows, cols);
        this.fill = new SurfaceFillIn(gate);
        this.anchoring = new BhlawAnchoring(lp, rows, cols);
        this.boundary = new float[gate.boundaryCells()];
        this.lightness = new float[rows * cols];
    }

    /** The boundary lattice (zero-copy): the caller may edit it between {@link #computeBoundary} and {@link #fill}. */
    public float[] boundary() { return boundary; }

    /** True when the boundary of this stage is LAMINART's, false for the lightness contrast. */
    public boolean usesLaminartBoundary() { return laminart != null; }

    /** The LAMINART boundary of this stage, null for the lightness contrast. */
    public LaminartBoundary laminartBoundary() { return laminart; }

    /** The input gain of the LAMINART boundary (S is multiplied by it), 0 for the lightness contrast. */
    public float inputGain() { return inputGain; }

    /** The boundary of this stage from the front end's retinal signal S: LAMINART's from S x gain, or the lightness contrast. */
    public void computeBoundary(float[] s) {
        if (laminart == null) {
            edges.compute(s, boundary);
            return;
        }
        for (int i = 0; i < laminartInput.length; i++) laminartInput[i] = s[i] * inputGain;
        laminart.compute(laminartInput, boundary);
    }

    /**
     * The boundary from {@code source} and {@code image}, the input of the kit circuit that {@code source} drives, with no
     * input gain applied; replaces {@link #computeBoundary(float[])}'s boundary for one call.
     */
    public void computeBoundary(LaminartBoundary source, float[] image) { source.compute(image, boundary); }

    /**
     * Fill in {@code pooled} (M) under the current boundary, then use the filled-in activity as the input to
     * the BHLAW shortcut. The published shortcut uses M directly (Hong and Grossberg 2004, A27-A31, p. 804).
     * Returns the solver iterations.
     */
    public int fill(float[] pooled) {
        gate.gate(boundary);
        fill.load(pooled);
        fill.reset();
        int it = fill.equilibrium();
        anchoring.shortcut(fill.activity(), lightness);
        return it;
    }

    /** The whole stage on a processed front end: the stage's boundary from S, fill-in of M, anchoring. */
    public int process(LightnessFrontEnd frontEnd) {
        computeBoundary(frontEnd.retinal());
        return fill(frontEnd.pooled());
    }

    /** The whole stage with {@code source} driven by {@code input} (the same size as the front end's image). */
    public int process(LightnessFrontEnd frontEnd, LaminartBoundary source, float[] input) {
        computeBoundary(source, input);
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
