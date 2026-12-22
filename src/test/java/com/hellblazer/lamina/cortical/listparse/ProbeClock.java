// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import com.hellblazer.lamina.cortical.kg14.Kg14Description;

import java.lang.reflect.Field;
import java.util.Arrays;

/**
 * A test-side copy of {@link ResonantList#probePerformed} up to its second reading, with two study levers the production probe does not have: the items' onset
 * interval in time units (a float, the production probe's is {@link ListParseProtocol#IOI}) and a read-back closed for an opening part of the run. Used by the
 * KG14-clock arm of the resonance investigation (docs/list-resonance/inv2), not by any gate. With the interval at {@link ListParseProtocol#IOI} and the read-back
 * open it must reproduce the production probe step for step; ResonantListHandover checks that before it reads anything.
 */
public final class ProbeClock {
    /** How long the read-back is closed: never, while the prefix's items are presented, or until the final item's onset. */
    public enum ReadBack { OPEN, CLOSED_PREFIX, CLOSED_TO_ONSET }

    private ProbeClock() {}

    /** The step of the final item's onset for a prefix of {@code len} items at interval {@code ioi} and the delay. */
    public static long onset(int len, float ioi, double delay, int spu) {
        return Math.round((double) len * ioi * spu) + Math.round(delay * spu);
    }

    /** The step the prefix's last item ends: the last item's onset plus its pulse. */
    public static long prefixEnd(int len, float ioi, int spu) {
        return Math.round((double) (len - 1) * ioi * spu) + (long) ListParseProtocol.DURATION * spu;
    }

    /** Runs the probe until {@code trace} ends it (it throws at its horizon); returns normally only if the run reaches the readout {@code settleUnits} after onset. */
    public static void run(ResonantList rl, Kg14Description field, float[] m, int[] prefix, int finalItem, double delay, int spu, float ioi, ReadBack rb, int settleUnits,
                           ResonantList.StepTrace trace) {
        ListRecall recall = get(rl, "recall", ListRecall.class);
        ResonantList.Options options = get(rl, "options", ResonantList.Options.class);
        float readBackThreshold = get(rl, "readBackThreshold", Float.class);
        int n = field.items(), nc = field.chunkCount();
        if (m.length != nc * n) throw new IllegalArgumentException(m.length + " weights, not " + nc * n);
        var pc = new ListParsePerformanceCircuit(ListParseDescription.of(n, new int[][] {allItems(n)}, recall.params().withTopDown(false)), recall.motor(), 1, 40); // engineering: CAPACITY of ResonantList
        pc.reset();
        var e = rl.new Engine(field, 1);
        float[] zx = get(e, "zx", float[].class);
        long[] on = new long[prefix.length];
        for (int q = 0; q < on.length; q++) on[q] = Math.round((double) q * ioi * spu);
        long onset = onset(prefix.length, ioi, delay, spu), readout = onset + (long) settleUnits * spu;
        long pulse = (long) ListParseProtocol.DURATION * spu;
        long closedUntil = switch (rb) {
            case OPEN -> 0;
            case CLOSED_PREFIX -> prefixEnd(prefix.length, ioi, spu);
            case CLOSED_TO_ONSET -> onset;
        };
        float dt = 1f / spu;
        boolean useGate = e.readBackGated(), useH = options.hForm();
        for (long s = 0; s < readout; s++) {
            float[] in = pc.input();
            Arrays.fill(in, 0f);
            for (int q = 0; q < prefix.length; q++) {
                if (s >= on[q] && s < on[q] + pulse) in[prefix[q]] = ListParseProtocol.AMPLITUDE;
            }
            if (finalItem >= 0 && s >= onset && s < onset + pulse) in[finalItem] = ListParseProtocol.AMPLITUDE;
            pc.setVolition(0, 0f);
            e.computeF1(readBackThreshold);
            float[] lower = pc.storage().lower().state();
            if (s >= closedUntil) e.readBack(lower, m, dt, useGate, useH, 0);
            e.loopStep(lower, dt);
            e.kg.step(dt);
            pc.step(dt);
            if (trace != null) trace.at(s + 1, e.kg, zx, pc.storage().lower().state());
        }
    }

    private static int[] allItems(int n) {
        int[] all = new int[n];
        Arrays.setAll(all, i -> i);
        return all;
    }

    private static <T> T get(Object o, String name, Class<T> type) {
        try {
            Field f = o.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return type.cast(f.get(o));
        } catch (ReflectiveOperationException x) {
            throw new IllegalStateException("ResonantList." + name, x);
        }
    }
}
