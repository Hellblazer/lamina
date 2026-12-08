// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Params;
import com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome;
import com.hellblazer.lamina.cortical.laminart.LaminartRun.Spec;
import com.hellblazer.lamina.cortical.laminart.Rdr096BistabilityProbe.Item;
import com.hellblazer.lamina.cortical.laminart.Rdr096BistabilityProbe.Mix;
import com.hellblazer.lamina.cortical.laminart.Rdr096BistabilityProbe.Source;
import com.hellblazer.lamina.cortical.laminart.Rdr096Step0.Model;
import com.hellblazer.lamina.cortical.laminart.Rdr096Step0.Run;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The bistability probe's pairing of starts, seeds, mixtures, bounds, pool, paths and comparison ({@link Rdr096BistabilityProbe}),
 * on the 5 x 7 fixture where a run takes about a second. The real run is the slow {@code Rdr096BistabilityProbe}.
 */
class Rdr096BistabilityProbeTest {

    static final Model FIXTURE = Rdr096Step0Test.FIXTURE;
    static final Spec SPEC = Rdr096Step0.SPEC;

    /** The fixture's printed model after {@code steps} steps: a state that depends on {@code steps}. */
    static Source source(String name, int steps) {
        var eq = LaminartRunOutcomeTest.fixture();
        for (int i = 0; i < steps; i++) eq.step(LaminartGateRuns.DT);
        return new Source(name, Rdr096BistabilityProbe.snapshot(eq));
    }

    static List<Source> pool(int n) {
        var out = new ArrayList<Source>();
        for (int i = 0; i < n; i++) out.add(source("printed:S" + i, 100 + 150 * i));
        return out;
    }

    /** Writes every calibration stimulus' printed run (record and state) under {@code step0} on the fixture. */
    static void printedRuns(Path step0, Model model) {
        Rdr096Step0.runAll(Rdr096Step0.runs(Rdr096Step0.Group.PRINTED).stream().filter(r -> r.bin() == Bin.CENTRE && r.pad() == 4).toList(),
                           step0, SPEC, model, 4, false);
    }

    // ---------------------------------------------------------------- seeds and determinism

    @Test
    void theSeedIsAFixedHashOfTheStimulusNameAndTheStartIndex() {
        assertEquals(2157782473329L, Rdr096BistabilityProbe.seed("FIG4", 1));
        assertEquals(2157782473330L, Rdr096BistabilityProbe.seed("FIG4", 2));
        assertEquals(2157783473332L, Rdr096BistabilityProbe.seed("FIG5", 1));
        assertEquals(Rdr096BistabilityProbe.seed("FIG4", 3), Rdr096BistabilityProbe.seed("FIG4", 3));
    }

    @Test
    void theSameSeedGivesAnIdenticalStartAndAnotherSeedAnotherOne() {
        var pool = pool(4);
        Mix a = Rdr096BistabilityProbe.mix("FIG4", 1, pool), b = Rdr096BistabilityProbe.mix("FIG4", 1, pool);
        assertEquals(a.seed(), b.seed());
        assertEquals(a.sources(), b.sources());
        assertArrayEquals(a.weights(), b.weights());
        for (int i = 0; i < a.state().length; i++) assertArrayEquals(a.state()[i], b.state()[i], "array " + i);
        Mix otherIndex = Rdr096BistabilityProbe.mix("FIG4", 2, pool), otherStim = Rdr096BistabilityProbe.mix("FIG5", 1, pool);
        assertFalse(Arrays.equals(a.state()[3], otherIndex.state()[3]), "start 2 is not start 1");
        assertFalse(Arrays.equals(a.state()[3], otherStim.state()[3]), "FIG5 is not FIG4");
        assertEquals(Rdr096BistabilityProbe.seed("FIG4", 2), otherIndex.seed());
    }

    // ---------------------------------------------------------------- weights

