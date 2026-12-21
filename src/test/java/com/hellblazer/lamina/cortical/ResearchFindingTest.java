// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A research finding in an RDR that is marked Verified and makes a claim about a figure, a table, a typeset equation
 * or an absence in a source must say which page image was looked at, as {@code page_view: <source> p. N}
 * (lamina-tj7.3, docs/postmortem/2026-12-21-repo-postmortem.md). The index of the papers holds text only: figures are
 * not in it and equation text is often damaged, so a finding of those kinds read from the index alone is not verified.
 *
 * <p>Findings written before the rule are listed in {@code docs/rdr/page-view-known.tsv}; the test fails on a finding
 * that is not listed, and on a listed finding that no longer occurs. It reads the RDR files only: research records
 * kept outside the repository are not checked here.
 */
class ResearchFindingTest {

    static final Path RDRS = Path.of("docs/rdr");
    static final Path KNOWN = RDRS.resolve("page-view-known.tsv");

    /** The start of a list item, numbered or bulleted: a finding is one item. */
    static final Pattern ITEM = Pattern.compile("^\\s*(?:\\d+\\.|-)\\s");
    /** The label, wherever the item puts it: first, in brackets after a title, or as a Status field. */
    static final Pattern VERIFIED = Pattern.compile("\\bVerified\\b");
    /** The most rows the known file may hold. It is lowered as findings get their page view, and never raised. */
    static final int MAX_KNOWN = 39;
    /** A figure, a table, an equation by number, or a statement that a source lacks something. */
    static final Pattern NEEDS_PAGE = Pattern.compile(
            "\\bFig(?:ure)?s?\\.?\\s*\\(?[A-Z]?\\d|\\bTables?\\s+(?:\\d|[IVX]+\\b)|\\beq(?:uation)?s?\\.?\\s*\\(?[A-Z]?\\d"
                    + "|\\bno (?:sentence|source|paper|passage|equation|figure)\\b|\\bnot printed\\b|\\bnowhere\\b"
                    + "|\\bdoes not (?:print|say|state|give|contain|simulate|show)\\b|\\bnever (?:prints|says|states|simulates|shows)\\b",
            Pattern.CASE_INSENSITIVE);
    static final Pattern PAGE_VIEW = Pattern.compile("page_view:\\s*(?!n/a)\\S.*\\bp\\.\\s*[1-9]");

    record Finding(String rdr, String key, String text) {
    }

    /** The Verified findings of one RDR that need a page view and do not record one. A finding is one list item: it runs to the next item or blank line. */
    static List<Finding> missing(String rdr, List<String> lines) {
        var out = new ArrayList<Finding>();
        for (int i = 0; i < lines.size(); i++) {
            if (!ITEM.matcher(lines.get(i)).find()) {
                continue;
            }
            var text = new StringBuilder(lines.get(i));
            for (int j = i + 1; j < lines.size() && !lines.get(j).isBlank() && !ITEM.matcher(lines.get(j)).find(); j++) {
                text.append(' ').append(lines.get(j).strip());
            }
            String finding = text.toString().strip();
            if (VERIFIED.matcher(finding).find() && NEEDS_PAGE.matcher(finding).find() && !PAGE_VIEW.matcher(finding).find()) {
                out.add(new Finding(rdr, key(finding), finding));
            }
        }
        return out;
    }

    /** The start of a finding with whitespace collapsed: stable under rewrapping, and long enough to tell findings apart. */
    static String key(String finding) {
        String flat = finding.replaceAll("\\s+", " ");
        return flat.substring(0, flat.offsetByCodePoints(0, Math.min(flat.codePointCount(0, flat.length()), 90)));
    }

    static String rdrOf(Path file) {
        String name = file.getFileName().toString();
        return name.substring(0, Math.min(name.length(), 7));
    }

