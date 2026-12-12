// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.cartword;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * lamina-d21: W1, W2a and W3 scored under the end-of-run readout they had (the largest C^L at 600 ms) and under the readout of the paper's claim (the
 * word's chunk leads while the final item resonates), by the same sequential rule on the same declared trial streams, so the two counts sit side by
 * side. W2a is scored a third time with the percept-order check added (item 1, then the middle item, then the final item), which is the rule the
 * harness uses now.
 *
 * <p>Run: {@code CartwordCapabilityReadout SETTINGS OUTFILE [THREADS]} with SETTINGS a comma list as for {@link CartwordCapability}.
 */
public final class CartwordCapabilityReadout {

    private CartwordCapabilityReadout() {}

    static final String HEADER = "test\tsetting\treadout\tk\tn\trate\twilson_lo\twilson_hi\tverdict\tz";

    record Row(String test, String setting, String readout, CartwordCapability.Verdict v) {
        String line() {
            return String.format(java.util.Locale.ROOT, "%s\t%s\t%s\t%d\t%d\t%.3f\t%.3f\t%.3f\t%s\t%.3f", test, setting, readout, v.k(), v.n(),
                                 (double) v.k() / v.n(), v.lo(), v.hi(), v.verdict(), v.z());
        }
    }

    static final String W1 = "W1 word chunk wins", W2D = "W2a restoration, noise deterministic 1/5", W2R = "W2a restoration, noise random per step",
            W3D = "W3 backward effect, noise deterministic 1/5", W3R = "W3 backward effect, noise random per step";

    private static void add(List<Callable<Row>> t, String test, CartwordCapability.Setting s, String readout, CartwordCapability.Claim claim) {
        t.add(() -> new Row(test, s.name(), readout, CartwordCapability.score(test, s, claim)));
    }

    static List<Callable<Row>> tasks(List<CartwordCapability.Setting> settings) {
        List<Callable<Row>> t = new ArrayList<>();
        for (CartwordCapability.Setting s : settings) {
            for (CartwordCapability.Readout r : CartwordCapability.Readout.values()) {
                add(t, W1, s, r.name(), CartwordCapability.w1(r));
                add(t, W3D, s, r.name(), CartwordCapability.w3(CartwordCapability.Noise.DET, r));
                add(t, W3R, s, r.name(), CartwordCapability.w3(CartwordCapability.Noise.RANDOM, r));
                add(t, W2D, s, r.name(), CartwordCapability.w2(CartwordCapability.Noise.DET, r, false));
                add(t, W2R, s, r.name(), CartwordCapability.w2(CartwordCapability.Noise.RANDOM, r, false));
            }
            add(t, W2D, s, "LEAD+order", CartwordCapability.w2(CartwordCapability.Noise.DET, CartwordCapability.Readout.LEAD, true));
            add(t, W2R, s, "LEAD+order", CartwordCapability.w2(CartwordCapability.Noise.RANDOM, CartwordCapability.Readout.LEAD, true));
        }
        return t;
    }

    public static void main(String[] args) throws IOException, Exception {
        List<CartwordCapability.Setting> settings = new ArrayList<>();
        for (String n : args[0].split(",")) settings.add(CartwordCapability.named(n));
        int threads = args.length > 2 ? Integer.parseInt(args[2]) : Runtime.getRuntime().availableProcessors();
        ExecutorService ex = Executors.newFixedThreadPool(threads);
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        try {
            List<Future<Row>> fs = new ArrayList<>();
            for (Callable<Row> c : tasks(settings)) fs.add(ex.submit(c));
            for (Future<Row> f : fs) lines.add(f.get().line());
        } finally {
            ex.shutdownNow();
        }
        lines.forEach(System.out::println);
        Path file = Path.of(args[1]);
        if (file.getParent() != null) Files.createDirectories(file.getParent());
        Files.write(file, lines);
    }
}
