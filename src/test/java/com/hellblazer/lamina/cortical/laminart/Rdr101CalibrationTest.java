// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartCapability.Scene;
import com.hellblazer.lamina.cortical.laminart.LaminartCapabilityKit.Kit;
import com.hellblazer.lamina.cortical.laminart.Rdr101Calibration.Config;
import com.hellblazer.lamina.cortical.laminart.Rdr101Calibration.Decision;
import com.hellblazer.lamina.cortical.laminart.Rdr101Calibration.Kind;
import com.hellblazer.lamina.cortical.laminart.Rdr101Calibration.Mode;
import com.hellblazer.lamina.cortical.laminart.Rdr101Calibration.Refused;
import com.hellblazer.lamina.cortical.laminart.Rdr101Calibration.StartResult;
import com.hellblazer.lamina.cortical.laminart.Rdr101Calibration.Tested;
import com.hellblazer.lamina.cortical.laminart.Rdr101Spectrum.Estimate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.DoubleFunction;

import static com.hellblazer.lamina.cortical.laminart.Rdr101Calibration.GAMMA;
import static com.hellblazer.lamina.cortical.laminart.Rdr101Calibration.LINE_TOL;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-101 Phase 2 harness (lamina-82r.10): the target check on scripted inputs, the A_m search, the start family's construction,
 * the V2-alone estimate, the isolated-element diagnostic, and the runner's file on a small lattice with short caps.
 */
class Rdr101CalibrationTest {

    static final String K2 = LaminartKitSetting.CORE5_CG4 + ",K=2";
    static final String K12 = LaminartKitSetting.CORE5_CG4 + ",K=12,am=2.5";
    /** Short caps on small lattices: the structure of a run, not its numbers. */
    /** A 10 x 16 canvas for the isolated element: a bar 4 long and 2 thick at its centre. */
    static final LaminartC2bRedraw.Geo ISO_SMALL = new LaminartC2bRedraw.Geo("small 10x16", 10, 16, 0, 0, 2, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, false);
    static final Config SMALL = new Config(8, 16, 3, 0, 8, 10, 20, 100, 4, 5, ISO_SMALL);

    // ---------------------------------------------------------------- the target check, part 1

    static Estimate est(double reMu, boolean decided) { return new Estimate(reMu, decided, new double[0], new double[0], new double[0], decided ? "" : "scripted"); }

    /** A decided estimate at or under the marginal band. */
    static Estimate marginal(double reMu) {
        assertTrue(Math.abs(reMu) <= Rdr101Spectrum.MARGINAL);
        return est(reMu, true);
    }

    /** Every start met on both scenes. */
    static List<StartResult> allMet(String... ids) {
        var out = new ArrayList<StartResult>();
        for (String id : ids) {
            out.add(blank(id, 0.01));
            out.add(line(id, 1e-6));
        }
        return out;
    }

    static StartResult blank(String id, double maxZ) { return new StartResult(id, "blank", true, false, 100, maxZ, maxZ / 2, Double.NaN); }

    static StartResult line(String id, double dev) { return new StartResult(id, "line", true, false, 100, 0.5, 0.4, dev); }

    static final String[] FIVE = {"u0.4", "u0.67", "u0.9", "s0", "s1"};

    static Rdr101Calibration.Outcome part1(Estimate mu12, Estimate mu2) {
        return Rdr101Calibration.check(mu12, mu2, allMet(FIVE), allMet(FIVE));
    }

    @Test
    void part1WithANegativeReferenceIsHalfOfItAndNoLess() {
        var mu2 = est(-0.04, true);
        assertTrue(part1(est(-0.02, true), mu2).part1(), "exactly half");
        assertTrue(part1(est(-0.0200001, true), mu2).part1(), "just inside half");
        assertFalse(part1(est(-0.0199999, true), mu2).part1(), "just past half");
        assertTrue(part1(est(-0.5, true), mu2).part1(), "far faster");
        assertFalse(part1(est(-0.0199999, true), mu2).meets(), "part 1 missed is a miss though every start met");
    }

    @Test
    void part1WithANonNegativeReferenceIsNoGreaterThanIt() {
        var mu2 = est(0.002, true); // a slow unstable mode: decided, not marginal
        assertFalse(mu2.marginal());
        assertTrue(part1(est(0.002, true), mu2).part1(), "equal");
        assertTrue(part1(est(-0.3, true), mu2).part1());
        assertFalse(part1(est(0.0021, true), mu2).part1(), "past it");
    }

    @Test
    void aMarginalEstimateComparesAsZero() {
        // mu2 marginal: the target is mu12 <= 0
        assertTrue(part1(marginal(9e-6), marginal(-9e-6)).part1(), "both marginal");
        assertTrue(part1(est(-0.001, true), marginal(5e-6)).part1(), "a decided negative mu12 against a marginal mu2");
        assertFalse(part1(est(0.002, true), marginal(5e-6)).part1(), "a decided positive mu12 against a marginal mu2");
        // mu12 marginal against a decided negative mu2: 0 is not at or below mu2 / 2
        assertFalse(part1(marginal(0), est(-0.01, true)).part1(), "mu12 marginal, mu2 decided negative");
        assertFalse(part1(marginal(-9e-6), est(-0.01, true)).part1());
        // mu2 >= 0 and mu12 marginal: 0 <= mu2
        assertTrue(part1(marginal(2e-6), est(0.002, true)).part1(), "mu12 marginal, mu2 decided positive");
        // 2e-5 is decided and not marginal: it is a slow unstable mode
        assertFalse(est(2e-5, true).marginal());
        assertFalse(part1(est(2e-5, true), marginal(0)).part1(), "above the marginal band it compares as itself");
    }

    @Test
    void anUndecidedEstimateOnEitherSideIsAMiss() {
        assertFalse(part1(est(-1, false), est(-0.04, true)).part1(), "mu12 undecided, though its value would pass");
        assertFalse(part1(est(-1, true), est(-0.04, false)).part1(), "mu2 undecided");
        assertFalse(part1(est(-1, false), est(-0.04, false)).part1());
    }

    // ---------------------------------------------------------------- the target check, part 2

    static final Estimate GOOD12 = est(-0.1, true), GOOD2 = est(-0.04, true);

    static Rdr101Calibration.Outcome part2(List<StartResult> k12, List<StartResult> k2) { return Rdr101Calibration.check(GOOD12, GOOD2, k12, k2); }

    @Test
    void theBlankSceneEndsAtOrBelowGammaNotCOnesThreshold() {
        assertEquals(0.2582, GAMMA);
        var below = new ArrayList<>(allMet(FIVE));
        below.set(0, blank("u0.4", Math.nextDown(GAMMA)));
        assertTrue(part2(below, allMet(FIVE)).part2(), "just below Gamma");
        var at = new ArrayList<>(allMet(FIVE));
        at.set(0, blank("u0.4", GAMMA));
        assertTrue(part2(at, allMet(FIVE)).part2(), "at Gamma");
        var above = new ArrayList<>(allMet(FIVE));
        above.set(0, blank("u0.4", Math.nextUp(GAMMA)));
        var o = part2(above, allMet(FIVE));
        assertFalse(o.part2(), "just above Gamma");
        assertEquals(List.of("u0.4"), o.missed());
        assertFalse(o.meets());
        var between = new ArrayList<>(allMet(FIVE)); // above C1's 0.2 and below Gamma: met
        between.set(2, blank("u0.67", 0.25));
        assertTrue(part2(between, allMet(FIVE)).part2(), "0.25 is above C1's THRESH and below Gamma");
        var v2 = new ArrayList<>(allMet(FIVE)); // the larger of the two areas decides
        v2.set(0, new StartResult("u0.4", "blank", true, false, 100, 0.1, 0.3, Double.NaN));
        assertFalse(part2(v2, allMet(FIVE)).part2(), "V2's z is over Gamma");
    }

    @Test
    void theLineSceneIsWithin1e3OfTheStateSettledFromRest() {
        for (var dev : new double[] {LINE_TOL, Math.nextDown(LINE_TOL), 0}) {
            var rs = new ArrayList<>(allMet(FIVE));
            rs.set(1, line("u0.4", dev));
            assertTrue(part2(rs, allMet(FIVE)).part2(), "deviation " + dev);
        }
        var over = new ArrayList<>(allMet(FIVE));
        over.set(1, line("u0.4", Math.nextUp(LINE_TOL)));
        var o = part2(over, allMet(FIVE));
        assertFalse(o.part2());
        assertEquals(List.of("u0.4"), o.missed());
        var nan = new ArrayList<>(allMet(FIVE));
        nan.set(1, line("u0.4", Double.NaN));
        assertFalse(part2(nan, allMet(FIVE)).part2(), "a NaN deviation is a miss");
    }

