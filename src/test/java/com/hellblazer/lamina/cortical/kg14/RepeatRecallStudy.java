// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.listparse.ListParseDescription;
import com.hellblazer.lamina.cortical.listparse.ListParseKitCircuit;
import com.hellblazer.lamina.cortical.listparse.ListParseParams;
import com.hellblazer.lamina.cortical.listparse.ListParseProtocol;
import com.hellblazer.lamina.cortical.listparse.ListParseRankCircuit;
import com.hellblazer.lamina.cortical.listparse.ListRecall;
import com.hellblazer.lamina.cortical.listparse.ListStore;
import com.hellblazer.lamina.cortical.listparse.MotorParams;
import com.hellblazer.lamina.cortical.listparse.RankParams;
import com.hellblazer.lamina.cortical.match.CommitParams;
import com.hellblazer.lamina.cortical.match.IdentityTags;
import com.hellblazer.lamina.cortical.match.MatchKind;
import com.hellblazer.lamina.cortical.match.MatchParams;
import com.hellblazer.lamina.cortical.match.MatchReset;
import com.hellblazer.lamina.cortical.match.SearchLearner;
import com.hellblazer.lamina.cortical.match.WmEligibility;
import com.hellblazer.lamina.cortical.pathway.Precision;
import com.hellblazer.lamina.stats.SeedStreams;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.SplittableRandom;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.function.IntToDoubleFunction;
import java.util.stream.IntStream;

/**
 * First check of lists with repeated items, end to end (docs/list-store-recall/repeats.md, the rule is there). Working memory has one cell per
 * item and occurrence, cell {@code letter + LETTERS * occurrence}, so A B A C is stored in the cells A1 B1 A2 C1. Learning, store, cue and motor
 * side are {@link ListRecallStudy}'s, unchanged. The rows of M are learned twice: from the plain pulses sent to the right cells by hand, and
 * from the letters alone, through one {@link ListParseRankCircuit} per letter that counts that letter's own onsets. In the {@code letters} mode
 * KG14's learner and its frozen readout are also shown only letters, through {@link LetterInput}.
 */
public final class RepeatRecallStudy {

    static final int LETTERS = 3, OCCURRENCES = 2, CELLS = LETTERS * OCCURRENCES, LISTS = 10; // the field of 6 cells of the RDR-102 bar

    /** The cells of a list of letters: the k-th occurrence of a letter goes to its k-th cell. */
    static int[] cells(int[] letters) {
        int[] seen = new int[LETTERS], out = new int[letters.length];
        for (int k = 0; k < letters.length; k++) {
            out[k] = letters[k] + LETTERS * seen[letters[k]]++;
        }
        return out;
    }

    static int[] letters(int[] cells) {
        return Arrays.stream(cells).map(c -> c % LETTERS).toArray();
    }

    private static int mask(int[] cells) {
        int m = 0;
        for (int c : cells) {
            m |= 1 << c;
        }
        return m;
    }

    /** A random list of 2 to 5 letters, each at most twice and at least one twice. */
    private static int[] repeatList(SplittableRandom rng) {
        while (true) {
            int[] l = new int[2 + rng.nextInt(4)], n = new int[LETTERS];
            boolean ok = true, twice = false;
            for (int k = 0; k < l.length; k++) {
                l[k] = rng.nextInt(LETTERS);
                n[l[k]]++;
                ok &= n[l[k]] <= OCCURRENCES;
                twice |= n[l[k]] == OCCURRENCES;
            }
            if (ok && twice) {
                return l;
            }
        }
    }

