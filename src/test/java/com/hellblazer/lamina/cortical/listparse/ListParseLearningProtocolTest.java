// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import com.hellblazer.lamina.cortical.learning.LearningRecords;
import com.hellblazer.lamina.cortical.pathway.InstarLaw;
import com.hellblazer.lamina.cortical.pathway.OutstarLaw;
import com.hellblazer.lamina.cortical.pathway.Precision;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-099 Phase 1 Step 3 (lamina-fs7.7), the G08 presentation runner on the production {@link ListParseKitCircuit} with
 * eqs 6 and 8 attached, on the Fig 13 field (six items, six prefix chunks) at the published dt of 5e-5, under each OR-6
 * reading.
 *
 * <p>Rules under test: OR-1 (rest before every presentation, the weights carry over), checkpoint 0 before any
 * learning with the window winners of Fig 13 (control (i): chunk m wins window m with the top-down term off), a
 * checkpoint that leaves hi and lo bit-equal, the record layout and the manifest of control (e), and the integral of
 * eq 6 over a presentation against the weight the runner recorded.
 */
class ListParseLearningProtocolTest {

    static final int N = 6;
    static final ListParseProtocol PROTOCOL = ListParseProtocol.serial(0, 1, 2, 3, 4, 5);

    static ListParseDescription field(boolean topDown) {
        return ListParseDescription.prefixes(N, ListParseParams.published().withTopDown(topDown));
    }

    static ListParseLearningProtocol.Learner learner(boolean topDown) {
        return new ListParseLearningProtocol.Learner(field(topDown), Precision.COMPENSATED, PROTOCOL);
    }

    // ------------------------------------------------------------------------------------------ checkpoint 0

    /**
     * Checkpoint 0 is taken before any learning, from the frozen W(0) = M(0) = .001, and with the top-down term off
     * the winner in window m, at its end and at its middle, is chunk m - 1 (control (i)): the readings the runner takes
     * are the readings of Fig 13.
     */
    @Test
    void checkpointZeroIsTakenBeforeLearningAndWindowMHasChunkMTheWinner() {
        var learner = learner(false);
        var cp = learner.checkpoint();
        assertEquals(0, cp.presentations());
        assertArrayEquals(new int[] {0, 1, 2, 3, 4, 5}, cp.windows().end());
        assertArrayEquals(new int[] {0, 1, 2, 3, 4, 5}, cp.windows().mid());
        for (double v : cp.w()) assertTrue(v == 0 || v == (double) ListParseParams.INITIAL_WEIGHT, "W(0) " + v);
        for (double v : cp.m()) assertEquals(ListParseParams.INITIAL_WEIGHT, v, 0.0, "M(0)");
        assertEquals(21, Arrays.stream(cp.w()).filter(v -> v != 0).count(), "21 taps: chunk k holds items 0..k");
        assertEquals(36, cp.m().length);
        // the winner of window m is also the largest C at the window's end
        for (int m = 0; m < N; m++) {
            double[] c = cp.windows().endC()[m];
            int arg = 0;
            for (int j = 1; j < N; j++) if (c[j] > c[arg]) arg = j;
            assertEquals(arg, cp.windows().end()[m], "window " + m);
        }
        assertEquals(0, learner.presentations());
    }

    // ------------------------------------------------------------------------------------------ OR-1

    /** Observes the circuit before step 0 and the lowest value of X along every presentation. */
    static final class Watch implements ListParseLearningProtocol.Observer {
        boolean atRest = true;
        int starts;
        float minX = Float.POSITIVE_INFINITY;

        @Override
        public void before(long step, ListParseKitCircuit c) {
            if (step == 0) {
                starts++;
                for (int i = 0; i < c.items(); i++) atRest &= c.x(i, 0) == 0f && c.y(i, 0) == 0f;
                for (int j = 0; j < c.chunks(); j++) atRest &= c.c(j, 0) == 0f;
            }
            for (int i = 0; i < c.items(); i++) minX = Math.min(minX, c.x(i, 0));
        }
    }

