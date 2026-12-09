// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPInputStream;

/**
 * A reader for the Phase 0 probe records ({@code probe_*.json.gz}, written by {@code probe_eq12.py} with Python's json
 * module): objects, arrays, numbers, strings, null and booleans. Test-scope only; the project has no JSON dependency.
 * Objects come back as {@code Map<String, Object>}, arrays as {@code List<Object>}, numbers as {@code Double}, null as
 * {@code null}.
 */
final class ProbeJson {

    private final String s;
    private int i;

    private ProbeJson(String s) { this.s = s; }

    static Object readGz(Path file) throws IOException {
        try (InputStream in = new GZIPInputStream(Files.newInputStream(file))) {
            return parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    static Object parse(String text) {
        ProbeJson p = new ProbeJson(text);
        Object v = p.value();
        p.ws();
        if (p.i != p.s.length()) {
            throw new IllegalArgumentException("trailing text at " + p.i);
        }
        return v;
    }

    @SuppressWarnings("unchecked")
    static Map<String, Object> object(Object o) { return (Map<String, Object>) o; }

    @SuppressWarnings("unchecked")
    static List<Object> list(Object o) { return (List<Object>) o; }

    /** An array of numbers; null entries (a trial with no winner) become NaN. */
    static double[] doubles(Object o) {
        List<Object> l = list(o);
        double[] v = new double[l.size()];
        for (int k = 0; k < v.length; k++) {
            v[k] = l.get(k) == null ? Double.NaN : ((Double) l.get(k));
        }
        return v;
    }

    /** An array of integers; null entries become -1. */
    static int[] ints(Object o) {
        List<Object> l = list(o);
        int[] v = new int[l.size()];
        for (int k = 0; k < v.length; k++) {
            v[k] = l.get(k) == null ? -1 : (int) Math.round((Double) l.get(k));
        }
        return v;
    }

    static double[][] matrix(Object o) {
        List<Object> l = list(o);
        double[][] m = new double[l.size()][];
        for (int k = 0; k < m.length; k++) {
            m[k] = doubles(l.get(k));
        }
        return m;
    }

    private void ws() {
        while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++;
    }

    private Object value() {
        ws();
        char c = s.charAt(i);
        switch (c) {
            case '{': return object();
            case '[': return array();
            case '"': return string();
            case 'n': expect("null"); return null;
            case 't': expect("true"); return Boolean.TRUE;
            case 'f': expect("false"); return Boolean.FALSE;
            default: return number();
        }
    }

    private void expect(String word) {
        if (!s.startsWith(word, i)) {
            throw new IllegalArgumentException("expected " + word + " at " + i);
        }
        i += word.length();
    }

    private Map<String, Object> object() {
        Map<String, Object> m = new LinkedHashMap<>();
        i++; // {
        ws();
        if (s.charAt(i) == '}') {
            i++;
            return m;
        }
        while (true) {
            ws();
            String key = string();
            ws();
            if (s.charAt(i++) != ':') throw new IllegalArgumentException("expected : at " + (i - 1));
            m.put(key, value());
            ws();
            char c = s.charAt(i++);
            if (c == '}') return m;
            if (c != ',') throw new IllegalArgumentException("expected , or } at " + (i - 1));
        }
    }

    private List<Object> array() {
        List<Object> l = new ArrayList<>();
        i++; // [
        ws();
        if (s.charAt(i) == ']') {
            i++;
            return l;
        }
        while (true) {
            l.add(value());
            ws();
            char c = s.charAt(i++);
            if (c == ']') return l;
            if (c != ',') throw new IllegalArgumentException("expected , or ] at " + (i - 1));
        }
    }

    private String string() {
        if (s.charAt(i++) != '"') throw new IllegalArgumentException("expected a string at " + (i - 1));
        StringBuilder b = new StringBuilder();
        while (true) {
            char c = s.charAt(i++);
            if (c == '"') return b.toString();
            if (c == '\\') {
                char e = s.charAt(i++);
                switch (e) {
                    case 'n': b.append('\n'); break;
                    case 't': b.append('\t'); break;
                    case 'u': b.append((char) Integer.parseInt(s.substring(i, i + 4), 16)); i += 4; break;
                    default: b.append(e);
                }
            } else {
                b.append(c);
            }
        }
    }

    private Double number() {
        int from = i;
        while (i < s.length() && "+-0123456789.eE".indexOf(s.charAt(i)) >= 0) i++;
        if (from == i) {
            // Python's json writes NaN and Infinity bare; the probe records have none, so refuse rather than guess.
            throw new IllegalArgumentException("not a JSON value at " + from + ": " + s.substring(from, Math.min(s.length(), from + 12)));
        }
        return Double.parseDouble(s.substring(from, i));
    }
}
