// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.cartword;

import com.hellblazer.lamina.stats.SeedStreams;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.SplittableRandom;

/**
 * lamina-d21: why W2a-R and W3-R fail, as measurements of the print and not of the harness. Three probes, each writing a TSV under
 * docs/cartword/capability/out:
 *
 * <ul>
 * <li>{@link #epsTable}: at the figures' timing (item 1 for 50 ms, the middle item replaced by the deterministic one-fifth noise for 50 ms, the final
 * item for 50 ms) the rival word's middle item (item 4) gets a relative excess eps of the noise input. The winner flips from the word's chunk to the
 * rival's between eps 1e-5 and 1e-4 at D, A and P, at the production step and at half of it. The paper's random noise makes the two items' noise
 * differ by 6e-2 at the production step (see the hold table), several hundred times the threshold.</li>
 * <li>{@link #holdTable}: the random noise with each draw held for a given time: the relative asymmetry of what items 2 and 4 are sent falls as the
 * square root of the number of draws, and no step reaches the eps threshold.</li>
 * <li>{@link #mirrorTable}: the digitized Figs 6 and 7 are mirror images (word 1-2-3 against 1-4-5, items 2, 3, 4-5 against 4, 5, 2-3) to within the
 * digitizing error, which independent draws of the paper's random noise do not give in the kit.</li>
 * </ul>
 *
 * <p>Run: {@code CartwordNoiseAsymmetry OUTDIR [eps|hold|mirror]...}.
 */
public final class CartwordNoiseAsymmetry {

    private CartwordNoiseAsymmetry() {}

    static final int N = ChunkCode.ITEMS, C = ChunkCode.CHUNKS;
    static final String[] SETTINGS = {"D", "A", "P"};

    // ------------------------------------------------------------------ eps

    static final String EPS_HEADER = "setting\tdt_scale\teps\tC6_minus_C7_at_100ms\tC6_minus_C7_at_130ms\twinner_at_600ms\tmax_CI_item2";

    /** The eps of the scan: 20 per decade from 1e-7 to 1e-3, and 0. */
    static float[] epsGrid() {
        List<Float> e = new ArrayList<>();
        e.add(0f);
        for (int k = 0; k <= 80; k++) e.add((float) Math.pow(10, -7 + k / 20.0));
        float[] g = new float[e.size()];
        for (int i = 0; i < g.length; i++) g[i] = e.get(i);
        return g;
    }

    /** One row per eps: the figures' timing with the rival's middle item's noise input scaled by 1 + eps. */
    static List<String> epsRows(CartwordCapability.Setting s, float dtScale, float[] eps) {
        int m = eps.length;
        CartwordCircuit c = s.circuit().apply(m);
        float dt = CartwordProtocol.DT * dtScale;
        int spm = Math.round(1f / (dt * CartwordProtocol.MS_PER_UNIT));
        float[] in = c.input();
        float[] d100 = new float[m], d130 = new float[m], ciMid = new float[m];
        for (long step = 0; step < 600L * spm; step++) {
            float t = (float) ((double) step / spm);
            for (int b = 0; b < m; b++) {
                for (int i = 0; i < N; i++) in[i * m + b] = 0f;
                if (t < 50f) in[b] = s.amplitude();
                else if (t < 100f) for (int i = 0; i < N; i++) in[i * m + b] = s.amplitude() / N * (i == 3 ? 1f + eps[b] : 1f);
                else if (t < 150f) in[2 * m + b] = s.amplitude();
            }
            c.step(dt);
            if (step % spm == spm - 1) {
                int ms = (int) ((step + 1) / spm);
                for (int b = 0; b < m; b++) {
                    float dd = c.upperAt(CartwordCircuit.CL + 5, b) - c.upperAt(CartwordCircuit.CL + 6, b);
                    if (ms == 100) d100[b] = dd;
                    if (ms == 130) d130[b] = dd;
                    ciMid[b] = Math.max(ciMid[b], c.lowerAt(CartwordCircuit.CI + 1, b));
                }
            }
        }
        List<String> rows = new ArrayList<>();
        for (int b = 0; b < m; b++) {
            int win = 0;
            for (int j = 1; j < C; j++) if (c.upperAt(CartwordCircuit.CL + j, b) > c.upperAt(CartwordCircuit.CL + win, b)) win = j;
            rows.add(String.format(Locale.ROOT, "%s\t%.2f\t%.3e\t%+.3e\t%+.4f\t%d\t%.3f", s.name(), dtScale, eps[b], d100[b], d130[b], win + 1, ciMid[b]));
        }
        return rows;
    }

