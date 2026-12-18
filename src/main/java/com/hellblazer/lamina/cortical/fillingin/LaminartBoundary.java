// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.fillingin;

import com.hellblazer.lamina.cortical.laminart.LaminartCircuit;
import com.hellblazer.lamina.cortical.laminart.LaminartCore5Cg4;
import com.hellblazer.lamina.cortical.laminart.LaminartLattice;
import com.hellblazer.lamina.cortical.laminart.LaminartOrientations;

import java.util.Arrays;

/**
 * The boundary of the surface stage from LAMINART (departure D1 of docs/fillingin/README.md, lifted; the default boundary of {@link SurfaceLightness}): Y of eq 6 is the
 * layer 2/3 output of V2 summed over orientation, {@code Y_ab = gain * mean over the 2 x 2 cells around the corner of
 * sum_k [z_V2,k - Gamma]+}.
 *
 * <p>Fang and Grossberg (2009), eq 6 (p. 23 of the preprint) and the text before eq 4: the gating coefficients are set "by the boundary
 * signals Y_ijkd" of V2 layer 2/3 bipole cells, summed over orientation k, with the boundary lattice offset by (0.5, 0.5)
 * from the surface lattice (eq 7). The output rectification [z - Gamma]+ is the circuit's own F of R&G eq 13 with the
 * circuit's Gamma ({@code Options.gamma}, passed in). The kit lattice and the surface lattice are the same grid, so the
 * half-offset lattice of {@link BoundaryGate} is reached by averaging F over the four cells around each corner; the
 * average and the gain are engineered, not printed.
 *
 * <p>The circuit is driven to rest on one image at a time: it is zeroed, loaded with {@code image} (no attention), and
 * stepped at {@code dt} until the largest per-step |dz|/dt over both areas is at most {@code rateTol}, or {@code capT}
 * (the stop rule of the LAMINART capability runs, {@code LaminartCapabilityKit.drive}, including its five-step minimum). The circuit has batch 1 on a lattice of {@code rows x cols} cells; {@link #core5Cg4}
 * builds the default one, and a caller may pass its own.
 * Not thread safe: one instance per thread.
 */
public final class LaminartBoundary {

    /**
     * The input gain of the default boundary: the circuit's input is the front end's S times this. Set on four held-out squares
     * (seeds 9000 to 9003; docs/fillingin/README.md, "The wiring"): below 6 a weak square forms no wall, 6 to 10 close all four.
     */
    public static final float INPUT_GAIN = 10f; // engineering: held-out squares, g_in

    /** The output gain of the default boundary: Y = this times the mean of F over the four cells around a corner (README, L5). */
    public static final float OUTPUT_GAIN = 5.6f; // engineering: held-out squares, g_out (1.5 / median weakest link 0.267)

    /** The cap on settle time of the default boundary, in time units at dt 0.1 (the F3 rerun of 2026-12-10, lamina-y7q). */
    public static final float CAP_T = 10000f; // engineering: declared before the F3 rerun of 2026-12-10, at which 15 of 17 displays settle by it (F3a then scored 121 of 138)

    /**
     * The default boundary on a {@code rows x cols} lattice: the {@code core5-cg4} kit circuit ({@link LaminartCore5Cg4}) with
     * its own Gamma, dt and stop rule, {@link #OUTPUT_GAIN} and the cap {@link #CAP_T}. The input gain {@link #INPUT_GAIN}
     * belongs to the caller of {@link #compute}.
     */
    public static LaminartBoundary core5Cg4(int rows, int cols) {
        return new LaminartBoundary(LaminartCore5Cg4.circuit(rows, cols), new LaminartLattice(rows, cols, LaminartOrientations.PRINT_ORIENTATIONS),
                                    LaminartCore5Cg4.GAMMA, OUTPUT_GAIN, LaminartCore5Cg4.DT, LaminartCore5Cg4.RATE_TOL, CAP_T);
    }

    private final LaminartCircuit circuit;
    private final int rows, cols, nk, z1, z2;
    private final float gamma, gain, dt, rateTol, capT;
    private final float[] f;
    private float lastT;
    private long steps;
    private double lastRate = Double.NaN;
    private boolean lastConverged;

