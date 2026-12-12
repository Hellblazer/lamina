// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical;

import com.hellblazer.lamina.cortical.cartword.CartwordCircuit;
import com.hellblazer.lamina.cortical.layer.Layer;
import com.hellblazer.lamina.cortical.layer.EquilibriumLayer;
import com.hellblazer.lamina.cortical.layer.Layer23;
import com.hellblazer.lamina.cortical.layer.Layer4;
import com.hellblazer.lamina.cortical.layer.Layer6;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-093 Phase 1 structure: role kernels serve both areas with no mode flag; one owner of the shunting
 * equation; every literal in the cortical sources carries its provenance.
 */
class CorticalStructureTest {

    static final Path MAIN = Path.of("src/main/java/com/hellblazer/lamina/cortical");

    @Test
    void oneRoleKernelPerLayerServesBothAreas() {
        CartwordCircuit c = new CartwordCircuit(1);
        Layer[] lo = c.lower().layers(), up = c.upper().layers();
        assertTrue(lo[0] instanceof Layer6 && up[0] instanceof Layer6, "F and Y are Layer6");
        assertTrue(lo[1] instanceof Layer4 && up[1] instanceof Layer4, "E and X are Layer4");
        assertTrue(lo[2] instanceof Layer23 && up[2] instanceof Layer23, "C^I and C^L are Layer23");
        for (Class<?> k : List.of(Layer6.class, Layer4.class, Layer23.class, EquilibriumLayer.class)) {
            for (Field f : k.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                Class<?> t = f.getType();
                assertFalse(t == boolean.class || t == Boolean.class || t.isEnum() || t == String.class,
                            k.getSimpleName() + "." + f.getName() + " is a mode flag");
            }
        }
    }

    /** Population differences are carried as (possibly empty) pathway arrays: no null branch, no type test. */
    @Test
    void roleKernelsBranchOnNothing() throws IOException {
        for (String k : List.of("Layer6", "Layer4", "Layer23", "EquilibriumLayer")) {
            String src = Files.readString(MAIN.resolve("layer/" + k + ".java"));
            String code = src.replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("//[^\\n]*", "");
            assertFalse(code.contains("null"), k + " branches on null");
            assertFalse(code.contains("instanceof"), k + " branches on type");
            assertFalse(code.contains("switch"), k + " switches");
        }
        // the per-step bodies of the pathway sets the layers and reductions call: kind dispatch and optional
        // features are resolved at construction, so none of these may test them per cell
        List<String> stepMethods = List.of("eval", "fill", "update", "run");
        for (String k : List.of("TermSet", "GateSet", "ModulatorySet", "Surround", "TotalPass", "SumPass",
                                "MaskPass", "FactoredMaskPass", "SoftmaxMaskPass")) {
            String src = Files.readString(MAIN.resolve("pathway/" + k + ".java"));
            String code = src.replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("//[^\\n]*", "");
            int found = 0;
            for (String m : stepMethods) {
                Matcher h = Pattern.compile("\\b" + m + "\\s*\\([^)]*\\)\\s*\\{").matcher(code);
                while (h.find()) {
                    int depth = 1, at = h.end();
                    while (depth > 0) {
                        char c = code.charAt(at++);
                        if (c == '{') depth++;
                        if (c == '}') depth--;
                    }
                    String body = code.substring(h.end(), at);
                    found++;
                    assertFalse(body.contains("null"), k + "." + m + " branches on null");
                    assertFalse(body.contains("instanceof"), k + "." + m + " branches on type");
                    assertFalse(body.contains("switch"), k + "." + m + " switches");
                }
            }
            assertTrue(found > 0, k + ": no step-time method found to scan");
        }
    }

    @Test
    void shuntingEquationHasOneOwner() throws IOException {
        // any "(a - b) * ..." or "(b + c) * ..." with a single-name operand: the shunting form's two products
        Pattern shunt = Pattern.compile("\\(\\s*[\\w.()]+\\s*-\\s*\\w+\\s*\\)\\s*\\*|\\(\\s*\\w+\\s*\\+\\s*[\\w.()]+\\s*\\)\\s*\\*");
        List<String> hits = new ArrayList<>();
        for (Path p : sources()) {
            List<String> lines = Files.readAllLines(p);
            for (int i = 0; i < lines.size(); i++) {
                if (shunt.matcher(lines.get(i)).find()) hits.add(p.getFileName() + ":" + (i + 1));
            }
        }
        assertEquals(List.of("Kernels.java:" + kernelLine()), hits);
    }

    /** Every state value of each area is written by exactly one layer per step (population or gate). */
    @Test
    void everyStateValueHasExactlyOneWriter() {
        CartwordCircuit c = new CartwordCircuit(1);
        for (var m : List.of(c.lower(), c.upper())) {
            int[] writers = new int[m.stateSize()];
            for (Layer l : m.layers()) {
                for (int i = 0; i < l.cells(); i++) writers[l.offset() + i]++;
                for (var h : l.gates()) for (int i = 0; i < l.cells(); i++) writers[h.gate() + i]++;
            }
            for (int s = 0; s < writers.length; s++) assertEquals(1, writers[s], "slot " + s);
        }
    }

    static int kernelLine() throws IOException {
        List<String> l = Files.readAllLines(MAIN.resolve("kernel/Kernels.java"));
        for (int i = 0; i < l.size(); i++) if (l.get(i).contains("return -decay * x")) return i + 1;
        return -1;
    }