    /** The smallest eps of the grid at which chunk 6 no longer wins, or NaN when none does. */
    static float flipEps(List<String> rows) {
        for (String r : rows) {
            String[] f = r.split("\t");
            if (!f[5].equals("6")) return Float.parseFloat(f[2]);
        }
        return Float.NaN;
    }

    static List<String> epsTable() {
        List<String> lines = new ArrayList<>();
        lines.add(EPS_HEADER);
        for (String name : SETTINGS) {
            for (float scale : new float[] {1f, 0.5f}) lines.addAll(epsRows(CartwordCapability.named(name), scale, epsGrid()));
        }
        return lines;
    }

    // ------------------------------------------------------------------ hold

    static final String HOLD_HEADER = "setting\thold_units\tdt_units\tn\tword_chunk_wins_at_600\tmiddle_perceived_rival_middle_not\trms_relative_asymmetry_items_2_4\tsqrt_10_over_draws\tabs_C6_minus_C7_at_120ms_median\tabs_C6_minus_C7_at_120ms_p10";

    /** The feature-noise stream of each of the {@code n} hold draws. */
    static SplittableRandom[] holdNoiseRngs(int n) {
        SplittableRandom[] rng = new SplittableRandom[n];
        for (int b = 0; b < n; b++) rng[b] = SeedStreams.cartwordHoldNoiseRng(b);
        return rng;
    }

    /** Random noise at the figures' timing, word 1-2-3, n seeds, each draw held for {@code hold} units, dt the smaller of {@code dtCap} and the hold. */
    static String holdRow(CartwordCapability.Setting s, float hold, int n, float dtCap) {
        CartwordCircuit c = s.circuit().apply(n);
        float dt = Math.min(dtCap, hold);
        int spm = Math.round(1f / (dt * CartwordProtocol.MS_PER_UNIT));
        int stepsPerHold = Math.max(1, Math.round(hold / dt));
        float[] in = c.input();
        SplittableRandom[] rng = holdNoiseRngs(n);
        int[] feat = new int[n];
        double[][] integ = new double[n][N];
        float[] d120 = new float[n];
        boolean[] mid = new boolean[n], rivalMid = new boolean[n];
        for (long step = 0; step < 600L * spm; step++) {
            float t = (float) ((double) step / spm);
            for (int b = 0; b < n; b++) {
                for (int i = 0; i < N; i++) in[i * n + b] = 0f;
                if (t < 50f) in[b] = s.amplitude();
                else if (t < 100f) {
                    if (step % stepsPerHold == 0) feat[b] = rng[b].nextInt(N);
                    in[feat[b] * n + b] = s.amplitude();
                    integ[b][feat[b]] += dt;
                } else if (t < 150f) in[2 * n + b] = s.amplitude();
            }
            c.step(dt);
            if (step % spm == spm - 1) {
                int ms = (int) ((step + 1) / spm);
                for (int b = 0; b < n; b++) {
                    if (ms == 120) d120[b] = c.upperAt(CartwordCircuit.CL + 5, b) - c.upperAt(CartwordCircuit.CL + 6, b);
                    if (c.lowerAt(CartwordCircuit.CI + 1, b) > 0.5f) mid[b] = true;
                    if (c.lowerAt(CartwordCircuit.CI + 3, b) > 0.5f) rivalMid[b] = true;
                }
            }
        }
        int word = 0, rest = 0;
        double asym = 0;
        float[] ad = new float[n];
        for (int b = 0; b < n; b++) {
            int win = 0;
            for (int j = 1; j < C; j++) if (c.upperAt(CartwordCircuit.CL + j, b) > c.upperAt(CartwordCircuit.CL + win, b)) win = j;
            if (win == 5) word++;
            if (mid[b] && !rivalMid[b]) rest++;
            double mean = (integ[b][1] + integ[b][3]) / 2;
            double r = (integ[b][1] - integ[b][3]) / mean;
            asym += r * r;
            ad[b] = Math.abs(d120[b]);
        }
        Arrays.sort(ad);
        return String.format(Locale.ROOT, "%s\t%.2e\t%.2e\t%d\t%d\t%d\t%.3e\t%.3e\t%.4f\t%.4f", s.name(), hold, dt, n, word, rest, Math.sqrt(asym / n),
                             Math.sqrt(10.0 / (5.0 / hold)), ad[n / 2], ad[n / 10]);
    }

