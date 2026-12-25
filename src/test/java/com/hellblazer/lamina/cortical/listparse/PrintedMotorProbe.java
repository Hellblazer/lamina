// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

/**
 * Why the printed LIST PARSE motor repeats the list (lamina-tj7.13): the printed store (eqs 2 and 3, chunks inert) and motor
 * (eqs 9 to 21, {@link MotorEquations}) in double, at three step sizes, with a cut that sets small plan cells to zero and with
 * the leak of the printed gate removed. The question and expectation are in
 * docs/list-parse/performance/perseveration/expectation.md. Arguments: the output directory.
 */
final class PrintedMotorProbe {

    private static final String RK4 = "print-rk4";
    private static final int IOI = 5, READ_DELAY = 5, QUIET = 40, LONG_QUIET = 400;

    /** cut: plan cells below it are set to 0 after each step. noLeak: no input to the plan field once G is above .5. */
    record Arm(String name, double cut, boolean noLeak) { }

    record Run(int length, Arm arm, int steps, int[] items, double[] times, double[] lowest, double[] atRelease) { }

    static Run run(int n, Arm arm, int steps, int quiet) {
        double dt = 1.0 / steps;
        double[] x = new double[n], y = new double[n], nx = new double[n], ny = new double[n], in = new double[n], shut = new double[n];
        var m = new MotorEquations(n);
        var printed = MotorParams.printed();
        long cue = (long) (n * IOI + READ_DELAY) * steps, end = cue + (long) (12 * n + quiet) * steps;
        boolean[] above = new boolean[n], held = new boolean[n];
        double[] low = new double[n];
        List<Integer> items = new ArrayList<>();
        List<Double> times = new ArrayList<>(), lowest = new ArrayList<>(), release = new ArrayList<>();
        for (long s = 0; s < end; s++) {
            double total = 0;
            for (int i = 0; i < n; i++) {
                long on = (long) i * IOI * steps;
                in[i] = s >= on && s < on + steps ? .1 : 0;
                total += in[i] + .05 * Math.max(y[i], 0);
            }
            for (int i = 0; i < n; i++) {
                double own = in[i] + .05 * Math.max(y[i], 0);
                nx[i] = x[i] + dt * (-.1 * x[i] + (1 - x[i]) * own - 1.25 * x[i] * (total - own));
                ny[i] = y[i] + dt * (-.1 * y[i] + (1 - y[i]) * (in[i] + .7 * Math.max(x[i], 0)));
            }
            m.step(arm.noLeak() && m.g > .5 ? shut : y, s >= cue ? 1 : 0, dt, printed, MotorEquations.Mutation.NONE);
            System.arraycopy(nx, 0, x, 0, n);
            System.arraycopy(ny, 0, y, 0, n);
            for (int i = 0; i < n; i++) {
                if (m.f[i] < arm.cut()) m.f[i] = 0;
                if (m.s[i] > .5) {
                    low[i] = held[i] ? Math.min(low[i], m.f[i]) : m.f[i];
                    held[i] = true;
                } else if (held[i]) {
                    held[i] = false;
                    lowest.add(low[i]);
                    release.add(m.f[i]);
                }
                boolean now = m.t[i] > MotorParams.PERFORMANCE_LEVEL;
                if (now && !above[i]) {
                    items.add(i);
                    times.add((double) (s + 1 - cue) / steps);
                }
                above[i] = now;
            }
        }
        return new Run(n, arm, steps, items.stream().mapToInt(Integer::intValue).toArray(), array(times), array(lowest), array(release));
    }

    /** Rates of the printed store and motor at {@code u} = [x, y, F, Q, S, T, D, P, G, A, B, R]: one unit Euler step less the state. */
    private static double[] rates(double[] u, int n, double[] in, double vm) {
        double[] out = new double[u.length];
        double total = 0;
        for (int i = 0; i < n; i++) total += in[i] + .05 * Math.max(u[n + i], 0);
        for (int i = 0; i < n; i++) {
            double x = u[i], y = u[n + i], own = in[i] + .05 * Math.max(y, 0);
            out[i] = -.1 * x + (1 - x) * own - 1.25 * x * (total - own);
            out[n + i] = -.1 * y + (1 - y) * (in[i] + .7 * Math.max(x, 0));
        }
        var m = new MotorEquations(n);
        double[][] v = {m.f, m.q, m.s, m.t, m.d, m.p};
        for (int k = 0; k < 6; k++) System.arraycopy(u, (2 + k) * n, v[k], 0, n);
        m.g = u[8 * n]; m.a = u[8 * n + 1]; m.b = u[8 * n + 2]; m.r = u[8 * n + 3];
        m.step(Arrays.copyOfRange(u, n, 2 * n), vm, 1, MotorParams.printed(), MotorEquations.Mutation.NONE);
        for (int k = 0; k < 6; k++) for (int i = 0; i < n; i++) out[(2 + k) * n + i] = v[k][i] - u[(2 + k) * n + i];
        out[8 * n] = m.g - u[8 * n]; out[8 * n + 1] = m.a - u[8 * n + 1];
        out[8 * n + 2] = m.b - u[8 * n + 2]; out[8 * n + 3] = m.r - u[8 * n + 3];
        return out;
    }

