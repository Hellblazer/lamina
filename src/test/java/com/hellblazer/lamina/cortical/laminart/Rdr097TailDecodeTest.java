// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The decode that chose RDR-097's V1 levers (Research Findings, "Phase 0 results: where V1's own spread comes from"),
 * enforced over the three committed end states: Phase 0 step 1 on Figs 4 and 5 (the printed model with V21 = 0, from
 * rest, peak 0.02) and the RDR-096 bistability variant on Fig 4 (T+ 1.0 on V2, from rest).
 *
 * <p>The tail is the readout cells past the last cell the line covers, on rows 5 and 6 of V1's horizontal plane: cells
 * 44 to 51 on Fig 4 (line to cell 43) and 42 to 51 on Fig 5 (its last dash is cells 38 to 41). The first tail cell is
 * read off the stimulus, not written in. There, eq 20's terms other than {@code sum H F(z)} (lateral input from the
 * line) and {@code sum_r T+ s} (the inhibitory term) are negligible: layer 4 {@code [y]+} and the attention term
 * {@code A_EXCIT att} are each at most 1e-12 (so {@code lambda [y]+} at most 1.5e-12). Eq 20,
 * {@code -z + (1 - z)(lambda [y]+ + hF + A_EXCIT att) - (z + psi) tpS}, then has the root
 * {@code z* = (hF - psi tpS) / (1 + hF + tpS)}, with {@code hF = sum H F(z)} and {@code tpS = sum_r T+ s}, and z sits
 * on it. Also, z there is above {@code F}'s threshold nowhere (z &lt; {@link LaminartEquations#THETA_F}), so F(z) = 0 on
 * the tail and hF at a tail cell is lateral input from line cells only.
 *
 * <p>Each state is loaded into the production {@link LaminartEquations} (the copy the run was made on), whose simple
 * cells and equilibria {@code loadState} reruns; {@code hF}, {@code s}, {@code T+}, {@code y} and {@code att} are read from that
 * copy. The test restates only eq 20's closed-form root, and checks the root against the class's own eq 20 by stepping
 * the class once (RDR-031, no test-local scaffolding of the equations).
 */
class Rdr097TailDecodeTest {

    /**
     * z at a tail cell matches eq 20's root to this (RDR-097 gate round 3, residual 4). It is an observation of the three
     * committed files, not a derived bound: their worst tail residuals are 4.1e-10 (step 1 Fig 4), 1.6e-13 (step 1 Fig 5)
     * and 6.7e-8 (the Fig 4 variant). The runs' own convergence rule (max dx/dt of 1e-7, with DELTA_Z 0.0125, so a rate of
     * z up to 8e-6) alone would allow a residual of order 1e-5; the files are much tighter than the rule, and 1e-7 keeps
     * the variant, the loosest, under it.
     */
    static final double Z_TOLERANCE = 1e-7;

    /**
     * The attention term A_EXCIT att in the tail. The Gaussian (sigma 1.5) is centred on the line's left end (cell 5.5), so
     * in the tail it is a Gaussian tail (about 1e-144 to 1e-123 by cell and state, not exactly 0 in double precision); 1e-12 is many orders under {@link #Z_TOLERANCE}.
     */
    static final double ATT_TOLERANCE = 1e-12;

    /**
     * Layer 4 [y]+ in the tail. It is not exactly 0 in the saved states: it is a Gaussian tail of the line's kernels
     * (about 1e-193), a hundred orders under anything that moves z. At this bound, lambda [y]+ (lambda 1.5) moves z* by
     * up to about 1.5e-12, five orders under {@link #Z_TOLERANCE}.
     */
    static final double Y_TOLERANCE = 1e-12;

    /** z at the first tail cell is above this, so the z equality is not met by z and z* both being zero there. */
    static final double FIRST_TAIL_Z_FLOOR = 1e-7;

    /** Some tail z is above this and some tail hF is above {@link #HF_FLOOR}: the tail has real lateral input to be a root of. */
    static final double TAIL_Z_FLOOR = .05, HF_FLOOR = .1;

    /**
     * On the line itself, where y and attention are live, the largest |z - z*| is above this: the equality discriminates.
     * (A single mid-line cell does not do for every state: cell 20 is a gap on Fig 5, and on the variant z sits within
     * 1.7e-7 of z* there; the largest over the line is 0.20 to 0.25 in all three states.)
     */
    static final double LINE_RESIDUAL_FLOOR = 1e-3;

    static final int LAST_CELL = LaminartReadout.FIG45_CELLS;
    static final int PLANE = 1, ROW5 = LaminartReadout.FIG45_ROW, ROW6 = LaminartReadout.FIG45_ROW + 1;

