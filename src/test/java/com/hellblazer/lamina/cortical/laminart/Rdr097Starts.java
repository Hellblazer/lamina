// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.Rdr096BistabilityProbe.Item;
import com.hellblazer.lamina.cortical.laminart.Rdr096BistabilityProbe.Mix;
import com.hellblazer.lamina.cortical.laminart.Rdr096Step0.Model;
import com.hellblazer.lamina.cortical.laminart.Rdr096Step0.Stim;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * RDR-097's start rule: every Phase 2 and Phase 3 run (the modulation check's excepted) is made from rest and from
 * probe starts 1, 2 and 3 of the same stimulus. A start is regenerated, not stored: {@link Rdr096BistabilityProbe#mix}
 * from the fixed seed and the pool of committed converged states (docs/laminart/rdr-096/step0/printed/CENTRE and
 * docs/laminart/rdr-096/probes/bistability/CENTRE), so no lab run is needed to have it. Start 0 (the T+ 1.0 end state)
 * is not used. Attention on and attention off are separate stimuli ({@code FIG4} and {@code FIG4_ATT_OFF}) with their
 * own starts.
 *
 * <p>Counting. A start whose variant weight (the summed weight of the {@code variant:} sources in its mixture: how much
 * of it is the T+ 1.0 end state) is 0.5 or more is run and reported but does not count toward the robust tier. For a
 * criterion that reads several stimuli, start k counts only if it counts on every one. {@link #COUNTING} is the RDR's
 * table, as declared; {@link #counting} derives the same table from summary.txt and the tests check the two agree.
 */
final class Rdr097Starts {

    private Rdr097Starts() {}

    /** A start counts when its variant weight is below this on every stimulus the criterion reads. */
    static final double COUNT_BELOW = .5;

    /**
     * The RDR's counting starts (RDR-097, Start rule): Fig 4 measures 1 to 3; Fig 5 measures 1; G1 2; G2 1 to 3; G3 1
     * and 2. Keyed by {@link Rdr097Measures.Criterion#group}.
     */
    static final Map<String, int[]> COUNTING = Map.of("FIG4", new int[] {1, 2, 3}, "FIG5", new int[] {1}, "G1", new int[] {2},
                                                      "G2", new int[] {1, 2, 3}, "G3", new int[] {1, 2});

    /** The probe starts a run may be made from: 1 to 3. */
    static final int[] PROBE_STARTS = {1, 2, 3};

    /** A run's start: rest, or probe start 1, 2 or 3 of its stimulus. */
    enum Start {
        REST(0), START1(1), START2(2), START3(3);

        private final int index;

        Start(int index) { this.index = index; }

        /** The probe start index (1 to 3); 0 for rest. */
        int index() { return index; }

        boolean probe() { return this != REST; }

        String id() { return name().toLowerCase(Locale.ROOT); }

        static Start ofIndex(int index) {
            for (Start s : values()) if (s.index == index) return s;
            throw new IllegalArgumentException("no start " + index + ": the start rule uses rest and probe starts 1 to 3");
        }

        static Start parse(String id) {
            for (Start s : values()) if (s.id().equals(id)) return s;
            throw new IllegalArgumentException("no start " + id);
        }
    }

    // ---------------------------------------------------------------- summary.txt

    /** One start's line of summary.txt: its seed, the sources and weights it mixed, and its distance from printed-rest. */
    record Line(String stim, int index, long seed, String sources, double startDistance) {
        /** The summed weight of the {@code variant:} sources. */
        double variantWeight() { return variantWeight(sources); }

        static double variantWeight(String sources) {
            double w = 0;
            for (String s : sources.split(",")) {
                if (s.startsWith("variant:")) w += Double.parseDouble(s.substring(s.lastIndexOf('@') + 1));
            }
            return w;
        }
    }

    private static final Pattern STIM = Pattern.compile("CENTRE (\\S+): printed-rest .*");
    private static final Pattern START = Pattern.compile(
        "\\s+start (\\d+) (\\w+) seed (-?\\d+) \\[(.*)] start-distance ([0-9.]+) ->.*");

    /** The CENTRE section of summary.txt, by stimulus then start index. */
    static Map<String, Map<Integer, Line>> summary(Path file) {
        List<String> lines;
        try {
            lines = Files.readAllLines(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        var out = new LinkedHashMap<String, Map<Integer, Line>>();
        String stim = null;
        boolean centre = false;
        for (String l : lines) {
            if (l.startsWith("## ")) {
                centre = l.equals("## CENTRE");
                continue;
            }
            if (!centre) continue;
            Matcher s = STIM.matcher(l);
            if (s.matches()) {
                stim = s.group(1);
                out.put(stim, new LinkedHashMap<>());
                continue;
            }
            Matcher m = START.matcher(l);
            if (m.matches() && stim != null) {
                int index = Integer.parseInt(m.group(1));
                out.get(stim).put(index, new Line(stim, index, Long.parseLong(m.group(3)), m.group(4), Double.parseDouble(m.group(5))));
            }
        }
        return out;
    }

    /** The probe starts that count for a criterion reading {@code stims}: variant weight below 0.5 on every one. */
    static int[] counting(Map<String, Map<Integer, Line>> summary, List<String> stims) {
        var out = new ArrayList<Integer>();
        for (int k : PROBE_STARTS) {
            boolean counts = true;
            for (String stim : stims) {
                var line = summary.get(stim);
                if (line == null || line.get(k) == null) throw new IllegalArgumentException("summary has no start " + k + " of " + stim);
                if (!(line.get(k).variantWeight() < COUNT_BELOW)) counts = false;
            }
            if (counts) out.add(k);
        }
        return out.stream().mapToInt(Integer::intValue).toArray();
    }

    // ---------------------------------------------------------------- regeneration

    private static final Map<String, List<Rdr096BistabilityProbe.Source>> POOLS = new ConcurrentHashMap<>();

    /** The weights and sources of a mixture as summary.txt prints them: {@code name@0.1234,name@0.5678}. */
    static String sourcesText(Mix mix) {
        var sb = new StringBuilder();
        for (int i = 0; i < mix.weights().length; i++) {
            sb.append(i > 0 ? "," : "").append(mix.sources().get(i)).append('@').append(String.format(Locale.ROOT, "%.4f", mix.weights()[i]));
        }
        return sb.toString();
    }

    /**
     * Probe start {@code index} (1 to 3) of {@code stim}, regenerated from the committed pool under the default paths.
     * The pool is read once per stimulus and kept.
     */
    static Mix regenerate(Stim stim, int index) {
        if (index < 1 || index > 3) throw new IllegalArgumentException("probe start " + index + ": the start rule uses 1 to 3, start 0 is not used");
        var pool = POOLS.computeIfAbsent(stim.name(), n -> Rdr096BistabilityProbe.pool(item(stim, index), Rdr096BistabilityProbe.ROOT,
                                                                                         Rdr096Step0.ROOT, Model.REAL));
        return Rdr096BistabilityProbe.mix(stim.name(), index, pool);
    }

    private static Item item(Stim stim, int index) { return new Item(Bin.CENTRE, stim, index); }

    /** {@code restEq} (the setting's copy at rest on the stimulus) with the state of {@code mix}; C and the equilibria are rebuilt. */
    static LaminartEquations withStart(LaminartEquations restEq, Mix mix) {
        return Rdr096BistabilityProbe.withState(restEq, mix.state());
    }

    /**
     * The start's own V1 readout distance from the committed printed-from-rest readout, at the compared cells: the
     * {@code start-distance} of summary.txt.
     */
    static double startDistance(Stim stim, int index, Mix mix) {
        Item item = item(stim, index);
        var eq = Rdr096BistabilityProbe.randomStart(item, mix, Model.REAL);
        var rest = Rdr096BistabilityProbe.rest(item.printed(), Rdr096Step0.ROOT);
        return Rdr096BistabilityProbe.diff(stim.name(), Model.REAL.readout(item.printed(), eq), rest.readout());
    }
}
