// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.listparse.ListParseProtocol;
import com.hellblazer.lamina.cortical.listparse.ListRecall;
import com.hellblazer.lamina.cortical.listparse.MotorParams;
import com.hellblazer.lamina.cortical.listparse.ProbeClock;
import com.hellblazer.lamina.cortical.listparse.ResonantList;

import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * R5 of the resonance investigation (diagnostic, not a ledger round): what holds the incumbent P against the list chunk L in the KG14 loop under G,
 * separated by three interventions from the final item's onset, in a 2x2x2 over the screen-passed probe pairs, with the positive controls PC0 to PC2
 * of the readout review (T2 ART_seminar/lamina-chunk-handover-probes-carpenter-review). Each step the hook recomputes eq 6's terms from the state the
 * step read, as {@link ResonantListSuppress} does, and corrects the state the step wrote:
 * <pre>
 *   A  every P twin:  c -= (dt/4) (1 - c) R B sum_{i in J} v_i W_iJ               (P's bottom-up increment of the loop's split; first order)
 *   B  every L twin:  c += (dt/4) (c' + F) E H m_P(c')                            (P's share of L's masking, from the split state c'); "floor": c = max(c, 0)
 *   C  every P twin:  z = 0                                                         (P's chunk gate)
 *   PC2: at the onset c = z = 0 on every P twin, then A, B with floor, and C
 * </pre>
 * Scoring has no .2 floor: L leads when its best twin beats every chunk outside L by more than ResonantListLatency.MARGIN. Readouts +10, +20, +40, +60.
 * Arguments: output directory, threads, delays (comma separated units), optionally seeds.
 */
final class ResonantListHandover {

    static final int HORIZON = 60;                 // engineering: units after the final item's onset, past L's measured recovery (43.7 to 48.1, suppress1)
    static final int[] READ = {5, 10, 20, 40, 60}; // engineering: readouts of the review's series, and +5 for the r5c controls
    static final int DWELL = 5;                    // engineering: a sustained lead, as ResonantListSuppress.DWELL
    // KG14-clock arm (docs/list-resonance/inv2/r5k-expectations.md): the items' onset interval and the read-back's closing, run through the test-side ProbeClock.
    // Unset, the production probe runs as before.
    static final float CLOCK_IOI = Float.parseFloat(System.getProperty("handover.ioi", "NaN"));
    static final ProbeClock.ReadBack CLOCK_RB = ProbeClock.ReadBack.valueOf(System.getProperty("handover.rb", "OPEN"));
    static final boolean CLOCK = !Float.isNaN(CLOCK_IOI) || CLOCK_RB != ProbeClock.ReadBack.OPEN;
    static final float IOI_RUN = Float.isNaN(CLOCK_IOI) ? ListParseProtocol.IOI : CLOCK_IOI;
    static final double EARLY = 1.5;               // engineering: the first readout of the KG14-clock arm, one item interval on KG14's clock

    record Cell(String name, boolean a, boolean b, boolean floor, boolean c, boolean pc2, boolean floorOnly, boolean bDelay, boolean foilFloor) {
        Cell(String name, boolean a, boolean b, boolean floor, boolean c, boolean pc2) { this(name, a, b, floor, c, pc2, false, false, false); }
    }

    static final Cell[] CELLS = {
        new Cell("none", false, false, false, false, false),
        new Cell("A", true, false, false, false, false),
        new Cell("B", false, true, true, false, false),
        new Cell("C", false, false, false, true, false),
        new Cell("AB", true, true, true, false, false),
        new Cell("AC", true, false, false, true, false),
        new Cell("BC", false, true, true, true, false),
        new Cell("ABC", true, true, true, true, false),
        new Cell("B-nofloor", false, true, false, false, false),
        new Cell("PC2", true, true, true, true, true),
        // r5c controls: L floored at 0 with no masking change; P's masking on L removed during the delay only; the top outsider at onset floored instead of L
        new Cell("floor", false, false, false, false, false, true, false, false),
        new Cell("Bdelay", false, false, false, false, false, false, true, false),
        new Cell("foilfloor", false, false, false, false, false, false, false, true)};

    private static final class Horizon extends RuntimeException {
        Horizon() { super(null, null, false, false); }
    }

    /** The no-floor lead: L's best twin beats every chunk outside L by more than the margin. */
    static boolean lLeads(float[] c, int[] cl, boolean[] inL) {
        int b = best(c, cl);
        for (int j = 0; j < c.length; j++) if (!inL[j] && !((double) c[b] - c[j] > ResonantListLatency.MARGIN)) return false;
        return true;
    }

    static int best(float[] c, int[] chunks) {
        int b = chunks[0];
        for (int j : chunks) if (c[j] > c[b]) b = j;
        return b;
    }

    /** The screen of {@link ResonantListModes#prepare} (P alone under C1, delay 0, read {@link ResonantList#SETTLE_UNITS} after onset) through ProbeClock. */
    static ResonantListStudy.Fate[] clockScreen(ResonantList c1, ResonantListModes.Pairs p, float ioi, ProbeClock.ReadBack rb) {
        int pairs = p.fates().length;
        float[][] screens = new float[pairs][];
        for (int k = 0; k < pairs; k++) {
            if (p.t().committed()[2 * k] == null || p.t().committed()[2 * k + 1] == null || p.t().committed()[2 * k].length == 0 || p.t().committed()[2 * k + 1].length == 0) continue;
            screens[k] = clockC(c1, p, k, -1, 0, ioi, rb, ResonantList.SETTLE_UNITS, ResonantList.SETTLE_UNITS);
        }
        return ResonantListStudy.fates(p.t(), screens);
    }

    /** The field's c at {@code at} units after onset, run through ProbeClock with no intervention. */
    static float[] clockC(ResonantList arm, ResonantListModes.Pairs p, int k, int finalItem, double delay, float ioi, ProbeClock.ReadBack rb, int settle, int at) {
        var field = p.t().frozen();
        int nc = field.chunkCount();
        long step = ProbeClock.onset(p.draw().prefixes()[k].length, ioi, delay, p.spu()) + (long) at * p.spu();
        float[] out = new float[nc];
        ResonantList.StepTrace t = new ResonantList.StepTrace() {
            @Override public void at(long s, float[] chunkState, float[] zx, float[] lower) { throw new IllegalStateException(); }
            @Override public void at(long s, Kg14Circuit kg, float[] zx, float[] lower) {
                if (s == step) { System.arraycopy(kg.upper().state(), 0, out, 0, nc); if (at < settle) throw new Horizon(); }
            }
        };
        try { ProbeClock.run(arm, field, p.rows(), p.draw().prefixes()[k], finalItem, delay, p.spu(), ioi, rb, settle, t); } catch (Horizon h) { /* read */ }
        return out;
    }

    /** ProbeClock at the production interval with the read-back open must equal the production probe: the screen of every pair, and G at +20 at d = 0 and 32. */
    static String clockCheck(ResonantList g, ResonantList c1, ResonantListModes.Pairs p, int seed) {
        int same = 0, runs = 0;
        var field = p.t().frozen();
        int nc = field.chunkCount();
        for (int k = 0; k < p.fates().length; k++) {
            if (p.fates()[k] == ResonantListStudy.Fate.MISS) continue;
            String only = System.getProperty("handover.pairs");
            if (only != null && !Arrays.asList(only.split(",")).contains(seed + ":" + k)) continue;
            float[] prod = c1.probe(p.t().frozen(), p.rows(), p.draw().prefixes()[k], -1, 0, p.spu()).atReadout().c();
            float[] mine = clockC(c1, p, k, -1, 0, ListParseProtocol.IOI, ProbeClock.ReadBack.OPEN, ResonantList.SETTLE_UNITS, ResonantList.SETTLE_UNITS);
            runs++;
            if (Arrays.equals(Arrays.copyOf(prod, nc), mine)) same++;
            if (p.fates()[k] != ResonantListStudy.Fate.PASSED) continue;
            for (double d : new double[] {0, 32}) {
                long step = new ListParseProtocol(p.draw().prefixes()[k], ListParseProtocol.AMPLITUDE, ListParseProtocol.DURATION, ListParseProtocol.IOI, p.spu()).steps() + Math.round(d * p.spu()) + 20L * p.spu();
                float[] a = new float[nc];
                ResonantList.StepTrace t = new ResonantList.StepTrace() {
                    @Override public void at(long s, float[] chunkState, float[] zx, float[] lower) { throw new IllegalStateException(); }
                    @Override public void at(long s, Kg14Circuit kg, float[] zx, float[] lower) {
                        if (s == step) { System.arraycopy(kg.upper().state(), 0, a, 0, nc); throw new Horizon(); }
                    }
                };
                try { g.probePerformed(field, p.rows(), p.draw().prefixes()[k], p.finalItem(k), d, p.spu(), null, HORIZON, t); } catch (Horizon h) { /* read */ }
                float[] b = clockC(g, p, k, p.finalItem(k), d, ListParseProtocol.IOI, ProbeClock.ReadBack.OPEN, HORIZON, 20);
                runs++;
                if (Arrays.equals(a, b)) same++;
            }
        }
        return String.format(Locale.ROOT, "# CLOCKCHECK seed %d: ProbeClock equals the production probe in %d of %d runs%s", seed, same, runs, same == runs ? " ok" : " WRONG");
    }

    /** PC0: five synthetic vectors, chunks {0: P, 1: L, 2: other}. */
    static String pc0() {
        int[] cl = {1};
        boolean[] inL = {false, true, false};
        float[][] v = {{.1f, .5f, .0f}, {.5f, .5f, .0f}, {.0f, .19f, .1f}, {-.9f, -.2f, -.5f}, {.19f, .1f, .0f}};
        boolean[] want = {true, false, true, true, false};
        String[] name = {"transfer", "margin tie", "L .19 leading", "L leading negative", "P .19 leading"};
        StringBuilder s = new StringBuilder("PC0");
        int ok = 0;
        for (int i = 0; i < v.length; i++) {
            boolean got = lLeads(v[i], cl, inL);
            if (got == want[i]) ok++;
            s.append(String.format(Locale.ROOT, "\t%s:%s", name[i], got == want[i] ? "ok" : "WRONG"));
        }
        return s.append(String.format(Locale.ROOT, "\t%d/5", ok)).toString();
    }

    /** PC1: two shunting cells, P decaying under L's masking, L rising on a constant input; the scorer must flip at the first readout after the crossing. */
    static String pc1() {
        double dt = 1e-3, p = .6, l = -1, cross = Double.NaN;
        boolean[] at = new boolean[READ.length];
        int[] cl = {1};
        boolean[] inL = {false, true};
        for (int s = 0; s <= HORIZON / dt; s++) {
            double t = s * dt;
            for (int r = 0; r < READ.length; r++) if (Math.abs(t - READ[r]) < dt / 2) at[r] = lLeads(new float[] {(float) p, (float) l}, cl, inL);
            double gp = p > 0 ? p * p / (p * p + .01) : 0, gl = l > 0 ? l * l / (l * l + .01) : 0;
            double dp = -.05 * p - (p + 1) * .5 * gl, dl = -.05 * l + (1 - l) * .03 - (l + 1) * .02 * gp;
            p += dt * dp;
            l += dt * dl;
            if (Double.isNaN(cross) && l - p > ResonantListLatency.MARGIN) cross = t + dt;
        }
        StringBuilder s = new StringBuilder(String.format(Locale.ROOT, "PC1\tcrossing %.3f", cross));
        boolean ok = true;
        for (int r = 0; r < READ.length; r++) {
            s.append(String.format(Locale.ROOT, "\t+%d:%s", READ[r], at[r] ? "L" : "-"));
            ok &= at[r] == (READ[r] > cross);
        }
        return s.append(ok ? "\tok" : "\tWRONG").toString();
    }

    public static void main(String[] a) throws Exception {
        Path out = Path.of(a[0]);
        int threads = Integer.parseInt(a[1]);
        double[] delays = Arrays.stream(a[2].split(",")).mapToDouble(Double::parseDouble).toArray();
        int[] seeds = a.length > 3 ? Arrays.stream(a[3].split(",")).mapToInt(Integer::parseInt).toArray() : ResonantListModes.CALIBRATION_SEEDS;
        Files.createDirectories(out);
        String c0 = pc0(), c1 = pc1();
        System.out.println(c0);
        System.out.println(c1);
        ListRecall r = ListRecall.standard(MotorParams.working());
        float gx = ResonantList.G_X;
        var pool = Executors.newFixedThreadPool(threads);
        List<Future<List<String>>> fs = new ArrayList<>();
        for (int seed : seeds) fs.add(pool.submit(() -> seedRows(seed, r, gx, delays)));
        try (var w = new PrintWriter(Files.newBufferedWriter(out.resolve("handover.tsv")))) {
            w.println("# " + c0);
            w.println("# " + c1);
            StringBuilder h = new StringBuilder("seed\tpair\tdelay\tcell\tPleadsAtOnset\tcPonset\tcLonset");
            for (int t : READ) h.append(String.format("\tlead%d\tlead%d_02\tcL%d\tcP%d\tcO%d", t, t, t, t, t));
            h.append("\tfirstSustainedLead\tmaskErr");
            if (System.getProperty("handover.pairs") != null) h.append("\tsets60");
            h.append("\tcOonset\tfoil\tPterms2\tPterms5\tlead1.5\tlead1.5_02\tcL1.5\tcP1.5\tcO1.5\twinners\tclockScreen");
            w.println(h);
            for (var f : fs) for (String row : f.get()) w.println(row);
        } finally {
            pool.shutdown();
        }
        System.out.println("done " + out);
    }

    static List<String> seedRows(int seed, ListRecall r, float gx, double[] delays) {
        var p = ResonantListModes.prepare(seed, 6, ResonantListModes.PAIRS, r, gx, ResonantListModes.B1_STEPS, true);
        var conds = ResonantListModes.conditions(r, gx);
        var g = conds[0]; // G
        List<String> rows = new ArrayList<>();
        if (Boolean.getBoolean("handover.clockcheck")) rows.add(clockCheck(g, conds[1], p, seed));
        ResonantListStudy.Fate[] clockFates = CLOCK ? clockScreen(conds[1], p, IOI_RUN, CLOCK_RB) : p.fates();
        for (int k = 0; k < p.fates().length; k++) {
            if (p.fates()[k] != ResonantListStudy.Fate.PASSED) continue;
            String only = System.getProperty("handover.pairs");
            if (only != null && !Arrays.asList(only.split(",")).contains(seed + ":" + k)) continue;
            String cellsOnly = System.getProperty("handover.cells");
            for (double d : delays) for (Cell cell : CELLS) {
                if (cellsOnly != null && !Arrays.asList(cellsOnly.split(",")).contains(cell.name())) continue;
                String row = probe(g, p, k, d, cell, seed, gx) + "\t" + clockFates[k];
                System.out.println(row);
                rows.add(row);
            }
        }
        return rows;
    }

    static String probe(ResonantList arm, ResonantListModes.Pairs p, int k, double delay, Cell cell, int seed, float gx) {
        var field = p.t().frozen();
        var g = field.params();
        int n = field.items(), nc = field.chunkCount(), spu = p.spu();
        int[][] sets = field.sets();
        float[] dense = field.w();
        int[] size = new int[nc];
        float[][] w = new float[nc][];
        for (int j = 0; j < nc; j++) {
            size[j] = sets[j].length;
            w[j] = new float[size[j]];
            for (int q = 0; q < size[j]; q++) w[j][q] = dense[sets[j][q] * nc + j];
        }
        int[] cp = p.chunksOfP(k), cl = p.chunksOfL(k);
        int nt = cl.length;
        boolean[] inP = new boolean[nc], inL = new boolean[nc];
        for (int j : cp) inP[j] = true;
        for (int j : cl) inL[j] = true;
        double[][] mw = new double[nt][nc];
        double[] dj = new double[nt];
        for (int a = 0; a < nt; a++) {
            boolean[] inJ = new boolean[n];
            for (int i : sets[cl[a]]) inJ[i] = true;
            for (int kc = 0; kc < nc; kc++) {
                int ov = 0;
                for (int i : sets[kc]) if (inJ[i]) ov++;
                mw[a][kc] = size[kc] * (1.0 + ov);
                dj[a] += mw[a][kc];
            }
        }
        long onset = CLOCK ? ProbeClock.onset(p.draw().prefixes()[k].length, IOI_RUN, delay, spu)
                           : new ListParseProtocol(p.draw().prefixes()[k], ListParseProtocol.AMPLITUDE, ListParseProtocol.DURATION, ListParseProtocol.IOI, spu).steps()
                             + Math.round(delay * spu);
        boolean[] shown = new boolean[n];
        for (int i : p.draw().prefixes()[k]) shown[i] = true;
        shown[p.finalItem(k)] = true;
        long early = onset + Math.round(EARLY * spu);
        long horizon = onset + (long) HORIZON * spu, dwell = (long) DWELL * spu;
        long delayStart = onset - Math.round(delay * spu);
        float dt = 1f / spu;
        double q4 = dt / Kg14Params.TIME_SCALE;
        float[] pc = new float[nc], pzc = new float[nc], px = new float[n], pZ = new float[n], v = new float[n], cpr = new float[nc];
        var acc = new Object() {
            boolean have, pLeadsOnset;
            float cPon = Float.NaN, cLon = Float.NaN;
            long leadSince = -1, firstSustained = -1;
            double maskErr;
            final String[] at = new String[READ.length];
            String sets60 = "-";
            int foil = -1;
            float cOon = Float.NaN;
            String foilSet = "-", terms2 = "-", terms5 = "-", early = "-";
            final StringBuilder winners = new StringBuilder();
        };
        ResonantList.StepTrace t = new ResonantList.StepTrace() {
            @Override
            public void at(long step, float[] chunkState, float[] zx, float[] lower) {
                throw new IllegalStateException("the field overload is the one called");
            }

            @Override
            public void at(long step, Kg14Circuit kg, float[] zx, float[] lower) {
                long read = step - 1;
                float[] st = kg.upper().state(); // [c][z], batch 1: the live state the next step reads
                boolean active = read >= onset, delayWin = cell.bDelay() && read >= delayStart && read < onset;
                if (acc.have && (read == onset + 2L * spu || read == onset + 5L * spu)) {
                    // P's terms of eq 6 and the loop split, in dc/dt, from the state this step read
                    int j = best(pc, cp);
                    float total = 0f, in = 0f, inside = 0f;
                    for (int i = 0; i < n; i++) total += gx * Math.max(px[i], 0f) * pZ[i];
                    for (int q = 0; q < size[j]; q++) {
                        float sv = gx * Math.max(px[sets[j][q]], 0f) * pZ[sets[j][q]];
                        in += sv * w[j][q];
                        inside += sv;
                    }
                    double c = pc[j], cp2 = Math.max(c, 0), fc = cp2 * cp2 / (cp2 * cp2 + (double) Kg14Params.F0 * Kg14Params.F0), ts = Kg14Params.TIME_SCALE;
                    String terms = String.format(Locale.ROOT, "c=%.4f dec=%.4f self=%.4f mask=%.4f kgbu=%.4f kgff=%.4f loopbu=%.4f loopoff=%.4f",
                        c, -Kg14Params.A * c / ts,
                        (1 - c) * Kg14Params.R * Kg14Params.D * size[j] * fc * pzc[j] / ts,
                        -(c + g.f()) * g.e() * g.h() * kg.masking(j, 0) / ts,
                        (1 - c) * Kg14Params.R * Kg14Params.B * kg.bottomUp(j, 0) / ts,
                        -(c + g.f()) * g.e() * g.l() * kg.feedforward(j, 0) / ts,
                        (1 - c) * Kg14Params.R * Kg14Params.B * in / ts,
                        -(c + g.f()) * g.e() * g.l() * (total - inside) / ts);
                    if (read == onset + 2L * spu) acc.terms2 = terms; else acc.terms5 = terms;
                }
                if (acc.have && (active || delayWin)) {
                    float total = 0f;
                    for (int i = 0; i < n; i++) {
                        v[i] = gx * Math.max(px[i], 0f) * pZ[i];
                        total += v[i];
                    }
                    for (int j = 0; j < nc; j++) {
                        float in = 0f, inside = 0f;
                        for (int q = 0; q < size[j]; q++) {
                            float s = v[sets[j][q]];
                            in += s * w[j][q];
                            inside += s;
                        }
                        float c = pc[j];
                        cpr[j] = c + (dt / Kg14Params.TIME_SCALE) * ((1f - c) * Kg14Params.R * Kg14Params.B * in - (c + g.f()) * g.e() * g.l() * (total - inside));
                        if (active && cell.a() && inP[j]) st[j] -= (float) (q4 * (1f - c) * Kg14Params.R * Kg14Params.B * in);
                    }
                    for (int a = 0; a < nt; a++) {
                        int j = cl[a];
                        double mP = 0, m = 0;
                        for (int kc = 0; kc < nc; kc++) {
                            double ck = Math.max(cpr[kc], 0), term = ck * ck / (ck * ck + (double) Kg14Params.G0 * Kg14Params.G0) * mw[a][kc] / dj[a];
                            m += term;
                            if (inP[kc]) mP += term;
                        }
                        if (!cell.a() && !cell.b() && !cell.c()) acc.maskErr = Math.max(acc.maskErr, Math.abs(m - kg.masking(j, 0)));
                        if (delayWin) st[j] += (float) (q4 * (cpr[j] + g.f()) * g.e() * g.h() * mP);
                        if (active && cell.b()) {
                            st[j] += (float) (q4 * (cpr[j] + g.f()) * g.e() * g.h() * mP);
                            if (cell.floor() && st[j] < 0f) st[j] = 0f;
                        }
                    }
                    if (active && cell.c()) for (int j : cp) st[nc + j] = 0f;
                    if (active && cell.floorOnly()) for (int j : cl) if (st[j] < 0f) st[j] = 0f;
                    if (active && cell.foilFloor() && acc.foil >= 0 && st[acc.foil] < 0f) st[acc.foil] = 0f;
                }
                if (step == onset) {
                    if (cell.pc2()) for (int j : cp) {
                        st[j] = 0f;
                        st[nc + j] = 0f;
                    }
                    int bp = best(st, cp);
                    boolean lead = true;
                    for (int j = 0; j < nc; j++) if (!inP[j] && !((double) st[bp] - st[j] > ResonantListLatency.MARGIN)) lead = false;
                    acc.pLeadsOnset = lead;
                    acc.cPon = st[bp];
                    acc.cLon = st[best(st, cl)];
                    int bo = -1;
                    for (int j = 0; j < nc; j++) if (!inP[j] && !inL[j] && (bo < 0 || st[j] > st[bo])) bo = j;
                    acc.cOon = st[bo];
                    acc.foil = bo;
                    acc.foilSet = bo + Arrays.toString(sets[bo]);
                }
                if (step > onset) {
                    boolean lead = lLeads(Arrays.copyOf(st, nc), cl, inL);
                    boolean readNow = step == early;
                    for (int t2 : READ) readNow |= step == onset + (long) t2 * spu;
                    if (readNow) {
                        int win = 0;
                        for (int j = 1; j < nc; j++) if (st[j] > st[win]) win = j;
                        boolean unshown = false;
                        for (int i : sets[win]) unshown |= !shown[i];
                        acc.winners.append(acc.winners.length() == 0 ? "" : " ")
                                   .append(String.format(Locale.ROOT, "%s:%d%s%s%s", step == early ? "+1.5" : "+" + (step - onset) / spu, win, Arrays.toString(sets[win]).replace(" ", ""),
                                                         st[win] > Kg14Params.THRESHOLD ? ">" : "<", unshown ? "U" : ""));
                    }
                    if (step == early) {
                        int bl = best(st, cl), bp = best(st, cp), bo = -1;
                        for (int j = 0; j < nc; j++) if (!inP[j] && !inL[j] && (bo < 0 || st[j] > st[bo])) bo = j;
                        acc.early = String.format(Locale.ROOT, "%b\t%b\t%.4f\t%.4f\t%.4f", lead, lead && st[bl] > Kg14Params.THRESHOLD, st[bl], st[bp], st[bo]);
                    }
                    if (lead) {
                        if (acc.leadSince < 0) acc.leadSince = step;
                        if (acc.firstSustained < 0 && step - acc.leadSince >= dwell) acc.firstSustained = acc.leadSince;
                    } else acc.leadSince = -1;
                    for (int ri = 0; ri < READ.length; ri++) {
                        if (step == onset + (long) READ[ri] * spu) {
                            int bl = best(st, cl), bp = best(st, cp), bo = -1;
                            for (int j = 0; j < nc; j++) if (!inP[j] && !inL[j] && (bo < 0 || st[j] > st[bo])) bo = j;
                            acc.at[ri] = String.format(Locale.ROOT, "%b\t%b\t%.4f\t%.4f\t%.4f", lead, lead && st[bl] > Kg14Params.THRESHOLD, st[bl], st[bp], st[bo]);
                            if (ri == READ.length - 1)
                                acc.sets60 = String.format(Locale.ROOT, "O%d%s P%d%s L%d%s", bo, Arrays.toString(sets[bo]), bp, Arrays.toString(sets[bp]), bl, Arrays.toString(sets[bl]));
                        }
                    }
                }
                for (int j = 0; j < nc; j++) {
                    pc[j] = st[j];
                    pzc[j] = st.length > nc ? st[nc + j] : 1f;
                }
                System.arraycopy(lower, 0, px, 0, n);
                System.arraycopy(zx, 0, pZ, 0, n);
                acc.have = true;
                if (step >= horizon) throw new Horizon();
            }
        };
        try {
            if (CLOCK) ProbeClock.run(arm, field, p.rows(), p.draw().prefixes()[k], p.finalItem(k), delay, spu, IOI_RUN, CLOCK_RB, HORIZON, t);
            else arm.probePerformed(field, p.rows(), p.draw().prefixes()[k], p.finalItem(k), delay, spu, null, HORIZON, t);
            throw new IllegalStateException("the probe ended before the horizon");
        } catch (Horizon h) {
            // the horizon: the motor phase is not run
        }
        StringBuilder s = new StringBuilder(String.format(Locale.ROOT, "%d\t%d\t%.1f\t%s\t%b\t%.4f\t%.4f", seed, k, delay, cell.name(), acc.pLeadsOnset, acc.cPon, acc.cLon));
        for (String x : acc.at) s.append('\t').append(x);
        s.append(String.format(Locale.ROOT, "\t%s\t%.2e", acc.firstSustained < 0 ? "-" : String.format(Locale.ROOT, "%.3f", (double) (acc.firstSustained - onset) / spu), acc.maskErr));
        if (System.getProperty("handover.pairs") != null) s.append('\t').append(acc.sets60);
        s.append(String.format(Locale.ROOT, "\t%.4f\t%s\t%s\t%s", acc.cOon, acc.foilSet, acc.terms2, acc.terms5));
        s.append('\t').append(acc.early).append('\t').append(acc.winners.length() == 0 ? "-" : acc.winners);
        return s.toString();
    }
}
