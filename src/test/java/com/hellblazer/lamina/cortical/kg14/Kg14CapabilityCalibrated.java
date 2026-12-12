// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.kg14.Kg14CapabilityLearned.Run;
import com.hellblazer.lamina.cortical.kg14.Kg14CapabilityLearned.Score;
import com.hellblazer.lamina.cortical.kg14.Kg14CapabilityStates.Interval;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * lamina-63u, the learning test from KG14's printed noisy start ({@link Kg14CapabilityLearned#calibratedField}) instead of
 * U[0, 2 m_j]. Declared before any run (owner, 2026-12-10): learning is scored by what it adds over the starting field.
 * <ol>
 * <li>start: the calibrated field's own score, frozen weights, the learned-assignment scoring of {@link Kg14CapabilityLearned#score};
 * <li>plain: the printed instar learner ({@link Kg14CapabilityLearned#learn}) to a plateau, no search;
 * <li>reset: the same with the supervised identity reset ({@code MatchKind.IDENTITY}, {@link Kg14CapabilityTeacher#learn}), horizon 300,
 * no fast commit; scored with no teacher and no search;
 * <li>resetfast: reset with the fast-commit law, A = 1000;
 * <li>resetfastset, resetset: the same with the eligibility rule: a list may be learned only by a chunk of its own item set (the teacher's key);
 * <li>resetfastwm: the same rule with the item set read from working memory at the end of the presentation;
 * <li>the ablation arms of lamina-0la, each {@code resetfastwm} with one piece put back: {@code resetfastwmpa} the printed alpha
 * ({@link Kg14Params#LEARNING_RATE}) in place of the alpha argument (fast commit's rate {@code alpha A} held since lamina-j3c: A is {@link #fastGain} of the
 * arm's alpha; the arm as run in e7a2b8b held A = 1000, a rate 1000 times lower, and is the confounded one), {@code resetwm} no fast commit (A = 0), {@code resetwmpa} both,
 * {@code resetfastwmrs} the random start U[0, 2 m_j] ({@link Kg14CapabilityLearned#randomField}) in place of the calibrated start.
 * </ol>
 * Bar after learning: recognized at least 99 percent with a Wilson lower bound at least 95 percent; order at least 99 percent; noise
 * 20 and 30 percent within 3 and 5 points of the structured field's ({@link Kg14CapabilityLearned#bar}); and learning must not
 * lower noise 20 or noise 30 below the start's by more than the half-width of the start's Wilson interval ({@link #keeps}).
 */
public final class Kg14CapabilityCalibrated {

    static final double DT = Kg14Capability.DT;
    static final double HORIZON = 300;
    /**
     * The fast-commit rate {@code alpha A} of arm {@code resetfast} (2dcbc0e, the fourth round's law; gamma 1, beta 0): fast commit's rate is the
     * product of eq 12's alpha and the gain A ({@code Commitment.learn}), so A is set from the rate and the arm's alpha, {@link #fastGain}.
     * Derivation: the template of an uncommitted chunk closes on {@code x / X} in log by {@code alpha A X k / gamma}, where X is the list's total
     * item activity (about .006 for a one-item list, the smallest) and k the commitment at the trial's end (.92 at gamma 1, a winner's f(c) near .5);
     * one trial must close it to under 1 percent, {@code alpha A >= ln(100) gamma / (X k)}, about 830; 1000 is the next round number. RDR-099 held
     * A = 1000 at alpha 1.0, the same rate (lamina-j3c).
     */
    static final float FAST_RATE = 1000f; // engineering: RDR-099 fast-commit rate alpha A, derived above

    /** The gain A that gives fast commit {@link #FAST_RATE} at eq 12's {@code alpha}: 1000 at alpha 1.0, 1e6 at the printed 0.001. */
    static float fastGain(float alpha) {
        return (float) Math.rint(FAST_RATE / (double) alpha);
    }

    /** The learning rate of the declared run: the printed {@link Kg14Params#LEARNING_RATE}; an argument of the word {@code printed} or a number. */
    static float parseAlpha(String s) {
        return s.equals("printed") ? Kg14Params.LEARNING_RATE : Float.parseFloat(s);
    }

    private Kg14CapabilityCalibrated() {}

    /** The bar's four conditions and the two no-worse-than-the-start conditions. */
    record Verdict(Kg14CapabilityLearned.Bar bar, boolean keeps20, boolean keeps30) {
        boolean met() { return bar.met() && keeps20 && keeps30; }
    }

    /** The learned fraction is no lower than the start's minus the half-width of the start's Wilson interval. */
    static boolean keeps(Interval learned, Interval start) {
        return learned.p() >= start.p() - (start.hi() - start.lo()) / 2;
    }

    static Verdict verdict(Score learned, Score start, Score structured) {
        return new Verdict(Kg14CapabilityLearned.bar(learned, structured), keeps(learned.noise()[1], start.noise()[1]), keeps(learned.noise()[2], start.noise()[2]));
    }

    /**
     * The reset arms by name, matched explicitly: {@code reset} is the plain identity reset (no fast commit, no eligibility rule; the 120 of 205
     * run of 1c50cc3), {@code resetfast} adds fast commit (114 of 205, a39d644), the {@code set} suffix the teacher-key item-set rule (68445cc), and
     * {@code resetfastwm} the same rule read from working memory (f141f78). An earlier test of the name's last letters ({@code endsWith("set")})
     * matched {@code reset} itself and gave the plain arm the key.
     */
    record ArmConfig(boolean fast, boolean sameSet, boolean wm, boolean printedAlpha, boolean randomStart) {
        ArmConfig(boolean fast, boolean sameSet, boolean wm) { this(fast, sameSet, wm, false, false); }

        static ArmConfig of(String name) {
            return switch (name) {
                case "reset" -> new ArmConfig(false, false, false);
                case "resetset" -> new ArmConfig(false, true, false);
                case "resetfast" -> new ArmConfig(true, false, false);
                case "resetfastset" -> new ArmConfig(true, true, false);
                case "resetfastwm" -> new ArmConfig(true, false, true);
                // lamina-0la: resetfastwm with one piece put back
                case "resetfastwmpa" -> new ArmConfig(true, false, true, true, false);
                case "resetwm" -> new ArmConfig(false, false, true, false, false);
                case "resetwmpa" -> new ArmConfig(false, false, true, true, false);
                case "resetfastwmrs" -> new ArmConfig(true, false, true, false, true);
                default -> throw new IllegalArgumentException("unknown arm " + name);
            };
        }
    }

    /** {@code start}: the field the arm started from, {@code r0} its score, {@code startLabel} how the reports name it. */
    record Arm(String name, int seed, Run run, Score score, long millis, String extra, Kg14Description frozen, int[] tag, Kg14Description start, Score r0, String startLabel) {}

    static String ci(Interval i) { return String.format(Locale.ROOT, "%.3f [%.3f, %.3f]", i.p(), i.lo(), i.hi()); }

    /** One table row: recognized, order, noise, distinct chunks, capture. */
    static String row(String label, Score s) {
        return String.format(Locale.ROOT, "| %s | %d/%d = %s | %s | %s | %s | %s | %d | %d chunks, most %d | %d |", label, s.recognized(), s.lists(), ci(s.recognizedCi()), ci(s.order()),
                             ci(s.noise()[0]), ci(s.noise()[1]), ci(s.noise()[2]), s.distinct(), Kg14CapabilityLearned.capturingChunks(s.assigned()), Kg14CapabilityLearned.maxCapture(s.assigned()),
                             s.noWinner());
    }

    static final String HEAD = "| field | recognized | order | noise 10% | noise 20% | noise 30% | distinct chunks | captured (chunks holding >1 list) | no winner |\n|---|---|---|---|---|---|---|---|---|\n";

    static String verdictLines(String arm, Score learned, Score start, Score structured) {
        Verdict v = verdict(learned, start, structured);
        Interval r = learned.recognizedCi();
        double h20 = (start.noise()[1].hi() - start.noise()[1].lo()) / 2, h30 = (start.noise()[2].hi() - start.noise()[2].lo()) / 2;
        return String.format(Locale.ROOT, "%s:%n"
                                         + "  recognized >= .99 with Wilson lower >= .95: %.4f, lower %.4f -> %s%n"
                                         + "  order >= .99: %.4f -> %s%n"
                                         + "  noise 20 within 3 points of structured (%.4f - .03 = %.4f): %.4f -> %s%n"
                                         + "  noise 30 within 5 points of structured (%.4f - .05 = %.4f): %.4f -> %s%n"
                                         + "  noise 20 not below start (%.4f) by more than its half-width %.4f: %.4f -> %s%n"
                                         + "  noise 30 not below start (%.4f) by more than its half-width %.4f: %.4f -> %s%n"
                                         + "  bar %s%n", arm, r.p(), r.lo(), v.bar().recognized() ? "pass" : "FAIL", learned.order().p(), v.bar().order() ? "pass" : "FAIL",
                             structured.noise()[1].p(), structured.noise()[1].p() - Kg14CapabilityLearned.BAR_NOISE20, learned.noise()[1].p(), v.bar().noise20() ? "pass" : "FAIL",
                             structured.noise()[2].p(), structured.noise()[2].p() - Kg14CapabilityLearned.BAR_NOISE30, learned.noise()[2].p(), v.bar().noise30() ? "pass" : "FAIL",
                             start.noise()[1].p(), h20, learned.noise()[1].p(), v.keeps20() ? "pass" : "FAIL", start.noise()[2].p(), h30, learned.noise()[2].p(), v.keeps30() ? "pass" : "FAIL",
                             v.met() ? "MET" : "NOT MET");
    }

    /** The start's score, then the arms in their own threads; files are written as each arm finishes. */
    static void run(Path out, float alpha, int maxPasses, int every, int quiet, List<String> arms, int[] seeds) throws IOException, InterruptedException, ExecutionException {
        Files.createDirectories(out);
        Kg14Description[] st = new Kg14Description[seeds.length], start = new Kg14Description[seeds.length];
        Score[] structured = new Score[seeds.length], r0 = new Score[seeds.length];
        ExecutorService pool = Executors.newFixedThreadPool(seeds.length * (arms.size() + 1));
        try {
            List<Future<?>> prep = new ArrayList<>();
            for (int i = 0; i < seeds.length; i++) {
                int k = i;
                prep.add(pool.submit(() -> {
                    st[k] = Kg14CapabilityLearned.structured(seeds[k]);
                    start[k] = Kg14CapabilityLearned.calibratedField(st[k], seeds[k]);
                    structured[k] = Kg14CapabilityLearned.score(st[k], seeds[k], DT);
                }));
                prep.add(pool.submit(() -> {
                    Kg14Description s = Kg14CapabilityLearned.calibratedField(Kg14CapabilityLearned.structured(seeds[k]), seeds[k]);
                    r0[k] = Kg14CapabilityLearned.score(s, seeds[k], DT);
                }));
            }
            for (Future<?> f : prep) {
                f.get();
            }
            for (int i = 0; i < seeds.length; i++) {
                Files.writeString(out.resolve("start-seed" + seeds[i] + ".txt"),
                                  Kg14CapabilityLearned.describe("seed " + seeds[i] + " structured W(0), reference", structured[i])
                                  + Kg14CapabilityLearned.describe("seed " + seeds[i] + " calibrated start (KG14 eq 8 noise), frozen, before any learning", r0[i]));
                System.out.print(Kg14CapabilityLearned.describe("seed " + seeds[i] + " calibrated start", r0[i]));
            }
            List<Future<Arm>> futures = new ArrayList<>();
            for (int i = 0; i < seeds.length; i++) {
                int k = i;
                for (String arm : arms) {
                    futures.add(pool.submit(() -> {
                        Arm a;
                        if (arm.equals("plain")) {
                            a = plain(start[k], seeds[k], alpha, maxPasses, every, quiet, structured[k], r0[k]);
                        } else {
                            ArmConfig cf = ArmConfig.of(arm);
                            Kg14Description from = start[k];
                            Score fromScore = r0[k];
                            String label = "calibrated start";
                            if (cf.randomStart()) { // the old start U[0, 2 m_j]; its own score is the arm's start
                                from = Kg14CapabilityLearned.randomField(st[k], seeds[k]);
                                fromScore = Kg14CapabilityLearned.score(from, seeds[k], DT);
                                label = "random start U[0, 2 m_j]";
                            }
                            float armAlpha = cf.printedAlpha() ? Kg14Params.LEARNING_RATE : alpha;
                            a = reset(arm, cf.fast() ? fastGain(armAlpha) : 0f, cf.sameSet(), cf.wm(), from, seeds[k], armAlpha, maxPasses, every, quiet, structured[k], fromScore);
                            a = new Arm(a.name(), a.seed(), a.run(), a.score(), a.millis(), a.extra(), a.frozen(), a.tag(), from, fromScore, label);
                        }
                        write(out, a, structured[k], quiet, maxPasses);
                        return a;
                    }));
                }
            }
            List<Arm> done = new ArrayList<>();
            for (Future<Arm> f : futures) {
                done.add(f.get());
            }
            StringBuilder b = new StringBuilder();
            for (int i = 0; i < seeds.length; i++) {
                b.append(String.format(Locale.ROOT, "## seed %d%n%n", seeds[i])).append(HEAD).append(row("structured W(0)", structured[i])).append('\n').append(row("calibrated start", r0[i])).append('\n');
                for (Arm a : done) {
                    if (a.seed() == seeds[i]) {
                        b.append(row(a.name() + ", " + a.run().passes() + " passes" + (a.run().settled() ? "" : " (limit)"), a.score())).append('\n');
                        if (a.startLabel().startsWith("random")) {
                            b.append(row(a.name() + " start (" + a.startLabel() + ")", a.r0())).append('\n');
                        }
                    }
                }
                b.append('\n');
                for (Arm a : done) {
                    if (a.seed() == seeds[i]) {
                        b.append(verdictLines(a.name(), a.score(), a.r0(), structured[i])).append('\n');
                    }
                }
            }
            Files.writeString(out.resolve("summary.txt"), b.toString());
            System.out.print(b);
        } finally {
            pool.shutdownNow();
        }
    }

    static Arm plain(Kg14Description start, int seed, float alpha, int maxPasses, int every, int quiet, Score structured, Score r0) {
        long t0 = System.nanoTime();
        Run run = Kg14CapabilityLearned.learn(start, seed, alpha, maxPasses, every, quiet, true, structured, r0);
        return new Arm("plain", seed, run, run.score(), (System.nanoTime() - t0) / 1_000_000, "", null, null, start, r0, "calibrated start");
    }

    static Arm reset(String name, float fast, boolean sameSet, Kg14Description start, int seed, float alpha, int maxPasses, int every, int quiet, Score structured, Score r0) {
        return reset(name, fast, sameSet, false, start, seed, alpha, maxPasses, every, quiet, structured, r0);
    }

    /** {@code wm}: the item-set rule read from working memory ({@link com.hellblazer.lamina.cortical.match.WmEligibility}), arm {@code resetfastwm}. */
    static Arm reset(String name, float fast, boolean sameSet, boolean wm, Kg14Description start, int seed, float alpha, int maxPasses, int every, int quiet, Score structured, Score r0) {
        var cf = new Kg14CapabilityTeacher.Config(seed, fast, HORIZON, sameSet, wm);
        var r = Kg14CapabilityTeacher.learn(start, seed, cf, alpha, maxPasses, every, quiet, structured, r0);
        String extra = Kg14CapabilityTeacher.resetsTable(r, Integer.MAX_VALUE) + String.format(Locale.ROOT, "committed chunks at the end: %d of %d%n", r.tags().committed(), r.run().assigned().length);
        if (r.wm() != null) {
            extra += String.format(Locale.ROOT, "WM eligibility read at the end of each presentation: %d trials, %d whose set differs from the item-set key's, %d with a chunk above the selection level before the read%n",
                                   r.wm().trials(), r.wm().differ(), r.wm().early());
        }
        int[] tag = new int[start.chunkCount()];
        for (int j = 0; j < tag.length; j++) {
            tag[j] = r.tags().tag(j);
        }
        return new Arm(name, seed, r.run(), r.run().score(), r.millis(), extra, r.frozen(), tag, start, r0, "calibrated start");
    }

    /** Captors at readout: chunks assigned more than one list, by chunk size, and the lists they hold. */
    static String captors(int[] assigned, Kg14Description field) {
        int[] count = new int[assigned.length];
        for (int a : assigned) {
            if (a >= 0) {
                count[a]++;
            }
        }
        int[] chunks = new int[Kg14Params.MAX_LIST + 1], lists = new int[Kg14Params.MAX_LIST + 1];
        for (int c = 0; c < count.length; c++) {
            if (count[c] > 1) {
                chunks[field.chunkSize(c)]++;
                lists[field.chunkSize(c)] += count[c];
            }
        }
        StringBuilder b = new StringBuilder(String.format(Locale.ROOT, "captors at readout: %d chunks hold more than one list, most %d on one chunk, %d lists on them; by chunk size (chunks/lists):",
                                                           Kg14CapabilityLearned.capturingChunks(assigned), Kg14CapabilityLearned.maxCapture(assigned), Arrays.stream(lists).sum()));
        for (int s = 1; s <= Kg14Params.MAX_LIST; s++) {
            b.append(String.format(Locale.ROOT, " %d-item %d/%d", s, chunks[s], lists[s]));
        }
        return b.append('\n').toString();
    }

    static void write(Path out, Arm a, Score structured, int quiet, int maxPasses) {
        Run run = a.run();
        Score r0 = a.r0();
        Kg14Description field = a.start();
        StringBuilder b = new StringBuilder();
        b.append(String.format(Locale.ROOT, "seed %d, %s, %s learning, alpha %s (%.3g x the printed rate: a departure from RDR-100), %d passes of at most %d, %s (%.0f s)%n", a.seed(), a.startLabel(), a.name(),
                               run.alpha(), run.alpha() / Kg14Params.LEARNING_RATE, run.passes(), maxPasses, run.settled() ? "assignment unchanged at " + quiet + " consecutive checkpoints" : "ran to the pass limit",
                               a.millis() / 1000.0));
        b.append(Kg14CapabilityLearned.describe("structured W(0), reference", structured)).append(Kg14CapabilityLearned.describe(a.startLabel() + ", before learning", r0))
         .append(Kg14CapabilityLearned.describe("learned (" + a.name() + "), frozen float(hi - lo), read with no teacher and no search", a.score()));
        b.append("trajectory\n").append(Kg14CapabilityLearned.trajectory(run)).append(Kg14CapabilityLearned.creditReport(run)).append(a.extra());
        b.append(captors(a.score().assigned(), field));
        if (a.tag() != null) { // the per-chunk diagnostic of the end state (Kg14CapabilityDiagnostic)
            try {
                b.append("\n").append(Kg14CapabilityDiagnostic.analyze(Kg14CapabilityLearned.structured(a.seed()), a.frozen(), a.tag(), out, a.name() + "-seed" + a.seed()));
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        b.append(verdictLines(a.name(), a.score(), r0, structured));
        try {
            Files.writeString(out.resolve(a.name() + "-seed" + a.seed() + ".txt"), b.toString());
            StringBuilder t = new StringBuilder("list\tlearned assigned chunk\tstart assigned\tstructured chunk\n");
            for (int j = 0; j < a.score().assigned().length; j++) {
                t.append(String.format(Locale.ROOT, "%d\t%d\t%d\t%d%n", j, a.score().assigned()[j], r0.assigned()[j], structured.assigned()[j]));
            }
            Files.writeString(out.resolve("assignment-" + a.name() + "-seed" + a.seed() + ".tsv"), t.toString());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        System.out.print(b);
    }

    /** {@code <out> <alpha: printed, or a number; 1.0 reproduces the rounds before lamina-j3c> <maxPasses> <every> <quiet> <arms: plain, reset, resetfast, resetset, resetfastset, resetfastwm, resetfastwmpa, resetwm, resetwmpa, resetfastwmrs> <seed>...}; the seeds run in parallel threads. */
    public static void main(String[] args) throws Exception {
        if (args.length < 7) {
            System.err.println("usage: <out> <alpha> <maxPasses> <every> <quiet> <plain|reset|resetfast|...> <seed>...");
            System.exit(2);
        }
        int[] seeds = Arrays.stream(args, 6, args.length).mapToInt(Integer::parseInt).toArray();
        run(Path.of(args[0]), parseAlpha(args[1]), Integer.parseInt(args[2]), Integer.parseInt(args[3]), Integer.parseInt(args[4]), List.of(args[5].split(",")), seeds);
    }
}
