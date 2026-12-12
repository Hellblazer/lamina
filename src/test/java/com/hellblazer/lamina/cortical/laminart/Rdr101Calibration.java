// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartC2bRedraw.El;
import com.hellblazer.lamina.cortical.laminart.LaminartC2bRedraw.Geo;
import com.hellblazer.lamina.cortical.laminart.LaminartCapability.Scene;
import com.hellblazer.lamina.cortical.laminart.LaminartCapability.Setting;
import com.hellblazer.lamina.cortical.laminart.LaminartCapability.Snap;
import com.hellblazer.lamina.cortical.laminart.LaminartCapabilityKit.Kit;
import com.hellblazer.lamina.cortical.laminart.LaminartCapabilityKit.KitRun;
import com.hellblazer.lamina.cortical.laminart.Rdr101Spectrum.Estimate;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Supplier;

import static com.hellblazer.lamina.cortical.laminart.KitSequentialRun.fmt;
import static com.hellblazer.lamina.cortical.laminart.KitSequentialRun.parse;

/**
 * RDR-101 Phase 2 harness (lamina-82r.10): one A_m point, one verification, or the K = 2 reference, for a setting. The design
 * of record is the RDR's "Calibration of the loop" and Phase 2; this class measures and records, and its pure functions
 * ({@link #check}, {@link #agree}, {@link #next}) apply the declared target and the declared A_m search to what was recorded.
 * Nothing here reads a capability bar and nothing here changes a declared number.
 *
 * <p>Scenes ({@link Config#DEFAULT}). The line scene is the C2a lattice, 12 x 52, one horizontal line of strength 0.2 on rows 5
 * and 6 in columns 8 to 43, the 8-column margin of C2a's own line scenes ({@code LaminartCapability.lineScene}), no gap. The blank scene is the C1 lattice, 12 x 36, no input. A line at another angle
 * ({@link #lineAt}) is the 30-degree diagnostic. Every scene is settled by the kit's {@link LaminartCapabilityKit#drive}: largest
 * per-step |dz|/dt at most 1e-5, cap t 2500, dt 0.1.
 *
 * <p>Eigenvalues. {@link Rdr101Spectrum#leading}, the linearized power iteration, over a {@link KitRateField} on the settled state: seed 101001 for a
 * point and the reference, 101002 for a verification; the finite difference's perturbation {@link #EPS} (the line also at {@link #EPS_CHECK}, recorded
 * beside it as a reading of the method's own consistency, not gated); the whole circuit, or V2 alone with V1 held ({@code v2only}). A scene that
 * did not settle is recorded undecided.
 *
 * <p>Settled. A scene or start is settled when its end state is a stable equilibrium ({@link #judge}): the drive reached its stop rule (the FP32
 * fixed point on the line scene, rate 1e-5 on the others), the rate of every integrated variable at the end state is at most {@link #RESIDUAL_TOL}
 * (one probe step, so a rate below the state's rounding step still shows), and the leading eigenvalue at the end state is decided and negative. The
 * stop rule alone declared FP32 stagnation points settled, saddles included: an unstable mode of +0.002 freezes within 5e-5 of its equilibrium
 * because its increment is below half a rounding step. A start whose end state is unstable, unresolved or still moving is reported as that.
 *
 * <p>Start family. Five starts, each settled on the blank scene and on the line scene: m, z and s of V1 and V2 all at 0.4, 0.67 and
 * 0.9, and two speckle starts, which are {@link LaminartCapabilityKit#startKit}'s (C1's stream, seed 1, type 0), indices 0 and 1 for a
 * point and 2 and 3 for a verification. The speckle draws are C1's, laid on the scene's own lattice (on the blank scene
 * they are exactly C1's). Unlike C1's own start run the circuit is driven to the declared cap at rate 1e-5, and the end state is
 * recorded: whether it settled, whether it diverged, t, the largest z of each area, and on the line scene the largest
 * |z - z_rest| over both areas (z_rest is the state settled from rest on the line scene).
 *
 * <p>The output file is one header line, one line per result in a fixed order, and a closing DONE. Each line is appended as it
 * finishes and a restart skips the results already in the file; a file whose header names another setting, mode, seed or
 * configuration is refused, as is one whose lines are not the plan's first lines in order. Every value is {@code %.9g}.
 *
 * <p>Run: {@code Rdr101Calibration run SETTING MODE OUTFILE [THREADS]}, {@code check K12FILE K2FILE}, or
 * {@code next AM:RESULT ...} (RESULT is pass, miss or verify-miss; the A_m search's next point from what was tested).
 */
final class Rdr101Calibration {

    private Rdr101Calibration() {}

    static final long SEED_POINT = 101001, SEED_VERIFY = 101002;
    /** Eq 13's Gamma of the setting (not C1's 0.2 THRESH). */
    static final double GAMMA = 0.2582;
    /** The line scene's settled z must be within this of the state settled from rest. */
    static final double LINE_TOL = 1e-3;
    /** The finite difference's perturbation of every eigenvalue ({@link Rdr101Spectrum.Config#eps}); EPS_CHECK is the line's second reading, recorded beside it and not gated. */
    static final double EPS = 2e-2, EPS_CHECK = 1e-2;
    /** The largest rate of any integrated variable, per time unit, at a settled end state. */
    static final double RESIDUAL_TOL = 1e-4; // engineering: ten times the kit's rate stop (LaminartCapabilityKit.RATE_TOL 1e-5), over every integrated variable: the blank scene stops at 9.98e-6, which a tolerance of 1e-5 clears by 0.2% only
    /** The blank sanity check agrees to this share of the reference. */
    static final double AGREE = 0.1;
    static final double STRENGTH = .2;
    /** The uniform starts' level of m, z and s. */
    static final double[] LEVELS = {.4, .67, .9};
    static final double AM_MIN = 2.5, AM_MAX = 10, AM_STEP = .25;
    static final long START_SEED = 1;
    /** The line scene is settled to the FP32 fixed point: no state value changes by more than FIXED_TOL over FIXED_WINDOW consecutive steps (lamina-82r.21, owner-approved 2026-12-11). */
    static final double FIXED_TOL = 1e-7;
    static final int FIXED_WINDOW = 100;
    /** The line scene's cap, t = 5000 (the cap of the other scenes is {@link Config#capT}). */
    static final double LINE_CAP_T = 5000;

