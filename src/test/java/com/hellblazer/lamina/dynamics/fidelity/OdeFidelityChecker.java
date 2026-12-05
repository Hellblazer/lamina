// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics.fidelity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Mechanized ODE-fidelity checker — RDR-084 acceptance criterion A0.
 *
 * <p>The criterion no lookup-table implementation can pass. For each sampled internal
 * state the checker (1) loads the production class into that state, including states
 * the class would never reach through normal use, (2) calls the production
 * {@code step()} with a small {@code dt}, (3) finite-differences the observed change,
 * and (4) compares it component by component to an analytic right-hand side evaluated
 * independently of the production class. A table has no analytic RHS to match.
 *
 * <p><b>Tolerance</b> (stated, not "within tolerance"): relative error {@code < 1e-3}
 * against the analytic RHS, or {@code 1e-6} absolute when {@code |RHS| < 1e-3}.
 *
 * <p><b>Sampling mandate</b>: every sample must hold at least two concurrently active
 * slots (activity above {@link #ACTIVE_FLOOR}) with <em>different</em> activities, and the
 * coupling must be numerically visible: for the most active slot {@code i*},
 * {@code Σ_{k≠i*} |a_k| >= COUPLING_FRACTION * |a_i*|}. In a single-slot state
 * {@code x_i == Σ_k x_k}, so an implementation that uses {@code x_i} where the equation needs
 * the cross-slot sum is numerically indistinguishable from the correct one; the same holds
 * when the other slots are negligible beside the dominant one. The mandate is enforced by
 * {@link #check}, which throws on a non-conforming sample set; the unconstrained path
 * {@link #checkUnconstrained} is package-private, a test-only escape that exists to
 * demonstrate why the mandate is needed.
 *
 * <p><b>Step contract.</b> The production {@code step()} is treated as one explicit
 * first-order map {@code s' = s + dt * RHS(s, u)}; the finite-difference quotient of a
 * higher-order integrator would differ from the instantaneous RHS by O(dt) and would be
 * reported as a violation at this tolerance. {@link #DEFAULT_DT} is chosen so FP32
 * rounding of the stored state ({@code ulp/2dt}) stays below the 1e-6 absolute floor
 * for states of magnitude below 1.
 *
 * <p>The checker depends on no production class: subjects and references are supplied
 * as adapters, so any module can run it (the module publishes its test classes).
 *
 * @author Hal Hildebrand
 */
public final class OdeFidelityChecker {

    /** Relative error bar when {@code |RHS| >= RHS_FLOOR}. */
    public static final double REL_TOL = 1e-3;
    /** Absolute error bar when {@code |RHS| < RHS_FLOOR}. */
    public static final double ABS_TOL = 1e-6;
    /** RHS magnitude below which the absolute bar applies. */
    public static final double RHS_FLOOR = 1e-3;
    /** Default step: small enough for a first-order quotient, large enough for FP32. */
    public static final float DEFAULT_DT = 0.05f;
    /** A slot is "active" for the sampling mandate above this activity. */
    public static final float ACTIVE_FLOOR = 1e-2f;
    /** Coupling floor: the other slots must sum to at least this fraction of the most active slot. */
    public static final float COUPLING_FRACTION = 0.25f;
    /** Two activities are "different" for the sampling mandate when they differ by more than this. */
    public static final float DISTINCT_GAP = 1e-3f;

    private OdeFidelityChecker() {}

    /** Adapter around a production class. State layout is the adapter's, shared with the {@link Reference}. */
    public interface Subject {
        /** Number of scalar state components. */
        int stateSize();

        /** Put the production class into exactly this internal state. */
        void load(float[] state);

        /** Call the production {@code step()} once with this input and {@code dt}. */
        void step(float[] input, float dt);

        /** Read the production class's current internal state into {@code out}. */
        void read(float[] out);
    }

    /** Analytic right-hand side, evaluated independently of any production class. */
    public interface Reference {
        /** Write {@code d(state)/dt} at {@code (state, input)} into {@code out}. */
        void rhs(float[] state, float[] input, double[] out);
    }

    /**
     * One sampled internal state plus the input applied during the step.
     *
     * @param label           human-readable origin (regime, reachable or not)
     * @param state           full internal state in the adapter's layout
     * @param input           step input
     * @param activitySlots   indices into {@code state} that are slot activities (for the mandate)
     */
    public record Sample(String label, float[] state, float[] input, int[] activitySlots) {}

    /** One component whose finite-difference quotient disagrees with the analytic RHS. */
    public record Violation(String sample, int component, double observed, double analytic,
                            double error, String kind) {
        @Override public String toString() {
            return String.format("%s[%d] %s: fd=%.6g rhs=%.6g err=%.3g", sample, component, kind,
                                 observed, analytic, error);
        }
    }

    /** Outcome of a check, with the counts examined so a pass over nothing is visible. */
    public record Report(int samples, int components, List<Violation> violations) {
        public boolean passed() { return violations.isEmpty() && components > 0; }

        public String summary() {
            var sb = new StringBuilder();
            sb.append(passed() ? "PASS" : "FAIL").append(": ").append(samples).append(" samples, ")
              .append(components).append(" components examined, ")
              .append(violations.size()).append(" violations");
            int shown = Math.min(violations.size(), 8);
            for (int i = 0; i < shown; i++) sb.append("\n    ").append(violations.get(i));
            if (violations.size() > shown) sb.append("\n    ... ").append(violations.size() - shown).append(" more");
            return sb.toString();
        }
    }

    /** Sampling-mandate failure. */
    public static final class MandateViolation extends IllegalArgumentException {
        public MandateViolation(String msg) { super(msg); }
    }

    /**
     * Check a subject against a reference over a sample set that obeys the sampling mandate.
     *
     * @throws MandateViolation if any sample lacks two concurrently active, differing slots,
     *                          or the sample set is empty
     */
    public static Report check(Subject subject, Reference reference, List<Sample> samples, float dt) {
        if (samples.isEmpty()) throw new MandateViolation("empty sample set: a pass over nothing proves nothing");
        for (var s : samples) requireMultiSlot(s);
        return checkUnconstrained(subject, reference, samples, dt);
    }

    /** {@link #check} at {@link #DEFAULT_DT}. */
    public static Report check(Subject subject, Reference reference, List<Sample> samples) {
        return check(subject, reference, samples, DEFAULT_DT);
    }

    /**
     * TEST-ONLY ESCAPE: the check without the sampling mandate (package-private on purpose).
     * Only for demonstrating that a single-slot sample set cannot distinguish a "self-only"
     * implementation from the correct one.
     */
    static Report checkUnconstrained(Subject subject, Reference reference, List<Sample> samples, float dt) {
        int size = subject.stateSize();
        var violations = new ArrayList<Violation>();
        var before = new float[size];
        var after = new float[size];
        var rhs = new double[size];
        int components = 0;
        for (var s : samples) {
            if (s.state().length != size) {
                throw new IllegalArgumentException("sample " + s.label() + " state length "
                                                   + s.state().length + " != subject " + size);
            }
            subject.load(s.state().clone());
            subject.read(before);
            boolean loaded = true;
            for (int i = 0; i < size; i++) {
                if (before[i] != s.state()[i]) {
                    violations.add(new Violation(s.label(), i, before[i], s.state()[i],
                                                 Math.abs(before[i] - s.state()[i]), "STATE_NOT_LOADABLE"));
                    loaded = false;
                }
            }
            if (!loaded) { components += size; continue; }
            reference.rhs(s.state(), s.input(), rhs);
            subject.step(s.input().clone(), dt);
            subject.read(after);
            for (int i = 0; i < size; i++) {
                components++;
                double fd = ((double) after[i] - (double) before[i]) / dt;
                double err = Math.abs(fd - rhs[i]);
                boolean ok;
                String kind;
                if (Double.isNaN(fd) || Double.isInfinite(fd)) { ok = false; kind = "NON_FINITE"; }
                else if (Math.abs(rhs[i]) < RHS_FLOOR) { ok = err < ABS_TOL; kind = "ABS"; }
                else { ok = err / Math.abs(rhs[i]) < REL_TOL; kind = "REL"; }
                if (!ok) violations.add(new Violation(s.label(), i, fd, rhs[i], err, kind));
            }
        }
        return new Report(samples.size(), components, violations);
    }

    /**
     * Gate for a class that must expose an integration step: fails by construction when no
     * method named {@code step} is declared (RF-084-25: a class with no {@code step()} cannot
     * satisfy A1 or A0).
     *
     * @return the number of declared methods named {@code step}
     */
    public static int stepMethodCount(Class<?> production) {
        int n = 0;
        for (var m : production.getMethods()) if (m.getName().equals("step")) n++;
        return n;
    }

    /**
     * Whether the cross-slot coupling is numerically visible in this state: the other slots sum
     * to at least {@link #COUPLING_FRACTION} of the most active slot.
     */
    public static boolean coupled(float[] state, int[] activitySlots) {
        float max = 0f, total = 0f;
        for (int idx : activitySlots) {
            float a = Math.abs(state[idx]);
            total += a;
            if (a > max) max = a;
        }
        return total - max >= COUPLING_FRACTION * max;
    }

    private static void requireMultiSlot(Sample s) {
        if (!coupled(s.state(), s.activitySlots())) {
            throw new MandateViolation("sample '" + s.label() + "': the other slots sum to less than "
                                       + COUPLING_FRACTION + " of the most active slot, so the cross-slot"
                                       + " coupling is not exercised");
        }
        Set<Float> distinct = new HashSet<>();
        int active = 0;
        for (int idx : s.activitySlots()) {
            float v = s.state()[idx];
            if (Math.abs(v) > ACTIVE_FLOOR) {
                active++;
                boolean fresh = true;
                for (float d : distinct) if (Math.abs(d - v) <= DISTINCT_GAP) { fresh = false; break; }
                if (fresh) distinct.add(v);
            }
        }
        if (active < 2 || distinct.size() < 2) {
            throw new MandateViolation("sample '" + s.label() + "' has " + active
                                       + " active slot(s) / " + distinct.size()
                                       + " distinct activities; the mandate needs >=2 concurrently active slots"
                                       + " with different activities");
        }
    }
}