    /** Ten lists of cells: no two over one cell set, or (twins) five cell sets with two orders each. */
    static int[][] lists(int seed, boolean twins) {
        SplittableRandom rng = SeedStreams.rngFromFirstDraw(seed);
        List<int[]> out = new ArrayList<>();
        while (out.size() < LISTS) {
            int[] a = cells(repeatList(rng));
            if (out.stream().anyMatch(o -> mask(o) == mask(a))) {
                continue;
            }
            if (!twins) {
                out.add(a);
                continue;
            }
            for (int tries = 0; tries < 1000; tries++) {
                int[] b = cells(repeatList(rng));
                if (mask(b) == mask(a) && !Arrays.equals(a, b)) {
                    out.add(a);
                    out.add(b);
                    break;
                }
            }
        }
        return out.toArray(int[][]::new);
    }

    /** The row {@link ListStore} learns for {@code cells}, with the store driven by the letter counters; also the cells in the order their Y ends up. */
    static float[] rowFromLetters(int[] cells) {
        int[] letters = letters(cells);
        int spu = ListRecallStudy.STORE_STEPS, n = letters.length;
        int[] sorted = cells.clone();
        Arrays.sort(sorted);
        var store = new ListParseKitCircuit(ListParseDescription.of(CELLS, new int[][] {sorted}, ListParseParams.published().withTopDown(false)), 1);
        store.reset();
        var protocol = new ListParseProtocol(letters, ListParseProtocol.AMPLITUDE, ListParseProtocol.DURATION, ListParseProtocol.IOI, spu);
        var counters = new ListParseRankCircuit[LETTERS];
        Arrays.setAll(counters, q -> new ListParseRankCircuit(1, OCCURRENCES, 1, RankParams.engineered()));
        float dt = protocol.dt();
        float[] in = new float[LETTERS], drive = new float[OCCURRENCES];
        double[] sum = new double[CELLS];
        long steps = protocol.steps();
        for (long s = 0; s < steps; s++) {
            protocol.write(s, in, LETTERS, 0, 1);
            for (int q = 0; q < LETTERS; q++) {
                counters[q].input()[0] = in[q];
                counters[q].drive(drive);
                for (int r = 0; r < OCCURRENCES; r++) {
                    store.input()[q + LETTERS * r] = drive[r];
                }
            }
            float[] y = store.lower().state();
            for (int i = 0; i < CELLS; i++) {
                sum[i] += y[CELLS + i];
            }
            for (var c : counters) {
                c.step(dt);
            }
            store.step(dt);
        }
        float[] m = new float[CELLS];
        for (int i = 0; i < CELLS; i++) {
            m[i] = (float) Math.max(sum[i] / steps, 1e-12); // the tap floor of ListStore; n lists the presentation length
        }
        return m;
    }

    /** One draw's counts: lists, exact by hand code, exact by counters, held noise by counters, recognized, chunks, silent controls broken. */
    record Draw(int seed, boolean twins, int[] n, String detail, String winners) {}

    private static ListRecallStudy.Trained trainFromLetters(int seed, int[][] ls) {
        return ListRecallStudy.train(CELLS, seed, ls, Arrays.stream(ls).map(RepeatRecallStudy::letters).toArray(int[][]::new), () -> new LetterInput(LETTERS, OCCURRENCES));
    }

