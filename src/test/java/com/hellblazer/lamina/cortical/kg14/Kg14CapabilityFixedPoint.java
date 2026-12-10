// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.kg14.Kg14CapabilityLearned.Score;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * lamina-63u, the fixed-point diagnostic. Where does learning fail: in the search, or in the law and the working-memory gradient?
 * The question is answered by building the weights KG14's eq 12 instar law converges to when every list is taught to its own chunk
 * (teacher forcing) and scoring them with {@link Kg14CapabilityLearned#score} against the same bar. No main code is touched; no
 * remedy is tried.
 *
 * <p>Working memory (x, y, Z of eqs 2, 3, 7) does not depend on the weights or on c, so the item activity x(t) a list produces is the
 * same in every field. The window of a list's learning trial is the printed protocol's: from rest to its crossing plus
 * {@link Kg14LearningProtocol#POST_CROSSING} time units, the crossing taken in the structured W(0) field (the trial the own chunk
 * would have had as winner). Within that window eq 12 for chunk J reads
 * {@code dW_iJ/dt = alpha g_J(t) [(1 - W_iJ) x_i - W_iJ sum_{k != i} x_k] = alpha g_J(t) X(t) [x_i/X - W_iJ]}, the sum over every item;
 * only chunk J's taps move during list J (the other chunks' weights for that list are not learned), so the lists do not interact
 * and the iteration is one chunk at a time, in double, explicit Euler at the kit's step, from the random W(0) of the failed runs.
 *
 * <ul>
 *   <li>A, gate clamped: {@code g_J = 1} over the window. The fixed point is {@code integral g x_i / integral g X}.</li>
 *   <li>B, gate real: {@code g_J = f(c_J(t))}, eq 9, c_J the own chunk's activity in the structured field's trial of the list.</li>
 *   <li>C1: {@code W_iJ = x_i/X}, x at the end of list J's presentation (last pulse's edge).</li>
 *   <li>C2: {@code W_iJ = x_i/X}, x at the structured field's crossing for list J.</li>
 * </ul>
 * Passes repeat until the largest relative change of any tap in a pass is below {@link #TOL}. For A the closed form (the affine pass map's
 * fixed point) is computed and reported beside the iteration.
 */
public final class Kg14CapabilityFixedPoint {

    static final double DT = Kg14Capability.DT;
    static final double TOL = 1e-4;
    static final int MAX_PASSES = 100_000;

    private Kg14CapabilityFixedPoint() {}

    /** The working-memory record of every list's trial in the structured field. */
    record Wm(int[] cross, int[] end, int[] presEnd, float[][][] x, double[][] gate, double[][] xzPres, double[][] xPres, double[][] xCross) {}