    @Test
    void aMixtureHasTwoOrThreeDistinctPoolStatesAndWeightsThatSumToOne() {
        var pool = pool(5);
        var names = pool.stream().map(Source::name).collect(java.util.stream.Collectors.toSet());
        Set<Integer> sizes = new HashSet<>();
        for (int i = 1; i <= 200; i++) {
            Mix m = Rdr096BistabilityProbe.mix("FIG" + i, i, pool);
            sizes.add(m.sources().size());
            assertEquals(m.sources().size(), m.weights().length);
            assertEquals(1.0, Arrays.stream(m.weights()).sum(), 1e-12, "weights of start " + i);
            assertTrue(Arrays.stream(m.weights()).allMatch(w -> w > 0 && w < 1));
            assertEquals(m.sources().size(), new HashSet<>(m.sources()).size(), "no source twice");
            assertTrue(names.containsAll(m.sources()));
        }
        assertEquals(Set.of(2, 3), sizes, "both sizes occur");
        // a pool of two can only be mixed in twos, and a pool of one or none cannot be mixed
        for (int i = 1; i <= 50; i++) assertEquals(2, Rdr096BistabilityProbe.mix("FIG4", i, pool(2)).sources().size());
        assertThrows(IllegalArgumentException.class, () -> Rdr096BistabilityProbe.mix("FIG4", 1, pool(1)));
    }

    @Test
    void theMixtureIsTheWeightedSumTimesOnePlusPointTwoUWithinTheNoiseBand() {
        // two sources whose values are the constants 0.4 and 0.6 on m (array 2): the mix is 0.4 w0 + 0.6 w1 in [0.4, 0.6],
        // each value times 1 + 0.2 u, so between 0.8 * 0.4 and 1.2 * 0.6 and not all equal (the noise is per value)
        var a = constant("A", 0.4);
        var b = constant("B", 0.6);
        Mix m = Rdr096BistabilityProbe.mix("FIG3A", 1, List.of(a, b));
        double[] mm = m.state()[2];
        double min = Arrays.stream(mm).min().getAsDouble(), max = Arrays.stream(mm).max().getAsDouble();
        assertTrue(min >= .8 * .4 - 1e-12 && max <= 1.2 * .6 + 1e-12, min + " " + max);
        assertTrue(max - min > 1e-3, "the noise varies per value");
        double w0 = m.sources().get(0).equals("A") ? m.weights()[0] : m.weights()[1];
        double centre = .4 * w0 + .6 * (1 - w0), mean = Arrays.stream(mm).average().getAsDouble();
        assertEquals(centre, mean, .2 * centre, "the mean sits at the weighted sum, within the noise band");
    }

    private static Source constant(String name, double v) {
        var eq = LaminartRunOutcomeTest.fixture();
        double[][] s = Rdr096BistabilityProbe.snapshot(eq);
        for (double[] arr : s) Arrays.fill(arr, v);
        return new Source(name, s);
    }

    // ---------------------------------------------------------------- bounds

