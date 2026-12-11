// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.KitSequential.Decision;
import com.hellblazer.lamina.cortical.laminart.KitSequential.State;
import com.hellblazer.lamina.cortical.laminart.LaminartC2bRedraw.Geo;
import com.hellblazer.lamina.cortical.laminart.LaminartCapability.C1Sample;
import com.hellblazer.lamina.cortical.laminart.LaminartCapability.C2a;
import com.hellblazer.lamina.cortical.laminart.LaminartCapability.Report;
import com.hellblazer.lamina.cortical.laminart.LaminartCapability.Setting;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.function.ToIntFunction;

import static com.hellblazer.lamina.cortical.laminart.KitSequential.CONTRASTS;
import static com.hellblazer.lamina.cortical.laminart.KitSequential.LOOKS;
import static com.hellblazer.lamina.cortical.laminart.LaminartCapability.pmap;
import static com.hellblazer.lamina.cortical.laminart.LaminartCapability.rng;
import static com.hellblazer.lamina.cortical.laminart.LaminartCapability.tCi;

/**
 * RDR-101 Step 9 (lamina-82r.14): the capability measures under the sequential rule of {@link KitSequential}, with a durable
 * per-look append and resume.
 *
 * <p>The output file holds one block per measure. A block is a header line (measure, setting, seed, r, rule), then, in the order a
 * run produces them, SAMPLE lines (one per stimulus, every value {@code %.9g}, a dropped arm {@code NR}), one DECISION line per look,
 * for C2b a PART0 block and a PARTIAL line after look 1's 0-degree arms, the report lines, and a closing DONE line. Each line is
 * appended before the next look starts.
 *
 * <p>Resume replays the run against the stored lines: a stored SAMPLE or PART0 line stands in for its stimulus (nothing is recomputed),
 * and every other line the run produces, which means every decision re-derived from the stored values, must equal the stored line
 * at that position. A mismatch, a stored line the run would not have written, or a header with another setting, seed or r refuses the
 * file ({@link Refused}). Values are taken back through their stored text, so an uninterrupted run and a resumed one decide on the same numbers.
 */
final class KitSequentialRun {

    private KitSequentialRun() {}

    /** The rule name written in headers. */
    static final String RULE = "sequential";

    /** The stored value of an arm that was not run: a NaN with a payload no computation produces, written as {@code NR}. */
    static final double NOT_RUN = Double.longBitsToDouble(0x7ff8dead00000001L);

    static boolean notRun(double v) { return Double.doubleToRawLongBits(v) == Double.doubleToRawLongBits(NOT_RUN); }

    static String fmt(double v) { return notRun(v) ? "NR" : String.format(Locale.ROOT, "%.9g", v); }

    static double parse(String s) { return s.equals("NR") ? NOT_RUN : Double.parseDouble(s); }

    /** A file the run will not continue from. */
    static final class Refused extends IllegalStateException {
        Refused(String m) { super(m); }
    }

    // ------------------------------------------------------------------ the row text

    /** A row's text: labelled groups of values, {@code label v v v label v ...}. */
    record Layout(String[] labels, int[] lens) {
        int width() { return Arrays.stream(lens).sum(); }

        String encode(double[] row) {
            if (row.length != width()) throw new IllegalArgumentException("row of " + row.length + " values for a layout of " + width());
            var sb = new StringBuilder();
            int o = 0;
            for (int g = 0; g < labels.length; g++) {
                if (g > 0) sb.append(' ');
                sb.append(labels[g]);
                for (int k = 0; k < lens[g]; k++) sb.append(' ').append(fmt(row[o++]));
            }
            return sb.toString();
        }

        double[] decode(String text) {
            String[] t = text.split(" ");
            double[] row = new double[width()];
            int p = 0, o = 0;
            try {
                for (int g = 0; g < labels.length; g++) {
                    if (!t[p++].equals(labels[g])) throw new Refused("expected label " + labels[g] + " in: " + text);
                    for (int k = 0; k < lens[g]; k++) row[o++] = parse(t[p++]);
                }
            } catch (ArrayIndexOutOfBoundsException | NumberFormatException e) {
                throw new Refused("malformed row: " + text);
            }
            if (p != t.length) throw new Refused("extra values in: " + text);
            return row;
        }

