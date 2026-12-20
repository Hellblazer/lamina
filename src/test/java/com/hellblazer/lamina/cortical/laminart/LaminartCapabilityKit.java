// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartCapability.C2a;
import com.hellblazer.lamina.cortical.laminart.LaminartCapability.Ci;
import com.hellblazer.lamina.cortical.laminart.LaminartCapability.Scene;
import com.hellblazer.lamina.cortical.laminart.LaminartCapability.Setting;
import com.hellblazer.lamina.cortical.laminart.LaminartCapability.Snap;
import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.stats.SeedStreams;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiPredicate;
import java.util.function.Supplier;

import static com.hellblazer.lamina.cortical.laminart.LaminartCapability.*;

/**
 * lamina-n9v: C1 to C4 of {@link LaminartCapability} on the production kit circuit ({@link LaminartCircuit}, FP32, V1 and
 * V2, built with {@link LaminartCircuit.Options}), the same scenes, the same scoring and the same pass rules as the FP64
 * copy; only the driver differs. A run steps the kit at dt 0.1 (at every K, from the first step) until the largest per-step |dz|/dt over both areas is at
 * most the tolerance, a stop rule holds, or the cap (t 2500; 1500 for the C1 starts). Sampling is sequential: 12 samples,
 * then 12 more while a verdict straddles its bar, to 36; C1, C2a and C2b spend alpha across those looks by {@link KitSequential}'s
 * function (lamina-x0u), C3's bootstrap rule does not.
 *
 * <p>Run: {@code LaminartCapabilityKit SETTING MEASURES SEED THREADS [OUTFILE]}, MEASURES a comma list of c1, c2a, c2b, c2b2 (the redraw of 2026-12-10, {@link LaminartC2bRedraw}), c2b3 (the same redraw at the old 20 x 48 scale), c2b4 ({@link LaminartC2b4}: 12 x 1 bars at random sub-pixel phases, equal retinal drive, disjoint footprints, 36 x 88), c3,
 * c4. The setting is a {@link LaminartCapability#parse} spec; levers the kit has no option for (wrap, attention gains)
 * must be at the print, and speed must be 1.
 */
final class LaminartCapabilityKit {

    private LaminartCapabilityKit() {}

    static final int FIRST = 12, MAX = 36;
    static final double RATE_TOL = 1e-5;

    // ------------------------------------------------------------------ the kit

    static LaminartCircuit.Options options(Setting st) {
        var e = st.extras();
        var o = st.options();
        var p = st.params();
        if (e.wrap() || e.aExcit() != LaminartEquations.A_EXCIT || e.aInhib() != LaminartEquations.A_INHIB || e.attX() != 1 || e.speed() != 1) {
            throw new IllegalArgumentException("the kit has no option for this setting: " + st);
        }
        if (o.reflect() || o.symmetrisedW() || o.layer4NoBottomUp() || p.v21() != LaminartEquations.V21 || p.v12Y() != LaminartEquations.V12_4 || p.kernelSeed() != 0) {
            throw new IllegalArgumentException("the kit has no option for this setting: " + st);
        }
        return new LaminartCircuit.Options((float) e.wPlusScale(), (float) o.wMinusScale(), (float) o.hV1Scale(), (float) o.hV2Scale(),
                                           (float) o.tPlusV1Scale(), (float) p.tPlusV2Scale(), (float) e.tMinusScale(), (float) e.psi(),
                                           (float) e.gammaF(), (float) p.lambda(), (float) e.phi(), (float) e.cGain());
    }

    /** One kit circuit (batch 1) with its stimulus loaded; the state is rest. */
    static final class Kit {
        final LaminartCircuit circ;
        final LaminartLattice lat;
        final int rows, cols, n, nk, z1, z2;

