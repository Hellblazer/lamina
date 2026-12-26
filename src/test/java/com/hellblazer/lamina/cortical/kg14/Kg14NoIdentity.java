// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.kg14.Kg14CapabilityLearned.Score;
import com.hellblazer.lamina.cortical.match.CommitParams;
import com.hellblazer.lamina.cortical.match.MatchKind;
import com.hellblazer.lamina.cortical.match.MatchParams;
import com.hellblazer.lamina.cortical.match.SearchLearner;
import com.hellblazer.lamina.cortical.match.WmEligibility;
import com.hellblazer.lamina.cortical.pathway.Precision;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * lamina-tj7.13 item 9: RDR-099's passing learner (arm {@code resetfastwm} of {@link Kg14CapabilityCalibrated}) with the teacher's identity
 * signal taken away. Every list is presented under one and the same identity, 0, so no chunk is ever mismatched and the identity reset never
 * fires; a chunk's tag then says only that it has won a trial, which is what ends its fast commitment. Start, eligibility read from working
 * memory, fast commit, order of presentation and scoring are unchanged. The {@code identity} arm is the same code with the signal on.
 */
public final class Kg14NoIdentity {

    private Kg14NoIdentity() {}

    private static String line(int seed, String arm, String alpha, int passes, boolean settled, int resets, int committed, Score s, int[] size) {
        int[] bySize = new int[5];
        int[] owner = new int[s.lists()];
        for (int a : s.assigned()) {
            if (a >= 0) {
                owner[a]++;
            }
        }
        for (int l = 0; l < s.lists(); l++) { // lists that have a chunk no other list has
            int a = s.assigned()[l];
            bySize[size[l]] += a >= 0 && owner[a] == 1 ? 1 : 0;
        }
        return String.format(Locale.ROOT, "%d\t%s\t%s\t%d\t%b\t%d\t%d\t%d\t%.4f\t%.4f\t%.4f\t%d\t%d\t%d\t%d\t%d\t%d\t%d%n", seed, arm, alpha, passes, settled, resets, committed, s.recognized(),
                             s.order().p(), s.noise()[1].p(), s.noise()[2].p(), s.distinct(), Kg14CapabilityLearned.maxCapture(s.assigned()), s.noWinner(), bySize[1], bySize[2], bySize[3], bySize[4]);
    }

    /** One learner to a plateau: three passes without a change of assignment, or the cap. */
    private static String learn(Kg14Description start, int seed, boolean identity, String alphaName, int cap, int[] size) {
        float alpha = Kg14CapabilityCalibrated.parseAlpha(alphaName);
        var learner = new SearchLearner(start, Precision.COMPENSATED, Kg14CapabilityCalibrated.DT, alpha, Kg14CapabilityTeacher.SELECTION, MatchParams.kg14(1f, MatchKind.IDENTITY),
                                        Kg14CapabilityCalibrated.HORIZON, new CommitParams(1f, 0f, Kg14CapabilityCalibrated.fastGain(alpha)), true, null, new WmEligibility(start));
        int chunks = start.chunkCount(), still = 0, pass = 0, resets = 0;
        int[] prev = Kg14CapabilitySearch.assignment(learner.frozenDescription());
        while (pass < cap && still < 3) {
            for (int t = 0; t < chunks; t++) {
                resets += learner.presentList(pass * chunks + t + 1, start.orders()[t], identity ? t : 0).shut();
            }
            pass++;
            int[] now = Kg14CapabilitySearch.assignment(learner.frozenDescription());
            still = Kg14CapabilityLearned.churn(prev, now) == 0 ? still + 1 : 0;
            prev = now;
        }
        Score s = Kg14CapabilityLearned.score(learner.frozenDescription(), seed, Kg14CapabilityCalibrated.DT);
        return line(seed, identity ? "identity" : "none", alphaName, pass, still >= 3, resets, learner.tags().committed(), s, size);
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 4) {
            System.err.println("usage: <out.tsv> <cap> <threads> <seed>...");
            System.exit(2);
        }
        Path out = Path.of(args[0]);
        int cap = Integer.parseInt(args[1]);
        Files.writeString(out, "seed\tarm\talpha\tpasses\tsettled\tresets\tcommitted\trecognized\torder\tnoise20\tnoise30\tdistinct\tmost_on_one\tno_winner\tsole1\tsole2\tsole3\tsole4\n");
        ExecutorService pool = Executors.newFixedThreadPool(Integer.parseInt(args[2]));
        try {
            List<Future<String>> f = new ArrayList<>();
            for (String a : Arrays.copyOfRange(args, 3, args.length)) {
                int seed = Integer.parseInt(a);
                Kg14Description structured = Kg14CapabilityLearned.structured(seed), start = Kg14CapabilityLearned.calibratedField(structured, seed);
                int[] size = Arrays.stream(start.orders()).mapToInt(o -> o.length).toArray();
                f.add(pool.submit(() -> line(seed, "structured", "-", 0, true, 0, 0, Kg14CapabilityLearned.score(structured, seed, Kg14CapabilityCalibrated.DT), size)));
                f.add(pool.submit(() -> line(seed, "start", "-", 0, true, 0, 0, Kg14CapabilityLearned.score(start, seed, Kg14CapabilityCalibrated.DT), size)));
                for (String alpha : List.of("printed", "1.0")) {
                    for (boolean identity : new boolean[] { true, false }) {
                        f.add(pool.submit(() -> learn(start, seed, identity, alpha, cap, size)));
                    }
                }
            }
            for (Future<String> r : f) {
                Files.writeString(out, r.get(), java.nio.file.StandardOpenOption.APPEND);
            }
        } finally {
            pool.shutdownNow();
        }
    }
}