    static Draw draw(int seed, boolean twins, boolean fromLetters) {
        int[][] ls = lists(seed, twins);
        var t = fromLetters ? trainFromLetters(seed, ls) : ListRecallStudy.train(CELLS, seed, ls);
        var s = ListRecallStudy.learnStore(t, ListRecallStudy::window, ListParseParams.published(), null, null);
        float[] hand = s.rows(t.chunks(), false), zero = s.rows(t.chunks(), true), counted = hand.clone();
        List<Integer> chunks = new ArrayList<>(), of = new ArrayList<>();
        double rowGap = 0;
        for (int i = 0; i < ls.length; i++) {
            float[] row = rowFromLetters(ls[i]);
            for (int j : t.committed()[i]) {
                for (int c = 0; c < CELLS; c++) {
                    rowGap = Math.max(rowGap, Math.abs(row[c] - hand[j * CELLS + c]));
                }
                System.arraycopy(row, 0, counted, j * CELLS, CELLS);
                chunks.add(j);
                of.add(i);
            }
        }
        chunks.add(ListRecallStudy.controlChunk(t));
        int[] cue = chunks.stream().mapToInt(Integer::intValue).toArray();
        int[][][] out = ListRecall.standard(MotorParams.working()).run(t.frozen(), cue, new ListRecall.Readout[] {
            new ListRecall.Readout(hand, false), new ListRecall.Readout(counted, false), new ListRecall.Readout(counted, true),
            new ListRecall.Readout(zero, false)}, SeedStreams.listRecallTrialSeed(seed));
        int[] n = new int[7];
        var detail = new StringBuilder();
        n[0] = ls.length;
        for (int i = 0; i < ls.length; i++) {
            boolean[] ok = new boolean[3];
            Arrays.fill(ok, t.committed()[i].length > 0);
            for (int q = 0; q < of.size(); q++) {
                if (of.get(q) == i) {
                    for (int r = 0; r < 3; r++) {
                        boolean hit = Arrays.equals(out[r][q], ls[i]); // cells, so the letters too
                        ok[r] &= hit;
                        if (!hit) {
                            detail.append(String.format(" [arm %d %s -> %s]", r, name(ls[i]), name(out[r][q])));
                        }
                    }
                }
            }
            if (t.committed()[i].length == 0) {
                detail.append(" [no chunk ").append(name(ls[i])).append(']');
            }
            for (int r = 0; r < 3; r++) {
                n[1 + r] += ok[r] ? 1 : 0;
            }
            n[4] += t.recognized()[i] ? 1 : 0;
        }
        n[5] = of.size();
        for (int[] z : out[3]) {
            n[6] += z.length > 0 ? 1 : 0;
        }
        n[6] += out[0][of.size()].length > 0 ? 1 : 0;
        return new Draw(seed, twins, n, String.format(Locale.ROOT, "settled %b in %d passes, largest row gap %.4f, lists %s%s", t.settled(), t.passes(),
                                                      rowGap, String.join(" ", Arrays.stream(ls).map(RepeatRecallStudy::name).toList()), detail), fromLetters ? winners(t) + recognition(t) : "");
    }

    /**
     * One line per list on the frozen field with no teacher: the chunk that crossed first and what it is, and at that step its activity and bottom-up
     * input beside those of the best chunk committed to the list. The kinds are defined in repeats.md.
     */
    static String winners(ListRecallStudy.Trained t) {
        var out = new StringBuilder();
        var d = t.frozen();
        for (int i = 0; i < t.lists().length; i++) {
            int[][] shown = {letters(t.lists()[i])};
            var c = new Kg14Circuit(d, 1, Kg14Selection.PRINTED);
            var pick = Kg14Readout.select(c, shown, ListRecallStudy.DT, ListRecallStudy.driven(c, shown, () -> new LetterInput(LETTERS, OCCURRENCES)));
            int w = pick[0].winner(), tag = w < 0 ? -1 : t.tagOf()[w];
            if ((w >= 0 && tag == i) != t.recognized()[i]) {
                throw new IllegalStateException("list " + i + " read alone differs from the batch");
            }
            String kind = kind(t, i, w);
            int best = -1;
            for (int j : t.committed()[i]) {
                best = best < 0 || c.c(j, 0) > c.c(best, 0) ? j : best;
            }
            out.append(String.format(Locale.ROOT, "winner\t%d\t%s\t%s\t%s\t%s", t.seed(), name(t.lists()[i]), kind, w < 0 ? "-" : name(d.orders()[w]), tag < 0 ? "-" : name(t.lists()[tag])));
            out.append(String.format(Locale.ROOT, "\t%.3f\t%.2f", pick[0].step() * ListRecallStudy.DT, 1.5 * t.lists()[i].length)); // crossing time, end of the list
            for (int j : new int[] {w, best}) {
                out.append(j < 0 ? "\t-\t-" : String.format(Locale.ROOT, "\t%.6f\t%.8f", c.c(j, 0), c.bottomUp(j, 0)));
            }
            out.append('\n');
        }
        return out.toString();
    }

