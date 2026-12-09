// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.kg14.Kg14ScaleStudy.Geometry;
import com.hellblazer.lamina.cortical.kg14.Kg14ScaleStudy.Trial;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Exercises the lamina-8jf scale-study harness ({@link Kg14ScaleStudy}, run in full by {@link Kg14ScaleStudyTest})
 * on a few small trials: each run D0, R0 to R3 on a tiny set, and the properties the protocol asks of the harness
 * (docs/masking-field/kg14-scale-study/PROTOCOL.md section 9): the analytic norm table of section 3, D0's counts, the
 * observer's non-interference and closure on a 64-chunk run, recomputed bu, ff and m equal to the circuit's at 64 and
 * 205 chunks (with a wrong normalizer shown to break the agreement), ff = 0 for J and the J+ of a 205-chunk
 * prefix, CF-N's identity at n = 5 on four lists and its difference at n = 6, and the existing oracle path unchanged
 * when no normalizer is given.
 */
class Kg14ScaleStudyHarnessTest {

    static final double DT = Kg14ScaleStudy.DT;

    static Trial trial(int n, int seed, int len) { return new Trial(n, seed, Kg14ScaleStudy.prefix(len)); }

    /** A miss with its partner, and a 4-item list at each size (no superset exists for those). */
    static List<Trial> tiny() {
        return List.of(trial(5, 0, 2), trial(6, 0, 2), trial(5, 0, 4), trial(6, 0, 4), trial(4, 0, 2));
    }

    // ------------------------------------------------------------------------------------------ section 3, no run

    /** The norm table of section 3 and F5's closed forms, against the reference's own loops where they are cheap. */
    @Test
    void analyticNormTable() {
        long[][] table = {{5, 1214, 1723, 2232, 2741}, {6, 3027, 4188, 5349, 6510}, {7, 6296, 8511, 10726, 12941},
                          {8, 11615, 15382, 19149, 22916}, {9, 19674, 25587, 31500, 37413}};
        long[] chunks = {0, 0, 0, 0, 0, 205, 516, 1099, 2080, 3609};
        for (long[] row : table) {
            int n = (int) row[0];
            assertEquals(chunks[n], Kg14ScaleStudy.chunkCount(n));
            for (int s = 1; s <= 4; s++) assertEquals(row[s], Kg14ScaleStudy.norm(n, s), "norm at " + n + " items, |K| " + s);
        }
        for (int n : new int[] {4, 5, 6}) {
            Geometry g = new Geometry(Kg14Fixture.field(0, n));
            Kg14Equations eq = new Kg14Equations(g.d);
            for (int j = 0; j < g.nc; j++) assertEquals(Kg14ScaleStudy.norm(n, g.size[j]), eq.norm(j), "chunk " + j + " at " + n);
        }
        // the printed ratios
        assertEquals(1.419, Kg14ScaleStudy.norm(5, 2) / (double) Kg14ScaleStudy.norm(5, 1), 5e-4);
        assertEquals(1.301, Kg14ScaleStudy.norm(9, 2) / (double) Kg14ScaleStudy.norm(9, 1), 5e-4);
        assertEquals(1.188, Kg14ScaleStudy.norm(9, 4) / (double) Kg14ScaleStudy.norm(9, 3), 5e-4);
        // F6: asymmetry and the collective twin ratio
        assertEquals(2.84, Kg14ScaleStudy.couplings(5, 1)[2], 5e-3);
        assertEquals(2.60, Kg14ScaleStudy.couplings(9, 1)[2], 5e-3);
        assertEquals(11.4, Kg14ScaleStudy.couplings(5, 1)[3], 5e-2);
        assertEquals(20.8, Kg14ScaleStudy.couplings(9, 1)[3], 5e-2);
        assertEquals(5.8, Kg14ScaleStudy.couplings(5, 2)[3], 5e-2);
        assertEquals(12.9, Kg14ScaleStudy.couplings(9, 2)[3], 5e-2);
        assertEquals(3.3, Kg14ScaleStudy.couplings(5, 3)[3], 5e-2);
        assertEquals(9.5, Kg14ScaleStudy.couplings(9, 3)[3], 5e-2);
        double fall = Kg14ScaleStudy.couplings(5, 1)[0] / Kg14ScaleStudy.couplings(9, 1)[0];
        assertTrue(fall > 14 && fall < 16, "the pairwise coupling falls " + fall + " times from 205 to 3,609 chunks");
        assertEquals(null, Kg14ScaleStudy.couplings(5, 4));
    }

