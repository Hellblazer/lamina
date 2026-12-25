// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.fillingin;

/**
 * The boundary-gated filling-in cells of Fang and Grossberg (2009, eq 4 on p. 22 and eq 5 on p. 23 of the preprint).
 * Lamina models one channel with nearest-neighbour diffusion on a rectangular lattice.
 *
 * <pre>
 *   phi_z dz_ij/dt = -z_ij + sum_{(p,q) in n(i,j)} (z_pq - z_ij) r_pqij + X_ij            (eq 4)
 *   n(i,j) = { (i-1,j), (i+1,j), (i,j-1), (i,j+1) }                                       (eq 5)
 * </pre>
 *
 * <p>{@code r} comes from {@link BoundaryGate} (eq 6). With {@code L} the weighted graph Laplacian of the lattice,
 * eq 4 is {@code phi_z z' = X - (I + L) z}; {@code I + L} is symmetric positive definite, its smallest eigenvalue is
 * at least one, so z has the equilibrium {@code (I + L) z = X} for every boundary, and the cells in each connected
 * region of the lattice sum to the sum of their inputs (L conserves z). A closed boundary of near-zero
 * conductance therefore leaves each region at the mean of its input, and a gap lets two regions share.
 *
 * <p>The paper's own steady-state form, eq 8 on the page after eq 4, prints the cell's own activity in the numerator
 * sum where the fixed point of eq 4 has the neighbour's; read as printed it gives z = X and nothing fills in. It is
 * taken as a misprint and is not used: the equilibrium solved here is eq 4 with its left side at zero.
 *
 * <p>The stage is stiff (mu is 1000 against a decay of 1), so the production integrators are implicit:
 * {@link #equilibrium} sets phi_z z' = 0 and {@link #step} is one backward-Euler step of eq 4; each solves its
 * system by Jacobi-preconditioned conjugate gradient, matrix free. {@link #stepExplicit} is forward Euler, stable
 * only for {@code dt <= 2 phi_z / (1 + 2 max_i sum_links r)}, kept as the reference the tests compare the implicit
 * step to. Buffers preallocated; no step allocates. Not thread safe.
 */
public final class SurfaceFillIn {

    /**
     * Relative residual at which the conjugate gradient stops. The float residual of this system cannot be pushed below about 1e-4
     * of the right side (the links reach mu = 1000, so a cell's terms are 1000 times its value and FP32 rounding of their sum is
     * 1e-4 of it); the first value, 1e-6, was never reached, and every solve ran to the cap. At 1e-5 a solve takes 700 to 930
     * iterations on the 96 x 96 and 200 x 200 displays, and its answer is within 4e-6 of the largest activity of a
     * double-precision solve to 1e-13 (the answer at the cap was within 1.2e-6; docs/fillingin/README.md, D2).
     */
    static final float TOLERANCE = 1e-5f; // engineering: reached in FP32; the error against a double solve is then under 4e-6 of max z
    /** Iteration cap of one solve; a solve that reaches it has not met {@link #TOLERANCE}, and {@link #lastIterations} says so. */
    static final int MAX_ITERATIONS = 4000; // engineering: cap, five times the iterations the solves take
    /** The true residual replaces the recurrence residual every this many iterations. */
    static final int REFRESH = 50; // engineering: keeps the FP32 recurrence from drifting

    private final BoundaryGate gate;
    private final int rows, cols, cells;
    private final float phi, tolerance;
    private final float[] z, x;
    private final float[] res, dir, ap, pre, invDiag, rhs, dz;
    private int lastIterations;

    public SurfaceFillIn(BoundaryGate gate) {
        this(gate, TOLERANCE);
    }

    /** The cells with another stop rule, for the solver probe ({@code SurfaceFillInProbe}); {@link #TOLERANCE} is the production value. */
    SurfaceFillIn(BoundaryGate gate, float tolerance) {
        this.tolerance = tolerance;
        this.gate = gate;
        this.rows = gate.rows();
        this.cols = gate.cols();
        this.cells = rows * cols;
        this.phi = gate.params().phiZ();
        this.z = new float[cells];
        this.x = new float[cells];
        this.res = new float[cells];
        this.dir = new float[cells];
        this.ap = new float[cells];
        this.pre = new float[cells];
        this.invDiag = new float[cells];
        this.rhs = new float[cells];
        this.dz = new float[cells];
    }

    public BoundaryGate gate() { return gate; }

    /** The cell activities (zero-copy; read only). */
    public float[] activity() { return z; }

    /** Set X, the surface-feature input. */
    public void load(float[] input) { System.arraycopy(input, 0, x, 0, cells); }

    /** z = 0. */
    public void reset() { java.util.Arrays.fill(z, 0f); }

    /** Conjugate gradient iterations of the last solve; {@link #MAX_ITERATIONS} means the tolerance was not met. */
    public int lastIterations() { return lastIterations; }

    /** Run eq 4 to its equilibrium for the loaded input and gate: {@code (I + L) z = X}; returns the iterations. */
    public int equilibrium() {
        System.arraycopy(x, 0, rhs, 0, cells);
        return solve(1f, z);
    }

