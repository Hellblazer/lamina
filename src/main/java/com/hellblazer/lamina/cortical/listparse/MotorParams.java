// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

/**
 * The constants of LIST PARSE's motor working memory, trajectory generator and motor volition (Grossberg &amp; Pearson
 * 2008, Appendix A.6-A.9, eqs 9-21; equation numbers are the TR-08-002 manuscript's), and the five values a study may
 * vary, as data (RDR-100: a reading is recorded, never fitted to a figure).
 *
 * <p>Constants that every study holds at the printed value are fields of this class, named for their equation. Four
 * of the five record fields are engineered departures from print, each with the printed value it replaces and the
 * reason (docs/list-parse/performance/README.md has the measurements); the fifth, {@code iorGain}, is printed and
 * varies only to knock it out. {@link #printed()} is the printed circuit, {@link #engineered()} the three departures
 * that stop perseveration, and {@link #working()} adds the engineered rate-estimator decay.
 *
 * @param rateDecay     eqs 19 and 20 decay of the rate estimators A and B. Printed .1 ({@link #PRINTED_RATE_DECAY}).
 *                      Engineered 1 ({@link #ENGINEERED_RATE_DECAY}), a pace knob fitted together with the competition floor:
 *                      the printed .1 gives Figure 15 intervals of 6.7 to 9.4 units against the figure's 4.1 to 4.4 and omits the
 *                      seventh item of a noise-free list of seven, which P1 needs, so a departure is required; which one is a
 *                      fit to Figure 15. Floor .5 (printed) with lambda .5 fits as well as floor .4 with lambda 1 (all five
 *                      intervals within .5 at both); lambda 1 was chosen with the floor, and it costs accuracy at L = 6
 *                      (lambda .1 gives 359 of 600 exact against 407 at 1, on the same lists).
 * @param gateExponent  Hill exponent of f4 (eq 11). Printed 2. At 2 the gate 1 - f4(G) is still 4e-4 at G = 1, and that
 *                      leak, through eq 9's self-excitation f3 (which regenerates any plan cell above about 8e-8),
 *                      reloads the plan field from the cognitive working memory after the list has been performed.
 *                      A higher exponent keeps f4's half point (.02) and closes the gate: engineered (8). At most
 *                      {@link #MAX_GATE_EXPONENT}: beyond it the half point's power underflows a float.
 * @param iorGain       eq 9's inhibition-of-return gain on {@code [S_i - .5]+}. Printed 100. 0 removes the printed
 *                      inhibition of return (a knockout for the no-perseveration measure).
 * @param iorTraceGain  engineered, printed 0: extra inhibition {@code iorTraceGain [T_i]+} on the plan cell F_i. T_i
 *                      (eq 15) is the target trace the selection leaves, decaying at rate .5, so this carries
 *                      inhibition of return past the moment S_i falls under .5, which the printed form does not
 *                      (a briefly selected item keeps a residual plan activity that regrows). The term is structurally
 *                      required (at 0 none of 600 lists of any length 2 to 7 is performed in order, every one over-length) and its
 *                      value is arbitrary within 10 to 20 (identical lists at every L); at 40 it costs 1.6 points at L = 6 and 16 at L = 7
 *                      (600 lists each, noise .015). 20 is not a fit.
 * @param competitionFloor the activity above which a selection cell inhibits the others in eq 14: the off-surround
 *                      is {@code 20 sum_k [S_k - competitionFloor]+}. Printed .5, the selection threshold. A lower floor
 *                      is engineered (.4; at 0 nothing is selected): the winner then inhibits the others until its S falls
 *                      to .4, not .5, which paces the performance. It is one of two pace knobs, with {@code rateDecay},
 *                      fitted jointly to Figure 15 (floor .5 with lambda .5 fits as well), and it is kept at .4 because the
 *                      floor holds P3 where .5 does not (floor .5 gives over-length performances, 3, 6 and 15 of 2000 lists at
 *                      L = 5, 6 and 7, floor .4 none) and gives 3.1, 5.4 and 5.8 points more exact order at L = 5, 6 and 7 (.896, .711,
 *                      .403 against .865, .657, .345 with floor .5 and lambda .5; 2000 lists, noise .015, seed 20261212). It is not what stops a near tie being performed twice:
 *                      that was the old selection readout counting a loser's blip of S past .5 (lamina-0la), which
 *                      {@link #PERFORMANCE_LEVEL} no longer does.
 */