    @Test
    void theTrialSetIsTheHoldOutAndItsPartners() {
        List<Trial> all = Kg14ScaleStudy.trials();
        assertEquals(100, all.size());
        assertEquals(80, all.stream().filter(t -> t.n() > 5).count());
        assertEquals(20, all.stream().filter(t -> t.n() == 5).count());
        assertEquals(100, all.stream().map(Trial::key).distinct().count());
        assertTrue(all.stream().allMatch(t -> t.list()[t.len() - 1] == t.len() - 1));
    }

    /** Classes: the counts at 205 chunks are the closed forms of F1 and F6, and every chunk is in exactly one class. */
    @Test
    void classesPartitionTheField() {
        Geometry g = new Geometry(Kg14Fixture.field(0, 5));
        int[] list = {0, 1};
        int j = g.exact(list), pm = Kg14ScaleStudy.pmask(list);
        int js = -1;
        for (int k = 0; k < g.nc && js < 0; k++) if (g.properSuper(k, pm, 2) && g.size[k] == 3) js = k;
        byte[] cj = Kg14ScaleStudy.classify(g, list, j, js, js), cs = Kg14ScaleStudy.classify(g, list, js, j, js);
        int[] nj = new int[8], ns = new int[8];
        for (int k = 0; k < g.nc; k++) {
            nj[cj[k]]++;
            ns[cs[k]]++;
        }
        assertEquals(g.nc, Arrays.stream(nj).sum());
        assertEquals(1, nj[Kg14ScaleStudy.Cls.SELF.ordinal()]);
        assertEquals(1, nj[Kg14ScaleStudy.Cls.PAIR.ordinal()]);
        assertEquals(1, ns[Kg14ScaleStudy.Cls.SELF.ordinal()]);
        assertEquals(1, ns[Kg14ScaleStudy.Cls.PAIR.ordinal()]);
        // J* = P + {k}: the n - |P| orderings' twins are n - |P| - 1 besides J*
        assertEquals(5 - 2 - 1, nj[Kg14ScaleStudy.Cls.TWINS.ordinal()]);
        assertEquals(5 - 2 - 1, g.twinCount(js, list));
        assertEquals(1, nj[Kg14ScaleStudy.Cls.PERM.ordinal()], "the other ordering of P's set");
        assertEquals(2, nj[Kg14ScaleStudy.Cls.SUB.ordinal()], "{0} and {1}");
        assertArrayEquals(nj, ns, "SELF and PAIR swap, every other class is the same set of chunks");
        // without a J* the pair and twin classes are empty
        byte[] alone = Kg14ScaleStudy.classify(g, list, j, -1, -1);
        for (byte c : alone) assertTrue(c != Kg14ScaleStudy.Cls.PAIR.ordinal() && c != Kg14ScaleStudy.Cls.TWINS.ordinal());
    }

    // ------------------------------------------------------------------------------------------ the instrument

