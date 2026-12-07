// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartGateScore.Sample;
import com.hellblazer.lamina.cortical.laminart.Rdr096PassRule.Amount;
import com.hellblazer.lamina.cortical.laminart.Rdr096PassRule.Basis;
import com.hellblazer.lamina.cortical.laminart.Rdr096PassRule.Digitized;
import com.hellblazer.lamina.cortical.laminart.Rdr096PassRule.Envelope;
import com.hellblazer.lamina.cortical.laminart.Rdr096PassRule.Mode;
import com.hellblazer.lamina.cortical.laminart.Rdr096PassRule.Regions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A cross-check of the scorer on RDR-095's committed FP64 readouts (docs/laminart/gates-results/BIN/), the printed
 * model at the four kernel readings. It runs no model and is not the Step 0 record of the printed model's fractions,
 * which ART-7l1h.3 makes from the Step 0 runs; it checks that this scorer reads the same sample classes and widths as
 * the figures RDR-096 cites (`096-research-7`: uninformative 8 of 30 on Fig 1b, 14 of 49 on Fig 5c, 5 of 44 on Fig
 * 4c, 0 of 3 on Fig 3e) and the Gap 2 measures the RDR states (about -0.096, -0.056, -0.105 at CENTRE). Reads no
 * attention-off run, so G4(b) and G5(c) are not here.
 */
class Rdr096PassRuleResultsTest {

    static final Path RESULTS = Path.of("docs", "laminart", "gates-results");

    /** One calibration figure: its digitized file and the stimulus each digitized curve is read from. */
    record Figure(String name, String file, Map<String, LaminartStimuli> curves) {}

    static final List<Figure> FIGURES = List.of(
        new Figure("1b", "fig1b.txt", Map.of("with_flankers", LaminartStimuli.FIG1_LOW_FLANKERS,
                                             "without_flankers", LaminartStimuli.FIG1_LOW_ALONE)),
        new Figure("1c", "fig1c.txt", Map.of("with_flankers", LaminartStimuli.FIG1_HIGH_FLANKERS,
                                             "without_flankers", LaminartStimuli.FIG1_HIGH_ALONE)),
        new Figure("3e", "fig3e.txt", Map.of("bar_alone", LaminartStimuli.FIG3A, "iso_orientation",
                                             LaminartStimuli.FIG3B, "cross_orientation", LaminartStimuli.FIG3C)),
        new Figure("4c", "fig4c.txt", Map.of("layer23_cross_section", LaminartStimuli.FIG4)),
        new Figure("5c", "fig5c.txt", Map.of("layer23_cross_section", LaminartStimuli.FIG5)));

    /** The FP64 readout of each curve at one kernel reading. */
    static Map<String, double[]> curves(Figure f, Bin bin) throws IOException {
        Map<String, double[]> m = new LinkedHashMap<>();
        for (var e : f.curves().entrySet()) {
            m.put(e.getKey(), LaminartGateScore.readout(RESULTS.resolve(bin.name()), e.getValue()).fp64());
        }
        return m;
    }

    static Envelope envelope(Figure f, List<Sample> samples) throws IOException {
        Bin[] bins = Bin.values();
        double[][] byReading = new double[bins.length][];
        for (int i = 0; i < bins.length; i++) byReading[i] = Rdr096PassRule.modelAt(samples, curves(f, bins[i]));
        for (double[] r : byReading) for (int k = 0; k < r.length; k++) if (Double.isNaN(r[k])) r[k] = 0; // clipped-end
        return Envelope.of(byReading);
    }

    static Figure figure(String name) { return FIGURES.stream().filter(f -> f.name().equals(name)).findFirst().orElseThrow(); }

    @Test
    void theUninformativeCountsAreTheOnesTheRdrCites() throws IOException {
        Map<String, int[]> want = Map.of("1b", new int[] {8, 30}, "1c", new int[] {4, 32}, "3e", new int[] {0, 3},
                                         "4c", new int[] {5, 44}, "5c", new int[] {14, 49});
        for (Figure f : FIGURES) {
            Digitized d = Rdr096PassRule.load(f.file());
            Envelope printed = envelope(f, d.samples());
            Amount a = Rdr096PassRule.amount(d.samples(), Rdr096PassRule.paperAt(d.samples()), printed, printed,
                                             d.sigma(), Basis.ALL, Mode.CALIBRATION);
            int[] w = want.get(f.name());
            if (w != null) {
                assertEquals(w[0], a.uninformative(), "Fig " + f.name() + " uninformative");
                assertEquals(w[1], a.considered(), "Fig " + f.name() + " samples");
            }
        }
    }

    @Test
    void thePrintedModelsGap2MeasuresAtCentreAreNegativeAsTheRdrStates() throws IOException {
        Map<String, Double> want = Map.of("3e", -.096, "4c", -.056, "5c", -.105);
        for (var e : want.entrySet()) {
            Figure f = figure(e.getKey());
            Digitized d = Rdr096PassRule.load(f.file());
            double g = Rdr096PassRule.gap2Measure(d.samples(),
                                                  Rdr096PassRule.modelAt(d.samples(), curves(f, Bin.CENTRE)));
            assertEquals(e.getValue(), g, .001, "Fig " + e.getKey());
        }
        Figure b = figure("1b");
        Digitized d = Rdr096PassRule.load(b.file());
        double floor = Rdr096PassRule.floorMeasure(d.samples(),
                                                   Rdr096PassRule.modelAt(d.samples(), curves(b, Bin.CENTRE)));
        assertEquals(.1786, floor, 5e-5, "the printed model's Fig 1 floor measure at CENTRE");
    }

