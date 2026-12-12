// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartCapability.Setting;
import com.hellblazer.lamina.cortical.laminart.LaminartCapability.Snap;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The default-suite twins of {@link LaminartCapabilityTest}'s two slow controls on the real dynamics of the FP64 copy
 * ({@code c1FailsOnACircuitWithNoInhibition...} and {@code c2aFailsTheSpreadPartOnThePrintedCircuit}), which run to
 * convergence (t up to 2,500) and take about a minute. A capability gate that can only pass is no gate: these are the runs that
 * show the measures of C1 and C2a can read a failure. Each stops at the event it controls instead of at convergence.
 *
 * <p>Invariants. (1) Inhibition is what bounds a ghost: started from a ghost strip, the circuit with T+ = 0 holds its strip above
 * the strip's own start value (.6) and above the printed circuit's, and a blank display from rest stays exactly at rest.
 * (2) The printed circuit's line fills its gap and then spreads past the line: z beyond the line's neighbourhood crosses the
 * threshold before t = {@link #SPREAD_CAP}, after the line and its gap read as present and filled. Both are the RDR-096 to 098
 * findings written as properties of the dynamics; a pin of the end state would follow a change of the dynamics.
 *
 * <p>Why a defect breaks them: (1) an inhibition whose sign or scale is lost lets the no-inhibition circuit and the printed
 * one agree; a blank display that does not stay at rest has a source term in the equations. (2) An H kernel that is weaker,
 * clipped or mis-signed fills no gap or never spreads, so the control would pass a circuit that cannot spread, and the gate that
 * depends on the control would read a pass as a pass.
 */
class LaminartControlsReducedTest {

    static final double GHOST_CAP = 50, SPREAD_CAP = 700;

    @Test
    void aGhostStripSustainsItselfWithoutInhibitionAndBlankInputStaysAtRest() {
        var none = LaminartCapability.parse("noinh:tp1=0,tp2=0");
        var cfg = new LaminartCapability.Cfg(GHOST_CAP, 1e-9);
        var bare = LaminartCapability.c1Start(none, 1, 1, 0, cfg);
        var printed = LaminartCapability.c1Start(Setting.PRINT, 1, 1, 0, cfg);
        assertFalse(bare.pass(), "ghost strip with T+ = 0 stays above the threshold: " + bare.endMax());
        assertTrue(bare.endMax() > .6, "and above the strip's start value of .6, so it is held up and not decaying: " + bare.endMax());
        assertTrue(printed.endMax() < bare.endMax() - .1,
                   "the printed inhibition lowers the ghost: print " + printed.endMax() + ", none " + bare.endMax());
        var rest = LaminartCapability.run(() -> Setting.PRINT.build(LaminartCapability.Scene.Raster.blank(12, 36), 0, 0, 0), cfg);
        assertTrue(Snap.of(rest.eq()).max() <= 0, "blank input from rest stays at rest: " + Snap.of(rest.eq()).max());
        System.out.printf("== LAMINART ghost control: no inhibition %.3f, print %.3f after t = %.0f%n", bare.endMax(), printed.endMax(), GHOST_CAP);
    }

    @Test
    void thePrintedCircuitFillsTheGapAndThenSpreadsPastTheLine() {
        var sc = LaminartCapability.lineScene(new Random(1), true);
        var run = LaminartCapability.run(() -> Setting.PRINT.build(sc.raster(), 0, 0, 0), new LaminartCapability.Cfg(SPREAD_CAP, 1e-5),
                                         eq -> !LaminartCapability.scoreLine(sc, Snap.of(eq)).noSpread());
        var s = LaminartCapability.scoreLine(sc, Snap.of(run.eq()));
        assertFalse(run.diverged(), "the run is finite");
        assertFalse(s.noSpread(), "the print spreads past the line before t = " + SPREAD_CAP + " (stopped at " + run.t() + "): " + s);
        assertTrue(s.present() && s.filled(), "by then the line and the gap read above the threshold: " + s);
        System.out.printf("== LAMINART spread control: spread by t = %.0f, line %.3f gap %.3f outside %.3f%n", run.t(), s.lineV2(), s.gapV2(),
                          Math.max(s.outsideV1(), s.outsideV2()));
    }
}