    private static Kg14ScaleStudy.Out observed(Trial t, double[] norms, Kg14ScaleStudy.Instrument[] holder) {
        var fs = new Kg14ScaleStudy.Fields();
        fs.use(t);
        var plain = Kg14ScaleStudy.runKitToPick(fs.circuit, fs.ref, t, DT);
        float[] c = fs.circuit.upper().state().clone();
        int j = fs.g.exact(t.list()), js = Kg14ScaleStudy.chooseJs(fs.g, t.list(), plain.pick, c);
        var ref = norms == null ? fs.ref : new Kg14Equations(fs.g.d, norms);
        var in = new Kg14ScaleStudy.Instrument(fs.g, ref, t.list(), j, js, DT, Set.of(plain.at));
        var out = Kg14ScaleStudy.runKitInstrumented(fs.g, fs.circuit, t, in, DT);
        holder[0] = in;
        // non-interference: the observed run reaches the pick the plain run reached, with the same c, bit for bit
        assertEquals(plain.pick, out.pick, t.key());
        assertEquals(plain.at, out.at, t.key());
        assertEquals(Kg14ScaleStudy.hash(c, fs.g.nc), out.atPick.hash(), t.key());
        return out;
    }

    /** At 64 and 205 chunks the recomputed bu, ff and m equal the circuit's, the observer does not interfere, and G closes. */
    @Test
    void recomputedSumsAgreeAndTheGapCloses() {
        for (Trial t : List.of(trial(4, 0, 2), trial(4, 0, 4), trial(5, 0, 2), trial(5, 1, 1), trial(5, 0, 3))) {
            var holder = new Kg14ScaleStudy.Instrument[1];
            observed(t, null, holder);
            var in = holder[0];
            assertTrue(in.maxRelBu <= Kg14ScaleStudy.AGREE && in.maxRelFf <= Kg14ScaleStudy.AGREE && in.maxRelM <= Kg14ScaleStudy.AGREE,
                       t.key() + ": bu " + in.maxRelBu + " ff " + in.maxRelFf + " m " + in.maxRelM);
            assertTrue(in.maxRelM > 0, "the masking was compared, and differs in the last digits: it is not read from the circuit");
            assertEquals(0, in.f3Violations, "F3: ff of J and J* is 0 at every step");
            assertTrue(Math.abs(in.pick.resid()) <= Kg14ScaleStudy.CLOSURE_PICK || Double.isNaN(in.pick.resid()), t.key() + " pick closure " + in.pick.resid());
            assertTrue(Math.abs(in.end.resid()) <= Kg14ScaleStudy.CLOSURE_END || Double.isNaN(in.end.resid()), t.key() + " end closure " + in.end.resid());
            assertTrue(Math.abs(in.end.residJ()) <= Kg14ScaleStudy.CLOSURE_END, t.key() + " J closure " + in.end.residJ());
            assertTrue(in.rows.size() >= Kg14Protocol.steps(DT) / in.rowEvery + 1, "a row every 1/16 time unit and one at t = 30");
            assertEquals(0, in.rowSteps.get(0));
            assertEquals(Kg14Protocol.steps(DT), (int) in.rowSteps.get(in.rowSteps.size() - 1), "the last row is t = 30");
        }
    }

    /** Non-vacuity: with the wrong normalizer the recomputed m disagrees with the circuit's (a term error, above 1e-3). */
    @Test
    void aWrongNormalizerBreaksTheAgreement() {
        var holder = new Kg14ScaleStudy.Instrument[1];
        Trial t = trial(6, 0, 2);
        observed(t, Kg14ScaleStudy.cfnNorms(), holder);
        assertTrue(holder[0].maxRelM > Kg14ScaleStudy.TERM_ERROR, "m disagrees by " + holder[0].maxRelM);
        assertEquals(0.0, holder[0].maxRelBu, 1e-5);
    }

