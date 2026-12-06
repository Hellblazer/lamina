// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import static com.hellblazer.lamina.dynamics.ListParseSelectivityTest.*;

/**
 * RDR-094 research probe: does replacing Eq (5)'s bottom-up coefficient {@code 20/(10+|J|)} with
 * {@code g/|J|} (conserved synaptic sites, the cARTWORD normalization) remove superset stealing at uniform
 * W = .001? Same protocol as {@link ListParseSelectivityTest} (b .7, dt 5e-5, read at 5N and 5 later).
 *
 * <p>Prediction, recorded before the run: under {@code g/|J|} a list's own chunk receives the full
 * normalized input while a superset receives {@code N/|K|} of it, so set-correct at N <= n-2 rises above 0;
 * order-correct stays at chance (the normalization does not read order). Falsified by set-correct staying 0
 * at N <= n-2 in either gain arm, or by the self-rate check failing at dt 5e-5 (then the arm is not read).
 *
 * <p>Arms: {@code g = 20/11} (a singleton's published drive) and {@code g = 80/14} (a 4-chunk's published
 * drive), plus the published coefficient on P5 (the 205-chunk field, never run at uniform W).
 * Characterization only: it prints and asserts nothing about the outcome. Run with
 * {@code -Dselectivity.norm=true}.
 *
 * <p>Tests moved to {@link ListParseSubject}: 0; legacy-only: 1. The split is decided in code by
 * {@link ListParseSplitTest} (RDR-094 Step 2).
 *
 * @author Hal Hildebrand
 */
@Tag("slow")
@EnabledIfSystemProperty(named = "selectivity.norm", matches = "true")
class ListParseNormalizationProbeTest {

    static ListParseMaskingField.Params perSize(float gain) {
        var p = ListParseMaskingField.Params.published();
        return new ListParseMaskingField.Params(p.decay(), gain, 0f, p.selfExcitation(), p.inhibitionGain(),
                                                p.f1Half(), p.f2Half(), p.a1(), p.d1(), p.h1(), p.a2(), p.wInit(),
                                                p.mInit(), p.rectifyF1(), p.rectifyF2(), p.selfInhibition(),
                                                p.surroundAllItems(), p.learning(), p.inputFromLayer6());
    }

    @ParameterizedTest(name = "{0} g={1}")
    @CsvSource({"S4, 1.8181818", "S4, 5.7142857", "S5, 1.8181818", "S5, 5.7142857",
                "P4, 1.8181818", "P4, 5.7142857", "P5, 1.8181818", "P5, 5.7142857", "P5, -1"})
    @DisplayName("g/|J| normalization at uniform W")
    void normalization(String field, float gain) {
        int n = field.charAt(1) - '0';
        boolean ordered = field.charAt(0) == 'P';
        var chunks = ordered ? sequences(n, 1, 4) : subsets(n);
        var e = gain < 0 ? new Experiment(field + "-published", n, chunks, null)   // control: 20/(10+|J|)
                         : new Experiment(field + "-g/|J| g=" + gain, n, chunks, null).withParams(perSize(gain));
        e.run(4);
        score(e, 4, ordered, false);
    }
}
