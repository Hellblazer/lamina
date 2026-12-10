// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.cartword;

import java.util.SplittableRandom;

/**
 * Diagnostic traces for the capability study (lamina-1eg): chunk activities C^L, item percepts C^I and working
 * memory X every 20 ms for a named scenario. Run: {@code CartwordCapabilityTrace SETTING SCENARIO [SEED]}.
 */
public final class CartwordCapabilityTrace {

    static CartwordCapability.Trial scenario(String name, long seed) {
        SplittableRandom r = new SplittableRandom(seed);
        CartwordCapability.Trial t = new CartwordCapability.Trial();
        switch (name) {
            case "noise" -> { // noise alone, 50 ms from 0, deterministic 1/5
                t.noise = CartwordCapability.Noise.DET;
                t.segments.add(new CartwordProtocol.Segment(0, 50, CartwordProtocol.NOISE));
            }
            case "noiseR" -> {
                t.noise = CartwordCapability.Noise.RANDOM;
                t.segments.add(new CartwordProtocol.Segment(0, 50, CartwordProtocol.NOISE));
            }
            case "silence5" -> { // Fig 5 timing exactly: 1 on [0,50), 3 on [100,150)
                t.segments.add(new CartwordProtocol.Segment(0, 50, 0));
                t.segments.add(new CartwordProtocol.Segment(100, 150, 2));
            }
            case "silenceJ" -> { // 1 on [0,40), 3 on [80,120): the shortest durations and gaps of the W2b draw
                t.segments.add(new CartwordProtocol.Segment(0, 40, 0));
                t.segments.add(new CartwordProtocol.Segment(80, 120, 2));
            }
            case "silenceB" -> { // 1-_-5 at the Fig 5 timing
                t.segments.add(new CartwordProtocol.Segment(0, 50, 0));
                t.segments.add(new CartwordProtocol.Segment(100, 150, 4));
            }
            case "silenceWord" -> { // the W2b draw: word A or B by seed parity
                t = CartwordCapability.word(r, (int) (seed % 2), CartwordCapability.Noise.NONE, true, 0);
            }
            case "noiseRword" -> {
                t = CartwordCapability.word(r, 0, CartwordCapability.Noise.RANDOM, false, 0);
            }
            case "noiseDword" -> {
                t = CartwordCapability.word(r, 0, CartwordCapability.Noise.DET, false, 0);
            }
            default -> throw new IllegalArgumentException(name);
        }
        t.noiseSeed = r.nextLong();
        return t;
    }

    public static void main(String[] args) {
        CartwordCapability.Setting s = switch (args[0]) {
            case "A" -> CartwordCapability.production();
            case "P" -> CartwordCapability.printed();
            default -> throw new IllegalArgumentException(args[0]);
        };
        long seed = args.length > 2 ? Long.parseLong(args[2]) : 1L;
        CartwordCapability.Trial t = scenario(args[1], seed);
        CartwordCircuit c = s.circuit().apply(1);
        t.begin();
        int spm = Math.round(1f / (CartwordProtocol.DT * CartwordProtocol.MS_PER_UNIT));
        System.out.println("segments " + t.segments + " noiseCounts(2,4) at end below");
        System.out.println("ms\tC^L 1..7\tC^I 1..5\tX 1..5");
        for (long step = 0; step < 600L * spm; step++) {
            float ms = (float) ((double) step / spm);
            t.write(ms, s.amplitude(), c.input(), 0, 1);
            c.step(CartwordProtocol.DT);
            if ((step + 1) % (20L * spm) == 0) {
                StringBuilder b = new StringBuilder(String.format("%d", (step + 1) / spm));
                b.append('\t');
                for (int j = 0; j < ChunkCode.CHUNKS; j++) b.append(String.format("%.3f ", c.upperAt(CartwordCircuit.CL + j, 0)));
                b.append('\t');
                for (int i = 0; i < ChunkCode.ITEMS; i++) b.append(String.format("%.3f ", c.lowerAt(CartwordCircuit.CI + i, 0)));
                b.append('\t');
                for (int i = 0; i < ChunkCode.ITEMS; i++) b.append(String.format("%.4f ", c.upperAt(CartwordCircuit.X + i, 0)));
                System.out.println(b);
            }
        }
        System.out.println("noise draws on item 2: " + t.noiseCount2 + ", item 4: " + t.noiseCount4);
    }
}
