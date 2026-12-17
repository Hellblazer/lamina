// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.listparse.ListParseProtocol;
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
 * Suppression diagnostic outside the verdict (lamina-uii.1.5.7), descriptive: what holds the list chunk L down under G after the final item, against NORB.
 * On the screen-passed calibration pairs at delay 0, from 5 units before the final item's onset to 60 after, in silence (readout at the horizon, motor
 * phase not run), every step is reproduced in its two phases and each L twin's change in c is attributed to eq 6's terms:
 * <pre>
 *   split (ResonantList's loop, before KG14's step):  c' = c + (dt/4) [ (1 - c) R B Σ_{i∈J} v_i W_iJ  -  (c + F) E L Σ_{k∉J} v_k ],  v = g_X [X]+ Z^X
 *   field (KG14's step, from c'):                     c'' = c' + (dt/4) [ -A c' + (1 - c') R D |J| f(c') z  -  (c' + F) E H m_J(c') ]
 * </pre>
 * with m_J the printed masking, split into P's twins, J itself and the rest. X and Z^X are LIST PARSE's layer 4 and the loop's gates as the step read
 * them (the previous step's state). Checks every step: the masking recomputed from c' of every chunk matches the circuit's (which also checks the split
 * on every chunk, since the circuit's masking is computed from c'), c'' matches the circuit's c for every L twin, and KG14's own item sums are zero.
 * Prefix priming (Sam's choice after suppress1): the same terms are also integrated over the prefix, from the first transition the hook can read
 * (step 1) to the burial window, and the prefix record says when P ignites and leads and how high each L twin gets before the final item. Descriptive
 * readout columns: the leader at +10 (the registered readout's state), L's first lead held for DWELL units, and the share of the time after L's first
 * lead in which L leads.
 * Arguments: output directory, threads, optionally seeds (comma separated; default the calibration seeds) and pairs (comma separated) for a smoke run.
 */
final class ResonantListSuppress {

    static final int HORIZON = 60;             // engineering: units of silence after the final item's onset
    static final int BEFORE = 5;               // engineering: units recorded before the onset
    static final int DWELL = 5;                // engineering: a sustained lead's persistence, ResonantListLatency.SUSTAIN's one item duration
    static final int AT = 10;                  // engineering: the registered readout time of RDR-103, reproduced as a descriptive column
    static final double SAMPLE = .25;          // engineering: sampling of the written time course (display only)
    // the arms, G and NORB by default; -Dsuppress.conds=G,NORB,GT adds GT, G with RDR-103 Alternative 3's read-back threshold at KG14's .2 in the probe
    // (ResonantList#withReadBackThreshold), the spike of lamina-uii.1.5.7
    static final String[] CONDS = System.getProperty("suppress.conds", "G,NORB").split(",");
    // the integrated terms, each its change in c: excitation by the loop's bottom-up drive, feedforward inhibition, self-excitation, passive,
    // masking by P's twins, by J itself, by the rest
    static final String[] TERMS = {"bu", "ff", "self", "pass", "mP", "mJ", "mO"};
    // the windows: burial (5 units before onset), the final item's pulse, recovery (P's threshold loss to the twin's crossing of 0, or +60), and
    // prefix (step 1 to the burial window; prefix plus burial is the whole list before the final item)
    static final String[] WINDOWS = {"bur", "pul", "rec", "pre"};

    private ResonantListSuppress() {}

    private static final class Horizon extends RuntimeException {
        Horizon() { super(null, null, false, false); }
    }

    public static void main(String[] a) throws Exception {
        Path out = Path.of(a[0]);
        int threads = Integer.parseInt(a[1]);
        int[] seeds = a.length > 2 ? Arrays.stream(a[2].split(",")).mapToInt(Integer::parseInt).toArray() : ResonantListModes.CALIBRATION_SEEDS;
        int[] only = a.length > 3 ? Arrays.stream(a[3].split(",")).mapToInt(Integer::parseInt).toArray() : null;
        Files.createDirectories(out);
        ListRecall r = ListRecall.standard(MotorParams.working());
        float gx = ResonantList.G_X;
        var pool = Executors.newFixedThreadPool(threads);
        List<Future<List<String[]>>> fs = new ArrayList<>();
        for (int seed : seeds) {
            fs.add(pool.submit(() -> seedRows(seed, r, gx, only)));
        }
        try (var sum = new PrintWriter(Files.newBufferedWriter(out.resolve("probes.tsv")));
             var tc = new PrintWriter(Files.newBufferedWriter(out.resolve("terms.tsv")))) {
            sum.println(header());
            tc.println("seed\tpair\tcond\tt\tjL\tcL\tcP\tcO\tbu\tff\tself\tpass\tmP\tmJ\tmO\tdriveGated\tdriveOpen\tdriveFinal");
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

    static String header() {
        var h = new StringBuilder("seed\tpair\tfate\tcond\tonsetLeader\ttransitions\tfieldError\tmaskError\tkgOwnSum\tmaxRate\tnTwinsL\tjL\tswitches"
                                  + "\tcL0\tcLpulMax\tcLmin\tcLend\tcPpeak\ttPpeak\tlossP\tlossPstrict\triseL\triseCensored\ttakeL\tdriveGatedPulse\tdriveOpenPulse\tdriveFinalPulse"
                                  + "\tdriveFinalOpenPulse\tdriveGatedRec\tdriveOpenRec\trecUnits");
        for (String w : WINDOWS) for (String t : TERMS) h.append('\t').append(t).append('_').append(w);
        h.append("\tresidualAtRise\ttwinIds\tdriveGatedPulseByTwin\tdriveOpenPulseByTwin");
        h.append("\tprefixUnits\tpreTransitions\tcLpreMax\ttLpreMax\ttLneg\tcPpreMax\ttPignite\ttPlead\tleaderAt10\ttakeLsust\tleadFracAfterTake\tdriveGatedPre\tdriveOpenPre\ttakeLsust50Step\ttLnegStep\ttPigniteStep");
        return h.toString();
    }

    static List<String[]> seedRows(int seed, ListRecall r, float gx, int[] only) {
        var p = ResonantListModes.prepare(seed, 6, ResonantListModes.PAIRS, r, gx, ResonantListModes.B1_STEPS, true);
        var arms = ResonantListModes.conditions(r, gx);
        List<String[]> rows = new ArrayList<>();
        int cols = header().split("\t").length;
        for (int k = 0; k < p.fates().length; k++) {
            int kk = k;
            if (only != null && Arrays.stream(only).noneMatch(q -> q == kk)) continue;
            var fate = p.fates()[k];
            if (fate != ResonantListStudy.Fate.PASSED) {
                rows.add(new String[] {"S", String.format(Locale.ROOT, "%d\t%d\t%s%s", seed, k, fate, "\t-".repeat(cols - 3))});
                continue;
            }
            for (String cond : CONDS) {
                rows.addAll(probe(arm(arms, cond), p, k, cond, seed, gx));
            }
        }
        return rows;
    }

    /** The arm of {@code cond}: one of {@link ResonantListStrict#CONDS} on its own arm, or GT, G's arm with the read-back threshold. */
    static ResonantList arm(ResonantList[] arms, String cond) {
        if (cond.equals("GT")) {
            return arms[0].withReadBackThreshold(Kg14Params.THRESHOLD);
        }
        int a = Arrays.asList(ResonantListStrict.CONDS).indexOf(cond);
        if (a < 0) {
            throw new IllegalArgumentException("condition " + cond);
        }
        return arms[a];
    }

    static List<String[]> probe(ResonantList arm, ResonantListModes.Pairs p, int k, String cond, int seed, float gx) {
        var field = p.t().frozen();
        var g = field.params();
        int n = field.items(), nc = field.chunkCount(), spu = p.spu();
        int[][] sets = field.sets(); // one deep copy
        float[] dense = field.w();
        int[] size = new int[nc];
        float[][] w = new float[nc][];
        for (int j = 0; j < nc; j++) {
            size[j] = sets[j].length;
            w[j] = new float[size[j]];
            for (int q = 0; q < size[j]; q++) w[j][q] = dense[sets[j][q] * nc + j]; // [item][chunk], as ResonantList.Loop reads it
        }
        int[] cp = p.chunksOfP(k), cl = p.chunksOfL(k);
        int finalItem = p.finalItem(k), nt = cl.length;
        boolean[] inP = new boolean[nc], inL = new boolean[nc];
        for (int j : cp) inP[j] = true;
        for (int j : cl) inL[j] = true;
        // printed masking for each L twin: weights |K| (1 + |K∩J|) over every K including J, and D_J their sum
        double[][] mw = new double[nt][nc];
        double[] dj = new double[nt];
        for (int a = 0; a < nt; a++) {
            boolean[] inJ = new boolean[n];
            for (int i : sets[cl[a]]) inJ[i] = true;
            for (int kc = 0; kc < nc; kc++) {
                int ov = 0;
                for (int i : sets[kc]) if (inJ[i]) ov++;
                mw[a][kc] = size[kc] * (1.0 + ov);
                dj[a] += mw[a][kc];
            }
        }
        long onset = new ListParseProtocol(p.draw().prefixes()[k], ListParseProtocol.AMPLITUDE, ListParseProtocol.DURATION, ListParseProtocol.IOI, spu).steps();
        long start = onset - (long) BEFORE * spu, horizon = onset + (long) HORIZON * spu, every = Math.round(SAMPLE * spu);
        long pulseEnd = onset + (long) ListParseProtocol.DURATION * spu, at = onset + (long) AT * spu, dwell = (long) DWELL * spu;
        float dt = 1f / spu;
        double q4 = dt / Kg14Params.TIME_SCALE;
        // the state the step read (the previous hook's): c and z of every chunk, layer 4 X and the loop's gates Z^X; buffers reused
        float[] pc = new float[nc], pz = new float[nc], px = new float[n], pZ = new float[n], v = new float[n], cs = new float[nc], cpr = new float[nc];
        double[][][] integ = new double[nt][WINDOWS.length][TERMS.length];
        double[] driveG = new double[nt], driveO = new double[nt], driveF = new double[nt], driveFO = new double[nt], driveGR = new double[nt], driveOR = new double[nt];
        double[] cL0 = new double[nt], cLmin = new double[nt], cLend = new double[nt], resid = new double[nt], cLpulMax = new double[nt];
        long[] rise = new long[nt], recSteps = new long[nt];
        boolean[] recUndef = new boolean[nt];
        Arrays.fill(cLmin, Double.POSITIVE_INFINITY);
        Arrays.fill(rise, -1);
        Arrays.fill(resid, Double.NaN);
        Arrays.fill(cL0, Double.NaN);
        Arrays.fill(cLpulMax, Double.NEGATIVE_INFINITY);
        double[] cLpreMax = new double[nt], driveGPre = new double[nt], driveOPre = new double[nt];
        long[] tLpreMax = new long[nt], tLneg = new long[nt];
        Arrays.fill(cLpreMax, Double.NEGATIVE_INFINITY);
        Arrays.fill(tLpreMax, -1);
        Arrays.fill(tLneg, -1);
        var acc = new Object() {
            boolean have;
            long transitions, preTransitions, lossP = -1, lossStrict = -1, takeL = -1, tPignite = -1, tPlead = -1, postAll, postLead;
            char leaderAt = '?';
            double cPpreMax = Double.NEGATIVE_INFINITY;
            double fieldErr, maskErr, kgOwn, maxRate, cPpeak = Double.NEGATIVE_INFINITY, tPpeak = Double.NaN;
            char onsetLeader = '?';
            int bestPrev = -1, switches;
        };
        // L's first lead held DWELL units: through +60 (descriptive), and through latency2's +50 horizon (compared with its firstSustainedL)
        var sust60 = new Sustain(dwell, horizon);
        var sust50 = new Sustain(dwell, onset + (long) ResonantListLatency.HORIZON * spu);
        List<String[]> rows = new ArrayList<>();
        String key = String.format(Locale.ROOT, "%d\t%d\t%s", seed, k, cond);
        ResonantList.StepTrace t = new ResonantList.StepTrace() {
            @Override
            public void at(long step, float[] chunkState, float[] zx, float[] lower) {
                throw new IllegalStateException("the field overload is the one called");
            }

            @Override
            public void at(long step, Kg14Circuit kg, float[] zx, float[] lower) {
                long read = step - 1;
                for (int j = 0; j < nc; j++) cs[j] = kg.c(j, 0);
                if (acc.have) {
                    if (read >= start) acc.transitions++;
                    else acc.preTransitions++;
                    // phase 1, the loop's split, in float as ResonantList.Loop.apply computes it
                    float total = 0f;
                    for (int i = 0; i < n; i++) {
                        v[i] = gx * Math.max(px[i], 0f) * pZ[i];
                        total += v[i];
                    }
                    for (int j = 0; j < nc; j++) {
                        float in = 0f, inside = 0f;
                        for (int q = 0; q < size[j]; q++) {
                            float s = v[sets[j][q]];
                            in += s * w[j][q];
                            inside += s;
                        }
                        float c = pc[j];
                        cpr[j] = c + (dt / Kg14Params.TIME_SCALE) * ((1f - c) * Kg14Params.R * Kg14Params.B * in - (c + g.f()) * g.e() * g.l() * (total - inside));
                    }
                    for (int j = 0; j < nc; j++) acc.kgOwn = Math.max(acc.kgOwn, Math.abs(kg.bottomUp(j, 0)) + Math.abs(kg.feedforward(j, 0)));
                    double tu = (double) (read - onset) / spu;
                    // P's threshold loss, from the state this transition reads, before the twins use it
                    if (acc.lossP < 0 && read > onset && pc[best(pc, cp)] < Kg14Params.THRESHOLD) {
                        acc.lossP = read;
                        for (int a = 0; a < nt; a++) recUndef[a] = pc[cl[a]] >= 0; // already nonnegative at P's loss: no recovery window
                    }
                    int win = read < start ? 3 : read < onset ? 0 : read < pulseEnd ? 1 : -1; // prefix [1, onset-5), burial [onset-5, onset), pulse [onset, onset+1)
                    int bestNow = 0;
                    for (int a = 0; a < nt; a++) {
                        int j = cl[a];
                        double c = pc[j], c1 = cpr[j];
                        double[] m3 = masking(mw[a], dj[a], cpr, inP, j, nc);
                        double m = m3[0] + m3[1] + m3[2];
                        acc.maskErr = Math.max(acc.maskErr, Math.abs(m - kg.masking(j, 0)));
                        double c1p = Math.max(c1, 0), f = c1p * c1p / (c1p * c1p + (double) Kg14Params.F0 * Kg14Params.F0);
                        double self = (1 - c1) * Kg14Params.R * Kg14Params.D * size[j] * f * pz[j], pass = -Kg14Params.A * c1, h = (c1 + g.f()) * g.e() * g.h();
                        double fieldRate = pass + self - h * m;
                        acc.fieldErr = Math.max(acc.fieldErr, Math.abs(cs[j] - (c1 + q4 * fieldRate)));
                        double in = 0, inside = 0, open = 0, fin = 0, finOpen = 0;
                        for (int q = 0; q < size[j]; q++) {
                            int i = sets[j][q];
                            in += v[i] * w[j][q];
                            inside += v[i];
                            open += gx * Math.max(px[i], 0f) * w[j][q];
                            if (i == finalItem) {
                                fin += v[i] * w[j][q];
                                finOpen += gx * Math.max(px[i], 0f) * w[j][q];
                            }
                        }
                        double bu = (1 - c) * Kg14Params.R * Kg14Params.B * in, ff = (c + g.f()) * g.e() * g.l() * (total - inside);
                        acc.maxRate = Math.max(acc.maxRate, Math.abs(fieldRate) + Math.abs(bu - ff));
                        if (win >= 0) {
                            double[] tw = integ[a][win];
                            tw[0] += q4 * bu;
                            tw[1] -= q4 * ff;
                            tw[2] += q4 * self;
                            tw[3] += q4 * pass;
                            tw[4] -= q4 * h * m3[0];
                            tw[5] -= q4 * h * m3[1];
                            tw[6] -= q4 * h * m3[2];
                        }
                        if (win == 3 || win == 0) {
                            driveGPre[a] += in * dt; // the prefix and burial: L's input through the gates Z^X, and with the gates open
                            driveOPre[a] += open * dt;
                        }
                        if (win == 1) {
                            driveG[a] += in * dt;
                            driveO[a] += open * dt;
                            driveF[a] += fin * dt;
                            driveFO[a] += finOpen * dt;
                        }
                        // recovery: from P's loss through the transition on which this twin's state reaches 0, inclusive
                        boolean crosses = c < 0 && cs[j] >= 0;
                        if (acc.lossP >= 0 && !recUndef[a] && rise[a] < 0) {
                            double[] tw = integ[a][2];
                            tw[0] += q4 * bu;
                            tw[1] -= q4 * ff;
                            tw[2] += q4 * self;
                            tw[3] += q4 * pass;
                            tw[4] -= q4 * h * m3[0];
                            tw[5] -= q4 * h * m3[1];
                            tw[6] -= q4 * h * m3[2];
                            driveGR[a] += in * dt;
                            driveOR[a] += open * dt;
                            recSteps[a]++;
                            if (crosses) {
                                rise[a] = step; // the state reaching 0
                                resid[a] = bu - ff + self - h * m; // the drive beyond passive on the crossing transition, rate units
                            }
                        }
                        if (read < onset) {
                            if (c > cLpreMax[a]) {
                                cLpreMax[a] = c;
                                tLpreMax[a] = read;
                            }
                            if (tLneg[a] < 0 && c < 0) tLneg[a] = read;
                        }
                        if (read >= onset) {
                            if (read == onset) cL0[a] = c;
                            cLmin[a] = Math.min(cLmin[a], c);
                            if (read <= pulseEnd) cLpulMax[a] = Math.max(cLpulMax[a], c); // states at [0, 1], inclusive
                        }
                        if (c > pc[cl[bestNow]]) bestNow = a;
                    }
                    if (read >= onset) {
                        if (acc.bestPrev >= 0 && bestNow != acc.bestPrev) acc.switches++;
                        acc.bestPrev = bestNow;
                        int bp = best(pc, cp);
                        if (pc[bp] > acc.cPpeak) {
                            acc.cPpeak = pc[bp];
                            acc.tPpeak = tu;
                        }
                        if (acc.lossStrict < 0 && read > onset && !leads(pc, bp, inP, nc)) acc.lossStrict = read;
                        if (acc.takeL < 0 && leads(pc, best(pc, cl), inL, nc)) acc.takeL = read;
                        boolean lLeads = leads(pc, best(pc, cl), inL, nc);
                        if (read == at) acc.leaderAt = leader(pc, bp, best(pc, cl), inP, inL, nc, lLeads);
                        sust60.at(read, lLeads);
                        sust50.at(read, lLeads);
                        if (acc.takeL >= 0) {
                            acc.postAll++;
                            if (lLeads) acc.postLead++;
                        }
                    } else {
                        int bp = best(pc, cp);
                        acc.cPpreMax = Math.max(acc.cPpreMax, pc[bp]);
                        if (acc.tPignite < 0 && pc[bp] > Kg14Params.THRESHOLD) acc.tPignite = read;
                        if (acc.tPlead < 0 && leads(pc, bp, inP, nc)) acc.tPlead = read;
                    }
                    if ((read - start) % every == 0) {
                        int j = cl[bestNow], bo = -1;
                        for (int kc = 0; kc < nc; kc++) if (!inP[kc] && !inL[kc] && (bo < 0 || pc[kc] > pc[bo])) bo = kc;
                        double c = pc[j], c1 = cpr[j], in = 0, open = 0, fin = 0, inside = 0;
                        for (int q = 0; q < size[j]; q++) {
                            int i = sets[j][q];
                            in += v[i] * w[j][q];
                            inside += v[i];
                            open += gx * Math.max(px[i], 0f) * w[j][q];
                            if (i == finalItem) fin += v[i] * w[j][q];
                        }
                        double[] m3 = masking(mw[bestNow], dj[bestNow], cpr, inP, j, nc);
                        double c1p = Math.max(c1, 0), f = c1p * c1p / (c1p * c1p + (double) Kg14Params.F0 * Kg14Params.F0), h = (c1 + g.f()) * g.e() * g.h();
                        rows.add(new String[] {"T", String.format(Locale.ROOT, "%s\t%.3f\t%d\t%.6f\t%.6f\t%.6f\t%.5g\t%.5g\t%.5g\t%.5g\t%.5g\t%.5g\t%.5g\t%.5g\t%.5g\t%.5g", key,
                                                                  tu, j, c, pc[best(pc, cp)], bo < 0 ? Double.NaN : pc[bo], (1 - c) * Kg14Params.R * Kg14Params.B * in,
                                                                  -(c + g.f()) * g.e() * g.l() * (total - inside), (1 - c1) * Kg14Params.R * Kg14Params.D * size[j] * f * pz[j],
                                                                  -Kg14Params.A * c1, -h * m3[0], -h * m3[1], -h * m3[2], in, open, fin)});
                    }
                }
                System.arraycopy(cs, 0, pc, 0, nc);
                for (int j = 0; j < nc; j++) pz[j] = kg.chunkGate(j, 0);
                System.arraycopy(lower, 0, px, 0, n); // LIST PARSE's layer 4 X, the first block of the lower state
                System.arraycopy(zx, 0, pZ, 0, n);
                acc.have = true;
                if (step == onset) {
                    acc.onsetLeader = leads(pc, best(pc, cp), inP, nc) ? 'P' : leads(pc, best(pc, cl), inL, nc) ? 'L' : 'N';
                }
                if (step >= horizon) {
                    for (int a = 0; a < nt; a++) cLend[a] = pc[cl[a]]; // the terminal state at +60
                    if (acc.takeL < 0 && leads(pc, best(pc, cl), inL, nc)) acc.takeL = step; // a lead first reached in the terminal state
                    // the sustained lead on the terminal state too, as ResonantListLatency counts it (its last state is the horizon's)
                    boolean lEnd = leads(pc, best(pc, cl), inL, nc);
                    sust60.at(step, lEnd);
                    sust50.at(step, lEnd);
                    throw new Horizon();
                }
            }
        };
        var split = new ResonantList.ReadBackSplit(p.learned());
        try {
            arm.probePerformed(field, p.rows(), p.draw().prefixes()[k], finalItem, 0, spu, split, HORIZON, t);
            throw new IllegalStateException("probe ended before the horizon: " + key);
        } catch (Horizon h) {
            // the horizon reached; the motor phase is not run
        }
        // the designated twin: the L twin highest at +60 (ties to the first); its own trajectory is reported, not the envelope
        int a = 0;
        for (int b = 1; b < nt; b++) if (cLend[b] > cLend[a]) a = b;
        var s = new StringBuilder(String.format(Locale.ROOT, "%d\t%d\tPASSED\t%s\t%c\t%d\t%.6g\t%.6g\t%.6g\t%.6g\t%d\t%d\t%d\t%.6f\t%.6f\t%.6f\t%.6f\t%.6f\t%.3f\t%s\t%s\t%s\t%b\t%s",
                                                seed, k, cond, acc.onsetLeader, acc.transitions, acc.fieldErr, acc.maskErr, acc.kgOwn, acc.maxRate, nt, cl[a], acc.switches,
                                                cL0[a], cLpulMax[a], cLmin[a], cLend[a], acc.cPpeak, acc.tPpeak, units(acc.lossP, onset, spu), units(acc.lossStrict, onset, spu),
                                                units(rise[a], onset, spu), rise[a] < 0, units(acc.takeL, onset, spu)));
        boolean recNA = acc.lossP < 0 || recUndef[a];
        s.append(String.format(Locale.ROOT, "\t%.6g\t%.6g\t%.6g\t%.6g", driveG[a], driveO[a], driveF[a], driveFO[a]));
        s.append(recNA ? "\tNA\tNA\tNA" : String.format(Locale.ROOT, "\t%.6g\t%.6g\t%.3f", driveGR[a], driveOR[a], (double) recSteps[a] / spu));
        for (int wi = 0; wi < WINDOWS.length; wi++) {
            for (int ti = 0; ti < TERMS.length; ti++) s.append(wi == 2 && recNA ? "\tNA" : String.format(Locale.ROOT, "\t%.6g", integ[a][wi][ti]));
        }
        s.append(rise[a] < 0 ? "\tNA" : String.format(Locale.ROOT, "\t%.6g", resid[a]));
        // every L twin's id and pulse drives, so G and NORB can be compared on the same twin
        var ids = new StringBuilder();
        var dg = new StringBuilder();
        var dop = new StringBuilder();
        for (int b = 0; b < nt; b++) {
            String sep = b == 0 ? "" : ",";
            ids.append(sep).append(cl[b]);
            dg.append(sep).append(String.format(Locale.ROOT, "%.6g", driveG[b]));
            dop.append(sep).append(String.format(Locale.ROOT, "%.6g", driveO[b]));
        }
        s.append('\t').append(ids).append('\t').append(dg).append('\t').append(dop);
        s.append(String.format(Locale.ROOT, "\t%.3f\t%d\t%.6f\t%s\t%s\t%.6f\t%s\t%s\t%c\t%s\t%s", (double) onset / spu, acc.preTransitions, cLpreMax[a],
                               units(tLpreMax[a], onset, spu), units(tLneg[a], onset, spu), acc.cPpreMax, units(acc.tPignite, onset, spu),
                               units(acc.tPlead, onset, spu), acc.leaderAt, units(sust60.start(), onset, spu),
                               acc.postAll == 0 ? "NA" : String.format(Locale.ROOT, "%.6f", (double) acc.postLead / acc.postAll)));
        s.append(String.format(Locale.ROOT, "\t%.6g\t%.6g", driveGPre[a], driveOPre[a]));
        // exact step offsets from onset, for comparisons the thousandth-unit times cannot make
        s.append('\t').append(ticks(sust50.start(), onset)).append('\t').append(ticks(tLneg[a], onset)).append('\t').append(ticks(acc.tPignite, onset));
        rows.add(new String[] {"S", s.toString()});
        return rows;
    }

    /** The printed m_J from c' of every chunk, split into P's twins, J itself and the rest: Σ_K g(c_K) |K| (1 + |K∩J|) / D_J, g eq 10's. */
    private static double[] masking(double[] mw, double dj, float[] c, boolean[] inP, int j, int nc) {
        double mP = 0, mJ = 0, mO = 0;
        for (int kc = 0; kc < nc; kc++) {
            double ck = Math.max(c[kc], 0), term = ck * ck / (ck * ck + (double) Kg14Params.G0 * Kg14Params.G0) * mw[kc] / dj;
            if (kc == j) mJ += term;
            else if (inP[kc]) mP += term;
            else mO += term;
        }
        return new double[] {mP, mJ, mO};
    }

    private static String ticks(long s, long onset) {
        return s < 0 ? "NA" : Long.toString(s - onset);
    }

    /**
     * The first lead held for {@code dwell} steps, as ResonantListLatency counts it: a run starting at state {@code start} qualifies once a state
     * {@code start + dwell} or later in the same run is seen, and states after {@code last} are not seen.
     */
    static final class Sustain {
        private final long dwell, last;
        private long run = -1, start = -1;

        Sustain(long dwell, long last) {
            this.dwell = dwell;
            this.last = last;
        }

        void at(long step, boolean lead) {
            if (step > last) return;
            if (lead) {
                if (run < 0) run = step;
                if (start < 0 && step - run >= dwell) start = run;
            } else run = -1;
        }

        long start() {
            return start;
        }
    }

    private static String units(long s, long onset, int spu) {
        return s < 0 ? "NA" : String.format(Locale.ROOT, "%.3f", (double) (s - onset) / spu);
    }

    private static boolean leads(float[] c, int b, boolean[] in, int nc) {
        if (!(c[b] > Kg14Params.THRESHOLD)) return false;
        for (int j = 0; j < nc; j++) if (!in[j] && !((double) c[b] - c[j] > ResonantListLatency.MARGIN)) return false;
        return true;
    }

    /** The leader class as ResonantListLatency classifies it: P, L, another chunk leading alone (O), or none (N). */
    private static char leader(float[] c, int bp, int bl, boolean[] inP, boolean[] inL, int nc, boolean lLeads) {
        if (leads(c, bp, inP, nc)) return 'P';
        if (lLeads) return 'L';
        int bo = -1;
        for (int j = 0; j < nc; j++) if (!inP[j] && !inL[j] && (bo < 0 || c[j] > c[bo])) bo = j;
        if (bo < 0 || !(c[bo] > Kg14Params.THRESHOLD)) return 'N';
        for (int j = 0; j < nc; j++) if (j != bo && !((double) c[bo] - c[j] > ResonantListLatency.MARGIN)) return 'N';
        return 'O';
    }

    private static int best(float[] c, int[] chunks) {
        int b = chunks[0];
        for (int j : chunks) if (c[j] > c[b]) b = j;
        return b;
    }
}