        /** The row as the file will hold it: through its text and back. */
        double[] canon(double[] row) { return decode(encode(row)); }
    }

    // ------------------------------------------------------------------ the log

    /**
     * The lines of one measure's block, stored and new. {@code file} null keeps everything in memory.
     */
    static final class Log {
        private final Path file;
        private final List<String> stored;
        private final boolean appendable;
        private int cursor;
        final List<String> all = new ArrayList<>();
        final boolean resumed;

        /** {@code appendable}: the block is the file's last, so new lines go at its end. */
        private Log(Path file, List<String> stored, boolean appendable) {
            this.file = file;
            this.stored = stored;
            this.appendable = appendable;
            this.resumed = !stored.isEmpty();
        }

        static String measureOf(String header) {
            for (String t : header.split(" ")) if (t.startsWith("measure=")) return t.substring(8);
            return "";
        }

        /** Opens the block of the header's measure, appending the header if the file has none for it. */
        static Log open(Path file, String header) {
            try {
                var stored = new ArrayList<String>();
                if (file != null && Files.exists(file)) {
                    String content = Files.readString(file, StandardCharsets.UTF_8);
                    int nl = content.lastIndexOf('\n');
                    if (nl + 1 < content.length()) { // a line cut short by a kill: drop it
                        content = content.substring(0, nl + 1);
                        Files.writeString(file, content, StandardCharsets.UTF_8);
                    }
                    var lines = new ArrayList<>(Arrays.asList(content.split("\n", -1)));
                    if (!lines.isEmpty() && lines.get(lines.size() - 1).isEmpty()) lines.remove(lines.size() - 1);
                    var starts = new ArrayList<Integer>();
                    for (int i = 0; i < lines.size(); i++) if (lines.get(i).startsWith("HEADER ")) starts.add(i);
                    if (!lines.isEmpty() && starts.isEmpty() || !starts.isEmpty() && starts.get(0) != 0) throw new Refused("the file has lines before its first header: " + file);
                    String measure = measureOf(header);
                    int found = -1;
                    boolean last = false;
                    for (int b = 0; b < starts.size(); b++) {
                        int end = b + 1 < starts.size() ? starts.get(b + 1) : lines.size();
                        boolean complete = end > starts.get(b) + 1 && lines.get(end - 1).startsWith("DONE ");
                        if (measureOf(lines.get(starts.get(b))).equals(measure)) {
                            if (!lines.get(starts.get(b)).equals(header)) {
                                throw new Refused("the file's header for " + measure + " differs from this run's:\n  file: " + lines.get(starts.get(b)) + "\n  run:  " + header);
                            }
                            if (b + 1 < starts.size() && !complete) throw new Refused("the block for " + measure + " is incomplete and not the last in " + file);
                            found = b;
                            last = b + 1 == starts.size();
                            stored.addAll(lines.subList(starts.get(b) + 1, end));
                        } else if (!complete && b + 1 == starts.size() && found < 0) {
                            throw new Refused("the last block (" + measureOf(lines.get(starts.get(b))) + ") is incomplete; resume it before starting " + measure);
                        }
                    }
                    if (found >= 0) {
                        var log = new Log(file, stored, last);
                        log.all.add(header);
                        return log;
                    }
                }
                if (file != null) Files.writeString(file, header + "\n", StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
                var log = new Log(file, stored, true);
                log.all.add(header);
                return log;
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }

        /** The run produces {@code line}: it must be the stored line at this position, or the next line of a fresh tail, which is appended. */
        void emit(String line) {
            if (cursor < stored.size()) {
                if (!stored.get(cursor).equals(line)) {
                    throw new Refused("stored line " + (cursor + 1) + " of the block differs from the one re-derived:\n  stored:     " + stored.get(cursor) + "\n  re-derived: " + line);
                }
                cursor++;
            } else if (file != null) {
                if (!appendable) throw new Refused("the block is complete and not the last of the file; the run produced a line it does not hold: " + line);
                try {
                    Files.writeString(file, line + "\n", StandardCharsets.UTF_8, StandardOpenOption.APPEND);
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            }
            all.add(line);
        }

        /**
         * The rows of stimuli {@code from} to {@code to - 1} under {@code tag}: stored ones first, then the rest from {@code batch} (given the
         * missing indices in order), each appended as it is taken. Returns the rows as the file holds them.
         */
        double[][] rows(String tag, Layout lay, int from, int to, Function<List<Integer>, List<double[]>> batch) {
            double[][] out = new double[to - from][];
            int i = from;
            while (i < to && cursor < stored.size()) {
                String prefix = tag + " " + i + " ";
                String line = stored.get(cursor);
                if (!line.startsWith(prefix)) throw new Refused("stored line " + (cursor + 1) + " of the block is not " + prefix.trim() + ": " + line);
                out[i - from] = lay.decode(line.substring(prefix.length()));
                all.add(line);
                cursor++;
                i++;
            }
            if (i < to) {
                var idx = new ArrayList<Integer>();
                for (int k = i; k < to; k++) idx.add(k);
                var got = batch.apply(idx);
                for (int k = 0; k < idx.size(); k++) {
                    String text = lay.encode(got.get(k));
                    emit(tag + " " + idx.get(k) + " " + text);
                    out[idx.get(k) - from] = lay.decode(text);
                }
            }
            return out;
        }

        /** The run is over: nothing stored may be left unread. */
        void finish() {
            if (cursor < stored.size()) throw new Refused("the block holds " + (stored.size() - cursor) + " more lines than the run produces, from: " + stored.get(cursor));
        }
    }

    static String header(String measure, Setting st, long seed, double r) {
        return String.format(Locale.ROOT, "HEADER measure=%s setting=%s seed=%d r=%s rule=%s", measure, st, seed, Double.isNaN(r) ? "NA" : fmt(r), RULE);
    }

    private static Report report(Log log, boolean met) {
        var rep = new Report();
        rep.sb.append(String.join("\n", log.all)).append('\n');
        rep.met = met;
        return rep;
    }

    // ------------------------------------------------------------------ pass proportions (C1 by family, C2a)

    /** One family of pass flags: its sampler returns the stimuli's rows (a batch over indices), {@code pass} reads a row. */
    record Family(String name, Layout layout, ToIntFunction<double[]> pass, Function<List<Integer>, List<double[]>> batch) {}

    record Outcome(String name, List<double[]> rows, int pass, Decision decision) {}

    /** Each family in turn through the looks, curtailed; a decision line after each look. */
    static List<Outcome> proportions(Log log, String measure, List<Family> fams) {
        var out = new ArrayList<Outcome>();
        for (var f : fams) {
            var rows = new ArrayList<double[]>();
            Decision d = Decision.CONTINUE;
            int pass = 0;
            for (int k = 0; k < LOOKS.length && d == Decision.CONTINUE; k++) {
                int n = LOOKS[k];
                rows.addAll(Arrays.asList(log.rows("SAMPLE " + measure + " " + f.name(), f.layout(), rows.size(), n, f.batch())));
                pass = 0;
                for (var r : rows) pass += f.pass().applyAsInt(r);
                d = KitSequential.proportion(pass, n);
                log.emit(String.format(Locale.ROOT, "DECISION %s %s look=%d n=%d pass=%d state=%s", measure, f.name(), k + 1, n, pass, d));
            }
            out.add(new Outcome(f.name(), rows, pass, d));
        }
        return out;
    }

    private static String familyLine(String name, int pass, int n) {
        double lo = LaminartCapability.cpLower(pass, n);
        return String.format(Locale.ROOT, "  %-9s pass %d/%d, exact 95%% lower bound %.3f -> %s", name, pass, n, lo, lo >= LaminartCapability.P_LOWER ? "met" : "NOT met");
    }

    private static final Layout C1_LAYOUT = new Layout(new String[] {"pass", "endMax", "t", "conv"}, new int[] {1, 1, 1, 1});

    private static double[] c1Row(C1Sample s) { return new double[] {s.pass() ? 1 : 0, s.endMax(), s.t(), s.converged() ? 1 : 0}; }

    static Report c1(Setting st, long seed, int threads, Path out) {
        var fams = new ArrayList<Family>();
        String[] names = {"speckle", "strip", "offset", "decay"};
        for (int f = 0; f < 4; f++) {
            final int fam = f;
            Function<Integer, C1Sample> s = switch (f) {
                case 0 -> i -> LaminartCapabilityKit.c1Start(st, 0, seed, i);
                case 1 -> i -> LaminartCapabilityKit.c1Start(st, 1, seed, i);
                case 2 -> i -> LaminartCapabilityKit.c1Offset(st, seed, i);
                default -> i -> LaminartCapabilityKit.c1Decay(st, seed, i);
            };
            fams.add(new Family(names[fam], C1_LAYOUT, r -> (int) r[0], idx -> pmap(idx, i -> c1Row(s.apply(i)), threads)));
        }
        return c1(out, st, seed, fams);
    }

    /** C1 over the given families (the four of the kit, in order); the sampler is a parameter so a test can script it. */
    static Report c1(Path out, Setting st, long seed, List<Family> fams) {
        var log = Log.open(out, header("c1", st, seed, Double.NaN));
        log.emit(String.format(Locale.ROOT, "C1 stable rest on the kit under the sequential rule (looks at n = 8, 16, 24, 36; curtailment), setting %s", st));
        var res = proportions(log, "c1", fams);
        boolean met = true;
        for (var o : res) {
            log.emit(familyLine(o.name(), o.pass(), o.rows().size()));
            met &= o.decision() == Decision.MET;
        }
        log.emit("C1 " + (met ? "MET" : "NOT MET"));
        log.emit("DONE c1");
        log.finish();
        return report(log, met);
    }

    private static final Layout C2A_LAYOUT = new Layout(new String[] {"gap", "g", "I", "lineV2", "gapV2", "gapV1", "outV1", "outV2", "present", "filled", "noSpread"},
                                                        new int[] {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1});

    private static double[] c2aRow(C2a r) {
        return new double[] {r.gap() ? 1 : 0, r.gapLen(), r.strength(), r.lineV2(), r.gapV2(), r.gapV1(), r.outsideV1(), r.outsideV2(), r.present() ? 1 : 0,
                             r.filled() ? 1 : 0, r.noSpread() ? 1 : 0};
    }

    private static C2a c2aOf(double[] r) {
        return new C2a(r[0] == 1, (int) r[1], r[2], r[3], r[4], r[5], r[6], r[7], r[8] == 1, r[9] == 1, r[10] == 1);
    }

    static Report c2a(Setting st, long seed, int threads, Path out) {
        return c2a(out, st, seed, new Family("joint", C2A_LAYOUT, r -> c2aOf(r).pass() ? 1 : 0,
                                             idx -> pmap(idx, i -> c2aRow(LaminartCapabilityKit.c2aSample(st, seed, i)), threads)));
    }

    static Report c2a(Path out, Setting st, long seed, Family fam) {
        var log = Log.open(out, header("c2a", st, seed, Double.NaN));
        log.emit(String.format(Locale.ROOT, "C2a contour completion on a line, kit, sequential rule (curtailment), setting %s", st));
        var o = proportions(log, "c2a", List.of(fam)).get(0);
        var res = o.rows().stream().map(KitSequentialRun::c2aOf).toList();
        log.emit(String.format(Locale.ROOT, "  line interior V2 plane 1: %s", tCi(res.stream().mapToDouble(C2a::lineV2).toArray())));
        log.emit(String.format(Locale.ROOT, "  gap middle V2 plane 1:    %s", tCi(res.stream().filter(C2a::gap).mapToDouble(C2a::gapV2).toArray())));
        log.emit(String.format(Locale.ROOT, "  parts: present %d/%d, filled %d/%d, no spread %d/%d", res.stream().filter(C2a::present).count(), res.size(),
                               res.stream().filter(C2a::filled).count(), res.stream().filter(C2a::gap).count(), res.stream().filter(C2a::noSpread).count(), res.size()));
        log.emit(familyLine("joint", o.pass(), res.size()));
        boolean met = o.decision() == Decision.MET;
        log.emit("C2a " + (met ? "MET" : "NOT MET"));
        log.emit("DONE c2a");
        log.finish();
        return report(log, met);
    }

    // ------------------------------------------------------------------ C2b

    /** One circuit settle of the C2b stimulus: {@link LaminartC2bRedraw#one}'s result for (stimulus, beta index, staggered arm). */
    interface JobSource { double[] job(int stim, int beta, boolean staggered); }

    /** The covariates of a stimulus for the ANCOVA diagnostic: strength and the distractor count. */
    interface Covariates { double[] at(int stim); }

    static Layout c2bLayout(int planes) {
        return new Layout(new String[] {"gainV2", "deltaV2", "gainV1", "planes"}, new int[] {3, 3, 3, 6 * planes});
    }

    private static final int BETAS = LaminartC2bRedraw.BETAS.length;

    /** The rows of the given stimuli with the arms in {@code arms} run; columns of the other arms are {@link #NOT_RUN} (or copied from {@code base}). */
    private static List<double[]> c2bRows(List<Integer> idx, boolean[] arms, double[][] base, int planes, JobSource src, int threads) {
        var jobs = new ArrayList<int[]>();
        for (int i : idx) for (int b = 0; b < BETAS; b++) if (arms[b]) for (int a = 0; a < 2; a++) jobs.add(new int[] {i, b, a});
        var done = pmap(jobs, jb -> src.job(jb[0], jb[1], jb[2] == 1), threads);
        int width = 9 + 6 * planes;
        var out = new ArrayList<double[]>();
        int p = 0;
        for (int i : idx) {
            double[] r = new double[width];
            if (base != null) System.arraycopy(base[i], 0, r, 0, width);
            else Arrays.fill(r, NOT_RUN);
            for (int b = 0; b < BETAS; b++) {
                if (!arms[b]) continue;
                LaminartC2bRedraw.fillBeta(r, b, done.get(p), done.get(p + 1), planes);
                p += 2;
            }
            out.add(r);
        }
        return out;
    }

    /** A stored row must hold a value in every column of the arms the run needed and {@code NR} in the others. */
    private static void checkArms(double[][] rows, boolean[] arms, int planes, String what) {
        for (int i = 0; i < rows.length; i++) {
            for (int b = 0; b < BETAS; b++) {
                for (int c : LaminartC2bRedraw.betaColumns(b, planes)) {
                    if (notRun(rows[i][c]) == arms[b]) throw new Refused(what + " row " + i + ": beta " + (int) LaminartC2bRedraw.BETAS[b] + (arms[b] ? " should have run and is NR" : " was dropped and has a value"));
                }
            }
        }
    }

    private static double[] contrast(List<double[]> rows, int j, int n) {
        int[] cols = switch (j) {
            case 0 -> new int[] {0};
            case 1 -> new int[] {0, 1};
            default -> new int[] {1, 2};
        };
        double[] x = new double[n];
        for (int i = 0; i < n; i++) {
            double[] r = rows.get(i);
            for (int c : cols) if (notRun(r[c])) throw new Refused("contrast " + CONTRASTS[j] + " needs a dropped arm at stimulus " + i);
            x[i] = j == 0 ? r[0] : j == 1 ? r[0] - r[1] : r[1] - r[2];
        }
        return x;
    }

    /** How and at which look a contrast was decided (index into {@link KitSequential#LOOKS}). */
    private record Settled(State state, int look) {}

    /** True where the first {@code n} rows hold a value in every column the contrast {@code j} reads. */
    private static boolean ran(List<double[]> rows, int j, int n) {
        int[] cols = j == 0 ? new int[] {0} : j == 1 ? new int[] {0, 1} : new int[] {1, 2};
        for (int i = 0; i < n; i++) for (int c : cols) if (notRun(rows.get(i)[c])) return false;
        return true;
    }

    /** The look at which a contrast is read in the record: the stopping look if its arms ran for all of its stimuli, else the latest earlier look at which they had. */
    private static int readLook(List<double[]> rows, int j, int lastLook) {
        for (int m = lastLook; m > 0; m--) if (ran(rows, j, LOOKS[m])) return m;
        return 0;
    }

    /**
     * C2b under the sequential rule: looks at 8, 16, 24, 36, each contrast its own boundary and futility test, arms dropped once no
     * undecided contrast needs them. Look 1 is {@link KitSequential#lookOne}: the 0-degree arms of all eight stimuli first (a PART0 line each),
     * the PARTIAL line (g0, t0, CP0 and gain(0)'s state), and, unless gain(0) is decided not met there, the 30- and 60-degree arms, the reversal
     * check and the go/no-go on E = r g0 against 0.488 s_hat (a GONOGO line), then the look's DECISION line.
     *
     * <p>At the stop every contrast gets one record line (RDR-101, Failure readings): its state and, where its arms ran, its mean, s_k, t, interval at the
     * look's multiplier and MDE_k = 0.488 s_k, read at the stopping look (or the latest earlier look at which its arms had run); a contrast whose
     * arms never ran is "not run". The lines are derived from the stored rows, so a resumed run writes the same text. A NaN or infinite gain
     * is refused ({@link KitSequential#lookOne}, {@link KitSequential#look}), never read as a pass.
     *
     * @param r the V2 ratio (C30 - C60) / C0 of Step 4, the go/no-go's; it must be given (NaN is refused)
     * @param covariates the ANCOVA diagnostic's covariates, null for none
     * @param muCount the population mean of the second covariate
     */
    static Report c2b(Path out, String measure, String title, Setting st, long seed, double r, int threads, JobSource src, Covariates covariates, double muCount) {
        if (Double.isNaN(r)) throw new Refused("C2b's go/no-go needs r (the V2 ratio of Step 4); none was given");
        var log = Log.open(out, header(measure, st, seed, r));
        log.emit(String.format(Locale.ROOT, "C2b %s under the sequential rule (looks at n = 8, 16, 24, 36), kit, setting %s, seed %d", title, st, seed));
        int planes = st.orientations();
        var lay = c2bLayout(planes);
        var states = new State[] {State.UND, State.UND, State.UND};
        var settled = new Settled[3];
        var rows = new ArrayList<double[]>();
        boolean met = false;
        int lastLook = -1;
        double[] lastCp = null;
        KitSequential.LookOne lookOne = null;
        for (int k = 0; k < LOOKS.length; k++) {
            int n = LOOKS[k];
            boolean[] arms = KitSequential.armsNeeded(states);
            State[] after;
            double[] t = new double[3];
            double[] cp;
            boolean stop, allMet;
            Arrays.fill(t, Double.NaN);
            if (k == 0) {
                var arm0 = new boolean[] {true, false, false};
                var rest = new boolean[] {false, true, true};
                double[][][] part = new double[1][][], fresh = new double[1][][];
                lookOne = KitSequential.lookOne(() -> {
                    part[0] = log.rows("PART0 " + measure, lay, 0, n, idx -> c2bRows(idx, arm0, null, planes, src, threads));
                    checkArms(part[0], arm0, planes, "PART0");
                    double[] g0 = new double[n];
                    for (int i = 0; i < n; i++) g0[i] = part[0][i][0];
                    return g0;
                }, first -> log.emit(String.format(Locale.ROOT, "PARTIAL %s look=1 n=%d g0=%s t0=%s cp0=%s gain0=%s", measure, n, fmt(first.g0()), fmt(first.t0()),
                                                   fmt(first.cp0()), first.state())), () -> {
                    fresh[0] = log.rows("SAMPLE " + measure, lay, 0, n, idx -> c2bRows(idx, rest, part[0], planes, src, threads));
                    checkArms(fresh[0], arms, planes, "SAMPLE");
                    double[] g30 = new double[n], g60 = new double[n];
                    for (int i = 0; i < n; i++) {
                        g30[i] = fresh[0][i][1];
                        g60[i] = fresh[0][i][2];
                    }
                    return new double[][] {g30, g60};
                }, r);
                rows.addAll(Arrays.asList(fresh[0] != null ? fresh[0] : part[0]));
                after = lookOne.states();
                t = lookOne.t();
                cp = lookOne.cp();
                stop = lookOne.stop();
                allMet = lookOne.met();
                if (!Double.isNaN(lookOne.e())) {
                    log.emit(String.format(Locale.ROOT, "GONOGO %s look=1 n=%d g0=%s r=%s e=%s shat=%s mde1=%s result=%s", measure, n, fmt(lookOne.first().g0()), fmt(r), fmt(lookOne.e()),
                                           fmt(lookOne.sHat()), fmt(lookOne.mde1()), lookOne.outcome() == KitSequential.Outcome.CONTINUE ? "GO" : "NO_GO"));
                }
            } else {
                int from = rows.size();
                double[][] fresh = log.rows("SAMPLE " + measure, lay, from, n, idx -> c2bRows(idx, arms, null, planes, src, threads));
                checkArms(fresh, arms, planes, "SAMPLE");
                rows.addAll(Arrays.asList(fresh));
                for (int j = 0; j < 3; j++) if (!states[j].decided()) t[j] = KitSequential.pairedT(contrast(rows, j, n), n);
                var res = KitSequential.look(states, t, k);
                after = res.states();
                cp = res.cp();
                stop = res.stop();
                allMet = res.met();
            }
            var sb = new StringBuilder(String.format(Locale.ROOT, "DECISION %s look=%d n=%d", measure, k + 1, n));
            for (int j = 0; j < 3; j++) {
                if (states[j].decided()) sb.append(String.format(Locale.ROOT, " | %s held=%s", CONTRASTS[j], states[j]));
                else if (after[j] == State.NOT_RUN) sb.append(String.format(Locale.ROOT, " | %s state=%s", CONTRASTS[j], after[j]));
                else sb.append(String.format(Locale.ROOT, " | %s t=%s c=%s cp=%s state=%s", CONTRASTS[j], fmt(t[j]), fmt(KitSequential.T_BOUND[k]),
                                             Double.isNaN(cp[j]) ? "-" : fmt(cp[j]), after[j]));
                if (!states[j].decided() && after[j].decided() && after[j] != State.NOT_RUN) settled[j] = new Settled(after[j], k);
            }
            log.emit(sb.toString());
            states = after;
            lastLook = k;
            lastCp = cp;
            if (stop) {
                met = allMet;
                break;
            }
        }
        log.emit(String.format(Locale.ROOT, "  stopped at look %d (n = %d), boundary %s, conditional powers %s", lastLook + 1, LOOKS[lastLook], fmt(KitSequential.T_BOUND[lastLook]),
                               Arrays.stream(lastCp).mapToObj(v -> Double.isNaN(v) ? "-" : fmt(v)).toList()));
        if (lastLook == 0) log.emit("  look 1: " + lookOne.reading());
        if (lastLook == 0 && lookOne.outcome() == KitSequential.Outcome.NOT_RUN_AT_ADEQUATE_POWER) {
            log.emit(String.format(Locale.ROOT, "  C2b not run at adequate power: g0 %s, r %s, E %s, s_hat %s, MDE_1 %s; no verdict on C2b", fmt(lookOne.first().g0()), fmt(r), fmt(lookOne.e()),
                                   fmt(lookOne.sHat()), fmt(lookOne.mde1())));
        }
        // Every contrast, at the stopping look where its arms ran: its state, mean, s_k (SD of its per-stimulus differences, n_k - 1 df),
        // interval at that look's multiplier and MDE_k = 0.488 s_k (RDR-101, Failure readings). All derived from the stored rows.
        for (int j = 0; j < 3; j++) {
            if (states[j] == State.NOT_RUN) {
                log.emit(String.format(Locale.ROOT, "  %-9s not run (its arms were not run)", CONTRASTS[j]));
                continue;
            }
            var s = settled[j];
            int m = readLook(rows, j, lastLook), nj = LOOKS[m];
            double[] x = contrast(rows, j, nj);
            double mean = Arrays.stream(x).average().orElse(Double.NaN), sk = KitSequential.sd(x, nj), c = KitSequential.T_BOUND[m];
            double half = c * sk / Math.sqrt(nj);
            String verdict = s == null ? "undecided when C2b stopped"
                    : s.state() == State.NOT_ABOVE_ZERO ? KitSequential.GAIN0_NOT_ABOVE_ZERO
                    : String.format(Locale.ROOT, "%s at look %d (n = %d)", s.state(), s.look() + 1, LOOKS[s.look()]);
            log.emit(String.format(Locale.ROOT, "  %-9s %s: read at look %d (n = %d), mean %s, s_k %s, t %s, boundary %s, interval [%s, %s], MDE_k %s", CONTRASTS[j], verdict, m + 1, nj,
                                   fmt(mean), fmt(sk), fmt(KitSequential.pairedT(x, nj)), fmt(c), fmt(mean - half), fmt(mean + half), fmt(KitSequential.MDE_FACTOR * sk)));
            if (covariates != null) {
                double[] cs = new double[nj], cc = new double[nj];
                for (int i = 0; i < nj; i++) {
                    double[] cv = covariates.at(i);
                    cs[i] = cv[0];
                    cc[i] = cv[1];
                }
                var a = KitSequential.ancova(x, cs, cc, KitSequential.STRENGTH_MEAN, muCount);
                log.emit(String.format(Locale.ROOT, "  %-9s ANCOVA (diagnostic, no role in any decision): adjusted %s [%s, %s], df %d", CONTRASTS[j], fmt(a.adjusted()), fmt(a.lo()), fmt(a.hi()), a.df()));
            }
        }
        boolean noGo = lastLook == 0 && lookOne.outcome() == KitSequential.Outcome.NOT_RUN_AT_ADEQUATE_POWER;
        log.emit(String.format(Locale.ROOT, "C2b %s %s", title, met ? "MET" : noGo ? "NOT RUN AT ADEQUATE POWER (no verdict)" : "NOT MET"));
        log.emit("DONE " + measure);
        log.finish();
        return report(log, met);
    }

    /** The production C2b: the circuit settles of {@link LaminartC2bRedraw#one} and the recipe's covariates (ANCOVA only at the original scale, where the count's mean is stored). */
    static Report c2b(Geo g, Setting st, long seed, double r, int threads, Path out) {
        String measure = g == LaminartC2bRedraw.DOUBLED ? "c2b2" : "c2b3";
        boolean original = g == LaminartC2bRedraw.ORIGINAL;
        return c2b(out, measure, g.name(), st, seed, r, threads, (i, b, s) -> LaminartC2bRedraw.one(g, st, seed, i, b, s),
                   original ? i -> covariates(g, seed, i) : null, KitSequential.DISTRACTOR_COUNT_MEAN_ORIGINAL);
    }

    /** Strength, and the number of distractor centres within 12 cells of a path centre, of stimulus {@code i}: the recipe generator, no circuit. */
    static double[] covariates(Geo g, long seed, int i) {
        var rc = LaminartC2bRedraw.recipe(g, rng(seed, i));
        return new double[] {rc.strength(), distractorsNearPath(rc)};
    }

    static final double NEAR = 12;

    static int distractorsNearPath(LaminartC2bRedraw.Recipe rc) {
        int count = 0;
        for (var d : rc.distractors()) {
            boolean near = false;
            for (var p : rc.path()) near |= Math.hypot(d.row() - p.row(), d.col() - p.col()) <= NEAR;
            if (near) count++;
        }
        return count;
    }
}
