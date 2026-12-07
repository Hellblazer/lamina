// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Params;
import com.hellblazer.lamina.cortical.laminart.Rdr096Variants.Variant;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;
import java.util.TreeSet;

import static com.hellblazer.lamina.cortical.laminart.LaminartParamsTest.differing;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-096 Phase 1 candidates D1 to D4 (ART-7l1h.15): each variant is the printed {@link Params} but for the field it
 * names, with the RDR's value; D4 is the three together; and each changes only what it names, by which integrated
 * populations and derived layers differ after one step from the seeded state of {@link LaminartParamsTest}.
 */
class Rdr096VariantsTest {

    /** The names of the {@link Params} fields in which a and b differ. */
    static Set<String> changed(Params a, Params b) {
        var out = new TreeSet<String>();
        if (a.tPlusV2Scale() != b.tPlusV2Scale()) out.add("tPlusV2Scale");
        if (a.v21() != b.v21()) out.add("v21");
        if (a.v12Y() != b.v12Y()) out.add("v12Y");
        if (a.lambda() != b.lambda()) out.add("lambda");
        if (a.kernelSeed() != b.kernelSeed()) out.add("kernelSeed");
        return out;
    }

    // --- the values: the 2000 paper's, as the RDR table writes them, and nothing else ---

    @Test
    void eachVariantIsThePrintedModelButForTheFieldItNames() {
        // the literals are the RDR's (not read back from the constants under test)
        assertEquals(Set.of("v21"), changed(Params.PRINTED, Rdr096Variants.D1.params()));
        assertEquals(1.5, Rdr096Variants.D1.params().v21(), 0);
        assertEquals(Set.of("v12Y"), changed(Params.PRINTED, Rdr096Variants.D2.params()));
        assertEquals(2, Rdr096Variants.D2.params().v12Y(), 0);
        assertEquals(Set.of("lambda"), changed(Params.PRINTED, Rdr096Variants.D3.params()));
        assertEquals(2.5, Rdr096Variants.D3.params().lambda(), 0);
        assertEquals(Set.of("v21", "v12Y", "lambda"), changed(Params.PRINTED, Rdr096Variants.D4.params()));
        assertEquals(new Params(.625, 1.5, 2, 2.5, 0), Rdr096Variants.D4.params());
    }

    @Test
    void theValuesDifferFromThePrintedOnesAndNoFittedOrDrawFieldMoves() {
        // non-vacuity: a variant equal to the printed model would pass the test above for the wrong reason
        assertEquals(new Params(.625, 1, 5, 1.5, 0), Params.PRINTED);
        for (var v : Rdr096Variants.ALL) {
            assertNotEquals(Params.PRINTED, v.params(), v.id());
            assertEquals(.625, v.params().tPlusV2Scale(), 0, v.id() + ": V2's T+ scale is the printed one");
            assertEquals(0, v.params().kernelSeed(), v.id() + ": the kernel reading is the runner's, no draw");
        }
    }

    @Test
    void d1ToD3AreEachAloneAndD4IsTheThreeInAnyOrder() {
        var d1 = Rdr096Variants.D1.params();
        var d2 = Rdr096Variants.D2.params();
        var d3 = Rdr096Variants.D3.params();
        var d4 = Rdr096Variants.D4.params();
        assertEquals(d4, d1.withV12Y(d2.v12Y()).withLambda(d3.lambda()));
        assertEquals(d4, d3.withV12Y(d2.v12Y()).withV21(d1.v21()));
        assertEquals(d4, d2.withLambda(d3.lambda()).withV21(d1.v21()));
        // each of D1 to D3 holds the other two printed values
        assertEquals(Params.PRINTED.v12Y(), d1.v12Y(), 0);
        assertEquals(Params.PRINTED.lambda(), d1.lambda(), 0);
        assertEquals(Params.PRINTED.v21(), d2.v21(), 0);
        assertEquals(Params.PRINTED.lambda(), d2.lambda(), 0);
        assertEquals(Params.PRINTED.v21(), d3.v21(), 0);
        assertEquals(Params.PRINTED.v12Y(), d3.v12Y(), 0);
    }

    // --- the names the runner and the ledger refer to ---

    @Test
    void theIdsAreTheRdrTableCaseNamesInTheRdrOrder() {
        assertEquals(java.util.List.of("D1", "D2", "D3", "D4"), Rdr096Variants.ALL.stream().map(Variant::id).toList());
        assertEquals(4, new HashSet<>(Rdr096Variants.ALL.stream().map(Variant::id).toList()).size());
        assertEquals(4, new HashSet<>(Rdr096Variants.ALL.stream().map(Variant::params).toList()).size(), "four different readings");
        for (var v : Rdr096Variants.ALL) {
            assertSame(v, Rdr096Variants.byId(v.id()));
            assertFalse(v.name().isBlank());
            assertTrue(v.id().matches("D[1-4]"), "an id is a ledger directory name");
        }
        assertThrows(IllegalArgumentException.class, () -> Rdr096Variants.byId("D5"));
    }