    @Test
    void aStartThatDoesNotSettleByTheCapIsAMissOnEitherSceneAndSoIsADivergedOne() {
        var capBlank = new ArrayList<>(allMet(FIVE));
        capBlank.set(4, new StartResult("u0.9", "blank", false, false, 2500, 0.01, 0.01, Double.NaN));
        assertEquals(List.of("u0.9"), part2(capBlank, allMet(FIVE)).missed(), "blank cap miss");
        var capLine = new ArrayList<>(allMet(FIVE));
        capLine.set(7, new StartResult("s0", "line", false, false, 2500, 0.5, 0.4, 0));
        assertEquals(List.of("s0"), part2(capLine, allMet(FIVE)).missed(), "line cap miss, though its deviation is 0");
        var div = new ArrayList<>(allMet(FIVE));
        div.set(0, new StartResult("u0.4", "blank", false, true, 80, Double.NaN, Double.NaN, Double.NaN));
        assertEquals(List.of("u0.4"), part2(div, allMet(FIVE)).missed());
        var divButSettled = new ArrayList<>(allMet(FIVE));
        divButSettled.set(0, new StartResult("u0.4", "blank", true, true, 80, 0.01, 0.01, Double.NaN));
        assertEquals(List.of("u0.4"), part2(divButSettled, allMet(FIVE)).missed(), "diverged is a miss whatever else it says");
    }

    @Test
    void aStartKTwoMissesIsDroppedFromTheTargetAndRecordedWithItsEndState() {
        var k2 = new ArrayList<>(allMet(FIVE));
        k2.set(4, blank("u0.9", 0.6)); // K = 2 misses u0.9 on the blank scene
        var k12 = new ArrayList<>(allMet(FIVE));
        k12.set(4, blank("u0.9", 0.9)); // K = 12 misses it too: dropped, so not held against it
        var o = part2(k12, k2);
        assertTrue(o.part2(), "the start K = 2 misses is dropped");
        assertTrue(o.meets());
        assertFalse(o.part2Dropped());
        assertTrue(o.missed().isEmpty());
        assertEquals(1, o.dropped().size(), "the scene K = 2 missed, not the start's other scene");
        assertEquals(0.6, o.dropped().get(0).maxZ(), "recorded with K = 2's end state, not K = 12's");
        assertEquals("u0.9", o.dropped().get(0).start());
        assertEquals("blank", o.dropped().get(0).scene());
        // the starts K = 2 meets stay: K = 12 missing u0.67 is a miss
        var k12b = new ArrayList<>(allMet(FIVE));
        k12b.set(2, blank("u0.67", 0.5));
        var o2 = part2(k12b, k2);
        assertFalse(o2.part2());
        assertEquals(List.of("u0.67"), o2.missed());
        // a start K = 2 misses on the blank scene is still held to the line scene: K = 12 missing u0.9 there is a miss
        var k12line = new ArrayList<>(allMet(FIVE));
        k12line.set(5, line("u0.9", 0.05));
        var o2b = part2(k12line, k2);
        assertFalse(o2b.part2(), "K = 2 met u0.9 on the line scene, so K = 12 must");
        assertEquals(List.of("u0.9"), o2b.missed());
        // a miss on the line scene alone drops the line scene alone: K = 12's blank result of s0 still counts
        var k2line = new ArrayList<>(allMet(FIVE));
        k2line.set(7, line("s0", 0.05));
        var o3 = part2(allMet(FIVE), k2line);
        assertEquals(List.of("s0"), o3.dropped().stream().map(StartResult::start).distinct().toList());
        assertEquals(List.of("line"), o3.dropped().stream().map(StartResult::scene).toList());
        assertTrue(o3.part2());
        var k12blank = new ArrayList<>(allMet(FIVE));
        k12blank.set(6, blank("s0", 0.9));
        assertEquals(List.of("s0"), part2(k12blank, k2line).missed(), "s0's blank scene is kept, and K = 12 misses it");
        var k12lineOnly = new ArrayList<>(allMet(FIVE));
        k12lineOnly.set(7, line("s0", 0.5));
        assertTrue(part2(k12lineOnly, k2line).part2(), "s0's line scene is dropped, so K = 12's line miss is not held against it");
    }

    @Test
    void whenKTwoMissesEveryStartPart2IsDroppedAndPart1AloneDecides() {
        var k2 = new ArrayList<StartResult>();
        for (String id : FIVE) {
            k2.add(blank(id, 0.7));
            k2.add(line(id, 0.2));
        }
        var k12 = new ArrayList<StartResult>();
        for (String id : FIVE) {
            k12.add(blank(id, 0.9)); // K = 12 misses everything too
            k12.add(line(id, 0.5));
        }
        var o = Rdr101Calibration.check(GOOD12, GOOD2, k12, k2);
        assertTrue(o.part2Dropped());
        assertTrue(o.part2());
        assertTrue(o.meets(), "part 1 alone");
        assertEquals(10, o.dropped().size());
        assertFalse(Rdr101Calibration.check(est(-0.01, true), GOOD2, k12, k2).meets(), "and part 1 can still miss");
        // dropped only counts against the family under test: a verification family has other starts
        var k2more = new ArrayList<>(k2);
        k2more.addAll(allMet("s2", "s3"));
        var verify = new ArrayList<>(allMet("u0.4", "s2", "s3"));
        verify.set(0, blank("u0.4", 0.9));
        var o2 = Rdr101Calibration.check(GOOD12, GOOD2, verify, k2more);
        assertFalse(o2.part2Dropped(), "K = 2 meets s2 and s3");
        assertTrue(o2.part2());
    }

    @Test
    void aStartMissingFromTheReferenceOrASceneMissingFromAFileIsAnErrorNotAPass() {
        var k12 = allMet("u0.4", "s2");
        assertThrows(IllegalArgumentException.class, () -> Rdr101Calibration.check(GOOD12, GOOD2, k12, allMet("u0.4")), "K = 2 never ran s2");
        assertThrows(IllegalArgumentException.class, () -> Rdr101Calibration.check(GOOD12, GOOD2, List.of(blank("u0.4", 0.01)), allMet("u0.4")), "no line result");
        assertThrows(IllegalArgumentException.class, () -> Rdr101Calibration.check(GOOD12, GOOD2, List.of(), allMet("u0.4")));
    }

    @Test
    void theBlankSanityAndAmplitudeChecksAgreeToTenPercentOfTheReference() {
        var ref = est(-0.0125, true);
        assertTrue(Rdr101Calibration.agree(est(-0.0125, true), ref));
        assertTrue(Rdr101Calibration.agree(est(-0.01370, true), ref), "9.6% over");
        assertTrue(Rdr101Calibration.agree(est(-0.01130, true), ref), "9.6% under");
        assertFalse(Rdr101Calibration.agree(est(-0.01380, true), ref), "10.4% over");
        assertFalse(Rdr101Calibration.agree(est(-0.01120, true), ref), "10.4% under");
        assertFalse(Rdr101Calibration.agree(est(-0.0125, false), ref), "undecided");
        assertFalse(Rdr101Calibration.agree(est(-0.0125, true), est(-0.0125, false)));
        assertTrue(Rdr101Calibration.agree(marginal(8e-6), marginal(-8e-6)), "two marginal estimates are both 0");
        assertFalse(Rdr101Calibration.agree(est(0.002, true), marginal(0)), "a slow unstable mode is not 0");
    }

    // ---------------------------------------------------------------- the A_m search

    static Tested pass(double am) { return new Tested(am, true, true); }

    static Tested miss(double am) { return new Tested(am, false, false); }

    static Tested verifyMiss(double am) { return new Tested(am, true, false); }

    /** The search run against a target met at and above {@code threshold}, with the order of the points checked against the bracket. */
    static List<Tested> monotone(double threshold) {
        double[] bracket = {Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY}; // highest miss, lowest pass
        int[] n = {0};
        return Rdr101Calibration.search(am -> {
            if (n[0]++ >= 2) assertTrue(am > bracket[0] && am < bracket[1], am + " is not between the miss " + bracket[0] + " and the pass " + bracket[1]);
            if (am >= threshold) {
                bracket[1] = Math.min(bracket[1], am);
                return pass(am);
            }
            bracket[0] = Math.max(bracket[0], am);
            return miss(am);
        });
    }

    static List<Double> points(List<Tested> t) { return t.stream().map(Tested::am).toList(); }

    @Test
    void thePrintPassesAndIsVerified() {
        var t = monotone(2.5);
        assertEquals(List.of(2.5), points(t));
        assertEquals(new Decision(Kind.PASS, 2.5), Rdr101Calibration.next(t));
        assertEquals(new Decision(Kind.TEST, 2.5), Rdr101Calibration.next(List.of()));
    }

    @Test
    void aMissAtThePrintGoesToTenAndATenThatMissesFailsWithTenForPhaseFour() {
        assertEquals(new Decision(Kind.TEST, 10), Rdr101Calibration.next(List.of(miss(2.5))));
        var t = monotone(10.25);
        assertEquals(List.of(2.5, 10.0), points(t));
        assertEquals(new Decision(Kind.FAIL, 10), Rdr101Calibration.next(t));
    }

