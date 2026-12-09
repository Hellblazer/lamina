// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.zip.CRC32;

/**
 * The lamina-8jf scale study (docs/masking-field/kg14-scale-study/PROTOCOL.md, committed before any run): why the
 * calibrated KG14-shaped field picks a superset with one unpresented item in 9 of the 80 hold-out trials at
 * 516 to 3,609 chunks. Diagnostics only, with no intervention arm. This class holds the trial set, the choice of
 * J (the exact chunk) and J* (the superset), the read-only observer, the double recomputation of eq 6's terms,
 * the class split of the masking numerator, the gap integrals, the continuation to t = 30 and the writers. The
 * runs themselves (D0, R0 to R3) are driven by {@link Kg14ScaleStudyTest}; {@link Kg14ScaleStudyHarnessTest}
 * runs each of them on a few small trials.
 *
 * <p>Nothing here sets a bar, a gain or a reading that the protocol does not print. Where the protocol is silent
 * and the harness had to take a form to run at all, the form is named in a comment starting {@code PROTOCOL
 * GAP}, and the same line is reported to the owner.
 *
 * <p>Notation as the protocol's section 4: J the exact chunk, J* the superset, P the presented set, G(t) =
 * c_J - c_J*, the terms of {@code 4 dc/dt}: LEAK = -A c, BU = (1-c) R B bu, SE = (1-c) R D |K| f(c), FF =
 * -E (c+F) L ff, MASK = -E (c+F) H m, and {@code Γ_term(t) = (dt/4) Σ over steps before t (term_J - term_J*)}.
 */
final class Kg14ScaleStudy {

    static final double DT = Kg14KitTest.STEP;
    static final int FIRST_N = 5, LAST_N = 9, FIRST_SEED = 0, LAST_SEED = 4;
    /** The rows of a trace are every 1/16 time unit (16 steps at 2^-8). */
    static final int ROWS_PER_UNIT = 16;
    static final double AGREE = 2.2e-4, TERM_ERROR = 1e-3; // protocol section 5, R1; Amendment 1 (3,609 x 2^-24)
    static final double CLOSURE_PICK = 1e-5, CLOSURE_END = 4.6e-4; // protocol section 5, R1; Amendment 1 (7,680 x 2^-24)
    static final double ACTIVE = .01; // protocol section 5: counts of chunks with c > .01
    static final double STEP_RULE = 1.5; // protocol R3: largest self-rate x dt < 1.5
    static final double HOLD_MIN_Z = .99; // protocol H7
    static final double ROUNDING = 1e-5; // protocol H6
    static final long UNIT_STEPS = 176_711; // T2 dyad_rdr/094-step4-whole-step-cost
    static final double UNIT_SECONDS = 20.9; // the same record: one pass of the 80-trial hold-out, B = 1, lab-m
    static final double PULSE = Kg14Params.ALPHA + Kg14Params.BETA;

    static final String TRIALS = "trials.tsv", GAP = "gap.tsv", STATIC = "static-checks.txt", REPRODUCTION = "reproduction.txt",
            SCALING = "scaling.tsv", CFN = "cf-n.tsv", SUMMARY = "summary.txt";

    enum Cls { SELF, PAIR, TWINS, SUPER, PERM, SUB, OVER, DISJ }

    static final Cls[] CLASSES = Cls.values();
    static final String[] TERMS = {"LEAK", "BU", "SE", "FF", "MASK"};

    private Kg14ScaleStudy() {}

    // ------------------------------------------------------------------------------------------ trials

    /** One trial: n items, the weight draw seed, the prefix list 0 .. len-1. */
    record Trial(int n, int seed, int[] list) {
        int len() { return list.length; }

        String key() { return Kg14SelectivityTest.key(n, seed, list); }

        String name() { return "n" + n + "-s" + seed + "-l" + len(); }

        String text() { return join(list); }

        boolean hasSuperset() { return len() < Kg14Params.MAX_LIST; }

        Trial at(int items) { return new Trial(items, seed, list); }
    }

    static int[] prefix(int len) {
        int[] l = new int[len];
        for (int i = 0; i < len; i++) l[i] = i;
        return l;
    }

    /** The 100 trials: the hold-out (n = 6..9, seeds 0-4, lists 0 / 0 1 / 0 1 2 / 0 1 2 3) and its n = 5 partners. */
    static List<Trial> trials() {
        List<Trial> out = new ArrayList<>();
        for (int seed = FIRST_SEED; seed <= LAST_SEED; seed++) {
            for (int n = FIRST_N; n <= LAST_N; n++) {
                for (int len = 1; len <= Kg14Params.MAX_LIST; len++) out.add(new Trial(n, seed, prefix(len)));
            }
        }
        return out;
    }

    // ------------------------------------------------------------------------------------------ geometry

    /** The chunks of one field as bit masks, with the lookups the study needs. */
    static final class Geometry {
        final Kg14Description d;
        final int n, nc;
        final int[][] sets;
        final int[] mask, size;
        final float[] w;

        Geometry(Kg14Description d) {
            this.d = d;
            this.n = d.items();
            this.nc = d.chunkCount();
            this.sets = d.sets();
            this.w = d.w();
            mask = new int[nc];
            size = new int[nc];
            for (int j = 0; j < nc; j++) {
                size[j] = sets[j].length;
                for (int i : sets[j]) mask[j] |= 1 << i;
            }
        }

        /** The one chunk coding exactly this list. */
        int exact(int[] list) {
            int hit = -1;
            for (int j = 0; j < nc; j++) {
                if (d.exact(j, list)) {
                    if (hit >= 0) throw new IllegalStateException("two chunks code " + Arrays.toString(list));
                    hit = j;
                }
            }
            if (hit < 0) throw new IllegalStateException("no chunk codes " + Arrays.toString(list));
            return hit;
        }

        /** The weights {@code W_iJ} of chunk j on the presented items, as float bits. */
        int[] presentedBits(int j, int[] list) {
            int[] out = new int[list.length];
            for (int q = 0; q < list.length; q++) out[q] = Float.floatToRawIntBits(w[list[q] * nc + j]);
            return out;
        }

        /** Whether chunk k codes a proper superset of the presented set (it has more items and holds all of them). */
        boolean properSuper(int k, int pmask, int len) {
            return (mask[k] & pmask) == pmask && size[k] > len;
        }

        /** Whether chunk k is an identical twin of chunk js: the same size, a superset of P, the same weights on P. */
        boolean twin(int k, int js, int[] list, int pmask) {
            if (size[k] != size[js] || (mask[k] & pmask) != pmask) return false;
            for (int i : list) if (w[i * nc + k] != w[i * nc + js]) return false;
            return true;
        }

        /** The masking numerator's coefficients for chunk j: {@code |K|(1 + |K∩J|)} over every chunk K. */
        double[] numeratorWeights(int j) {
            double[] out = new double[nc];
            for (int k = 0; k < nc; k++) out[k] = size[k] * (1.0 + Integer.bitCount(mask[k] & mask[j]));
            return out;
        }

        /** Number of chunks that are identical twins of js, js not counted. */
        int twinCount(int js, int[] list) {
            if (js < 0) return 0;
            int pm = pmask(list), c = 0;
            for (int k = 0; k < nc; k++) if (k != js && twin(k, js, list, pm)) c++;
            return c;
        }
    }

    static int pmask(int[] list) {
        int m = 0;
        for (int i : list) m |= 1 << i;
        return m;
    }

    /**
     * Whether chunk k is in class c, for the numerator of chunk {@code self}, with {@code other} the other of
     * J and J* (-1 if J* does not exist) and {@code js} J* (-1 likewise). Each class is its own predicate, as the
     * protocol defines it (section 5, R1); {@link #classify} requires exactly one to hold for every chunk.
     */
    static boolean in(Cls c, Geometry g, int pm, int len, int[] list, int k, int self, int other, int js) {
        boolean rest = k != self && k != other;
        switch (c) {
            case SELF: return k == self;
            case PAIR: return other >= 0 && k == other;
            case TWINS: return rest && js >= 0 && g.twin(k, js, list, pm);
            case SUPER: return rest && g.properSuper(k, pm, len) && !(js >= 0 && g.twin(k, js, list, pm));
            case PERM: return rest && g.mask[k] == pm;
            case SUB: return rest && (g.mask[k] & ~pm) == 0 && g.mask[k] != pm;
            case OVER: return rest && (g.mask[k] & pm) != 0 && (g.mask[k] & pm) != pm && (g.mask[k] & ~pm) != 0;
            case DISJ: return rest && (g.mask[k] & pm) == 0;
            default: throw new IllegalStateException();
        }
    }

    /** Every chunk's class for the numerator of {@code self}; throws if any chunk is in none or in two. */
    static byte[] classify(Geometry g, int[] list, int self, int other, int js) {
        int pm = pmask(list), len = list.length;
        byte[] out = new byte[g.nc];
        for (int k = 0; k < g.nc; k++) {
            int hits = 0, which = -1;
            for (Cls c : CLASSES) {
                if (in(c, g, pm, len, list, k, self, other, js)) {
                    hits++;
                    which = c.ordinal();
                }
            }
            if (hits != 1) {
                throw new IllegalStateException("chunk " + k + " " + Arrays.toString(g.sets[k]) + " is in " + hits
                                                + " classes (self " + self + ", other " + other + ", J* " + js + ", list "
                                                + Arrays.toString(list) + ")");
            }
            out[k] = (byte) which;
        }
        return out;
    }

    /**
     * J* for a trial that picked {@code pick} with the chunk activities c: the pick when it is a proper superset
     * of P (a miss by a superset), else the proper superset of P with the largest c (lowest index on ties; a hit).
     * -1 when no superset exists (the 4-item lists). PROTOCOL GAP: a pick that is neither J nor a superset of P,
     * or no pick, has no "winning superset"; the largest-c superset is taken, as for a hit.
     */
    static int chooseJs(Geometry g, int[] list, int pick, float[] c) {
        int pm = pmask(list), len = list.length;
        if (len >= Kg14Params.MAX_LIST) return -1;
        if (pick >= 0 && g.properSuper(pick, pm, len)) return pick;
        int best = -1;
        for (int k = 0; k < g.nc; k++) {
            if (g.properSuper(k, pm, len) && (best < 0 || c[k] > c[best])) best = k;
        }
        return best;
    }

    // ------------------------------------------------------------------------------------------ closed forms of F5

    private static long binom(int n, int k) {
        if (k < 0 || k > n) return 0;
        long r = 1;
        for (int i = 1; i <= k; i++) r = r * (n - k + i) / i;
        return r;
    }

    private static long fact(int s) {
        long r = 1;
        for (int i = 2; i <= s; i++) r *= i;
        return r;
    }

