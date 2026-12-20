// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

class LedgerSessionTest {
    // lamina-klv: exact historical records predate platform IDs. Keep that exception at a fixed snapshot.
    private static final String LEGACY = "bae5b3b";
    private static final String BEFORE_TIMES = "5997dfece4cecbd3501cda5495bd52de804a1701";
    private static final String UUID = "[0-9a-f]{8}(?:-[0-9a-f]{4}){3}-[0-9a-f]{12}";
    private static final Pattern RUN = Pattern.compile("round-([1-9][0-9]*)\\.md");
    private static final Pattern GRADE = Pattern.compile("round-([1-9][0-9]*)-grade\\.md");

    @FunctionalInterface
    interface Legacy {
        String read(Path path) throws IOException;
    }

    @Test
    void ledgerRecordsIdentifySeparateSessions() throws IOException {
        Path root = Path.of("").toAbsolutePath();
        var git = new Registrations.Git(root);
        String baseline = git.run("rev-parse", LEGACY + "^{commit}").strip();
        var oldPaths = git.run("ls-tree", "-r", "--name-only", baseline, "--", "docs/ledger").lines().toList();
        var priorGrades = git.run("ls-tree", "-r", "--name-only", BEFORE_TIMES, "--", "docs/ledger/confirmations").lines().toList();
        var problems = check(root, p -> oldPaths.contains(p.toString()) ? git.run("show", baseline + ":" + p) : "",
                             p -> priorGrades.contains(p.toString()) ? git.run("show", BEFORE_TIMES + ":" + p) : "");
        assertTrue(problems.isEmpty(), String.join("\n", problems));
    }

    static List<String> check(Path root, Legacy legacy, Legacy beforeTimes) throws IOException {
        var problems = new ArrayList<String>();
        Path regs = Path.of("docs/ledger/registrations");
        try (var files = Files.list(root.resolve(regs))) {
            for (Path file : files.filter(p -> p.toString().endsWith(".md") && !p.endsWith("TEMPLATE.md")).toList()) {
                String id = file.getFileName().toString().replaceFirst("\\.md$", "");
                Path relative = root.relativize(file);
                var registration = Registrations.parse(id, Files.readString(file));
                String oldText = legacy.read(relative);
                var old = Registrations.parse(id, oldText);
                String producer = sectionId(registration, old, oldText.isEmpty(), Registrations.S1, relative, problems);
                String auditor = sectionId(registration, old, oldText.isEmpty(), Registrations.S2, relative, problems);
                distinct(producer, auditor, relative + " producer and audit role", problems);
                checkRounds(root, legacy, beforeTimes, id, producer, auditor,
                            registration.one(Registrations.S1, "identity"), registration.one(Registrations.S2, "identity"), problems);
            }
        }
        Path vault = Path.of("docs/ledger/vault.tsv");
        var oldUnknown = new HashMap<String, Integer>();
        for (String line : legacy.read(vault).lines().toList()) {
            if (unknownExploration(line)) oldUnknown.merge(line, 1, Integer::sum);
        }
        for (String line : Files.readAllLines(root.resolve(vault))) {
            if (unknownExploration(line) && oldUnknown.merge(line, -1, Integer::sum) < 0) {
                problems.add("new exploration row has an unknown session: " + line);
            }
        }
        return problems;
    }

    private static boolean unknownExploration(String line) {
        var cells = line.split("\t", -1);
        return cells.length >= 8 && cells[6].equals("unknown") && cells[7].equals("exploration");
    }

    private static String sectionId(Registrations.Registration now, Registrations.Registration old,
                                    boolean newRecord, String section, Path file, List<String> problems) {
        if (!now.sections().containsKey(section)) return null;
        String id = now.one(section, "session-id");
        boolean required = newRecord || !now.sections().get(section).equals(old.sections().get(section));
        if (required && !identity(now.one(section, "identity"))) {
            problems.add(file + " " + section + " needs its Nexus identity");
        }
        return session(id, required, file + " " + section, problems);
    }

