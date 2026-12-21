// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.learning.LearningRecords;
import com.hellblazer.lamina.cortical.pathway.InstarLaw;
import com.hellblazer.lamina.cortical.pathway.Precision;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-099 Phase 1 Step 3 (lamina-fs7.7), the KG14 learning trial runner and the batched checkpoint runner, driven as
 * production classes on a small field: 4 items give 64 chunks (every ordered list of 1 to 4 items), the field of
 * Fig 6. The span-sized field (5 items, 205 chunks) is the same code with more chunks.
 *
 * <p>The trial rules under test are RDR-099's OR-1 (rest at every trial start, x = y = c = 0 and every Z = 1; the weights
 * carry over), OR-2 (the crossing is the first step end with some c > .2; the trial runs 5 more time units after it,
 * whatever the time; with no crossing by T_END it ends there with no winner) and the cyclic order of KG14 section 7.2, p. 15 (trial
 * k presents list ((k - 1) mod chunks) + 1). A checkpoint presents every chunk's own list from rest to a frozen copy of
 * the weights with a batch of every chunk and no law.
 */
class Kg14LearningProtocolTest {

    static final double DT = 1.0 / 256; // KG14's step, 2^-8
    static final int POST = 1280; // 5 time units at 2^-8
    static final int ITEMS = 4;
    static final long SEED = 5;

    static Kg14Description field() {
        return Kg14Description.seeded(ITEMS, SEED, Kg14Params.CHOSEN);
    }

    static Kg14LearningProtocol.Learner learner() {
        return new Kg14LearningProtocol.Learner(field(), Precision.COMPENSATED, DT);
    }

    // ------------------------------------------------------------------------------------------ OR-1: rest

    /** Observes the circuit at step 0 of each trial and the state a trial leaves behind. */
    static final class RestObserver implements Kg14LearningProtocol.Observer {
        int starts;
        boolean atRest = true;

        @Override
        public void before(int step, Kg14Circuit c) {
            if (step != 0) return;
            starts++;
            for (int i = 0; i < c.items(); i++) {
                atRest &= c.x(i, 0) == 0f && c.y(i, 0) == 0f && c.z(i, 0) == 1f;
            }
            for (int j = 0; j < c.chunks(); j++) {
                atRest &= c.c(j, 0) == 0f;
            }
        }
    }

    private static boolean restState(Kg14Circuit c) {
        for (int i = 0; i < c.items(); i++) {
            if (c.x(i, 0) != 0f || c.y(i, 0) != 0f || c.z(i, 0) != 1f) return false;
        }
        for (int j = 0; j < c.chunks(); j++) {
            if (c.c(j, 0) != 0f) return false;
        }
        return true;
    }

    /**
     * OR-1. Every trial starts with x, y and c at 0 and every Z at 1, state and gates both, after a trial that left them
     * far from it (asserted, so the check is not vacuous); the weights carried over, hi and lo.
     */
    @Test
    void everyTrialStartsFromRestAndTheWeightsCarryOver() {
        var learner = learner();
        var obs = new RestObserver();
        float[] w0 = learner.circuit().law().weights().value().clone();
        for (int k = 1; k <= 3; k++) {
            learner.present(k, obs);
            assertTrue(!restState(learner.circuit()), "trial " + k + " leaves the circuit away from rest");
            assertTrue(Math.abs(learner.circuit().z(learner.description().order(k - 1)[0], 0) - 1f) > 1e-3f,
                       "the habituative gate of the first item has moved: " + learner.circuit().z(learner.description().order(k - 1)[0], 0));
        }
        assertEquals(3, obs.starts);
        assertTrue(obs.atRest, "x = y = c = 0 and every Z = 1 at the start of each trial");
        double moved = 0;
        for (int p = 0; p < w0.length; p++) {
            moved += Math.abs(learner.circuit().law().exact(p) - w0[p]);
        }
        assertTrue(moved > 0, "the weights moved and were not reset: " + moved);
    }

    // ------------------------------------------------------------------------------------------ OR-2: crossing