    enum Mode {
        POINT(SEED_POINT), VERIFY(SEED_VERIFY), REFERENCE(SEED_POINT);

        final long seed;

        Mode(long seed) { this.seed = seed; }

        String text() { return name().toLowerCase(Locale.ROOT); }

        static Mode of(String s) {
            for (var m : values()) if (m.text().equals(s)) return m;
            throw new IllegalArgumentException("mode: " + s + " (point, verify or reference)");
        }
    }

    /** The sizes and caps of a run; {@link #DEFAULT} is the RDR's, a test passes small ones. */
    record Config(int lineRows, int lineCols, int lineRow, int lineMargin, int blankRows, int blankCols, double capT, double lineCapT, int rounds, double tMax,
                  Geo iso) {
        static final Config DEFAULT = new Config(LaminartCapability.LINE_ROWS, LaminartCapability.LINE_COLS, LaminartCapability.LINE_ROW, 8,
                                                 LaminartCapability.C1_ROWS, LaminartCapability.C1_COLS, 2500, LINE_CAP_T, 40, 100, LaminartC2bRedraw.DOUBLED);

        String text() {
            return String.format(Locale.ROOT, "line=%dx%d@%d/%d,blank=%dx%d,cap=%s,lineCap=%s,lineStop=fixed%s/%d,settled=stable(residual<=%s;mu<0),eig=linearized(eps=%s;check=%s),rounds=%d,tMax=%s,iso=%s",
                                 lineRows, lineCols, lineRow, lineMargin, blankRows, blankCols, capT, lineCapT, FIXED_TOL, FIXED_WINDOW, RESIDUAL_TOL, EPS, EPS_CHECK, rounds, tMax,
                                 iso.name().replace(' ', '_'));
        }
    }

    // ------------------------------------------------------------------ scenes

    static Scene.Raster blankScene(Config c) { return Scene.Raster.blank(c.blankRows(), c.blankCols()); }

    /** The target scene: one horizontal line of strength 0.2 on rows {@code lineRow} and the next, columns margin to cols - margin - 1. */
    static Scene.Raster lineScene(Config c) { return lineAt(c, 0); }

    /**
     * A line of thickness 2 through the centre of the line scene's row pair and the middle column, at {@code deg} degrees from
     * horizontal (positive toward larger row), strength 0.2 scaled by the pixel's coverage (8 x 8 subsamples), across the lattice.
     * At 0 it is the horizontal line scene itself, cut by the margin.
     */
    static Scene.Raster lineAt(Config c, double deg) {
        double[] im = new double[c.lineRows() * c.lineCols()];
        if (deg == 0) {
            for (int r = c.lineRow(); r <= c.lineRow() + 1; r++) {
                for (int col = c.lineMargin(); col < c.lineCols() - c.lineMargin(); col++) im[r * c.lineCols() + col] = STRENGTH;
            }
            return new Scene.Raster(c.lineRows(), c.lineCols(), im);
        }
        double cy = c.lineRow() + 1.0, cx = c.lineCols() / 2.0, th = Math.toRadians(deg), ct = Math.cos(th), sn = Math.sin(th);
        int ss = 8;
        for (int r = 0; r < c.lineRows(); r++) {
            for (int col = 0; col < c.lineCols(); col++) {
                int in = 0;
                for (int a = 0; a < ss; a++) {
                    for (int b = 0; b < ss; b++) {
                        double dy = r + (a + .5) / ss - cy, dx = col + (b + .5) / ss - cx;
                        if (Math.abs(-dx * sn + dy * ct) <= 1) in++;
                    }
                }
                im[r * c.lineCols() + col] = STRENGTH * in / (ss * ss);
            }
        }
        return new Scene.Raster(c.lineRows(), c.lineCols(), im);
    }

    // ------------------------------------------------------------------ the start family

    /** A start: uniform at {@code level} (idx -1), or the speckle start of C1's stream at {@code idx}. */
    record Start(String id, double level, int idx) {
        boolean uniform() { return idx < 0; }
    }

    static Start uniform(double level) { return new Start("u" + level, level, -1); }

    static Start speckle(int idx) { return new Start("s" + idx, Double.NaN, idx); }

    /** The family of a mode: three uniform starts and two speckle starts (0 and 1 for a point, 2 and 3 for a verification); the reference runs all four. */
    static List<Start> family(Mode mode) {
        var out = new ArrayList<Start>();
        for (double l : LEVELS) out.add(uniform(l));
        switch (mode) {
            case POINT -> {
                out.add(speckle(0));
                out.add(speckle(1));
            }
            case VERIFY -> {
                out.add(speckle(2));
                out.add(speckle(3));
            }
            case REFERENCE -> {
                for (int i = 0; i < 4; i++) out.add(speckle(i));
            }
        }
        return out;
    }

    /** The kit on {@code scene} holding the start's state, not yet driven. */
    static Kit startKit(Setting st, Scene.Raster scene, Start s) {
        if (!s.uniform()) return LaminartCapabilityKit.startKit(st, scene, 0, START_SEED, s.idx());
        var kit = new Kit(st, scene, 0, 0, 0);
        double[] v = new double[kit.nk];
        Arrays.fill(v, s.level());
        kit.put(false, v, v, v);
        kit.put(true, v, v, v);
        return kit;
    }

    // ------------------------------------------------------------------ the target check (pure)

    /**
     * One start settled on one scene. {@code scene} is "blank" or "line"; {@code maxDev} is NaN on the blank scene. {@code settled}
     * is true when the drive reached rate 1e-5 by the cap (on the line scene also that the rest state it is compared with did).
     */
    record StartResult(String start, String scene, boolean settled, boolean diverged, double t, double maxZ1, double maxZ2, double maxDev) {
        double maxZ() { return Math.max(maxZ1, maxZ2); }
    }

    /** Part 2 for one start on one scene: settled by the cap, not diverged, and the blank's every z at or below Gamma, or the line's within 1e-3 of rest. */
    static boolean meets(StartResult r) {
        if (!r.settled() || r.diverged()) return false;
        return r.scene().equals("blank") ? r.maxZ() <= GAMMA : r.maxDev() <= LINE_TOL; // NaN is a miss
    }