    /**
     * OR-1: every presentation starts from rest with x = y = c = 0 and the weights carried over, hi and lo, after a
     * presentation that left the activities away from 0 (so the check is not vacuous). X never goes below 0, so eq 6's
     * X as printed and [X]+ are the same number and the instar needs no rectification.
     */
    @Test
    void everyPresentationStartsFromRestAndTheWeightsCarryOver() {
        var learner = learner(true);
        var watch = new Watch();
        var first = learner.present(watch);
        double awayFromRest = 0;
        for (int j = 0; j < N; j++) awayFromRest += Math.abs(learner.circuit().c(j, 0));
        for (int i = 0; i < N; i++) awayFromRest += Math.abs(learner.circuit().y(i, 0));
        assertTrue(awayFromRest > 1e-3, "the first presentation leaves the circuit away from rest: " + awayFromRest);
        var second = learner.present(watch);
        assertEquals(2, watch.starts);
        assertTrue(watch.atRest, "x = y = c = 0 at the start of each presentation");
        assertTrue(watch.minX >= 0f, "X is never negative: " + watch.minX);
        assertEquals(1, first.number());
        assertEquals(2, second.number());
        double moved = 0;
        for (int p = 0; p < first.w().length; p++) moved += Math.abs(second.w()[p] - first.w()[p]);
        assertTrue(moved > 0, "the weights carried over and moved again");
    }

    // ------------------------------------------------------------------------------------------ the laws at work

    /**
     * Under each OR-6 reading one presentation moves W on the chunks' own taps by the integral of eq 6, A - W0 B at first
     * order (B is about 1e-6 so the closure 1 - exp(-B) is B to 1e-6), with the gate f2 of eq 7 on [C]+ and the sum over
     * every item k != i. The integral is accumulated here in double along the production trajectory (left point) and
     * compared with the change in the exact weight the runner records; M moves by eq 8 in both readings (it is recorded
     * whether or not the term reads it). Chunk 5, whose gate opens the widest, is the one checked closely.
     */
    @Test
    void aPresentationMovesWByTheIntegralOfEq6AndMByEq8UnderEitherReading() {
        for (boolean topDown : new boolean[] {false, true}) {
            var learner = learner(topDown);
            double[] w0 = learner.exactW(), m0 = learner.exactM();
            var instar = learner.circuit().instar();
            double f2Cube = (double) ListParseParams.F2_HALF * ListParseParams.F2_HALF * ListParseParams.F2_HALF;
            double dtD = 1.0 / PROTOCOL.stepsPerUnit();
            double[] a = new double[instar.weights().value().length], b = new double[a.length];
            double[][] am = new double[N][N];
            double[] bm = new double[N];
            var rows = instar.weights();
            var p = learner.present(new ListParseLearningProtocol.Observer() {
                @Override
                public void before(long step, ListParseKitCircuit c) {
                    double sum = 0;
                    for (int i = 0; i < N; i++) sum += c.x(i, 0);
                    for (int j = 0; j < N; j++) {
                        double cj = Math.max(c.c(j, 0), 0), c3 = cj * cj * cj, g = c3 / (f2Cube + c3);
                        for (int q = rows.start()[j]; q < rows.start()[j + 1]; q++) {
                            double x = c.x(rows.column()[q], 0);
                            a[q] += g * x * dtD;
                            b[q] += g * (x + 2 * (sum - x)) * dtD; // d1 = 1, h1 = 2, every item k != i
                        }
                        bm[j] += g * dtD;
                        for (int i = 0; i < N; i++) am[j][i] += g * c.y(i, 0) * dtD;
                    }
                }
            });
            double peakDw = 0;
            for (int q = 0; q < a.length; q++) {
                double dw = p.w()[q] - w0[q];
                double predicted = a[q] - w0[q] * b[q];
                peakDw = Math.max(peakDw, Math.abs(predicted));
                assertEquals(predicted, dw, 2e-3 * Math.abs(predicted) + 1e-12, "W tap " + q + " top-down " + topDown);
            }
            assertTrue(peakDw > 1e-8, "the gate opened and W moved: " + peakDw);
            // eq 8: M_ji item-major at i * chunks + j, first order a2 (Am - M0 Bm)
            double peakDm = 0;
            for (int j = 0; j < N; j++) {
                for (int i = 0; i < N; i++) {
                    double dm = p.m()[i * N + j] - m0[i * N + j];
                    double predicted = am[j][i] - m0[i * N + j] * bm[j];
                    peakDm = Math.max(peakDm, Math.abs(predicted));
                    assertEquals(predicted, dm, 2e-3 * Math.abs(predicted) + 1e-12, "M " + j + "," + i + " top-down " + topDown);
                }
            }
            assertTrue(peakDm > 1e-8, "M moved: " + peakDm);
        }
    }

    // ------------------------------------------------------------------------------------------ checkpoints

