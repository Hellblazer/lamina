// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome;
import com.hellblazer.lamina.cortical.laminart.Rdr096Step0.Stim;
import com.hellblazer.lamina.cortical.laminart.Rdr097Phase0Verdicts.P0;
import com.hellblazer.lamina.cortical.laminart.Rdr097Phase0Verdicts.P3;
import com.hellblazer.lamina.cortical.laminart.Rdr097Phase0Verdicts.P4;
import com.hellblazer.lamina.cortical.laminart.Rdr097Phase0Verdicts.P5;
import com.hellblazer.lamina.cortical.laminart.Rdr097Phase0Verdicts.Step5;
import com.hellblazer.lamina.cortical.laminart.Rdr097Phase0Verdicts.Step6Result;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Scores what is on disk of RDR-097 Phase 0 and writes {@code scores/<dir>.txt} for each step's directory
 * (docs/laminart/rdr-097/ledger.md, Output layout). It reads the records under {@code runs/} (and, for step 0, the
 * committed RDR-096 records through {@link Rdr097Baseline}) and runs nothing. A run that is not on disk is reported as
 * not run and its verdict is not given; a verdict the RDR leaves open ({@code NOT_EVALUABLE}, {@code PENDING}) is named
 * with the board ask it needs. The verdict rules are {@link Rdr097Phase0Verdicts}'.
 */
final class Rdr097Phase0Report {

    private Rdr097Phase0Report() {}

    static final Path SCORES = Path.of("docs", "laminart", "rdr-097", "scores");

    private static String f(String fmt, Object... a) { return String.format(Locale.ROOT, fmt, a); }

    private static String v(double x) { return Double.isNaN(x) ? "-" : f("%.6f", x); }

    private static String rate(double x) { return Double.isNaN(x) ? "-" : f("%.3e", x); }

    private static String t(double x) { return Double.isNaN(x) ? "none in the window" : f("%.1f", x); }

    private static Rdr097Record rest(Path root, String setting, String stim) {
        return Rdr097Record.find(root, setting, stim, Rdr097Phase0.PEAK, Start.REST);
    }

    private static String notRun(Path root, String setting, String stim, Start start) {
        return "not run yet: no record at " + Rdr097Record.record(root, setting, stim, Rdr097Phase0.PEAK, start) + "\n";
    }

    /** How a run ended: outcome, t, final dt and the stiffness-restart count. */
    private static String ended(Rdr097Record r) {
        return f("%s, t %.1f, dt %.6f, %d stiffness restart(s)%s", r.outcome(), r.t(), r.dt(), r.halvings(), r.rerun() ? ", rerun to 40000" : "");
    }

    private static double s1(Rdr097Record r) { return Rdr097Measures.spread(r.cells().v1()); }

    private static double s2(Rdr097Record r) { return Rdr097Measures.spread(r.cells().v2()); }

    private static double r1(Rdr097Record r) { return Rdr097Measures.asymmetry(r.cells().v1Row5(), r.cells().v1Row6(), Rdr097Measures.FIG4_LINE); }

    private static double r2(Rdr097Record r) { return Rdr097Measures.asymmetry(r.cells().v2Row5(), r.cells().v2Row6(), Rdr097Measures.FIG4_LINE); }

    /** The printed model from rest on a figure, read from the committed RDR-096 record and saved end state: the reference for steps 1 and 2. */
    private static String printedRest(Stim stim) {
        var p = Rdr097Baseline.rest(Rdr096Step0.ROOT, stim);
        return f("printed model from rest, RDR-096 record: %s; S1 = %s, S2 = %s", ended(p), v(s1(p)), v(s2(p)));
    }

    // ---------------------------------------------------------------- step 0