    /**
     * The verdict of the declared target.
     *
     * @param part1        the line eigenvalue ({@link Rdr101Spectrum#meetsPart1})
     * @param part2Dropped K = 2 missed every start of this family, so part 2 is not applied
     * @param dropped      K = 2's result of each start on each scene it missed, the end states the drop is recorded with
     * @param missed       the K = 12 starts that missed on a scene kept in the target
     * @param part2        every kept start met (true when none was kept, with {@code part2Dropped})
     * @param meets        part 1 and part 2
     */
    record Outcome(boolean part1, boolean part2Dropped, List<StartResult> dropped, List<String> missed, boolean part2, boolean meets) {}

    /**
     * Target part 1 and part 2 (Calibration, "Target"). {@code k12} holds the K = 12 results of the family under test, both scenes of
     * each start; {@code k2} the K = 2 reference's, which must hold every start of {@code k12} on both scenes (a start it lacks is
     * an error, not a pass). A start K = 2 misses on a scene is dropped from the target on that scene alone; when that is every start on both scenes, part 2 is
     * dropped. The blank sanity check is separate ({@link #agree}); the line value at the check eps is a reading and enters no verdict.
     */
    static Outcome check(Estimate mu12, Estimate mu2, List<StartResult> k12, List<StartResult> k2) {
        boolean part1 = Rdr101Spectrum.meetsPart1(mu12, mu2);
        Set<String> ids = new LinkedHashSet<>();
        for (var r : k12) ids.add(r.start());
        if (ids.isEmpty()) throw new IllegalArgumentException("no K = 12 start results");
        for (String id : ids) {
            for (String scene : List.of("blank", "line")) {
                if (find(k12, id, scene) == null) throw new IllegalArgumentException("K = 12 has no result for start " + id + " on the " + scene + " scene");
                if (find(k2, id, scene) == null) throw new IllegalArgumentException("K = 2 has no result for start " + id + " on the " + scene + " scene");
            }
        }
        var dropped = new ArrayList<StartResult>();
        var missed = new ArrayList<String>();
        int kept = 0;
        for (String id : ids) {
            for (String scene : List.of("blank", "line")) {
                if (!meets(find(k2, id, scene))) { // K = 2 missed this start on this scene only: this scene is dropped, the start's other scene stays
                    dropped.add(find(k2, id, scene));
                    continue;
                }
                kept++;
                if (!meets(find(k12, id, scene)) && !missed.contains(id)) missed.add(id);
            }
        }
        boolean part2Dropped = kept == 0;
        boolean part2 = part2Dropped || missed.isEmpty();
        return new Outcome(part1, part2Dropped, List.copyOf(dropped), List.copyOf(missed), part2, part1 && part2);
    }

    private static StartResult find(List<StartResult> rs, String id, String scene) {
        for (var r : rs) if (r.start().equals(id) && r.scene().equals(scene)) return r;
        return null;
    }

    /**
     * Two estimates agree to 10% of the reference {@code b} (the blank sanity check mu12 = mu2).
     * Both must be decided.
     */
    static boolean agree(Estimate a, Estimate b) {
        if (!a.decided() || !b.decided()) return false;
        return Math.abs(a.reMu() - b.reMu()) <= AGREE * Math.abs(b.reMu());
    }

    // ------------------------------------------------------------------ the A_m search (pure)

    /** One A_m tested: {@code meets} both parts, and {@code verified} when it did and the verification passed (false when not run). */
    record Tested(double am, boolean meets, boolean verified) {
        boolean pass() { return meets && verified; }
    }

    enum Kind { TEST, PASS, FAIL }

    /** TEST: run {@code am} next. PASS: the calibration is {@code am}. FAIL: no A_m in [2.5, 10] passes; Phase 4 runs with {@code am} = 10. */
    record Decision(Kind kind, double am) {}

    private static int idx(double am) { return (int) Math.round((am - 0) / AM_STEP); }

    private static double grid(int i) { return i * AM_STEP; }

    /**
     * The declared search over what has been tested so far, in the order it was tested. Test 2.5, which is A_m if it passes (meets and
     * verified). If it does not, test 10; if that does not pass either, the calibration fails and Phase 4 runs with 10. If it does,
     * bisect on the 0.25 grid between the highest value known to miss and the lowest known to pass, one point at a time: the middle
     * of the two (the lower middle when the count of steps between them is odd), a pass moving the upper end down and a miss the
     * lower end up, until they are one step apart; the pass is A_m. No value below a recorded miss is looked for, so a target that is
     * not monotone can give a verified pass that is not the smallest on the grid, which is accepted. An out-of-order history throws.
     */
    static Decision next(List<Tested> history) {
        int n = history.size();
        if (n == 0) return new Decision(Kind.TEST, AM_MIN);
        expect(history.get(0), AM_MIN, 0);
        if (history.get(0).pass()) return done(n, 1, AM_MIN);
        if (n == 1) return new Decision(Kind.TEST, AM_MAX);
        expect(history.get(1), AM_MAX, 1);
        if (!history.get(1).pass()) return done(n, 2, Double.NaN);
        int lo = idx(AM_MIN), hi = idx(AM_MAX);
        for (int i = 2; i < n; i++) {
            if (hi - lo <= 1) throw new IllegalArgumentException("the search ended at " + grid(hi) + " before test " + i);
            int mid = (lo + hi) / 2;
            expect(history.get(i), grid(mid), i);
            if (history.get(i).pass()) hi = mid;
            else lo = mid;
        }
        return hi - lo <= 1 ? new Decision(Kind.PASS, grid(hi)) : new Decision(Kind.TEST, grid((lo + hi) / 2));
    }

    private static Decision done(int tested, int expected, double am) {
        if (tested != expected) throw new IllegalArgumentException("the search ended after " + expected + " tests, " + tested + " given");
        return Double.isNaN(am) ? new Decision(Kind.FAIL, AM_MAX) : new Decision(Kind.PASS, am);
    }

    private static void expect(Tested t, double am, int i) {
        if (Math.abs(t.am() - am) > 1e-9) throw new IllegalArgumentException("test " + i + " should be A_m " + am + ", not " + t.am());
        if (!t.meets() && t.verified()) throw new IllegalArgumentException("A_m " + t.am() + " is verified without meeting the target");
    }

