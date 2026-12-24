// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Cross-circuit couplings in the cortical sources (lamina-tj7.4, first part). {@link CorticalStructureTest} checks one circuit's layers;
 * the joins between circuits are hand-written operator splits that bypass the kit's {@code Projection}, so its rules do not see them.
 * Three rules, each fed by a data file in docs/junctions (docs/junctions/README.md says what the columns mean):
 *
 * <ol>
 *   <li>A class that reaches two or more circuit packages is a junction and has a row in junctions.tsv.</li>
 *   <li>An element write into an array that is not the junction's own, in a junction class, is listed in outside-writes.tsv.</li>
 *   <li>The shunting form with an array operand, {@code (a - b[i]) *}, anywhere but {@code Kernels}, is listed in outside-writes.tsv.</li>
 * </ol>
 *
 * Each data file lists today's tree. A new violation, and a listed entry that the source no longer holds, both fail. Entries are matched by
 * class and whitespace-free line content, never by line number, so edits elsewhere in a file do not disturb them.
 */
class JunctionStructureTest {

    static final Path MAIN = Path.of("src/main/java/com/hellblazer/lamina/cortical");
    static final Path DATA = Path.of("docs/junctions");

    /** The circuit packages; kernel, pathway, layer, module and learning are the kit and do not count. */
    static final Set<String> CIRCUITS = Set.of("cartword", "listparse", "kg14", "laminart", "lightness", "fillingin", "match", "store", "artphone");

    static final List<String> JUNCTION_COLUMNS = List.of("id", "class", "upstream_state", "upstream_paper", "downstream_term",
                                                         "downstream_paper", "signal_band", "range", "time_base", "status", "bead",
                                                         "anchor", "source");
    static final List<String> LISTING_COLUMNS = List.of("rule", "class", "line", "count", "state", "reason", "bead");
    static final Set<String> STATUSES = Set.of("matched", "mismatched", "switch-by-design", "not checked");
    static final String WRITE = "write", SHUNT = "shunt";

    // ------------------------------------------------------------------ the tree

    @Test
    void everyClassJoiningTwoCircuitsIsADeclaredJunction() throws IOException {
        var code = load(MAIN);
        var rows = readTable(DATA.resolve("junctions.tsv"));
        var junctions = junctions(code);
        assertTrue(code.size() >= 50, "the rule examined only " + code.size() + " sources");
        assertTrue(junctions.size() >= 1, "the rule met only " + junctions.size() + " junction classes");
        var problems = checkJunctions(junctions, code, rows);
        assertTrue(problems.isEmpty(), "junction declarations:\n" + String.join("\n", problems));
    }

    @Test
    void everyWriteIntoAnotherCircuitsStateIsListed() throws IOException {
        var code = load(MAIN);
        var listing = readTable(DATA.resolve("outside-writes.tsv"));
        var junctions = junctions(code);
        var found = outsideWrites(code, junctions.keySet());
        assertTrue(found.values().stream().mapToInt(Integer::intValue).sum() >= 1,
                   "the rule met only " + found.size() + " distinct outside writes");
        var problems = checkListing(WRITE, found, listing);
        assertTrue(problems.isEmpty(), "outside writes:\n" + String.join("\n", problems));
    }

    @Test
    void everyShuntingFormWithAnArrayOperandIsListed() throws IOException {
        var code = load(MAIN);
        var listing = readTable(DATA.resolve("outside-writes.tsv"));
        var found = shuntHits(code);
        assertTrue(found.values().stream().mapToInt(Integer::intValue).sum() >= 1,
                   "the rule met only " + found.size() + " distinct shunting forms with an array operand");
        var problems = checkListing(SHUNT, found, listing);
        assertTrue(problems.isEmpty(), "shunting forms:\n" + String.join("\n", problems));
    }

    // ------------------------------------------------------------------ the rules can fail

    @Test
    void junctionDetectionCountsCircuitPackagesAndNotTheKit() {
        var code = Map.of(
                "listparse/Joined.java", "package x;\nimport com.hellblazer.lamina.cortical.kg14.Kg14Params;\nclass Joined {}\n",
                "listparse/Alone.java", "package x;\nimport com.hellblazer.lamina.cortical.kernel.Kernels;\nimport com.hellblazer.lamina.cortical.pathway.Term;\nclass Alone {}\n",
                "listparse/Kit.java", "package x;\nimport com.hellblazer.lamina.cortical.listparse.Other;\nimport com.hellblazer.lamina.cortical.module.CorticalModule;\nclass Kit {}\n",
                "module/Hub.java", "package x;\nimport com.hellblazer.lamina.cortical.kg14.Kg14Params;\nimport com.hellblazer.lamina.cortical.match.MatchParams;\nclass Hub {}\n",
                "module/Single.java", "package x;\nimport com.hellblazer.lamina.cortical.kg14.Kg14Params;\nclass Single {}\n",
                "fillingin/Qualified.java", "package x;\nclass Qualified { com.hellblazer.lamina.cortical.laminart.LaminartCircuit c; }\n",
                "fillingin/Mentioned.java", "package x;\n/** {@link com.hellblazer.lamina.cortical.laminart.LaminartCircuit} */\n// com.hellblazer.lamina.cortical.lightness.Foo\nclass Mentioned {}\n");
        var stripped = stripAll(code);
        assertEquals(Set.of("listparse.Joined", "module.Hub", "fillingin.Qualified"), junctions(stripped).keySet());
    }

