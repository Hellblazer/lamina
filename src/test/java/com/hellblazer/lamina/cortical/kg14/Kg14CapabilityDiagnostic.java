// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.kg14.Kg14CapabilityLearned.Score;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.TreeMap;

/**
 * lamina-63u, the per-chunk captor diagnostic. After a supervised run (identity tags, fast commit) the frozen field is read with no
 * teacher: why do a few chunks win many lists? For every chunk: size, item set, tag (the list it committed to), the tag's size and set, the
 * cosine and L1 between its weights and the tag's exact template {@code x_i / X} (x the working-memory item activity of the list, at its
 * crossing in the structured field, {@link Kg14CapabilityFixedPoint#trajectories}; the end-of-presentation template beside it), and the
 * lists it wins unaided. For every list: its tagged chunk, whether that chunk wins it, and if not who does and that winner's tag, with
 * the readout c of both (c at the crossing, {@link Kg14Capability#read}). Aggregates: tag size against chunk size, set match, the captors'
 * tags, and whether the lists with no tagged chunk are among the captured ones.
 */
public final class Kg14CapabilityDiagnostic {

    static final double DT = Kg14Capability.DT;

    private Kg14CapabilityDiagnostic() {}

    static double[] template(double[] x) {
        double total = Arrays.stream(x).sum();
        double[] t = new double[x.length];
        for (int i = 0; i < x.length; i++) {
            t[i] = x[i] / total;
        }
        return t;
    }