    /**
     * @param circuit V1 and V2, batch 1, on {@code lattice}
     * @param gamma   the output threshold Gamma of F (the circuit's own)
     * @param gain    the scale from sum_k F to Y (engineered)
     * @param dt      the time step
     * @param rateTol the stop rule: largest per-step |dz|/dt
     * @param capT    the cap on time
     */
    public LaminartBoundary(LaminartCircuit circuit, LaminartLattice lattice, float gamma, float gain, float dt,
                            float rateTol, float capT) {
        if (circuit.batch() != 1) throw new IllegalArgumentException("batch " + circuit.batch());
        this.circuit = circuit;
        this.rows = lattice.rows();
        this.cols = lattice.cols();
        this.nk = lattice.cells();
        this.z1 = circuit.stateOffsets()[3]; // engineering: V1 z is the fourth of stateOffsets (v+, v-, m, z, ...)
        this.z2 = circuit.v2StateOffsets()[1];
        this.gamma = gamma;
        this.gain = gain;
        this.dt = dt;
        this.rateTol = rateTol;
        this.capT = capT;
        this.f = new float[rows * cols];
    }

    /** Rest, load {@code image} (rows x cols, row-major, no attention), settle to the cap given at construction. */
    public void settle(float[] image) {
        begin(image);
        advance(capT);
    }

    /** Zero the circuit and load {@code image}; no step is taken. */
    public void begin(float[] image) {
        Arrays.fill(circuit.v1().state(), 0f);
        Arrays.fill(circuit.v2().state(), 0f);
        circuit.stimulus(image, 0, 0f, 0f, 0f);
        steps = 0;
        lastConverged = false;
        lastRate = Double.NaN;
        lastT = 0f;
    }

    /**
     * Step on from where the last call stopped until the rule holds or time {@code untilT} is reached; true if the
     * rule holds (a later call then does nothing). The first call after {@link #begin} starts at t = 0.
     */
    public boolean advance(float untilT) {
        float[] prev = new float[2 * nk]; // engineering: both areas' z
        long cap = Math.round(untilT / dt);
        while (steps < cap && !lastConverged) {
            System.arraycopy(circuit.v1().state(), z1, prev, 0, nk); // state() is read afresh: the module swaps its buffers
            System.arraycopy(circuit.v2().state(), z2, prev, nk, nk);
            circuit.step(dt);
            steps++;
            float[] s1 = circuit.v1().state(), s2 = circuit.v2().state();
            double rate = 0;
            for (int i = 0; i < nk; i++) {
                rate = Math.max(rate, Math.max(Math.abs(s1[z1 + i] - prev[i]), Math.abs(s2[z2 + i] - prev[nk + i])) / dt);
            }
            lastRate = rate;
            if (steps >= 5 && rate <= rateTol) { // engineering: the first step only solves the equilibria and moves nothing (LaminartCapabilityKit.drive's rule)
                lastConverged = true;
            }
        }
        lastT = steps * dt;
        return lastConverged;
    }

    /** {@code y} of {@code (rows - 1) x (cols - 1)} corners, from the circuit's present state. */
    public void read(float[] y) {
        int plane = rows * cols;
        float[] s2 = circuit.v2().state();
        for (int c = 0; c < plane; c++) {
            float sum = 0f;
            for (int k = nk / plane - 1; k >= 0; k--) sum += Math.max(s2[z2 + k * plane + c] - gamma, 0f);
            f[c] = sum;
        }
        int bc = cols - 1;
        for (int a = 0; a < rows - 1; a++) {
            for (int b = 0; b < bc; b++) {
                int i = a * cols + b;
                y[a * bc + b] = gain * 0.25f * (f[i] + f[i + 1] + f[i + cols] + f[i + cols + 1]); // engineering: the mean of the four cells around a corner
            }
        }
    }

    /** {@link #settle} then {@link #read}. */
    public void compute(float[] image, float[] y) {
        settle(image);
        read(y);
    }

    /** The F plane, sum over orientation, before the lattice shift (zero-copy; valid after {@link #read}). */
    public float[] outputPlane() { return f; }

    /** The scale from sum_k F to Y. */
    public float gain() { return gain; }

    /** The cap on settle time. */
    public float capT() { return capT; }

    /** Time at which the last {@link #settle} stopped. */
    public float lastT() { return lastT; }

    public boolean lastConverged() { return lastConverged; }

    /** The largest per-step |dz|/dt of the last step taken (NaN before any). */
    public double lastRate() { return lastRate; }
}