    @Test
    void anUndeclaredJunctionIsCaught() {
        var code = stripAll(Map.of("listparse/Joined.java", "import com.hellblazer.lamina.cortical.kg14.Kg14Params;\nclass Joined { int anchor; }\n"));
        var problems = checkJunctions(junctions(code), code, table(JUNCTION_COLUMNS, List.of()));
        assertEquals(1, problems.size(), problems.toString());
        assertTrue(problems.get(0).contains("listparse.Joined") && problems.get(0).contains("no row"), problems.get(0));
    }

    @Test
    void aStaleJunctionRowIsCaught() {
        var code = stripAll(Map.of("listparse/Joined.java", "import com.hellblazer.lamina.cortical.kg14.Kg14Params;\nclass Joined { int anchor; }\n",
                                   "listparse/Plain.java", "class Plain { int anchor; }\n"));
        var junctions = junctions(code);
        var good = junctionRow("J1", "listparse.Joined", "mismatched", "lamina-tj7.4", "intanchor;");
        assertEquals(List.of(), checkJunctions(junctions, code, table(JUNCTION_COLUMNS, List.of(good))));
        // the class stopped being a junction, or was removed
        var notJunction = junctionRow("J2", "listparse.Plain", "matched", "none", "intanchor;");
        var gone = junctionRow("J3", "listparse.Gone", "matched", "none", "x");
        var problems = checkJunctions(junctions, code, table(JUNCTION_COLUMNS, List.of(good, notJunction, gone)));
        assertEquals(2, problems.size(), problems.toString());
        assertTrue(problems.stream().anyMatch(p -> p.contains("listparse.Plain") && p.contains("not a junction")), problems.toString());
        assertTrue(problems.stream().anyMatch(p -> p.contains("listparse.Gone") && p.contains("not a junction")), problems.toString());
        // the coupling the row describes was edited away
        var moved = junctionRow("J1", "listparse.Joined", "mismatched", "lamina-tj7.4", "kernels.hill(c,3,h);");
        problems = checkJunctions(junctions, code, table(JUNCTION_COLUMNS, List.of(moved)));
        assertEquals(1, problems.size(), problems.toString());
        assertTrue(problems.get(0).contains("anchor"), problems.get(0));
    }

    @Test
    void aMalformedJunctionRowIsCaught() {
        var code = stripAll(Map.of("listparse/Joined.java", "import com.hellblazer.lamina.cortical.kg14.Kg14Params;\nclass Joined { int anchor; }\n"));
        var junctions = junctions(code);
        var badStatus = junctionRow("J1", "listparse.Joined", "fine", "none", "intanchor;");
        var noBead = junctionRow("J1", "listparse.Joined", "mismatched", "none", "intanchor;");
        var noReason = junctionRow("J1", "listparse.Joined", "switch-by-design", "none", "intanchor;");
        var noRange = junctionRow("J1", "listparse.Joined", "matched", "none", "intanchor;");
        noRange.put("range", "about .2");
        var blank = junctionRow("J1", "listparse.Joined", "matched", "none", "intanchor;");
        blank.put("upstream_paper", " ");
        for (var row : List.of(badStatus, noBead, noReason, noRange, blank)) {
            assertFalse(checkJunctions(junctions, code, table(JUNCTION_COLUMNS, List.of(row))).isEmpty(), row.toString());
        }
        var twice = checkJunctions(junctions, code, table(JUNCTION_COLUMNS, List.of(junctionRow("J1", "listparse.Joined", "matched", "none", "intanchor;"),
                                                                                  junctionRow("J1", "listparse.Joined", "matched", "none", "intanchor;"))));
        assertTrue(twice.stream().anyMatch(p -> p.contains("twice")), twice.toString());
        var reason = junctionRow("J1", "listparse.Joined", "switch-by-design", "none", "intanchor;");
        reason.put("signal_band", "step by design; reason: RDR-102 design");
        assertEquals(List.of(), checkJunctions(junctions, code, table(JUNCTION_COLUMNS, List.of(reason))));
    }

