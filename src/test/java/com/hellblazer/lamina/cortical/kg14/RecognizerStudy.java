// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.match.Recognizer;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

/**
 * lamina-kz3: the 30 recorded draws of list recall's bar (n = 6, 10 lists, seeds 100 to 129), each read with no teacher by {@link Kg14Readout}
 * and by {@link Recognizer}, with a never-learned list beside each learned one: two neighbours exchanged. The rule is in docs/list-store-recall/recognizer.md.
 */
public final class RecognizerStudy {

    private RecognizerStudy() {}

    /** The list with one pair of neighbours exchanged, the last pair whose exchange gives a list not in {@code learned}; null if none. */
    static int[] nearMiss(int[] list, int[][] learned) {
        for (int i = list.length - 2; i >= 0; i--) {
            int[] a = list.clone();
            a[i] = list[i + 1];
            a[i + 1] = list[i];
            if (Arrays.stream(learned).noneMatch(l -> Arrays.equals(l, a))) {
                return a;
            }
        }
        return null;
    }

    /** What one draw scored: learned lists the plain readout and the recognizer get right, never-learned lists shown, and those taken for a learned one. */
    record Counts(int lists, int plain, int right, int wrong, int fresh, int taken) {}

    static Counts score(ListRecallStudy.Trained t, Recognizer.Params params, StringBuilder out) {
        var r = new Recognizer(t.frozen(), t.tagOf(), ListRecallStudy.DT, params);
        int plain = 0, right = 0, wrong = 0, fresh = 0, taken = 0;
        for (int i = 0; i < t.lists().length; i++) {
            var a = r.recognize(t.lists()[i]);
            plain += t.recognized()[i] ? 1 : 0;
            right += a.identity() == i ? 1 : 0;
            wrong += a.identity() >= 0 && a.identity() != i ? 1 : 0;
            line(out, t, "learned", t.lists()[i], t.recognized()[i] ? "right" : "missed", a);
            int[] near = nearMiss(t.lists()[i], t.lists());
            if (near != null) {
                var b = r.recognize(near);
                fresh++;
                taken += b.identity() >= 0 ? 1 : 0;
                line(out, t, "new", near, "-", b);
            }
        }
        if (!Arrays.equals(r.field().w(), t.frozen().w())) {
            throw new IllegalStateException("the weights changed");
        }
        return new Counts(t.lists().length, plain, right, wrong, fresh, taken);
    }

    private static void line(StringBuilder out, ListRecallStudy.Trained t, String kind, int[] list, String plain, Recognizer.Result r) {
        out.append(String.format(Locale.ROOT, "%d\t%s\t%s\t%s\t%d\t%d\t%.6f%n", t.seed(), kind, Arrays.toString(list).replace(" ", ""), plain, r.winner(), r.identity(), r.match()));
    }

    /** {@code <first seed> <draws> <threads> [<vigilance>]}; a vigilance of -1 turns the check off, so the identity is the winner's own */
    public static void main(String[] a) throws Exception {
        int seed0 = Integer.parseInt(a[0]), draws = Integer.parseInt(a[1]);
        List<ListRecallStudy.Trained> ts = ListRecallStudy.trainAll(6, 10, IntStream.range(seed0, seed0 + draws).toArray(), Integer.parseInt(a[2]));
        var params = a.length > 3 ? new Recognizer.Params(Recognizer.Params.CHOSEN.bias(), Float.parseFloat(a[3])) : Recognizer.Params.CHOSEN;
        var out = new StringBuilder("seed\tkind\tlist\tplain\twinner\tidentity\tmatch\n");
        int[] sum = new int[6];
        for (var t : ts) {
            var c = score(t, params, out);
            out.append(String.format("# draw %d: plain %d, recognizer %d of %d, wrong list %d, never-learned taken %d of %d%n", t.seed(), c.plain(), c.right(), c.lists(), c.wrong(), c.taken(), c.fresh()));
            int[] v = {c.lists(), c.plain(), c.right(), c.wrong(), c.fresh(), c.taken()};
            for (int i = 0; i < v.length; i++) {
                sum[i] += v[i];
            }
        }
        out.append(String.format("# all: plain %d, recognizer %d of %d, wrong list %d, never-learned taken %d of %d%n", sum[1], sum[2], sum[0], sum[3], sum[5], sum[4]));
        System.out.print(out);
    }
}
