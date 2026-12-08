// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Criterion;
import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Eval;
import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Measure;
import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Tri;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Scores one circuit setting from its {@link Rdr097Record}s: every measure of RDR-097 at both tiers, the guard, the
 * attention gain A and the modulation check, for one attention peak.
 *
 * <p>Reading. A criterion at a start reads the same start of every stimulus it reads (G1: start k of
 * {@code FIG1_LOW_FLANKERS} and of {@code FIG1_LOW_ALONE}); a run that did not converge by t = 40000, or diverged, or
 * stalled on the stiffness check, does not meet. S1, S2, R1 and R2 are scored per figure, Fig 4 with Fig 4's counting
 * starts (1 to 3) and Fig 5 with Fig 5's (1), and a setting meets the measure at a tier when it meets it on both
 * figures. A record that is not on disk leaves a verdict {@link Tri#UNKNOWN} unless the starts on disk already decide
 * it, so a partial run set is never read as a failure; the same holds for a converged run whose reading is NaN (a field the
 * record does not hold). A is the Fig 4 gain at the peak, both from rest; attention-off
 * records are read at peak 0, Fig 1 and Fig 3 records at 0.
 *
 * <p>Not here: t_L and t_S (the rate trace of ART-paqy.1).
 */
final class Rdr097Scorer {

    private Rdr097Scorer() {}

    enum Tier { REST, ROBUST }

    /** Where records come from: null when a run has none. */
    @FunctionalInterface
    interface Records {
        Rdr097Record get(String stim, Start start, double peak);

        static Records disk(Path root, String setting) {
            return (stim, start, peak) -> Rdr097Record.find(root, setting, stim, peak, start);
        }
    }

    /** A criterion at one start: whether it is met, and its value (NaN when the run did not converge or is missing). */
    record StartScore(Tri met, double value) {}

    /** One criterion (a measure on one figure or one guard criterion): its four starts and both tier verdicts. */
    record CriterionScore(Criterion criterion, Map<Start, StartScore> starts, int[] counting, Tri rest, Tri robust) {
        Tri tier(Tier t) { return t == Tier.REST ? rest : robust; }
    }

    /** A measure: its criteria (two for S1, S2, R1, R2) and the verdict at each tier, met when every part is. */
    record MeasureScore(Measure measure, List<CriterionScore> parts, Tri rest, Tri robust) {
        Tri tier(Tier t) { return t == Tier.REST ? rest : robust; }
    }

    record Score(String setting, double peak, Map<Measure, MeasureScore> measures, double attentionGain, Tri modulation) {
        Tri tier(Measure m, Tier t) { return measures.get(m).tier(t); }
    }

    /** Whether the stimulus is run with attention on (and so at the peak under test). */
    static boolean attentionOn(String stim) { return stim.equals("FIG4") || stim.equals("FIG5") || stim.equals(Rdr097Runner.BLANK.name()); }

    private static double peakOf(String stim, double peak) { return attentionOn(stim) ? peak : 0; }

    private static final Start[] ALL = Start.values();

    static Score score(Records records, String setting, double peak) {
        var measures = new EnumMap<Measure, MeasureScore>(Measure.class);
        for (Measure m : Measure.values()) {
            var parts = new ArrayList<CriterionScore>();
            for (Criterion c : Rdr097Measures.CRITERIA) if (c.measure() == m) parts.add(criterion(records, c, peak));
            Tri rest = Tri.YES, robust = Tri.YES;
            for (var p : parts) {
                rest = rest.and(p.rest());
                robust = robust.and(p.robust());
            }
            measures.put(m, new MeasureScore(m, List.copyOf(parts), rest, robust));
        }
        return new Score(setting, peak, measures, attentionGain(records, peak), modulation(records, peak));
    }

    static Score score(Path root, String setting, double peak) { return score(Records.disk(root, setting), setting, peak); }

    private static CriterionScore criterion(Records records, Criterion c, double peak) {
        var starts = new EnumMap<Start, StartScore>(Start.class);
        for (Start s : ALL) starts.put(s, startScore(records, c, s, peak));
        int[] counting = Rdr097Starts.COUNTING.get(c.group());
        var countingVerdicts = new LinkedHashMap<Integer, Tri>();
        for (int k : counting) countingVerdicts.put(k, starts.get(Start.ofIndex(k)).met());
        Tri rest = Rdr097Measures.restTier(starts.get(Start.REST).met());
        return new CriterionScore(c, starts, counting, rest, Rdr097Measures.robustTier(rest, countingVerdicts));
    }

    private static StartScore startScore(Records records, Criterion c, Start start, double peak) {
        var got = new LinkedHashMap<String, Rdr097Record>();
        boolean missing = false;
        for (String stim : c.stims()) {
            var r = records.get(stim, start, peakOf(stim, peak));
            if (r == null) missing = true;
            else got.put(stim, r);
        }
        // a run that is on disk and did not converge decides NO whatever else is missing: the start cannot meet
        for (var r : got.values()) if (!r.converged()) return new StartScore(Tri.NO, Double.NaN);
        if (missing) return new StartScore(Tri.UNKNOWN, Double.NaN);
        Eval e = Rdr097Measures.evaluate(c, stim -> got.get(stim).cells());
        // a converged run whose reading is NaN has a field the record does not hold (an imported RDR-096 start record has V1's readout
        // only): the start is not decided, and is not read as a failure
        if (Double.isNaN(e.value())) return new StartScore(Tri.UNKNOWN, Double.NaN);
        return new StartScore(Tri.of(e.met()), e.value());
    }

    /** A: G4(a) with attention on minus off, both from rest; NaN when either run is missing or did not converge. */
    static double attentionGain(Records records, double peak) {
        var on = records.get("FIG4", Start.REST, peak);
        var off = records.get("FIG4_ATT_OFF", Start.REST, 0);
        if (on == null || off == null || !on.converged() || !off.converged()) return Double.NaN;
        return Rdr097Measures.attentionGain(on.cells().v1(), off.cells().v1());
    }

    /** The modulation check at this peak: the blank stimulus from rest, converged, z at or below 0.2 at every cell. */
    static Tri modulation(Records records, double peak) {
        var r = records.get(Rdr097Runner.BLANK.name(), Start.REST, peak);
        if (r == null) return Tri.UNKNOWN;
        return Tri.of(Rdr097Measures.modulationMet(r.converged(), r.zMaxV1(), r.zMaxV2()));
    }

    // ---------------------------------------------------------------- the guard

    static final List<Measure> GUARD = List.of(Measure.G1, Measure.G2, Measure.G3);

    /**
     * The guard for an outcome claimed at a tier (RDR-097 Technical Design). The rest-tier guard always applies, since
     * every outcome that names a setting is guarded by the criteria the printed model meets from rest; a robust-tier
     * claim adds the robust-tier guard. A setting that breaks G1 or G3 at rest therefore fails the guard for a robust
     * claim even when it meets G2 at the robust tier. NO when any required criterion is not met at either tier;
     * otherwise UNKNOWN while either tier is not yet decided. Scoring an outcome calls this, not {@link #guardPreserved}.
     */
    static Tri guard(Score setting, Score printed, Tier claimed) {
        Tri rest = guardPreserved(setting, printed, Tier.REST);
        return claimed == Tier.REST ? rest : rest.and(guardPreserved(setting, printed, Tier.ROBUST));
    }

    /**
     * The guard at one tier, the building block of {@link #guard}: every one of G1 to G3 that the printed model meets at
     * that tier is still met by the setting at that tier. NO when a criterion the printed model meets is not met;
     * UNKNOWN when that is not yet decided. Alone it does not guard a robust-tier claim at rest.
     */
    static Tri guardPreserved(Score setting, Score printed, Tier tier) {
        Tri out = Tri.YES;
        for (Measure g : GUARD) {
            Tri was = printed.tier(g, tier), now = setting.tier(g, tier);
            Tri ok;
            if (now == Tri.YES || was == Tri.NO) ok = Tri.YES; // met, or nothing was required
            else if (was == Tri.YES) ok = now;                 // required: not met or not known
            else ok = Tri.UNKNOWN;                             // the printed model's own verdict is not known
            out = out.and(ok);
        }
        return out;
    }

    // ---------------------------------------------------------------- the report

    private static String num(double v) { return Double.isNaN(v) ? "-" : String.format(Locale.ROOT, "%.4f", v); }

    /** Every measure at both tiers, with the value at each start (a * marks a start that does not count toward the robust tier). */
    static String report(Score s) {
        var sb = new StringBuilder();
        sb.append(String.format(Locale.ROOT, "setting %s, attention peak %s%n", s.setting(), s.peak()));
        sb.append(String.format(Locale.ROOT, "%-5s %-7s %-7s%n", "", "rest", "robust"));
        for (Measure m : Measure.values()) {
            var ms = s.measures().get(m);
            sb.append(String.format(Locale.ROOT, "%-5s %-7s %-7s%n", m, ms.rest(), ms.robust()));
            for (var p : ms.parts()) {
                sb.append("  ").append(p.criterion().id()).append(": ");
                for (Start st : Start.values()) {
                    var v = p.starts().get(st);
                    boolean counts = st == Start.REST;
                    for (int k : p.counting()) if (k == st.index()) counts = true;
                    sb.append(st.id()).append(counts ? " " : "* ").append(num(v.value())).append(' ').append(v.met()).append("; ");
                }
                sb.append("rest tier ").append(p.rest()).append(", robust tier ").append(p.robust()).append('\n');
            }
        }
        sb.append("A (diagnosis only, from rest) ").append(num(s.attentionGain())).append('\n');
        sb.append("modulation check ").append(s.modulation()).append('\n');
        return sb.toString();
    }
}