    @Test
    void aWriteIntoAnotherCircuitsStateIsFoundAndAnOwnArrayIsNot() {
        String src = """
                import com.hellblazer.lamina.cortical.kg14.Kg14Circuit;
                class Joined {
                    private final float[] gate = new float[4];
                    private final float[] held;
                    Joined() { held = new float[4]; }
                    void run(Kg14Circuit kg, float[] given, float dt) {
                        float[] own = new float[4], also = new float[4];
                        float[][] grid = new float[2][2];
                        float[] c = kg.upper().state();
                        own[0] = 1f; also[1] += dt; grid[0][1] = dt; gate[2] -= dt; this.held[3] *= dt;
                        c[1] += dt;
                        c[2] = 0f;
                        given[3]++;
                        grid[1] = new float[2];
                        if (c[0] == given[0] || c[0] <= given[1]) { own[2] = c[3]; }
                        for (int i = 0; i < 4; i++) c[i] -= dt * given[i];
                    }
                }
                """;
        var code = stripAll(Map.of("listparse/Joined.java", src));
        var found = outsideWrites(code, junctions(code).keySet());
        assertEquals(Map.of("listparse.Joined\tc[1]+=dt;", 1,
                            "listparse.Joined\tc[2]=0f;", 1,
                            "listparse.Joined\tgiven[3]++;", 1,
                            "listparse.Joined\tfor(inti=0;i<4;i++)c[i]-=dt*given[i];", 1), found);
    }

    @Test
    void writesAreClassifiedByTheNearestDeclarationAndMemberWritesCount() {
        String src = """
                import com.hellblazer.lamina.cortical.kg14.Kg14Circuit;
                class Joined {
                    float[] own(int n) { float[] m = new float[n]; m[0] = 1f; return m; }
                    void helper(float[] m, float[][] rows, Trace trace) {
                        m[0] = 2f;
                        for (float[] r : rows) r[0] = 0f;
                        trace.cued[1][2] = 3f;
                    }
                    void again() {
                        float[] w = kg().state();
                        float[] w2 = new float[2];
                        w2[0] = 1f;
                        w[1] = 4f;
                    }
                }
                """;
        var code = stripAll(Map.of("listparse/Joined.java", src));
        var found = outsideWrites(code, junctions(code).keySet());
        assertEquals(Map.of("listparse.Joined\tm[0]=2f;", 1,
                            "listparse.Joined\tfor(float[]r:rows)r[0]=0f;", 1,
                            "listparse.Joined\ttrace.cued[1][2]=3f;", 1,
                            "listparse.Joined\tw[1]=4f;", 1), found);
    }

    @Test
    void writesOutsideJunctionClassesAreNotThisRulesConcern() {
        var code = stripAll(Map.of("kg14/Own.java", "import com.hellblazer.lamina.cortical.kernel.Kernels;\nclass Own { void f(float[] c) { c[0] += 1f; } }\n"));
        assertEquals(Map.of(), outsideWrites(code, junctions(code).keySet()));
    }

    @Test
    void anUnlistedOutsideWriteAndAStaleListingAreBothCaught() {
        String src = "import com.hellblazer.lamina.cortical.kg14.Kg14Circuit;\nclass Joined {\n  void f(float[] c, float dt) {\n    c[1] += dt;\n    c[1] += dt;\n  }\n}\n";
        var code = stripAll(Map.of("listparse/Joined.java", src));
        var found = outsideWrites(code, junctions(code).keySet());
        assertEquals(Map.of("listparse.Joined\tc[1]+=dt;", 2), found);
        var two = listingRow(WRITE, "listparse.Joined", "c[1]+=dt;", "2");
        assertEquals(List.of(), checkListing(WRITE, found, table(LISTING_COLUMNS, List.of(two))));
        // a new write
        assertFalse(checkListing(WRITE, found, table(LISTING_COLUMNS, List.of())).isEmpty());
        // one more of the same line than listed, one fewer than listed
        var one = listingRow(WRITE, "listparse.Joined", "c[1]+=dt;", "1");
        var three = listingRow(WRITE, "listparse.Joined", "c[1]+=dt;", "3");
        assertTrue(checkListing(WRITE, found, table(LISTING_COLUMNS, List.of(one))).get(0).contains("count"));
        assertTrue(checkListing(WRITE, found, table(LISTING_COLUMNS, List.of(three))).get(0).contains("count"));
        // a listed write the source no longer holds
        var gone = listingRow(WRITE, "listparse.Joined", "c[7]-=dt;", "1");
        var problems = checkListing(WRITE, found, table(LISTING_COLUMNS, List.of(two, gone)));
        assertEquals(1, problems.size(), problems.toString());
        assertTrue(problems.get(0).contains("stale"), problems.get(0));
        // a row of the other rule does not cover this one
        var shunt = listingRow(SHUNT, "listparse.Joined", "c[1]+=dt;", "2");
        assertFalse(checkListing(WRITE, found, table(LISTING_COLUMNS, List.of(shunt))).isEmpty());
        // editing elsewhere in the file (blank lines, indentation, a comment) leaves the match intact
        String edited = "// SPDX\nimport com.hellblazer.lamina.cortical.kg14.Kg14Circuit;\n\n\nclass Joined {\n void g() {}\n\n  void f(float[] c, float dt) {\n        c[1]   +=   dt; // note\n  c[1] += dt;\n  }\n}\n";
        var after = stripAll(Map.of("listparse/Joined.java", edited));
        assertEquals(List.of(), checkListing(WRITE, outsideWrites(after, junctions(after).keySet()), table(LISTING_COLUMNS, List.of(two))));
    }

