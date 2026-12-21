// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The results ledger as a build rule (lamina-4bx). {@code docs/ledger/ledger.tsv} grades every claimed result A to E; this test checks that the table is well
 * formed, that a row graded A names a committed record and a test that exists, and that every row of the two scoreboards that says "Met" is bound in
 * {@code docs/ledger/claims.tsv} to ledger rows that are all graded A. A gap is a "Met" bound to a row that is not graded A, or an A row without its
 * record or its test. The gaps found when the ledger was built (2026-12-13) were listed in a file the test exempted; the last of them was closed on
 * 2026-12-19 and the file is gone, so the test fails on any gap. A row's kind is blank (graded before RDR-106) or a
 * claim kind of RDR-106 item 4; an A row of a registered kind names its registration and the audit role's run record (item 8, lamina-4z4.3).
 */
class LedgerTest {

    static final Path LEDGER = Path.of("docs/ledger/ledger.tsv"), CLAIMS = Path.of("docs/ledger/claims.tsv");
    static final List<Path> SCOREBOARDS = List.of(Path.of("README.md"), Path.of("docs/README.md"));
    static final Path TESTS = Path.of("src/test/java");
    /** Rows of a negative kind with an empty {@code detectable} cell when the rule began (lamina-tj7.1), each with the bead that fills the cell. */
    static final Path DETECTABLE_KNOWN = Path.of("docs/ledger/detectable-known.tsv");
    /** The count of recorded rows today, lowered as the cells are filled and never raised: a new negative row states its detectable effect. */
    static final int DETECTABLE_CEILING = 0;
    static final Set<String> NEGATIVE_KINDS = Set.of("negative-seeded", "negative-grid");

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
     * kind uses an id reserved by its registration and cites the run record of a round of that registration that passed. On every row,
     * configurations written up are at most those tried.
     */
    static List<String> gradeA(Path root, Row r) throws IOException {
        var out = new ArrayList<String>();
        if (!r.tried().isEmpty() && !r.written().isEmpty() && Long.parseLong(r.written()) > Long.parseLong(r.tried())) {
            out.add(r.id() + " writes up " + r.written() + " configurations of " + r.tried() + " tried");
        }
        boolean needsPass = r.grade().equals("A") && REGISTERED.contains(r.kind());
        if (r.grade().equals("A") && r.kind().isEmpty() && !BEFORE_RDR_106.contains(r.id())) {
            out.add("A row " + r.id() + " was graded after RDR-106 and names no kind");
        }
        if (!needsPass && r.registration().isEmpty()) {
            return out;
        }
        Path reg = root.resolve("docs/ledger/registrations").resolve(r.registration() + ".md");
        if (!r.registration().matches(Registrations.ID) || r.registration().equals("TEMPLATE") || !Files.isRegularFile(reg)) {
            out.add("ledger row " + r.id() + " names no registration file: " + r.registration());
            return out;
        }
        var parsed = Registrations.parse(r.registration(), Files.readString(reg));
        checkClaimBinding(r, parsed, out);
        boolean found = false;
        for (int i = 1; i <= parsed.rounds(); i++) {
            String rec = "docs/ledger/confirmations/" + r.registration() + "/round-" + i + ".md";
            var passed = parsed.passedKeys(i);
            if (!passed.isEmpty()) needsPass = true;
            if (rec.equals(r.runRecord()) && rec.equals(parsed.one("## Round " + i, "run-record"))
                    && passed.contains(r.id()) && Files.isRegularFile(root.resolve(rec))) {
                found = true;
            }
        }
        if (needsPass && !found) {
            out.add("ledger row " + r.id() + " of kind " + r.kind() + " names no run record of a passed round of " + r.registration() + ": " + r.runRecord());
        }
        checkKind(r, parsed, out);
        return out;
    }

    private static void checkClaimBinding(Row row, Registrations.Registration registration, List<String> out) {
        if (!registration.claimKeys().contains(row.id())) {
            out.add("ledger row " + row.id() + " cites registration " + registration.id() + ", which has no claim reserved for that row id");
        }
    }