    static String step0(Path root) {
        var imported = Rdr097Baseline.imported();
        var records = Rdr097Baseline.combined(imported, root, Rdr097Phase0.STEP0);
        var sb = new StringBuilder("RDR-097 Phase 0 step 0: the printed model's baseline (T+ 0.625, PRINTED, reading CENTRE), attention peak "
                                   + Rdr097Phase0.PEAK + "\n");
        sb.append("Sources: from rest and for the other stimuli's starts, the committed RDR-096 records (docs/laminart/rdr-096/step0/printed/CENTRE,"
                  + " probes/bistability/CENTRE; V2 and the rows of the rest runs from the saved end states); for Fig 4 and Fig 5 starts 1 to 3,"
                  + " the re-runs under runs/").append(Rdr097Phase0.STEP0).append(" where on disk. No printed run from rest is made.\n");
        int on = 0;
        var checks = new StringBuilder();
        for (Stim stim : Rdr097Phase0.fig45()) {
            for (Start start : Rdr097Phase0.PROBE_STARTS) {
                var run = Rdr097Record.find(root, Rdr097Phase0.STEP0, stim.name(), Rdr097Phase0.PEAK, start);
                if (run == null) {
                    checks.append("  ").append(stim.name()).append(' ').append(start.id()).append(": not run yet\n");
                    continue;
                }
                on++;
                var c = Rdr097Baseline.check(imported.get(stim.name(), start, Rdr097Phase0.PEAK), run);
                checks.append(f("  %s %s: outcome %s (run) against %s (record), restarts %d against %d, t %.1f against %.1f, largest V1 readout difference %.3e -> %s%n",
                                stim.name(), start.id(), run.outcome(), imported.get(stim.name(), start, Rdr097Phase0.PEAK).outcome(), run.halvings(),
                                imported.get(stim.name(), start, Rdr097Phase0.PEAK).halvings(), c.runT(), c.committedT(), c.maxDiff(),
                                c.same() ? "SAME" : "DIFFERENT: stop and report"));
            }
        }
        sb.append("Re-runs on disk: ").append(on).append(" of 6.\n");
        sb.append("Determinism check (a re-run start against the committed start record it repeats; same means the same outcome and restart count and V1's readout within ")
          .append(Rdr097Baseline.SAME_READOUT).append("):\n").append(checks);
        if (on < 6) sb.append("Until all six are on disk, S2, R1 and R2 at the missing starts read UNKNOWN, and a tier that depends on them with it.\n");
        sb.append('\n').append(Rdr097Scorer.report(Rdr097Scorer.score(records, "printed baseline", Rdr097Phase0.PEAK)));
        sb.append("\nEvery start's outcome (source: record = committed RDR-096 record, run = step 0 re-run)\n");
        sb.append(f("%-20s %-7s %-14s %10s %9s %6s  %s%n", "stimulus", "start", "outcome", "t", "restarts", "rerun", "source"));
        for (Stim stim : Rdr096Step0.CALIBRATION) {
            double peak = Rdr097Runner.effectivePeak(stim, Rdr097Phase0.PEAK);
            for (Start start : Start.values()) {
                var r = records.get(stim.name(), start, peak);
                if (r == null) {
                    sb.append(f("%-20s %-7s missing%n", stim.name(), start.id()));
                    continue;
                }
                sb.append(f("%-20s %-7s %-14s %10.1f %9d %6s  %s%n", stim.name(), start.id(), r.outcome(), r.t(), r.halvings(), r.rerun() ? "yes" : "no",
                            r.setting().equals(Rdr097Baseline.SETTING) ? "record" : "run"));
            }
        }
        return sb.toString();
    }

    /**
     * The baseline's gaps: once all six step-0 re-runs are on disk, the baseline is complete, so each of these is a defect and is named
     * here: a measure that reads UNKNOWN at either tier, and a start of Fig 4 or Fig 5 (starts 1 to 3) that reads UNKNOWN for a
     * criterion, which a tier decided NO by another start can hide. Fewer than six on disk is a partial baseline and has no gaps to
     * report; the step-0 text says which starts wait.
     */
    static java.util.List<String> baselineGaps(Path root) {
        var records = Rdr097Baseline.combined(Rdr097Baseline.imported(), root, Rdr097Phase0.STEP0);
        for (Stim stim : Rdr097Phase0.fig45()) {
            for (Start start : Rdr097Phase0.PROBE_STARTS) {
                if (Rdr097Record.find(root, Rdr097Phase0.STEP0, stim.name(), Rdr097Phase0.PEAK, start) == null) return java.util.List.of();
            }
        }
        var score = Rdr097Scorer.score(records, "printed baseline", Rdr097Phase0.PEAK);
        var gaps = new java.util.ArrayList<String>();
        for (var ms : score.measures().values()) {
            for (var tier : Rdr097Scorer.Tier.values()) {
                if (ms.tier(tier) == Rdr097Measures.Tri.UNKNOWN) {
                    gaps.add(ms.measure() + " at the " + tier.name().toLowerCase(Locale.ROOT) + " tier is UNKNOWN with all six re-runs on disk");
                }
            }
            for (var p : ms.parts()) {
                if (!Rdr097Baseline.RERUN.contains(p.criterion().group())) continue;
                for (var e : p.starts().entrySet()) {
                    if (e.getKey().probe() && e.getValue().met() == Rdr097Measures.Tri.UNKNOWN) {
                        gaps.add(p.criterion().id() + " " + e.getKey().id() + " is UNKNOWN with all six re-runs on disk");
                    }
                }
            }
        }
        return gaps;
    }

