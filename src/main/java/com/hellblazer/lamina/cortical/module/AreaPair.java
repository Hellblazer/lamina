// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.module;

import com.hellblazer.lamina.cortical.layer.Layer;
import com.hellblazer.lamina.cortical.layer.RateCheck;
import com.hellblazer.lamina.cortical.pathway.LearningLaw;

import java.util.ArrayList;
import java.util.List;

/**
 * Two cortical areas joined by a {@link Projection}, and the one place the two-area step sequence is
 * written (RDR-093 survey failure 9: the bottom-up/top-down sequence hand-written at four sites).
 *
 * <p>Without equilibrium populations or an algebraic chain, a step binds each area to the other, runs phase A of
 * both, phase B of both, then swaps both, so every derivative reads one time point (simultaneous explicit Euler).
 *
 * <p>An optional law stage (kit record K60, RDR-099) sits between phase A and phase B of the unstaged step: each
 * {@link LearningLaw} reads the current slabs, as phase B does, and writes its weights in place, so the system with its
 * weights takes one simultaneous explicit Euler step. Phase A has already summed with the weights before the update.
 * With no law the step is as it was. A staged pair and a batch above 1 refuse a law at construction.
 *
 * <p>With them, the step is staged (kit record K57, RDR-095 Phase 1 Step 6), five stages and one swap: (1) phase A
 * of both areas from t; (2) the integrated populations of both, explicit Euler into the next slabs; (3) phase A' of
 * both, the reductions an equilibrium population reads, recomputed from the t+dt values; (4) the algebraic chain
 * (LAMINART's S and C, eqs 10-12) into the next slabs; (5) the equilibrium populations of both areas in their
 * derived order (x_V2, x_V1, y_V2, y_V1 for LAMINART), each an exact solve from the t+dt values, into the next
 * slabs. The order and the A' set come from the term graph at construction ({@link StagePlan}), which refuses an
 * equilibrium cycle. Before the first staged step, and the first after {@link #invalidate}, the
 * equilibria are solved from the current state ({@link #solveEquilibria}), unless the caller has done so.
 *
 * <p>The tie-break among independent equilibrium populations only fixes a reproducible order: each is an exact solve
 * from values already final in the next slabs, so any topological order gives the same values. After a staged step,
 * {@link CorticalModule#scratch} holds the phase-A' reductions at t+dt and every other reduction at t; after
 * {@link #solveEquilibria}, a reduction that reads an equilibrium population still holds its value from before the
 * solve.
 */
public final class AreaPair {

    private final CorticalModule lower;
    private final CorticalModule upper;
    private final Projection projection;
    private final AlgebraicChain chain;
    private final StagePlan plan;
    private final CorticalModule[] stepArea;
    private final int[] stepIndex;
    private final LearningLaw[] laws;
    private final List<LearningLaw.Checkpoint> checkpoints;
    private boolean solved;

    public AreaPair(CorticalModule lower, CorticalModule upper, Projection projection) {
        this(lower, upper, projection, null);
    }

    /** @param chain circuit-level algebraic code for stage 4, or null for none */
    public AreaPair(CorticalModule lower, CorticalModule upper, Projection projection, AlgebraicChain chain) {
        this(lower, upper, projection, chain, new LearningLaw[0]);
    }

    /**
     * @param chain circuit-level algebraic code for stage 4, or null for none
     * @param laws  slow-weight laws (K60), none for a frozen pair; refused on a staged pair and above batch 1
     */
    public AreaPair(CorticalModule lower, CorticalModule upper, Projection projection, AlgebraicChain chain,
                    LearningLaw[] laws) {
        if (lower.batch() != upper.batch()) {
            throw new IllegalArgumentException("batch " + lower.batch() + " != " + upper.batch());
        }
        this.lower = lower;
        this.upper = upper;
        this.projection = projection;
        this.chain = chain;
        boolean staged = chain != null || lower.equilibria().length > 0 || upper.equilibria().length > 0;
        if (laws.length > 0 && staged) {
            throw new IllegalArgumentException("a learning law on a staged pair: phase A' would need a ruling on "
                                               + "whether it reads the weights before or after the update (K60)");
        }
        if (laws.length > 0 && lower.batch() > 1) {
            throw new IllegalArgumentException("a learning law at batch " + lower.batch()
                                               + ": members cannot share weights that change (K4 is not built)");
        }
        this.laws = laws.clone();
        if (RateCheck.ON && laws.length > 0) {
            checkpoints = new ArrayList<>();
            for (LearningLaw law : this.laws) {
                LearningLaw.Checkpoint checkpoint = law.newCheckpoint();
                if (checkpoint != null) {
                    checkpoints.add(checkpoint);
                }
            }
        } else {
            checkpoints = null;
        }
        this.plan = staged ? StagePlan.of(lower, upper) : null;
        int n = staged ? plan.order.size() : 0;
        this.stepArea = new CorticalModule[n];
        this.stepIndex = new int[n];
        for (int s = 0; s < n; s++) {
            stepArea[s] = plan.order.get(s).area() == 0 ? lower : upper;
            stepIndex[s] = plan.order.get(s).index();
        }
        if (staged) {
            plan.prime(lower, upper);
        }
    }

