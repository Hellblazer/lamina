// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.lightness;

import com.hellblazer.lamina.cortical.kernel.Kernels;

/**
 * The inner segment of the photoreceptor and the horizontal-cell syncytium it feeds back to (Hong & Grossberg
 * 2004, eqs A4-A8): spatial contrast adaptation.
 *
 * <pre>
 *   S_ij = s_ij / (f(H_ij) (Bs - s_ij) + 1),  f(H) = Bh exp(H)             (A4)
 *   H_ij = aH h_ij^2 / (bH^2 + h_ij^2)                                      (A5)
 *   dh_ij/dt = -h_ij + sum_{N_ij} P_pqij (h_pq - h_ij) + S_ij               (A6)
 *   P_pqij = 1 - 1 / (1 + exp[-(|S_ij - S_pq| - beta_p) / lambda_p])        (A7)
 *   N_ij = {(p,q): dist <= eps_H, (p,q) != (i,j)}                            (A8)
 * </pre>
 *
 * <p>The two stages are a loop: S depends on h through H, and h is driven by S and gated by differences of S.
 * The output the model uses is the steady state (Fig 2F, "steady-state activities of HCs"), where A6's right side
 * is zero; both entry points reach it.
 *
 * <p><b>Stiffness and the integrator.</b> A6's diffusion term has {@code |N|} = 528 neighbours at eps_H = 13 (the
 * lattice points of the radius-13 disc without its centre; {@link #neighbours}), each with permeability up to 1, so
 * the explicit-Euler stability bound is {@code dt < 2 / (1 + 2 d_max)} with {@code d_max = max_i sum_q P_iq}
 * (Gershgorin: the eigenvalues of {@code -(1 + d) I + P} lie in {@code [-(1 + 2 d_max), 0]}): 1.89e-3 on a uniform
 * 200 x 200 field, where every permeability is nearly 1 and d_max is 527.9 (measured); a field with closed junctions
 * has smaller degrees and a larger bound. {@link #explicitStep} is that integrator, refuses a step past {@link #stableDt}, and is what
 * the solver tests use on small grids. {@link #settle} is the production solver (departure D2): backward Euler in
 * pseudo-time with S and P taken from the previous step, each step's linear system solved by Jacobi-preconditioned
 * conjugate gradients (the system {@code (1/dt + 1 + d_i) x_i - sum_q P_iq x_q = F_i}, for the change x of h, is
 * symmetric positive definite because P is symmetric). A fixed point of the iteration has {@code F = 0}, the
 * printed A6; {@link #residual} and {@link #lastResidual} report {@code max |F|}.
 *
 * <p>State, permeabilities and conjugate-gradient vectors are preallocated; no allocation after construction.
 * Cells are padded by eps_H on each side so the neighbour read is one offset with no bounds test; the permeability
 * of a neighbour outside the image is 0, so the padding never contributes.
 */
public final class HorizontalCellNetwork {

    private final LightnessParams p;
    private final int rows, cols, cells, radius, pcols, psize, n;
    private final int[] off, dr, dc;     // neighbour k: padded-index offset, row and column offsets
    private final float[] perm;          // [k][cell]: P of neighbour k of cell, 0 outside the image
    private final float[] deg;           // d_i = sum_k P_ik
    private final float[] hp;            // h, padded
    private final float[] s;             // light-adapted input (A1), copy
    private final float[] mod;           // S (A4)
    private final float[] res, dir, ap, pre, tmp, delta, increment; // padded work vectors of the solver
    private float dtPseudo = 1f; // engineering: largest pseudo-time step of the backward-Euler solve
    private static final float CG_RELATIVE = 1e-3f; // engineering: relative size of the conjugate-gradient residual; the fixed point does not depend on it
    private static final int CG_LIMIT = 500; // engineering: conjugate-gradient iteration cap
    private float lastResidual;
    private static final float TABLE_STEP = 1e-4f; // engineering: spacing of the permeability table, 1% of lambda_p
    private static final float TABLE_SPAN = 40f; // engineering: the table ends 40 lambda_p above beta_p, where P < 5e-18
    private final float[] table;     // P at multiples of TABLE_STEP, last entry 0
    private final float tableInv;    // 1 / TABLE_STEP
    private int cgIterations;
    private float lastStep;
    /** Smallest pseudo-time step of {@link #settle}. */
    public static final float MIN_STEP = 1e-3f; // engineering: floor of the step control

