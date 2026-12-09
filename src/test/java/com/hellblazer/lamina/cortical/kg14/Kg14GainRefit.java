// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.kg14.Kg14ScaleStudy.Geometry;
import com.hellblazer.lamina.cortical.kg14.Kg14ScaleStudy.Stats;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ForkJoinPool;
import java.util.function.DoubleFunction;
import java.util.function.Function;
import java.util.function.ToDoubleFunction;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The lamina-mh4 gain re-fit harness (docs/masking-field/kg14-gain-refit/PROTOCOL.md, declared before any run):
 * does one set of KG14's four unprinted gains meet Fig 6A's absent requirement and KG14's printed selection claim
 * together? This class holds the grid (section 4), the scorers T1 to T3 (section 2), the step rule, the caps and
 * the outcome selection (sections 7 to 9), the kit runs and the stage drivers (D0 and R0 as {@link #controls}, then
 * Stage A, B1, B2 and C), and the writers. {@link Kg14GainRefitHarnessTest} runs each scorer and rule on hand-made
 * states and tiny kit runs; {@link Kg14GainRefitTest} runs the stages.
 *
 * <p>Nothing here sets a target, a bar, a grid point or a reading that the protocol does not print. Where the
 * protocol is silent and the harness had to take a form to run at all, the form is named in a comment starting
 * {@code PROTOCOL GAP} and the same line is reported to the owner.
 *
 * <p>Notation: the paper's items 1 to 4 are the kit's items 0 to 3 (protocol section 2). Gains are written
 * {@code (a, b, F)} with {@code a = E F L}, {@code b = E F H}, E = 1.
 */
final class Kg14GainRefit {

    static final double DT = Kg14ScaleStudy.DT;
    static final double RATE_LIMIT = 1.5; // protocol section 7: largest self-rate x dt, rerun when 1.5 or more
    static final double T_6A = 1.4859, T_6B = 5.5265, T_6C = 8.7265, T_6D = 10.9614, T_7A = 1.1207, T_8A = 1.0207;
    static final double T1_LOW = -0.312e-4, T1_HIGH = -0.115e-4; // protocol section 2.2: -0.2137e-4 +- 3 px
    static final double T1_NEAR = -0.214e-4; // the value the cap rules measure distance from (sections 7)
    static final double T2D_LIMIT = 0.018; // protocol section 2.2, T2d
    static final double PX_6A = 0.0329e-4; // one pixel of panel 6A
    static final double C3_PX = 0.033e-4, C3_REL = 0.01; // protocol section 7, C3
    static final double[] LEDGER = {-2719e-4, -5.1e-4}; // CHOSEN's non-item-1 value under out1 and out0 (ledger, section 7 C1)
    static final double F_FLAG = 0.0063, CG87_CF = 1088; // sections 4 and 2.3
    static final int B1_CAP = 400;
    static final double[] SNAPS = {T_6A, T_6B, T_6C, T_6D}; // the n = 4 list 0 1 snapshots of every B1-style run
    static final String CONDITION = "T1 passes are conditional on the printed time scale; H-arm passes also on the item-1 overshoot";
    /** C3 checks that gate O0. Amendment 1 (2026-12-09): CHOSEN gates under out1 only; chosen-out0 is recorded, not gating. */
    static final List<String> C3_CONTROLS = List.of("chosen-out1", "zero", "band-L", "band-H");
    static final Kg14Params CHOSEN_OUT0 = new Kg14Params(1f, 10f, 0f, 562.341f);

    static final String STATIC = "static-checks.txt", CONTROLS = "controls.txt", STAGE_A = "stage-a.tsv", STAGE_B1 = "stage-b1.tsv",
            STAGE_B2 = "stage-b2.tsv", TRIALS = "trials.tsv", STAGE_C = "stage-c.tsv", PROBE = "probe-check.txt", SUMMARY = "summary.txt";

    /** Threads for the stage drivers: points are independent, so the results do not depend on the count. */
    static final int THREADS = Integer.getInteger("kg14.refit.threads", Math.max(1, Runtime.getRuntime().availableProcessors()));

    enum Kind { ZERO, L_ONLY, H_ONLY, MIXED }

    /** The four families of protocol section 4, in the order the cap rules walk them. */
    enum Family {
        L_ONLY("L-only"), H_ONLY("H-only"), MIXED_L("mixed L-heavy"), MIXED_H("mixed H-heavy");

        final String label;

        Family(String label) { this.label = label; }

        static Family parse(String s) {
            for (Family f : values()) if (f.label.equals(s)) return f;
            return null;
        }
    }

    enum C3 { NOT_RUN, PASS, FAIL, TIMEOUT }

    enum Outcome { O0, O1, O2, O2V, O3, O4A, O4B, PENDING }

    private Kg14GainRefit() {}

    // ------------------------------------------------------------------------------------------ the grid (section 4)

    /**
     * One grid point. {@code ja} and {@code jb} are eighth-decade indices of a = 10^(-3 + ja/8) and b = 10^(1 + jb/8),
     * -1 for a = 0 or b = 0. A mixed point sits on the quarter-decade subset (even indices).
     */
    record Point(int id, int fk, double f, int ja, int jb) {
        Kind kind() {
            if (ja < 0 && jb < 0) return Kind.ZERO;
            if (jb < 0) return Kind.L_ONLY;
            if (ja < 0) return Kind.H_ONLY;
            return Kind.MIXED;
        }

        double a() { return ja < 0 ? 0 : Math.pow(10, -3 + ja / 8.0); }

        double b() { return jb < 0 ? 0 : Math.pow(10, 1 + jb / 8.0); }

        /** L = a / F as the float the kit receives. */
        float l() { return (float) (a() / f); }

        /** H = b / F as the float the kit receives. */
        float h() { return (float) (b() / f); }

        Kg14Params gains() { return new Kg14Params(1f, (float) f, l(), h()); }

        String name() { return "F" + f + "/a" + a() + "/b" + b(); }
    }

    private static final int PER_F = 1 + 17 + 17 + 81;
    private static volatile List<Point> grid;

    /** F: .003 x 10^(k/4) for k = 0 to 6, then .3, 1, 3, 10. */
    static double[] fValues() {
        double[] f = new double[11];
        for (int k = 0; k <= 6; k++) f[k] = 0.003 * Math.pow(10, k / 4.0);
        f[7] = .3;
        f[8] = 1;
        f[9] = 3;
        f[10] = 10;
        return f;
    }

    /** The 1,276 points, enumerated once: per F the zero control, the L-only arm, the H-only arm, then the mixed grid. */
    static List<Point> grid() {
        List<Point> g = grid;
        if (g != null) return g;
        List<Point> out = new ArrayList<>();
        double[] f = fValues();
        for (int fk = 0; fk < f.length; fk++) {
            out.add(new Point(out.size(), fk, f[fk], -1, -1));
            for (int j = 0; j <= 16; j++) out.add(new Point(out.size(), fk, f[fk], j, -1));
            for (int j = 0; j <= 16; j++) out.add(new Point(out.size(), fk, f[fk], -1, j));
            for (int ja = 0; ja <= 8; ja++) for (int jb = 0; jb <= 8; jb++) out.add(new Point(out.size(), fk, f[fk], 2 * ja, 2 * jb));
        }
        return grid = List.copyOf(out);
    }

    /** The point with these indices; ja or jb of -1 is a zero a or b. */
    static Point at(int fk, int ja, int jb) {
        int offset;
        if (ja < 0 && jb < 0) offset = 0;
        else if (jb < 0) offset = 1 + ja;
        else if (ja < 0) offset = 18 + jb;
        else offset = 35 + 9 * (ja / 2) + jb / 2;
        return grid().get(fk * PER_F + offset);
    }

    static Point pureL(Point p) { return at(p.fk(), p.ja(), -1); }

    static Point pureH(Point p) { return at(p.fk(), -1, p.jb()); }

    /** The point whose out1 score is p's out0 score: (0, b, F), the zero point when b = 0. */
    static Point twin(Point p) { return at(p.fk(), -1, p.jb()); }

    /** The kit runs out0 as L = 0, exactly (section 4). */
    static Kg14Params out0(Point p) { return new Kg14Params(1f, (float) p.f(), 0f, p.h()); }

    /** Adjacent F, a and b indices on the point's own grid (the zero point has only its F neighbours). */
    static List<Integer> neighbours(Point p) {
        List<Integer> out = new ArrayList<>();
        int step = p.kind() == Kind.MIXED ? 2 : 1;
        if (p.fk() > 0) out.add(at(p.fk() - 1, p.ja(), p.jb()).id());
        if (p.fk() < 10) out.add(at(p.fk() + 1, p.ja(), p.jb()).id());
        if (p.ja() >= 0) {
            if (p.ja() - step >= 0) out.add(at(p.fk(), p.ja() - step, p.jb()).id());
            if (p.ja() + step <= 16) out.add(at(p.fk(), p.ja() + step, p.jb()).id());
        }
        if (p.jb() >= 0) {
            if (p.jb() - step >= 0) out.add(at(p.fk(), p.ja(), p.jb() - step).id());
            if (p.jb() + step <= 16) out.add(at(p.fk(), p.ja(), p.jb() + step).id());
        }
        return out;
    }

    /** D0's grid check: the count, the ids, distinct floats, the pure points of every mixed point and every twin. */
    static List<String> checkGrid(List<Point> g) {
        List<String> bad = new ArrayList<>();
        if (g.size() != 1276) bad.add("grid has " + g.size() + " points, expected 1,276");
        Set<String> seen = new HashSet<>();
        for (int q = 0; q < g.size(); q++) {
            Point p = g.get(q);
            if (p.id() != q) bad.add("point " + q + " has id " + p.id());
            Kg14Params k = p.gains();
            if (!seen.add(k.f() + "/" + k.l() + "/" + k.h())) bad.add("point " + q + " repeats the floats (F, L, H) of an earlier point");
            if (p.id() < 1276) {
                Point t = twin(p);
                if (!out0(p).equals(t.gains())) bad.add("point " + q + ": out0 gains differ from its twin's gains");
                if (p.kind() == Kind.MIXED && (pureL(p).a() != p.a() || pureH(p).b() != p.b())) bad.add("point " + q + ": mixed value off the pure arms' grids");
            }
        }
        return bad;
    }

    /** theta = v_L / (v_L + v_H) of a mixed point's two pure points (section 4). */
    static double theta(double vL, double vH) { return vL / (vL + vH); }

    static Family family(Kind kind, double theta) {
        switch (kind) {
            case ZERO: return null;
            case L_ONLY: return Family.L_ONLY;
            case H_ONLY: return Family.H_ONLY;
            default:
                if (Double.isNaN(theta)) throw new IllegalStateException("theta of a mixed point is undefined");
                return theta >= .5 ? Family.MIXED_L : Family.MIXED_H;
        }
    }

    // ------------------------------------------------------------------------------------------ chunks and scorers (section 2)

    /** The base field (seed, n items) with CHOSEN in its description; only the sets and weights are used. */
    private static final Map<Integer, Geometry> BASE = new ConcurrentHashMap<>();

    static Geometry base(int seed, int n) {
        return BASE.computeIfAbsent(seed * 100 + n, k -> new Geometry(Kg14Fixture.field(seed, n)));
    }

    static Kg14Description withGains(Kg14Description d, Kg14Params gains) {
        return new Kg14Description(d.items(), d.sets(), d.orders(), d.w(), gains);
    }

    static Kg14Circuit circuit(Geometry g, Kg14Params gains) { return new Kg14Circuit(withGains(g.d, gains), 1); }

    /** Chunks without item 1 (kit item 0): at n = 4 the fifteen of T1, in kit order. */
    static int[] nonItemOne(Geometry g) {
        return java.util.stream.IntStream.range(0, g.nc).filter(j -> (g.mask[j] & 1) == 0).toArray();
    }

    /** Chunks with item 1 (kit item 0). */
    static int[] itemOne(Geometry g) {
        return java.util.stream.IntStream.range(0, g.nc).filter(j -> (g.mask[j] & 1) != 0).toArray();
    }

    /** The twelve 2- and 3-chunks without item 1 (R-T1 uses these). */
    static int[] twoAndThreeChunks(Geometry g) {
        return java.util.stream.IntStream.range(0, g.nc).filter(j -> (g.mask[j] & 1) == 0 && (g.size[j] == 2 || g.size[j] == 3)).toArray();
    }

    /** T1: each of the fifteen non-item-1 chunks lies in [-0.312e-4, -0.115e-4]; both sides bind. */
    static boolean t1(double[] v) {
        if (v.length != 15) throw new IllegalArgumentException(v.length + " values, T1 reads fifteen chunks");
        for (double x : v) if (!(x >= T1_LOW && x <= T1_HIGH)) return false;
        return true;
    }

    private static int argmax(double[] c) {
        int arg = 0;
        for (int j = 1; j < c.length; j++) if (c[j] > c[arg]) arg = j;
        return arg;
    }

    /**
     * T2a, a harness sanity check at t = 1.4859: every item-1 chunk above zero, the item-1 chunk means by size
     * strictly decreasing, and the item-1 singleton (chunk 0) the argmax over all chunks.
     */
    static boolean t2a(Geometry g, double[] c) {
        double[] sum = new double[Kg14Params.MAX_LIST + 1];
        int[] cnt = new int[Kg14Params.MAX_LIST + 1];
        for (int j = 0; j < g.nc; j++) {
            if ((g.mask[j] & 1) == 0) continue;
            if (!(c[j] > 0)) return false;
            sum[g.size[j]] += c[j];
            cnt[g.size[j]]++;
        }
        for (int s = 1; s < Kg14Params.MAX_LIST; s++) {
            if (cnt[s] == 0 || cnt[s + 1] == 0 || !(sum[s] / cnt[s] > sum[s + 1] / cnt[s + 1])) return false;
        }
        return g.mask[0] == 1 && argmax(c) == 0;
    }

    /** T2b and T2c: the argmax is a {1,2} chunk and it is above the item-1 singleton. */
    static boolean t2bc(Geometry g, double[] c) {
        int arg = argmax(c);
        return g.mask[arg] == 3 && c[arg] > c[0];
    }

    /** T2d: the argmax is a {1,2} chunk and every other chunk lies in [-.018, .018]. */
    static boolean t2d(Geometry g, double[] c) {
        int arg = argmax(c);
        if (g.mask[arg] != 3) return false;
        for (int j = 0; j < g.nc; j++) if (j != arg && !(c[j] >= -T2D_LIMIT && c[j] <= T2D_LIMIT)) return false;
        return true;
    }

    // ------------------------------------------------------------------------------------------ snapshots

    /** Linear interpolation of two step-end states: w = 0 is prev, w = 1 is cur. */
    static double[] interp(double[] prev, double[] cur, double w) {
        double[] out = new double[prev.length];
        for (int j = 0; j < out.length; j++) out[j] = (1 - w) * prev[j] + w * cur[j];
        return out;
    }

    static double[] interp(float[] prev, float[] cur, double w) {
        double[] out = new double[prev.length];
        for (int j = 0; j < out.length; j++) out[j] = (1 - w) * prev[j] + w * cur[j];
        return out;
    }

    /** Where t sits in the step that starts at {@code step * dt}: 0 at its start, 1 at its end. */
    static double weight(double t, int step, double dt) { return (t - step * dt) / dt; }

    // ------------------------------------------------------------------------------------------ trial scorers (T3)

    /**
     * One trial's scores (protocol section 2.2). S: the pick codes as many items as the list presents. A: no
     * superset of the presented set above .2 at the pick step, and the argmax at the horizon is not a superset (false
     * when there is no pick, as the scale study's A is). X: the pick's item set is {1,2}. P: the exact chunk.
     * {@code kind} is exact, permutation, superset, subset, other-set, wrong-size or none.
     */
    record Score(boolean s, boolean a, boolean aPick, boolean aEnd, boolean x, boolean p, String kind) {}

    static Score score(Geometry g, int[] list, int pick, Stats atPick, Stats atEnd) {
        boolean picked = pick >= 0;
        boolean s = picked && g.size[pick] == list.length;
        boolean aPick = picked && !atPick.superAbove();
        boolean aEnd = picked && !atEnd.argmaxSuper();
        boolean x = picked && g.mask[pick] == 3;
        boolean p = picked && g.d.exact(pick, list);
        String kind;
        if (!picked) {
            kind = "none";
        } else if (p) {
            kind = "exact";
        } else {
            int pm = Kg14ScaleStudy.pmask(list), m = g.mask[pick];
            if (m == pm) kind = "permutation";
            else if (g.properSuper(pick, pm, list.length)) kind = "superset";
            else if ((m & ~pm) == 0) kind = "subset";
            else if (g.size[pick] == list.length) kind = "other-set";
            else kind = "wrong-size";
        }
        return new Score(s, aPick && aEnd, aPick, aEnd, x, p, kind);
    }

    /** Failure kinds by name; exact is not a failure. */
    static Map<String, Integer> countKinds(List<String> kinds) {
        Map<String, Integer> out = new TreeMap<>();
        for (String k : kinds) if (!k.equals("exact")) out.merge(k, 1, Integer::sum);
        return out;
    }

    static String kindText(Map<String, Integer> kinds) {
        if (kinds.isEmpty()) return "-";
        StringBuilder sb = new StringBuilder();
        for (var e : new TreeMap<>(kinds).entrySet()) sb.append(sb.length() > 0 ? " " : "").append(e.getKey()).append('=').append(e.getValue());
        return sb.toString();
    }

    // ------------------------------------------------------------------------------------------ the step rule (section 7)

    /** A stage's run at the step the rule settled on; {@code unstable} when the rate was still 1.5 or more at 2^-10. */
    record Stepped<R>(R result, double dt, boolean unstable, int attempts) {}

    /**
     * Run at 2^-8, and again at 2^-9 and then 2^-10 while the largest self-rate x dt is 1.5 or more (or not a number).
     * A run still at 1.5 or more at 2^-10 is FAIL-unstable and is not rerun at a smaller step.
     */
    static <R> Stepped<R> stepRule(DoubleFunction<R> runAt, ToDoubleFunction<R> rate) {
        R r = null;
        double dt = DT;
        for (int attempt = 0; attempt < 3; attempt++) {
            dt = Math.scalb(DT, -attempt);
            r = runAt.apply(dt);
            if (rate.applyAsDouble(r) < RATE_LIMIT) return new Stepped<>(r, dt, false, attempt + 1);
        }
        return new Stepped<>(r, dt, true, 3);
    }

    // ------------------------------------------------------------------------------------------ the caps and Stage C's pick (section 7)

    /** A Stage A or B1 passer for the cap rules: its cell (F index, family), its seed-mean T1 value and a + b. */
    record Cand(int id, int fk, Family family, double meanT1, double ab) {
        int cell() { return fk * 4 + family.ordinal(); }

        double distance() { return Math.abs(meanT1 - T1_NEAR); }
    }

    private static final Comparator<Cand> NEAREST = Comparator.comparingDouble(Cand::distance).thenComparingDouble(Cand::ab).thenComparingInt(Cand::id);

    private static TreeMap<Integer, List<Cand>> cells(List<Cand> passers) {
        TreeMap<Integer, List<Cand>> cells = new TreeMap<>();
        for (Cand c : passers) cells.computeIfAbsent(c.cell(), k -> new ArrayList<>()).add(c);
        for (List<Cand> l : cells.values()) l.sort(NEAREST);
        return cells;
    }

    /**
     * The cap on Stage A passers (section 7): when more than {@code cap} pass, the 44 cells of (F, family) in order
     * of F then family order, each turn taking from a cell its passer nearest -0.214e-4 (ties to the smaller a + b),
     * until {@code cap} are taken. At or below the cap everything goes on.
     */
    static List<Cand> roundRobin(List<Cand> passers, int cap) {
        if (passers.size() <= cap) return passers;
        TreeMap<Integer, List<Cand>> cells = cells(passers);
        List<Cand> out = new ArrayList<>();
        boolean took = true;
        while (out.size() < cap && took) {
            took = false;
            for (List<Cand> cell : cells.values()) {
                if (out.size() >= cap) break;
                if (!cell.isEmpty()) {
                    out.add(cell.remove(0));
                    took = true;
                }
            }
        }
        return out;
    }

    /** The cap on B1 passers (section 7): one per cell of (F, family), the passer nearest -0.214e-4. */
    static List<Cand> cellRepresentatives(List<Cand> passers) {
        List<Cand> out = new ArrayList<>();
        for (List<Cand> cell : cells(passers).values()) out.add(cell.get(0));
        return out;
    }

    /**
     * Stage C's point of a family: among its passers of every size, the one with the most passing grid neighbours
     * (any family), ties to the T1 value nearest -0.214e-4, then the lower F. Null when the family has none.
     */
    static Cand stageCPoint(List<Cand> familyPassers, Set<Integer> passerIds, Function<Integer, List<Integer>> neighbours) {
        Cand best = null;
        long bestCount = -1;
        for (Cand c : familyPassers) {
            long count = neighbours.apply(c.id()).stream().filter(passerIds::contains).count();
            boolean better = best == null || count > bestCount
                             || (count == bestCount && (c.distance() < best.distance() || (c.distance() == best.distance() && c.fk() < best.fk())));
            if (better) {
                best = c;
                bestCount = count;
            }
        }
        return best;
    }

    // ------------------------------------------------------------------------------------------ outcome selection (section 9)

    /** One Stage C point's checks: the three that need no probe, and its C3 status. */
    record StageCPoint(int id, boolean fresh, boolean lists, boolean dt, C3 c3) {
        boolean checks() { return fresh && lists && dt; }

        boolean all() { return checks() && c3 == C3.PASS; }
    }

    /**
     * What the outcome rule reads. {@code -1} counts and a null {@code stageC} are stages that have not run.
     * {@code meetSelection} counts the points that meet S, A and X at 64 and 205 chunks; {@code b1Passers} those that
     * also pass T2b-d; {@code b2Ran} the points that ran Stage B2 and {@code b2Passers} those that passed every size.
     */
    record Results(boolean d0, boolean c1, boolean c1b, boolean c1c, boolean c2, int stageAPassers, C3 c3Controls, int meetSelection, int b1Passers,
                   int b2Ran, int b2Passers, List<StageCPoint> stageC) {}

    /** The first outcome that applies; PENDING while a stage or a probe check the choice needs has not been read. */
    static Outcome outcome(Results r) {
        if (!r.d0() || !r.c1() || !r.c1b() || !r.c1c() || !r.c2()) return Outcome.O0;
        if (r.stageAPassers() == 0) return Outcome.O0;
        if (r.c3Controls() == C3.FAIL || r.c3Controls() == C3.TIMEOUT) return Outcome.O0;
        if (r.stageAPassers() < 0 || r.c3Controls() == C3.NOT_RUN || r.meetSelection() < 0) return Outcome.PENDING;
        if (r.meetSelection() == 0) return Outcome.O4A;
        if (r.b1Passers() == 0) return Outcome.O4B;
        if (r.b2Passers() < 0) return Outcome.PENDING;
        if (r.b2Passers() == 0) return Outcome.O3;
        List<StageCPoint> pts = r.stageC();
        if (pts == null) return Outcome.PENDING;
        if (pts.stream().anyMatch(StageCPoint::all)) return Outcome.O1;
        if (pts.stream().anyMatch(p -> p.checks() && p.c3() == C3.NOT_RUN)) return Outcome.PENDING;
        if (pts.stream().anyMatch(p -> p.checks() && (p.c3() == C3.FAIL || p.c3() == C3.TIMEOUT))) return Outcome.O2V;
        return Outcome.O2;
    }

    /** The worst of several C3 statuses: any finished disagreement fails; else any timeout; else any unread is NOT_RUN. */
    static C3 worst(List<String> whats, Map<String, C3> status) {
        boolean fail = false, timeout = false, missing = false;
        for (String w : whats) {
            C3 s = status.getOrDefault(w, C3.NOT_RUN);
            fail |= s == C3.FAIL;
            timeout |= s == C3.TIMEOUT;
            missing |= s == C3.NOT_RUN;
        }
        return fail ? C3.FAIL : timeout ? C3.TIMEOUT : missing ? C3.NOT_RUN : C3.PASS;
    }

    // ------------------------------------------------------------------------------------------ figure data and the ledger

    /** R-T3: the slope of the figure's values on the model's, by least squares with an intercept (NaN without spread). */
    static double slope(double[] model, double[] figure) {
        int n = model.length;
        double mx = 0, my = 0;
        for (int q = 0; q < n; q++) {
            mx += model[q];
            my += figure[q];
        }
        mx /= n;
        my /= n;
        double sxx = 0, sxy = 0;
        for (int q = 0; q < n; q++) {
            sxx += (model[q] - mx) * (model[q] - mx);
            sxy += (model[q] - mx) * (figure[q] - my);
        }
        return sxx > 0 ? sxy / sxx : Double.NaN;
    }

    private static volatile double[] figure6A;

    /** Fig 6A's 64 digitized values, NaN where the digitizer found none (docs/masking-field/data/digitized.json). */
    static double[] figure6A() {
        double[] f = figure6A;
        if (f != null) return f;
        try {
            String text = Files.readString(Path.of(System.getProperty("kg14.refit.digitized", "docs/masking-field/data/digitized.json")));
            int at = text.indexOf("\"6A\"");
            int vals = text.indexOf("\"vals\"", at);
            int open = text.indexOf('[', vals), close = text.indexOf(']', open);
            String[] parts = text.substring(open + 1, close).split(",");
            double[] out = new double[parts.length];
            for (int q = 0; q < out.length; q++) {
                String s = parts[q].trim();
                out[q] = s.equals("null") ? Double.NaN : Double.parseDouble(s);
            }
            return figure6A = out;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** The larger of 1 px (0.033e-4) and 1% of the reference value (section 7, C3's tolerance). */
    static boolean agrees(double kit, double ledger) {
        return Math.abs(kit - ledger) <= Math.max(C3_PX, C3_REL * Math.abs(ledger));
    }

    private static final Pattern MISS = Pattern.compile("miss: n (\\d+) seed (\\d+) list ([0-9 ]+?) pick (-?\\d+)");

    /** The scale study's nine misses, as {@code n/seed/list/pick}, read from its summary.txt. */
    static List<String> recordedMisses() {
        List<String> out = new ArrayList<>();
        for (String l : Kg14ScaleStudy.readLines(Path.of(System.getProperty("kg14.scale.summary", "docs/masking-field/kg14-scale-study/summary.txt")))) {
            Matcher m = MISS.matcher(l);
            if (m.find()) out.add(m.group(1) + "/" + m.group(2) + "/" + m.group(3) + "/" + m.group(4));
        }
        return out;
    }

    /** C1b's hold-out counts (P 71, A 66, P and A 66) and the same nine misses; the list of differences, empty when equal. */
    static List<String> holdoutMatches(int p, int a, int pa, List<String> misses) {
        List<String> bad = new ArrayList<>();
        if (p != 71) bad.add("P " + p + ", recorded 71");
        if (a != 66) bad.add("A " + a + ", recorded 66");
        if (pa != 66) bad.add("P and A " + pa + ", recorded 66");
        Set<String> want = new java.util.TreeSet<>(recordedMisses()), got = new java.util.TreeSet<>(misses);
        if (!want.equals(got)) bad.add("misses " + got + ", recorded " + want);
        return bad;
    }

    // ------------------------------------------------------------------------------------------ the rate meter and the run

    /**
     * The largest |eq 6 self-derivative| x dt over every chunk and step (the RDR-094 time-step rule's quantity), from
     * the sums the step read and the chunk activities before it: {@code (-A - R(B bu + D|J| f) + (1-c) R D |J| f' -
     * E(L ff + H m) - E(c+F) H g' |J|(1+|J|)/norm_J) / 4}. The reference ({@link Kg14Equations#selfRate}) is the
     * same expression; the harness test compares them.
     */
    static final class Meter {
        private final int nc;
        private final double e, f, l, h, dt;
        private final double[] size30, self;
        private final float[] prev;
        private double max;
        private boolean nan;

        Meter(Geometry g, Kg14Params gains, double dt) {
            this.nc = g.nc;
            this.e = gains.e();
            this.f = gains.f();
            this.l = gains.l();
            this.h = gains.h();
            this.dt = dt;
            size30 = new double[nc];
            self = new double[nc];
            prev = new float[nc];
            for (int j = 0; j < nc; j++) {
                int s = g.size[j];
                size30[j] = 30.0 * s;
                self[j] = s * (1.0 + s) / (double) Kg14ScaleStudy.norm(g.n, s);
            }
        }

        void before(float[] c) { System.arraycopy(c, 0, prev, 0, nc); }

        float[] prev() { return prev; }

        void after(Kg14Circuit k) {
            double m = max;
            for (int j = 0; j < nc; j++) {
                double c = prev[j];
                double fs = 0, fp = 0, gp = 0;
                if (c > 0) {
                    double c2 = c * c, d = c2 + 0.5625;
                    fs = c2 / d;
                    fp = 2 * c * 0.5625 / (d * d);
                    double dg = c2 + 1.0;
                    gp = 2 * c / (dg * dg);
                }
                double rate = -0.5 - (3 * k.bottomUp(j, 0) + size30[j] * fs) + (1 - c) * size30[j] * fp
                              - e * (l * k.feedforward(j, 0) + h * k.masking(j, 0)) - e * (c + f) * h * gp * self[j];
                double v = Math.abs(rate / 4) * dt;
                if (Double.isNaN(v)) nan = true;
                else if (v > m) m = v;
            }
            max = m;
        }

        /** The largest rate x dt so far; NaN once any chunk's rate was not a number. */
        double max() { return nan ? Double.NaN : max; }
    }

    /**
     * One trial's run: {@code pick} the chunk of the first step end with some c above .2 (-1 for none), {@code at} the
     * steps taken to it (or the steps of the run), the states at the pick and at the end, the largest self-rate x dt,
     * the snapshots (interpolated chunk activities at each requested time) and the step count.
     */
    record RunResult(int pick, int at, Stats atPick, Stats atEnd, double maxRate, double[][] snaps, int steps) {}

    /**
     * The kit on one list from rest at step dt to {@code tEnd}, B = 1, the readout of {@link Kg14Readout} (the first step
     * end with some c above .2, the argmax then, ties to the lowest index) applied without stopping. With
     * {@code trackPick} the run reads the pick and the states at the pick and at tEnd; without, only the snapshots and
     * the rate. Snapshot times are ascending, in (0, tEnd], read by linear interpolation of the two bracketing step ends.
     */
    static RunResult run(Kg14Circuit circuit, Geometry g, int[] list, double dt, double tEnd, double[] snaps, boolean trackPick) {
        int n = g.n, nc = g.nc;
        int steps = (int) Math.ceil(tEnd / dt - 1e-9);
        if (snaps.length > 0 && snaps[snaps.length - 1] > steps * dt) throw new IllegalArgumentException("snapshot after the run");
        float[] input = circuit.input();
        Arrays.fill(input, 0f);
        circuit.reset();
        Meter meter = new Meter(g, circuit.description().params(), dt);
        double[][] out = new double[snaps.length][];
        int next = 0, pick = -1, at = steps, exact = trackPick ? g.exact(list) : -1;
        Stats atPick = null;
        for (int s = 0; s < steps; s++) {
            Kg14Protocol.write(list, s, dt, input, n, 0, 1);
            meter.before(circuit.upper().state()); // the state arrays swap on a step: read them afresh each time
            circuit.step((float) dt);
            meter.after(circuit);
            float[] c = circuit.upper().state(), lo = circuit.lower().state();
            double tCur = (s + 1) * dt;
            while (next < snaps.length && snaps[next] <= tCur) {
                out[next] = interp(meter.prev(), c, weight(snaps[next], s, dt));
                next++;
            }
            if (trackPick && pick < 0) {
                int arg = 0;
                float max = c[0];
                for (int j = 1; j < nc; j++) {
                    if (c[j] > max) {
                        max = c[j];
                        arg = j;
                    }
                }
                if (max > Kg14Params.THRESHOLD) {
                    pick = arg;
                    at = s + 1;
                    atPick = Kg14ScaleStudy.stats(g, list, lo, c, exact, -1);
                }
            }
        }
        Stats atEnd = trackPick ? Kg14ScaleStudy.stats(g, list, circuit.lower().state(), circuit.upper().state(), exact, -1) : null;
        if (trackPick && atPick == null) atPick = atEnd;
        return new RunResult(pick, at, atPick, atEnd, meter.max(), out, steps);
    }

    // ------------------------------------------------------------------------------------------ files

    private static final Object IO = new Object();

    /** A tab-separated file written whole at the start of a stage and appended to a row at a time. */
    static final class Tsv {
        final Path path;
        final List<String> columns;

        Tsv(Path path, List<String> columns) {
            this.path = path;
            this.columns = columns;
            Kg14ScaleStudy.write(path, List.of(String.join("\t", columns)));
        }

        void row(Object... v) {
            if (v.length != columns.size()) throw new IllegalArgumentException(v.length + " cells for " + columns.size() + " columns of " + path);
            StringBuilder sb = new StringBuilder();
            for (int q = 0; q < v.length; q++) sb.append(q > 0 ? "\t" : "").append(cell(v[q]));
            synchronized (IO) {
                try {
                    Files.writeString(path, sb.append('\n'), StandardOpenOption.APPEND);
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            }
        }
    }

    static String cell(Object o) {
        if (o instanceof Double d) return Kg14ScaleStudy.f(d);
        if (o instanceof Boolean b) return b ? "1" : "0";
        return String.valueOf(o);
    }

    static final List<String> TRIAL_COLUMNS = List.of("run", "point", "reading", "n", "seed", "list", "pick", "pick_step", "t_pick", "S", "A", "A_pick", "A_end", "X", "P",
                                                      "size_correct", "kind", "rate_dt", "dt");

    private static final Map<Path, Kg14ScaleStudy.RunFile> TRIAL_FILES = new ConcurrentHashMap<>();

    /** The shared trials.tsv, with this stage's old rows dropped. */
    static Kg14ScaleStudy.RunFile trialsFile(Path dir, String run) {
        Kg14ScaleStudy.RunFile tf = new Kg14ScaleStudy.RunFile(dir.resolve(TRIALS), TRIAL_COLUMNS);
        tf.begin(run);
        return tf;
    }

    static void trialRow(Kg14ScaleStudy.RunFile tf, String run, String point, String reading, TrialOut t, double dt) {
        RunResult r = t.r();
        Score s = t.sc();
        List<String> v = List.of(run, point, reading, Integer.toString(t.n()), Integer.toString(t.seed()), Kg14ScaleStudy.join(t.list()), Integer.toString(r.pick()),
                                 Integer.toString(r.at()), r.pick() >= 0 ? Kg14ScaleStudy.f(r.at() * dt) : "NA", Kg14ScaleStudy.bit(s.s()), Kg14ScaleStudy.bit(s.a()),
                                 Kg14ScaleStudy.bit(s.aPick()), Kg14ScaleStudy.bit(s.aEnd()), Kg14ScaleStudy.bit(s.x()), Kg14ScaleStudy.bit(s.p()),
                                 Kg14ScaleStudy.bit(s.s()), s.kind(), Kg14ScaleStudy.f(r.maxRate()), Double.toString(dt));
        synchronized (IO) {
            tf.append(String.join("\t", v));
        }
    }

    /** One stage's checks, as the scale study's gate: info lines, failures and the time used. */
    static final class Gate {
        final String tag;
        final List<String> info = new ArrayList<>();
        final List<String> fails = new ArrayList<>();
        long steps;
        double seconds;

        Gate(String tag) { this.tag = tag; }

        List<String> info() { return info; }

        boolean passed() { return fails.isEmpty(); }

        List<String> lines() {
            List<String> out = new ArrayList<>(info);
            out.add(String.format(Locale.ROOT, "TIME steps=%d seconds=%.1f unit=%.2f", steps, seconds, seconds / Kg14ScaleStudy.UNIT_SECONDS));
            for (String s : fails) out.add("FAIL " + s);
            out.add(passed() ? "GATE PASS" : "GATE FAIL");
            return out;
        }
    }

    static <T, R> List<R> pmap(List<T> items, Function<T, R> f) {
        if (THREADS <= 1 || items.size() <= 1) return items.stream().map(f).toList();
        ForkJoinPool pool = new ForkJoinPool(THREADS);
        try {
            return pool.submit(() -> items.parallelStream().map(f).toList()).get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        } catch (ExecutionException e) {
            if (e.getCause() instanceof RuntimeException re) throw re;
            throw new IllegalStateException(e.getCause());
        } finally {
            pool.shutdown();
        }
    }

    static int[] prefix(int len) { return Kg14ScaleStudy.prefix(len); }

    static List<int[]> prefixLists() {
        List<int[]> out = new ArrayList<>();
        for (int len = 1; len <= Kg14Params.MAX_LIST; len++) out.add(prefix(len));
        return out;
    }

    /** Every ordered list of 1 to 4 distinct items of n (205 for n = 5). */
    static List<int[]> allLists(int n) {
        List<int[]> out = new ArrayList<>();
        extend(new int[0], n, out);
        return out;
    }

    private static void extend(int[] head, int n, List<int[]> out) {
        if (head.length > 0) out.add(head);
        if (head.length == Kg14Params.MAX_LIST) return;
        for (int i = 0; i < n; i++) {
            boolean used = false;
            for (int h : head) used |= h == i;
            if (used) continue;
            int[] next = Arrays.copyOf(head, head.length + 1);
            next[head.length] = i;
            extend(next, n, out);
        }
    }

    // ------------------------------------------------------------------------------------------ trial sets

    /** T2 and the figure-time reads of an n = 4 list 0 1 trial at the four snapshot times. */
    record T2(boolean t1, boolean t2a, boolean b, boolean c, boolean d, double minC6D, boolean winnerAbove, double[] v15, double slope) {}

    record TrialOut(int n, int seed, int[] list, RunResult r, Score sc, T2 t2) {
        boolean gatesX() { return n == 4 && list.length == 2; }

        /** S and A, and X where it gates. */
        boolean ok() { return sc.s() && sc.a() && (!gatesX() || sc.x()); }
    }

    interface Sink {
        void accept(TrialOut t, double dt);
    }

    static T2 t2(Geometry g, double[][] snaps) {
        double[] v15 = Arrays.stream(nonItemOne(g)).mapToDouble(j -> snaps[0][j]).toArray();
        double[] fig = figure6A();
        int[] one = itemOne(g);
        double[] model = new double[one.length], figure = new double[one.length];
        for (int q = 0; q < one.length; q++) {
            model[q] = snaps[0][one[q]];
            figure[q] = fig[one[q]];
        }
        double[] six = snaps[3];
        double min = Double.POSITIVE_INFINITY, win = Double.NEGATIVE_INFINITY;
        for (int j = 0; j < g.nc; j++) {
            min = Math.min(min, six[j]);
            if (g.mask[j] == 3) win = Math.max(win, six[j]);
        }
        return new T2(t1(v15), t2a(g, snaps[0]), t2bc(g, snaps[1]), t2bc(g, snaps[2]), t2d(g, six), min, win > Kg14Params.THRESHOLD, v15, slope(model, figure));
    }

    /**
     * The kit on {@code lists} at n items for each seed, to t = 30. The n = 4 list 0 1 trials also carry the four
     * snapshots (T1 and T2a at 1.4859, T2b to T2d), which every B1-style run takes.
     */
    static List<TrialOut> runTrials(Kg14Params gains, double dt, int n, int[] seeds, List<int[]> lists, Sink sink) {
        List<TrialOut> out = new ArrayList<>();
        for (int seed : seeds) {
            Geometry g = base(seed, n);
            Kg14Circuit k = circuit(g, gains);
            for (int[] list : lists) {
                boolean snap = n == 4 && Arrays.equals(list, new int[] {0, 1});
                RunResult r = run(k, g, list, dt, Kg14Params.T_END, snap ? SNAPS : new double[0], true);
                TrialOut t = new TrialOut(n, seed, list, r, score(g, list, r.pick(), r.atPick(), r.atEnd()), snap ? t2(g, r.snaps()) : null);
                out.add(t);
                if (sink != null) sink.accept(t, dt);
            }
        }
        return out;
    }

    static final int[] SEEDS_IN = {0, 1, 2, 3, 4}, SEEDS_OUT = {5, 6, 7, 8, 9};

    /** The 40 B1 trials (n = 4 and 5, seeds 0 to 4, lists 0 / 0 1 / 0 1 2 / 0 1 2 3) at one step. */
    static List<TrialOut> b1Trials(Kg14Params gains, double dt, Sink sink) {
        List<TrialOut> out = new ArrayList<>(runTrials(gains, dt, 4, SEEDS_IN, prefixLists(), sink));
        out.addAll(runTrials(gains, dt, 5, SEEDS_IN, prefixLists(), sink));
        return out;
    }

    static double maxRate(List<TrialOut> trials) {
        double m = 0;
        for (TrialOut t : trials) {
            double v = t.r().maxRate();
            if (Double.isNaN(v)) return v;
            m = Math.max(m, v);
        }
        return m;
    }

    /** B1's reading of a point's 40 trials: meets selection (S, A and X) and passes (also T2b to T2d on all five seeds). */
    record B1(List<TrialOut> trials, double dt, boolean unstable) {
        boolean meets() { return !unstable && trials.stream().allMatch(TrialOut::ok); }

        boolean t2All() {
            return trials.stream().filter(t -> t.t2() != null).allMatch(t -> t.t2().b() && t.t2().c() && t.t2().d());
        }

        boolean passes() { return meets() && t2All(); }
    }

    static B1 b1(Kg14Params gains, Sink sink) {
        Stepped<List<TrialOut>> s = stepRule(dt -> b1Trials(gains, dt, sink == null ? null : (t, d) -> sink.accept(t, d)), Kg14GainRefit::maxRate);
        return new B1(s.result(), s.dt(), s.unstable());
    }

    // ------------------------------------------------------------------------------------------ Stage A

    /** One seed of Stage A: n = 4, list 0 1, to t = 1.4859 with snapshots at 1.0207, 1.1207 and 1.4859. */
    record ASeed(double[] v15, boolean t1, boolean t2a, double rate, double rt1_8aMean, int rt1_8aIn, double rt1_7aMean, int rt1_7aIn, double slope) {}

    static final double[] A_SNAPS = {T_8A, T_7A, T_6A};

    /** R-T1: each of the twelve chunks within the figure's value +- 3 px of its panel (8A -0.0445e-4, 1 px .0222e-4; 7A -0.104e-4, 1 px .0259e-4). */
    static int inBand(double[] c, int[] chunks, double centre, double px) {
        int n = 0;
        for (int j : chunks) if (c[j] >= centre - 3 * px && c[j] <= centre + 3 * px) n++;
        return n;
    }

    static ASeed stageASeed(Kg14Params gains, int seed, double dt) {
        Geometry g = base(seed, 4);
        RunResult r = run(circuit(g, gains), g, new int[] {0, 1}, dt, T_6A, A_SNAPS, false);
        double[] c8 = r.snaps()[0], c7 = r.snaps()[1], c6 = r.snaps()[2];
        double[] v15 = Arrays.stream(nonItemOne(g)).mapToDouble(j -> c6[j]).toArray();
        int[] twelve = twoAndThreeChunks(g);
        double mean8 = Arrays.stream(twelve).mapToDouble(j -> c8[j]).average().orElse(Double.NaN);
        double mean7 = Arrays.stream(twelve).mapToDouble(j -> c7[j]).average().orElse(Double.NaN);
        double[] fig = figure6A();
        int[] one = itemOne(g);
        double[] model = new double[one.length], figure = new double[one.length];
        for (int q = 0; q < one.length; q++) {
            model[q] = c6[one[q]];
            figure[q] = fig[one[q]];
        }
        return new ASeed(v15, t1(v15), t2a(g, c6), r.maxRate(), mean8, inBand(c8, twelve, -0.0445e-4, 0.0222e-4), mean7, inBand(c7, twelve, -0.104e-4, 0.0259e-4),
                         slope(model, figure));
    }

    /** A point's five seeds at one step. */
    record PointA(List<ASeed> seeds, double dt, boolean unstable) {
        double rate() { return seeds.stream().mapToDouble(ASeed::rate).max().orElse(0); }

        double meanV() { return seeds.stream().mapToDouble(s -> Arrays.stream(s.v15()).average().orElse(Double.NaN)).average().orElse(Double.NaN); }

        boolean passes() { return !unstable && seeds.stream().allMatch(s -> s.t1() && s.t2a()); }
    }

    static PointA stageAPoint(Kg14Params gains) {
        Stepped<List<ASeed>> s = stepRule(dt -> java.util.stream.IntStream.of(SEEDS_IN).mapToObj(seed -> stageASeed(gains, seed, dt)).toList(),
                                          l -> l.stream().mapToDouble(ASeed::rate).max().orElse(0));
        return new PointA(s.result(), s.dt(), s.unstable());
    }

    static final List<String> A_COLUMNS = columnsA();

    private static List<String> columnsA() {
        List<String> c = new ArrayList<>(List.of("point", "kind", "F", "a", "b", "EL", "EH", "family", "theta", "seed"));
        for (int q = 1; q <= 15; q++) c.add("v" + q);
        c.addAll(List.of("mean15", "T1", "T2a", "RT1_8A_mean", "RT1_8A_in12", "RT1_7A_mean", "RT1_7A_in12", "RT3_slope", "rate_dt", "dt", "unstable"));
        return c;
    }

    /**
     * Stage A, the Fig 6A screen: every point in {@code points}, n = 4, list 0 1, seeds 0 to 4, to t = 1.4859 (381 steps).
     * Writes stage-a.tsv a (point, seed) row at a time, the pure points before the mixed ones that need their values for
     * theta (the grid's order does this). Gate: at least one passer (none is O0).
     */
    static Gate stageA(Path dir, List<Point> points) {
        Gate gate = new Gate("A");
        long t0 = System.nanoTime();
        Tsv tsv = new Tsv(dir.resolve(STAGE_A), A_COLUMNS);
        Map<Integer, PointA> done = new LinkedHashMap<>();
        int passers = 0, unstable = 0;
        Map<Kind, Integer> byKind = new TreeMap<>();
        for (Point p : points) {
            PointA a = done.computeIfAbsent(p.id(), k -> stageAPoint(p.gains()));
            double theta = Double.NaN;
            if (p.kind() == Kind.MIXED) {
                PointA lp = done.computeIfAbsent(pureL(p).id(), k -> stageAPoint(pureL(p).gains()));
                PointA hp = done.computeIfAbsent(pureH(p).id(), k -> stageAPoint(pureH(p).gains()));
                theta = theta(lp.meanV(), hp.meanV());
            }
            Family fam = family(p.kind(), theta);
            for (int q = 0; q < a.seeds().size(); q++) {
                ASeed s = a.seeds().get(q);
                List<Object> row = new ArrayList<>(List.of(p.id(), p.kind(), p.f(), p.a(), p.b(), p.gains().l(), p.gains().h(), fam == null ? "NA" : fam.label, theta, q));
                for (double v : s.v15()) row.add(v);
                row.addAll(List.of(Arrays.stream(s.v15()).average().orElse(Double.NaN), s.t1(), s.t2a(), s.rt1_8aMean(), s.rt1_8aIn(), s.rt1_7aMean(), s.rt1_7aIn(),
                                   s.slope(), s.rate(), a.dt(), a.unstable()));
                tsv.row(row.toArray());
                gate.steps += Math.round(T_6A / a.dt());
            }
            if (a.passes()) {
                passers++;
                byKind.merge(p.kind(), 1, Integer::sum);
            }
            if (a.unstable()) unstable++;
        }
        gate.info.add("A points " + points.size() + " (seeds 0-4, n = 4, list 0 1, t = 1.4859): " + passers + " passers " + byKind + ", " + unstable + " FAIL-unstable");
        if (passers > B1_CAP) gate.info.add("A passers " + passers + " exceed " + B1_CAP + ": the B1 cap triggers (every B1 label says B1 and the subset)");
        gate.info.add(String.format(Locale.ROOT, "A K1 spread of v across F at fixed (a, b), largest: %s (K1 expects under 1%%)", spread(done, points)));
        if (passers == 0) gate.fails.add("A no point passes Stage A: the ledger's measurement is not reproduced (O0)");
        bandCentres(dir, points, done, gate);
        gate.seconds = (System.nanoTime() - t0) / 1e9;
        Kg14ScaleStudy.section(dir.resolve(SUMMARY), "A", gate.lines());
        return gate;
    }

    /**
     * C3's pure-arm band centres (protocol section 7): at F = 1 the L-only and the H-only point whose seed-mean T1 value is
     * nearest -0.214e-4. PROTOCOL GAP: "the T1 band centre of a pure arm at F = 1" is read as the arm's grid point at F = 1
     * nearest the centre of the band, passer or not. Their 40 B1 trials go to trials.tsv run C3b for the probe check, and
     * the gate lines name them as {@code BAND <what> id= F= EL= EH=}.
     */
    private static void bandCentres(Path dir, List<Point> points, Map<Integer, PointA> done, Gate gate) {
        Kg14ScaleStudy.RunFile tb = trialsFile(dir, "C3b");
        for (Kind kind : new Kind[] {Kind.L_ONLY, Kind.H_ONLY}) {
            Point best = null;
            for (Point p : points) {
                PointA a = done.get(p.id());
                if (p.fk() != 8 || p.kind() != kind || a == null || a.unstable()) continue;
                if (best == null || Math.abs(a.meanV() - T1_NEAR) < Math.abs(done.get(best.id()).meanV() - T1_NEAR)) best = p;
            }
            if (best == null) continue;
            String what = kind == Kind.L_ONLY ? "band-L" : "band-H";
            Point centre = best;
            B1 r = b1(centre.gains(), (t, dt) -> trialRow(tb, "C3b", what, reading(centre), t, dt));
            gate.steps += 40L * Kg14Protocol.steps(r.dt());
            gate.info.add(String.format(Locale.ROOT, "BAND %s id=%d F=%s EL=%s EH=%s (seed-mean T1 value %.4e)", what, centre.id(), centre.f(), centre.gains().l(), centre.gains().h(),
                                        done.get(centre.id()).meanV()));
        }
    }

    private static String spread(Map<Integer, PointA> done, List<Point> points) {
        Map<String, List<Double>> byAb = new HashMap<>();
        for (Point p : points) {
            if (p.kind() == Kind.ZERO) continue;
            PointA a = done.get(p.id());
            if (a != null) byAb.computeIfAbsent(p.ja() + "/" + p.jb(), k -> new ArrayList<>()).add(a.meanV());
        }
        double worst = Double.NaN;
        for (List<Double> v : byAb.values()) {
            if (v.size() < 2) continue;
            double lo = v.stream().mapToDouble(Double::doubleValue).min().orElse(Double.NaN), hi = v.stream().mapToDouble(Double::doubleValue).max().orElse(Double.NaN);
            double mean = v.stream().mapToDouble(Double::doubleValue).average().orElse(Double.NaN);
            double s = (hi - lo) / Math.abs(mean);
            worst = Double.isNaN(worst) ? s : Math.max(worst, s);
        }
        return Double.isNaN(worst) ? "NA" : String.format(Locale.ROOT, "%.3f%%", 100 * worst);
    }

    /** Stage A's passers read back from stage-a.tsv: all five seeds present, T1 and T2a on each, not FAIL-unstable. */
    static Set<Integer> stageAPassers(Path dir) {
        Map<Integer, int[]> byPoint = new LinkedHashMap<>();
        for (Map<String, String> r : Kg14ScaleStudy.readTsv(dir.resolve(STAGE_A))) {
            int[] c = byPoint.computeIfAbsent(Integer.parseInt(r.get("point")), k -> new int[2]);
            c[0]++;
            if (r.get("T1").equals("1") && r.get("T2a").equals("1") && r.get("unstable").equals("0")) c[1]++;
        }
        Set<Integer> out = new LinkedHashSet<>();
        for (var e : byPoint.entrySet()) if (e.getValue()[0] == 5 && e.getValue()[1] == 5) out.add(e.getKey());
        return out;
    }

    /** Stage A's rows by point: family label, seed-mean of the fifteen-chunk means, and whether any seed was FAIL-unstable. */
    record AInfo(Family family, double meanT1, boolean unstable) {}

    static Map<Integer, AInfo> stageAInfo(Path dir) {
        Map<Integer, double[]> sums = new LinkedHashMap<>();
        Map<Integer, Family> fam = new HashMap<>();
        Map<Integer, Boolean> uns = new HashMap<>();
        for (Map<String, String> r : Kg14ScaleStudy.readTsv(dir.resolve(STAGE_A))) {
            int id = Integer.parseInt(r.get("point"));
            double[] s = sums.computeIfAbsent(id, k -> new double[2]);
            s[0] += r.get("mean15").equals("NA") ? Double.NaN : Double.parseDouble(r.get("mean15"));
            s[1]++;
            fam.put(id, Family.parse(r.get("family")));
            uns.merge(id, r.get("unstable").equals("1"), Boolean::logicalOr);
        }
        Map<Integer, AInfo> out = new LinkedHashMap<>();
        for (var e : sums.entrySet()) out.put(e.getKey(), new AInfo(fam.get(e.getKey()), e.getValue()[0] / e.getValue()[1], uns.get(e.getKey())));
        return out;
    }

    // ------------------------------------------------------------------------------------------ D0

    private static final int[] EXPECTED_T1_CHUNKS = {1, 2, 3, 10, 11, 12, 13, 14, 15, 34, 35, 36, 37, 38, 39};

    /**
     * D0, static checks with no integration (section 7): the grid, the weight draws of seeds 0 to 9 at n = 4 to 9 with
     * rows equal across n, the fifteen T1 chunk indices against the digitizer's order, the figure data, the out0 twins
     * and the scale study's nine misses. Writes static-checks.txt.
     */
    static Gate d0(Path dir) {
        Gate gate = new Gate("D0");
        long t0 = System.nanoTime();
        List<String> grid = checkGrid(grid());
        gate.fails.addAll(grid);
        gate.info.add("grid: " + grid().size() + " distinct points (" + 11 + " zero, " + 187 + " L-only, " + 187 + " H-only, " + 891 + " mixed), each out0 twin on the grid, "
                      + grid.size() + " defects");
        int rows = 0, bad = 0;
        for (int seed = 0; seed <= 9; seed++) {
            for (int n = 4; n <= 9; n++) {
                double[][] a = Kg14Fixture.r(seed, n), b = Kg14Fixture.r(seed, 4);
                for (int s = 2; s <= Kg14Params.MAX_LIST; s++) {
                    rows++;
                    if (!Arrays.equals(a[s], b[s])) {
                        bad++;
                        gate.fails.add("r[" + s + "] of seed " + seed + " at " + n + " items differs from its 4-item row");
                    }
                }
            }
        }
        gate.info.add("r vectors: seeds 0-9 at n = 4-9, " + rows + " rows (seed, n, size) compared with the 4-item rows, " + bad + " differ");
        Geometry g = base(0, 4);
        int[] t = nonItemOne(g);
        if (!Arrays.equals(t, EXPECTED_T1_CHUNKS)) gate.fails.add("the non-item-1 chunks at n = 4 are " + Arrays.toString(t) + ", the digitizer's fifteen are " + Arrays.toString(EXPECTED_T1_CHUNKS));
        gate.info.add("T1 chunks: " + t.length + " non-item-1 chunks at n = 4 (" + g.nc + " chunks), equal to the digitizer's fifteen: " + Arrays.equals(t, EXPECTED_T1_CHUNKS));
        double[] fig = figure6A();
        int finite = 0;
        for (int j : itemOne(g)) if (Double.isFinite(fig[j])) finite++;
        if (fig.length != 64 || finite != 49) gate.fails.add("figure 6A: " + fig.length + " values, " + finite + " finite item-1 values, expected 64 and 49");
        gate.info.add("figure 6A: " + fig.length + " values, " + finite + " of 49 item-1 chunks digitized");
        List<String> misses = recordedMisses();
        if (misses.size() != 9) gate.fails.add("the scale study's summary lists " + misses.size() + " misses, expected 9");
        gate.info.add("scale study summary: " + misses.size() + " recorded misses");
        gate.seconds = (System.nanoTime() - t0) / 1e9;
        Kg14ScaleStudy.section(dir.resolve(STATIC), "D0", gate.lines());
        return gate;
    }
    // ------------------------------------------------------------------------------------------ R0, the controls

    static String vals(double[] v) {
        StringBuilder sb = new StringBuilder();
        for (double x : v) sb.append(sb.length() > 0 ? " " : "").append(Double.toString(x));
        return sb.toString();
    }

    static String pass(boolean ok) { return ok ? "PASS" : "FAIL"; }

    private static TrialOut seed0List01(List<TrialOut> trials) {
        return trials.stream().filter(t -> t.n() == 4 && t.seed() == 0 && t.list().length == 2).findFirst().orElseThrow();
    }

    private static int count(List<TrialOut> t, java.util.function.Predicate<TrialOut> p) { return (int) t.stream().filter(p).count(); }

    /** One CHOSEN reading's 40 B1 trials, scored through the B1 scorers (control C1c), as a line of counts. */
    private static String b1Counts(List<TrialOut> t) {
        List<TrialOut> n4 = t.stream().filter(x -> x.t2() != null).toList();
        return String.format(Locale.ROOT, "S %d/40 A %d/40 P %d/40 X %d/5 T2b %d/5 T2c %d/5 T2d %d/5 T1 %d/5 T2a %d/5 maxRate*dt %.4f", count(t, x -> x.sc().s()),
                             count(t, x -> x.sc().a()), count(t, x -> x.sc().p()), count(n4, x -> x.sc().x()), count(n4, x -> x.t2().b()), count(n4, x -> x.t2().c()),
                             count(n4, x -> x.t2().d()), count(n4, x -> x.t2().t1()), count(n4, x -> x.t2().t2a()), maxRate(t));
    }

    /**
     * R0, the controls on the kit (section 7), after D0: C1 (CHOSEN fails T1 under both readings with the ledger's
     * values), C1b (CHOSEN's recorded counts at 64, 205 and the hold-out), C1c (the same trials through the B1 scorers;
     * S and P 40 of 40 under out1; out0 recorded, not gating), C2 (the zero control stays at 0 and fails T1). Writes
     * static-checks.txt, controls.txt and the R0 rows of trials.tsv. All at 2^-8, the scale study's step.
     */
    static Gate controls(Path dir) {
        Gate d0 = d0(dir);
        Gate gate = new Gate("R0");
        List<String> out = new ArrayList<>();
        long t0 = System.nanoTime();
        if (!d0.passed()) {
            gate.fails.add("D0 did not pass: " + String.join("; ", d0.fails));
            Kg14ScaleStudy.section(dir.resolve(CONTROLS), "R0", gate.lines());
            return gate;
        }
        Kg14ScaleStudy.RunFile tf = trialsFile(dir, "R0");
        // C2, the zero control at every F: five seeds
        boolean c2 = true;
        for (int fk = 0; fk <= 10; fk++) {
            PointA z = stageAPoint(at(fk, -1, -1).gains());
            for (ASeed s : z.seeds()) {
                boolean zero = Arrays.stream(s.v15()).allMatch(v -> v == 0.0);
                if (!zero || s.t1()) c2 = false;
            }
            gate.steps += 5L * Math.round(T_6A / DT);
        }
        ASeed zero1 = stageASeed(at(8, -1, -1).gains(), 0, DT);
        out.add("C2 zero control at 11 values of F, seeds 0-4: every one of the fifteen chunks exactly 0 and T1 false: " + c2);
        out.add("RESULT C2 " + pass(c2));
        if (!c2) gate.fails.add("C2 the zero control does not stay at 0 or passes T1");
        // C3's kit rows for the zero control (F = 1): the 40 B1 trials, scored by the probe check
        Kg14ScaleStudy.RunFile tz = trialsFile(dir, "C3z");
        List<TrialOut> zt = b1Trials(at(8, -1, -1).gains(), DT, (t, dt) -> trialRow(tz, "C3z", "zero", "both", t, dt));
        out.add("C3 kit rows: zero control at F = 1, 40 B1 trials written to trials.tsv run C3z (largest self-rate x dt " + Kg14ScaleStudy.f(maxRate(zt)) + ")");
        gate.steps += 40L * Kg14Protocol.steps(DT);
        // C1 and C1c
        List<TrialOut> o1 = b1Trials(Kg14Params.CHOSEN, DT, (t, dt) -> trialRow(tf, "R0", "CHOSEN", "out1", t, dt));
        List<TrialOut> o0 = b1Trials(CHOSEN_OUT0, DT, (t, dt) -> trialRow(tf, "R0", "CHOSEN", "out0", t, dt));
        gate.steps += 80L * Kg14Protocol.steps(DT);
        boolean c1 = true;
        double[][] values = new double[2][];
        for (int q = 0; q < 2; q++) {
            TrialOut t = seed0List01(q == 0 ? o1 : o0);
            double[] v = t.t2().v15();
            values[q] = v;
            double mean = Arrays.stream(v).average().orElse(Double.NaN);
            boolean fails = !t1(v), agrees = agrees(mean, LEDGER[q]);
            out.add(String.format(Locale.ROOT, "C1 CHOSEN %s, seed 0, t = 1.4859: mean of the fifteen chunks %.4e (ledger %.4e), range %.4e to %.4e; fails T1: %s; agrees within max(1 px, 1%%): %s; "
                                  + "R-T3 slope of figure on model %.4f (ledger 0.417)", q == 0 ? "out1" : "out0", mean, LEDGER[q], Arrays.stream(v).min().orElse(Double.NaN),
                                  Arrays.stream(v).max().orElse(Double.NaN), fails, agrees, t.t2().slope()));
            c1 &= fails && agrees;
        }
        out.add("RESULT C1 " + pass(c1));
        out.add("VALUES chosen-out1 " + vals(values[0]));
        out.add("VALUES chosen-out0 " + vals(values[1]));
        out.add("VALUES zero " + vals(zero1.v15()));
        if (!c1) gate.fails.add("C1 CHOSEN does not fail T1 with the ledger's values");
        boolean c1c = count(o1, x -> x.sc().s()) == 40 && count(o1, x -> x.sc().p()) == 40;
        out.add("C1c CHOSEN out1 through the B1 scorers (40 trials, n = 4 and 5, seeds 0-4): " + b1Counts(o1));
        out.add("C1c CHOSEN out0 (recorded, not gating; the calibration found no out0 point selecting, best 27 of 40): " + b1Counts(o0));
        out.add("RESULT C1c " + pass(c1c));
        if (!c1c) gate.fails.add("C1c CHOSEN out1 scores below S 40 of 40 and P 40 of 40 through the B1 scorers");
        // C1b, the hold-out
        List<TrialOut> hold = new ArrayList<>();
        for (List<TrialOut> l : pmap(List.of(6, 7, 8, 9), n -> runTrials(Kg14Params.CHOSEN, DT, n, SEEDS_IN, prefixLists(), (t, dt) -> trialRow(tf, "R0", "CHOSEN", "out1", t, dt)))) hold.addAll(l);
        gate.steps += 80L * Kg14Protocol.steps(DT);
        int hp = count(hold, x -> x.sc().p()), ha = count(hold, x -> x.sc().a()), hpa = count(hold, x -> x.sc().p() && x.sc().a());
        List<String> misses = hold.stream().filter(x -> !x.sc().p()).map(x -> x.n() + "/" + x.seed() + "/" + Kg14ScaleStudy.join(x.list()) + "/" + x.r().pick()).toList();
        List<String> diff = holdoutMatches(hp, ha, hpa, new ArrayList<>(misses));
        boolean prefix40 = count(o1, x -> x.sc().p()) == 40;
        double holdRate = maxRate(hold);
        boolean c1b = diff.isEmpty() && prefix40 && holdRate < RATE_LIMIT && maxRate(o1) < RATE_LIMIT;
        out.add(String.format(Locale.ROOT, "C1b CHOSEN at 2^-8: P %d/40 at 64 and 205 chunks; hold-out (n = 6-9, seeds 0-4) %d trials: P %d, A %d, P and A %d (recorded 71, 66, 66); %d misses; "
                              + "largest self-rate x dt %.4f", count(o1, x -> x.sc().p()), hold.size(), hp, ha, hpa, misses.size(), Math.max(holdRate, maxRate(o1))));
        for (String m : misses) out.add("C1b miss " + m);
        for (String d : diff) out.add("C1b differs from the scale study: " + d);
        out.add("RESULT C1b " + pass(c1b));
        if (!c1b) gate.fails.add("C1b CHOSEN does not reproduce the scale study's counts at 2^-8");
        gate.seconds = (System.nanoTime() - t0) / 1e9;
        List<String> lines = new ArrayList<>(out);
        lines.addAll(gate.lines());
        Kg14ScaleStudy.section(dir.resolve(CONTROLS), "R0", lines);
        return gate;
    }

    // ------------------------------------------------------------------------------------------ stage B1

    static String reading(Point p) { return p.kind() == Kind.H_ONLY || p.kind() == Kind.ZERO ? "both" : "out1"; }

    static final List<String> B1_COLUMNS = List.of("point", "kind", "family", "F", "a", "b", "EL", "EH", "reading", "size", "chunks", "trials", "S", "A", "X", "Xn", "P", "size_correct",
                                                   "kinds", "rate_dt", "rt4_minc", "rt2_cross", "rt2_winner_by_6D", "t2b", "t2c", "t2d", "dt", "unstable", "meets", "passes");

    static final List<String> B2_COLUMNS = List.of("point", "kind", "family", "F", "a", "b", "EL", "EH", "reading", "size", "chunks", "trials", "S", "A", "P", "size_correct", "kinds",
                                                   "rate_dt", "dt", "unstable", "ok");

    static long chunks(int n) { return Kg14ScaleStudy.chunkCount(n); }

    private static String kinds(List<TrialOut> t) { return kindText(countKinds(t.stream().map(x -> x.sc().kind()).toList())); }

    static void b1Rows(Tsv tsv, Point p, Family fam, B1 r) {
        for (int n : new int[] {4, 5}) {
            List<TrialOut> t = r.trials().stream().filter(x -> x.n() == n).toList();
            List<TrialOut> two = t.stream().filter(x -> x.t2() != null).toList();
            boolean four = n == 4;
            Object cross = four ? two.stream().map(x -> x.r().pick() >= 0 ? Kg14ScaleStudy.f(x.r().at() * r.dt()) : "NA").collect(java.util.stream.Collectors.joining(",")) : "NA";
            tsv.row(p.id(), p.kind(), fam == null ? "NA" : fam.label, p.f(), p.a(), p.b(), p.gains().l(), p.gains().h(), reading(p), n, chunks(n), t.size(),
                    count(t, x -> x.sc().s()), count(t, x -> x.sc().a()), four ? count(two, x -> x.sc().x()) : "NA", four ? two.size() : 0, count(t, x -> x.sc().p()),
                    count(t, x -> x.sc().s()), kinds(t), maxRate(t), four ? two.stream().mapToDouble(x -> x.t2().minC6D()).min().orElse(Double.NaN) : "NA", cross,
                    four ? count(two, x -> x.t2().winnerAbove()) : "NA", four ? count(two, x -> x.t2().b()) : "NA", four ? count(two, x -> x.t2().c()) : "NA",
                    four ? count(two, x -> x.t2().d()) : "NA", r.dt(), r.unstable(), r.meets(), r.passes());
        }
    }

    /** The cap's candidates from Stage A's rows: a passer's cell, its seed-mean T1 value and a + b. */
    static List<Cand> candidates(Set<Integer> ids, Map<Integer, AInfo> info) {
        List<Cand> out = new ArrayList<>();
        for (int id : ids) {
            Point p = grid().get(id);
            out.add(new Cand(id, p.fk(), info.get(id).family(), info.get(id).meanT1(), p.a() + p.b()));
        }
        return out;
    }

    /**
     * Stage B1: the Stage A passers (at most 400 by the round-robin cap) under out1 (out0 is its twin's), the 40 trials
     * of n = 4 and 5, seeds 0 to 4 to t = 30, and T2b to T2d from the n = 4 list 0 1 trials. A point meets selection when
     * S and A hold on all 40 trials and X on the five list 0 1 trials; it passes B1 when it also passes T2b to T2d on all
     * five seeds. Writes stage-b1.tsv per point and size and the B1 rows of trials.tsv.
     */
    static Gate stageB1(Path dir) {
        Gate gate = new Gate("B1");
        long t0 = System.nanoTime();
        Map<Integer, AInfo> info = stageAInfo(dir);
        Set<Integer> passers = stageAPassers(dir);
        List<Cand> cands = candidates(passers, info), chosen = roundRobin(cands, B1_CAP);
        boolean capped = cands.size() > B1_CAP;
        Tsv tsv = new Tsv(dir.resolve(STAGE_B1), B1_COLUMNS);
        Kg14ScaleStudy.RunFile tf = trialsFile(dir, "B1");
        List<B1> results = pmap(chosen, c -> {
            Point p = grid().get(c.id());
            B1 r = b1(p.gains(), (t, dt) -> trialRow(tf, "B1", Integer.toString(p.id()), reading(p), t, dt));
            b1Rows(tsv, p, c.family(), r);
            return r;
        });
        int meets = 0, passes = 0, unstable = 0;
        Map<String, int[]> byFamily = new TreeMap<>();
        for (int q = 0; q < chosen.size(); q++) {
            B1 r = results.get(q);
            int[] c = byFamily.computeIfAbsent(chosen.get(q).family().label, k -> new int[3]);
            c[0]++;
            if (r.meets()) {
                meets++;
                c[1]++;
            }
            if (r.passes()) {
                passes++;
                c[2]++;
            }
            if (r.unstable()) unstable++;
            gate.steps += 40L * Kg14Protocol.steps(r.dt());
        }
        gate.info.add("B1 points run " + chosen.size() + " of " + cands.size() + " Stage A passers" + (capped ? " (the B1 cap of " + B1_CAP + " triggered: every label says B1 and the subset)" : "")
                      + ": " + meets + " meet selection (S, A and X at 64 and 205 chunks), " + passes + " also pass T2b-d, " + unstable + " FAIL-unstable");
        for (var e : byFamily.entrySet()) gate.info.add("B1 family " + e.getKey() + ": run " + e.getValue()[0] + ", meet selection " + e.getValue()[1] + ", pass " + e.getValue()[2]);
        gate.seconds = (System.nanoTime() - t0) / 1e9;
        Kg14ScaleStudy.section(dir.resolve(SUMMARY), "B1", gate.lines());
        return gate;
    }

    /** Stage B1's points read back: id to (meets, passes), the points that ran. */
    static Map<Integer, boolean[]> stageB1Verdicts(Path dir) {
        Map<Integer, boolean[]> out = new LinkedHashMap<>();
        for (Map<String, String> r : Kg14ScaleStudy.readTsv(dir.resolve(STAGE_B1))) {
            out.put(Integer.parseInt(r.get("point")), new boolean[] {r.get("meets").equals("1"), r.get("passes").equals("1")});
        }
        return out;
    }

    // ------------------------------------------------------------------------------------------ stage B2

    static final int[] B2_SIZES = {6, 7, 8, 9};

    /** One size of Stage B2: the 20 trials (seeds 0 to 4, four prefix lists), S and A on every one. */
    record Size(int n, List<TrialOut> trials, double dt, boolean unstable) {
        boolean ok() { return !unstable && trials.stream().allMatch(TrialOut::ok); }
    }

    static Size b2Size(Kg14Params gains, int n, Sink sink) {
        Stepped<List<TrialOut>> s = stepRule(dt -> runTrials(gains, dt, n, SEEDS_IN, prefixLists(), sink == null ? null : (t, d) -> sink.accept(t, d)), Kg14GainRefit::maxRate);
        return new Size(n, s.result(), s.dt(), s.unstable());
    }

    static void b2Row(Tsv tsv, Point p, Family fam, Size s) {
        List<TrialOut> t = s.trials();
        tsv.row(p.id(), p.kind(), fam == null ? "NA" : fam.label, p.f(), p.a(), p.b(), p.gains().l(), p.gains().h(), reading(p), s.n(), chunks(s.n()), t.size(),
                count(t, x -> x.sc().s()), count(t, x -> x.sc().a()), count(t, x -> x.sc().p()), count(t, x -> x.sc().s()), kinds(t), maxRate(t), s.dt(), s.unstable(), s.ok());
    }

    /**
     * Stage B2: B1's passers (one per cell of (F, family) when more than 44 pass), each at 516, 1,099, 2,080 and 3,609
     * chunks in turn, a size only if every trial of the size before passed; S and A on all 80 trials. Writes stage-b2.tsv
     * and the B2 rows of trials.tsv.
     */
    static Gate stageB2(Path dir) {
        Gate gate = new Gate("B2");
        long t0 = System.nanoTime();
        Map<Integer, AInfo> info = stageAInfo(dir);
        Set<Integer> passers = new LinkedHashSet<>();
        for (var e : stageB1Verdicts(dir).entrySet()) if (e.getValue()[1]) passers.add(e.getKey());
        List<Cand> cands = candidates(passers, info);
        boolean capped = passers.size() > 44;
        List<Cand> chosen = capped ? cellRepresentatives(cands) : cands;
        Tsv tsv = new Tsv(dir.resolve(STAGE_B2), B2_COLUMNS);
        Kg14ScaleStudy.RunFile tf = trialsFile(dir, "B2");
        List<Integer> reached = pmap(chosen, c -> {
            Point p = grid().get(c.id());
            int ok = 0;
            for (int n : B2_SIZES) {
                Size s = b2Size(p.gains(), n, (t, dt) -> trialRow(tf, "B2", Integer.toString(p.id()), reading(p), t, dt));
                b2Row(tsv, p, c.family(), s);
                if (!s.ok()) break;
                ok++;
            }
            return ok;
        });
        int all = 0, unstable = 0;
        int[] bySize = new int[5];
        for (int ok : reached) {
            bySize[ok]++;
            if (ok == 4) all++;
        }
        gate.info.add("B2 points run " + chosen.size() + " of " + passers.size() + " B1 passers" + (capped ? " (the B2 cap triggered: one per cell of (F, family); every label says B2 and the representatives)" : "")
                      + ": " + all + " pass every size; passed " + bySize[0] + " none, " + bySize[1] + " up to 516, " + bySize[2] + " up to 1,099, " + bySize[3] + " up to 2,080, " + bySize[4] + " up to 3,609 chunks");
        for (Map<String, String> r : Kg14ScaleStudy.readTsv(dir.resolve(STAGE_B2))) if (r.get("unstable").equals("1")) unstable++;
        gate.info.add("B2 FAIL-unstable (point, size) runs: " + unstable);
        gate.seconds = (System.nanoTime() - t0) / 1e9;
        Kg14ScaleStudy.section(dir.resolve(SUMMARY), "B2", gate.lines());
        return gate;
    }

    /** B2's points read back: id to the number of sizes passed in turn. */
    static Map<Integer, Integer> stageB2Passed(Path dir) {
        Map<Integer, Integer> out = new LinkedHashMap<>();
        for (Map<String, String> r : Kg14ScaleStudy.readTsv(dir.resolve(STAGE_B2))) {
            out.merge(Integer.parseInt(r.get("point")), r.get("ok").equals("1") ? 1 : 0, Integer::sum);
        }
        return out;
    }

    // ------------------------------------------------------------------------------------------ stage C

    static final List<String> C_COLUMNS = columnsC();

    private static List<String> columnsC() {
        List<String> c = new ArrayList<>(List.of("point", "family", "F", "a", "b", "item", "seed", "ok", "detail"));
        for (int q = 1; q <= 15; q++) c.add("v" + q);
        return c;
    }

    /** What Stage C runs: the protocol's, or a reduced one for the harness's smoke test. */
    record CPlan(int[] sizes, int[] listSeeds, boolean allLists) {}

    static final CPlan PROTOCOL = new CPlan(new int[] {4, 5, 6, 7, 8, 9}, SEEDS_OUT, true);

    /** One Stage C point's results. */
    record CPoint(Point p, Family family, boolean fresh, boolean lists, boolean dt, String detail) {}

    private static String detail(Kg14Params gains) { return "EL=" + gains.l() + " EH=" + gains.h() + " F=" + gains.f(); }

    /**
     * Stage C for one point (section 7): seeds 5 to 9 at all six sizes (120 prefix trials, S and A, X on the five n = 4
     * list 0 1 trials; T1, T2a and T2b to T2d re-scored on those); all 205 ordered lists at n = 5 for seeds 5 to 9 (S
     * and A, P reported); the B1 trial set rerun at 2^-9 with every pick unchanged against trials.tsv.
     */
    static CPoint stageCRun(CPlan plan, Point p, Family fam, Tsv tsv, Kg14ScaleStudy.RunFile tf, List<Map<String, String>> b1Rows, Map<String, String> b1Row) {
        Kg14Params gains = p.gains();
        String id = Integer.toString(p.id());
        // fresh draws
        boolean unstable = false, ok = true;
        List<TrialOut> fresh = new ArrayList<>();
        for (int n : plan.sizes()) {
            int nn = n;
            Stepped<List<TrialOut>> s = stepRule(dt -> runTrials(gains, dt, nn, SEEDS_OUT, prefixLists(), (t, d) -> trialRow(tf, "C", id, reading(p), t, d)), Kg14GainRefit::maxRate);
            unstable |= s.unstable();
            fresh.addAll(s.result());
        }
        boolean freshOk = !unstable && fresh.stream().allMatch(TrialOut::ok);
        int seedsOk = 0;
        for (TrialOut t : fresh) {
            if (t.t2() == null) continue;
            T2 x = t.t2();
            boolean seedOk = x.t1() && x.t2a() && x.b() && x.c() && x.d();
            if (seedOk) seedsOk++;
            Object[] row = new Object[24];
            row[0] = id;
            row[1] = fam.label;
            row[2] = p.f();
            row[3] = p.a();
            row[4] = p.b();
            row[5] = "t1";
            row[6] = t.seed();
            row[7] = seedOk;
            row[8] = "T1=" + Kg14ScaleStudy.bit(x.t1()) + " T2a=" + Kg14ScaleStudy.bit(x.t2a()) + " T2b=" + Kg14ScaleStudy.bit(x.b()) + " T2c=" + Kg14ScaleStudy.bit(x.c())
                     + " T2d=" + Kg14ScaleStudy.bit(x.d()) + " R-T4=" + Kg14ScaleStudy.f(x.minC6D()) + " R-T3=" + Kg14ScaleStudy.f(x.slope());
            for (int q = 0; q < 15; q++) row[9 + q] = x.v15()[q];
            tsv.row(row);
        }
        freshOk &= seedsOk == 5;
        String freshDetail = "trials " + fresh.size() + " S " + count(fresh, x -> x.sc().s()) + " A " + count(fresh, x -> x.sc().a()) + " P " + count(fresh, x -> x.sc().p()) + " X "
                             + count(fresh, x -> x.t2() != null && x.sc().x()) + "/5 seeds T1-T2d " + seedsOk + "/5 unstable " + unstable + " kinds " + kinds(fresh);
        // all 205 lists
        boolean listsUnstable = false;
        List<TrialOut> lists = new ArrayList<>();
        for (int seed : plan.listSeeds()) {
            Stepped<List<TrialOut>> s = stepRule(dt -> runTrials(gains, dt, 5, new int[] {seed}, plan.allLists() ? allLists(5) : prefixLists(), (t, d) -> trialRow(tf, "C", id, reading(p), t, d)), Kg14GainRefit::maxRate);
            listsUnstable |= s.unstable();
            lists.addAll(s.result());
        }
        boolean listsOk = !listsUnstable && lists.size() == plan.listSeeds().length * (plan.allLists() ? 205 : 4) && lists.stream().allMatch(x -> x.sc().s() && x.sc().a());
        String listsDetail = "trials " + lists.size() + " S " + count(lists, x -> x.sc().s()) + " A " + count(lists, x -> x.sc().a()) + " P " + count(lists, x -> x.sc().p()) + " unstable "
                             + listsUnstable + " kinds " + kinds(lists);
        // the B1 set at 2^-9
        double halfStep = Math.scalb(DT, -1);
        List<TrialOut> again = b1Trials(gains, halfStep, (t, d) -> trialRow(tf, "C", id, reading(p), t, d));
        Map<String, Integer> recorded = new HashMap<>();
        double b1dt = Double.parseDouble(b1Row.get("dt"));
        for (Map<String, String> r : b1Rows) {
            if (r.get("point").equals(id) && Double.parseDouble(r.get("dt")) == b1dt) recorded.put(r.get("n") + "/" + r.get("seed") + "/" + r.get("list"), Integer.parseInt(r.get("pick")));
        }
        int same = 0, missing = 0;
        for (TrialOut t : again) {
            Integer was = recorded.get(t.n() + "/" + t.seed() + "/" + Kg14ScaleStudy.join(t.list()));
            if (was == null) missing++;
            else if (was == t.r().pick()) same++;
        }
        boolean dtOk = missing == 0 && same == 40 && maxRate(again) < RATE_LIMIT;
        String dtDetail = "picks unchanged " + same + "/40, recorded " + (40 - missing) + "/40 at dt " + b1dt + (b1dt == halfStep ? " (vacuous: B1 already ran at 2^-9)" : "") + " largest rate*dt "
                          + Kg14ScaleStudy.f(maxRate(again));
        for (String[] item : new String[][] {{"gains", "1", detail(gains)}, {"fresh", Kg14ScaleStudy.bit(freshOk), freshDetail}, {"lists", Kg14ScaleStudy.bit(listsOk), listsDetail},
                                             {"dt29", Kg14ScaleStudy.bit(dtOk), dtDetail}}) {
            Object[] row = new Object[24];
            Arrays.fill(row, "NA");
            row[0] = id;
            row[1] = fam.label;
            row[2] = p.f();
            row[3] = p.a();
            row[4] = p.b();
            row[5] = item[0];
            row[7] = item[1];
            row[8] = item[2];
            tsv.row(row);
        }
        return new CPoint(p, fam, freshOk, listsOk, dtOk, "fresh [" + freshDetail + "]; lists [" + listsDetail + "]; dt [" + dtDetail + "]");
    }

    /**
     * Stage C: at most one point per family (the family's B2 passer with the most passing grid neighbours), each checked
     * on fresh draws, on every ordered list at 205 chunks and at 2^-9. Writes stage-c.tsv: a row per check and a row per
     * fresh seed with the fifteen T1 values, for the probe's C3.
     */
    static Gate stageC(Path dir) { return stageC(dir, PROTOCOL); }

    static Gate stageC(Path dir, CPlan plan) {
        Gate gate = new Gate("C");
        long t0 = System.nanoTime();
        Map<Integer, AInfo> info = stageAInfo(dir);
        Map<Integer, Integer> b2 = stageB2Passed(dir);
        Set<Integer> passers = new LinkedHashSet<>();
        for (var e : b2.entrySet()) if (e.getValue() == B2_SIZES.length) passers.add(e.getKey());
        List<Cand> cands = candidates(passers, info);
        List<Cand> picked = new ArrayList<>();
        for (Family f : Family.values()) {
            Cand c = stageCPoint(cands.stream().filter(x -> x.family() == f).toList(), passers, id -> neighbours(grid().get(id)));
            if (c != null) picked.add(c);
        }
        Tsv tsv = new Tsv(dir.resolve(STAGE_C), C_COLUMNS);
        Kg14ScaleStudy.RunFile tf = trialsFile(dir, "C");
        List<Map<String, String>> b1Rows = Kg14ScaleStudy.readTsv(dir.resolve(TRIALS)).stream().filter(r -> r.get("run").equals("B1")).toList();
        Map<Integer, Map<String, String>> b1ByPoint = new HashMap<>();
        for (Map<String, String> r : Kg14ScaleStudy.readTsv(dir.resolve(STAGE_B1))) b1ByPoint.putIfAbsent(Integer.parseInt(r.get("point")), r);
        List<CPoint> results = pmap(picked, c -> stageCRun(plan, grid().get(c.id()), c.family(), tsv, tf, b1Rows, b1ByPoint.get(c.id())));
        for (CPoint r : results) {
            gate.info.add("C point " + r.p().id() + " (" + r.family().label + ", F " + r.p().f() + ", a " + r.p().a() + ", b " + r.p().b() + "): fresh draws " + pass(r.fresh()) + ", all 205 lists "
                          + pass(r.lists()) + ", 2^-9 " + pass(r.dt()) + "; " + r.detail());
            gate.steps += (5L * 4 * plan.sizes().length + plan.listSeeds().length * (plan.allLists() ? 205L : 4) + 40) * Kg14Protocol.steps(DT);
        }
        gate.info.add("C points run " + results.size() + " of " + Family.values().length + " families, from " + passers.size() + " B2 passers");
        gate.seconds = (System.nanoTime() - t0) / 1e9;
        Kg14ScaleStudy.section(dir.resolve(SUMMARY), "C", gate.lines());
        return gate;
    }

    // ------------------------------------------------------------------------------------------ results and summary

    private static boolean exists(Path dir, String name) { return Files.exists(dir.resolve(name)); }

    /** The probe's C3 verdicts, from probe-check.txt lines {@code C3 <what> PASS|FAIL|TIMEOUT ...}. */
    static Map<String, C3> probeStatus(Path dir) {
        Map<String, C3> out = new HashMap<>();
        for (String l : Kg14ScaleStudy.readLines(dir.resolve(PROBE))) {
            String[] w = l.split("\\s+");
            if (w.length >= 3 && w[0].equals("C3")) {
                try {
                    out.put(w[1], C3.valueOf(w[2]));
                } catch (IllegalArgumentException ignored) {
                    // a line of another shape
                }
            }
        }
        return out;
    }

    /** What the outcome rule reads, from the files in dir. */
    static Results readResults(Path dir) {
        List<String> controls = Kg14ScaleStudy.readLines(dir.resolve(CONTROLS));
        boolean d0 = Kg14ScaleStudy.readLines(dir.resolve(STATIC)).contains("D0 GATE PASS");
        java.util.function.Predicate<String> res = n -> controls.contains("R0 RESULT " + n + " PASS");
        Map<String, C3> probe = probeStatus(dir);
        int a = exists(dir, STAGE_A) ? stageAPassers(dir).size() : -1;
        int meet = -1, b1 = -1, ran = -1, b2 = -1;
        if (exists(dir, STAGE_B1)) {
            Map<Integer, boolean[]> v = stageB1Verdicts(dir);
            meet = (int) v.values().stream().filter(x -> x[0]).count();
            b1 = (int) v.values().stream().filter(x -> x[1]).count();
        }
        if (exists(dir, STAGE_B2)) {
            Map<Integer, Integer> p = stageB2Passed(dir);
            ran = p.size();
            b2 = (int) p.values().stream().filter(x -> x == B2_SIZES.length).count();
        }
        List<StageCPoint> c = null;
        if (exists(dir, STAGE_C)) {
            Map<Integer, boolean[]> checks = new LinkedHashMap<>();
            for (Map<String, String> r : Kg14ScaleStudy.readTsv(dir.resolve(STAGE_C))) {
                int idx = switch (r.get("item")) { case "fresh" -> 0; case "lists" -> 1; case "dt29" -> 2; default -> -1; };
                if (idx >= 0) checks.computeIfAbsent(Integer.parseInt(r.get("point")), k -> new boolean[3])[idx] = r.get("ok").equals("1");
            }
            c = new ArrayList<>();
            for (var e : checks.entrySet()) c.add(new StageCPoint(e.getKey(), e.getValue()[0], e.getValue()[1], e.getValue()[2], probe.getOrDefault("point-" + e.getKey(), C3.NOT_RUN)));
        }
        return new Results(d0, res.test("C1"), res.test("C1b"), res.test("C1c"), res.test("C2"), a, worst(C3_CONTROLS, probe), meet, b1, ran, b2, c);
    }

    private static String famLabel(Family f) { return f == null ? "none" : f.label; }

    /** Counts by family and by F of a set of point ids, for the standing labels. */
    private static String countsBy(Collection<Integer> ids, Map<Integer, AInfo> info) {
        Map<String, Integer> fam = new TreeMap<>();
        int low = 0;
        for (int id : ids) {
            fam.merge(famLabel(info.get(id) == null ? null : info.get(id).family()), 1, Integer::sum);
            if (grid().get(id).f() < F_FLAG) low++;
        }
        return ids.size() + " " + fam + ", " + low + " with F < " + F_FLAG;
    }

    /** The outcome, the standing labels with their counts, and the units used, written to summary.txt. */
    static List<String> summary(Path dir) {
        List<String> out = new ArrayList<>();
        if (!exists(dir, CONTROLS)) {
            out.add("OUTCOME PENDING: the controls have not run");
        } else {
            Results r = readResults(dir);
            Outcome o = outcome(r);
            out.add("OUTCOME " + o + " " + describe(o));
            out.add("LABEL stages: A passers " + r.stageAPassers() + ", meet selection " + r.meetSelection() + ", B1 passers " + r.b1Passers() + ", B2 ran " + r.b2Ran() + ", B2 passers "
                    + r.b2Passers() + ", C3 at the controls " + r.c3Controls() + ", Stage C " + (r.stageC() == null ? "not run" : r.stageC().size() + " points"));
            Map<Integer, AInfo> info = exists(dir, STAGE_A) ? stageAInfo(dir) : Map.of();
            if (exists(dir, STAGE_A)) out.add("LABEL stage A passers by family: " + countsBy(stageAPassers(dir), info));
            if (exists(dir, STAGE_B1)) {
                Map<Integer, boolean[]> v = stageB1Verdicts(dir);
                out.add("LABEL B1 points run: " + v.size() + ", meet selection by family: " + countsBy(v.entrySet().stream().filter(e -> e.getValue()[0]).map(Map.Entry::getKey).toList(), info));
                out.add("LABEL B1 passers by family: " + countsBy(v.entrySet().stream().filter(e -> e.getValue()[1]).map(Map.Entry::getKey).toList(), info));
                if (exists(dir, STAGE_A) && stageAPassers(dir).size() > B1_CAP) out.add("LABEL the B1 cap triggered: B1 and later hold for the subset of " + B1_CAP + " Stage A passers");
            }
            if (exists(dir, STAGE_B2)) {
                Map<Integer, Integer> p = stageB2Passed(dir);
                out.add("LABEL B2 passers by family: " + countsBy(p.entrySet().stream().filter(e -> e.getValue() == B2_SIZES.length).map(Map.Entry::getKey).toList(), info));
                if (exists(dir, STAGE_B1) && stageB1Verdicts(dir).values().stream().filter(x -> x[1]).count() > 44) out.add("LABEL the B2 cap triggered: Stage C ran on cell representatives only");
            }
            out.addAll(unstableLabels(dir, info));
            if (r.stageC() != null) {
                for (StageCPoint s : r.stageC()) {
                    Point p = grid().get(s.id());
                    Family fam = info.get(s.id()) == null ? null : info.get(s.id()).family();
                    out.add("LABEL C point " + s.id() + " " + famLabel(fam) + " " + detail(p.gains()) + " fresh " + s.fresh() + " lists " + s.lists() + " 2^-9 " + s.dt() + " C3 " + s.c3()
                            + "; reading " + readingLabel(dir, p, s) + "; b " + p.b() + " against CF " + CG87_CF + " (R-T5)");
                }
            }
            if (o == Outcome.O1 || o == Outcome.O2 || o == Outcome.O2V || o == Outcome.O3) out.add("LABEL " + CONDITION);
        }
        Kg14ScaleStudy.section(dir.resolve(SUMMARY), "OUTCOME", out.stream().filter(l -> l.startsWith("OUTCOME")).map(l -> l.substring(8)).toList());
        Kg14ScaleStudy.section(dir.resolve(SUMMARY), "LABEL", out.stream().filter(l -> l.startsWith("LABEL")).map(l -> l.substring(6)).toList());
        return out;
    }

    private static String describe(Outcome o) {
        return switch (o) {
            case O0 -> "(harness or control failure)";
            case O1 -> "(fit at every printed size, confirmed)";
            case O2 -> "(fit at every printed size in sample only)";
            case O2V -> "(fit at every printed size on the kit, vehicle-dependent)";
            case O3 -> "(fit at 64 and 205 chunks only)";
            case O4A -> "(nothing meets selection)";
            case O4B -> "(selection met, trajectory not)";
            case PENDING -> "(a stage or a probe check has not been read)";
        };
    }

    private static String readingLabel(Path dir, Point p, StageCPoint s) {
        if (p.kind() == Kind.H_ONLY) return "both";
        Point t = twin(p);
        return "out1 only, out0 not confirmed (twin " + t.id() + " is not a Stage C point)";
    }

    private static List<String> unstableLabels(Path dir, Map<Integer, AInfo> info) {
        Map<String, Integer> counts = new TreeMap<>();
        for (String[] f : new String[][] {{STAGE_A, "A"}, {STAGE_B1, "B1"}, {STAGE_B2, "B2"}}) {
            if (!exists(dir, f[0])) continue;
            Set<String> seen = new HashSet<>();
            for (Map<String, String> r : Kg14ScaleStudy.readTsv(dir.resolve(f[0]))) {
                if (!r.get("unstable").equals("1")) continue;
                int id = Integer.parseInt(r.get("point"));
                if (!seen.add(id + "/" + r.getOrDefault("size", ""))) continue;
                Point p = grid().get(id);
                counts.merge("stage " + f[1] + " " + famLabel(info.get(id) == null ? null : info.get(id).family()) + " F " + p.f(), 1, Integer::sum);
            }
        }
        return counts.isEmpty() ? List.of("LABEL FAIL-unstable: none") : List.of("LABEL FAIL-unstable by stage, family and F: " + counts);
    }
}