    public CorticalModule lower() { return lower; }

    public CorticalModule upper() { return upper; }

    public Projection projection() { return projection; }

    /** Whether this pair steps in stages (K57). */
    public boolean staged() { return plan != null; }

    /** The equilibrium populations in evaluation order; empty unless staged. */
    public List<Layer> equilibriumOrder() {
        List<Layer> out = new ArrayList<>();
        if (plan != null) {
            for (StagePlan.Step s : plan.order) out.add(s.layer());
        }
        return out;
    }

    /**
     * One step. {@code input} is the lower area's external input [cell][batch].
     *
     * <p>On a rate-checked learned step, a runtime exception in a law or phase B restores checkpointed law
     * state (both weight arrays for each built-in law) before rethrowing. The current activity slabs are
     * published only after both phases B succeed. Public scratch retains the latest phase-A reductions
     * and the unpublished destination slabs may contain partial phase-B output. The next attempt recomputes
     * phase A and writes the destination slabs again. Custom laws without checkpoints and other custom
     * side effects, including writes to current activities, are outside this rollback.
     */
    public void step(float[] input, float dt) {
        if (plan == null) {
            lower.bind(upper, input);
            upper.bind(lower, input);
            lower.phaseA();
            upper.phaseA();
            if (checkpoints == null) {
                updateAndIntegrate(dt);
            } else {
                updateAndIntegrateChecked(dt);
            }
            lower.swap();
            upper.swap();
            return;
        }
        if (!solved) {
            solveEquilibria(input);
        }
        lower.bind(upper, input);
        upper.bind(lower, input);
        lower.phaseA();
        upper.phaseA();
        lower.phaseB(dt);
        upper.phaseB(dt);
        lower.bindNext(upper, input);
        upper.bindNext(lower, input);
        lower.phaseAPrime();
        upper.phaseAPrime();
        if (chain != null) {
            chain.run(lower.next(), upper.next());
        }
        for (int s = 0; s < stepArea.length; s++) {
            stepArea[s].equilibrium(stepIndex[s], dt);
        }
        lower.swap();
        upper.swap();
    }

    private void updateAndIntegrate(float dt) {
        for (int k = 0; k < laws.length; k++) {
            laws[k].update(lower.state(), upper.state(), dt);
        }
        lower.phaseB(dt);
        upper.phaseB(dt);
    }

    private void updateAndIntegrateChecked(float dt) {
        for (int k = 0; k < checkpoints.size(); k++) {
            checkpoints.get(k).save();
        }
        try {
            updateAndIntegrate(dt);
        } catch (RuntimeException failure) {
            for (int k = checkpoints.size() - 1; k >= 0; k--) {
                try {
                    checkpoints.get(k).restore();
                } catch (RuntimeException restoreFailure) {
                    if (restoreFailure != failure) {
                        failure.addSuppressed(restoreFailure);
                    }
                }
            }
            throw failure;
        }
    }

    /**
     * Solve the equilibria (and run the chain) in the current slabs from the current state: phase A of both, the
     * chain, then each equilibrium population in order. The staged step calls this before its first step and after
     * {@link #invalidate}; call it directly to read the t = 0 values before stepping.
     */
    /**
     * Mark the equilibria stale: the next staged step solves them from the current state first. Call after writing a
     * new initial state or changing the input, since an equilibrium population is an algebraic function of both and
     * phase A reads its value at t.
     */
    public void invalidate() { solved = false; }

    public void solveEquilibria(float[] input) {
        if (plan == null) {
            return;
        }
        lower.bind(upper, input);
        upper.bind(lower, input);
        lower.phaseA();
        upper.phaseA();
        if (chain != null) {
            chain.run(lower.state(), upper.state());
        }
        for (int s = 0; s < stepArea.length; s++) {
            stepArea[s].equilibrium(stepIndex[s], 0f);
        }
        solved = true;
    }
}
