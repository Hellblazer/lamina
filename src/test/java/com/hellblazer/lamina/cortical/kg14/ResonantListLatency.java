// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.listparse.ListRecall;
import com.hellblazer.lamina.cortical.listparse.MotorParams;
import com.hellblazer.lamina.cortical.listparse.ResonantList;

import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * RDR-103 latency diagnostic (lamina-uii.1.5.7): the time course of the strict leader after the final item's onset, on the screen-passed calibration pairs
 * (seeds 11 to 18), up to a common horizon of {@link #HORIZON} units. Outside the registered verdict: it changes no scored readout and no criterion, and the +10
 * outcome stands as recorded.
 * <p>
 * The probe's readout, and with it the motor side's volition, is moved to the horizon, so every arm is compared at the same time and before motor release; the
 * observer stops the probe at the horizon and the motor phase is not run. At each step the strict leader is the largest chunk above {@link Kg14Params#THRESHOLD}
 * by a margin of more than {@link #MARGIN} over every chunk outside its set, twins pooled (the strict reading of lamina-tud), classed P (one of P's committed chunks, twins pooled), L (one of L's),
 * O (any other) or N (none). Per probe: the leader at onset; the time P is lost, if P led at onset; the time with no leader; the first L lead held for
 * {@link #SUSTAIN} units (censored at the horizon); occupancy of each class; c and the chunk gate z of P and L at onset; and the applied read-back after onset on
 * committed and remaining rows. Every value is read at the common horizon; no pair's best time is picked. Choices fixed before any data: the arms, delays, horizon,
 * sustain and sampling below.
 * <p>
 * Arguments: output directory, threads.
 */
final class ResonantListLatency {

    static final int HORIZON = 50;           // engineering: common horizon after the final onset (Codex review lamina/strategy-reply-codex-astra-2026-12-16)
    static final double SUSTAIN = 5;         // engineering: one item duration (LIST PARSE's 5-unit item timing)
    static final double MARGIN = 1e-5;       // engineering: the strict reading's margin (lamina-tud)
    static final double[] DELAYS = {0, 2, 8};
    static final String[] CONDS = {"G", "C1", "NORB", "NOFINAL"};
    static final double SAMPLE = .5;         // engineering: time-course sampling for plots
    static final int FIRST_END = 16, LAST_END = 50; // candidate interval endpoints of the decision rule (lamina/latency1-decision-rule), each [t - 5, t]
    static final int SNAPSHOT = 10;          // the registered readout, onset + 10

    private ResonantListLatency() {}

    /** Stops a probe at the horizon; thrown by the observer, caught by the caller. */
    private static final class Horizon extends RuntimeException {
        Horizon() { super(null, null, false, false); }
    }

    public static void main(String[] a) throws Exception {
        Path out = Path.of(a[0]);
        int threads = Integer.parseInt(a[1]);
        Files.createDirectories(out);
        ListRecall r = ListRecall.standard(MotorParams.working());
        float gx = ResonantList.G_X;
        var pool = Executors.newFixedThreadPool(threads);
        List<Future<List<String[]>>> fs = new ArrayList<>();
        for (int seed : ResonantListModes.CALIBRATION_SEEDS) {
            fs.add(pool.submit(() -> seedRows(seed, r, gx)));
        }
        try (var sum = new PrintWriter(Files.newBufferedWriter(out.resolve("latency.tsv")));
             var tc = new PrintWriter(Files.newBufferedWriter(out.resolve("course.tsv")))) {
            sum.println("seed\tpair\tlenP\tfate\tcond\tdelay\tonsetLeader\tcPonset\tcLonset\tzPonset\tzLonset\tlossP\tnone\tfirstSustainedL\tocc_P\tocc_L\tocc_O\tocc_N\tleaderAtHorizon\tapplCommAfter\tapplRestAfter\tleaderAt10\tlHeld16to50");
            tc.println("seed\tpair\tcond\tdelay\tt\tcP\tcL\tcO\tzP\tzL\tleader");
            for (var f : fs) {
                for (String[] row : f.get()) {
                    (row[0].equals("T") ? tc : sum).println(row[1]);
                }
            }
        } finally {
            pool.shutdown();
        }
        System.out.println("done " + out);
    }

    static List<String[]> seedRows(int seed, ListRecall r, float gx) {
        var p = ResonantListModes.prepare(seed, 6, ResonantListModes.PAIRS, r, gx, ResonantListModes.B1_STEPS, true);
        var arms = ResonantListModes.conditions(r, gx);
        List<String[]> rows = new ArrayList<>();
        for (int k = 0; k < p.fates().length; k++) {
            var fate = p.fates()[k];
            int lenP = p.draw().prefixes()[k].length;
            if (fate != ResonantListStudy.Fate.PASSED) {
                rows.add(new String[] {"S", String.format(Locale.ROOT, "%d\t%d\t%d\t%s\t-\t-%s", seed, k, lenP, fate, "\t-".repeat(17))});
                continue;
            }
            for (String cond : CONDS) {
                for (double d : DELAYS) {
                    rows.addAll(probe(arms, p, k, cond, d, seed, lenP));
                }
            }
        }
        return rows;
    }

    static List<String[]> probe(ResonantList[] arms, ResonantListModes.Pairs p, int k, String cond, double delay, int seed, int lenP) {
        var field = p.t().frozen();
        int nc = field.chunkCount(), spu = p.spu();
        int[] cp = p.chunksOfP(k), cl = p.chunksOfL(k);
        boolean[] inP = new boolean[nc], inL = new boolean[nc];
        for (int j : cp) inP[j] = true;
        for (int j : cl) inL[j] = true;
        long protocolSteps = new com.hellblazer.lamina.cortical.listparse.ListParseProtocol(p.draw().prefixes()[k], com.hellblazer.lamina.cortical.listparse.ListParseProtocol.AMPLITUDE,
                                                                                            com.hellblazer.lamina.cortical.listparse.ListParseProtocol.DURATION,
                                                                                            com.hellblazer.lamina.cortical.listparse.ListParseProtocol.IOI, spu).steps();
        long onset = protocolSteps + Math.round(delay * spu), horizon = onset + (long) HORIZON * spu;
        long sampleEvery = Math.round(SAMPLE * spu), sustainSteps = Math.round(SUSTAIN * spu);
        var acc = new Object() {
            char onsetLeader = '?', last = '?', at10 = '?';
            final StringBuilder held = new StringBuilder();
            double cPon, cLon, zPon = 1, zLon = 1, lossP = Double.NaN, firstL = Double.NaN;
            long none, occP, occL, occO, runStart = -1, steps;
        };
        List<String[]> rows = new ArrayList<>();
        String key = String.format(Locale.ROOT, "%d\t%d\t%s\t%s", seed, k, cond, delay);
        ResonantList.StepTrace t = (step, cs, zx, lower) -> {
            if (step < onset) {
                return;
            }
            boolean gated = cs.length >= 2 * nc;
            int bp = best(cs, cp), bl = best(cs, cl), bo = -1;
            for (int j = 0; j < nc; j++) if (!inP[j] && !inL[j] && (bo < 0 || cs[j] > cs[bo])) bo = j;
            // strict lead with twins pooled (lamina-tud): a set leads when its best chunk is above threshold and above the best chunk outside the set by MARGIN
            char leader = leads(cs, bp, inP, nc) ? 'P' : leads(cs, bl, inL, nc) ? 'L' : bo >= 0 && leadsAlone(cs, bo, nc) ? 'O' : 'N';
            double tu = (double) (step - onset) / spu;
            if (step == onset) {
                acc.onsetLeader = leader;
                acc.cPon = cs[bp];
                acc.cLon = cs[bl];
                acc.zPon = gated ? cs[nc + bp] : 1;
                acc.zLon = gated ? cs[nc + bl] : 1;
            }
            if (acc.onsetLeader == 'P' && Double.isNaN(acc.lossP) && leader != 'P') acc.lossP = tu;
            switch (leader) {
                case 'P' -> acc.occP++;
                case 'L' -> acc.occL++;
                case 'O' -> acc.occO++;
                default -> acc.none++;
            }
            acc.steps++;
            if (leader == 'L') {
                if (acc.runStart < 0) acc.runStart = step;
                if (Double.isNaN(acc.firstL) && step - acc.runStart >= sustainSteps) acc.firstL = (double) (acc.runStart - onset) / spu;
            } else {
                acc.runStart = -1;
            }
            acc.last = leader;
            long since = step - onset;
            if (since == (long) SNAPSHOT * spu) acc.at10 = leader;
            if (since % spu == 0 && since >= (long) FIRST_END * spu && since <= (long) LAST_END * spu) {
                // L led at every step of [t - 5, t]: its current run began at or before the interval's first step
                acc.held.append(leader == 'L' && acc.runStart >= 0 && acc.runStart <= step - sustainSteps ? '1' : '0');
            }
            if ((step - onset) % sampleEvery == 0) {
                rows.add(new String[] {"T", String.format(Locale.ROOT, "%s\t%.2f\t%.5f\t%.5f\t%.5f\t%.4f\t%.4f\t%c", key, tu, cs[bp], cs[bl], bo < 0 ? Double.NaN : cs[bo],
                                                          gated ? cs[nc + bp] : 1f, gated ? cs[nc + bl] : 1f, leader)});
            }
            if (step >= horizon) {
                throw new Horizon();
            }
        };
        var split = new ResonantList.ReadBackSplit(p.learned());
        int a = Arrays.asList(ResonantListStrict.CONDS).indexOf(cond);
        int finalItem = cond.equals("NOFINAL") ? -1 : p.finalItem(k);
        try {
            arms[Math.max(a, 0)].probePerformed(field, p.rows(), p.draw().prefixes()[k], finalItem, delay, spu, split, HORIZON, t);
            throw new IllegalStateException("probe ended before the horizon: " + key);
        } catch (Horizon h) {
            // the horizon reached; the motor phase is not run
        }
        double n = acc.steps;
        rows.add(new String[] {"S", String.format(Locale.ROOT, "%d\t%d\t%d\tPASSED\t%s\t%s\t%c\t%.5f\t%.5f\t%.4f\t%.4f\t%s\t%.2f\t%s\t%.3f\t%.3f\t%.3f\t%.3f\t%c\t%.5g\t%.5g", seed, k, lenP, cond,
                                                  delay, acc.onsetLeader, acc.cPon, acc.cLon, acc.zPon, acc.zLon, fmt(acc.lossP), acc.none / (double) spu, fmt(acc.firstL),
                                                  acc.occP / n, acc.occL / n, acc.occO / n, acc.none / n, acc.last, split.appliedCommittedAfter(), split.appliedRestAfter())
                                                  + "\t" + acc.at10 + "\t" + acc.held});
        return rows;
    }

    static String fmt(double v) {
        return Double.isNaN(v) ? "NA" : String.format(Locale.ROOT, "%.2f", v);
    }

    /** The set's best chunk {@code b} leads: above threshold and above every chunk outside the set by more than the margin (full precision). */
    private static boolean leads(float[] c, int b, boolean[] in, int nc) {
        if (!(c[b] > Kg14Params.THRESHOLD)) return false;
        for (int j = 0; j < nc; j++) if (!in[j] && !((double) c[b] - c[j] > MARGIN)) return false;
        return true;
    }

    /** An outside chunk {@code b} leads: above threshold and above every other chunk by more than the margin. */
    private static boolean leadsAlone(float[] c, int b, int nc) {
        if (!(c[b] > Kg14Params.THRESHOLD)) return false;
        for (int j = 0; j < nc; j++) if (j != b && !((double) c[b] - c[j] > MARGIN)) return false;
        return true;
    }

    private static int best(float[] c, int[] chunks) {
        int b = chunks[0];
        for (int j : chunks) if (c[j] > c[b]) b = j;
        return b;
    }
}
