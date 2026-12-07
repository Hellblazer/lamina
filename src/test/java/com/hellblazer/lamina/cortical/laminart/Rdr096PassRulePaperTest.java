// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartGateScore.Sample;
import com.hellblazer.lamina.cortical.laminart.Rdr096PassRule.Check;
import com.hellblazer.lamina.cortical.laminart.Rdr096PassRule.Digitized;
import com.hellblazer.lamina.cortical.laminart.Rdr096PassRule.Regions;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-096 Phase 1 Step 0, first clause (ART-7l1h.2 step 4): every shape criterion that reads only the paper's curve is
 * checked against the digitized curve; a criterion the paper fails is dropped and recorded in the ledger. G4(b) and
 * G5(c) need an attention-off curve the paper does not print, so they are scored on the model only and are not here.
 * The sealed files (fig4c, fig5c) are loaded through {@link Rdr096PassRule#load}, which asserts the seal first. Reads
 * only the digitized files and the stimulus rasters; runs no model. The outcome of this check, as of 2026-12-07, is
 * in docs/laminart/rdr-096/ledger.md: no criterion is dropped.
 */
class Rdr096PassRulePaperTest {

    static final int FIG1_CELLS = 34, FIG45_CELLS = 51;

    @Test
    void sigmasAreTheProvenanceRecordsAxisMapResiduals() {
        assertEquals(9.1e-7, Rdr096PassRule.load("fig1b.txt").sigma(), 0);
        assertEquals(9.1e-7, Rdr096PassRule.load("fig1c.txt").sigma(), 0);
        assertEquals(3e-5, Rdr096PassRule.load("fig3e.txt").sigma(), 0);
        assertEquals(5.1e-5, Rdr096PassRule.loadHeldOut("fig4c.txt").sigma(), 0);
        assertEquals(1e-4, Rdr096PassRule.loadHeldOut("fig5c.txt").sigma(), 0);
    }

    @Test
    void theSampleClassesAreAsRecorded() {
        // fig1b: 8 floor-class samples (cells 1, 8, 27, 34 with flankers; 1, 15, 20, 34 without), 22 value samples
        List<Sample> b = Rdr096PassRule.load("fig1b.txt").samples();
        assertEquals(8, count(b, "floor"));
        assertEquals(22, count(b, "value"));
        assertEquals(30, b.size());
        // fig4c: 2 clipped-end, 3 below-axis, and cell 18 was not digitized
        List<Sample> c4 = Rdr096PassRule.loadHeldOut("fig4c.txt").samples();
        assertEquals(2, count(c4, "clipped-end"));
        assertEquals(3, count(c4, "below-axis"));
        double[] paper4 = Rdr096PassRule.paperCurve(c4, "layer23_cross_section", FIG45_CELLS);
        assertTrue(Double.isNaN(paper4[17]), "Fig 4c cell 18 is not on the curve");
        // fig3e has three value samples and nothing else
        List<Sample> e = Rdr096PassRule.load("fig3e.txt").samples();
        assertEquals(3, e.size());
        assertEquals(3, count(e, "value"));
    }

    static long count(List<Sample> ss, String status) { return ss.stream().filter(s -> s.status().equals(status)).count(); }

    @Test
    void g1TheDigitizedFig1bHasFlankersAboveWithoutAtCells17And18() {
        List<Sample> s = Rdr096PassRule.load("fig1b.txt").samples();
        Check g1 = Rdr096PassRule.g1(Rdr096PassRule.paperCurve(s, "with_flankers", FIG1_CELLS),
                                     Rdr096PassRule.paperCurve(s, "without_flankers", FIG1_CELLS));
        assertTrue(g1.pass(), "paper G1 margin " + g1.margin());
        assertEquals(.256343 - .241098, g1.margin(), 1e-9);
    }

    @Test
    void g2TheDigitizedFig1cHasFlankersBelowWithoutAtCells17And18() {
        List<Sample> s = Rdr096PassRule.load("fig1c.txt").samples();
        Check g2 = Rdr096PassRule.g2(Rdr096PassRule.paperCurve(s, "with_flankers", FIG1_CELLS),
                                     Rdr096PassRule.paperCurve(s, "without_flankers", FIG1_CELLS));
        assertTrue(g2.pass(), "paper G2 margin " + g2.margin());
        assertEquals(.280967 - .260512, g2.margin(), 1e-9, "cell 18 is the smaller");
    }

    @Test
    void g3TheDigitizedFig3eHasIsoBelowCrossBelowAlone() {
        List<Sample> s = Rdr096PassRule.load("fig3e.txt").samples();
        double alone = value(s, "bar_alone"), iso = value(s, "iso_orientation"), cross = value(s, "cross_orientation");
        Check g3 = Rdr096PassRule.g3(alone, iso, cross);
        assertTrue(g3.pass(), "paper G3 margin " + g3.margin());
        assertEquals(.257342 - .250050, g3.margin(), 1e-9, "cross below alone is the tight one: 0.0073");
    }

    static double value(List<Sample> s, String curve) {
        return s.stream().filter(x -> x.curve().equals(curve)).findFirst().orElseThrow().y();
    }

    @Test
    void g4aTheDigitizedFig4cDecaysAlongTheLine() {
        Digitized d = Rdr096PassRule.loadHeldOut("fig4c.txt");
        Regions r = Rdr096PassRule.regions(LaminartStimuli.FIG4.input());
        double[] paper = Rdr096PassRule.paperCurve(d.samples(), "layer23_cross_section", FIG45_CELLS);
        Check g4a = Rdr096PassRule.g4aPaper(paper, r);
        System.out.printf("paper G4a margin %+.5f%n", g4a.margin());
        assertTrue(g4a.pass(), "paper G4a margin " + g4a.margin());
        assertTrue(g4a.margin() > .05, "first third about 0.26, last third about 0.15: " + g4a.margin());
    }

    @Test
    void g5aAndG5bTheDigitizedFig5cFillsTheGapsAndHasItsFirstSegmentHighest() {
        Digitized d = Rdr096PassRule.loadHeldOut("fig5c.txt");
        Regions r = Rdr096PassRule.regions(LaminartStimuli.FIG5.input());
        double[] paper = Rdr096PassRule.paperCurve(d.samples(), "layer23_cross_section", FIG45_CELLS);
        Check a = Rdr096PassRule.g5aPaper(paper, r), b = Rdr096PassRule.g5bPaper(paper, r);
        System.out.printf("paper G5a margin %+.5f, G5b margin %+.5f%n", a.margin(), b.margin());
        assertTrue(a.pass(), "paper G5a margin " + a.margin());
        assertTrue(b.pass(), "paper G5b margin " + b.margin());
        // cells 50 and 51's neighbours: 49 and 50 are not digitized; the past-end mean reads 42-48 and 51
        assertTrue(Double.isNaN(paper[48]) && Double.isNaN(paper[49]));
    }
}
