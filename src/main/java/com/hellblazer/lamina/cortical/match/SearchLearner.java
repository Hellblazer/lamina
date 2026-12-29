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
     * @param shut    chunks whose reset gate was above {@link #SHUT} ({@link #RESET} with a teacher) at the end: the chunks the search passed over
     * @param match   the match at the trial's end
     */
    public record Trial(int number, int chunk, int winner, int cross, int end, int shut, float match) {}

    /** A gate above this level counts a chunk as passed over: a charged gate need only hold its chunk below the selection level. */
    static final float SHUT = 0.05f; // engineering: count threshold only (RDR-100, lamina-63u), a quarter of the eq 11 selection level .2

    /**
     * The identity match's count level: a gate that stops a chunk (the shunting inhibition {@code iota R} collapses its activity) charges to
     * about .05 and no further, because the activity, and with it the charging signal, is gone; the other chunks' gates stay near 0.
     */
    static final float RESET = 0.01f; // engineering: count threshold only (RDR-100, lamina-63u), a fifth of SHUT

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
    private final IdentityTags tags;
    private final WmEligibility wm;
    private final float[] gated;
    private int wmEarly;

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
        this(d, precision, dt, alpha, selection, params, maxTime, commit, params.kind() == MatchKind.IDENTITY);
    }

    /**
     * @param teacher a teacher names each trial's list and the chunks carry committed identities ({@link IdentityTags}, KG14's supervised
     *                reset): required for {@link MatchKind#IDENTITY} and refused for any other match
     */
    public SearchLearner(Kg14Description d, Precision precision, double dt, float alpha, Kg14Selection selection, MatchParams params,
                         double maxTime, CommitParams commit, boolean teacher) {
        this(d, precision, dt, alpha, selection, params, maxTime, commit, teacher, null);
    }

    /**
     * @param key with a teacher, per chunk its family: chunk j may learn list l (the own list of chunk l) only if {@code key[j] == key[l]}
     *            ({@link IdentityTags}); the other chunks start every trial shut. Null for no rule: then the trial is the one without it, bit for bit
     */
    public SearchLearner(Kg14Description d, Precision precision, double dt, float alpha, Kg14Selection selection, MatchParams params,
                         double maxTime, CommitParams commit, boolean teacher, int[] key) {
        this(d, precision, dt, alpha, selection, params, maxTime, commit, teacher, key, null);
    }

    /**
     * @param wm with a teacher and no key, eligibility read from the circuit's working memory ({@link WmEligibility}): at the end of each
     *           trial's presentation the chunks whose item set is not the set of active items are shut for the rest of the trial; until then
     *           none is. Null for no rule: then the trial is the one without it, bit for bit
     */
    public SearchLearner(Kg14Description d, Precision precision, double dt, float alpha, Kg14Selection selection, MatchParams params,
                         double maxTime, CommitParams commit, boolean teacher, int[] key, WmEligibility wm) {
        Objects.requireNonNull(precision, "precision");
        if (key != null && !teacher) {
            throw new IllegalArgumentException("an eligibility key needs a teacher");
        }
        if (wm != null && (!teacher || key != null || wm.chunks() != d.chunkCount() || wm.items() != d.items())) {
            throw new IllegalArgumentException("a WM eligibility rule needs a teacher, no key, and this field's chunks");
        }
        if (teacher != (params.kind() == MatchKind.IDENTITY)) {
            throw new IllegalArgumentException("teacher " + teacher + " with the " + params.kind() + " match");
        }
        if (!(maxTime >= Kg14Params.T_END)) {
            throw new IllegalArgumentException("maxTime " + maxTime);
        }
        this.description = d;
        this.dt = dt;
        Kg14Protocol.steps(dt); // refuses a non-dyadic dt
        if (!(dt * params.iota() < 1)) { // past 1 a shut gate's explicit Euler step turns the chunk's activity negative
            throw new IllegalArgumentException("dt " + dt + " times iota " + params.iota() + " must be below 1");
        }
        if (wm != null && params.lambda() != 0f) {
            throw new IllegalArgumentException("lambda " + params.lambda() + " with a WM eligibility rule: a start-shut gate needs lambda 0");
        }
        this.horizon = Math.toIntExact(Math.round(maxTime / dt));
        this.post = Math.toIntExact(Math.round(Kg14LearningProtocol.POST_CROSSING / dt));
        this.circuit = new Kg14Circuit(d, 1, precision, selection, alpha);
        this.law = circuit.law();
        this.alpha = alpha;
        this.commit = commit == null ? null : new Commitment(d.chunkCount(), commit);
        this.tags = teacher ? new IdentityTags(d.chunkCount(), key) : null;
        this.wm = wm;
        this.gated = wm == null ? null : new float[d.items()];
        this.match = new MatchReset(law.weights(), params, this.commit, tags);
        this.bu = commit == null ? null : new float[d.chunkCount()];
        this.items = d.items();
        this.chunks = d.chunkCount();
        this.orders = d.orders();
    }

    public Kg14Circuit circuit() { return circuit; }

    public MatchReset match() { return match; }

    /** The committed identities, or null with no teacher. */
    public IdentityTags tags() { return tags; }

    /** The chunks' commitment, or null for none. */
    public Commitment commitment() { return commit; }

    public Kg14Description description() { return description; }

    /** The WM eligibility rule, or null. */
    public WmEligibility wm() { return wm; }

    /** Trials in which a chunk was already above the selection level when the eligibility was read from working memory. */
    public int wmEarlyTrials() { return wmEarly; }

    public double dt() { return dt; }

    /** Trial k presents the own list of chunk {@code (k - 1) mod chunks}; with a teacher its identity is that chunk's index. */
    public Trial present(int number) {
        if (number < 1) {
            throw new IllegalArgumentException("trial " + number);
        }
        int chunk = (number - 1) % chunks;
        return run(number, chunk, orders[chunk], null);
    }

    /** A trial on a list the caller gives (chunk -1); with a teacher its identity is {@link IdentityTags#NONE}, so no chunk is mismatched. */
    public Trial presentList(int number, int[] list) {
        return run(number, -1, list.clone(), null);
    }

    /** A trial on a list the caller gives, with the teacher naming it {@code identity}. */
    public Trial presentList(int number, int[] list, int identity) {
        return presentList(number, list, identity, null);
    }

    /**
     * A trial on a list the caller gives, with the teacher naming it {@code identity}, whose input cells {@code source} drives.
     *
     * @param source the input, one item per {@link Kg14Protocol} pulse; null for the paper's pulses, and then the trial is the one without a source, bit for bit
     */
    public Trial presentList(int number, int[] list, int identity, ListInput source) {
        if (tags == null) {
            throw new IllegalStateException("no teacher");
        }
        return run(number, identity, list.clone(), source);
    }

    private Trial run(int number, int chunk, int[] list, ListInput source) {
        for (int item : list) {
            if (item < 0 || item >= items) {
                throw new IllegalArgumentException("item " + item + " outside [0, " + items + ")");
            }
        }
        circuit.reset();
        Arrays.fill(circuit.input(), 0f);
        if (tags != null) {
            tags.present(chunk); // before the reset: it starts the chunks outside the list's family shut
        }
        match.reset();
        if (source != null) {
            source.reset();
        }
        float dtf = (float) dt;
        int stop = horizon, step = 0, winner = -1, cross = -1;
        int lastItem = list.length - 1;
        int readAt = wm == null ? -1 : Math.toIntExact(Math.round((lastItem * ((double) Kg14Params.ALPHA + Kg14Params.BETA) + Kg14Params.ALPHA) / dt)); // the last pulse ends
        boolean over = false;
        while (step < stop) {
            if (source == null) {
                Kg14Protocol.write(list, step, dt, circuit.input(), items, 0, 1);
            } else {
                source.write(list, step, dt, circuit.input());
            }
            circuit.step(dtf);
            step++;
            if (step == readAt) {
                restrictFromWm(over);
            }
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
                stop = step + post; // step < horizon here, so this is below horizon + post
            } else if (!now && over) {
                winner = -1;
                cross = -1;
                stop = horizon;
            }
            over = now;
        }
        if (tags != null && winner >= 0) {
            if (tags.commit(winner) && commit != null) { // the chunk that learned the list for the trial's last five time units takes its identity if it had none
                commit.complete(winner); // and its commitment is complete: a chunk holding a tag is a committed category, so fast commit is over (lamina-nao)
            }
        }
        if (tags != null && commit != null) { // with the tag the commitment is one state: k = 1 for a chunk that holds an identity, 0 for one that does not (lamina-nao)
            for (int j = 0; j < chunks; j++) {
                if (tags.tag(j) == IdentityTags.NONE && commit.k(j) != 0f) {
                    commit.withdraw(j); // a chunk the search passed over did not resonate: what it charged while it led is withdrawn
                }
            }
        }
        return new Trial(number, chunk, winner, cross, step, match.shut(tags == null ? SHUT : RESET), match.match());
    }

    /** The end of the presentation: read the gated signal {@code x_i Z_i} the chunks read, name the eligible chunks, shut the others. */
    private void restrictFromWm(boolean early) {
        for (int i = 0; i < items; i++) {
            gated[i] = circuit.x(i, 0) * circuit.z(i, 0);
        }
        wm.evaluate(gated);
        tags.restrict(wm.mask());
        match.shutForbidden();
        wmEarly += early ? 1 : 0;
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
