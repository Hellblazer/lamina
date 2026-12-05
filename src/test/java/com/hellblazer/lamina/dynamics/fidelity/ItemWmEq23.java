// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics.fidelity;

import com.hellblazer.lamina.dynamics.fidelity.OdeFidelityChecker.Reference;
import com.hellblazer.lamina.dynamics.fidelity.OdeFidelityChecker.Sample;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Analytic right-hand side of the item working memory, Kazerounian &amp; Grossberg 2014
 * Eq(2)/(3) (typeset source; input coefficient 0.01, RF-084-29):
 *
 * <pre>
 *   dx_i/dt = (c*I_i + y_i - x_i*x - d*x_i) * I      x = Σ_k x_k over ALL k,  I = Σ_k I_k
 *   dy_i/dt = r*(x_i - y_i) * (1 - I)
 * </pre>
 *
 * with published {@code c = 0.01, d = 0.7, r = 5}. State layout {@code [x_0..x_{n-1}, y_0..y_{n-1}]},
 * input layout {@code [I_0..I_{n-1}]}. Evaluated in double, independently of any production class.
 *
 * <p>Also provides the seeded sample sets (A0 sampling mandate: every sample holds at least
 * two concurrently active slots with different activities; samples include unreachable states
 * — {@code y != x} while idle, {@code I = 2}, fractional gates, activities above 1).
 */
public final class ItemWmEq23 implements Reference {

    public static final double PUBLISHED_INPUT_COEF = 0.01;
    public static final double PUBLISHED_DECAY = 0.7;
    public static final double PUBLISHED_RELAX = 5.0;

    private final int n;
    private final double inputCoef;
    private final double decay;
    private final double relax;

    public ItemWmEq23(int n) { this(n, PUBLISHED_INPUT_COEF, PUBLISHED_DECAY, PUBLISHED_RELAX); }

    public ItemWmEq23(int n, double inputCoef, double decay, double relax) {
        this.n = n;
        this.inputCoef = inputCoef;
        this.decay = decay;
        this.relax = relax;
    }

    @Override
    public void rhs(float[] state, float[] input, double[] out) {
        double sumX = 0, gate = 0;
        for (int k = 0; k < n; k++) { sumX += state[k]; gate += input[k]; }
        for (int i = 0; i < n; i++) {
            double xi = state[i], yi = state[n + i];
            out[i] = (inputCoef * input[i] + yi - xi * sumX - decay * xi) * gate;
            out[n + i] = relax * (xi - yi) * (1.0 - gate);
        }
    }

    /** Slot-activity indices for the sampling mandate: the x layer. */
    public static int[] activitySlots(int n) {
        var idx = new int[n];
        for (int i = 0; i < n; i++) idx[i] = i;
        return idx;
    }

    /**
     * Seeded sample set over {@code n >= 4} slots: hand-built regimes plus {@code random} draws.
     * Every sample obeys the sampling mandate.
     */
    public static List<Sample> samples(int n, long seed, int random) {
        var slots = activitySlots(n);
        var out = new ArrayList<Sample>();
        out.add(sample("idle-gate-off y!=x (unreachable)", n, slots,
                       new float[]{0.30f, 0.10f, 0.20f}, new float[]{0.05f, 0.25f, 0.20f}, new float[]{}));
        out.add(sample("idle-gate-off y==x (reachable, retained)", n, slots,
                       new float[]{0.30f, 0.10f, 0.20f}, new float[]{0.30f, 0.10f, 0.20f}, new float[]{}));
        out.add(sample("pulse on new item over stored items, y==x", n, slots,
                       new float[]{0.20f, 0.12f, 0.08f}, new float[]{0.20f, 0.12f, 0.08f}, unit(n, 3)));
        out.add(sample("pulse on stored item, y!=x (unreachable)", n, slots,
                       new float[]{0.25f, 0.15f, 0.05f, 0.10f}, new float[]{0.05f, 0.30f, 0.02f, 0.40f}, unit(n, 1)));
        out.add(sample("two simultaneous inputs I=2 (unreachable)", n, slots,
                       new float[]{0.20f, 0.10f, 0.30f}, new float[]{0.10f, 0.05f, 0.25f}, two(n, 0, 2)));
        out.add(sample("fractional gate I=0.5 (unreachable)", n, slots,
                       new float[]{0.40f, 0.20f}, new float[]{0.35f, 0.25f}, scaled(n, 2, 0.5f)));
        out.add(sample("activities above 1 (unreachable)", n, slots,
                       new float[]{1.40f, 0.60f, 0.9f}, new float[]{0.50f, 1.20f, 0.30f}, unit(n, 0)));
        out.add(sample("pulse with y==x, near balance (small rhs)", n, slots,
                       new float[]{0.30f, 0.30f - 0.05f, 0.05f}, new float[]{0.30f, 0.25f, 0.05f}, unit(n, 2)));

        var rng = new Random(seed);
        for (int s = 0; s < random; s++) {
            int active = 2 + rng.nextInt(n - 1);
            var xs = new float[n];
            var ys = new float[n];
            for (int i = 0; i < active; i++) {
                xs[i] = 0.02f + 0.58f * rng.nextFloat();
                ys[i] = 0.60f * rng.nextFloat();
            }
            for (int i = active; i < n; i++) ys[i] = 0.05f * rng.nextFloat();
            // guarantee two distinct active activities
            if (Math.abs(xs[0] - xs[1]) <= 2 * OdeFidelityChecker.DISTINCT_GAP) xs[1] = xs[0] + 0.05f;
            // sampling mandate: the coupling must be visible (others >= COUPLING_FRACTION of the dominant slot)
            if (!OdeFidelityChecker.coupled(xs, slots)) {
                int top = 0;
                for (int i = 1; i < n; i++) if (xs[i] > xs[top]) top = i;
                int other = top == 0 ? 1 : 0;
                xs[other] = 0.6f * xs[top];
            }
            float[] in;
            String regime;
            switch (rng.nextInt(4)) {
                case 0 -> { in = new float[n]; regime = "gate-off"; }
                case 1 -> { in = unit(n, rng.nextInt(n)); regime = "pulse"; }
                case 2 -> { int a = rng.nextInt(n); in = two(n, a, (a + 1 + rng.nextInt(n - 1)) % n); regime = "multi-input"; }
                default -> { in = scaled(n, rng.nextInt(n), 0.25f + rng.nextFloat()); regime = "graded"; }
            }
            out.add(new Sample("random#" + s + " " + regime, concat(xs, ys), in, slots));
        }
        return out;
    }

    private static Sample sample(String label, int n, int[] slots, float[] xPrefix, float[] yPrefix, float[] in) {
        var xs = new float[n];
        var ys = new float[n];
        System.arraycopy(xPrefix, 0, xs, 0, Math.min(n, xPrefix.length));
        System.arraycopy(yPrefix, 0, ys, 0, Math.min(n, yPrefix.length));
        var input = new float[n];
        System.arraycopy(in, 0, input, 0, Math.min(n, in.length));
        return new Sample(label, concat(xs, ys), input, slots);
    }

    private static float[] unit(int n, int i) { var v = new float[n]; v[i] = 1f; return v; }

    private static float[] two(int n, int a, int b) {
        var v = new float[n];
        v[a] = 1f;
        v[b] = 1f;
        return v;
    }

    private static float[] scaled(int n, int i, float s) { var v = new float[n]; v[i] = s; return v; }

    private static float[] concat(float[] a, float[] b) {
        var r = new float[a.length + b.length];
        System.arraycopy(a, 0, r, 0, a.length);
        System.arraycopy(b, 0, r, a.length, b.length);
        return r;
    }
}