    @Test
    void theShuntingFormWithAnArrayOperandIsFound() {
        String src = """
                class S {
                    void f(float[] c, float[] y, float[] v, float floor, float vi, float dt, int at) {
                        c[at] += dt * (1f - c[at]);
                        y[at] += dt * (1f - y[at]) * dt;
                        c[at] += ((1f - c[at]) * dt - (c[at] + floor) * dt);
                        float a = (vi - v[at]) * dt;
                        float b = (v[at] - vi) * dt;
                        float d = (1f - dt) * dt;
                        float e = dt * (1f - dt);
                        float g = Math.abs(vi - v[at]) * dt;
                        float h = (vi - v[at]);
                        float k = (vi - v[at + c[0] > 0 ? 1 : 0]) * dt;
                        c[at] *= (1f - c[at]);
                        float m = (vi - v[at]) * 3; // (vi - v[at]) * dt in a comment
                        float n = "(vi - v[at]) * dt".length();
                    }
                }
                """;
        var code = stripAll(Map.of("listparse/S.java", src, "kernel/Kernels.java", "class K { float f(float[] c, int at) { return (1f - c[at]) * 2f; } }\n"));
        var found = shuntHits(code);
        assertEquals(Map.of("listparse.S\tc[at]+=dt*(1f-c[at]);", 1,
                            "listparse.S\ty[at]+=dt*(1f-y[at])*dt;", 1,
                            "listparse.S\tc[at]+=((1f-c[at])*dt-(c[at]+floor)*dt);", 1,
                            "listparse.S\tfloata=(vi-v[at])*dt;", 1,
                            "listparse.S\tfloatb=(v[at]-vi)*dt;", 1,
                            "listparse.S\tfloatk=(vi-v[at+c[0]>0?1:0])*dt;", 1,
                            "listparse.S\tc[at]*=(1f-c[at]);", 1,
                            "listparse.S\tfloatm=(vi-v[at])*3;", 1), found);
    }

    @Test
    void anUnlistedShuntingFormAndAStaleListingAreBothCaught() {
        var code = stripAll(Map.of("listparse/S.java", "class S {\n  void f(float[] c, int at) {\n    c[at] += 2f * (1f - c[at]);\n  }\n}\n"));
        var found = shuntHits(code);
        assertEquals(1, found.size());
        var row = listingRow(SHUNT, "listparse.S", "c[at]+=2f*(1f-c[at]);", "1");
        assertEquals(List.of(), checkListing(SHUNT, found, table(LISTING_COLUMNS, List.of(row))));
        assertFalse(checkListing(SHUNT, found, table(LISTING_COLUMNS, List.of())).isEmpty());
        var gone = checkListing(SHUNT, Map.of(), table(LISTING_COLUMNS, List.of(row)));
        assertEquals(1, gone.size());
        assertTrue(gone.get(0).contains("stale"), gone.get(0));
        var noReason = listingRow(SHUNT, "listparse.S", "c[at]+=2f*(1f-c[at]);", "1");
        noReason.put("reason", "");
        assertFalse(checkListing(SHUNT, found, table(LISTING_COLUMNS, List.of(noReason))).isEmpty());
    }

    @Test
    void theStripperDropsCommentsAndKeepsLineStructure() {
        String src = "a /* x\n y */ b // z\n\"q//r\" 'c' '\"' d\n/** e */ f\n";
        assertEquals("a \n  b \n\"\" ' ' ' ' d\n  f\n", strip(src));
    }

    // ------------------------------------------------------------------ the rules

    /** Source text of each .java file under {@code root}, comments removed and string literals emptied, keyed by path below root. */
    static Map<String, String> load(Path root) throws IOException {
        var out = new TreeMap<String, String>();
        try (Stream<Path> s = Files.walk(root)) {
            for (Path p : s.filter(q -> q.toString().endsWith(".java")).sorted().toList()) {
                out.put(root.relativize(p).toString().replace('\\', '/'), strip(Files.readString(p)));
            }
        }
        return out;
    }