    public HorizontalCellNetwork(LightnessParams p, int rows, int cols) {
        this.p = p;
        this.rows = rows;
        this.cols = cols;
        this.cells = rows * cols;
        this.radius = p.epsH();
        this.pcols = cols + 2 * radius; // engineering: padding of eps_H on both sides
        this.psize = (rows + 2 * radius) * pcols; // engineering: padded cell count
        int count = 0;
        for (int a = -radius; a <= radius; a++) {
            for (int b = -radius; b <= radius; b++) {
                if ((a != 0 || b != 0) && a * a + b * b <= radius * radius) {
                    count++;
                }
            }
        }
        this.n = count;
        this.off = new int[n];
        this.dr = new int[n];
        this.dc = new int[n];
        int k = 0;
        for (int a = -radius; a <= radius; a++) {
            for (int b = -radius; b <= radius; b++) {
                if ((a != 0 || b != 0) && a * a + b * b <= radius * radius) { // eq 8 p. 803 (A8)
                    dr[k] = a;
                    dc[k] = b;
                    off[k] = a * pcols + b;
                    k++;
                }
            }
        }
        this.perm = new float[n * cells];
        this.deg = new float[cells];
        this.hp = new float[psize];
        this.s = new float[cells];
        this.mod = new float[cells];
        this.res = new float[psize];
        this.dir = new float[psize];
        this.ap = new float[psize];
        this.pre = new float[psize];
        this.tmp = new float[psize];
        this.delta = new float[psize];
        this.increment = new float[psize];
        int m = (int) Math.ceil((p.betaP() + TABLE_SPAN * p.lambdaP()) / TABLE_STEP) + 1;
        this.table = new float[m + 1];
        for (int i = 0; i < m; i++) {
            table[i] = permeability(i * TABLE_STEP);
        }
        this.tableInv = 1f / TABLE_STEP;
    }

    /** Number of neighbours of an interior cell, {@code |N_ij|} (A8). */
    public int neighbours() { return n; }

    private int at(int r, int c) { return pcols * (r + radius) + c + radius; }

    /** h at (r, c). */
    public float hc(int r, int c) { return hp[at(r, c)]; }

    /** The current S (A4), row-major; zero-copy, read only. */
    public float[] modulated() { return mod; }

    /** Copy h (row-major) into {@code out}. */
    public void copyHc(float[] out) {
        for (int r = 0; r < rows; r++) {
            System.arraycopy(hp, at(r, 0), out, r * cols, cols);
        }
    }

    /** Set h (row-major) from {@code in}. */
    public void setHc(float[] in) {
        java.util.Arrays.fill(hp, 0f);
        for (int r = 0; r < rows; r++) {
            System.arraycopy(in, r * cols, hp, at(r, 0), cols);
        }
    }

    /** Set h to 0 everywhere. */
    public void reset() { java.util.Arrays.fill(hp, 0f); }

    /** Conjugate-gradient iterations of the last pseudo-time step. */
    public int lastCgIterations() { return cgIterations; }

    /** Largest pseudo-time step of {@link #settle}; the fixed point does not depend on it. */
    public void pseudoTimeStep(float dt) { this.dtPseudo = dt; }

    // ---- A4, A5, A7 ----

    /** A5: {@code H = aH h^2 / (bH^2 + h^2)}, the Hill form with exponent 2 of {@link Kernels#hill}. */
    float sigmoid(float h) { return p.aH() * Kernels.hill(h, 2, p.bH() * p.bH()); } // eq 5 p. 801 (A5)

    /** A4: {@code S = s / (Bh exp(H) (Bs - s) + 1)}. */
    float modulate(float sIn, float h) {
        float f = p.bh() * (float) Math.exp(sigmoid(h)); // eq 4 p. 801 (A4)
        return sIn / (f * (p.bs() - sIn) + 1f);
    }

    /**
     * A7: {@code P = -1 / (1 + exp[-u]) + 1} with {@code u = (|dS| - beta_p) / lambda_p}, evaluated as the identical
     * {@code 1 / (1 + exp[u])}, which has no cancellation where P is small.
     */
    float permeability(float diff) {
        float u = (diff - p.betaP()) / p.lambdaP();
        return 1f / (1f + (float) Math.exp(u));
    }

    /**
     * A7 by linear interpolation in a table of {@link #permeability} (departure D4: the exponential is 60% of the
     * run time at 200 x 200; the interpolation error is below 2e-6, checked by the solver test). Beyond the table
     * P is 0 to float precision.
     */
    float lookup(float diff) {
        float x = diff * tableInv;
        int i = (int) x;
        if (i >= table.length - 1) {
            return 0f;
        }
        float frac = x - i;
        return table[i] + frac * (table[i + 1] - table[i]);
    }