        Kit(Setting st, Scene.Raster sc, double peak, double row, double col) {
            rows = sc.rows();
            cols = sc.cols();
            int planes = st.orientations(); // lamina-jho: 2 is the print's lattice; more planes take LaminartOrientations' kernels
            lat = new LaminartLattice(rows, cols, planes);
            n = lat.planeCells();
            nk = lat.cells();
            circ = new LaminartCircuit(lat, 1, LaminartOrientations.kernels(LaminartGateRuns.kernels(Bin.CENTRE, false), planes),
                                       LaminartOrientations.kernels(LaminartGateRuns.kernels(Bin.CENTRE, true), planes), options(st), st.cross());
            z1 = circ.stateOffsets()[3];
            z2 = circ.v2StateOffsets()[1];
            load(sc, peak * st.attScale(), row, col);
        }

        void load(Scene.Raster sc, double peak, double row, double col) {
            float[] im = new float[sc.image().length];
            for (int i = 0; i < im.length; i++) im[i] = (float) sc.image()[i];
            circ.stimulus(im, 0, (float) peak, (float) row, (float) col);
        }

        float[] s1() { return circ.v1().state(); }

        float[] s2() { return circ.v2().state(); }

        Snap snap() {
            double[] a = new double[nk], b = new double[nk];
            for (int i = 0; i < nk; i++) {
                a[i] = s1()[z1 + i];
                b[i] = s2()[z2 + i];
            }
            return new Snap(rows, cols, a, b);
        }

        /** Set one area's m, z, s cells from a copy's arrays. */
        void put(boolean area2, double[] m, double[] z, double[] s) {
            int[] o = area2 ? circ.v2StateOffsets() : circ.stateOffsets();
            int om = area2 ? o[0] : o[2], oz = area2 ? o[1] : o[3], os = area2 ? o[2] : o[4];
            float[] st = area2 ? s2() : s1();
            for (int i = 0; i < nk; i++) {
                st[om + i] = (float) m[i];
                st[oz + i] = (float) z[i];
                st[os + i] = (float) s[i];
            }
        }

        /** Copy the whole state of {@code other} (same lattice) into this circuit. */
        void copyState(Kit other) {
            System.arraycopy(other.s1(), 0, s1(), 0, s1().length);
            System.arraycopy(other.s2(), 0, s2(), 0, s2().length);
        }
    }

    record KitRun(Kit kit, double t, boolean converged, boolean diverged) {}

    /**
     * Steps until the rate is at most {@code tol}, {@code stop} holds (tested every 20 steps), or the cap, which is in time units. The
     * steps are all {@link LaminartGateRuns#DT}, 0.1, at every K (the K = 12 warm-up of lamina-82r.10 was removed in lamina-82r.22: the corrected
     * RateCheck accepts the first steps at 0.1); the rate is per unit time, over the dt of the step. The time reported is {@code steps * (double) DT},
     * the float widened, which is what a K = 2 record has always read (25000 steps: 2500.0000373).
     */
    static KitRun drive(Kit k, double capT, double tol, BiPredicate<Kit, Double> stop) {
        long cap = Math.round(capT / LaminartGateRuns.DT);
        int len = k.nk;
        float[] prev = new float[2 * len];
        long steps = 0;
        boolean conv = false, div = false;
        while (steps < cap) {
            for (int i = 0; i < len; i++) {
                prev[i] = k.s1()[k.z1 + i];
                prev[len + i] = k.s2()[k.z2 + i];
            }
            float dt = LaminartGateRuns.DT;
            k.circ.step(dt);
            steps++;
            double rate = 0, mx = 0;
            for (int i = 0; i < len; i++) {
                double a = k.s1()[k.z1 + i], b = k.s2()[k.z2 + i];
                if (!Double.isFinite(a) || !Double.isFinite(b)) {
                    div = true;
                    break;
                }
                rate = Math.max(rate, Math.max(Math.abs(a - prev[i]), Math.abs(b - prev[len + i])) / dt);
                mx = Math.max(mx, Math.max(Math.abs(a), Math.abs(b)));
            }
            if (div || mx > 1e3) {
                div = true;
                break;
            }
            if (steps >= 5 && rate <= tol) { // the first step only solves the equilibria and moves nothing
                conv = true;
                break;
            }
            if (stop != null && steps % 20 == 0 && stop.test(k, rate)) break;
        }
        return new KitRun(k, steps * (double) LaminartGateRuns.DT, conv, div);
    }

