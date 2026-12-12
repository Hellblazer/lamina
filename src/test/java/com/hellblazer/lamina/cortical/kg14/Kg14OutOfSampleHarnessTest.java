// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Exercises the out-of-sample harness ({@link Kg14OutOfSample}, run in full by {@link Kg14OutOfSampleTest}) on a
 * few lists: the fresh draws are the probe's ({@code weights-5-5.txt} entry for entry), the harness reproduces
 * the probe's pick on the in-sample seed 0 as {@link Kg14SelectivityTest} does, and the files and summary are
 * written with the counts they should carry.
 */
class Kg14OutOfSampleHarnessTest {

    /** A size-1, a size-3 and a size-4 list: chunks 0, 100 and 204 of the 205. */
    static final int[] SAMPLE = {0, 100, 204};

    /** Seed 5's W, built by the harness's route, equals the probe's own (kg14.py Field(5, seed=5).W). */
    @Test
    void freshDrawsAreTheProbes() {
        Kg14Description d = Kg14Fixture.field(5, Kg14OutOfSample.ITEMS);
        assertEquals(Kg14OutOfSample.LISTS, d.chunkCount());
        float[] probe = Kg14Fixture.probeWeights(5, 5, d.chunkCount());
        float[] w = d.w();
        int nonzero = 0;
        for (int q = 0; q < w.length; q++) {
            assertEquals(probe[q], w[q], Math.ulp(probe[q]), "entry " + q);
            if (w[q] != 0f) nonzero++;
        }
        assertEquals(705, nonzero, "every member of every chunk carries a weight");
        for (int seed = Kg14OutOfSample.FIRST_SEED; seed <= Kg14OutOfSample.LAST_SEED; seed++) {
            double[][] r = Kg14Fixture.r(seed, Kg14OutOfSample.ITEMS);
            for (int s = 2; s <= Kg14Params.MAX_LIST; s++) {
                assertEquals(s, r[s].length);
                assertEquals(1.0, Arrays.stream(r[s]).sum(), 1e-15, "seed " + seed + " r[" + s + "]");
            }
            assertFalse(Arrays.equals(r[2], Kg14Fixture.r(seed - 5, Kg14OutOfSample.ITEMS)[2]), "seed " + seed + " is a fresh draw");
        }
    }

    /** The harness on in-sample seed 0 gives the probe's winner for each sampled list, as the 1025-trial gate does. */
    @Test
    void harnessReproducesTheInSampleProbePicks() {
        var r = Kg14OutOfSample.run(0, SAMPLE);
        Kg14Description d = Kg14Fixture.field(0, Kg14OutOfSample.ITEMS);
        List<Kg14Fixture.Trial> probe = Kg14Fixture.picks(Kg14OutOfSample.ITEMS);
        int matched = 0;
        for (var t : r.trials()) {
            var p = probe.stream().filter(x -> x.seed() == 0 && Arrays.equals(x.list(), t.list())).findFirst().orElseThrow();
            assertEquals(p.winner(), t.winner(), "list " + Arrays.toString(t.list()));
            assertEquals(p.exact(), t.exact());
            assertTrue(Math.abs(t.t() - p.t()) < Kg14SelectivityTest.TIME_GAP, "crossing " + t.t() + " probe " + p.t());
            matched++;
        }
        assertEquals(SAMPLE.length, matched);
    }

    @Test
    void runWritesTheFilesAndTheSummary(@TempDir Path dir) throws IOException {
        var r = Kg14OutOfSample.run(5, SAMPLE);
        assertEquals(SAMPLE.length, r.trials().size());
        Set<String> lists = new HashSet<>();
        for (int b = 0; b < SAMPLE.length; b++) {
            var t = r.trials().get(b);
            assertEquals(SAMPLE[b], t.chunk());
            assertArrayEquals(Kg14Fixture.field(5, 5).order(SAMPLE[b]), t.list());
            assertTrue(t.winner() >= 0 && t.step() > 0 && t.step() < Kg14Protocol.steps(Kg14OutOfSample.DT), "seed 5 chunk " + t.chunk());
            assertEquals(Arrays.equals(t.list(), t.winnerOrder()), t.exact());
            lists.add(Arrays.toString(t.list()));
        }
        assertEquals(SAMPLE.length, lists.size());
        assertTrue(Kg14OutOfSample.everyOrderedListOnce(r));

        Kg14OutOfSample.writeSeed(dir, r);
        Kg14OutOfSample.writeSummary(dir, List.of(r));
        List<String> rows = Files.readAllLines(dir.resolve("seed-5.tsv"));
        assertEquals(1 + SAMPLE.length, rows.size());
        assertEquals("seed\tlist\twinner\twinner_list\texact\tstep\tt", rows.get(0));
        assertEquals(7, rows.get(1).split("\t", -1).length);
        String summary = Files.readString(dir.resolve("summary.txt"));
        assertTrue(summary.contains("seed 5: exact " + r.exact() + " of 3 lists (bar 205 of 205)"), summary);
        assertTrue(summary.contains("total: exact " + r.exact() + " of 3 lists over 1 draw sets (bar 1025 of 1025, as declared, counted in lists): INCOMPLETE"), summary);
        assertEquals(r.misses().size(), summary.lines().filter(l -> l.startsWith("seed 5 list")).count(), summary);
        assertTrue(summary.contains("| n 5, length 4 | 1 | 1 | 0 | 0 | 1.000 [0.207, 1.000] | 2 |"), summary); // chunks 100 and 204 are 4-item lists, chunk 0 a 1-item list
    }