    /** The holds of the table: the production step 0.0025 units, a tenth of it and a hundredth, with 100, 100 and 50 seeds. */
    static final float[] HOLDS = {2.5e-3f, 2.5e-4f, 2.5e-5f};
    static final int[] HOLD_N = {100, 100, 50};

    static List<String> holdTable() {
        List<String> lines = new ArrayList<>();
        lines.add(HOLD_HEADER);
        for (String name : SETTINGS) {
            for (int k = 0; k < HOLDS.length; k++) lines.add(holdRow(CartwordCapability.named(name), HOLDS[k], HOLD_N[k], CartwordProtocol.DT));
        }
        return lines;
    }

    // ------------------------------------------------------------------ mirror

    static final String MIRROR_HEADER = "source\tsetting\tpair\tmax_abs_gap\tpeak_of_the_pair\tgap_over_peak";

    /** A digitized panel of docs/cartword/data: column names and, by t_ms, the value (NaN where the digitizer left it empty). */
    record Panel(List<String> columns, java.util.Map<Integer, double[]> byMs) {
        static Panel read(Path file) throws IOException {
            List<String> lines = Files.readAllLines(file);
            List<String> body = lines.stream().filter(l -> !l.startsWith("#")).toList();
            List<String> cols = Arrays.asList(body.get(0).split("\t", -1)).subList(1, body.get(0).split("\t", -1).length);
            java.util.Map<Integer, double[]> by = new java.util.TreeMap<>();
            for (String l : body.subList(1, body.size())) {
                String[] f = l.split("\t", -1);
                double[] v = new double[cols.size()];
                for (int i = 0; i < v.length; i++) v[i] = i + 1 < f.length && !f[i + 1].isEmpty() ? Double.parseDouble(f[i + 1]) : Double.NaN;
                by.put(Integer.parseInt(f[0]), v);
            }
            return new Panel(cols, by);
        }

        double[] series(String column, int[] ms) {
            int k = columns.indexOf(column);
            double[] out = new double[ms.length];
            for (int i = 0; i < ms.length; i++) out[i] = byMs.containsKey(ms[i]) ? byMs.get(ms[i])[k] : Double.NaN;
            return out;
        }
    }

    /** max over the times both series have of |a - b|, and the largest value either takes there; NaN when they share no time. */
    static double[] gap(double[] a, double[] b) {
        double g = Double.NaN, peak = 0;
        for (int i = 0; i < a.length; i++) {
            if (Double.isNaN(a[i]) || Double.isNaN(b[i])) continue;
            g = Double.isNaN(g) ? Math.abs(a[i] - b[i]) : Math.max(g, Math.abs(a[i] - b[i]));
            peak = Math.max(peak, Math.max(Math.abs(a[i]), Math.abs(b[i])));
        }
        return new double[] {g, peak};
    }

    /** The mirror map of the two words on the items (1 to 1, 2 to 4, 3 to 5, 4 to 2, 5 to 3). */
    static final int[] PI = {0, 3, 4, 1, 2};
    static final int[] MS = java.util.stream.IntStream.rangeClosed(0, 600).toArray();
    static final String[][] PAIRS = {{"X", "2", "4"}, {"X", "3", "5"}, {"X", "45", "23"}, {"CI", "2", "4"}, {"CI", "3", "5"}};

    static String mirrorRow(String source, String setting, String pair, double[] g) {
        return String.format(Locale.ROOT, "%s\t%s\t%s\t%.2e\t%.3f\t%.3f", source, setting, pair, g[0], g[1], g[0] / g[1]);
    }

    /** The mirror gaps of the digitized Figs 6 (1-2-3) and 7 (1-4-5). */
    static List<String> figureMirror(Path data) throws IOException {
        List<String> rows = new ArrayList<>();
        for (String[] p : PAIRS) {
            double[] a = Panel.read(data.resolve("fig6_" + p[0] + ".tsv")).series(p[1], MS), b = Panel.read(data.resolve("fig7_" + p[0] + ".tsv")).series(p[2], MS);
            rows.add(mirrorRow("digitized Figs 6 and 7", "-", p[0] + p[1] + " against " + p[0] + p[2], gap(a, b)));
        }
        return rows;
    }