public record MotorParams(float rateDecay, int gateExponent, float iorGain, float iorTraceGain, float competitionFloor) {

    public static final float PRINTED_RATE_DECAY = 0.1f; // engineering: printed value, eqs 19, 20 (A.9; page not in the indexed text)
    public static final float ENGINEERED_RATE_DECAY = 1f; // engineering: pace knob fitted to Figure 15 jointly with the competition floor (floor .4 with lambda 1: intervals within .42 of the figure's)
    public static final int PRINTED_GATE_EXPONENT = 2; // engineering: printed value, eq 11 (A.6; page not in the indexed text)
    public static final float PRINTED_IOR_GAIN = 100f; // engineering: printed value, eq 9 (A.6; page not in the indexed text)
    /** Engineered departure: the exponent of f4 that closes the gate. */
    /** Largest gate exponent: {@code F4_HALF^n} underflows a float shortly after. */
    public static final int MAX_GATE_EXPONENT = 16; // engineering: float range of F4_HALF^n
    public static final int ENGINEERED_GATE_EXPONENT = 8; // engineering: closes the gate at G = 1
    /** Engineered departure: the trace gain of the extended inhibition of return. */
    public static final float ENGINEERED_IOR_TRACE = 20f; // engineering: structurally required; 10 to 20 give the same lists, 40 loses accuracy at L = 6 and 7
    /** Engineered departure: the floor of the lateral inhibition in eq 14, .4 in place of the selection threshold .5. */
    public static final float ENGINEERED_COMPETITION_FLOOR = 0.4f; // engineering: pace knob fitted to Figure 15 with lambda, kept for P3 and 3 to 6 points of exact order at L = 5 to 7

    // eq 9 (A.6): 2 dF/dt = -.1F + (1-F)[...] - F[...]
    public static final float F_DECAY = 0.1f; // engineering: printed value, eq 9 (A.6; page not in the indexed text)
    public static final float F_TIME_SCALE = 2f; // engineering: printed value, eq 9 (A.6; page not in the indexed text)
    // eq 10: f3(Z) = Z^1.2 / (.8^1.2 + Z^1.2)
    public static final float F3_EXPONENT = 1.2f; // engineering: printed value, eq 10 (A.6; page not in the indexed text)
    public static final float F3_HALF = 0.8f; // engineering: printed value, eq 10 (A.6; page not in the indexed text)
    // eq 11: f4(Z) = Z^2 / (.02^2 + Z^2)
    public static final float F4_HALF = 0.02f; // engineering: printed value, eq 11 (A.6; page not in the indexed text)
    // eq 12: f5(Z) = [Z - .165]+
    public static final float F5_THRESHOLD = 0.165f; // engineering: printed value, eq 12 (A.6; page not in the indexed text)
    // eq 13: dQ/dt = F - Q
    // eq 14: dS/dt = -.1S + (1-S)([R]+ F + [S-.5]+) - 20 S sum_{k != i}[S_k-.5]+
    public static final float S_DECAY = 0.1f; // engineering: printed value, eq 14 (A.6; page not in the indexed text)
    public static final float S_THRESHOLD = 0.5f; // engineering: printed value, the selection threshold of eq 14 (A.6; page not in the indexed text)
    /**
     * The level of the target trace T_i (eq 15) at which the performance log counts item i as performed: half the peak T
     * reaches for an item alone in its list (.90 under {@link #working()}, measured by
     * {@code ListParsePerformanceCircuitTest.thePerformanceLevelIsHalfTheTargetTraceOfAnUncontestedItem}), the half-point
     * convention of f3, f4 and the rank sigmoid. The print gives no threshold for a performance: a selection is S past .5
     * and the movement is P_i integrating {@code [D_i]+ G} toward T_i. A tie loser's selection activity can touch .5 for a
     * few hundredths of a unit with T below .05 and moves nothing; a performed item's T peaks at .45 or more (all but 2 of 2100 episodes at floor .4 are above .5).
     */
    public static final float PERFORMANCE_LEVEL = 0.45f; // engineering: half the uncontested item's T peak (.90); not in the print
    public static final float S_INHIBITION = 20f; // engineering: printed value, eq 14 (A.6; page not in the indexed text)
    // eq 15: dT/dt = -.5T + (1-T) 100 [S-.5]+
    public static final float T_DECAY = 0.5f; // engineering: printed value, eq 15 (A.6; page not in the indexed text)
    public static final float T_DRIVE = 100f; // engineering: printed value, eq 15 (A.6; page not in the indexed text)
    // eqs 16, 17: dD/dt = -D + [T]+ - P ; dP/dt = [D]+ G
    // eq 18: dG/dt = -G + V_m
    // eqs 19, 20: dA/dt = phi[-lambda A + G sum[D]+], dB/dt = theta[-lambda B + G sum[D]+]; phi = 3, theta = 1
    public static final float PHI = 3f; // engineering: printed value, eq 19 (A.9; page not in the indexed text)
    public static final float THETA = 1f; // engineering: printed value, theta = 1 of eq 20 (A.9; the print gives phi = 3, theta = 1 for all tasks, page not in the indexed text)
    // eq 21: dR/dt = -R + V_m + 10 (B - A)
    public static final float REHEARSAL_GAIN = 10f; // engineering: printed value, eq 21 (A.9; page not in the indexed text)

