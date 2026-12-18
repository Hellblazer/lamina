// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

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
 * on a gap that is not listed and on a listed gap that no longer exists, so the list can only shrink. A row's kind is blank (graded before RDR-106) or a
 * claim kind of RDR-106 item 4; an A row of a registered kind names its registration and the audit role's run record (item 8, lamina-4z4.3).
 */
class LedgerTest {

    static final Path LEDGER = Path.of("docs/ledger/ledger.tsv"), CLAIMS = Path.of("docs/ledger/claims.tsv"), KNOWN = Path.of("docs/ledger/known-gaps.tsv");
    static final List<Path> SCOREBOARDS = List.of(Path.of("README.md"), Path.of("docs/README.md"));
    static final Path TESTS = Path.of("src/test/java");

    /** The claim kinds of RDR-106 item 4. Registered kinds need a registration and a run record before a row of theirs is graded A (item 8). */
    static final Set<String> REGISTERED = Set.of("count", "figure-match", "negative-seeded", "mechanism"), UNREGISTERED = Set.of("negative-grid", "deterministic");

    /** The A rows graded before RDR-106, which keep a blank kind; every other A row names its kind (item 8 is not retroactive). */
    static final Set<String> BEFORE_RDR_106 = Set.of("lam-10", "lam-18", "lam-28", "lam-42", "r099-02", "r099-03", "r099-04", "r102-05", "vis-01", "vis-02", "vis-19");

    record Row(String id, String grade, String claim, String evidence, String test, String kind, String registration, String runRecord, String tried, String written) {}