    /**
     * One kit run of Fig 6 (word 1-2-3, or Fig 7 for 1-4-5): the X and C^I traces by whole ms, item-major; the noise stream is seeded by {@code seed}.
     * {@code perm} maps every input of the run onto another item (the mirror map of the two words), or is null.
     */
    static double[][][] figureRun(CartwordCapability.Setting s, int word, CartwordCapability.Noise noise, long seed, int[] perm) {
        CartwordCapability.Trial t = new CartwordCapability.Trial();
        t.noise = noise;
        t.word = word;
        int[] w = CartwordCapability.WORDS[word];
        t.segments.add(new CartwordProtocol.Segment(0, 50, w[0]));
        t.segments.add(new CartwordProtocol.Segment(50, 100, CartwordProtocol.NOISE));
        t.segments.add(new CartwordProtocol.Segment(100, 150, w[2]));
        t.noiseSeed = seed;
        t.begin();
        CartwordCircuit c = s.circuit().apply(1);
        int spm = Math.round(1f / (CartwordProtocol.DT * CartwordProtocol.MS_PER_UNIT));
        double[][][] out = new double[3][N][MS.length]; // [2][0][0] is the chunk with the largest C^L at 600 ms
        float[] tmp = new float[N];
        for (long step = 0; step < 600L * spm; step++) {
            t.write((float) ((double) step / spm), s.amplitude(), tmp, 0, 1);
            for (int i = 0; i < N; i++) c.input()[perm == null ? i : perm[i]] = tmp[i]; // the input is one member, so the slab is item-major

            c.step(CartwordProtocol.DT);
            if (step % spm == spm - 1) {
                int ms = (int) ((step + 1) / spm);
                for (int i = 0; i < N; i++) {
                    out[0][i][ms] = c.upperAt(CartwordCircuit.X + i, 0);
                    out[1][i][ms] = c.lowerAt(CartwordCircuit.CI + i, 0);
                }
            }
        }
        int win = 0;
        for (int j = 1; j < C; j++) if (c.upperAt(CartwordCircuit.CL + j, 0) > c.upperAt(CartwordCircuit.CL + win, 0)) win = j;
        out[2][0][0] = win;
        return out;
    }

    /** The kit's series for a pair of the digitized panels: panel X or CI, the columns "2", "3", "45" of Fig 6 and "4", "5", "23" of Fig 7. */
    static double[] kitSeries(double[][][] run, String panel, String column) {
        double[][] p = run[panel.equals("X") ? 0 : 1];
        int[] items = switch (column) {
            case "2" -> new int[] {1};
            case "3" -> new int[] {2};
            case "4" -> new int[] {3};
            case "5" -> new int[] {4};
            case "45" -> new int[] {3, 4};
            case "23" -> new int[] {1, 2};
            default -> throw new IllegalArgumentException(column);
        };
        double[] out = new double[MS.length];
        for (int k = 0; k < out.length; k++) {
            for (int i : items) out[k] += p[i][k] / items.length;
        }
        return out;
    }

    /**
     * The kit at Fig 6 and Fig 7's timing: {@code pairs} independent runs of each word with the paper's random noise, and the same pairs of runs with the
     * noise of word 2 the mirror image of word 1's (the same draws on the swapped features, which is the symmetric noise). Median over the pairs of the
     * largest gap between a trace of the first run and its mirror in the second.
     */
    static List<String> kitMirror(CartwordCapability.Setting s, int pairs) {
        double[][][][] a = new double[pairs][][][], b = new double[pairs][][][], bm = new double[pairs][][][];
        for (int k = 0; k < pairs; k++) {
            a[k] = figureRun(s, CartwordCapability.WORD_A, CartwordCapability.Noise.RANDOM, 1000L + k, null);
            b[k] = figureRun(s, CartwordCapability.WORD_B, CartwordCapability.Noise.RANDOM, 5000L + k, null);
            bm[k] = figureRun(s, CartwordCapability.WORD_A, CartwordCapability.Noise.RANDOM, 1000L + k, PI); // the same run on the mirror items
        }
        List<String> rows = new ArrayList<>();
        for (String[] p : PAIRS) {
            double[] indep = new double[pairs], sym = new double[pairs];
            List<Double> both = new ArrayList<>();
            double peak = 0;
            for (int k = 0; k < pairs; k++) {
                double[] sa = kitSeries(a[k], p[0], p[1]);
                double[] g = gap(sa, kitSeries(b[k], p[0], p[2]));
                indep[k] = g[0];
                if (a[k][2][0][0] == CartwordCapability.CHUNK_OF_WORD_A && b[k][2][0][0] == CartwordCapability.CHUNK_OF_WORD_B) both.add(g[0]);
                peak = Math.max(peak, g[1]);
                sym[k] = gap(sa, kitSeries(bm[k], p[0], p[2]))[0];
            }
            Arrays.sort(indep);
            Arrays.sort(sym);
            String pair = p[0] + p[1] + " against " + p[0] + p[2];
            rows.add(mirrorRow("kit, independent random runs, median of " + pairs, s.name(), pair, new double[] {indep[pairs / 2], peak}));
            if (both.size() >= 5) {
                Collections.sort(both);
                rows.add(mirrorRow("kit, independent random runs in which each run's own word won, median of " + both.size(), s.name(), pair,
                                   new double[] {both.get(both.size() / 2), peak}));
            }
            rows.add(mirrorRow("kit, one stream mapped onto the mirror features, median of " + pairs, s.name(), pair, new double[] {sym[pairs / 2], peak}));
        }
        return rows;
    }

