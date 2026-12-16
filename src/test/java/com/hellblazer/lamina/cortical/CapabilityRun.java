// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.function.LongPredicate;

/**
 * The one route to a capability verdict (lamina-4bx). A run names a committed criteria file, the seeds that tuned the circuit, the seeds that score it, a null arm
 * (the circuit untrained, ablated or shuffled) and the arm under test. It refuses seeds that tuned the circuit, scores the null arm first and reports
 * {@link Verdict#NOT_DISCRIMINATING} when the null arm meets the bar, and writes the criteria file's hash into the record so a criterion changed after the run can
 * be told from the record ({@link #criteriaStillAsRecorded}).
 */
public final class CapabilityRun {

    /** The outcome of a run. */
    public enum Verdict {
        /** The arm meets the bar and the null arm does not. */
        MET,
        /** The arm does not meet the bar. */
        NOT_MET,
        /** The null arm meets the bar: the bar does not show the capability, whatever the arm scores. */
        NOT_DISCRIMINATING
    }

    /** A run's counts and verdict. */
    public record Result(Verdict verdict, int nullPassed, int armPassed, int n, double nullLower, double armLower) {}

    private static final double Z = 1.959964; // two-sided 95 percent

    private CapabilityRun() {}

    /**
     * @param criteria     the committed file that states the bar; its hash goes into the record
     * @param tuningSeeds  every seed that chose a constant, a rule or a fix of the circuit under test
     * @param scoringSeeds the seeds scored; none may be a tuning seed
     * @param bar          the pass proportion the lower 95 percent Wilson bound must reach
     * @param nullArm      the circuit without the capability's cause, per seed
     * @param arm          the circuit under test, per seed
     * @param record       where the record is written
     */
    public static Result score(Path criteria, long[] tuningSeeds, long[] scoringSeeds, double bar, LongPredicate nullArm, LongPredicate arm, Path record) throws IOException {
        if (scoringSeeds.length == 0) {
            throw new IllegalArgumentException("no scoring seeds");
        }
        if (Arrays.stream(scoringSeeds).distinct().count() != scoringSeeds.length) {
            throw new IllegalArgumentException("a scoring seed is repeated: " + Arrays.toString(scoringSeeds));
        }
        for (long s : scoringSeeds) {
            for (long t : tuningSeeds) {
                if (s == t) {
                    throw new IllegalArgumentException("seed " + s + " tuned the circuit and cannot score it");
                }
            }
        }
        String hash = sha256(criteria);
        int n = scoringSeeds.length, np = 0, ap = 0;
        for (long s : scoringSeeds) {
            np += nullArm.test(s) ? 1 : 0;
        }
        for (long s : scoringSeeds) {
            ap += arm.test(s) ? 1 : 0;
        }
        double nl = wilsonLower(np, n), al = wilsonLower(ap, n);
        Verdict v = nl >= bar ? Verdict.NOT_DISCRIMINATING : al >= bar ? Verdict.MET : Verdict.NOT_MET;
        Files.createDirectories(record.toAbsolutePath().getParent());
        Files.write(record, List.of("criteria " + criteria + " sha256 " + hash,
                                    "tuning seeds " + Arrays.toString(tuningSeeds),
                                    "scoring seeds " + Arrays.toString(scoringSeeds),
                                    String.format(Locale.ROOT, "bar lower 95 percent Wilson bound at least %s", bar),
                                    String.format(Locale.ROOT, "null arm %d of %d, lower bound %.4f", np, n, nl),
                                    String.format(Locale.ROOT, "arm %d of %d, lower bound %.4f", ap, n, al),
                                    "verdict " + v), StandardCharsets.UTF_8);
        return new Result(v, np, ap, n, nl, al);
    }

    /** Whether the criteria file a record names still has the hash the record carries; false marks the record's verdict as read under a later criterion. */
    public static boolean criteriaStillAsRecorded(Path record) throws IOException {
        String[] f = Files.readAllLines(record).get(0).split(" ");
        if (f.length != 4 || !f[0].equals("criteria") || !f[2].equals("sha256")) {
            throw new IllegalArgumentException("not a capability record: " + record);
        }
        Path criteria = Path.of(f[1]);
        return Files.exists(criteria) && sha256(criteria).equals(f[3]);
    }

    static double wilsonLower(int k, int n) {
        double p = (double) k / n, z2 = Z * Z;
        return (p + z2 / (2 * n) - Z * Math.sqrt(p * (1 - p) / n + z2 / (4.0 * n * n))) / (1 + z2 / n);
    }

    static String sha256(Path file) throws IOException {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