    /**
     * OR-2. The winner and the crossing step are the readout's (Kg14Readout.select: the first step end with some
     * c > .2, argmax, lowest index on a tie) on a frozen copy of the weights the trial starts from, and the trial ends
     * exactly 5 time units (1280 steps) later. The law moves the weights by about 1e-9 a step, far too little to move a
     * crossing, so the frozen readout is the reference. Sampled on chunks of every size.
     */
    @Test
    void aTrialEndsFiveTimeUnitsAfterTheCrossingAtTheReadoutsPick() {
        var learner = learner();
        int[] sample = {0, 3, 4, 17, 30, 40, 63}; // sizes 1, 1, 2, 2, 3, 3, 4 (4 + 12 + 24 + 24 = 64 chunks)
        int checked = 0;
        for (int j : sample) {
            Kg14Readout.Pick pick = Kg14Readout.select(new Kg14Circuit(learner.frozenDescription(), 1),
                                                       new int[][] {learner.description().order(j)}, DT)[0];
            var trial = learner.present(j + 1);
            assertEquals(j, trial.chunk());
            assertTrue(pick.winner() >= 0, "the frozen readout crosses for chunk " + j);
            assertEquals(pick.winner(), trial.winner(), "winner of chunk " + j + "'s list");
            assertEquals(pick.step(), trial.cross(), "crossing step of chunk " + j + "'s list");
            assertEquals(trial.cross() + POST, trial.end(), "the trial runs 5 units (1280 steps) past the crossing");
            checked++;
        }
        assertEquals(sample.length, checked);
    }

    /**
     * OR-2. A trial whose list never drives c across .2 ends at T_END with no winner: an empty list gives no input, c
     * stays 0, nothing crosses. The trial runs the full horizon (T_END / dt steps), reports winner -1 and cross -1, and
     * learns nothing: gate integrals and weight changes are exactly 0.
     */
    @Test
    void aTrialWithNoCrossingEndsAtTEndWithNoWinner() {
        var learner = learner();
        var trial = learner.presentList(1, new int[0], Kg14LearningProtocol.Observer.NONE);
        assertEquals(-1, trial.winner());
        assertEquals(-1, trial.cross());
        assertEquals(Kg14Protocol.steps(DT), trial.end());
        assertEquals((int) (Kg14Params.T_END / DT), trial.end());
        assertTrue(Arrays.stream(trial.gamma()).allMatch(g -> g == 0.0), "no gate opens");
        assertTrue(Arrays.stream(trial.dW()).allMatch(d -> d == 0.0), "no weight moves");
    }

    /**
     * OR-2: "the trial then runs 5 more time units whatever the time". With the horizon cut to 100 steps past a trial's
     * crossing (the test seam; the real horizon is T_END = 30 and the chosen gains cross near t = 9), the crossing is
     * still found and the trial still ends 1280 steps after it, past the horizon; a list that never crosses ends at the
     * horizon.
     */
    @Test
    void aCrossingNearTheHorizonStillRunsFiveMoreUnitsPastIt() {
        int cross = learner().present(41).cross();
        assertTrue(cross > 0);
        var cut = new Kg14LearningProtocol.Learner(field(), Precision.COMPENSATED, DT, cross + 100);
        var t = cut.present(41);
        assertEquals(cross, t.cross());
        assertEquals(40, t.winner());
        assertEquals(cross + POST, t.end(), "the post-crossing run is not capped by the horizon");
        assertTrue(t.end() > cross + 100);
        var none = cut.presentList(2, new int[0], Kg14LearningProtocol.Observer.NONE);
        assertEquals(-1, none.winner());
        assertEquals(cross + 100, none.end(), "no crossing: the trial ends at the horizon");
    }

    // ------------------------------------------------------------------------------------------ trial order and records

    @Test
    void trialKPresentsTheOwnListOfChunkKMinusOneModChunks() {
        var learner = learner();
        int chunks = learner.description().chunkCount();
        assertEquals(64, chunks);
        for (int k : new int[] {1, 2, 64, 65, 66, 128, 129}) {
            var t = learner.present(k);
            assertEquals((k - 1) % chunks, t.chunk(), "trial " + k);
            assertEquals(k, t.number());
        }
        assertThrows(IllegalArgumentException.class, () -> learner.present(0));
    }