    static Wm trajectories(Kg14Description st) {
        int nc = st.chunkCount(), n = st.items();
        int[][] lists = st.orders();
        Kg14Circuit circuit = new Kg14Circuit(st, nc, Kg14Selection.sizeNormalized());
        circuit.reset();
        Arrays.fill(circuit.input(), 0f);
        int steps = Kg14Protocol.steps(DT), post = Kg14Capability.postSteps(DT);
        double period = (double) Kg14Params.ALPHA + Kg14Params.BETA;
        int[] cross = new int[nc], end = new int[nc], presEnd = new int[nc];
        List<float[]>[] xs = new List[nc];
        List<Double>[] gs = new List[nc];
        double[][] xzPres = new double[nc][], xPres = new double[nc][], xCross = new double[nc][];
        for (int b = 0; b < nc; b++) {
            cross[b] = -1;
            presEnd[b] = (int) Math.round(((lists[b].length - 1) * period + Kg14Params.ALPHA) / DT);
            end[b] = steps;
            xs[b] = new ArrayList<>();
            gs[b] = new ArrayList<>();
        }
        double half = (double) Kg14Params.F0 * Kg14Params.F0;
        for (int s = 0; s < steps; s++) {
            int open = 0;
            for (int b = 0; b < nc; b++) {
                Kg14Protocol.write(lists[b], s, DT, circuit.input(), n, b, nc);
                if (s < end[b]) {
                    open++;
                    float[] xv = new float[n];
                    for (int i = 0; i < n; i++) {
                        xv[i] = circuit.x(i, b);
                    }
                    xs[b].add(xv);
                    double c = circuit.c(b, b); // the own chunk's activity, the state the law reads
                    gs[b].add(c > 0 ? c * c / (c * c + half) : 0.0);
                    if (s == presEnd[b]) {
                        xzPres[b] = new double[n];
                        xPres[b] = new double[n];
                        for (int i = 0; i < n; i++) {
                            xzPres[b][i] = (double) circuit.x(i, b) * circuit.z(i, b);
                            xPres[b][i] = circuit.x(i, b);
                        }
                    }
                }
            }
            if (open == 0) {
                break;
            }
            circuit.step((float) DT);
            for (int b = 0; b < nc; b++) {
                if (cross[b] >= 0) {
                    continue;
                }
                float max = circuit.c(0, b);
                for (int j = 1; j < nc; j++) {
                    max = Math.max(max, circuit.c(j, b));
                }
                if (max > Kg14Params.THRESHOLD) {
                    cross[b] = s + 1;
                    end[b] = Math.max(s + 1 + post, presEnd[b] + 1);
                    xCross[b] = new double[n];
                    for (int i = 0; i < n; i++) {
                        xCross[b][i] = circuit.x(i, b);
                    }
                }
            }
        }
        float[][][] x = new float[nc][][];
        double[][] gate = new double[nc][];
        for (int b = 0; b < nc; b++) {
            if (cross[b] < 0 || xPres[b] == null || xCross[b] == null) {
                throw new IllegalStateException("list " + b + ": no crossing or no presentation end recorded");
            }
            x[b] = xs[b].toArray(float[][]::new);
            gate[b] = gs[b].stream().mapToDouble(Double::doubleValue).toArray();
            if (x[b].length != end[b]) {
                throw new IllegalStateException("list " + b + ": recorded " + x[b].length + " steps, window " + end[b]);
            }
        }
        return new Wm(cross, end, presEnd, x, gate, xzPres, xPres, xCross);
    }

    /** One pass of eq 12 on chunk J's taps over the window, explicit Euler in double, in place. */
    static void pass(double[] w, int[] set, float[][] x, double[] gate, double alpha) {
        for (int s = 0; s < x.length; s++) {
            double total = 0;
            for (float v : x[s]) {
                total += v;
            }
            double k = DT * alpha * gate[s];
            if (k == 0) {
                continue;
            }
            for (int p = 0; p < set.length; p++) {
                double xi = x[s][set[p]];
                w[p] += k * (xi * (1 - w[p]) - w[p] * (total - xi));
            }
        }
    }

    /** What the iteration of one chunk left. */
    record Fixed(double[] w, int passes, double lastChange, double[] closed) {}

    static Fixed iterate(double[] w0, int[] set, float[][] x, double[] gate, double alpha) {
        double[] w = w0.clone();
        int passes = 0;
        double change = Double.POSITIVE_INFINITY;
        while (change >= TOL && passes < MAX_PASSES) {
            double[] before = w.clone();
            pass(w, set, x, gate, alpha);
            passes++;
            change = 0;
            for (int p = 0; p < w.length; p++) {
                change = Math.max(change, Math.abs(w[p] - before[p]) / Math.max(Math.abs(before[p]), 1e-12));
            }
        }
        // closed form: one pass is W -> A W + B per tap (taps are independent given x and g)
        double[] b = new double[w.length], a1 = new double[w.length];
        pass(b, set, x, gate, alpha);
        Arrays.fill(a1, 1.0);
        pass(a1, set, x, gate, alpha);
        double[] closed = new double[w.length];
        for (int p = 0; p < w.length; p++) {
            double a = a1[p] - b[p];
            closed[p] = b[p] / (1 - a);
        }
        return new Fixed(w, passes, change, closed);
    }

    // ------------------------------------------------------------------------------------------ the four fields

