// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Invariant: one Euler step of the production K = 2 circuit changes z by eq 20, term by term, over the whole range of z the
 * printed circuit reaches, to .9. The K = 12 twin ({@code LaminartCompetitionTest.oneEulerStepIsEq20TermByTerm}) draws z from .0
 * to .7 because at .9 the collinear-line-rescaled H of RDR-101 Step 4 takes a step past the rate check (RDR-101 is deferred, and
 * K = 12 is not the shipped setting). At K = 2 the printed H has no such rescale, there is no competition, and the full
 * range is read.
 *
 * <p>The reference is written here from the printed equation using the circuit's own sums (the H F(z) drive, T+ s, attention, y)
 * and the printed constants; it shares no step code with the circuit. The step is the plain Euler update, so the
 * observed {@code (z' - z) / dt} is {@code delta_z (-z + (1 - z) E - (z + psi) I)} to FP32 rounding.
 *
 * <p>Why a defect breaks it: a misplaced term of the shunting form (a ceiling other than 1, a missing psi, T- in place
 * of T+), a rectifier on the wrong side, a rate constant (delta_z) applied to part of the equation: each changes dz/dt at
 * most cells by more than the 1e-5 bound (a ceiling of .9 or a psi of 0 change the first cell's rate by a factor of two).
 * The range to .9 is the range the K = 12 twin could not keep; no mutation tried here distinguishes it from a range to .7.
 */
class LaminartEq20K2Test {

    static final int ROWS = 6, COLS = 7;

    @Test
    void oneEulerStepIsEq20TermByTermWithZUpToPointNine() {
        for (boolean v2 : new boolean[] {false, true}) {
            var lat = new LaminartLattice(ROWS, COLS, 2);
            var circ = new LaminartCircuit(lat, 1, LaminartGateRuns.kernels(Bin.CENTRE, false), LaminartGateRuns.kernels(Bin.CENTRE, true));
            float[] im = new float[ROWS * COLS];
            for (int c = 1; c < 6; c++) {
                im[2 * COLS + c] = im[3 * COLS + c] = .8f;
            }
            circ.stimulus(im, 0, .02f, 2.5f, 3f);
            for (int s = 0; s < 40; s++) {
                circ.step(.1f);
            }
            int nk = lat.cells(), n = lat.planeCells();
            int[] so = v2 ? circ.v2StateOffsets() : circ.stateOffsets();
            int zAt = v2 ? so[1] : so[3], sAt = v2 ? so[2] : so[4], yAt = v2 ? so[4] : so[6];
            float[] st = v2 ? circ.v2().state() : circ.v1().state(), scr = v2 ? circ.v2().scratch() : circ.v1().scratch();
            var rnd = new Random(5);
            for (int i = 0; i < nk; i++) {
                st[zAt + i] = rnd.nextFloat() * .9f;
                st[sAt + i] = rnd.nextFloat() * .5f;
            }
            circ.solve();
            int[] sc = v2 ? circ.v2ScratchOffsets() : circ.scratchOffsets();
            int hF = v2 ? sc[2] : sc[4], tPlus = v2 ? sc[3] : sc[5];
            float[] z0 = java.util.Arrays.copyOfRange(st, zAt, zAt + nk), y = java.util.Arrays.copyOfRange(st, yAt, yAt + nk);
            double[] want = new double[nk];
            double top = 0;
            for (int i = 0; i < nk; i++) {
                double zi = z0[i];
                top = Math.max(top, zi);
                double e = LaminartCircuit.Options.PRINT.lambda() * Math.max(y[i], 0) + scr[hF + i]
                           + LaminartCircuit.A_EXCIT * circ.input()[2 * n + i];
                double inhibition = scr[tPlus + i]; // K = 2: no competition
                want[i] = LaminartCircuit.DELTA_Z * (-zi + (1 - zi) * e - (zi + LaminartCircuit.Options.PRINT.psi()) * inhibition);
            }
            circ.step(.1f);
            st = v2 ? circ.v2().state() : circ.v1().state();
            int worst = 0;
            for (int i = 0; i < nk; i++) {
                double got = (st[zAt + i] - z0[i]) / .1;
                assertEquals(want[i], got, 1e-5, "dz/dt at cell " + i + (v2 ? " V2" : " V1"));
                if (Math.abs(want[i]) > Math.abs(want[worst])) {
                    worst = i;
                }
            }
            assertTrue(top > .85, "the draw reaches the top of the range: " + top);
            assertTrue(Math.abs(want[worst]) > .01, "the rates are not all small: " + want[worst]);
            System.out.printf("== LAMINART eq 20 K = 2 %s: largest |dz/dt| %.4f, top z %.3f%n", v2 ? "V2" : "V1", Math.abs(want[worst]), top);
        }
    }
}
