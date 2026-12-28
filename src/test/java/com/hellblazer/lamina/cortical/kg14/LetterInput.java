// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.kernel.Kernels;
import com.hellblazer.lamina.cortical.listparse.ListParseProtocol;
import com.hellblazer.lamina.cortical.listparse.ListParseRankCircuit;
import com.hellblazer.lamina.cortical.listparse.RankParams;
import com.hellblazer.lamina.cortical.match.ListInput;

import java.util.Arrays;

/**
 * KG14's input cells driven by letters. One {@link ListParseRankCircuit} per letter counts that letter's onsets, and cell
 * {@code letter + letters * r} gets the letter's eq 1 pulse times {@code f([p_r]+)}, the item times rank product of lisTELOS eq 12 with the
 * rank cell passed through the Hill signal of SpaN eq A4.
 *
 * <p>The circuit's own {@link ListParseRankCircuit#drive} is not used: it is a short transient of mass .1 for LIST PARSE's store, and KG14's
 * eqs 2 and 3 need an input total of 1 during an item and 0 between items. Engineered, and set on the input alone before any list was
 * learned: the signal's half level, and the counters' clock, which runs so that a KG14 pulse (.75) lasts the one unit the counters were set
 * for. The gap is then one unit where LIST PARSE has four.
 */
final class LetterInput implements ListInput {

    static final float HALF = 0.1f; // engineering: a rank cell is above .6 at its item's onset and at or below 0 when it is not its turn
    static final int SUBSTEPS = 4; // engineering: the counters step at 1/768 of their unit at the study's dt of 1/256

    private static final float HALF_N = HALF * HALF * HALF * HALF;

    private final int letters, occurrences;
    private final ListParseRankCircuit[] counters;
    private final float[] pulse;

    LetterInput(int letters, int occurrences) {
        this.letters = letters;
        this.occurrences = occurrences;
        this.pulse = new float[letters];
        this.counters = new ListParseRankCircuit[letters];
        Arrays.setAll(counters, q -> new ListParseRankCircuit(1, occurrences, 1, RankParams.engineered()));
    }

    @Override
    public void reset() {
        for (var c : counters) {
            c.reset();
        }
    }

    @Override
    public void write(int[] list, long step, double dt, float[] input) {
        Kg14Protocol.write(list, step, dt, pulse, letters, 0, 1);
        float h = (float) (dt * ListParseProtocol.DURATION / Kg14Params.ALPHA / SUBSTEPS);
        for (int q = 0; q < letters; q++) {
            for (int r = 0; r < occurrences; r++) {
                input[q + letters * r] = pulse[q] * signal(Kernels.rectified(counters[q].p(r, 0), 0f, 0f));
            }
            counters[q].input()[0] = ListParseProtocol.AMPLITUDE * pulse[q];
            for (int s = 0; s < SUBSTEPS; s++) {
                counters[q].step(h);
            }
        }
    }

    private static float signal(float p) {
        float a = p * p * p * p;
        return a / (HALF_N + a);
    }
}