    private static void checkRounds(Path root, Legacy legacy, Legacy beforeTimes, String id, String producer, String auditor,
                                    String producerIdentity, String auditIdentity, List<String> problems) throws IOException {
        Path dir = root.resolve("docs/ledger/confirmations").resolve(id);
        if (!Files.isDirectory(dir)) return;
        try (var files = Files.list(dir)) {
            for (Path file : files.sorted().toList()) {
                String name = file.getFileName().toString();
                var run = RUN.matcher(name);
                var grade = GRADE.matcher(name);
                if (!run.matches() && !grade.matches()) continue;
                String content = Files.readString(file);
                boolean changed = !content.lines().toList().equals(legacy.read(root.relativize(file)).lines().toList());
                var fields = LedgerHeader.read(content.lines().toList(), file, problems);
                if (run.matches()) {
                    String role = session(fields.get("session-id"), changed, file.toString(), problems);
                    if (changed && !identity(fields.get("identity"))) problems.add(file + " needs the audit role's identity");
                    if ((changed || role != null) && auditor != null && !auditor.equals(role)) {
                        problems.add(file + " session-id disagrees with registration section 2");
                    }
                    if (changed && !java.util.Objects.equals(auditIdentity, fields.get("identity"))) {
                        problems.add(file + " identity disagrees with registration section 2");
                    }
                    if (changed && auditor == null) problems.add(file + " needs a recorded session-id in registration section 2");
                    distinct(producer, role, file + " producer and audit role", problems);
                } else {
                    String prior = beforeTimes.read(root.relativize(file));
                    boolean requireTimes = prior.isEmpty() || !content.lines().toList().equals(prior.lines().toList());
                    checkEvidence(root, file, grade.group(1), content, fields, requireTimes, problems);
                    String first = session(fields.get("grading-session"), changed, file + " result-auditor", problems);
                    String second = session(fields.get("grading-session-2"), changed, file + " Codex grader", problems);
                    if (changed && (!identity(fields.get("identity")) || !identity(fields.get("identity-2")))) {
                        problems.add(file + " needs both grader identities");
                    }
                    for (String grader : List.of("grading-session", "grading-session-2")) {
                        distinct(producer, fields.get(grader), file + " producer and " + grader, problems);
                        distinct(auditor, fields.get(grader), file + " audit role and " + grader, problems);
                    }
                    if (requireTimes) {
                        for (String key : List.of("identity", "identity-2")) {
                            String coordinator = fields.get(key);
                            if (coordinator != null && (coordinator.equals(producerIdentity) || coordinator.equals(auditIdentity))) {
                                problems.add(file + " coordinator " + coordinator + " in " + key + " is the producer or audit role");
                            }
                        }
                    }
                    distinct(first, second, file + " graders", problems);
                }
            }
        }
    }

    private static void checkEvidence(Path root, Path file, String round, String content, Map<String, String> fields,
                                      boolean requireTimes, List<String> problems) throws IOException {
        String record = fields.getOrDefault("grading-record-2", "");
        Path dir = file.getParent();
        boolean allowed = List.of("grade", "regrade").stream()
                .map(kind -> root.relativize(dir.resolve("round-" + round + "-" + kind + "-codex.md")).toString())
                .anyMatch(record::equals);
        if (!allowed || !Files.isRegularFile(root.resolve(record), java.nio.file.LinkOption.NOFOLLOW_LINKS)
                || Files.readString(root.resolve(record)).isBlank()) {
            problems.add(file + " needs a nonempty grading-record-2 for this round");
        }
        if (!requireTimes) return;
        for (String suffix : List.of("", "-2")) {
            String received = "brief-received" + suffix, finished = "grading-finished" + suffix;
            try {
                var start = OffsetDateTime.parse(fields.getOrDefault(received, ""));
                var end = OffsetDateTime.parse(fields.getOrDefault(finished, ""));
                if (end.isBefore(start)) problems.add(file + " " + finished + " precedes " + received);
            } catch (DateTimeParseException e) {
                problems.add(file + " needs ISO timestamps with offsets for " + received + " and " + finished);
            }
        }
        String first = fields.get("grade"), second = fields.get("grade-2");
        if (first == null || second == null) {
            problems.add(file + " needs grade and grade-2 in the header");
        } else if (!first.equals(second) || !first.equals(fields.getOrDefault("grade-held", first))) {
            boolean section = false, reason = false;
            for (String line : content.replaceAll("(?s)<!--.*?(?:-->|$)", "").lines().toList()) {
                if (line.startsWith("#")) section = line.matches("^#{2,6} (Grade held|Second grading and the grade held).*");
                if (section && line.startsWith("Reason: ")) {
                    String explanation = line.substring(8).strip();
                    if (!explanation.isBlank() && !explanation.matches("(?i)todo|tbd|n/a|none|-|<.*>")) reason = true;
                }
            }
            if (!reason) problems.add(file + " needs a Reason line in the grade held section");
        }
    }