    // ---------------------------------------------------------------- step 1

    static String step1(Path root) {
        var sb = new StringBuilder("RDR-097 Phase 0 step 1: V21 = 0 (V2 still coupled), attention on (peak " + Rdr097Phase0.PEAK + "), from rest\n"
                                   + "Rule: S1 < 0.02 and S2 >= 0.02 on a figure: P0 holds there. S1 >= 0.02 on either figure: V1 has its own spread (the RDR is"
                                   + " revised for V1 levers, Alternative 3, and re-gated before Phase 2; no outcome is recorded). S1 < 0.02 and S2 < 0.02: neither"
                                   + " area spreads without the coupling; record it and proceed.\n");
        var verdicts = new LinkedHashMap<String, P0>();
        var outcomes = new LinkedHashMap<String, Outcome>();
        for (Stim stim : Rdr097Phase0.fig45()) {
            var r = rest(root, Rdr097Phase0.STEP1, stim.name());
            sb.append('\n').append(stim.name()).append(": ");
            if (r == null) {
                sb.append(notRun(root, Rdr097Phase0.STEP1, stim.name(), Start.REST));
                continue;
            }
            var p = Rdr097Phase0Verdicts.p0(r.outcome(), s1(r), s2(r));
            verdicts.put(stim.name(), p);
            outcomes.put(stim.name(), r.outcome());
            sb.append(ended(r)).append(f("%nS1 = %s, S2 = %s -> %s%n", v(s1(r)), v(s2(r)), describe(p, r.outcome())));
            sb.append("  ").append(printedRest(stim)).append('\n');
        }
        if (verdicts.size() == 2) {
            long spreads = verdicts.values().stream().filter(p -> p == P0.V1_SPREADS).count();
            boolean notConverged = verdicts.containsValue(P0.NOT_CONVERGED);
            if (spreads > 0) {
                sb.append("\nBRANCH: S1 >= 0.02 on at least one figure: the RDR takes Alternative 3 (revised for V1 levers, re-gated before Phase 2); no outcome is recorded;"
                          + " ART-paqy.8 stays open so Phase 2 stays blocked.\n");
            } else if (notConverged) {
                sb.append("\nBRANCH: not decided: ").append(notConvergedFigures(verdicts, outcomes))
                  .append(" The other figure, if it converged, has S1 < 0.02. Read as written, the Failure Modes rule would put a run that did not converge on the"
                          + " Alternative 3 side, but that is a reading of a run with no S1, and it is not applied here.\n");
            } else {
                sb.append("\nNo figure has a V1 spread: proceed (P0 holds where S2 >= 0.02, neither area spreads where both are below).\n");
            }
            if (notConverged) {
                sb.append("NOTE: a figure's run did not converge (").append(notConvergedFigures(verdicts, outcomes))
                  .append(") and so has no reading of S1 or S2 under the V21 = 0 circuit. BOARD ASK for Sam: the RDR gives no rule for it beyond the Failure Modes"
                          + " reading, and a board ask to Sam is required before the verdict is used.\n");
            }
        } else {
            sb.append("\nBRANCH: not decided until both runs are on disk.\n");
        }
        return sb.toString();
    }

    private static String notConvergedFigures(Map<String, P0> verdicts, Map<String, Outcome> outcomes) {
        var out = new StringBuilder();
        for (var e : verdicts.entrySet()) {
            if (e.getValue() != P0.NOT_CONVERGED) continue;
            if (!out.isEmpty()) out.append("; ");
            out.append(e.getKey()).append(" not converged (outcome ").append(outcomes.get(e.getKey())).append(')');
        }
        return out.append('.').toString();
    }

    private static String describe(P0 p, Outcome outcome) {
        return switch (p) {
            case HOLDS -> "P0 HOLDS (V1 does not spread by itself and V2 still does)";
            case V1_SPREADS -> "V1 SPREADS (S1 >= 0.02): V1 has its own spread";
            case NEITHER_SPREADS -> "NEITHER SPREADS (S1 < 0.02 and S2 < 0.02 without the coupling)";
            case NOT_CONVERGED -> "not converged (outcome " + outcome + "): no reading of S1 or S2 that the RDR's bars apply to; flagged for a board ask";
        };
    }

    // ---------------------------------------------------------------- step 2