    /** The recorded files scored per draw: five draws, four lengths, twenty cells, every one exact and none mixed; the 1025 lists are those 20 outcomes. */
    @Test
    void theRecordedSeedsAreFiveDrawsAtFourLengths() {
        var runs = Kg14OutOfSample.read(Path.of("docs/masking-field/kg14-out-of-sample"));
        assertEquals(5, runs.size());
        assertEquals(1025, runs.stream().mapToInt(r -> r.trials().size()).sum());
        var cells = Kg14DrawOutcomes.cells(Kg14OutOfSample.rows(runs));
        assertEquals(20, cells.size());
        for (var c : cells) {
            assertEquals(Kg14DrawOutcomes.Outcome.EXACT, c.outcome(), "seed " + c.seed() + " length " + c.length());
            assertEquals(switch (c.length()) { case 1 -> 5; case 2 -> 20; case 3 -> 60; default -> 120; }, c.lists());
        }
        String t = Kg14OutOfSample.perDraw(runs);
        assertTrue(t.contains("| n 5, length 4 | 5 | 5 | 0 | 0 | 1.000 [0.566, 1.000] | 600 | no miss in 5 draws, underpowered (all exact gives lower 0.566) |"), t);
        assertTrue(t.contains("No cell is mixed"), t);
    }

    /** A miss in one draw is one draw missing at its length, whatever the number of lists it holds. */
    @Test
    void aMissIsCountedAsOneDrawNotAsManyLists() {
        var lost = new java.util.ArrayList<Kg14OutOfSample.Trial>();
        for (int i = 0; i < 60; i++) {
            lost.add(new Kg14OutOfSample.Trial(6, i, new int[] {i % 5, (i + 1) % 5, (i + 2) % 5}, 99, new int[] {0, 1, 2, 3}, false, 2560));
        }
        var good = new java.util.ArrayList<Kg14OutOfSample.Trial>();
        for (int i = 0; i < 60; i++) {
            good.add(new Kg14OutOfSample.Trial(5, i, new int[] {i % 5, (i + 1) % 5, (i + 2) % 5}, 7, new int[] {i % 5, (i + 1) % 5, (i + 2) % 5}, true, 2560));
        }
        String t = Kg14OutOfSample.perDraw(List.of(new Kg14OutOfSample.SeedRun(5, good, 0L), new Kg14OutOfSample.SeedRun(6, lost, 0L)));
        assertTrue(t.contains("| n 5, length 3 | 2 | 1 | 1 | 0 | 0.500 [0.095, 0.905] | 120 | FAIL (1 of 2 draws miss) |"), t);
    }

    /** A miss is listed with its list, winner and crossing time (forced: a record scored not exact). */
    @Test
    void aMissIsListed(@TempDir Path dir) throws IOException {
        var miss = new Kg14OutOfSample.Trial(5, 7, new int[] {1, 2}, 99, new int[] {1, 2, 3}, false, 2560);
        var none = new Kg14OutOfSample.Trial(5, 8, new int[] {2, 1}, -1, new int[0], false, 7680);
        var hit = new Kg14OutOfSample.Trial(5, 9, new int[] {3}, 3, new int[] {3}, true, 3000);
        Kg14OutOfSample.writeSummary(dir, List.of(new Kg14OutOfSample.SeedRun(5, List.of(miss, none, hit), 0L)));
        String s = Files.readString(dir.resolve("summary.txt"));
        assertTrue(s.contains("seed 5: exact 1 of 3 lists"), s);
        assertTrue(s.contains("seed 5 list [1 2] winner chunk 99 codes [1 2 3] crossing step 2560 t 10.000000"), s);
        assertTrue(s.contains("seed 5 list [2 1] winner none by the horizon crossing step 7680 t 30.000000"), s);
        assertFalse(s.contains("list [3] winner"), s);
    }
}
