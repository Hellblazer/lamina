// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics;

import java.util.Arrays;

/**
 * LIST PARSE motor working memory, VITE trajectory generator and motor volition, Grossberg &amp;
 * Pearson (2008) Appendix A.6–A.9, Eqs (9)–(21). It reads the layer 6 gradient Y of the LIST PARSE working
 * memory (layers 4 and 6 of the kit circuit) and performs it as a sequence of movements.
 *
 * <pre>
 *  2 dF_i/dt = -.1F_i + (1-F_i)[(1+G) f3(F_i) + E_i + (1-f4(G)) f5(Y_i)]
 *              - F_i[100[S_i-.5]+ + (1+G) Σ_{k≠i} f3(Q_k) + Σ_{k≠i} E_k + (1-f4(G)) Σ_{k≠i} f5(Y_k)]   (9)
 *  f3(Z) = Z^1.2/(.8^1.2+Z^1.2)   (10)    f4(Z) = Z²/(.02²+Z²)   (11)    f5(Z) = [Z-.165]+   (12)
 *  dQ_i/dt = F_i - Q_i                                                                    (13)
 *  dS_i/dt = -.1S_i + (1-S_i)([R]+ F_i + [S_i-.5]+) - 20 S_i Σ_{k≠i}[S_k-.5]+              (14)
 *  dT_i/dt = -.5T_i + (1-T_i)(100[S_i-.5]+)                                               (15)
 *  dD_i/dt = -D_i + [T_i]+ - P_i                                                          (16)
 *  dP_i/dt = [D_i]+ G                                                                     (17)
 *  dG/dt   = -G + V_m                                                                     (18)
 *  dA/dt   = φ[-λA + G Σ_i [D_i]+],  φ = 3                                                (19)
 *  dB/dt   = θ[-λB + G Σ_i [D_i]+],  θ = 1                                                (20)
 *  dR/dt   = -R + V_m + 10(B - A)                                                         (21)
 * </pre>
 *
 * <p><b>Eqs (19)–(20) decay λ.</b> The paper prints λ = .1. With it the estimators cannot do what
 * the text and Figure 15 say they do: A cannot fall back to 0 within 2 time units as the
 * figure's trace does, items are selected 7–9 time units apart instead of "approximately 500ms
 * each" (5 units), and R swings to ±7 where the figure shows .25–1.6. With λ = 1 and nothing else
 * changed, Figure 15's six items are selected in order 4.15–4.55 units apart (figure: 4.09–4.42)
 * and A, B, R reach the figure's ranges. {@link #CORRECTED_RATE_DECAY} is therefore the default;
 * {@link #PRINTED_RATE_DECAY} is kept so the discrepancy stays testable (T2
 * {@code ART_seminar/gp08-motor-wm-fig15-check}).
 *
 * <p>The attentional boost E_i is zero: the paper uses it only in the monkey copying task.
 * Integration is forward Euler; the paper used RK4, and selection times agree to .01 units at
 * the step sizes the tests use.
 *
 * @author Hal Hildebrand
 */
public final class ListParseMotorMemory {

    public static final float PRINTED_RATE_DECAY   = 0.1f;
    public static final float CORRECTED_RATE_DECAY = 1f;
    public static final float PHI   = 3f;
    public static final float THETA = 1f;
    /** Selection threshold on S (Eqs 9, 14, 15). */
    public static final float SELECT = 0.5f;

    private final int   capacity;
    private final float rateDecay;
    private final float[] f, q, s, t, d, p;
    private final float[] f3q, f5y, sp, scratch;
    private final boolean[] above;
    private final int[] selected;
    private float g, a, b, r;
    private int selectedCount;

    public ListParseMotorMemory(int capacity) {
        this(capacity, CORRECTED_RATE_DECAY);
    }

    public ListParseMotorMemory(int capacity, float rateDecay) {
        if (capacity < 1) throw new IllegalArgumentException("capacity must be >= 1: " + capacity);
        this.capacity = capacity;
        this.rateDecay = rateDecay;
        f = new float[capacity];
        q = new float[capacity];
        s = new float[capacity];
        t = new float[capacity];
        d = new float[capacity];
        p = new float[capacity];
        f3q = new float[capacity];
        f5y = new float[capacity];
        sp = new float[capacity];
        scratch = new float[capacity];
        above = new boolean[capacity];
        selected = new int[capacity];
    }

