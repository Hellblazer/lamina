// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * The FP64 copy's run harness of RDR-096 Phase 1 (Convergence, Bistability, stiffness check; the design of record is
 * dyad docs/rdr/RDR-096): one run from a start, with the outcome, the 40000 rerun, the per-variant stiffness check, the
 * sampled trajectory for A4's time fit, and the two-start bistability test. The rules this file fixes where the RDR is
 * silent are in docs/laminart/rdr-096/ledger.md, section "ART-7l1h.1".
 *
 * <p>Outcomes. {@link Outcome#CONVERGED}: max |dx/dt| at most {@link LaminartGateRuns#CONVERGED} (1e-7) within the cap.
 * A run not converged at the cap t = 10000 is rerun once to t = 40000: the copy is deterministic, so the rerun is the same
 * run continued, bit for bit, and it is continued and not started again; {@link Result#rerun()} says it was needed and
 * {@link Tally} counts it. Not converged at 40000: {@link Outcome#NOT_CONVERGED}. {@link Outcome#DIVERGED}: a NaN or
 * infinite rate, or any integrated state value past {@link #STATE_BOUND} (the shunting populations are bounded by 1 or
 * by the kernels' mass, a few; 1e6 is growth without limit). {@link Outcome#STIFFNESS_UNMET}: the stiffness check still
 * failed after {@link #MAX_HALVINGS} halvings; the RDR names no outcome for it, so it is its own and is not divergence.
 * {@link Outcome#READ_AT_T}: a run read at a fixed t ({@link #runAtT}), which has no convergence outcome.
 *
 * <p>Order within a step: the divergence test, then the stiffness check. The RDR gives no order. Divergence first means a
 * genuine blow-up at a dt that passes the check is reported diverged and not hidden by halving; a blow-up caused by a dt
 * that is too large trips the check at its first stiff step, before it can diverge (lambda dt is measured at the state
 * the step starts from, and the stiff populations are stiff at rest).
 *
 * <p>Time is tracked as steps times dt and never as an accumulated sum, because {@link LaminartGateRuns#DT} is a float
 * (0.1f is not exactly 0.1).
 */
final class LaminartRun {

    private LaminartRun() {}

    enum Outcome { CONVERGED, NOT_CONVERGED, DIVERGED, STIFFNESS_UNMET, READ_AT_T }

    static final double STIFFNESS_BOUND = .5; // RDR-096 Convergence: largest decay rate times dt, at most 0.5 at dt 0.1
    static final double STATE_BOUND = 1e6;
    static final int MAX_HALVINGS = 8;
    static final double BISTABLE_TOL = .01; // RDR-096 Bistability

    /**
     * @param dt            the step; halved (up to {@link #MAX_HALVINGS} times) when the stiffness check fails
     * @param capT          the first cap, t = 10000
     * @param rerunCapT     the rerun cap, t = 40000; equal to capT for no rerun
     * @param stiffnessCheck restart at half dt when a step's lambda dt passes {@link #STIFFNESS_BOUND} on any population
     * @param sampleEveryT  sample the probe every this much t (0 for none); A4's trajectory is 100
     * @param sampleMaxT    last sample time; A4's is 10000
     */
    record Spec(double dt, double capT, double rerunCapT, boolean stiffnessCheck, double sampleEveryT, double sampleMaxT) {
        /** RDR-096's rule: dt 0.1, cap 10000, rerun to 40000, stiffness check on. */
        static final Spec RDR096 = new Spec(LaminartGateRuns.DT, 10_000, 40_000, true, 0, 0);

        /** RDR-095's gate run: a cap in steps at dt 0.1, no rerun, no stiffness restart. */
        static Spec rdr095(int capSteps) {
            return new Spec(LaminartGateRuns.DT, capSteps * (double) LaminartGateRuns.DT,
                            capSteps * (double) LaminartGateRuns.DT, false, 0, 0);
        }

        Spec withSampling(double everyT, double maxT) {
            return new Spec(dt, capT, rerunCapT, stiffnessCheck, everyT, maxT);
        }

        Spec withCaps(double cap, double rerunCap) {
            return new Spec(dt, cap, rerunCap, stiffnessCheck, sampleEveryT, sampleMaxT);
        }

    }

    /**
     * One run's end. {@code steps} and {@code t} (steps times the final dt) are the outcome's time: the first step at or
     * below the rate for a converged run, the step of the blow-up for a diverged one, the cap otherwise.
     * {@code endSteps} and {@code endT} are where stepping stopped, later than that in sampling mode, where a converged
     * run keeps stepping to the last sample time; {@code eq} is the state there. {@code halvings} counts the stiffness
     * restarts, so the final dt is {@code spec.dt / 2^halvings}. {@code samples} holds the probe's value at each sample
     * time in {@code sampleT}; {@code probeAtConvergence} is the probe at the converged step (null if not converged or no
     * probe).
     */
    record Result(Outcome outcome, LaminartEquations eq, long steps, double dt, double t, boolean rerun, int halvings,
                  long endSteps, double endT, List<Double> sampleT, List<double[]> samples, double[] probeAtConvergence) {
        boolean converged() { return outcome == Outcome.CONVERGED; }
    }

    /** The largest lambda dt over the four populations. */
    static double maxLambdaDt(LaminartEquations eq) { return maxLambdaDt(eq.maxLambdaDt); }

    static double maxLambdaDt(double[] lambdaDt) {
        double mx = 0;
        for (double v : lambdaDt) mx = Math.max(mx, v);
        return mx;
    }

    static boolean stiffnessOk(LaminartEquations eq) { return stiffnessOk(eq.maxLambdaDt); }

    /** At most 0.5 passes, exactly 0.5 included; a NaN does not. */
    static boolean stiffnessOk(double[] lambdaDt) { return maxLambdaDt(lambdaDt) <= STIFFNESS_BOUND; }

    /** One run from the state {@code start} builds (rest, or a loaded state), no probe. */
    static Result run(Supplier<LaminartEquations> start, Spec spec) { return run(start, spec, null); }

    /**
     * One run. With the stiffness check on, a step whose lambda dt passes the bound ends that attempt and the run
     * restarts from {@code start} at half the dt, up to {@link #MAX_HALVINGS} times; the result is the last attempt's.
     * In sampling mode ({@link Spec#sampleEveryT} above 0) the run keeps stepping to {@link Spec#sampleMaxT} whether or
     * not it has converged, so every grid point is a real sample; its outcome and time are those of the convergence.
     *
     * @param probe read at each sample time; may be null
     */
    static Result run(Supplier<LaminartEquations> start, Spec spec, Function<LaminartEquations, double[]> probe) {
        return drive(start, spec, probe, Double.NaN);
    }

    /**
     * A run read at t = {@code readT}: stepped exactly that far with no convergence test, for A4's fitted readout time,
     * which reads both starts at the same t and is exempt from the converged comparison. The divergence test and the
     * stiffness check apply.
     */
    static Result runAtT(Supplier<LaminartEquations> start, Spec spec, double readT) {
        return drive(start, spec, null, readT);
    }

    private static Result drive(Supplier<LaminartEquations> start, Spec spec, Function<LaminartEquations, double[]> probe,
                                double fixedT) {
        double dt = spec.dt();
        for (int halvings = 0; ; halvings++) {
            var r = attempt(start.get(), spec, dt, halvings, probe, fixedT);
            if (r.outcome() != Outcome.STIFFNESS_UNMET || halvings == MAX_HALVINGS) return r;
            dt /= 2;
        }
    }

    /** One attempt at one dt; outcome STIFFNESS_UNMET when the check failed (the caller halves dt or gives up). */
    private static Result attempt(LaminartEquations eq, Spec spec, double dt, int halvings,
                                  Function<LaminartEquations, double[]> probe, double fixedT) {
        boolean fixed = !Double.isNaN(fixedT);
        long cap = Math.round(spec.capT() / dt);
        long rerunCap = Math.max(cap, Math.round(spec.rerunCapT() / dt));
        long every = spec.sampleEveryT() > 0 ? Math.round(spec.sampleEveryT() / dt) : 0;
        long sampleMax = every > 0 ? Math.round(spec.sampleMaxT() / dt) : 0;
        long fixedSteps = fixed ? Math.round(fixedT / dt) : 0;
        var sampleT = new ArrayList<Double>();
        var samples = new ArrayList<double[]>();
        long steps = 0, convergedAt = -1, divergedAt = -1;
        double[] probeAtConvergence = null;
        while (true) {
            long limit = fixed ? fixedSteps : convergedAt >= 0 ? sampleMax : Math.max(rerunCap, sampleMax);
            if (steps >= limit) break;
            eq.step(dt);
            steps++;
            if (!Double.isFinite(eq.maxDxDt) || !(eq.maxAbsState() <= STATE_BOUND)) {
                divergedAt = steps;
                break;
            }
            if (spec.stiffnessCheck() && !stiffnessOk(eq)) {
                return new Result(Outcome.STIFFNESS_UNMET, eq, steps, dt, steps * dt, false, halvings, steps, steps * dt,
                                  sampleT, samples, null);
            }
            if (probe != null && every > 0 && steps % every == 0 && steps <= sampleMax) {
                sampleT.add(steps * dt);
                samples.add(probe.apply(eq));
            }
            if (!fixed && convergedAt < 0 && eq.maxDxDt <= LaminartGateRuns.CONVERGED) {
                convergedAt = steps;
                if (probe != null) probeAtConvergence = probe.apply(eq);
            }
        }
        Outcome outcome;
        long at;
        boolean rerun;
        if (divergedAt >= 0) {
            outcome = Outcome.DIVERGED;
            at = divergedAt;
            rerun = at > cap;
        } else if (fixed) {
            outcome = Outcome.READ_AT_T;
            at = steps;
            rerun = false;
        } else if (convergedAt >= 0) {
            outcome = Outcome.CONVERGED;
            at = convergedAt;
            rerun = at > cap;
        } else {
            outcome = Outcome.NOT_CONVERGED;
            at = steps;
            rerun = rerunCap > cap;
        }
        return new Result(outcome, eq, at, dt, at * dt, rerun, halvings, steps, steps * dt, sampleT, samples,
                          probeAtConvergence);
    }

    /** The gate readout of the stimulus from V1 z: the curve or value the figure gates read. */
    static double[] readout(LaminartStimuli st, LaminartEquations eq) {
        int rows = eq.rows, cols = eq.cols, n = eq.n;
        return LaminartReadout.read(st, rows, cols, (r, c, k) -> eq.v1.z[k * n + r * cols + c]);
    }

    /**
     * The two-start result of RDR-096's bistability rule: the variant from rest, and from the printed model's converged
     * state on the same stimulus. {@code bistable} holds when both converged and the two readouts differ by more than
     * {@link #BISTABLE_TOL} at any compared sample ({@link #bistable}); a run that did not converge is "not converged" or
     * "diverged" by its own outcome, never bistable. {@code fixedT} marks A4's exempt mode ({@link #twoStartAtT}), where
     * {@code bistable} is false by definition and {@code maxDiff} is reported.
     */
    record TwoStart(Result fromRest, Result fromPrinted, double[] readoutRest, double[] readoutPrinted, double maxDiff,
                    boolean bistable, boolean fixedT) {}

    /**
     * RDR-096 Bistability: "differ by more than 0.01" is strict, so a difference of exactly 0.01 is not bistable. Only two
     * converged runs can be bistable.
     */
    static boolean bistable(boolean restConverged, boolean printedConverged, double maxDiff) {
        return restConverged && printedConverged && maxDiff > BISTABLE_TOL;
    }

    private static Supplier<LaminartEquations> fromPrinted(Supplier<LaminartEquations> variant, Result printed) {
        if (!printed.converged()) throw new IllegalArgumentException("the printed model's run did not converge: " + printed.outcome());
        return () -> {
            var eq = variant.get();
            eq.loadState(printed.eq());
            return eq;
        };
    }

    /**
     * @param variant  builds the variant's copy at rest, on the stimulus
     * @param printed  the printed model's run on the same stimulus; must have converged
     * @param readout  the readout of a finished copy
     * @param compared which readout samples are compared; null for all
     */
    static TwoStart twoStart(Supplier<LaminartEquations> variant, Result printed, Spec spec,
                             Function<LaminartEquations, double[]> readout, boolean[] compared) {
        var second = fromPrinted(variant, printed);
        var a = run(variant, spec);
        var b = run(second, spec);
        double[] ra = readout.apply(a.eq()), rb = readout.apply(b.eq());
        double diff = maxDiff(ra, rb, compared);
        return new TwoStart(a, b, ra, rb, diff, bistable(a.converged(), b.converged(), diff), false);
    }

    /**
     * A4's mode (RDR: "A4's fitted readout time reads both starts at the same t and is exempt from the converged
     * comparison"): both starts are stepped to exactly {@code readT} and read there, and nothing is called bistable; the
     * difference at that t is reported in {@code maxDiff}.
     */
    static TwoStart twoStartAtT(Supplier<LaminartEquations> variant, Result printed, Spec spec, double readT,
                                Function<LaminartEquations, double[]> readout, boolean[] compared) {
        var second = fromPrinted(variant, printed);
        var a = runAtT(variant, spec, readT);
        var b = runAtT(second, spec, readT);
        double[] ra = readout.apply(a.eq()), rb = readout.apply(b.eq());
        return new TwoStart(a, b, ra, rb, maxDiff(ra, rb, compared), false, true);
    }

    /** max |a - b| over the compared samples (NaN if either run's readout has NaN there). */
    static double maxDiff(double[] a, double[] b, boolean[] compared) {
        if (a.length != b.length) throw new IllegalArgumentException("readouts differ in length");
        double mx = 0;
        for (int i = 0; i < a.length; i++) {
            if (compared != null && !compared[i]) continue;
            double d = Math.abs(a[i] - b[i]);
            if (Double.isNaN(d)) return Double.NaN;
            mx = Math.max(mx, d);
        }
        return mx;
    }

    /** Counts over a batch of runs, with the 40000 reruns the run output reports. */
    record Tally(int runs, int converged, int notConverged, int diverged, int stiffnessUnmet, int readAtT, int reruns,
                 int stiffnessRestarts) {
        static Tally of(List<Result> results) {
            int c = 0, nc = 0, d = 0, su = 0, ra = 0, rr = 0, sr = 0;
            for (var r : results) {
                switch (r.outcome()) {
                    case CONVERGED -> c++;
                    case NOT_CONVERGED -> nc++;
                    case DIVERGED -> d++;
                    case STIFFNESS_UNMET -> su++;
                    case READ_AT_T -> ra++;
                }
                if (r.rerun()) rr++;
                sr += r.halvings();
            }
            return new Tally(results.size(), c, nc, d, su, ra, rr, sr);
        }

        @Override
        public String toString() {
            return "runs " + runs + " converged " + converged + " not-converged " + notConverged + " diverged " + diverged
                   + " stiffness-unmet " + stiffnessUnmet + " read-at-t " + readAtT + " reruns-to-40000 " + reruns
                   + " stiffness-restarts " + stiffnessRestarts;
        }
    }
}
