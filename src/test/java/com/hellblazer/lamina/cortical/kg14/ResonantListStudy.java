// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.SplittableRandom;

/**
 * RDR-103's study of the resonant list circuit: the draws and the readouts of criterion (c), and the list stream of criterion (a)
 * (lamina-uii.1.4.7). The readings are those of {@code docs/list-resonance/README.md}, "Readings fixed after acceptance": lamina-uii.1.4.5
 * (scored pairs), lamina-uii.1.4.6 (the foil).
 *
 * <p>Apart from {@link #main}, this class depends on chunk-activity arrays and on {@link ListRecallStudy.Trained}'s data ({@code committed}, {@code sets})
 * alone. It does not use {@code ResonantList}, and none of it runs the field: the runs that make the vectors are the modes of {@link ResonantListModes}
 * (lamina-uii.1.4.8).
 */
public final class ResonantListStudy {

    private ResonantListStudy() {}

    /**
     * {@code <mode> <out> <threads> ...}, as {@code docs/list-resonance/run.sh} starts it: offcheck, b2, calibrate, bar a1|a2, probe-grid, probe
     * ({@link ResonantListModes}). A control that fails, or a record or calibrated value that is missing, is outcome T0: the message is printed and the
     * exit status is 1, and no outcome has been read.
     */
    public static void main(String[] a) throws Exception {
        int code = exitCode(() -> ResonantListModes.run(a));
        if (code != 0) {
            System.exit(code);
        }
    }

    /** What a mode does. */
    interface Body {
        void run() throws Exception;
    }

    /** 0, or 1 after a control failure (T0) or a sweep or held-out miss (STOP), with the reason on stderr: {@code main} exits with it. */
    static int exitCode(Body body) throws Exception {
        return exitCode(body, System.err);
    }

    static int exitCode(Body body, java.io.PrintStream err) throws Exception {
        try {
            body.run();
            return 0;
        } catch (ResonantListModes.ControlFailure e) {
            err.println((e instanceof ResonantListModes.CalibrationStop ? "STOP: " : "T0: ") + e.getMessage());
            return 1;
        }
    }

    /** Ties within this count as the largest chunk (README, "Criterion (c), readout"). */
    static final float TIE = 1e-5f;
    /** A winner is a largest chunk above the selection threshold. */
    static final float FLOOR = Kg14Params.THRESHOLD;

    // ------------------------------------------------------------------ list streams

    /**
     * The lists of RDR-102's runs 1 to 3, {@code new SplittableRandom(seed * 0x9E3779B97F4A7C15L + 17)}: criterion (a) compares draw for draw with
     * run 3. {@code docs/list-store-recall/run3/draws.tsv} records seeds 100 to 102 of it.
     */
    public static int[][] listsOfRun3(int n, int k, long seed) {
        return ListRecallStudy.lists(n, k, new SplittableRandom(seed * 0x9E3779B97F4A7C15L + 17)); // the generator's own gamma, as the record was made
    }

    // ------------------------------------------------------------------ the prefix-pair draw

    /**
     * One draw of criterion (c): {@code lists} is P0, L0, P1, L1, ... ({@code lists[2k]} is the prefix of pair k, {@code lists[2k + 1]} the list that
     * is that prefix followed by one more item), {@code prefixes[k]} is P_k, and {@code foils[k]} is the foil item of pair k, or -1 when no item is
     * eligible.
     */
    public record PrefixDraw(long seed, int[][] prefixes, int[][] lists, int[] foils) {}

    private static final int GUARD = 1000; // engineering: attempts for one pair before the draw is declared impossible, as ListRecallStudy.lists

