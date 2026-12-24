// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.match;

import java.util.Arrays;

/**
 * The committed-identity tags of KG14's supervised learning (lamina-63u, fifth round), and the teacher's signal that names the list
 * being presented. KG14 (Kazerounian and Grossberg 2014, section 6.2.6 and the supervised-learning simulation, T3 e085cae0 and e63b108c)
 * prints a discrete rule: "If a sequence is presented, and a list chunk wins the competition (exceeds the threshold activity of 0.2),
 * if the list has not previously been selected in response to any other sequence, the chunk is allowed to learn for five simulation time
 * units, at which point the trial ends. If, however, the selected list chunk has previously been associated with a different sequence,
 * the activity [of] the cell is reset, and the resulting disinhibition of other cells enables another list chunk to win. This reset, or
 * search, process continues until a list chunk is selected which has not previously been committed to an alternate sequence than the one
 * currently being presented."
 *
 * <ol>
 *   <li>{@code tag_J}: the identity of the list chunk J was first selected for, or none. <b>Printed</b> as a fact ("has previously been
 *       selected in response to any other sequence"); <b>engineered</b> as an integer register, set by {@link #commit} when the trial
 *       ends with an untagged chunk as its winner (the chunk "is allowed to learn for five simulation time units, at which point the
 *       trial ends": the learning is the trial's last five time units, so the tag is set at its end). A tagged chunk is never
 *       re-tagged. The print says nothing of a chunk selected again for the sequence it already holds: it learns, as the later
 *       presentations of 4-3-2-1 show (no resets from the 6th, e085cae0), so it is not reset. The tag is also the end of the chunk's
 *       commitment: with a {@link Commitment}, {@link SearchLearner} completes it ({@link Commitment#complete}) when {@link #commit}
 *       tags a chunk, so a chunk that holds an identity does not fast-commit again, and withdraws the commitment ({@link Commitment#withdraw}) of every chunk that holds none at the trial's end (lamina-nao).</li>
 *   <li>{@code mu_J = [tag_J set and tag_J != presented]}, 1 or 0: the teacher's comparison of the chunk's committed identity with the
 *       identity of the list now presented. <b>Printed</b> as the test "previously associated with a different sequence";
 *       <b>engineered</b> as a 0/1 input held for the trial (it is filled by {@link #present} at the trial's start, outside the
 *       dynamics, as a teacher's signal is), which drives the orienting node of {@link MatchReset} through
 *       {@code m = 1 - h(c_J*) mu_J*} ({@link MatchKind#IDENTITY}). With no teacher ({@code presented < 0}) every {@code mu} is 0.</li>
 * </ol>
 *
 * <p><b>Eligibility</b> (optional, engineered, lamina-63u's eligibility round; an RDR-100 departure). With a {@code key} per chunk, list
 * {@code l} (identity {@code l}, the list of chunk {@code l}) may be learned only by chunks with {@code key[j] == key[l]}. KG14 prints no
 * such training rule. What it prints near it: selection between list chunks of one length that receive different inputs works "so long as
 * the weights to the Masking Field are balanced", the chunk that "receives all of its bottom-up inputs" being selected (T3 45b31381, a
 * statement about selection, not about which chunk may learn); and the 1/|J| scaling of the initial weights keeps cells that code lists of a
 * given length from becoming too active in response to shorter sequences (T3 70196649, section 6.2.3). From the calibrated start an untagged
 * chunk of a bigger item set can still win a shorter list, and a four-item chunk that learned a three-item list then captures the lists of
 * its items; the rule keeps it from learning them. {@link #forbidden} names the chunks outside the presented list's family;
 * {@link MatchReset#reset} starts them shut (reset gate 1), so the shunting inhibition holds them near 0 and they do not cross the selection
 * level. They are not exactly inactive: eq 12's and the fast-commit write are scaled by f(c), which is 0 only at c = 0. Measured on a
 * 64-chunk field, IDENTITY with fast commit A = 1000 and the key, 24 trials: the largest change of any forbidden chunk's weight in a trial is
 * 6e-8 (one float step), against .94 for the chunks that learn ({@code IdentityTagsTest}). With the rule read from working memory
 * ({@link WmEligibility}) the chunks are shut only from the end of the presentation, so before the read every chunk may write: the largest
 * change of a chunk outside the list's set is 4.9e-4 in the same measurement. With no key nothing is forbidden and the class is as before.
 *
 * <p>No allocation after the constructor.
 */
