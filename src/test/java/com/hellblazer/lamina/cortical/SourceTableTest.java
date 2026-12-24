// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * lamina-tj7.6: a page cited in a comment of the cortical sources must exist in a paper that docs/sources.tsv lists
 * for that sub-package. It reads {@code //} comments only, not javadoc, and it cannot tell which of a package's
 * papers a citation means.
 */
class SourceTableTest {

    private static final Path TABLE = Path.of("docs/sources.tsv");

    /** {@code p. N}, or {@code pp. N-M} with both ends. */
    private static final Pattern PAGE = Pattern.compile("\\bpp?\\.\\s*(\\d+)(?:\\s*[-\u2013]\\s*(\\d+))?");

    private record Range(int first, int last) {
        boolean holds(int page) {
            return page >= first && page <= last;
        }

        @Override
        public String toString() {
            return first + "-" + last;
        }
    }

    @Test
    void everyCitedPageIsInAPaperOfItsPackage() throws IOException {
        Map<String, List<Range>> table = table();
        List<String> bad = new ArrayList<>();
        int examined = 0;
        for (Path p : CorticalStructureTest.sources()) {
            String pkg = CorticalStructureTest.MAIN.relativize(p).getName(0).toString();
            List<String> lines = Files.readAllLines(p);
            boolean inJavadoc = false;
            for (int i = 0; i < lines.size(); i++) {
                String raw = lines.get(i).strip();
                if (raw.startsWith("/*")) inJavadoc = true;
                if (inJavadoc) {
                    if (raw.contains("*/")) inJavadoc = false;
                    continue;
                }
                for (int page : pages(raw)) {
                    examined++;
                    List<Range> ranges = table.getOrDefault(pkg, List.of());
                    if (ranges.stream().noneMatch(r -> r.holds(page))) {
                        bad.add(CorticalStructureTest.MAIN.relativize(p) + ":" + (i + 1) + "  p. " + page
                                + ", allowed for " + pkg + ": " + (ranges.isEmpty() ? "no row" : ranges));
                    }
                }
            }
        }
        assertTrue(examined >= 200, "the rule examined only " + examined + " page citations");
        assertTrue(bad.isEmpty(), "pages outside " + TABLE + ":\n" + String.join("\n", bad));
    }

    @Test
    void thePageReaderSeesCommentPagesAndRangeEnds() {
        assertEquals(List.of(453), pages("0.1f, // eq 7 p. 453: lambda"));
        assertEquals(List.of(95), pages("x = 1; // eq 2 p.095"));
        assertEquals(List.of(98, 99), pages("// engineering: printed on pp. 98-99"));
        assertEquals(List.of(), pages("String s = \"// p. 12\";"));
    }

    private static List<Integer> pages(String line) {
        String code = line.replaceAll("\"(?:\\\\.|[^\"\\\\])*\"", "\"\"");
        int comment = code.indexOf("//");
        List<Integer> pages = new ArrayList<>();
        if (comment < 0) return pages;
        var m = PAGE.matcher(code.substring(comment));
        while (m.find()) {
            pages.add(Integer.parseInt(m.group(1)));
            if (m.group(2) != null) pages.add(Integer.parseInt(m.group(2)));
        }
        return pages;
    }

    private static Map<String, List<Range>> table() throws IOException {
        Map<String, List<Range>> table = new HashMap<>();
        List<String> rows = Files.readAllLines(TABLE);
        for (String row : rows.subList(1, rows.size())) {
            String[] f = row.split("\t", -1);
            table.computeIfAbsent(f[0], k -> new ArrayList<>())
                 .add(new Range(Integer.parseInt(f[3]), Integer.parseInt(f[4])));
        }
        return table;
    }
}
