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
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The close of an RDR as a build rule (lamina-tj7.2). The rules are written out in {@code docs/rdr/close/README.md}. For every RDR whose frontmatter
 * status is closed the test reads the RDR, its post-mortem and the ledger and checks: (1) a post-mortem exists; (2) it holds a Markdown table under a
 * heading "Outcomes" with the columns claim, outcome, ledger row id and bead; (3) a negative or not-met row, and a partly-met row that cites a ledger row
 * graded D or E, either says "not yet understood" and names a bead id, or cites ledger rows that all exist, at least one with a closing registration
 * and a tracked run record of it whose positive control passed (lamina-tj7.1); (5) every harness class or src/test path the RDR or post-mortem names is a tracked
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
    static final Path REGISTRATIONS = Path.of("docs/ledger/registrations");
    static final Pattern LEDGER_ID = Pattern.compile("r[0-9]{3}-[0-9]+|lam-[0-9]+|vis-[0-9]+|readme-[0-9]+");

    /**
     * What the rules read: RDR texts and post-mortem texts by RDR id, the ledger rows (13 fields), the tracked paths of the repository, the text of each
     * run record a ledger row names by the path in its {@code run_record} cell, and the text of each registration by its id. Only tracked files are read
     * into the last two: an untracked, absolute or {@code ..} path is absent.
     */
    record Corpus(Map<String, String> rdrs, Map<String, String> postMortems, List<String[]> ledger, List<String> tracked, Map<String, String> runRecords,
                  Map<String, String> registrations) {}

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
        var tracked = new Registrations.Git(root).run("ls-files").lines().toList();
        var trackedSet = new java.util.HashSet<>(tracked);
        var ledger = new ArrayList<String[]>();
        var runRecords = new TreeMap<String, String>();
        for (String line : lines.subList(1, lines.size())) {
            String[] c = line.split("\t", -1);
            assertEquals(13, c.length, "fields in ledger row " + line);
            ledger.add(c);
            String record = c[9].strip();
            if (trackedSet.contains(record) && Files.isRegularFile(root.resolve(record))) {
                runRecords.put(record, Files.readString(root.resolve(record)));
            }
        }
        var registrations = new TreeMap<String, String>();
        for (String path : tracked) {
            Path file = Path.of(path);
            String name = file.getFileName().toString();
            if (REGISTRATIONS.equals(file.getParent()) && name.endsWith(".md") && !name.equals("TEMPLATE.md")) {
                registrations.put(name.substring(0, name.length() - 3), Files.readString(root.resolve(path)));
            }
        }
        return new Corpus(rdrs, postMortems, ledger, tracked, runRecords, registrations);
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
     * Whether the row's evidence shows its positive control passed. The row cites a registration and a run record at
     * {@code docs/ledger/confirmations/<registration>/round-<n>.md}, a tracked file. The registration is tracked, is a closing registration and reserves
     * the row's id. The record, parsed as a run record, has exactly one {@code positive-control} value, {@code passed}, no malformed entry, and a result
     * line that is well formed, reaches its expected count and equals the section 1 line's {@code expected=<count> of <n>}. A line in an HTML comment
     * is not a field, and a {@code failed} line beside a {@code passed} one is a second value.
     */
    static boolean controlPassed(String[] row, Corpus c) {
        String registration = row[8].strip(), record = row[9].strip();
        Matcher m = Pattern.compile("docs/ledger/confirmations/" + Pattern.quote(registration) + "/round-([1-9][0-9]*)\\.md").matcher(record);
        if (!registration.matches(Registrations.ID) || registration.equals("TEMPLATE") || !m.matches() || !c.tracked().contains(record)) {
            return false;
        }
        String registrationText = c.registrations().get(registration), recordText = c.runRecords().get(record);
        if (registrationText == null || recordText == null) {
            return false;
        }
        var parsed = Registrations.parse(registration, registrationText);
        if (!parsed.closing() || !parsed.claimKeys().contains(row[0])) {
            return false;
        }
        // The record must be the one the registration's own round section names, so RegistrationTest's checks of that
        // round (session, commits, log) apply to it; a file dropped under confirmations/ beside no round does not count.
        String round = "## Round " + m.group(1), outcome = parsed.one(round, "outcome");
        if (!record.equals(parsed.one(round, "run-record")) || outcome == null || outcome.startsWith("void:")) {
            return false;
        }
        var run = Registrations.parse("record", Registrations.RECORD + "\n" + recordText);
        var problems = new ArrayList<String>();
        Registrations.positiveControl(parsed, run, Integer.parseInt(m.group(1)), problems);
        return run.malformed().isEmpty() && run.all(Registrations.RECORD, "positive-control").equals(List.of("passed")) && problems.isEmpty();
    }

    /**
     * Rule 3: a row whose outcome is negative or not met, or partly met when a ledger row it cites is graded D or E, says "not yet understood" in the
     * ledger column and names a bead id (its form only: the bead's state is not in the build), or cites ledger rows that all exist, at least one of
     * them with evidence that {@link #controlPassed} accepts: a closing registration that reserves the row's id and a tracked run record of it whose
     * positive control passed (lamina-tj7.1). The grade does not count: a row
     * without such a record has not shown that its scorer can see the event it reports absent. A partly-met row that says "not yet understood" cites no row.
     */
    static List<String> negatives(String postMortem, Map<String, String[]> rows, Corpus evidence) {
        var out = new ArrayList<String>();
        var table = outcomeRows(postMortem, new ArrayList<>());
        for (int i = 0; i < table.size(); i++) {
            var row = table.get(i);
            String outcome = row.get(1).toLowerCase(), ledger = row.get(2), bead = row.get(3);
            boolean partly = outcome.equals("partly met");
            if (!outcome.equals("negative") && !outcome.equals("not met") && !partly) {
                continue;
            }
            String where = "outcome row " + (i + 1) + " (" + outcome + ")";
            if (ledger.equalsIgnoreCase(NOT_YET)) {
                if (!partly && !BEAD.matcher(bead).matches()) {
                    out.add(where + " says '" + NOT_YET + "' and names no open bead id: '" + bead + "'");
                }
                continue;
            }
            var ids = ledger.isBlank() ? new String[0] : ledger.split("[,;\\s]+");
            if (partly && Stream.of(ids).noneMatch(id -> rows.containsKey(id) && rows.get(id)[1].matches("[DE]"))) {
                continue;
            }
            boolean shown = false, graded = false;
            for (String id : ids) {
                String[] cited = rows.get(id);
                if (cited == null) {
                    out.add(where + " cites ledger row '" + id + "', which does not exist");
                } else {
                    shown |= controlPassed(cited, evidence);
                    graded |= cited[1].matches("[ABC]");
                }
            }
            if (ids.length == 0) {
                out.add(where + " cites no ledger row and does not say '" + NOT_YET + "'");
            } else if (!shown && Stream.of(ids).allMatch(rows::containsKey)) {
                out.add(where + (graded ? " cites no ledger row with a registration and a run record whose positive control passed: "
                                        : " cites only rows graded D or E: ") + ledger);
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
        var rows = new HashMap<String, String[]>();
        c.ledger().forEach(r -> rows.put(r[0], r));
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
            negatives(pm, rows, c).forEach(d -> out.add(id + "\t3-negative\t" + d));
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

    /** The same with a registration and the run record it names, in a 13-field row. */
    static String row(String id, String grade, String check, String detectable, String registration, String runRecord) {
        return String.join("\t", id, grade, "claim", "weakest", check, "", "", "", registration, runRecord, "", "", detectable);
    }

    static final String RECORD_900 = "docs/ledger/confirmations/r900/round-1.md";
    static final String PASSED = "round: 1\npositive-control-result: 20 of 20, expected 20\npositive-control: passed\n";
    static final String FAILED = "round: 1\npositive-control-result: 3 of 20, expected 20\npositive-control: failed\n";

    /** Section 1 of a closing registration that reserves these ledger row ids, each a negative; its control expects 20 of 20 (or what {@code bound} says). */
    static String registration(String bound, String kind, String... ids) {
        var b = new StringBuilder(Registrations.S1 + "\nstudy: demo\n");
        for (int i = 0; i < ids.length; i++) {
            b.append("claim: c").append(i + 1).append(" | ").append(kind).append(" | the effect is absent | null the effect is present | ").append(ids[i]).append('\n');
        }
        b.append("closes: RDR-900 gap 1\npositive-control: arm B in the same window, ").append(bound).append('\n');
        String id = ids[0].substring(0, ids[0].indexOf('-'));
        for (int n = 1; n <= 9; n++) { // a round section for every record path the tests cite
            b.append("\n## Round ").append(n).append("\nrun-record: docs/ledger/confirmations/").append(id).append("/round-").append(n).append(".md\noutcome: c1 pass\n");
        }
        return b.toString();
    }

    @Test
    void ruleThreeNeedsTheRegistrationsOwnRoundToNameTheRecord() {
        var rows = byId(row("r900-01", "C", "", "", "r900", RECORD_900));
        String negative = "## Outcomes\n| claim | outcome | ledger row id | bead |\n|---|---|---|---|\n| x | negative | r900-01 | - |\n";
        var good = evidence(Map.of(RECORD_900, PASSED), Map.of("r900", REG_900));
        assertEquals(List.of(), negatives(negative, rows, good), "the control: a record its registration's round names");
        String noRound = REG_900.substring(0, REG_900.indexOf("\n## Round 1"));
        assertEquals(1, negatives(negative, rows, evidence(Map.of(RECORD_900, PASSED), Map.of("r900", noRound))).size(), "no round section");
        String elsewhere = REG_900.replace("run-record: " + RECORD_900, "run-record: docs/ledger/confirmations/r900/round-7.md");
        assertEquals(1, negatives(negative, rows, evidence(Map.of(RECORD_900, PASSED), Map.of("r900", elsewhere))).size(), "the round names another file");
        String voided = REG_900.replaceFirst("outcome: c1 pass", "outcome: void: the run was interrupted");
        assertEquals(1, negatives(negative, rows, evidence(Map.of(RECORD_900, PASSED), Map.of("r900", voided))).size(), "a void round");
    }

    static final String REG_900 = registration("expected=20 of 20", "negative-seeded", "r900-01", "r900-02", "r900-03", "r900-04", "r900-05", "r900-06", "r900-07",
                                               "r900-08", "r900-09", "r900-10", "r900-11", "r900-12", "r900-13", "r900-14", "r900-15", "r900-16", "r900-17", "r900-18");

    /** Evidence for rule 3: the records and registrations by key; every record path is tracked except those named in {@code untracked}. */
    static Corpus evidence(Map<String, String> records, Map<String, String> registrations, String... untracked) {
        var tracked = new ArrayList<>(records.keySet());
        tracked.removeAll(List.of(untracked));
        return new Corpus(Map.of(), Map.of(), List.of(), tracked, records, registrations);
    }

    static Corpus corpus(String rdr, String pm, String... rows) {
        var postMortems = new TreeMap<String, String>();
        if (pm != null) {
            postMortems.put("RDR-900", pm);
        }
        return new Corpus(Map.of("RDR-900", rdr), postMortems, ledger(rows),
                          List.of("src/test/java/a/b/RealHarness.java", "src/test/java/a/b/Other.java", RECORD_900), Map.of(RECORD_900, PASSED), Map.of("r900", REG_900));
    }

    static final String LEDGER_C = row("r900-01", "C", "lamina-xyz", "0.05", "r900", RECORD_900);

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

    private static Map<String, String[]> byId(String... rows) {
        var out = new HashMap<String, String[]>();
        for (String[] r : ledger(rows)) {
            out.put(r[0], r);
        }
        return out;
    }

    private static final String HEAD = "## Outcomes\n\n| claim | outcome | ledger row id | bead |\n| --- | --- | --- | --- |\n";
    private static final String SHOWN = " cites no ledger row with a registration and a run record whose positive control passed: ";
    private static final String REGD = "docs/ledger/confirmations/r900/round-";

    @Test
    void ruleThreeFailsOnANegativeWithoutARegisteredRunWhoseControlPassed() {
        var rows = byId(row("r900-01", "C", "", "", "r900", REGD + "1.md"),      // registered, control passed
                        row("r900-02", "D", "", "", "r900", REGD + "2.md"),      // registered, control failed
                        row("r900-03", "A", "", "", "", ""),                      // graded A, no registration
                        row("r900-04", "C", "", "", "r900", ""),                  // registration, no run record cell
                        row("r900-05", "B", "", "", "r900", REGD + "9.md"),      // run record cell names a file that is not there
                        row("r900-06", "D", "", "", "r900", REGD + "3.md"),      // the line sits in prose, not on a line of its own
                        row("r900-07", "E", "", "", "", ""),
                        row("r900-08", "D", "", "", "r900", REGD + "4.md"));     // a result line without the verdict line
        var records = Map.of(REGD + "1.md", PASSED, REGD + "2.md", FAILED, REGD + "3.md", "see positive-control: passed in the notes\n",
                             REGD + "4.md", "positive-control-result: 20 of 20, expected 20\n");
        var evidence = evidence(records, Map.of("r900", REG_900));
        assertEquals(List.of(), negatives(HEAD + "| x | negative | r900-01 | |\n| y | not met | r900-03, r900-01 | |\n", rows, evidence));
        assertEquals(List.of(), negatives(HEAD + "| x | negative | r900-02, r900-01 | |\n", rows, evidence), "one passed control among the cited rows is enough");
        assertEquals(1, negatives(HEAD + "| x | negative | r900-09 | |\n", rows, evidence).size(), "a row that does not exist");
        assertEquals(List.of("outcome row 1 (negative) cites ledger row 'r900-09', which does not exist"),
                     negatives(HEAD + "| x | negative | r900-01, r900-09 | |\n", rows, evidence), "every cited row must exist, whatever the others show");
        assertEquals(List.of("outcome row 1 (negative)" + SHOWN + "r900-03"), negatives(HEAD + "| x | negative | r900-03 | |\n", rows, evidence), "graded A, no registration");
        assertEquals(List.of("outcome row 1 (negative) cites only rows graded D or E: r900-02"), negatives(HEAD + "| x | negative | r900-02 | |\n", rows, evidence),
                     "registered, but the control failed, and graded D");
        assertEquals(List.of("outcome row 1 (negative)" + SHOWN + "r900-01"),
                     negatives(HEAD + "| x | negative | r900-01 | |\n", rows, evidence(Map.of(REGD + "1.md", FAILED), Map.of("r900", REG_900))), "graded C, but the control failed");
        assertEquals(List.of("outcome row 1 (negative) cites only rows graded D or E: r900-07"), negatives(HEAD + "| x | negative | r900-07 | |\n", rows, evidence));
        for (String id : List.of("r900-04", "r900-05", "r900-06", "r900-08")) {
            assertEquals(1, negatives(HEAD + "| x | not met | " + id + " | |\n", rows, evidence).size(), id);
        }
        assertEquals(1, negatives(HEAD + "| x | negative | r900-01 | |\n", rows, evidence(Map.of(), Map.of("r900", REG_900))).size(), "a run record that is not on disk shows nothing");
        assertEquals(1, negatives(HEAD + "| x | not met | | |\n", rows, evidence).size(), "no row cited");
        assertEquals(1, negatives(HEAD + "| x | negative | not yet understood | |\n", rows, evidence).size(), "not yet understood without a bead");
        assertEquals(1, negatives(HEAD + "| x | negative | not yet understood | tomorrow |\n", rows, evidence).size(), "a bead that is not an id");
        assertEquals(List.of(), negatives(HEAD + "| x | negative | not yet understood | lamina-q1z |\n", rows, evidence));
        assertEquals(List.of(), negatives(HEAD + "| x | met | r900-07 | |\n", rows, evidence), "met and withdrawn rows are not held to the rule");
        assertEquals(List.of(), negatives(HEAD + "| x | withdrawn | r900-07 | |\n", rows, evidence));
    }

    /** A bare line is not evidence: each of these rows cites something that looks like a passed control and is refused. */
    @Test
    void ruleThreeRefusesEvidenceThatOnlyLooksLikeAPassedControl() {
        var rows = byId(row("r900-01", "C", "", "", "r900", REGD + "1.md"),
                        row("r900-09", "C", "", "", "r900", "notes/round-1.md"),                          // a bare line in another file
                        row("r900-10", "C", "", "", "r900", REGD + "5.md"),                               // a record that is not tracked
                        row("r901-01", "C", "", "", "r901", "docs/ledger/confirmations/r901/round-1.md"), // a registration that is not closing
                        row("r900-11", "C", "", "", "r900", REGD + "1.md"),                               // a registration that does not reserve the id (below)
                        row("r900-12", "C", "", "", "r900", REGD + "6.md"),                               // 0 of 20 marked passed
                        row("r900-13", "C", "", "", "r900", REGD + "7.md"),                               // passed inside an HTML comment
                        row("r900-14", "C", "", "", "r900", REGD + "8.md"),                               // passed beside a later failed
                        row("r900-18", "C", "", "", "r900", REGD + "9.md"),                               // a well-formed control and a stray malformed line
                        row("r902-01", "C", "", "", "r902", "docs/ledger/confirmations/r902/round-1.md"), // the record's count differs from the registered bound
                        row("r900-15", "C", "", "", "r900", "docs/ledger/confirmations/r900/../r900/round-1.md"),
                        row("r900-16", "C", "", "", "r900", "/abs/docs/ledger/confirmations/r900/round-1.md"),
                        row("r900-17", "C", "", "", "../r900", "docs/ledger/confirmations/../r900/round-1.md"));
        String bare = "positive-control: passed\n";
        var records = new java.util.HashMap<String, String>();
        records.put(REGD + "1.md", PASSED);
        records.put("notes/round-1.md", PASSED);
        records.put(REGD + "5.md", PASSED);
        records.put("docs/ledger/confirmations/r901/round-1.md", PASSED);
        records.put(REGD + "6.md", "positive-control-result: 0 of 20, expected 20\npositive-control: passed\n");
        records.put(REGD + "7.md", "positive-control-result: 20 of 20, expected 20\n<!--\npositive-control: passed\n-->\n");
        records.put(REGD + "8.md", PASSED + "positive-control: failed\n");
        records.put(REGD + "9.md", PASSED + "Note: a stray line\n");
        records.put("docs/ledger/confirmations/r902/round-1.md", PASSED);
        records.put("docs/ledger/confirmations/r900/../r900/round-1.md", PASSED);
        records.put("/abs/docs/ledger/confirmations/r900/round-1.md", PASSED);
        records.put("docs/ledger/confirmations/../r900/round-1.md", PASSED);
        var registrations = Map.of("r900", REG_900.replace("claim: c11 | negative-seeded | the effect is absent | null the effect is present | r900-11\n", ""),
                                   "r901", registration("expected=20 of 20", "count", "r901-01").replace("closes: RDR-900 gap 1\n", ""),
                                   "r902", registration("expected=30 of 30", "negative-seeded", "r902-01"));
        var evidence = evidence(records, registrations, REGD + "5.md");
        assertEquals(List.of(), negatives(HEAD + "| x | negative | r900-01 | |\n", rows, evidence), "the control: the same evidence, unharmed, passes");
        for (String id : List.of("r900-09", "r900-10", "r901-01", "r900-11", "r900-12", "r900-13", "r900-14", "r900-18", "r902-01", "r900-15", "r900-16", "r900-17")) {
            assertEquals(List.of("outcome row 1 (negative)" + SHOWN + id), negatives(HEAD + "| x | negative | " + id + " | |\n", rows, evidence), id);
        }
        assertEquals(1, negatives(HEAD + "| x | negative | r900-01 | |\n", rows,
                                  evidence(Map.of(REGD + "1.md", bare), registrations)).size(), "a bare line has no result line");
    }

    @Test
    void ruleThreeHoldsAPartlyMetRowThatCitesAWeakRowToTheSameRule() {
        var rows = byId(row("r900-01", "C", "", "", "r900", REGD + "1.md"), row("r900-02", "D", "", "", "", ""), row("r900-03", "E", "", "", "r900", REGD + "1.md"),
                        row("r900-04", "A", "", "", "", ""));
        var evidence = evidence(Map.of(REGD + "1.md", PASSED), Map.of("r900", REG_900));
        assertEquals(List.of("outcome row 1 (partly met) cites only rows graded D or E: r900-02"), negatives(HEAD + "| x | partly met | r900-02 | |\n", rows, evidence));
        assertEquals(List.of("outcome row 1 (partly met)" + SHOWN + "r900-02, r900-04"), negatives(HEAD + "| x | partly met | r900-02, r900-04 | |\n", rows, evidence));
        assertEquals(List.of(), negatives(HEAD + "| x | partly met | r900-03 | |\n", rows, evidence), "a weak row with a passed control is shown");
        assertEquals(List.of(), negatives(HEAD + "| x | partly met | r900-02, r900-01 | |\n", rows, evidence));
        assertEquals(List.of(), negatives(HEAD + "| x | partly met | r900-04 | |\n", rows, evidence), "a partly met row that cites no D or E row is not held to the rule");
        assertEquals(List.of(), negatives(HEAD + "| x | partly met | r900-09 | |\n", rows, evidence), "a row that does not exist is no D or E row");
        assertEquals(List.of(), negatives(HEAD + "| x | partly met | not yet understood | |\n", rows, evidence));
        assertEquals(List.of(), negatives(HEAD + "| x | partly met | | |\n", rows, evidence));
    }

    @Test
    void aNegativeWithoutAPassedControlFailsTheCloseWhateverItsGrade() {
        String noRecord = row("r900-01", "A", "lamina-xyz", "0.05");
        var violations = violations(corpus(GOOD_RDR, GOOD_PM, noRecord));
        assertEquals(Set.of("RDR-900\t3-negative\toutcome row 2 (negative) cites no ledger row with a registration and a run record whose positive control passed: r900-01"),
                     violations);
        var failed = new Corpus(Map.of("RDR-900", GOOD_RDR), Map.of("RDR-900", GOOD_PM), ledger(LEDGER_C), List.of(RECORD_900), Map.of(RECORD_900, FAILED), Map.of("r900", REG_900));
        assertTrue(violations(failed).stream().anyMatch(v -> v.contains("\t3-negative\t")), "a failed control closes nothing");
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