    /** The search run to its end against {@code probe}, which does the point and, when it meets, the verification; the tested points in order. */
    static List<Tested> search(java.util.function.DoubleFunction<Tested> probe) {
        var tested = new ArrayList<Tested>();
        while (next(tested).kind() == Kind.TEST) tested.add(probe.apply(next(tested).am()));
        return tested;
    }

    // ------------------------------------------------------------------ the runs

    /** One result: the first words of its line, what computes the rest, and the bytes of the circuits the task holds at once ({@link Rdr101Budget}). */
    record Task(String key, Callable<String> body, long bytes) {
        boolean isolated() { return key.startsWith("ISO "); }
    }

    /** The settled states a run shares, computed once each. */
    private static final class Ctx {
        final Setting st;
        final Config cfg;
        final Mode mode;
        private final Map<String, CompletableFuture<Object>> cache = new ConcurrentHashMap<>();

        Ctx(Setting st, Config cfg, Mode mode) {
            this.st = st;
            this.cfg = cfg;
            this.mode = mode;
        }

        @SuppressWarnings("unchecked")
        <T> T memo(String key, Supplier<T> f) {
            var fresh = new CompletableFuture<Object>();
            var prior = cache.putIfAbsent(key, fresh);
            if (prior != null) return (T) prior.join();
            try {
                T v = f.get();
                fresh.complete(v);
                return v;
            } catch (RuntimeException | Error e) {
                fresh.completeExceptionally(e);
                throw e;
            }
        }

        /** The circuits of one scene's lattice, in bytes. */
        long circuit(String scene) {
            var r = raster(scene);
            return Rdr101Budget.retained(r.rows() * r.cols(), st.orientations());
        }

        /** The largest circuit of the first phase. */
        long largest() { return Math.max(circuit("line"), circuit("blank")); }

        long isoCircuit() { return Rdr101Budget.retained(cfg.iso().rows() * cfg.iso().cols(), st.orientations()); }

        /** The settled states the run keeps for every task that needs them: the line scene's, and each other scene an eigenvalue is taken on. */
        long cached() {
            var scenes = new LinkedHashSet<String>(List.of("line"));
            for (var e : eigenvalues(mode)) scenes.add(e.scene());
            long b = 0;
            for (String sc : scenes) b += circuit(sc);
            return b;
        }

        /** Lets go of the settled states, when the tasks that read them are done. */
        void dropCache() { cache.clear(); }

        Scene.Raster raster(String scene) {
            return switch (scene) {
                case "blank" -> blankScene(cfg);
                case "line" -> lineScene(cfg);
                case "line30" -> lineAt(cfg, 30);
                default -> throw new IllegalArgumentException(scene);
            };
        }

        /** The scene settled from rest, and judged. */
        Settled settled(String scene) {
            return memo("settled " + scene, () -> settle(st, raster(scene), Rdr101Budget.construct(() -> new Kit(st, raster(scene), 0, 0, 0)), scene, cfg, mode.seed));
        }
    }

    /** The drive of a scene to its stop rule: the line scene to the FP32 fixed point ({@link #driveToFixedPoint}), every other scene by the kit's rate rule. */
    static KitRun drive(Kit kit, String scene, Config cfg) {
        return scene.equals("line") ? driveToFixedPoint(kit, cfg.lineCapT()) : LaminartCapabilityKit.drive(kit, cfg.capT(), LaminartCapabilityKit.RATE_TOL, null);
    }

    /** Why a drive's end state is or is not settled. */
    enum Why { STABLE, UNSTABLE, UNRESOLVED, MOVING, CAP, DIVERGED }

    /**
     * What {@link #judge} found: {@code residual} the largest rate of any integrated variable at the end state (NaN when not measured),
     * {@code mu} the leading eigenvalue there (NaN when not measured), {@code est} the estimate it came from (null when not measured).
     */
    record Verdict(Why kind, double residual, double mu, Estimate est) {
        boolean settled() { return kind == Why.STABLE; }

        String text() { return kind.name().toLowerCase(Locale.ROOT); }
    }

    /** A drive, and the verdict on its end state. */
    record Settled(KitRun run, Verdict verdict) {
        Kit kit() { return run.kit(); }

        boolean settled() { return verdict.settled(); }
    }

    /**
     * The settle of a scene: the drive, then the verdict on its end state. Settled means a stable equilibrium: the drive reached its stop rule,
     * the rate of every integrated variable at the end state is at most {@link #RESIDUAL_TOL}, and the linearized leading eigenvalue
     * there ({@link Rdr101Spectrum}, whole circuit, {@link #EPS}) is decided and negative. A drive that hit the cap, or diverged, is not
     * measured; a state still moving, unstable (mu >= 0) or whose eigenvalue is not resolved is not settled and is said so.
     */
    static Settled settle(Setting st, Scene.Raster raster, Kit kit, String scene, Config cfg, long seed) {
        return judge(st, raster, drive(kit, scene, cfg), cfg, seed);
    }

    static Settled judge(Setting st, Scene.Raster raster, KitRun run, Config cfg, long seed) {
        if (run.diverged()) return new Settled(run, new Verdict(Why.DIVERGED, Double.NaN, Double.NaN, null));
        if (!run.converged()) return new Settled(run, new Verdict(Why.CAP, Double.NaN, Double.NaN, null));
        return new Settled(run, endState(field(st, raster, run.kit(), false), cfg, seed));
    }

    /**
     * The verdict on an end state, over the rate field of the circuit at it: MOVING when some rate is above {@link #RESIDUAL_TOL} (not at an
     * equilibrium, so the linearization says nothing), otherwise the linearized leading eigenvalue at {@link #EPS}: UNRESOLVED when it is not
     * decided (a measurement failure, whatever its value), UNSTABLE when it is not negative, STABLE when it is.
     */
    static Verdict endState(RateField field, Config cfg, long seed) {
        double residual = 0;
        for (double r : field.rate(field.base())) residual = Math.max(residual, Math.abs(r));
        if (!(residual <= RESIDUAL_TOL)) return new Verdict(Why.MOVING, residual, Double.NaN, null);
        var est = Rdr101Spectrum.leading(field, cfg.tMax(), cfg.rounds(), seed, Rdr101Spectrum.Config.DEFAULT.withEps(EPS));
        Why kind = !est.decided() ? Why.UNRESOLVED : est.reMu() < 0 ? Why.STABLE : Why.UNSTABLE;
        return new Verdict(kind, residual, est.reMu(), est);
    }