    static final float NO_LEARNING = 1e-30f; // engineering: the instar rate must be positive; at this one no weight changes, and recognition() checks it

    /**
     * Two lines per list on the frozen field with no teacher, both through {@link SearchLearner} with no list named: the eligibility rule off
     * (which must give {@link ListRecallStudy.Trained#recognized}) and on. With no list named nothing is mismatched, so the rule is all that can shut a chunk.
     */
    static String recognition(ListRecallStudy.Trained t) {
        var d = t.frozen();
        var out = new StringBuilder();
        for (boolean rule : new boolean[] {false, true}) {
            var l = new SearchLearner(d, Precision.COMPENSATED, ListRecallStudy.DT, NO_LEARNING, Kg14Selection.PRINTED, MatchParams.kg14(1f, MatchKind.IDENTITY), Kg14Params.T_END,
                                      null, true, null, rule ? new WmEligibility(d) : null);
            var in = new LetterInput(LETTERS, OCCURRENCES);
            for (int i = 0; i < t.lists().length; i++) {
                int w = l.presentList(i + 1, letters(t.lists()[i]), IdentityTags.NONE, in).winner();
                String kind = kind(t, i, w);
                if (!rule && kind.equals("right") != t.recognized()[i]) {
                    throw new IllegalStateException("list " + i + " with the rule off differs from the readout");
                }
                out.append(String.format(Locale.ROOT, "rule-%s\t%d\t%s\t%s\t%s%n", rule ? "on" : "off", t.seed(), name(t.lists()[i]), kind, w < 0 ? "-" : name(d.orders()[w])));
            }
            if (!Arrays.equals(l.frozenDescription().w(), d.w())) {
                throw new IllegalStateException("the weights changed");
            }
        }
        return out.toString();
    }

    /** For each learned list a list nobody taught: the same cells in another order the letters allow, all distinct; a learned list whose cells allow no further order gives none. */
    static int[][] unlearned(int[][] learned, int seed) {
        var rng = SeedStreams.rngFromFirstDraw(seed);
        List<int[]> out = new ArrayList<>();
        for (int[] l : learned) {
            for (int tries = 0; tries < 1000; tries++) {
                int[] order = letters(l);
                for (int i = order.length - 1; i > 0; i--) {
                    int j = rng.nextInt(i + 1), v = order[i];
                    order[i] = order[j];
                    order[j] = v;
                }
                int[] a = cells(order);
                if (Arrays.stream(learned).noneMatch(o -> Arrays.equals(o, a)) && out.stream().noneMatch(o -> Arrays.equals(o, a))) {
                    out.add(a);
                    break;
                }
            }
        }
        return out.toArray(int[][]::new);
    }

    /**
     * Learned and never-learned lists shown to the frozen field with no teacher and the eligibility rule on, at each advantage beta: the bottom-up input of a chunk that
     * holds a list is scaled by {@code 1 + beta} ({@link CommitParams}). One line per list: beta, seed, learned or new, the list, what won, and the winner's shape and overlap match.
     */
    static String advantage(ListRecallStudy.Trained t, float[] betas) {
        var out = new StringBuilder();
        int[][] fresh = unlearned(t.lists(), t.seed());
        for (float beta : betas) {
            show(out, t, fresh, beta, String.valueOf(beta), 1f, null);
        }
        return out.toString();
    }

    static final float BETA = .0003f; // chosen on the spare draws, repeats.md
    static final float[] STRETCH = {1f, .5f, .75f, 1.25f, 1.5f};
    static final int NOISE_DRAWS = 5;

