// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.kg14.Kg14CapabilityLearned.Bar;
import com.hellblazer.lamina.cortical.kg14.Kg14CapabilityLearned.Row;
import com.hellblazer.lamina.cortical.kg14.Kg14CapabilityLearned.Run;
import com.hellblazer.lamina.cortical.kg14.Kg14CapabilityLearned.Score;
import com.hellblazer.lamina.cortical.match.CommitParams;
import com.hellblazer.lamina.cortical.match.MatchKind;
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
 *
 * <p>The match is {@link MatchKind#OVERLAP} (the 3841212 runs) or {@link MatchKind#SHAPE} (the correlation of the deviations from the
 * flat pattern: lamina-63u's second round, an RDR-100 departure; see {@code MatchReset}). {@code separation} measures, on the
 * structured field and with no learning, how far each match puts a list's own template from the best other.
 */
public final class Kg14CapabilitySearch {

    static final double DT = Kg14Capability.DT;
    static final Kg14Selection SELECTION = Kg14Selection.sizeNormalized();

    private Kg14CapabilitySearch() {}

    /** What a search run leaves beyond {@link Run}: per checkpoint, the search's own counts over the checkpoint's last pass. */
    record Search(float vigilance, Run run, List<int[]> perCheckpoint, long millis, CommitParams commit, int committed) {}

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

    static Search learn(Kg14Description start, long seed, float alpha, float rho, MatchKind kind, double maxTime, int maxPasses, int every, int quiet, boolean finalScore, Score structured, Score r0) {
        return learn(start, seed, alpha, rho, kind, null, maxTime, maxPasses, every, quiet, finalScore, structured, r0);
    }

    static String tag(MatchKind kind, float rho, CommitParams commit) {
        return String.format(Locale.ROOT, "%s rho %.3f%s", kind.name().toLowerCase(Locale.ROOT), rho,
                             commit == null ? "" : String.format(Locale.ROOT, " commit gamma %.3g beta %.3g%s", commit.rate(), commit.bias(),
                                                                 commit.fast() > 0f ? String.format(Locale.ROOT, " A %.4g", commit.fast()) : ""));
    }

    /** With ART's uncommitted nodes ({@code commit} not null: lamina-63u's third round). */
    static Search learn(Kg14Description start, long seed, float alpha, float rho, MatchKind kind, CommitParams commit, double maxTime, int maxPasses, int every, int quiet, boolean finalScore, Score structured, Score r0) {
        long t0 = System.nanoTime();
        int chunks = start.chunkCount();
        var learner = new SearchLearner(start, Precision.COMPENSATED, DT, alpha, SELECTION, MatchParams.kg14(rho, kind), maxTime, commit);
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
                int committed = commit == null ? 0 : learner.match().commitment().committed(.5f);
                counts.add(new int[] {p, searched, shut, none, Kg14CapabilityLearned.capturingChunks(now), Kg14CapabilityLearned.maxCapture(now), committed});
                System.out.printf(Locale.ROOT, "%s pass %d: unique %d distinct %d churn %d | last pass: searched %d trials, shut %d, no winner %d | capturing chunks %d | committed %d%n",
                                  tag(kind, rho, commit), p, Kg14CapabilityLearned.unique(now), Kg14CapabilityLearned.distinct(now), c, searched, shut, none, Kg14CapabilityLearned.capturingChunks(now), committed);
                still = c == 0 ? still + 1 : 0;
                settled = still >= quiet;
                prev = now;
            }
        }
        int[][] used = Arrays.copyOf(trials, done);
        Score score = finalScore ? Kg14CapabilityLearned.score(learner.frozenDescription(), seed, DT) : null;
        Run run = new Run(alpha, done, settled, rows, used, prev, score, structured, r0);
        return new Search(rho, run, counts, (System.nanoTime() - t0) / 1_000_000, commit, commit == null ? 0 : learner.match().commitment().committed(.5f));
    }

    static String describeSearch(MatchKind kind, long seed, Search s, Score structured, Score r0, int quiet) {
        Run run = s.run();
        Bar bar = Kg14CapabilityLearned.bar(run.score(), structured);
        StringBuilder b = new StringBuilder();
        b.append(String.format(Locale.ROOT, "seed %d, random start, alpha %s (%.3g x the printed rate: a departure from RDR-100), vigilance %.3f, %s match, ART search in learning%s, %d passes, %s (%.0f s)%n", seed,
                               run.alpha(), run.alpha() / Kg14Params.LEARNING_RATE, s.vigilance(), kind.name().toLowerCase(Locale.ROOT),
                               s.commit() == null ? ", no commitment" : String.format(Locale.ROOT, " with ART uncommitted nodes (gamma %.3g, beta %.3g, fast-commit gain A %.4g; %d chunks committed above .5 at the end)", s.commit().rate(), s.commit().bias(), s.commit().fast(), s.committed()), run.passes(),
                               run.settled() ? "assignment unchanged at " + quiet + " consecutive checkpoints" : "ran to the pass limit", s.millis() / 1000.0));
        b.append(Kg14CapabilityLearned.describe("structured W(0), reference", structured)).append(Kg14CapabilityLearned.describe("R0 random W(0)", r0))
         .append(Kg14CapabilityLearned.describe("learned with search, frozen float(hi - lo), read with no search", run.score()));
        b.append("trajectory\n").append(Kg14CapabilityLearned.trajectory(run)).append(Kg14CapabilityLearned.creditReport(run));
        b.append("search counts over each checkpoint's last pass\npass\ttrials searched\tchunks shut\tno-winner trials\tchunks holding >1 list\tmost lists on one chunk\tchunks committed\n");
        for (int[] c : s.perCheckpoint()) {
            b.append(String.format(Locale.ROOT, "%d\t%d\t%d\t%d\t%d\t%d\t%d%n", c[0], c[1], c[2], c[3], c[4], c[5], c[6]));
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
    static void sweep(Path out, MatchKind kind, int seed, float alpha, double maxTime, int maxPasses, int every, int quiet, float[] rhos) throws IOException {
        Files.createDirectories(out);
        Kg14Description st = Kg14CapabilityLearned.structured(seed);
        Kg14Description start = Kg14CapabilityLearned.randomField(st, seed);
        Score structured = Kg14CapabilityLearned.score(st, seed, DT), r0 = Kg14CapabilityLearned.score(start, seed, DT);
        String[] lines = new String[rhos.length];
        IntStream.range(0, rhos.length).parallel().forEach(i -> {
            Search s = learn(start, seed, alpha, rhos[i], kind, maxTime, maxPasses, every, quiet, true, structured, r0);
            String text = describeSearch(kind, seed, s, structured, r0, quiet);
            Score sc = s.run().score();
            Bar bar = Kg14CapabilityLearned.bar(sc, structured);
            lines[i] = String.format(Locale.ROOT, "%s rho %.3f: %d passes%s; recognized %d of %d = %.4f [%.4f, %.4f]; order %.4f [%.4f, %.4f]; noise20 %.4f, noise30 %.4f (structured %.4f, %.4f); %d chunks hold >1 list, most %d on one chunk, %d distinct; bar %s%n",
                                       kind.name().toLowerCase(Locale.ROOT), s.vigilance(), s.run().passes(), s.run().settled() ? " (settled)" : " (limit)", sc.recognized(), sc.lists(), sc.recognizedCi().p(), sc.recognizedCi().lo(), sc.recognizedCi().hi(),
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


    /** One configuration of a grid: the match, the vigilance and the commitment (null: none). */
    record Config(MatchKind kind, float rho, CommitParams commit) {
        String name() {
            return String.format(Locale.ROOT, "%s-rho%.3f%s", kind.name().toLowerCase(Locale.ROOT), rho,
                                 commit == null ? "-nocommit" : String.format(Locale.ROOT, "-g%.3g-b%.3g-A%.4g", commit.rate(), commit.bias(), commit.fast()));
        }
    }

    /** One seed, each configuration in its own thread; each run's files are written as it finishes. */
    static void grid(Path out, int seed, float alpha, double maxTime, int maxPasses, int every, int quiet, List<Config> configs, boolean finalScore) throws IOException {
        Files.createDirectories(out);
        Kg14Description st = Kg14CapabilityLearned.structured(seed);
        Kg14Description start = Kg14CapabilityLearned.randomField(st, seed);
        Score structured = Kg14CapabilityLearned.score(st, seed, DT), r0 = Kg14CapabilityLearned.score(start, seed, DT);
        String[] lines = new String[configs.size()];
        IntStream.range(0, configs.size()).parallel().forEach(i -> {
            Config cf = configs.get(i);
            Search s = learn(start, seed, alpha, cf.rho(), cf.kind(), cf.commit(), maxTime, maxPasses, every, quiet, finalScore, structured, r0);
            if (!finalScore) {
                lines[i] = String.format(Locale.ROOT, "%s: %d passes (pilot, no score)%n", tag(cf.kind(), cf.rho(), cf.commit()), s.run().passes());
                System.out.print(lines[i]);
                return;
            }
            String text = describeSearch(cf.kind(), seed, s, structured, r0, quiet);
            Score sc = s.run().score();
            Bar bar = Kg14CapabilityLearned.bar(sc, structured);
            lines[i] = String.format(Locale.ROOT, "%s: %d passes%s; recognized %d of %d = %.4f [%.4f, %.4f]; order %.4f [%.4f, %.4f]; noise20 %.4f, noise30 %.4f (structured %.4f, %.4f); %d chunks hold >1 list, most %d on one chunk, %d distinct; %d committed; no-winner trials last pass %d; bar %s%n",
                                       tag(cf.kind(), cf.rho(), cf.commit()), s.run().passes(), s.run().settled() ? " (settled)" : " (limit)", sc.recognized(), sc.lists(), sc.recognizedCi().p(), sc.recognizedCi().lo(), sc.recognizedCi().hi(),
                                       sc.order().p(), sc.order().lo(), sc.order().hi(), sc.noise()[1].p(), sc.noise()[2].p(), structured.noise()[1].p(), structured.noise()[2].p(),
                                       Kg14CapabilityLearned.capturingChunks(sc.assigned()), Kg14CapabilityLearned.maxCapture(sc.assigned()), sc.distinct(), s.committed(),
                                       s.perCheckpoint().isEmpty() ? -1 : s.perCheckpoint().get(s.perCheckpoint().size() - 1)[3], bar.met() ? "MET" : "NOT MET");
            try {
                Files.writeString(out.resolve(String.format(Locale.ROOT, "search-seed%d-%s.txt", seed, cf.name())), text);
                StringBuilder a = new StringBuilder("list\tassigned chunk\tr0 assigned\tstructured chunk\n");
                for (int j = 0; j < sc.assigned().length; j++) {
                    a.append(String.format(Locale.ROOT, "%d\t%d\t%d\t%d%n", j, sc.assigned()[j], r0.assigned()[j], structured.assigned()[j]));
                }
                Files.writeString(out.resolve(String.format(Locale.ROOT, "assignment-seed%d-%s.tsv", seed, cf.name())), a.toString());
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


    // ------------------------------------------------------------------------------------------ one-trial movement (no scoring)

    /**
     * The one-trial check of lamina-63u's fourth round: on the random start, the first pass of trials (each chunk's own list once, in order,
     * learning carrying on), how far each trial's winner's template moves toward {@code x / sum x} (x at the trial's end), as
     * {@code 1 - |W1 - t| / |W0 - t|} over the winner's taps, by list size; with the winner's commitment after the trial and how many
     * other chunks' weights moved by more than {@code 1e-3} of their own sum (collateral writing).
     */
    static String oneTrial(Kg14Description start, float alpha, double maxTime, float rho, MatchKind kind, CommitParams commit) {
        var learner = new SearchLearner(start, Precision.COMPENSATED, DT, alpha, SELECTION, MatchParams.kg14(rho, kind), maxTime, commit);
        int chunks = start.chunkCount();
        var rows = learner.circuit().law().weights();
        float[] value = rows.value();
        float[] before = new float[value.length];
        int maxSize = 0;
        for (int[] o : start.orders()) {
            maxSize = Math.max(maxSize, o.length);
        }
        double[] fresh = new double[maxSize + 1], freshMin = new double[maxSize + 1];
        int[] nFresh = new int[maxSize + 1];
        Arrays.fill(freshMin, Double.MAX_VALUE);
        double[] frac = new double[maxSize + 1], kk = new double[maxSize + 1], coll = new double[maxSize + 1], fracMin = new double[maxSize + 1];
        int[] n = new int[maxSize + 1];
        Arrays.fill(fracMin, Double.MAX_VALUE);
        int none = 0, searched = 0;
        for (int t = 1; t <= chunks; t++) {
            System.arraycopy(value, 0, before, 0, value.length);
            float[] kBefore = new float[chunks];
            if (commit != null) {
                for (int o = 0; o < chunks; o++) {
                    kBefore[o] = learner.match().commitment().k(o);
                }
            }
            var tr = learner.present(t);
            searched += tr.shut() > 0 ? 1 : 0;
            if (tr.winner() < 0) {
                none++;
                continue;
            }
            int j = tr.winner();
            float[] x = learner.circuit().lower().state();
            double total = 0;
            for (int i = 0; i < start.items(); i++) {
                total += x[i];
            }
            double d0 = 0, d1 = 0;
            for (int q = rows.start()[j]; q < rows.start()[j + 1]; q++) {
                double tgt = x[rows.column()[q]] / total;
                d0 += (before[q] - tgt) * (before[q] - tgt);
                d1 += (value[q] - tgt) * (value[q] - tgt);
            }
            int moved = 0;
            for (int o = 0; o < chunks; o++) {
                if (o == j) {
                    continue;
                }
                double sum = 0, dmax = 0;
                for (int q = rows.start()[o]; q < rows.start()[o + 1]; q++) {
                    sum += before[q];
                    dmax = Math.max(dmax, Math.abs(value[q] - before[q]));
                }
                moved += dmax > 1e-3 * sum ? 1 : 0;
            }
            int size = start.orders()[t - 1].length;
            double f = 1 - Math.sqrt(d1 / d0);
            if (kBefore[j] < .05f) {
                fresh[size] += f;
                freshMin[size] = Math.min(freshMin[size], f);
                nFresh[size]++;
            }
            frac[size] += f;
            fracMin[size] = Math.min(fracMin[size], f);
            kk[size] += commit == null ? 0 : learner.match().commitment().k(j);
            coll[size] += moved;
            n[size]++;
        }
        StringBuilder b = new StringBuilder(String.format(Locale.ROOT, "%s, alpha %s, first pass of %d trials: %d with no winner, %d searched%n", tag(kind, rho, commit), alpha, chunks, none, searched));
        b.append("size\ttrials\tmean fraction of the way to x/sum x\tworst\tmean winner k after\tmean other chunks moved >1e-3\tuncommitted winners (k < .05 before)\ttheir mean\ttheir worst\n");
        for (int size = 1; size <= maxSize; size++) {
            if (n[size] > 0) {
                b.append(String.format(Locale.ROOT, "%d\t%d\t%.4f\t%.4f\t%.4f\t%.2f\t%d\t%.4f\t%.4f%n", size, n[size], frac[size] / n[size], fracMin[size], kk[size] / n[size], coll[size] / n[size],
                                       nFresh[size], nFresh[size] == 0 ? Double.NaN : fresh[size] / nFresh[size], nFresh[size] == 0 ? Double.NaN : freshMin[size]));
            }
        }
        return b.toString();
    }

    static void oneTrial(Path out, int seed, float alpha, double maxTime, float rho, MatchKind kind, float gamma, float[] gains) throws IOException {
        Files.createDirectories(out);
        Kg14Description st = Kg14CapabilityLearned.structured(seed);
        Kg14Description start = Kg14CapabilityLearned.randomField(st, seed);
        String[] text = new String[gains.length];
        IntStream.range(0, gains.length).parallel().forEach(i -> {
            text[i] = String.format(Locale.ROOT, "A = %s, gamma %s%n", gains[i], gamma)
                      + oneTrial(start, alpha, maxTime, rho, kind, new CommitParams(gamma, 0f, gains[i]));
            System.out.print(text[i]);
        });
        Files.writeString(out.resolve("one-trial-seed" + seed + ".txt"), String.join("\n", text));
    }

    /** {@code kind:rho:bias[:fast]} with bias {@code off} for no commitment; {@code fast} is the gain A of lamina-63u's fourth round (default 0). */
    static Config parseConfig(String spec, float gamma) {
        String[] f = spec.split(":");
        MatchKind kind = MatchKind.valueOf(f[0].toUpperCase(Locale.ROOT));
        float rho = Float.parseFloat(f[1]);
        return new Config(kind, rho, f[2].equals("off") ? null : new CommitParams(gamma, Float.parseFloat(f[2]), f.length > 3 ? Float.parseFloat(f[3]) : 0f));
    }

    // ------------------------------------------------------------------------------------------ separation (no learning)

    /** The item pattern, normalized to total 1, at a step of a list's trial on a field, with the winner's activity there. */
    record Snapshot(float[] xh, float c) {}

    /** The pattern at the crossing, at 1 and at 5 time units after it (the learning trial's end), for the list of chunk j. */
    static Snapshot[] snapshots(Kg14Description field, int j) {
        var circuit = new Kg14Circuit(field, 1, SELECTION);
        int items = field.items(), chunks = field.chunkCount();
        circuit.reset();
        Arrays.fill(circuit.input(), 0f);
        float dt = (float) DT;
        int[] list = field.orders()[j];
        int steps = (int) Math.round(Kg14Params.T_END / DT), cross = -1;
        int[] at = new int[3];
        Snapshot[] out = new Snapshot[3];
        for (int step = 0; step < steps + (int) Math.round(5 / DT); step++) {
            Kg14Protocol.write(list, step, DT, circuit.input(), items, 0, 1);
            circuit.step(dt);
            if (cross < 0) {
                float max = 0f;
                for (int k = 0; k < chunks; k++) {
                    max = Math.max(max, circuit.c(k, 0));
                }
                if (max > Kg14Params.THRESHOLD) {
                    cross = step + 1;
                    at[0] = cross;
                    at[1] = cross + (int) Math.round(1 / DT);
                    at[2] = cross + (int) Math.round(5 / DT);
                }
            }
            for (int q = 0; q < 3 && cross >= 0; q++) {
                if (step + 1 == at[q]) {
                    float total = 0f;
                    for (int i = 0; i < items; i++) {
                        total += circuit.x(i, 0);
                    }
                    float[] xh = new float[items];
                    for (int i = 0; i < items; i++) {
                        xh[i] = circuit.x(i, 0) / total;
                    }
                    int arg = 0;
                    for (int k = 1; k < chunks; k++) {
                        arg = circuit.c(k, 0) > circuit.c(arg, 0) ? k : arg;
                    }
                    out[q] = new Snapshot(xh, circuit.c(arg, 0));
                }
            }
            if (cross >= 0 && step + 1 >= at[2]) {
                break;
            }
        }
        return out;
    }

    /** Pearson r of the pattern with the template of chunk k over the items in {@code mask}; template on the items outside the set is 0. */
    static double pearson(float[] xh, float[] v, boolean[] mask) {
        int n = 0;
        double sx = 0, sv = 0;
        for (int i = 0; i < xh.length; i++) {
            if (mask[i]) {
                n++;
                sx += xh[i];
                sv += v[i];
            }
        }
        if (n < 2) {
            return 1;
        }
        double mx = sx / n, mv = sv / n, cxx = 0, cvv = 0, cxv = 0;
        for (int i = 0; i < xh.length; i++) {
            if (mask[i]) {
                cxx += (xh[i] - mx) * (xh[i] - mx);
                cvv += (v[i] - mv) * (v[i] - mv);
                cxv += (xh[i] - mx) * (v[i] - mv);
            }
        }
        boolean fx = cxx / n < 1e-10, fv = cvv / n < 1e-10;
        return fx || fv ? (fx && fv ? 1 : 0) : cxv / Math.sqrt(cxx * cvv);
    }

    /** The fuzzy AND overlap of the normalized pattern with the normalized template. */
    static double overlap(float[] xh, float[] v) {
        double sum = 0;
        for (int i = 0; i < xh.length; i++) {
            sum += Math.min(xh[i], v[i]);
        }
        return sum;
    }

    /**
     * On the structured field, no learning: for each list, the pattern at the crossing and 1 and 5 time units on, scored against every
     * chunk's template by the overlap and by the correlation over three supports (the union of the list's items and the template's
     * taps, the list's items only, all items). Per list size: the lowest own score, the highest score of another order of the same
     * items, and of any other chunk, over the lists and the three times, and the window between the first two. The last column is the
     * correlation's own score as the match m = 1 - H (1 - r) at the winner's activity H there (mean over lists, at the crossing).
     */
    static String separation(Kg14Description field) {
        int chunks = field.chunkCount(), items = field.items();
        float[][] v = new float[chunks][items];
        for (int k = 0; k < chunks; k++) {
            float sum = 0f;
            for (int i : field.sets()[k]) {
                sum += field.w()[i * chunks + k];
            }
            for (int i : field.sets()[k]) {
                v[k][i] = field.w()[i * chunks + k] / sum;
            }
        }
        String[] names = {"overlap", "union", "list items", "all items"};
        int maxSize = Kg14Params.MAX_LIST;
        // [size][variant]: own min, own sum, sameSet-other max, sameSet-other sum, any-other max, any-other sum, count, separated lists
        double[][][] acc = new double[maxSize + 1][names.length][8];
        for (double[][] a : acc) {
            for (double[] b : a) {
                b[0] = Double.POSITIVE_INFINITY;
                b[2] = Double.NEGATIVE_INFINITY;
                b[4] = Double.NEGATIVE_INFINITY;
            }
        }
        double[] hSum = new double[maxSize + 1], rawC = new double[maxSize + 1];
        int[] lists = new int[maxSize + 1];
        for (int j = 0; j < chunks; j++) {
            int size = field.sets()[j].length;
            Snapshot[] snaps = snapshots(field, j);
            lists[size]++;
            if (snaps[0] != null) {
                double c = snaps[0].c();
                hSum[size] += c * c / (c * c + 0.01);
                rawC[size] += c;
            }
            double[] ownBest = new double[names.length], ownWorst = new double[names.length];
            double[] sameMax = new double[names.length], anyMax = new double[names.length];
            Arrays.fill(ownWorst, Double.POSITIVE_INFINITY);
            Arrays.fill(sameMax, Double.NEGATIVE_INFINITY);
            Arrays.fill(anyMax, Double.NEGATIVE_INFINITY);
            for (Snapshot sn : snaps) {
                if (sn == null) {
                    continue;
                }
                for (int k = 0; k < chunks; k++) {
                    boolean same = Arrays.equals(field.sets()[k], field.sets()[j]);
                    for (int q = 0; q < names.length; q++) {
                        double r;
                        if (q == 0) {
                            r = overlap(sn.xh(), v[k]);
                        } else {
                            boolean[] mask = new boolean[items];
                            for (int i = 0; i < items; i++) {
                                mask[i] = q == 3 || (sn.xh()[i] > 0f || (q == 1 && v[k][i] > 0f));
                            }
                            r = pearson(sn.xh(), v[k], mask);
                        }
                        if (k == j) {
                            ownWorst[q] = Math.min(ownWorst[q], r);
                        } else {
                            anyMax[q] = Math.max(anyMax[q], r);
                            if (same) {
                                sameMax[q] = Math.max(sameMax[q], r);
                            }
                        }
                    }
                }
            }
            for (int q = 0; q < names.length; q++) {
                double[] a = acc[size][q];
                a[0] = Math.min(a[0], ownWorst[q]);
                a[1] += ownWorst[q];
                if (sameMax[q] > Double.NEGATIVE_INFINITY) {
                    a[2] = Math.max(a[2], sameMax[q]);
                    a[3] += sameMax[q];
                    a[7] += ownWorst[q] > sameMax[q] ? 1 : 0;
                }
                a[4] = Math.max(a[4], anyMax[q]);
                a[5] += anyMax[q];
                a[6]++;
            }
        }
        StringBuilder b = new StringBuilder("separation on the structured field (no learning), pattern at the crossing and 1 and 5 time units after it; worst own score and best other score over lists and times\n");
        b.append("size\tmatch\tlists\town min\town mean(worst)\tother order max\tother order mean(best)\tany other max\tany other mean(best)\twindow own min - other order max\tlists with own > other order\n");
        for (int size = 2; size <= maxSize; size++) {
            for (int q = 0; q < names.length; q++) {
                double[] a = acc[size][q];
                if (a[6] == 0) {
                    continue;
                }
                b.append(String.format(Locale.ROOT, "%d\t%s\t%d\t%.4f\t%.4f\t%.4f\t%.4f\t%.4f\t%.4f\t%+.4f\t%d\n", size, names[q], (int) a[6], a[0], a[1] / a[6], a[2], a[3] / a[6], a[4], a[5] / a[6], a[0] - a[2], (int) a[7]));
            }
            b.append(String.format(Locale.ROOT, "%d\tmean winner activity at the crossing %.3f, mean H = h(c) %.3f (m = 1 - H (1 - r))%n", size, rawC[size] / lists[size], hSum[size] / lists[size]));
        }
        return b.toString();
    }

    /** {@code sweep|sweep-shape <out> <seed> <alpha> <maxTime> <maxPasses> <every> <quiet> <rho>...} or {@code separation <out> <seed>}. */
    public static void main(String[] args) throws IOException {
        if (args.length >= 9 && (args[0].equals("sweep") || args[0].equals("sweep-shape"))) {
            float[] rhos = new float[args.length - 8];
            for (int i = 8; i < args.length; i++) {
                rhos[i - 8] = Float.parseFloat(args[i]);
            }
            MatchKind kind = args[0].equals("sweep") ? MatchKind.OVERLAP : MatchKind.SHAPE;
            sweep(Path.of(args[1]), kind, Integer.parseInt(args[2]), Float.parseFloat(args[3]), Double.parseDouble(args[4]), Integer.parseInt(args[5]), Integer.parseInt(args[6]), Integer.parseInt(args[7]), rhos);
        } else if (args.length >= 10 && (args[0].equals("grid") || args[0].equals("pilot-grid"))) {
            float gamma = Float.parseFloat(args[8]);
            List<Config> configs = new ArrayList<>();
            for (int i = 9; i < args.length; i++) {
                configs.add(parseConfig(args[i], gamma));
            }
            grid(Path.of(args[1]), Integer.parseInt(args[2]), Float.parseFloat(args[3]), Double.parseDouble(args[4]), Integer.parseInt(args[5]), Integer.parseInt(args[6]), Integer.parseInt(args[7]), configs, args[0].equals("grid"));
        } else if (args.length >= 9 && args[0].equals("one-trial")) { // one-trial <out> <seed> <alpha> <maxTime> <kind> <rho> <gamma> <A>...
            float[] gains = new float[args.length - 8];
            for (int i = 8; i < args.length; i++) {
                gains[i - 8] = Float.parseFloat(args[i]);
            }
            oneTrial(Path.of(args[1]), Integer.parseInt(args[2]), Float.parseFloat(args[3]), Double.parseDouble(args[4]), Float.parseFloat(args[6]), MatchKind.valueOf(args[5].toUpperCase(Locale.ROOT)), Float.parseFloat(args[7]), gains);
        } else if (args.length == 3 && args[0].equals("separation")) {
            Files.createDirectories(Path.of(args[1]));
            String text = separation(Kg14CapabilityLearned.structured(Integer.parseInt(args[2])));
            Files.writeString(Path.of(args[1]).resolve("separation-seed" + args[2] + ".txt"), text);
            System.out.print(text);
        } else {
            System.err.println("usage: grid|pilot-grid <out> <seed> <alpha> <maxTime> <maxPasses> <every> <quiet> <gamma> <kind:rho:bias[:A]|off>... | sweep|sweep-shape <out> <seed> <alpha> <maxTime> <maxPasses> <every> <quiet> <rho>... | separation <out> <seed>");
            System.exit(2);
        }
    }
}