    /** The print by fourth-order Runge-Kutta, the paper's method (A.1); input and volition are constant over a step. */
    static Run rungeKutta(int n, int steps, int quiet) {
        double h = 1.0 / steps;
        double[] u = new double[8 * n + 4], w = new double[u.length], in = new double[n];
        boolean[] above = new boolean[n];
        long cue = (long) (n * IOI + READ_DELAY) * steps, end = cue + (long) (12 * n + quiet) * steps;
        List<Integer> items = new ArrayList<>();
        List<Double> times = new ArrayList<>();
        for (long s = 0; s < end; s++) {
            for (int i = 0; i < n; i++) in[i] = s >= (long) i * IOI * steps && s < (long) (i * IOI + 1) * steps ? .1 : 0;
            double vm = s >= cue ? 1 : 0;
            double[] k1 = rates(u, n, in, vm);
            for (int j = 0; j < u.length; j++) w[j] = u[j] + h / 2 * k1[j];
            double[] k2 = rates(w, n, in, vm);
            for (int j = 0; j < u.length; j++) w[j] = u[j] + h / 2 * k2[j];
            double[] k3 = rates(w, n, in, vm);
            for (int j = 0; j < u.length; j++) w[j] = u[j] + h * k3[j];
            double[] k4 = rates(w, n, in, vm);
            for (int j = 0; j < u.length; j++) u[j] += h / 6 * (k1[j] + 2 * k2[j] + 2 * k3[j] + k4[j]);
            for (int i = 0; i < n; i++) {
                boolean now = u[5 * n + i] > MotorParams.PERFORMANCE_LEVEL;
                if (now && !above[i]) {
                    items.add(i);
                    times.add((double) (s + 1 - cue) / steps);
                }
                above[i] = now;
            }
        }
        return new Run(n, new Arm(RK4, 0, false), steps, items.stream().mapToInt(Integer::intValue).toArray(), array(times),
                       new double[0], new double[0]);
    }

    private static double[] array(List<Double> v) { return v.stream().mapToDouble(Double::doubleValue).toArray(); }

    private static String join(double[] v, String format) {
        return String.join(",", Arrays.stream(v).mapToObj(d -> String.format(Locale.ROOT, format, d)).toList());
    }

    public static void main(String[] args) throws IOException {
        List<Arm> arms = List.of(new Arm("print", 0, false), new Arm("cut-1e-8", 1e-8, false), new Arm("cut-1e-7", 1e-7, false),
                                 new Arm("cut-1e-6", 1e-6, false), new Arm("cut-1e-5", 1e-5, false), new Arm("cut-1e-4", 1e-4, false),
                                 new Arm("no-leak", 0, true), new Arm("no-leak-cut-1e-6", 1e-6, true));
        write(Path.of(args[0], "runs.tsv"), arms, new int[] {500, 1000, 2000}, QUIET);
        write(Path.of(args[0], "runs-long.tsv"), arms, new int[] {500}, LONG_QUIET); // added after the first run
        write(Path.of(args[0], "runs-rk4.tsv"), List.of(new Arm(RK4, 0, false)), new int[] {100, 500}, QUIET); // added after the first run
    }

    private static void write(Path file, List<Arm> arms, int[] stepSizes, int quiet) throws IOException {
        record Job(int n, Arm arm, int steps) { }
        List<Job> jobs = new ArrayList<>();
        for (Arm a : arms) for (int steps : stepSizes) for (int n = 2; n <= 7; n++) jobs.add(new Job(n, a, steps));
        List<String> lines = IntStream.range(0, jobs.size()).parallel().mapToObj(k -> {
            Job j = jobs.get(k);
            Run r = j.arm().name().equals(RK4) ? rungeKutta(j.n(), j.steps(), quiet) : run(j.n(), j.arm(), j.steps(), quiet);
            String order = String.join("", Arrays.stream(r.items()).mapToObj(Integer::toString).toList());
            String list = "0123456".substring(0, j.n());
            String outcome = order.equals(list) ? "exact" : order.startsWith(list) ? "repeats" : "other";
            return String.join("\t", j.arm().name(), Integer.toString(j.steps()), Integer.toString(j.n()), outcome, order,
                               join(r.times(), "%.3f"), join(r.lowest(), "%.2e"), join(r.atRelease(), "%.2e"));
        }).toList();
        List<String> out = new ArrayList<>();
        out.add("arm\tsteps\tlength\toutcome\tperformed\ttimes\tplan_lowest\tplan_at_release");
        out.addAll(lines);
        Files.write(file, out);
    }
}