    static String step2(Path root) {
        var sb = new StringBuilder("RDR-097 Phase 0 step 2: Fig 4 padded by 12 empty columns beyond each edge (attention centre moved 12 columns, cells renumbered so 1 to 51 keep"
                                   + " their meaning), printed model, attention on (peak " + Rdr097Phase0.PEAK + "), from rest\n"
                                   + "Rule: P3 holds if S1 and S2 both fall below 0.02; otherwise P3 does not hold on this test.\n");
        var r = rest(root, Rdr097Phase0.STEP2, "FIG4");
        if (r == null) return sb.append(notRun(root, Rdr097Phase0.STEP2, "FIG4", Start.REST)).toString();
        var p = Rdr097Phase0Verdicts.p3(r.outcome(), s1(r), s2(r));
        sb.append("FIG4 padded: ").append(ended(r)).append(f("%nS1 = %s, S2 = %s -> P3 %s%n", v(s1(r)), v(s2(r)), p == P3.HOLDS ? "HOLDS (the runaway is seeded by the grid edge)" : "DOES NOT HOLD on this test"));
        sb.append("  ").append(printedRest(Rdr097Phase0.FIG4)).append('\n');
        if (r.outcome() != Outcome.CONVERGED) {
            sb.append("NOTE: the run did not converge by t = 40000; by the Failure Modes rule it meets no measure, so P3 does not hold on it. Raise it with Sam before it is used.\n");
        }
        sb.append("The pad adds columns only: the grid's row edges remain (rows 0 and 11 still border the outside), so this removes the column-edge effect and not the row-edge one.\n");
        return sb.toString();
    }

    // ---------------------------------------------------------------- step 3

    static String step3(Path root) {
        var sb = new StringBuilder("RDR-097 Phase 0 step 3: time course of the printed Fig 4 run from rest, attention on (peak " + Rdr097Phase0.PEAK
                                   + "), readout and per-cell rate sampled every 10 time units up to t = 10000\n"
                                   + "t_L: first sample at which every rate on cells 6 to 43 is at most 1e-7, read two ways: (a) grid rows 5 and 6 only (the cells the line"
                                   + " occupies), (b) every row of those columns. t_S: first sample at which S1 exceeds 0.02. P4 holds if t_S > t_L.\n");
        var r = rest(root, Rdr097Phase0.STEP3, "FIG4");
        if (r == null || !Files.exists(Rdr097Phase0.timecourse(root))) {
            return sb.append(r == null ? notRun(root, Rdr097Phase0.STEP3, "FIG4", Start.REST)
                                       : "not run yet: no time course at " + Rdr097Phase0.timecourse(root) + "\n").toString();
        }
        var tr = Rdr097Phase0.readTimecourse(root);
        sb.append("FIG4: ").append(ended(r)).append(f("%n%d samples, t %.1f to %.1f%n", tr.t().length, tr.t().length == 0 ? Double.NaN : tr.t()[0],
                                                       tr.t().length == 0 ? Double.NaN : tr.t()[tr.t().length - 1]));
        String defect = Rdr097Phase0.windowDefect(tr.t(), r.dt());
        if (defect != null) {
            sb.append("P4: NOT_EVALUABLE: the series is not the declared window (").append(defect)
              .append("), so t_L and t_S are not read from it and the RDR gives no rule. Board ask for Sam before it is used.\n");
            if (r.outcome() != Outcome.CONVERGED) sb.append("NOTE: the run's outcome is ").append(r.outcome()).append(", not CONVERGED.\n");
            return sb.toString();
        }
        double tLa = Rdr097Phase0Verdicts.tL(tr.t(), tr.rows56()), tLb = Rdr097Phase0Verdicts.tL(tr.t(), tr.allRows()), tS = Rdr097Phase0Verdicts.tS(tr.t(), tr.s1());
        sb.append("t_L (a) rows 5 and 6: ").append(t(tLa)).append('\n');
        sb.append("t_L (b) every row:    ").append(t(tLb)).append('\n');
        sb.append("t_S:                  ").append(t(tS)).append('\n');
        var pa = Rdr097Phase0Verdicts.p4(tLa, tS);
        var pb = Rdr097Phase0Verdicts.p4(tLb, tS);
        var p = Rdr097Phase0Verdicts.p4(pa, pb);
        sb.append("P4 on reading (a): ").append(pa).append('\n');
        sb.append("P4 on reading (b): ").append(pb).append('\n');
        sb.append("P4: ").append(p).append(switch (p) {
            case HOLDS -> " (a readout when the line has settled would show no spread yet)\n";
            case DOES_NOT_HOLD -> "\n";
            case NOT_EVALUABLE -> ": t_L or t_S does not occur in the sampled window, so t_S > t_L has no value, and the RDR gives no rule for it. Board ask for Sam before it is used.\n";
            case PENDING -> pa == P4.NOT_EVALUABLE || pb == P4.NOT_EVALUABLE
                            ? ": reading " + (pa == P4.NOT_EVALUABLE ? "(a) is not evaluable (" + occurs(tLa, tS) + ")" : "(b) is not evaluable (" + occurs(tLb, tS) + ")")
                              + " while reading " + (pa == P4.NOT_EVALUABLE ? "(b) gives " + pb : "(a) gives " + pa)
                              + ". BOARD ASK for Sam: the RDR gives no rule for a reading with no t_L or t_S; P4 stays pending until he answers.\n"
                            : ": the two readings give different verdicts. BOARD ASK for Sam: which grid rows does \"every rate on cells 6 to 43\" mean? P4 stays pending until he answers.\n";
        });
        if (r.outcome() != Outcome.CONVERGED) sb.append("NOTE: the run's outcome is ").append(r.outcome()).append(", not CONVERGED; the trace is read as sampled.\n");
        return sb.toString();
    }