    private void computeModulated() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                mod[r * cols + c] = modulate(s[r * cols + c], hp[at(r, c)]);
            }
        }
    }

    private void computePermeability() {
        for (int i = 0; i < cells; i++) {
            deg[i] = 0f;
        }
        for (int k = 0; k < n; k++) {
            int base = k * cells;
            for (int r = 0; r < rows; r++) {
                int rr = r + dr[k];
                int c0 = Math.max(0, -dc[k]), c1 = Math.min(cols, cols - dc[k]);
                if (rr < 0 || rr >= rows) {
                    c0 = 0;
                    c1 = 0;
                }
                for (int c = 0; c < c0; c++) {
                    perm[base + r * cols + c] = 0f;
                }
                for (int c = c0; c < c1; c++) {
                    float pv = lookup(Math.abs(mod[r * cols + c] - mod[rr * cols + c + dc[k]]));
                    perm[base + r * cols + c] = pv;
                    deg[r * cols + c] += pv;
                }
                for (int c = Math.max(c1, c0); c < cols; c++) {
                    perm[base + r * cols + c] = 0f;
                }
            }
        }
    }

    // ---- the printed ODE, explicit ----

    /** Gershgorin bound of explicit Euler on A6 at the current permeabilities: {@code 2 / (1 + 2 d_max)}. */
    public float stableDt() {
        float dmax = 0f;
        for (int i = 0; i < cells; i++) {
            dmax = Math.max(dmax, deg[i]);
        }
        return 2f / (1f + 2f * dmax); // engineering: Gershgorin bound of -(1 + d) I + P
    }

    /**
     * One forward-Euler step of A6 from the current h, with {@code S} (A4) and {@code P} (A7) taken from it.
     * Refuses a step past {@link #stableDt} of this step's permeabilities.
     */
    public void explicitStep(float[] light, float dt) {
        System.arraycopy(light, 0, s, 0, cells);
        computeModulated();
        computePermeability();
        if (!(dt <= stableDt())) {
            throw new IllegalArgumentException("dt " + dt + " exceeds the explicit stability bound " + stableDt());
        }
        applyRhs(tmp);
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                hp[at(r, c)] += dt * tmp[at(r, c)];
            }
        }
    }

    /** {@code tmp = -h + sum P (h_pq - h) + S} at the current h, S and P (padded layout). */
    private void applyRhs(float[] out) {
        for (int r = 0; r < rows; r++) {
            int base = at(r, 0);
            for (int c = 0; c < cols; c++) {
                out[base + c] = mod[r * cols + c] - hp[base + c] - deg[r * cols + c] * hp[base + c];
            }
            for (int k = 0; k < n; k++) {
                int pb = k * cells + r * cols, hb = base + off[k];
                for (int c = 0; c < cols; c++) {
                    out[base + c] += perm[pb + c] * hp[hb + c];
                }
            }
        }
    }

    /** Largest {@code |dh/dt|} of A6 at the current h, with S and P recomputed from it (zero at a steady state). */
    public float residual(float[] light) {
        System.arraycopy(light, 0, s, 0, cells);
        computeModulated();
        computePermeability();
        applyRhs(tmp);
        float m = 0f;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                m = Math.max(m, Math.abs(tmp[at(r, c)]));
            }
        }
        return m;
    }

    // ---- the production solver ----

    /**
     * Drive h to the steady state of A6 for the light-adapted input {@code light} (A1, row-major): backward-Euler
     * pseudo-time steps until the size of A6's right side, {@code max |F(h)|} with S and P recomputed from h, is below
     * {@code tol}. The test reads the right side itself, at the state about to be returned, so a step that moves
     * nothing because its linear solve stopped early cannot pass it.
     *
     * <p>S and P enter each step from the previous one, and P is a steep function of S (lambda_p = 0.01) while S is
     * a steep function of h (exp H), so a large step overruns the lag and the iteration chatters between two states
     * (the solver test {@code aLargePseudoTimeStepOverrunsTheLaggedFeedback}). The step is therefore controlled: it
     * halves when two consecutive changes point opposite ways, and otherwise grows by a quarter, between
     * {@link #MIN_STEP} and the maximum set by {@link #pseudoTimeStep}. The fixed point does not depend on it.
     *
     * @return the number of steps taken, or {@code -maxSteps} if {@code tol} was not reached; {@link #residual} of
     *         the returned state is {@link #lastResidual}
     */
    public int settle(float[] light, int maxSteps, float tol) {
        System.arraycopy(light, 0, s, 0, cells);
        float dt = Math.min(dtPseudo, 0.05f); // engineering: first step, the scale at which the lag is safe
        boolean havePrev = false;
        java.util.Arrays.fill(delta, 0f);
        for (int step = 0; step < maxSteps; step++) {
            computeModulated();
            computePermeability();
            applyRhs(tmp); // F(h): the right side of A6 at h, with S and P of h
            lastResidual = maxAbs(tmp);
            if (lastResidual < tol) {
                lastStep = dt;
                return step + 1;
            }
            implicitStep(dt);
            float dot = 0f, now = 0f, before = 0f;
            for (int r = 0; r < rows; r++) {
                int base = at(r, 0);
                for (int c = 0; c < cols; c++) {
                    float d = increment[base + c];
                    hp[base + c] += d;
                    dot += d * delta[base + c];
                    now += d * d;
                    before += delta[base + c] * delta[base + c];
                    delta[base + c] = d;
                }
            }
            // consecutive changes that point opposite ways are the lagged feedback overshooting: shorten the step
            boolean reversing = havePrev && dot < 0f && now > 0f && before > 0f;
            dt = reversing ? Math.max(0.5f * dt, MIN_STEP) : Math.min(1.25f * dt, dtPseudo); // engineering: step control
            havePrev = true;
        }
        computeModulated();
        computePermeability();
        applyRhs(tmp);
        lastResidual = maxAbs(tmp);
        lastStep = dt;
        return lastResidual < tol ? maxSteps : -maxSteps;
    }

    private float maxAbs(float[] padded) {
        float m = 0f;
        for (int r = 0; r < rows; r++) {
            int base = at(r, 0);
            for (int c = 0; c < cols; c++) {
                m = Math.max(m, Math.abs(padded[base + c]));
            }
        }
        return m;
    }

    /** {@code max |dh/dt|} of A6 at the state {@link #settle} last returned, S and P recomputed from it. */
    public float lastResidual() { return lastResidual; }

    /** The pseudo-time step in force when {@link #settle} last returned. */
    public float lastPseudoTimeStep() { return lastStep; }

    /**
     * Solve {@code (1/dt + 1 + d_i) x_i - sum_q P_iq x_q = F_i} for the step {@code x = h^{n+1} - h^n}, where F is
     * A6's right side at h held in {@code tmp}: backward Euler of A6 with S and P of h, written for the change. The
     * right side is a rate of order one, so the relative tolerance of the solve is the same at every step size (in
     * the form for h the right side is h/dt + S, which is 1000 at the smallest step and hides a residual of 1e-2 below
     * a relative 1e-6).
     */
    private void implicitStep(float dt) {
        float inv = 1f / dt;
        float rz = 0f;
        for (int r = 0; r < rows; r++) {
            int base = at(r, 0);
            for (int c = 0; c < cols; c++) {
                int cell = r * cols + c;
                pre[base + c] = 1f / (inv + 1f + deg[cell]); // Jacobi preconditioner
                increment[base + c] = 0f;
                res[base + c] = tmp[base + c];
                dir[base + c] = pre[base + c] * res[base + c];
                rz += res[base + c] * dir[base + c];
            }
        }
        float stop = CG_RELATIVE * CG_RELATIVE * rz;
        cgIterations = 0;
        for (int it = 0; it < CG_LIMIT && rz > stop; it++) {
            cgIterations++;
            matvec(dir, inv, ap);
            float dap = 0f;
            for (int r = 0; r < rows; r++) {
                int base = at(r, 0);
                for (int c = 0; c < cols; c++) {
                    dap += dir[base + c] * ap[base + c];
                }
            }
            float alpha = rz / dap;
            float rzNew = 0f;
            for (int r = 0; r < rows; r++) {
                int base = at(r, 0);
                for (int c = 0; c < cols; c++) {
                    increment[base + c] += alpha * dir[base + c];
                    res[base + c] -= alpha * ap[base + c];
                    rzNew += res[base + c] * pre[base + c] * res[base + c];
                }
            }
            float beta = rzNew / rz;
            for (int r = 0; r < rows; r++) {
                int base = at(r, 0);
                for (int c = 0; c < cols; c++) {
                    dir[base + c] = pre[base + c] * res[base + c] + beta * dir[base + c];
                }
            }
            rz = rzNew;
        }
    }

    /** {@code out = ((inv + 1) + d) v - sum_k P_k v_k} over the real cells (padded layout). */
    private void matvec(float[] v, float inv, float[] out) {
        for (int r = 0; r < rows; r++) {
            int base = at(r, 0);
            for (int c = 0; c < cols; c++) {
                out[base + c] = (inv + 1f + deg[r * cols + c]) * v[base + c];
            }
            for (int k = 0; k < n; k++) {
                int pb = k * cells + r * cols, vb = base + off[k];
                for (int c = 0; c < cols; c++) {
                    out[base + c] -= perm[pb + c] * v[vb + c];
                }
            }
        }
    }
}