    public MotorParams {
        if (rateDecay <= 0f || gateExponent < 1 || gateExponent > MAX_GATE_EXPONENT || iorGain < 0f || iorTraceGain < 0f || competitionFloor < 0f
            || competitionFloor > S_THRESHOLD) {
            throw new IllegalArgumentException("rateDecay " + rateDecay + ", gateExponent " + gateExponent + ", iorGain "
                                               + iorGain + ", iorTraceGain " + iorTraceGain + ", competitionFloor " + competitionFloor);
        }
    }

    /** Every printed value. */
    public static MotorParams printed() {
        return new MotorParams(PRINTED_RATE_DECAY, PRINTED_GATE_EXPONENT, PRINTED_IOR_GAIN, 0f, S_THRESHOLD);
    }

    /** The printed values with the three departures that stop the perseveration the printed form shows. */
    public static MotorParams engineered() {
        return new MotorParams(PRINTED_RATE_DECAY, ENGINEERED_GATE_EXPONENT, PRINTED_IOR_GAIN, ENGINEERED_IOR_TRACE, ENGINEERED_COMPETITION_FLOOR);
    }

    /** {@link #engineered()} with the engineered rate-estimator decay {@link #ENGINEERED_RATE_DECAY}. */
    public static MotorParams working() {
        return engineered().withRateDecay(ENGINEERED_RATE_DECAY);
    }

    public MotorParams withRateDecay(float v) { return new MotorParams(v, gateExponent, iorGain, iorTraceGain, competitionFloor); }

    public MotorParams withGateExponent(int v) { return new MotorParams(rateDecay, v, iorGain, iorTraceGain, competitionFloor); }

    public MotorParams withIorGain(float v) { return new MotorParams(rateDecay, gateExponent, v, iorTraceGain, competitionFloor); }

    public MotorParams withIorTraceGain(float v) { return new MotorParams(rateDecay, gateExponent, iorGain, v, competitionFloor); }

    public MotorParams withCompetitionFloor(float v) { return new MotorParams(rateDecay, gateExponent, iorGain, iorTraceGain, v); }

    /** {@code h2} of f4's Hill signal: {@code .02^gateExponent}, the same float product the legacy gate uses at 2. */
    public float f4H2() {
        float h = 1f;
        for (int k = 0; k < gateExponent; k++) {
            h *= F4_HALF;
        }
        return h;
    }

    /**
     * The cognitive-to-motor gate {@code 1 - f4(g)} of eq 9 for a GO signal g: 1 open, 0 closed. The one place the
     * gate is computed; {@code f4H2} is {@link #f4H2()} of the same exponent.
     */
    public static float gate(float g, int exponent, float f4H2) {
        return 1f - com.hellblazer.lamina.cortical.kernel.Kernels.hill(Math.max(g, 0f), exponent, f4H2);
    }
}
