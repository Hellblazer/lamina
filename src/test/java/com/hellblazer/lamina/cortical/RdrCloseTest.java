// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The close of an RDR as a build rule (lamina-tj7.2). The rules are written out in {@code docs/rdr/close/README.md}. For every RDR whose frontmatter
 * status is closed the test reads the RDR, its post-mortem and the ledger and checks: (1) a post-mortem exists; (2) it holds a Markdown table under a
 * heading "Outcomes" with the columns claim, outcome, ledger row id and bead; (3) a negative or not-met row cites ledger rows that exist, one of them
 * graded A, B or C, or says "not yet understood" and names a bead id; (5) every harness class or src/test path the RDR or post-mortem names is a tracked
 * file; (7) the post-mortem has a section "Criteria changed after acceptance" that is a table or the sentence "None.". Rule (6), a gate record or a
 * named waiver, covers every accepted or closed RDR. Rule (4) covers every ledger row graded C, D or E, whatever RDR its id belongs to: a non-empty
 * {@code detectable} cell, and a bead id in the {@code check} cell, the only column that can carry the bead of the cheapest check.
 *
 * <p>The violations that exist today are recorded in {@code docs/rdr/close/known-violations.tsv}, one line each with the bead that closes it. The test
 * fails on a violation that is not recorded and on a recorded one that no longer occurs. Limits: a bead's state is not read (the bd database is not in
 * the build), only the form of its id; a harness name is found by its suffix (Harness, Study, Probe) or its src/test path, so a harness the text names
 * in other words is not seen; rule (7) cannot see a criterion changed without a table, only that the section is there.
 */
class RdrCloseTest {

    static final Path RDR_DIR = Path.of("docs/rdr"), POST_MORTEM_DIR = Path.of("docs/rdr/post-mortem");
    static final Path LEDGER = Path.of("docs/ledger/ledger.tsv"), KNOWN = Path.of("docs/rdr/close/known-violations.tsv");

    static final List<String> OUTCOMES = List.of("met", "partly met", "not met", "negative", "withdrawn");
    static final List<String> OUTCOME_HEADER = List.of("claim", "outcome", "ledger row id", "bead");
    static final List<String> CRITERIA_HEADER = List.of("old wording", "new wording", "data seen before the change", "outcome under old", "outcome under new");
    static final String NOT_YET = "not yet understood";

    static final Pattern BEAD = Pattern.compile("lamina-[0-9a-z]+(?:\\.[0-9a-z]+)*");
    static final Pattern HEADING = Pattern.compile("^(#{1,6})\\s+(.*?)\\s*#*\\s*$");
    static final Pattern HARNESS = Pattern.compile("\\b[A-Z][A-Za-z0-9]*(?:Harness|Study|Probe)\\b|src/test/[A-Za-z0-9_./-]+");
    static final Pattern GATE = Pattern.compile("(?i)gate round [0-9]+ *[—-] *passed|without a formal gate");
    static final Pattern LEDGER_ID = Pattern.compile("r[0-9]{3}-[0-9]+|lam-[0-9]+|vis-[0-9]+|readme-[0-9]+");

    /** What the rules read: RDR texts and post-mortem texts by RDR id, the ledger rows (13 fields), and the tracked paths of the repository. */
    record Corpus(Map<String, String> rdrs, Map<String, String> postMortems, List<String[]> ledger, List<String> tracked) {}

    // ---- reading the repository

    static Corpus load(Path root) throws IOException {
        var rdrs = new TreeMap<String, String>();
        try (Stream<Path> list = Files.list(root.resolve(RDR_DIR))) {
            for (Path p : (Iterable<Path>) list.filter(q -> q.getFileName().toString().matches("RDR-[0-9]{3}-.*\\.md"))::iterator) {
                rdrs.put(p.getFileName().toString().substring(0, 7), Files.readString(p));
            }
        }
        var postMortems = new TreeMap<String, String>();
        try (Stream<Path> list = Files.list(root.resolve(POST_MORTEM_DIR))) {
            for (Path p : (Iterable<Path>) list.filter(q -> q.getFileName().toString().matches("[0-9]{3}-.*\\.md"))::iterator) {
                postMortems.put("RDR-" + p.getFileName().toString().substring(0, 3), Files.readString(p));
            }
        }
        var lines = Files.readAllLines(root.resolve(LEDGER));
        assertEquals("id\tgrade\tclaim\tweakest\tcheck\tevidence\ttest\tkind\tregistration\trun_record\tconfigs_tried\tconfigs_written\tdetectable", lines.get(0), "ledger header");
        var ledger = new ArrayList<String[]>();
        for (String line : lines.subList(1, lines.size())) {
            String[] c = line.split("\t", -1);
            assertEquals(13, c.length, "fields in ledger row " + line);
            ledger.add(c);
        }
        var tracked = new Registrations.Git(root).run("ls-files").lines().toList();
        return new Corpus(rdrs, postMortems, ledger, tracked);
    }

