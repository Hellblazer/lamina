// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-094 Step 3 selectivity gates on the kit, against the probe's picks ({@link Kg14Fixture}): the time-step
 * rule, every ordered list at 205 chunks, and the hold-out at 516 to 3,609 chunks with its disposition rule.
 * Each list runs as one member of a batch per field, from rest, read by {@link Kg14Readout}; eq 6's
 * self-derivative ({@link Kg14Equations#selfRate}) is measured on every open member at every step from the
 * sums the step read.
 */
@Tag("slow")
class Kg14SelectivityTest {

    static final Path REPORT = Path.of("target", "kg14-selectivity.txt");

    /**
     * Bound on |kit crossing time - probe crossing time| where the picks agree: the kit's time is a step end
     * at 2^-8 and the probe's an LSODA event, and explicit Euler moves the crossing by a few steps.
     */
    static final double TIME_GAP = 0.02; // engineering: about 5 steps at 2^-8; measured 0.0074 at 64 chunks

    /** One trial's outcome next to the probe's; maxRate is this member's max eq 6 self-derivative times dt. */
    record Outcome(int nItems, Kg14Fixture.Trial probe, int winner, int step, boolean exact, double maxRate) {}

    /** The runs at one item count and step. */
    record Run(int nItems, double dt, List<Outcome> outcomes, double maxRateDt, Map<Outcome, float[]> crossing) {
        int trials() { return outcomes.size(); }

        int exact() { return (int) outcomes.stream().filter(Outcome::exact).count(); }

        int agree() { return (int) outcomes.stream().filter(o -> o.winner() == o.probe().winner()).count(); }

        /** The largest |step * dt - probe t| over the trials whose pick equals the probe's. */
        double maxTimeGap() {
            return outcomes.stream().filter(o -> o.winner() == o.probe().winner() && o.winner() >= 0)
                           .mapToDouble(o -> Math.abs(o.step() * dt - o.probe().t())).max().orElse(Double.NaN);
        }

        String misses() {
            return outcomes.stream().filter(o -> !o.exact() || o.winner() != o.probe().winner())
                           .map(o -> o.probe().seed() + " " + Arrays.toString(o.probe().list()) + " kit " + o.winner()
                                     + " probe " + o.probe().winner())
                           .collect(Collectors.joining("\n"));
        }
    }

    private static final Map<String, Run> MEMO = new HashMap<>();

    /** One report per run of this class, not appended to the last. */
    @BeforeAll
    static void freshReport() throws IOException {
        Files.deleteIfExists(REPORT);
    }

    static Run memo(int n, double dt, boolean keepCrossing) {
        return MEMO.computeIfAbsent(n + "@" + dt + "@" + keepCrossing, k -> run(n, dt, keepCrossing));
    }

    static Run run(int n, double dt) {
        return run(n, dt, false);
    }

    /**
     * Every probe trial over n items at dt; with {@code keepCrossing}, each member's c at the end of its
     * crossing step (the step the readout took its argmax at) is kept.
     */
    static Run run(int n, double dt, boolean keepCrossing) {
        List<Kg14Fixture.Trial> all = Kg14Fixture.picks(n);
        List<Outcome> outcomes = new ArrayList<>();
        Map<Outcome, float[]> crossing = new HashMap<>();
        double[] maxRate = {0};
        for (int seed = 0; seed < 5; seed++) {
            int s0 = seed;
            List<Kg14Fixture.Trial> trials = all.stream().filter(t -> t.seed() == s0).toList();
            if (trials.isEmpty()) continue;
            Kg14Description d = Kg14Fixture.field(seed, n);
            Kg14Equations ref = new Kg14Equations(d);
            int B = trials.size(), nc = d.chunkCount();
            Kg14Circuit c = new Kg14Circuit(d, B);
            float[] before = new float[nc * B];
            float[][] last = keepCrossing ? new float[B][nc] : null;
            double[] memberRate = new double[B];
            var observer = new Kg14Readout.StepObserver() {
                @Override public void before(int step) {
                    System.arraycopy(c.upper().state(), 0, before, 0, before.length);
                }

                @Override public void after(int step, int[] winner) {
                    float[] now = c.upper().state();
                    for (int b = 0; b < B; b++) {
                        if (winner[b] >= 0) continue;
                        for (int j = 0; j < nc; j++) {
                            double r = ref.selfRate(j, before[j * B + b], c.bottomUp(j, b), c.feedforward(j, b),
                                                    c.masking(j, b));
                            memberRate[b] = Math.max(memberRate[b], Math.abs(r) * dt);
                            if (last != null) last[b][j] = now[j * B + b];
                        }
                    }
                }
            };
            var picks = Kg14Readout.select(c, trials.stream().map(Kg14Fixture.Trial::list).toArray(int[][]::new), dt,
                                           observer);
            for (int b = 0; b < B; b++) {
                int w = picks[b].winner();
                Outcome o = new Outcome(n, trials.get(b), w, picks[b].step(), w >= 0 && d.exact(w, trials.get(b).list()),
                                        memberRate[b]);
                maxRate[0] = Math.max(maxRate[0], memberRate[b]);
                outcomes.add(o);
                if (last != null) crossing.put(o, last[b]);
            }
        }
        Run r = new Run(n, dt, outcomes, maxRate[0], crossing);
        report(String.format("%d items, dt 2^%d: %d trials, %d exact, %d equal to the probe, max self-rate*dt %.4f, "
                             + "max crossing-time gap to the probe %.4f", n, Math.getExponent(dt), r.trials(), r.exact(),
                             r.agree(), r.maxRateDt(), r.maxTimeGap()));
        return r;
    }

    static void report(String line) {
        System.out.println("== kg14 " + line);
        try {
            Files.createDirectories(REPORT.getParent());
            Files.writeString(REPORT, line + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static int[] winners(Run r) {
        return r.outcomes().stream().mapToInt(Outcome::winner).toArray();
    }

    /**
     * The step rule: start at 2^-8 and halve until every pick at 64 and 205 chunks is unchanged at the next
     * halving, with eq 6's self-derivative times dt below 1.5 over every run. The rule chose 2^-8
     * ({@link Kg14KitTest#STEP}).
     */
    @Test
    void timeStepRule() {
        int k = 8; // engineering: the rule's starting step 2^-8 (RDR-094 Phase 1 Step 3)
        while (true) {
            double dt = Math.scalb(1.0, -k), half = Math.scalb(1.0, -(k + 1));
            boolean unchanged = true;
            for (int n : new int[] {4, 5}) {
                Run a = memo(n, dt, false), b = memo(n, half, false);
                assertTrue(a.maxRateDt() < 1.5 && b.maxRateDt() < 1.5, n + " items: " + a.maxRateDt() + ", " + b.maxRateDt());
                unchanged &= Arrays.equals(winners(a), winners(b));
            }
            if (unchanged) break;
            k++;
            assertTrue(k <= 12, "no step down to 2^-12 left the picks unchanged"); // engineering: a bound on the search
        }
        report("time-step rule chose 2^-" + k);
        assertEquals(Kg14KitTest.STEP, Math.scalb(1.0, -k), "the step the gates run at is the rule's");
    }

    /** Every ordered list of 1 to 4 of 5 items (205 chunks), seeds 0-4: 1025 of 1025 exact, the probe's picks. */
    @Test
    void twoHundredFiveChunksSelectEveryListExactlyAsTheProbe() {
        Run r = memo(5, Kg14KitTest.STEP, false);
        assertEquals(1025, r.trials());
        assertEquals(1025, r.exact(), r.misses());
        assertEquals(1025, r.agree(), r.misses());
        assertTrue(r.maxRateDt() < 1.5, "max self-rate * dt " + r.maxRateDt());
        assertTrue(r.maxTimeGap() < TIME_GAP, "crossing time against the probe's: " + r.maxTimeGap());
    }

    /**
     * Hold-out, fields over 6 to 9 items (516, 1,099, 2,080, 3,609 chunks), prefixes, seeds 0-4, 80 trials. A
     * pick equal to the probe's passes. A different pick is compared with the probe's equations integrated by
     * explicit Euler in double at the kit's step with the kit's readout ({@code kg14.py simulate_euler}, fixture
     * {@code euler-holdout-8.txt}): the rerun's pick passes as an integration-method difference. Any other
     * difference fails unless the two chunks are tied by the field's symmetry: the list's items are the lowest
     * labels, so relabelling the unpresented items maps the field onto itself, and two chunks of one size that
     * hold the same presented items with the same weights (differing only in unpresented items) follow the same
     * trajectory; the argmax between them is decided by rounding. The premise is the enumeration: every item set
     * carries all |J|! permutations of r, so the relabelling maps chunks onto chunks with each item's weight kept
     * ({@link Kg14KitTest#weightsAreTheProbes}, {@link Kg14KitTest#distinctPermutationsPerItemSet}). That case
     * (RDR-094 Step 3, amended) passes only when the kit's pick and the rerun's pick are such a pair and the
     * kit's own c of the two agree within 1e-6 at the crossing step. The rerun's per-trial self-derivative is
     * also compared with the kit's: the two integrate the same equations at the same step.
     */
    @Test
    void holdOutUnderTheDispositionRule() {
        Map<String, Kg14Fixture.Trial> euler = new HashMap<>();
        for (Kg14Fixture.Trial t : Kg14Fixture.eulerHoldout()) euler.put(key(t.nItems(), t.seed(), t.list()), t);
        assertEquals(80, euler.size());
        assertEquals(Kg14KitTest.STEP, Kg14Fixture.eulerHoldoutStep(), "the rerun fixture is at the gates' step");
        int trials = 0, exact = 0, rightSize = 0, probeRightSize = 0, ties = 0;
        double rateGap = 0;
        List<String> failed = new ArrayList<>(), passedDifferences = new ArrayList<>();
        double maxRate = 0;
        for (int n = 6; n <= 9; n++) {
            Run r = memo(n, Kg14KitTest.STEP, true);
            maxRate = Math.max(maxRate, r.maxRateDt());
            Kg14Description[] fields = new Kg14Description[5];
            for (Outcome o : r.outcomes()) {
                Kg14Fixture.Trial p = o.probe();
                if (fields[p.seed()] == null) fields[p.seed()] = Kg14Fixture.field(p.seed(), n);
                Kg14Description d = fields[p.seed()];
                trials++;
                if (o.exact()) exact++;
                if (p.winner() >= 0 && p.set().length == p.list().length) probeRightSize++;
                if (o.winner() >= 0 && d.chunkSize(o.winner()) == p.list().length) rightSize++;
                Kg14Fixture.Trial e = euler.get(key(n, p.seed(), p.list()));
                rateGap = Math.max(rateGap, Math.abs(o.maxRate() - e.rate()) / e.rate());
                if (o.winner() == p.winner()) continue;
                String id = n + " items, seed " + p.seed() + ", list " + Arrays.toString(p.list()) + ": kit "
                            + describe(d, o.winner()) + ", probe " + describe(d, p.winner());
                if (o.winner() == e.winner()) {
                    passedDifferences.add(id + "; Euler rerun gives the kit's pick (integration method)");
                    continue;
                }
                float[] c = r.crossing().get(o);
                String tie = symmetricTie(d, p.list(), o.winner(), e.winner(), c);
                if (tie == null) {
                    failed.add(id + ", Euler rerun " + describe(d, e.winner()));
                } else {
                    ties++;
                    passedDifferences.add(id + "; Euler rerun " + describe(d, e.winner()) + ", " + tie);
                }
            }
        }
        report(String.format("hold-out: %d trials, %d exact, %d right size (probe right size %d of 80), %d differ "
                             + "from the probe and pass (%d by symmetric tie), %d fail; max self-rate*dt %.4f; "
                             + "per-trial self-rate against the Euler rerun's, largest relative gap %.2e", trials,
                             exact, rightSize, probeRightSize, passedDifferences.size(), ties, failed.size(), maxRate,
                             rateGap));
        passedDifferences.forEach(s -> report("  passed difference: " + s));
        failed.forEach(s -> report("  FAILED: " + s));
        assertEquals(80, trials);
        assertTrue(failed.isEmpty(), String.join("\n", failed));
        assertTrue(maxRate < 1.5, "max self-rate * dt " + maxRate);
        assertEquals(71, probeRightSize, "the probe's count, as recorded");
        assertTrue(rateGap < 0.01, "kit and rerun self-rates differ by " + rateGap); // engineering: same equations, same step, FP32 against double
    }

    static String key(int n, int seed, int[] list) {
        return n + "/" + seed + "/" + Arrays.toString(list);
    }

    static String describe(Kg14Description d, int j) {
        return j < 0 ? "none" : j + Arrays.toString(d.order(j));
    }

    /**
     * Null unless chunks a and b are a symmetric pair under the list (same size, same presented items, the
     * same weight on each, so they differ only in unpresented items) and tied at the crossing step within
     * 1e-6; else a description of the tie.
     */
    static String symmetricTie(Kg14Description d, int[] list, int a, int b, float[] c) {
        if (a < 0 || b < 0 || d.chunkSize(a) != d.chunkSize(b)) return null;
        int nc = d.chunkCount();
        float[] w = d.w();
        boolean[] presented = new boolean[d.items()];
        for (int i : list) presented[i] = true;
        for (int i = 0; i < d.items(); i++) {
            if (!presented[i]) continue;
            if (w[i * nc + a] != w[i * nc + b]) return null; // also catches an item in one set and not the other
        }
        double gap = Math.abs((double) c[a] - c[b]);
        if (!(gap <= 1e-6)) return null; // engineering: rounding-level tie in FP32 at c ~ 0.2
        return String.format("symmetric tie (unpresented items only differ); the kit's c of the two chunks differ by "
                             + "%.2e at c = %.6f", gap, c[a]);
    }
}