    /**
     * Carry item 1: per trial the winner, crossing and end steps, every chunk's gate integral, and per tap the change in
     * the exact weight. The winner's own trial opens its gate (gamma positive) and moves its own taps; the sum of the
     * recorded changes is the change in the exact weights.
     */
    @Test
    void aTrialRecordsGammaAndTheChangeInTheExactWeight() {
        var learner = learner();
        double[] before = learner.exactWeights();
        var t = learner.present(41); // chunk 40
        double[] after = learner.exactWeights();
        assertEquals(40, t.chunk());
        assertEquals(40, t.winner(), "the chunk wins its own list");
        assertTrue(t.gamma()[40] > 1e-6, "the winner's gate integral: " + t.gamma()[40]);
        for (int p = 0; p < before.length; p++) {
            assertEquals(after[p] - before[p], t.dW()[p], 0.0, "dW of tap " + p + " is the change in hi - lo");
        }
        var rows = learner.circuit().law().weights();
        double own = 0;
        for (int p = rows.start()[40]; p < rows.start()[41]; p++) own += Math.abs(t.dW()[p]);
        assertTrue(own > 0, "the winner's own taps moved");
        for (int j = 0; j < learner.description().chunkCount(); j++) {
            if (j == 40) continue;
            assertTrue(t.gamma()[j] <= .01 * t.gamma()[40], "N3 miniature: chunk " + j + " " + t.gamma()[j]);
        }
    }

    /**
     * Control (f) in miniature: 1 - d_j after the winner's own trial from W(0) equals 1 - exp(-gamma_j), d_j the distance
     * to T_j = x_i / sum x of the trial's own end state, within 1e-3 relative (the RDR's bound; the probe measured 5e-5).
     * It ties the recorded gamma to the law's actual change, so a gamma that did not match the law (wrong f, a missing
     * sum, a wrong dt) fails here. Every multi-item chunk on the field.
     */
    @Test
    void gammaPredictsTheTrialsOwnClosureOfItsDistance() {
        int checked = 0;
        for (int j = 0; j < 64; j++) {
            if (field().chunkSize(j) < 2) continue;
            var learner = learner();
            double[] w0 = learner.exactWeights();
            float[] xEnd = new float[ITEMS];
            var t = learner.present(j + 1, new Kg14LearningProtocol.Observer() {
                @Override
                public void after(int steps, Kg14Circuit c) {
                    for (int i = 0; i < ITEMS; i++) xEnd[i] = c.x(i, 0);
                }
            });
            assertEquals(j, t.winner(), "chunk " + j + " wins its list");
            var rows = learner.circuit().law().weights();
            int from = rows.start()[j], to = rows.start()[j + 1];
            double sum = 0;
            for (int p = from; p < to; p++) sum += xEnd[rows.column()[p]];
            double d0 = 0, d1 = 0;
            for (int p = from; p < to; p++) {
                double target = xEnd[rows.column()[p]] / sum;
                d0 += (w0[p] - target) * (w0[p] - target);
                d1 += (w0[p] + t.dW()[p] - target) * (w0[p] + t.dW()[p] - target);
            }
            double closed = 1 - Math.sqrt(d1) / Math.sqrt(d0), predicted = 1 - Math.exp(-t.gamma()[j]);
            assertEquals(predicted, closed, 1e-3 * predicted, "chunk " + j + ": 1 - d_j against 1 - exp(-gamma_j)");
            checked++;
        }
        assertEquals(64 - 4, checked, "every multi-item chunk");
    }

    // ------------------------------------------------------------------------------------------ checkpoints

    /**
     * A checkpoint leaves the learning circuit's weights bit-equal, hi and lo, and its state: it freezes a copy and
     * presents to that.
     */
    @Test
    void aCheckpointLeavesHiAndLoBitEqual() {
        var learner = learner();
        for (int k = 1; k <= 6; k++) learner.present(k * 7);
        InstarLaw law = learner.circuit().law();
        float[] hi = law.weights().value().clone();
        float[] lo = new float[hi.length];
        for (int p = 0; p < lo.length; p++) lo[p] = law.lo(p);
        float[] stateLower = learner.circuit().lower().state().clone(), stateUpper = learner.circuit().upper().state().clone();
        boolean live = false;
        for (float v : lo) live |= v != 0f;
        assertTrue(live, "the compensation is live, so lo is worth comparing");
        var cp = learner.checkpoint(0);
        for (int p = 0; p < hi.length; p++) {
            assertEquals(Float.floatToRawIntBits(hi[p]), Float.floatToRawIntBits(law.weights().value()[p]), "hi " + p);
            assertEquals(Float.floatToRawIntBits(lo[p]), Float.floatToRawIntBits(law.lo(p)), "lo " + p);
        }
        assertArrayEquals(stateLower, learner.circuit().lower().state());
        assertArrayEquals(stateUpper, learner.circuit().upper().state());
        assertArrayEquals(learner.exactWeights(), cp.weights(), "the record carries the exact weights");
        assertEquals(64, cp.winner().length);
    }