    /** One committed state: its name, the line's first cell and the first tail cell (from the stimulus), and the circuit with the state loaded. */
    record Loaded(String name, int firstLineCell, int firstTailCell, LaminartEquations eq) {}

    /**
     * What the decode measured over one state's tail cells, rows 5 and 6. {@code maxYPlus} is the largest raw y (a NaN
     * stays NaN and fails its bound; a negative y has [y]+ = 0 and passes).
     */
    record Tail(String name, int firstTailCell, int cells, double maxZResidual, double maxY, double maxAttTerm,
                double minZAtFirstTailCell, double maxZ, double maxHF, double lineResidual) {}

    /** The first and last cell the stimulus sets on rows 5 and 6 (cells are 1-indexed columns less the pad). */
    static int[] lineCells(LaminartStimuli st) {
        var in = st.input(Rdr096Step0.DEFAULT_PAD);
        int pad = LaminartReadout.fig45Pad(in.cols());
        int first = Integer.MAX_VALUE, last = -1;
        for (int row : new int[] {ROW5, ROW6}) {
            for (int col = 0; col < in.cols(); col++) {
                if (in.image()[row * in.cols() + col] > 0) {
                    first = Math.min(first, col);
                    last = Math.max(last, col);
                }
            }
        }
        assertTrue(last >= 0, "the stimulus sets cells on rows 5 and 6");
        return new int[] {first - pad + 1, last - pad + 1};
    }

    static Loaded loaded(String name, LaminartStimuli st, LaminartEquations eq) {
        var line = lineCells(st);
        return new Loaded(name, line[0], line[1] + 1, eq);
    }

    static List<Loaded> load() {
        var out = new ArrayList<Loaded>();
        var setting = Rdr097Phase0.step1Setting();
        for (var stim : Rdr097Phase0.fig45()) {
            double peak = Rdr097Phase0.PEAK;
            var source = setting.circuit().build(stim, peak);
            Rdr097Record.readState(Rdr097Record.state(Rdr097Runner.ROOT, setting.label(), stim.name(), peak, Start.REST),
                                   Rdr097Record.key(setting.label(), stim.name(), peak, Start.REST), source);
            var eq = setting.circuit().build(stim, peak);
            eq.loadState(source);
            out.add(loaded("step1 " + stim.name(), stim.st(), eq));
        }
        var run = Rdr096Step0.positiveRun(Bin.CENTRE, Rdr096Step0.stim("FIG4"), Rdr096Step0.Start.REST);
        var source = Rdr096Step0.Model.REAL.build(run);
        Rdr096Step0.readState(Rdr096BistabilityProbe.variantState(Rdr096BistabilityProbe.ROOT, Bin.CENTRE, run.stim()), run, source);
        var eq = Rdr096Step0.Model.REAL.build(run);
        eq.loadState(source);
        out.add(loaded("bistability CENTRE FIG4 variant", run.stim().st(), eq));
        return out;
    }

    /** T+ s at the V1 horizontal-plane cell of lattice index {@code i}; the stored tpS is stale after a load. */
    static double tpS(LaminartEquations eq, int i) {
        double tpS = 0;
        for (int r = 0; r < LaminartEquations.K; r++) tpS += eq.v1.tPlus[r][PLANE] * eq.v1.s[r * eq.n + i];
        return tpS;
    }

    /** z* of eq 20 at lattice index {@code i} with y and attention taken as 0: (hF - psi tpS) / (1 + hF + tpS). */
    static double zStar(LaminartEquations eq, int i) {
        double hF = eq.v1.hF[PLANE * eq.n + i], tpS = tpS(eq, i);
        return (hF - LaminartEquations.PSI * tpS) / (1 + hF + tpS);
    }

    /** The tail cells' decode, asserting nothing: the caller checks it. */
    static Tail decode(Loaded l) {
        var eq = l.eq();
        int pad = LaminartReadout.fig45Pad(eq.cols), n = eq.n;
        int cells = 0;
        double maxZRes = 0, maxY = Double.NEGATIVE_INFINITY, maxAtt = 0, minZFirst = Double.POSITIVE_INFINITY, maxZ = Double.NEGATIVE_INFINITY,
            maxHF = Double.NEGATIVE_INFINITY, line = 0;
        for (int row : new int[] {ROW5, ROW6}) {
            for (int cell = l.firstTailCell(); cell <= LAST_CELL; cell++) {
                int i = row * eq.cols + LaminartReadout.fig45Col(cell, pad), c = PLANE * n + i;
                maxZRes = Math.max(maxZRes, Math.abs(eq.v1.z[c] - zStar(eq, i)));
                maxY = Math.max(maxY, eq.v1.y[c]);
                maxAtt = Math.max(maxAtt, Math.abs(LaminartEquations.A_EXCIT * eq.att[i]));
                if (cell == l.firstTailCell()) minZFirst = Math.min(minZFirst, eq.v1.z[c]);
                maxZ = Math.max(maxZ, eq.v1.z[c]);
                maxHF = Math.max(maxHF, eq.v1.hF[c]);
                cells++;
            }
            for (int cell = l.firstLineCell(); cell < l.firstTailCell(); cell++) {
                int i = row * eq.cols + LaminartReadout.fig45Col(cell, pad);
                line = Math.max(line, Math.abs(eq.v1.z[PLANE * n + i] - zStar(eq, i)));
            }
        }
        return new Tail(l.name(), l.firstTailCell(), cells, maxZRes, maxY, maxAtt, minZFirst, maxZ, maxHF, line);
    }