    /** F3 at 205 chunks, read from the circuit: ff of J and of every J+ of the prefix is 0, ff of a chunk with an unpresented item is not. */
    @Test
    void feedforwardOfJAndEverySupersetIsZero() {
        Trial t = trial(5, 0, 2);
        var fs = new Kg14ScaleStudy.Fields();
        fs.use(t);
        Geometry g = fs.g;
        int pm = Kg14ScaleStudy.pmask(t.list()), j = g.exact(t.list());
        List<Integer> supers = new ArrayList<>();
        int outside = -1;
        for (int k = 0; k < g.nc; k++) {
            if (g.properSuper(k, pm, 2)) supers.add(k);
            if ((g.mask[k] & pm) == 0 && outside < 0) outside = k;
        }
        assertEquals(3 * 6 + 3 * 24, supers.size(), "supersets of {0 1}: size 3 (3 sets x 6 orders) and size 4 (3 sets x 24)");
        float[] in = fs.circuit.input();
        java.util.Arrays.fill(in, 0f);
        fs.circuit.reset();
        double maxOutside = 0;
        for (int s = 0; s < 1200; s++) {
            Kg14Protocol.write(t.list(), s, DT, in, g.n, 0, 1);
            fs.circuit.step((float) DT);
            assertEquals(0f, fs.circuit.feedforward(j, 0), "J at step " + s);
            for (int k : supers) assertEquals(0f, fs.circuit.feedforward(k, 0), "J+ " + k + " at step " + s);
            maxOutside = Math.max(maxOutside, fs.circuit.feedforward(outside, 0));
        }
        assertTrue(maxOutside > 0, "a chunk of unpresented items does receive the off-surround");
    }

    // ------------------------------------------------------------------------------------------ CF-N and the oracle

    /** The oracle's existing path is unchanged when no normalizer is given, and an override equal to the field's own is the identity. */
    @Test
    void cfnIsTheIdentityAtFiveItemsAndNotAtSix() {
        double[] norms = Kg14ScaleStudy.cfnNorms();
        for (int n : new int[] {5, 6}) {
            Geometry g = new Geometry(Kg14Fixture.field(0, n));
            for (int len = 1; len <= 4; len++) {
                int[] list = Kg14ScaleStudy.prefix(len);
                Kg14Oracle plain = new Kg14Oracle(g.d, 1, true), cfn = new Kg14Oracle(g.d, 1, true, norms);
                Kg14Oracle own = new Kg14Oracle(g.d, 1, true, ownNorms(n));
                boolean identical = true, ownIdentical = true;
                for (int s = 0; s < Kg14Protocol.steps(DT); s++) {
                    Kg14Protocol.write(list, s, DT, plain.input(), n, 0, 1);
                    Kg14Protocol.write(list, s, DT, cfn.input(), n, 0, 1);
                    Kg14Protocol.write(list, s, DT, own.input(), n, 0, 1);
                    plain.step((float) DT);
                    cfn.step((float) DT);
                    own.step((float) DT);
                    identical &= Arrays.equals(plain.up, cfn.up) && Arrays.equals(plain.lo, cfn.lo);
                    ownIdentical &= Arrays.equals(plain.up, own.up) && Arrays.equals(plain.lo, own.lo);
                }
                assertTrue(ownIdentical, n + " items, list " + len + ": an override equal to the field's own norms changes nothing");
                assertEquals(n == 5, identical, n + " items, list " + len + ": CF-N is the identity exactly at 5 items");
            }
        }
        // the reference takes the same override and is unchanged without it
        Geometry g = new Geometry(Kg14Fixture.field(0, 6));
        Kg14Equations plain = new Kg14Equations(g.d), own = new Kg14Equations(g.d, ownNorms(6)), cfn = new Kg14Equations(g.d, norms);
        for (int j = 0; j < g.nc; j++) {
            assertEquals(plain.norm(j), own.norm(j));
            assertEquals(norms[g.size[j]], cfn.norm(j));
        }
        assertThrows(IllegalArgumentException.class, () -> new Kg14Equations(g.d, new double[] {0, 1}));
    }

    private static double[] ownNorms(int n) {
        double[] out = new double[Kg14Params.MAX_LIST + 1];
        for (int s = 1; s <= Kg14Params.MAX_LIST; s++) out[s] = Kg14ScaleStudy.norm(n, s);
        return out;
    }

    // ------------------------------------------------------------------------------------------ the runs