    /**
     * The draw of {@code pairs} prefix pairs over {@code n} items from the hashed stream of {@code seed}, then the foil of each pair from the same
     * stream, last (lamina-uii.1.4.6): a foil shifts no pair and no training list.
     */
    public static PrefixDraw prefixPairs(int n, int pairs, long seed) {
        var rng = new SplittableRandom(new SplittableRandom(seed).nextLong()); // the stream of ListRecallStudy.lists
        int[][] lists = drawPairs(n, pairs, rng);
        int[][] prefixes = new int[pairs][];
        int[] foils = new int[pairs];
        for (int k = 0; k < pairs; k++) {
            prefixes[k] = lists[2 * k];
            double u = rng.nextDouble(); // one draw for each pair, so a pair without an eligible foil shifts no later pair's foil
            int[] eligible = eligibleFoils(n, prefixes[k], lists);
            foils[k] = eligible.length == 0 ? -1 : eligible[(int) (u * eligible.length)];
        }
        return new PrefixDraw(seed, prefixes, lists, foils);
    }

    /**
     * The pairs of RDR-103's d_in and d_late calibration (seeds 11 to 18; README "List streams", lamina-usq): the ten lists of spike C's stream
     * ({@code TransferSpike.pairs}, seed * 1,000,003 + 12,345), so the window compares with spike C pair for pair, and then the foil of each pair from the same
     * stream, last, one draw per pair, as {@link #prefixPairs}.
     */
    public static PrefixDraw spikeCPairs(int n, int pairs, int seed) {
        var rng = new SplittableRandom(seed * 1_000_003L + 12_345L); // the stream of TransferSpike.pairs
        int[][] lists = com.hellblazer.lamina.cortical.kg14.spike.TransferSpike.pairs(n, pairs, rng);
        int[][] prefixes = new int[pairs][];
        int[] foils = new int[pairs];
        for (int k = 0; k < pairs; k++) {
            prefixes[k] = lists[2 * k];
            double u = rng.nextDouble();
            int[] eligible = eligibleFoils(n, prefixes[k], lists);
            foils[k] = eligible.length == 0 ? -1 : eligible[(int) (u * eligible.length)];
        }
        return new PrefixDraw(seed, prefixes, lists, foils);
    }

    /**
     * {@code pairs} prefix pairs from {@code rng}, as P0, L0, P1, L1, ...: P of 2 to 4 distinct items, L = P followed by one item not in P, and the item
     * sets of all the lists different (RDR-103 lines 463 to 468). A pair that repeats an item set is drawn again.
     */
    static int[][] drawPairs(int n, int pairs, SplittableRandom rng) {
        List<int[]> out = new ArrayList<>();
        List<Integer> seen = new ArrayList<>();
        int guard = 0;
        while (out.size() < 2 * pairs) {
            if (guard++ > GUARD * pairs) {
                throw new IllegalStateException("no draw of " + pairs + " prefix pairs over " + n + " items");
            }
            int len = 2 + rng.nextInt(3); // a prefix of 2 to 4 items, README "Criterion (c), draw"
            if (len + 1 > n) {
                continue;
            }
            int[] p = ListRecallStudy.shuffle(n, len, rng);
            int pMask = mask(p);
            int fin = rng.nextInt(n - len); // the final item: the fin-th item not in P, in item order
            int item = -1;
            for (int i = 0, left = fin; i < n; i++) {
                if ((pMask & (1 << i)) == 0 && left-- == 0) {
                    item = i;
                    break;
                }
            }
            int[] l = Arrays.copyOf(p, len + 1);
            l[len] = item;
            int lMask = mask(l);
            if (seen.contains(pMask) || seen.contains(lMask)) {
                continue;
            }
            seen.add(pMask);
            seen.add(lMask);
            out.add(p);
            out.add(l);
        }
        return out.toArray(int[][]::new);
    }

    private static int mask(int[] list) {
        int m = 0;
        for (int i : list) {
            m |= 1 << i;
        }
        return m;
    }

    /**
     * The items f, in item order, for which P's items plus f are the item set of no stored list (lamina-uii.1.4.6): the item-set test, not the ordered one,
     * because a KG14 chunk answers to an item set. {@code stored} is every list of the draw, the lists the draw trained, whether or not each has a committed
     * chunk (an open reading, reported to the coordinator).
     */
    public static int[] eligibleFoils(int n, int[] p, int[][] stored) {
        int pMask = mask(p);
        return java.util.stream.IntStream.range(0, n).filter(f -> {
            int m = pMask | (1 << f);
            return Arrays.stream(stored).noneMatch(list -> mask(list) == m);
        }).toArray();
    }