    static KitRun settle(Setting st, Scene.Raster sc, double peak, double row, double col) {
        return drive(new Kit(st, sc, peak, row, col), 2500, RATE_TOL, null);
    }

    // ------------------------------------------------------------------ C1

    static C1Sample c1Start(Setting st, int type, long seed, int idx) {
        var kit = startKit(st, Scene.Raster.blank(C1_ROWS, C1_COLS), type, seed, idx);
        var run = drive(kit, 1500, 1e-6, (k, rate) -> k.snap().max() <= THRESH && rate <= 1e-4);
        double mx = run.kit().snap().max();
        return new C1Sample(type == 0 ? "speckle" : "strip", idx, !run.diverged() && mx <= THRESH, mx, run.t(), run.converged());
    }

    /**
     * The kit on {@code scene} with {@link #c1Start}'s start state of (type, seed, idx), not yet driven. The draws are those of the
     * C1 lattice's stream {@code rng(seed, 100 * type + idx)}, laid on the scene's own lattice; the ghost strips (type 1) are
     * placed on the C1 lattice and need it.
     */
    static Kit startKit(Setting st, Scene.Raster scene, int type, long seed, int idx) {
        if (type == 1 && (scene.rows() != C1_ROWS || scene.cols() != C1_COLS)) throw new IllegalArgumentException("the strips are placed on the C1 lattice");
        var rng = SeedStreams.laminartC1StartRng(seed, type, idx);
        var kit = new Kit(st, scene, 0, 0, 0);
        if (st.orientations() == K) {
            var donor = st.build(scene, 0, 0, 0); // the copy only draws the start state; the kit runs it
            perturbStart(donor, type, rng);
            kit.put(false, donor.v1.m, donor.v1.z, donor.v1.s);
            kit.put(true, donor.v2.m, donor.v2.z, donor.v2.s);
        } else { // K planes: the same draws on rest arrays of K planes (the copy has two)
            double[][][] a = new double[2][3][kit.nk];
            perturbStart(a, kit.n, st.orientations(), type, rng);
            kit.put(false, a[0][1], a[0][0], a[0][2]);
            kit.put(true, a[1][1], a[1][0], a[1][2]);
        }
        return kit;
    }

    static C1Sample c1Offset(Setting st, long seed, int idx) {
        var sc = lineScene(SeedStreams.laminartC1OffsetRng(seed, idx), true);
        var on = settle(st, sc.raster(), 0, 0, 0);
        on.kit().load(Scene.Raster.blank(LINE_ROWS, LINE_COLS), 0, 0, 0);
        var off = drive(on.kit(), 1500, 1e-6, (k, rate) -> k.snap().max() <= THRESH && rate <= 1e-4);
        double mx = off.kit().snap().max();
        return new C1Sample("offset", idx, !on.diverged() && !off.diverged() && mx <= THRESH, mx, off.t(), off.converged());
    }

    static C1Sample c1Decay(Setting st, long seed, int idx) {
        var sc = lineScene(SeedStreams.laminartC1DecaySceneRng(seed, idx), false);
        var base = settle(st, sc.raster(), 0, 0, 0);
        if (!base.converged()) return new C1Sample("decay", idx, false, Double.NaN, base.t(), false);
        var rng = SeedStreams.laminartC1DecayPerturbationRng(seed, idx);
        var pert = new Kit(st, sc.raster(), 0, 0, 0);
        pert.copyState(base.kit());
        for (int area = 0; area < 2; area++) {
            int[] o = area == 0 ? pert.circ.stateOffsets() : pert.circ.v2StateOffsets();
            int om = area == 0 ? o[2] : o[0], oz = area == 0 ? o[3] : o[1], os = area == 0 ? o[4] : o[2];
            float[] s = area == 0 ? pert.s1() : pert.s2();
            for (int i = 0; i < pert.nk; i++) {
                s[oz + i] = (float) Math.min(1, Math.max(-LaminartEquations.PSI, s[oz + i] + 1e-3 * (2 * rng.nextDouble() - 1)));
                s[om + i] = (float) Math.max(0, s[om + i] + 1e-3 * (2 * rng.nextDouble() - 1));
                s[os + i] = (float) Math.max(0, s[os + i] + 1e-3 * (2 * rng.nextDouble() - 1));
            }
        }
        double d0 = zDiff(base.kit(), pert);
        int steps = (int) Math.round(1000 / DT); // dt 0.1: a 1e-3 perturbation of a settled state, like the power iteration
        for (int i = 0; i < steps; i++) {
            base.kit().circ.step((float) DT);
            pert.circ.step((float) DT);
        }
        double d1 = zDiff(base.kit(), pert);
        return new C1Sample("decay", idx, d1 <= .2 * d0, d1 / d0, base.t(), true);
    }