public final class IdentityTags {

    /** The tag of a chunk that has not learned a list, and the presented identity when the teacher is off. */
    public static final int NONE = -1;

    private final int[] tag;
    private final float[] mu;
    private final int[] key;
    private final boolean[] forbidden;
    private int presented = NONE;

    public IdentityTags(int chunks) {
        this(chunks, null);
    }

    /**
     * @param key per chunk, its family (for the item-set rule, an id of its item set), or null for no eligibility rule; chunk j may learn
     *            list l only if {@code key[j] == key[l]}
     */
    public IdentityTags(int chunks, int[] key) {
        if (chunks < 1) {
            throw new IllegalArgumentException("chunks " + chunks);
        }
        if (key != null && key.length != chunks) {
            throw new IllegalArgumentException("key " + key.length + " for " + chunks + " chunks");
        }
        this.tag = new int[chunks];
        this.mu = new float[chunks];
        this.key = key == null ? null : key.clone();
        this.forbidden = new boolean[chunks];
        Arrays.fill(tag, NONE);
    }

    /** True when an eligibility key is set. */
    boolean keyed() { return key != null; }

    /** The teacher names the list now presented: every chunk's mismatch input is set for the trial. With a key, identity is below the chunk count. */
    public void present(int identity) {
        if (key != null && identity >= key.length) {
            throw new IllegalArgumentException("identity " + identity + " with a key of " + key.length + " chunks");
        }
        presented = identity;
        for (int j = 0; j < tag.length; j++) {
            mu[j] = identity >= 0 && tag[j] >= 0 && tag[j] != identity ? 1f : 0f;
            forbidden[j] = key != null && identity >= 0 && key[j] != key[identity];
        }
    }

    /**
     * Eligibility read from working memory ({@link WmEligibility}) in place of a key: the chunks it does not name become forbidden for the
     * rest of the trial. Refused with a key.
     */
    public void restrict(boolean[] eligible) {
        if (key != null) {
            throw new IllegalStateException("an eligibility key is set");
        }
        if (eligible.length != tag.length) {
            throw new IllegalArgumentException("eligible " + eligible.length + " for " + tag.length + " chunks");
        }
        for (int j = 0; j < tag.length; j++) {
            forbidden[j] = !eligible[j];
        }
    }

    /** The teacher is off: no chunk is mismatched. */
    public void release() {
        present(NONE);
    }

    /**
     * The trial ended with chunk {@code j} as its winner: an untagged chunk learned the presented list and takes its identity.
     *
     * @return true when the chunk was tagged now, so the caller completes its commitment ({@link Commitment#complete}); false for a chunk
     *         that already held a tag and with no teacher
     */
    public boolean commit(int j) {
        if (presented >= 0 && tag[j] < 0) {
            tag[j] = presented;
            return true;
        }
        return false;
    }

    /** True when an eligibility rule is set and chunk j is outside the presented list's family: it starts the trial shut. */
    public boolean forbidden(int j) { return forbidden[j]; }

    /** Chunk j's mismatch input for the list presented, 1 when it is committed to another list. */
    public float mismatch(int j) { return mu[j]; }

    /** Chunk j's committed identity, or {@link #NONE}. */
    public int tag(int j) { return tag[j]; }

    /** The identity now presented, or {@link #NONE}. */
    public int presented() { return presented; }

    public int chunks() { return tag.length; }

    /** Chunks that carry a tag. */
    public int committed() {
        int n = 0;
        for (int t : tag) {
            n += t >= 0 ? 1 : 0;
        }
        return n;
    }

    /** Set a tag (tests). */
    void set(int j, int identity) { tag[j] = identity; }
}