    static List<String> mirrorTable(Path data) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(MIRROR_HEADER);
        lines.addAll(figureMirror(data));
        for (String name : new String[] {"A", "D"}) lines.addAll(kitMirror(CartwordCapability.named(name), 200));
        return lines;
    }

    // ------------------------------------------------------------------ growth and winners

    static final String GROWTH_HEADER = "setting\tms\tmedian_abs_C6_minus_C7\tp90_abs_C6_minus_C7\tmedian_X_final_item\ttrials";

    /**
     * The random-noise W2a trials 0 to n-1 of the declared stream (the harness's own jittered timing): the median and the 90th percentile of |C6 - C7|,
     * and the median working-memory activity X of the final item, at the listed whole ms.
     */
    static List<String> growthRows(CartwordCapability.Setting s, int n, int[] atMs) {
        CartwordCapability.Trial[] tr = CartwordCapability.draw("W2" + CartwordCapability.Noise.RANDOM, 0, n,
            (r, i) -> CartwordCapability.word(r, i % 2, CartwordCapability.Noise.RANDOM, false, 0));
        CartwordCircuit c = s.circuit().apply(n);
        for (CartwordCapability.Trial t : tr) t.begin();
        int spm = Math.round(1f / (CartwordProtocol.DT * CartwordProtocol.MS_PER_UNIT));
        double[][] diff = new double[atMs.length][n], xf = new double[atMs.length][n];
        long last = (long) atMs[atMs.length - 1] * spm;
        for (long step = 0; step < last; step++) {
            float t = (float) ((double) step / spm);
            for (int b = 0; b < n; b++) tr[b].write(t, s.amplitude(), c.input(), b, n);
            c.step(CartwordProtocol.DT);
            if (step % spm == spm - 1) {
                int ms = (int) ((step + 1) / spm);
                for (int k = 0; k < atMs.length; k++) {
                    if (atMs[k] != ms) continue;
                    for (int b = 0; b < n; b++) {
                        diff[k][b] = Math.abs(c.upperAt(CartwordCircuit.CL + 5, b) - c.upperAt(CartwordCircuit.CL + 6, b));
                        xf[k][b] = c.upperAt(CartwordCircuit.X + CartwordCapability.WORDS[tr[b].word][2], b);
                    }
                }
            }
        }
        List<String> rows = new ArrayList<>();
        for (int k = 0; k < atMs.length; k++) {
            Arrays.sort(diff[k]);
            Arrays.sort(xf[k]);
            rows.add(String.format(Locale.ROOT, "%s\t%d\t%.3e\t%.3e\t%.3e\t%d", s.name(), atMs[k], diff[k][n / 2], diff[k][9 * n / 10], xf[k][n / 2], n));
        }
        return rows;
    }

    static List<String> growthTable() {
        List<String> lines = new ArrayList<>();
        lines.add(GROWTH_HEADER);
        for (String name : SETTINGS) lines.addAll(growthRows(CartwordCapability.named(name), 100, new int[] {50, 60, 70, 80, 90, 100, 110, 120, 130}));
        return lines;
    }

    static final String WINNER_HEADER = "setting\tn\tend_winner_word_chunk\tend_winner_rival_chunk\tend_winner_singleton_of_word_items\tend_winner_singleton_of_rival_items\tevent_word_leads_with_final\tevent_and_not_end_winner\tmean_ms_singleton_takes_over";

    /** Where the end-of-run winner of the 100 declared random-noise W2a trials sits, against the event readout. */
    static String winnerRow(CartwordCapability.Setting s, int n) {
        CartwordCapability.Trial[] tr = CartwordCapability.draw("W2" + CartwordCapability.Noise.RANDOM, 0, n,
            (r, i) -> CartwordCapability.word(r, i % 2, CartwordCapability.Noise.RANDOM, false, 0));
        CartwordCircuit c = s.circuit().apply(n);
        CartwordCapability.Obs[] o = new CartwordCapability.Obs[n];
        for (int b = 0; b < n; b++) { tr[b].begin(); o[b] = new CartwordCapability.Obs(); }
        int spm = Math.round(1f / (CartwordProtocol.DT * CartwordProtocol.MS_PER_UNIT));
        int[] arg = new int[n], since = new int[n];
        for (long step = 0; step < 600L * spm; step++) {
            float t = (float) ((double) step / spm);
            for (int b = 0; b < n; b++) tr[b].write(t, s.amplitude(), c.input(), b, n);
            c.step(CartwordProtocol.DT);
            if (step % spm == spm - 1) {
                int ms = (int) ((step + 1) / spm);
                for (int b = 0; b < n; b++) {
                    int a = 0;
                    for (int j = 1; j < C; j++) if (c.upperAt(CartwordCircuit.CL + j, b) > c.upperAt(CartwordCircuit.CL + a, b)) a = j;
                    if (a != arg[b]) { arg[b] = a; since[b] = ms; }
                }
            }
        }
        int word = 0, rival = 0, ownSing = 0, rivalSing = 0, event = 0, eventLost = 0, singN = 0;
        double takeover = 0;
        CartwordCapability.Obs[] ob = CartwordCapability.run(s, tr, 600f, false);
        for (int b = 0; b < n; b++) {
            int wc = CartwordCapability.chunkOf(tr[b].word), rc = CartwordCapability.chunkOf(1 - tr[b].word);
            int win = ob[b].winner();
            boolean own = false, riv = false;
            if (win < 5) {
                for (int i : CartwordCapability.WORDS[tr[b].word]) own |= i == win;
                for (int i : CartwordCapability.WORDS[1 - tr[b].word]) riv |= i == win;
            }
            if (win == wc) word++;
            else if (win == rc) rival++;
            else if (own && !riv) ownSing++;
            else if (riv && !own) rivalSing++;
            else if (own) ownSing++; // item 1 belongs to both words: a singleton of a shared item counts with the word's
            if (win < 5) { takeover += since[b]; singN++; }
            if (ob[b].wordLeadsWithFinal) {
                event++;
                if (win != wc) eventLost++;
            }
        }
        return String.format(Locale.ROOT, "%s\t%d\t%d\t%d\t%d\t%d\t%d\t%d\t%.0f", s.name(), n, word, rival, ownSing, rivalSing, event, eventLost, singN == 0 ? Double.NaN : takeover / singN);
    }

    static List<String> winnerTable() {
        List<String> lines = new ArrayList<>();
        lines.add(WINNER_HEADER);
        for (String name : SETTINGS) lines.add(winnerRow(CartwordCapability.named(name), 100));
        return lines;
    }

    // ------------------------------------------------------------------ driver

    static void write(Path dir, String name, List<String> lines) throws IOException {
        Files.createDirectories(dir);
        Files.write(dir.resolve(name), lines);
        lines.forEach(System.out::println);
    }

    public static void main(String[] args) throws IOException {
        Path out = Path.of(args[0]);
        List<String> what = args.length > 1 ? Arrays.asList(args).subList(1, args.length) : List.of("eps", "hold", "mirror");
        if (what.contains("eps")) write(out, "noise-eps.tsv", epsTable());
        if (what.contains("hold")) write(out, "noise-hold.tsv", holdTable());
        if (what.contains("growth")) write(out, "noise-growth.tsv", growthTable());
        if (what.contains("winners")) write(out, "noise-winners.tsv", winnerTable());
        if (what.contains("mirror")) write(out, "fig67-mirror.tsv", mirrorTable(Path.of("docs/cartword/data")));
    }
}