    private static double zDiff(Kit a, Kit b) {
        double mx = 0;
        for (int i = 0; i < a.nk; i++) {
            mx = Math.max(mx, Math.abs(a.s1()[a.z1 + i] - b.s1()[b.z1 + i]));
            mx = Math.max(mx, Math.abs(a.s2()[a.z2 + i] - b.s2()[b.z2 + i]));
        }
        return mx;
    }

    // ------------------------------------------------------------------ sequential driver helpers

    interface Sampler<T> { T at(int idx); }

    /** Grows {@code out} to {@code n} samples. */
    static <T> void grow(List<T> out, int n, Sampler<T> f, int threads) {
        var idx = new ArrayList<Integer>();
        for (int i = out.size(); i < n; i++) idx.add(i);
        out.addAll(pmap(idx, f::at, threads));
    }

    // The older rules look at 12, 24 and 36 samples (C1's offset and decay families every 6). Until lamina-x0u each look used a fixed 95% interval, which
    // made the chance of a false verdict 0.036 against 0.022 for the proportions and 0.054 against 0.025 for each C2b contrast. Each look now spends alpha
    // by the spending function of KitSequential (the O'Brien-Fleming type of RDR-101 R12), the information fraction of a look being n / MAX.

    private static final Map<Integer, double[]> Z_LOOKS = new ConcurrentHashMap<>();
    private static final Map<Long, Integer> PROPORTION = new ConcurrentHashMap<>();

    /** The looks of a rule that adds {@code step} samples at a time: 12, 24, 36 or 6, 12, ..., 36. */
    static int[] looks(int step) {
        if (step != 12 && step != 6) throw new IllegalArgumentException("step " + step);
        int[] n = new int[MAX / step];
        for (int k = 0; k < n.length; k++) n[k] = step * (k + 1);
        return n;
    }

    /** The z boundary at each look of the rule with this step (KitSequential's spending). */
    static double[] zLooks(int step) { return Z_LOOKS.computeIfAbsent(step, st -> KitSequential.zAtLooks(looks(st), MAX)); }

    /** The one-sided level an exact bound uses at the look with {@code n} samples: the normal tail of that look's z. */
    static double alphaAt(int n, int step) {
        if (n % step != 0 || n < step || n > MAX) throw new IllegalArgumentException("n = " + n + " is not a look of step " + step);
        return KitSequential.normalSf(zLooks(step)[n / step - 1]);
    }

    /** 1 verdict met, -1 clearly failed, 0 straddling: a proportion against the 0.70 bar, at the exact bound of the look with {@code n} samples. */
    static int proportionVerdict(int pass, int n, int step) {
        return PROPORTION.computeIfAbsent((long) step * 1_000_000 + n * 1_000L + pass, key -> {
            double alpha = alphaAt(n, step);
            if (cpLower(pass, n, alpha) >= P_LOWER) return 1;
            return 1 - cpLower(n - pass, n, alpha) < P_LOWER ? -1 : 0;
        });
    }

    /**
     * The t multipliers of the C2b rules at 12, 24 and 36 samples (df 11, 23, 35). The first two are the t quantiles of the nominal p of
     * {@link #zLooks} at their df, the last raised from 2.0907 to 2.100 so that the two-sided chance of a crossing at any look is 0.0500 over
     * 10^6 null runs (as KitSequential's last multiplier, R12). The test {@code LaminartSequentialRulesTest} checks both.
     */
    static final double[] T_BOUND = {4.666, 2.598, 2.100};