    /** The lists of {@link #advantage} at {@link #BETA}, shown at other speeds, then with uneven pulse heights ({@link Kg14Capability#amplitudes}). The first condition is the clean one. */
    static String robust(ListRecallStudy.Trained t) {
        var out = new StringBuilder();
        int[][] fresh = unlearned(t.lists(), t.seed()), all = Arrays.copyOf(t.lists(), t.lists().length + fresh.length);
        System.arraycopy(fresh, 0, all, t.lists().length, fresh.length);
        for (float stretch : STRETCH) {
            show(out, t, fresh, BETA, "stretch " + stretch, stretch, null);
        }
        for (int v = 0; v < Kg14Capability.LEVELS.length; v++) {
            for (int k = 0; k < NOISE_DRAWS; k++) {
                show(out, t, fresh, BETA, "noise " + Kg14Capability.LEVELS[v], 1f, Kg14Capability.amplitudes(all, Kg14Capability.LEVELS[v], SeedStreams.kg14NoiseSeed(t.seed()), v, k));
            }
        }
        return out.toString();
    }

    /** The showings of {@link #robust} with uneven pulses on working memory alone: the active cells sorted by x and by x Z when the last pulse ends, and the smallest ratio of neighbouring x in list order. */
    static String order(int seed, boolean twins) {
        var out = new StringBuilder();
        int[][] learned = lists(seed, twins), fresh = unlearned(learned, seed), all = Arrays.copyOf(learned, learned.length + fresh.length);
        System.arraycopy(fresh, 0, all, learned.length, fresh.length);
        var c = new Kg14Circuit(Kg14Description.seeded(CELLS, 1, Kg14Params.CHOSEN, Kg14Params.LIST_CAP), 1);
        var in = new LetterInput(LETTERS, OCCURRENCES);
        for (int v = -1; v < Kg14Capability.LEVELS.length; v++) {
            for (int k = 0; k < (v < 0 ? 1 : NOISE_DRAWS); k++) {
                float[][] amplitude = v < 0 ? null : Kg14Capability.amplitudes(all, Kg14Capability.LEVELS[v], SeedStreams.kg14NoiseSeed(seed), v, k);
                for (int i = 0; i < all.length; i++) {
                    c.reset();
                    in.reset();
                    in.shown(1f, amplitude == null ? null : amplitude[i]);
                    int[] list = letters(all[i]);
                    int end = in.lastPulseEnd(list, ListRecallStudy.DT);
                    for (int s = 0; s < end; s++) {
                        in.write(list, s, ListRecallStudy.DT, c.input());
                        c.step((float) ListRecallStudy.DT);
                    }
                    float ratio = Float.MAX_VALUE;
                    for (int q = 1; q < all[i].length; q++) {
                        ratio = Math.min(ratio, c.x(all[i][q - 1], 0) / c.x(all[i][q], 0));
                    }
                    out.append(String.format(Locale.ROOT, "%s\t%d\t%s\t%s\t%s\t%s\t%.4f%n", v < 0 ? "clean" : "noise " + Kg14Capability.LEVELS[v], seed, i < learned.length ? "learned" : "new", name(all[i]),
                                             name(descending(j -> c.x(j, 0))), name(descending(j -> c.x(j, 0) * c.z(j, 0))), ratio));
                }
            }
        }
        return out.toString();
    }

    /** The active cells, highest first. */
    private static int[] descending(IntToDoubleFunction height) {
        return IntStream.range(0, CELLS).filter(j -> height.applyAsDouble(j) > WmEligibility.ACTIVE).boxed().sorted(Comparator.comparingDouble(j -> -height.applyAsDouble(j)))
                        .mapToInt(Integer::intValue).toArray();
    }

    static final float VIGILANCE = .9425825f; // chosen on the spare draws, repeats.md

    /** One showing: the list's cells, whether it was learned, the chunk that won (-1 for none) and its shape match with working memory. */
    private record Showing(int[] list, boolean learned, int winner, float shape) {}