    @Test
    void aPrintThatMeetsButIsNotVerifiedIsAMissAndSoIsATenThatMeetsButIsNotVerified() {
        assertEquals(new Decision(Kind.TEST, 10), Rdr101Calibration.next(List.of(verifyMiss(2.5))));
        assertEquals(new Decision(Kind.FAIL, 10), Rdr101Calibration.next(List.of(verifyMiss(2.5), verifyMiss(10))));
        assertEquals(new Decision(Kind.TEST, 6.25), Rdr101Calibration.next(List.of(verifyMiss(2.5), pass(10))), "10 verified: bisect");
    }

    @Test
    void bisectionIsOneSequentialPointAtATimeBetweenAKnownMissAndAKnownPass() {
        assertEquals(List.of(2.5, 10.0, 6.25, 4.25, 3.25, 3.75, 4.0), points(monotone(4.0)));
        assertEquals(new Decision(Kind.PASS, 4.0), Rdr101Calibration.next(monotone(4.0)));
        assertEquals(new Decision(Kind.PASS, 2.75), Rdr101Calibration.next(monotone(2.75)), "the smallest value above the print");
        assertEquals(new Decision(Kind.PASS, 10), Rdr101Calibration.next(monotone(10)), "only 10 passes");
        for (double threshold = 2.75; threshold <= 10; threshold += 0.25) {
            var t = monotone(threshold); // asserts the bracket at every point
            var d = Rdr101Calibration.next(t);
            assertEquals(Kind.PASS, d.kind());
            assertEquals(threshold, d.am(), 1e-9, "the smallest grid value that meets, for threshold " + threshold);
            assertTrue(t.size() <= 2 + 5, "bisection of 30 steps takes at most 5 points: " + t.size());
        }
    }

    @Test
    void aPointThatMeetsIsVerifiedAtOnceAndCountsAsAPassOnlyIfTheVerificationPasses() {
        var t = Rdr101Calibration.search(am -> am == 2.5 ? miss(am) : am == 10 ? pass(am) : am == 6.25 ? verifyMiss(am) : am >= 7 ? pass(am) : miss(am));
        // 6.25 meets but its verification misses: a miss, so the lower end moves up to it
        assertEquals(List.of(2.5, 10.0, 6.25, 8.0, 7.0, 6.5, 6.75), points(t), "6.5 and 6.75 miss, so the pass is 7.0, one step above the miss at 6.75");
        assertEquals(new Decision(Kind.PASS, 7.0), Rdr101Calibration.next(t));
        assertFalse(t.get(2).pass());
        assertTrue(t.get(2).meets());
    }

    @Test
    void aTargetThatIsNotMonotoneReturnsAVerifiedPassThatIsNotTheSmallestAndNeverLooksBelowAMiss() {
        // met at 3.0 and from 8.0 up; the smallest pass is 3.0, which the search never tests
        DoubleFunction<Tested> probe = am -> am == 3.0 || am >= 8.0 ? pass(am) : miss(am);
        var t = Rdr101Calibration.search(probe);
        assertEquals(List.of(2.5, 10.0, 6.25, 8.0, 7.0, 7.5, 7.75), points(t));
        assertEquals(new Decision(Kind.PASS, 8.0), Rdr101Calibration.next(t));
        assertFalse(points(t).contains(3.0));
        assertTrue(points(t).subList(3, t.size()).stream().allMatch(a -> a > 6.25), "nothing below the recorded miss at 6.25");
    }