    @Test
    void everyValueIsClippedToItsVariablesValidRange() {
        // sources at the top of every range: noise above 1 would leave the range, so the clip must act
        var hi = constant("HI", 1.0);
        var lo = constant("LO", 1.0);
        for (double[][] s : List.of(hi.state(), lo.state())) { // the per-array tops of the ranges
            Arrays.fill(s[0], 1);
            Arrays.fill(s[1], 1);
            Arrays.fill(s[2], 1.5);
            Arrays.fill(s[6], 1.5);
            Arrays.fill(s[3], 1);
            Arrays.fill(s[7], 1);
        }
        boolean clipped = false;
        for (int i = 1; i <= 20; i++) {
            Mix m = Rdr096BistabilityProbe.mix("FIG4", i, List.of(hi, lo));
            for (int a = 0; a < m.state().length; a++) for (double v : m.state()[a]) {
                assertTrue(v >= Rdr096BistabilityProbe.LOWER[a] && v <= Rdr096BistabilityProbe.UPPER[a], "array " + a + " value " + v);
                if (a != 4 && a != 5 && a != 8 && a != 9 && v == Rdr096BistabilityProbe.UPPER[a]) clipped = true;
            }
        }
        assertTrue(clipped, "some value was pushed over the top and clipped to it");
        // the bounds themselves: out-of-range values go to the bound, in-range ones stay, s and hF have no top
        double[][] s = new double[10][];
        for (int a = 0; a < 10; a++) s[a] = new double[] {-5, .25, 7};
        Rdr096BistabilityProbe.clip(s);
        assertArrayEquals(new double[] {-1, .25, 1}, s[0]);
        assertArrayEquals(new double[] {-1, .25, 1}, s[1]);
        assertArrayEquals(new double[] {0, .25, 1.5}, s[2], "m in [0, eta-]");
        assertArrayEquals(new double[] {-.5, .25, 1}, s[3], "z in [-psi, 1]");
        assertArrayEquals(new double[] {0, .25, 7}, s[4], "s non-negative, no top");
        assertArrayEquals(new double[] {0, .25, 7}, s[5], "hF non-negative, no top");
        assertArrayEquals(new double[] {-.5, .25, 1}, s[7]);
        assertThrows(IllegalArgumentException.class, () -> Rdr096BistabilityProbe.clip(new double[3][]));
    }

    @Test
    void theRealEquilibriumStatesLieInsideTheBounds() {
        // the bounds are derived from the equations; the converged fixture state must satisfy them (a wrong bound would clip a real state)
        var end = LaminartRun.run(LaminartRunOutcomeTest::fixture, SPEC).eq();
        double[][] s = Rdr096BistabilityProbe.snapshot(end);
        for (int a = 0; a < s.length; a++) for (double v : s[a]) {
            assertTrue(v >= Rdr096BistabilityProbe.LOWER[a] && v <= Rdr096BistabilityProbe.UPPER[a], "array " + a + " value " + v);
        }
        double[][] clipped = Rdr096BistabilityProbe.snapshot(end);
        Rdr096BistabilityProbe.clip(clipped);
        for (int a = 0; a < s.length; a++) assertArrayEquals(s[a], clipped[a], "clip leaves a real state alone, array " + a);
    }

    // ---------------------------------------------------------------- the pool

    @Test
    void thePoolIsTheOtherStimuliOnTheSameLatticePlusTheVariantAndNeverTheOwnPrintedState(@TempDir Path tmp) {
        Path step0 = tmp.resolve("step0"), root = tmp.resolve("probe");
        printedRuns(step0, FIXTURE);
        var item = new Item(Bin.CENTRE, Rdr096Step0.stim("FIG4"), 1);
        // no variant state yet: the other ten
        var noVariant = Rdr096BistabilityProbe.pool(item, root, step0, FIXTURE);
        var names = noVariant.stream().map(Source::name).toList();
        assertEquals(10, names.size(), names.toString());
        assertFalse(names.contains("printed:FIG4"), "the stimulus' own printed state is not in the pool");
        for (var s : Rdr096Step0.CALIBRATION) if (!s.name().equals("FIG4")) assertTrue(names.contains("printed:" + s.name()), s.name());
        assertTrue(names.stream().noneMatch(n -> n.startsWith("variant:")));
        // with the variant's end state: eleven, the variant last
        assertTrue(Rdr096BistabilityProbe.runVariant(Bin.CENTRE, item.stim(), root, SPEC, FIXTURE, false).usable());
        var withVariant = Rdr096BistabilityProbe.pool(item, root, step0, FIXTURE);
        assertEquals(11, withVariant.size());
        assertEquals("variant:FIG4", withVariant.get(10).name());
        // a state read for its own run is its own state, bit for bit
        var own = Rdr096Step0.printedRun(Bin.CENTRE, Rdr096Step0.stim("FIG3A"), 4);
        var eq = FIXTURE.build(own);
        Rdr096Step0.readState(own.state(step0), own, eq);
        var fromPool = withVariant.stream().filter(s -> s.name().equals("printed:FIG3A")).findFirst().orElseThrow();
        for (int a = 0; a < fromPool.state().length; a++) assertArrayEquals(Rdr096Step0.stateArrays(eq)[a], fromPool.state()[a]);
        // the production identity check is untouched: another stimulus' file is still refused when read as this run's
        var fig4 = Rdr096Step0.printedRun(Bin.CENTRE, Rdr096Step0.stim("FIG4"), 4);
        assertThrows(IllegalStateException.class, () -> Rdr096Step0.readState(own.state(step0), fig4, FIXTURE.build(fig4)));
    }

