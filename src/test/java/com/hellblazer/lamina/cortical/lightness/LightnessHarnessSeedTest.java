// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.lightness;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * lamina-6up: sample k of each {@link LightnessCapability} measure draws from seed0 + k, as at 5997dfe. The model here only
 * records the images it is shown; they must include the stimuli of the literal seeds for samples 0 and 1.
 */
class LightnessHarnessSeedTest {

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 4})
    void measuresDrawFromConsecutiveSeeds(int measure) {
        List<float[]> shown = Collections.synchronizedList(new ArrayList<>());
        var model = new LightnessCapability.Pool("record", () -> image -> {
            float[] x = image.clone();
            shown.add(x);
            return new LightnessCapability.Out(x, x, x, x, x, 0.3f);
        });
        var harness = new LightnessCapability(1);
        var expected = new ArrayList<float[]>();
        switch (measure) {
            case 1 -> {
                harness.l1(model, 2, 1000);
                expected.add(LightnessStimuli.mondrianReflectance(1000L));
                expected.add(LightnessStimuli.mondrianReflectance(1001L));
            }
            case 2 -> {
                harness.l2(model, 2, 2000);
                for (long seed : new long[] {2000L, 2001L}) {
                    var rnd = new Random(seed);
                    float rho = LightnessStimuli.logUniform(rnd, 0.1f, 0.8f);
                    float g = 0.8f + 1.2f * rnd.nextFloat();
                    expected.add(LightnessStimuli.gradient(rho, g));
                }
            }
            case 3 -> {
                harness.l3(model, null, 2, 3000, new double[1]);
                for (long seed : new long[] {3000L, 3001L}) {
                    expected.add(LightnessStimuli.articulation(10, seed).image());
                    expected.add(LightnessStimuli.shuffledStrips10(seed).image());
                    expected.add(LightnessStimuli.insulated(seed, 0f).image());
                }
            }
            default -> {
                harness.l4(model, 2, 4000);
                for (long seed : new long[] {4000L, 4001L}) {
                    var rnd = new Random(seed);
                    float patch = 0.15f + 0.3f * rnd.nextFloat(), dark = 0.03f + 0.07f * rnd.nextFloat(), light = 0.6f + 0.4f * rnd.nextFloat();
                    int size = 30 + 2 * rnd.nextInt(11);
                    expected.add(LightnessStimuli.simultaneous(patch, dark, light, size).image());
                }
            }
        }
        for (int k = 0; k < expected.size(); k++) {
            float[] image = expected.get(k);
            assertTrue(shown.stream().anyMatch(s -> Arrays.equals(s, image)), "L" + measure + " expected stimulus " + k + " was not shown");
        }
    }
}