    /** S(n) = Σ_K |K|, the sum of chunk sizes over the field of n items. */
    static long chunkSizeSum(int n) {
        long s = 0;
        for (int k = 1; k <= Kg14Params.MAX_LIST; k++) s += k * fact(k) * binom(n, k);
        return s;
    }

    /** T(n) = Σ_{K∋i} |K|, the same sum over the chunks holding one item. */
    static long perItemSizeSum(int n) {
        long s = 0;
        for (int k = 1; k <= Kg14Params.MAX_LIST; k++) s += k * fact(k) * binom(n - 1, k - 1);
        return s;
    }

    /** F5: norm_K = S(n) + |K| T(n). */
    static long norm(int n, int size) {
        return chunkSizeSum(n) + size * perItemSizeSum(n);
    }

    /** CF-N's normalizer by chunk size: the 205-chunk values (5 items) for any field. Index 0 unused. */
    static double[] cfnNorms() {
        double[] out = new double[Kg14Params.MAX_LIST + 1];
        for (int s = 1; s <= Kg14Params.MAX_LIST; s++) out[s] = norm(FIRST_N, s);
        return out;
    }

    // ------------------------------------------------------------------------------------------ references

    /** The recorded picks R0 compares with. */
    static class Reference {
        private final Map<String, Kg14Fixture.Trial> euler = new HashMap<>();
        private final Map<Integer, List<Kg14Fixture.Trial>> picks = new HashMap<>();

        Reference() {
            for (Kg14Fixture.Trial t : Kg14Fixture.eulerHoldout()) euler.put(Kg14SelectivityTest.key(t.nItems(), t.seed(), t.list()), t);
        }

        /** The recorded winner: the Euler fixture's for n >= 6, the probe's LSODA pick (winners only) for n <= 5. */
        int winner(Trial t) {
            if (t.n() >= 6) {
                Kg14Fixture.Trial e = euler.get(t.key());
                if (e == null) throw new IllegalStateException("no Euler fixture row for " + t.key());
                return e.winner();
            }
            return picks.computeIfAbsent(t.n(), Kg14Fixture::picks).stream()
                        .filter(p -> p.seed() == t.seed() && Arrays.equals(p.list(), t.list())).findFirst()
                        .orElseThrow(() -> new IllegalStateException("no probe pick for " + t.key())).winner();
        }
    }

    // ------------------------------------------------------------------------------------------ state statistics

    /** What the study reads off the chunk activities at the pick step and at t = 30. */
    record Stats(double cJ, double cS, boolean superAbove, boolean argmaxSuper, int argmax, double minZ, long hash) {}

    static Stats stats(Geometry g, int[] list, float[] lo, float[] c, int j, int js) {
        int pm = pmask(list), len = list.length;
        boolean above = false;
        int arg = 0;
        float max = c[0];
        for (int k = 0; k < g.nc; k++) {
            if (c[k] > max) {
                max = c[k];
                arg = k;
            }
            if (g.properSuper(k, pm, len) && c[k] > Kg14Params.THRESHOLD) above = true;
        }
        double minZ = Double.POSITIVE_INFINITY;
        for (int i : list) minZ = Math.min(minZ, lo[2 * g.n + i]);
        return new Stats(c[j], js >= 0 ? c[js] : Double.NaN, above, g.properSuper(arg, pm, len), arg, minZ, hash(c, g.nc));
    }

    static long hash(float[] c, int nc) {
        ByteBuffer bb = ByteBuffer.allocate(4 * nc);
        for (int j = 0; j < nc; j++) bb.putInt(Float.floatToRawIntBits(c[j]));
        CRC32 crc = new CRC32();
        crc.update(bb.array());
        return crc.getValue();
    }

    /** The chunk-sum interface both engines give: the sums of the state the last step read. */
    interface Sums {
        float bu(int j);

        float ff(int j);

        float m(int j);
    }

    static Sums sums(Kg14Circuit c) {
        return new Sums() {
            @Override public float bu(int j) { return c.bottomUp(j, 0); }

            @Override public float ff(int j) { return c.feedforward(j, 0); }

            @Override public float m(int j) { return c.masking(j, 0); }
        };
    }

    static Sums sums(Kg14Oracle o) {
        return new Sums() {
            @Override public float bu(int j) { return o.bottomUp(j, 0); }

            @Override public float ff(int j) { return o.feedforward(j, 0); }

            @Override public float m(int j) { return o.masking(j, 0); }
        };
    }

    /** The largest |eq 6 self-derivative| x dt over every chunk and step (the RDR-094 time-step rule's quantity). */
    static final class RateMeter {
        final Kg14Equations ref;
        final double dt;
        final float[] before;
        double max;

        RateMeter(Kg14Equations ref, int nc, double dt) {
            this.ref = ref;
            this.dt = dt;
            this.before = new float[nc];
        }

        void before(float[] c) { System.arraycopy(c, 0, before, 0, before.length); }

        void after(Sums s) {
            for (int j = 0; j < before.length; j++) {
                max = Math.max(max, Math.abs(ref.selfRate(j, before[j], s.bu(j), s.ff(j), s.m(j))) * dt);
            }
        }
    }

    // ------------------------------------------------------------------------------------------ the instrument

    /** Values the instrument holds at one time: the gap integrals and the closure residuals. */
    record Snap(double[] gam, double g, double resid, double residJ) {}

    /**
     * R1's read-only instrument. It reads x, Z and c of the engine at every step (the state the step reads),
     * recomputes eq 6's terms for J and J* in double from that state, compares bu, ff and m with the engine's,
     * accumulates the gap integrals and the per-class masking, and writes the recorded rows.
     */
    static final class Instrument {
        final Geometry g;
        final Kg14Equations ref;
        final int[] list;
        final int len, pm, J, Js, nc, n, steps, rowEvery;
        final double dt, E, F, L, H, normJ, normS;
        final double[] wJ, wS;
        final byte[] clsJ, clsS;
        final Set<Integer> extra = new HashSet<>();
        final RateMeter meter;
        int pickStep = -1;

        // the state the step reads, recomputed
        final double[] gk;
        final double[] numJ = new double[CLASSES.length], numS = new double[CLASSES.length];
        double numJt, numSt, cj, cs, buJ, ffJ, mJ, buS, ffS, mS;
        final double[] tJ = new double[5], tS = new double[5];

        // gap integrals so far (steps before the current time)
        final double[] gam = new double[5];
        final double[] gamMask = new double[CLASSES.length];
        double cumJ;

        // checks
        double maxRelBu, maxRelFf, maxRelM, worstRel;
        String worst = "";
        long f3Violations;
        int firstF3Step = -1;

        // outputs
        final List<String> rows = new ArrayList<>();
        final List<Integer> rowSteps = new ArrayList<>();
        final List<float[]> xz = new ArrayList<>();
        Snap pick, end;

        Instrument(Geometry g, Kg14Equations ref, int[] list, int j, int js, double dt, Set<Integer> extraRows) {
            this.g = g;
            this.ref = ref;
            this.list = list.clone();
            this.len = list.length;
            this.pm = pmask(list);
            this.J = j;
            this.Js = js;
            this.nc = g.nc;
            this.n = g.n;
            this.dt = dt;
            this.steps = Kg14Protocol.steps(dt);
            this.rowEvery = (int) Math.round(1.0 / ROWS_PER_UNIT / dt);
            Kg14Params p = g.d.params();
            E = p.e();
            F = p.f();
            L = p.l();
            H = p.h();
            normJ = ref.norm(j);
            normS = js >= 0 ? ref.norm(js) : Double.NaN;
            wJ = g.numeratorWeights(j);
            clsJ = classify(g, list, j, js, js);
            if (js >= 0) {
                wS = g.numeratorWeights(js);
                clsS = classify(g, list, js, j, js);
            } else {
                wS = null;
                clsS = null;
            }
            gk = new double[nc];
            if (extraRows != null) extra.addAll(extraRows);
            meter = new RateMeter(ref, nc, dt);
        }

        /** Record a row at this step as well (the pick step, once it is known). */
        void setPick(int at) {
            pickStep = at;
            extra.add(at);
        }

        void before(int s, float[] lo, float[] c) {
            meter.before(c);
            compute(lo, c);
            if (s == pickStep) pick = snap();
            if (s % rowEvery == 0 || extra.contains(s)) emit(s, lo, c);
            accumulate();
        }

        /** The engine's sums of the state step s read, against the recomputation; the self-rate of every chunk. */
        void after(int s, Sums sums) {
            check(s, "bu of J", sums.bu(J), buJ, 'b');
            check(s, "ff of J", sums.ff(J), ffJ, 'f');
            check(s, "m of J", sums.m(J), mJ, 'm');
            if (sums.ff(J) != 0f || ffJ != 0.0) flagF3(s);
            if (Js >= 0) {
                check(s, "bu of J*", sums.bu(Js), buS, 'b');
                check(s, "ff of J*", sums.ff(Js), ffS, 'f');
                check(s, "m of J*", sums.m(Js), mS, 'm');
                if (sums.ff(Js) != 0f || ffS != 0.0) flagF3(s);
            }
            meter.after(sums);
        }

        /** The state at t = 30: the last row, with no step after it. */
        void finish(int s, float[] lo, float[] c) {
            compute(lo, c);
            if (pick == null) pick = snap(); // no pick before the horizon: the pick state is the last one
            emit(s, lo, c);
            end = snap();
        }

        private void flagF3(int s) {
            f3Violations++;
            if (firstF3Step < 0) firstF3Step = s;
        }

        private void check(int s, String what, double circuit, double recomputed, char kind) {
            double rel = circuit == recomputed ? 0 : Math.abs(circuit - recomputed) / Math.max(Math.abs(circuit), Math.abs(recomputed));
            switch (kind) {
                case 'b' -> maxRelBu = Math.max(maxRelBu, rel);
                case 'f' -> maxRelFf = Math.max(maxRelFf, rel);
                default -> maxRelM = Math.max(maxRelM, rel);
            }
            if (rel > worstRel) {
                worstRel = rel;
                worst = what + " at step " + s + ": circuit " + circuit + ", recomputed " + recomputed;
            }
        }

        double maxRel() { return Math.max(maxRelBu, Math.max(maxRelFf, maxRelM)); }

        private double bu(int j, float[] lo) {
            double s = 0;
            for (int i : g.sets[j]) s += (double) lo[i] * lo[2 * n + i] * g.w[i * nc + j];
            return s;
        }

        private double ff(int j, float[] lo) {
            double s = 0;
            for (int k = 0; k < n; k++) if ((g.mask[j] >> k & 1) == 0) s += (double) lo[k] * lo[2 * n + k];
            return s;
        }