    static double tBound(int n) {
        if (n % FIRST != 0 || n < FIRST || n > MAX) throw new IllegalArgumentException("n = " + n + " is not a look of the C2b rule");
        return T_BOUND[n / FIRST - 1];
    }

    static int intervalVerdict(Ci c, double bar) { return c.lo() > bar ? 1 : c.hi() < bar ? -1 : 0; }

    // ------------------------------------------------------------------ measures

    static Report c1(Setting st, long seed, int threads) {
        var rep = new Report();
        rep.line("C1 stable rest on the kit, setting %s", st);
        String[] fams = {"speckle", "strip", "offset", "decay"};
        var res = new ArrayList<List<C1Sample>>();
        for (int f = 0; f < 4; f++) res.add(new ArrayList<>());
        for (int f = 0; f < 4; f++) {
            final int fam = f;
            Sampler<C1Sample> s = switch (f) {
                case 0 -> i -> c1Start(st, 0, seed, i);
                case 1 -> i -> c1Start(st, 1, seed, i);
                case 2 -> i -> c1Offset(st, seed, i);
                default -> i -> c1Decay(st, seed, i);
            };
            int n = f < 2 ? FIRST : 6;
            grow(res.get(fam), n, s, threads);
            int step = f < 2 ? 12 : 6;
            while (n < MAX && proportionVerdict((int) res.get(fam).stream().filter(C1Sample::pass).count(), res.get(fam).size(), step) == 0) {
                n += step;
                grow(res.get(fam), n, s, threads);
            }
        }
        for (int f = 0; f < 4; f++) {
            for (var r : res.get(f)) rep.line("SAMPLE c1 %s %d pass=%b endMax=%.4f t=%.1f conv=%b", r.family(), r.idx(), r.pass(), r.endMax(), r.t(), r.converged());
            rep.family(fams[f], (int) res.get(f).stream().filter(C1Sample::pass).count(), res.get(f).size(), alphaAt(res.get(f).size(), f < 2 ? 12 : 6));
        }
        rep.line("C1 %s", rep.met ? "MET" : "NOT MET");
        return rep;
    }

    /** One C2a stimulus: the odd indices carry the gap. */
    static C2a c2aSample(Setting st, long seed, int i) {
        var sc = lineScene(rng(seed, i), i % 2 == 1);
        return scoreLine(sc, settle(st, sc.raster(), 0, 0, 0).kit().snap());
    }

    static Report c2a(Setting st, long seed, int threads) {
        var rep = new Report();
        rep.line("C2a contour completion on a line, kit, setting %s", st);
        var res = new ArrayList<C2a>();
        Sampler<C2a> f = i -> c2aSample(st, seed, i);
        int n = FIRST;
        grow(res, n, f, threads);
        while (n < MAX && proportionVerdict((int) res.stream().filter(C2a::pass).count(), res.size(), 12) == 0) grow(res, n += 12, f, threads);
        int i = 0;
        for (var r : res) {
            rep.line("SAMPLE c2a %d gap=%b g=%d I=%.3f lineV2=%.3f gapV2=%.3f gapV1=%.3f outV1=%.3f outV2=%.3f pass=%b", i++, r.gap(), r.gapLen(), r.strength(),
                     r.lineV2(), r.gapV2(), r.gapV1(), r.outsideV1(), r.outsideV2(), r.pass());
        }
        rep.line("  line interior V2 plane 1: %s", tCi(res.stream().mapToDouble(C2a::lineV2).toArray()));
        rep.line("  gap middle V2 plane 1:    %s", tCi(res.stream().filter(C2a::gap).mapToDouble(C2a::gapV2).toArray()));
        rep.line("  parts: present %d/%d, filled %d/%d, no spread %d/%d", res.stream().filter(C2a::present).count(), res.size(),
                 res.stream().filter(C2a::filled).count(), res.stream().filter(C2a::gap).count(), res.stream().filter(C2a::noSpread).count(), res.size());
        rep.family("joint", (int) res.stream().filter(C2a::pass).count(), res.size(), alphaAt(res.size(), 12));
        rep.line("C2a %s", rep.met ? "MET" : "NOT MET");
        return rep;
    }