    private static boolean identity(String identity) {
        return identity != null && identity.matches("i[0-9]+");
    }

    private static String session(String id, boolean required, String where, List<String> problems) {
        if ((id != null || required) && (id == null || !id.matches(UUID))) {
            problems.add(where + " needs a platform session UUID");
        }
        return id;
    }

    private static void distinct(String a, String b, String where, List<String> problems) {
        if (a != null && a.equals(b)) problems.add(where + " share session " + a);
    }

    @Test
    void rejectsSharedSessionsAndNewUnknownExploration(@org.junit.jupiter.api.io.TempDir Path root) throws IOException {
        Path regs = Files.createDirectories(root.resolve("docs/ledger/registrations"));
        Path rounds = Files.createDirectories(root.resolve("docs/ledger/confirmations/demo"));
        String same = "11111111-1111-1111-1111-111111111111";
        Files.writeString(regs.resolve("demo.md"), Registrations.S1 + "\nidentity: i1\nsession-id: " + same
                          + "\n\n" + Registrations.S2 + "\nidentity: i2\nsession-id: " + same + "\n");
        Files.writeString(rounds.resolve("round-1.md"), "round: 1\nidentity: i180\nsession-id: " + same + "\n");
        Files.writeString(rounds.resolve("round-1-grade.md"), "round: 1\nidentity: i180\nidentity-2: i571\ngrading-session: " + same
                          + "\ngrading-session-2: " + same + "\n");
        Files.writeString(root.resolve("docs/ledger/vault.tsv"), "demo\t6\tG\tD\t0\t-\tunknown\texploration\t\n");
        var failures = check(root, p -> "", p -> "");
        assertTrue(failures.stream().anyMatch(x -> x.contains("producer and audit role share session")));
        assertTrue(failures.stream().anyMatch(x -> x.contains("graders share session")));
        assertTrue(failures.stream().anyMatch(x -> x.contains("new exploration row")));
        assertTrue(failures.stream().anyMatch(x -> x.contains("identity disagrees with registration section 2")));
        var legacy = check(root, p -> Files.exists(root.resolve(p)) ? Files.readString(root.resolve(p)) : "", p -> "");
        assertFalse(legacy.stream().anyMatch(x -> x.contains("new exploration row")));
        assertTrue(legacy.stream().anyMatch(x -> x.contains("graders share session")));
    }

