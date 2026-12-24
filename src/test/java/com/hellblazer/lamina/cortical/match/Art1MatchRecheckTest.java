// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.match;

import com.hellblazer.lamina.cortical.pathway.SparseRows;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link MatchReset} rechecked against three printed properties of ART 1 (Carpenter and Grossberg 1987), as recorded in
 * docs/research/corpus/notes/1.89.21.md. Pages are given as PDF page, then printed page.
 *
 * <p>Set-up: {@link MatchKind#OVERLAP}, no commitment, one chunk, binary input and template with equal values. The port normalizes
 * both to total 1 and reads the template with gain {@code H = c^2 / (c^2 + theta^2)}, theta = .1. The winner is held at full
 * activity, {@code c = 1}, so that {@code H = 1 / 1.01}. A weak winner does not show the print: at {@code c = .2}, {@code H = .8}
 * and the 8 of 11 case reads {@code m = 1}.
 */
class Art1MatchRecheckTest {

    static final float DT = 1f / 256;
    /** The winner's activity: full, so the top-down gain is near 1. */
    static final float FULL = 1f;
    /** H at c = 1 and theta = .1. */
    static final double GAIN = 1.0 / 1.01;
    /** Float accumulation of at most 17 match terms. */
    static final double ROUNDING = 1e-6;
    /** The printed vigilance of the context-and-noise simulation. */
    static final float PRINTED_RHO = 0.8f;

    static final Path RECORD = Path.of("target", "art1-match-recheck.txt");

    /** One chunk whose template holds the first {@code size} of {@code items} items, all taps equal. */
    static SparseRows template(int size, int items) {
        int[] column = new int[size];
        float[] value = new float[size];
        for (int i = 0; i < size; i++) {
            column[i] = i;
            value[i] = 1f;
        }
        return new SparseRows(1, items, new int[] {0, size}, column, value);
    }

    /** The binary input holding the first {@code size} of {@code items} items. */
    static float[] input(int size, int items) {
        float[] x = new float[items];
        Arrays.fill(x, 0, size, 1f);
        return x;
    }

    static float match(int inputSize, int templateSize, int items) {
        MatchReset r = new MatchReset(template(templateSize, items), MatchParams.kg14(PRINTED_RHO));
        return r.matchOf(input(inputSize, items), 0, inputSize, new float[] {FULL}, 0);
    }

    /**
     * The printed bracket, eq (147), with the D ratio of eq (146), PDF p. 54 (printed p. 107):
     * {@code 8/11 < rho < 14/17} at {@code rho = .8}, so B resets its node and D does not. The reset rule is eqs (4) and (5),
     * PDF p. 16 (printed p. 69).
     *
     * <p>The note gives the overlaps and input sizes but not the template sizes. Each template here is a subset of its input,
     * so the template size is the overlap.
     */
    @Test
    void printedBracketResetsEightOfElevenAndNotFourteenOfSeventeen() {
        MatchReset b = new MatchReset(template(8, 11), MatchParams.kg14(PRINTED_RHO));
        float[] xb = input(11, 11), cb = {FULL};
        b.step(xb, 0, cb, 0, DT);
        assertTrue(b.match() < PRINTED_RHO, "8 of 11 is below vigilance: m = " + b.match());
        assertTrue(b.drive() > 0f, "8 of 11 drives the orienting node: m = " + b.match());
        assertTrue(b.arousal() > 0f, "8 of 11 excites the orienting node: a = " + b.arousal());
        b.step(xb, 0, cb, 0, DT);
        assertTrue(b.gate(0) > 0f, "the arousal charges the winner's reset gate: " + b.gate(0));

        MatchReset d = new MatchReset(template(14, 17), MatchParams.kg14(PRINTED_RHO));
        float[] xd = input(17, 17), cd = {FULL};
        for (int k = 0; k < 256; k++) {
            d.step(xd, 0, cd, 0, DT);
            assertEquals(0f, d.drive(), 0f, "14 of 17 does not drive the orienting node: m = " + d.match());
        }
        assertEquals(0f, d.arousal(), 0f, "14 of 17 leaves the node at rest");
        assertEquals(0f, d.gate(0), 0f, "14 of 17 leaves the gate open");
    }

    /**
     * Subset template: eq (47), {@code X = I ^ V(J)} (PDF p. 29, printed p. 82), gives {@code |X| / |I| = |V| / |I|}
     * (PDF p. 46, printed p. 99, cited (112)), and eqs (4) and (5) (PDF p. 16, printed p. 69) reset when {@code rho} exceeds it.
     * Six template items inside ten input items.
     *
     * <p>The port passes {@code 1 - H} of each input item outside the template, so it reads high by {@code 4 (1 - H) = .0396};
     * that residual is the tolerance on the printed ratio. The two vigilances lie outside it.
     */
    @Test
    void subsetTemplateMatchesItsShareOfTheInput() {
        int in = 10, held = 6;
        double printed = (double) held / in;
        double leak = (in - held) * (1 - GAIN); // the gain residual on the uncovered items
        float m = match(in, held, in);
        assertEquals(printed, m, leak + ROUNDING, "|V| / |I|");
        assertEquals(printed + leak, m, ROUNDING, "the excess is the gain residual and nothing else");

        MatchReset below = new MatchReset(template(held, in), MatchParams.kg14(0.5f));
        below.step(input(in, in), 0, new float[] {FULL}, 0, DT);
        assertEquals(0f, below.drive(), 0f, "rho = .5 is under the match " + m);

        MatchReset above = new MatchReset(template(held, in), MatchParams.kg14(0.7f));
        above.step(input(in, in), 0, new float[] {FULL}, 0, DT);
        assertTrue(above.drive() > 0f, "rho = .7 is over the match " + m);
    }

    /**
     * Superset template, a departure. In the print {@code I} inside {@code V(J)} gives {@code X = I} by eq (47) (PDF p. 29,
     * printed p. 82), so {@code |X| / |I| = 1}, and there is no reset when {@code |X| = |I|} at any {@code rho <= 1}: eq (6),
     * PDF p. 17 (printed p. 70), and the activation condition for a superset node, PDF p. 50 (printed p. 103).
     *
     * <p>The port does not give 1. It normalizes the template to total 1, so each input item meets {@code H / |V| + 1 - H} and
     * {@code m = |I| (H / |V| + 1 - H)}, which tends to {@code |I| / |V|} as {@code H} tends to 1. At full activity it exceeds
     * {@code |I| / |V|} by {@code |I| (1 - H) (1 - 1/|V|)}, inside the tolerance {@code |I| (1 - H)}. Four input items inside
     * eight template items; the value is written to target/art1-match-recheck.txt.
     */
    @Test
    void supersetTemplateScoresBelowOneADepartureFromEq47() throws IOException {
        int in = 4, held = 8;
        double predicted = (double) in / held;
        double leak = in * (1 - GAIN); // the gain residual on the input items
        float m = match(in, held, held);
        Files.createDirectories(RECORD.getParent());
        Files.writeString(RECORD, "superset template, |I| = " + in + ", |V| = " + held + ", c = " + FULL + ": port m = " + m
                                  + ", |I|/|V| = " + predicted + ", ART 1 = 1\n");
        assertEquals(predicted, m, leak, "the port's value is |I| / |V| up to the gain residual: " + m);
        assertEquals(in * (GAIN / held + 1 - GAIN), m, ROUNDING, "the port's value at H = 1 / 1.01: " + m);

        MatchReset r = new MatchReset(template(held, held), MatchParams.kg14(0.9f));
        r.step(input(in, held), 0, new float[] {FULL}, 0, DT);
        assertTrue(r.drive() > 0f, "the port resets a superset template, which the print never does: m = " + r.match());
    }
}