    /**
     * Batching is exact: the weights are shared and frozen, so each list's pick in the batch of every chunk equals its
     * pick presented alone to a batch-1 circuit with the same frozen weights (winner and crossing step). After 20 trials
     * so the weights are not the start. A sample across the sizes.
     */
    @Test
    void batchedCheckpointPicksEqualUnbatchedPicks() {
        var learner = learner();
        for (int k = 1; k <= 20; k++) learner.present(k);
        var cp = learner.checkpoint(0);
        var frozen = learner.frozenDescription();
        for (int j : new int[] {0, 2, 5, 11, 19, 20, 31, 44, 50, 63}) {
            Kg14Readout.Pick alone = Kg14Readout.select(new Kg14Circuit(frozen, 1), new int[][] {learner.description().order(j)}, DT)[0];
            assertEquals(alone.winner(), cp.winner()[j], "winner of list " + j);
            assertEquals(alone.step(), cp.step()[j], "crossing step of list " + j);
        }
        int own = 0;
        for (int j = 0; j < 64; j++) if (cp.winner()[j] == j) own++;
        assertTrue(own > 32, "the checkpoint is not vacuous: " + own + " of 64 lists are won by their own chunk");
    }

    /** The frozen copy is float(hi - lo) of every tap, in the description's dense layout, zero off the sets. */
    @Test
    void theFrozenCopyIsTheFloatNearestTheExactWeight() {
        var learner = learner();
        for (int k = 1; k <= 3; k++) learner.present(k);
        var frozen = learner.frozenDescription();
        float[] dense = frozen.w();
        var rows = learner.circuit().law().weights();
        int nc = frozen.chunkCount();
        int taps = 0;
        for (int j = 0; j < nc; j++) {
            for (int p = rows.start()[j]; p < rows.start()[j + 1]; p++) {
                assertEquals((float) learner.circuit().law().exact(p), dense[rows.column()[p] * nc + j], 0f, "tap " + p);
                taps++;
            }
        }
        assertEquals(rows.value().length, taps);
        long nonzero = 0;
        for (float v : dense) if (v != 0f) nonzero++;
        assertEquals(taps, nonzero, "zero off every chunk's set");
    }

    // ------------------------------------------------------------------------------------------ records

    static Set<String> files(Path dir) throws IOException {
        try (Stream<Path> s = Files.list(dir)) {
            return new TreeSet<>(s.map(p -> p.getFileName().toString()).filter(n -> !n.equals(LearningRecords.MANIFEST)).toList());
        }
    }