    @Test
    void anOutOfOrderOrOverlongHistoryIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> Rdr101Calibration.next(List.of(miss(3))), "the first point is the print");
        assertThrows(IllegalArgumentException.class, () -> Rdr101Calibration.next(List.of(miss(2.5), miss(9))), "the second is 10");
        assertThrows(IllegalArgumentException.class, () -> Rdr101Calibration.next(List.of(miss(2.5), pass(10), miss(5))), "the third is the middle");
        assertThrows(IllegalArgumentException.class, () -> Rdr101Calibration.next(List.of(pass(2.5), pass(10))), "after a pass at the print there is nothing");
        assertThrows(IllegalArgumentException.class, () -> Rdr101Calibration.next(List.of(miss(2.5), miss(10), miss(6.25))), "after the failure there is nothing");
        assertThrows(IllegalArgumentException.class, () -> Rdr101Calibration.next(List.of(new Tested(2.5, false, true))), "verified without meeting");
        var done = new ArrayList<>(monotone(4.0));
        done.add(pass(4.0));
        assertThrows(IllegalArgumentException.class, () -> Rdr101Calibration.next(done), "after the pass and the miss are one step apart");
    }

    // ---------------------------------------------------------------- scenes

    @Test
    void theScenesAreTheDeclaredLatticesAndTheLineIsTheDeterministicHorizontalLine() {
        var c = Config.DEFAULT;
        var line = Rdr101Calibration.lineScene(c);
        assertEquals(12, line.rows());
        assertEquals(52, line.cols());
        assertArrayEquals(LaminartCapability.rasterOf(new int[][] {{8, 43}}, 0.2).image(), line.image(), 0, "rows 5 and 6, strength 0.2, columns 8 to 43: C2a's 8-column margin");
        for (int r = 0; r < 12; r++) for (int col = 0; col < 52; col++) assertEquals((r == 5 || r == 6) && col >= 8 && col <= 43 ? 0.2 : 0, line.image()[r * 52 + col], 0, "(" + r + "," + col + ")");
        var blank = Rdr101Calibration.blankScene(c);
        assertEquals(12, blank.rows());
        assertEquals(36, blank.cols());
        assertTrue(Arrays.stream(blank.image()).allMatch(v -> v == 0));
        assertEquals("line=12x52@5/8,blank=12x36,cap=2500.0,lineCap=5000.0,lineStop=fixed1.0E-7/100,rounds=40,tMax=100.0,iso=doubled_40x96", c.text());
    }

    @Test
    void theTiltedLineIsTheLineAtZeroAndATiltedStripOtherwise() {
        var c = Config.DEFAULT;
        var zero = Rdr101Calibration.lineAt(c, 0);
        assertArrayEquals(Rdr101Calibration.lineScene(c).image(), zero.image(), 0);
        var t = Rdr101Calibration.lineAt(c, 30);
        assertEquals(zero.rows() * zero.cols(), t.image().length);
        double sum = 0, mx = 0;
        for (double v : t.image()) {
            sum += v;
            mx = Math.max(mx, v);
        }
        assertEquals(0.2, mx, 1e-12, "full coverage in the strip's core");
        assertTrue(sum > 0 && !Arrays.equals(t.image(), zero.image()));
        // the strip passes through the middle of the row pair: the middle column's rows 5 and 6 are covered, row 0 and row 11 are not
        int mid = c.lineCols() / 2;
        assertTrue(t.image()[5 * c.lineCols() + mid] > 0.1 && t.image()[6 * c.lineCols() + mid] > 0.1);
        assertEquals(0, t.image()[mid], 0);
        assertEquals(0, t.image()[11 * c.lineCols() + mid], 0);
        // thickness 2 perpendicular to the line: about 2 / cos(30 deg) rows tall in a column
        double colSum = 0;
        for (int r = 0; r < c.lineRows(); r++) colSum += t.image()[r * c.lineCols() + mid] / 0.2;
        assertEquals(2 / Math.cos(Math.toRadians(30)), colSum, 0.1);
    }

    // ---------------------------------------------------------------- the start family's construction

    static float[] cells(float[] state, int offset, int n) { return Arrays.copyOfRange(state, offset, offset + n); }

    @Test
    void theUniformStartsSetEveryMZAndSOfBothAreasToTheirLevelThroughTheKitOffsets() {
        for (String spec : new String[] {K2, K12}) {
            var st = LaminartCapability.parse(spec);
            var scene = Rdr101Calibration.lineScene(SMALL);
            for (double level : new double[] {0.4, 0.67, 0.9}) {
                var kit = Rdr101Calibration.startKit(st, scene, Rdr101Calibration.uniform(level));
                var o1 = kit.circ.stateOffsets();
                var o2 = kit.circ.v2StateOffsets();
                float[] want = new float[kit.nk];
                Arrays.fill(want, (float) level);
                assertArrayEquals(want, cells(kit.s1(), o1[2], kit.nk), 0f, spec + " V1 m at " + level);
                assertArrayEquals(want, cells(kit.s1(), o1[3], kit.nk), 0f, "V1 z");
                assertArrayEquals(want, cells(kit.s1(), o1[4], kit.nk), 0f, "V1 s");
                assertArrayEquals(want, cells(kit.s2(), o2[0], kit.nk), 0f, "V2 m");
                assertArrayEquals(want, cells(kit.s2(), o2[1], kit.nk), 0f, "V2 z");
                assertArrayEquals(want, cells(kit.s2(), o2[2], kit.nk), 0f, "V2 s");
                var plain = new Kit(st, scene, 0, 0, 0);
                assertArrayEquals(plain.circ.input(), kit.circ.input(), 0f, "the scene's image is still the circuit's input");
            }
        }
    }

    @Test
    void theUniformLevelsAreTheDeclaredThree() {
        assertArrayEquals(new double[] {0.4, 0.67, 0.9}, Rdr101Calibration.LEVELS, 0);
        assertEquals(List.of("u0.4", "u0.67", "u0.9", "s0", "s1"), Rdr101Calibration.family(Mode.POINT).stream().map(Rdr101Calibration.Start::id).toList());
        assertEquals(List.of("u0.4", "u0.67", "u0.9", "s2", "s3"), Rdr101Calibration.family(Mode.VERIFY).stream().map(Rdr101Calibration.Start::id).toList());
        assertEquals(List.of("u0.4", "u0.67", "u0.9", "s0", "s1", "s2", "s3"), Rdr101Calibration.family(Mode.REFERENCE).stream().map(Rdr101Calibration.Start::id).toList());
    }

    /** C1's draws on this lattice at K planes, read the way {@code c1Start} reads them: a[0] is z, a[1] m, a[2] s. */
    static double[][][] c1Draws(int planes, Scene.Raster scene, int idx) {
        int n = scene.rows() * scene.cols();
        double[][][] a = new double[2][3][n * planes];
        LaminartCapability.perturbStart(a, n, planes, 0, LaminartCapability.rng(1, idx));
        return a;
    }

    @Test
    void theSpeckleStartsAreC1sDrawsBitForBitAtIndices0And1ForAPointAnd2And3ForAVerification() {
        for (String spec : new String[] {K2, K12}) {
            var st = LaminartCapability.parse(spec);
            int planes = st.orientations();
            for (var scene : new Scene.Raster[] {Scene.Raster.blank(LaminartCapability.C1_ROWS, LaminartCapability.C1_COLS), Rdr101Calibration.lineScene(SMALL)}) {
                for (int idx = 0; idx < 4; idx++) {
                    var kit = Rdr101Calibration.startKit(st, scene, Rdr101Calibration.speckle(idx));
                    var a = c1Draws(planes, scene, idx);
                    var o1 = kit.circ.stateOffsets();
                    var o2 = kit.circ.v2StateOffsets();
                    String what = spec + " idx " + idx + " " + scene.rows() + "x" + scene.cols();
                    assertArrayEquals(toFloat(a[0][1]), cells(kit.s1(), o1[2], kit.nk), 0f, what + " V1 m");
                    assertArrayEquals(toFloat(a[0][0]), cells(kit.s1(), o1[3], kit.nk), 0f, what + " V1 z");
                    assertArrayEquals(toFloat(a[0][2]), cells(kit.s1(), o1[4], kit.nk), 0f, what + " V1 s");
                    assertArrayEquals(toFloat(a[1][1]), cells(kit.s2(), o2[0], kit.nk), 0f, what + " V2 m");
                    assertArrayEquals(toFloat(a[1][0]), cells(kit.s2(), o2[1], kit.nk), 0f, what + " V2 z");
                    assertArrayEquals(toFloat(a[1][2]), cells(kit.s2(), o2[2], kit.nk), 0f, what + " V2 s");
                    assertTrue(Arrays.stream(a[0][0]).anyMatch(v -> v > 0), "the speckle is not empty");
                }
            }
        }
    }

    @Test
    void theTwoPlaneSpeckleIsThePerturbStartDonorDrawOfC1Start() {
        // c1Start's K = 2 path draws on a copy (the donor); the array path the harness shares must give the same cells
        var st = LaminartCapability.parse(K2);
        var scene = Scene.Raster.blank(LaminartCapability.C1_ROWS, LaminartCapability.C1_COLS);
        for (int idx = 0; idx < 4; idx++) {
            var donor = st.build(scene, 0, 0, 0);
            LaminartCapability.perturbStart(donor, 0, LaminartCapability.rng(1, idx));
            var kit = Rdr101Calibration.startKit(st, scene, Rdr101Calibration.speckle(idx));
            var o1 = kit.circ.stateOffsets();
            var o2 = kit.circ.v2StateOffsets();
            assertArrayEquals(toFloat(donor.v1.z), cells(kit.s1(), o1[3], kit.nk), 0f, "V1 z, idx " + idx);
            assertArrayEquals(toFloat(donor.v1.m), cells(kit.s1(), o1[2], kit.nk), 0f, "V1 m");
            assertArrayEquals(toFloat(donor.v2.s), cells(kit.s2(), o2[2], kit.nk), 0f, "V2 s");
            assertArrayEquals(toFloat(donor.v2.z), cells(kit.s2(), o2[1], kit.nk), 0f, "V2 z");
        }
        var zero = Rdr101Calibration.startKit(st, scene, Rdr101Calibration.speckle(0));
        var two = Rdr101Calibration.startKit(st, scene, Rdr101Calibration.speckle(2));
        assertFalse(Arrays.equals(zero.s1(), two.s1()), "indices 2 and 3 are not 0 and 1");
    }

    static float[] toFloat(double[] v) {
        float[] f = new float[v.length];
        for (int i = 0; i < f.length; i++) f[i] = (float) v[i];
        return f;
    }

    // ---------------------------------------------------------------- V2 alone, V1 clamped (audit residual 4)

    @Test
    void withV1ClampedItsWholeStateStaysBitIdenticalWhileV2Moves() {
        var c = Rdr101SpectrumTest.kitCircuit();
        for (int s = 0; s < 300; s++) c.step(.1f); // not settled: an unclamped V1 would still be moving
        var st = KitStepper.v2Only(c, Rdr101SpectrumTest::kitCircuit, Rdr101SpectrumTest.MEMBER);
        int nk = c.stateOffsets()[3] - c.stateOffsets()[2];
        assertEquals(3 * nk, st.size(), "m, z and s of V2 only");
        assertTrue(st.lower(nk + 1) < 0 && st.upper(nk + 1) == 1, "z is bounded as the whole stepper's is");
        assertEquals(0, st.lower(0));
        float[] v1 = Rdr101SpectrumTest.member(c, false), v2 = Rdr101SpectrumTest.member(c, true);
        double[] v = st.get();
        for (int i = 0; i < v.length; i++) v[i] += 1e-2 * (1 + i % 5);
        st.set(v);
        assertBits(v1, Rdr101SpectrumTest.member(c, false), "V1 after the push");
        for (int s = 0; s < 60; s++) st.step(.1);
        assertBits(v1, Rdr101SpectrumTest.member(c, false), "V1 after 60 steps: LGN, m, z, s, x, y and C");
        assertFalse(Arrays.equals(v2, Rdr101SpectrumTest.member(c, true)), "V2 moved");
        // control: the whole-circuit stepper's V1 does move from the same state in the same time
        var free = Rdr101SpectrumTest.kitCircuit();
        for (int s = 0; s < 300; s++) free.step(.1f);
        var whole = new KitStepper(free, Rdr101SpectrumTest::kitCircuit, Rdr101SpectrumTest.MEMBER);
        double[] w = whole.get();
        for (int i = 0; i < w.length; i++) w[i] += 1e-2 * (1 + i % 5);
        whole.set(w);
        float[] freeBefore = Rdr101SpectrumTest.member(free, false);
        for (int s = 0; s < 60; s++) whole.step(.1);
        assertFalse(Arrays.equals(freeBefore, Rdr101SpectrumTest.member(free, false)), "without the clamp V1 moves, so the clamp test is not vacuous");
    }

    static void assertBits(float[] want, float[] got, String what) {
        assertEquals(want.length, got.length);
        for (int i = 0; i < want.length; i++) assertEquals(Float.floatToIntBits(want[i]), Float.floatToIntBits(got[i]), what + " cell " + i);
    }

    @Test
    void aClampedCopyIsIndependentAndClampsToo() {
        var c = Rdr101SpectrumTest.kitCircuit();
        for (int s = 0; s < 300; s++) c.step(.1f);
        var st = KitStepper.v2Only(c, Rdr101SpectrumTest::kitCircuit, Rdr101SpectrumTest.MEMBER);
        double[] start = st.get();
        float[] v1 = Rdr101SpectrumTest.member(c, false);
        var a = st.copy();
        var b = st.copy();
        for (int s = 0; s < 30; s++) {
            a.step(.1);
            b.step(.1);
        }
        assertArrayEquals(start, st.get(), 0, "stepping a copy never touches the original");
        assertBits(v1, Rdr101SpectrumTest.member(c, false), "the original's V1");
        assertArrayEquals(a.get(), b.get(), 0, "two copies agree bit for bit");
        assertFalse(Arrays.equals(start, a.get()));
        assertEquals(start.length, a.size());
        for (int s = 0; s < 30; s++) st.step(.1);
        assertArrayEquals(a.get(), st.get(), 0, "a copy steps as the original does");
    }

    /** Eq 20's leak: z' = delta_z (-z + ...), at rest the other terms have zero derivative, so the Euler rate is ln(1 - dt delta_z) / dt. */
    @Test
    void v2AloneOnTheBlankSceneRecoversEquation20sLeakAsTheWholeCircuitDoes() {
        var lat = new LaminartLattice(Rdr101SpectrumTest.ROWS, Rdr101SpectrumTest.COLS, 2);
        java.util.function.Supplier<LaminartCircuit> blank = () -> new LaminartCircuit(lat, 1, LaminartCircuitOptionsTest.kernels(), LaminartCircuitOptionsTest.kernels());
        var rest = blank.get();
        for (int s = 0; s < 6; s++) rest.step(.1f);
        double want = Rdr101SpectrumTest.euler(-LaminartCircuit.DELTA_Z); // eq 20 p. 25: the slowest of the leaks 0.01875 (eq 19), 0.0125 (eq 20), 2.5 (eq 21)
        var only = Rdr101Spectrum.leading(KitStepper.v2Only(rest, blank, 0), 100, 16, Rdr101Calibration.SEED_POINT);
        Rdr101SpectrumTest.assertWithin(want, only, 0.05, "V2 alone at rest");
        var whole = Rdr101Spectrum.leading(new KitStepper(rest, blank, 0), 100, 16, Rdr101Calibration.SEED_POINT);
        Rdr101SpectrumTest.assertWithin(want, whole, 0.05, "the whole circuit at rest");
        assertTrue(Rdr101Calibration.agree(only, whole));
    }

    @Test
    void v2AloneAndTheWholeCircuitGiveDifferentEstimatesWhereV1FeedsBack() {
        var c = Rdr101SpectrumTest.kitCircuit();
        for (int s = 0; s < 3000; s++) c.step(.1f);
        var whole = Rdr101Spectrum.leading(new KitStepper(c, Rdr101SpectrumTest::kitCircuit, Rdr101SpectrumTest.MEMBER), 100, 12, Rdr101Calibration.SEED_POINT);
        var only = Rdr101Spectrum.leading(KitStepper.v2Only(c, Rdr101SpectrumTest::kitCircuit, Rdr101SpectrumTest.MEMBER), 100, 12, Rdr101Calibration.SEED_POINT);
        assertNotEquals(whole.reMu(), only.reMu(), 1e-6, "whole " + whole.reMu() + ", V2 alone " + only.reMu());
        assertNotEquals(whole.history()[3], only.history()[3], 0);
    }

    // ---------------------------------------------------------------- the isolated element

    @Test
    void anElementAtZeroDegreesDrivesItsOwnPlaneAboveTheOrthogonalOneInBothAreasAndTheOutputIsKPlanesByTwoAreas() {
        for (String spec : new String[] {K2, K12}) {
            var st = LaminartCapability.parse(spec);
            int planes = st.orientations(), h = planes / 2; // Snap.horizontal(): plane K/2 is the horizontal plane, plane 0 the vertical
            var cfg = new Config(8, 16, 3, 0, 8, 10, planes == 2 ? 200 : 100, planes == 2 ? 200 : 100, 4, 5, ISO_SMALL);
            double[] meta = new double[3];
            double[][] flat = Rdr101Calibration.isolatedResponse(st, cfg, 0, meta);
            double[][] tall = Rdr101Calibration.isolatedResponse(st, cfg, 90, null);
            assertEquals(2, flat.length, "V1 and V2");
            assertEquals(planes, flat[0].length, spec + ": every plane");
            assertEquals(planes, flat[1].length);
            assertTrue(meta[2] > 4, "the element has pixels: " + meta[2]);
            for (int area = 0; area < 2; area++) {
                assertTrue(flat[area][h] > flat[area][0], spec + " area " + area + " at 0 degrees: horizontal plane " + flat[area][h] + " over vertical " + flat[area][0]);
                assertTrue(tall[area][0] > tall[area][h], spec + " area " + area + " at 90 degrees: vertical plane " + tall[area][0] + " over horizontal " + tall[area][h]);
                assertTrue(flat[area][h] > 0, "the element drives something");
            }
        }
    }

    // ---------------------------------------------------------------- the runner's file

    static List<String> lines(Path f) throws IOException { return Files.readAllLines(f, StandardCharsets.UTF_8); }

    static String text(Path f) throws IOException { return Files.readString(f, StandardCharsets.UTF_8); }

    @Test
    void theKeysOfEachModeAreTheDeclaredResultsInOrder() {
        var point = Rdr101Calibration.keys(Mode.POINT);
        assertEquals(List.of("REST line", "EIG line", "EIG blank", "EIG line30", "EIG line3e-3", "EIG v2line"), point.subList(0, 6), "five eigenvalues");
        assertEquals(1 + 5 + 10 + 7 + 1, point.size());
        assertEquals("START u0.4 blank", point.get(6));
        assertEquals("START s1 line", point.get(15));
        assertEquals(List.of("ISO 0", "ISO 15", "ISO 30", "ISO 45", "ISO 60", "ISO 75", "ISO 90", "DONE"), point.subList(16, 24));
        var verify = Rdr101Calibration.keys(Mode.VERIFY);
        assertEquals(List.of("REST line", "EIG line"), verify.subList(0, 2));
        assertEquals(1 + 1 + 10 + 1, verify.size(), "no isolated element, one eigenvalue");
        assertTrue(verify.contains("START s2 line") && verify.contains("START s3 blank") && !verify.contains("START s0 blank"));
        var ref = Rdr101Calibration.keys(Mode.REFERENCE);
        assertEquals(List.of("REST line", "EIG line", "EIG blank", "EIG v2line", "EIG line3e-3", "EIG line1e-4"), ref.subList(0, 6));
        assertEquals(1 + 5 + 14 + 1, ref.size());
        assertEquals("DONE", ref.get(ref.size() - 1));
        assertEquals(Mode.POINT.seed, 101001);
        assertEquals(Mode.VERIFY.seed, 101002);
        assertEquals(Mode.REFERENCE.seed, 101001);
    }

    @Test
    void aRunWritesOneLineForEveryEigenvalueAndEveryStartWithNineDigitValues(@TempDir Path dir) throws IOException {
        var f = dir.resolve("k2-ref.txt");
        Rdr101Calibration.run(K2, Mode.REFERENCE, f, SMALL, 1);
        var ls = lines(f);
        var keys = Rdr101Calibration.keys(Mode.REFERENCE);
        assertEquals(1 + keys.size(), ls.size());
        assertEquals(Rdr101Calibration.header(K2, Mode.REFERENCE, SMALL), ls.get(0));
        for (int i = 0; i < keys.size(); i++) assertTrue(ls.get(1 + i).equals(keys.get(i)) || ls.get(1 + i).startsWith(keys.get(i) + " "), ls.get(1 + i));
        assertEquals(5, ls.stream().filter(l -> l.startsWith("EIG ")).count());
        assertEquals(14, ls.stream().filter(l -> l.startsWith("START ")).count());
        var eigen = ls.stream().filter(l -> l.startsWith("EIG line ")).findFirst().orElseThrow();
        assertTrue(eigen.contains("seed=101001") && eigen.contains("amp=") && eigen.contains("circuit=whole") && eigen.contains("history=") && eigen.contains("roundT="), eigen);
        assertTrue(ls.stream().anyMatch(l -> l.startsWith("EIG v2line ") && l.contains("circuit=v2only")));
        assertTrue(eigen.contains("amp=0.00100000"), "the line eigenvalue is taken at 1e-3 (A4, owner-approved 2026-12-11): " + eigen);
        assertTrue(ls.stream().anyMatch(l -> l.startsWith("EIG line3e-3 ") && l.contains("amp=0.00300000")), "its amplitude check is at 3e-3");
        assertTrue(ls.stream().anyMatch(l -> l.startsWith("EIG line1e-4 ") && l.contains("amp=0.00010000")), "the 1e-4 estimate stays recorded");
        assertTrue(ls.stream().anyMatch(l -> l.startsWith("EIG blank ") && l.contains("amp=0.00010000")), "the blank sanity check stays at 1e-4");
        var blankStart = ls.stream().filter(l -> l.startsWith("START u0.67 blank ")).findFirst().orElseThrow();
        assertTrue(blankStart.contains("maxDev=NA") && blankStart.contains("settled=") && blankStart.contains("diverged=") && blankStart.contains("maxZ1=") && blankStart.contains("t="), blankStart);
        assertFalse(ls.stream().filter(l -> l.startsWith("START u0.67 line ")).findFirst().orElseThrow().contains("maxDev=NA"));
        assertEquals("DONE", ls.get(ls.size() - 1));
    }

    @Test
    void aRunStoppedAnywhereAndRestartedWritesTheFileAnUninterruptedRunWrites(@TempDir Path dir) throws IOException {
        var whole = dir.resolve("whole.txt");
        Rdr101Calibration.run(K2, Mode.POINT, whole, SMALL, 1);
        var all = lines(whole);
        assertEquals(1 + Rdr101Calibration.keys(Mode.POINT).size(), all.size());
        int n = 0;
        for (int keep : new int[] {1, 3, 8, all.size() - 2, all.size() - 1}) { // the header only, two results, ..., everything but DONE
            var f = dir.resolve("cut" + n++ + ".txt");
            Files.writeString(f, String.join("\n", all.subList(0, keep)) + "\n", StandardCharsets.UTF_8);
            Rdr101Calibration.run(K2, Mode.POINT, f, SMALL, 1);
            assertEquals(text(whole), text(f), "stopped after " + (keep - 1) + " results");
        }
        // a line cut short by a kill
        var cut = dir.resolve("cutline.txt");
        String partial = String.join("\n", all.subList(0, 4)) + "\n" + all.get(4).substring(0, all.get(4).length() / 2);
        Files.writeString(cut, partial, StandardCharsets.UTF_8);
        Rdr101Calibration.run(K2, Mode.POINT, cut, SMALL, 1);
        assertEquals(text(whole), text(cut), "a half-written line is recomputed");
        // a finished file is left alone
        long before = Files.getLastModifiedTime(whole).toMillis();
        Rdr101Calibration.run(K2, Mode.POINT, whole, SMALL, 1);
        assertEquals(String.join("\n", all) + "\n", text(whole));
        assertEquals(before, Files.getLastModifiedTime(whole).toMillis(), "nothing was written");
        // threads change the speed, not the file
        var par = dir.resolve("par.txt");
        Rdr101Calibration.run(K2, Mode.POINT, par, SMALL, 4);
        assertEquals(text(whole), text(par), "three-way parallel run");
    }

    @Test
    void aFileFromAnotherSettingModeSeedOrConfigIsRefusedAndLeftAsItWas(@TempDir Path dir) throws IOException {
        var f = dir.resolve("v.txt");
        Rdr101Calibration.run(K2, Mode.VERIFY, f, SMALL, 1);
        String kept = text(f);
        assertThrows(Refused.class, () -> Rdr101Calibration.run(K12, Mode.VERIFY, f, SMALL, 1), "another setting");
        assertThrows(Refused.class, () -> Rdr101Calibration.run(K2.replace("lam=0.9897", "lam=0.9"), Mode.VERIFY, f, SMALL, 1), "another parameter");
        assertThrows(Refused.class, () -> Rdr101Calibration.run(K2, Mode.POINT, f, SMALL, 1), "another mode");
        assertThrows(Refused.class, () -> Rdr101Calibration.run(K2, Mode.REFERENCE, f, SMALL, 1), "another mode and seed");
        assertThrows(Refused.class, () -> Rdr101Calibration.run(K2, Mode.VERIFY, f, new Config(8, 16, 3, 0, 8, 10, 21, 40, 4, 5, ISO_SMALL), 1), "another cap");
        var seed = dir.resolve("seed.txt");
        Files.writeString(seed, kept.replace("seed=101002", "seed=101001"), StandardCharsets.UTF_8);
        assertThrows(Refused.class, () -> Rdr101Calibration.run(K2, Mode.VERIFY, seed, SMALL, 1), "a header that names another seed");
        assertEquals(kept, text(f), "a refused file is not touched");
        // lines that are not the plan's first lines in order
        var all = lines(f);
        var swapped = new ArrayList<>(all);
        swapped.set(1, all.get(2));
        swapped.set(2, all.get(1));
        var out = dir.resolve("swapped.txt");
        Files.writeString(out, String.join("\n", swapped.subList(0, 4)) + "\n", StandardCharsets.UTF_8);
        assertThrows(Refused.class, () -> Rdr101Calibration.run(K2, Mode.VERIFY, out, SMALL, 1), "out of order");
        var extra = dir.resolve("extra.txt");
        Files.writeString(extra, kept + "START u0.4 blank settled=true\n", StandardCharsets.UTF_8);
        assertThrows(Refused.class, () -> Rdr101Calibration.run(K2, Mode.VERIFY, extra, SMALL, 1), "more lines than the plan");
    }

    static String field(String line, String name) {
        return Arrays.stream(line.split(" ")).filter(t -> t.startsWith(name + "=")).findFirst().orElseThrow(() -> new AssertionError(name + " in " + line)).substring(name.length() + 1);
    }

    /**
     * K = 12 through the harness, result by result: the isolated element, two eigenvalues and an empty file. The whole run, start family
     * included, is {@link #aTwelvePlanePointRunWithTheGuardOnWritesEveryResult}.
     */
    @Test
    void aTwelvePlaneResultHoldsItsIsolatedElementByPlaneAndItsEigenvaluesAndAnEmptyFileIsStarted(@TempDir Path dir) throws Exception {
        var iso = Rdr101Calibration.compute(K12, Mode.POINT, SMALL, "ISO 0");
        assertEquals(12, field(iso, "V1").split(",").length, "V1 by plane");
        assertEquals(12, field(iso, "V2").split(",").length, "V2 by plane");
        var eig = Rdr101Calibration.compute(K12, Mode.POINT, SMALL, "EIG blank");
        assertEquals("whole", field(eig, "circuit"));
        assertEquals("101001", field(eig, "seed"));
        var v2 = Rdr101Calibration.compute(K12, Mode.POINT, SMALL, "EIG v2line");
        assertEquals("v2only", field(v2, "circuit"));
        assertThrows(IllegalArgumentException.class, () -> Rdr101Calibration.compute(K12, Mode.VERIFY, SMALL, "ISO 0"), "a verification has no isolated element");
        var f = dir.resolve("empty.txt");
        Files.createFile(f); // an empty file is a new file
        Rdr101Calibration.run(K2, Mode.VERIFY, f, SMALL, 1);
        assertEquals(1 + Rdr101Calibration.keys(Mode.VERIFY).size(), lines(f).size());
    }

    /**
     * lamina-82r.10: a K = 12 point from the first line to DONE with RateCheck on (surefire sets it). The uniform and speckle starts of
     * its family tripped the guard at the first Euler step at dt 0.1; the warm-up of {@link KitSchedule} (40 steps at 0.0125) is what
     * lets the run reach its end.
     */
    @Test
    void aTwelvePlanePointRunWithTheGuardOnWritesEveryResult(@TempDir Path dir) throws IOException {
        assertTrue(Boolean.getBoolean("lamina.cortical.rateCheck"), "-Dlamina.cortical.rateCheck=true (pom surefire)");
        var f = dir.resolve("k12-point.txt");
        Rdr101Calibration.run(K12, Mode.POINT, f, SMALL, 2);
        var ls = lines(f);
        var keys = Rdr101Calibration.keys(Mode.POINT);
        assertEquals(1 + keys.size(), ls.size());
        assertEquals("DONE", ls.get(ls.size() - 1));
        var starts = ls.stream().filter(l -> l.startsWith("START ")).toList();
        assertEquals(10, starts.size(), "five starts on two scenes");
        for (var l : starts) {
            assertEquals("false", field(l, "diverged"), l);
            assertTrue(Double.parseDouble(field(l, "t")) > 0, "every start ran: " + l);
        }
        assertTrue(starts.stream().anyMatch(l -> l.startsWith("START u0.9 ")), "the start that needed 0.0125 is in the family");
    }

    /**
     * A real run needs -Dlamina.cortical.rateCheck=true: {@code requireRateCheck} refuses without it, and a JVM started without the
     * property exits non-zero before any result is written, from the calibration entry (docs/laminart/capability/rdr101-calibrate.sh)
     * and from the capability entry's sequential rule (rdr101.sh). With the property the calibration entry runs (the in-process test above).
     */
    @Test
    void aRealRunWithoutTheEulerGuardIsRefused(@TempDir Path dir) throws Exception {
        assertDoesNotThrow(() -> Rdr101Calibration.requireRateCheck(true));
        assertThrows(Refused.class, () -> Rdr101Calibration.requireRateCheck(false));
        var calib = dir.resolve("refused-calibration.txt");
        var refusedCalibration = launch(Rdr101Calibration.class.getName(), "run", K12, "point", calib.toString(), "1");
        assertTrue(refusedCalibration.exit() > 0, refusedCalibration.out());
        assertTrue(refusedCalibration.out().contains("lamina.cortical.rateCheck"), refusedCalibration.out());
        assertFalse(Files.exists(calib), "no file written");
        var cap = dir.resolve("refused-capability.txt");
        var refusedCapability = launch(LaminartCapabilityKit.class.getName(), K12, "c1", "1", "1", cap.toString(), "sequential", "");
        assertTrue(refusedCapability.exit() > 0, refusedCapability.out());
        assertTrue(refusedCapability.out().contains("lamina.cortical.rateCheck"), refusedCapability.out());
        assertFalse(Files.exists(cap), "no file written");
    }

    record Launched(int exit, String out) {}

    /** A fresh JVM on this test run's class path, the system properties of the launch left at the defaults (the guard off). */
    static Launched launch(String main, String... args) throws Exception {
        var cmd = new ArrayList<String>(List.of(Path.of(System.getProperty("java.home"), "bin", "java").toString(), "-cp", System.getProperty("java.class.path"), main));
        cmd.addAll(Arrays.asList(args));
        var p = new ProcessBuilder(cmd).redirectErrorStream(true).start();
        var out = new java.io.ByteArrayOutputStream();
        var reader = new Thread(() -> { try { p.getInputStream().transferTo(out); } catch (IOException e) { /* the process ended */ } });
        reader.start();
        if (!p.waitFor(60, java.util.concurrent.TimeUnit.SECONDS)) { // a refusal is immediate; a run that started is a failure, not a wait
            p.destroyForcibly().waitFor();
            reader.join();
            return new Launched(-1, "did not exit in 60 s (it started a run): " + out.toString(StandardCharsets.UTF_8));
        }
        reader.join();
        return new Launched(p.exitValue(), out.toString(StandardCharsets.UTF_8));
    }

    static String header(List<String> ls) { return ls.get(0); }

    @Test
    void aSceneThatDoesNotSettleByTheCapIsRecordedUndecidedAndAMiss(@TempDir Path dir) throws IOException {
        var f = dir.resolve("cap.txt");
        var cfg = new Config(8, 16, 3, 0, 8, 10, 1, 1, 4, 5, ISO_SMALL); // t = 1: ten steps cannot settle the line
        Rdr101Calibration.run(K2, Mode.VERIFY, f, cfg, 1);
        var ls = lines(f);
        assertTrue(ls.stream().anyMatch(l -> l.startsWith("REST line settled=false")), "the line did not settle");
        var eig = ls.stream().filter(l -> l.startsWith("EIG line ")).findFirst().orElseThrow();
        assertTrue(eig.contains("settled=false") && eig.contains("decided=false") && eig.contains("reason=not_settled"), eig);
        var rec = Rdr101Calibration.read(f);
        assertFalse(rec.eig().get("line").decided());
        for (var s : rec.starts()) if (s.scene().equals("line")) assertFalse(Rdr101Calibration.meets(s), s.start() + " on the line scene did not settle: a miss");
    }

    @Test
    void aFileIsReadBackAndTheVerdictIsReportedAgainstTheReference(@TempDir Path dir) throws IOException {
        var ref = dir.resolve("ref.txt");
        var point = dir.resolve("point.txt");
        Rdr101Calibration.run(K2, Mode.REFERENCE, ref, SMALL, 2);
        Rdr101Calibration.run(K2, Mode.POINT, point, SMALL, 2);
        var r = Rdr101Calibration.read(ref);
        var p = Rdr101Calibration.read(point);
        assertEquals(List.of("line", "blank", "v2line", "line3e-3", "line1e-4"), List.copyOf(r.eig().keySet()));
        assertEquals(5, p.eig().size());
        assertEquals(10, p.starts().size());
        assertEquals(14, r.starts().size());
        for (var s : p.starts()) assertEquals(s.scene().equals("blank"), Double.isNaN(s.maxDev()), s.start() + " " + s.scene());
        String report = Rdr101Calibration.report(p, r);
        assertTrue(report.contains("PART1 ") && report.contains("TARGET ") && report.contains("SANITY blank") && report.contains("NONLINEARITY"), report);
        assertTrue(report.contains("PART2 "), report);
        var half = dir.resolve("half.txt");
        Files.writeString(half, String.join("\n", lines(point).subList(0, 5)) + "\n", StandardCharsets.UTF_8);
        assertThrows(Refused.class, () -> Rdr101Calibration.read(half), "an unfinished file is not read");
        assertDoesNotThrow(() -> Rdr101Calibration.report(Rdr101Calibration.read(point), Rdr101Calibration.read(point)));
    }

    static Rdr101Calibration.Recorded recorded(String header, Estimate line, Estimate blank, Estimate amp) {
        var eig = new java.util.LinkedHashMap<String, Estimate>();
        eig.put("line", line);
        eig.put("blank", blank);
        if (amp != null) eig.put("line3e-3", amp);
        return new Rdr101Calibration.Recorded(header, eig, allMet(FIVE));
    }

    /** A target met while the blank sanity check says NO is not printed as plainly met. The 3e-3 line value is a reading: it gates nothing, whatever its size. */
    @Test
    void theTargetLineSaysMetOnlyWhenTheSanityCheckAgreesAndTheThreeEMinusThreeReadingGatesNothing() {
        var ref = recorded("ref", GOOD2, est(-0.04, true), est(-0.04, true));
        var clean = Rdr101Calibration.report(recorded("k12", GOOD12, est(-0.04, true), est(-0.1, true)), ref);
        assertTrue(clean.contains("SANITY blank mu12 = mu2 to 10%: yes") && clean.contains("NONLINEARITY Re mu at 3e-3 against 1e-3 (this file)"), clean);
        assertTrue(clean.endsWith("TARGET met\n"), clean);
        var sanity = Rdr101Calibration.report(recorded("k12", GOOD12, est(-0.1, true), est(-0.1, true)), ref);
        assertTrue(sanity.contains("SANITY blank mu12 = mu2 to 10%: NO"), sanity);
        assertTrue(sanity.endsWith("TARGET met (sanity NO)\n"), sanity);
        var far = Rdr101Calibration.report(recorded("k12", GOOD12, est(-0.04, true), est(-0.5, true)), ref);
        assertTrue(far.contains("NONLINEARITY") && far.contains("not gated"), far);
        assertTrue(far.endsWith("TARGET met\n"), "a 3e-3 value far from the 1e-3 one does not change the verdict: " + far);
        var refFar = Rdr101Calibration.report(recorded("k12", GOOD12, est(-0.04, true), est(-0.1, true)), recorded("ref", GOOD2, est(-0.04, true), est(-0.5, true)));
        assertTrue(refFar.endsWith("TARGET met\n"), "nor does the reference's: " + refFar);
        var undecided = Rdr101Calibration.report(recorded("k12", GOOD12, est(-0.04, true), est(-0.5, false)), ref);
        assertTrue(undecided.contains("not both decided") && undecided.endsWith("TARGET met\n"), undecided);
        var missed = Rdr101Calibration.report(recorded("k12", est(-0.01, true), est(-0.1, true), est(-0.5, true)), ref);
        assertTrue(missed.endsWith("TARGET MISSED\n"), missed);
    }

    /**
     * The line scene stops at the FP32 fixed point, not at the kit's rate of 1e-5 (lamina-82r.21). K = 2, full size: a rate-only stop leaves
     * speckle start s1 at 1.89e-3 from the rest state, past the 1e-3 bar (the first reference, 2036.6); the fixed point puts it far inside.
     */
    @Test
    void theLineSceneStopsAtTheFixedPointAndAStartTheRateRuleMissedMeetsTheBar() throws Exception {
        var cfg = Config.DEFAULT;
        var st = LaminartCapability.parse(K2);
        var scene = Rdr101Calibration.lineScene(cfg);
        var rest = Rdr101Calibration.settle(new Kit(st, scene, 0, 0, 0), "line", cfg);
        assertTrue(rest.converged() && !rest.diverged(), "rest reaches the fixed point");
        var rateStop = LaminartCapabilityKit.drive(new Kit(st, scene, 0, 0, 0), cfg.capT(), LaminartCapabilityKit.RATE_TOL, null);
        assertTrue(rest.t() > rateStop.t() + 100, "the fixed point is later than the rate stop: " + rest.t() + " against " + rateStop.t());
        var more = Rdr101Calibration.driveToFixedPoint(rest.kit(), 20); // 200 steps on from the fixed point change nothing past FIXED_TOL
        assertTrue(more.converged(), "a state at its fixed point stays there");
        var line = Rdr101Calibration.compute(K2, Mode.REFERENCE, cfg, "START s1 line");
        assertTrue(line.contains("settled=true"), line);
        double t = Double.parseDouble(line.replaceAll(".* t=([^ ]*) .*", "$1"));
        double dev = Double.parseDouble(line.replaceAll(".*maxDev=([^ ]*).*", "$1"));
        assertTrue(t > 2036.6 + 50, "s1 stops later than the rate rule stopped it: " + line);
        assertTrue(dev < Rdr101Calibration.LINE_TOL, "s1 meets the 1e-3 bar at the fixed point: " + line);
    }

    @Test
    void aLineStartThatHitsTheCapBeforeTheFixedPointIsNotSettledAndIsAMiss() {
        var tiny = new Config(SMALL.lineRows(), SMALL.lineCols(), SMALL.lineRow(), SMALL.lineMargin(), SMALL.blankRows(), SMALL.blankCols(), SMALL.capT(), 5, SMALL.rounds(), SMALL.tMax(), SMALL.iso());
        var st = LaminartCapability.parse(K2);
        var run = Rdr101Calibration.settle(new Kit(st, Rdr101Calibration.lineScene(tiny), 0, 0, 0), "line", tiny);
        assertFalse(run.converged(), "not at the fixed point by t = 5");
        assertEquals(KitSchedule.time(KitSchedule.steps(5, 2), 2), run.t(), 1e-9, "ran to the cap");
        var r = new Rdr101Calibration.StartResult("s0", "line", false, false, run.t(), .1, .1, 0);
        assertFalse(Rdr101Calibration.meets(r), "a start that did not settle is a miss whatever its maxDev");
        assertTrue(Rdr101Calibration.header(K2, Mode.REFERENCE, tiny).contains("lineCap=5.0,lineStop=fixed1.0E-7/100"), Rdr101Calibration.header(K2, Mode.REFERENCE, tiny));
    }

    @Test
    void theBlankSceneKeepsTheRateRule() {
        var cfg = SMALL;
        var st = LaminartCapability.parse(K2);
        var blank = Rdr101Calibration.settle(new Kit(st, Rdr101Calibration.blankScene(cfg), 0, 0, 0), "blank", cfg);
        var direct = LaminartCapabilityKit.drive(new Kit(st, Rdr101Calibration.blankScene(cfg), 0, 0, 0), cfg.capT(), LaminartCapabilityKit.RATE_TOL, null);
        assertEquals(direct.t(), blank.t(), 0, "the blank scene stops where the kit's rate rule stops it");
    }

    @Test
    void theEstimateAFileHoldsIsTheOneTheSpectrumGaveAndMarginalFollowsFromIt(@TempDir Path dir) throws IOException {
        var f = dir.resolve("one.txt");
        Rdr101Calibration.run(K2, Mode.VERIFY, f, SMALL, 1);
        var e = Rdr101Calibration.read(f).eig().get("line");
        // the same measurement made directly: settle, stepper, power iteration at seed 101002
        var st = LaminartCapability.parse(K2);
        var raster = Rdr101Calibration.lineScene(SMALL);
        var run = Rdr101Calibration.settle(new Kit(st, raster, 0, 0, 0), "line", SMALL); // the line scene's settle, as the run takes it
        var direct = Rdr101Spectrum.leading(Rdr101Calibration.stepper(st, raster, run.kit(), false), SMALL.tMax(), SMALL.rounds(), Rdr101Calibration.SEED_VERIFY,
                                           Rdr101Spectrum.Config.DEFAULT.withAmplitude(Rdr101Calibration.AMP_LINE));
        assertEquals(direct.reMu(), e.reMu(), Math.abs(direct.reMu()) * 1e-8 + 1e-12, "to the nine digits the file holds");
        assertArrayEquals(direct.history(), e.history(), 1e-7);
        assertArrayEquals(direct.roundT(), e.roundT(), 1e-7);
    }

    // ---------------------------------------------------------------- the heap (lamina-82r.22)

    static final long TWELVE_GIB = 12L << 30;

    @Test
    void theBudgetNeverHoldsMoreThanItsCap() throws Exception {
        var b = new Rdr101Budget(1000, 0); // a cap of 850
        var rnd = new java.util.Random(7);
        var live = new java.util.concurrent.atomic.AtomicLong();
        var most = new java.util.concurrent.atomic.AtomicLong();
        var pool = java.util.concurrent.Executors.newFixedThreadPool(8);
        var done = new ArrayList<java.util.concurrent.Future<?>>();
        for (int i = 0; i < 60; i++) {
            long w = 50 + rnd.nextInt(350);
            done.add(pool.submit(() -> {
                b.acquire(w);
                try {
                    most.accumulateAndGet(live.addAndGet(w), Math::max);
                    Thread.sleep(2);
                } finally {
                    live.addAndGet(-w);
                    b.release(w);
                }
                return null;
            }));
        }
        for (var f : done) f.get();
        pool.shutdown();
        assertTrue(most.get() <= b.cap(), "held " + most + " against a cap of " + b.cap());
        assertTrue(most.get() > 400, "the tasks did overlap, or the test saw nothing: " + most);
        assertTrue(b.peak() <= b.cap());
        assertEquals(0, b.held(), "every task gave its bytes back");
    }

    @Test
    void aTaskThatCannotFitBesideTheKeptStatesThrowsInsteadOfWaiting() {
        var b = new Rdr101Budget(1000, 0);
        b.reserve(500);
        assertThrows(IllegalStateException.class, () -> b.acquire(400), "850 - 500 = 350 is all a task can ever have");
        assertThrows(IllegalStateException.class, () -> b.reserve(400));
        assertTrue(b.fits(350));
        assertFalse(b.fits(351));
    }

    @Test
    void circuitsAreBuiltOneAtATime() throws Exception {
        var inside = new java.util.concurrent.atomic.AtomicInteger();
        var most = new java.util.concurrent.atomic.AtomicInteger();
        var pool = java.util.concurrent.Executors.newFixedThreadPool(8);
        var done = new ArrayList<java.util.concurrent.Future<?>>();
        for (int i = 0; i < 24; i++) {
            done.add(pool.submit(() -> Rdr101Budget.construct(() -> {
                most.accumulateAndGet(inside.incrementAndGet(), Math::max);
                try { Thread.sleep(3); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                inside.decrementAndGet();
                return 0;
            })));
        }
        for (var f : done) f.get();
        pool.shutdown();
        assertEquals(1, most.get());
    }

    /** The measured retained sizes of one K = 12 circuit (Rdr101Heap on chas, -Xmx12g, 2026-12-11): the estimate must not fall under them. */
    @Test
    void theEstimateOfACircuitIsNotUnderWhatWasMeasured() {
        assertTrue(Rdr101Budget.retained(12 * 52, 12) >= 703_000_000L);
        assertTrue(Rdr101Budget.retained(20 * 48, 12) >= 1_221_000_000L);
        assertTrue(Rdr101Budget.retained(40 * 96, 12) >= 4_880_000_000L);
        assertTrue(Rdr101Budget.retained(20 * 48, 2) >= 26_000_000L);
    }

    /**
     * The first point run (K = 12, A_m 2.5, 8 threads, -Xmx12g) ended in an OutOfMemoryError at its fifth eigenvalue: its first eight
     * tasks held the REST state, five eigenvalues with three circuits each and two starts, about 15 GB at the measured sizes. The test
     * states that demand, and that the run now admits every phase of the declared plans to the same heap.
     */
    @Test
    void theDeclaredPointNeededMoreThanTheHeapAndNowFitsIt() {
        var st = LaminartCapability.parse(K12);
        var plan = Rdr101Calibration.plan(st, Config.DEFAULT, Mode.POINT);
        var kept = Rdr101Calibration.kept(st, Config.DEFAULT, Mode.POINT);
        long demand = kept[0];
        for (var t : plan.subList(0, 8)) demand += t.bytes();
        assertTrue(demand > TWELVE_GIB, "the first eight tasks held " + demand / 1e9 + " GB against 12 GiB");
        for (var mode : new Mode[] {Mode.POINT, Mode.VERIFY}) {
            var p = Rdr101Calibration.plan(st, Config.DEFAULT, mode);
            var k = Rdr101Calibration.kept(st, Config.DEFAULT, mode);
            var first = p.stream().filter(t -> !t.isolated()).toList();
            var second = p.stream().filter(Rdr101Calibration.Task::isolated).toList();
            var b1 = assertDoesNotThrow(() -> Rdr101Calibration.budget(TWELVE_GIB, first, k[0], k[1]), mode + " first phase");
            assertDoesNotThrow(() -> Rdr101Calibration.budget(TWELVE_GIB, second, 0, k[2]), mode + " isolated elements");
            assertTrue(b1.cap() - k[0] >= 3 * k[1], "an eigenvalue fits beside the kept states");
        }
        var ref = LaminartCapability.parse(K2);
        var rp = Rdr101Calibration.plan(ref, Config.DEFAULT, Mode.REFERENCE);
        var rk = Rdr101Calibration.kept(ref, Config.DEFAULT, Mode.REFERENCE);
        assertDoesNotThrow(() -> Rdr101Calibration.budget(TWELVE_GIB, rp.stream().filter(t -> !t.isolated()).toList(), rk[0], rk[1]));
    }

    @Test
    void aPlanThatCannotFitTheHeapIsRefusedBeforeItComputes() {
        var st = LaminartCapability.parse(K12);
        var plan = Rdr101Calibration.plan(st, Config.DEFAULT, Mode.POINT);
        var kept = Rdr101Calibration.kept(st, Config.DEFAULT, Mode.POINT);
        var iso = plan.stream().filter(Rdr101Calibration.Task::isolated).toList();
        assertFalse(iso.isEmpty());
        assertThrows(Refused.class, () -> Rdr101Calibration.budget(8L << 30, iso, 0, kept[2]), "a 40 x 96 circuit does not fit 8 GiB");
        var first = plan.stream().filter(t -> !t.isolated()).toList();
        assertThrows(Refused.class, () -> Rdr101Calibration.budget(4L << 30, first, kept[0], kept[1]));
    }

    @Test
    void aRunOnSeveralThreadsWritesTheFileOneThreadWrites(@TempDir Path dir) throws IOException {
        var one = dir.resolve("one.txt");
        var four = dir.resolve("four.txt");
        Rdr101Calibration.run(K2, Mode.VERIFY, one, SMALL, 1);
        Rdr101Calibration.run(K2, Mode.VERIFY, four, SMALL, 4);
        assertEquals(Files.readString(one), Files.readString(four));
    }
}
