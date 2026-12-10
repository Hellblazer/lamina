// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.kg14.Kg14CapabilityLearned.Bar;
import com.hellblazer.lamina.cortical.kg14.Kg14CapabilityLearned.Row;
import com.hellblazer.lamina.cortical.kg14.Kg14CapabilityLearned.Run;
import com.hellblazer.lamina.cortical.kg14.Kg14CapabilityLearned.Score;
import com.hellblazer.lamina.cortical.match.MatchParams;
import com.hellblazer.lamina.cortical.match.SearchLearner;
import com.hellblazer.lamina.cortical.pathway.Precision;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

/**
 * lamina-63u: the lamina-fs7.22 bar, unchanged, with ART search in the learning trials. The field, the random start, the learner's
 * order, the rate, the scoring and the bar are {@link Kg14CapabilityLearned}'s; the one change is that each learning trial is a
 * {@link SearchLearner} trial, whose chunk that fails the match is shut and the list goes on to another. Scoring reads the frozen weights
 * with no search, as before: what a search teaches the weights is what the readout is asked for.
 */
public final class Kg14CapabilitySearch {

    static final double DT = Kg14Capability.DT;
    static final Kg14Selection SELECTION = Kg14Selection.sizeNormalized();

    private Kg14CapabilitySearch() {}

    /** What a search run leaves beyond {@link Run}: per checkpoint, the search's own counts over the checkpoint's last pass. */
    record Search(float vigilance, Run run, List<int[]> perCheckpoint, long millis) {}

    /** Assignment from the frozen weights, no search: the clean winner of every list. */
    static int[] assignment(Kg14Description frozen) {
        int chunks = frozen.chunkCount();
        Kg14Readout.Pick[] picks = Kg14Readout.select(new Kg14Circuit(frozen, chunks, SELECTION), frozen.orders(), DT);
        int[] w = new int[chunks];
        for (int j = 0; j < chunks; j++) {
            w[j] = picks[j].winner();
        }
        return w;
    }

    static Search learn(Kg14Description start, long seed, float alpha, float rho, double maxTime, int maxPasses, int every, int quiet, boolean finalScore, Score structured, Score r0) {
        long t0 = System.nanoTime();
        int chunks = start.chunkCount();
        var learner = new SearchLearner(start, Precision.COMPENSATED, DT, alpha, SELECTION, MatchParams.kg14(rho), maxTime);
        int[][] trials = new int[maxPasses][chunks];
        List<Row> rows = new ArrayList<>();
        List<int[]> counts = new ArrayList<>(); // pass, trials with a search, chunks shut in total, trials with no winner, capturing chunks, most on one chunk
        int[] prev = assignment(learner.frozenDescription());
        rows.add(new Row(0, Kg14CapabilityLearned.unique(prev), Kg14CapabilityLearned.distinct(prev), Kg14CapabilityLearned.noWinner(prev), 0, Double.NaN, 0));
        int still = 0, done = 0, searched = 0, shut = 0, none = 0;
        boolean settled = false;
        for (int p = 1; p <= maxPasses && !settled; p++) {
            searched = 0;
            shut = 0;
            none = 0;
            for (int t = 0; t < chunks; t++) {
                var tr = learner.present((p - 1) * chunks + t + 1);
                trials[p - 1][t] = tr.winner();
                searched += tr.shut() > 0 ? 1 : 0;
                shut += tr.shut();
                none += tr.winner() < 0 ? 1 : 0;
            }
            done = p;
            if (p % every == 0 || p == maxPasses) {
                int[] now = assignment(learner.frozenDescription());
                int c = Kg14CapabilityLearned.churn(prev, now);
                rows.add(new Row(p, Kg14CapabilityLearned.unique(now), Kg14CapabilityLearned.distinct(now), Kg14CapabilityLearned.noWinner(now), c,
                                 Kg14CapabilityLearned.credit(trials[p - 1], now), none));
                counts.add(new int[] {p, searched, shut, none, Kg14CapabilityLearned.capturingChunks(now), Kg14CapabilityLearned.maxCapture(now)});
                System.out.printf(Locale.ROOT, "rho %.3f pass %d: unique %d distinct %d churn %d | last pass: searched %d trials, shut %d, no winner %d | capturing chunks %d%n",
                                  rho, p, Kg14CapabilityLearned.unique(now), Kg14CapabilityLearned.distinct(now), c, searched, shut, none, Kg14CapabilityLearned.capturingChunks(now));
                still = c == 0 ? still + 1 : 0;
                settled = still >= quiet;
                prev = now;
            }
        }
        int[][] used = Arrays.copyOf(trials, done);
        Score score = finalScore ? Kg14CapabilityLearned.score(learner.frozenDescription(), seed, DT) : null;
        Run run = new Run(alpha, done, settled, rows, used, prev, score, structured, r0);
        return new Search(rho, run, counts, (System.nanoTime() - t0) / 1_000_000);
    }

