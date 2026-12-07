// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartGateScore.Sample;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The pass rule of RDR-096 ("Pass rule (decided before any candidate is scored)"), as pure functions over arrays
 * (ART-7l1h.2). It runs no model and reads no result file; the callers hand it curves and envelopes. The only I/O is
 * {@link #load}, which reuses {@link LaminartGateScore} to read a digitized figure, with the seal asserted first.
 *
 * <p>Conventions. A model curve is an array indexed by cell - 1 (the digitized files are 1-based, the rasters and
 * readouts 0-based; every conversion is here and explicit). A paper curve is the same shape with NaN for a cell that
 * was not digitized. Margins are the smaller of the inequalities a criterion states, positive when it holds.
 *
 * <p>Decisions this class takes where the RDR is silent are marked "ledger" and are recorded, with their date, in
 * docs/laminart/rdr-096/ledger.md.
 */
final class Rdr096PassRule {

    private Rdr096PassRule() {}

    /** RDR "A sample whose envelope is wider than 0.05 is uninformative". */
    static final double UNINFORMATIVE_WIDTH = .05;
    /** Amount: a figure passes at 80% of its compared samples (compared as integers: passed * 5 >= compared * 4). */
    static final int PASS_FRACTION_NUM = 4, PASS_FRACTION_DEN = 5;
    /** A held-out figure with more than 20% uninformative samples is capped (uninformative * 5 > considered). */
    static final int CAP_DEN = 5;
    /** Power control: eight kernel draws, fewer than 6 passing is underpowered. */
    static final int DRAWS = 8, MIN_POWERED = 6;
    /** The calibration set cannot gate when fewer than this many figures keep their value samples. */
    static final int MIN_FIGURES_WITH_VALUES = 2;
    /** Gap measures: a move is a change above this. */
    static final double MOVE = .01;
    /** Ledger, item 3: a held-out figure needs this many compared samples to have an amount criterion. */
    static final int MIN_COMPARED_HELD_OUT = 3;
    /** Ledger, item 1: the reading the shape criteria are decided at (the reading in force, as the fit and Gap 2). */
    static final Bin VERDICT_READING = Bin.CENTRE;

    // ---------------------------------------------------------------- regions (Step 2)

    /**
     * Regions of Figs 4 and 5, as 1-based cells, from the stimulus raster. {@code firstThird} and {@code lastThird}
     * are the first and last ceil(span / 3) cells of the span (13 of Fig 4's 38); {@code segments} are the maximal
     * runs of columns with input; {@code gaps} the columns without input inside the span; {@code pastEnd} the
     * columns after the span to the lattice edge.
     */
    record Regions(int first, int last, int[] firstThird, int[] lastThird, List<int[]> segments, int[] gaps,
                   int[] pastEnd) {}

    /** The line's rows: {@link LaminartReadout#FIG45_ROW} and the next. */
    static Regions regions(LaminartStimuli.Input in) {
        int cols = in.cols();
        boolean[] on = new boolean[cols];
        for (int c = 0; c < cols; c++) {
            for (int r = LaminartReadout.FIG45_ROW; r <= LaminartReadout.FIG45_ROW + 1; r++) {
                if (in.image()[r * cols + c] > 0) on[c] = true;
            }
        }
        int first = -1, last = -1;
        for (int c = 0; c < cols; c++) {
            if (on[c]) {
                if (first < 0) first = c;
                last = c;
            }
        }
        if (first < 0) throw new IllegalArgumentException("no input in rows 5 and 6");
        int span = last - first + 1, third = (span + 2) / 3;
        List<int[]> segments = new ArrayList<>();
        List<Integer> gaps = new ArrayList<>();
        int start = -1;
        for (int c = first; c <= last + 1; c++) {
            boolean in1 = c <= last && on[c];
            if (in1 && start < 0) start = c;
            if (!in1 && start >= 0) {
                segments.add(cellRange(start, c - 1));
                start = -1;
            }
            if (!in1 && c <= last) gaps.add(c + 1);
        }
        return new Regions(first + 1, last + 1, cellRange(first, first + third - 1), cellRange(last - third + 1, last),
                           segments, gaps.stream().mapToInt(Integer::intValue).toArray(),
                           cellRange(last + 1, cols - 1));
    }

    /** 1-based cells for the 0-based columns from..to inclusive. */
    private static int[] cellRange(int from, int to) {
        int[] r = new int[Math.max(0, to - from + 1)];
        for (int i = 0; i < r.length; i++) r[i] = from + i + 1;
        return r;
    }

    // ---------------------------------------------------------------- shape criteria G1 to G5 (Step 3)

    /** One shape criterion's result: its margin (the smaller inequality, positive when it holds) and whether it passes. */
    record Check(String id, boolean pass, double margin) {}

    static Check check(String id, double margin) { return new Check(id, margin > 0, margin); }

    /** Mean over 1-based cells of a model curve. Fails closed: NaN when any cell in the region is NaN or no cell is. */
    static double mean(double[] curve, int[] cells) {
        double sum = 0;
        for (int cell : cells) sum += curve[cell - 1]; // NaN propagates
        return cells.length == 0 ? Double.NaN : sum / cells.length;
    }

    /**
     * Mean over 1-based cells of a digitized (paper) curve, skipping cells that were not digitized (NaN, as Fig 4c cell
     * 18); NaN when none remain. Only paper curves may skip: a NaN in a model curve is a failed run, not a gap.
     */
    static double meanDigitized(double[] curve, int[] cells) {
        double sum = 0;
        int n = 0;
        for (int cell : cells) {
            double v = curve[cell - 1];
            if (!Double.isNaN(v)) {
                sum += v;
                n++;
            }
        }
        return n == 0 ? Double.NaN : sum / n;
    }

    /** The mean a criterion takes over a region: strict for a model curve, skipping for a paper curve. */
    private interface Mean { double of(double[] curve, int[] cells); }

    private static double min(double a, double b) { return Double.isNaN(a) || Double.isNaN(b) ? Double.NaN : Math.min(a, b); }

    /** G1 (Fig 1b): with flankers above without, at cells 17 and 18. */
    static Check g1(double[] with, double[] without) {
        return check("G1", min(with[16] - without[16], with[17] - without[17]));
    }

    /** G2 (Fig 1c, calibration only): with flankers below without, at cells 17 and 18. */
    static Check g2(double[] with, double[] without) {
        return check("G2", min(without[16] - with[16], without[17] - with[17]));
    }

    /** G3 (Fig 3e): iso below cross below alone. */
    static Check g3(double alone, double iso, double cross) { return check("G3", min(cross - iso, alone - cross)); }

    /** G4(a) (Fig 4c): the mean over the first third exceeds the mean over the last third. */
    static Check g4a(double[] curve, Regions r) { return g4a(curve, r, Rdr096PassRule::mean); }

    /** G4(a) on a digitized curve: cells that were not digitized are skipped. */
    static Check g4aPaper(double[] curve, Regions r) { return g4a(curve, r, Rdr096PassRule::meanDigitized); }

    private static Check g4a(double[] curve, Regions r, Mean m) {
        return check("G4a", m.of(curve, r.firstThird()) - m.of(curve, r.lastThird()));
    }

    /** G4(b): attention on minus off, over the first third, is above 0 and above its average over the last third. */
    static Check g4b(double[] on, double[] off, Regions r) {
        double first = diffMean(on, off, r.firstThird()), last = diffMean(on, off, r.lastThird());
        return check("G4b", min(first, first - last));
    }

    /** G5(a) (Fig 5c): the mean over gap cells exceeds the mean over past-end cells. */
    static Check g5a(double[] curve, Regions r) { return g5a(curve, r, Rdr096PassRule::mean); }

    static Check g5aPaper(double[] curve, Regions r) { return g5a(curve, r, Rdr096PassRule::meanDigitized); }

    private static Check g5a(double[] curve, Regions r, Mean m) {
        return check("G5a", m.of(curve, r.gaps()) - m.of(curve, r.pastEnd()));
    }

    /** G5(b): the first segment's mean exceeds the mean of the other segments (pooled; the segments are equal). */
    static Check g5b(double[] curve, Regions r) { return g5b(curve, r, Rdr096PassRule::mean); }

    static Check g5bPaper(double[] curve, Regions r) { return g5b(curve, r, Rdr096PassRule::meanDigitized); }

    private static Check g5b(double[] curve, Regions r, Mean m) {
        int[] others = r.segments().stream().skip(1).flatMapToInt(Arrays::stream).toArray();
        return check("G5b", m.of(curve, r.segments().get(0)) - m.of(curve, others));
    }

    /** G5(c): attention on minus off over the first segment is above 0. */
    static Check g5c(double[] on, double[] off, Regions r) {
        return check("G5c", diffMean(on, off, r.segments().get(0)));
    }

    private static double diffMean(double[] on, double[] off, int[] cells) {
        return mean(on, cells) - mean(off, cells);
    }

    /**
     * Ledger, item 1. The shape criteria are decided at {@link #VERDICT_READING} (the reading the fit and the Gap 2
     * measures use); the other readings, and the kernel draws, are reported: {@code stable} says the criterion held at
     * every reading, and a criterion that flips there is reported, not decided by it.
     */
    record Stability(boolean verdict, boolean stable, int readingsPassing, int readings, int drawsPassing,
                     int draws) {}

    static Stability stability(Map<Bin, Boolean> heldAt) { return stability(heldAt, new boolean[0]); }

    /** As above, with the criterion's result on each kernel draw: {@code stable} needs every reading and every draw. */
    static Stability stability(Map<Bin, Boolean> heldAt, boolean[] heldInDraw) {
        int pass = 0, drawPass = 0;
        for (boolean b : heldAt.values()) if (b) pass++;
        for (boolean b : heldInDraw) if (b) drawPass++;
        return new Stability(Boolean.TRUE.equals(heldAt.get(VERDICT_READING)),
                             pass == heldAt.size() && drawPass == heldInDraw.length, pass, heldAt.size(), drawPass,
                             heldInDraw.length);
    }

    // ---------------------------------------------------------------- the digitized figure, sigma, seal (Step 8)

    private static final Pattern SIGMA = Pattern.compile("max y-map residual\\s+([0-9]+(?:\\.[0-9]+)?(?:[eE][-+]?[0-9]+)?)");

    /**
     * The digitizing sigma from the provenance header: the axis-map residual for a vector-path figure (every
     * figure so far). Not a fixed 1e-4. Throws when the header carries none, so a raster figure's half-pixel sigma
     * has to be added here deliberately, not guessed.
     */
    static double sigma(byte[] data) {
        for (String l : new String(data, java.nio.charset.StandardCharsets.UTF_8).split("\n")) {
            if (!l.startsWith("#")) break;
            Matcher m = SIGMA.matcher(l);
            if (m.find()) return Double.parseDouble(m.group(1));
        }
        throw new IllegalStateException("no 'max y-map residual' in the provenance header");
    }

    /**
     * The seal of RDR-095's phase 0, asserted before a sealed file is parsed ({@link LaminartGateScore#assertSealed});
     * a file with no seal entry has none to assert. A held-out file goes through {@link #loadHeldOut}, which does not
     * accept a missing entry.
     */
    static void assertSealed(String file, byte[] data) {
        if (LaminartGateScore.SEAL.containsKey(file)) LaminartGateScore.assertSealed(file, data);
    }

    record Digitized(String file, List<Sample> samples, double sigma) {}

    static Digitized load(String file) {
        try {
            return load(file, LaminartGateScore.bytes(file));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** The seal (where the file has one) is asserted before the bytes are parsed, header and samples alike. */
    static Digitized load(String file, byte[] data) {
        assertSealed(file, data);
        return parse(file, data);
    }

    /** A held-out file: fails closed. A file with no seal entry is an error, and the seal is asserted before parsing. */
    static Digitized loadHeldOut(String file) {
        try {
            return loadHeldOut(file, LaminartGateScore.bytes(file));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static Digitized loadHeldOut(String file, byte[] data) {
        LaminartGateScore.assertSealed(file, data);
        return parse(file, data);
    }

    private static Digitized parse(String file, byte[] data) {
        return new Digitized(file, LaminartGateScore.samples(data), sigma(data));
    }

    /** One curve of a digitized figure as a paper curve: the digitized value, 0 for floor and below-axis, NaN elsewhere. */
    static double[] paperCurve(List<Sample> samples, String curve, int cells) {
        double[] c = new double[cells];
        Arrays.fill(c, Double.NaN);
        for (Sample s : samples) {
            if (!s.curve().equals(curve) || s.status().equals("clipped-end") || Double.isNaN(s.x())) continue;
            int i = (int) Math.round(s.x()) - 1;
            if (!Double.isNaN(c[i])) throw new IllegalStateException(curve + " has two samples at cell " + (i + 1));
            c[i] = LaminartGateScore.expected(s);
        }
        return c;
    }

    // ---------------------------------------------------------------- the amount criterion (Step 5)

    /** Per-sample envelope over the kernel readings: minimum and maximum of each sample's model value. */
    record Envelope(double[] lo, double[] hi) {

        /** {@code byReading[reading][sample]}: the model value at each sample, one array per kernel reading. */
        static Envelope of(double[][] byReading) {
            int n = byReading[0].length;
            double[] lo = new double[n], hi = new double[n];
            Arrays.fill(lo, Double.POSITIVE_INFINITY);
            Arrays.fill(hi, Double.NEGATIVE_INFINITY);
            for (double[] r : byReading) {
                for (int i = 0; i < n; i++) {
                    lo[i] = Math.min(lo[i], r[i]);
                    hi[i] = Math.max(hi[i], r[i]);
                }
            }
            return new Envelope(lo, hi);
        }

        double width(int i) { return hi[i] - lo[i]; }
    }

    enum Mode { CALIBRATION, HELD_OUT }

    private static final java.util.Set<String> KNOWN_STATUS = java.util.Set.of("value", "floor", "below-axis", "clipped-end");

    /**
     * Which sample classes an amount scoring compares. ALL: value, floor and below-axis. VALUE_ONLY: the power
     * control. NON_VALUE_ONLY: an underpowered figure (floor and below-axis alone).
     */
    enum Basis { ALL, VALUE_ONLY, NON_VALUE_ONLY }

    /**
     * An amount scoring of one figure. {@code considered}: every sample that is not clipped-end. {@code uninformative}:
     * those whose envelope (the printed model's) is wider than 0.05. {@code compared}, {@code passed}: the compared
     * samples and how many passed. {@code excluded}: considered samples left out by the basis or, held-out, as
     * uninformative ("envelope too narrow" for a dropped value sample).
     */
    record Amount(int compared, int passed, int uninformative, int considered, int excluded) {

        double fraction() { return compared == 0 ? Double.NaN : passed / (double) compared; }

        /** At least 80% of the compared samples pass; false when nothing was compared. */
        boolean passes() { return compared > 0 && passed * PASS_FRACTION_DEN >= compared * PASS_FRACTION_NUM; }

        boolean hasCriterion() { return compared > 0; }

        /** Ledger, item 3: held out, the criterion needs {@link #MIN_COMPARED_HELD_OUT} compared samples. */
        boolean hasHeldOutCriterion() { return compared >= MIN_COMPARED_HELD_OUT; }

        /** More than 20% of the considered samples are uninformative. */
        boolean capped() { return uninformative * CAP_DEN > considered; }
    }

    /**
     * Scores one figure's samples. {@code paper[i]} is the "paper" value of sample i (the digitized y; the draw's
     * output in the power control); a floor or below-axis sample does not read it. {@code candidate} is the envelope
     * under test, {@code informative} the printed model's envelope, which alone decides whether a sample is
     * uninformative (ledger, item 3), so a candidate cannot widen its way out of a sample. A value sample passes when
     * it lies inside the candidate's envelope widened by {@code sigma}; a floor or below-axis sample when the
     * envelope's minimum is within {@code sigma} of 0; clipped-end samples are never compared. In
     * {@link Mode#HELD_OUT} uninformative samples are not compared; in {@link Mode#CALIBRATION} every sample of the
     * basis is, and the uninformative count is reported.
     */
    static Amount amount(List<Sample> samples, double[] paper, Envelope candidate, Envelope informative, double sigma,
                         Basis basis, Mode mode) {
        int compared = 0, passed = 0, uninformative = 0, considered = 0, excluded = 0;
        for (int i = 0; i < samples.size(); i++) {
            String status = samples.get(i).status();
            if (!KNOWN_STATUS.contains(status)) throw new IllegalArgumentException("unknown sample status " + status);
            if (status.equals("clipped-end")) continue;
            considered++;
            boolean unin = informative.width(i) > UNINFORMATIVE_WIDTH;
            if (unin) uninformative++;
            boolean value = status.equals("value");
            boolean inBasis = switch (basis) {
                case ALL -> true;
                case VALUE_ONLY -> value;
                case NON_VALUE_ONLY -> !value;
            };
            if (!inBasis || (mode == Mode.HELD_OUT && unin)) {
                excluded++;
                continue;
            }
            compared++;
            boolean ok = value ? paper[i] >= candidate.lo()[i] - sigma && paper[i] <= candidate.hi()[i] + sigma
                               : candidate.lo()[i] <= sigma;
            if (ok) passed++;
        }
        return new Amount(compared, passed, uninformative, considered, excluded);
    }

    /** The result of a figure: shape and amount, with the cases where there is no amount criterion. */
    record Verdict(boolean shapePass, boolean hasAmount, boolean amountPass, boolean pass) {}

    /** A figure passes when every shape criterion passes and its amount criterion passes (vacuous when it has none). */
    static Verdict figure(List<Check> shape, Amount amount) {
        boolean shapePass = shape.stream().allMatch(Check::pass);
        boolean has = amount.hasCriterion();
        boolean amountPass = !has || amount.passes();
        return new Verdict(shapePass, has, amountPass, shapePass && amountPass);
    }

    /**
     * A held-out figure's verdict (ledger, items 3 and 6). {@code amount} is scored in {@link Mode#HELD_OUT} on
     * {@code basis}. The amount criterion exists when at least {@link #MIN_COMPARED_HELD_OUT} samples were compared;
     * on an underpowered figure ({@link Basis#NON_VALUE_ONLY}) the minimum does not apply and one compared sample is
     * enough, as the RDR's floor rule says. Without a criterion the figure is ordering-only: treated as ordering-only
     * for the outcome ladder (a recorded fill; the ladder text is not changed). {@code capped}: more than 20% of its
     * samples uninformative, whatever the basis. {@code clean}: a counting figure that is not capped, ordering-only or
     * underpowered (RDR line 352); a clean figure that fails still counts, as a miss.
     */
    record HeldOutVerdict(boolean shapePass, boolean hasAmount, boolean amountPass, boolean orderingOnly,
                          boolean capped, boolean clean, boolean pass) {}

    static HeldOutVerdict heldOutFigure(List<Check> shape, Amount amount, Basis basis) {
        boolean shapePass = shape.stream().allMatch(Check::pass);
        boolean has = basis == Basis.NON_VALUE_ONLY ? amount.hasCriterion() : amount.hasHeldOutCriterion();
        boolean amountPass = !has || amount.passes();
        boolean capped = amount.capped();
        boolean pass = shapePass && amountPass;
        return new HeldOutVerdict(shapePass, has, amountPass, !has, capped, has && !capped && basis == Basis.ALL,
                                  pass);
    }

    // ---------------------------------------------------------------- the power control (Step 6)

    /**
     * Which value samples a draw's power is read on. RDR line 336 says a held-out figure's power is "computed as for a
     * calibration figure" and does not say. Ledger: ALL_VALUE, the literal reading (calibration's), for both; a
     * sample the printed model's envelope leaves uninformative (wider than 0.05) therefore counts toward a draw's 80%,
     * where it passes easily. INFORMATIVE_ONLY is the other reading, kept so the effect can be measured.
     */
    enum PowerSamples { ALL_VALUE, INFORMATIVE_ONLY }

    /** The reading in force for calibration and held-out figures alike. */
    static final PowerSamples POWER_SAMPLES = PowerSamples.ALL_VALUE;

    /** The model values at the sample positions of a draw, against the printed model's envelope, on value samples. */
    static Amount drawAmount(List<Sample> samples, double[] drawAtSamples, Envelope printed, double sigma) {
        return drawAmount(samples, drawAtSamples, printed, sigma, POWER_SAMPLES);
    }

    static Amount drawAmount(List<Sample> samples, double[] drawAtSamples, Envelope printed, double sigma,
                             PowerSamples which) {
        return amount(samples, drawAtSamples, printed, printed, sigma, Basis.VALUE_ONLY,
                      which == PowerSamples.ALL_VALUE ? Mode.CALIBRATION : Mode.HELD_OUT);
    }

    /** A draw passes a figure when it converged and at least 80% of the value samples pass; a draw that did not
     *  converge or diverged fails every figure. */
    static boolean drawPasses(boolean converged, Amount a) { return converged && a.hasCriterion() && a.passes(); }

    /**
     * One draw's pass flag for each figure of a scope. The scope's rule (ledger, RDR lines 286 to 287): a draw that does
     * not converge or diverges on any stimulus of the scope fails every figure of that scope, whichever figure the
     * stimulus belongs to. Calibration and held-out are separate scopes: a held-out stimulus failing never changes a
     * calibration figure's power, and the reverse. {@code stimulusConverged} has one flag per stimulus of the scope
     * (calibration: the 11 calibration stimuli; held-out: that figure set's stimuli), {@code amounts} one
     * {@link #drawAmount} per figure of the scope.
     */
    static boolean[] drawPassesByFigure(boolean[] stimulusConverged, Amount[] amounts) {
        boolean all = stimulusConverged.length > 0;
        for (boolean c : stimulusConverged) all &= c;
        boolean[] out = new boolean[amounts.length];
        for (int i = 0; i < out.length; i++) out[i] = drawPasses(all, amounts[i]);
        return out;
    }

    /** A draw's flags for the calibration figures and for the held-out figures, each by its own scope. */
    record DrawResult(boolean[] calibration, boolean[] heldOut) {}

    static DrawResult drawResult(boolean[] calibrationConverged, Amount[] calibrationAmounts,
                                 boolean[] heldOutConverged, Amount[] heldOutAmounts) {
        return new DrawResult(drawPassesByFigure(calibrationConverged, calibrationAmounts),
                              drawPassesByFigure(heldOutConverged, heldOutAmounts));
    }

    record Power(int passing, int draws, boolean underpowered) {}

    static Power power(boolean[] drawPasses) {
        if (drawPasses.length != DRAWS) throw new IllegalArgumentException(drawPasses.length + " draws, not " + DRAWS);
        int p = 0;
        for (boolean b : drawPasses) if (b) p++;
        return new Power(p, drawPasses.length, p < MIN_POWERED);
    }

    /** An underpowered figure drops its value samples and keeps its floor and below-axis samples. */
    static Basis basis(Power p) { return p.underpowered() ? Basis.NON_VALUE_ONLY : Basis.ALL; }

    /** Whether the calibration set can gate: at least two figures keep their value samples. */
    static boolean canGate(boolean[] keepsValueSamples) {
        int n = 0;
        for (boolean b : keepsValueSamples) if (b) n++;
        return n >= MIN_FIGURES_WITH_VALUES;
    }

    /** The calibration set passes when it can gate and every figure passes. */
    static boolean calibrationPasses(boolean[] figurePass, boolean[] keepsValueSamples) {
        if (!canGate(keepsValueSamples) || figurePass.length == 0) return false;
        for (boolean b : figurePass) if (!b) return false;
        return true;
    }

    // ---------------------------------------------------------------- the null and positive controls (Step 6)

    /**
     * Null control: each of the printed model's per-figure amount fractions is below 80%. Ledger, item 2: a figure
     * with no amount criterion has no fraction, is listed {@code undefined}, and is not a violation. The amounts
     * are those under the figure's amount criterion in force (after the power control).
     */
    record NullControl(boolean ok, List<String> violations, List<String> undefined) {}

    static NullControl nullControl(Map<String, Amount> printedByFigure) {
        List<String> bad = new ArrayList<>(), undefined = new ArrayList<>();
        printedByFigure.forEach((fig, a) -> {
            if (!a.hasCriterion()) undefined.add(fig);
            else if (a.passes()) bad.add(fig);
        });
        boolean anyDefined = printedByFigure.size() > undefined.size();
        return new NullControl(bad.isEmpty() && anyDefined, bad, undefined);
    }

    /**
     * Positive control (plumbing): the variant's own output (its reading in force) is the "paper"; scored against its
     * own four-reading envelope it passes, scored against the printed model's it misses. Ledger, item 2: both read
     * the figure's value samples whatever the figure's power, because the control tests the value comparison; the
     * floor rule does not read the paper.
     */
    record PositiveControl(Amount self, Amount printed, boolean ok) {}

    static PositiveControl positiveControl(List<Sample> fig1b, double[] variantAtSamples, Envelope variant,
                                           Envelope printed, double sigma) {
        Amount self = amount(fig1b, variantAtSamples, variant, printed, sigma, Basis.VALUE_ONLY, Mode.CALIBRATION);
        Amount miss = amount(fig1b, variantAtSamples, printed, printed, sigma, Basis.VALUE_ONLY, Mode.CALIBRATION);
        return new PositiveControl(self, miss, self.passes() && miss.hasCriterion() && !miss.passes());
    }

    // ---------------------------------------------------------------- gap measures and the fit objective (Step 7)

    /** Fig 1 floor measure: the model's mean [z]+ over the floor-class samples (eight in fig1b.txt, both curves). */
    static double floorMeasure(List<Sample> fig1b, double[] modelAtSamples) {
        double sum = 0;
        int n = 0;
        for (int i = 0; i < fig1b.size(); i++) {
            if (fig1b.get(i).status().equals("floor")) {
                sum += modelAtSamples[i];
                n++;
            }
        }
        return n == 0 ? Double.NaN : sum / n;
    }

    /** Gap 2 measure of a figure: the mean signed error, model minus paper, over its value samples. */
    static double gap2Measure(List<Sample> samples, double[] modelAtSamples) {
        double sum = 0;
        int n = 0;
        for (int i = 0; i < samples.size(); i++) {
            if (samples.get(i).status().equals("value")) {
                sum += modelAtSamples[i] - samples.get(i).y();
                n++;
            }
        }
        return n == 0 ? Double.NaN : sum / n;
    }

    /** A move: a change above 0.01 with the predicted sign (+1 raise, -1 lower, 0 either). */
    static boolean moves(double before, double after, int predicted) {
        double d = after - before;
        if (Double.isNaN(d)) return false;
        return predicted == 0 ? Math.abs(d) > MOVE : d * predicted > MOVE;
    }

    /** Ledger, item 2: a Gap 2 move counts only on a figure that keeps its value samples; elsewhere it is reported. */
    static boolean gap2Moves(double before, double after, int predicted, boolean figureKeepsValueSamples) {
        return figureKeepsValueSamples && moves(before, after, predicted);
    }

    static double mseOnValueSamples(List<Sample> samples, double[] modelAtSamples) {
        double sum = 0;
        int n = 0;
        for (int i = 0; i < samples.size(); i++) {
            if (samples.get(i).status().equals("value")) {
                double e = modelAtSamples[i] - samples.get(i).y();
                sum += e * e;
                n++;
            }
        }
        return n == 0 ? Double.NaN : sum / n;
    }

    /**
     * The fit objective: the mean over calibration figures of each figure's mean squared error on its value
     * samples. Ledger, item 2: only figures that keep their value samples enter; NaN when none does.
     */
    static double fitObjective(double[] mseByFigure, boolean[] keepsValueSamples) {
        double sum = 0;
        int n = 0;
        for (int i = 0; i < mseByFigure.length; i++) {
            if (keepsValueSamples[i]) {
                sum += mseByFigure[i];
                n++;
            }
        }
        return n == 0 ? Double.NaN : sum / n;
    }

    // ---------------------------------------------------------------- model values at the digitized sample positions

    /**
     * The model's value at each digitized sample: the curve named by the sample, at cell x (index x - 1), or index 0
     * for a single-value readout (Fig 3e's {@code bar}). A clipped-end sample reads NaN: it is never compared.
     */
    static double[] modelAt(List<Sample> samples, Map<String, double[]> curves) {
        double[] out = new double[samples.size()];
        for (int i = 0; i < out.length; i++) {
            Sample s = samples.get(i);
            if (s.status().equals("clipped-end")) {
                out[i] = Double.NaN;
                continue;
            }
            double[] c = curves.get(s.curve());
            if (c == null) throw new IllegalArgumentException("no model curve for " + s.curve());
            out[i] = c[Double.isNaN(s.x()) ? 0 : (int) Math.round(s.x()) - 1];
        }
        return out;
    }

    /** The digitized y of each sample: the "paper" array of {@link #amount}. */
    static double[] paperAt(List<Sample> samples) { return samples.stream().mapToDouble(Sample::y).toArray(); }
}