    record Field(String name, Kg14Description description, int maxPasses, double maxChange, double maxClosedGap) {}

    static Kg14Description dense(Kg14Description st, double[][] perChunk) {
        int nc = st.chunkCount(), n = st.items();
        float[] w = new float[n * nc];
        int[][] sets = st.sets();
        for (int j = 0; j < nc; j++) {
            for (int p = 0; p < sets[j].length; p++) {
                w[sets[j][p] * nc + j] = (float) perChunk[j][p];
            }
        }
        return new Kg14Description(n, sets, st.orders(), w, st.params());
    }

    static Field iterated(String name, Kg14Description st, Kg14Description start, Wm wm, boolean clamped, double alpha) {
        int nc = st.chunkCount();
        int[][] sets = st.sets();
        float[] w0 = start.w();
        double[][] out = new double[nc][];
        int maxPasses = 0;
        double maxChange = 0, maxGap = 0;
        for (int j = 0; j < nc; j++) {
            double[] init = new double[sets[j].length];
            for (int p = 0; p < init.length; p++) {
                init[p] = w0[sets[j][p] * nc + j];
            }
            double[] gate = clamped ? ones(wm.x()[j].length) : wm.gate()[j];
            Fixed f = iterate(init, sets[j], wm.x()[j], gate, alpha);
            out[j] = f.w();
            maxPasses = Math.max(maxPasses, f.passes());
            maxChange = Math.max(maxChange, f.lastChange());
            for (int p = 0; p < init.length; p++) {
                maxGap = Math.max(maxGap, Math.abs(f.w()[p] - f.closed()[p]) / f.closed()[p]);
            }
        }
        return new Field(name, dense(st, out), maxPasses, maxChange, maxGap);
    }

    static Field direct(String name, Kg14Description st, double[][] x) {
        int nc = st.chunkCount();
        int[][] sets = st.sets();
        double[][] out = new double[nc][];
        for (int j = 0; j < nc; j++) {
            double total = Arrays.stream(x[j]).sum();
            out[j] = new double[sets[j].length];
            for (int p = 0; p < sets[j].length; p++) {
                out[j][p] = x[j][sets[j][p]] / total;
            }
        }
        return new Field(name, dense(st, out), 0, 0, 0);
    }

    static double[] ones(int n) {
        double[] g = new double[n];
        Arrays.fill(g, 1.0);
        return g;
    }

    // ------------------------------------------------------------------------------------------ margins, drive, gradient

    record Margins(int size, int lists, double ownC, double mean, double median, double min, double p10, int negative, int notWinner, double[] perList) {}

    /** Own chunk's c minus the best other-order chunk of the same item set, at the readout, over lists of {@code size} items. */
    static Margins margins(Kg14Description field, int size) {
        int nc = field.chunkCount();
        int[][] sets = field.sets(), lists = field.orders();
        Kg14Circuit circuit = new Kg14Circuit(field, nc, Kg14Selection.sizeNormalized());
        Kg14Capability.Readout r = Kg14Capability.read(circuit, lists, DT, null);
        List<Double> m = new ArrayList<>();
        double ownC = 0;
        int negative = 0, notWinner = 0;
        for (int l = 0; l < nc; l++) {
            if (sets[l].length != size) {
                continue;
            }
            float best = Float.NEGATIVE_INFINITY;
            for (int p = 0; p < nc; p++) {
                if (p != l && Arrays.equals(sets[p], sets[l]) && r.c()[l][p] > best) {
                    best = r.c()[l][p];
                }
            }
            double margin = (double) r.c()[l][l] - best;
            m.add(margin);
            ownC += r.c()[l][l];
            negative += margin <= 0 ? 1 : 0;
            notWinner += Kg14Capability.argmax(r.c()[l]) != l ? 1 : 0;
        }
        double[] v = m.stream().mapToDouble(Double::doubleValue).toArray();
        double[] sorted = v.clone();
        Arrays.sort(sorted);
        double mean = Arrays.stream(v).average().orElse(Double.NaN);
        return new Margins(size, v.length, ownC / v.length, mean, sorted[sorted.length / 2], sorted[0], sorted[sorted.length / 10], negative, notWinner, v);
    }