    /**
     * Steps as {@link LaminartCapabilityKit#drive} does (same schedule, same divergence test, the cap in time units mapped to steps by
     * {@link KitSchedule#steps}) until the state is at its FP32 fixed point: over {@link #FIXED_WINDOW} consecutive steps no value of the
     * whole state of either area changes by more than {@link #FIXED_TOL}, or the cap. {@code converged} is true only for the fixed
     * point; a run that reaches the cap is not settled. The window is tested at its end against its start, windows end to end.
     */
    static KitRun driveToFixedPoint(Kit k, double capT) {
        int planes = k.lat.orientations();
        long cap = KitSchedule.steps(capT, planes);
        int len = k.nk;
        float[] a1 = k.s1().clone(), a2 = k.s2().clone();
        long steps = 0;
        boolean conv = false, div = false;
        while (steps < cap) {
            k.circ.step((float) KitSchedule.dt(steps, planes));
            steps++;
            if (steps % FIXED_WINDOW != 0) continue;
            double change = 0, mx = 0;
            for (int i = 0; i < a1.length; i++) {
                double v = k.s1()[i];
                if (!Double.isFinite(v)) div = true;
                change = Math.max(change, Math.abs(v - a1[i]));
                a1[i] = k.s1()[i];
            }
            for (int i = 0; i < a2.length; i++) {
                double v = k.s2()[i];
                if (!Double.isFinite(v)) div = true;
                change = Math.max(change, Math.abs(v - a2[i]));
                a2[i] = k.s2()[i];
            }
            for (int i = 0; i < len; i++) mx = Math.max(mx, Math.max(Math.abs(k.s1()[k.z1 + i]), Math.abs(k.s2()[k.z2 + i])));
            if (div || mx > 1e3) {
                div = true;
                break;
            }
            if (change <= FIXED_TOL) {
                conv = true;
                break;
            }
        }
        return new KitRun(k, KitSchedule.time(steps, planes), conv, div);
    }

    private static String list(double[] v) {
        if (v.length == 0) return "-";
        var sb = new StringBuilder();
        for (int i = 0; i < v.length; i++) sb.append(i > 0 ? "," : "").append(fmt(v[i]));
        return sb.toString();
    }

    private static double[] unlist(String s) {
        return s.equals("-") ? new double[0] : Arrays.stream(s.split(",")).mapToDouble(KitSequentialRun::parse).toArray();
    }

    /** The rate field of a settled kit: whole circuit, or V2 alone with V1 held. The settled circuit is only read; one work circuit is built. */
    static KitRateField field(Setting st, Scene.Raster raster, Kit settled, boolean v2Only) {
        Supplier<LaminartCircuit> blank = () -> Rdr101Budget.construct(() -> new Kit(st, raster, 0, 0, 0).circ);
        return new KitRateField(settled.circ, blank, 0, v2Only);
    }

    /** The plan of an eigenvalue result: its name, scene, whether V2 alone, and the finite difference's perturbation. */
    private record Eig(String name, String scene, boolean v2Only, double eps) {}

    private static List<Eig> eigenvalues(Mode mode) {
        var line = new Eig("line", "line", false, EPS);
        var check = new Eig("linecheck", "line", false, EPS_CHECK);
        return switch (mode) {
            case POINT -> List.of(line, new Eig("blank", "blank", false, EPS), new Eig("line30", "line30", false, EPS), check, new Eig("v2line", "line", true, EPS));
            case VERIFY -> List.of(line);
            case REFERENCE -> List.of(line, new Eig("blank", "blank", false, EPS), new Eig("v2line", "line", true, EPS), check);
        };
    }

    private static List<String> isolatedAngles(Mode mode) {
        if (mode != Mode.POINT) return List.of();
        return Arrays.stream(LaminartC2bRedraw.ISO_ANGLES).mapToObj(d -> Integer.toString((int) d)).toList();
    }

    /** The keys of a mode's results in the order they are written, DONE last. */
    static List<String> keys(Mode mode) {
        var out = new ArrayList<String>();
        out.add("REST line");
        for (var e : eigenvalues(mode)) out.add("EIG " + e.name());
        for (var s : family(mode)) for (String scene : List.of("blank", "line")) out.add("START " + s.id() + " " + scene);
        for (String a : isolatedAngles(mode)) out.add("ISO " + a);
        out.add("DONE");
        return out;
    }

    /** The plan of a run with its tasks' circuit bytes, nothing computed. */
    static List<Task> plan(Setting st, Config cfg, Mode mode) { return tasks(new Ctx(st, cfg, mode)); }

    /** The bytes of the settled states a run keeps, and of the largest circuit of its first phase and of its second. */
    static long[] kept(Setting st, Config cfg, Mode mode) {
        var c = new Ctx(st, cfg, mode);
        return new long[] {c.cached(), c.largest(), c.isoCircuit()};
    }

    private static List<Task> tasks(Ctx c) {
        var out = new ArrayList<Task>();
        out.add(new Task("REST line", () -> {
            var st = c.settled("line");
            var z = st.kit().snap();
            return String.format(Locale.ROOT, "settled=%b diverged=%b t=%s maxZ=%s verdict=%s residual=%s mu=%s", st.settled(), st.run().diverged(), fmt(st.run().t()), fmt(z.max()),
                                 st.verdict().text(), fmt(st.verdict().residual()), fmt(st.verdict().mu()));
        }, c.circuit("line"))); // the settled state is the kept one, held from the start; the verdict builds one work circuit
        // an eigenvalue holds one work circuit besides the settled one it reads, and the settle it may have to make builds one more
        for (var e : eigenvalues(c.mode)) out.add(new Task("EIG " + e.name(), () -> eigenvalue(c, e), 2 * c.circuit(e.scene())));
        for (var s : family(c.mode)) {
            for (String scene : List.of("blank", "line")) out.add(new Task("START " + s.id() + " " + scene, () -> startResult(c, s, scene), 2 * c.circuit(scene)));
        }
        for (String a : isolatedAngles(c.mode)) out.add(new Task("ISO " + a, () -> isolated(c, Double.parseDouble(a)), c.isoCircuit()));
        return out;
    }

