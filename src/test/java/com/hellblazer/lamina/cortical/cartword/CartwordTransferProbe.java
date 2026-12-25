// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.cartword;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

import com.hellblazer.lamina.cortical.kernel.Kernels;

/**
 * The transfer probe of docs/cartword/capability/README.md rebuilt: 36 conditions (readings D, A, P; eq 19's constants scaled by
 * .5, 1, 2, 4; final onsets 100, 130, 160 ms), each with a positive control on the same trials. The rule and the expectation are in
 * docs/cartword/transfer/expectation.md. Trials are {@link CartwordTransferControl}'s, the two cuts {@link CartwordHandoverControl}'s.
 * Run: {@code CartwordTransferProbe OUTDIR}.
 */
public final class CartwordTransferProbe {

    static final float[] SCALES = {.5f, 1f, 2f, 4f};
    static final int NONE = 0, BU = 1, MASK = 2;
    static final String[] LEVER = {"none", "rival bottom-up cut", "rival masking removed"};
    static final int C = ChunkCode.CHUNKS, TRIALS = 100;

    record Condition(String reading, float scale, float onset) {}

    /** One trial: did the rival lead, did a list chunk lead all seven at the onset, and what the word chunk did; the winner is the chunk number (1 to 7) above gamma_L, or 0. */
    record Result(boolean led, boolean listLed, boolean overtook, boolean end, float closest, float margin, float onsetMargin, int winner, double gateError) {}

    static Result run(Condition k, int lever, int i) {
        var s = CartwordCapability.named(k.reading());
        var up = CartwordHandoverControl.params(k.reading());
        var gp = GateParams.published();
        var t = CartwordTransferControl.trial(i, k.onset());
        var c = s.circuit().apply(1);
        t.begin();
        int word = CartwordCapability.chunkOf(t.word), rival = CartwordCapability.chunkOf(1 - t.word);
        int spm = Math.round(1f / (CartwordProtocol.DT * CartwordProtocol.MS_PER_UNIT));
        long steps = (long) (CartwordTransferControl.HORIZON * spm);
        float[] pre = new float[C], z = new float[C];
        boolean seen = false, led = false, listLed = false, overtook = false;
        float closest = Float.NEGATIVE_INFINITY, onsetMargin = Float.NaN;
        double gateError = 0;
        for (long step = 0; step < steps; step++) {
            float ms = (float) ((double) step / spm);
            for (int j = 0; j < C; j++) {
                pre[j] = c.upperAt(CartwordCircuit.CL + j, 0);
                z[j] = c.upperAt(CartwordCircuit.ZL + j, 0);
            }
            if (!seen && ms >= k.onset()) {
                seen = true;
                led = pre[rival] > pre[word];
                onsetMargin = pre[word] - pre[rival];
                int top = CartwordTransferControl.argmax(c, -1);
                listLed = top == word || top == rival;
                if (lever == BU && CartwordHandoverControl.cutBottomUp(c, rival) <= 0) {
                    throw new IllegalStateException("no bottom-up taps for rival " + rival);
                }
            }
            t.write(ms, s.amplitude(), c.input(), 0, 1);
            c.step(CartwordProtocol.DT);
            float[] st = c.upper().state(); // batch 1: slot = cell
            for (int j = 0; j < C; j++) { // eq 19 with its three constants scaled, in place of the kernel's step
                float x = up.chunkGateThresholded() ? Math.max(pre[j] - up.gammaL(), 0f) : pre[j];
                float unscaled = z[j] + CartwordProtocol.DT * Kernels.habituativeRate(z[j], x, gp.eps(), gp.lambda(), gp.mu());
                gateError = Math.max(gateError, Math.abs(unscaled - st[CartwordCircuit.ZL + j]));
                if (k.scale() != 1f) {
                    st[CartwordCircuit.ZL + j] = z[j] + CartwordProtocol.DT * Kernels.habituativeRate(z[j], x, k.scale() * gp.eps(),
                                                                                                    k.scale() * gp.lambda(), k.scale() * gp.mu());
                }
            }
            if (seen) {
                if (lever == MASK) { // as CartwordHandoverControl: the exact Euler correction for the rival's term of m_J
                    st[CartwordCircuit.CL + word] += (float) (CartwordProtocol.DT * (pre[word] + up.chunkFloor())
                                                              * CartwordHandoverControl.maskTerms(up, pre)[rival][word] / up.chunkTimeScale());
                }
                float margin = st[CartwordCircuit.CL + word] - st[CartwordCircuit.CL + rival];
                closest = Math.max(closest, margin);
                overtook |= margin > 0f;
            }
        }
        float w = c.upperAt(CartwordCircuit.CL + word, 0);
        boolean end = CartwordTransferControl.argmax(c, -1) == word && w > s.gammaL();
        int top = CartwordTransferControl.argmax(c, -1);
        return new Result(led, listLed, overtook, end, closest, w - c.upperAt(CartwordCircuit.CL + rival, 0), onsetMargin,
                          c.upperAt(CartwordCircuit.CL + top, 0) > s.gammaL() ? top + 1 : 0, gateError);
    }