    @Test
    void theFirstTailCellComesFromTheStimulus() {
        var states = load();
        assertEquals(List.of(44, 42, 44), states.stream().map(Loaded::firstTailCell).toList(),
                     "Fig 4 (line to cell 43), Fig 5 (last dash cells 38 to 41), the Fig 4 variant");
        assertEquals(List.of(6, 6, 6), states.stream().map(Loaded::firstLineCell).toList(), "the line starts at cell 6");
    }

    @Test
    void inTheTailEq20sOtherTermsAreBelow1e12AndZIsTheRootOfHFAndTpS() {
        var states = load();
        assertEquals(3, states.size(), "the three committed end states");
        for (var l : states) {
            var t = decode(l);
            assertEquals(2 * (LAST_CELL - l.firstTailCell() + 1), t.cells(), l.name() + ": rows 5 and 6, first tail cell to 51");
            assertTrue(t.maxZResidual() <= Z_TOLERANCE, l.name() + ": |z - z*| " + t.maxZResidual());
            assertTrue(t.maxY() <= Y_TOLERANCE, l.name() + ": layer 4 y (so [y]+) " + t.maxY());
            assertTrue(t.maxAttTerm() <= ATT_TOLERANCE, l.name() + ": A_EXCIT att " + t.maxAttTerm());
        }
    }

    /**
     * Non-vacuity of the z check, and F(z) = 0 on the tail. At the first tail cell z is above {@link #FIRST_TAIL_Z_FLOOR}
     * (z = z* is not 0 = 0), some tail z is above {@link #TAIL_Z_FLOOR} and some tail hF above {@link #HF_FLOOR} (the root
     * has real lateral input in it), no tail z reaches F's threshold (so hF at a tail cell is lateral input from line
     * cells only), and on the line, where y and attention are live, z is not z* (the equality discriminates).
     */
    @Test
    void theTailIsNotVacuousAndItsZIsBelowF1sThreshold() {
        for (var l : load()) {
            var t = decode(l);
            assertTrue(t.minZAtFirstTailCell() > FIRST_TAIL_Z_FLOOR, l.name() + ": z at cell " + l.firstTailCell() + " is " + t.minZAtFirstTailCell());
            assertTrue(t.maxZ() > TAIL_Z_FLOOR, l.name() + ": max tail z " + t.maxZ());
            assertTrue(t.maxHF() > HF_FLOOR, l.name() + ": max tail hF " + t.maxHF());
            assertTrue(t.maxZ() < LaminartEquations.THETA_F, l.name() + ": max tail z " + t.maxZ() + " is not under Gamma " + LaminartEquations.THETA_F);
            assertTrue(t.lineResidual() > LINE_RESIDUAL_FLOOR, l.name() + ": largest |z - z*| on the line is " + t.lineResidual());
        }
    }

    /**
     * Non-vacuity of the y and attention bounds: on the line itself (cells 6 to the last line cell) [y]+ is positive
     * somewhere on rows 5 and 6 and the attention term is above the tail's tolerance somewhere, so the zeros asserted in
     * the tail are a property of the tail and not of a lattice or a plane that reads zero everywhere. (The tail's z
     * floors above guard against an all-zero state.)
     */
    @Test
    void theLineItselfIsNotTheTail() {
        for (var l : load()) {
            var eq = l.eq();
            int pad = LaminartReadout.fig45Pad(eq.cols), n = eq.n;
            double yOnLine = 0, attOnLine = 0;
            for (int row : new int[] {ROW5, ROW6}) {
                for (int cell = l.firstLineCell(); cell < l.firstTailCell(); cell++) {
                    int i = row * eq.cols + LaminartReadout.fig45Col(cell, pad);
                    yOnLine = Math.max(yOnLine, LaminartEquations.pos(eq.v1.y[PLANE * n + i]));
                    attOnLine = Math.max(attOnLine, LaminartEquations.A_EXCIT * eq.att[i]);
                }
            }
            assertTrue(yOnLine > 0, l.name() + ": [y]+ is positive on the line");
            assertTrue(attOnLine > ATT_TOLERANCE, l.name() + ": the attention term is live on the line: " + attOnLine);
        }
    }