    /** A checkpoint leaves hi and lo of W and of M bit-equal and the learning circuit's state where it was. */
    @Test
    void aCheckpointLeavesHiAndLoBitEqual() {
        var learner = learner(true);
        learner.present();
        InstarLaw instar = learner.circuit().instar();
        OutstarLaw outstar = learner.circuit().outstar();
        float[] wHi = instar.weights().value().clone();
        float[] wLo = new float[wHi.length];
        for (int p = 0; p < wLo.length; p++) wLo[p] = instar.lo(p);
        float[] mHi = new float[36], mLo = new float[36];
        outstar.frozen(mHi);
        for (int p = 0; p < 36; p++) mLo[p] = outstar.lo(p);
        float[] lower = learner.circuit().lower().state().clone(), upper = learner.circuit().upper().state().clone();
        boolean live = false;
        for (float v : wLo) live |= v != 0f;
        for (float v : mLo) live |= v != 0f;
        assertTrue(live, "the compensation is live, so lo is worth comparing");
        var cp = learner.checkpoint();
        assertEquals(1, cp.presentations());
        for (int p = 0; p < wHi.length; p++) {
            assertEquals(Float.floatToRawIntBits(wHi[p]), Float.floatToRawIntBits(instar.weights().value()[p]), "W hi " + p);
            assertEquals(Float.floatToRawIntBits(wLo[p]), Float.floatToRawIntBits(instar.lo(p)), "W lo " + p);
        }
        float[] mHiAfter = new float[36];
        outstar.frozen(mHiAfter);
        for (int p = 0; p < 36; p++) {
            assertEquals(Float.floatToRawIntBits(mHi[p]), Float.floatToRawIntBits(mHiAfter[p]), "M float(hi-lo) " + p);
            assertEquals(Float.floatToRawIntBits(mLo[p]), Float.floatToRawIntBits(outstar.lo(p)), "M lo " + p);
        }
        assertArrayEquals(lower, learner.circuit().lower().state());
        assertArrayEquals(upper, learner.circuit().upper().state());
        assertArrayEquals(learner.exactW(), cp.w(), "the record carries the exact weights");
        assertArrayEquals(learner.exactM(), cp.m());
    }

    /**
     * The frozen copy is {@code float(hi - lo)} of every W tap and every M entry, M returned to the description's
     * [chunk][item] layout from the item-major array the circuit keeps, and W zero off the chunks' members.
     */
    @Test
    void theFrozenCopyHoldsTheNearestFloatOfEveryExactWeight() {
        var learner = learner(true);
        learner.present();
        var frozen = learner.frozenDescription();
        var rows = learner.circuit().instar().weights();
        for (int j = 0; j < N; j++) {
            for (int q = rows.start()[j]; q < rows.start()[j + 1]; q++) {
                assertEquals((float) learner.exactW()[q], frozen.w()[rows.column()[q] * N + j], 0f, "W tap " + q);
            }
        }
        long nonzero = 0;
        for (float v : frozen.w()) if (v != 0f) nonzero++;
        assertEquals(21, nonzero);
        double[] m = learner.exactM();
        for (int j = 0; j < N; j++) {
            for (int i = 0; i < N; i++) {
                assertEquals((float) m[i * N + j], frozen.m()[j * N + i], 0f, "M " + j + "," + i);
            }
        }
    }

    /**
     * The checkpoint after learning reads the frozen copy, not the learning circuit: a copy of the same weights with the
     * law off gives the same windows to the bit. (Presented on a second, law-free kit circuit built from the frozen
     * description here, independently of the runner.)
     */
    @Test
    void theCheckpointReadsTheFrozenCopyOnACircuitWithNoLaw() {
        var learner = learner(true);
        learner.present();
        var cp = learner.checkpoint();
        var circuit = new ListParseKitCircuit(learner.frozenDescription(), 1);
        assertEquals(null, circuit.instar());
        int[] end = new int[N];
        long period = (long) PROTOCOL.ioi() * PROTOCOL.stepsPerUnit();
        circuit.reset();
        for (long s = 0; s < PROTOCOL.steps(); s++) {
            for (int m = 1; m <= N; m++) {
                if (s == m * period - PROTOCOL.stepsPerUnit() / 10) {
                    int best = 0;
                    for (int j = 1; j < N; j++) if (circuit.c(j, 0) > circuit.c(best, 0)) best = j;
                    end[m - 1] = best;
                }
            }
            PROTOCOL.write(s, circuit.input(), N, 0, 1);
            circuit.step(PROTOCOL.dt());
        }
        assertArrayEquals(end, cp.windows().end());
    }

    // ------------------------------------------------------------------------------------------ records

    static Set<String> files(Path dir) throws IOException {
        try (Stream<Path> s = Files.list(dir)) {
            return new TreeSet<>(s.map(p -> p.getFileName().toString()).filter(n -> !n.equals(LearningRecords.MANIFEST)).toList());
        }
    }