    /**
     * Both checkpoint 0 and the manifest exist, and the manifest lists every file a run writes and no other: 2 passes of
     * 64 trials with a checkpoint after each pass (3 checkpoints, 2 pass files). The files verify, read back equal to an
     * independent run of the same trials, and checkpoint 0 holds W(0) and the picks before any learning.
     */
    @Test
    void aRunWritesCheckpointZeroAndAManifestThatListsEveryFile(@TempDir Path dir) throws IOException {
        var d = field();
        Kg14LearningProtocol.run(d, Map.of("seed", Long.toString(SEED)), Precision.COMPENSATED, DT, 2, 1, dir);
        var manifest = LearningRecords.verify(dir);
        Set<String> declared = new TreeSet<>();
        manifest.entries().forEach(e -> declared.add(e.file()));
        assertEquals(declared, files(dir), "the manifest lists every file the run wrote");
        assertEquals(5, declared.size(), "checkpoints 0, 1, 2 and passes 1, 2");
        assertTrue(declared.contains("checkpoint-0000.rec"));
        assertEquals("5", manifest.require("seed"));
        assertEquals("kg14", manifest.require("target"));
        assertEquals("64", manifest.require("chunks"));

        var cp0 = Kg14LearningProtocol.readCheckpoint(dir.resolve("checkpoint-0000.rec"));
        assertEquals(0, cp0.passes());
        var fresh = learner();
        assertArrayEquals(fresh.exactWeights(), cp0.weights(), "checkpoint 0 is W(0)");
        var ref = fresh.checkpoint(0);
        assertArrayEquals(ref.winner(), cp0.winner());
        assertArrayEquals(ref.step(), cp0.step());

        // an independent run of the same 128 trials gives the same records, bit for bit
        var again = learner();
        for (int pass = 1; pass <= 2; pass++) {
            var rec = Kg14LearningProtocol.readPass(dir.resolve(String.format("pass-%04d.rec", pass)));
            assertEquals((pass - 1) * 64 + 1, rec.firstTrial());
            assertEquals(64, rec.trials().size());
            for (var t : rec.trials()) {
                var u = again.present(t.number());
                assertEquals(u.chunk(), t.chunk());
                assertEquals(u.winner(), t.winner());
                assertEquals(u.cross(), t.cross());
                assertEquals(u.end(), t.end());
                assertArrayEquals(u.gamma(), t.gamma());
                assertArrayEquals(u.dW(), t.dW());
            }
            assertArrayEquals(again.exactWeights(), rec.weights(), "exact weights at the end of pass " + pass);
            var cp = Kg14LearningProtocol.readCheckpoint(dir.resolve(String.format("checkpoint-%04d.rec", pass)));
            assertEquals(pass, cp.passes());
            assertArrayEquals(again.checkpoint(pass).winner(), cp.winner());
        }
    }

    /** Checkpoints come at trial 0 and after every {@code checkpointEvery} passes: 0 and 2 over 4 passes at every 2. */
    @Test
    void checkpointsComeAtZeroAndEveryNPasses(@TempDir Path dir) throws IOException {
        Kg14LearningProtocol.run(field(), Map.of(), Precision.COMPENSATED, DT, 4, 2, dir);
        List<Integer> at = new ArrayList<>();
        for (var e : LearningRecords.verify(dir).entries()) {
            if (e.kind() == LearningRecords.KIND_KG14_CHECKPOINT) at.add(e.index());
        }
        assertEquals(List.of(0, 2, 4), at);
    }

    /** Control (e): a missing, truncated or foreign file makes the set incomplete. */
    @Test
    void anIncompleteSetIsRefused(@TempDir Path dir) throws IOException {
        Kg14LearningProtocol.run(field(), Map.of(), Precision.COMPENSATED, DT, 1, 1, dir);
        LearningRecords.verify(dir);
        Path pass = dir.resolve("pass-0001.rec"), cp = dir.resolve("checkpoint-0001.rec");
        byte[] whole = Files.readAllBytes(pass);
        Files.delete(pass);
        var missing = assertThrows(LearningRecords.IncompleteRecords.class, () -> LearningRecords.verify(dir));
        assertEquals(1, missing.problems().size());
        assertTrue(missing.problems().get(0).contains("pass-0001.rec is missing"));

        Files.write(pass, Arrays.copyOf(whole, whole.length / 2));
        var truncated = assertThrows(LearningRecords.IncompleteRecords.class, () -> LearningRecords.verify(dir));
        assertTrue(truncated.problems().get(0).contains("pass-0001.rec"));

        Files.write(pass, whole);
        LearningRecords.verify(dir);
        Files.copy(dir.resolve("checkpoint-0000.rec"), cp, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        Files.copy(pass, dir.resolve("checkpoint-0000.rec"), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        var kind = assertThrows(LearningRecords.IncompleteRecords.class, () -> LearningRecords.verify(dir));
        assertTrue(kind.problems().get(0).contains("checkpoint-0000.rec is not a record of kind"));
        assertNotEquals(0, kind.problems().size());
    }

    @Test
    void aNonDyadicStepIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new Kg14LearningProtocol.Learner(field(), Precision.COMPENSATED, .003));
    }
}
