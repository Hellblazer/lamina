// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.listparse.ListParseParams;
import com.hellblazer.lamina.cortical.listparse.ListRecall;
import com.hellblazer.lamina.cortical.listparse.ListStore;

import java.util.List;

/**
 * lamina-qio: the public face of {@link ListRecallStudy}'s package-private draw, for the assumption spikes of RDR-102 in
 * {@code cortical.listparse.recallspike}. It trains and scores a draw exactly as the study does; nothing here changes what the study computes.
 */
public final class ListRecallSpikeBridge {

    /** Steps per time unit of the store's presentation, the study's. */
    public static final int STORE_STEPS = ListRecallStudy.STORE_STEPS;

    private ListRecallSpikeBridge() {}

    /** One trained draw: the lists, KG14's learner's result, and the frozen field. */
    public static final class Draw {
        final ListRecallStudy.Trained t;

        Draw(ListRecallStudy.Trained t) { this.t = t; }

        public int items() { return t.items(); }

        public int seed() { return t.seed(); }

        public int[][] lists() { return t.lists(); }

        public int passes() { return t.passes(); }

        public boolean settled() { return t.settled(); }

        /** Per list, the KG14 chunks that carry its committed identity. */
        public int[][] committed() { return t.committed(); }

        public int chunks() { return t.chunks(); }

        public Kg14Description frozen() { return t.frozen(); }

        /** The unlearned-chunk control of the study: an untagged chunk whose item set no list has. */
        public int control() { return ListRecallStudy.controlChunk(t); }

        /** How many lists the frozen field recognizes with no teacher (the learner's diagnostic, not part of recall). */
        public int recognized() {
            int r = 0;
            for (boolean b : t.recognized()) {
                r += b ? 1 : 0;
            }
            return r;
        }

        /** The store of this draw as the study learns it (the default path: eq 3's term off, each presentation from rest). */
        public ListStore store() {
            return ListRecallStudy.learnStore(t, ListRecallStudy::window, ListParseParams.published(), null, null);
        }

        /** What the study's recall scores on this draw with {@code r} and the rows of {@code s}. */
        public Score score(ListRecall r, ListStore s) {
            var sc = ListRecallStudy.score(t, r, s);
            int k = t.lists().length;
            int exact = 0, held = 0, zero = 0;
            for (int i = 0; i < k; i++) {
                exact += sc.exact()[i] ? 1 : 0;
                held += sc.exactHeld()[i] ? 1 : 0;
                for (int[] z : sc.zeroM()[i]) {
                    zero += z.length > 0 ? 1 : 0;
                }
            }
            return new Score(k, exact, held, zero, sc.unlearned()[0].length > 0 ? 1 : 0, sc.exact(), sc.performed());
        }
    }

    /** Per draw: lists, exact, exact under held noise, M = 0 cues that performed, unlearned-chunk cues that performed (0 or 1), and per list exact and what each chunk performed. */
    public record Score(int lists, int exact, int held, int zeroPerforming, int unlearnedPerforming, boolean[] exactByList, int[][][] performed) {}

    /** Train one draw: the lists of {@link ListRecallStudy#lists}, then the learner. */
    public static Draw train(int n, int k, int seed) {
        return new Draw(ListRecallStudy.train(n, seed, ListRecallStudy.lists(n, k, seed)));
    }

    /** Train draws {@code seeds} in {@code threads} threads. */
    public static List<Draw> trainAll(int n, int k, int[] seeds, int threads) throws Exception {
        return ListRecallStudy.trainAll(n, k, seeds, threads).stream().map(Draw::new).toList();
    }

    /** The lists of one draw, as the study draws them. */
    public static int[][] lists(int n, int k, long seed) { return ListRecallStudy.lists(n, k, seed); }
}