    @Test
    void aStimulusOnAnotherLatticeIsNotInThePool(@TempDir Path tmp) {
        // FIG3B on a 6 x 7 lattice, everything else on the 5 x 7 fixture
        Model mixed = new Model() {
            @Override
            public LaminartEquations build(Run run) {
                return run.stim().name().equals("FIG3B") ? new LaminartEquations(6, 7, new double[42], 0, 2, 3, Bin.CENTRE, false, true, run.params())
                                                         : LaminartRunOutcomeTest.fixture(run.params());
            }

            @Override
            public double[] readout(Run run, LaminartEquations eq) { return eq.v1.z.clone(); }
        };
        Path step0 = tmp.resolve("step0");
        printedRuns(step0, mixed);
        var fig4 = Rdr096BistabilityProbe.pool(new Item(Bin.CENTRE, Rdr096Step0.stim("FIG4"), 1), tmp.resolve("probe"), step0, mixed);
        assertEquals(9, fig4.size());
        assertFalse(fig4.stream().anyMatch(s -> s.name().equals("printed:FIG3B")), "another lattice cannot be mixed in");
        var fig3b = Rdr096BistabilityProbe.pool(new Item(Bin.CENTRE, Rdr096Step0.stim("FIG3B"), 1), tmp.resolve("probe"), step0, mixed);
        assertEquals(0, fig3b.size(), "FIG3B is alone on its lattice");
    }

    // ---------------------------------------------------------------- start 0

    @Test
    void startZeroIsThePrintedModelsCopyLoadedWithTheVariantsEndState(@TempDir Path tmp) {
        var stim = Rdr096Step0.stim("FIG4");
        var item = new Item(Bin.CENTRE, stim, 0);
        var v = Rdr096BistabilityProbe.runVariant(Bin.CENTRE, stim, tmp, SPEC, FIXTURE, false);
        assertEquals(Outcome.CONVERGED, v.outcome());
        assertTrue(Files.exists(Rdr096BistabilityProbe.variantState(tmp, Bin.CENTRE, stim)));
        var start = Rdr096BistabilityProbe.deliberateStart(item, tmp, FIXTURE);
        // the copy keeps the PRINTED parameters, not the variant's T+ 1.0
        assertEquals(Params.PRINTED, start.params);
        assertEquals(Params.PRINTED.tPlusV2Scale(), start.params.tPlusV2Scale());
        // and holds the variant's own end state
        var variantEnd = LaminartRun.run(() -> FIXTURE.build(item.variant()), SPEC).eq();
        assertEquals(1.0, variantEnd.params.tPlusV2Scale(), "the variant is T+ 1.0");
        double[][] want = Rdr096Step0.stateArrays(variantEnd), got = Rdr096Step0.stateArrays(start);
        for (int a = 0; a < want.length; a++) assertArrayEquals(want[a], got[a], "state array " + a + " is the variant's end state");
        var direct = FIXTURE.build(item.printed());
        direct.loadState(variantEnd);
        assertArrayEquals(direct.state(), start.state(), "the whole start equals loadState from the in-process variant end");
        assertFalse(Arrays.equals(FIXTURE.build(item.printed()).state(), start.state()), "it is not the rest state");
        assertEquals(1.0, FIXTURE.build(item.variant()).params.tPlusV2Scale());
    }