    private static String eigenvalue(Ctx c, Eig e) {
        var st = c.settled(e.scene());
        boolean settled = st.settled();
        // the settle already took the whole-circuit estimate at EPS on this state and seed
        var est = settled && !e.v2Only() && e.eps() == EPS ? st.verdict().est()
                  : Rdr101Spectrum.leading(field(c.st, c.raster(e.scene()), st.kit(), e.v2Only()), c.cfg.tMax(), c.cfg.rounds(), c.mode.seed,
                                           Rdr101Spectrum.Config.DEFAULT.withEps(e.eps()));
        boolean decided = est.decided() && settled;
        String reason = !settled ? "not_settled_" + st.verdict().text() : est.reason().isEmpty() ? "none" : est.reason().replace(' ', '_');
        return String.format(Locale.ROOT, "seed=%d eps=%s circuit=%s scene=%s settled=%b settleT=%s reMu=%s decided=%b rounds=%d history=%s roundT=%s reason=%s",
                             c.mode.seed, fmt(e.eps()), e.v2Only() ? "v2only" : "whole", e.scene(), settled, fmt(st.run().t()), fmt(est.reMu()), decided, est.history().length,
                             list(est.history()), list(est.roundT()), reason);
    }

    private static String startResult(Ctx c, Start s, String scene) {
        var raster = c.raster(scene);
        var run = settle(c.st, raster, Rdr101Budget.construct(() -> startKit(c.st, raster, s)), scene, c.cfg, c.mode.seed);
        Snap z = run.kit().snap();
        double dev = Double.NaN;
        boolean settled = run.settled();
        if (scene.equals("line")) {
            var rest = c.settled("line");
            settled &= rest.settled();
            Snap r = rest.kit().snap();
            dev = 0;
            for (int i = 0; i < z.v1().length; i++) dev = Math.max(dev, Math.max(Math.abs(z.v1()[i] - r.v1()[i]), Math.abs(z.v2()[i] - r.v2()[i])));
        }
        double m1 = Double.NEGATIVE_INFINITY, m2 = m1;
        for (double v : z.v1()) m1 = Math.max(m1, v);
        for (double v : z.v2()) m2 = Math.max(m2, v);
        var v = run.verdict();
        return String.format(Locale.ROOT, "settled=%b diverged=%b t=%s maxZ1=%s maxZ2=%s maxDev=%s verdict=%s residual=%s mu=%s", settled, run.run().diverged(), fmt(run.run().t()), fmt(m1),
                             fmt(m2), scene.equals("line") ? fmt(dev) : "NA", v.text(), fmt(v.residual()), fmt(v.mu()));
    }

    /**
     * The isolated element at {@code deg}: the unweighted mean [z]+ over its pixels and their 8-neighbour ring, by plane, in V1 and in V2.
     * The ring is part of the readout because a 2-pixel-thick bar's boundary response, which is where the aligned plane answers, lies on the rows
     * beside the bar and not inside it: with the front end's lobes integrated against the lattice hat (7f8dc31) a readout over the bar's own pixels
     * reads the interior, where the aligned plane is silent. The continuum check (eqs 8 to 12 in double on a grid of 1/16 of a cell) puts the
     * aligned plane's response beside the bar.
     */
    static double[][] isolatedResponse(Setting st, Config cfg, double deg, double[] outT) {
        Geo g = cfg.iso();
        var patch = LaminartC2bRedraw.patch(g, new El(g.rows() / 2, g.cols() / 2, deg), STRENGTH);
        double[] im = new double[g.rows() * g.cols()];
        for (int i = 0; i < patch.px().length; i++) im[patch.px()[i]] = patch.lum()[i];
        var run = LaminartCapabilityKit.drive(Rdr101Budget.construct(() -> new Kit(st, new Scene.Raster(g.rows(), g.cols(), im), 0, 0, 0)), cfg.capT(), LaminartCapabilityKit.RATE_TOL, null);
        var snap = run.kit().snap();
        int planes = st.orientations();
        double[][] out = new double[2][planes];
        for (int a = 0; a < 2; a++) for (int k = 0; k < planes; k++) out[a][k] = ringPlane(snap, a == 1, k, patch);
        if (outT != null) {
            outT[0] = run.t();
            outT[1] = run.converged() && !run.diverged() ? 1 : 0;
            outT[2] = patch.px().length;
        }
        return out;
    }

    /** The unweighted mean of [z]+ over the patch's pixels and the cells within one of them (the 8-neighbour ring), each cell once. */
    static double ringPlane(Snap snap, boolean area2, int plane, LaminartC2bRedraw.Patch patch) {
        var cells = new java.util.TreeSet<Integer>();
        for (int px : patch.px()) {
            int r = px / snap.cols(), c = px % snap.cols();
            for (int dr = -1; dr <= 1; dr++) {
                for (int dc = -1; dc <= 1; dc++) {
                    int rr = r + dr, cc = c + dc;
                    if (rr >= 0 && rr < snap.rows() && cc >= 0 && cc < snap.cols()) cells.add(rr * snap.cols() + cc);
                }
            }
        }
        double sum = 0;
        for (int cell : cells) sum += Math.max(0, snap.z(area2, plane, cell / snap.cols(), cell % snap.cols()));
        return sum / cells.size();
    }

    private static String isolated(Ctx c, double deg) {
        double[] meta = new double[3];
        double[][] r = isolatedResponse(c.st, c.cfg, deg, meta);
        return String.format(Locale.ROOT, "pixels=%d settled=%b t=%s V1=%s V2=%s", (int) meta[2], meta[1] == 1, fmt(meta[0]), list(r[0]), list(r[1]));
    }

    // ------------------------------------------------------------------ the file

    /** A file the run will not continue from. */
    static final class Refused extends IllegalStateException {
        Refused(String m) { super(m); }
    }

    /** The system property that turns the Euler guard on ({@code RateCheck}, which surefire sets). */
    static final String RATE_CHECK = "lamina.cortical.rateCheck";