    /**
     * The root is eq 20's, as the production class codes it. One production step moves a tail cell's z by
     * dt x DELTA_Z x rz, so |dz| / (dt x DELTA_Z) is eq 20's rate at the pre-step state.
     * <ul>
     * <li>On a copy with the tail z set to z*, rz = -(1 + hF + tpS)(z - z*) + (1 - z)(lambda [y]+ + A_EXCIT att) leaves
     * only the y and attention terms, plus rounding and the stale stored hF (see {@link #ROOT_RATE_TOLERANCE}).</li>
     * <li>On the committed state the rate is -(1 + hF + tpS)(z - z*) plus the same, so it is bounded cell by cell by
     * {@link #Z_TOLERANCE} x (1 + hF + tpS): the committed state is stationary under the class's own eq 20 to the
     * residual the first test allows.</li>
     * </ul>
     */
    @Test
    void theRootIsARootOfTheClassesOwnEq20AndTheCommittedStateIsStationaryUnderIt() {
        for (var l : load()) {
            var before = l.eq();
            int pad = LaminartReadout.fig45Pad(before.cols), n = before.n;
            var atRoot = rebuild(l.name());
            atRoot.loadState(before);
            var committed = rebuild(l.name());
            committed.loadState(before);
            for (int row : new int[] {ROW5, ROW6}) {
                for (int cell = l.firstTailCell(); cell <= LAST_CELL; cell++) {
                    int i = row * before.cols + LaminartReadout.fig45Col(cell, pad);
                    atRoot.v1.z[PLANE * n + i] = zStar(before, i);
                }
            }
            atRoot.step(STEP_DT);
            committed.step(STEP_DT);
            double scale = STEP_DT * LaminartEquations.DELTA_Z;
            for (int row : new int[] {ROW5, ROW6}) {
                for (int cell = l.firstTailCell(); cell <= LAST_CELL; cell++) {
                    int i = row * before.cols + LaminartReadout.fig45Col(cell, pad), c = PLANE * n + i;
                    double rootRate = Math.abs(atRoot.v1.z[c] - zStar(before, i)) / scale;
                    assertTrue(rootRate <= ROOT_RATE_TOLERANCE, l.name() + " cell " + cell + ": eq 20's rate at z* is " + rootRate);
                    double rate = Math.abs(committed.v1.z[c] - before.v1.z[c]) / scale;
                    double hF = before.v1.hF[c];
                    double bound = Z_TOLERANCE * (1 + hF + tpS(before, i)) + ROOT_RATE_TOLERANCE;
                    assertTrue(rate <= bound, l.name() + " cell " + cell + ": eq 20's rate at the committed state is " + rate + ", bound " + bound);
                }
            }
        }
    }

    /**
     * One step of this size: z + dz has a rounding error near 1e-17, and dividing by dt x DELTA_Z (1.25e-5) leaves under
     * 1e-12 in the rate, so a rate down to about 1e-11 is readable; a shorter step would amplify the rounding.
     */
    static final double STEP_DT = 1e-3;

    /**
     * The rate at z*: 2 {@link #Y_TOLERANCE} + {@link #ATT_TOLERANCE} (lambda 1.5 [y]+ and A_EXCIT att at their bounds)
     * plus the rounding above are about 4e-12, but z* is built from the stored hF, which is one step stale (the last
     * step's reductions, before its final z update), while the step recomputes hF from z. The shift measured on the tail
     * is 0 (step 1 Fig 5), 2.9e-12 (step 1 Fig 4) and 4.8e-11 (the variant), and the rate at z* reads 2.2e-11 on the
     * variant, so 1e-10 is the observed staleness with a factor of two, not a derived bound.
     */
    static final double ROOT_RATE_TOLERANCE = 1e-10;

    private static LaminartEquations rebuild(String name) {
        if (name.startsWith("step1 ")) {
            var stim = name.endsWith("FIG4") ? Rdr097Phase0.FIG4 : Rdr097Phase0.FIG5;
            return Rdr097Phase0.step1Setting().circuit().build(stim, Rdr097Phase0.PEAK);
        }
        var run = Rdr096Step0.positiveRun(Bin.CENTRE, Rdr096Step0.stim("FIG4"), Rdr096Step0.Start.REST);
        return Rdr096Step0.Model.REAL.build(run);
    }
}