    /**
     * Letters in, letters out: the lists of {@link #robust} at each speed, and the winner that passes the check, whatever it is, cued with working memory empty. After
     * the recognition lines of {@link #show}, one line per showing: what the motor side performed, "-" where nothing was cued.
     */
    static String replay(ListRecallStudy.Trained t) {
        var out = new StringBuilder();
        int[][] fresh = unlearned(t.lists(), t.seed());
        List<Showing> shown = new ArrayList<>();
        for (float stretch : STRETCH) {
            shown.addAll(show(out, t, fresh, BETA, "stretch " + stretch, stretch, null));
        }
        float[] rows = new ListStore(CELLS).rows(t.chunks(), false); // no row learned: every chunk at the initial weight
        for (int i = 0; i < t.lists().length; i++) {
            float[] row = rowFromLetters(t.lists()[i]);
            for (int j : t.committed()[i]) {
                System.arraycopy(row, 0, rows, j * CELLS, CELLS);
            }
        }
        int[] cued = shown.stream().filter(s -> s.winner() >= 0 && s.shape() >= VIGILANCE).mapToInt(Showing::winner).toArray();
        int[][] performed = cued.length == 0 ? new int[0][] : ListRecall.standard(MotorParams.working())
            .run(t.frozen(), cued, new ListRecall.Readout[] {new ListRecall.Readout(rows, false)}, SeedStreams.listRecallTrialSeed(t.seed()))[0];
        int per = shown.size() / STRETCH.length, q = 0;
        for (int i = 0; i < shown.size(); i++) {
            var s = shown.get(i);
            boolean cue = s.winner() >= 0 && s.shape() >= VIGILANCE;
            int[] did = cue ? performed[q++] : new int[0];
            out.append(String.format(Locale.ROOT, "replay %s\t%d\t%s\t%s\t%s\t%s\t%s%n", STRETCH[i / per], t.seed(), s.learned() ? "learned" : "new", name(s.list()), cue ? "cued" : "not-cued",
                                     cue ? name(did) : "-", Arrays.equals(did, s.list()) ? "exact" : did.length == 0 ? "silent" : "wrong"));
        }
        return out.toString();
    }

    private static List<Showing> show(StringBuilder out, ListRecallStudy.Trained t, int[][] fresh, float beta, String label, float stretch, float[][] amplitude) {
        var d = t.frozen();
        var l = new SearchLearner(d, Precision.COMPENSATED, ListRecallStudy.DT, NO_LEARNING, Kg14Selection.PRINTED, MatchParams.kg14(1f, MatchKind.IDENTITY), Kg14Params.T_END,
                                  new CommitParams(NO_LEARNING, beta), true, null, new WmEligibility(d));
        var in = new LetterInput(LETTERS, OCCURRENCES);
        List<Showing> shown = new ArrayList<>();
        for (int i = 0; i < t.lists().length + fresh.length; i++) {
            boolean learned = i < t.lists().length;
            int[] list = learned ? t.lists()[i] : fresh[i - t.lists().length];
            for (int j = 0; j < t.chunks(); j++) {
                if (t.tagOf()[j] >= 0) {
                    l.commitment().complete(j); // before every list: this learner holds no tags of its own, so a trial's end withdraws them
                }
            }
            int w = l.presentList(i + 1, letters(list), IdentityTags.NONE, in.shown(stretch, amplitude == null ? null : amplitude[i])).winner();
            float shape = score(l, MatchKind.SHAPE), overlap = score(l, MatchKind.OVERLAP);
            String kind = learned ? kind(t, i, w) : w < 0 ? "none" : t.tagOf()[w] < 0 ? "unused" : "taken-for-" + name(t.lists()[t.tagOf()[w]]);
            out.append(String.format(Locale.ROOT, "%s\t%d\t%s\t%s\t%s\t%.6f\t%.6f%n", label, t.seed(), learned ? "learned" : "new", name(list), kind, shape, overlap));
            shown.add(new Showing(list, learned, w, shape));
        }
        if (!Arrays.equals(l.frozenDescription().w(), d.w())) {
            throw new IllegalStateException("the weights changed");
        }
        return shown;
    }