    /**
     * A real RDR-101 run takes the Euler guard: a step that moves an activity past 1.5, or is not a number, must stop the run and not
     * be written down as a result. {@code on} is {@code Boolean.getBoolean(RATE_CHECK)} in a run; a run without the property is refused.
     */
    static void requireRateCheck(boolean on) {
        if (!on) throw new Refused("-D" + RATE_CHECK + "=true is required: without it an unstable Euler step is not stopped and its result would be recorded");
    }

    static String header(String spec, Mode mode, Config cfg) {
        return String.format(Locale.ROOT, "# rdr101-calibration setting=%s mode=%s seed=%d cfg=%s", spec, mode.text(), mode.seed, cfg.text());
    }

    /**
     * Computes what the file does not yet hold, appending each result as it finishes and DONE last. A file that stops anywhere
     * (a killed run, a line cut short) resumes to the file an uninterrupted run writes. Results are computed on {@code threads}
     * threads and written in plan order.
     */
    static void run(String spec, Mode mode, Path file, Config cfg, int threads) throws IOException {
        requireRateCheck(Boolean.getBoolean(RATE_CHECK));
        var st = LaminartCapability.parse(spec);
        String header = header(spec, mode, cfg);
        var keys = keys(mode);
        var stored = open(file, header, keys);
        if (stored.size() == keys.size()) return;
        var ctx = new Ctx(st, cfg, mode);
        var all = tasks(ctx);
        var pending = all.subList(stored.size(), all.size());
        long heap = Runtime.getRuntime().maxMemory();
        // two phases: the tasks that read the kept settled states, then the isolated elements, which read none and run on a larger lattice
        var first = pending.stream().filter(t -> !t.isolated()).toList();
        var second = pending.stream().filter(Task::isolated).toList();
        var phase1 = budget(heap, first, ctx.cached(), ctx.largest());
        var phase2 = budget(heap, second, 0, ctx.isoCircuit());
        ExecutorService ex = Executors.newFixedThreadPool(Math.max(1, threads));
        try {
            var futs = new ArrayList<Future<String>>();
            for (var t : first) futs.add(ex.submit(admitted(phase1, t)));
            for (int i = 0; i < first.size(); i++) append(file, first.get(i).key() + " " + futs.get(i).get());
            ctx.dropCache();
            futs.clear();
            for (var t : second) futs.add(ex.submit(admitted(phase2, t)));
            for (int i = 0; i < second.size(); i++) append(file, second.get(i).key() + " " + futs.get(i).get());
            append(file, "DONE");
        } catch (InterruptedException | java.util.concurrent.ExecutionException e) {
            if (e instanceof InterruptedException) Thread.currentThread().interrupt();
            throw new IllegalStateException(e.getCause() != null ? e.getCause() : e);
        } finally {
            ex.shutdownNow();
        }
    }

    /**
     * The admission of a phase's tasks to the heap: the kept settled states ({@code kept} bytes) held for good, and every task of the phase
     * checked to fit beside them alone, so a plan that cannot run is refused before it computes.
     */
    static Rdr101Budget budget(long heap, List<Task> tasks, long kept, long largestCircuit) {
        var b = new Rdr101Budget(heap, largestCircuit);
        try {
            b.reserve(kept);
        } catch (IllegalStateException e) {
            throw new Refused(e.getMessage());
        }
        for (var t : tasks) {
            if (!b.fits(t.bytes())) throw new Refused(t.key() + " holds " + t.bytes() / 1_000_000 + " MB of circuits; beside the " + kept / 1_000_000 + " MB of settled states that is more than the "
                                                      + b.cap() / 1_000_000 + " MB the heap of " + heap / 1_000_000 + " MB allows");
        }
        return b;
    }

    private static Callable<String> admitted(Rdr101Budget b, Task t) {
        return () -> {
            b.acquire(t.bytes());
            try {
                return t.body().call();
            } finally {
                b.release(t.bytes());
            }
        };
    }

    /** The text of one result of a plan, computed alone: {@code key} is one of {@link #keys}, without DONE. */
    static String compute(String spec, Mode mode, Config cfg, String key) throws Exception {
        for (var t : tasks(new Ctx(LaminartCapability.parse(spec), cfg, mode))) if (t.key().equals(key)) return t.body().call();
        throw new IllegalArgumentException("no result " + key + " in a " + mode.text() + " run");
    }

    /** The stored result lines after the header (checked to be the plan's first lines), the header written if there is none. */
    private static List<String> open(Path file, String header, List<String> keys) throws IOException {
        if (!Files.exists(file) || Files.size(file) == 0) {
            append(file, header);
            return List.of();
        }
        String content = Files.readString(file, StandardCharsets.UTF_8);
        int nl = content.lastIndexOf('\n');
        if (nl + 1 < content.length()) { // a line cut short by a kill: drop it
            content = content.substring(0, nl + 1);
            Files.writeString(file, content, StandardCharsets.UTF_8);
        }
        var lines = new ArrayList<>(List.of(content.split("\n", -1)));
        if (!lines.isEmpty() && lines.get(lines.size() - 1).isEmpty()) lines.remove(lines.size() - 1);
        if (lines.isEmpty()) { // only a cut-short header was there
            Files.writeString(file, header + "\n", StandardCharsets.UTF_8);
            return List.of();
        }
        if (!lines.get(0).equals(header)) throw new Refused("the file's header is\n  " + lines.get(0) + "\nthis run's is\n  " + header);
        var stored = lines.subList(1, lines.size());
        if (stored.size() > keys.size()) throw new Refused("the file holds " + stored.size() + " results, the plan " + keys.size());
        for (int i = 0; i < stored.size(); i++) {
            String key = keys.get(i), line = stored.get(i);
            if (!(line.equals(key) || line.startsWith(key + " "))) throw new Refused("line " + (i + 2) + " should be " + key + ": " + line);
        }
        return List.copyOf(stored);
    }