    @Test
    void aRandomStartIsThePrintedCopyWithTheMixedStateAndIsDeterministic() {
        var item = new Item(Bin.CENTRE, Rdr096Step0.stim("FIG4"), 2);
        Mix m = Rdr096BistabilityProbe.mix("FIG4", 2, pool(3));
        var a = Rdr096BistabilityProbe.randomStart(item, m, FIXTURE);
        var b = Rdr096BistabilityProbe.randomStart(item, m, FIXTURE);
        assertEquals(Params.PRINTED, a.params);
        assertArrayEquals(a.state(), b.state());
        double[][] got = Rdr096Step0.stateArrays(a);
        for (int i = 0; i < got.length; i++) assertArrayEquals(m.state()[i], got[i], "array " + i);
        assertThrows(IllegalArgumentException.class, () -> Rdr096BistabilityProbe.withState(FIXTURE.build(item.printed()), new double[3][]));
    }

    // ---------------------------------------------------------------- paths

    @Test
    void outputPathsAreUnderProbesBistabilityByReading() {
        assertEquals(Path.of("docs", "laminart", "rdr-096", "probes", "bistability"), Rdr096BistabilityProbe.ROOT);
        var root = Rdr096BistabilityProbe.ROOT;
        var fig4 = Rdr096Step0.stim("FIG4_ATT_OFF");
        assertEquals(Path.of("docs/laminart/rdr-096/probes/bistability/CENTRE/FIG4_ATT_OFF.variant.fp64-run.txt"),
                     Rdr096BistabilityProbe.variantRecord(root, Bin.CENTRE, fig4));
        assertEquals(Path.of("docs/laminart/rdr-096/probes/bistability/FLOOR/FIG4_ATT_OFF.variant.fp64-state.gz"),
                     Rdr096BistabilityProbe.variantState(root, Bin.FLOOR, fig4));
        var item = new Item(Bin.CENTRE, fig4, 3);
        assertEquals(Path.of("docs/laminart/rdr-096/probes/bistability/CENTRE/FIG4_ATT_OFF.start3.fp64-run.txt"), item.record(root));
        assertEquals(Path.of("docs/laminart/rdr-096/probes/bistability/CENTRE/FIG4_ATT_OFF.start3.fp64-refused.txt"), item.refusal(root));
        assertEquals(Path.of("docs/laminart/rdr-096/probes/bistability/summary.txt"), Rdr096BistabilityProbe.summary(root));
        // the printed run to compare to is the committed printed-from-rest run at the default pad, PRINTED params
        assertEquals(Path.of("docs/laminart/rdr-096/step0/printed/CENTRE/FIG4_ATT_OFF.rest.fp64-run.txt"), item.printed().record(Rdr096Step0.ROOT));
        assertEquals(Params.PRINTED, item.printed().params());
        assertEquals(4, item.printed().pad());
        assertEquals(1.0, item.variant().params().tPlusV2Scale());
        assertEquals(Rdr096Step0.Start.REST, item.variant().start());
    }

    // ---------------------------------------------------------------- the comparison