    static Map<String, String> stripAll(Map<String, String> raw) {
        var out = new TreeMap<String, String>();
        raw.forEach((k, v) -> out.put(k, strip(v)));
        return out;
    }

    /** {@code listparse/ResonantList.java} as {@code listparse.ResonantList}. */
    static String className(String rel) {
        return rel.substring(0, rel.length() - ".java".length()).replace('/', '.');
    }

    static String packageOf(String rel) {
        int s = rel.indexOf('/');
        return s < 0 ? "" : rel.substring(0, s);
    }

    static final Pattern CIRCUIT_REFERENCE = Pattern.compile("com\\.hellblazer\\.lamina\\.cortical\\.(\\w+)\\.");

    /** The classes that reach two or more circuit packages (own package, imports, qualified names), each with its packages. */
    static Map<String, Set<String>> junctions(Map<String, String> code) {
        var out = new TreeMap<String, Set<String>>();
        for (var e : code.entrySet()) {
            var pkgs = new TreeSet<String>();
            if (CIRCUITS.contains(packageOf(e.getKey()))) pkgs.add(packageOf(e.getKey()));
            Matcher m = CIRCUIT_REFERENCE.matcher(e.getValue());
            while (m.find()) if (CIRCUITS.contains(m.group(1))) pkgs.add(m.group(1));
            if (pkgs.size() >= 2) out.put(className(e.getKey()), pkgs);
        }
        return out;
    }

    static String squash(String s) {
        return s.replaceAll("\\s+", "");
    }

    static List<String> checkJunctions(Map<String, Set<String>> junctions, Map<String, String> code, Table rows) {
        var problems = new ArrayList<String>();
        if (!rows.header.equals(JUNCTION_COLUMNS)) {
            problems.add("junctions.tsv header is " + rows.header + ", not " + JUNCTION_COLUMNS);
            return problems;
        }
        var byClass = new LinkedHashMap<String, String>();
        for (var f : code.entrySet()) byClass.put(className(f.getKey()), squash(f.getValue()));
        var seen = new TreeSet<String>();
        var ids = new TreeSet<String>();
        for (var r : rows.rows) {
            String id = r.get("id"), cls = r.get("class");
            for (var c : JUNCTION_COLUMNS) {
                if (r.get(c).isBlank()) problems.add(id + ": column " + c + " is blank");
            }
            if (!ids.add(id)) problems.add(id + ": the id appears twice");
            if (!STATUSES.contains(r.get("status"))) problems.add(id + ": status '" + r.get("status") + "' is not one of " + new TreeSet<>(STATUSES));
            if (r.get("status").equals("mismatched") && !r.get("bead").matches("lamina-[\\w.]+")) {
                problems.add(id + ": a mismatched row names the bead that carries it, not '" + r.get("bead") + "'");
            }
            if (r.get("status").equals("switch-by-design") && !r.get("signal_band").contains("reason:")) {
                problems.add(id + ": a switch by design cites its reason in signal_band as 'reason: ...'");
            }
            for (String part : r.get("range").split(";")) {
                String claim = part.strip();
                if (claim.startsWith("measured:") && !claim.matches(".*(docs/|RDR-\\d).*")) {
                    problems.add(id + ": a measured range names the tracked record that measured it (docs/... or an RDR): '" + claim + "'");
                }
            }
            if (!r.get("range").contains("measured") && !r.get("range").contains("computed")) {
                problems.add(id + ": range says neither 'measured' (with its record), 'not measured' nor 'computed'");
            }
            if (!r.get("time_base").contains("ms per unit") && !r.get("time_base").contains("none stated")) {
                problems.add(id + ": time_base gives ms per unit or says 'none stated'");
            }
            if (!junctions.containsKey(cls)) {
                problems.add(id + ": " + cls + " is not a junction class in the tree (removed, renamed, or it no longer reaches two circuits)");
                continue;
            }
            seen.add(cls);
            if (!byClass.get(cls).contains(squash(r.get("anchor")))) {
                problems.add(id + ": anchor '" + r.get("anchor") + "' is not in " + cls + " (the coupling the row describes moved or was edited)");
            }
        }
        for (var j : junctions.entrySet()) {
            if (!seen.contains(j.getKey())) problems.add(j.getKey() + " reaches " + j.getValue() + " and has no row in junctions.tsv");
        }
        return problems;
    }

    // ---- element writes

    /** Element write at {@code at} in the stripped text: the array's base name, and whether it is a member of another object. */
    record Write(String base, boolean member, int at) {}

