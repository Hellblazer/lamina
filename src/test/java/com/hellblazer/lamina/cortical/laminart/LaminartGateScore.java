// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-095 Phase 3 figure-gate scoring (ART-q1c2.2.11), by the rule in T2 dyad_rdr/095-gate-readout, over the readouts
 * {@link LaminartGateRuns} wrote under target/laminart-gates/BIN/. Sigma 1e-4 (095-phase0 Step 2); a sample whose
 * distance from the sigma boundary is within its stimulus's FP32 error is marked rounding-sensitive, with the FP64
 * copy's value beside it (the treatment stated before scoring). A miss is a finding, not a test failure: each method
 * writes its report to target/laminart-gates/BIN/score-GATE.txt and asserts only what the procedure requires (the
 * readouts exist, the held-out seal holds, each held-out file has one curve, and every run the scores read was
 * stationary: the FP64 copy converged and the kit's final rate is at most {@link #KIT_RATE_MAX} after
 * {@link LaminartGateRuns#CAP_STEPS} steps; the report is written first, so a failed run is still on file).
 * {@link #calibration} (G1, G3) runs first ({@code @Order}); {@link #heldOut} (G4, G5) asserts the seal before it
 * reads either held-out file. When a gate's ordering fails its amounts are printed as reported only and not counted
 * as compared.
 *
 * <p>Run: {@code ./mvnw -q test -Dtest='LaminartGateScore#calibration' -Dsurefire.excludedGroups=none
 * -Dlaminart.gates.bin=CENTRE}, then {@code #heldOut}.
 */
@Tag("slow")
@TestMethodOrder(OrderAnnotation.class)
class LaminartGateScore {

    static final double SIGMA = 1e-4; // 095-phase0 Step 2: gate sigma
    static final double KIT_RATE_MAX = 1e-6; // FP32 stationarity: final max |dz/dt| (V1 z) of the kit run
    static final String GATES = "/com/hellblazer/lamina/cortical/laminart/gates/";
    static final Map<String, String> SEAL = Map.of( // 095-phase0: held-out seal, written before any calibration
        "fig4c.txt", "247490478dac2f2a0fc09f245ea5083fc8c2a1d308616f31a867afd7d513a560",
        "fig5c.txt", "2e716c6b2f12e611cc85c6db1606e1d49ca75918cdc398bbdd0110ebfa4428f9");

    record Sample(String curve, double x, double y, String status) {}

    /**
     * One stimulus's run files: the kit and FP64 readouts, their max difference, and what each run records about
     * where it stopped (FP64 t and converged flag; the kit's step count from its header and its final rate).
     */
    record Readout(String name, double[] kit, double[] fp64, double err, double fp64T, boolean converged, int kitSteps,
                   double kitRate) {

        /** What is wrong with the stationarity of the two runs; empty when the readouts were read at rest. */
        List<String> problems() {
            List<String> p = new ArrayList<>();
            if (!converged) p.add(name + ": the FP64 copy did not converge (t " + fp64T + ")");
            if (!(kitRate <= KIT_RATE_MAX)) p.add(name + ": the kit's final rate " + kitRate + " exceeds " + KIT_RATE_MAX);
            if (kitSteps != LaminartGateRuns.CAP_STEPS) {
                p.add(name + ": the kit ran " + kitSteps + " steps, not " + LaminartGateRuns.CAP_STEPS);
            }
            return p;
        }
    }

    static final Pattern KIT_STEPS = Pattern.compile("^#.* at step (\\d+),");

    static Path dir() { return LaminartGateRuns.OUT.resolve(System.getProperty("laminart.gates.bin", "CENTRE")); }

    static Readout readout(LaminartStimuli st) throws IOException { return readout(dir(), st); }

    static Readout readout(Path dir, LaminartStimuli st) throws IOException {
        Path kitFile = dir.resolve(st.name() + ".kit.txt");
        double[] kit = LaminartGateRuns.values(kitFile);
        double[] cp = LaminartGateRuns.values(dir.resolve(st.name() + ".fp64.txt"));
        int len = kit.length - 1; // kit: readout..., final rate; fp64: readout..., t, converged, lambda dt x 4
        double[] k = java.util.Arrays.copyOf(kit, len), c = java.util.Arrays.copyOf(cp, len);
        double err = 0;
        for (int i = 0; i < len; i++) err = Math.max(err, Math.abs(k[i] - c[i]));
        int steps = -1;
        for (String l : Files.readAllLines(kitFile)) {
            Matcher m = KIT_STEPS.matcher(l);
            if (m.find()) steps = Integer.parseInt(m.group(1));
        }
        return new Readout(st.name(), k, c, err, cp[len], cp[len + 1] == 1, steps, kit[len]);
    }

    static byte[] bytes(String file) throws IOException {
        try (InputStream in = LaminartGateScore.class.getResourceAsStream(GATES + file)) {
            assertNotNull(in, file);
            return in.readAllBytes();
        }
    }

    /**
     * The held-out seal: fails unless {@code file} has a seal entry and the SHA-256 of {@code data} equals it. Called
     * before a held-out file is parsed (also by Rdr096PassRule); a file with no entry is an error, not a pass.
     */
    static void assertSealed(String file, byte[] data) {
        String want = SEAL.get(file);
        assertNotNull(want, file + " has no seal entry");
        try {
            String h = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data));
            assertEquals(want, h, file + " differs from its seal");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    static List<Sample> samples(byte[] data) {
        List<Sample> out = new ArrayList<>();
        for (String l : new String(data, StandardCharsets.UTF_8).split("\n")) {
            l = l.trim();
            if (l.isEmpty() || l.startsWith("#")) continue;
            String[] t = l.split("\\s+");
            double x = t[1].equals("bar") ? Double.NaN : Double.parseDouble(t[1]);
            out.add(new Sample(t[0], x, Double.parseDouble(t[2]), t[3]));
        }
        return out;
    }

    /** Expected value: the digitized y for value; 0 for floor and below-axis (095-gate-readout). */
    static double expected(Sample s) {
        return s.status().equals("value") ? s.y() : 0;
    }

    static final class Report {
        final StringBuilder sb = new StringBuilder();
        final StringBuilder runs = new StringBuilder();
        final List<String> problems = new ArrayList<>();
        int compared, passed, sensitive;

        void line(String fmt, Object... a) { sb.append(String.format(Locale.ROOT, fmt, a)).append('\n'); }

        /** One amount: digitized expectation e, kit k, copy c, the stimulus's FP32 error. */
        boolean amount(String label, double e, double k, double c, double err) {
            double d = Math.abs(k - e);
            boolean pass = d <= SIGMA, rs = Math.abs(d - SIGMA) <= err;
            compared++;
            if (pass) passed++;
            if (rs) sensitive++;
            line("%-34s expected %.6f kit %.6f fp64 %.6f |d| %.3e %s%s", label, e, k, c, d, pass ? "PASS" : "MISS",
                 rs ? " rounding-sensitive" : "");
            return pass;
        }

        /** An amount of a gate whose ordering failed: printed, not compared. */
        void reported(String label, double e, double k, double c) {
            line("%-34s expected %.6f kit %.6f fp64 %.6f |d| %.3e reported only (ordering failed)", label, e, k, c,
                 Math.abs(k - e));
        }

        /** The run's stationarity, for the block at the end of the report; problems are asserted after the write. */
        void run(Readout ro) {
            runs.append(String.format(Locale.ROOT, "  %-18s fp64 t %.1f converged %d, kit steps %d final rate %.3e%n",
                                      ro.name(), ro.fp64T(), ro.converged() ? 1 : 0, ro.kitSteps(), ro.kitRate()));
            problems.addAll(ro.problems());
        }

        boolean order(String label, double margin, double err) {
            boolean pass = margin > 0;
            line("%-34s margin %+.6f %s%s", label, margin, pass ? "PASS" : "MISS",
                 Math.abs(margin) < 2 * err ? " rounding-sensitive" : "");
            return pass;
        }

        void write(Path p) {
            line("Run stationarity (FP64 copy to %.0e or cap; kit after %d steps, rate at most %.0e):",
                 LaminartGateRuns.CONVERGED, LaminartGateRuns.CAP_STEPS, KIT_RATE_MAX);
            sb.append(runs);
            for (String pr : problems) line("PROBLEM %s", pr);
            LaminartGateRuns.write(p, sb.toString());
            System.out.print(sb);
        }
    }

    @Test
    @Order(1)
    void calibration() throws IOException {
        var r = new Report();
        // G1, Fig 1b: ordering, then the four centre samples
        Readout with = readout(LaminartStimuli.FIG1_LOW_FLANKERS), without = readout(LaminartStimuli.FIG1_LOW_ALONE);
        r.run(with);
        r.run(without);
        double err1 = Math.max(with.err(), without.err());
        Map<String, Readout> fig1 = Map.of("with_flankers", with, "without_flankers", without);
        r.line("G1 Fig 1b, low contrast (I = 0.1), [z]+ plane 0, mean of cols 7-8; FP32 error %.2e", err1);
        boolean order1 = true;
        for (int cell : new int[] {17, 18}) {
            order1 &= r.order("G1 order cell " + cell + " with > without",
                              with.kit()[cell - 1] - without.kit()[cell - 1], err1);
        }
        boolean amount1 = true;
        List<Sample> b = samples(bytes("fig1b.txt"));
        for (Sample s : b) {
            int cell = (int) Math.round(s.x());
            if (s.status().equals("clipped-end") || cell < 17 || cell > 18) continue;
            Readout ro = fig1.get(s.curve());
            assertNotNull(ro, "curve " + s.curve());
            String label = "G1 " + s.curve() + " cell " + cell;
            if (order1) {
                amount1 &= r.amount(label, expected(s), ro.kit()[cell - 1], ro.fp64()[cell - 1], ro.err());
            } else {
                r.reported(label, expected(s), ro.kit()[cell - 1], ro.fp64()[cell - 1]);
            }
        }
        r.line("G1 verdict: ordering %s, amounts %s", order1 ? "PASS" : "MISS", order1 ? (amount1 ? "PASS" : "MISS")
                                                                                         : "not compared");
        r.line("G1 reported, not gated: every sample");
        for (Sample s : b) {
            if (s.status().equals("clipped-end")) continue;
            int cell = (int) Math.round(s.x());
            Readout ro = fig1.get(s.curve());
            r.line("  %-18s cell %2d %-10s expected %.6f kit %.6f fp64 %.6f", s.curve(), cell, s.status(),
                   expected(s), ro.kit()[cell - 1], ro.fp64()[cell - 1]);
        }
        // Fig 1c observation (G2, not gated)
        Readout hw = readout(LaminartStimuli.FIG1_HIGH_FLANKERS), ha = readout(LaminartStimuli.FIG1_HIGH_ALONE);
        r.run(hw);
        r.run(ha);
        r.line("Fig 1c observation (high contrast, not gated): centre cells 17, 18 with %.6f %.6f, without %.6f %.6f",
               hw.kit()[16], hw.kit()[17], ha.kit()[16], ha.kit()[17]);
        for (Sample s : samples(bytes("fig1c.txt"))) {
            int cell = (int) Math.round(s.x());
            if (!s.status().equals("clipped-end") && (cell == 17 || cell == 18)) {
                r.line("  fig1c %-18s cell %d digitized %.6f", s.curve(), cell, expected(s));
            }
        }
        // G3, Fig 3e: ordering, then the three bars
        Map<String, Readout> fig3 = new LinkedHashMap<>();
        fig3.put("bar_alone", readout(LaminartStimuli.FIG3A));
        fig3.put("iso_orientation", readout(LaminartStimuli.FIG3B));
        fig3.put("cross_orientation", readout(LaminartStimuli.FIG3C));
        double err3 = 0;
        for (Readout ro : fig3.values()) {
            r.run(ro);
            err3 = Math.max(err3, ro.err());
        }
        r.line("G3 Fig 3e, [z]+ plane 1, mean over the target bar's 14 cells; FP32 error %.2e", err3);
        double alone = fig3.get("bar_alone").kit()[0], iso = fig3.get("iso_orientation").kit()[0],
            cross = fig3.get("cross_orientation").kit()[0];
        boolean order3 = r.order("G3 order iso < cross", cross - iso, err3);
        order3 &= r.order("G3 order cross < alone", alone - cross, err3);
        boolean amount3 = true;
        for (Sample s : samples(bytes("fig3e.txt"))) {
            Readout ro = fig3.get(s.curve());
            assertNotNull(ro, "bar " + s.curve());
            if (order3) {
                amount3 &= r.amount("G3 " + s.curve(), expected(s), ro.kit()[0], ro.fp64()[0], ro.err());
            } else {
                r.reported("G3 " + s.curve(), expected(s), ro.kit()[0], ro.fp64()[0]);
            }
        }
        r.line("G3 verdict: ordering %s, amounts %s", order3 ? "PASS" : "MISS", order3 ? (amount3 ? "PASS" : "MISS")
                                                                                         : "not compared");
        r.write(dir().resolve("score-calibration.txt"));
        assertTrue(r.problems.isEmpty(), "stationary runs: " + r.problems);
        int expect = (order1 ? 4 : 0) + (order3 ? 3 : 0);
        assertEquals(expect, r.compared, "G1 four centre samples and G3 three bars compared where the ordering held");
    }

    @Test
    @Order(2)
    void heldOut() throws IOException, NoSuchAlgorithmException {
        var r = new Report();
        Map<String, LaminartStimuli> files = new LinkedHashMap<>();
        files.put("fig4c.txt", LaminartStimuli.FIG4);
        files.put("fig5c.txt", LaminartStimuli.FIG5);
        Map<String, byte[]> data = new LinkedHashMap<>();
        for (String f : files.keySet()) { // the seal, before either file is parsed
            byte[] d = bytes(f);
            assertSealed(f, d);
            data.put(f, d);
        }
        for (var e : files.entrySet()) {
            List<Sample> ss = samples(data.get(e.getKey()));
            var names = ss.stream().map(Sample::curve).distinct().toList();
            assertEquals(1, names.size(), e.getKey() + " curves " + names + ": the rule names one curve per figure");
            Readout ro = readout(e.getValue());
            r.run(ro);
            String gate = e.getKey().startsWith("fig4") ? "G4" : "G5";
            r.line("%s %s, [z]+ plane 1, mean of rows 5-6; FP32 error %.2e", gate, e.getKey(), ro.err());
            boolean all = true;
            int skipped = 0;
            for (Sample s : ss) {
                if (s.status().equals("clipped-end")) {
                    skipped++;
                    continue;
                }
                int cell = (int) Math.round(s.x());
                all &= r.amount(gate + " cell " + cell + " " + s.status(), expected(s), ro.kit()[cell - 1],
                                ro.fp64()[cell - 1], ro.err());
            }
            r.line("%s verdict: amounts %s (clipped-end not compared: %d)", gate, all ? "PASS" : "MISS", skipped);
        }
        r.write(dir().resolve("score-heldout.txt"));
        assertTrue(r.problems.isEmpty(), "stationary runs: " + r.problems);
        assertTrue(r.compared > 0, "held-out samples compared");
    }
}
