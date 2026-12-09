// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Tri;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-098 Phase 0 step 5 (ART-3kvd.1.14): {@link Rdr098Rescore} on the saved end states under {@code docs/laminart}. Reads files
 * only and writes {@code docs/laminart/rdr-098/phase0/rescore/rescore.tsv} and {@code summary.txt} (or {@code -Drdr098.rescore.dir}).
 * It makes no run, so it is in the default suite.
 */
class Rdr098RescoreTest {

    static final Path OUT = Path.of(System.getProperty("rdr098.rescore.dir", "docs/laminart/rdr-098/phase0/rescore"));
    static final Path RECHECK = Path.of("docs/laminart/rdr-098/phase0/recheck/recheck.tsv");

    static Rdr098Rescore.Result result;

    @BeforeAll
    static void run() {
        result = Rdr098Rescore.write(OUT, RECHECK);
    }

    @Test
    void sixSettingsOnTwoFiguresFromFourStartsAreRead() {
        assertEquals(6 * 2 * 4, result.rows().size());
        assertEquals(6, result.summaries().size());
        var settings = result.rows().stream().map(Rdr098Rescore.Row::setting).distinct().toList();
        assertEquals(java.util.List.of("printed", "p2-tplus-0.8", "p2-tplus-0.9", "p2-tplus-1.0", "p2-hv2-0.7", "p2-hv2-0.8"), settings);
        for (var r : result.rows()) assertNotNull(r.record(), r.caseId() + ": every run has a record on disk");
    }

    @Test
    void everyRowReadsTheBarFromItsPeakAndANonConvergedRunIsNotMetAndHasNoPeak() {
        int converged = 0, notConverged = 0;
        for (var r : result.rows()) {
            if (!r.converged()) {
                notConverged++;
                assertEquals(Tri.NO, r.s1(), r.caseId());
                assertEquals(Tri.NO, r.s2(), r.caseId());
                assertEquals(null, r.tail(), r.caseId());
                continue;
            }
            converged++;
            assertNotNull(r.tail(), r.caseId() + ": a converged run has its end state on disk");
            assertEquals(Tri.of(r.tail().v1().z() <= .2), r.s1(), r.caseId());
            assertEquals(Tri.of(r.tail().v2().z() <= .2), r.s2(), r.caseId());
            assertTrue(r.tail().v1().cell() >= 47 && r.tail().v1().cell() <= 51, r.caseId());
            assertFalse(Double.isNaN(r.mean1()), r.caseId() + ": RDR-097's mean is reported beside it");
        }
        assertEquals(48, converged + notConverged);
        assertTrue(converged > 40, "the table is not mostly empty: " + converged + " converged rows");
    }

    @Test
    void theFilesAreWrittenWithOneLinePerRowAndTheSummaryNamesEverySetting() throws IOException {
        var lines = Files.readAllLines(OUT.resolve("rescore.tsv"));
        assertEquals(1 + 48, lines.size());
        assertEquals(Rdr098Rescore.HEADER, lines.get(0));
        for (var l : lines) assertEquals(Rdr098Rescore.HEADER.split("\t").length, l.split("\t", -1).length, l);
        var summary = Files.readString(OUT.resolve("summary.txt"));
        for (var s : result.summaries()) assertTrue(summary.contains(s.setting()), s.setting());
    }

    @Test
    void theSummaryTiersAreTheScorersAndTheRestTierNeedsTheRestStateOnBothFigures() {
        for (var s : result.summaries()) {
            for (var m : new Rdr097Measures.Measure[] {Rdr097Measures.Measure.S1, Rdr097Measures.Measure.S2}) {
                Tri want = Tri.YES;
                for (var r : result.rows()) {
                    if (r.setting().equals(s.setting()) && r.start() == Start.REST) want = want.and(m == Rdr097Measures.Measure.S1 ? r.s1() : r.s2());
                }
                assertEquals(want, s.met(m, Rdr097Scorer.Tier.REST), s.setting() + " " + m);
            }
        }
    }

    /**
     * What the critics' re-score of RDR-097's state files found (T2 {@code dyad_rdr/098-research-8} item 4 and {@code 098-research-9}
     * items 3 and 5), recomputed here from the saved states: the ten V2 rest states have V1 max z at most .063 and V2 max z at most
     * .118 (the V2 maximum is .1182, .118 rounded down), the 15 Fig 4 probe-start states have V1 max z .3915 to .3927, and the
     * printed model's Fig 5 start 1 did not converge.
     */
    @Test
    void theTableAgreesWithTheCriticsReScoreOfRdr097sStateFiles() {
        int rest = 0, fig4Starts = 0;
        for (var r : result.rows()) {
            if (r.setting().equals("printed")) continue;
            if (r.start() == Start.REST) {
                rest++;
                assertTrue(r.tail().v1().z() <= .063, r.caseId() + " V1 " + r.tail().v1().z());
                assertTrue(r.tail().v2().z() <= .1183, r.caseId() + " V2 " + r.tail().v2().z());
                assertEquals(Tri.YES, r.s1(), r.caseId());
                assertEquals(Tri.YES, r.s2(), r.caseId());
            } else if (r.stim().equals("FIG4")) {
                fig4Starts++;
                assertTrue(r.tail().v1().z() >= .3915 && r.tail().v1().z() <= .3927, r.caseId() + " V1 " + r.tail().v1().z());
                assertEquals(Tri.NO, r.s1(), r.caseId());
            }
        }
        assertEquals(10, rest);
        assertEquals(15, fig4Starts);
        var printedFig5Start1 = result.rows().stream().filter(r -> r.caseId().equals("printed-FIG5-start1")).findFirst().orElseThrow();
        assertFalse(printedFig5Start1.converged());
        assertEquals(Tri.NO, printedFig5Start1.s1());
    }

    /**
     * The peak is the largest of cells 47 to 51 over every row and both planes; RDR-097's mean is over cells 47 to 51 of the
     * readout (one row, one plane), so on a converged end state the peak is at least the mean, for V1 and for V2.
     */
    @Test
    void onEveryConvergedRowThePeakIsAtLeastRdr097sMean() {
        int checked = 0;
        for (var r : result.rows()) {
            if (!r.converged()) continue;
            checked++;
            assertTrue(r.tail().v1().z() >= r.mean1(), r.caseId() + " V1 peak " + r.tail().v1().z() + " mean " + r.mean1());
            assertTrue(r.tail().v2().z() >= r.mean2(), r.caseId() + " V2 peak " + r.tail().v2().z() + " mean " + r.mean2());
        }
        assertTrue(checked > 40, "the check is not vacuous: " + checked + " converged rows");
    }

    @Test
    void theFiveV2SettingsMeetS1AndS2AtTheRestTierWithStableRestStatesAndThePrintedModelDoesNot() {
        for (var s : result.summaries()) {
            boolean v2 = !s.setting().equals("printed");
            for (var m : new Rdr097Measures.Measure[] {Rdr097Measures.Measure.S1, Rdr097Measures.Measure.S2}) {
                assertEquals(Tri.of(v2), s.met(m, Rdr097Scorer.Tier.REST), s.setting() + " " + m + " rest");
                assertEquals(Tri.of(v2), s.stableMet(m, Rdr097Scorer.Tier.REST), s.setting() + " " + m + " rest, step 2 verdicts");
            }
            assertEquals(Rdr098Stability.Verdict.STABLE, s.fig4(), s.setting());
            assertEquals(Rdr098Stability.Verdict.STABLE, s.fig5(), s.setting());
        }
    }
}