    /** The bottom-up drive gap at the end of presentation: sum_i x_i Z_i W_iJ of the own chunk against the best other order of the set, as a fraction of the own drive. */
    static double[] driveGap(Kg14Description field, Wm wm, int size) {
        int nc = field.chunkCount(), n = field.items();
        int[][] sets = field.sets();
        float[] w = field.w();
        List<Double> gaps = new ArrayList<>();
        for (int l = 0; l < nc; l++) {
            if (sets[l].length != size) {
                continue;
            }
            double own = 0, best = Double.NEGATIVE_INFINITY;
            for (int p = 0; p < nc; p++) {
                if (!Arrays.equals(sets[p], sets[l])) {
                    continue;
                }
                double d = 0;
                for (int i = 0; i < n; i++) {
                    d += wm.xzPres()[l][i] * w[i * nc + p];
                }
                if (p == l) {
                    own = d;
                } else {
                    best = Math.max(best, d);
                }
            }
            gaps.add((own - best) / own);
        }
        return gaps.stream().mapToDouble(Double::doubleValue).toArray();
    }

    /** Per list size: the mean template by presentation position, the first-to-last ratio, the smallest adjacent gap, how many templates fall strictly along the list. */
    static String gradient(String label, Kg14Description field) {
        int nc = field.chunkCount();
        int[][] orders = field.orders();
        float[] w = field.w();
        StringBuilder b = new StringBuilder();
        b.append(String.format(Locale.ROOT, "  %s%n", label));
        for (int s = 2; s <= Kg14Params.MAX_LIST; s++) {
            double[] mean = new double[s];
            double ratio = 0, gapMin = Double.POSITIVE_INFINITY, gapMean = 0, cv = 0;
            int n = 0, monotone = 0;
            for (int j = 0; j < nc; j++) {
                if (orders[j].length != s) {
                    continue;
                }
                n++;
                double[] t = new double[s];
                double sum = 0;
                for (int q = 0; q < s; q++) {
                    t[q] = w[orders[j][q] * nc + j];
                    mean[q] += t[q];
                    sum += t[q];
                }
                ratio += t[0] / t[s - 1];
                boolean mono = true;
                double g = 0;
                for (int q = 0; q + 1 < s; q++) {
                    double gap = t[q] - t[q + 1];
                    gapMin = Math.min(gapMin, gap);
                    g += gap;
                    mono &= gap > 0;
                }
                gapMean += g / (s - 1);
                monotone += mono ? 1 : 0;
                double mu = sum / s, var = 0;
                for (double v : t) {
                    var += (v - mu) * (v - mu);
                }
                cv += Math.sqrt(var / s) / mu;
            }
            StringBuilder m = new StringBuilder();
            for (int q = 0; q < s; q++) {
                m.append(String.format(Locale.ROOT, "%s%.4f", q == 0 ? "" : " ", mean[q] / n));
            }
            b.append(String.format(Locale.ROOT, "    size %d (%d chunks): mean W by list position [%s]; mean first/last %.3f; mean adjacent gap %.4f, smallest %.5f; coefficient of variation %.3f; strictly decreasing along the list %d of %d%n",
                                   s, n, m, ratio / n, gapMean / n, gapMin, cv / n, monotone, n));
        }
        return b.toString();
    }