    /** The match ({@link MatchReset}) of the winner's template with working memory at the trial's end, read on copies: the circuit is not changed. */
    private static float score(SearchLearner l, MatchKind kind) {
        var m = new MatchReset(l.circuit().law().weights(), MatchParams.kg14(0f, kind));
        m.step(l.circuit().lower().state().clone(), 0, l.circuit().upper().state().clone(), 0, (float) ListRecallStudy.DT);
        return m.match();
    }

    /** What chunk w is to list i (the kinds of repeats.md). */
    private static String kind(ListRecallStudy.Trained t, int i, int w) {
        if (w < 0) {
            return "none";
        }
        int tag = t.tagOf()[w];
        return tag == i ? "right" : (tag >= 0 ? "learned" : "unused") + (mask(t.frozen().sets()[w]) == mask(t.lists()[i]) ? "-same-cells" : "-other-cells");
    }

    static String name(int[] cells) {
        var b = new StringBuilder();
        for (int c : cells) {
            b.append((char) ('A' + c % LETTERS)).append(1 + c / LETTERS);
        }
        return b.toString();
    }

    /** {@code <draws> <twin draws> <first seed> <threads> [letters | advantage <beta>... | robust | order | replay]} */
    public static void main(String[] a) throws Exception {
        int draws = Integer.parseInt(a[0]), twin = Integer.parseInt(a[1]), seed0 = Integer.parseInt(a[2]);
        boolean fromLetters = a.length > 4 && a[4].equals("letters");
        boolean robust = a.length > 4 && a[4].equals("robust");
        boolean order = a.length > 4 && a[4].equals("order");
        boolean replay = a.length > 4 && a[4].equals("replay");
        if (robust || order || replay || a.length > 5 && a[4].equals("advantage")) {
            float[] betas = new float[a.length - 5];
            for (int i = 0; i < betas.length; i++) {
                betas[i] = Float.parseFloat(a[5 + i]);
            }
            try (var pool = Executors.newFixedThreadPool(Integer.parseInt(a[3]))) {
                List<Callable<String>> jobs = new ArrayList<>();
                for (int d = 0; d < draws + twin; d++) {
                    int seed = seed0 + d;
                    boolean tw = d >= draws;
                    jobs.add(() -> {
                        if (order) {
                            return order(seed, tw);
                        }
                        var t = trainFromLetters(seed, lists(seed, tw));
                        return replay ? replay(t) : robust ? robust(t) : advantage(t, betas);
                    });
                }
                for (var f : pool.invokeAll(jobs)) {
                    System.out.print(f.get());
                }
            }
            return;
        }
        System.out.println("learner shown " + (fromLetters ? "letters" : "cells"));
        var pool = Executors.newFixedThreadPool(Integer.parseInt(a[3]));
        List<Callable<Draw>> jobs = new ArrayList<>();
        for (int d = 0; d < draws + twin; d++) {
            int seed = seed0 + d;
            boolean tw = d >= draws;
            jobs.add(() -> draw(seed, tw, fromLetters));
        }
        int[][] total = new int[2][7];
        try {
            for (var f : pool.invokeAll(jobs)) {
                Draw d = f.get();
                int[] sum = total[d.twins() ? 1 : 0];
                for (int i = 0; i < sum.length; i++) {
                    sum[i] += d.n()[i];
                }
                System.out.println((d.twins() ? "twins " : "lists ") + d.seed() + " " + Arrays.toString(d.n()) + " " + d.detail());
                System.out.print(d.winners());
            }
        } finally {
            pool.shutdown();
        }
        System.out.println("columns: lists, exact (cells by hand), exact (letter counters), exact (counters, held noise), recognized without the teacher, chunks, controls that performed");
        System.out.println("lists total " + Arrays.toString(total[0]));
        System.out.println("twins total " + Arrays.toString(total[1]));
    }
}