        private void terms(double[] t, int j, double c, double bu, double ff, double m) {
            t[0] = -Kg14Params.A * c;
            t[1] = (1 - c) * Kg14Params.R * Kg14Params.B * bu;
            t[2] = (1 - c) * Kg14Params.R * Kg14Params.D * g.size[j] * ref.signal(c, Kg14Params.F0);
            t[3] = -E * (c + F) * L * ff;
            t[4] = -E * (c + F) * H * m;
        }

        private void compute(float[] lo, float[] c) {
            for (int k = 0; k < nc; k++) gk[k] = ref.signal(c[k], Kg14Params.G0);
            Arrays.fill(numJ, 0);
            numJt = 0;
            for (int k = 0; k < nc; k++) {
                double v = gk[k] * wJ[k];
                numJ[clsJ[k]] += v;
                numJt += v;
            }
            cj = c[J];
            buJ = bu(J, lo);
            ffJ = ff(J, lo);
            mJ = numJt / normJ;
            terms(tJ, J, cj, buJ, ffJ, mJ);
            if (Js >= 0) {
                Arrays.fill(numS, 0);
                numSt = 0;
                for (int k = 0; k < nc; k++) {
                    double v = gk[k] * wS[k];
                    numS[clsS[k]] += v;
                    numSt += v;
                }
                cs = c[Js];
                buS = bu(Js, lo);
                ffS = ff(Js, lo);
                mS = numSt / normS;
                terms(tS, Js, cs, buS, ffS, mS);
            }
        }

        private void accumulate() {
            double h = dt / Kg14Params.TIME_SCALE;
            for (int q = 0; q < 5; q++) cumJ += tJ[q] * h;
            if (Js < 0) return;
            for (int q = 0; q < 5; q++) gam[q] += (tJ[q] - tS[q]) * h;
            for (int k = 0; k < CLASSES.length; k++) {
                gamMask[k] += h * (-E * (cj + F) * H * numJ[k] / normJ + E * (cs + F) * H * numS[k] / normS);
            }
        }

        private Snap snap() {
            double sum = 0;
            for (double v : gam) sum += v;
            double gg = Js >= 0 ? cj - cs : Double.NaN;
            return new Snap(gam.clone(), gg, Js >= 0 ? gg - sum : Double.NaN, cj - cumJ);
        }

        static List<String> header() {
            List<String> h = new ArrayList<>(List.of("step", "t"));
            for (String who : List.of("J", "S")) {
                for (String f : List.of("c", "LEAK", "BU", "SE", "FF", "MASK", "num", "norm")) h.add(f + "_" + who);
            }
            for (String p : List.of("numJ", "numS", "cnt")) for (Cls c : CLASSES) h.add(p + "_" + c);
            h.addAll(List.of("G", "gLEAK", "gBU", "gSE", "gFF", "gMASK", "resid", "residJ"));
            for (Cls c : CLASSES) h.add("gM_" + c);
            h.addAll(List.of("minZ", "argmax"));
            return h;
        }

        private void emit(int s, float[] lo, float[] c) {
            List<String> v = new ArrayList<>();
            v.add(Integer.toString(s));
            v.add(f(s * dt));
            terms(v, cj, tJ, numJt, normJ, true);
            terms(v, cs, tS, numSt, normS, Js >= 0);
            for (double x : numJ) v.add(f(x));
            for (double x : numS) v.add(Js >= 0 ? f(x) : "NA");
            int[] cnt = new int[CLASSES.length];
            for (int k = 0; k < nc; k++) if (c[k] > ACTIVE) cnt[clsJ[k]]++;
            for (int x : cnt) v.add(Integer.toString(x));
            Snap sn = snap();
            v.add(f(sn.g()));
            for (double x : gam) v.add(Js >= 0 ? f(x) : "NA");
            v.add(f(sn.resid()));
            v.add(f(sn.residJ()));
            for (double x : gamMask) v.add(Js >= 0 ? f(x) : "NA");
            double minZ = Double.POSITIVE_INFINITY;
            int arg = 0;
            float max = c[0];
            for (int i : list) minZ = Math.min(minZ, lo[2 * n + i]);
            for (int k = 1; k < nc; k++) {
                if (c[k] > max) {
                    max = c[k];
                    arg = k;
                }
            }
            v.add(f(minZ));
            v.add(Integer.toString(arg));
            rows.add(String.join("\t", v));
            rowSteps.add(s);
            float[] x = new float[2 * len];
            for (int q = 0; q < len; q++) {
                x[q] = lo[list[q]];
                x[len + q] = lo[2 * n + list[q]];
            }
            xz.add(x);
        }

        private static void terms(List<String> v, double c, double[] t, double num, double norm, boolean defined) {
            if (!defined) {
                for (int q = 0; q < 8; q++) v.add("NA");
                return;
            }
            v.add(f(c));
            for (double x : t) v.add(f(x));
            v.add(f(num));
            v.add(f(norm));
        }
    }

    // ------------------------------------------------------------------------------------------ engine runs

    /** One trial's run: the pick, the states at the pick and at the end, the checks and the rows. */
    static final class Out {
        int pick = -1, at;
        Stats atPick, atEnd;
        float[] cAtPick; // the chunk activities at the pick (oracle runs)
        double maxRate = Double.NaN;
        long steps;
        Instrument instr;
    }

    /** R0: the kit to the pick (B = 1), reading the largest self-rate on the way. */
    static Out runKitToPick(Kg14Circuit circuit, Kg14Equations ref, Trial t, double dt) {
        RateMeter meter = new RateMeter(ref, circuit.chunks(), dt);
        Sums s = sums(circuit);
        var observer = new Kg14Readout.StepObserver() {
            @Override public void before(int step) { meter.before(circuit.upper().state()); }

            @Override public void after(int step, int[] winner) { meter.after(s); }
        };
        var pick = Kg14Readout.select(circuit, new int[][] {t.list()}, dt, observer)[0];
        Out out = new Out();
        out.pick = pick.winner();
        out.at = pick.step();
        out.maxRate = meter.max;
        out.steps = pick.step();
        return out;
    }

    /**
     * R1: the kit to the pick through {@link Kg14Readout} with the instrument as its observer, then the same
     * circuit stepped to t = 30 with the protocol's input. The instrument's pick step is {@code expectedPick}.
     */
    static Out runKitInstrumented(Geometry g, Kg14Circuit circuit, Trial t, Instrument instr, double dt) {
        Sums s = sums(circuit);
        int n = g.n, steps = Kg14Protocol.steps(dt);
        var observer = new Kg14Readout.StepObserver() {
            @Override public void before(int step) { instr.before(step, circuit.lower().state(), circuit.upper().state()); }

            @Override public void after(int step, int[] winner) { instr.after(step, s); }
        };
        var pick = Kg14Readout.select(circuit, new int[][] {t.list()}, dt, observer)[0];
        Out out = new Out();
        out.pick = pick.winner();
        out.at = pick.step();
        out.steps = steps;
        out.instr = instr;
        instr.setPick(out.at);
        for (int step = out.at; step < steps; step++) {
            Kg14Protocol.write(t.list(), step, dt, circuit.input(), n, 0, 1);
            instr.before(step, circuit.lower().state(), circuit.upper().state());
            if (step == out.at) out.atPick = stats(g, t.list(), circuit.lower().state(), circuit.upper().state(), instr.J, instr.Js);
            circuit.step((float) dt);
            instr.after(step, s);
        }
        instr.finish(steps, circuit.lower().state(), circuit.upper().state());
        out.atEnd = stats(g, t.list(), circuit.lower().state(), circuit.upper().state(), instr.J, instr.Js);
        if (out.at >= steps) out.atPick = out.atEnd;
        out.maxRate = instr.meter.max;
        return out;
    }

    /**
     * R2 and R3: the oracle to t = 30, the readout rule of {@link Kg14Readout} copied (the first step end with some
     * c > .2, the largest c then, the lowest index on ties). With an instrument it is read as the kit is.
     */
    static Out runOracle(Geometry g, Kg14Oracle o, Trial t, Instrument instr, int j, int js, double dt) {
        int n = g.n, nc = g.nc, steps = Kg14Protocol.steps(dt);
        Sums s = instr == null ? null : sums(o);
        Out out = new Out();
        out.steps = steps;
        out.instr = instr;
        int win = -1, at = steps;
        Arrays.fill(o.input(), 0f);
        o.reset();
        for (int step = 0; step < steps; step++) {
            Kg14Protocol.write(t.list(), step, dt, o.input(), n, 0, 1);
            if (instr != null) instr.before(step, o.lo, o.up);
            if (step == at) {
                out.atPick = stats(g, t.list(), o.lo, o.up, j, js);
                out.cAtPick = o.up.clone();
            }
            o.step((float) dt);
            if (instr != null) instr.after(step, s);
            if (win < 0) {
                float[] c = o.up;
                int arg = 0;
                float max = c[0];
                for (int k = 1; k < nc; k++) {
                    if (c[k] > max) {
                        max = c[k];
                        arg = k;
                    }
                }
                if (max > Kg14Params.THRESHOLD) {
                    win = arg;
                    at = step + 1;
                    if (instr != null) instr.setPick(at);
                }
            }
        }
        if (instr != null) instr.finish(steps, o.lo, o.up);
        out.atEnd = stats(g, t.list(), o.lo, o.up, j, js);
        if (at >= steps) {
            out.atPick = out.atEnd;
            out.cAtPick = o.up.clone();
        }
        out.pick = win;
        out.at = at;
        out.maxRate = instr == null ? Double.NaN : instr.meter.max;
        return out;
    }

    // ------------------------------------------------------------------------------------------ files

    static String f(double v) {
        return Double.isNaN(v) ? "NA" : Double.toString(v);
    }