    @Test
    void theComparisonUsesTheComparedCellsAndAStrictPointZeroOne() {
        var mask = Rdr096BistabilityProbe.compared("FIG4", 51);
        assertEquals(51, mask.length);
        var dig = new java.util.LinkedHashMap<String, Rdr096PassRule.Digitized>();
        for (var fig : Rdr096Step0Scorer.FIGURES) dig.put(fig.name(), Rdr096PassRule.load(fig.file()));
        assertArrayEquals(Rdr096Step0Scorer.comparedCells("FIG4", dig, 51), mask);
        int in = -1, out = -1;
        for (int i = 0; i < mask.length; i++) {
            if (mask[i] && in < 0) in = i;
            if (!mask[i] && out < 0) out = i;
        }
        assertTrue(in >= 0 && out >= 0, "FIG4's compared cells are some, not all, of the 51");
        double[] rest = new double[51];
        // a difference at an uncompared cell is not seen
        double[] away = rest.clone();
        away[out] = .5;
        assertEquals(0, Rdr096BistabilityProbe.diff("FIG4", away, rest));
        // a difference at a compared cell is
        double[] near = rest.clone();
        near[in] = .25;
        assertEquals(.25, Rdr096BistabilityProbe.diff("FIG4", near, rest));
        // the attention-off stimulus compares the attention-on stimulus' cells
        assertEquals(.25, Rdr096BistabilityProbe.diff("FIG4_ATT_OFF", near, rest));
        // strictly above 0.01: exactly 0.01 is not bistable, above it is, and a run that did not converge never is
        assertEquals(.01, LaminartRun.BISTABLE_TOL);
        assertEquals(.01, Rdr096BistabilityProbe.TOL);
        double[] ten = rest.clone();
        ten[in] = .01;
        double[] over = rest.clone();
        over[in] = .0100001;
        assertFalse(LaminartRun.bistable(true, true, Rdr096BistabilityProbe.diff("FIG4", ten, rest)));
        assertTrue(LaminartRun.bistable(true, true, Rdr096BistabilityProbe.diff("FIG4", over, rest)));
        assertFalse(LaminartRun.bistable(true, false, .5));
        assertFalse(LaminartRun.bistable(false, true, .5));
    }

    @Test
    void endStatesAreClusteredByTheSamePointZeroOneRule() {
        double[] rest = new double[51], a = new double[51], b = new double[51], c = new double[51];
        var mask = Rdr096BistabilityProbe.compared("FIG4", 51);
        int in = -1;
        for (int i = 0; i < 51 && in < 0; i++) if (mask[i]) in = i;
        a[in] = .01; // within 0.01 of rest: the same state
        b[in] = .3; // another
        c[in] = .305; // within 0.01 of b
        int[] id = Rdr096BistabilityProbe.clusters("FIG4", java.util.Arrays.asList(rest, a, b, c, null));
        assertArrayEquals(new int[] {0, 0, 1, 1, -1}, id);
    }

    // ---------------------------------------------------------------- the runs, end to end on the fixture

    @Test
    void aStartWhoseVariantDidNotConvergeIsRefusedAndItsRandomStartsDoNotUseTheVariant(@TempDir Path tmp) {
        Path step0 = tmp.resolve("step0"), root = tmp.resolve("probe");
        printedRuns(step0, FIXTURE);
        var stim = Rdr096Step0.stim("FIG4");
        var v = Rdr096BistabilityProbe.runVariant(Bin.CENTRE, stim, root, SPEC.withCaps(100, 100), FIXTURE, false);
        assertEquals(Outcome.NOT_CONVERGED, v.outcome());
        assertFalse(v.usable());
        assertFalse(Files.exists(Rdr096BistabilityProbe.variantState(root, Bin.CENTRE, stim)), "no state for a variant that did not converge");
        assertTrue(Files.exists(Rdr096BistabilityProbe.variantRecord(root, Bin.CENTRE, stim)));
        var zero = new Item(Bin.CENTRE, stim, 0);
        var r = Rdr096BistabilityProbe.runStart(zero, root, step0, SPEC, FIXTURE, false);
        assertNotNull(r.refused());
        assertTrue(r.refused().contains("did not converge"), r.refused());
        assertTrue(Files.exists(zero.refusal(root)) && !Files.exists(zero.record(root)));
        assertTrue(Rdr096BistabilityProbe.runStart(zero, root, step0, SPEC, FIXTURE, true).skipped(), "resume skips a refusal");
        var one = Rdr096BistabilityProbe.runStart(new Item(Bin.CENTRE, stim, 1), root, step0, SPEC, FIXTURE, false);
        assertNull(one.refused());
        assertTrue(one.sources().lines().noneMatch(l -> l.contains("variant:")), one.sources());
    }