    /**
     * One backward-Euler step of eq 4, unconditionally stable: {@code ((1 + phi/dt) I + L) dz = X - (I + L) z}, then {@code z += dz}. The
     * system is written for the change, so its right side is the rate of change of eq 4 and the solver's relative tolerance applies to
     * that; written for z' the right side is {@code X + (phi/dt) z}, 1000 times larger at dt = 1e-3, and a relative residual of 1e-5 of it
     * moved z by 2e-4 over 2000 steps.
     */
    public int step(float dt) {
        float k = phi / dt;
        apply(z, ap, 1f);
        for (int i = 0; i < cells; i++) {
            rhs[i] = x[i] - ap[i];
        }
        java.util.Arrays.fill(dz, 0f);
        int it = solve(1f + k, dz);
        for (int i = 0; i < cells; i++) {
            z[i] += dz[i];
        }
        return it;
    }

    /** One forward-Euler step of eq 4: {@code z += (dt / phi_z) (X - (I + L) z)}. Stable only below the bound in the class note. */
    public void stepExplicit(float dt) {
        apply(z, ap, 1f);
        float k = dt / phi;
        for (int i = 0; i < cells; i++) {
            z[i] += k * (x[i] - ap[i]);
        }
    }

    /** The largest stable explicit step, {@code 2 phi_z / (1 + 2 max_i sum_links r)} (Gershgorin bound on I + L). */
    public float stableExplicitStep() {
        float worst = 0f;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                worst = Math.max(worst, diagonal(i, j));
            }
        }
        return 2f * phi / (2f * worst - 1f); // engineering: Gershgorin bound, lambda_max(I + L) <= 1 + 2 max sum r = 2 worst - 1
    }

    /** {@code 1 + sum of the link coefficients at (i, j)}, the diagonal of I + L. */
    private float diagonal(int i, int j) {
        float d = 1f;
        if (j > 0) d += gate.east(i, j - 1);
        if (j < cols - 1) d += gate.east(i, j);
        if (i > 0) d += gate.south(i - 1, j);
        if (i < rows - 1) d += gate.south(i, j);
        return d;
    }

    /** {@code out = (shift I + L) v}, the diffusion terms of eq 4 written as the Laplacian. */
    private void apply(float[] v, float[] out, float shift) {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                int at = i * cols + j;
                float vi = v[at];
                float acc = shift * vi;
                if (j > 0) acc += gate.east(i, j - 1) * (vi - v[at - 1]);
                if (j < cols - 1) acc += gate.east(i, j) * (vi - v[at + 1]);
                if (i > 0) acc += gate.south(i - 1, j) * (vi - v[at - cols]);
                if (i < rows - 1) acc += gate.south(i, j) * (vi - v[at + cols]);
                out[at] = acc;
            }
        }
    }

    /** Solve {@code (shift I + L) u = rhs} from the current {@code u} by preconditioned conjugate gradient. */
    private int solve(float shift, float[] u) {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                invDiag[i * cols + j] = 1f / (diagonal(i, j) + shift - 1f);
            }
        }
        double rhsNorm = 0;
        for (int i = 0; i < cells; i++) {
            rhsNorm += (double) rhs[i] * rhs[i];
        }
        double stop = tolerance * Math.sqrt(rhsNorm);
        if (rhsNorm == 0) {
            java.util.Arrays.fill(u, 0f);
            lastIterations = 0;
            return 0;
        }
        double rz = refresh(shift, u);
        int it = 0;
        while (it < MAX_ITERATIONS && residualNorm() > stop) {
            apply(dir, ap, shift);
            double dap = 0;
            for (int i = 0; i < cells; i++) {
                dap += (double) dir[i] * ap[i];
            }
            float alpha = (float) (rz / dap);
            for (int i = 0; i < cells; i++) {
                u[i] += alpha * dir[i];
                res[i] -= alpha * ap[i];
            }
            it++;
            if (it % REFRESH == 0) {
                rz = refresh(shift, u);
                continue;
            }
            double next = 0;
            for (int i = 0; i < cells; i++) {
                pre[i] = invDiag[i] * res[i];
                next += (double) res[i] * pre[i];
            }
            float beta = (float) (next / rz);
            rz = next;
            for (int i = 0; i < cells; i++) {
                dir[i] = pre[i] + beta * dir[i];
            }
        }
        lastIterations = it;
        return it;
    }

    /** True residual, preconditioned residual and direction restarted; returns {@code res . pre}. */
    private double refresh(float shift, float[] u) {
        apply(u, ap, shift);
        double rz = 0;
        for (int i = 0; i < cells; i++) {
            res[i] = rhs[i] - ap[i];
            pre[i] = invDiag[i] * res[i];
            dir[i] = pre[i];
            rz += (double) res[i] * pre[i];
        }
        return rz;
    }

    private double residualNorm() {
        double s = 0;
        for (int i = 0; i < cells; i++) {
            s += (double) res[i] * res[i];
        }
        return Math.sqrt(s);
    }
}