    static Report c2b(Setting st, long seed, int threads) {
        var rep = new Report();
        rep.line("C2b path among distractors, kit, setting %s", st);
        var res = new ArrayList<double[]>(); // per stimulus: deltaV2 at 0, 30, 60
        Sampler<double[]> f = i -> {
            var rc = pathRecipe(rng(seed, i));
            double[] d = new double[3];
            for (int j = 0; j < 3; j++) {
                var sc = render(rc, JITTERS[j]);
                d[j] = pathDelta(sc, settle(st, sc.raster(), 0, 0, 0).kit().snap(), true);
            }
            return d;
        };
        int n = FIRST;
        grow(res, n, f, threads);
        while (true) {
            int v = c2bVerdict(res);
            if (v != 0 || n >= MAX) break;
            grow(res, n += 12, f, threads);
        }
        double[][] d2 = new double[3][res.size()];
        for (int i = 0; i < res.size(); i++) {
            for (int j = 0; j < 3; j++) d2[j][i] = res.get(i)[j];
            rep.line("SAMPLE c2b %d deltaV2 %.4f %.4f %.4f", i, res.get(i)[0], res.get(i)[1], res.get(i)[2]);
        }
        for (int j = 0; j < 3; j++) rep.line("  jitter %2.0f  Delta V2 %s", JITTERS[j], tCi(d2[j]));
        var c = c2bIntervals(res);
        rep.line("  Delta(0) %s; paired 0-30 %s; paired 30-60 %s", c[0], c[1], c[2]);
        rep.met = c[0].lo() > 0 && c[1].lo() > 0 && c[2].lo() > 0;
        rep.line("C2b %s", rep.met ? "MET" : "NOT MET");
        return rep;
    }

    /** The three contrasts' intervals at the multiplier of the look with {@code res.size()} samples. */
    static Ci[] c2bIntervals(List<double[]> res) {
        int n = res.size();
        double mult = tBound(n);
        double[] a = new double[n], p01 = new double[n], p12 = new double[n];
        for (int i = 0; i < n; i++) {
            a[i] = res.get(i)[0];
            p01[i] = res.get(i)[0] - res.get(i)[1];
            p12[i] = res.get(i)[1] - res.get(i)[2];
        }
        return new Ci[] {tCi(a, mult), tCi(p01, mult), tCi(p12, mult)};
    }

    /** All three met: 1; any clearly failed: -1; otherwise 0. */
    static int c2bVerdict(List<double[]> res) {
        int worst = 1;
        for (var c : c2bIntervals(res)) {
            int v = intervalVerdict(c, 0);
            if (v == -1) return -1;
            if (v == 0) worst = 0;
        }
        return worst;
    }