    static float f3(float z) {
        if (z <= 0f) return 0f;
        float zp = (float) Math.pow(z, 1.2);
        return zp / (0.765082f + zp); // .8^1.2
    }

    static float f4(float z) {
        float z2 = z * z;
        return z2 / (0.0004f + z2);
    }

    static float f5(float z) {
        return Math.max(z - ListParseSerialRecall.OUTPUT_THRESHOLD, 0f);
    }

    /**
     * One Euler step of Eqs (9)–(21).
     *
     * @param y  layer 6 activities of the cognitive working memory (length ≥ capacity)
     * @param vm volitional signal V_m: 0 while storing, 1 while performing
     */
    public void step(float[] y, float vm, float dt) {
        float gate = 1f - f4(g);
        float sumF3q = 0f, sumF5y = 0f, sumSp = 0f, vel = 0f;
        for (int i = 0; i < capacity; i++) {
            f3q[i] = f3(q[i]);
            f5y[i] = f5(y[i]);
            sp[i] = Math.max(s[i] - SELECT, 0f);
            sumF3q += f3q[i];
            sumF5y += f5y[i];
            sumSp += sp[i];
            vel += Math.max(d[i], 0f);
        }
        vel *= g;
        float rp = Math.max(r, 0f);
        for (int i = 0; i < capacity; i++) {
            float fi = f[i];
            float exF = (1f + g) * f3(fi) + gate * f5y[i];
            float inF = 100f * sp[i] + (1f + g) * (sumF3q - f3q[i]) + gate * (sumF5y - f5y[i]);
            float dF = 0.5f * (-0.1f * fi + (1f - fi) * exF - fi * inF);
            float dQ = fi - q[i];
            float dS = -0.1f * s[i] + (1f - s[i]) * (rp * fi + sp[i]) - 20f * s[i] * (sumSp - sp[i]);
            float dT = -0.5f * t[i] + (1f - t[i]) * (100f * sp[i]);
            float dD = -d[i] + Math.max(t[i], 0f) - p[i];
            float dP = Math.max(d[i], 0f) * g;
            f[i] = fi + dt * dF;
            q[i] += dt * dQ;
            scratch[i] = s[i] + dt * dS;
            t[i] += dt * dT;
            d[i] += dt * dD;
            p[i] += dt * dP;
        }
        float dA = PHI * (-rateDecay * a + vel);
        float dB = THETA * (-rateDecay * b + vel);
        float dG = -g + vm;
        float dR = -r + vm + 10f * (b - a);
        a += dt * dA;
        b += dt * dB;
        g += dt * dG;
        r += dt * dR;
        for (int i = 0; i < capacity; i++) {
            s[i] = scratch[i];
            if (s[i] > SELECT && !above[i]) {
                above[i] = true;
                selected[selectedCount++] = i;
            }
        }
    }

    public void reset() {
        resetKeepGo();
        g = 0f;
    }

    /**
     * Zero every motor variable except the GO signal G, which keeps decaying by Eq (18). Used after
     * a performance: the plans are cleared, but the gate reopens only as G falls.
     */
    public void resetKeepGo() {
        for (float[] v : new float[][] {f, q, s, t, d, p}) Arrays.fill(v, 0f);
        Arrays.fill(above, false);
        a = b = r = 0f;
        selectedCount = 0;
    }

    /** Cognitive-to-motor gate 1 - f4(G) of Eq (9): 1 open, 0 closed. */
    public float gate() {
        return 1f - f4(g);
    }

    /** Items selected for performance so far, in order (first crossing of S_i above .5). */
    public int[] selected() {
        return Arrays.copyOf(selected, selectedCount);
    }

    public int selectedCount() {
        return selectedCount;
    }

    public float[] f() { return f; }
    public float[] q() { return q; }
    public float[] s() { return s; }
    public float[] t() { return t; }
    public float[] d() { return d; }
    public float[] p() { return p; }
    public float g() { return g; }
    public float a() { return a; }
    public float b() { return b; }
    public float r() { return r; }
    public int getCapacity() { return capacity; }
    public float getRateDecay() { return rateDecay; }
}