    private static String occurs(double tL, double tS) {
        return Double.isNaN(tL) && Double.isNaN(tS) ? "no t_L and no t_S in the window" : Double.isNaN(tL) ? "no t_L in the window" : "no t_S in the window";
    }

    // ---------------------------------------------------------------- step 4

    private static String line(String name, Rdr097Record r) {
        return f("%s: %s%nR1 = %s, R2 = %s, largest rate at the read time = %s%n", name, ended(r), v(r1(r)), v(r2(r)), rate(r.maxDxDt()));
    }

    static String step4(Path root) {
        var sb = new StringBuilder("RDR-097 Phase 0 step 4: symmetry of the Fig 4 field (printed model, symmetrised W, attention on (peak " + Rdr097Phase0.PEAK
                                   + "), from rest), each run to t = 40000 with LaminartRun.runAtT (outcome READ_AT_T; exempt from the non-convergence rule)\n"
                                   + "Rule: read the control (unperturbed) first. Its R2 >= 0.02: the copy splits the rows with no perturbation and symmetric kernels,"
                                   + " P5 is undecided whatever the perturbed run shows. Otherwise the perturbed run (V2 horizontal-plane z on grid row 5, cells 6 to 43,"
                                   + " raised by 1e-6 at t = 0) decides: R2 >= 0.02, P5 holds; R2 < 0.02 and largest rate <= 1e-7, the symmetric state is stable and the"
                                   + " printed model's asymmetry comes from the digitized W; R2 < 0.02 and largest rate > 1e-7, P5 is undecided.\n\n");
        var c = rest(root, Rdr097Phase0.STEP4_CONTROL, "FIG4");
        var p = rest(root, Rdr097Phase0.STEP4_PERTURBED, "FIG4");
        sb.append(c == null ? "control (unperturbed): " + notRun(root, Rdr097Phase0.STEP4_CONTROL, "FIG4", Start.REST) : line("control (unperturbed)", c));
        sb.append(p == null ? "perturbed: " + notRun(root, Rdr097Phase0.STEP4_PERTURBED, "FIG4", Start.REST) : line("perturbed", p));
        if (c == null || p == null) return sb.append("\nP5: not decided until both runs are on disk.\n").toString();
        boolean cRead = Rdr097Phase0.endedAtReadTime(c, Rdr097Phase0.STEP4_READ_T), pRead = Rdr097Phase0.endedAtReadTime(p, Rdr097Phase0.STEP4_READ_T);
        var v = Rdr097Phase0Verdicts.p5(cRead, r2(c), pRead, r2(p), p.maxDxDt());
        sb.append("\nP5: ").append(v).append(switch (v) {
            case HOLDS -> " (the symmetric state is unstable)\n";
            case STABLE -> " (the symmetric state is stable; the printed model's asymmetry comes from the digitized W)\n";
            case UNDECIDED_CONTROL_SPLITS -> ": the control's R2 is at or above 0.02, so P5 is undecided whatever the perturbed run shows. Open limit: no step separates rounding"
                                              + " seeding an unstable state from an asymmetric operation of the copy's own; this RDR adds none.\n";
            case UNDECIDED_MOVING -> ": the perturbed run is symmetric but still moving (largest rate above 1e-7)\n";
            case NOT_EVALUABLE -> ": " + notRead(c, p, cRead, pRead) + ", so there is no reading of R2 there. The RDR gives no rule; board ask for Sam before it is used.\n";
        });
        sb.append("Phase 2 step 5 (symmetrised W) runs unless P5 holds.\n");
        return sb.toString();
    }

