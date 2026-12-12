// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.cartword;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * lamina-x0u: the recorded cARTWORD verdicts (first rule: a Wilson 95% interval at every look) rescored from their counts under the rule that
 * spends alpha across the looks ({@link CartwordCapability#score}). A record keeps only the counts at its last look, which fix every earlier
 * look when the run passed every trial (k = n), passed none (k = 0) or stopped at its first look (n = one round); a mixed record that went
 * on to a second look would need its per-round counts, and none is kept (such a row is left to the corrected run). W2b, W2c and W3 changed their measure as well (the W2b present half,
 * the W2c readout, the W3 pair seeds from round 2), so their counts are not rescored here: the corrected harness is run again for them.
 *
 * <p>Run: {@code CartwordCapabilityRescore OUTFILE FILE...} (the files are the TSVs of docs/cartword/capability/out).
 */
public final class CartwordCapabilityRescore {

    private CartwordCapabilityRescore() {}

    static final String HEADER = "file\ttest\tsetting\tk\tn\told_verdict\tround\tnew_verdict\tlook\tz\tnote";

    /** True for a test whose measure changed in lamina-x0u, so its recorded counts do not carry over. */
    static boolean measureChanged(String test, int n) {
        return test.startsWith("W2b") || test.startsWith("W2c") || test.startsWith("W3") && n > CartwordCapability.ROUND / 2;
    }

    /** The rescored row of one recorded line, or null for a row the rescoring does not cover (W4c: one deterministic run). */
    static String row(String file, String line) {
        String[] f = line.split("\t");
        String test = f[0], setting = f[1], old = f[7];
        int k = Integer.parseInt(f[2]), n = Integer.parseInt(f[3]);
        if (test.startsWith("W4c")) return String.join("\t", file, test, setting, "" + k, "" + n, old, "-", old, "-", "-", "one deterministic run repeated; no sampling error to spend");
        if (measureChanged(test, n)) return String.join("\t", file, test, setting, "" + k, "" + n, old, "-", "rerun", "-", "-", "measure or seeds changed; see the corrected run");
        int size = test.startsWith("W3") ? CartwordCapability.ROUND / 2 : CartwordCapability.ROUND;
        if (n % size != 0) throw new IllegalArgumentException(line);
        int looks = n / size;
        if (looks > 1 && k != n && k != 0) return String.join("\t", file, test, setting, "" + k, "" + n, old, "-", "rerun", "-", "-", "mixed counts over several rounds; per-round counts not recorded, see the corrected run");
        for (int look = 1; look <= looks; look++) {
            int kk = looks == 1 ? k : k == n ? look * size : 0;
            String v = CartwordCapability.decide(kk, look * size, size, look);
            if (!v.equals("inconclusive")) {
                return String.join("\t", file, test, setting, "" + k, "" + n, old, "" + size, v, "" + look, String.format("%.3f", CartwordCapability.looks(size)[look - 1]),
                                   look * size == n ? "decided at the recorded n" : "decided before the recorded n");
            }
        }
        return String.join("\t", file, test, setting, "" + k, "" + n, old, "" + size, "inconclusive", "" + looks, String.format("%.3f", CartwordCapability.looks(size)[looks - 1]),
                           "undecided at the recorded n; more rounds needed");
    }

    static List<String> rescore(Path file) throws IOException {
        List<String> lines = Files.readAllLines(file), out = new ArrayList<>();
        for (String line : lines.subList(1, lines.size())) out.add(row(file.getFileName().toString(), line));
        return out;
    }

    public static void main(String[] args) throws IOException {
        List<String> out = new ArrayList<>();
        out.add(HEADER);
        for (int i = 1; i < args.length; i++) out.addAll(rescore(Path.of(args[i])));
        Files.write(Path.of(args[0]), out);
        out.forEach(System.out::println);
    }
}