    private static void assertSame(Object want, Object got) {
        org.junit.jupiter.api.Assertions.assertSame(want, got);
    }

    @Test
    void d4NeverEntersAPair() {
        assertEquals(java.util.List.of(Rdr096Variants.D1, Rdr096Variants.D2, Rdr096Variants.D3), Rdr096Variants.PAIRABLE);
        assertFalse(Rdr096Variants.PAIRABLE.contains(Rdr096Variants.D4));
    }

    // --- each changes only what it names: one step from the seeded state ---

    @Test
    void d1ChangesOnlyV1sLayer6AndHenceLayer4() {
        var p = Rdr096Variants.D1.params();
        assertEquals(Set.of(), differing(p, true));
        assertEquals(Set.of("x1", "y1"), differing(p, false));
    }

    @Test
    void d2ChangesOnlyV2sLayer4() {
        var p = Rdr096Variants.D2.params();
        assertEquals(Set.of(), differing(p, true));
        assertEquals(Set.of("y2"), differing(p, false));
    }

    @Test
    void d3ChangesOnlyTheLayer23PyramidsOfBothAreasAndWhatReadsThem() {
        var p = Rdr096Variants.D3.params();
        assertEquals(Set.of("z1", "z2"), differing(p, true));
        assertEquals(Set.of("x1", "y1", "x2", "y2"), differing(p, false));
    }

    @Test
    void d4ChangesExactlyWhatD1ToD3ChangeTogether() {
        var integrated = new TreeSet<String>();
        var derived = new TreeSet<String>();
        for (var v : Rdr096Variants.PAIRABLE) {
            integrated.addAll(differing(v.params(), true));
            derived.addAll(differing(v.params(), false));
        }
        assertEquals(Set.of("z1", "z2"), integrated);
        assertEquals(Set.of("x1", "y1", "x2", "y2"), derived);
        assertEquals(integrated, differing(Rdr096Variants.D4.params(), true));
        assertEquals(derived, differing(Rdr096Variants.D4.params(), false));
    }

    // --- whole runs ---

    static LaminartEquations run(Params p, boolean withV2, int steps) {
        var eq = new LaminartEquations(5, 7, LaminartEquationsStepTest.raster(), .8, 1.5, 2.5, Bin.CENTRE, false, withV2, p);
        for (int i = 0; i < steps; i++) eq.step(.1);
        return eq;
    }

    @Test
    void withV2EveryVariantRunsADifferentModelFromThePrintedAndFromEachOther() {
        var printed = run(Params.PRINTED, true, 200).state();
        var states = new java.util.ArrayList<double[]>();
        for (var v : Rdr096Variants.ALL) {
            var s = run(v.params(), true, 200).state();
            assertFalse(java.util.Arrays.equals(printed, s), v.id() + " differs from the printed model");
            for (var other : states) assertFalse(java.util.Arrays.equals(other, s), v.id() + " differs from an earlier variant");
            states.add(s);
        }
    }

    // --- V1 alone (the RDR's V1-only column: D3 yes; D1, D2 and D4 no) ---

    @Test
    void atV1AloneD1AndD2AreTheScoredPrintedModelAndD3IsTheOnlyReadingThatActs() {
        // no V2 is stepped, so x_V2 = 0 and neither V21 (eq 14) nor V12^4 (eq 23) is read
        var printed = run(Params.PRINTED, false, 100);
        assertArrayEquals(printed.state(), run(Rdr096Variants.D1.params(), false, 100).state(), "D1 is a no-op at V1 alone");
        assertArrayEquals(printed.state(), run(Rdr096Variants.D2.params(), false, 100).state(), "D2 is a no-op at V1 alone");
        var d3 = run(Rdr096Variants.D3.params(), false, 100);
        assertFalse(java.util.Arrays.equals(printed.state(), d3.state()), "D3 acts at V1 alone");
        // so D4 at V1 alone is D3 and cannot be told from it: the RDR's table does not offer D4 at V1
        assertArrayEquals(d3.state(), run(Rdr096Variants.D4.params(), false, 100).state());
        // D3 at V1 alone moves layer 2/3 of V1 (z1); V2 is not stepped, so its arrays say nothing and are not asserted
        var named = LaminartParamsTest.named(d3);
        var base = LaminartParamsTest.named(printed);
        assertFalse(java.util.Arrays.equals(named.get("z1"), base.get("z1")));
    }

    @Test
    void theV1OnlyAndSource2000FlagsAreTheRdrTables() {
        // RDR-096 V1-only column: D3 yes; D1, D2, D4 no. A 2000-paper figure counts for none of D1 to D4.
        assertTrue(Rdr096Variants.D3.testableAtV1Only());
        for (var v : java.util.List.of(Rdr096Variants.D1, Rdr096Variants.D2, Rdr096Variants.D4))
            assertFalse(v.testableAtV1Only(), v.id());
        for (var v : Rdr096Variants.ALL) assertFalse(v.countsOnSource2000(), v.id());
    }
}
