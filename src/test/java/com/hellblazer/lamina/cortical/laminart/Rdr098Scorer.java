// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Options;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Params;
import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Criterion;
import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Measure;
import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Tri;
import com.hellblazer.lamina.cortical.laminart.Rdr097Scorer.CriterionScore;
import com.hellblazer.lamina.cortical.laminart.Rdr097Scorer.MeasureScore;
import com.hellblazer.lamina.cortical.laminart.Rdr097Scorer.Records;
import com.hellblazer.lamina.cortical.laminart.Rdr097Scorer.StartScore;
import com.hellblazer.lamina.cortical.laminart.Rdr097Scorer.Tier;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;
import com.hellblazer.lamina.cortical.laminart.Rdr098Spread.Peak;
import com.hellblazer.lamina.cortical.laminart.Rdr098Spread.Tails;
import com.hellblazer.lamina.cortical.laminart.Rdr098Stability.Verdict;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * RDR-098's scorer (Technical Design, "Scorer"; Phase 1 staging and admission; Phase 2 outcomes). It wraps
 * {@link Rdr097Scorer}, which it reads and does not change, and adds the stability verdicts, the support class, the staged
 * admission and the outcomes Q1 to Q5. Every criterion added here can only withhold a measure its base reading finds met;
 * the one that can grant is the S1 and S2 bar below, which is a different reading from RDR-097's and so can grant or
 * withhold (a mean of 0 with a peak of .25 is met under RDR-097 and not met here; RDR-098, Problem Statement).
 *
 * <p>S1 and S2 are the exception to "wraps": they are not RDR-097's. RDR-098 reads them from each converged end state as the
 * largest layer 2/3 z at cells 47 to 51 over every row and both orientation planes, met at or below 0.2
 * ({@link Rdr098Spread}); the {@link Tails} lookup gives the end states, and a run that did not converge does not meet, as in
 * RDR-097. RDR-097's mean is not read for the bar: it stays in {@code rdr097}, reported beside.
 *
 * <p>Layers of one {@link Score}, each built from the one before:
 * <ol>
 *   <li>{@code rdr097}: {@link Rdr097Scorer#score} on the records, as it is (S1 and S2 at RDR-097's mean bar, reported).
 *   <li>{@code spread}: {@code rdr097} with S1 and S2 read as above and no other measure changed (RDR-097's own modulation
 *       condition applies to G4(a), G5(a) and G5(b) here as in every layer below).
 *   <li>{@code stable}: a start counts as met only when {@code spread} reads it met and every end state it reads has verdict
 *       stable; an unstable, undecided or missing verdict is not met. The tiers are rebuilt from the starts as RDR-097
 *       builds them. G4(a), G5(a) and G5(b) read the blank end state (the modulation check's run, from rest at the
 *       peak), so a measure is met only when every end state it reads is stable: they are also not met when the setting's
 *       own blank run at the peak fails the modulation check, and when the blank rest end state's verdict is not stable
 *       (unstable, undecided or missing). A blank record that is not on disk with no verdict made leaves the modulation
 *       condition undecided, as RDR-097's reading does. This is the reading of the 3000-unit admission record.
 *   <li>{@code confirmed}: for an admitted setting with a 10000-unit lookup, the rest end states of Fig 4 and Fig 5 get
 *       the 10000-unit verdict, and a verdict other than stable makes every measure read from that end state not met
 *       (both tiers: the robust tier needs the rest start). Outcomes Q1 to Q3 read this layer.
 * </ol>
 *
 * <p>A verdict that is missing counts as not met where the spread layer's reading is met, as an undecided one does. Where that
 * reading is undecided (a record not on disk) a verdict that is not stable makes the start not met, and a missing verdict
 * leaves it undecided.
 *
 * <p>The guard baseline ({@link #guardBaseline}) is RDR-097's printed-model result, never adjusted by a verdict: a
 * criterion the printed model meets from rest stays in the guard set whatever the stability check says of the printed
 * model's own end state. A setting's own guard end states must be stable for it to preserve the guard.
 *
 * <p>Admission. Under the RDR's text the rest tier of S1, S2, R1 and R2 reads exactly the rest end states of Fig 4 and
 * Fig 5, so the Stage B gate ("both Stage A end states stable") and admission ("every read end state stable") are the
 * same function of the same two end states; they are separate methods because they are decided at different times, on the
 * Stage A records and on the records after Stage B. The Stage B end states (attention off, starts 1 to 3) are read by no
 * rest-tier measure and so do not enter admission.
 */
final class Rdr098Scorer {

    private Rdr098Scorer() {}

    /**
     * Whether a setting that is admitted, meets S1 and S2 on stable end states at 3000 units, and then loses a measure in
     * the 10000-unit check still counts as Q4. The RDR's Q4 text says it "includes an admitted setting that ... loses a
     * measure in the 10000-unit check", while the 10000-unit rule makes S1 and S2 read from that end state not met, so
     * such a setting no longer "meets S1 and S2 at the rest tier on both figures with stable end states".
     *
     * <p>true: Q4's stability condition uses the 3000-unit verdicts of the admission record, and the 10000-unit rule
     * withholds measures for Q1 to Q3 only; the outcome record names the setting and why it did not reach Q1 to Q3.
     * false: the setting is not a Q4 case (it reads Q5 unless another outcome applies).
     *
     * <p>Decided 2026-12-09, recorded on bead ART-uqjn; RDR-098's Q4 text names this case: true. Every caller that reads
     * an outcome still passes the reading, and {@link Closing} records which one it applied.
     */
    static final boolean Q4_COUNTS_10000_UNIT_LOSS = true;

    // ---------------------------------------------------------------- support class

    enum Support { PRINTED, TEXT, OUTSIDE }

    /** W- scale readings of the text: "W- times 0.2 or 0.25". */
    static final double[] TEXT_W_MINUS = {.2, .25};
    /** V2 T+ at its two printed readings: 0.625 (the printed default) and 1.0 (the text's "exactly the same"). */
    static final double[] PRINTED_V2_T_PLUS = {LaminartEquations.T_PLUS_V2_SCALE, 1.0};

    private static boolean same(double a, double b) { return Math.abs(a - b) <= 1e-12; }

    private static boolean oneOf(double v, double... of) {
        for (double o : of) if (same(v, o)) return true;
        return false;
    }

    /**
     * printed: every factor printed, V2 T+ at 0.625 or at 1.0; text: W- times 0.2 or 0.25 with every other factor printed;
     * outside: everything else, including W- times 0.15 and 0.5, every combination of Phase 1 step 2, every setting with
     * symmetrised W, the layer-4 bottom-up switch and any kernel draw or reflection (none is a value the papers print).
     */
    static Support support(Params p, Options o) {
        var pp = Params.PRINTED;
        var oo = Options.OFF;
        boolean printedParams = oneOf(p.tPlusV2Scale(), PRINTED_V2_T_PLUS) && same(p.v21(), pp.v21()) && same(p.v12Y(), pp.v12Y())
                                && same(p.lambda(), pp.lambda()) && p.kernelSeed() == pp.kernelSeed();
        boolean printedOptions = same(o.hV2Scale(), oo.hV2Scale()) && o.reflect() == oo.reflect() && o.symmetrisedW() == oo.symmetrisedW()
                                 && same(o.tPlusV1Scale(), oo.tPlusV1Scale()) && same(o.hV1Scale(), oo.hV1Scale())
                                 && o.layer4NoBottomUp() == oo.layer4NoBottomUp();
        if (!printedParams || !printedOptions) return Support.OUTSIDE;
        if (same(o.wMinusScale(), oo.wMinusScale())) return Support.PRINTED;
        return oneOf(o.wMinusScale(), TEXT_W_MINUS) ? Support.TEXT : Support.OUTSIDE;
    }

    // ---------------------------------------------------------------- the scores

    /** A stability verdict per end state: stim, start and the peak the run was made at (0 where attention is off). Null: none made. */
    @FunctionalInterface
    interface Verdicts {
        Verdict get(String stim, Start start, double peak);
    }

    /**
     * One setting's reading: RDR-097's, the {@code spread} layer (RDR-097's with S1 and S2 read from the end states; for
     * those two measures a start's {@code value} is the peak z, not RDR-097's mean), the stable layer (3000-unit verdicts and modulation) and the confirmed layer
     * (also the 10000-unit rule). {@code longChecked} says a 10000-unit lookup was given; {@code fig4Long} and
     * {@code fig5Long} are its verdicts on the two rest end states, null when the rule was not applied (the setting is not
     * admitted). {@code blank} is the verdict of the blank rest end state at the peak, null when none was made.
     */
    record Score(String setting, double peak, Rdr097Scorer.Score rdr097, Rdr097Scorer.Score spread, Rdr097Scorer.Score stable, Rdr097Scorer.Score confirmed,
                 boolean longChecked, Verdict fig4Long, Verdict fig5Long, Verdict blank) {
        Tri tier(Measure m, Tier t) { return confirmed.tier(m, t); }
    }

    /** A setting at Phase 1: stability at 3000 units and modulation; no 10000-unit check. */
    static Score score(Records records, Tails tails, Verdicts verdicts, String setting, double peak) {
        return score(records, tails, verdicts, null, setting, peak);
    }

    /**
     * A setting at Phase 2: as above, and when it is admitted, the 10000-unit verdicts of its Fig 4 and Fig 5 rest end
     * states. The lookup is not asked about a setting that is not admitted. A missing verdict on an admitted setting
     * counts as not stable. {@code tails} gives the end states S1 and S2 are read from.
     */
    static Score score(Records records, Tails tails, Verdicts verdicts, Verdicts longVerdicts, String setting, double peak) {
        var base = Rdr097Scorer.score(records, setting, peak);
        // S1 and S2 are read from the end states, not from RDR-097's mean; every other measure is RDR-097's
        var spread = rebuild(base, (c, s, in) -> isSpread(c) ? spreadStart(records, tails, c, s, peak) : in, base.modulation());
        // the modulation check reads the blank rest end state: it is met only when that end state is stable too
        Verdict blank = verdicts.get(Rdr097Runner.BLANK.name(), Start.REST, peak);
        var modulation = restrictTo(base.modulation(), Collections.singletonList(blank));
        var stable = rebuild(spread, (c, s, in) -> new StartScore(restrict(in.met(), c, s, verdicts, peak), in.value()), modulation);
        Verdict fig4 = null, fig5 = null;
        var confirmed = stable;
        if (longVerdicts != null && rest4(stable) == Tri.YES) {
            fig4 = longVerdicts.get("FIG4", Start.REST, peak);
            fig5 = longVerdicts.get("FIG5", Start.REST, peak);
            confirmed = confirm(stable, fig4, fig5);
        }
        return new Score(setting, peak, base, spread, stable, confirmed, longVerdicts != null, fig4, fig5, blank);
    }

    private static boolean isSpread(Criterion c) { return c.measure() == Measure.S1 || c.measure() == Measure.S2; }

    /**
     * S1 or S2 of one figure at one start, from the end state: met when the largest layer 2/3 z at cells 47 to 51 over every row
     * and both planes, in V1 (S1) or V2 (S2), is at or below 0.2; the value is that z. A run that is not on disk is undecided; a
     * run that did not converge is not met and its state is not asked for; a converged run with no end state on disk is
     * undecided; a NaN peak is not met.
     */
    static StartScore spreadStart(Records records, Tails tails, Criterion c, Start start, double peak) {
        if (!isSpread(c)) throw new IllegalArgumentException(c.id() + " is not S1 or S2");
        String stim = c.stims().get(0);
        double p = Rdr097Scorer.attentionOn(stim) ? peak : 0;
        var r = records.get(stim, start, p);
        if (r == null) return new StartScore(Tri.UNKNOWN, Double.NaN);
        if (!r.converged()) return new StartScore(Tri.NO, Double.NaN);
        var tail = tails.get(stim, start, p);
        if (tail == null) return new StartScore(Tri.UNKNOWN, Double.NaN);
        Peak pk = c.measure() == Measure.S1 ? tail.v1() : tail.v2();
        return new StartScore(Tri.of(pk.met()), pk.z());
    }

    /** The 10000-unit rule: a verdict other than stable on a rest end state of Fig 4 or Fig 5 makes every criterion read from it not met at its rest start. */
    private static Rdr097Scorer.Score confirm(Rdr097Scorer.Score stable, Verdict fig4, Verdict fig5) {
        return rebuild(stable, (c, s, in) -> {
            if (s != Start.REST) return in;
            if (c.stims().contains("FIG4")) return new StartScore(restrictTo(in.met(), Collections.singletonList(fig4)), in.value());
            if (c.stims().contains("FIG5")) return new StartScore(restrictTo(in.met(), Collections.singletonList(fig5)), in.value());
            return in;
        }, stable.modulation());
    }

    private static Tri restrict(Tri met, Criterion c, Start s, Verdicts verdicts, double peak) {
        if (met == Tri.NO) return Tri.NO;
        var seen = new ArrayList<Verdict>();
        for (String stim : c.stims()) seen.add(verdicts.get(stim, s, Rdr097Scorer.attentionOn(stim) ? peak : 0));
        return restrictTo(met, seen);
    }

    /** NO where the reading passed in ({@code met}; the spread layer's, for S1 and S2) is met and a verdict is not stable; where it is undecided, NO if a verdict that was made is not stable. */
    private static Tri restrictTo(Tri met, List<Verdict> seen) {
        if (met == Tri.NO) return Tri.NO;
        boolean allStable = true, anyBad = false;
        for (Verdict v : seen) {
            if (v != Verdict.STABLE) allStable = false;
            if (v != null && v != Verdict.STABLE) anyBad = true;
        }
        if (met == Tri.YES) return allStable ? Tri.YES : Tri.NO;
        return anyBad ? Tri.NO : met;
    }

    private interface StartFilter {
        StartScore apply(Criterion c, Start s, StartScore in);
    }

    private static final List<Measure> MODULATED = List.of(Measure.G4A, Measure.G5A, Measure.G5B);

    /**
     * The score with each start's verdict passed through {@code f}, the tiers and measures rebuilt as
     * {@link Rdr097Scorer#score} builds them, and {@code modulation} applied to G4(a), G5(a) and G5(b). The caller passes
     * the modulation condition it means: RDR-097's, further restricted by the blank end state's verdict.
     */
    private static Rdr097Scorer.Score rebuild(Rdr097Scorer.Score in, StartFilter f, Tri modulation) {
        var measures = new EnumMap<Measure, MeasureScore>(Measure.class);
        for (var e : in.measures().entrySet()) {
            var parts = new ArrayList<CriterionScore>();
            Tri rest = Tri.YES, robust = Tri.YES;
            for (var p : e.getValue().parts()) {
                var starts = new EnumMap<Start, StartScore>(Start.class);
                for (var s : p.starts().entrySet()) starts.put(s.getKey(), f.apply(p.criterion(), s.getKey(), s.getValue()));
                var counting = new LinkedHashMap<Integer, Tri>();
                for (int k : p.counting()) counting.put(k, starts.get(Start.ofIndex(k)).met());
                Tri r = Rdr097Measures.restTier(starts.get(Start.REST).met());
                var cs = new CriterionScore(p.criterion(), starts, p.counting(), r, Rdr097Measures.robustTier(r, counting));
                parts.add(cs);
                rest = rest.and(cs.rest());
                robust = robust.and(cs.robust());
            }
            if (MODULATED.contains(e.getKey())) {
                rest = rest.and(modulation);
                robust = robust.and(modulation);
            }
            measures.put(e.getKey(), new MeasureScore(e.getKey(), List.copyOf(parts), rest, robust));
        }
        return new Rdr097Scorer.Score(in.setting(), in.peak(), measures, in.attentionGain(), modulation);
    }

    // ---------------------------------------------------------------- the guard

    /**
     * The guard baseline: the printed model's result as RDR-097 recorded it, from the printed model's records. It is a type
     * of its own so that a setting's verdict-restricted {@link Score} cannot be passed where the printed model's plain one
     * is meant: only {@link #guardBaseline} and {@link #printedBaseline} make one, and neither takes a verdict, so the
     * stability check never shrinks the guard set.
     */
    static final class GuardBaseline {
        private final Rdr097Scorer.Score score;

        private GuardBaseline(Rdr097Scorer.Score score) { this.score = score; }

        /** RDR-097's reading of the printed model's records, as it is. */
        Rdr097Scorer.Score score() { return score; }

        Tri tier(Measure m, Tier t) { return score.tier(m, t); }
    }

    static GuardBaseline guardBaseline(Records printedRecords, double peak) {
        return new GuardBaseline(Rdr097Scorer.score(printedRecords, "printed", peak));
    }

    /** The committed printed baseline of RDR-097 Phase 0 step 0 (the RDR-096 records with the step 0 re-runs), at the printed peak 0.02. */
    static GuardBaseline printedBaseline() {
        return guardBaseline(Rdr097Baseline.combined(Rdr097Baseline.imported(), Rdr097Runner.ROOT, Rdr097Phase0.STEP0), .02);
    }

    /** {@link Rdr097Scorer#guard} on the setting's reading with its own guard end states checked: the rest tier always, the robust tier too for a robust claim. */
    static Tri guard(Score setting, GuardBaseline baseline, Tier claimed) { return Rdr097Scorer.guard(setting.confirmed(), baseline.score(), claimed); }

    // ---------------------------------------------------------------- Phase 1: Stage B gate, admission

    private static Tri all(Rdr097Scorer.Score s, Tier t, List<Measure> ms) {
        Tri out = Tri.YES;
        for (Measure m : ms) out = out.and(s.tier(m, t));
        return out;
    }

    private static final List<Measure> FOUR = List.of(Measure.S1, Measure.S2, Measure.R1, Measure.R2);
    private static final List<Measure> THREE = MODULATED;
    private static final List<Measure> SEVEN = List.of(Measure.S1, Measure.S2, Measure.R1, Measure.R2, Measure.G4A, Measure.G5A, Measure.G5B);

    private static Tri rest4(Rdr097Scorer.Score stable) { return all(stable, Tier.REST, FOUR); }

    /** The setting meets S1, S2, R1 and R2 at the rest tier on both figures with both Stage A end states stable. */
    static Tri stageB(Score s) { return rest4(s.stable()); }

    /** The setting meets S1, S2, R1 and R2 at the rest tier on both figures with every read end state stable (3000 units). */
    static Tri admitted(Score s) { return rest4(s.stable()); }

    /** The setting meets S1 and S2 at the rest tier on both figures with stable end states and is not admitted: a Q4 candidate. */
    static Tri q4Candidate(Score s) { return all(s.stable(), Tier.REST, List.of(Measure.S1, Measure.S2)).and(not(admitted(s))); }

    // ---------------------------------------------------------------- outcomes

    enum Q { Q1, Q1R, Q2, Q3, Q4, Q5 }

    private static Tri not(Tri t) { return t == Tri.YES ? Tri.NO : t == Tri.NO ? Tri.YES : Tri.UNKNOWN; }

    private static Tri or(Tri a, Tri b) {
        if (a == Tri.YES || b == Tri.YES) return Tri.YES;
        return a == Tri.UNKNOWN || b == Tri.UNKNOWN ? Tri.UNKNOWN : Tri.NO;
    }

    /** The conditions of one setting, once: the four and the seven at each tier with the guard, and Q4's. */
    private record Claims(Tri seven, Tri sevenRobust, Tri four, Tri fourRobust, Tri q4) {}

    private static Claims claims(Score s, GuardBaseline baseline, boolean q4Counts10000Loss) {
        if (admitted(s) == Tri.YES && !s.longChecked()) {
            throw new IllegalStateException("setting " + s.setting() + " is admitted: its 10000-unit check must be given before an outcome is read");
        }
        var c = s.confirmed();
        Tri guardRest = guard(s, baseline, Tier.REST), guardRobust = guard(s, baseline, Tier.ROBUST);
        Tri seven = all(c, Tier.REST, SEVEN).and(guardRest), sevenRobust = all(c, Tier.ROBUST, SEVEN).and(guardRobust);
        Tri four = all(c, Tier.REST, FOUR).and(guardRest).and(not(all(c, Tier.REST, THREE)));
        Tri fourRobust = all(c, Tier.ROBUST, FOUR).and(guardRobust).and(not(all(c, Tier.ROBUST, THREE)));
        var q4Layer = q4Counts10000Loss ? s.stable() : c;
        Tri q4 = all(q4Layer, Tier.REST, List.of(Measure.S1, Measure.S2));
        return new Claims(seven, sevenRobust, four, fourRobust, q4);
    }

    /**
     * Whether a setting satisfies the condition of Q1, Q1R, Q2, Q3 and Q4 (as stated, not first-that-applies; Q5 is the
     * remainder and is not listed). Q1 and Q1r need support class printed or text, Q2 class outside. {@code q4Counts10000Loss}
     * is {@link #Q4_COUNTS_10000_UNIT_LOSS}'s reading.
     */
    static Map<Q, Tri> reaches(Score s, Support support, GuardBaseline baseline, boolean q4Counts10000Loss) {
        var k = claims(s, baseline, q4Counts10000Loss);
        boolean inPapers = support != Support.OUTSIDE;
        var out = new EnumMap<Q, Tri>(Q.class);
        out.put(Q.Q1, Tri.of(inPapers).and(k.sevenRobust()));
        out.put(Q.Q1R, Tri.of(inPapers).and(k.seven()));
        out.put(Q.Q2, Tri.of(!inPapers).and(or(k.sevenRobust(), k.seven())));
        out.put(Q.Q3, or(k.fourRobust(), k.four()));
        out.put(Q.Q4, k.q4());
        return out;
    }

    /**
     * A setting's outcome: the first of Q1, Q1R, Q2, Q3, Q4 whose condition holds, else Q5. {@code tier} is the tier the
     * claim is made at (Q1: robust; Q1R: rest; Q2 and Q3: robust when its robust condition holds, else rest; null for Q4
     * and Q5). {@code decided} is false when a condition that comes earlier is still undecided (a record not on disk).
     */
    record Level(Q q, Tier tier, boolean decided) {}

    static Level level(Score s, Support support, GuardBaseline baseline, boolean q4Counts10000Loss) {
        var r = reaches(s, support, baseline, q4Counts10000Loss);
        var k = claims(s, baseline, q4Counts10000Loss);
        boolean pending = false;
        for (Q q : new Q[] {Q.Q1, Q.Q1R, Q.Q2, Q.Q3, Q.Q4}) {
            Tri t = r.get(q);
            if (t == Tri.YES) {
                Tier tier = switch (q) {
                    case Q1 -> Tier.ROBUST;
                    case Q1R -> Tier.REST;
                    case Q2 -> k.sevenRobust() == Tri.YES ? Tier.ROBUST : Tier.REST;
                    case Q3 -> k.fourRobust() == Tri.YES ? Tier.ROBUST : Tier.REST;
                    default -> null;
                };
                return new Level(q, tier, !pending);
            }
            if (t == Tri.UNKNOWN) pending = true;
        }
        return new Level(Q.Q5, null, !pending);
    }

    /** One setting at the close: its label, support class and score. */
    record Setting(String label, Support support, Score score) {}

    /** A setting that reads Q4 and why it did not reach Q1 to Q3. */
    record Q4Case(String setting, List<String> reasons) {}

    /**
     * The RDR's outcome: the first of Q1 to Q4 that some setting reaches, else Q5. {@code decided} is false when an
     * undecided condition that comes earlier could still overtake it. {@code levels} is each setting's own outcome by label;
     * {@code q4} names each setting whose own outcome is Q4, with the reasons. {@code q4Counts10000Loss} is the reading of
     * the 10000-unit rule that was applied ({@link #Q4_COUNTS_10000_UNIT_LOSS} is the reading decided 2026-12-09, recorded
     * on bead ART-uqjn; RDR-098's Q4 text names this case), so the record says which it is.
     */
    record Closing(Q outcome, boolean decided, Map<String, Level> levels, List<Q4Case> q4, boolean q4Counts10000Loss) {}

    static Closing close(List<Setting> settings, GuardBaseline baseline, boolean q4Counts10000Loss) {
        var levels = new LinkedHashMap<String, Level>();
        var q4 = new ArrayList<Q4Case>();
        var reaches = new ArrayList<Map<Q, Tri>>();
        for (var st : settings) {
            reaches.add(reaches(st.score(), st.support(), baseline, q4Counts10000Loss));
            var l = level(st.score(), st.support(), baseline, q4Counts10000Loss);
            levels.put(st.label(), l);
            if (l.q() == Q.Q4) q4.add(new Q4Case(st.label(), why(st.score(), baseline)));
        }
        boolean pending = false;
        Q outcome = Q.Q5;
        boolean decided = true;
        search:
        for (Q q : new Q[] {Q.Q1, Q.Q1R, Q.Q2, Q.Q3, Q.Q4}) {
            for (var r : reaches) {
                if (r.get(q) == Tri.YES) {
                    outcome = q;
                    decided = !pending;
                    break search;
                }
            }
            for (var r : reaches) if (r.get(q) == Tri.UNKNOWN) pending = true;
        }
        if (outcome == Q.Q5) decided = !pending;
        return new Closing(outcome, decided, levels, List.copyOf(q4), q4Counts10000Loss);
    }

    /** Why a setting did not reach Q1 to Q3: what is not met at each tier, the guard, the 10000-unit verdicts and the modulation check. */
    static List<String> why(Score s, GuardBaseline baseline) {
        var out = new ArrayList<String>();
        var c = s.confirmed();
        for (Tier t : Tier.values()) {
            for (Measure m : SEVEN) {
                Tri v = c.tier(m, t);
                if (v != Tri.YES) out.add(m + (v == Tri.NO ? " not met" : " undecided") + " at the " + t.name().toLowerCase(java.util.Locale.ROOT) + " tier");
            }
            Tri g = guard(s, baseline, t);
            if (g != Tri.YES) out.add("guard " + (g == Tri.NO ? "broken" : "undecided") + " at the " + t.name().toLowerCase(java.util.Locale.ROOT) + " tier");
        }
        if (s.longChecked() && admitted(s) == Tri.YES) {
            for (var e : List.of(Map.entry("FIG4", String.valueOf(s.fig4Long())), Map.entry("FIG5", String.valueOf(s.fig5Long())))) {
                var verdict = (e.getKey().equals("FIG4") ? s.fig4Long() : s.fig5Long());
                if (verdict != Verdict.STABLE) {
                    out.add(e.getKey() + " rest end state " + (verdict == null ? "has no verdict" : verdict) + " at 10000 units: every measure read from it counts as not met");
                }
            }
        }
        if (c.modulation() != Tri.YES) out.add("modulation check at " + s.peak() + " " + c.modulation()
                                                + (s.blank() == Verdict.STABLE ? "" : "; blank rest end state " + (s.blank() == null ? "has no verdict" : s.blank())));
        return List.copyOf(out);
    }
}
