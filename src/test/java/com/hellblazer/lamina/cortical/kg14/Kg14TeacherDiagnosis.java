// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.match.CommitParams;
import com.hellblazer.lamina.cortical.match.IdentityTags;
import com.hellblazer.lamina.cortical.match.MatchKind;
import com.hellblazer.lamina.cortical.match.MatchParams;
import com.hellblazer.lamina.cortical.match.SearchLearner;
import com.hellblazer.lamina.cortical.pathway.Precision;

import java.util.Arrays;
import java.util.Locale;

/**
 * lamina-63u, fifth round: why a list finds no chunk. One pass of the supervised reset on the random start ({@link Kg14CapabilityTeacher}'s
 * run, no scoring), then by list size: the lists, the lists with no winner, the chunks, the chunks that hold a tag, and the mean total of
 * the random start's weights over a chunk's taps (the mean over the draw is 1 for every size) for the tagged and for the untagged chunks.
 */
public final class Kg14TeacherDiagnosis {

    private Kg14TeacherDiagnosis() {}

    static String pass(int seed, float alpha, double maxTime) {
        Kg14Description st = Kg14CapabilityLearned.structured(seed), start = Kg14CapabilityLearned.randomField(st, seed);
        int chunks = start.chunkCount(), items = start.items();
        var learner = new SearchLearner(start, Precision.COMPENSATED, Kg14Capability.DT, alpha, Kg14Selection.sizeNormalized(), MatchParams.kg14(1f, MatchKind.IDENTITY), maxTime, (CommitParams) null);
        int[] winner = new int[chunks], resets = new int[chunks];
        for (int t = 0; t < chunks; t++) {
            var tr = learner.present(t + 1);
            winner[t] = tr.winner();
            resets[t] = tr.shut();
        }
        IdentityTags tags = learner.tags();
        int max = Kg14Params.MAX_LIST;
        int[] lists = new int[max + 1], none = new int[max + 1], chunksBy = new int[max + 1], tagged = new int[max + 1], sameSetTag = new int[max + 1];
        double[] wTagged = new double[max + 1], wUntagged = new double[max + 1], wNone = new double[max + 1];
        int[] untagged = new int[max + 1];
        double[] resetsBy = new double[max + 1];
        for (int j = 0; j < chunks; j++) {
            int s = start.sets()[j].length;
            lists[s]++;
            none[s] += winner[j] < 0 ? 1 : 0;
            resetsBy[s] += resets[j];
            chunksBy[s]++;
            double total = 0;
            for (int i : start.sets()[j]) {
                total += start.w()[i * chunks + j];
            }
            if (tags.tag(j) >= 0) {
                tagged[s]++;
                wTagged[s] += total;
                sameSetTag[s] += Arrays.equals(start.sets()[tags.tag(j)], start.sets()[j]) ? 1 : 0;
            } else {
                untagged[s]++;
                wUntagged[s] += total;
            }
        }
        StringBuilder b = new StringBuilder(String.format(Locale.ROOT, "seed %d, one pass, horizon %.0f: %d chunks tagged of %d, %d lists with no winner%n", seed, maxTime, tags.committed(), chunks, Arrays.stream(none).sum()));
        b.append("size\tlists\tno winner\tmean resets per trial\tchunks tagged\t(tag is a list of the same item set)\tchunks untagged\tmean W(0) total, tagged\tmean W(0) total, untagged\n");
        for (int s = 1; s <= max; s++) {
            if (lists[s] > 0) {
                b.append(String.format(Locale.ROOT, "%d\t%d\t%d\t%.2f\t%d\t%d\t%d\t%.3f\t%.3f%n", s, lists[s], none[s], resetsBy[s] / lists[s], tagged[s], sameSetTag[s], untagged[s],
                                       tagged[s] == 0 ? Double.NaN : wTagged[s] / tagged[s], untagged[s] == 0 ? Double.NaN : wUntagged[s] / untagged[s]));
            }
        }
        int k = Kg14CapabilityTeacher.list4321(start);
        b.append(String.format(Locale.ROOT, "list 4-3-2-1 (list %d, %d chunks over its items): winner %d, resets %d%n", k, (int) Arrays.stream(start.sets()).filter(set -> Arrays.equals(set, start.sets()[k])).count(), winner[k], resets[k]));
        int withWinner = 0, resetsWithWinner = 0;
        for (int j = 0; j < chunks; j++) {
            if (winner[j] >= 0) {
                withWinner++;
                resetsWithWinner += resets[j];
            }
        }
        b.append(String.format(Locale.ROOT, "trials with a winner: %d, mean resets %.2f%n", withWinner, resetsWithWinner / (double) withWinner));
        return b.toString();
    }

    /** {@code <seed> <alpha> <maxTime>}. */
    public static void main(String[] args) {
        System.out.print(pass(Integer.parseInt(args[0]), Float.parseFloat(args[1]), Double.parseDouble(args[2])));
    }
}