    /** D0 on the tiny set: it passes, and it reports what it examined. */
    @Test
    void d0OnTheTinySet(@TempDir Path dir) throws IOException {
        var gate = Kg14ScaleStudy.d0(tiny(), dir);
        assertTrue(gate.passed(), String.join("\n", gate.lines()));
        String text = Files.readString(dir.resolve(Kg14ScaleStudy.STATIC));
        assertTrue(text.contains("D0 GATE PASS"), text);
        assertTrue(text.contains("F1 r vectors: "), text);
        assertTrue(text.contains("F5 n=6 (516 chunks)"), text);
        assertTrue(text.contains("F5 chunks checked: " + (205 + 516 + 64)), text);
        assertTrue(text.contains("class partition: "), text);
        assertTrue(Kg14ScaleStudy.gatePassed(dir, "D0"));
    }

    /** R0 to R3 on the tiny set, each gate passing, the files written, the miss found and read open-loop. */
    @Test
    void everyRunOnTheTinySet(@TempDir Path dir) throws IOException {
        List<Trial> trials = tiny();
        var ref = new Kg14ScaleStudy.Reference();
        var r0 = Kg14ScaleStudy.r0(trials, dir, ref, DT);
        assertTrue(r0.passed(), String.join("\n", r0.lines()));
        var rows0 = Kg14ScaleStudy.rowsOf(dir, "R0");
        assertEquals(trials.size(), rows0.size());
        var miss = rows0.get(trial(6, 0, 2).key());
        assertEquals("0", miss.get("P"), "n = 6, seed 0, list 0 1 is one of the nine misses");
        assertTrue(Kg14ScaleStudy.inum(miss, "Jstar") >= 0);
        assertEquals("NA", rows0.get(trial(6, 0, 4).key()).get("Jstar"), "no superset of a 4-item list");
        assertEquals("NA", miss.get("argmax30"), "R0 stops at the pick");

        var r1 = Kg14ScaleStudy.r1(trials, dir, DT);
        assertTrue(r1.passed(), String.join("\n", r1.lines()));
        assertTrue(Kg14ScaleStudy.gatePassed(dir, "R1"));
        var f2 = r1.info.stream().filter(l -> l.startsWith("F2: ")).findFirst().orElseThrow();
        assertTrue(Integer.parseInt(f2.split(" ")[1]) > 0, "F2 compared rows: " + f2);
        var rows1 = Kg14ScaleStudy.rowsOf(dir, "R1");
        assertEquals("0", rows1.get(trial(6, 0, 2).key()).get("P"));
        assertEquals("1", rows1.get(trial(5, 0, 2).key()).get("P"));
        assertEquals("1", rows1.get(trial(6, 0, 4).key()).get("P"));
        assertEquals("1", rows1.get(trial(6, 0, 4).key()).get("A"), "no superset exists");
        assertTrue(Files.exists(dir.resolve("trace").resolve("n6-s0-l2.tsv")));
        var trace = Kg14ScaleStudy.Trace.read(dir.resolve("trace").resolve("n6-s0-l2.tsv"));
        assertTrue(trace.has(0) && trace.has(Kg14Protocol.steps(DT)) && trace.has(16) && !trace.has(15));
        assertTrue(trace.has(Kg14ScaleStudy.inum(rows1.get(trial(6, 0, 2).key()), "pick_step")), "a row at the pick");
        assertTrue(trace.has(Kg14ScaleStudy.inum(rows1.get(trial(5, 0, 2).key()), "pick_step")), "a row at the partner's pick");
        assertTrue(Files.readString(dir.resolve("gap.tsv")).lines().anyMatch(l -> l.startsWith("R1\t6\t0\t0 1\t")));
        assertFalse(Files.readString(dir.resolve("gap.tsv")).lines().anyMatch(l -> l.startsWith("R1\t6\t0\t0 1 2 3\t")), "4-item lists have no gap rows");

        var r2 = Kg14ScaleStudy.r2(trials, dir, DT);
        assertTrue(r2.passed(), String.join("\n", r2.lines()));

        var r3 = Kg14ScaleStudy.r3(trials, dir, DT, false);
        assertTrue(r3.gate().passed(), String.join("\n", r3.gate().lines()));
        assertFalse(r3.breach());
        assertTrue(String.join("\n", r3.gate().lines()).contains("identity at n = 5: 2 of 2 partners equal R2 bit for bit"), String.join("\n", r3.gate().lines()));
        assertTrue(Files.exists(dir.resolve("trace-cfn").resolve("n6-s0-l2.tsv")));

        // the tsv keeps every run's rows
        var all = Kg14ScaleStudy.readTsv(dir.resolve("trials.tsv"));
        assertEquals(4 * trials.size(), all.size());
        assertEquals(Set.of("R0", "R1", "R2", "R3"), new HashSet<>(all.stream().map(r -> r.get("run")).toList()));
        // a rerun of one run replaces only its own rows
        Kg14ScaleStudy.r2(trials, dir, DT);
        assertEquals(4 * trials.size(), Kg14ScaleStudy.readTsv(dir.resolve("trials.tsv")).size());

        // the open-loop reading of the miss
        var open = Kg14ScaleStudy.openLoop(trial(6, 0, 2), dir, rows1, DT);
        assertTrue(open.haveRows(), open.line());
        int pulseEnd = Kg14ScaleStudy.pulseEndStep(2, DT);
        assertTrue(open.tcmp() >= pulseEnd && open.tcmp() <= Math.min(Kg14ScaleStudy.inum(rows1.get(trial(6, 0, 2).key()), "pick_step"),
                                                                    Kg14ScaleStudy.inum(rows1.get(trial(5, 0, 2).key()), "pick_step")), open.line());
        assertEquals(8, open.against().length);

        // the analysis files and the summary
        Kg14ScaleStudy.scaling(trials, dir, DT);
        var scaling = Files.readAllLines(dir.resolve("scaling.tsv"));
        assertTrue(scaling.size() > 1, "scaling rows");
        Map<String, String> statuses = Kg14ScaleStudy.cfn(trials, dir);
        assertEquals(trials.size(), statuses.size());
        List<String> summary = Kg14ScaleStudy.summary(trials, dir, DT);
        String text = String.join("\n", summary);
        assertTrue(text.contains("P misses 1"), text);
        assertTrue(text.contains("D0: not run") && text.contains("R0: GATE PASS") && text.contains("R3: GATE PASS"), text);
        assertTrue(text.contains("passes used"), text);
    }