    @Test
    void verifiedFindingsAboutFiguresTablesEquationsAndAbsencesRecordAPageView() throws IOException {
        var found = new LinkedHashSet<String>();
        try (Stream<Path> files = Files.list(RDRS)) {
            for (Path file : files.filter(p -> p.getFileName().toString().matches("RDR-\\d+.*\\.md")).sorted().toList()) {
                for (Finding f : missing(rdrOf(file), Files.readAllLines(file))) {
                    found.add(f.rdr() + "\t" + f.key());
                }
            }
        }
        Set<String> known = new LinkedHashSet<>();
        for (String line : Files.readAllLines(KNOWN)) {
            if (!line.isBlank() && !line.startsWith("rdr\t")) {
                String[] cells = line.split("\t", 3);
                assertEquals(3, cells.length, "a row of " + KNOWN + " needs rdr, finding and bead: " + line);
                assertTrue(cells[2].matches("lamina-[0-9a-z]+(\\.[0-9a-z]+)*"), "bead id in " + KNOWN + ": " + line);
                known.add(cells[0] + "\t" + cells[1]);
            }
        }
        assertTrue(known.size() <= MAX_KNOWN, KNOWN + " holds " + known.size() + " rows; the most allowed is " + MAX_KNOWN
                + ". A new finding gets a page view, not a row.");
        var fresh = new ArrayList<>(found);
        fresh.removeAll(known);
        var stale = new ArrayList<>(known);
        stale.removeAll(found);
        assertTrue(fresh.isEmpty(), "Verified findings about a figure, table, equation or absence with no page_view "
                + "(add `page_view: <source> p. N` after viewing the page, or relabel the finding):\n" + String.join("\n", fresh));
        assertTrue(stale.isEmpty(), "Rows of " + KNOWN + " that no longer occur (delete them):\n" + String.join("\n", stale));
    }

    @Test
    void aFigureClaimWithoutAPageViewIsCaught() {
        var lines = List.of("1. Verified (source search). The paper's Fig 13 shows chunk 2 replaced by chunk 3", "   within a tenth of a unit.", "");
        assertEquals(1, missing("RDR-000", lines).size());
    }

    @Test
    void anAbsenceClaimWithoutAPageViewIsCaught() {
        var lines = List.of("- **Verified** (docs only): no sentence in the source covers the transfer.");
        assertEquals(1, missing("RDR-000", lines).size());
    }

    @Test
    void aPageViewSatisfiesTheRule() {
        var lines = List.of("2. Verified (source search). Eq A1 thresholds the signal. page_view: Grossberg and Myers 2000 preprint p. 58");
        assertTrue(missing("RDR-000", lines).isEmpty());
    }

    @Test
    void aPageViewWithoutAPageIsNotOne() {
        var lines = List.of("2. Verified (source search). Table 3 gives b = .7. page_view: looked at it");
        assertEquals(1, missing("RDR-000", lines).size());
    }

    @Test
    void theLabelIsSeenAfterATitleAndAsAStatusField() {
        assertEquals(1, missing("RDR-000", List.of("20. The paper's Fig 7 shows a rise to .9 (Verified, source search)")).size());
        assertEquals(1, missing("RDR-000", List.of("- [x] Eq (14) carries the gate. **Status**: Verified")).size());
        assertEquals(1, missing("RDR-000", List.of("1. Verified (source search). Table II and Fig. A4 give the constants.")).size());
    }

    @Test
    void aNeighbouringItemNeitherSuppliesNorDemandsAPageView() {
        var lines = List.of("1. Verified (source search). Fig 3 shows the hand-over.", "2. Documented. Another matter. page_view: X p. 4");
        assertEquals(1, missing("RDR-000", lines).size());
        var other = List.of("1. Verified (spike). The run converged.", "2. Documented. Fig 3 is said to show it.");
        assertTrue(missing("RDR-000", other).isEmpty());
    }

    @Test
    void aPlaceholderPageViewIsNotOne() {
        assertEquals(1, missing("RDR-000", List.of("1. Verified. Fig 3 shows it. page_view: n/a p. 0")).size());
    }

    @Test
    void findingsThatAreNotVerifiedOrNameNoFigureAreLeftAlone() {
        var lines = List.of("3. Documented (docs only). Fig 4 is said to show a ramp.", "", "4. Verified (spike). The run converged in 40 units.");
        assertTrue(missing("RDR-000", lines).isEmpty());
    }
}