    static String describeSearch(long seed, Search s, Score structured, Score r0, int quiet) {
        Run run = s.run();
        Bar bar = Kg14CapabilityLearned.bar(run.score(), structured);
        StringBuilder b = new StringBuilder();
        b.append(String.format(Locale.ROOT, "seed %d, random start, alpha %s (%.3g x the printed rate: a departure from RDR-100), vigilance %.3f, ART search in learning, %d passes, %s (%.0f s)%n", seed,
                               run.alpha(), run.alpha() / Kg14Params.LEARNING_RATE, s.vigilance(), run.passes(),
                               run.settled() ? "assignment unchanged at " + quiet + " consecutive checkpoints" : "ran to the pass limit", s.millis() / 1000.0));
        b.append(Kg14CapabilityLearned.describe("structured W(0), reference", structured)).append(Kg14CapabilityLearned.describe("R0 random W(0)", r0))
         .append(Kg14CapabilityLearned.describe("learned with search, frozen float(hi - lo), read with no search", run.score()));
        b.append("trajectory\n").append(Kg14CapabilityLearned.trajectory(run)).append(Kg14CapabilityLearned.creditReport(run));
        b.append("search counts over each checkpoint's last pass\npass\ttrials searched\tchunks shut\tno-winner trials\tchunks holding >1 list\tmost lists on one chunk\n");
        for (int[] c : s.perCheckpoint()) {
            b.append(String.format(Locale.ROOT, "%d\t%d\t%d\t%d\t%d\t%d%n", c[0], c[1], c[2], c[3], c[4], c[5]));
        }
        int[] a = run.score().assigned();
        b.append(String.format(Locale.ROOT, "capture count at the end: %d chunks hold more than one list, at most %d on one chunk, %d distinct chunks for %d lists%n",
                               Kg14CapabilityLearned.capturingChunks(a), Kg14CapabilityLearned.maxCapture(a), Kg14CapabilityLearned.distinct(a), a.length));
        b.append(String.format(Locale.ROOT, "bar: recognized >= 99%% with lower bound >= 95%%: %s; order >= 99%%: %s; noise 20%% within 3 points (%.4f against %.4f): %s; noise 30%% within 5 points (%.4f against %.4f): %s -> %s%n",
                               bar.recognized(), bar.order(), run.score().noise()[1].p(), structured.noise()[1].p(), bar.noise20(), run.score().noise()[2].p(), structured.noise()[2].p(), bar.noise30(),
                               bar.met() ? "MET" : "NOT MET"));
        return b.toString();
    }

    /** One seed, each vigilance in its own thread; the files go to {@code out}. */
    static void sweep(Path out, int seed, float alpha, double maxTime, int maxPasses, int every, int quiet, float[] rhos) throws IOException {
        Files.createDirectories(out);
        Kg14Description st = Kg14CapabilityLearned.structured(seed);
        Kg14Description start = Kg14CapabilityLearned.randomField(st, seed);
        Score structured = Kg14CapabilityLearned.score(st, seed, DT), r0 = Kg14CapabilityLearned.score(start, seed, DT);
        String[] lines = new String[rhos.length];
        IntStream.range(0, rhos.length).parallel().forEach(i -> {
            Search s = learn(start, seed, alpha, rhos[i], maxTime, maxPasses, every, quiet, true, structured, r0);
            String text = describeSearch(seed, s, structured, r0, quiet);
            Score sc = s.run().score();
            Bar bar = Kg14CapabilityLearned.bar(sc, structured);
            lines[i] = String.format(Locale.ROOT, "rho %.3f: %d passes%s; recognized %d of %d = %.4f [%.4f, %.4f]; order %.4f [%.4f, %.4f]; noise20 %.4f, noise30 %.4f (structured %.4f, %.4f); %d chunks hold >1 list, most %d on one chunk, %d distinct; bar %s%n",
                                       s.vigilance(), s.run().passes(), s.run().settled() ? " (settled)" : " (limit)", sc.recognized(), sc.lists(), sc.recognizedCi().p(), sc.recognizedCi().lo(), sc.recognizedCi().hi(),
                                       sc.order().p(), sc.order().lo(), sc.order().hi(), sc.noise()[1].p(), sc.noise()[2].p(), structured.noise()[1].p(), structured.noise()[2].p(),
                                       Kg14CapabilityLearned.capturingChunks(sc.assigned()), Kg14CapabilityLearned.maxCapture(sc.assigned()), sc.distinct(), bar.met() ? "MET" : "NOT MET");
            try { // each run's files are written as it finishes, so a slow vigilance does not hold the others back
                Files.writeString(out.resolve(String.format(Locale.ROOT, "search-seed%d-rho%.3f.txt", seed, s.vigilance())), text);
                StringBuilder a = new StringBuilder("list\tassigned chunk\tr0 assigned\tstructured chunk\n");
                for (int j = 0; j < sc.assigned().length; j++) {
                    a.append(String.format(Locale.ROOT, "%d\t%d\t%d\t%d%n", j, sc.assigned()[j], r0.assigned()[j], structured.assigned()[j]));
                }
                Files.writeString(out.resolve(String.format(Locale.ROOT, "assignment-seed%d-rho%.3f.tsv", seed, s.vigilance())), a.toString());
            } catch (IOException e) {
                throw new java.io.UncheckedIOException(e);
            }
            System.out.print(lines[i]);
        });
        StringBuilder summary = new StringBuilder();
        for (String l : lines) {
            summary.append(l);
        }
        Files.writeString(out.resolve("summary-seed" + seed + ".txt"), summary.toString());
        System.out.print(summary);
    }

    /** {@code sweep <out> <seed> <alpha> <maxTime> <maxPasses> <every> <quiet> <rho>...}. */
    public static void main(String[] args) throws IOException {
        if (args.length >= 9 && args[0].equals("sweep")) {
            float[] rhos = new float[args.length - 8];
            for (int i = 8; i < args.length; i++) {
                rhos[i - 8] = Float.parseFloat(args[i]);
            }
            sweep(Path.of(args[1]), Integer.parseInt(args[2]), Float.parseFloat(args[3]), Double.parseDouble(args[4]), Integer.parseInt(args[5]), Integer.parseInt(args[6]), Integer.parseInt(args[7]), rhos);
        } else {
            System.err.println("usage: sweep <out> <seed> <alpha> <maxTime> <maxPasses> <every> <quiet> <rho>...");
            System.exit(2);
        }
    }
}