    /**
     * A run of 4 presentations with a checkpoint after every 2 writes the manifest first, checkpoint 0, and two block
     * files and the checkpoints at 2 and 4; the manifest lists exactly those files, they verify, and they read back equal
     * to an independent run of the same presentations (the runner is deterministic).
     */
    @Test
    void aRunWritesCheckpointZeroAndAManifestThatListsEveryFile(@TempDir Path dir) throws IOException {
        var d = field(true);
        ListParseLearningProtocol.run(d, Map.of("reading", "topdown-on"), Precision.COMPENSATED, PROTOCOL, 4, 2, dir);
        var manifest = LearningRecords.verify(dir);
        Set<String> declared = new TreeSet<>();
        manifest.entries().forEach(e -> declared.add(e.file()));
        assertEquals(declared, files(dir), "the manifest lists every file the run wrote");
        assertEquals(new TreeSet<>(Set.of("checkpoint-000.rec", "checkpoint-002.rec", "checkpoint-004.rec",
                                          "block-001.rec", "block-002.rec")), declared);
        assertEquals("g08", manifest.require("target"));
        assertEquals("true", manifest.require("topDown"));
        assertEquals("topdown-on", manifest.require("reading"));
        assertEquals("21", manifest.require("wTaps"));
        assertEquals("36", manifest.require("mEntries"));

        var cp0 = ListParseLearningProtocol.readCheckpoint(dir.resolve("checkpoint-000.rec"));
        var again = learner(true);
        var ref0 = again.checkpoint();
        assertEquals(0, cp0.presentations());
        assertArrayEquals(ref0.windows().end(), cp0.windows().end());
        assertArrayEquals(ref0.w(), cp0.w());
        assertArrayEquals(ref0.m(), cp0.m());

        for (int b = 1; b <= 2; b++) {
            var block = ListParseLearningProtocol.readBlock(dir.resolve(String.format("block-%03d.rec", b)));
            assertEquals(2 * (b - 1) + 1, block.first());
            assertEquals(2, block.presentations().size());
            for (var rec : block.presentations()) {
                var u = again.present();
                assertEquals(u.number(), rec.number());
                assertArrayEquals(u.windows().end(), rec.windows().end());
                assertArrayEquals(u.windows().mid(), rec.windows().mid());
                assertArrayEquals(u.w(), rec.w());
                assertArrayEquals(u.m(), rec.m());
            }
            var cp = ListParseLearningProtocol.readCheckpoint(dir.resolve(String.format("checkpoint-%03d.rec", 2 * b)));
            var ref = again.checkpoint();
            assertEquals(2 * b, cp.presentations());
            assertArrayEquals(ref.windows().end(), cp.windows().end());
            assertArrayEquals(ref.w(), cp.w());
        }
    }

    @Test
    void aRunRefusesPresentationsThatAreNotWholeBlocks(@TempDir Path dir) {
        assertThrows(IllegalArgumentException.class,
                     () -> ListParseLearningProtocol.run(field(false), Map.of(), Precision.COMPENSATED, PROTOCOL, 5, 2, dir));
    }

    /** Control (e): a declared file that is gone makes the set incomplete, whichever G08 file it is. */
    @Test
    void anIncompleteSetIsRefused(@TempDir Path dir) throws IOException {
        ListParseLearningProtocol.run(field(false), Map.of(), Precision.COMPENSATED, PROTOCOL, 2, 2, dir);
        LearningRecords.verify(dir);
        Files.delete(dir.resolve("checkpoint-002.rec"));
        var e = assertThrows(LearningRecords.IncompleteRecords.class, () -> LearningRecords.verify(dir));
        assertEquals(1, e.problems().size());
        assertTrue(e.problems().get(0).contains("checkpoint-002.rec is missing"));
    }

    /** A law on the kit refuses a batch above 1: the laws write shared weights, one trajectory at a time. */
    @Test
    void aLearningCircuitRefusesABatchAboveOne() {
        assertThrows(RuntimeException.class, () -> new ListParseKitCircuit(field(false), 2, Precision.COMPENSATED));
    }

    /** Both OR-6 readings run through the same learner, and the learner records which it ran. */
    @Test
    void eachReadingBuildsALearnerThatRecordsItsReading() {
        assertEquals(false, learner(false).description().params().topDown());
        assertEquals(true, learner(true).description().params().topDown());
        assertTrue(learner(true).circuit().outstar() != null && learner(false).circuit().outstar() != null,
                   "eq 8 runs under both readings");
    }
}