    @Test
    void freshChildSessionsStillNeedEligibleCoordinators(@org.junit.jupiter.api.io.TempDir Path root) throws IOException {
        Path regs = Files.createDirectories(root.resolve("docs/ledger/registrations"));
        Path dir = Files.createDirectories(root.resolve("docs/ledger/confirmations/demo"));
        Files.writeString(root.resolve("docs/ledger/vault.tsv"), "");
        Files.writeString(regs.resolve("demo.md"), Registrations.S1 + "\nidentity: i1\nsession-id: 11111111-1111-1111-1111-111111111111\n\n"
                + Registrations.S2 + "\nidentity: i2\nsession-id: 22222222-2222-2222-2222-222222222222\n");
        Path grade = dir.resolve("round-1-grade.md");
        Path record = dir.resolve("round-1-grade-codex.md");
        Files.writeString(record, "Independent grading record\n");
        String text = "grading-record-2: " + root.relativize(record) + "\ngrade: B\ngrade-2: B\n"
                + "brief-received: 2026-12-20T12:00:00Z\ngrading-finished: 2026-12-20T12:01:00Z\n"
                + "brief-received-2: 2026-12-20T13:00:00Z\ngrading-finished-2: 2026-12-20T13:01:00Z\n"
                + "grading-session: 33333333-3333-3333-3333-333333333333\nidentity: i3\n"
                + "grading-session-2: 44444444-4444-4444-4444-444444444444\nidentity-2: i3\n";
        Files.writeString(grade, text);
        assertEquals(List.of(), check(root, p -> "", p -> ""));
        for (String field : List.of("identity", "identity-2")) {
            for (String excluded : List.of("i1", "i2")) {
                Files.writeString(grade, text.replace(field + ": i3", field + ": " + excluded));
                assertTrue(check(root, p -> "", p -> "").stream().anyMatch(x -> x.contains("coordinator " + excluded)));
            }
        }
        Files.writeString(grade, text.replace("identity: i3\n", ""));
        assertTrue(check(root, p -> "", p -> "").stream().anyMatch(x -> x.contains("grader identities")));
        Files.writeString(grade, text + "identity: i4\n");
        assertTrue(check(root, p -> "", p -> "").stream().anyMatch(x -> x.contains("repeats identity")));
    }

    @Test
    void newGradeEvidenceIsRoundSpecificAndChronological(@org.junit.jupiter.api.io.TempDir Path root) throws IOException {
        Path dir = Files.createDirectories(root.resolve("docs/ledger/confirmations/demo"));
        Path grade = dir.resolve("round-1-grade.md");
        Path record = dir.resolve("round-1-grade-codex.md");
        String header = "grading-record-2: " + root.relativize(record) + "\ngrade: B\ngrade-2: C\n"
                + "brief-received: 2026-12-20T12:00:00Z\ngrading-finished: 2026-12-20T12:01:00Z\n"
                + "brief-received-2: 2026-12-20T05:00:00-08:00\ngrading-finished-2: 2026-12-20T13:01:00Z\n";
        String good = header + "\n## Grade held\nReason: The second review identified a missing control.\n";
        assertTrue(evidence(root, grade, good, true).stream().anyMatch(s -> s.contains("grading-record-2")));
        Files.writeString(record, "Independent grading record\n");
        assertEquals(List.of(), evidence(root, grade, good, true));
        String misplaced = header.replace("grade-2: C", "grade-2: B") + "\ngrade-held: C\n\n## Grade held\nSome other prose.\n";
        assertTrue(evidence(root, grade, misplaced, true).stream().anyMatch(x -> x.contains("grade-held outside header")));
        assertEquals(List.of(), evidence(root, grade, good.replace("brief-received:", "omitted:"), false));
        for (String bad : List.of(good.replace("brief-received:", "omitted:"),
                                  good.replace("12:01:00Z", "12:01:00"), good.replace("13:01:00Z", "12:59:00Z"),
                                  good.replace("round-1-", "round-2-"), good.replace("Reason:", "Note:"),
                                  good.replaceAll("Reason: .*", "Reason: <!-- empty -->"),
                                  good.replace("\n\n##", "\ngrading-finished: 2026-12-20T14:00:00Z\n\n##"))) {
            assertFalse(evidence(root, grade, bad, true).isEmpty(), bad);
        }
    }

    private static List<String> evidence(Path root, Path grade, String text, boolean required) throws IOException {
        var problems = new ArrayList<String>();
        checkEvidence(root, grade, "1", text, LedgerHeader.read(text.lines().toList(), grade, problems), required, problems);
        return problems;
    }
}
