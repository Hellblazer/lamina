// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * lamina-8jf out-of-sample check at the design size (RDR-094): the 205-chunk field at the chosen gains on fresh
 * weight draws, seeds 5-9, every ordered list of 1 to 4 items. The bar was declared before any run: 1025 of 1025
 * exact picks over the five draw sets (205 lists each). A miss is a result against RDR-094's design claim and is
 * written to the summary first; nothing is refitted. Each seed's file is written as the seed finishes, and the
 * summary after each, so an interrupted run keeps what it finished.
 *
 * <p>Run: {@code mvn test -Dtest=Kg14OutOfSampleTest -Dsurefire.excludedGroups=none}. Output goes to
 * {@code docs/masking-field/kg14-out-of-sample/} ({@code seed-<n>.tsv}, {@code summary.txt}), or to
 * {@code -Dkg14.oos.dir=<dir>}. The LSODA cross-check is {@code docs/masking-field/kg14-probe/oos_probe_check.py}.
 */
@Tag("slow")
class Kg14OutOfSampleTest {

    static final Path OUT = Path.of(System.getProperty("kg14.oos.dir", "docs/masking-field/kg14-out-of-sample"));

    @Test
    void everyOrderedListOnFreshDrawsSelectsExactly() {
        List<Kg14OutOfSample.SeedRun> runs = new ArrayList<>();
        for (int seed = Kg14OutOfSample.FIRST_SEED; seed <= Kg14OutOfSample.LAST_SEED; seed++) {
            var r = Kg14OutOfSample.runAll(seed);
            assertEquals(Kg14OutOfSample.LISTS, r.trials().size());
            assertTrue(Kg14OutOfSample.everyOrderedListOnce(r), "seed " + seed + ": every ordered list once");
            runs.add(r);
            Kg14OutOfSample.writeSeed(OUT, r);
            Kg14OutOfSample.writeSummary(OUT, runs);
            System.out.printf("== kg14 out-of-sample seed %d: %d of %d exact, %.1f s%n", seed, r.exact(), r.trials().size(),
                              r.nanos() / 1e9);
        }
        int exact = runs.stream().mapToInt(Kg14OutOfSample.SeedRun::exact).sum();
        assertEquals(Kg14OutOfSample.BAR_TOTAL, exact, "exact picks over seeds 5-9; misses are listed in " + OUT.resolve("summary.txt"));
    }
}