    /** The working-memory gradient itself: mean x_q/X by presentation position at the end of presentation, per size. */
    static String wmGradient(Kg14Description st, Wm wm) {
        int nc = st.chunkCount();
        int[][] orders = st.orders();
        StringBuilder b = new StringBuilder("  working memory x_q / X at the end of presentation (and x Z, normalized), mean by list position\n");
        for (int s = 2; s <= Kg14Params.MAX_LIST; s++) {
            double[] mx = new double[s], mz = new double[s];
            int n = 0;
            for (int j = 0; j < nc; j++) {
                if (orders[j].length != s) {
                    continue;
                }
                n++;
                double tx = Arrays.stream(wm.xPres()[j]).sum(), tz = Arrays.stream(wm.xzPres()[j]).sum();
                for (int q = 0; q < s; q++) {
                    mx[q] += wm.xPres()[j][orders[j][q]] / tx;
                    mz[q] += wm.xzPres()[j][orders[j][q]] / tz;
                }
            }
            StringBuilder m = new StringBuilder(), z = new StringBuilder();
            for (int q = 0; q < s; q++) {
                m.append(String.format(Locale.ROOT, "%s%.4f", q == 0 ? "" : " ", mx[q] / n));
                z.append(String.format(Locale.ROOT, "%s%.4f", q == 0 ? "" : " ", mz[q] / n));
            }
            b.append(String.format(Locale.ROOT, "    size %d: x/X [%s]; xZ/sum xZ [%s]%n", s, m, z));
        }
        return b.toString();
    }

    static String stats(String label, double[] v) {
        double[] s = v.clone();
        Arrays.sort(s);
        return String.format(Locale.ROOT, "%s: mean %.4f, median %.4f, min %.4f, 10th percentile %.4f, max %.4f", label, Arrays.stream(v).average().orElse(Double.NaN), s[s.length / 2], s[0], s[s.length / 10], s[s.length - 1]);
    }

    // ------------------------------------------------------------------------------------------ the run

