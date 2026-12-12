// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartCapability.Ci;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.hellblazer.lamina.cortical.laminart.LaminartCapability.P_LOWER;
import static com.hellblazer.lamina.cortical.laminart.LaminartCapability.cpLower;
import static com.hellblazer.lamina.cortical.laminart.LaminartCapability.tCi;
import static com.hellblazer.lamina.cortical.laminart.LaminartCapabilityKit.FIRST;
import static com.hellblazer.lamina.cortical.laminart.LaminartCapabilityKit.MAX;

/**
 * lamina-x0u: the recorded verdicts of the kit's older sequential rules (C1, C2a, C2b and the C2b redraw: samples at 12, 24 and 36, with a fixed 95%
 * interval at every look) rescored from their SAMPLE lines under the rule that spends alpha across the looks. No circuit runs. The old verdict is
 * re-derived from the samples first and must equal the one the file records; a block whose old verdict does not re-derive is reported as such.
 *
 * <p>A block that the new rule does not decide at its recorded sample size, short of the cap of 36, is UNDECIDED: the old rule stopped there and
 * the new one would have drawn more samples, which the file does not hold. At the cap an undecided measure is NOT MET, as before.
 *
 * <p>Run: {@code LaminartRuleRescore OUTFILE FILE...}.
 */
final class LaminartRuleRescore {

    private LaminartRuleRescore() {}

    static final String HEADER = "file\tline\tmeasure\tsetting\tn\told\tnew\tdetail";

    record Result(String file, int line, String measure, String setting, String n, String old, String recorded, String neu, String detail) {
        String tsv() { return String.join("\t", file, "" + line, measure, setting, n, old, neu, detail + (old.equals(recorded) ? "" : "; recorded " + recorded + ", re-derived " + old)); }
    }

    private static final Pattern C1_HEAD = Pattern.compile("^C1 stable rest on the kit, setting (.*?) \\[.*");
    private static final Pattern C2A_HEAD = Pattern.compile("^C2a contour completion on a line, kit, setting (.*?) \\[.*");
    private static final Pattern C2B_HEAD = Pattern.compile("^C2b path among distractors, kit, setting (.*?) \\[.*");
    private static final Pattern C2BR_HEAD = Pattern.compile("^C2b redraw.*, kit, setting (.*?) \\[.*");
    private static final Pattern END = Pattern.compile("^(C1|C2a|C2b|C2b redraw(?: \\(.*\\))?) (MET|NOT MET)$");

    static List<Result> scan(Path file) throws IOException {
        List<String> lines = Files.readAllLines(file);
        List<Result> out = new ArrayList<>();
        String measure = null, setting = null;
        int start = 0;
        Map<String, List<double[]>> samples = new LinkedHashMap<>();
        for (int i = 0; i < lines.size(); i++) {
            String l = lines.get(i);
            Matcher m;
            String head = null;
            if ((m = C1_HEAD.matcher(l)).matches()) head = "c1";
            else if ((m = C2A_HEAD.matcher(l)).matches()) head = "c2a";
            else if ((m = C2B_HEAD.matcher(l)).matches()) head = "c2b";
            else if ((m = C2BR_HEAD.matcher(l)).matches()) head = "c2b-redraw";
            if (head != null) {
                measure = head;
                setting = m.group(1);
                start = i + 1;
                samples = new LinkedHashMap<>();
                continue;
            }
            if (measure == null) continue;
            if (l.startsWith("SAMPLE ")) {
                String[] t = l.split(" ");
                switch (measure) {
                    case "c1" -> samples.computeIfAbsent(t[2], k -> new ArrayList<>()).add(new double[] {t[4].equals("pass=true") ? 1 : 0});
                    case "c2a" -> samples.computeIfAbsent("joint", k -> new ArrayList<>()).add(new double[] {t[t.length - 1].equals("pass=true") ? 1 : 0});
                    default -> {
                        if (!t[1].equals("c2b") && !t[1].equals("c2b2") && !t[1].equals("c2b3")) continue;
                        samples.computeIfAbsent("c2b", k -> new ArrayList<>()).add(new double[] {Double.parseDouble(t[4]), Double.parseDouble(t[5]), Double.parseDouble(t[6])});
                    }
                }
            } else if ((m = END.matcher(l)).matches() && endsMeasure(measure, m.group(1))) {
                out.add(finish(file.getFileName().toString(), start, measure, setting, samples, m.group(2)));
                measure = null;
            }
        }
        return out;
    }

    private static boolean endsMeasure(String measure, String end) {
        return switch (measure) {
            case "c1" -> end.equals("C1");
            case "c2a" -> end.equals("C2a");
            case "c2b" -> end.equals("C2b");
            default -> end.startsWith("C2b redraw");
        };
    }

    private static Result finish(String file, int line, String measure, String setting, Map<String, List<double[]>> samples, String recorded) {
        return measure.startsWith("c2b") ? c2b(file, line, measure, setting, samples.get("c2b"), recorded) : proportions(file, line, measure, setting, samples, recorded);
    }