    static final Pattern LITERAL = Pattern.compile("(?<![\\w.])(\\d+\\.\\d*|\\.\\d+|\\d+)([eE]-?\\d+)?[fFdDL]?(?![\\w.])");
    static final Pattern TAG = Pattern.compile("// (eq \\d+ p\\. \\d{2,3}|OR-\\d+|Fig \\d+ p\\. \\d{2,3}|engineering: \\S)");

    @Test
    void everyLiteralCarriesItsProvenance() throws IOException {
        List<String> bare = new ArrayList<>();
        for (Path p : sources()) {
            List<String> lines = Files.readAllLines(p);
            boolean inJavadoc = false;
            for (int i = 0; i < lines.size(); i++) {
                String raw = lines.get(i).strip();
                if (raw.startsWith("/*")) inJavadoc = true;
                if (inJavadoc) {
                    if (raw.contains("*/")) inJavadoc = false;
                    continue;
                }
                if (raw.startsWith("//")) continue;
                int cmt = raw.indexOf("//");
                String code = (cmt >= 0 ? raw.substring(0, cmt) : raw).replaceAll("\"[^\"]*\"", "\"\"");
                var m = LITERAL.matcher(code);
                boolean needs = false;
                while (m.find()) {
                    double v = Double.parseDouble(m.group(1) + (m.group(2) == null ? "" : m.group(2)));
                    if (v != 0.0 && v != 1.0) needs = true;
                }
                if (needs && !TAG.matcher(raw).find()) bare.add(p.getFileName() + ":" + (i + 1) + "  " + raw);
            }
        }
        assertTrue(bare.isEmpty(), "untagged literals:\n" + String.join("\n", bare));
    }

    /** A named parameter constant: {@code static final float|double NAME = <initializer>;} on one line. */
    static final Pattern PARAM_CONSTANT = Pattern.compile("\\bstatic\\s+final\\s+(?:float|double)\\s+\\w+\\s*=\\s*([^;]*);");

    /**
     * The literals 0 and 1 are exempt from {@link #everyLiteralCarriesItsProvenance}, which let a printed term
     * drop out unnoticed (RankParams' floor E = 0 stood for the printed E of SpaN eq A6). A 0 or 1 that
     * initializes a named parameter constant of a class named for parameters or constants is a choice of value,
     * so it carries a tag like any other.
     */
    @Test
    void zeroAndOneAsParameterValuesCarryTheirProvenance() throws IOException {
        List<String> bare = new ArrayList<>();
        int constants = 0, zeroOrOne = 0;
        for (Path p : sources()) {
            String name = p.getFileName().toString();
            if (!name.contains("Params") && !name.contains("Constants")) continue;
            List<String> lines = Files.readAllLines(p);
            boolean inJavadoc = false;
            for (int i = 0; i < lines.size(); i++) {
                String raw = lines.get(i).strip();
                if (raw.startsWith("/*")) inJavadoc = true;
                if (inJavadoc) {
                    if (raw.contains("*/")) inJavadoc = false;
                    continue;
                }
                if (raw.startsWith("//")) continue;
                int cmt = raw.indexOf("//");
                String code = (cmt >= 0 ? raw.substring(0, cmt) : raw).replaceAll("\"[^\"]*\"", "\"\"");
                var d = PARAM_CONSTANT.matcher(code);
                if (!d.find()) continue;
                constants++;
                if (!hasZeroOrOne(d.group(1))) continue;
                zeroOrOne++;
                if (!TAG.matcher(raw).find()) bare.add(name + ":" + (i + 1) + "  " + raw);
            }
        }
        assertTrue(constants >= 50, "the rule examined only " + constants + " parameter constants");
        assertTrue(zeroOrOne >= 5, "the rule met only " + zeroOrOne + " parameter constants set to 0 or 1");
        assertTrue(bare.isEmpty(), "0 or 1 parameter constants without provenance:\n" + String.join("\n", bare));
    }

    @Test
    void theParameterConstantRuleSeesAZeroAndAnUntaggedOne() {
        var m = PARAM_CONSTANT.matcher("public static final float MAP_FLOOR = 0f;");
        assertTrue(m.find() && hasZeroOrOne(m.group(1)));
        m = PARAM_CONSTANT.matcher("static final double SIGMA = 1;");
        assertTrue(m.find() && hasZeroOrOne(m.group(1)));
        m = PARAM_CONSTANT.matcher("public static final float RATE = .05f;");
        assertTrue(m.find() && !hasZeroOrOne(m.group(1)));
        assertFalse(TAG.matcher("public static final float MAP_FLOOR = 0f;").find());
        assertTrue(TAG.matcher("public static final float R = 1f; // eq 6 p. 011: R_j = 1").find());
    }

    static boolean hasZeroOrOne(String initializer) {
        var m = LITERAL.matcher(initializer);
        while (m.find()) {
            double v = Double.parseDouble(m.group(1) + (m.group(2) == null ? "" : m.group(2)));
            if (v == 0.0 || v == 1.0) return true;
        }
        return false;
    }

    static List<Path> sources() throws IOException {
        try (Stream<Path> s = Files.walk(MAIN)) {
            return s.filter(p -> p.toString().endsWith(".java")).sorted().toList();
        }
    }
}
