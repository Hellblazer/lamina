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
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The results ledger as a build rule (lamina-4bx). {@code docs/ledger/ledger.tsv} grades every claimed result A to E; this test checks that the table is well
 * formed, that a row graded A names a committed record and a test that exists, and that every row of the two scoreboards that says "Met" is bound in
 * {@code docs/ledger/claims.tsv} to ledger rows that are all graded A. The gaps that exist today are listed in {@code docs/ledger/known-gaps.tsv}; the test fails
 * on a gap that is not listed and on a listed gap that no longer exists, so the list can only shrink.
 */
class LedgerTest {

    static final Path LEDGER = Path.of("docs/ledger/ledger.tsv"), CLAIMS = Path.of("docs/ledger/claims.tsv"), KNOWN = Path.of("docs/ledger/known-gaps.tsv");
    static final List<Path> SCOREBOARDS = List.of(Path.of("README.md"), Path.of("docs/README.md"));
    static final Path TESTS = Path.of("src/test/java");

    record Row(String id, String grade, String claim, String evidence, String test) {}

    static Map<String, Row> ledger() throws IOException {
        var rows = new HashMap<String, Row>();
        var lines = Files.readAllLines(LEDGER);
        assertEquals("id\tgrade\tclaim\tweakest\tcheck\tevidence\ttest", lines.get(0), "ledger header");
        for (String line : lines.subList(1, lines.size())) {
            String[] c = line.split("\t", -1);
            assertEquals(7, c.length, "fields in ledger row " + line);
            assertTrue(c[1].matches("[A-E]"), "grade of " + c[0] + ": " + c[1]);
            assertTrue(!c[2].isBlank(), "claim of " + c[0]);
            assertTrue(rows.put(c[0], new Row(c[0], c[1], c[2], c[5], c[6])) == null, "ledger id used twice: " + c[0]);
        }
        return rows;
    }

    static List<String[]> table(Path file, int fields) throws IOException {
        var out = new ArrayList<String[]>();
        var lines = Files.readAllLines(file);
        for (String line : lines.subList(1, lines.size())) {
            String[] c = line.split("\t", -1);
            assertEquals(fields, c.length, "fields in " + file + " row " + line);
            out.add(c);
        }
        return out;
    }

    /** Whether {@code Class} or {@code Class#method} names a test class under src/test, and a method in it when one is given. */
    static boolean testExists(String name) throws IOException {
        String cls = name.contains("#") ? name.substring(0, name.indexOf('#')) : name;
        String method = name.contains("#") ? name.substring(name.indexOf('#') + 1) : null;
        try (Stream<Path> walk = Files.walk(TESTS)) {
            for (Path p : (Iterable<Path>) walk.filter(q -> q.getFileName().toString().equals(cls + ".java"))::iterator) {
                if (method == null || Files.readString(p).contains(" " + method + "(")) {
                    return true;
                }
            }
        }
        return false;
    }

    static Set<String> gaps() throws IOException {
        var rows = ledger();
        var gaps = new TreeSet<String>();
        for (Row r : rows.values()) {
            if (!r.grade().equals("A")) {
                continue;
            }
            if (r.evidence().isBlank()) {
                gaps.add("A-without-record " + r.id());
            } else {
                for (String e : r.evidence().split(",")) {
                    assertTrue(Files.exists(Path.of(e.trim())), "record of " + r.id() + " is not in the repository: " + e);
                }
            }
            if (r.test().isBlank()) {
                gaps.add("A-without-test " + r.id());
            } else {
                assertTrue(testExists(r.test()), "test of " + r.id() + " does not exist: " + r.test());
            }
        }
        var claims = table(CLAIMS, 3);
        for (Path board : SCOREBOARDS) {
            for (String line : Files.readAllLines(board)) {
                if (!line.startsWith("|") || !line.matches(".*\\|\\s*Met\\b.*")) {
                    continue;
                }
                String[] bound = null;
                for (String[] c : claims) {
                    if (c[0].equals(board.toString()) && line.contains(c[1])) {
                        bound = c;
                    }
                }
                assertTrue(bound != null, board + " says Met in a row that docs/ledger/claims.tsv does not bind to the ledger: " + line);
                for (String id : bound[2].split(",")) {
                    Row r = rows.get(id.trim());
                    assertTrue(r != null, "claims.tsv names a ledger row that does not exist: " + id);
                    if (!r.grade().equals("A")) {
                        gaps.add("Met-on-" + r.grade() + " " + board + " " + bound[1] + " " + r.id());
                    }
                }
            }
        }
        return gaps;
    }

    @Test
    void theLedgerIsWellFormedAndEveryGapIsAKnownOne() throws IOException {
        var known = new TreeSet<String>();
        for (String[] c : table(KNOWN, 2)) {
            known.add(c[0]);
        }
        var gaps = gaps();
        var fresh = new TreeSet<>(gaps);
        fresh.removeAll(known);
        var closed = new TreeSet<>(known);
        closed.removeAll(gaps);
        assertTrue(fresh.isEmpty(), "new ledger gaps (a Met without an A row, or an A row without its record or test): " + fresh);
        assertTrue(closed.isEmpty(), "gaps listed in docs/ledger/known-gaps.tsv that no longer exist; remove them: " + closed);
    }

    /** Prints the gaps of the working tree, one per line, for writing known-gaps.tsv. */
    public static void main(String[] a) throws IOException {
        gaps().forEach(System.out::println);
    }
}
