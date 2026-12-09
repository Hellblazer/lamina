// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome;
import com.hellblazer.lamina.cortical.laminart.Rdr096Step0.Run;
import com.hellblazer.lamina.cortical.laminart.Rdr097Phase2.P2Setting;
import com.hellblazer.lamina.cortical.laminart.Rdr097Runner.Setting;
import com.hellblazer.lamina.cortical.laminart.Rdr098Stability.Copy;
import com.hellblazer.lamina.cortical.laminart.Rdr098Stability.Stepper;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * The 19 saved rest end states of RDR-098 Phase 0 step 2 (ART-3kvd.1.9), and how to load one into a {@link Stepper} the
 * stability check can continue. Nothing here runs a circuit to convergence; it reads the files RDR-096 and RDR-097 left.
 *
 * <ul>
 *   <li>{@code printed-fig45}: the printed circuit's FIG4 and FIG5 rest states, RDR-096 Step 0
 *       ({@code docs/laminart/rdr-096/step0/printed/CENTRE}); RDR-097's {@code p2-printed} holds none.</li>
 *   <li>{@code rdr097-v2}: RDR-097's five V2 settings ({@link #V2_SETTINGS}) on FIG4 and FIG5 with attention on (0.02), rest
 *       ({@code docs/laminart/rdr-097/runs/<setting>/FIG{4,5}.p0.02.rest.fp64-state.gz}); the circuit of each is rebuilt from
 *       {@link Rdr097Phase2}'s own setting, and the record's fingerprint must equal it.</li>
 *   <li>{@code printed-fig13}: the printed circuit's seven Fig 1 and Fig 3 rest states, RDR-096 Step 0.</li>
 * </ul>
 *
 * A state is continued at the dt its record vouches for ({@link Rdr098Stability#continuationDt}), so a state saved by a run
 * with another step, or after a stiffness halving, throws rather than being checked at the wrong dt.
 */
final class Rdr098Saved {

    private Rdr098Saved() {}

    /** The step-1 check's measured reach (ledger, {@code phase0/controls/reach.txt}): the slowest synthetic e-fold read unstable. */
    static final double MEASURED_REACH = 475;

    static final Path ROOT_096 = Rdr096Step0.ROOT;
    static final Path ROOT_097 = Rdr097Runner.ROOT;

    /** RDR-097's five V2 settings the RDR names: V2 T+ 0.8, 0.9 and 1.0, H_V2 0.7 and 0.8. */
    static final List<String> V2_SETTINGS = List.of("p2-tplus-0.8", "p2-tplus-0.9", "p2-tplus-1.0", "p2-hv2-0.7", "p2-hv2-0.8");

    static final List<String> FIG45 = List.of("FIG4", "FIG5");

    /** The printed model's seven Fig 1 and Fig 3 stimuli (the order the bead gives). */
    static final List<String> FIG13 = List.of("FIG1_HIGH_ALONE", "FIG1_HIGH_FLANKERS", "FIG1_LOW_ALONE", "FIG1_LOW_FLANKERS", "FIG3A", "FIG3B", "FIG3C");

    /** What a run's record says about the state it saved. */
    record Recorded(Outcome outcome, double t, double dt, int halvings, double zMaxV1, double zMaxV2) {}

    /**
     * One saved state. {@code printedRun} is set for an RDR-096 state, {@code setting} for an RDR-097 one; exactly one.
     * {@code peak} is the attention peak the run used.
     */
    record Case(String id, String group, String stim, double peak, String settingLabel, Run printedRun, Setting setting) {

        Case {
            if ((printedRun == null) == (setting == null)) throw new IllegalArgumentException("a case is an RDR-096 run or an RDR-097 setting, not both");
        }

        Path stateFile() {
            return printedRun != null ? printedRun.state(ROOT_096) : Rdr097Record.state(ROOT_097, setting.label(), stim, peak, Rdr097Starts.Start.REST);
        }

        Path recordFile() {
            return printedRun != null ? printedRun.record(ROOT_096) : Rdr097Record.record(ROOT_097, setting.label(), stim, peak, Rdr097Starts.Start.REST);
        }

        /** The mirror pairing of Figs 4 and 5, by stimulus name. */
        boolean mirrored() { return Rdr098Stability.mirrored(stim); }

        /** The record on disk, read. */
        Recorded recorded() {
            if (printedRun != null) {
                var s = Rdr096Step0.readSummary(recordFile());
                return new Recorded(s.outcome(), s.t(), s.dt(), s.halvings(), Double.NaN, Double.NaN);
            }
            var r = Rdr097Record.read(recordFile());
            return new Recorded(r.outcome(), r.t(), r.dt(), r.halvings(), r.zMaxV1(), r.zMaxV2());
        }

        /** The dt the state is continued at: the record's, which must be the run's with no halving. */
        double dt() {
            var r = recorded();
            return Rdr098Stability.continuationDt(r.dt(), r.halvings());
        }

        /** A fresh copy of the circuit at rest on this stimulus: what a run starts from, and what {@link Copy#copy()} loads a state into. */
        LaminartEquations blank() {
            if (printedRun != null) return Rdr096Step0.Model.REAL.build(printedRun);
            return setting.circuit().build(Rdr096Step0.stim(stim), peak);
        }

        /**
         * The copy holding the saved state. For an RDR-097 state the record's circuit fingerprint must be the setting's, so the
         * circuit rebuilt here is the one the run was made on; a state of a run that did not converge is refused.
         */
        LaminartEquations loaded() {
            var rec = recorded();
            if (rec.outcome() != Outcome.CONVERGED) throw new IllegalStateException(id + ": the run ended " + rec.outcome() + ", its state is not an end state at the stop rate");
            if (printedRun == null) return loadRdr097(setting, Rdr096Step0.stim(stim), peak, ROOT_097);
            var eq = blank();
            Rdr096Step0.readState(stateFile(), printedRun, eq);
            eq.loadState(eq);
            return eq;
        }

        /** The saved state as a {@link Stepper} for {@link Rdr098Stability#check}. */
        Stepper stepper() {
            Supplier<LaminartEquations> blank = this::blank;
            return new Copy(loaded(), blank, mirrored());
        }
    }

    private static Case printed(String group, String stim) {
        return new Case("printed-" + stim, group, stim, Rdr096Step0.stim(stim).attPeak(), "printed",
                        Rdr096Step0.printedRun(Bin.CENTRE, Rdr096Step0.stim(stim), Rdr096Step0.DEFAULT_PAD), null);
    }

    private static Case v2(P2Setting s, String stim) {
        return new Case(s.label() + "-" + stim, "rdr097-v2", stim, Rdr097Phase2.PEAK, s.label(), null, s.setting());
    }

    /** The 19 states, in the order the bead gives them: printed FIG4 and FIG5, the ten V2 states, the seven Fig 1 and Fig 3 states. */
    static List<Case> cases() {
        var l = new ArrayList<Case>();
        for (String s : FIG45) l.add(printed("printed-fig45", s));
        for (String label : V2_SETTINGS) {
            var p2 = Rdr097Phase2.all().stream().filter(x -> x.label().equals(label)).findFirst()
                                 .orElseThrow(() -> new IllegalStateException("Rdr097Phase2 has no setting " + label));
            for (String s : FIG45) l.add(v2(p2, s));
        }
        for (String s : FIG13) l.add(printed("printed-fig13", s));
        return List.copyOf(l);
    }

    /**
     * The rest end state of an RDR-097 run of {@code setting} on {@code stim} at {@code peak} under {@code root}, loaded into
     * a fresh copy of the setting's circuit ({@link LaminartEquations#loadState} rebuilds what is not saved). The record's
     * circuit fingerprint must be the setting's, so the circuit rebuilt here is the one the run was made on.
     */
    static LaminartEquations loadRdr097(Setting setting, Rdr096Step0.Stim stimulus, double peak, Path root) {
        String stim = stimulus.name();
        var eq = setting.circuit().build(stimulus, peak);
        var start = Rdr097Starts.Start.REST;
        String want = Rdr097Runner.fingerprint(setting, eq), got = Rdr097Record.read(Rdr097Record.record(root, setting.label(), stim, peak, start)).circuit();
        if (!want.equals(got)) throw new IllegalStateException(setting.label() + "/" + stim + ": the record was run on " + got + ", the setting now builds " + want);
        Rdr097Record.readState(Rdr097Record.state(root, setting.label(), stim, peak, start), Rdr097Record.key(setting.label(), stim, peak, start), eq);
        eq.loadState(eq);
        return eq;
    }

    // ---------------------------------------------------------------- the diagnostic N

    /** N from a loaded state: V1 layer 2/3 z at readout cells 44 to 46, signed, mean of rows 5 and 6, both planes ({@link LaminartReadout#signedN}). */
    static LaminartReadout.N readN(LaminartEquations eq) {
        int n = eq.rows * eq.cols, cols = eq.cols;
        double[] z = eq.v1.z;
        return LaminartReadout.signedN(eq.rows, cols, (r, c, k) -> z[k * n + r * cols + c]);
    }

    /** N as text, one line per cell: {@code cell, horizontal, vertical}. */
    static String nText(LaminartReadout.N n) {
        var sb = new StringBuilder("cell\thorizontal-plane z\tvertical-plane z\n");
        for (int i = 0; i < LaminartReadout.N_CELLS; i++) {
            sb.append(LaminartReadout.N_CELL0 + i).append('\t').append(n.horizontal()[i]).append('\t').append(n.vertical()[i]).append('\n');
        }
        return sb.toString();
    }

    static boolean isFig45(Case c) { return c.stim().equals("FIG4") || c.stim().equals("FIG5"); }
}