    /** Which of the two step-4 runs has no reading at t = 40000 (outcome other than READ_AT_T, or t not within a step of 40000, or R2 NaN). */
    private static String notRead(Rdr097Record c, Rdr097Record p, boolean cRead, boolean pRead) {
        var parts = new java.util.ArrayList<String>();
        if (!cRead) parts.add(f("the control run was not read at t = 40000 (outcome %s, t %.1f)", c.outcome(), c.t()));
        else if (Double.isNaN(r2(c))) parts.add("the control run's R2 is NaN");
        if (!pRead) parts.add(f("the perturbed run was not read at t = 40000 (outcome %s, t %.1f)", p.outcome(), p.t()));
        else if (Double.isNaN(r2(p))) parts.add("the perturbed run's R2 is NaN");
        else if (Double.isNaN(p.maxDxDt())) parts.add("the perturbed run's largest rate is NaN");
        return String.join("; ", parts);
    }

    // ---------------------------------------------------------------- step 5

    private static double eval(Rdr097Measures.Measure m, String group, Rdr097Record r) {
        return Rdr097Measures.evaluate(Rdr097Measures.criterion(m, group), name -> r.cells()).value();
    }

    static String step5(Path root) {
        var sb = new StringBuilder("RDR-097 Phase 0 step 5: Fig 4, V21 = 0 (V2 still coupled), the reflecting boundary, the grid unpadded, attention on (peak "
                                   + Rdr097Phase0.PEAK + "), from rest\n"
                                   + "A confirmation: by the kernel support and the decoded state no edge reaches the tail, so S1 is expected to equal step 1's 0.0382 to within 0.001."
                                   + " A larger change is reported, and the rule decides as written. Rule: S1 < 0.02: V1's tail on Fig 4 is seeded by the grid's edges. S1 >= 0.02,"
                                   + " or a run that does not converge: the tail is V1's own. This step does not decide P3 and adds no protocol finding for O3.\n");
        var r = rest(root, Rdr097Phase0.STEP5, "FIG4");
        if (r == null) return sb.append(notRun(root, Rdr097Phase0.STEP5, "FIG4", Start.REST)).toString();
        double s1 = s1(r);
        var v = Rdr097Phase0Verdicts.step5(r.outcome(), s1);
        sb.append("FIG4: ").append(ended(r)).append('\n');
        if (v == Step5.NOT_CONVERGED) {
            sb.append("S1 = not read (the bar does not apply to a run that did not converge)\n");
        } else {
            sb.append(f("S1 = %s -> %s%n", v(s1), v == Step5.EDGE_SEEDED ? "SEEDED BY THE GRID'S EDGES (S1 < 0.02)" : "V1'S OWN (S1 >= 0.02)"));
            double change = Rdr097Phase0Verdicts.step5Change(s1);
            sb.append(Double.isNaN(change) ? "S1 minus 0.0382 = -: no value\n" : f("S1 minus 0.0382 = %+.6f", change)).append(Rdr097Phase0Verdicts.step5ChangeReported(s1)
                      ? Double.isNaN(change) ? "" : ": more than 0.001 from step 1's S1: reported; the edge argument (no edge reaches the tail) does not hold as stated, and the rule decides as written\n"
                      : ": within 0.001 of step 1's S1, as the edge argument expects\n");
        }
        var one = rest(root, Rdr097Phase0.STEP1, "FIG4");
        if (one != null) sb.append(f("  step 1's record on disk (V21 = 0, printed boundary): %s; S1 = %s%n", ended(one), v(s1(one))));
        sb.append(switch (v) {
            case EDGE_SEEDED -> "VERDICT: S1 < 0.02: V1's tail on Fig 4 is seeded by the grid's edges and not by V1's own balance: step 6 and Phase 2 steps 7 and 8 do not run,"
                                + " and Phase 2 runs steps 1 to 6 as accepted.\n";
            case V1_OWN -> "VERDICT: S1 >= 0.02: the tail is V1's own; step 6 runs.\n";
            case NOT_CONVERGED -> "VERDICT: the run did not converge (outcome " + r.outcome() + "), so the tail is V1's own; step 6 runs.\n";
        });
        return sb.toString();
    }

    // ---------------------------------------------------------------- step 6

