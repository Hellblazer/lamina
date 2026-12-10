// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

/**
 * The constants of the item-order-rank front end (lamina-gq5): a transient-count preprocessor (Grossberg &amp; Repin
 * 2003, SpaN, Appendix A.1, eqs A1-A3), a spatial number map (A.2, eqs A4 and A6), and the rank-by-item product that
 * instates a cue into working memory (Silver et al. 2011, eq 12's term {@code 2 mu W_i P_r f5(P_i)}).
 *
 * <p>The print gives the forms and not the values: SpaN's text lists the symbols (A, B, C, D, E, F, G, n, T_i, beta_i) and
 * its figures show their effects, and lisTELOS updates its counting cells {@code P_r} "algorithmically" with no equation.
 * Every value below is therefore engineered, set by a double-precision prototype of one noise-free list of five (distinct
 * and repeated items, items every five units, pulses .1 for one unit) and recorded as such. The departures from print:
 * <ul>
 *   <li>No tonic input ({@code alpha = 0}): then {@code x(0) z(0) = 0} and the printed threshold {@code Y = x(0) z(0)} of
 *       eq A3 is 0.</li>
 *   <li>Eq A3 is the continuous-time reading of the printed sum over discrete time: {@code dy/dt = sum_i [x_i z_i - Y]+}.
 *       The transient detector of eqs A1 and A2 is one per item cell, so a repeated item restarts its own detector, and
 *       the counter integrates the sum over items (SpaN's text: serial attention gives each object a transient, an
 *       accumulator adds them).</li>
 *   <li>Eq A5 (normalisation of the sigmoid signals) is omitted, and the Gaussian kernels of eq A6 are replaced by
 *       one-cell kernels: node r is excited by its own sigmoid and inhibited by the sigmoid of node r + 1. The thresholds
 *       {@code T_r} rise linearly as printed; the slopes {@code beta_r} are constant (the print has them hyperbolic).</li>
 *   <li>Counting cells: those of lisTELOS are binary ({@code P_r} in Table 1); here a rank cell is the analog map
 *       activity {@code p_r}, and the item transient is {@code [x_i z_i - Y]+}, not the 7a cell {@code P_i^Y} of eqs 5 to 8.</li>
 *   <li>At reset the map is at its equilibrium for a count of zero, so rank 1 is the active cell before the first item.</li>
 * </ul>
 *
 * @param onsetDecay    A of eq A1, decay of the item activity x
 * @param onsetGain     gain from the item input I to x (the item pulses are .1; a pulse of 1 gives the transient a clean peak)
 * @param recovery      B of eq A2, recovery rate of the transmitter z toward 1
 * @param depletion     C of eq A2, mass-action depletion of z by {@code [x]+}
 * @param countStep     the increment of y one onset leaves (measured, see {@code ListParseRankCircuitTest})
 * @param thresholdLead how far below its count node r's threshold {@code T_r} sits, as a fraction of {@code countStep}
 * @param sigmoidN      n of eq A4
 * @param sigmoidHalf   beta of eq A4, as a fraction of {@code countStep}
 * @param mapDecay      D of eq A6
 * @param mapOnCenter   F of eq A6, one-cell on-center
 * @param mapOffSurround G of eq A6, one-cell off-surround
 * @param mapFloor      E of eq A6
 * @param driveGain     gain of the product {@code [x_i z_i - Y]+ p_r} into the working-memory input cell (i, r)
 */
public record RankParams(float onsetDecay, float onsetGain, float recovery, float depletion, float countStep,
                         float thresholdLead, int sigmoidN, float sigmoidHalf, float mapDecay, float mapOnCenter,
                         float mapOffSurround, float mapFloor, float driveGain) {

    public static final float ONSET_DECAY = 20f; // engineering: A of SpaN eq A1, transient lasts about .1 unit
    public static final float ONSET_GAIN = 10f; // engineering: item pulses of .1 reach x as 1
    public static final float RECOVERY = 1f; // engineering: B of SpaN eq A2, z recovers over a few units
    public static final float DEPLETION = 100f; // engineering: C of SpaN eq A2, z depleted within a tenth of a unit
    public static final float COUNT_STEP = 0.01535f; // engineering: y after one onset, measured at dt 1/500
    public static final float THRESHOLD_LEAD = 0.1f; // engineering: T_r sits a tenth of a step below its count
    public static final int SIGMOID_N = 4; // engineering: n of SpaN eq A4
    public static final float SIGMOID_HALF = 0.05f; // engineering: beta of SpaN eq A4
    public static final float MAP_DECAY = 0.05f; // engineering: D of SpaN eq A6, slow so a rank cell holds between items
    public static final float MAP_ON_CENTER = 1f;
    public static final float MAP_OFF_SURROUND = 100f; // engineering: G of SpaN eq A6, the next node quenches a rank cell
    public static final float MAP_FLOOR = 0f;
    public static final float DRIVE_GAIN = 7.4f; // engineering: the transient carries a mass of .0135 into its cell, the plain pulse .1

    /** The engineered constants. */
    public static RankParams engineered() {
        return new RankParams(ONSET_DECAY, ONSET_GAIN, RECOVERY, DEPLETION, COUNT_STEP, THRESHOLD_LEAD, SIGMOID_N,
                              SIGMOID_HALF, MAP_DECAY, MAP_ON_CENTER, MAP_OFF_SURROUND, MAP_FLOOR, DRIVE_GAIN);
    }

    public RankParams withDepletion(float v) {
        return new RankParams(onsetDecay, onsetGain, recovery, v, countStep, thresholdLead, sigmoidN, sigmoidHalf,
                              mapDecay, mapOnCenter, mapOffSurround, mapFloor, driveGain);
    }

    public RankParams withMapOffSurround(float v) {
        return new RankParams(onsetDecay, onsetGain, recovery, depletion, countStep, thresholdLead, sigmoidN,
                              sigmoidHalf, mapDecay, mapOnCenter, v, mapFloor, driveGain);
    }

    public RankParams withMapFloor(float v) {
        return new RankParams(onsetDecay, onsetGain, recovery, depletion, countStep, thresholdLead, sigmoidN,
                              sigmoidHalf, mapDecay, mapOnCenter, mapOffSurround, v, driveGain);
    }

    public RankParams withDriveGain(float v) {
        return new RankParams(onsetDecay, onsetGain, recovery, depletion, countStep, thresholdLead, sigmoidN,
                              sigmoidHalf, mapDecay, mapOnCenter, mapOffSurround, mapFloor, v);
    }

    /** {@code beta^n} of eq A4's Hill signal, with beta in activity units. */
    public float sigmoidH2() {
        float beta = sigmoidHalf * countStep;
        float h2 = 1f;
        for (int k = 0; k < sigmoidN; k++) {
            h2 *= beta;
        }
        return h2;
    }

    /** The threshold {@code T_r} of node r (zero-based): {@code r} counts below it, less the lead. */
    public float threshold(int r) {
        return r * countStep - thresholdLead * countStep;
    }
}