    // ---- Markdown helpers

    /** The lines under the first heading with exactly this text, up to the next heading of the same or a higher level; null when there is none. */
    static List<String> section(String text, String heading) {
        var lines = text.lines().toList();
        int start = -1, level = 0;
        boolean fenced = false;
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.startsWith("```")) {
                fenced = !fenced;
            }
            var m = fenced ? null : HEADING.matcher(line);
            if (m == null || !m.matches()) {
                continue;
            }
            if (start < 0 && m.group(2).equals(heading)) {
                start = i + 1;
                level = m.group(1).length();
            } else if (start >= 0 && m.group(1).length() <= level) {
                return lines.subList(start, i);
            }
        }
        return start < 0 ? null : lines.subList(start, lines.size());
    }

    /** The rows of the first pipe table in the lines, separator row dropped, cells trimmed; empty when there is no table. */
    static List<List<String>> table(List<String> body) {
        var rows = new ArrayList<List<String>>();
        boolean started = false;
        for (String line : body) {
            String t = line.strip();
            if (!t.startsWith("|")) {
                if (started) {
                    break;
                }
                continue;
            }
            started = true;
            String inner = t.substring(1, t.endsWith("|") && t.length() > 1 ? t.length() - 1 : t.length());
            var cells = new ArrayList<String>();
            for (String cell : inner.split("\\|", -1)) {
                cells.add(cell.strip());
            }
            if (cells.stream().allMatch(c -> c.matches(":?-{3,}:?"))) {
                continue;
            }
            rows.add(cells);
        }
        return rows;
    }

    static String frontmatter(String text, String key) {
        var lines = text.lines().toList();
        if (lines.isEmpty() || !lines.get(0).equals("---")) {
            return "";
        }
        for (String line : lines.subList(1, lines.size())) {
            if (line.equals("---")) {
                break;
            }
            if (line.startsWith(key + ":")) {
                return line.substring(key.length() + 1).strip().replaceAll("^[\"']|[\"']$", "").toLowerCase();
            }
        }
        return "";
    }

    // ---- the rules; each returns the details of its violations, stable strings that the known-violations file records

    /** Rule 2: the Outcomes table is there, has the four columns and at least one row, and every outcome is one of the five words. */
    static List<String> outcomeTable(String postMortem) {
        var out = new ArrayList<String>();
        var rows = outcomeRows(postMortem, out);
        for (int i = 0; i < rows.size(); i++) {
            String outcome = rows.get(i).get(1).toLowerCase();
            if (!OUTCOMES.contains(outcome)) {
                out.add("outcome row " + (i + 1) + " says '" + rows.get(i).get(1) + "', not one of " + OUTCOMES);
            }
        }
        return out;
    }

    /** The data rows of the Outcomes table; the reasons it could not be read are added to {@code problems}. */
    private static List<List<String>> outcomeRows(String postMortem, List<String> problems) {
        var body = section(postMortem, "Outcomes");
        if (body == null) {
            problems.add("no section headed Outcomes");
            return List.of();
        }
        var rows = table(body);
        if (rows.isEmpty()) {
            problems.add("the Outcomes section holds no table");
            return List.of();
        }
        var header = rows.get(0).stream().map(String::toLowerCase).toList();
        if (!header.equals(OUTCOME_HEADER)) {
            problems.add("the Outcomes table has columns " + header + ", not " + OUTCOME_HEADER);
            return List.of();
        }
        if (rows.size() == 1) {
            problems.add("the Outcomes table has no rows");
            return List.of();
        }
        for (var row : rows.subList(1, rows.size())) {
            if (row.size() != OUTCOME_HEADER.size()) {
                problems.add("an Outcomes row has " + row.size() + " cells, not " + OUTCOME_HEADER.size() + ": " + row);
                return List.of();
            }
        }
        return rows.subList(1, rows.size());
    }

    /**
     * Rule 3: a row whose outcome is negative or not met cites ledger rows that all exist, one of them graded A, B or C, or says "not yet understood" in
     * the ledger column and names a bead id (its form only: the bead's state is not in the build).
     */
    static List<String> negatives(String postMortem, Map<String, String> grades) {
        var out = new ArrayList<String>();
        var rows = outcomeRows(postMortem, new ArrayList<>());
        for (int i = 0; i < rows.size(); i++) {
            var row = rows.get(i);
            String outcome = row.get(1).toLowerCase(), ledger = row.get(2), bead = row.get(3);
            if (!outcome.equals("negative") && !outcome.equals("not met")) {
                continue;
            }
            String where = "outcome row " + (i + 1) + " (" + outcome + ")";
            if (ledger.equalsIgnoreCase(NOT_YET)) {
                if (!BEAD.matcher(bead).matches()) {
                    out.add(where + " says '" + NOT_YET + "' and names no open bead id: '" + bead + "'");
                }
                continue;
            }
            var ids = ledger.isBlank() ? new String[0] : ledger.split("[,;\\s]+");
            boolean strong = false;
            for (String id : ids) {
                String grade = grades.get(id);
                if (grade == null) {
                    out.add(where + " cites ledger row '" + id + "', which does not exist");
                } else if (grade.matches("[ABC]")) {
                    strong = true;
                }
            }
            if (ids.length == 0) {
                out.add(where + " cites no ledger row and does not say '" + NOT_YET + "'");
            } else if (!strong && Stream.of(ids).allMatch(grades::containsKey)) {
                out.add(where + " cites only rows graded D or E: " + ledger);
            }
        }
        return out;
    }

    /** Rule 7: the section is a table of old wording, new wording, data seen, and outcome under each, with no empty cell, or the sentence "None.". */
    static List<String> criteriaChanged(String postMortem) {
        var body = section(postMortem, "Criteria changed after acceptance");
        if (body == null) {
            return List.of("no section headed Criteria changed after acceptance");
        }
        var content = body.stream().map(String::strip).filter(l -> !l.isEmpty() && !l.startsWith("<!--")).toList();
        if (content.equals(List.of("None."))) {
            return List.of();
        }
        var rows = table(body);
        if (rows.isEmpty()) {
            return List.of("the criteria section is neither a table nor the sentence 'None.'");
        }
        var out = new ArrayList<String>();
        var header = rows.get(0).stream().map(String::toLowerCase).toList();
        if (!header.equals(CRITERIA_HEADER)) {
            out.add("the criteria table has columns " + header + ", not " + CRITERIA_HEADER);
        } else if (rows.size() == 1) {
            out.add("the criteria table has no rows");
        } else {
            for (int i = 1; i < rows.size(); i++) {
                if (rows.get(i).size() != CRITERIA_HEADER.size() || rows.get(i).stream().anyMatch(String::isEmpty)) {
                    out.add("criteria row " + i + " has an empty or missing cell");
                }
            }
        }
        return out;
    }

    /** Rule 5: the harness classes and src/test paths the text names, as the names that are not tracked files. */
    static List<String> untrackedHarnesses(String text, List<String> tracked) {
        var names = new LinkedHashSet<String>();
        var m = HARNESS.matcher(text);
        while (m.find()) {
            names.add(m.group().replaceAll("[.,;:)]+$", ""));
        }
        var out = new ArrayList<String>();
        for (String name : names) {
            if (!resolves(name, tracked)) {
                out.add("names " + name + ", which is not a tracked file");
            }
        }
        return out;
    }

    /** A class name resolves to a tracked Name.java; a path to a tracked file, to a tracked directory when it ends in a slash, and an elided path ("a/.../b") by its two ends. */
    static boolean resolves(String name, List<String> tracked) {
        if (!name.startsWith("src/")) {
            return tracked.stream().anyMatch(t -> t.endsWith("/" + name + ".java"));
        }
        int gap = name.indexOf("...");
        if (gap >= 0) {
            String head = name.substring(0, gap), tail = name.substring(gap + 3);
            return tracked.stream().anyMatch(t -> t.startsWith(head) && t.endsWith(tail) && t.length() >= head.length() + tail.length());
        }
        return name.endsWith("/") ? tracked.stream().anyMatch(t -> t.startsWith(name)) : tracked.contains(name);
    }

    /** Rule 6: a Revision History line that records a gate round PASSED, or names the waiver "without a formal gate". */
    static List<String> gateRecord(String rdr) {
        var body = section(rdr, "Revision History");
        if (body == null || body.stream().noneMatch(l -> GATE.matcher(l).find())) {
            return List.of("no passed gate round and no 'without a formal gate' waiver in the Revision History");
        }
        return List.of();
    }

    /** Rule 4: per ledger row graded C, D or E, an empty detectable cell and a check cell without a bead id; the owner is the RDR its id names. */
    static void ledgerCells(List<String[]> ledger, Set<String> out) {
        for (String[] c : ledger) {
            if (!c[1].matches("[CDE]")) {
                continue;
            }
            var m = Pattern.compile("^r([0-9]{3})-").matcher(c[0]);
            String owner = m.find() ? "RDR-" + m.group(1) : "unattributed";
            if (c[12].isBlank()) {
                out.add(owner + "\t4-detectable\t" + c[0]);
            }
            if (!BEAD.matcher(c[4]).find()) {
                out.add(owner + "\t4-bead\t" + c[0]);
            }
        }
    }

    // ---- all the rules over a corpus

    static TreeSet<String> violations(Corpus c) {
        var out = new TreeSet<String>();
        var grades = new HashMap<String, String>();
        c.ledger().forEach(r -> grades.put(r[0], r[1]));
        for (var e : c.rdrs().entrySet()) {
            String id = e.getKey(), status = frontmatter(e.getValue(), "status"), pm = c.postMortems().get(id);
            boolean closed = status.equals("closed");
            if (closed || status.equals("accepted")) {
                gateRecord(e.getValue()).forEach(d -> out.add(id + "\t6-gate\t" + d));
            }
            if (!closed) {
                continue;
            }
            if (pm == null) {
                out.add(id + "\t1-post-mortem\tno post-mortem file");
                untrackedHarnesses(e.getValue(), c.tracked()).forEach(d -> out.add(id + "\t5-harness\t" + d));
                continue;
            }
            outcomeTable(pm).forEach(d -> out.add(id + "\t2-outcome-table\t" + d));
            negatives(pm, grades).forEach(d -> out.add(id + "\t3-negative\t" + d));
            criteriaChanged(pm).forEach(d -> out.add(id + "\t7-criteria-changed\t" + d));
            var named = new TreeSet<String>();
            untrackedHarnesses(e.getValue(), c.tracked()).forEach(named::add);
            untrackedHarnesses(pm, c.tracked()).forEach(named::add);
            named.forEach(d -> out.add(id + "\t5-harness\t" + d));
        }
        ledgerCells(c.ledger(), out);
        return out;
    }

    /** The recorded violations as {@code rdr TAB rule TAB detail} lines; the bead column is checked for form on the way. */
    static TreeSet<String> known(Path root) throws IOException {
        var lines = Files.readAllLines(root.resolve(KNOWN));
        assertEquals("rdr\trule\tdetail\tbead", lines.get(0), "known-violations header");
        var out = new TreeSet<String>();
        for (String line : lines.subList(1, lines.size())) {
            if (line.isBlank()) {
                continue;
            }
            String[] c = line.split("\t", -1);
            assertEquals(4, c.length, "fields in known-violations row " + line);
            assertTrue(BEAD.matcher(c[3]).matches(), "bead id of a recorded violation: " + line);
            assertTrue(out.add(c[0] + "\t" + c[1] + "\t" + c[2]), "violation recorded twice: " + line);
        }
        return out;
    }

    // ---- the build rule

    @Test
    void closedRdrsMeetTheCloseRulesExceptRecordedViolations() throws IOException {
        Path root = Path.of("").toAbsolutePath();
        var corpus = load(root);
        long closed = corpus.rdrs().values().stream().filter(t -> frontmatter(t, "status").equals("closed")).count();
        long weak = corpus.ledger().stream().filter(r -> r[1].matches("[CDE]")).count();
        // Not vacuous: the floors guard against a parse that read nothing. They sit well under the counts when the test was written (11 closed
        // RDRs, 176 ledger rows, 85 graded C to E), because a regrade or a correction lowers those counts and must not fail the build.
        for (var e : corpus.rdrs().entrySet()) {
            String status = frontmatter(e.getValue(), "status");
            assertTrue(Set.of("draft", "accepted", "closed", "deferred", "superseded", "abandoned").contains(status),
                       e.getKey() + " has a status the close rules do not know: '" + status + "'");
        }
        assertTrue(closed >= 5, "closed RDRs examined: " + closed);
        assertTrue(corpus.ledger().size() >= 100 && weak >= 1, "ledger rows examined: " + corpus.ledger().size() + ", graded C to E: " + weak);
        var actual = violations(corpus);
        var known = known(root);
        // The ceiling is lowered as the backfill lands and never raised: a new violation is fixed, not recorded.
        assertTrue(known.size() <= 192, "known-violations.tsv holds " + known.size() + " lines; the most allowed is 192");
        var fresh = new TreeSet<>(actual);
        fresh.removeAll(known);
        var gone = new TreeSet<>(known);
        gone.removeAll(actual);
        assertTrue(fresh.isEmpty(), "close-rule violations that docs/rdr/close/known-violations.tsv does not record (fix them; do not record new ones):\n"
                + String.join("\n", fresh));
        assertTrue(gone.isEmpty(), "recorded violations that no longer occur (delete their lines from known-violations.tsv):\n" + String.join("\n", gone));
    }

    // ---- synthetic inputs: each rule has an input that breaks it, and a repaired input that passes

    static final String GOOD_RDR = """
            ---
            id: RDR-900
            status: closed
            ---
            # RDR-900 synthetic

            ## Revision History

            - 2026-01-01: Gate round 1 — PASSED (0 Critical); blob `abc`.
            """;

    static final String GOOD_PM = """
            # Post-Mortem: RDR-900

            ## Outcomes

            | claim | outcome | ledger row id | bead |
            | --- | --- | --- | --- |
            | the kit holds | met | | |
            | the cause is found | negative | r900-01 | |
            | the cause is not found | not met | not yet understood | lamina-abc.1 |

            ## Criteria changed after acceptance

            None.
            """;

    static List<String[]> ledger(String... rows) {
        var out = new ArrayList<String[]>();
        for (String row : rows) {
            out.add(row.split("\t", -1));
        }
        return out;
    }

    /** id, grade, check, detectable in a 13-field row. */
    static String row(String id, String grade, String check, String detectable) {
        return String.join("\t", id, grade, "claim", "weakest", check, "", "", "", "", "", "", "", detectable);
    }

    static Corpus corpus(String rdr, String pm, String... rows) {
        var postMortems = new TreeMap<String, String>();
        if (pm != null) {
            postMortems.put("RDR-900", pm);
        }
        return new Corpus(Map.of("RDR-900", rdr), postMortems, ledger(rows), List.of("src/test/java/a/b/RealHarness.java", "src/test/java/a/b/Other.java"));
    }

    static final String LEDGER_C = row("r900-01", "C", "lamina-xyz", "0.05");

    @Test
    void aCleanCloseHasNoViolation() {
        assertEquals(Set.of(), violations(corpus(GOOD_RDR, GOOD_PM, LEDGER_C)));
    }

    @Test
    void ruleOneFailsWithoutAPostMortem() {
        assertEquals(Set.of("RDR-900\t1-post-mortem\tno post-mortem file"), violations(corpus(GOOD_RDR, null, LEDGER_C)));
    }

    @Test
    void ruleTwoFailsOnAMissingMalformedOrIncompleteOutcomeTable() {
        assertEquals(List.of("no section headed Outcomes"), outcomeTable("# pm\n\nThe outcome was good.\n"));
        assertEquals(List.of("the Outcomes section holds no table"), outcomeTable("## Outcomes\n\nMet, in prose.\n"));
        assertTrue(outcomeTable("## Outcomes\n\n| claim | result | ledger row id | bead |\n| --- | --- | --- | --- |\n| x | met | | |\n").get(0).contains("columns"));
        assertEquals(List.of("the Outcomes table has no rows"), outcomeTable("## Outcomes\n\n| claim | outcome | ledger row id | bead |\n| --- | --- | --- | --- |\n"));
        var word = outcomeTable("## Outcomes\n\n| claim | outcome | ledger row id | bead |\n| --- | --- | --- | --- |\n| x | success | | |\n");
        assertEquals(1, word.size());
        assertTrue(word.get(0).contains("'success'"));
        // a heading inside a code fence is not a section
        assertEquals(List.of("no section headed Outcomes"), outcomeTable("```\n## Outcomes\n| claim | outcome | ledger row id | bead |\n```\n"));
        assertEquals(List.of(), outcomeTable(GOOD_PM));
        assertTrue(violations(corpus(GOOD_RDR, "# pm\n\n## Criteria changed after acceptance\n\nNone.\n", LEDGER_C)).stream().anyMatch(v -> v.contains("\t2-outcome-table\t")));
    }

    @Test
    void ruleThreeFailsOnANegativeWithoutAGradedRowOrAnOpenBead() {
        var grades = Map.of("r900-01", "C", "r900-02", "D", "r900-03", "A");
        String head = "## Outcomes\n\n| claim | outcome | ledger row id | bead |\n| --- | --- | --- | --- |\n";
        assertEquals(List.of(), negatives(head + "| x | negative | r900-01 | |\n| y | not met | r900-02, r900-03 | |\n", grades));
        assertEquals(1, negatives(head + "| x | negative | r900-09 | |\n", grades).size(), "a row that does not exist");
        assertEquals(1, negatives(head + "| x | negative | r900-02 | |\n", grades).size(), "a row graded D");
        assertEquals(1, negatives(head + "| x | not met | | |\n", grades).size(), "no row cited");
        assertEquals(1, negatives(head + "| x | negative | not yet understood | |\n", grades).size(), "not yet understood without a bead");
        assertEquals(1, negatives(head + "| x | negative | not yet understood | tomorrow |\n", grades).size(), "a bead that is not an id");
        assertEquals(List.of(), negatives(head + "| x | negative | not yet understood | lamina-q1z |\n", grades));
        assertEquals(List.of(), negatives(head + "| x | met | r900-02 | |\n", grades), "only negatives and not-met rows are held to the rule");
    }

    @Test
    void ruleFourFailsOnAWeakRowWithoutDetectableOrBead() {
        var out = new TreeSet<String>();
        ledgerCells(ledger(row("r900-01", "D", "lamina-a", ""), row("r900-02", "E", "none", "0.1"), row("lam-04", "C", "", ""), row("r900-03", "B", "", ""),
                           row("r900-04", "A", "", ""), row("r900-05", "C", "lamina-b", "0.1")), out);
        assertEquals(Set.of("RDR-900\t4-detectable\tr900-01", "RDR-900\t4-bead\tr900-02", "unattributed\t4-detectable\tlam-04", "unattributed\t4-bead\tlam-04"), out);
    }

    @Test
    void ruleFiveFailsOnAHarnessThatIsNotTracked() {
        var tracked = List.of("src/test/java/a/b/RealHarness.java", "src/test/java/a/b/Other.java", "src/test/resources/a/data.txt");
        assertEquals(List.of(), untrackedHarnesses("The RealHarness runs it, as do src/test/java/a/b/Other.java, src/test/java/.../b/Other.java, src/test/resources/a/ and src/test/resources/a/data.txt.", tracked));
        assertEquals(List.of("names GhostHarness, which is not a tracked file"), untrackedHarnesses("See GhostHarness.", tracked));
        assertEquals(List.of("names MyStudy, which is not a tracked file"), untrackedHarnesses("MyStudy.", tracked));
        assertEquals(List.of("names SizeProbe, which is not a tracked file"), untrackedHarnesses("the SizeProbe, then", tracked));
        assertEquals(List.of("names src/test/java/a/b/Gone.java, which is not a tracked file"), untrackedHarnesses("in src/test/java/a/b/Gone.java.", tracked));
        assertEquals(List.of("names src/test/java/.../c/Other.java, which is not a tracked file"), untrackedHarnesses("src/test/java/.../c/Other.java", tracked), "an elided path with the wrong tail");
        assertEquals(List.of("names src/test/nothing/, which is not a tracked file"), untrackedHarnesses("src/test/nothing/", tracked));
        assertTrue(violations(corpus(GOOD_RDR, GOOD_PM + "\nRun GhostHarness.\n", LEDGER_C)).contains("RDR-900\t5-harness\tnames GhostHarness, which is not a tracked file"));
    }

    @Test
    void ruleSixFailsOnAnAcceptedOrClosedRdrWithoutAGateRecordOrWaiver() {
        String noGate = GOOD_RDR.replace("Gate round 1 — PASSED", "revised once");
        assertTrue(violations(corpus(noGate, GOOD_PM, LEDGER_C)).contains("RDR-900\t6-gate\tno passed gate round and no 'without a formal gate' waiver in the Revision History"));
        assertTrue(violations(corpus(noGate.replace("status: closed", "status: accepted"), GOOD_PM, LEDGER_C)).stream().anyMatch(v -> v.contains("\t6-gate\t")));
        assertEquals(Set.of(), violations(corpus(noGate.replace("status: closed", "status: draft"), GOOD_PM, LEDGER_C)), "a draft needs no gate");
        assertEquals(Set.of(), violations(corpus(noGate.replace("revised once", "accepted as written, without a formal gate, by owner decision"), GOOD_PM, LEDGER_C)));
        assertTrue(violations(corpus(GOOD_RDR.replace("PASSED", "BLOCKED"), GOOD_PM, LEDGER_C)).stream().anyMatch(v -> v.contains("\t6-gate\t")), "a blocked round is not a gate record");
        assertEquals(1, gateRecord("# no revision history at all").size());
        assertEquals(1, gateRecord("## Notes\n\n- Gate round 1 — PASSED\n\n## Revision History\n\n- drafted\n").size(), "a gate line outside the Revision History does not count");
        assertEquals(0, gateRecord("## Revision History\n\n- Gate round 1 — PASSED\n\n## Next\n").size());
    }

    @Test
    void ruleSevenFailsOnAMissingOrEmptyCriteriaSection() {
        String table = "| old wording | new wording | data seen before the change | outcome under old | outcome under new |\n| --- | --- | --- | --- | --- |\n";
        assertEquals(List.of("no section headed Criteria changed after acceptance"), criteriaChanged("## Outcomes\n"));
        assertEquals(1, criteriaChanged("## Criteria changed after acceptance\n\nNothing changed.\n").size());
        assertEquals(1, criteriaChanged("## Criteria changed after acceptance\n\nNone. Mostly.\n").size());
        assertEquals(1, criteriaChanged("## Criteria changed after acceptance\n\n").size());
        assertEquals(List.of(), criteriaChanged("## Criteria changed after acceptance\n\nNone.\n"));
        assertEquals(List.of(), criteriaChanged("## Criteria changed after acceptance\n\n" + table + "| .05 | .08 | seeds 1 to 4 | missed | met |\n"));
        assertEquals(1, criteriaChanged("## Criteria changed after acceptance\n\n" + table + "| .05 | .08 | | missed | met |\n").size(), "an empty cell");
        assertEquals(1, criteriaChanged("## Criteria changed after acceptance\n\n" + table).size(), "a table without rows");
        assertEquals(1, criteriaChanged("## Criteria changed after acceptance\n\n| old | new |\n| --- | --- |\n| a | b |\n").size(), "wrong columns");
        assertEquals(List.of(), criteriaChanged("## Criteria changed after acceptance\n\nNone.\n\n## Next heading\n\nprose\n"), "the section ends at the next heading");
    }

    @Test
    void theKnownViolationsFileIsParsedStrictly(@TempDir Path dir) throws IOException {
        Files.createDirectories(dir.resolve("docs/rdr/close"));
        Path file = dir.resolve(KNOWN);
        Files.writeString(file, "rdr\trule\tdetail\tbead\nRDR-900\t2-outcome-table\tx\tlamina-tj7.2\n");
        assertEquals(Set.of("RDR-900\t2-outcome-table\tx"), known(dir));
        Files.writeString(file, "rdr\trule\tdetail\tbead\nRDR-900\t2-outcome-table\tx\ttomorrow\n");
        assertTrue(assertThrows(AssertionError.class, () -> known(dir)).getMessage().contains("bead id"));
        Files.writeString(file, "rdr\trule\tdetail\tbead\nRDR-900\t2-outcome-table\tx\tlamina-a\nRDR-900\t2-outcome-table\tx\tlamina-b\n");
        assertTrue(assertThrows(AssertionError.class, () -> known(dir)).getMessage().contains("twice"));
    }
}