    /** One run's reported quantities: S1, S2, R1, R2 and, on Fig 4, G4(a), V1's readout at cells 44 to 46 and the line-end level. */
    private static String quantities(Rdr097Record r, String group) {
        var sb = new StringBuilder(f("S1 = %s, S2 = %s, R1 = %s, R2 = %s", v(s1(r)), v(s2(r)), v(eval(Rdr097Measures.Measure.R1, group, r)),
                                     v(eval(Rdr097Measures.Measure.R2, group, r))));
        if (group.equals("FIG4")) {
            var v1 = r.cells().v1();
            sb.append(f("; G4(a) = %s; cells 44, 45, 46 = %s, %s, %s; line-end level = %s", v(eval(Rdr097Measures.Measure.G4A, group, r)),
                        v(Rdr097Measures.at(v1, 44)), v(Rdr097Measures.at(v1, 45)), v(Rdr097Measures.at(v1, 46)), v(Rdr097Measures.lineEnd(v1))));
        }
        return sb.toString();
    }

    static String step6(Path root) {
        var sb = new StringBuilder("RDR-097 Phase 0 step 6: V1 settings with V2's feedback removed (V21 = 0, V2 still coupled), Figs 4 and 5 (sixteen runs), attention on (peak "
                                   + Rdr097Phase0.PEAK + "), from rest, each lever alone; and three Fig 4 peak runs\n"
                                   + "Rule: a setting stops V1's own spread when S1 < 0.02 on both figures; a run that does not converge counts as not meeting. From each lever the first"
                                   + " setting in the order listed that stops it, the one nearest the printed value, is sent on to Phase 2 step 7, so at most two go on. Reported for diagnosis"
                                   + " with every run, deciding nothing: S2, R1 and R2, and on Fig 4 runs G4(a), V1's readout at cells 44, 45 and 46 (the paper's Fig 4c reads 0.026,"
                                   + " -0.002 and -0.039 there; the printed copy under V21 = 0 reads 0.142, 0.123 and 0.102) and the line-end level, V1's mean readout over cells 38 to 43"
                                   + " (0.28 to 0.35 per cell under V21 = 0, printed V1).\n");
        var five = rest(root, Rdr097Phase0.STEP5, "FIG4");
        boolean edgeSeeded = false;
        if (five != null && Rdr097Phase0Verdicts.step5(five.outcome(), s1(five)) == Step5.EDGE_SEEDED) {
            edgeSeeded = true;
        }
        var missing = new java.util.ArrayList<String>();
        var results = new java.util.ArrayList<Step6Result>();
        var all = Rdr097Phase0.step6Settings();
        for (var st : all) {
            sb.append('\n');
            var runs = new LinkedHashMap<String, Rdr097Record>();
            for (Stim stim : Rdr097Phase0.fig45()) {
                var r = rest(root, st.label(), stim.name());
                if (r == null) {
                    sb.append(st.label()).append(' ').append(stim.name()).append(": ").append(notRun(root, st.label(), stim.name(), Start.REST));
                    missing.add(st.label() + " " + stim.name());
                    continue;
                }
                runs.put(stim.name(), r);
                sb.append(st.label()).append(' ').append(stim.name()).append(": ").append(ended(r)).append("; ").append(quantities(r, stim.name())).append('\n');
            }
            if (runs.size() < 2) continue;
            var r4 = runs.get("FIG4");
            var r5 = runs.get("FIG5");
            boolean stops = Rdr097Phase0Verdicts.stopsSpread(r4.outcome(), s1(r4), r5.outcome(), s1(r5));
            results.add(new Step6Result(st, stops));
            sb.append(st.label()).append(stops ? ": STOPS V1'S SPREAD (S1 < 0.02 on both figures)\n" : ": does not stop V1's spread" + whyNot(r4, r5) + "\n");
        }
        sb.append("\nPeak runs (Fig 4, V21 = 0, printed V1, from rest): exempt from the modulation check, so no blank-stimulus run is made for them; they decide nothing.\n");
        var ref = rest(root, Rdr097Phase0.STEP1, "FIG4");
        sb.append(ref == null ? "  reference: step 1's Fig 4 run (same circuit, peak " + Rdr097Phase0.PEAK + ") is not on disk, so no comparison of the line-end level\n"
                              : f("  reference: step 1's Fig 4 run (same circuit, peak %s): S1 = %s, line-end level = %s%n", Rdr097Phase0.PEAK, v(s1(ref)),
                                  v(Rdr097Measures.lineEnd(ref.cells().v1()))));
        for (double peak : Rdr097Phase0.STEP6_PEAKS) {
            var r = Rdr097Record.find(root, Rdr097Phase0.STEP6_PEAK, "FIG4", peak, Start.REST);
            if (r == null) {
                sb.append("peak ").append(peak).append(": not run yet: no record at ").append(Rdr097Record.record(root, Rdr097Phase0.STEP6_PEAK, "FIG4", peak, Start.REST)).append('\n');
                continue;
            }
            sb.append("peak ").append(peak).append(": ").append(ended(r)).append("; ").append(quantities(r, "FIG4")).append('\n');
            if (ref != null && Rdr097Phase0Verdicts.tailFollowsLineLevel(r.outcome(), s1(r), Rdr097Measures.lineEnd(r.cells().v1()),
                                                                         Rdr097Measures.lineEnd(ref.cells().v1()))) {
                sb.append(f("  at peak %s: S1 below 0.02 and line-end level lower than step 1's at peak %s (%s against %s); observation only, decides nothing%n", peak,
                            Rdr097Phase0.PEAK, v(Rdr097Measures.lineEnd(r.cells().v1())), v(Rdr097Measures.lineEnd(ref.cells().v1()))));
            }
        }
        sb.append('\n');
        if (edgeSeeded) {
            return sb.append("VERDICT: step 5 found the tail seeded by the grid's edges: step 6 and Phase 2 steps 7 and 8 do not run.\n").toString();
        }
        if (!missing.isEmpty()) {
            sb.append("VERDICT: not decided until all sixteen lever runs are on disk (missing: ").append(String.join(", ", missing)).append(")\n");
            return sb.toString();
        }
        var selected = Rdr097Phase0Verdicts.toPhase2Step7(results);
        if (selected.isEmpty()) {
            sb.append("VERDICT: no setting stops V1's spread: Phase 2 steps 7 and 8 do not run.\n");
        } else {
            sb.append("VERDICT: goes to Phase 2 step 7: ").append(selected.stream().map(Rdr097Phase0.Step6Setting::text).collect(java.util.stream.Collectors.joining(", ")))
              .append(" (").append(selected.size()).append(selected.size() == 1 ? " setting" : " settings").append(").\n");
        }
        if (Rdr097Phase0Verdicts.uninformativeAboutHV1(results)) {
            sb.append("No H_V1 setting stops V1's spread: this step is uninformative about H_V1 (Decision Rationale).\n");
        }
        sb.append("No outcome is recorded from this step alone.\n");
        return sb.toString();
    }