    /** A kind the registration gives its claim decides which of its rules apply; a row cannot name another kind and borrow the lighter ones. */
    private static void checkKind(Row row, Registrations.Registration registration, List<String> out) {
        String kind = registration.kindOf(row.id());
        if (kind != null && !row.kind().equals(kind)) {
            out.add("ledger row " + row.id() + " has kind '" + row.kind() + "', but registration " + registration.id() + " registers its claim as '" + kind + "'");
        }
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
     * row cites that registration and run record, uses a passing candidate's reserved id and carries the grade held. A repeated BY passer has one current
     * row within its family. It cites a round holding the weakest grade for that key. Every passing round still requires its own grade and run record.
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
        // A BY family can repeat a passer while retrying a failed sibling. Check all grade files,
        // then resolve the single current row without relying on registration or round ordering.
        record ByPass(Set<String> family, String key) {}
        var represented = new HashSet<ByPass>();
        var required = new LinkedHashMap<ByPass, String>();
        for (Path reg : regs) {
            String id = reg.getFileName().toString().replaceFirst("\\.md$", "");
            var parsed = Registrations.parse(id, Files.readString(reg));
            var family = parsed.claimKeys();
            var citations = rows.values().stream().filter(r -> r.registration().equals(id)).toList();
            var passingRecords = new HashSet<String>();
            for (int i = 1; i <= parsed.rounds(); i++) {
                var passed = parsed.passedKeys(i);
                if (passed.isEmpty()) {
                    continue;
                }
                Path g = root.resolve("docs/ledger/confirmations/" + id + "/round-" + i + "-grade.md");
                if (!Files.isRegularFile(g)) {
                    out.add("round " + i + " of " + id + " passed and has no result-auditor grade: " + root.relativize(g));
                    continue;
                }
                var gradeLines = Files.readAllLines(g);
                var fields = LedgerHeader.read(gradeLines, g, out);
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
                String record = "docs/ledger/confirmations/" + id + "/round-" + i + ".md";
                if (!record.equals(parsed.one("## Round " + i, "run-record")) || !Files.isRegularFile(root.resolve(record))) {
                    out.add("passed round " + i + " of " + id + " needs its run record " + record);
                }
                passingRecords.add(record);
                var named = citations.stream().filter(r -> r.runRecord().equals(record)).toList();
                for (String key : passed) {
                    String missing = "no ledger row names registration " + id + " and run record " + record + " for " + key;
                    if (parsed.reportsSubset()) {
                        required.putIfAbsent(new ByPass(family, key), missing);
                        // Ledger grades are ordered A (strongest) through E (weakest).
                        Row current = rows.get(key);
                        if (current != null && current.grade().compareTo(held) < 0) {
                            out.add("ledger row " + key + " is graded " + current.grade() + " but " + record + " held " + held);
                        }
                    } else if (named.stream().noneMatch(r -> r.id().equals(key))) {
                        out.add(missing);
                    }
                }
                for (Row r : named) {
                    checkClaimBinding(r, parsed, out);
                    checkKind(r, parsed, out);
                    if (!passed.contains(r.id())) {
                        out.add("ledger row " + r.id() + " has no candidate pass in round " + i + " of " + id);
                    }
                    if (!r.grade().equals(held)) {
                        out.add("ledger row " + r.id() + " is graded " + r.grade() + "; the grade held for round " + i + " of " + id + " is " + held);
                    } else if (parsed.reportsSubset() && passed.contains(r.id())) {
                        represented.add(new ByPass(family, r.id()));
                    }
                }
            }
            if (!passingRecords.isEmpty()) {
                for (Row row : citations) {
                    if (!passingRecords.contains(row.runRecord())) {
                        out.add("ledger row " + row.id() + " names no passing run record of " + id + ": " + row.runRecord());
                    }
                }
            }
        }
        required.forEach((pass, missing) -> {
            if (!represented.contains(pass)) out.add(missing);
        });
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
        Files.writeString(g, graded + "\ngrade-held: B\n\n## Grade held\nSome other prose.\n");
        assertTrue(ungraded(root, Map.of("x-1", b)).stream().anyMatch(x -> x.contains("grade-held outside header")));
        Files.writeString(g, graded + "grade-held: B\n");
        assertTrue(ungraded(root, Map.of("x-1", b)).stream().anyMatch(x -> x.contains("explaining the grade held")));
        Files.writeString(g, graded + "grade-held: B\n\n## Grade held\nThe user selected B after reviewing both grades.\n");
        assertEquals(List.of(), ungraded(root, Map.of("x-1", b)));
        for (String record : List.of("", "docs/ledger/confirmations/r1/round-2.md")) {
            Row wrong = new Row("x-1", "B", "claim", "", "", "count", "r1", record, "", "");
            assertTrue(ungraded(root, Map.of("x-1", wrong)).stream().anyMatch(s -> s.contains("round-1.md")));
        }
        Row unrelated = new Row("x-2", "B", "claim", "", "", "count", "r1", b.runRecord(), "", "");
        for (Map<String, Row> rows : List.of(Map.of("x-2", unrelated), Map.of("x-1", b, "x-2", unrelated))) {
            var problems = ungraded(root, rows);
            assertTrue(problems.stream().anyMatch(p -> p.contains("ledger row x-2") && p.contains("no claim reserved")),
                       problems.toString());
        }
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
    void theLedgerIsWellFormedAndHasNoGap() throws IOException {
        var gaps = gaps();
        assertTrue(gaps.isEmpty(), "ledger gaps. A scoreboard says Met only for rows graded A: have the result-auditor grade the row, or change the verdict word. "
                                   + "An A row names a committed record in its evidence cell and a test that exists in its test cell: " + gaps);
    }

    static Row row(String id, String kind, String registration, String runRecord, String tried, String written) {
        return new Row(id, "A", "claim", "", "", kind, registration, runRecord, tried, written);
    }

    static Path registered(Path root, String outcome) throws IOException {
        Files.createDirectories(root.resolve("docs/ledger/confirmations/r1"));
        Files.createDirectories(root.resolve("docs/ledger/registrations"));
        Files.writeString(root.resolve("docs/ledger/registrations/r1.md"), Registrations.S1
                + "\nstudy: demo\nclaim: c1 | count | recognizes more than half | null p <= 0.5 | x-1\n\n"
                + Registrations.S2 + "\nsession: auditor\n\n"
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
    void aRowCannotNameAnotherKindThanItsRegistrationGivesItsClaim(@TempDir Path root) throws IOException {
        registered(root, "c1 pass");
        String record = "docs/ledger/confirmations/r1/round-1.md";
        assertEquals(List.of(), gradeA(root, row("x-1", "count", "r1", record, "", "")));
        for (String kind : List.of("deterministic", "negative-grid", "mechanism", "")) {
            var problems = gradeA(root, new Row("x-1", "B", "claim", "", "", kind, "r1", record, "", ""));
            assertTrue(problems.stream().anyMatch(p -> p.contains("has kind '" + kind + "', but registration r1 registers its claim as 'count'")), kind + ": " + problems);
        }
    }

    @Test
    void aRegisteredARowUsesTheReservedKeyInsteadOfTheCandidateAlias(@TempDir Path root) throws IOException {
        registered(root, "c1 pass");
        String record = "docs/ledger/confirmations/r1/round-1.md";
        assertEquals(List.of(), gradeA(root, row("x-1", "count", "r1", record, "", "")));
        for (String unrelated : List.of("c1", "x-2")) {
            var problems = gradeA(root, row(unrelated, "count", "r1", record, "", ""));
            assertTrue(problems.stream().anyMatch(p -> p.contains("ledger row " + unrelated) && p.contains("no claim reserved")),
                       problems.toString());
        }
    }

    @Test
    void everyCitedRegistrationMustReserveTheLedgerIdEvenWhenTheRoundFailed(@TempDir Path root) throws IOException {
        registered(root, "c1 fail");
        for (String grade : List.of("B", "C", "D", "E")) {
            Row unrelated = new Row("x-2", grade, "claim", "", "", "count", "r1", "", "", "");
            assertTrue(gradeA(root, unrelated).stream().anyMatch(p -> p.contains("no claim reserved")));
            Row related = new Row("x-1", grade, "claim", "", "", "count", "r1", "", "", "");
            assertEquals(List.of(), gradeA(root, related));
        }
    }

    @Test
    void aPassForOneCandidateCannotBeBorrowedByAnother(@TempDir Path root) throws IOException {
        Path f = root.resolve("docs/ledger/registrations/r1.md");
        var second = row("x-2", "count", "r1", "docs/ledger/confirmations/r1/round-1.md", "", "");
        for (String outcome : List.of("c1 pass", "c1 pass, c20 pass", "c1 pass, c2 pass")) {
            registered(root, outcome);
            Files.writeString(f, Files.readString(f).replace(" | x-1", " | x-1\nclaim: c2 | count | second claim | null p <= 0.6 | x-2"));
            assertEquals(outcome.endsWith(", c2 pass"), gradeA(root, second).isEmpty(), outcome);
        }
    }

    @Test
    void aSubsetDecisionGradesOnlyItsPassersAndAnAllBarsDecisionNeedsEveryPass(@TempDir Path root) throws IOException {
        Path file = root.resolve("docs/ledger/registrations/r1.md");
        String record = "docs/ledger/confirmations/r1/round-1.md";
        var first = row("x-1", "count", "r1", record, "", "");
        var second = row("x-2", "count", "r1", record, "", "");
        registered(root, "c1 pass, c2 fail");
        String family = Files.readString(file).replace(" | x-1", " | x-1\nclaim: c2 | count | second | null p <= 0.6 | x-2\nq: -");
        Files.writeString(file, family);
        assertTrue(!gradeA(root, first).isEmpty());
        assertEquals(List.of(), ungraded(root, Map.of()));
        Files.writeString(file, family.replace(", c2 fail", ""));
        assertTrue(!gradeA(root, first).isEmpty());
        Files.writeString(file, family.replace("q: -", "q: .05"));
        assertEquals(List.of(), gradeA(root, first));
        assertTrue(!gradeA(root, second).isEmpty());
        assertTrue(ungraded(root, Map.of()).stream().anyMatch(s -> s.contains("has no result-auditor grade")));
    }

    private static String pairedGradeB() {
        return "round: 1\ngrader: result-auditor\ngrading-record: first\ngrade: B\n"
                + "transcript: " + "a".repeat(64) + " dolt:" + "b".repeat(32) + " result-auditor claude\n"
                + "grader-2: codex\ngrade-2: B\ngrading-record-2: second\ntranscript: " + "c".repeat(64)
                + " dolt:" + "d".repeat(32) + " codex-call codex\n";
    }

    @Test
    void everyRowNamingAPassingRegistrationMustBindToItsOwnRun(@TempDir Path root) throws IOException {
        registered(root, "c1 pass, c2 pass");
        Path file = root.resolve("docs/ledger/registrations/r1.md");
        String family = Files.readString(file).replace(" | x-1", " | x-1\nclaim: c2 | count | second | null p <= 0.6 | x-2\nq: -");
        Files.writeString(file, family);
        String base = "docs/ledger/confirmations/r1/round-1";
        Files.writeString(root.resolve(base + "-grade.md"), pairedGradeB());
        Row first = new Row("x-1", "B", "claim", "", "", "count", "r1", base + ".md", "", "");
        var missing = ungraded(root, Map.of("x-1", first));
        assertTrue(missing.stream().anyMatch(s -> s.contains("no ledger row names registration r1") && s.endsWith("for x-2")), missing.toString());
        Row second = new Row("x-2", "B", "claim", "", "", "count", "r1", base + ".md", "", "");
        assertEquals(List.of(), ungraded(root, Map.of("x-1", first, "x-2", second)));
        for (String grade : List.of("A", "B", "C", "D", "E")) {
            for (String path : List.of("", "docs/ledger/confirmations/r2/round-1.md")) {
                Row extra = new Row("x-2", grade, "claim", "", "", grade.equals("A") ? "deterministic" : "count", "r1", path, "", "");
                assertTrue(ungraded(root, Map.of("x-1", first, "x-2", extra)).stream().anyMatch(s -> s.contains("ledger row x-2 names no passing run record")));
                assertTrue(gradeA(root, extra).stream().anyMatch(s -> s.contains("names no run record")));
            }
        }
        Files.writeString(file, family.replace("q: -", "q: .05").replace("c2 pass", "c2 fail"));
        Row failed = new Row("x-2", "B", "claim", "", "", "count", "r1", base + ".md", "", "");
        assertTrue(ungraded(root, Map.of("x-1", first, "x-2", failed)).stream().anyMatch(s -> s.contains("x-2 has no candidate pass in round")));
        assertTrue(!gradeA(root, row("x-2", "count", "r1", base + ".md", "", "")).isEmpty());
    }

    @Test
    void eachPassingKeyNeedsItsOwnRowAndCannotSelectABetterRetryGrade(@TempDir Path root) throws IOException {
        registered(root, "c1 pass, c2 fail");
        Path file = root.resolve("docs/ledger/registrations/r1.md");
        String base = "docs/ledger/confirmations/r1/round-";
        String family = Files.readString(file).replace(" | x-1", " | x-1\nclaim: c2 | count | second | null p <= 0.6 | x-2\nq: .05");
        Files.writeString(file, family + "\n## Round 2\nrun-record: " + base + "2.md\noutcome: c1 pass, c2 pass\nearlier-rounds: r1/round-1\n");
        Files.writeString(root.resolve(base + "2.md"), "round: 2\n");
        Files.writeString(root.resolve(base + "1-grade.md"), pairedGradeB().replace(": B", ": D"));
        Files.writeString(root.resolve(base + "2-grade.md"), pairedGradeB().replace("round: 1", "round: 2").replace(": B", ": A"));
        Row first = new Row("x-1", "D", "claim", "", "", "count", "r1", base + "1.md", "", "");
        Row better = row("x-1", "count", "r1", base + "2.md", "", "");
        Row second = row("x-2", "count", "r1", base + "2.md", "", "");
        assertEquals(List.of(), ungraded(root, Map.of("x-1", first, "x-2", second)));
        assertTrue(ungraded(root, Map.of("x-1", better, "x-2", second)).stream().anyMatch(s -> s.contains("x-1") && s.contains("held D")));
        assertTrue(ungraded(root, Map.of("x-1", better)).stream().anyMatch(s -> s.contains("x-2")));
    }

    @Test
    void aGradeIsBoundToTheSpecificRoundCitedByTheRow(@TempDir Path root) throws IOException {
        registered(root, "c1 pass, c2 fail");
        Path file = root.resolve("docs/ledger/registrations/r1.md");
        String base = "docs/ledger/confirmations/r1/round-";
        String family = Files.readString(file).replace(" | x-1", " | x-1\nclaim: c2 | count | second | null p <= 0.6 | x-2\nq: .05");
        Files.writeString(file, family + "\n## Round 2\nrun-record: " + base + "2.md\noutcome: c1 fail, c2 pass\nearlier-rounds: r1/round-1\n");
        Files.writeString(root.resolve(base + "2.md"), "round: 2\n");
        String grade = pairedGradeB();
        Files.writeString(root.resolve(base + "1-grade.md"), grade);
        Files.writeString(root.resolve(base + "2-grade.md"), grade.replace("round: 1", "round: 2"));
        Row first = new Row("x-1", "B", "claim", "", "", "count", "r1", base + "1.md", "", "");
        assertTrue(ungraded(root, Map.of("x-1", first)).stream().anyMatch(s -> s.contains("round-2.md")));
        Files.writeString(root.resolve(base + "2-grade.md"), grade.replace("round: 1", "round: 2").replace(": B", ": C"));
        Row second = new Row("x-2", "C", "claim", "", "", "count", "r1", base + "2.md", "", "");
        assertEquals(List.of(), ungraded(root, Map.of("x-1", first, "x-2", second)));
    }

    @Test
    void aRepeatedByPassKeepsBothGradesAndOneCurrentRow(@TempDir Path root) throws IOException {
        registered(root, "c1 pass, c2 fail");
        Path dir = root.resolve("docs/ledger/registrations");
        String family = Files.readString(dir.resolve("r1.md")).replace(" | x-1", " | x-1\nclaim: c2 | count | second | null p <= 0.6 | x-2\nq: .05");
        String base = "docs/ledger/confirmations/r1/round-";
        String grade = pairedGradeB();
        Files.writeString(root.resolve(base + "1-grade.md"), grade);
        for (String id : List.of("r1", "r2")) {
            boolean same = id.equals("r1");
            String next = same ? base + "2" : "docs/ledger/confirmations/r2/round-1";
            Files.writeString(dir.resolve("r1.md"), same ? family + "\n## Round 2\nrun-record: " + next
                    + ".md\noutcome: c1 pass, c2 fail\nearlier-rounds: r1/round-1\n" : family);
            if (!same) Files.writeString(dir.resolve("r2.md"), family.replace("/r1/", "/r2/").replace("c1 ", "renamed "));
            Files.createDirectories(root.resolve(next).getParent());
            Files.writeString(root.resolve(next + ".md"), "round: " + (same ? 2 : 1) + "\n");
            Path g = root.resolve(next + "-grade.md");
            Files.writeString(g, grade.replace("round: 1", "round: " + (same ? 2 : 1)).replace(": B", ": C"));
            Row row = new Row("x-1", "C", "claim", "", "", "count", id, next + ".md", "", "");
            assertEquals(List.of(), ungraded(root, Map.of("x-1", row)), id);
            Row earlier = new Row("x-1", "B", "claim", "", "", "count", "r1", base + "1.md", "", "");
            assertTrue(ungraded(root, Map.of("x-1", earlier)).stream().anyMatch(s -> s.contains("held C")));
            Path originalGrade = root.resolve(base + "1-grade.md");
            Files.delete(originalGrade);
            assertTrue(ungraded(root, Map.of("x-1", row)).stream().anyMatch(s -> s.contains("has no result-auditor grade")));
            Files.writeString(originalGrade, grade);
            if (!same) {
                Path retry = dir.resolve("r2.md");
                String retained = Files.readString(retry);
                Files.writeString(retry, retained.replace("x-2", "x-3"));
                assertTrue(ungraded(root, Map.of("x-1", row)).stream().anyMatch(s -> s.contains("no ledger row names registration r1")));
                Files.writeString(retry, retained);
            }
            Row wrong = new Row("x-1", "B", "claim", "", "", "count", id, next + ".md", "", "");
            assertTrue(ungraded(root, Map.of("x-1", wrong)).stream().anyMatch(s -> s.contains("is graded B")));
            Files.delete(g);
            assertTrue(ungraded(root, Map.of("x-1", row)).stream().anyMatch(s -> s.contains("has no result-auditor grade")));
        }
    }

    @Test
    void candidateNamesAreNeverParsedAsVerdicts(@TempDir Path root) throws IOException {
        Path file = root.resolve("docs/ledger/registrations/r1.md");
        for (String name : List.of("failed-control", "void-control")) {
            registered(root, name + " pass");
            Files.writeString(file, Files.readString(file).replace("claim: c1", "claim: " + name));
            assertEquals(1, Registrations.parse("r1", Files.readString(file)).ran());
            assertEquals(List.of(), gradeA(root, row("x-1", "count", "r1", "docs/ledger/confirmations/r1/round-1.md", "", "")));
        }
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

    /** The ids of the rows of a negative kind whose {@code detectable} cell is empty, from the 13-field ledger rows. */
    static Set<String> withoutDetectable(List<String[]> rows) {
        var out = new TreeSet<String>();
        for (String[] c : rows) {
            if (NEGATIVE_KINDS.contains(c[7]) && c[12].isBlank()) {
                out.add(c[0]);
            }
        }
        return out;
    }

    /** The ids in a recorded-rows file, {@code id TAB bead}, each with a bead id in its form; a header, no blank id, no id twice. */
    static Set<String> recordedWithoutDetectable(Path file) throws IOException {
        var lines = Files.readAllLines(file);
        assertEquals("id\tbead", lines.get(0), "detectable-known header");
        var out = new TreeSet<String>();
        for (String line : lines.subList(1, lines.size())) {
            if (line.isBlank()) {
                continue;
            }
            String[] c = line.split("\t", -1);
            assertEquals(2, c.length, "fields in detectable-known row " + line);
            assertTrue(!c[0].isBlank() && c[1].matches("lamina-[0-9a-z]+(?:\\.[0-9a-z]+)*"), "id and bead of a recorded row: " + line);
            assertTrue(out.add(c[0]), "row recorded twice: " + line);
        }
        return out;
    }

    /**
     * The rule of lamina-tj7.1: a row of kind negative-seeded or negative-grid states what its test could detect. Fails on a row with an empty cell that
     * the recorded file does not hold, on a recorded row that no longer has an empty cell (or no longer exists), and on more recorded rows than the ceiling.
     */
    static List<String> detectableProblems(List<String[]> rows, Set<String> recorded, int ceiling) {
        var out = new ArrayList<String>();
        var empty = withoutDetectable(rows);
        for (String id : empty) {
            if (!recorded.contains(id)) {
                out.add("row " + id + " is of a negative kind and has an empty detectable cell: state the smallest effect it could detect, or \"not detected\" or \"not compared\"");
            }
        }
        for (String id : recorded) {
            if (!empty.contains(id)) {
                out.add("docs/ledger/detectable-known.tsv records row " + id + ", which no longer has an empty detectable cell on a negative kind: delete its line");
            }
        }
        if (recorded.size() > ceiling) {
            out.add("docs/ledger/detectable-known.tsv holds " + recorded.size() + " rows; the most allowed is " + ceiling);
        }
        return out;
    }

    static List<String[]> ledgerRows() throws IOException {
        return table(LEDGER, 13);
    }

    @Test
    void everyNegativeRowStatesItsDetectableEffectExceptRecordedOnes() throws IOException {
        var rows = ledgerRows();
        assertTrue(rows.size() >= 100, "ledger rows examined: " + rows.size());
        var problems = detectableProblems(rows, recordedWithoutDetectable(DETECTABLE_KNOWN), DETECTABLE_CEILING);
        assertTrue(problems.isEmpty(), String.join("\n", problems));
    }

    private static String[] negativeRow(String id, String kind, String detectable) {
        var c = new String[13];
        java.util.Arrays.fill(c, "");
        c[0] = id;
        c[1] = "D";
        c[7] = kind;
        c[12] = detectable;
        return c;
    }

    @Test
    void aNegativeRowWithoutADetectableEffectFailsUnlessRecorded() {
        var rows = List.of(negativeRow("x-1", "negative-seeded", ""), negativeRow("x-2", "negative-grid", "  "), negativeRow("x-3", "negative-grid", "0.1 of the gain range"),
                           negativeRow("x-4", "count", ""), negativeRow("x-5", "", ""), negativeRow("x-6", "deterministic", ""));
        assertEquals(Set.of("x-1", "x-2"), withoutDetectable(rows), "only the two negative kinds with an empty cell");
        var problems = detectableProblems(rows, Set.of(), 5);
        assertEquals(2, problems.size(), problems.toString());
        assertTrue(problems.get(0).contains("row x-1 is of a negative kind") && problems.get(1).contains("row x-2 is of a negative kind"), problems.toString());
        assertEquals(List.of(), detectableProblems(rows, Set.of("x-1", "x-2"), 2), "recorded rows are admitted");
        assertEquals(1, detectableProblems(rows, Set.of("x-1"), 5).size(), "a row the file does not record");
    }

    @Test
    void aRecordedRowThatNoLongerViolatesOrExceedsTheCeilingFails() {
        var filled = List.of(negativeRow("x-1", "negative-seeded", "0.2"), negativeRow("x-2", "negative-grid", ""));
        var problems = detectableProblems(filled, Set.of("x-1", "x-2"), 5);
        assertEquals(1, problems.size(), problems.toString());
        assertTrue(problems.get(0).contains("records row x-1, which no longer has an empty detectable cell"), problems.toString());
        assertTrue(detectableProblems(filled, Set.of("x-2", "x-9"), 5).stream().anyMatch(p -> p.contains("records row x-9")), "a recorded row that is gone");
        var over = detectableProblems(filled, Set.of("x-2"), 0);
        assertEquals(List.of("docs/ledger/detectable-known.tsv holds 1 rows; the most allowed is 0"), over);
    }

    @Test
    void theDetectableKnownFileIsParsedStrictly(@TempDir Path root) throws IOException {
        Path file = root.resolve("known.tsv");
        Files.writeString(file, "id\tbead\nx-1\tlamina-tj7.8\n\n");
        assertEquals(Set.of("x-1"), recordedWithoutDetectable(file));
        Files.writeString(file, "id\tbead\n");
        assertEquals(Set.of(), recordedWithoutDetectable(file));
        for (String bad : List.of("id\tbead\nx-1\ttomorrow\n", "id\tbead\nx-1\n", "id\tbead\nx-1\tlamina-a\nx-1\tlamina-b\n", "row\tbead\n", "id\tbead\n\tlamina-a\n")) {
            Files.writeString(file, bad);
            assertThrows(AssertionError.class, () -> recordedWithoutDetectable(file), bad);
        }
    }

    static final Pattern RUN_RECORD_PATH = Pattern.compile("docs/ledger/confirmations/[a-z0-9][a-z0-9-]*/round-[1-9][0-9]*\\.md");

    /**
     * The cap of lamina-tj7.1: a row graded A, B or C may not cite a run record, a tracked file under {@code docs/ledger/confirmations/}, whose positive
     * control failed. The scorer was then not validated, and the result is D at most.
     */
    static List<String> failedControls(Path root, Collection<Row> rows, Set<String> tracked) throws IOException {
        var out = new ArrayList<String>();
        for (Row r : rows) {
            String path = r.runRecord();
            if (!r.grade().matches("[ABC]") || !RUN_RECORD_PATH.matcher(path).matches() || !tracked.contains(path) || !Files.isRegularFile(root.resolve(path))) {
                continue;
            }
            var record = Registrations.parse("record", Registrations.RECORD + "\n" + Files.readString(root.resolve(path)));
            if (record.all(Registrations.RECORD, "positive-control").contains("failed")) {
                out.add("ledger row " + r.id() + " is graded " + r.grade() + ", but its run record " + path
                        + " says positive-control: failed; the scorer is not validated and the row is graded D at most");
            }
        }
        return out;
    }

    @Test
    void noRowGradedAToCCitesARunRecordWhoseControlFailed() throws IOException {
        Path root = Path.of("").toAbsolutePath();
        var tracked = new HashSet<>(new Registrations.Git(root).run("ls-files").lines().toList());
        assertTrue(tracked.contains(LEDGER.toString()), "tracked paths read");
        var problems = failedControls(root, ledger().values(), tracked);
        assertTrue(problems.isEmpty(), String.join("\n", problems));
    }

    @Test
    void aGradedRowCitingAFailedControlFailsTheBuild(@TempDir Path root) throws IOException {
        String path = "docs/ledger/confirmations/r1/round-1.md";
        Files.createDirectories(root.resolve(path).getParent());
        Files.writeString(root.resolve(path), "round: 1\npositive-control-result: 3 of 20, expected 20\npositive-control: failed\n");
        Set<String> tracked = Set.of(path);
        for (String grade : List.of("A", "B", "C")) {
            var problems = failedControls(root, List.of(new Row("x-1", grade, "claim", "", "", "negative-grid", "r1", path, "", "")), tracked);
            assertEquals(1, problems.size(), problems.toString());
            assertTrue(problems.get(0).contains("positive-control: failed"), problems.toString());
        }
        for (String grade : List.of("D", "E")) {
            assertEquals(List.of(), failedControls(root, List.of(new Row("x-1", grade, "claim", "", "", "negative-grid", "r1", path, "", "")), tracked), grade);
        }
        var row = new Row("x-1", "B", "claim", "", "", "negative-grid", "r1", path, "", "");
        assertEquals(List.of(), failedControls(root, List.of(row), Set.of()), "an untracked record is not read");
        Files.writeString(root.resolve(path), "round: 1\n<!--\npositive-control: failed\n-->\npositive-control: passed\n");
        assertEquals(List.of(), failedControls(root, List.of(row), tracked), "a line inside a comment does not count");
        Files.writeString(root.resolve(path), "round: 1\npositive-control: passed\npositive-control: failed\n");
        assertEquals(1, failedControls(root, List.of(row), tracked).size(), "a failed line beside a passed one still counts");
        for (String bad : List.of("../r1/round-1.md", "/abs/round-1.md", "docs/ledger/confirmations/r1/notes.md")) {
            assertEquals(List.of(), failedControls(root, List.of(new Row("x-1", "B", "claim", "", "", "negative-grid", "r1", bad, "", "")), Set.of(bad)), bad);
        }
    }

    /** Prints the gaps of the working tree, one per line, to see what the test would fail on. */
    public static void main(String[] a) throws IOException {
        gaps().forEach(System.out::println);
    }
}