    private static void append(Path file, String line) throws IOException {
        Files.writeString(file, line + "\n", StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    // ------------------------------------------------------------------ reading a file back, and the check

    /** A finished file: its header and its results. */
    record Recorded(String header, Map<String, Estimate> eig, List<StartResult> starts) {}

    private static Map<String, String> kv(String[] t, int from) {
        var m = new LinkedHashMap<String, String>();
        for (int i = from; i < t.length; i++) {
            int e = t[i].indexOf('=');
            if (e < 0) throw new Refused("not key=value: " + t[i]);
            m.put(t[i].substring(0, e), t[i].substring(e + 1));
        }
        return m;
    }

    /** Reads a finished file (one ending in DONE); throws {@link Refused} for any other. */
    static Recorded read(Path file) throws IOException {
        var lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        if (lines.isEmpty() || !lines.get(0).startsWith("# rdr101-calibration ")) throw new Refused("not a calibration file: " + file);
        if (!lines.get(lines.size() - 1).equals("DONE")) throw new Refused("not finished (no DONE line): " + file);
        var eig = new LinkedHashMap<String, Estimate>();
        var starts = new ArrayList<StartResult>();
        for (String line : lines.subList(1, lines.size() - 1)) {
            String[] t = line.split(" ");
            switch (t[0]) {
                case "EIG" -> {
                    var m = kv(t, 2);
                    eig.put(t[1], new Estimate(parse(m.get("reMu")), Boolean.parseBoolean(m.get("decided")), unlist(m.get("history")), unlist(m.get("roundT")),
                                               m.get("reason").equals("none") ? "" : m.get("reason")));
                }
                case "START" -> {
                    var m = kv(t, 3);
                    starts.add(new StartResult(t[1], t[2], Boolean.parseBoolean(m.get("settled")), Boolean.parseBoolean(m.get("diverged")), parse(m.get("t")),
                                               parse(m.get("maxZ1")), parse(m.get("maxZ2")), m.get("maxDev").equals("NA") ? Double.NaN : parse(m.get("maxDev"))));
                }
                default -> { }
            }
        }
        return new Recorded(lines.get(0), eig, starts);
    }

    /** The text of the verdict of {@code k12} (a point or a verification) against {@code k2} (the reference). */
    static String report(Recorded k12, Recorded k2) {
        var mu12 = k12.eig().get("line");
        var mu2 = k2.eig().get("line");
        if (mu12 == null || mu2 == null) throw new Refused("both files need an EIG line result");
        var o = check(mu12, mu2, k12.starts(), k2.starts());
        var sb = new StringBuilder();
        sb.append(String.format(Locale.ROOT, "mu2 %s decided=%b, mu12 %s decided=%b%n", fmt(mu2.reMu()), mu2.decided(), fmt(mu12.reMu()), mu12.decided()));
        sb.append(String.format(Locale.ROOT, "PART1 %s%n", o.part1() ? "met" : "MISSED"));
        if (o.part2Dropped()) sb.append("PART2 dropped: K = 2 misses every start of the family on both scenes, the calibration rests on part 1 alone\n");
        else sb.append(String.format(Locale.ROOT, "PART2 %s%s%n", o.part2() ? "met" : "MISSED", o.missed().isEmpty() ? "" : " starts missed: " + o.missed()));
        for (var d : o.dropped()) {
            sb.append(String.format(Locale.ROOT, "DROPPED %s %s: K = 2 settled=%b diverged=%b t=%s maxZ=%s maxDev=%s%n", d.start(), d.scene(), d.settled(), d.diverged(),
                                    fmt(d.t()), fmt(d.maxZ()), fmt(d.maxDev())));
        }
        var b12 = k12.eig().get("blank");
        var b2 = k2.eig().get("blank");
        var caveats = new ArrayList<String>(); // a target met with a check that said NO is not printed as met alone
        if (b12 != null && b2 != null) {
            boolean ok = agree(b12, b2);
            sb.append(String.format(Locale.ROOT, "SANITY blank mu12 = mu2 to 10%%: %s%n", ok ? "yes" : "NO"));
            if (!ok) caveats.add("sanity NO");
        }
        for (var r : List.of(k12, k2)) { // a reading of nonlinearity, in no verdict
            var lo = r.eig().get("line");
            var hi = r.eig().get("linecheck");
            if (lo != null && hi != null) {
                String share = lo.decided() && hi.decided() && Math.abs(lo.reMu()) > 0 ? String.format(Locale.ROOT, "%+.2f%% of |Re mu(2e-2)|", 100 * (hi.reMu() - lo.reMu()) / Math.abs(lo.reMu())) : "not both decided";
                sb.append(String.format(Locale.ROOT, "EPS Re mu at 1e-2 against 2e-2 (%s): %s (recorded, not gated)%n", r == k12 ? "this file" : "reference", share));
            }
        }
        sb.append(String.format(Locale.ROOT, "TARGET %s%n", !o.meets() ? "MISSED" : caveats.isEmpty() ? "met" : "met (" + String.join(", ", caveats) + ")"));
        return sb.toString();
    }

    // ------------------------------------------------------------------ main

    public static void main(String[] args) throws IOException {
        if (args.length == 0) throw new IllegalArgumentException("run SETTING MODE OUTFILE [THREADS] | check K12FILE K2FILE | next AM:RESULT ...");
        switch (args[0]) {
            case "run" -> {
                long t0 = System.nanoTime();
                run(args[1], Mode.of(args[2]), Path.of(args[3]), Config.DEFAULT, args.length > 4 ? Integer.parseInt(args[4]) : 1);
                System.out.printf(Locale.ROOT, "(rdr101 calibration %s %s, %.0f s)%n", args[1], args[2], (System.nanoTime() - t0) / 1e9);
            }
            case "check" -> System.out.print(report(read(Path.of(args[1])), read(Path.of(args[2]))));
            case "next" -> {
                var h = new ArrayList<Tested>();
                for (int i = 1; i < args.length; i++) {
                    String[] p = args[i].split(":");
                    double am = Double.parseDouble(p[0]);
                    h.add(switch (p[1]) {
                        case "pass" -> new Tested(am, true, true);
                        case "miss" -> new Tested(am, false, false);
                        case "verify-miss" -> new Tested(am, true, false);
                        default -> throw new IllegalArgumentException("result: " + p[1] + " (pass, miss or verify-miss)");
                    });
                }
                var d = next(h);
                System.out.println(switch (d.kind()) {
                    case TEST -> "TEST " + d.am();
                    case PASS -> "PASS " + d.am();
                    case FAIL -> "FAIL Phase 4 runs with A_m = " + d.am();
                });
            }
            default -> throw new IllegalArgumentException(args[0]);
        }
    }
}
