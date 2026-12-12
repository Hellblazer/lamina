// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.lightness;

/**
 * The retina-to-lightness front end of Hong and Grossberg (2004), stage by stage (Fig 1): photoreceptor light
 * adaptation (A1-A3), horizontal-cell contrast adaptation (A4-A8), small- and medium-scale center-surround contrast
 * and a large-scale luminance signal (A9-A17), the multiple-scale pool (A18), and BHLAW anchoring (A19-A31).
 *
 * <p>The input is a luminance image, row-major. The chromatic stages (A32-A47) are outside this class: the front
 * end the surface-filling stage needs is achromatic, and the colour ratio is a per-pixel post-processing step with
 * no dynamics.
 *
 * <p>{@code M_ij = [w_s (X^s + b_S) + w_m (X^m + b_M) + w_l L]+} with {@code L = S} (A17, A18). The pooled
 * signal is the "multiple-scale output"; the anchored lightness is {@link #lightness}. Buffers are allocated at
 * construction; {@link #process} allocates nothing.
 */
public final class LightnessFrontEnd {

    private final LightnessParams p;
    private final int rows, cols, cells;
    private final PhotoreceptorAdaptation photoreceptor;
    private final HorizontalCellNetwork horizontal;
    private final CenterSurroundContrast small, medium;
    private final BhlawAnchoring anchoring;
    private final float[] outer, xSmall, xMedium, pooled, anchored;
    private int hcSteps;

    public LightnessFrontEnd(LightnessParams p, int rows, int cols) {
        this.p = p;
        this.rows = rows;
        this.cols = cols;
        this.cells = rows * cols;
        this.photoreceptor = new PhotoreceptorAdaptation(p, cells);
        this.horizontal = new HorizontalCellNetwork(p, rows, cols);
        this.small = new CenterSurroundContrast(p, rows, cols, p.epsES(), p.alphaS());
        this.medium = new CenterSurroundContrast(p, rows, cols, p.epsEM(), p.alphaM());
        this.anchoring = new BhlawAnchoring(p, rows, cols);
        this.outer = new float[cells];
        this.xSmall = new float[cells];
        this.xMedium = new float[cells];
        this.pooled = new float[cells];
        this.anchored = new float[cells];
    }

    public int rows() { return rows; }

    public int cols() { return cols; }

    public LightnessParams params() { return p; }

    /**
     * Run the stages on {@code image} to their steady states and anchor with the shortcut (A27-A31).
     *
     * @param hcTol  the horizontal-cell steady-state tolerance: the largest absolute value of A6's right side at the returned state
     * @return the horizontal-cell pseudo-time steps taken, negative if {@code hcTol} was not reached
     */
    public int process(float[] image, float hcTol) {
        return process(image, hcTol, HC_STEP_CAP);
    }

    /** {@link #process(float[], float)} with the horizontal-cell solve capped at {@code maxSteps} pseudo-time steps (the tests run a solve to its cap). */
    int process(float[] image, float hcTol, int maxSteps) {
        retina(image, hcTol, maxSteps);
        pool();
        anchoring.shortcut(pooled, anchored);
        return hcSteps;
    }

    /** The stages up to the pool, then the printed anchoring ODE (A19-A21) for {@code steps} steps of {@code dt}. */
    public int processIntegrated(float[] image, float hcTol, int steps, float dt) {
        retina(image, hcTol, HC_STEP_CAP);
        pool();
        java.util.Arrays.fill(anchored, 0f);
        anchoring.reset();
        for (int t = 0; t < steps; t++) {
            anchoring.integrate(pooled, anchored, dt);
        }
        return hcSteps;
    }

    /**
     * The stages after the retina, on a retinally adapted signal supplied directly: the photoreceptor and
     * horizontal-cell stages are skipped and {@code signal} stands in for S. The capability harness uses this for the
     * ablation that removes the adaptation stages.
     */
    public void processFromRetinal(float[] signal) {
        System.arraycopy(signal, 0, outer, 0, cells);
        small.load(outer);
        small.equilibrium(xSmall);
        medium.load(outer);
        medium.equilibrium(xMedium);
        for (int i = 0; i < cells; i++) {
            float v = p.wS() * (xSmall[i] + p.biasS()) + p.wM() * (xMedium[i] + p.biasM()) + p.wL() * outer[i]; // eq 18 p. 805
            pooled[i] = Math.max(v, 0f);
        }
        anchoring.shortcut(pooled, anchored);
        retinalOverride = true;
    }

    /** Cap on the pseudo-time steps of one horizontal-cell solve. The slowest of the 37 harness displays needed 407 (seed 3000, black frame), the others 42 to 276; at the old cap of 400 that display returned a state with a right side of 0.88. */
    static final int HC_STEP_CAP = 2000; // engineering: five times the slowest solve measured

    private boolean retinalOverride;

    private void retina(float[] image, float hcTol, int maxSteps) {
        retinalOverride = false;
        photoreceptor.load(image);
        photoreceptor.settle();
        photoreceptor.outerSegment(outer);
        horizontal.reset();
        hcSteps = horizontal.settle(outer, maxSteps, hcTol);
        float[] s = horizontal.modulated();
        small.load(s);
        small.equilibrium(xSmall);
        medium.load(s);
        medium.equilibrium(xMedium);
    }

    private void pool() {
        float[] s = horizontal.modulated();
        for (int i = 0; i < cells; i++) {
            float v = p.wS() * (xSmall[i] + p.biasS()) + p.wM() * (xMedium[i] + p.biasM()) + p.wL() * s[i]; // eq 18 p. 805
            pooled[i] = Math.max(v, 0f);
        }
    }

    /** S, the retinally adapted signal (A4), and the large-scale luminance signal L (A17). */
    public float[] retinal() { return retinalOverride ? outer : horizontal.modulated(); }

    /** The light-adapted signal s (A1). */
    public float[] lightAdapted() { return outer; }

    public float[] contrastSmall() { return xSmall; }

    public float[] contrastMedium() { return xMedium; }

    /** M (A18). */
    public float[] pooled() { return pooled; }

    /** The anchored lightness A. */
    public float[] lightness() { return anchored; }

    public HorizontalCellNetwork horizontal() { return horizontal; }

    public BhlawAnchoring anchoring() { return anchoring; }
}