    /** Non-vacuity of R0: a recorded pick that is not the kit's, and not a tie of it, fails the gate. */
    @Test
    void r0FailsOnAWrongRecordedPick(@TempDir Path dir) {
        var lying = new Kg14ScaleStudy.Reference() {
            @Override int winner(Trial t) { return super.winner(t) == 0 ? 1 : 0; }
        };
        var gate = Kg14ScaleStudy.r0(List.of(trial(5, 0, 2)), dir, lying, DT);
        assertFalse(gate.passed());
        assertEquals(1, gate.o0.size());
        assertFalse(Kg14ScaleStudy.gatePassed(dir, "R0"));
        assertTrue(Files.exists(dir.resolve("reproduction.txt")));
    }

    /** Ulp distance used by F2. */
    @Test
    void ulpDistance() {
        assertEquals(0, Kg14ScaleStudy.ulps(1f, 1f));
        assertEquals(1, Kg14ScaleStudy.ulps(1f, Math.nextUp(1f)));
        assertEquals(2, Kg14ScaleStudy.ulps(Math.nextUp(Math.nextUp(1f)), 1f));
        assertTrue(Kg14ScaleStudy.ulps(-1f, 1f) > 1);
        assertEquals(0, Kg14ScaleStudy.ulps(0f, -0f));
    }
}
