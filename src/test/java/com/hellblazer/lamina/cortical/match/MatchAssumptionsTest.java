// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.match;

import com.hellblazer.lamina.cortical.kg14.Kg14Description;
import com.hellblazer.lamina.cortical.kg14.Kg14Params;
import com.hellblazer.lamina.cortical.kg14.Kg14Selection;
import com.hellblazer.lamina.cortical.pathway.Precision;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * lamina-0la F4: the four assumptions of the match package, checked at construction or configuration.
 */
class MatchAssumptionsTest {

    /** The step of the match tests and of the KG14 harnesses that run a search. */
    static final double DT = 1.0 / 256;

    static final Kg14Description FIELD = IdentityTagsTest.START;

    static MatchParams params(float lambda, float iota, MatchKind kind) {
        return new MatchParams(1f, 1f, 1f / 32, 100f, lambda, iota, .1f, .005f, kind);
    }

    static SearchLearner learner(MatchParams p, WmEligibility wm) {
        boolean teacher = p.kind() == MatchKind.IDENTITY;
        return new SearchLearner(FIELD, Precision.COMPENSATED, DT, 1f, Kg14Selection.PRINTED, p, 60, null, teacher, null, wm);
    }

    /**
     * {@link MatchReset#step} takes dt, so the guard sits in {@link SearchLearner}, where dt and iota meet; a caller that steps a
     * {@link MatchReset} itself is not checked, and the constants the tests step it with are asserted here.
     */
    @Test
    void stepTimesIotaStaysBelowOne() {
        assertTrue(DT * MatchParams.kg14(1f).iota() < 1);
        assertTrue(MatchResetTest.DT * MatchParams.kg14(1f).iota() < 1);
        var e = assertThrows(IllegalArgumentException.class, () -> learner(params(0f, 256f, MatchKind.OVERLAP), null));
        assertEquals("dt " + DT + " times iota 256.0 must be below 1", e.getMessage());
        learner(MatchParams.kg14(1f), null);
    }

    @Test
    void aStartShutGateNeedsNoRelease() {
        var leaky = params(.5f, 64f, MatchKind.IDENTITY);
        var keyed = new IdentityTags(2, new int[] {0, 1});
        assertThrows(IllegalArgumentException.class, () -> new MatchReset(IdentityTagsTest.rows(), leaky, null, keyed));
        assertThrows(IllegalArgumentException.class, () -> learner(leaky, new WmEligibility(FIELD)));
        new MatchReset(IdentityTagsTest.rows(), MatchParams.kg14(1f, MatchKind.IDENTITY), null, keyed);
        learner(MatchParams.kg14(1f, MatchKind.IDENTITY), new WmEligibility(FIELD));
        // with nothing started shut, release is allowed
        new MatchReset(IdentityTagsTest.rows(), leaky, null, new IdentityTags(2));
        learner(leaky, null);
    }

    @Test
    void identityMatchTakesVigilanceOne() {
        assertThrows(IllegalArgumentException.class, () -> MatchParams.kg14(.5f, MatchKind.IDENTITY));
        assertThrows(IllegalArgumentException.class, () -> MatchParams.kg14(.5f).withKind(MatchKind.IDENTITY));
        var identity = MatchParams.kg14(1f, MatchKind.IDENTITY);
        assertThrows(IllegalArgumentException.class, () -> identity.withVigilance(.5f));
        assertEquals(.5f, MatchParams.kg14(.5f, MatchKind.SHAPE).vigilance(), 0f);
    }

    @Test
    void aKeyedIdentityIsBelowTheChunkCount() {
        var keyed = new IdentityTags(4, new int[] {0, 1, 0, 1});
        keyed.present(3);
        var e = assertThrows(IllegalArgumentException.class, () -> keyed.present(4));
        assertEquals("identity 4 with a key of 4 chunks", e.getMessage());
        assertEquals(3, keyed.presented(), "a refused identity changes nothing");
        keyed.release();
        new IdentityTags(4).present(7); // with no key an identity is only compared with tags
    }
}
