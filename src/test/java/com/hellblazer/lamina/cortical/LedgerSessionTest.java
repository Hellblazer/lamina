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

import static org.junit.jupiter.api.Assertions.*;

class LedgerSessionTest {
    // lamina-klv: exact historical records predate platform IDs. Keep that exception at a fixed snapshot.
    private static final String LEGACY = "bae5b3b";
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
        var problems = check(root, p -> oldPaths.contains(p.toString()) ? git.run("show", baseline + ":" + p) : "");
        assertTrue(problems.isEmpty(), String.join("\n", problems));
    }

    static List<String> check(Path root, Legacy legacy) throws IOException {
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
                checkRounds(root, legacy, id, producer, auditor, registration.one(Registrations.S2, "identity"), problems);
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

    private static void checkRounds(Path root, Legacy legacy, String id, String producer, String auditor,
                                    String auditIdentity, List<String> problems) throws IOException {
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
                var fields = readFields(content, file, problems);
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
                    String first = session(fields.get("grading-session"), changed, file + " result-auditor", problems);
                    String second = session(fields.get("grading-session-2"), changed, file + " Codex grader", problems);
                    if (changed && (!identity(fields.get("identity")) || !identity(fields.get("identity-2")))) {
                        problems.add(file + " needs both grader identities");
                    }
                    for (String grader : List.of("grading-session", "grading-session-2")) {
                        distinct(producer, fields.get(grader), file + " producer and " + grader, problems);
                        distinct(auditor, fields.get(grader), file + " audit role and " + grader, problems);
                    }
                    distinct(first, second, file + " graders", problems);
                }
            }
        }
    }

    private static Map<String, String> readFields(String content, Path file, List<String> problems) {
        var fields = new HashMap<String, String>();
        for (String line : content.lines().toList()) {
            if (line.isBlank()) break;
            var match = Registrations.FIELD.matcher(line);
            if (!match.matches()) continue;
            String key = match.group(1);
            if (fields.putIfAbsent(key, match.group(2).trim()) != null
                    && (key.equals("session-id") || key.startsWith("grading-session") || key.startsWith("identity"))) {
                problems.add(file + " repeats " + key);
            }
        }
        return fields;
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
        var failures = check(root, p -> "");
        assertTrue(failures.stream().anyMatch(x -> x.contains("producer and audit role share session")));
        assertTrue(failures.stream().anyMatch(x -> x.contains("graders share session")));
        assertTrue(failures.stream().anyMatch(x -> x.contains("new exploration row")));
        assertTrue(failures.stream().anyMatch(x -> x.contains("identity disagrees with registration section 2")));
        var legacy = check(root, p -> Files.exists(root.resolve(p)) ? Files.readString(root.resolve(p)) : "");
        assertFalse(legacy.stream().anyMatch(x -> x.contains("new exploration row")));
        assertTrue(legacy.stream().anyMatch(x -> x.contains("graders share session")));
    }
}