    static final Pattern CHAIN = Pattern.compile("(?<![\\w$.])((?:this\\.)?[A-Za-z_$][\\w$]*(?:\\.[A-Za-z_$][\\w$]*)*)\\s*(?=\\[)");
    static final Pattern ASSIGN = Pattern.compile("\\s*(?:(?:<<|>>>|>>|[-+*/%&|^])?=(?!=)|\\+\\+|--)");

    static List<Write> writes(String t) {
        var out = new ArrayList<Write>();
        Matcher m = CHAIN.matcher(t);
        while (m.find()) {
            int p = m.end();
            boolean bracketed = false;
            while (p < t.length() && t.charAt(p) == '[') {
                int close = closing(t, p);
                if (close < 0) break;
                p = close + 1;
                bracketed = true;
                while (p < t.length() && Character.isWhitespace(t.charAt(p)) && p + 1 < t.length() && t.charAt(p + 1) == '[') p++;
            }
            if (!bracketed) continue;
            Matcher a = ASSIGN.matcher(t).region(p, t.length());
            if (!a.lookingAt()) continue;
            if (a.group().strip().equals("=")) {
                int q = a.end();
                while (q < t.length() && Character.isWhitespace(t.charAt(q))) q++;
                if (t.startsWith("new", q) && q + 3 < t.length() && !Character.isJavaIdentifierPart(t.charAt(q + 3))) {
                    continue; // an allocation of a row, not a state write
                }
            }
            String chain = m.group(1);
            if (chain.startsWith("this.")) chain = chain.substring("this.".length());
            boolean member = chain.contains(".");
            out.add(new Write(member ? chain.substring(0, chain.indexOf('.')) : chain, member, m.start(1)));
        }
        return out;
    }

    /** Index of the bracket that closes the one at {@code open}, or -1. */
    static int closing(String t, int open) {
        int depth = 0;
        for (int i = open; i < t.length(); i++) {
            char c = t.charAt(i);
            if (c == '[') depth++;
            if (c == ']' && --depth == 0) return i;
        }
        return -1;
    }

    /** A declared array name; {@code own} when the class itself allocates it ({@code = new ...}, {@code = {...}}, or a declaration assigned later). */
    record Decl(String name, int at, boolean own) {}

    static final Pattern ARRAY_TYPE = Pattern.compile("\\b(?:float|double|int|long|short|byte|char|boolean)(?:\\s*\\[\\s*\\])+\\s*");
    static final Pattern DECLARATOR = Pattern.compile("\\s*([A-Za-z_$][\\w$]*)");
    static final Pattern PARAMETER_AHEAD = Pattern.compile("\\s*(?:final\\s+)?[A-Za-z_$][\\w$.<>\\[\\]]*\\s+[A-Za-z_$]");

    static List<Decl> declarations(String t) {
        var out = new ArrayList<Decl>();
        Matcher ty = ARRAY_TYPE.matcher(t);
        int from = 0;
        while (from < t.length() && ty.find(from)) {
            int p = ty.end();
            from = p;
            while (true) {
                Matcher id = DECLARATOR.matcher(t).region(p, t.length());
                if (!id.lookingAt()) break;
                String name = id.group(1);
                int at = id.start(1);
                p = id.end();
                while (p < t.length() && Character.isWhitespace(t.charAt(p))) p++;
                if (p >= t.length()) break;
                char ch = t.charAt(p);
                boolean own, more = false;
                if (ch == '=') {
                    int q = p + 1;
                    while (q < t.length() && Character.isWhitespace(t.charAt(q))) q++;
                    own = (t.startsWith("new", q) && q + 3 < t.length() && !Character.isJavaIdentifierPart(t.charAt(q + 3))) || t.charAt(q) == '{';
                    p = endOfInitializer(t, q);
                    ch = p < t.length() ? t.charAt(p) : ';';
                    more = ch == ',' && !PARAMETER_AHEAD.matcher(t).region(p + 1, t.length()).lookingAt();
                } else if (ch == ';') {
                    own = true;
                } else if (ch == ',') {
                    more = !PARAMETER_AHEAD.matcher(t).region(p + 1, t.length()).lookingAt();
                    own = more;
                } else {
                    own = false; // a parameter (')'), an enhanced for (':'), or anything the class did not allocate
                }
                out.add(new Decl(name, at, own));
                if (!more) break;
                p++;
            }
            from = Math.max(from, p);
        }
        return out;
    }

    /** Index of the ',', ';' or unbalanced ')' that ends the initializer starting at {@code p}. */
    static int endOfInitializer(String t, int p) {
        int depth = 0;
        for (int i = p; i < t.length(); i++) {
            char c = t.charAt(i);
            if (c == '(' || c == '[' || c == '{') depth++;
            else if (c == ')' || c == ']' || c == '}') {
                if (depth == 0) return i;
                depth--;
            } else if (depth == 0 && (c == ',' || c == ';')) return i;
        }
        return t.length();
    }