    @Test
    void theNullControlHoldsOnTheCommittedPrintedModelResults() throws IOException {
        Map<String, Amount> printed = new LinkedHashMap<>();
        for (Figure f : FIGURES) {
            Digitized d = Rdr096PassRule.load(f.file());
            Envelope env = envelope(f, d.samples());
            printed.put(f.name(), Rdr096PassRule.amount(d.samples(), Rdr096PassRule.paperAt(d.samples()), env, env,
                                                        d.sigma(), Basis.ALL, Mode.CALIBRATION));
        }
        var nc = Rdr096PassRule.nullControl(printed);
        assertTrue(nc.ok(), "violations " + nc.violations());
        Map<String, int[]> want = Map.of("1b", new int[] {4, 30}, "1c", new int[] {0, 32}, "3e", new int[] {0, 3},
                                         "4c", new int[] {1, 44}, "5c", new int[] {1, 49});
        want.forEach((k, w) -> {
            assertEquals(w[0], printed.get(k).passed(), "Fig " + k + " passed");
            assertEquals(w[1], printed.get(k).compared(), "Fig " + k + " compared");
        });
        assertEquals(6, printed.values().stream().mapToInt(Amount::passed).sum());
        assertEquals(158, printed.values().stream().mapToInt(Amount::compared).sum());
    }

    /** The printed model's shape margins at one kernel reading, keyed by criterion id. */
    static Map<String, Double> shapeMargins(Bin bin) throws IOException {
        Map<String, Double> m = new LinkedHashMap<>();
        var c = curves(figure("1b"), bin);
        m.put("G1", Rdr096PassRule.g1(c.get("with_flankers"), c.get("without_flankers")).margin());
        c = curves(figure("1c"), bin);
        m.put("G2", Rdr096PassRule.g2(c.get("with_flankers"), c.get("without_flankers")).margin());
        c = curves(figure("3e"), bin);
        m.put("G3", Rdr096PassRule.g3(c.get("bar_alone")[0], c.get("iso_orientation")[0],
                                      c.get("cross_orientation")[0]).margin());
        Regions r4 = Rdr096PassRule.regions(LaminartStimuli.FIG4.input());
        Regions r5 = Rdr096PassRule.regions(LaminartStimuli.FIG5.input());
        m.put("G4a", Rdr096PassRule.g4a(curves(figure("4c"), bin).get("layer23_cross_section"), r4).margin());
        double[] m5 = curves(figure("5c"), bin).get("layer23_cross_section");
        m.put("G5a", Rdr096PassRule.g5a(m5, r5).margin());
        m.put("G5b", Rdr096PassRule.g5b(m5, r5).margin());
        return m;
    }

    @Test
    void thePrintedModelsShapeMarginsAtEachReadingAreTheOnesTheLedgerQuotes() throws IOException {
        // [G1, G2, G3, G4a, G5a, G5b] at CENTRE, FLOOR, CEILING, ZERO_AT_HALF
        Map<Bin, double[]> want = new LinkedHashMap<>();
        want.put(Bin.CENTRE, new double[] {.0757, .2061, .00367, -.0150, -.0863, .00015});
        want.put(Bin.FLOOR, new double[] {.1390, .1699, .00906, -.0121, -.0725, -.0204});
        want.put(Bin.CEILING, new double[] {.0751, .2368, .02638, -.0207, -.0959, .0060});
        want.put(Bin.ZERO_AT_HALF, new double[] {.1154, .2070, .03810, -.0207, -.0968, -.0238});
        String[] ids = {"G1", "G2", "G3", "G4a", "G5a", "G5b"};
        for (var e : want.entrySet()) {
            Map<String, Double> got = shapeMargins(e.getKey());
            for (int i = 0; i < ids.length; i++) {
                assertEquals(e.getValue()[i], got.get(ids[i]), 5e-5, e.getKey() + " " + ids[i]);
            }
        }
    }

    @Test
    void thePrintedModelsShapeVerdictsAtCentre() throws IOException {
        Map<String, Double> m = shapeMargins(Bin.CENTRE);
        for (String id : List.of("G1", "G2", "G3", "G5b")) assertTrue(m.get(id) > 0, id + " holds at CENTRE");
        for (String id : List.of("G4a", "G5a")) assertTrue(m.get(id) < 0, id + " misses at CENTRE (RDR-095's Gap 2)");
    }

    @Test
    void g5bIsTheCriterionTheKernelReadingsFlip() throws IOException {
        int g5bHolds = 0, g3Holds = 0;
        for (Bin b : Bin.values()) {
            var m = shapeMargins(b);
            if (m.get("G5b") > 0) g5bHolds++;
            if (m.get("G3") > 0) g3Holds++;
        }
        assertEquals(2, g5bHolds, "G5(b) holds at CENTRE and CEILING only");
        assertEquals(4, g3Holds, "G3 holds at every reading, by +0.0037 at the smallest");
    }
}
