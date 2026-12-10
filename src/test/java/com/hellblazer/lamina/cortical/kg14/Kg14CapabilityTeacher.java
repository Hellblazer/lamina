// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.kg14.Kg14CapabilityLearned.Bar;
import com.hellblazer.lamina.cortical.kg14.Kg14CapabilityLearned.Row;
import com.hellblazer.lamina.cortical.kg14.Kg14CapabilityLearned.Run;
import com.hellblazer.lamina.cortical.kg14.Kg14CapabilityLearned.Score;
import com.hellblazer.lamina.cortical.match.CommitParams;
import com.hellblazer.lamina.cortical.match.IdentityTags;
import com.hellblazer.lamina.cortical.match.MatchKind;
import com.hellblazer.lamina.cortical.match.MatchParams;
import com.hellblazer.lamina.cortical.match.SearchLearner;
import com.hellblazer.lamina.cortical.match.WmEligibility;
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
 * lamina-63u, fifth round: the lamina-fs7.22 bar, unchanged, with KG14's supervised reset in the learning trials (printed in
 * Kazerounian and Grossberg 2014, T3 e085cae0 and e63b108c; built as {@link IdentityTags} and {@link MatchKind#IDENTITY}). A teacher gives
 * each learning trial the identity of the list presented; a chunk that wins a list when it is committed to another is reset for the rest
 * of the trial and the search goes on; the untagged chunk that learns the list takes its identity. The field, the random start, the
 * learner's order, the rate (alpha 1.0), the selection ({@link Kg14Selection#sizeNormalized()}), the scoring and the bar are those of
 * {@link Kg14CapabilityLearned}. Scoring reads the frozen weights with no teacher and no search.
 *
 * <p>Besides the score, each run reports per pass: the resets (chunks shut, summed over the pass's trials, and over the one list KG14
 * reports, 4-3-2-1), the trials with a reset, the trials with no winner, the committed chunks, and how the tags stand against the lists
 * (lists held by more than one chunk, lists held by none, tagged chunks whose item set is not their list's).
 */
public final class Kg14CapabilityTeacher {

    static final double DT = Kg14Capability.DT;
    static final Kg14Selection SELECTION = Kg14Selection.sizeNormalized();

    private Kg14CapabilityTeacher() {}

    /** One configuration: a seed, the fast-commit gain A (0: the plain law) and the trial horizon in time units (engineered: a search that passes over chunks needs longer than the learner's trial). */
    record Config(int seed, float fast, double maxTime, boolean sameSet, boolean wm) {
        Config(int seed, float fast, double maxTime, boolean sameSet) { this(seed, fast, maxTime, sameSet, false); }

        Config(int seed, float fast, double maxTime) { this(seed, fast, maxTime, false, false); }

        String name() { return String.format(Locale.ROOT, "seed%d-A%s-T%.0f%s%s", seed, fast, maxTime, sameSet ? "-set" : "", wm ? "-wm" : ""); }
    }

    /** An id per item set: chunk j may learn list l only if their item sets are equal (the eligibility rule of {@link IdentityTags}). */
    static int[] setKey(Kg14Description d) {
        java.util.Map<String, Integer> ids = new java.util.HashMap<>();
        int[] key = new int[d.chunkCount()];
        for (int j = 0; j < key.length; j++) {
            key[j] = ids.computeIfAbsent(Arrays.toString(d.sets()[j]), k -> ids.size());
        }
        return key;
    }

    /** One pass's counts. */
    record PassCounts(int pass, int resets, int trialsReset, int noWinner, int committed, int own, int listsTwice, int listsNone, int tagsOffSet, int resets4321, long millis) {}

    /** The index of the list 4-3-2-1 (items 3, 2, 1, 0), or -1. */
    static int list4321(Kg14Description d) {
        for (int j = 0; j < d.chunkCount(); j++) {
            if (Arrays.equals(d.orders()[j], new int[] {3, 2, 1, 0})) {
                return j;
            }
        }
        return -1;
    }

    /** The WM eligibility rule's own counts over a run's trials: trials run, trials whose WM-read set differs from the item-set key's, trials with a chunk above the selection level before the read. */
    record WmCheck(int trials, int differ, int early) {}

    record Result(Config config, Run run, List<PassCounts> passes, IdentityTags tags, boolean[] tagMatchesAssignment, long millis, Kg14Description frozen, WmCheck wm) {
        Result(Config config, Run run, List<PassCounts> passes, IdentityTags tags, boolean[] tagMatchesAssignment, long millis, Kg14Description frozen) {
            this(config, run, passes, tags, tagMatchesAssignment, millis, frozen, null);
        }
    }

    static Result learn(Kg14Description start, long seed, Config cf, float alpha, int maxPasses, int every, int quiet, Score structured, Score r0) {
        long t0 = System.nanoTime();
        int chunks = start.chunkCount();
        CommitParams commit = cf.fast() > 0f ? new CommitParams(1f, 0f, cf.fast()) : null;
        var learner = new SearchLearner(start, Precision.COMPENSATED, DT, alpha, SELECTION, MatchParams.kg14(1f, MatchKind.IDENTITY), cf.maxTime(), commit, true,
                                        cf.sameSet() ? setKey(start) : null, cf.wm() ? new WmEligibility(start) : null);
        int[] teacherKey = cf.wm() ? setKey(start) : null; // the check only: the learner never sees it
        int wmTrials = 0, wmDiffer = 0;
        IdentityTags tags = learner.tags();
        int[][] trials = new int[maxPasses][chunks];
        List<Row> rows = new ArrayList<>();
        List<PassCounts> passes = new ArrayList<>();
        int[] prev = Kg14CapabilitySearch.assignment(learner.frozenDescription());
        rows.add(new Row(0, Kg14CapabilityLearned.unique(prev), Kg14CapabilityLearned.distinct(prev), Kg14CapabilityLearned.noWinner(prev), 0, Double.NaN, 0));
        int k4321 = list4321(start), still = 0, done = 0;
        boolean settled = false;
        for (int p = 1; p <= maxPasses && !settled; p++) {
            long tp = System.nanoTime();
            int resets = 0, trialsReset = 0, none = 0, own = 0, resets4321 = 0;
            for (int t = 0; t < chunks; t++) {
                var tr = learner.present((p - 1) * chunks + t + 1);
                if (teacherKey != null) {
                    wmTrials++;
                    boolean differ = false;
                    for (int j = 0; j < chunks && !differ; j++) {
                        differ = learner.wm().eligible(j) != (teacherKey[j] == teacherKey[t]);
                    }
                    wmDiffer += differ ? 1 : 0;
                }
                trials[p - 1][t] = tr.winner();
                resets += tr.shut();
                trialsReset += tr.shut() > 0 ? 1 : 0;
                none += tr.winner() < 0 ? 1 : 0;
                own += tr.winner() == t ? 1 : 0;
                resets4321 += t == k4321 ? tr.shut() : 0;
            }
            done = p;
            int[] held = new int[chunks];
            int off = 0;
            for (int j = 0; j < chunks; j++) {
                int tg = tags.tag(j);
                if (tg >= 0) {
                    held[tg]++;
                    off += Arrays.equals(start.sets()[j], start.sets()[tg]) ? 0 : 1;
                }
            }
            int twice = (int) Arrays.stream(held).filter(h -> h > 1).count(), nobody = (int) Arrays.stream(held).filter(h -> h == 0).count();
            passes.add(new PassCounts(p, resets, trialsReset, none, tags.committed(), own, twice, nobody, off, resets4321, (System.nanoTime() - tp) / 1_000_000));
            if (p % every == 0 || p == maxPasses) {
                int[] now = Kg14CapabilitySearch.assignment(learner.frozenDescription());
                int c = Kg14CapabilityLearned.churn(prev, now);
                rows.add(new Row(p, Kg14CapabilityLearned.unique(now), Kg14CapabilityLearned.distinct(now), Kg14CapabilityLearned.noWinner(now), c,
                                 Kg14CapabilityLearned.credit(trials[p - 1], now), none));
                System.out.printf(Locale.ROOT, "%s pass %d: unique %d distinct %d churn %d | resets %d in %d trials, no winner %d | committed %d, lists held twice %d, by none %d | capturing chunks %d%n",
                                  cf.name(), p, Kg14CapabilityLearned.unique(now), Kg14CapabilityLearned.distinct(now), c, resets, trialsReset, none, tags.committed(), twice, nobody,
                                  Kg14CapabilityLearned.capturingChunks(now));
                still = c == 0 ? still + 1 : 0;
                settled = still >= quiet;
                prev = now;
            }
        }
        int[][] used = Arrays.copyOf(trials, done);
        Score score = Kg14CapabilityLearned.score(learner.frozenDescription(), seed, DT);
        boolean[] match = new boolean[chunks];
        for (int j = 0; j < chunks; j++) {
            match[j] = score.assigned()[j] >= 0 && tags.tag(score.assigned()[j]) == j;
        }
        Run run = new Run(alpha, done, settled, rows, used, prev, score, structured, r0);
        return new Result(cf, run, passes, tags, match, (System.nanoTime() - t0) / 1_000_000, learner.frozenDescription(),
                          cf.wm() ? new WmCheck(wmTrials, wmDiffer, learner.wmEarlyTrials()) : null);
    }

    static String resetsTable(Result r, int rowsShown) {
        StringBuilder b = new StringBuilder("resets per pass (chunks shut, summed over the pass's 205 trials); 4-3-2-1 is KG14's list: 7, 3, 1, 1, 1, 0 on presentations 1 to 6\n");
        b.append("pass\tresets\ttrials with a reset\tresets per trial\tresets on 4-3-2-1\ttrials won by their own chunk\tno-winner trials\tcommitted chunks\tlists held by >1 chunk\tlists held by none\ttagged chunks off their list's item set\tseconds\n");
        int n = r.passes().size();
        for (PassCounts c : r.passes()) {
            if (c.pass() <= rowsShown || c.pass() % 10 == 0 || c.pass() == n) {
                b.append(String.format(Locale.ROOT, "%d\t%d\t%d\t%.3f\t%d\t%d\t%d\t%d\t%d\t%d\t%d\t%.1f%n", c.pass(), c.resets(), c.trialsReset(), c.resets() / (double) r.run().assigned().length, c.resets4321(), c.own(),
                                       c.noWinner(), c.committed(), c.listsTwice(), c.listsNone(), c.tagsOffSet(), c.millis() / 1000.0));
            }
        }
        return b.toString();
    }

    static String describeRun(Result r, Score structured, Score r0, int quiet) {
        Run run = r.run();
        Config cf = r.config();
        Bar bar = Kg14CapabilityLearned.bar(run.score(), structured);
        int[] a = run.score().assigned();
        int matched = 0;
        for (boolean m : r.tagMatchesAssignment()) {
            matched += m ? 1 : 0;
        }
        StringBuilder b = new StringBuilder();
        b.append(String.format(Locale.ROOT, "seed %d, random start, alpha %s (%.3g x the printed rate: a departure from RDR-100), KG14 supervised reset (identity tags, teacher in learning only), fast-commit gain A %s, trial horizon %.0f time units, %d passes, %s (%.0f s)%n",
                               cf.seed(), run.alpha(), run.alpha() / Kg14Params.LEARNING_RATE, cf.fast(), cf.maxTime(), run.passes(), run.settled() ? "assignment unchanged at " + quiet + " consecutive checkpoints" : "ran to the pass limit", r.millis() / 1000.0));
        b.append(Kg14CapabilityLearned.describe("structured W(0), reference", structured)).append(Kg14CapabilityLearned.describe("R0 random W(0)", r0))
         .append(Kg14CapabilityLearned.describe("learned with the supervised reset, frozen float(hi - lo), read with no teacher and no search", run.score()));
        b.append("trajectory\n").append(Kg14CapabilityLearned.trajectory(run)).append(Kg14CapabilityLearned.creditReport(run));
        b.append(resetsTable(r, 12));
        b.append(String.format(Locale.ROOT, "at the end: %d chunks committed of %d; %d lists whose assigned chunk (clean readout) carries their own tag%n", r.tags().committed(), a.length, matched));
        b.append(String.format(Locale.ROOT, "capture count at the end: %d chunks hold more than one list, at most %d on one chunk, %d distinct chunks for %d lists%n",
                               Kg14CapabilityLearned.capturingChunks(a), Kg14CapabilityLearned.maxCapture(a), Kg14CapabilityLearned.distinct(a), a.length));
        b.append(String.format(Locale.ROOT, "bar: recognized >= 99%% with lower bound >= 95%%: %s; order >= 99%%: %s; noise 20%% within 3 points (%.4f against %.4f): %s; noise 30%% within 5 points (%.4f against %.4f): %s -> %s%n",
                               bar.recognized(), bar.order(), run.score().noise()[1].p(), structured.noise()[1].p(), bar.noise20(), run.score().noise()[2].p(), structured.noise()[2].p(), bar.noise30(),
                               bar.met() ? "MET" : "NOT MET"));
        return b.toString();
    }

    /** Each configuration in its own thread, the files written as each finishes. */
    static void run(Path out, float alpha, int maxPasses, int every, int quiet, List<Config> configs) throws IOException {
        Files.createDirectories(out);
        int[] seeds = configs.stream().mapToInt(Config::seed).distinct().sorted().toArray();
        Kg14Description[] st = new Kg14Description[seeds.length], start = new Kg14Description[seeds.length];
        Score[] structured = new Score[seeds.length], r0 = new Score[seeds.length];
        IntStream.range(0, seeds.length).parallel().forEach(i -> {
            st[i] = Kg14CapabilityLearned.structured(seeds[i]);
            start[i] = Kg14CapabilityLearned.randomField(st[i], seeds[i]);
            structured[i] = Kg14CapabilityLearned.score(st[i], seeds[i], DT);
            r0[i] = Kg14CapabilityLearned.score(start[i], seeds[i], DT);
        });
        String[] lines = new String[configs.size()];
        IntStream.range(0, configs.size()).parallel().forEach(i -> {
            Config cf = configs.get(i);
            int s = Arrays.binarySearch(seeds, cf.seed());
            Result r = learn(start[s], cf.seed(), cf, alpha, maxPasses, every, quiet, structured[s], r0[s]);
            Score sc = r.run().score();
            Bar bar = Kg14CapabilityLearned.bar(sc, structured[s]);
            lines[i] = String.format(Locale.ROOT, "%s: %d passes%s; recognized %d of %d = %.4f [%.4f, %.4f]; order %.4f [%.4f, %.4f]; noise20 %.4f, noise30 %.4f (structured %.4f, %.4f); %d chunks hold >1 list, most %d on one chunk, %d distinct; %d committed; no-winner trials last pass %d; bar %s%n",
                                       cf.name(), r.run().passes(), r.run().settled() ? " (settled)" : " (limit)", sc.recognized(), sc.lists(), sc.recognizedCi().p(), sc.recognizedCi().lo(), sc.recognizedCi().hi(),
                                       sc.order().p(), sc.order().lo(), sc.order().hi(), sc.noise()[1].p(), sc.noise()[2].p(), structured[s].noise()[1].p(), structured[s].noise()[2].p(),
                                       Kg14CapabilityLearned.capturingChunks(sc.assigned()), Kg14CapabilityLearned.maxCapture(sc.assigned()), sc.distinct(), r.tags().committed(),
                                       r.passes().get(r.passes().size() - 1).noWinner(), bar.met() ? "MET" : "NOT MET");
            try {
                Files.writeString(out.resolve("teacher-" + cf.name() + ".txt"), describeRun(r, structured[s], r0[s], quiet));
                Files.writeString(out.resolve("resets-" + cf.name() + ".tsv"), resetsTable(r, Integer.MAX_VALUE));
                StringBuilder a = new StringBuilder("list\tassigned chunk\tr0 assigned\tstructured chunk\ttag of the assigned chunk\n");
                for (int j = 0; j < sc.assigned().length; j++) {
                    a.append(String.format(Locale.ROOT, "%d\t%d\t%d\t%d\t%d%n", j, sc.assigned()[j], r0[s].assigned()[j], structured[s].assigned()[j], sc.assigned()[j] < 0 ? -1 : r.tags().tag(sc.assigned()[j])));
                }
                Files.writeString(out.resolve("assignment-" + cf.name() + ".tsv"), a.toString());
            } catch (IOException e) {
                throw new java.io.UncheckedIOException(e);
            }
            System.out.print(lines[i]);
        });
        StringBuilder summary = new StringBuilder();
        for (String l : lines) {
            summary.append(l);
        }
        Files.writeString(out.resolve("summary.txt"), summary.toString());
        System.out.print(summary);
    }

    /** {@code <out> <alpha> <maxTime> <maxPasses> <every> <quiet> <seed[:A[:maxTime]]>...}: the trial horizon of a configuration defaults to the second argument. */
    public static void main(String[] args) throws IOException {
        if (args.length < 7) {
            System.err.println("usage: <out> <alpha> <maxTime> <maxPasses> <every> <quiet> <seed[:A[:maxTime]]>...");
            System.exit(2);
        }
        List<Config> configs = new ArrayList<>();
        for (int i = 6; i < args.length; i++) {
            String[] f = args[i].split(":");
            configs.add(new Config(Integer.parseInt(f[0]), f.length > 1 ? Float.parseFloat(f[1]) : 0f, f.length > 2 ? Double.parseDouble(f[2]) : Double.parseDouble(args[2])));
        }
        run(Path.of(args[0]), Float.parseFloat(args[1]), Integer.parseInt(args[3]), Integer.parseInt(args[4]), Integer.parseInt(args[5]), configs);
    }
}
