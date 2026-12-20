// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.listparse.ListRecall;
import com.hellblazer.lamina.cortical.listparse.MotorParams;
import com.hellblazer.lamina.cortical.listparse.ResonantList;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResonantListCalibrationStopTest {

    @Test
    void sweepBelowHalfOfXsSettledCountStopsBeforeReadingTheGainOnHeldOutDraws(@TempDir Path out) throws Exception {
        Files.writeString(out.resolve("gx.txt"), "0.5\n");
        Files.writeString(out.resolve("heldout.tsv"), "earlier run\n");
        Files.writeString(out.resolve("heldout-lists.tsv"), "earlier run\n");
        var recall = ListRecall.standard(MotorParams.working()).withSteps(500);

        var stop = assertThrows(ResonantListModes.SweepFailed.class,
                                () -> ResonantListModes.calibrateRecord(out, 5, 2, new int[] {1}, new int[] {3}, new double[] {.125}, 1, recall));

        var stderr = new java.io.ByteArrayOutputStream();
        int code = ResonantListStudy.exitCode(() -> { throw stop; }, new java.io.PrintStream(stderr));
        assertEquals(1, code);
        assertEquals("STOP: " + stop.getMessage(), stderr.toString().strip());
        assertEquals(stop.getMessage(), Files.readString(out.resolve("calibrate.txt")).strip());
        assertTrue(stop.getMessage().contains("recognizes 2 of 2 settled"), stop.getMessage());
        assertTrue(stop.getMessage().contains("with 0 recognized settled"), stop.getMessage());
        assertTrue(stop.getMessage().contains("sweep below half of x settled: Phase 3 stops"), stop.getMessage());
        assertTrue(Files.exists(out.resolve("sweep.tsv")));
        assertTrue(Files.exists(out.resolve("sweep-lists.tsv")));
        assertFalse(Files.exists(out.resolve("heldout.tsv")));
        assertFalse(Files.exists(out.resolve("heldout-lists.tsv")));
        assertFalse(Files.exists(out.resolve("gx.txt")));
    }

    @Test
    void emptyComparatorIsAControlFailure() throws Exception {
        var stderr = new java.io.ByteArrayOutputStream();
        assertEquals(1, ResonantListStudy.exitCode(() -> ResonantListModes.recognizesAtLeastHalf(0, 0),
                                                  new java.io.PrintStream(stderr)));
        assertTrue(stderr.toString().startsWith("T0: calibrate control:"), stderr.toString());
    }

    @Test
    void exactlyHalfPasses() {
        assertTrue(ResonantListModes.recognizesAtLeastHalf(5, 10));
        assertFalse(ResonantListModes.recognizesAtLeastHalf(5, 11));
    }

    @Test
    void filedSweepPassesTheStopAndSelectsTheFrozenGain() throws Exception {
        Path record = Path.of("docs/list-resonance/calibrate");
        var sweep = Files.readAllLines(record.resolve("sweep.tsv"));
        var rows = sweep.subList(2, sweep.size()); // skip header and zero-gain control
        double[] gains = new double[rows.size()];
        int[] settled = new int[rows.size()];
        for (int i = 0; i < rows.size(); i++) {
            String[] columns = rows.get(i).split("\t");
            gains[i] = Double.parseDouble(columns[1]);
            settled[i] = Integer.parseInt(columns[2]);
        }
        int baseline = Files.readAllLines(record.resolve("x.tsv")).stream()
                            .filter(row -> row.startsWith("sweep\t"))
                            .mapToInt(row -> Integer.parseInt(row.split("\t")[3])).sum();
        double best = ResonantListModes.chooseGain(gains, settled);
        int bestSettled = Arrays.stream(settled).max().orElseThrow();
        assertEquals(61, baseline);
        assertEquals(56, bestSettled);
        assertTrue(ResonantListModes.recognizesAtLeastHalf(bestSettled, baseline));
        assertEquals(ResonantList.G_X, (float) best, 0f);
    }
}
