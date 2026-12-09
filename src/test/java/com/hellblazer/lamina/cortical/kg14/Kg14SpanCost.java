// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.pathway.Precision;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * RDR-099 Phase 1 Step 5 (lamina-fs7.9): the cost of one seed's span, measured on 2 passes of the production runner and
 * extrapolated to 440, which decides the seed contingency: at 4 hours or less per seed on lab-m, seeds 6 to 9 run the full
 * span; otherwise they run 40 passes each and E1 and E1c rest on seed 5. Not run by surefire; run through
 * {@code docs/masking-field/rdr-099/run-span-cost.sh} under {@code lab-remote}. Seed 5 is the probe's field
 * ({@code Kg14Fixture.field(5, 5)}), dt 2^-8, compensated weights, 205 chunks, 410 trials in the 2 passes.
 *
 * <p>Three timings, each in one JVM from a cold start (the real run is one cold JVM too; its first seconds of
 * warm-up are negligible against hours). A: {@link Kg14LearningProtocol#run} for 2 passes with a checkpoint after the
 * second, the whole runner including the manifest, checkpoint 0 and record files. B: the same trials on a fresh
 * {@link Kg14LearningProtocol.Learner}, each pass timed alone, with the pass record written, and C: 3 checkpoints of the
 * learner. The span estimate is {@code 440 * (pass + record) + 23 * checkpoint}: the 23 checkpoints are 0 and every 20th pass.
 * The headline compared with the 4 h threshold is that estimate; the naive extrapolation of A ({@code A / 2 * 440}, which charges a
 * checkpoint to every pass) is printed beside it as the bound above.
 */
public final class Kg14SpanCost {

    static final double DT = 1.0 / 256;
    static final double THRESHOLD_HOURS = 4; // RDR-099 pre-declared seed contingency
    static final int SPAN = Kg14LearningProtocol.SPAN_PASSES;
    static final int CHECKPOINTS = 1 + SPAN / Kg14LearningProtocol.CHECKPOINT_PASSES; // 0 and every 20th: 23

    private Kg14SpanCost() {}

    public static void main(String[] args) throws IOException {
        Path out = Path.of(args.length > 0 ? args[0] : "target/rdr099-span");
        Files.createDirectories(out);
        Kg14Description d = Kg14Fixture.field(5, 5);
        List<String> lines = new ArrayList<>();
        lines.add("RDR-099 Phase 1 Step 5 (lamina-fs7.9): span cost, seed 5 (the probe's field), 5 items, " + d.chunkCount()
                  + " chunks, dt 2^-8, compensated, batch 1");
        lines.add("host " + System.getProperty("os.name") + " " + System.getProperty("os.arch") + ", " + Runtime.getRuntime().availableProcessors()
                  + " processors visible, java " + System.getProperty("java.version") + ", max heap "
                  + Runtime.getRuntime().maxMemory() / (1 << 20) + " MiB");
        lines.add("rev " + System.getProperty("rdr099.rev", "unknown"));

        Map<String, String> meta = new LinkedHashMap<>();
        meta.put("seed", "5");
        Path dir = out.resolve("records-2pass");
        long t0 = System.nanoTime();
        Kg14LearningProtocol.run(d, meta, Precision.COMPENSATED, DT, 2, 2, dir);
        double a = (System.nanoTime() - t0) / 1e9;

        var learner = new Kg14LearningProtocol.Learner(d, Precision.COMPENSATED, DT);
        int chunks = d.chunkCount();
        double[] pass = new double[2], write = new double[2];
        Path scratch = Files.createDirectories(out.resolve("records-timing"));
        for (int p = 0; p < 2; p++) {
            long s0 = System.nanoTime();
            List<Kg14LearningProtocol.Trial> trials = new ArrayList<>(chunks);
            for (int t = 0; t < chunks; t++) {
                trials.add(learner.present(p * chunks + t + 1));
            }
            long s1 = System.nanoTime();
            Kg14LearningProtocol.writePass(scratch.resolve("pass-" + p + ".rec"),
                                           new Kg14LearningProtocol.Pass(p * chunks + 1, trials, learner.exactWeights()), chunks, learner.taps());
            long s2 = System.nanoTime();
            pass[p] = (s1 - s0) / 1e9;
            write[p] = (s2 - s1) / 1e9;
        }
        double[] cp = new double[3];
        for (int c = 0; c < cp.length; c++) {
            long s0 = System.nanoTime();
            learner.checkpoint(2);
            cp[c] = (System.nanoTime() - s0) / 1e9;
        }

        double perPass = (pass[0] + pass[1] + write[0] + write[1]) / 2;
        double perCp = (cp[0] + cp[1] + cp[2]) / 3;
        double span = SPAN * perPass + CHECKPOINTS * perCp;
        double naive = a / 2 * SPAN;
        int steps = Math.toIntExact(Math.round(Kg14Params.T_END / DT));
        lines.add(String.format(Locale.ROOT, "A  Kg14LearningProtocol.run, 2 passes (410 trials), checkpoint 0 and after pass 2, manifest and records: %.2f s", a));
        lines.add(String.format(Locale.ROOT, "B  Learner, pass 1: trials %.2f s, record %.3f s; pass 2: trials %.2f s, record %.3f s", pass[0], write[0], pass[1], write[1]));
        lines.add(String.format(Locale.ROOT, "C  checkpoint (205 lists batched from rest to the frozen copy): %.2f s, %.2f s, %.2f s", cp[0], cp[1], cp[2]));
        lines.add(String.format(Locale.ROOT, "per trial %.4f s (mean of B over 410 trials, record included); per pass %.2f s; per checkpoint %.2f s", perPass / chunks, perPass, perCp));
        lines.add(String.format(Locale.ROOT, "a trial ends 5 time units (%d steps) after its crossing, or at the horizon of %d steps (T_END 30) when nothing crosses",
                                Math.round(Kg14LearningProtocol.POST_CROSSING / DT), steps));
        lines.add(String.format(Locale.ROOT, "estimate for %d passes and %d checkpoints: %d x %.2f + %d x %.2f = %.0f s = %.2f h", SPAN, CHECKPOINTS, SPAN, perPass, CHECKPOINTS, perCp, span, span / 3600));
        lines.add(String.format(Locale.ROOT, "bound above, A / 2 x %d (every pass charged a checkpoint): %.0f s = %.2f h", SPAN, naive, naive / 3600));
        double headline = span / 3600;
        lines.add(String.format(Locale.ROOT, "rule (RDR-099 pre-declared): at %.0f h or less per seed, seeds 6 to 9 run the full 440 passes; otherwise 40 passes each. "
                                             + "headline %.2f h (bound above %.2f h): seeds 6 to 9 run %s", THRESHOLD_HOURS, headline, naive / 3600,
                                headline <= THRESHOLD_HOURS ? "the full span" : "40 passes each"));
        Files.writeString(out.resolve("span_cost.out"), String.join("\n", lines) + "\n");
        lines.forEach(System.out::println);
    }
}