    static String join(int[] a) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < a.length; i++) sb.append(i > 0 ? " " : "").append(a[i]);
        return sb.toString();
    }

    static void write(Path file, List<String> lines) {
        try {
            Files.createDirectories(file.getParent());
            Files.write(file, lines);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static List<String> readLines(Path file) {
        try {
            return Files.exists(file) ? Files.readAllLines(file) : new ArrayList<>();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** A tab-separated file of rows from several runs, each row starting with its run; one run is rewritten at a time. */
    static final class RunFile {
        final Path path;
        final String header;

        RunFile(Path path, List<String> columns) {
            this.path = path;
            this.header = String.join("\t", columns);
        }

        /** Drop the run's old rows, keep the others, and start the file with the header. */
        void begin(String run) {
            List<String> keep = new ArrayList<>();
            keep.add(header);
            List<String> old = readLines(path);
            for (int i = 1; i < old.size(); i++) if (!old.get(i).startsWith(run + "\t")) keep.add(old.get(i));
            write(path, keep);
        }

        void append(String line) {
            try {
                Files.writeString(path, line + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
    }

    static final List<String> TRIAL_COLUMNS = List.of("run", "n", "seed", "list", "pick", "pick_step", "P", "A_pick", "A_end", "A", "J", "Jstar",
                                                      "twins", "t_pick", "G_pick", "cJ_pick", "cJstar_pick", "argmax30", "minZ_pick",
                                                      "maxRateDt", "hash_pick", "hash_end", "dt", "note");

    static final List<String> GAP_COLUMNS = List.of("run", "n", "seed", "list", "t_pick", "G_pick", "gLEAK_pick", "gBU_pick", "gSE_pick", "gFF_pick",
                                                    "gMASK_pick", "resid_pick", "residJ_pick", "G_30", "gLEAK_30", "gBU_30", "gSE_30", "gFF_30",
                                                    "gMASK_30", "resid_30", "residJ_30");

    static RunFile trialsFile(Path dir) { return new RunFile(dir.resolve(TRIALS), TRIAL_COLUMNS); }

    static RunFile gapFile(Path dir) { return new RunFile(dir.resolve(GAP), GAP_COLUMNS); }

    /** Replace the lines of the file that start with {@code tag + " "} by these. */
    static void section(Path file, String tag, List<String> lines) {
        List<String> keep = new ArrayList<>();
        for (String l : readLines(file)) if (!l.startsWith(tag + " ")) keep.add(l);
        for (String l : lines) keep.add(tag + " " + l);
        write(file, keep);
    }

    static Path gateFile(Path dir, String tag) { return dir.resolve(tag.equals("D0") ? STATIC : REPRODUCTION); }

    static boolean gatePassed(Path dir, String tag) {
        return readLines(gateFile(dir, tag)).contains(tag + " GATE PASS");
    }

    /** Parse a tab-separated file with a header into rows keyed by column. */
    static List<Map<String, String>> readTsv(Path file) {
        List<String> lines = readLines(file);
        List<Map<String, String>> out = new ArrayList<>();
        if (lines.isEmpty()) return out;
        String[] h = lines.get(0).split("\t", -1);
        for (int i = 1; i < lines.size(); i++) {
            String[] v = lines.get(i).split("\t", -1);
            Map<String, String> m = new LinkedHashMap<>();
            for (int c = 0; c < h.length && c < v.length; c++) m.put(h[c], v[c]);
            out.add(m);
        }
        return out;
    }

    static double num(Map<String, String> row, String col) {
        String v = row.get(col);
        return v == null || v.equals("NA") ? Double.NaN : Double.parseDouble(v);
    }

    static int inum(Map<String, String> row, String col) {
        String v = row.get(col);
        return v == null || v.equals("NA") ? -1 : Integer.parseInt(v);
    }

    /** The trial's rows of one run, by trial key. */
    static Map<String, Map<String, String>> rowsOf(Path dir, String run) {
        Map<String, Map<String, String>> out = new HashMap<>();
        for (Map<String, String> r : readTsv(dir.resolve(TRIALS))) {
            if (r.get("run").equals(run)) out.put(key(r), r);
        }
        return out;
    }

    static String key(Map<String, String> r) {
        return Integer.parseInt(r.get("n")) + "/" + Integer.parseInt(r.get("seed")) + "/["
               + r.get("list").trim().replace(" ", ", ") + "]";
    }

    /** One recorded trace: rows by step. */
    static final class Trace {
        final Map<String, Integer> col = new HashMap<>();
        final TreeMap<Integer, double[]> rows = new TreeMap<>();

        static Trace read(Path file) {
            Trace t = new Trace();
            List<String> lines = readLines(file);
            if (lines.isEmpty()) throw new IllegalStateException("no trace " + file);
            String[] h = lines.get(0).split("\t", -1);
            for (int c = 0; c < h.length; c++) t.col.put(h[c], c);
            for (int i = 1; i < lines.size(); i++) {
                String[] v = lines.get(i).split("\t", -1);
                double[] r = new double[v.length];
                for (int c = 0; c < v.length; c++) r[c] = v[c].equals("NA") ? Double.NaN : Double.parseDouble(v[c]);
                t.rows.put((int) r[0], r);
            }
            return t;
        }

        double get(int step, String name) {
            double[] r = rows.get(step);
            return r == null ? Double.NaN : r[col.get(name)];
        }

        boolean has(int step) { return rows.containsKey(step); }
    }

    static Path tracePath(Path dir, String sub, Trial t) { return dir.resolve(sub).resolve(t.name() + ".tsv"); }

    // ------------------------------------------------------------------------------------------ field cache

    /** The (seed, n) field with the circuit, the independent reference and the geometry; the last one is kept. */
    static final class Fields {
        private int seed = -1, n = -1;
        private boolean lesion;
        Geometry g;
        Kg14Equations ref;
        Kg14Circuit circuit;

        void use(Trial t) { use(t, null); }

        /** With {@code normBySize} the reference is CF-N's and no kit circuit is built. */
        void use(Trial t, double[] normBySize) {
            if (g != null && seed == t.seed() && n == t.n() && lesion == (normBySize != null)) return;
            seed = t.seed();
            n = t.n();
            lesion = normBySize != null;
            Kg14Description d = Kg14Fixture.field(t.seed(), t.n());
            g = new Geometry(d);
            ref = normBySize == null ? new Kg14Equations(d) : new Kg14Equations(d, normBySize);
            circuit = normBySize == null ? new Kg14Circuit(d, 1) : null;
        }
    }

    static String group(Trial t) { return "seed " + t.seed() + " list " + t.text(); }

    // ------------------------------------------------------------------------------------------ gates and reports

    /** One run's checks: failures by outcome and informational lines. */
    static final class Gate {
        final String tag;
        final List<String> info = new ArrayList<>();
        final List<String> o0 = new ArrayList<>(), o1 = new ArrayList<>();
        long steps;
        double seconds;

        Gate(String tag) { this.tag = tag; }

        boolean passed() { return o0.isEmpty() && o1.isEmpty(); }

        List<String> lines() {
            List<String> out = new ArrayList<>(info);
            out.add(String.format(Locale.ROOT, "TIME steps=%d seconds=%.1f unit=%.2f", steps, seconds, seconds / UNIT_SECONDS));
            for (String s : o1) out.add("FAIL O1 " + s);
            for (String s : o0) out.add("FAIL O0 " + s);
            out.add(passed() ? "GATE PASS" : "GATE FAIL " + (o1.isEmpty() ? "O0" : "O1"));
            return out;
        }

        void write(Path dir) { section(gateFile(dir, tag), tag, lines()); }
    }

    // ------------------------------------------------------------------------------------------ rows

    /** One line of trials.tsv. {@code o.atEnd} null means the run stopped at the pick (R0). */
    static String trialRow(String run, Trial t, Out o, Geometry g, int j, int js, double dt, String note) {
        boolean picked = o.pick >= 0;
        boolean p = picked && g.d.exact(o.pick, t.list());
        boolean aPick = picked && !o.atPick.superAbove();
        boolean haveEnd = o.atEnd != null;
        boolean aEnd = haveEnd && !o.atEnd.argmaxSuper();
        String a = !haveEnd ? "NA" : bit(picked && aPick && aEnd);
        double gPick = o.atPick == null ? Double.NaN : o.atPick.cJ() - o.atPick.cS();
        List<String> v = new ArrayList<>();
        v.add(run);
        v.add(Integer.toString(t.n()));
        v.add(Integer.toString(t.seed()));
        v.add(t.text());
        v.add(Integer.toString(o.pick));
        v.add(Integer.toString(o.at));
        v.add(bit(p));
        v.add(bit(aPick));
        v.add(haveEnd ? bit(aEnd) : "NA");
        v.add(a);
        v.add(Integer.toString(j));
        v.add(js >= 0 ? Integer.toString(js) : "NA");
        v.add(js >= 0 ? Integer.toString(g.twinCount(js, t.list())) : "NA");
        v.add(picked ? f(o.at * dt) : "NA");
        v.add(f(gPick));
        v.add(f(o.atPick.cJ()));
        v.add(f(o.atPick.cS()));
        v.add(haveEnd ? Integer.toString(o.atEnd.argmax()) : "NA");
        v.add(f(o.atPick.minZ()));
        v.add(f(o.maxRate));
        v.add(Long.toString(o.atPick.hash()));
        v.add(haveEnd ? Long.toString(o.atEnd.hash()) : "NA");
        v.add(Double.toString(dt));
        v.add(note);
        return String.join("\t", v);
    }

    static String bit(boolean b) { return b ? "1" : "0"; }

    static String gapRow(String run, Trial t, Instrument in, double dt, int at) {
        List<String> v = new ArrayList<>(List.of(run, Integer.toString(t.n()), Integer.toString(t.seed()), t.text(), f(at * dt)));
        for (Snap s : new Snap[] {in.pick, in.end}) {
            v.add(f(s.g()));
            for (double x : s.gam()) v.add(f(x));
            v.add(f(s.resid()));
            v.add(f(s.residJ()));
        }
        return String.join("\t", v);
    }

    static void writeTrace(Path dir, String sub, Trial t, Instrument in) {
        List<String> lines = new ArrayList<>();
        lines.add(String.join("\t", Instrument.header()));
        lines.addAll(in.rows);
        write(tracePath(dir, sub, t), lines);
    }

    // ------------------------------------------------------------------------------------------ D0

    /**
     * D0, the static checks with no integration: F1 (the r rows equal across n; the weights of J and of every J+ twin
     * on the presented items equal across n), F5 (the oracle's 1/norm_K and the reference's norm_K equal
     * S + |K| T) and the class partition. A failure is a defect (O1). PROTOCOL GAP: J* is unknown before R0, so the
     * partition is checked here for J alone and for evenly spaced candidates J* (at most {@value #PARTITION_CANDIDATES}
     * per trial); R1 checks the partition for the real J* of every trial.
     */
    static final int PARTITION_CANDIDATES = 64;

    static Gate d0(List<Trial> trials, Path dir) {
        Gate gate = new Gate("D0");
        long t0 = System.nanoTime();
        Map<String, Geometry> fields = new HashMap<>();
        java.util.function.BiFunction<Integer, Integer, Geometry> geo = (seed, n) ->
            fields.computeIfAbsent(seed + "/" + n, k -> new Geometry(Kg14Fixture.field(seed, n)));

        // F1, the r rows
        Set<String> pairs = new java.util.TreeSet<>();
        for (Trial t : trials) pairs.add(t.seed() + "/" + t.n());
        int rRows = 0;
        for (String p : pairs) {
            int seed = Integer.parseInt(p.split("/")[0]), n = Integer.parseInt(p.split("/")[1]);
            double[][] a = Kg14Fixture.r(seed, n), b = Kg14Fixture.r(seed, FIRST_N);
            for (int s = 2; s <= Kg14Params.MAX_LIST; s++) {
                rRows++;
                if (!Arrays.equals(a[s], b[s])) gate.o1.add("F1: r[" + s + "] of seed " + seed + " at " + n + " items differs from 5 items");
            }
        }
        gate.info.add("F1 r vectors: " + rRows + " rows (seed, n, size) compared with the 5-item rows, " + (gate.o1.size()) + " differ");

        // F1, the weights of J and of every J+ twin on the presented items
        int jChecked = 0, groups = 0;
        for (Trial t : trials) {
            Geometry gn = geo.apply(t.seed(), t.n()), g5 = geo.apply(t.seed(), FIRST_N);
            int jn = gn.exact(t.list()), j5 = g5.exact(t.list());
            jChecked++;
            if (!Arrays.equals(gn.presentedBits(jn, t.list()), g5.presentedBits(j5, t.list()))) {
                gate.o1.add("F1: W of J on the presented items differs between n = " + t.n() + " and 5 (" + t.key() + ")");
            }
            if (!t.hasSuperset()) continue;
            Map<String, Integer> cn = twinGroups(gn, t.list()), c5 = twinGroups(g5, t.list());
            if (!cn.keySet().equals(c5.keySet())) gate.o1.add("F1: the J+ weight vectors differ between n = " + t.n() + " and 5 (" + t.key() + ")");
            for (var e : cn.entrySet()) {
                groups++;
                if (e.getValue() != t.n() - t.len()) {
                    gate.o1.add("F1: " + e.getValue() + " twins of a J+ ordering at n = " + t.n() + " list " + t.text() + ", expected " + (t.n() - t.len()));
                }
            }
            for (var e : c5.entrySet()) {
                if (e.getValue() != FIRST_N - t.len()) gate.o1.add("F1: twin count at 5 items, " + t.key());
            }
        }
        gate.info.add("F1 weights: J compared on " + jChecked + " trials, " + groups + " J+ ordering groups, each of n - |P| bit-equal twins");

        // F5
        Set<Integer> ns = new java.util.TreeSet<>();
        for (Trial t : trials) ns.add(t.n());
        long normChecked = 0;
        for (int n : ns) {
            Geometry g = geo.apply(0, n);
            Kg14Equations eq = new Kg14Equations(g.d);
            Kg14Oracle oracle = new Kg14Oracle(g.d, 1, true);
            for (int j = 0; j < g.nc; j++) {
                long expected = norm(n, g.size[j]);
                float inv = (float) (1.0 / expected);
                normChecked++;
                if (eq.norm(j) != expected) gate.o1.add("F5: reference norm of chunk " + j + " at " + n + " items is " + eq.norm(j) + ", S + |K| T is " + expected);
                if (!(Math.abs(oracle.invNorm(j) - inv) <= Math.ulp(inv))) {
                    gate.o1.add("F5: oracle 1/norm of chunk " + j + " at " + n + " items is " + oracle.invNorm(j) + ", 1/(S + |K| T) is " + inv);
                }
            }
            gate.info.add(String.format(Locale.ROOT, "F5 n=%d (%d chunks): S=%d T=%d norm(|K|=1..4)=%d %d %d %d", n, g.nc, chunkSizeSum(n),
                                        perItemSizeSum(n), norm(n, 1), norm(n, 2), norm(n, 3), norm(n, 4)));
        }
        gate.info.add("F5 chunks checked: " + normChecked + " (oracle 1/norm to 1 ulp, reference norm exactly)");

        // class partition
        long classifications = 0;
        for (Trial t : trials) {
            Geometry g = geo.apply(t.seed(), t.n());
            int j = g.exact(t.list()), pm = pmask(t.list());
            classify(g, t.list(), j, -1, -1);
            classifications++;
            List<Integer> cands = new ArrayList<>();
            for (int k = 0; k < g.nc; k++) if (g.properSuper(k, pm, t.len())) cands.add(k);
            int stride = Math.max(1, (cands.size() + PARTITION_CANDIDATES - 1) / PARTITION_CANDIDATES);
            for (int q = 0; q < cands.size(); q += stride) {
                try {
                    classify(g, t.list(), j, cands.get(q), cands.get(q));
                    classify(g, t.list(), cands.get(q), j, cands.get(q));
                    classifications += 2;
                } catch (IllegalStateException e) {
                    gate.o1.add("class partition: " + e.getMessage());
                }
            }
        }
        gate.info.add("class partition: " + classifications + " classifications over " + trials.size() + " trials, every chunk in exactly one class");
        gate.seconds = (System.nanoTime() - t0) / 1e9;
        gate.write(dir);
        return gate;
    }

    private static Map<String, Integer> twinGroups(Geometry g, int[] list) {
        int pm = pmask(list);
        Map<String, Integer> out = new LinkedHashMap<>();
        for (int k = 0; k < g.nc; k++) {
            if (g.size[k] == list.length + 1 && (g.mask[k] & pm) == pm) out.merge(Arrays.toString(g.presentedBits(k, list)), 1, Integer::sum);
        }
        return out;
    }

    // ------------------------------------------------------------------------------------------ R0

    /**
     * R0, reproduction on the kit to the pick, B = 1: the pick equals the recorded one (the Euler fixture's at n >= 6, or a
     * twin that passes {@link Kg14SelectivityTest#symmetricTie}; the probe's winner at n <= 5). Writes each trial's row,
     * with J* and the hash of c at the pick, to trials.tsv as the trial finishes.
     */
    static Gate r0(List<Trial> trials, Path dir, Reference reference, double dt) {
        Gate gate = new Gate("R0");
        RunFile tf = trialsFile(dir);
        tf.begin("R0");
        Fields fs = new Fields();
        int equal = 0, ties = 0, differ = 0, noPick = 0;
        long t0 = System.nanoTime();
        for (Trial t : trials) {
            fs.use(t);
            Out o = runKitToPick(fs.circuit, fs.ref, t, dt);
            float[] c = fs.circuit.upper().state().clone();
            float[] lo = fs.circuit.lower().state();
            int j = fs.g.exact(t.list());
            int js = chooseJs(fs.g, t.list(), o.pick, c);
            o.atPick = stats(fs.g, t.list(), lo, c, j, js);
            int expected = reference.winner(t);
            String note = "";
            if (o.pick == expected) {
                equal++;
            } else if (t.n() >= 6 && Kg14SelectivityTest.symmetricTie(fs.g.d, t.list(), o.pick, expected, c) != null) {
                ties++;
                note = "symmetric tie with recorded chunk " + expected;
            } else {
                differ++;
                note = "DIFFERS from recorded chunk " + expected;
                gate.o0.add("R0: " + t.key() + " kit picks " + o.pick + ", recorded " + expected);
            }
            if (o.pick < 0) noPick++;
            tf.append(trialRow("R0", t, o, fs.g, j, js, dt, note));
            gate.steps += o.steps;
        }
        gate.seconds = (System.nanoTime() - t0) / 1e9;
        gate.info.add("trials " + trials.size() + ": " + equal + " equal to the recorded pick, " + ties + " symmetric ties, " + differ + " differ, " + noPick + " no pick");
        gate.write(dir);
        return gate;
    }

    // ------------------------------------------------------------------------------------------ R1

    /** Compare two float values in units of the last place: 0 for equal, a large number for opposite signs. */
    static long ulps(float a, float b) {
        if (a == b) return 0;
        if ((a < 0) != (b < 0)) return Long.MAX_VALUE;
        return Math.abs((long) Float.floatToRawIntBits(a) - Float.floatToRawIntBits(b));
    }

    /**
     * R1, the instrumented baseline: the kit to t = 30 with the read-only observer. Checks (O0): the picks equal R0's, bit for bit in c at
     * the pick; recomputed bu, ff and m agree with the circuit's within 1e-5 relative (a disagreement above 1e-3 is a term
     * error, O1); closure of G with the sum of the gap integrals within 1e-5 at the pick and 1e-4 at t = 30; x and Z of the
     * presented items equal across n (F2, within 1 ulp). F3 (ff of J and J* zero at every step) is O1.
     */
    static Gate r1(List<Trial> trials, Path dir, double dt) {
        Gate gate = new Gate("R1");
        Map<String, Map<String, String>> r0 = rowsOf(dir, "R0");
        RunFile tf = trialsFile(dir), gf = gapFile(dir);
        tf.begin("R1");
        gf.begin("R1");
        Fields fs = new Fields();
        Map<String, Instrument> five = new HashMap<>(); // (seed, len) -> the n = 5 instrument, for F2
        int same = 0;
        double maxBu = 0, maxFf = 0, maxM = 0, maxResidPick = 0, maxResidEnd = 0, maxResidJ = 0, maxRate = 0, worstRel = 0;
        String worstAt = "", worstClosure = "";
        int overAgree = 0, overClosure = 0;
        long f3 = 0, f2Rows = 0, f2Max = 0;
        long t0 = System.nanoTime();
        for (Trial t : trials) {
            Map<String, String> base = r0.get(t.key());
            if (base == null) {
                gate.o0.add("R1: no R0 row for " + t.key());
                continue;
            }
            fs.use(t);
            int j = inum(base, "J"), js = inum(base, "Jstar");
            if (j != fs.g.exact(t.list())) gate.o0.add("R1: J of " + t.key() + " differs from R0's");
            Set<Integer> extra = new HashSet<>();
            extra.add(inum(base, "pick_step"));
            Map<String, String> partner = r0.get(t.at(FIRST_N).key());
            if (partner != null) extra.add(inum(partner, "pick_step"));
            Instrument in;
            try {
                in = new Instrument(fs.g, fs.ref, t.list(), j, js, dt, extra);
            } catch (IllegalStateException e) {
                gate.o1.add("R1 class partition: " + e.getMessage());
                continue;
            }
            Out o = runKitInstrumented(fs.g, fs.circuit, t, in, dt);
            gate.steps += o.steps;
            // non-interference
            boolean quiet = o.pick == inum(base, "pick") && o.at == inum(base, "pick_step")
                            && Long.toString(o.atPick.hash()).equals(base.get("hash_pick"))
                            && o.atPick.cJ() == num(base, "cJ_pick")
                            && (js < 0 || o.atPick.cS() == num(base, "cJstar_pick"));
            if (quiet) same++;
            else gate.o0.add("R1: " + t.key() + " the observed run differs from R0 (pick " + o.pick + " at " + o.at + ", R0 " + base.get("pick") + " at " + base.get("pick_step") + ")");
            // agreement
            maxBu = Math.max(maxBu, in.maxRelBu);
            maxFf = Math.max(maxFf, in.maxRelFf);
            maxM = Math.max(maxM, in.maxRelM);
            if (in.worstRel > worstRel) {
                worstRel = in.worstRel;
                worstAt = t.key() + " " + in.worst;
            }
            if (in.maxRel() > AGREE) overAgree++;
            if (in.maxRel() > TERM_ERROR) gate.o1.add("R1: term error in " + t.key() + ": recomputed and circuit sums differ by " + in.maxRel() + " relative");
            else if (in.maxRel() > AGREE) gate.o0.add("R1: " + t.key() + " recomputed and circuit sums differ by " + in.maxRel() + " relative (bar " + AGREE + ")");
            // F3
            f3 += in.f3Violations;
            if (in.f3Violations > 0) gate.o1.add("F3: ff of J or J* is not 0 in " + t.key() + " (" + in.f3Violations + " steps, first " + in.firstF3Step + ")");
            // closure
            maxResidJ = Math.max(maxResidJ, Math.max(Math.abs(in.pick.residJ()), Math.abs(in.end.residJ())));
            maxRate = Math.max(maxRate, o.maxRate);
            if (js >= 0) {
                maxResidPick = Math.max(maxResidPick, Math.abs(in.pick.resid()));
                if (Math.abs(in.end.resid()) > maxResidEnd) worstClosure = t.key();
                maxResidEnd = Math.max(maxResidEnd, Math.abs(in.end.resid()));
                if (!(Math.abs(in.pick.resid()) <= CLOSURE_PICK) || !(Math.abs(in.end.resid()) <= CLOSURE_END)) overClosure++;
                if (!(Math.abs(in.pick.resid()) <= CLOSURE_PICK)) gate.o0.add("R1: closure at the pick of " + t.key() + " is " + in.pick.resid() + " (bar " + CLOSURE_PICK + ")");
                if (!(Math.abs(in.end.resid()) <= CLOSURE_END)) gate.o0.add("R1: closure at t = 30 of " + t.key() + " is " + in.end.resid() + " (bar " + CLOSURE_END + ")");
                gf.append(gapRow("R1", t, in, dt, o.at));
            }
            // F2
            String gk = t.seed() + "/" + t.len();
            if (t.n() == FIRST_N) {
                five.put(gk, in);
            } else if (five.containsKey(gk)) {
                Instrument a = five.get(gk);
                for (int q = 0; q < in.rowSteps.size(); q++) {
                    int qa = a.rowSteps.indexOf(in.rowSteps.get(q));
                    if (qa < 0) continue;
                    float[] u = a.xz.get(qa), w = in.xz.get(q);
                    for (int e = 0; e < u.length; e++) {
                        long d = ulps(u[e], w[e]);
                        f2Max = Math.max(f2Max, d);
                        if (d > 1) {
                            gate.o0.add("F2: x or Z of the presented items differs by " + d + " ulp between n = 5 and " + t.n() + " at step " + in.rowSteps.get(q) + " (" + t.key() + ")");
                            break;
                        }
                    }
                    f2Rows++;
                }
            }
            tf.append(trialRow("R1", t, o, fs.g, j, js, dt, ""));
            writeTrace(dir, "trace", t, in);
        }
        gate.seconds = (System.nanoTime() - t0) / 1e9;
        gate.info.add("trials " + trials.size() + ": " + same + " observed runs equal R0 (pick, step, c hash at the pick, c_J, c_J*)");
        gate.info.add(String.format(Locale.ROOT, "largest relative disagreement, recomputed against circuit: bu %.2e ff %.2e m %.2e (bar %.0e; above %.0e is a term error)",
                                    maxBu, maxFf, maxM, AGREE, TERM_ERROR));
        gate.info.add("largest of them: " + worstAt + "; trials over " + AGREE + ": " + overAgree);
        gate.info.add(String.format(Locale.ROOT, "closure |G - sum of gap integrals|: largest at the pick %.2e (bar %.0e), at t = 30 %.2e (bar %.0e, at %s); trials over a bar: %d; J alone (c_J - sum of terms): %.2e",
                                    maxResidPick, CLOSURE_PICK, maxResidEnd, CLOSURE_END, worstClosure, overClosure, maxResidJ));
        gate.info.add("F2: " + f2Rows + " recorded rows of x and Z of the presented items compared with n = 5, largest difference " + f2Max + " ulp");
        gate.info.add("F3: ff of J and J* nonzero at " + f3 + " steps");
        gate.info.add(String.format(Locale.ROOT, "largest self-rate x dt over the runs: %.4f", maxRate));
        gate.write(dir);
        return gate;
    }

    // ------------------------------------------------------------------------------------------ R2

    /**
     * R2, the oracle baseline (complement form) to t = 30. By RDR-094's free-running rule: the same winner as the kit and a
     * crossing step within one, on every trial. A failure is O0 for R3 only. PROTOCOL GAP: "same winner" is read as the
     * identical chunk; a twin that passes the symmetric-tie rule is reported but still counts as a difference.
     */
    static Gate r2(List<Trial> trials, Path dir, double dt) {
        Gate gate = new Gate("R2");
        Map<String, Map<String, String>> r0 = rowsOf(dir, "R0");
        RunFile tf = trialsFile(dir);
        tf.begin("R2");
        Fields fs = new Fields();
        Kg14Oracle oracle = null;
        String oracleKey = "";
        int same = 0, shifted = 0, twinOnly = 0;
        long t0 = System.nanoTime();
        for (Trial t : trials) {
            Map<String, String> base = r0.get(t.key());
            if (base == null) {
                gate.o0.add("R2: no R0 row for " + t.key());
                continue;
            }
            fs.use(t);
            if (!oracleKey.equals(t.seed() + "/" + t.n())) {
                oracle = new Kg14Oracle(fs.g.d, 1, true);
                oracleKey = t.seed() + "/" + t.n();
            }
            int j = inum(base, "J"), js = inum(base, "Jstar");
            Out o = runOracle(fs.g, oracle, t, null, j, js, dt);
            gate.steps += o.steps;
            int kitPick = inum(base, "pick"), kitAt = inum(base, "pick_step");
            String note = "";
            if (o.pick == kitPick && Math.abs(o.at - kitAt) <= 1) {
                same++;
                if (o.at != kitAt) shifted++;
            } else {
                note = "differs from the kit: oracle " + o.pick + " at " + o.at + ", kit " + kitPick + " at " + kitAt;
                if (o.pick != kitPick && o.pick >= 0 && kitPick >= 0
                    && Kg14SelectivityTest.symmetricTie(fs.g.d, t.list(), kitPick, o.pick, o.cAtPick) != null) {
                    twinOnly++;
                    note += " (a symmetric twin)";
                }
                gate.o0.add("R2: " + t.key() + " " + note);
            }
            tf.append(trialRow("R2", t, o, fs.g, j, js, dt, note));
        }
        gate.seconds = (System.nanoTime() - t0) / 1e9;
        gate.info.add("trials " + trials.size() + ": " + same + " with the kit's winner and a crossing step within one (" + shifted + " one step apart), "
                      + twinOnly + " differ only by a symmetric twin");
        gate.write(dir);
        return gate;
    }

    // ------------------------------------------------------------------------------------------ R3

    record R3Result(Gate gate, boolean breach) {}

    /**
     * R3, CF-N: the oracle with every norm_K replaced by norm(5, |K|) (1,214, 1,723, 2,232, 2,741), instrumented as R1, to
     * t = 30. At n = 5 CF-N is the identity: the 20 partners must equal R2 bit for bit (checked on the first pass, which
     * is at R2's step). {@code breach} is whether any trial's largest self-rate x dt reaches 1.5, the step rule's limit;
     * the caller then reruns once at the next halving with {@code rerun} true. PROTOCOL GAP: the protocol budgets no
     * baseline rerun at the halved step, so a rerun's rows are compared with R1's at 2^-8.
     */
    static R3Result r3(List<Trial> trials, Path dir, double dt, boolean rerun) {
        boolean checkIdentity = !rerun;
        Gate gate = new Gate("R3");
        Map<String, Map<String, String>> r0 = rowsOf(dir, "R0"), r2 = rowsOf(dir, "R2");
        RunFile tf = trialsFile(dir), gf = gapFile(dir);
        tf.begin("R3");
        gf.begin("R3");
        double[] norms = cfnNorms();
        Fields fs = new Fields();
        Kg14Oracle oracle = null;
        String oracleKey = "";
        int identical = 0, identityChecked = 0;
        double maxRate = 0, maxRel = 0;
        boolean breach = false;
        long t0 = System.nanoTime();
        for (Trial t : trials) {
            Map<String, String> base = r0.get(t.key());
            if (base == null) {
                gate.o0.add("R3: no R0 row for " + t.key());
                continue;
            }
            fs.use(t, norms);
            if (!oracleKey.equals(t.seed() + "/" + t.n())) {
                oracle = new Kg14Oracle(fs.g.d, 1, true, norms);
                oracle.record();
                oracleKey = t.seed() + "/" + t.n();
            }
            int j = inum(base, "J"), js = inum(base, "Jstar");
            double scale = num(base, "dt") / dt;
            Set<Integer> extra = new HashSet<>();
            extra.add((int) Math.round(inum(base, "pick_step") * scale));
            Map<String, String> partner = r0.get(t.at(FIRST_N).key());
            if (partner != null) extra.add((int) Math.round(inum(partner, "pick_step") * scale));
            Instrument in = new Instrument(fs.g, fs.ref, t.list(), j, js, dt, extra);
            Out o = runOracle(fs.g, oracle, t, in, j, js, dt);
            gate.steps += o.steps;
            maxRate = Math.max(maxRate, o.maxRate);
            maxRel = Math.max(maxRel, in.maxRel());
            if (o.maxRate >= STEP_RULE) breach = true;
            String note = "";
            if (checkIdentity && t.n() == FIRST_N) {
                Map<String, String> b = r2.get(t.key());
                identityChecked++;
                boolean same = b != null && o.pick == inum(b, "pick") && o.at == inum(b, "pick_step")
                               && Long.toString(o.atPick.hash()).equals(b.get("hash_pick"))
                               && Long.toString(o.atEnd.hash()).equals(b.get("hash_end"))
                               && o.atPick.cJ() == num(b, "cJ_pick") && (js < 0 || o.atPick.cS() == num(b, "cJstar_pick"));
                if (same) identical++;
                else gate.o0.add("R3: CF-N is not the identity at n = 5 for " + t.key() + " (pick " + o.pick + " at " + o.at + ")");
            }
            tf.append(trialRow("R3", t, o, fs.g, j, js, dt, note));
            writeTrace(dir, "trace-cfn", t, in);
            if (js >= 0) gf.append(gapRow("R3", t, in, dt, o.at));
        }
        gate.seconds = (System.nanoTime() - t0) / 1e9;
        if (rerun) gate.info.add("RERUN at dt " + dt + " after the self-rate x dt limit was reached at the first pass; compared with R1 at 2^-8 (PROTOCOL GAP: no baseline rerun is budgeted)");
        gate.info.add("CF-N norms by size " + Arrays.toString(Arrays.copyOfRange(norms, 1, norms.length)) + ", dt " + dt);
        gate.info.add(identityChecked == 0 ? "identity at n = 5: not checked at this step"
                                           : "identity at n = 5: " + identical + " of " + identityChecked + " partners equal R2 bit for bit (pick, step, c hash at the pick and at t = 30)");
        gate.info.add(String.format(Locale.ROOT, "largest self-rate x dt %.4f (limit %.1f)%s; largest recomputed-against-oracle disagreement %.2e (recorded, not a gate)",
                                    maxRate, STEP_RULE, breach ? "; BREACH, rerun at the next halving" : "", maxRel));
        gate.write(dir);
        return new R3Result(gate, breach);
    }

    // ------------------------------------------------------------------------------------------ analysis

    static long chunkCount(int n) {
        long c = 0;
        for (int s = 1; s <= Kg14Params.MAX_LIST; s++) c += binom(n, s) * fact(s);
        return c;
    }

    static int pulseEndStep(int len, double dt) {
        return (int) Math.round(((len - 1) * PULSE + Kg14Params.ALPHA) / dt);
    }

    /** F6: the pairwise masking couplings of a list of s items in a field of n: {J -> J+, J+ -> J, asymmetry, collective twin ratio}. */
    static double[] couplings(int n, int s) {
        if (s >= Kg14Params.MAX_LIST) return null;
        double toSuper = s * (1.0 + s) / norm(n, s + 1), fromSuper = (s + 1.0) * (s + 1.0) / norm(n, s);
        double asym = fromSuper / toSuper;
        return new double[] {toSuper, fromSuper, asym, (n - s) * asym};
    }

    /**
     * scaling.tsv, descriptive with no bar: for each trial of R1, at the end of the last pulse, at t_c5 (the partner's pick)
     * and at its own pick, m_J and m_J*, the class shares of num_J and num_J*, the counts of active chunks by class; with the
     * gap integrals at the pick, the analytic couplings of F6 and the crossing time. PROTOCOL GAP: the protocol names these
     * quantities but not the times for the shares and counts; they are given at all three times.
     */
    static void scaling(List<Trial> trials, Path dir, double dt) {
        Map<String, Map<String, String>> r1 = rowsOf(dir, "R1");
        Map<String, Map<String, String>> gaps = new HashMap<>();
        for (Map<String, String> r : readTsv(dir.resolve(GAP))) if (r.get("run").equals("R1")) gaps.put(key(r), r);
        List<String> header = new ArrayList<>(List.of("seed", "list", "n", "chunks", "t_pick", "G_pick", "gLEAK_pick", "gBU_pick", "gSE_pick", "gFF_pick",
                                                      "gMASK_pick", "when", "step", "t", "m_J", "m_S"));
        for (Cls c : CLASSES) header.add("shareJ_" + c);
        for (Cls c : CLASSES) header.add("shareS_" + c);
        for (Cls c : CLASSES) header.add("active_" + c);
        header.addAll(List.of("coupling_J_to_Jplus", "coupling_Jplus_to_J", "asymmetry", "twin_ratio"));
        List<String> out = new ArrayList<>();
        out.add(String.join("\t", header));
        for (Trial t : trials) {
            Map<String, String> row = r1.get(t.key());
            if (row == null || !Files.exists(tracePath(dir, "trace", t))) continue;
            Trace tr = Trace.read(tracePath(dir, "trace", t));
            Map<String, String> partner = r1.get(t.at(FIRST_N).key());
            int own = inum(row, "pick_step");
            int c5 = partner == null ? own : inum(partner, "pick_step");
            Map<String, String> gap = gaps.get(t.key());
            double[] cp = couplings(t.n(), t.len());
            Map<String, Integer> whens = new LinkedHashMap<>();
            whens.put("pulse_end", pulseEndStep(t.len(), dt));
            whens.put("t_c5", c5);
            whens.put("own_pick", own);
            for (var w : whens.entrySet()) {
                int s = w.getValue();
                List<String> v = new ArrayList<>(List.of(Integer.toString(t.seed()), t.text(), Integer.toString(t.n()), Long.toString(chunkCount(t.n())),
                                                         row.get("t_pick")));
                for (String c : List.of("G_pick", "gLEAK_pick", "gBU_pick", "gSE_pick", "gFF_pick", "gMASK_pick")) v.add(gap == null ? "NA" : gap.get(c));
                v.add(w.getKey());
                v.add(Integer.toString(s));
                v.add(f(s * dt));
                double numJt = tr.get(s, "num_J"), numSt = tr.get(s, "num_S");
                v.add(f(numJt / tr.get(s, "norm_J")));
                v.add(f(numSt / tr.get(s, "norm_S")));
                for (Cls c : CLASSES) v.add(f(tr.get(s, "numJ_" + c) / numJt));
                for (Cls c : CLASSES) v.add(f(tr.get(s, "numS_" + c) / numSt));
                for (Cls c : CLASSES) v.add(f(tr.get(s, "cnt_" + c)));
                for (int q = 0; q < 4; q++) v.add(cp == null ? "NA" : f(cp[q]));
                out.add(String.join("\t", v));
            }
        }
        write(dir.resolve(SCALING), out);
    }

    /** cf-n.tsv: R3 against R1 per trial, with the status of each. Returns the rows' statuses by trial key. */
    static Map<String, String> cfn(List<Trial> trials, Path dir) {
        Map<String, Map<String, String>> r1 = rowsOf(dir, "R1"), r3 = rowsOf(dir, "R3");
        List<String> out = new ArrayList<>();
        out.add(String.join("\t", "n", "seed", "list", "base_pick", "base_P", "base_A", "cfn_pick", "cfn_P", "cfn_A", "status"));
        Map<String, String> status = new LinkedHashMap<>();
        for (Trial t : trials) {
            Map<String, String> b = r1.get(t.key()), c = r3.get(t.key());
            if (b == null || c == null) continue;
            String st;
            boolean bp = b.get("P").equals("1"), cp = c.get("P").equals("1");
            if (inum(c, "pick") < 0) st = "no-pick";
            else if (!bp && cp) st = "resolved";
            else if (bp && !cp) st = "new miss";
            else if (!bp) st = "still miss";
            else st = "hit kept";
            status.put(t.key(), st);
            out.add(String.join("\t", Integer.toString(t.n()), Integer.toString(t.seed()), t.text(), b.get("pick"), b.get("P"), b.get("A"),
                                c.get("pick"), c.get("P"), c.get("A"), st));
        }
        write(dir.resolve(CFN), out);
        return status;
    }

    /** The open-loop readings of one miss against its n = 5 partner, at t_cmp. */
    record OpenLoop(Trial miss, int tcmp, boolean fellBack, boolean haveRows, boolean h1J, boolean h1S, boolean h2num, boolean h2a,
                    boolean h2b, boolean mFalls, double[] against, String line) {
        boolean h1() { return h1J && h1S; }

        boolean readingA() { return h2num && h2a; }

        boolean readingB() { return h2num && h2b; }
    }

    /**
     * The protocol's open-loop rules for one miss (section 4, rules read at t_cmp). t_cmp is the last recorded row at or before
     * min(own pick, partner's pick) with G >= 0 and not before the end of the last pulse; else the end of the last pulse.
     * H2's second condition, "the class split of the change in Γ_MASK(t_cmp) puts the largest share against J in the classes
     * TWINS and SUPER", is computed two ways because the protocol does not say which: (a) the single class with the largest
     * share against J is TWINS or SUPER; (b) TWINS and SUPER together hold more of it than any other class does.
     */
    static OpenLoop openLoop(Trial miss, Path dir, Map<String, Map<String, String>> r1, double dt) {
        Map<String, String> m = r1.get(miss.key()), p = r1.get(miss.at(FIRST_N).key());
        Trace tm = Trace.read(tracePath(dir, "trace", miss)), tp = Trace.read(tracePath(dir, "trace", miss.at(FIRST_N)));
        int end = pulseEndStep(miss.len(), dt), limit = Math.min(inum(m, "pick_step"), inum(p, "pick_step")), tcmp = end;
        boolean found = false;
        for (int s : tm.rows.keySet()) {
            if (s >= end && s <= limit && tm.get(s, "G") >= 0 && s >= tcmp) {
                tcmp = s;
                found = true;
            }
        }
        boolean rows = tp.has(tcmp) && tm.has(tcmp);
        if (!rows) return new OpenLoop(miss, tcmp, !found, false, false, false, false, false, false, false, null, line(miss, tcmp, "no row at t_cmp in the partner's trace"));
        double normJ = tm.get(tcmp, "norm_J") / tp.get(tcmp, "norm_J"), normS = tm.get(tcmp, "norm_S") / tp.get(tcmp, "norm_S");
        double numJ = tm.get(tcmp, "num_J") / tp.get(tcmp, "num_J"), numS = tm.get(tcmp, "num_S") / tp.get(tcmp, "num_S");
        boolean h1J = Math.abs(Math.log(normJ)) > Math.abs(Math.log(numJ)), h1S = Math.abs(Math.log(normS)) > Math.abs(Math.log(numS));
        boolean h2num = numJ > numS;
        double[] against = new double[CLASSES.length];
        for (Cls c : CLASSES) against[c.ordinal()] = -(tm.get(tcmp, "gM_" + c) - tp.get(tcmp, "gM_" + c));
        int top = 0;
        for (int q = 1; q < against.length; q++) if (against[q] > against[top]) top = q;
        boolean a = top == Cls.TWINS.ordinal() || top == Cls.SUPER.ordinal();
        double group = against[Cls.TWINS.ordinal()] + against[Cls.SUPER.ordinal()];
        boolean b = true;
        for (Cls c : CLASSES) if (c != Cls.TWINS && c != Cls.SUPER && against[c.ordinal()] >= group) b = false;
        double ratioM = (tm.get(tcmp, "num_S") / tm.get(tcmp, "norm_S")) / (tm.get(tcmp, "num_J") / tm.get(tcmp, "norm_J"));
        double ratioP = (tp.get(tcmp, "num_S") / tp.get(tcmp, "norm_S")) / (tp.get(tcmp, "num_J") / tp.get(tcmp, "norm_J"));
        String line = String.format(Locale.ROOT, "t_cmp %.4f%s; norm(n)/norm(5) J %.4f J* %.4f, num(n)/num(5) J %.4f J* %.4f; H1 J %s J* %s; H2 numerators %s; "
                                                 + "against J by class (largest %s): %s; (a) %s (b) %s; m_J*/m_J %.5f at n, %.5f at 5: %s",
                                    tcmp * dt, found ? "" : " (end of the last pulse: no G >= 0 row)", normJ, normS, numJ, numS, h1J, h1S, h2num,
                                    CLASSES[top], vec(against), a, b, ratioM, ratioP, ratioM < ratioP ? "falls" : "does not fall");
        return new OpenLoop(miss, tcmp, !found, true, h1J, h1S, h2num, a, b, ratioM < ratioP, against, line(miss, tcmp, line));
    }

    private static String line(Trial t, int tcmp, String text) { return "n " + t.n() + " seed " + t.seed() + " list " + t.text() + ": " + text; }

    private static String vec(double[] v) {
        StringBuilder sb = new StringBuilder();
        for (Cls c : CLASSES) sb.append(sb.length() > 0 ? " " : "").append(c).append('=').append(String.format(Locale.ROOT, "%.3e", v[c.ordinal()]));
        return sb.toString();
    }

    private static long passed(Path dir, String tag, String what) {
        return readLines(gateFile(dir, tag)).stream().filter(l -> l.startsWith(tag + " " + what)).count();
    }

    private static String timeLine(Path dir, String tag) {
        return readLines(gateFile(dir, tag)).stream().filter(l -> l.startsWith(tag + " TIME")).findFirst().map(l -> l.substring(tag.length() + 1)).orElse("not run");
    }

    /**
     * summary.txt: the gates, the outcome, the label rules each with its count over the misses, the passes used. Reads only the
     * files the runs wrote. PROTOCOL GAPS reported in the text: H2's second condition has two readings and the outcome is
     * shown under both; when CF-N resolves some misses and makes fewer new ones, no printed CF-N rule covers it.
     */
    static List<String> summary(List<Trial> trials, Path dir, double dt) {
        List<String> out = new ArrayList<>();
        out.add("lamina-8jf scale study summary (protocol docs/masking-field/kg14-scale-study/PROTOCOL.md)");
        out.add("");
        String[] tags = {"D0", "R0", "R1", "R2", "R3"};
        boolean allRan = true, o0 = false, o1 = false;
        for (String tag : tags) {
            List<String> lines = readLines(gateFile(dir, tag)).stream().filter(l -> l.startsWith(tag + " ")).toList();
            String gate = lines.stream().filter(l -> l.contains("GATE ")).findFirst().map(l -> l.substring(tag.length() + 1)).orElse("not run");
            allRan &= !gate.equals("not run");
            o0 |= gate.equals("GATE FAIL O0");
            o1 |= gate.equals("GATE FAIL O1");
            out.add(tag + ": " + gate);
        }
        out.add("");
        List<Trial> hold = trials.stream().filter(t -> t.n() > FIRST_N).toList();
        Map<String, Map<String, String>> r1 = rowsOf(dir, "R1");
        List<Trial> misses = new ArrayList<>();
        int p = 0, a = 0, pa = 0, noPick = 0, aPick = 0;
        for (Trial t : hold) {
            Map<String, String> r = r1.get(t.key());
            if (r == null) continue;
            boolean hp = r.get("P").equals("1"), ha = r.get("A").equals("1");
            p += hp ? 1 : 0;
            a += ha ? 1 : 0;
            pa += hp && ha ? 1 : 0;
            aPick += r.get("A_pick").equals("1") ? 1 : 0;
            noPick += inum(r, "pick") < 0 ? 1 : 0;
            if (!hp) misses.add(t);
        }
        out.add(String.format(Locale.ROOT, "baseline hold-out (R1, kit, t = 30): %d trials, P %d, A %d (at the pick %d), P and A %d, no pick %d; P misses %d",
                              hold.size(), p, a, aPick, pa, noPick, misses.size()));
        List<String> missList = new ArrayList<>();
        for (Trial t : misses) missList.add("n " + t.n() + " seed " + t.seed() + " list " + t.text() + " pick " + r1.get(t.key()).get("pick"));
        out.addAll(missList.stream().map(s -> "  miss: " + s).toList());
        out.add("");

        // label rules
        List<OpenLoop> loops = new ArrayList<>();
        List<String> loopErrors = new ArrayList<>();
        for (Trial t : misses) {
            try {
                loops.add(openLoop(t, dir, r1, dt));
            } catch (RuntimeException e) {
                loopErrors.add(t.key() + ": " + e);
            }
        }
        int h1 = (int) loops.stream().filter(OpenLoop::h1).count();
        int h2a = (int) loops.stream().filter(OpenLoop::readingA).count(), h2b = (int) loops.stream().filter(OpenLoop::readingB).count();
        int falls = (int) loops.stream().filter(OpenLoop::mFalls).count();
        int h5 = 0, h6 = 0, h7 = 0;
        for (Trial t : misses) {
            Map<String, String> r = r1.get(t.key());
            if (inum(r, "argmax30") == inum(r, "J")) h5++;
            if (Math.abs(num(r, "G_pick")) < ROUNDING) h6++;
            if (num(r, "minZ_pick") < HOLD_MIN_Z) h7++;
        }
        int need = 5, of = 9; // the protocol's threshold: at least 5 of 9 misses
        out.add("Label rules over the " + misses.size() + " misses (the protocol's thresholds are for 9):");
        out.add("  open-loop H1 (norm moves more than num, for J and J*, at t_cmp): " + h1 + " of " + misses.size() + (h1 >= need ? " (holds, >= " + need + " of " + of + ")" : " (does not hold)"));
        out.add("  open-loop H2 (num_J(n)/num_J(5) > num_J*(n)/num_J*(5), and the Γ_MASK class split against J):");
        out.add("    numerator condition alone: " + loops.stream().filter(l -> l.h2num()).count() + " of " + misses.size());
        out.add("    reading (a), largest single class is TWINS or SUPER: " + h2a + " of " + misses.size() + (h2a >= need ? " (holds)" : " (does not hold)"));
        out.add("    reading (b), TWINS and SUPER together exceed each other class: " + h2b + " of " + misses.size() + (h2b >= need ? " (holds)" : " (does not hold)"));
        out.add("    both readings, per miss (Amendment 2, the rule that counts): " + loops.stream().filter(l -> l.readingA() && l.readingB()).count() + " of " + misses.size());
        out.add("    m_J*/m_J falls from n = 5 to n at t_cmp: " + falls + " of " + misses.size());
        out.add("  H5, argmax at t = 30 is J: " + h5 + " of " + misses.size());
        out.add("  H6, decided within rounding (|G(t_pick)| < " + ROUNDING + "): " + h6 + " of " + misses.size() + "; the LSODA sign check is in probe-check.txt (R4)");
        out.add("  H7, minimum Z over the presented items at the pick < " + HOLD_MIN_Z + ": " + h7 + " of " + misses.size());

        // CF-N
        boolean cfnRan = !rowsOf(dir, "R3").isEmpty();
        boolean cfnSupports = false;
        if (cfnRan) {
            Map<String, String> status = cfn(trials, dir);
            Map<String, Map<String, String>> r3 = rowsOf(dir, "R3");
            int resolved = 0, newMiss = 0, nopick = 0, allPA = 0;
            for (Trial t : hold) {
                String st = status.get(t.key());
                if (st == null) continue;
                resolved += st.equals("resolved") ? 1 : 0;
                newMiss += st.equals("new miss") ? 1 : 0;
                nopick += st.equals("no-pick") ? 1 : 0;
                Map<String, String> c = r3.get(t.key());
                allPA += c.get("P").equals("1") && c.get("A").equals("1") ? 1 : 0;
            }
            String label;
            if (allPA == hold.size() && nopick == 0) label = "H1 sufficient (CF-N gives P and A on all " + hold.size() + ")";
            else if (resolved >= 1 && newMiss + nopick == 0) label = "H1 partial (" + resolved + " of " + misses.size() + " misses resolved, no new miss or no-pick)";
            else if (newMiss + nopick > resolved) label = "CF-N uninformative (" + (newMiss + nopick) + " new misses or no-picks against " + resolved + " resolved)";
            else label = "no printed CF-N rule covers this (resolved " + resolved + ", new misses " + newMiss + ", no-picks " + nopick + "; PROTOCOL GAP)";
            cfnSupports = label.startsWith("H1 ");
            out.add("  CF-N (R3, diagnostic only, never adopted): " + label + "; P and A on " + allPA + " of " + hold.size() + " hold-out trials; cf-n.tsv");
        } else {
            out.add("  CF-N: R3 not run");
        }
        out.add("");
        for (OpenLoop l : loops) out.add("  " + l.line());
        loopErrors.forEach(s -> out.add("  open-loop error: " + s));
        out.add("");

        // outcome
        boolean supported = cfnSupports || h1 >= need;
        // Amendment 2: open-loop H2 holds only when both readings hold, per miss, in at least `need` misses
        int h2both = (int) loops.stream().filter(l -> l.readingA() && l.readingB()).count();
        boolean viaBoth = supported || h2both >= need;
        String outcome;
        if (o1) outcome = "O1 (transcription defect: D0, F3 or a term error); fix under RDR-094's A0 check and rerun once as the protocol says";
        else if (o0) outcome = "O0 (harness or reproduction failure); fix the harness only and rerun the failed run";
        else if (!allRan) outcome = "incomplete: not every run has its gate";
        else if (misses.isEmpty()) outcome = "no miss in the hold-out; the protocol's O1 route (all bars) would apply, check the picks against R0";
        else outcome = (viaBoth ? "O2" : "O3") + " (fixed gain does not hold; documented; terminal)";
        out.add("outcome: " + outcome);
        out.add("");
        out.add("passes used (steps run, wall seconds on this grant, in units of the 20.9 s pass; the protocol's cap is 50):");
        double total = 0;
        for (String tag : new String[] {"R0", "R1", "R2", "R3"}) {
            String tl = timeLine(dir, tag);
            out.add("  " + tag + ": " + tl);
            var m = java.util.regex.Pattern.compile("unit=([0-9.]+)").matcher(tl);
            if (m.find()) total += Double.parseDouble(m.group(1));
        }
        out.add(String.format(Locale.ROOT, "  total %.1f units, %.0f s", total, total * UNIT_SECONDS));
        write(dir.resolve(SUMMARY), out);
        return out;
    }
}