    static void run(Path out, int seed, double alpha) throws IOException {
        Files.createDirectories(out);
        Kg14Description st = Kg14CapabilityLearned.structured(seed);
        Kg14Description start = Kg14CapabilityLearned.randomField(st, seed);
        long t0 = System.nanoTime();
        Wm wm = trajectories(st);
        StringBuilder b = new StringBuilder();
        b.append(String.format(Locale.ROOT, "seed %d, fixed-point diagnostic, alpha %s for the iteration (the fixed point does not depend on it), tolerance %.0e per pass; trajectories %.0f s%n", seed, alpha, TOL, (System.nanoTime() - t0) / 1e9));
        int[] cr = wm.cross();
        b.append(String.format(Locale.ROOT, "structured-field crossing (steps): min %d, max %d; windows (crossing + %d steps): max %d steps%n", Arrays.stream(cr).min().getAsInt(), Arrays.stream(cr).max().getAsInt(), Kg14Capability.postSteps(DT), Arrays.stream(wm.end()).max().getAsInt()));

        Score structuredScore = Kg14CapabilityLearned.score(st, seed, DT);
        List<Field> fields = new ArrayList<>();
        fields.add(iterated("A teacher-forced, gate clamped to 1 on the own chunk", st, start, wm, true, alpha));
        fields.add(iterated("B teacher-forced, gate f(c_J) of the structured trial", st, start, wm, false, alpha));
        double[][] xPres = wm.xPres(), xCross = wm.xCross();
        fields.add(direct("C1 W = x/X at the end of the list's presentation", st, xPres));
        fields.add(direct("C2 W = x/X at the structured crossing", st, xCross));

        b.append(Kg14CapabilityLearned.describe("structured W(0), reference", structuredScore));
        List<Kg14Description> descs = new ArrayList<>();
        List<String> names = new ArrayList<>();
        descs.add(st);
        names.add("structured W(0)");
        for (Field f : fields) {
            Score s = Kg14CapabilityLearned.score(f.description(), seed, DT);
            Kg14CapabilityLearned.Bar bar = Kg14CapabilityLearned.bar(s, structuredScore);
            b.append(Kg14CapabilityLearned.describe(f.name(), s));
            if (f.maxPasses() > 0) {
                b.append(String.format(Locale.ROOT, "  iteration: at most %d passes, last-pass relative change at most %.2e, gap to the closed form at most %.2e%n", f.maxPasses(), f.maxChange(), f.maxClosedGap()));
            }
            b.append(String.format(Locale.ROOT, "  bar: recognized %s, order %s, noise 20 %s, noise 30 %s -> %s%n", bar.recognized(), bar.order(), bar.noise20(), bar.noise30(), bar.met() ? "MET" : "NOT MET"));
            descs.add(f.description());
            names.add(f.name());
        }

        b.append("\nmargin at the readout, own chunk's c minus the best other-order chunk of the same item set (lists of 4 items, 120 lists; negative: a wrong order beat the own chunk)\n");
        List<Margins> m4 = new ArrayList<>();
        for (int k = 0; k < descs.size(); k++) {
            Margins m = margins(descs.get(k), 4);
            m4.add(m);
            b.append(String.format(Locale.ROOT, "  %-62s own c %.4f; margin mean %.4f, median %.4f, 10th pct %.4f, min %.4f; margin <= 0 on %d of %d; own chunk not the winner on %d%n", names.get(k), m.ownC(), m.mean(), m.median(), m.p10(), m.min(), m.negative(), m.lists(), m.notWinner()));
        }
        for (int s : new int[] {2, 3}) {
            b.append(String.format(Locale.ROOT, "margins for lists of %d items (mean margin, margin <= 0)%n", s));
            for (int k = 0; k < descs.size(); k++) {
                Margins m = margins(descs.get(k), s);
                b.append(String.format(Locale.ROOT, "  %-62s mean %.4f, min %.4f, <= 0 on %d of %d%n", names.get(k), m.mean(), m.min(), m.negative(), m.lists()));
            }
        }

        b.append("\nbottom-up drive gap at the end of presentation, (own - best other order) / own, sum_i x_i Z_i W_iJ over the chunks of one item set (lists of 4 items)\n");
        for (int k = 0; k < descs.size(); k++) {
            b.append("  ").append(stats(String.format(Locale.ROOT, "%-62s", names.get(k)), driveGap(descs.get(k), wm, 4))).append('\n');
        }

        b.append("\ngradient of the templates along the list (position 0 is the first item presented)\n");
        b.append(wmGradient(st, wm));
        for (int k = 0; k < descs.size(); k++) {
            b.append(gradient(names.get(k), descs.get(k)));
        }

        StringBuilder tsv = new StringBuilder("list\tsize\tstructured margin\tA margin\tB margin\tC1 margin\tC2 margin\n");
        int[][] sets = st.sets();
        int row = 0;
        for (int l = 0; l < st.chunkCount(); l++) {
            if (sets[l].length != 4) {
                continue;
            }
            tsv.append(l).append("\t4");
            for (Margins m : m4) {
                tsv.append(String.format(Locale.ROOT, "\t%.5f", m.perList()[row]));
            }
            tsv.append('\n');
            row++;
        }
        StringBuilder wts = new StringBuilder("chunk\tsize\titems in list order\tstructured W\tA W\tB W\tC1 W\tC2 W\n");
        for (int j = 0; j < st.chunkCount(); j += 1) {
            int[] o = st.orders()[j];
            wts.append(j).append('\t').append(o.length).append('\t').append(Arrays.toString(o));
            for (Kg14Description d : descs) {
                StringBuilder v = new StringBuilder();
                float[] w = d.w();
                for (int i : o) {
                    v.append(String.format(Locale.ROOT, "%s%.5f", v.length() == 0 ? "" : ",", w[i * st.chunkCount() + j]));
                }
                wts.append('\t').append(v);
            }
            wts.append('\n');
        }
        b.append(String.format(Locale.ROOT, "%ntotal %.0f s%n", (System.nanoTime() - t0) / 1e9));
        Files.writeString(out.resolve("fixed-point-seed" + seed + ".txt"), b.toString());
        Files.writeString(out.resolve("margins4-seed" + seed + ".tsv"), tsv.toString());
        Files.writeString(out.resolve("templates-seed" + seed + ".tsv"), wts.toString());
        System.out.print(b);
    }

    /** {@code <out> <seed> <alpha>}. */
    public static void main(String[] args) throws IOException {
        if (args.length != 3) {
            System.err.println("usage: <out> <seed> <alpha>");
            System.exit(2);
        }
        run(Path.of(args[0]), Integer.parseInt(args[1]), Double.parseDouble(args[2]));
    }
}