    public static void main(String[] a) throws Exception {
        Path out = Path.of(a[0]);
        Files.createDirectories(out);
        var conditions = new ArrayList<Condition>();
        for (String r : new String[] {"D", "A", "P"}) {
            for (float scale : SCALES) {
                for (float onset : CartwordTransferControl.ONSETS) {
                    conditions.add(new Condition(r, scale, onset));
                }
            }
        }
        var trials = new StringBuilder("reading\tscale\tonset\tlever\ttrial\trival_led\tlist_chunk_leads_all\tovertook\ttransfer_state_at_end\tclosest_margin\tend_margin\tonset_margin\twinner_at_end\n");
        var table = new StringBuilder("reading\tscale\tonset\trival_led\tovertook\ttransfer\tled_all_seven\ttransfer_of_those\trestored\tclosest_margin\tcontrol_bottom_up\tcontrol_masking\n");
        double gateError = 0;
        for (var k : conditions) {
            Result[][] r = new Result[LEVER.length][];
            for (int lever = 0; lever < LEVER.length; lever++) {
                int l = lever;
                r[lever] = IntStream.range(0, TRIALS).parallel().mapToObj(i -> run(k, l, i)).toArray(Result[]::new);
                for (int i = 0; i < TRIALS; i++) {
                    Result x = r[lever][i];
                    gateError = Math.max(gateError, x.gateError());
                    trials.append(String.format(Locale.ROOT, "%s\t%s\t%.0f\t%s\t%d\t%b\t%b\t%b\t%b\t%.4f\t%.4f\t%.3e\t%d%n", k.reading(), k.scale(), k.onset(), LEVER[lever], i, x.led(), x.listLed(),
                                                x.overtook(), x.end(), x.closest(), x.margin(), x.onsetMargin(), x.winner()));
                }
            }
            List<Result> led = Arrays.stream(r[NONE]).filter(Result::led).toList();
            List<Result> all = led.stream().filter(Result::listLed).toList();
            String row = String.format(Locale.ROOT, "%s\t%s\t%.0f\t%d\t%d\t%d\t%d\t%d\t%d\t%.3f\t%d\t%d%n", k.reading(), k.scale(), k.onset(), led.size(), led.stream().filter(Result::overtook).count(),
                                       led.stream().filter(Result::end).count(), all.size(), all.stream().filter(Result::end).count(), Arrays.stream(r[NONE]).filter(Result::end).count(),
                                       led.stream().mapToDouble(Result::closest).max().orElse(Double.NaN), Arrays.stream(r[BU]).filter(x -> x.led() && x.end()).count(),
                                       Arrays.stream(r[MASK]).filter(x -> x.led() && x.end()).count());
            table.append(row);
            System.out.print(row);
        }
        table.append(String.format(Locale.ROOT, "# %d trials per condition; largest difference between eq 19 as stepped here at scale 1 and the circuit's own step: %.2e%n", TRIALS, gateError));
        Files.writeString(out.resolve("conditions.tsv"), table.toString());
        Files.writeString(out.resolve("trials.tsv"), trials.toString());
        System.out.printf(Locale.ROOT, "gate check %.2e%n", gateError);
    }
}
