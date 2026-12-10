// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.match;

import com.hellblazer.lamina.cortical.kg14.Kg14Circuit;
import com.hellblazer.lamina.cortical.kg14.Kg14Description;
import com.hellblazer.lamina.cortical.kg14.Kg14LearningProtocol;
import com.hellblazer.lamina.cortical.kg14.Kg14Params;
import com.hellblazer.lamina.cortical.kg14.Kg14Protocol;
import com.hellblazer.lamina.cortical.kg14.Kg14Selection;
import com.hellblazer.lamina.cortical.pathway.InstarLaw;
import com.hellblazer.lamina.cortical.pathway.Precision;
import com.hellblazer.lamina.cortical.pathway.SparseRows;

import java.util.Arrays;
import java.util.Objects;

/**
 * KG14's learning trial with ART search (lamina-63u): {@link Kg14LearningProtocol.Learner}'s trial (OR-1: every trial from rest;
 * OR-2: five time units after a crossing; eq 12 attached, a chosen {@link Kg14Selection}) with a {@link MatchReset} stepped after
 * every step of the circuit.
 *
 * <p>The trial's winner is the chunk that last crossed {@link Kg14Params#THRESHOLD} from a state with none above it. When the orienting
 * node shuts the chunk that crossed, no chunk is above the level and the trial is open again; the next crossing is a new winner and the
 * five time units run from it. With no chunk shut the trial is exactly the learner's (winner, crossing, end and weights, bit for bit,
 * at vigilance 0; the test pins it). A trial ends at {@link Kg14Params#T_END} with no winner when no chunk is left to cross.
 */
public final class SearchLearner {

    /**
     * One trial.
     *
     * @param number  k, from 1
     * @param chunk   the chunk whose own list was presented
     * @param winner  chunk index, or -1 for none
     * @param cross   steps taken at the last crossing, or -1
     * @param end     steps taken when the trial ended
     * @param shut    chunks whose reset gate was above {@link #SHUT} at the end: the chunks the search passed over
     * @param match   the match at the trial's end
     */
    public record Trial(int number, int chunk, int winner, int cross, int end, int shut, float match) {}

    /** A gate above this level counts a chunk as passed over: a charged gate need only hold its chunk below the selection level. */
    static final float SHUT = 0.05f; // engineering: count threshold only (RDR-100, lamina-63u), a quarter of the eq 11 selection level .2

    private final Kg14Description description;
    private final double dt;
    private final Kg14Circuit circuit;
    private final InstarLaw law;
    private final MatchReset match;
    private final int items;
    private final int chunks;
    private final int[][] orders;
    private final int horizon;
    private final int post;
    private final float[] bu;
    private final float alpha;
    private final Commitment commit;

    public SearchLearner(Kg14Description d, Precision precision, double dt, float alpha, Kg14Selection selection, MatchParams params) {
        this(d, precision, dt, alpha, selection, params, Kg14Params.T_END);
    }

    public SearchLearner(Kg14Description d, Precision precision, double dt, float alpha, Kg14Selection selection, MatchParams params,
                         double maxTime) {
        this(d, precision, dt, alpha, selection, params, maxTime, null);
    }

    /**
     * @param maxTime the trial's horizon in time units: {@link Kg14Params#T_END} is the learner's; a search that passes over chunks needs
     *                longer (engineering: lamina-63u)
     * @param commit  ART's uncommitted nodes ({@link Commitment}) with these constants, or null for none: then the trial is the one
     *                without them, bit for bit
     */
    public SearchLearner(Kg14Description d, Precision precision, double dt, float alpha, Kg14Selection selection, MatchParams params,
                         double maxTime, CommitParams commit) {
        Objects.requireNonNull(precision, "precision");
        if (!(maxTime >= Kg14Params.T_END)) {
            throw new IllegalArgumentException("maxTime " + maxTime);
        }
        this.description = d;
        this.dt = dt;
        Kg14Protocol.steps(dt); // refuses a non-dyadic dt
        this.horizon = Math.toIntExact(Math.round(maxTime / dt));
        this.post = Math.toIntExact(Math.round(Kg14LearningProtocol.POST_CROSSING / dt));
        this.circuit = new Kg14Circuit(d, 1, precision, selection, alpha);
        this.law = circuit.law();
        this.alpha = alpha;
        this.commit = commit == null ? null : new Commitment(d.chunkCount(), commit);
        this.match = new MatchReset(law.weights(), params, this.commit);
        this.bu = commit == null ? null : new float[d.chunkCount()];
        this.items = d.items();
        this.chunks = d.chunkCount();
        this.orders = d.orders();
    }

    public Kg14Circuit circuit() { return circuit; }

    public MatchReset match() { return match; }

    public Kg14Description description() { return description; }

    public double dt() { return dt; }

    /** Trial k presents the own list of chunk {@code (k - 1) mod chunks}. */
    public Trial present(int number) {
        if (number < 1) {
            throw new IllegalArgumentException("trial " + number);
        }
        int chunk = (number - 1) % chunks;
        return run(number, chunk, orders[chunk]);
    }

    /** A trial on a list the caller gives (chunk -1). */
    public Trial presentList(int number, int[] list) {
        return run(number, -1, list.clone());
    }

    private Trial run(int number, int chunk, int[] list) {
        for (int item : list) {
            if (item < 0 || item >= items) {
                throw new IllegalArgumentException("item " + item + " outside [0, " + items + ")");
            }
        }
        circuit.reset();
        Arrays.fill(circuit.input(), 0f);
        match.reset();
        float dtf = (float) dt;
        int stop = horizon, step = 0, winner = -1, cross = -1;
        boolean over = false;
        while (step < stop) {
            Kg14Protocol.write(list, step, dt, circuit.input(), items, 0, 1);
            circuit.step(dtf);
            step++;
            float[] x = circuit.lower().state(); // the state array is re-read each step: the circuit may swap its buffers
            float[] c = circuit.upper().state();
            if (commit != null) {
                commit.learn(law.weights(), x, 0, c, 0, dtf, alpha); // fast commit: no-op at A = 0
            }
            if (bu != null) {
                for (int j = 0; j < chunks; j++) {
                    bu[j] = circuit.bottomUp(j, 0);
                }
            }
            match.step(x, 0, c, 0, dtf, bu);
            int arg = 0;
            float max = c[0];
            for (int j = 1; j < chunks; j++) {
                if (c[j] > max) {
                    max = c[j];
                    arg = j;
                }
            }
            boolean now = max > Kg14Params.THRESHOLD; // eq 11 p. 012
            if (now && !over) {
                winner = arg;
                cross = step;
                stop = Math.min(step + post, horizon + post);
            } else if (!now && over) {
                winner = -1;
                cross = -1;
                stop = horizon;
            }
            over = now;
        }
        return new Trial(number, chunk, winner, cross, step, match.shut(SHUT), match.match());
    }

    /** The field with the weights a checkpoint freezes: {@code float(hi - lo)} in the description's dense layout. */
    public Kg14Description frozenDescription() {
        SparseRows rows = law.weights();
        float[] frozen = new float[rows.value().length];
        law.frozen(frozen);
        float[] w = new float[items * chunks];
        for (int j = 0; j < chunks; j++) {
            for (int p = rows.start()[j]; p < rows.start()[j + 1]; p++) {
                w[rows.column()[p] * chunks + j] = frozen[p];
            }
        }
        return new Kg14Description(items, description.sets(), description.orders(), w, description.params());
    }
}