    // ------------------------------------------------------------------ proportions (C1 by family, C2a)

    /** The first look (n, 0 for none) at which the proportion rule decides the family, and its verdict: 1 met, -1 not met. */
    record Family(String name, int n, int pass, int decidedAt, int verdict) {}

    static Family family(String name, List<double[]> rows, int step) {
        int pass = 0, prev = 0;
        for (int n : LaminartCapabilityKit.looks(step)) {
            if (n > rows.size()) break;
            for (int i = prev; i < n; i++) pass += (int) rows.get(i)[0];
            prev = n;
            int v = LaminartCapabilityKit.proportionVerdict(pass, n, step);
            if (v != 0) return new Family(name, rows.size(), pass, n, v);
        }
        int all = 0;
        for (var r : rows) all += (int) r[0];
        return new Family(name, rows.size(), all, 0, 0);
    }

    private static Result proportions(String file, int line, String measure, String setting, Map<String, List<double[]>> samples, String recorded) {
        boolean oldMet = true, anyNotMet = false, allMet = true, undecided = false;
        StringBuilder detail = new StringBuilder(), size = new StringBuilder();
        for (var e : samples.entrySet()) {
            int step = measure.equals("c1") && (e.getKey().equals("offset") || e.getKey().equals("decay")) ? 6 : 12;
            var rows = e.getValue();
            int n = rows.size(), pass = 0;
            for (var r : rows) pass += (int) r[0];
            oldMet &= cpLower(pass, n) >= P_LOWER;
            Family f = family(e.getKey(), rows, step);
            size.append(size.length() == 0 ? "" : "/").append(n);
            if (f.verdict() == 1) detail.append(String.format(Locale.ROOT, "%s met at %d; ", f.name(), f.decidedAt()));
            else if (f.verdict() == -1) {
                anyNotMet = true;
                allMet = false;
                detail.append(String.format(Locale.ROOT, "%s not met at %d (%d of %d); ", f.name(), f.decidedAt(), f.pass(), f.decidedAt()));
            } else {
                allMet = false;
                if (n >= MAX) {
                    anyNotMet = true;
                    detail.append(String.format(Locale.ROOT, "%s undecided at the cap, %d of %d; ", f.name(), f.pass(), n));
                } else {
                    undecided = true;
                    detail.append(String.format(Locale.ROOT, "%s undecided at n = %d (%d passes); ", f.name(), n, f.pass()));
                }
            }
        }
        String neu = anyNotMet ? "NOT MET" : allMet ? "MET" : undecided ? "UNDECIDED" : "NOT MET";
        return new Result(file, line, measure, setting, size.toString(), oldMet ? "MET" : "NOT MET", recorded, neu, detail.toString().trim());
    }

    // ------------------------------------------------------------------ C2b: three paired contrasts, t at 12, 24, 36

    private static Ci[] contrasts(List<double[]> rows, int n, double mult) {
        double[] a = new double[n], p01 = new double[n], p12 = new double[n];
        for (int i = 0; i < n; i++) {
            a[i] = rows.get(i)[0];
            p01[i] = rows.get(i)[0] - rows.get(i)[1];
            p12[i] = rows.get(i)[1] - rows.get(i)[2];
        }
        return new Ci[] {tCi(a, mult), tCi(p01, mult), tCi(p12, mult)};
    }

    private static int verdict(Ci[] c) {
        int worst = 1;
        for (var ci : c) {
            int v = LaminartCapabilityKit.intervalVerdict(ci, 0);
            if (v == -1) return -1;
            if (v == 0) worst = 0;
        }
        return worst;
    }

    private static Result c2b(String file, int line, String measure, String setting, List<double[]> rows, String recorded) {
        int n = rows.size();
        boolean oldMet = verdict(contrasts(rows, n, Double.NaN)) == 1;
        String neu = null, detail = null;
        for (int look = FIRST; look <= n; look += FIRST) {
            int v = verdict(contrasts(rows, look, LaminartCapabilityKit.tBound(look)));
            if (v == 1) {
                neu = "MET";
                detail = "met at n = " + look;
                break;
            }
            if (v == -1) {
                neu = "NOT MET";
                detail = "a contrast reversed at n = " + look;
                break;
            }
        }
        if (neu == null) {
            neu = n >= MAX ? "NOT MET" : "UNDECIDED";
            detail = n >= MAX ? "straddles at the cap" : "undecided at n = " + n;
        }
        return new Result(file, line, measure, setting, "" + n, oldMet ? "MET" : "NOT MET", recorded, neu, detail);
    }

    public static void main(String[] args) throws IOException {
        List<String> out = new ArrayList<>();
        out.add(HEADER);
        for (int i = 1; i < args.length; i++) for (var r : scan(Path.of(args[i]))) out.add(r.tsv());
        Files.write(Path.of(args[0]), out);
        out.forEach(System.out::println);
    }
}
