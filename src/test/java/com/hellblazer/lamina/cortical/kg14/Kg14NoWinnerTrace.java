// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.match.CommitParams;
import com.hellblazer.lamina.cortical.match.IdentityTags;
import com.hellblazer.lamina.cortical.match.ListInput;
import com.hellblazer.lamina.cortical.match.MatchKind;
import com.hellblazer.lamina.cortical.match.MatchParams;
import com.hellblazer.lamina.cortical.match.SearchLearner;
import com.hellblazer.lamina.cortical.match.WmEligibility;
import com.hellblazer.lamina.cortical.pathway.Precision;

import java.util.Arrays;
import java.util.Locale;
import java.util.stream.IntStream;

/**
 * Trace of the training trial that ends with no winner at n = 4 (lamina-e73). Pass 1 of {@link Kg14ScaleLearned}'s learner runs at
 * the horizon of 300 it had then and at 600, and a {@link ListInput} that writes the paper's pulses records the field at
 * every step. The run is made at both horizons; 300 is the control, since the recorded runs used it. Arguments: the seeds.
 */
final class Kg14NoWinnerTrace {

    private static final int N = 4;
    private static final double RECORDED = 300, HORIZON = 600;
    private static final double[] AT = {6, 10, 20, 50, 100, 200, 300, 450, 599};

    private Kg14NoWinnerTrace() {}

    /** The paper's pulses; the field as the last step left it is read before each write. */
    private static final class Probe implements ListInput {
        SearchLearner learner;
        int trial = -1, crossings, over = -1;
        float[] peak;
        boolean[] hit;
        StringBuilder out = new StringBuilder();

        @Override public void reset() {
            crossings = 0;
            over = -1;
            out.setLength(0);
            peak = new float[learner.description().chunkCount()];
            hit = new boolean[peak.length];
        }

        @Override public int lastPulseEnd(int[] list, double dt) { return Kg14Protocol.lastPulseEnd(list, dt); }

        @Override public void write(int[] list, long step, double dt, float[] input) {
            Kg14Circuit k = learner.circuit();
            IdentityTags tags = learner.tags();
            int nc = peak.length, arg = 0;
            for (int j = 0; j < nc; j++) {
                peak[j] = Math.max(peak[j], k.c(j, 0));
                arg = k.c(j, 0) > k.c(arg, 0) ? j : arg;
            }
            for (int j = 0; j < nc; j++) {
                if (!hit[j] && learner.description().chunkSize(j) == N && learner.match().gate(j) > .01f && learner.wm().eligible(j)) {
                    hit[j] = true;
                    out.append(String.format(Locale.ROOT, "  t %7.2f reset of chunk %d, tag %d, peak c %.4f%n", step * dt, j, tags.tag(j), peak[j]));
                }
            }
            boolean now = k.c(arg, 0) > Kg14Params.THRESHOLD;
            if (now && over != arg) {
                crossings++;
                out.append(String.format(Locale.ROOT, "  t %7.2f chunk %d crosses, tag %d%n", step * dt, arg, tags.tag(arg)));
            }
            over = now ? arg : -1;
            for (double t : AT) {
                if (step == Math.round(t / dt)) {
                    row(t, k, tags);
                }
            }
            Kg14Protocol.write(list, step, dt, input, N, 0, 1);
        }

        private void row(double t, Kg14Circuit k, IdentityTags tags) {
            int nc = peak.length;
            Integer[] by = IntStream.range(0, nc).boxed().toArray(Integer[]::new);
            Arrays.sort(by, (a, b) -> Float.compare(k.c(b, 0), k.c(a, 0)));
            int open = 0, shut = 0;
            for (int j = 0; j < nc; j++) {
                if (learner.description().chunkSize(j) == N) {
                    if (learner.match().gate(j) > .01f) { shut++; } else { open++; }
                }
            }
            out.append(String.format(Locale.ROOT, "  t %5.0f  four-item chunks never reset %d, reset %d; items x*Z", t, open, shut));
            for (int i = 0; i < N; i++) {
                out.append(String.format(Locale.ROOT, " %.5f", k.x(i, 0) * k.z(i, 0)));
            }
            out.append(System.lineSeparator());
            for (int j = 0; j < nc; j++) {
                int r = Arrays.asList(by).indexOf(j);
                boolean free = tags.tag(j) == IdentityTags.NONE && learner.description().chunkSize(j) == N;
                if (r < 4 || free) {
                    out.append(String.format(Locale.ROOT, "      %s chunk %2d rank %2d tag %2d c %+.5f gate %.5f eligible %s drive %.6f masking %.3e commit %.3f%n",
                                             free ? "FREE" : "    ", j, r + 1, tags.tag(j), k.c(j, 0), learner.match().gate(j), learner.wm().eligible(j),
                                             k.bottomUp(j, 0), k.masking(j, 0), learner.commitment().k(j)));
                }
            }
        }
    }

    /** Pass 1 at one horizon: the trials with no winner, and those whose winner crossed after 100 time units. */
    private static String run(int seed, double horizon) {
        Kg14Description start = Kg14CapabilityLearned.calibratedField(Kg14Fixture.field(seed, N), seed);
        int nc = start.chunkCount(), none = 0, tagged = 0;
        StringBuilder out = new StringBuilder();
        Probe p = new Probe();
        p.learner = new SearchLearner(start, Precision.COMPENSATED, Kg14ScaleLearned.DT, Kg14ScaleLearned.ALPHA, Kg14ScaleLearned.PRINTED,
                                      MatchParams.kg14(1f, MatchKind.IDENTITY), horizon, new CommitParams(1f, 0f, Kg14ScaleLearned.FAST), true, null,
                                      new WmEligibility(start));
        for (int t = 0; t < nc; t++) {
            var tr = p.learner.presentList(t + 1, start.orders()[t], t, p);
            none += tr.winner() < 0 ? 1 : 0;
            if (tr.winner() < 0 || tr.cross() * Kg14ScaleLearned.DT > 100) {
                out.append(String.format(Locale.ROOT, " trial %d list %s, winner %d, last crossing t %.2f, crossings %d, end t %.2f%n", t + 1,
                                         Arrays.toString(start.orders()[t]), tr.winner(), tr.cross() * Kg14ScaleLearned.DT, p.crossings,
                                         tr.end() * Kg14ScaleLearned.DT)).append(p.out);
            }
        }
        for (int j = 0; j < nc; j++) {
            tagged += p.learner.tags().tag(j) != IdentityTags.NONE ? 1 : 0;
        }
        int[] pick = Kg14ScaleLearned.assignment(p.learner.frozenDescription(), Kg14ScaleLearned.PRINTED);
        int exact = 0;
        for (int j = 0; j < nc; j++) {
            exact += pick[j] >= 0 && p.learner.tags().tag(pick[j]) == j ? 1 : 0;
        }
        return String.format(Locale.ROOT, "seed %d horizon %.0f: no winner %d, tagged %d, lists read exact by the frozen field %d of %d%n", seed, horizon, none, tagged, exact, nc) + out;
    }

    public static void main(String[] args) {
        int[] seeds = Arrays.stream(args).mapToInt(Integer::parseInt).toArray();
        double[] horizons = {RECORDED, HORIZON};
        String[] r = IntStream.range(0, seeds.length * 2).parallel().mapToObj(q -> run(seeds[q / 2], horizons[q % 2])).toArray(String[]::new);
        for (String s : r) {
            System.out.print(s);
        }
    }
}
