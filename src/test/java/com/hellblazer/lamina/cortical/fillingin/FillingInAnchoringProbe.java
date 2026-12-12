// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.fillingin;

import com.hellblazer.lamina.cortical.lightness.BhlawAnchoring;
import com.hellblazer.lamina.cortical.lightness.LightnessFrontEnd;
import com.hellblazer.lamina.cortical.lightness.LightnessParams;

/**
 * Where the F3a light-end excess comes from (docs/fillingin/README.md, D6). For each F3 display it anchors the lightness front end's M
 * (port 1) and the filled-in F with the same A27-A31 shortcut and, for each patch, swaps one ingredient of the anchoring at a time:
 * "input-only" anchors F with the gain and the normalizing maximum of M, "max-only" anchors M with the gain and the normalizing maximum of F.
 * The first line of each display checks that the probe's anchoring reproduces the stages' own lightness. Run:
 * {@code java -cp target/classes:target/test-classes com.hellblazer.lamina.cortical.fillingin.FillingInAnchoringProbe > docs/fillingin/f3-anchoring-probe.txt}
 * (the boundary is the lightness contrast, the option the first F3 run used; 17 displays at 200 x 200, a few minutes).
 */
public class FillingInAnchoringProbe {
    static final int N = FillingInStimuli.N;
    static final LightnessParams LP = LightnessParams.paper();
    static final float W = LP.white();

    /** A30 with psi from {@code top}: the pre-normalization value for input x. */
    static float[] pre(float top, float[] x, float[] out) {
        float psi = LP.bA() * W / (top * (LP.cA() - W));
        for (int i = 0; i < x.length; i++) out[i] = LP.cA() * psi * x[i] / (LP.bA() + psi * x[i]);
        return out;
    }

    /** Output of A27-A31 with the input's gain top and the normalization maximum taken from separate sources. */
    static float[] out(BhlawAnchoring an, float top, float[] x, float[] normSource, float[] res) {
        float[] a = pre(top, x, new float[x.length]);
        float[] na = pre(topOf(an, normSource), normSource, new float[x.length]);
        float norm = an.blurredMax(na);
        for (int i = 0; i < x.length; i++) res[i] = a[i] * W / norm;
        return res;
    }

    static float topOf(BhlawAnchoring an, float[] x) { return an.blurredMax(x); }

    static int argmaxBlur(BhlawAnchoring an) {
        float[] b = an.blurred();
        int bi = 0;
        for (int i = 1; i < b.length; i++) if (b[i] > b[bi]) bi = i;
        return bi;
    }

    static String where(int idx, FillingInStimuli.Rect[] regs) {
        int r = idx / N, c = idx % N;
        for (int k = 0; k < regs.length; k++) {
            var g = regs[k];
            if (r >= g.r0() && r < g.r1() && c >= g.c0() && c < g.c1()) {
                int e = Math.min(Math.min(r - g.r0(), g.r1() - 1 - r), Math.min(c - g.c0(), g.c1() - 1 - c));
                return String.format("region %d (%d,%d), %d px inside its edge", k, r, c, e);
            }
        }
        int best = Integer.MAX_VALUE;
        for (var g : regs) {
            int dr = Math.max(0, Math.max(g.r0() - r, r - (g.r1() - 1)));
            int dc = Math.max(0, Math.max(g.c0() - c, c - (g.c1() - 1)));
            best = Math.min(best, Math.max(dr, dc));
        }
        return String.format("outside all regions (%d,%d), %d px from the nearest", r, c, best);
    }

    public static void main(String[] args) {
        var displays = FillingInCapability.f3Displays(12);
        var fp = FillingInParams.printed();
        int totalOver = 0, totalPatches = 0, totalLightOver = 0, totalLight = 0;
        for (int k = 0; k < displays.size(); k++) {
            var d = displays.get(k);
            var regs = d.regions();
            LightnessFrontEnd fe = new LightnessFrontEnd(LP, N, N);
            fe.process(d.image(), 1e-4f);
            float[] port1 = fe.lightness().clone();
            float[] M = fe.pooled().clone();
            SurfaceLightness st = SurfaceLightness.lightnessContrast(LP, fp, N, N);
            st.process(fe);
            float[] filled = st.lightness().clone();
            float[] F = st.filled().clone();
            BhlawAnchoring an = new BhlawAnchoring(LP, N, N);
            double[] t = new double[1];
            // self-check: the probe's anchoring reproduces the stages' own lightness
            float topM0 = an.blurredMax(M);
            float[] chkM = out(an, topM0, M, M, new float[N * N]);
            float topF0 = an.blurredMax(F);
            float[] chkF = out(an, topF0, F, F, new float[N * N]);
            double dM = 0, dF = 0;
            for (int i = 0; i < N * N; i++) {
                dM = Math.max(dM, Math.abs(chkM[i] - port1[i]));
                dF = Math.max(dF, Math.abs(chkF[i] - filled[i]));
            }
            float topM = an.blurredMax(M);
            int locM = argmaxBlur(an);
            float topF = an.blurredMax(F);
            int locF = argmaxBlur(an);
            // top patch: the region with the largest port 1 lightness
            int topRegion = 0;
            double bestL1 = -1;
            for (int i = 0; i < regs.length; i++) {
                double l1 = regs[i].interior().mean(port1, N) / W;
                if (l1 > bestL1) { bestL1 = l1; topRegion = i; }
            }
            System.out.printf("display %d (%s): self-check max|anchor(M)-port1| %.2e, max|anchor(F)-filled| %.2e%n", k, d.kind(), dM, dF);
            System.out.printf("  port 1 blurred max of M %.5f at %s%n", topM, where(locM, regs));
            System.out.printf("  filled blurred max of F %.5f at %s%n", topF, where(locF, regs));
            System.out.printf("  top patch = region %d: port 1 %.4f, filled %.4f; interior/top ratio M %.4f, F %.4f%n",
                              topRegion, bestL1, regs[topRegion].interior().mean(filled, N) / W,
                              regs[topRegion].interior().mean(M, N) / topM, regs[topRegion].interior().mean(F, N) / topF);
            int over = 0, lightOver = 0, light = 0, n = regs.length;
            boolean detail = k == 1 || k == 0;
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < n; i++) {
                var in = regs[i].interior();
                double l1 = in.mean(port1, N) / W;
                double lf = in.mean(filled, N) / W;
                double rM = in.mean(M, N) / topM;
                double rF = in.mean(F, N) / topF;
                double a = in.mean(out(an, topM, F, M, new float[N * N]), N) / W - l1;
                double b = in.mean(out(an, topF, M, F, new float[N * N]), N) / W - l1;
                double e = lf - l1;
                totalPatches++;
                boolean isOver = Math.abs(e) > 0.10;
                if (isOver) over++;
                if (l1 > 0.40) { light++; if (isOver) lightOver++; }
                sb.append(String.format("  patch %2d port1 %.3f filled %.3f excess %+.3f | ratio M %.3f F %.3f | input-only %+.3f max-only %+.3f%s%n",
                                        i, l1, lf, e, rM, rF, a, b, isOver ? " OVER" : ""));
            }
            totalOver += over; totalLightOver += lightOver; totalLight += light;
            System.out.printf("  patches over 0.10: %d of %d; light (port 1 > 0.40): %d, over among them %d%n", over, n, light, lightOver);
            if (detail || over >= 4) System.out.print(sb);
        }
        System.out.printf("ALL: patches over 0.10 %d of %d; light patches over %d of %d%n", totalOver, totalPatches, totalLightOver, totalLight);
    }
}