    static String lineAt(String t, int off) {
        int a = t.lastIndexOf('\n', off - 1) + 1, b = t.indexOf('\n', off);
        return squash(t.substring(a, b < 0 ? t.length() : b));
    }

    /**
     * Element writes in junction classes into arrays the class does not allocate: a {@code .state()} alias of a kit module, a method
     * parameter, a loop variable over someone's rows, a member of another object. Key: class, a tab, the whitespace-free line.
     */
    static Map<String, Integer> outsideWrites(Map<String, String> code, Set<String> junctionClasses) {
        var out = new TreeMap<String, Integer>();
        for (var e : code.entrySet()) {
            String cls = className(e.getKey());
            if (!junctionClasses.contains(cls)) continue;
            String t = e.getValue();
            var decls = declarations(t);
            for (var w : writes(t)) {
                boolean own = false;
                if (!w.member()) {
                    Decl nearest = null, first = null;
                    for (var d : decls) {
                        if (!d.name().equals(w.base())) continue;
                        if (first == null) first = d;
                        if (d.at() < w.at()) nearest = d;
                    }
                    Decl d = nearest != null ? nearest : first;
                    own = d != null && d.own();
                }
                if (!own) out.merge(cls + "\t" + lineAt(t, w.at()), 1, Integer::sum);
            }
        }
        return out;
    }

    /** All element writes (own or not) in junction classes, to show the rule met input it classified. */
    static int allWrites(Map<String, String> code, Set<String> junctionClasses) {
        int n = 0;
        for (var e : code.entrySet()) if (junctionClasses.contains(className(e.getKey()))) n += writes(e.getValue()).size();
        return n;
    }

    // ---- the shunting form

    static final String OPERAND = "[\\w.]+(?:\\[(?:[^\\[\\]]|\\[[^\\]]*\\])*\\])*";
    static final Pattern PAIR = Pattern.compile("\\(\\s*(" + OPERAND + ")\\s*([-+])\\s*(" + OPERAND + ")\\s*\\)");

    /**
     * Lines with {@code (a - b) *}, {@code (a + b) *}, {@code * (a - b)}, {@code *= (a - b)} or {@code * (a + b)} in which an operand is an array element,
     * outside {@code kernel/Kernels.java}, the one owner of the shunting form. A call such as {@code Math.abs(a - b[i]) *} is not the form.
     */
    static Map<String, Integer> shuntHits(Map<String, String> code) {
        var out = new TreeMap<String, Integer>();
        for (var e : code.entrySet()) {
            if (e.getKey().equals("kernel/Kernels.java")) continue;
            for (String line : e.getValue().split("\n")) {
                Matcher m = PAIR.matcher(line);
                boolean hit = false;
                while (m.find() && !hit) {
                    if (!m.group(1).contains("[") && !m.group(3).contains("[")) continue;
                    int b = m.start() - 1;
                    while (b >= 0 && line.charAt(b) == ' ') b--;
                    if (b >= 0 && (Character.isJavaIdentifierPart(line.charAt(b)) || line.charAt(b) == '.')
                            && !line.substring(0, b + 1).matches(".*\\b(?:return|else|case|yield|throw)")) continue; // a call, not a keyword
                    boolean before = b >= 0 && (line.charAt(b) == '*' && (b == 0 || line.charAt(b - 1) != '*')
                                                || line.charAt(b) == '=' && b > 0 && line.charAt(b - 1) == '*');
                    int a = m.end();
                    while (a < line.length() && line.charAt(a) == ' ') a++;
                    boolean after = a < line.length() && line.charAt(a) == '*' && (a + 1 >= line.length() || line.charAt(a + 1) != '=');
                    hit = before || after;
                }
                if (hit) out.merge(className(e.getKey()) + "\t" + squash(line), 1, Integer::sum);
            }
        }
        return out;
    }

    // ---- listings

