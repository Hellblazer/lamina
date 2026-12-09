// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** lamina-377's harness ({@link Kg14AtScale}): the classifier, the candidate grammar, one small field, and a cross-check. */
class Kg14AtScaleTest {

    @Test
    void stealsAreClassifiedBySetContainment() {
        int[][] sets = {{0, 1}, {0, 1}, {0, 1, 2}, {0}, {2, 3}, {1, 2, 3}};
        assertEquals(0, Kg14AtScale.kind(sets, 0, 0));
        assertEquals(1, Kg14AtScale.kind(sets, 0, -1));
        assertEquals(4, Kg14AtScale.kind(sets, 0, 1)); // same set, other order
        assertEquals(2, Kg14AtScale.kind(sets, 0, 2)); // the winner's set strictly contains the list's
        assertEquals(3, Kg14AtScale.kind(sets, 0, 3)); // strictly contained
        assertEquals(5, Kg14AtScale.kind(sets, 0, 4)); // disjoint
        assertEquals(5, Kg14AtScale.kind(sets, 0, 5)); // overlapping, neither contains the other
    }

    @Test
    void candidatesParse() {
        var chosen = Kg14AtScale.Candidate.parse("chosen");
        assertEquals(Kg14Selection.PRINTED, chosen.selection());
        assertEquals(Kg14Params.CHOSEN, chosen.params());
        var a = Kg14AtScale.Candidate.parse("A:ref=6,h=100");
        assertEquals(Kg14Selection.sizeNormalized(6), a.selection());
        assertEquals(100f, a.params().h());
        assertEquals(Kg14Params.CHOSEN.l(), a.params().l());
        var b = Kg14AtScale.Candidate.parse("B:kappa=2");
        assertEquals(new Kg14Selection.SoftmaxPool(2), b.selection());
        assertEquals(Kg14Selection.softmaxPool(), Kg14AtScale.Candidate.parse("B").selection());
        assertThrows(IllegalArgumentException.class, () -> Kg14AtScale.Candidate.parse("C"));
    }

    @Test
    void everyListIsCountedOnce() {
        for (String spec : List.of("chosen", "A", "B")) {
            var cand = Kg14AtScale.Candidate.parse(spec);
            Kg14Description d = cand.field(5, 4);
            var s = Kg14AtScale.scale(cand, d, 5, Kg14AtScale.DT);
            assertEquals(64, s.chunks());
            assertEquals(64, java.util.Arrays.stream(s.counts()).sum(), spec);
            assertEquals(64 - s.exact(), s.misses().size(), spec);
            assertTrue(s.steps() > 0 && s.medianStep() > 0, spec);
        }
        // the 64-chunk field at the chosen gains selects every list (RDR-094 Step 3 gate)
        var chosen = Kg14AtScale.Candidate.parse("chosen");
        assertEquals(64, Kg14AtScale.scale(chosen, chosen.field(5, 4), 5, Kg14AtScale.DT).exact());
    }

    @Test
    void wilsonAndExactBoundsMatchKnownValues() {
        double[] w = Kg14AtScale.wilson(300, 300);
        assertEquals(0.98741, w[0], 1e-4); // n / (n + z^2)
        assertEquals(1.0, w[1], 1e-9);
        assertEquals(1 - Math.pow(0.05, 1.0 / 460), Kg14AtScale.failureUpperBound(0, 460), 1e-9);
        assertTrue(Kg14AtScale.failureUpperBound(0, 300) < 0.01 && Kg14AtScale.failureUpperBound(0, 300) > 0.0099);
        assertEquals(0.1486, Kg14AtScale.failureUpperBound(1, 30), 5e-4); // one failure in 30: exact 95% one-sided bound
    }

    @Test
    void sampleIsDistinctSortedAndRepeatable() {
        int[] a = Kg14AtScale.sampleOf(205, 50, 5, 5), b = Kg14AtScale.sampleOf(205, 50, 5, 5);
        assertEquals(java.util.Arrays.toString(a), java.util.Arrays.toString(b));
        assertEquals(50, java.util.Arrays.stream(a).distinct().count());
        assertTrue(java.util.Arrays.stream(a).allMatch(j -> j >= 0 && j < 205));
        assertTrue(java.util.Arrays.stream(Kg14AtScale.sampleOf(205, 50, 6, 5)).sum() != java.util.Arrays.stream(a).sum());
        assertThrows(IllegalArgumentException.class, () -> Kg14AtScale.sampleOf(10, 11, 5, 5));
    }

    @Test
    void sampleOfEveryListIsTheFullRun() {
        var cand = Kg14AtScale.Candidate.parse("chosen");
        Kg14Description d = cand.field(5, 4);
        var s = Kg14AtScale.sample(cand, d, 5, 64, Kg14AtScale.DT);
        assertEquals(64, s.exact());
        var s2 = Kg14AtScale.sample(Kg14AtScale.Candidate.parse("B"), Kg14AtScale.Candidate.parse("B").field(5, 4), 5, 20, Kg14AtScale.DT);
        assertEquals(20, java.util.Arrays.stream(s2.counts()).sum());
    }

    @Test
    void strataCoverEveryShortListAndASampleOfTheLongest() {
        var cand = Kg14AtScale.Candidate.parse("A");
        Kg14Description d = cand.field(5, 5); // 5 + 20 + 60 + 120 chunks
        int[] idx = Kg14AtScale.strataIndices(d, 30, 5);
        assertEquals(5 + 20 + 60 + 30, idx.length);
        assertEquals(idx.length, java.util.Arrays.stream(idx).distinct().count());
        var misses = new java.util.ArrayList<int[]>();
        var strata = Kg14AtScale.strata(cand, d, idx, Kg14AtScale.DT, misses);
        assertEquals(java.util.List.of(5, 20, 60, 30), strata.stream().map(Kg14AtScale.Stratum::lists).toList());
        assertEquals(strata.stream().mapToInt(s -> s.lists() - s.exact()).sum(), misses.size());
        assertEquals(Kg14Selection.sizeNormalized(5), Kg14Selection.sizeNormalized());
    }

    @Test
    void traceWritesTheRaceOfOneList(@org.junit.jupiter.api.io.TempDir Path dir) throws IOException {
        var cand = Kg14AtScale.Candidate.parse("B");
        Path file = dir.resolve("trace.tsv");
        Kg14AtScale.trace(file, cand, cand.field(5, 4), 3, Kg14AtScale.DT, 64, 640);
        List<String> rows = Files.readAllLines(file);
        assertEquals(Kg14AtScale.TRACE_HEADER, rows.get(0));
        assertEquals(11, rows.size());
        assertTrue(rows.get(10).startsWith("640\t2.5000\t"), rows.get(10));
    }

    /**
     * The re-implemented order and noise scores against the record lamina-fs7.22's harness wrote for CHOSEN at seed 5
     * (before-seed5.txt of {@code docs/masking-field/rdr-099/capability}: order 3080 of 3080, noise 20% 4013 of 4100), which
     * this study's {@code records/order-noise.tsv} holds as its chosen, seed 5 row.
     */
    @Test
    @Tag("slow")
    void orderAndNoiseOfChosenAgreeWithTheCapabilityRecord() {
        var chosen = Kg14AtScale.Candidate.parse("chosen");
        var o = Kg14AtScale.orderNoise(chosen, 5, Kg14AtScale.DT);
        assertEquals(205, o.lists());
        assertEquals(3080, o.orderPairs());
        assertEquals(3080, o.orderWins());
        assertEquals(4100, o.noisePresentations());
        assertEquals(4013, o.noiseCorrect());
    }
}