    static Map<String, Row> ledger() throws IOException {
        var rows = new HashMap<String, Row>();
        var lines = Files.readAllLines(LEDGER);
        assertEquals("id\tgrade\tclaim\tweakest\tcheck\tevidence\ttest\tkind\tregistration\trun_record\tconfigs_tried\tconfigs_written\tdetectable", lines.get(0), "ledger header");
        for (String line : lines.subList(1, lines.size())) {
            String[] c = line.split("\t", -1);
            assertEquals(13, c.length, "fields in ledger row " + line);
            assertTrue(c[7].isEmpty() || REGISTERED.contains(c[7]) || UNREGISTERED.contains(c[7]), "kind of " + c[0] + " is not one of " + REGISTERED + " or " + UNREGISTERED + ": " + c[7]);
            assertTrue(c[10].matches("\\d*") && c[11].matches("\\d*"), "configurations tried and written up of " + c[0] + " are counts: " + c[10] + ", " + c[11]);
            assertTrue(c[1].matches("[A-E]"), "grade of " + c[0] + ": " + c[1]);
            assertTrue(!c[2].isBlank(), "claim of " + c[0]);
            assertTrue(rows.put(c[0], new Row(c[0], c[1], c[2], c[5], c[6], c[7], c[8], c[9], c[10], c[11])) == null, "ledger id used twice: " + c[0]);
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

    /**
     * The rules of RDR-106 item 8 on a row graded A, with paths relative to {@code root}: a row graded after RDR-106 names its kind; a row of a registered
     * kind names a registration file under docs/ledger/registrations (not the template) and, as its run record, the record of a round of that registration
     * that passed. On every row, configurations written up are at most those tried.
     */
    static List<String> gradeA(Path root, Row r) throws IOException {
        var out = new ArrayList<String>();
        if (!r.tried().isEmpty() && !r.written().isEmpty() && Long.parseLong(r.written()) > Long.parseLong(r.tried())) {
            out.add(r.id() + " writes up " + r.written() + " configurations of " + r.tried() + " tried");
        }
        if (!r.grade().equals("A")) {
            return out;
        }
        if (r.kind().isEmpty() && !BEFORE_RDR_106.contains(r.id())) {
            out.add("A row " + r.id() + " was graded after RDR-106 and names no kind");
        }
        if (!REGISTERED.contains(r.kind())) {
            return out;
        }
        Path reg = root.resolve("docs/ledger/registrations").resolve(r.registration() + ".md");
        if (!r.registration().matches(Registrations.ID) || r.registration().equals("TEMPLATE") || !Files.isRegularFile(reg)) {
            out.add("A row " + r.id() + " of registered kind " + r.kind() + " names no registration file: " + r.registration());
            return out;
        }
        var parsed = Registrations.parse(r.registration(), Files.readString(reg));
        boolean found = false;
        for (int i = 1; i <= parsed.rounds(); i++) {
            String rec = "docs/ledger/confirmations/" + r.registration() + "/round-" + i + ".md";
            if (rec.equals(r.runRecord()) && rec.equals(parsed.one("## Round " + i, "run-record")) && parsed.passed(i) && Files.isRegularFile(root.resolve(rec))) {
                found = true;
            }
        }
        if (!found) {
            out.add("A row " + r.id() + " of registered kind " + r.kind() + " names no run record of a passed round of " + r.registration() + ": " + r.runRecord());
        }
        return out;
    }

    private static boolean hasHeldReason(List<String> lines) {
        boolean inReason = false;
        for (String line : lines) {
            if (line.startsWith("#")) {
                inReason = line.matches("^#{2,6} (Grade held|Second grading and the grade held).*");
            } else if (inReason && !line.isBlank() && !line.startsWith("<!--")) {
                return true;
            }
        }
        return false;
    }

    /**
     * The grading of passed rounds (RDR-106 item 8, amended): every round of a registration that passed has its result-auditor grade committed as
     * {@code docs/ledger/confirmations/<id>/round-<k>-grade.md}, with {@code grader: result-auditor}, the {@code grading-record} the auditor wrote and a
     * {@code grade}, and a {@code transcript} line for the result-auditor's transcript as {@code scripts/audit-archive} prints it (SHA-256 and the
     * commit of the private audits database; the build cannot reach that database, so {@code scripts/audit-archive verify} checks the hash); a ledger
     * row names the registration and carries that grade. A passed round nobody graded fails the build.
     */
    static List<String> ungraded(Path root, Map<String, Row> rows) throws IOException {
        var out = new ArrayList<String>();
        Path dir = root.resolve("docs/ledger/registrations");
        if (!Files.isDirectory(dir)) {
            return out;
        }
        List<Path> regs;
        try (Stream<Path> list = Files.list(dir)) {
            regs = list.filter(q -> q.getFileName().toString().endsWith(".md") && !q.getFileName().toString().equals("TEMPLATE.md")).sorted().toList();
        }
        for (Path reg : regs) {
            String id = reg.getFileName().toString().replaceFirst("\\.md$", "");
            var parsed = Registrations.parse(id, Files.readString(reg));
            for (int i = 1; i <= parsed.rounds(); i++) {
                if (!parsed.passed(i)) {
                    continue;
                }
                Path g = root.resolve("docs/ledger/confirmations/" + id + "/round-" + i + "-grade.md");
                if (!Files.isRegularFile(g)) {
                    out.add("round " + i + " of " + id + " passed and has no result-auditor grade: " + root.relativize(g));
                    continue;
                }
                var fields = new HashMap<String, String>();
                var gradeLines = Files.readAllLines(g);
                for (String line : gradeLines) {
                    var m = Registrations.FIELD.matcher(line);
                    if (m.matches()) {
                        fields.putIfAbsent(m.group(1), m.group(2).trim());
                    }
                }
                String grade = fields.get("grade");
                if (!"result-auditor".equals(fields.get("grader")) || fields.get("grading-record") == null || grade == null || !grade.matches("[A-E]")) {
                    out.add(root.relativize(g) + " needs grader: result-auditor, a grading-record and a grade A to E");
                    continue;
                }
                var transcripts = gradeLines.stream().filter(l -> l.startsWith("transcript:")).toList();
                if (transcripts.stream().noneMatch(l -> l.matches("transcript: [0-9a-f]{64} dolt:[0-9a-v]{32} result-auditor \\S+"))
                    || !transcripts.stream().allMatch(l -> l.matches("transcript: [0-9a-f]{64} dolt:[0-9a-v]{32} \\S+ \\S+"))) {
                    out.add(root.relativize(g) + " needs a line transcript: <sha256> dolt:<commit> result-auditor <model> from scripts/audit-archive, and every"
                        + " transcript line in that form");
                    continue;
                }
                if (!Integer.toString(i).equals(fields.get("round"))) {
                    out.add(root.relativize(g) + " must declare round: " + i);
                }
                String second = fields.get("grade-2");
                if (!"codex".equals(fields.get("grader-2")) || second == null || !second.matches("[A-E]")
                        || fields.get("grading-record-2") == null
                        || transcripts.stream().noneMatch(l -> l.matches("transcript: [0-9a-f]{64} dolt:[0-9a-v]{32} codex-call \\S+"))) {
                    out.add(root.relativize(g) + " needs the independent Codex grade, record and transcript");
                }
                String held = fields.getOrDefault("grade-held", grade);
                if (!held.matches("[A-E]")) {
                    out.add(root.relativize(g) + " needs grade-held A to E");
                    continue;
                }
                if ((!held.equals(grade) || (second != null && !grade.equals(second))) && !hasHeldReason(gradeLines)) {
                    out.add(root.relativize(g) + " needs a nonempty section explaining the grade held");
                }
                var named = rows.values().stream().filter(r -> r.registration().equals(id)).toList();
                if (named.isEmpty()) {
                    out.add("no ledger row names registration " + id + ", graded " + grade + " in " + root.relativize(g));
                }
                for (Row r : named) {
                    if (!r.grade().equals(held)) {
                        out.add("ledger row " + r.id() + " is graded " + r.grade() + "; the grade held for round " + i + " of " + id + " is " + held);
                    }
                }
            }
        }
        return out;
    }

    @Test
    void everyPassedRoundIsGradedAndItsRowCarriesTheGrade() throws IOException {
        var problems = ungraded(Path.of(""), ledger());
        assertTrue(problems.isEmpty(), String.join("\n", problems));
    }

    @Test
    void aPassedRoundWithoutAGradeOrWithADifferentRowGradeFails(@TempDir Path root) throws IOException {
        registered(root, "c1 pass");
        Row b = new Row("x-1", "B", "claim", "", "", "count", "r1", "docs/ledger/confirmations/r1/round-1.md", "", "");
        assertTrue(ungraded(root, Map.of("x-1", b)).get(0).contains("has no result-auditor grade"));
        Path g = root.resolve("docs/ledger/confirmations/r1/round-1-grade.md");
        Files.writeString(g, "round: 1\ngrader: someone\ngrading-record: t2 title\ngrade: A\n");
        assertTrue(ungraded(root, Map.of("x-1", b)).get(0).contains("needs grader: result-auditor"));
        Files.writeString(g, "round: 1\ngrader: result-auditor\ngrading-record: t2 title\ngrade: A\n");
        assertTrue(ungraded(root, Map.of("x-1", b)).get(0).contains("needs a line transcript"));
        Files.writeString(g, "round: 1\ngrader: result-auditor\ngrading-record: t2 title\ngrade: A\ntranscript: abc dolt:x result-auditor claude\n");
        assertTrue(ungraded(root, Map.of("x-1", b)).get(0).contains("needs a line transcript"));
        String graded = "round: 1\ngrader: result-auditor\ngrading-record: your record\ngrade: A\n"
                + "transcript: " + "a".repeat(64) + " dolt:" + "b".repeat(32) + " result-auditor claude\n";
        Files.writeString(g, graded);
        assertTrue(ungraded(root, Map.of("x-1", b)).stream().anyMatch(x -> x.contains("independent Codex grade")));
        graded += "grader-2: codex\ngrade-2: A\ngrading-record-2: codex.md\ntranscript: " + "c".repeat(64)
                  + " dolt:" + "d".repeat(32) + " codex-call codex\n";
        Files.writeString(g, graded);
        assertTrue(ungraded(root, Map.of("x-1", b)).get(0).contains("is graded B"));
        Files.writeString(g, graded + "grade-held: B\n");
        assertTrue(ungraded(root, Map.of("x-1", b)).stream().anyMatch(x -> x.contains("explaining the grade held")));
        Files.writeString(g, graded + "grade-held: B\n\n## Grade held\nThe user selected B after reviewing both grades.\n");
        assertEquals(List.of(), ungraded(root, Map.of("x-1", b)));
        Files.writeString(g, graded);
        assertTrue(ungraded(root, Map.of()).get(0).contains("no ledger row names registration r1"));
        Row a = new Row("x-1", "A", "claim", "", "", "count", "r1", "docs/ledger/confirmations/r1/round-1.md", "", "");
        assertEquals(List.of(), ungraded(root, Map.of("x-1", a)));
        registered(root, "c1 fail");
        assertEquals(List.of(), ungraded(root, Map.of("x-1", b)), "a failed round needs no grade");
    }

    /**
     * The audit role's own transcript (audit-role.md step 6): a run record that names the audit role's identity, which every record from 2026-12-17 does,
     * carries a {@code transcript} line for that session as {@code scripts/audit-archive} prints it, grader {@code audit-role}. The build cannot reach
     * the private audits database; {@code scripts/audit-archive check} verifies the hashes.
     */
    static List<String> runRecordsWithoutTranscript(Path root) throws IOException {
        var out = new ArrayList<String>();
        Path dir = root.resolve("docs/ledger/confirmations");
        if (!Files.isDirectory(dir)) {
            return out;
        }
        List<Path> records;
        try (Stream<Path> walk = Files.walk(dir)) {
            records = walk.filter(q -> q.getFileName().toString().matches("round-\\d+\\.md")).sorted().toList();
        }
        for (Path r : records) {
            var lines = Files.readAllLines(r);
            if (lines.stream().noneMatch(l -> l.startsWith("identity:"))) {
                continue;
            }
            if (lines.stream().noneMatch(l -> l.matches("transcript: [0-9a-f]{64} dolt:[0-9a-v]{32} audit-role \\S+"))) {
                out.add(root.relativize(r) + " names an identity and needs a line transcript: <sha256> dolt:<commit> audit-role <model> from scripts/audit-archive");
            }
        }
        return out;
    }

    @Test
    void everyRunRecordWithAnIdentityCarriesTheAuditRolesTranscript() throws IOException {
        var problems = runRecordsWithoutTranscript(Path.of(""));
        assertTrue(problems.isEmpty(), String.join("\n", problems));
    }

    @Test
    void aRunRecordWithAnIdentityAndNoTranscriptFails(@TempDir Path root) throws IOException {
        Path r = root.resolve("docs/ledger/confirmations/r1/round-1.md");
        Files.createDirectories(r.getParent());
        Files.writeString(r, "round: 1\nsession: s\n");
        assertEquals(List.of(), runRecordsWithoutTranscript(root), "a record from before 2026-12-17 has no identity and needs no transcript");
        Files.writeString(r, "round: 1\nsession: s\nidentity: i594\n");
        assertTrue(runRecordsWithoutTranscript(root).get(0).contains("needs a line transcript"));
        Files.writeString(r, "round: 1\nsession: s\nidentity: i594\ntranscript: " + "a".repeat(64) + " dolt:" + "b".repeat(32) + " result-auditor codex\n");
        assertTrue(runRecordsWithoutTranscript(root).get(0).contains("needs a line transcript"), "the transcript must be the audit role's");
        Files.writeString(r, "round: 1\nsession: s\nidentity: i594\ntranscript: " + "a".repeat(64) + " dolt:" + "b".repeat(32) + " audit-role codex\n");
        assertEquals(List.of(), runRecordsWithoutTranscript(root));
        Files.writeString(root.resolve("docs/ledger/confirmations/r1/round-1-grade.md"), "identity: i1\n");
        assertEquals(List.of(), runRecordsWithoutTranscript(root), "grade files are not run records");
    }

    static Set<String> gaps() throws IOException {
        var rows = ledger();
        var gaps = new TreeSet<String>();
        for (Row r : rows.values()) {
            if (!r.grade().equals("A")) {
                var problems = gradeA(Path.of(""), r);
                assertTrue(problems.isEmpty(), String.join("\n", problems));
                continue;
            }
            if (r.evidence().isBlank()) {
                gaps.add("A-without-record " + r.id());
            } else {
                for (String e : r.evidence().split(",")) {
                    assertTrue(Files.exists(Path.of(e.trim())), "record of " + r.id() + " is not in the repository: " + e);
                }
            }
            var problems = gradeA(Path.of(""), r);
            assertTrue(problems.isEmpty(), String.join("\n", problems));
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

    static Row row(String id, String kind, String registration, String runRecord, String tried, String written) {
        return new Row(id, "A", "claim", "", "", kind, registration, runRecord, tried, written);
    }

    static Path registered(Path root, String outcome) throws IOException {
        Files.createDirectories(root.resolve("docs/ledger/confirmations/r1"));
        Files.createDirectories(root.resolve("docs/ledger/registrations"));
        Files.writeString(root.resolve("docs/ledger/registrations/r1.md"), Registrations.S1 + "\nstudy: demo\n\n" + Registrations.S2 + "\nsession: auditor\n\n"
                + Registrations.S3 + "\nscorer-commit: abc1234\n\n## Round 1\nrun-record: docs/ledger/confirmations/r1/round-1.md\noutcome: " + outcome + "\nearlier-rounds: none\n");
        Files.writeString(root.resolve("docs/ledger/registrations/TEMPLATE.md"), "template\n");
        Files.writeString(root.resolve("docs/ledger/confirmations/r1/round-1.md"), "round: 1\n");
        return root;
    }

    @Test
    void aRegisteredARowNeedsItsRegistrationAndAPassedRoundsRecord(@TempDir Path root) throws IOException {
        registered(root, "c1 pass");
        assertEquals(List.of(), gradeA(root, row("x-1", "count", "r1", "docs/ledger/confirmations/r1/round-1.md", "3", "1")));
        assertTrue(gradeA(root, row("x-1", "count", "TEMPLATE", "docs/ledger/registrations/TEMPLATE.md", "", "")).get(0).contains("names no registration file"));
        assertTrue(gradeA(root, row("x-1", "count", "../registrations/r1", "docs/ledger/confirmations/r1/round-1.md", "", "")).get(0).contains("names no registration file"));
        assertTrue(gradeA(root, row("x-1", "count", "r1", "docs/ledger/registrations/r1.md", "", "")).get(0).contains("names no run record"));
        assertTrue(gradeA(root, row("x-1", "mechanism", "r1", "docs/ledger/confirmations/r1/round-2.md", "", "")).get(0).contains("names no run record"));
    }

    @Test
    void aFailedOrVoidRoundCannotCarryAnARow(@TempDir Path root) throws IOException {
        registered(root, "c1 fail");
        assertTrue(gradeA(root, row("x-1", "count", "r1", "docs/ledger/confirmations/r1/round-1.md", "", "")).get(0).contains("names no run record"));
        registered(root, "void: seed lost");
        assertTrue(gradeA(root, row("x-1", "count", "r1", "docs/ledger/confirmations/r1/round-1.md", "", "")).get(0).contains("names no run record"));
    }

    @Test
    void aNewARowNamesItsKindAndWritesUpNoMoreConfigurationsThanItTried(@TempDir Path root) throws IOException {
        assertTrue(gradeA(root, row("new-01", "", "", "", "", "")).get(0).contains("names no kind"));
        assertEquals(List.of(), gradeA(root, row("lam-10", "", "", "", "", "")));
        assertEquals(List.of(), gradeA(root, row("new-01", "deterministic", "", "", "", "")));
        assertTrue(gradeA(root, row("new-01", "negative-grid", "", "", "2", "5")).get(0).contains("writes up 5 configurations of 2 tried"));
    }

    /** Prints the gaps of the working tree, one per line, for writing known-gaps.tsv. */
    public static void main(String[] a) throws IOException {
        gaps().forEach(System.out::println);
    }
}