    /** Why a setting does not stop the spread: the figure whose run did not converge or whose S1 is not below the bar. */
    private static String whyNot(Rdr097Record r4, Rdr097Record r5) {
        var why = new java.util.ArrayList<String>();
        for (var e : java.util.List.of(java.util.Map.entry("FIG4", r4), java.util.Map.entry("FIG5", r5))) {
            var r = e.getValue();
            if (r.outcome() != Outcome.CONVERGED) why.add(e.getKey() + " run did not converge (outcome " + r.outcome() + ")");
            else if (!(s1(r) < Rdr097Measures.SPREAD_BAR)) why.add(e.getKey() + " S1 = " + v(s1(r)) + " is not below 0.02");
        }
        return " (" + String.join("; ", why) + ")";
    }

    // ---------------------------------------------------------------- the files

    /** Every step's score text by the directory it is for. Step 4's two directories carry the same verdict, each with its own run first; so do step 6's nine, which read all nineteen runs. */
    static Map<String, String> all(Path root) {
        var m = new LinkedHashMap<String, String>();
        m.put(Rdr097Phase0.STEP0, step0(root));
        m.put(Rdr097Phase0.STEP1, step1(root));
        m.put(Rdr097Phase0.STEP2, step2(root));
        m.put(Rdr097Phase0.STEP3, step3(root));
        String s4 = step4(root);
        m.put(Rdr097Phase0.STEP4_CONTROL, s4);
        m.put(Rdr097Phase0.STEP4_PERTURBED, s4);
        m.put(Rdr097Phase0.STEP5, step5(root));
        String s6 = step6(root);
        for (var st : Rdr097Phase0.step6Settings()) m.put(st.label(), s6);
        m.put(Rdr097Phase0.STEP6_PEAK, s6);
        return m;
    }

    /** Writes {@code <scores>/<dir>.txt} for each step from the records under {@code root}; returns the files. */
    static java.util.List<Path> write(Path root, Path scores) {
        var out = new java.util.ArrayList<Path>();
        try {
            Files.createDirectories(scores);
            for (var e : all(root).entrySet()) {
                Path file = scores.resolve(e.getKey() + ".txt");
                Files.writeString(file, e.getValue());
                out.add(file);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return out;
    }
}