    // ------------------------------------------------------------------ readouts on a chunk vector

    /**
     * The winner of a chunk vector: the chunks within {@link #TIE} of the largest, when the largest is above {@link #FLOOR}; none otherwise (no chunk above
     * .2 is no winner).
     */
    public static int[] largest(float[] c) {
        requireFinite(c); // a missing or nonfinite value is T0 in every reading: the screen, the foil, the legacy delays and the strict ones
        float max = Float.NEGATIVE_INFINITY;
        for (float v : c) {
            max = Math.max(max, v);
        }
        if (!(max > FLOOR)) {
            return new int[0];
        }
        float bar = max - TIE;
        return java.util.stream.IntStream.range(0, c.length).filter(j -> c[j] >= bar).toArray();
    }

    /** Whether one of {@code chunks} is the largest chunk, ties counted, and above the floor: the screen, the early winner and the takeover. */
    public static boolean leads(float[] c, int[] chunks) {
        return intersects(largest(c), chunks);
    }

    private static boolean intersects(int[] a, int[] b) {
        for (int x : a) {
            for (int y : b) {
                if (x == y) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * (c-ii): a winner, of which neither it nor any chunk tied with it is one of P's or L's committed chunks. No winner is not wrong, and a tie that
     * includes one of P's or L's chunks is not wrong.
     */
    public static boolean wrongWinner(float[] c, int[] p, int[] l) {
        int[] w = largest(c);
        return w.length > 0 && !intersects(w, p) && !intersects(w, l);
    }

    /**
     * What a foil run read: {@code above}, a chunk above .2 (a winner); {@code wrong}, (c-iii) holds: the winner's item set is not a subset of the items presented
     * (P's and the foil), and none of the chunks tied with it is.
     */
    public record FoilReadout(boolean above, boolean wrong) {}

    public static FoilReadout foilReadout(float[] c, int[][] sets, int[] presented) {
        int[] w = largest(c);
        boolean subset = false;
        for (int j : w) {
            boolean inside = true;
            for (int item : sets[j]) {
                inside &= Arrays.stream(presented).anyMatch(x -> x == item);
            }
            subset |= inside;
        }
        return new FoilReadout(w.length > 0, w.length > 0 && !subset);
    }

    // ------------------------------------------------------------------ the strict winner (lamina-tud, README "Readings fixed after acceptance", 2026-12-13)

    /** A target leads strictly by more than this, in double (README: strict winner). */
    static final double STRICT_MARGIN = 1e-5;

    /** A chunk vector that has a missing, NaN or infinite value is not read: the run is T0. */
    static void requireFinite(float[] c) {
        if (c == null || c.length == 0) {
            throw new ResonantListModes.ControlFailure("a chunk vector is missing or empty: no outcome is read");
        }
        for (float v : c) {
            if (!Float.isFinite(v)) {
                throw new ResonantListModes.ControlFailure("a chunk value is not finite (" + v + "): no outcome is read");
            }
        }
    }

    private static float maxOver(float[] c, int[] chunks) {
        float m = Float.NEGATIVE_INFINITY;
        for (int j : chunks) {
            m = Math.max(m, c[j]);
        }
        return m;
    }

    /**
     * The strict winner: with m_T the largest value among the target's committed chunks (the chunks carrying its label, twins of the same label pooled into
     * the target) and m_other the largest among every other chunk, the target leads strictly when m_T is above {@link #FLOOR} and
     * {@code (double) m_T - (double) m_other} is above 1e-5. A vector with a missing, NaN or infinite value is T0. The legacy reading, {@link #leads}, counts
     * a tie within 1e-5 as leading and stays, reported beside this one.
     */
    public static boolean strictLead(float[] c, int[] target) {
        requireFinite(c);
        if (target.length == 0) {
            return false;
        }
        float mT = maxOver(c, target);
        double other = 0;
        boolean[] in = new boolean[c.length];
        for (int j : target) {
            in[j] = true;
        }
        boolean any = false;
        double mO = Double.NEGATIVE_INFINITY;
        for (int j = 0; j < c.length; j++) {
            if (!in[j]) {
                mO = Math.max(mO, c[j]);
                any = true;
            }
        }
        other = any ? mO : 0.0;
        return mT > FLOOR && (double) mT - other > STRICT_MARGIN;
    }

    /** What the largest chunk of a snapshot is, strictly: P's, L's, any other chunk's, a tie between groups above the floor, or no chunk above the floor. */
    public enum ReadoutClass { P, L, OTHER, TIE, NONE }

    /** Where P stands at the onset of the final item: leading strictly, above the floor without leading, or at or below the floor. */
    public enum OnsetClass { LEADS, ABOVE_NOT_LEADING, AT_OR_BELOW_FLOOR }

    /**
     * One snapshot of the chunk vector, as the largest value in P's committed chunks, in L's, and in every other chunk. Every strict reading derives from these
     * three numbers, so a record that holds them can be read again.
     */
    public record Snap(double mP, double mL, double mOther) {
        private static final double NONE = 0.0; // a snapshot with no other chunk has its other maximum at the activity floor

        /** From a chunk vector; a missing, NaN or infinite value is T0. */
        public static Snap of(float[] c, int[] p, int[] l) {
            requireFinite(c);
            boolean[] in = new boolean[c.length];
            for (int j : p) {
                in[j] = true;
            }
            for (int j : l) {
                in[j] = true;
            }
            double mO = Double.NEGATIVE_INFINITY;
            for (int j = 0; j < c.length; j++) {
                if (!in[j]) {
                    mO = Math.max(mO, c[j]);
                }
            }
            return new Snap(p.length == 0 ? NONE : maxOver(c, p), l.length == 0 ? NONE : maxOver(c, l), mO == Double.NEGATIVE_INFINITY ? NONE : mO);
        }

        private boolean leads(double m, double a, double b) { return m > FLOOR && m - Math.max(a, b) > STRICT_MARGIN; }

        /** P leads strictly. */
        public boolean pLeads() { return leads(mP, mL, mOther); }

        /** L leads strictly. */
        public boolean lLeads() { return leads(mL, mP, mOther); }

        /** Another chunk leads strictly. */
        public boolean otherLeads() { return leads(mOther, mP, mL); }

        public double best() { return Math.max(mP, Math.max(mL, mOther)); }

        /** The class of the snapshot's largest chunk. */
        public ReadoutClass cls() {
            if (pLeads()) {
                return ReadoutClass.P;
            }
            if (lLeads()) {
                return ReadoutClass.L;
            }
            if (otherLeads()) {
                return ReadoutClass.OTHER;
            }
            return best() > FLOOR ? ReadoutClass.TIE : ReadoutClass.NONE;
        }

        public OnsetClass onset() { return pLeads() ? OnsetClass.LEADS : mP > FLOOR ? OnsetClass.ABOVE_NOT_LEADING : OnsetClass.AT_OR_BELOW_FLOOR; }

        /** L is above the floor, does not lead strictly, and is within the margin of the largest: tied at the top. */
        public boolean lTiedAtTop() { return mL > FLOOR && !lLeads() && best() - mL <= STRICT_MARGIN; }

        /** L is above the floor, does not lead strictly, and is not tied at the top. */
        public boolean lAboveNotLeading() { return mL > FLOOR && !lLeads() && !lTiedAtTop(); }

        /** P's margin over the others, in double. */
        public double marginP() { return mP - Math.max(mL, mOther); }

        /** L's margin over the others, in double. */
        public double marginL() { return mL - Math.max(mP, mOther); }
    }

    // ------------------------------------------------------------------ the fate of a pair

    /**
     * Committed chunks first: a pair that lacks one for P or for L is a {@code MISS}, not screened and given no run (lamina-uii.1.4.5). Then the screen: the
     * pair is {@code PASSED} when one of P's committed chunks leads the prefix, {@code SCREENED_OUT} otherwise. Scored pairs are the misses plus the passes.
     */
    public enum Fate { MISS, SCREENED_OUT, PASSED }

    /** @param screen the chunk vector read after P alone under C1; not read, and may be null, for a miss */
    public static Fate fate(int[] p, int[] l, float[] screen) {
        if (p.length == 0 || l.length == 0) {
            return Fate.MISS;
        }
        return leads(screen, p) ? Fate.PASSED : Fate.SCREENED_OUT;
    }

    /** The fate of every pair of a trained draw: {@code committed[2k]} are P_k's chunks and {@code committed[2k + 1]} L_k's; {@code screens[k]} is pair k's reading. */
    public static Fate[] fates(ListRecallStudy.Trained t, float[][] screens) {
        int pairs = t.committed().length / 2;
        var out = new Fate[pairs];
        for (int k = 0; k < pairs; k++) {
            out[k] = fate(t.committed()[2 * k], t.committed()[2 * k + 1], screens[k]);
        }
        return out;
    }

    // ------------------------------------------------------------------ the counts of a draw

    /** What the rates of (c) count: each is over scored pairs, a miss in the denominator and never in the numerator. */
    public enum Measure { EARLY_WINNER_G, TRANSFER_G, TRANSFER_C1, WRONG_WINNER_G, FOIL_WRONG, TRANSFER_LATE, TRANSFER_C0, G_DIFFERS_FROM_C1 }

    /**
     * The counts of one draw (or of draws added into one tally): drawn, missed, screened-out and passed pairs; the hits of each {@link Measure}; and the
     * three non-vacuity counts of the foil.
     */
    public static final class Tally {
        private int drawn, misses, screenedOut, passed;
        private final int[] hits = new int[Measure.values().length];
        private int foilRuns, noEligibleFoil, foilAbove;

        /** Count a drawn pair with this fate. */
        public void pair(Fate fate) {
            drawn++;
            switch (fate) {
                case MISS -> misses++;
                case SCREENED_OUT -> screenedOut++;
                case PASSED -> passed++;
            }
        }

        /** A hit of {@code m} counts only for a pair that passed the screen: a miss gets no run, a screened-out pair is not scored. */
        public void hit(Measure m, Fate fate, boolean hit) {
            if (fate == Fate.PASSED && hit) {
                hits[m.ordinal()]++;
            }
        }

        /**
         * The foil of a pair that passed the screen: a run when {@code foil} is an item, with its readout; no eligible foil when it is -1. Other fates have no foil run
         * (a miss gets no run, a screened-out pair is not scored).
         */
        public void foil(Fate fate, int foil, FoilReadout read) {
            if (fate != Fate.PASSED) {
                return;
            }
            if (foil < 0) {
                noEligibleFoil++;
                return;
            }
            foilRuns++;
            foilAbove += read.above() ? 1 : 0;
            hit(Measure.FOIL_WRONG, fate, read.wrong());
        }

        public int drawn() { return drawn; }

        public int misses() { return misses; }

        public int screenedOut() { return screenedOut; }

        public int passed() { return passed; }

        /** The misses plus the passes. */
        public int scored() { return misses + passed; }

        /** The loop-closed pass rate of the screen, over drawn pairs. */
        public double screenPassRate() { return drawn == 0 ? 0.0 : (double) passed / drawn; }

        public int hits(Measure m) { return hits[m.ordinal()]; }

        /** Hits over scored pairs. */
        public double rate(Measure m) { return scored() == 0 ? 0.0 : (double) hits(m) / scored(); }

        public int foilRuns() { return foilRuns; }

        /** Pairs that passed the screen with no eligible foil. */
        public int noEligibleFoil() { return noEligibleFoil; }

        /** Foil readouts with a chunk above .2. */
        public int foilAbove() { return foilAbove; }
    }
}
