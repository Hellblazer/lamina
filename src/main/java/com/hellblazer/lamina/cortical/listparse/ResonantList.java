// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import com.hellblazer.lamina.cortical.kg14.Kg14Description;
import com.hellblazer.lamina.cortical.kg14.Kg14Gates;

import java.util.Objects;

/**
 * STUB (lamina-uii.1.4.1): signatures only, every body throws {@link UnsupportedOperationException}, so that
 * {@code ResonantListTest} compiles and fails on the missing behaviour. lamina-uii.1.4.2 replaces it.
 *
 * <p>RDR-103's closed loop between KG14's chunk field and LIST PARSE's item layers: each step, before KG14's own step, chunk J
 * receives eq 6's bottom-up sum and feedforward off-surround of the gated signal {@code g_X [X]+ Z^X} by operator splitting; with the
 * gates on the chunk's read-back into layer 6 carries z_J; with the H form on the read-back is multiplied by {@code H(Y_i)}. The
 * runs are {@link #store}, {@link #recall}, the scorer {@link #settle} and the probe, whose signature is lamina-uii.1.4.2's. With every option off {@link #recall} is
 * {@link ListRecall#run}.
 *
 * <p>g_X is a constructor parameter with no default: its value is calibrated in Phase 3.
 */
public final class ResonantList {

    /**
     * The three options, each off in {@link #OPEN}.
     *
     * @param loopClosed whether the chunk field reads LIST PARSE's layer 4 (the loop's two terms and Z^X)
     * @param gates      the per-chunk gate option of the field ({@link Kg14Gates#OFF} or on)
     * @param hForm      whether the read-back into layer 6 is multiplied by H(Y_i) (after the recall cue; in store and probe throughout)
     */
    public record Options(boolean loopClosed, Kg14Gates gates, boolean hForm) {
        public static final Options OPEN = new Options(false, Kg14Gates.OFF, false);

        public Options {
            Objects.requireNonNull(gates, "gates");
        }
    }

    /**
     * What a run records when one is passed (null records nothing and allocates nothing in the step loop). All at the state before each
     * step, after the cue and the read-back of that step are written, as {@code ListRecall.FieldTrace} reads it.
     */
    public static final class Trace {
        /** Whether {@link #y} is recorded. */
        public final boolean withY;
        /** {@code [member][step]}: c of the cued chunk ({@link #store}: the committed chunk). */
        public float[][] cued;
        /** {@code [member][step]}: the sum of c over every chunk. */
        public float[][] sum;
        /** {@code [member][step][item]}: layer 6 of the first readout ({@link #store}: of the presentation). Only when {@link #withY}. */
        public float[][][] y;

        public Trace(boolean withY) { this.withY = withY; }
    }

    /**
     * What {@link #settle} reads for one list: the chunk and the field's c at the settled step.
     *
     * @param chunk the largest chunk when it is above KG14's threshold {@code .2} (eq 11), else -1
     * @param c     c of every chunk at {@code step}
     * @param step  the step the reading was taken at, counted from the first onset
     */
    public record Reading(int chunk, float[] c, long step) {}

    private final ListRecall recall;
    private final float gX;
    private final Options options;
    private final float readBackGate;

    /**
     * @param recall  the cue, the motor side and the item layers' constants, as {@link ListRecall} holds them
     * @param gX      the gain that maps LIST PARSE's layer 4 onto KG14's range (Critical Assumption 9); no default
     * @param options the loop, gate and H options
     */
    public ResonantList(ListRecall recall, float gX, Options options) {
        this(recall, gX, options, Float.NaN);
    }

    private ResonantList(ListRecall recall, float gX, Options options, float readBackGate) {
        this.recall = recall;
        this.gX = gX;
        this.options = options;
        this.readBackGate = readBackGate;
    }

    /**
     * Test lever: force the z that multiplies the read-back {@code f1(c_J) z_J M_Ji} to {@code z} for every chunk. The chunk's own gate, and so
     * its self-excitation, is untouched. Only the read-back reads it.
     */
    public ResonantList withReadBackGate(float z) {
        return new ResonantList(recall, gX, options, z);
    }

    /**
     * Cue KG14 chunk {@code chunks[b]} in member b, working memory empty, once per readout (the field runs once per readout with the loop
     * closed), and return per readout the items each member performed, as {@link ListRecall#run}.
     *
     * @param trace the field's trajectory of readout 0, or null
     */
    public int[][][] recall(Kg14Description field, int[] chunks, ListRecall.Readout[] readouts, long seed, Trace trace) {
        throw new UnsupportedOperationException("lamina-uii.1.4.2");
    }

    /**
     * Present {@code list} from rest to LIST PARSE with the options of this run and the rows {@code m} in place ({@code [chunk][item]}), and
     * return the row of chunk {@code chunk}: the gate-weighted time average of Y over {@code window}, as {@link ListStore#learn} sets it.
     */
    public float[] store(Kg14Description field, int chunk, int[] list, float[] m, ListStore.Window window, int stepsPerUnit, Trace trace) {
        throw new UnsupportedOperationException("lamina-uii.1.4.2");
    }

    /**
     * The scorer of the g_X sweep: present each list (one member each) to LIST PARSE with the loop closed and no read-back, and read, per list,
     * the largest chunk above {@code .2} at 10 time units after the presentation ends ({@code L * IOI} units from the first onset).
     */
    public Reading[] settle(Kg14Description field, int[][] lists, int stepsPerUnit) {
        throw new UnsupportedOperationException("lamina-uii.1.4.2");
    }

    /**
     * One split step of the loop's chunk terms on {@code c} ({@code [chunk][batch]}, in place) from LIST PARSE's layer 4 {@code x}
     * ({@code [item][batch]}) and the item gates {@code zx} ({@code [item][batch]}, not changed):
     * {@code c_J += dt/4 [(1 - c_J) R B g_X Σ_{i∈J} [X_i]+ Z^X_i W_iJ - (c_J + F) E L g_X Σ_{k∉J} [X_k]+ Z^X_k]}.
     */
    static void splitLoop(Kg14Description field, float gX, float[] x, float[] zx, float[] c, int batch, float dt) {
        throw new UnsupportedOperationException("lamina-uii.1.4.2");
    }

    /**
     * One Euler step of Z^X ({@code [item][batch]}, in place) from layer 4 {@code x}: {@code dZ/dt = eps (1 - Z) - Z (lambda s + mu s^2)}
     * with {@code s = g_X [X]+}, eq 7's constants.
     */
    static void splitGate(float gX, float[] x, float[] zx, int batch, float dt) {
        throw new UnsupportedOperationException("lamina-uii.1.4.2");
    }
}