    static List<String> checkListing(String rule, Map<String, Integer> found, Table listing) {
        var problems = new ArrayList<String>();
        if (!listing.header.equals(LISTING_COLUMNS)) {
            problems.add("outside-writes.tsv header is " + listing.header + ", not " + LISTING_COLUMNS);
            return problems;
        }
        var listed = new TreeMap<String, Integer>();
        for (var r : listing.rows) {
            if (!r.get("rule").equals(WRITE) && !r.get("rule").equals(SHUNT)) {
                problems.add(r.get("class") + " " + r.get("line") + ": rule '" + r.get("rule") + "' is " + WRITE + " or " + SHUNT);
            }
            if (!r.get("rule").equals(rule)) continue;
            for (var c : LISTING_COLUMNS) {
                if (r.get(c).isBlank()) problems.add(r.get("class") + " " + r.get("line") + ": column " + c + " is blank");
            }
            int count;
            try {
                count = Integer.parseInt(r.get("count").strip());
            } catch (NumberFormatException x) {
                problems.add(r.get("class") + " " + r.get("line") + ": count '" + r.get("count") + "' is not a number");
                continue;
            }
            if (listed.put(r.get("class") + "\t" + squash(r.get("line")), count) != null) {
                problems.add(r.get("class") + " " + r.get("line") + ": listed twice for rule " + rule);
            }
        }
        for (var f : found.entrySet()) {
            Integer n = listed.get(f.getKey());
            String shown = f.getKey().replace('\t', ' ');
            if (n == null) problems.add(rule + " not listed: " + shown + (f.getValue() > 1 ? " (x" + f.getValue() + ")" : ""));
            else if (!n.equals(f.getValue())) problems.add(rule + " count differs: " + shown + " is listed " + n + " times, the source has " + f.getValue());
        }
        for (var l : listed.keySet()) {
            if (!found.containsKey(l)) problems.add(rule + " stale: " + l.replace('\t', ' ') + " is listed and the source no longer holds it");
        }
        return problems;
    }

    // ---- tables and the stripper

    record Table(List<String> header, List<Map<String, String>> rows) {}

    static Table readTable(Path p) throws IOException {
        var lines = Files.readAllLines(p).stream().filter(l -> !l.isBlank() && !l.startsWith("#")).toList();
        assertFalse(lines.isEmpty(), p + " is empty");
        var header = List.of(lines.get(0).split("\t", -1));
        var rows = new ArrayList<Map<String, String>>();
        for (int i = 1; i < lines.size(); i++) {
            var cells = lines.get(i).split("\t", -1);
            assertEquals(header.size(), cells.length, p + " row " + i + " has " + cells.length + " columns, not " + header.size() + ": " + lines.get(i));
            var row = new LinkedHashMap<String, String>();
            for (int c = 0; c < cells.length; c++) row.put(header.get(c), cells[c].strip());
            rows.add(row);
        }
        return new Table(header, rows);
    }

    static Table table(List<String> header, List<Map<String, String>> rows) {
        return new Table(header, rows);
    }

    static Map<String, String> junctionRow(String id, String cls, String status, String bead, String anchor) {
        var r = new LinkedHashMap<String, String>();
        r.put("id", id);
        r.put("class", cls);
        r.put("upstream_state", "state");
        r.put("upstream_paper", "paper");
        r.put("downstream_term", "term");
        r.put("downstream_paper", "paper");
        r.put("signal_band", "band");
        r.put("range", "computed");
        r.put("time_base", "none stated");
        r.put("status", status);
        r.put("bead", bead);
        r.put("anchor", anchor);
        r.put("source", "record");
        return r;
    }

    static Map<String, String> listingRow(String rule, String cls, String line, String count) {
        var r = new LinkedHashMap<String, String>();
        r.put("rule", rule);
        r.put("class", cls);
        r.put("line", line);
        r.put("count", count);
        r.put("state", "state");
        r.put("reason", "reason");
        r.put("bead", "none");
        return r;
    }

    /** Comments removed (newlines kept), string and character literals emptied, so a quoted or commented form is not source. */
    static String strip(String s) {
        var o = new StringBuilder(s.length());
        int i = 0, n = s.length();
        while (i < n) {
            char c = s.charAt(i);
            if (c == '/' && i + 1 < n && s.charAt(i + 1) == '/') {
                while (i < n && s.charAt(i) != '\n') i++;
            } else if (c == '/' && i + 1 < n && s.charAt(i + 1) == '*') {
                i += 2;
                while (i < n && !(s.charAt(i) == '*' && i + 1 < n && s.charAt(i + 1) == '/')) {
                    if (s.charAt(i) == '\n') o.append('\n');
                    i++;
                }
                i += 2;
                o.append(' ');
            } else if (s.startsWith("\"\"\"", i)) {
                i += 3;
                while (i < n && !s.startsWith("\"\"\"", i)) {
                    if (s.charAt(i) == '\n') o.append('\n');
                    i++;
                }
                i += 3;
                o.append("\"\"");
            } else if (c == '"' || c == '\'') {
                o.append(c == '"' ? "\"\"" : "' '");
                i++;
                while (i < n && s.charAt(i) != c) {
                    if (s.charAt(i) == '\\') i++;
                    i++;
                }
                i++;
            } else {
                o.append(c);
                i++;
            }
        }
        return o.toString();
    }
}