    static Report c3(Setting st, long seed, int threads) {
        var rep = new Report();
        rep.line("C3 attention, kit, setting %s", st);
        var res = new ArrayList<double[]>();
        Sampler<double[]> f = i -> {
            var sc = twoBars(rng(seed, i));
            var sn = settle(st, sc.raster(), 0, 0, 0).kit().snap();
            var sa = settle(st, sc.raster(), ATT_PEAK, sc.attRow(true), sc.attCol(true)).kit().snap();
            double[] out = new double[8];
            int o = 0;
            for (boolean area2 : new boolean[] {false, true}) for (boolean a : new boolean[] {true, false}) {
                out[o++] = barResponse(sa, area2, sc.pixelsOf(a));
                out[o++] = barResponse(sn, area2, sc.pixelsOf(a));
            }
            return out;
        };
        int n = FIRST;
        grow(res, n, f, threads);
        while (n < MAX) {
            var r = c3Ratios(res);
            if (intervalVerdict(r[0], 1) != 0 && intervalVerdict(r[1], 1) != 0) break;
            grow(res, n += 12, f, threads);
        }
        var r = c3Ratios(res);
        for (int i = 0; i < res.size(); i++) rep.line("SAMPLE c3 %d V1 attA %.4f noA %.4f | V2 attA %.4f noA %.4f", i, res.get(i)[0], res.get(i)[1], res.get(i)[4], res.get(i)[5]);
        rep.line("  attended / none, V1 %s", r[0]);
        rep.line("  attended / none, V2 %s", r[1]);
        boolean enh = r[0].lo() > 1 && r[1].lo() > 1;
        var pos = new ArrayList<Integer>();
        for (int i = 0; i < 8; i++) pos.add(i);
        var alone = pmap(pos, i -> {
            var rg = SeedStreams.laminartAttentionAloneRng(seed, i);
            var blank = Scene.Raster.blank(ATT_ROWS, ATT_COLS);
            double row = rg.nextDouble() * (ATT_ROWS - 1), col = rg.nextDouble() * (ATT_COLS - 1);
            var run = drive(new Kit(st, blank, ATT_PEAK, row, col), 2000, RATE_TOL, null);
            return new double[] {run.kit().snap().max(), run.diverged() ? 1 : 0};
        }, threads);
        int silent = 0;
        double worst = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < alone.size(); i++) {
            worst = Math.max(worst, alone.get(i)[0]);
            if (alone.get(i)[0] <= THRESH && alone.get(i)[1] == 0) silent++;
            rep.line("SAMPLE c3alone %d maxZ=%.4f", i, alone.get(i)[0]);
        }
        rep.line("  attention alone: largest z %.4f, %d/%d positions subthreshold", worst, silent, alone.size());
        rep.met = enh && silent == alone.size();
        rep.line("C3 enhancement %s, attention alone %s -> %s", enh ? "met" : "NOT met", silent == alone.size() ? "met" : "NOT met", rep.met ? "MET" : "NOT MET");
        return rep;
    }

    static Ci[] c3Ratios(List<double[]> res) {
        int n = res.size();
        double[][] c = new double[8][n];
        for (int i = 0; i < n; i++) for (int k = 0; k < 8; k++) c[k][i] = res.get(i)[k];
        return new Ci[] {ratioCi(c[0], c[1]), ratioCi(c[4], c[5])};
    }

    static Report c4(Setting st) {
        var rep = new Report();
        rep.line("C4 Figs 1b and 3 orderings, kit, setting %s", st);
        var sts = new LaminartStimuli[] {LaminartStimuli.FIG1_LOW_FLANKERS, LaminartStimuli.FIG1_LOW_ALONE, LaminartStimuli.FIG3A, LaminartStimuli.FIG3B,
                                         LaminartStimuli.FIG3C};
        double[][] out = new double[sts.length][];
        for (int i = 0; i < sts.length; i++) {
            var in = sts[i].input();
            var run = drive(new Kit(st, new Scene.Raster(in.rows(), in.cols(), in.image()), 0, 0, 0), 2500, RATE_TOL, null);
            var k = run.kit();
            int planes = st.orientations(); // the readout's plane 1 is the horizontal plane, K/2 of K
            out[i] = LaminartReadout.read(sts[i], in.rows(), in.cols(), (r, c, o) -> k.s1()[k.z1 + k.lat.index(r, c, o == 0 ? 0 : planes / 2)]);
            rep.line("  %-18s t=%.0f conv=%b", sts[i], run.t(), run.converged());
        }
        double[] w = out[0], wo = out[1], a = out[2], iso = out[3], cross = out[4];
        boolean g1 = w[16] > wo[16] && w[17] > wo[17], g3 = iso[0] < cross[0] && cross[0] < a[0];
        rep.line("  Fig 1b cells 17/18 with %.4f %.4f without %.4f %.4f -> %s", w[16], w[17], wo[16], wo[17], g1 ? "ordering holds" : "ORDERING LOST");
        rep.line("  Fig 3e bar alone %.4f cross %.4f iso %.4f -> %s", a[0], cross[0], iso[0], g3 ? "ordering holds" : "ORDERING LOST");
        rep.met = g1 && g3;
        rep.line("C4 %s", rep.met ? "MET" : "NOT MET");
        return rep;
    }

    // ------------------------------------------------------------------ driver

    /** The rules a measure can run under: the kit's 12-then-12 (the default), or the group-sequential rule of RDR-101 ({@link KitSequential}). */
    static final String RULE_KIT = "kit", RULE_SEQUENTIAL = KitSequentialRun.RULE;

    /** The measures the sequential rule covers; C3 and C4 keep the kit's rule. */
    static boolean sequential(String measure, String rule) {
        return RULE_SEQUENTIAL.equals(rule) && java.util.Set.of("c1", "c2a", "c2b2", "c2b3", "c2b4").contains(measure);
    }

    /**
     * One measure. Under the sequential rule the report is also the output file: each look is appended to {@code out} as it is decided
     * and an existing block with a matching header is resumed ({@link KitSequentialRun}); {@code r} is C2b's V2 ratio (NaN for none).
     */
    static Report measure(String m, Setting st, long seed, int threads, String rule, double r, java.nio.file.Path out) {
        if (!RULE_KIT.equals(rule) && !RULE_SEQUENTIAL.equals(rule)) throw new IllegalArgumentException("rule: " + rule);
        if (sequential(m, rule)) {
            return switch (m) {
                case "c1" -> KitSequentialRun.c1(st, seed, threads, out);
                case "c2a" -> KitSequentialRun.c2a(st, seed, threads, out);
                case "c2b2" -> KitSequentialRun.c2b(LaminartC2bRedraw.DOUBLED, st, seed, r, threads, out);
                case "c2b4" -> KitSequentialRun.c2b(LaminartC2b4.GEO, st, seed, r, threads, out);
                default -> KitSequentialRun.c2b(LaminartC2bRedraw.ORIGINAL, st, seed, r, threads, out);
            };
        }
        return switch (m) {
            case "c1" -> c1(st, seed, threads);
            case "c2a" -> c2a(st, seed, threads);
            case "c2b" -> c2b(st, seed, threads);
            case "c2b2" -> LaminartC2bRedraw.c2b(st, seed, threads);
            case "c2b3" -> LaminartC2bRedraw.c2b(LaminartC2bRedraw.ORIGINAL, st, seed, threads);
            case "c2b4" -> LaminartC2bRedraw.c2b(LaminartC2b4.GEO, st, seed, threads);
            case "c3" -> c3(st, seed, threads);
            case "c4" -> c4(st);
            default -> throw new IllegalArgumentException(m);
        };
    }

    /**
     * {@code SETTING MEASURES SEED THREADS [OUTFILE [RULE [R]]]}: RULE is {@code kit} (default) or {@code sequential} (c1, c2a, c2b2, c2b3, c2b4; the
     * others keep the kit's rule); R is C2b's V2 ratio, recorded in the sequential header.
     */
    public static void main(String[] args) throws java.io.IOException {
        Setting st = parse(args[0]);
        long seed = Long.parseLong(args[2]);
        int threads = Integer.parseInt(args[3]);
        var out = args.length > 4 && !args[4].isEmpty() ? java.nio.file.Path.of(args[4]) : null;
        String rule = args.length > 5 && !args[5].isEmpty() ? args[5] : RULE_KIT;
        double r = args.length > 6 && !args[6].isEmpty() ? Double.parseDouble(args[6]) : Double.NaN;
        if (RULE_SEQUENTIAL.equals(rule)) Rdr101Calibration.requireRateCheck(Boolean.getBoolean(Rdr101Calibration.RATE_CHECK)); // the RDR-101 entry (docs/laminart/capability/rdr101.sh)
        for (String m : args[1].split(",")) {
            m = m.trim();
            long t0 = System.nanoTime();
            boolean durable = sequential(m, rule);
            Report rep = measure(m, st, seed, threads, rule, r, out);
            String timing = String.format(Locale.ROOT, "(kit %s, seed=%d, %.0f s)%n", m, seed, (System.nanoTime() - t0) / 1e9);
            if (durable) {
                System.out.print(rep.sb);
                System.out.print(timing); // the file already holds the block, line by line
            } else {
                rep.sb.append(timing);
                System.out.print(rep.sb);
                if (out != null) java.nio.file.Files.writeString(out, rep.sb.toString(), java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND);
            }
        }
    }
}