    static double cosine(double[] a, double[] b) {
        double dot = 0, na = 0, nb = 0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            na += a[i] * a[i];
            nb += b[i] * b[i];
        }
        return na == 0 || nb == 0 ? 0 : dot / Math.sqrt(na * nb);
    }

    static double l1(double[] a, double[] b) {
        double d = 0;
        for (int i = 0; i < a.length; i++) {
            d += Math.abs(a[i] - b[i]);
        }
        return d;
    }

    static String set(int[] s) {
        StringBuilder b = new StringBuilder();
        for (int i : s) {
            b.append(i);
        }
        return b.toString();
    }

    /**
     * @param st    the structured field (chunks, lists, sets)
     * @param field the frozen learned field
     * @param tag   per chunk, the list it committed to or -1
     */
    static String analyze(Kg14Description st, Kg14Description field, int[] tag, Path out, String name) throws IOException {
        int nc = st.chunkCount(), n = st.items();
        int[][] sets = st.sets();
        var wm = Kg14CapabilityFixedPoint.trajectories(st);
        Kg14Circuit circuit = new Kg14Circuit(field, nc, Kg14Selection.sizeNormalized());
        Kg14Capability.Readout read = Kg14Capability.read(circuit, st.orders(), DT, null);
        int[] winner = new int[nc];
        for (int l = 0; l < nc; l++) {
            winner[l] = read.picks()[l].winner();
        }
        List<List<Integer>> won = new ArrayList<>();
        for (int j = 0; j < nc; j++) {
            won.add(new ArrayList<>());
        }
        for (int l = 0; l < nc; l++) {
            if (winner[l] >= 0) {
                won.get(winner[l]).add(l);
            }
        }
        List<List<Integer>> taggedBy = new ArrayList<>();
        for (int l = 0; l < nc; l++) {
            taggedBy.add(new ArrayList<>());
        }
        for (int j = 0; j < nc; j++) {
            if (tag[j] >= 0) {
                taggedBy.get(tag[j]).add(j);
            }
        }

        StringBuilder chunks = new StringBuilder("chunk\tsize\tset\ttag\ttag size\ttag set\tsize match\tset match\tcos(crossing template)\tL1(crossing)\tcos(end-of-presentation template)\tL1(end)\tlists won\twon\n");
        int[][] sizeTable = new int[Kg14Params.MAX_LIST + 1][Kg14Params.MAX_LIST + 1]; // [tag size][chunk size]
        int tagged = 0, sizeMatch = 0, setMatch = 0;
        List<Double> cosSet = new ArrayList<>(), cosOff = new ArrayList<>(), l1Set = new ArrayList<>(), l1Off = new ArrayList<>();
        for (int j = 0; j < nc; j++) {
            double[] w = new double[n];
            for (int i : sets[j]) {
                w[i] = field.w()[i * nc + j];
            }
            String row;
            if (tag[j] >= 0) {
                int t = tag[j];
                double[] t2 = template(wm.xCross()[t]), t1 = template(wm.xPres()[t]);
                boolean sz = sets[t].length == sets[j].length, st2 = Arrays.equals(sets[t], sets[j]);
                tagged++;
                sizeMatch += sz ? 1 : 0;
                setMatch += st2 ? 1 : 0;
                sizeTable[sets[t].length][sets[j].length]++;
                double c2 = cosine(w, t2), d2 = l1(w, t2);
                (st2 ? cosSet : cosOff).add(c2);
                (st2 ? l1Set : l1Off).add(d2);
                row = String.format(Locale.ROOT, "%d\t%d\t%s\t%d\t%d\t%s\t%b\t%b\t%.5f\t%.5f\t%.5f\t%.5f", j, sets[j].length, set(sets[j]), t, sets[t].length, set(sets[t]), sz, st2, c2, d2, cosine(w, t1), l1(w, t1));
            } else {
                row = String.format(Locale.ROOT, "%d\t%d\t%s\t-1\t-\t-\t-\t-\t-\t-\t-\t-", j, sets[j].length, set(sets[j]));
            }
            chunks.append(row).append('\t').append(won.get(j).size()).append('\t').append(won.get(j)).append('\n');
        }

        StringBuilder lists = new StringBuilder("list\tsize\tset\ttagged chunk(s)\town tagged chunk wins\twinner\twinner tag\twinner tag size\twinner's tag set\tc tagged\tc winner\n");
        int ownWins = 0, noTagged = 0, noTaggedCaptured = 0, noTaggedNoWinner = 0, listsWithTagged = 0;
        List<Integer> noTaggedLists = new ArrayList<>();
        for (int l = 0; l < nc; l++) {
            List<Integer> tc = taggedBy.get(l);
            int first = tc.isEmpty() ? -1 : tc.get(0);
            boolean wins = tc.contains(winner[l]);
            int wt = winner[l] >= 0 ? tag[winner[l]] : -1;
            float cTagged = first >= 0 ? read.c()[l][first] : Float.NaN, cWinner = winner[l] >= 0 ? read.c()[l][winner[l]] : Float.NaN;
            if (tc.isEmpty()) {
                noTagged++;
                noTaggedLists.add(l);
                noTaggedNoWinner += winner[l] < 0 ? 1 : 0;
                noTaggedCaptured += winner[l] >= 0 && won.get(winner[l]).size() > 1 ? 1 : 0;
            } else {
                listsWithTagged++;
                ownWins += wins ? 1 : 0;
            }
            lists.append(String.format(Locale.ROOT, "%d\t%d\t%s\t%s\t%s\t%d\t%d\t%s\t%s\t%.4f\t%.4f%n", l, sets[l].length, set(sets[l]), tc, tc.isEmpty() ? "-" : String.valueOf(wins), winner[l], wt,
                                       wt >= 0 ? String.valueOf(sets[wt].length) : "-", wt >= 0 ? set(sets[wt]) : "-", cTagged, cWinner));
        }

        // captors: chunks that win more than one list
        StringBuilder sum = new StringBuilder();
        sum.append(String.format(Locale.ROOT, "%s: %d chunks, %d tagged, %d lists, %d lists with a tagged chunk, %d with none%n%n", name, nc, tagged, nc, listsWithTagged, noTagged));
        sum.append("tag size (rows) against chunk size (columns), tagged chunks:\n      ");
        for (int c = 1; c <= Kg14Params.MAX_LIST; c++) {
            sum.append(String.format(Locale.ROOT, "%6s", "chunk" + c));
        }
        sum.append('\n');
        for (int t = 1; t <= Kg14Params.MAX_LIST; t++) {
            sum.append(String.format(Locale.ROOT, "tag %d ", t));
            for (int c = 1; c <= Kg14Params.MAX_LIST; c++) {
                sum.append(String.format(Locale.ROOT, "%6d", sizeTable[t][c]));
            }
            sum.append('\n');
        }
        sum.append(String.format(Locale.ROOT, "%nsize match: %d of %d tagged chunks; set match (tag's item set equals the chunk's): %d of %d%n", sizeMatch, tagged, setMatch, tagged));
        sum.append(String.format(Locale.ROOT, "cosine to the tag's crossing template: set-matched chunks median %.4f min %.4f (L1 median %.4f max %.4f); set-mismatched chunks median %.4f min %.4f (L1 median %.4f)%n",
                                 median(cosSet), min(cosSet), median(l1Set), max(l1Set), median(cosOff), min(cosOff), median(l1Off)));
        sum.append(String.format(Locale.ROOT, "lists with a tagged chunk: that chunk wins the list unaided for %d of %d%n", ownWins, listsWithTagged));
        List<Integer> captors = new ArrayList<>();
        for (int j = 0; j < nc; j++) {
            if (won.get(j).size() > 1) {
                captors.add(j);
            }
        }
        int captured = captors.stream().mapToInt(j -> won.get(j).size()).sum();
        sum.append(String.format(Locale.ROOT, "%ncaptors (chunks that win more than one list): %d, holding %d lists%n", captors.size(), captured));
        sum.append("chunk\tsize\tset\ttag\ttag size\ttag set\tlists won\tsizes of the lists won\ttag set against the lists won: equal/tag inside list/list inside tag/overlap/disjoint\n");
        int captorTagShort = 0, captorTagSmaller = 0;
        for (int j : captors) {
            int t = tag[j];
            TreeMap<Integer, Integer> sizes = new TreeMap<>();
            int[] rel = new int[5];
            for (int l : won.get(j)) {
                sizes.merge(sets[l].length, 1, Integer::sum);
                if (t >= 0) {
                    rel[relation(sets[t], sets[l])]++;
                }
            }
            captorTagShort += t >= 0 && sets[t].length < sets[j].length ? 1 : 0;
            captorTagSmaller += t >= 0 && sets[t].length < Kg14Params.MAX_LIST ? 1 : 0;
            sum.append(String.format(Locale.ROOT, "%d\t%d\t%s\t%d\t%s\t%s\t%d\t%s\t%s%n", j, sets[j].length, set(sets[j]), t, t >= 0 ? String.valueOf(sets[t].length) : "-", t >= 0 ? set(sets[t]) : "-",
                                     won.get(j).size(), sizes, t >= 0 ? String.format(Locale.ROOT, "%d/%d/%d/%d/%d", rel[0], rel[1], rel[2], rel[3], rel[4]) : "-"));
        }
        sum.append(String.format(Locale.ROOT, "captors whose tag is a shorter list than the chunk: %d of %d; tag shorter than 4 items: %d of %d%n", captorTagShort, captors.size(), captorTagSmaller, captors.size()));
        sum.append(String.format(Locale.ROOT, "%nlists with no tagged chunk (%d): %s; of them no winner at all %d, won by a captor %d%n", noTagged, noTaggedLists, noTaggedNoWinner, noTaggedCaptured));
        // lists not won by their tagged chunk, by list size and by winner's relation
        int[] lostBySize = new int[Kg14Params.MAX_LIST + 1], totalBySize = new int[Kg14Params.MAX_LIST + 1];
        for (int l = 0; l < nc; l++) {
            if (!taggedBy.get(l).isEmpty()) {
                totalBySize[sets[l].length]++;
                lostBySize[sets[l].length] += taggedBy.get(l).contains(winner[l]) ? 0 : 1;
            }
        }
        sum.append("lists with a tagged chunk not won by it, by list size: ");
        for (int s = 1; s <= Kg14Params.MAX_LIST; s++) {
            sum.append(String.format(Locale.ROOT, "%d-item %d/%d  ", s, lostBySize[s], totalBySize[s]));
        }
        sum.append('\n');
        Files.createDirectories(out);
        Files.writeString(out.resolve("chunks-" + name + ".tsv"), chunks.toString());
        Files.writeString(out.resolve("lists-" + name + ".tsv"), lists.toString());
        Files.writeString(out.resolve("summary-" + name + ".txt"), sum.toString());
        return sum.toString();
    }

    /** {@code a} against {@code b}: 0 equal, 1 a strictly inside b, 2 b strictly inside a, 3 overlap, 4 disjoint. */
    static int relation(int[] a, int[] b) {
        int common = 0;
        for (int x : a) {
            for (int y : b) {
                common += x == y ? 1 : 0;
            }
        }
        if (common == 0) {
            return 4;
        }
        if (common == a.length && common == b.length) {
            return 0;
        }
        if (common == a.length) {
            return 1; // a inside b
        }
        if (common == b.length) {
            return 2; // b inside a
        }
        return 3;
    }

    static double median(List<Double> v) {
        if (v.isEmpty()) {
            return Double.NaN;
        }
        double[] a = v.stream().mapToDouble(Double::doubleValue).sorted().toArray();
        return a[a.length / 2];
    }

    static double min(List<Double> v) { return v.stream().mapToDouble(Double::doubleValue).min().orElse(Double.NaN); }

    static double max(List<Double> v) { return v.stream().mapToDouble(Double::doubleValue).max().orElse(Double.NaN); }

    /** {@code <out> <seed> <fast A> <maxPasses> <quiet>}: the supervised run from the calibrated start, then the diagnostic on its end state. */
    public static void main(String[] args) throws IOException {
        Path out = Path.of(args[0]);
        int seed = Integer.parseInt(args[1]);
        float fast = Float.parseFloat(args[2]);
        int maxPasses = Integer.parseInt(args[3]), quiet = Integer.parseInt(args[4]);
        Kg14Description st = Kg14CapabilityLearned.structured(seed), start = Kg14CapabilityLearned.calibratedField(st, seed);
        Score structured = Kg14CapabilityLearned.score(st, seed, DT), r0 = Kg14CapabilityLearned.score(start, seed, DT);
        var cf = new Kg14CapabilityTeacher.Config(seed, fast, Kg14CapabilityCalibrated.HORIZON);
        var r = Kg14CapabilityTeacher.learn(start, seed, cf, 1.0f, maxPasses, 1, quiet, structured, r0);
        int[] tag = new int[st.chunkCount()];
        for (int j = 0; j < tag.length; j++) {
            tag[j] = r.tags().tag(j);
        }
        System.out.printf(Locale.ROOT, "passes %d, recognized %d of %d%n", r.run().passes(), r.run().score().recognized(), st.chunkCount());
        System.out.print(analyze(st, r.frozen(), tag, out, "seed" + seed + "-A" + (int) fast));
    }
}