    @Test
    void theProbeRunsEveryStartWritesItsRecordAndSummaryAndResumes(@TempDir Path tmp) {
        Path step0 = tmp.resolve("step0"), root = tmp.resolve("probe");
        printedRuns(step0, FIXTURE);
        var stims = List.of(Rdr096Step0.stim("FIG4"), Rdr096Step0.stim("FIG1_LOW_ALONE"));
        String text = Rdr096BistabilityProbe.run(List.of(Bin.CENTRE), stims, 3, root, step0, SPEC, FIXTURE, 4, true);
        assertFalse(text.contains("MISSING"), text);
        assertTrue(Files.exists(Rdr096BistabilityProbe.summary(root)));
        assertEquals(text, read(Rdr096BistabilityProbe.summary(root)));
        assertTrue(text.contains("TOTAL all readings: stimuli 2, starts 6 (refused 0, not converged 0, missing 0)"), text);
        for (var s : stims) {
            assertTrue(Files.exists(Rdr096BistabilityProbe.variantRecord(root, Bin.CENTRE, s)));
            assertTrue(Files.exists(Rdr096BistabilityProbe.variantState(root, Bin.CENTRE, s)));
            for (int k = 0; k < 3; k++) assertTrue(Files.exists(new Item(Bin.CENTRE, s, k).record(root)), s.name() + " start " + k);
        }
        var fig4 = Rdr096Step0.stim("FIG4");
        var rest = Rdr096BistabilityProbe.rest(Rdr096Step0.printedRun(Bin.CENTRE, fig4, 4), step0);
        int bistable = 0;
        for (var s : stims) for (int k = 0; k < 3; k++) {
            var item = new Item(Bin.CENTRE, s, k);
            var rec = Rdr096BistabilityProbe.readStart(item, item.record(root), false);
            double[] restReadout = Rdr096BistabilityProbe.rest(item.printed(), step0).readout();
            assertEquals(Rdr096BistabilityProbe.diff(s.name(), rec.readout(), restReadout), rec.diff(), 1e-8, "the stored difference is the compared-cell difference");
            assertEquals(LaminartRun.bistable(true, rec.converged(), rec.diff()), rec.bistable());
            assertEquals(k == 0 ? "deliberate" : "random", rec.kind());
            assertEquals(Rdr096BistabilityProbe.seed(s.name(), k), rec.seed());
            if (rec.bistable()) bistable++;
            // the start's own distance: rebuild the start and read it
            var eq = k == 0 ? Rdr096BistabilityProbe.deliberateStart(item, root, FIXTURE)
                            : Rdr096BistabilityProbe.randomStart(item, Rdr096BistabilityProbe.mix(s.name(), k, Rdr096BistabilityProbe.pool(item, root, step0, FIXTURE)), FIXTURE);
            assertEquals(Rdr096BistabilityProbe.diff(s.name(), FIXTURE.readout(item.printed(), eq), restReadout), rec.startDistance(), 1e-8);
            if (k > 0) {
                assertFalse(rec.sources().contains("printed:" + s.name() + "@"), "the stimulus' own printed state is not mixed");
                double sum = 0;
                for (String part : rec.sources().split(",")) sum += Double.parseDouble(part.substring(part.indexOf('@') + 1));
                assertEquals(1.0, sum, 1e-3, rec.sources());
            }
        }
        assertTrue(text.contains("BISTABLE starts " + bistable), text);
        assertTrue(rest.converged());
        // a second pass runs nothing: every record is on disk
        var again = Rdr096BistabilityProbe.runStart(new Item(Bin.CENTRE, fig4, 1), root, step0, SPEC, FIXTURE, true);
        assertTrue(again.skipped());
        assertTrue(Rdr096BistabilityProbe.runVariant(Bin.CENTRE, fig4, root, SPEC, FIXTURE, true).skipped());
        assertEquals(text, Rdr096BistabilityProbe.run(List.of(Bin.CENTRE), stims, 3, root, step0, SPEC, FIXTURE, 4, true));
    }

    private static String read(Path p) {
        try {
            return Files.readString(p);
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }
}
