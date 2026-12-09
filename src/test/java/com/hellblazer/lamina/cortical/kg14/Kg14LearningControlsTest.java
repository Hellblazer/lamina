// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.pathway.InstarLaw;
import com.hellblazer.lamina.cortical.pathway.Precision;
import com.hellblazer.lamina.cortical.pathway.SparseRows;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-099 Phase 1 Step 5 (lamina-fs7.9): controls (b), (c), (d) and (f) on seed 5 (the probe's field), driving the production
 * {@link Kg14Circuit} with {@link InstarLaw} (eq 12, printed all-items sum) through the Step 3 runner
 * ({@link Kg14LearningProtocol.Learner}). Every weight is the exact value {@code hi - lo}, never hi alone, except in control
 * (d), whose point is hi.
 *
 * <p>The references are the Phase 0 Step 1 probe's committed records, computed in double by an independent program
 * ({@code probe_eq12.py}): {@code probe_printed_2pass_seed5.json.gz} (2 passes: winners, W(0), W after each pass,
 * gamma of each trial's winner) and {@code probe_printed_trial0_seed5.json.gz} (every chunk's own list from W(0): T_j, gamma
 * of every chunk on every trial). This file does not generate a substitute for either.
 *
 * <p>Declared criteria (RDR-099 "Controls, which must all hold before any outcome is read"), thresholds not changed here:
 * <ul>
 *   <li>(b) first 2 passes at dt 2^-8 against the probe: equal winners on every trial, and for every multi-item chunk
 *       dW and 1 - d_j within 1e-3 relative.</li>
 *   <li>(c) dt 2^-9 over 2 passes against the dt 2^-8 run: the same winners, dW and 1 - d_j within 1e-2.</li>
 *   <li>(d) PLAIN_FP32 over 1 pass: no hi moves; COMPENSATED over the same pass moves.</li>
 *   <li>(f) for every multi-item chunk, 1 - d_j after its first own trial equals 1 - exp(-gamma_j), gamma_j from the
 *       probe, within 1e-3. Taken as one trial per chunk from W(0), and again on that trial's own increment in the
 *       sequential run, so that the cross-learning of earlier sibling trials does not enter (Phase 0 critique).</li>
 * </ul>
 *
 * <p>Relative means, per chunk: for dW, {@code ||a - b||_2 / ||b||_2} over the chunk's taps with b the reference; for
 * 1 - d_j, {@code |a - b| / |b|}. d_j = {@code ||W - T_j|| / ||W(start) - T_j||} over the chunk's taps, T_j the item
 * activities of its own trial normalised over the chunk's items (eq 13). T_j is the probe's in (b), (d) and (f), and the run's
 * own in (c) (x at the end of the chunk's own trial in pass 1, as the probe reads it).
 *
 * <p>Each control is also run against a deliberately wrong input (a law 1% fast, a wrong winner, a rate 7 times too fast, a
 * weight that moved, a plain run in place of a compensated one) and must reject it; source-level mutations are recorded in
 * the README. The numbers go to {@code -Drdr099.controls.out} (default {@code target/controls_seed5.out}).
 */
class Kg14LearningControlsTest {

    static final long SEED = 5;
    static final int ITEMS = 5;
    static final double DT8 = 1.0 / 256; // KG14's step, 2^-8
    static final double DT9 = 1.0 / 512;
    static final double TOL_B = 1e-3; // RDR-099 control (b)
    static final double TOL_C = 1e-2; // RDR-099 control (c)
    static final double TOL_F = 1e-3; // RDR-099 control (f)
    static final Path RECORDS = Path.of("docs/masking-field/rdr-099");
    static final Path OUT = Path.of(System.getProperty("rdr099.controls.out", "target/controls_seed5.out"));

    static final Map<String, String> REPORT = new TreeMap<>();

    static void report(String key, String line) {
        synchronized (REPORT) {
            REPORT.put(key, line);
        }
    }

    @AfterAll
    static void writeReport() throws IOException {
        StringBuilder b = new StringBuilder("RDR-099 Phase 1 Step 5 (lamina-fs7.9): controls (b), (c), (d), (f) on seed 5, 5 items, "
                                            + "205 chunks, the printed all-items sum, exact weights hi - lo\n");
        synchronized (REPORT) {
            REPORT.values().forEach(l -> b.append(l).append('\n'));
        }
        if (OUT.getParent() != null) {
            Files.createDirectories(OUT.getParent());
        }
        Files.writeString(OUT, b.toString());
    }

    // ------------------------------------------------------------------------------------------ the field and the probe

    /**
     * Seed 5 is the probe's: {@code Kg14Fixture.field} builds the field from the r vectors the probe's numpy generator drew
     * ({@code r-vectors.txt}). {@code Kg14Description.seeded} draws from java.util.Random and is a different field, so
     * the probe's records could not be compared against it ({@link #theProductionStartIsTheProbesStart}).
     */
    static Kg14Description field() { return Kg14Fixture.field((int) SEED, ITEMS); }

    /** Where chunk j's taps sit: {@code start[j] .. start[j+1]} in the law's order, item columns ascending. */
    record Layout(int chunks, int[] start, int[] column) {
        static Layout of(SparseRows rows) { return new Layout(rows.rows(), rows.start(), rows.column()); }

        int size(int j) { return start[j + 1] - start[j]; }

        double[] slice(double[] w, int j) { return Arrays.copyOfRange(w, start[j], start[j + 1]); }

        /** The chunk's entries of a dense per-item row, in tap order. */
        double[] dense(double[] row, int j) {
            double[] v = new double[size(j)];
            for (int p = start[j]; p < start[j + 1]; p++) {
                v[p - start[j]] = row[column[p]];
            }
            return v;
        }
    }

    /** The probe records of Phase 0 Step 1 on seed 5 (printed sum): the references of (b) and (f). */
    static final class Probe {
        final int[] win; // 410 trials, -1 for none
        final double[] gammaWin; // gate integral of each trial's winner, sequential
        final double[][] w0, w2, t; // [chunk][item]
        final double[][] gamma0; // [chunk][trial]: chunk's gate integral on trial's list, from W(0)
        final double dt;

        Probe() throws IOException {
            Map<String, Object> two = ProbeJson.object(ProbeJson.readGz(RECORDS.resolve("probe_printed_2pass_seed5.json.gz")));
            Map<String, Object> zero = ProbeJson.object(ProbeJson.readGz(RECORDS.resolve("probe_printed_trial0_seed5.json.gz")));
            assertEquals(5.0, (Double) two.get("seed"));
            assertEquals(2.0, (Double) two.get("passes"));
            assertEquals("all", two.get("sum_over"), "the probe record is the printed-sum reading");
            win = ProbeJson.ints(two.get("win"));
            gammaWin = ProbeJson.doubles(two.get("gamma_win"));
            w0 = ProbeJson.matrix(two.get("W0"));
            w2 = ProbeJson.matrix(ProbeJson.list(two.get("W_after_pass")).get(1));
            t = ProbeJson.matrix(zero.get("T"));
            gamma0 = ProbeJson.matrix(zero.get("gamma"));
            dt = (Double) two.get("dt");
            assertEquals(DT8, dt);
            assertEquals("all", zero.get("sum_over"));
        }
    }

    private static volatile Probe probeCache;

    static Probe probe() {
        Probe p = probeCache;
        if (p == null) {
            synchronized (Kg14LearningControlsTest.class) {
                if (probeCache == null) {
                    try {
                        probeCache = new Probe();
                    } catch (IOException e) {
                        throw new IllegalStateException(e);
                    }
                }
                p = probeCache;
            }
        }
        return p;
    }

    // ------------------------------------------------------------------------------------------ the runs

    /**
     * What a run of {@code passes} passes leaves, in the exact weights hi - lo unless named hi.
     *
     * @param winner   per trial, the trial's winner chunk or -1
     * @param start    exact weights before trial 1
     * @param pass1    exact weights after pass 1
     * @param end      exact weights after the last pass
     * @param startHi  hi before trial 1
     * @param endHi    hi after the last pass
     * @param xEnd     per chunk, x over every item at the end of that chunk's own trial in pass 1
     * @param before   per chunk, the chunk's taps just before its own trial in pass 1
     * @param after    per chunk, the chunk's taps just after it
     * @param gamma    per chunk, gamma_j of the chunk's own list on its own trial in pass 1
     */
    record Run(double dt, Layout layout, int passes, int[] winner, double[] start, double[] pass1, double[] end,
               float[] startHi, float[] endHi, double[][] xEnd, double[][] before, double[][] after, double[] gamma) {
        Run withEnd(double[] e) {
            return new Run(dt, layout, passes, winner, start, pass1, e, startHi, endHi, xEnd, before, after, gamma);
        }

        Run withWinner(int[] w) {
            return new Run(dt, layout, passes, w, start, pass1, end, startHi, endHi, xEnd, before, after, gamma);
        }

        Run withEndHi(float[] h) {
            return new Run(dt, layout, passes, winner, start, pass1, end, startHi, h, xEnd, before, after, gamma);
        }
    }

    /** Copies x of every item at each step; the last copy is x at the end of the trial. */
    static final class LastX implements Kg14LearningProtocol.Observer {
        final double[] x = new double[ITEMS];

        @Override
        public void after(int step, Kg14Circuit c) {
            for (int i = 0; i < ITEMS; i++) {
                x[i] = c.x(i, 0);
            }
        }
    }

    static Run drive(Precision precision, double dt, int passes) {
        var learner = new Kg14LearningProtocol.Learner(field(), precision, dt);
        Layout layout = Layout.of(learner.circuit().law().weights());
        int chunks = layout.chunks();
        float[] hi = learner.circuit().law().weights().value();
        float[] startHi = hi.clone();
        double[] start = learner.exactWeights();
        double[] pass1 = null;
        int[] winner = new int[passes * chunks];
        double[][] xEnd = new double[chunks][];
        double[][] before = new double[chunks][], after = new double[chunks][];
        double[] gamma = new double[chunks];
        var last = new LastX();
        for (int k = 1; k <= passes * chunks; k++) {
            int j = (k - 1) % chunks;
            boolean own1 = k <= chunks;
            if (own1) {
                before[j] = layout.slice(learner.exactWeights(), j);
            }
            var trial = own1 ? learner.present(k, last) : learner.present(k);
            winner[k - 1] = trial.winner();
            if (own1) {
                after[j] = layout.slice(learner.exactWeights(), j);
                xEnd[j] = last.x.clone();
                gamma[j] = trial.gamma()[j];
            }
            if (k == chunks) {
                pass1 = learner.exactWeights();
            }
        }
        return new Run(dt, layout, passes, winner, start, pass1, learner.exactWeights(), startHi, hi.clone(), xEnd, before,
                       after, gamma);
    }

    private static final Map<String, Run> RUNS = new java.util.HashMap<>();

    static Run run(Precision precision, double dt, int passes) {
        String key = precision + "/" + dt + "/" + passes;
        synchronized (RUNS) {
            Run r = RUNS.get(key);
            if (r == null) {
                r = drive(precision, dt, passes);
                RUNS.put(key, r);
            }
            return r;
        }
    }

    // ------------------------------------------------------------------------------------------ the measures

    static double norm(double[] a, double[] b) {
        double s = 0;
        for (int i = 0; i < a.length; i++) {
            double d = a[i] - (b == null ? 0 : b[i]);
            s += d * d;
        }
        return Math.sqrt(s);
    }

    /** 1 - d_j for a chunk's taps: d = ||w - T|| / ||w0 - T||. */
    static double oneMinusD(double[] w0, double[] w, double[] t) { return 1 - norm(w, t) / norm(w0, t); }

    /** The worst of a per-chunk quantity over the multi-item chunks, and the chunk it was at. */
    record Worst(double value, int chunk) {
        Worst max(double v, int j) { return v > value ? new Worst(v, j) : this; }

        static Worst none() { return new Worst(0, -1); }

        @Override
        public String toString() { return String.format("%.3e at chunk %d", value, chunk); }
    }

    static int multiItemChunks(Layout l) {
        int n = 0;
        for (int j = 0; j < l.chunks(); j++) {
            if (l.size(j) > 1) n++;
        }
        return n;
    }

    /** The trials whose winner differs between two runs or from the trial's own chunk. */
    static int winnerMismatches(int[] a, int[] b) {
        assertEquals(a.length, b.length);
        int n = 0;
        for (int k = 0; k < a.length; k++) {
            if (a[k] != b[k]) n++;
        }
        return n;
    }

    /** (b) and (c) share this: dW and 1 - d_j of {@code run} against a reference over the multi-item chunks. */
    record Compare(int mismatches, Worst dW, Worst oneMinusD, int multi) {
        boolean within(double tol) { return mismatches == 0 && dW.value() <= tol && oneMinusD.value() <= tol; }
    }

    /**
     * @param refStart reference weights at the start, per tap in layout order
     * @param refEnd   reference weights after the span
     * @param refT     reference target per chunk, over the chunk's taps
     * @param runT     the run's target per chunk, over the chunk's taps
     */
    static Compare compare(Run run, int[] refWinner, double[] refStart, double[] refEnd, double[][] refT, double[][] runT) {
        Layout l = run.layout();
        Worst dw = Worst.none(), od = Worst.none();
        for (int j = 0; j < l.chunks(); j++) {
            if (l.size(j) < 2) continue;
            double[] a0 = l.slice(run.start(), j), a1 = l.slice(run.end(), j);
            double[] b0 = l.slice(refStart, j), b1 = l.slice(refEnd, j);
            double[] da = new double[a0.length], db = new double[a0.length];
            for (int p = 0; p < da.length; p++) {
                da[p] = a1[p] - a0[p];
                db[p] = b1[p] - b0[p];
            }
            dw = dw.max(norm(da, db) / norm(db, null), j);
            double ra = oneMinusD(a0, a1, runT[j]), rb = oneMinusD(b0, b1, refT[j]);
            od = od.max(Math.abs(ra - rb) / Math.abs(rb), j);
        }
        return new Compare(winnerMismatches(run.winner(), refWinner), dw, od, multiItemChunks(l));
    }

    /** A dense [chunk][item] matrix as per-tap values in the layout's order. */
    static double[] toTaps(Layout l, double[][] dense) {
        double[] v = new double[l.start()[l.chunks()]];
        for (int j = 0; j < l.chunks(); j++) {
            double[] row = l.dense(dense[j], j);
            System.arraycopy(row, 0, v, l.start()[j], row.length);
        }
        return v;
    }

    /** T_j over the chunk's taps from the probe's dense T. */
    static double[][] probeT(Layout l, Probe pr) {
        double[][] t = new double[l.chunks()][];
        for (int j = 0; j < l.chunks(); j++) {
            t[j] = l.dense(pr.t[j], j);
        }
        return t;
    }

    /** T_j from a run's own x at the end of the chunk's own trial: x_i over the chunk's items, normalised (eq 13). */
    static double[][] runT(Run r) {
        Layout l = r.layout();
        double[][] t = new double[l.chunks()][];
        for (int j = 0; j < l.chunks(); j++) {
            double[] x = l.dense(r.xEnd()[j], j);
            double sum = Arrays.stream(x).sum();
            t[j] = Arrays.stream(x).map(v -> v / sum).toArray();
        }
        return t;
    }

    // ------------------------------------------------------------------------------------------ the field is the probe's

    /** The production field at W(0) is the probe's, so a control cannot pass or fail on a different field. */
    @Test
    void theProductionStartIsTheProbesStart() {
        Probe pr = probe();
        Run r = run(Precision.COMPENSATED, DT8, 2);
        double worst = 0;
        double[] ref = toTaps(r.layout(), pr.w0);
        for (int p = 0; p < ref.length; p++) {
            worst = Math.max(worst, Math.abs(r.start()[p] - ref[p]));
        }
        assertEquals(205, r.layout().chunks());
        assertEquals(200, multiItemChunks(r.layout()));
        // the production start is the float nearest the double the probe holds: half an ulp of a number below 1 is 3e-8
        assertTrue(worst < 3.1e-8, "production W(0) against the probe's: " + worst);
        report("01 start", String.format("start: production W(0) equals the probe's to %.2e absolute (float nearest the double; bound 3.1e-8)", worst));
    }

    // ------------------------------------------------------------------------------------------ (b)

    /**
     * Control (b): the first 2 passes at dt 2^-8 against the double probe with eq 12. Winners equal on every one of 410
     * trials; dW and 1 - d_j within 1e-3 relative on every multi-item chunk (200).
     */
    @Test
    void controlB_twoPassesAgreeWithTheDoubleProbe() {
        Probe pr = probe();
        Run r = run(Precision.COMPENSATED, DT8, 2);
        Compare c = compareB(r, pr);
        report("10 control (b)", String.format("control (b), 2 passes at dt 2^-8 against the double probe, criterion: equal winners on 410 trials, dW and "
            + "1 - d_j within 1e-3 relative on %d multi-item chunks. winner mismatches %d; worst dW %s; worst 1 - d_j %s. %s",
            c.multi(), c.mismatches(), c.dW(), c.oneMinusD(), c.within(TOL_B) ? "HOLDS" : "FAILS"));
        assertEquals(410, r.winner().length);
        assertEquals(0, c.mismatches(), "winners differ from the probe's on some trial");
        assertEquals(200, c.multi());
        assertTrue(c.dW().value() <= TOL_B, "dW against the probe: " + c.dW());
        assertTrue(c.oneMinusD().value() <= TOL_B, "1 - d_j against the probe: " + c.oneMinusD());
    }

    static Compare compareB(Run r, Probe pr) {
        Layout l = r.layout();
        return compare(r, pr.win, toTaps(l, pr.w0), toTaps(l, pr.w2), probeT(l, pr), probeT(l, pr));
    }

    /** Control (b) can fail: a law 1% fast, a trial with another winner, and a probe record of another field each fail it. */
    @Test
    void controlB_rejectsAFastLawAndAWrongWinner() {
        Probe pr = probe();
        Run r = run(Precision.COMPENSATED, DT8, 2);
        assertTrue(compareB(r, pr).within(TOL_B), "the unmutated run holds, so a rejection below is the mutation's");
        double[] fast = r.end().clone();
        for (int p = 0; p < fast.length; p++) {
            fast[p] = r.start()[p] + 1.01 * (r.end()[p] - r.start()[p]); // a rate 1% too fast
        }
        Compare cf = compareB(r.withEnd(fast), pr);
        assertTrue(!cf.within(TOL_B) && cf.dW().value() > TOL_B && cf.oneMinusD().value() > TOL_B, "a 1% fast law passes (b): " + cf);
        int[] w = r.winner().clone();
        w[137] = (w[137] + 1) % 205;
        Compare cw = compareB(r.withWinner(w), pr);
        assertEquals(1, cw.mismatches());
        assertTrue(!cw.within(TOL_B));
        report("11 control (b) mutation", String.format("control (b) rejects a 1%% fast law (dW %s, 1 - d_j %s) and one changed winner (1 mismatch)",
                                                        cf.dW(), cf.oneMinusD()));
    }

    // ------------------------------------------------------------------------------------------ (c)

    /**
     * Control (c): halving the step to dt 2^-9 over 2 passes gives the same winners, and dW and 1 - d_j within 1e-2
     * relative of the dt 2^-8 run.
     */
    @Test
    void controlC_halvingTheStepChangesNothingBeyondEulerError() {
        Run a = run(Precision.COMPENSATED, DT8, 2);
        Run h = run(Precision.COMPENSATED, DT9, 2);
        Compare c = compareC(h, a);
        report("20 control (c)", String.format("control (c), dt 2^-9 against dt 2^-8 over 2 passes, criterion: the same winners, dW and 1 - d_j within 1e-2 "
            + "relative on %d multi-item chunks. winner mismatches %d; worst dW %s; worst 1 - d_j %s. %s",
            c.multi(), c.mismatches(), c.dW(), c.oneMinusD(), c.within(TOL_C) ? "HOLDS" : "FAILS"));
        assertEquals(0, c.mismatches(), "winners differ between dt 2^-9 and dt 2^-8");
        assertTrue(c.dW().value() <= TOL_C, "dW, dt 2^-9 against 2^-8: " + c.dW());
        assertTrue(c.oneMinusD().value() <= TOL_C, "1 - d_j, dt 2^-9 against 2^-8: " + c.oneMinusD());
        assertTrue(c.dW().value() > 0, "the two steps are different runs, not one run read twice");
    }

    static Compare compareC(Run half, Run full) {
        return compare(half, full.winner(), full.start(), full.end(), runT(full), runT(half));
    }

    /** Control (c) can fail: a law that ignores the step (twice too fast at dt 2^-9) or a changed winner fails it. */
    @Test
    void controlC_rejectsALawThatIgnoresTheStep() {
        Run a = run(Precision.COMPENSATED, DT8, 2);
        Run h = run(Precision.COMPENSATED, DT9, 2);
        assertTrue(compareC(h, a).within(TOL_C));
        double[] fast = h.end().clone();
        for (int p = 0; p < fast.length; p++) {
            fast[p] = h.start()[p] + 2.0 * (h.end()[p] - h.start()[p]);
        }
        Compare cf = compareC(h.withEnd(fast), a);
        assertTrue(!cf.within(TOL_C), "a law twice too fast at dt 2^-9 passes (c): " + cf);
        int[] w = h.winner().clone();
        w[0] = 1;
        assertTrue(!compareC(h.withWinner(w), a).within(TOL_C));
        // a 2% error in the dt 2^-9 run is also caught: (c) catches step-dependent error, while (b) and (f) hold the rate
        double[] pct = h.end().clone();
        for (int p = 0; p < pct.length; p++) {
            pct[p] = h.start()[p] + 1.02 * (h.end()[p] - h.start()[p]);
        }
        Compare c2 = compareC(h.withEnd(pct), a);
        assertTrue(!c2.within(TOL_C), "a 2% rate error passes (c): " + c2);
        report("21 control (c) mutation", String.format("control (c) rejects a law twice too fast at dt 2^-9 (dW %s) and a 2%% rate error (dW %s)",
                                                        cf.dW(), c2.dW()));
    }

    // ------------------------------------------------------------------------------------------ (d)

    /** What control (d) reads: taps whose hi moved in a plain run, taps of multi-item chunks that did not move in a compensated one. */
    record Plain(int movedHi, int taps, int movedExact, int compensatedStill, int compensatedMulti) {
        boolean holds() { return movedHi == 0 && compensatedStill == 0 && compensatedMulti > 0 && movedExact > 0; }
    }

    static Plain plain(Run plainRun, Run compensated) {
        int moved = 0;
        for (int p = 0; p < plainRun.startHi().length; p++) {
            if (Float.floatToRawIntBits(plainRun.startHi()[p]) != Float.floatToRawIntBits(plainRun.endHi()[p])) moved++;
        }
        Layout l = compensated.layout();
        int exactMoved = 0, still = 0, multi = 0;
        for (int p = 0; p < compensated.start().length; p++) {
            if (compensated.pass1()[p] != compensated.start()[p]) exactMoved++;
        }
        for (int j = 0; j < l.chunks(); j++) {
            if (l.size(j) < 2) continue;
            multi++;
            double[] a = l.slice(compensated.start(), j), b = l.slice(compensated.pass1(), j);
            if (norm(a, b) == 0) still++;
        }
        return new Plain(moved, plainRun.startHi().length, exactMoved, still, multi);
    }

    /**
     * Control (d): a plain FP32 weight run over 1 pass moves no weight (every hi bit-equal to its start), and the
     * compensated run over the same pass moves every multi-item chunk, so the plain run's stillness is the dropped increments
     * and not a trial that learned nothing.
     */
    @Test
    void controlD_plainFp32DropsEveryIncrementCompensatedKeepsThem() {
        Run plainRun = run(Precision.PLAIN_FP32, DT8, 1);
        Run comp = run(Precision.COMPENSATED, DT8, 2);
        Plain p = plain(plainRun, comp);
        report("30 control (d)", String.format("control (d), plain FP32 over 1 pass at dt 2^-8, criterion: no hi moves; compensated moves in the same pass. "
            + "plain: %d of %d hi differ from the start (raw bits); compensated, pass 1: %d taps moved, %d of %d multi-item chunks did not move. %s",
            p.movedHi(), p.taps(), p.movedExact(), p.compensatedStill(), p.compensatedMulti(), p.holds() ? "HOLDS" : "FAILS"));
        assertEquals(705, p.taps());
        assertEquals(0, p.movedHi(), "a plain FP32 weight moved");
        assertEquals(0, p.compensatedStill(), "a multi-item chunk did not move under COMPENSATED in pass 1");
        assertEquals(200, p.compensatedMulti());
        assertTrue(p.movedExact() > 0);
        assertArrayEquals(comp.startHi(), plainRun.startHi(), "both modes start from the same weights");
        // the plain run's lo stayed 0: its exact value is hi
        assertTrue(plainRun.winner().length == 205);
    }

    /** Control (d) can fail: one hi moved by one ulp, or a compensated run that did not move, fails it. */
    @Test
    void controlD_rejectsAMovedWeightAndAStillCompensatedRun() {
        Run plainRun = run(Precision.PLAIN_FP32, DT8, 1);
        Run comp = run(Precision.COMPENSATED, DT8, 2);
        assertTrue(plain(plainRun, comp).holds());
        float[] h = plainRun.endHi().clone();
        h[300] = Math.nextUp(h[300]);
        Plain moved = plain(plainRun.withEndHi(h), comp);
        assertEquals(1, moved.movedHi());
        assertTrue(!moved.holds());
        Run still = new Run(comp.dt(), comp.layout(), comp.passes(), comp.winner(), comp.start(), comp.start(), comp.end(),
                            comp.startHi(), comp.endHi(), comp.xEnd(), comp.before(), comp.after(), comp.gamma());
        Plain vacuous = plain(plainRun, still);
        assertEquals(200, vacuous.compensatedStill());
        assertTrue(!vacuous.holds());
        report("31 control (d) mutation", "control (d) rejects one hi moved by one ulp (1 of 705 moved) and a compensated run that did not move (200 of 200 still)");
    }

    // ------------------------------------------------------------------------------------------ (f)

    /** The 1 - d_j of one trial against 1 - exp(-gamma_j), per multi-item chunk. */
    record Rate(Worst worst, int checked, double smallest, double largest) {
        boolean holds() { return checked == 200 && worst.value() <= TOL_F; }
    }

    static Rate rate(Layout l, double[][] before, double[][] after, double[][] t, double[] gamma, double scale) {
        Worst worst = Worst.none();
        int n = 0;
        double lo = Double.MAX_VALUE, hi = 0;
        for (int j = 0; j < l.chunks(); j++) {
            if (l.size(j) < 2) continue;
            double got = oneMinusD(before[j], after[j], t[j]);
            double want = -Math.expm1(-scale * gamma[j]);
            worst = worst.max(Math.abs(got - want) / want, j);
            lo = Math.min(lo, want);
            hi = Math.max(hi, want);
            n++;
        }
        return new Rate(worst, n, lo, hi);
    }

    /** gamma_j of chunk j's own list, from W(0), the probe's record. */
    static double[] probeGamma(Probe pr, int chunks) {
        double[] g = new double[chunks];
        for (int j = 0; j < chunks; j++) {
            g[j] = pr.gamma0[j][j];
        }
        return g;
    }

    /**
     * Control (f), as the Phase 0 critique defines it: one trial per chunk from W(0). Every chunk's own list is presented
     * once to a fresh learner (W(0), nothing learned before it), and 1 - d_j after that trial must equal 1 - exp(-gamma_j)
     * within 1e-3 relative on all 200 multi-item chunks, with gamma_j from the probe's record (computed in double by a
     * different program), T_j the probe's.
     */
    @Test
    void controlF_oneTrialPerChunkFromW0() {
        Probe pr = probe();
        Kg14Description d = field();
        Layout l = Layout.of(new Kg14LearningProtocol.Learner(d, Precision.COMPENSATED, DT8).circuit().law().weights());
        int chunks = l.chunks();
        double[][] before = new double[chunks][], after = new double[chunks][];
        double[] own = new double[chunks];
        int ownWins = 0;
        for (int j = 0; j < chunks; j++) {
            var learner = new Kg14LearningProtocol.Learner(d, Precision.COMPENSATED, DT8);
            before[j] = l.slice(learner.exactWeights(), j);
            var trial = learner.present(j + 1);
            after[j] = l.slice(learner.exactWeights(), j);
            own[j] = trial.gamma()[j];
            if (trial.winner() == j) ownWins++;
        }
        double[][] t = probeT(l, pr);
        double[] gamma = probeGamma(pr, chunks);
        Rate r = rate(l, before, after, t, gamma, 1.0);
        double gammaWorst = 0;
        for (int j = 0; j < chunks; j++) {
            if (l.size(j) > 1) gammaWorst = Math.max(gammaWorst, Math.abs(own[j] - gamma[j]) / gamma[j]);
        }
        report("40 control (f)", String.format("control (f), one trial per chunk from W(0), criterion: 1 - d_j equals 1 - exp(-gamma_j) within 1e-3 relative on "
            + "%d multi-item chunks, gamma_j from the probe (W(0), double). own wins %d of 205; worst %s; 1 - exp(-gamma_j) ranges %.3e to %.3e; the kit's "
            + "own gate integral against the probe's, worst %.2e relative. %s",
            r.checked(), ownWins, r.worst(), r.smallest(), r.largest(), gammaWorst, r.holds() ? "HOLDS" : "FAILS"));
        assertEquals(205, ownWins, "each chunk's own list is won by its own chunk");
        assertEquals(200, r.checked());
        assertTrue(r.worst().value() <= TOL_F, "1 - d_j against 1 - exp(-gamma_j): " + r.worst());
        assertTrue(r.smallest() > 1e-6, "the rate is a movement, not noise: " + r.smallest());
    }

    /**
     * Control (f) on the sequential run's own increment: the exact weights just before and just after each chunk's own first
     * trial (pass 1), so the 0.26% to 0.68% that earlier sibling trials moved the chunk does not enter, against the probe's
     * gamma_j of that same sequential trial.
     */
    @Test
    void controlF_ownIncrementInTheSequentialRun() {
        Probe pr = probe();
        Run r = run(Precision.COMPENSATED, DT8, 2);
        Layout l = r.layout();
        double[] gamma = Arrays.copyOf(pr.gammaWin, l.chunks()); // trial k of pass 1 presents chunk k - 1, and its own chunk wins
        Rate rate = rate(l, r.before(), r.after(), probeT(l, pr), gamma, 1.0);
        report("41 control (f), sequential", String.format("control (f), the chunk's own increment in the sequential run (pass 1), same criterion, gamma_j of that trial from the "
            + "probe's 2-pass record: worst %s on %d chunks. %s", rate.worst(), rate.checked(), rate.holds() ? "HOLDS" : "FAILS"));
        assertTrue(rate.worst().value() <= TOL_F, "own increment against the probe: " + rate.worst());
        assertEquals(200, rate.checked());
    }

    /** Control (f) can fail: a law 7 times too fast or 1000 times too slow, as the RDR says, and a rate off by 1%. */
    @Test
    void controlF_rejectsAWrongRate() {
        Probe pr = probe();
        Run r = run(Precision.COMPENSATED, DT8, 2);
        Layout l = r.layout();
        double[] gamma = Arrays.copyOf(pr.gammaWin, l.chunks());
        double[][] t = probeT(l, pr);
        assertTrue(rate(l, r.before(), r.after(), t, gamma, 1.0).holds());
        // the reference with gamma 7 times too small is a measured law 7 times too fast; 1000 times too large, 1000 too slow
        Rate fast = rate(l, r.before(), r.after(), t, gamma, 1.0 / 7);
        Rate slow = rate(l, r.before(), r.after(), t, gamma, 1000.0);
        Rate off = rate(l, r.before(), r.after(), t, gamma, 1.01);
        assertTrue(!fast.holds(), "a law 7 times too fast passes (f): " + fast.worst());
        assertTrue(!slow.holds(), "a law 1000 times too slow passes (f): " + slow.worst());
        assertTrue(!off.holds(), "a rate 1% off passes (f): " + off.worst());
        report("42 control (f) mutation", String.format("control (f) rejects a law 7 times too fast (worst %s), 1000 times too slow (%s) and 1%% off (%s)",
                                                        fast.worst(), slow.worst(), off.worst()));
    }
}
