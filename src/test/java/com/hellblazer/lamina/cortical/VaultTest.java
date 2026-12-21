// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical;

import com.hellblazer.lamina.cortical.kg14.ResonantListStudy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-106 Phase 1 Step 2 (lamina-4z4.2): the seed vault, {@code docs/ledger/vault.tsv}, one row per draw in the order the draws were made. A draw is named by
 * study, n ("-" outside list studies), generator, derivation and position; {@code item_sets} lists the item sets of a list study's draw (items in
 * ascending order joined by "."; sets joined by ";"; "-" when the study has none); {@code session} is "unknown" for draws made before the vault existed;
 * {@code use} is exploration or confirmation, and only a confirmation names a registration. The rules are in {@link #check}.
 */
class VaultTest {

    static final Path VAULT = Path.of("docs/ledger/vault.tsv");
    static final String HEADER = "study\tn\tgenerator\tderivation\tposition\titem_sets\tsession\tuse\tregistration";

    record Draw(int line, String study, String n, String generator, String derivation, String position, String itemSets, String session, String use,
                String registration) {
        String key() {
            return study + "|" + n + "|" + generator + "|" + derivation;
        }

        long pos() {
            return Long.parseLong(position);
        }

        List<String> sets() {
            return itemSets.equals("-") ? List.of() : List.of(itemSets.split(";", -1));
        }

        String where() {
            return "vault line " + line + " (" + key() + " at " + position + ")";
        }
    }

    static List<Draw> read(List<String> lines) {
        assertEquals(HEADER, lines.get(0), "vault header");
        var out = new ArrayList<Draw>();
        for (int i = 1; i < lines.size(); i++) {
            String[] c = lines.get(i).split("\t", -1);
            assertEquals(9, c.length, "fields in vault line " + (i + 1) + ": " + lines.get(i));
            out.add(new Draw(i + 1, c[0], c[1], c[2], c[3], c[4], c[5], c[6], c[7], c[8]));
        }
        return out;
    }

    /** The cell rules of one row; a row that breaks one is reported and left out of the other rules. */
    static List<String> cells(Draw d) {
        var out = new ArrayList<String>();
        if (d.study().isBlank() || d.generator().isBlank() || d.derivation().isBlank() || d.session().isBlank()) {
            out.add(d.where() + ": study, generator, derivation and session must not be blank");
        }
        if (!d.n().equals("-") && !d.n().matches("[1-9]\\d*")) {
            out.add(d.where() + ": n is not \"-\" or a positive integer: " + d.n());
        }
        if (!d.position().matches("0|[1-9]\\d*")) {
            out.add(d.where() + ": position is not a non-negative integer");
        }
        if (!d.itemSets().equals("-")) {
            if (d.n().equals("-")) {
                out.add(d.where() + ": item sets outside a list study");
            }
            for (String s : d.sets()) {
                if (!s.matches("(0|[1-9]\\d*)(\\.(0|[1-9]\\d*))*")) {
                    out.add(d.where() + ": item set \"" + s + "\" is not integers joined by \".\"");
                    continue;
                }
                int[] items = Arrays.stream(s.split("\\.")).mapToInt(Integer::parseInt).toArray();
                for (int i = 1; i < items.length; i++) {
                    if (items[i] <= items[i - 1]) {
                        out.add(d.where() + ": item set \"" + s + "\" is not in strictly ascending order");
                        break;
                    }
                }
                if (!d.n().equals("-") && d.n().matches("[1-9]\\d*") && Arrays.stream(items).anyMatch(x -> x >= Integer.parseInt(d.n()))) {
                    out.add(d.where() + ": item set \"" + s + "\" names an item outside 0 to n - 1");
                }
            }
        }
        if (d.use().equals("exploration") != d.registration().isEmpty() || !(d.use().equals("exploration") || d.use().equals("confirmation"))) {
            out.add(d.where() + ": use is exploration with no registration, or confirmation with one; it is " + d.use() + " with \"" + d.registration() + "\"");
        }
        return out;
    }

    private record RecordedDraw(String session, String itemSets) {}

    /**
     * Every rule the vault breaks, given the registrations by id and the repository root their run records are under: the cell rules; a draw listed
     * twice; an exploration row inside a registration's reserved range; and for a confirmation row: an existing registration, its reserved range, item
     * sets in a list study, no item set used by an exploration row above it or by an earlier confirmation row of the same study and n, a session that is
     * neither unknown nor one that explored the study, and a round's run record that lists the draw with the same session and item sets. Every draw of
     * every run record has exactly one confirmation row.
     */
    static List<String> check(List<Draw> vault, Map<String, Registrations.Registration> regs, Path root) throws IOException {
        var out = new ArrayList<String>();
        var valid = new ArrayList<Draw>();
        for (Draw d : vault) {
            var c = cells(d);
            out.addAll(c);
            if (c.isEmpty()) {
                valid.add(d);
            }
        }
        var producers = new HashMap<String, Set<String>>();
        for (Draw d : valid) {
            if (d.use().equals("exploration")) {
                producers.computeIfAbsent(d.study(), k -> new HashSet<>()).add(d.session());
            }
        }
        var recorded = new HashMap<String, RecordedDraw>();
        for (var r : regs.values()) {
            for (int i = 1; i <= r.rounds(); i++) {
                var rec = Registrations.record(root, r, i);
                var draws = rec == null ? null : Registrations.draws(rec.one(Registrations.RECORD, "draws"));
                if (draws == null) {
                    continue;
                }
                String itemSets = rec.one(Registrations.RECORD, "item-sets");
                String[] groups = null;
                if (r.n() != null) {
                    groups = itemSets == null ? new String[0] : itemSets.split("\\s*,\\s*", -1);
                    if (groups.length != draws.size()) {
                        out.add("run record " + r.id() + "/round-" + i + " must give one item-sets group per draw");
                        groups = null;
                    }
                } else if (itemSets != null && !itemSets.equals("-")) {
                    out.add("run record " + r.id() + "/round-" + i + " gives item sets outside a list study");
                }
                String session = rec.one(Registrations.RECORD, "session");
                for (int j = 0; j < draws.size(); j++) {
                    recorded.put(r.id() + "|" + draws.get(j), new RecordedDraw(session, groups == null ? null : groups[j]));
                }
            }
        }
        var seen = new HashSet<String>();
        var explored = new HashMap<String, Set<String>>();
        var confirmed = new HashMap<String, Set<String>>();
        var matched = new HashSet<String>();
        for (Draw d : valid) {
            if (!seen.add(d.key() + "|" + d.position())) {
                out.add(d.where() + ": the draw is listed twice");
            }
            String sn = d.study() + "|" + d.n();
            if (d.use().equals("exploration")) {
                for (var r : regs.values()) {
                    if (r.range() != null && inRange(d, r, r.range())) {
                        out.add(d.where() + ": exploration inside the reserved range of " + r.id());
                    }
                }
                explored.computeIfAbsent(sn, k -> new HashSet<>()).addAll(d.sets());
                continue;
            }
            var r = regs.get(d.registration());
            if (r == null) {
                out.add(d.where() + ": confirmation names no registration: " + d.registration());
                continue;
            }
            if (r.range() == null || !inRange(d, r, r.range())) {
                out.add(d.where() + ": confirmation outside the reserved range of " + r.id());
            }
            if (r.n() != null && d.sets().isEmpty()) {
                out.add(d.where() + ": confirmation in a list study records no item sets");
            }
            var mine = confirmed.computeIfAbsent(sn, k -> new HashSet<>());
            for (String s : new HashSet<>(d.sets())) {
                if (explored.getOrDefault(sn, Set.of()).contains(s)) {
                    out.add(d.where() + ": confirmation runs item set " + s + ", which exploration above it used");
                }
                if (!mine.add(s)) {
                    out.add(d.where() + ": confirmation runs item set " + s + ", which an earlier confirmation ran");
                }
            }
            if (d.session().equals("unknown") || producers.getOrDefault(d.study(), Set.of()).contains(d.session())) {
                out.add(d.where() + ": confirmation run by session " + d.session() + ", unknown or one that explored the study");
            }
            String key = r.id() + "|" + d.pos();
            RecordedDraw rec = recorded.get(key);
            if (rec == null) {
                out.add(d.where() + ": no run record of " + r.id() + " lists this draw");
            } else {
                if (!d.session().equals(rec.session())) {
                    out.add(d.where() + ": its run record names session " + rec.session() + ", the vault " + d.session());
                }
                if (rec.itemSets() != null && !rec.itemSets().equals(d.itemSets())) {
                    out.add(d.where() + ": its run record lists item sets " + rec.itemSets() + ", the vault " + d.itemSets());
                }
            }
            matched.add(key);
        }
        for (String key : recorded.keySet()) {
            if (!matched.contains(key)) {
                out.add("run record draw " + key.replace("|", " at ") + " has no confirmation row in the vault");
            }
        }
        return out;
    }

    static boolean inRange(Draw d, Registrations.Registration r, Registrations.Range range) {
        return d.study().equals(r.study()) && d.n().equals(r.n() == null ? "-" : String.valueOf(r.n())) && d.generator().equals(range.generator())
                && d.derivation().equals(range.derivation()) && d.pos() >= range.from() && d.pos() <= range.to();
    }

    static Map<String, Registrations.Registration> registrations(Path dir) throws IOException {
        var out = new HashMap<String, Registrations.Registration>();
        if (!Files.isDirectory(dir)) {
            return out;
        }
        try (var s = Files.list(dir)) {
            for (Path f : s.filter(p -> p.toString().endsWith(".md") && !p.getFileName().toString().equals("TEMPLATE.md")).toList()) {
                String id = f.getFileName().toString().replaceFirst("\\.md$", "");
                out.put(id, Registrations.parse(id, Files.readString(f)));
            }
        }
        return out;
    }

    @Test
    void theVaultKeepsEveryRule() throws IOException {
        var problems = check(read(Files.readAllLines(VAULT)), registrations(RegistrationTest.DIR), Path.of(""));
        assertTrue(problems.isEmpty(), String.join("\n", problems));
    }

    /** The g_X readout's draws, recorded before the vault existed, give the item sets {@code ResonantListStudy.listsOfRun3} gives at their seeds. */
    @Test
    void theGxReadoutsRowsMatchTheirGenerator() throws IOException {
        int rows = 0;
        for (Draw d : read(Files.readAllLines(VAULT))) {
            if (!d.study().equals("resonant-list-gx") || !d.n().equals("6") || !d.session().equals("unknown")) {
                continue;
            }
            assertEquals("listsOfRun3(n,10,seed)", d.derivation(), d.where());
            var sets = new ArrayList<String>();
            for (int[] l : ResonantListStudy.listsOfRun3(6, 10, d.pos())) {
                int[] c = l.clone();
                Arrays.sort(c);
                var j = new StringJoiner(".");
                Arrays.stream(c).forEach(x -> j.add(String.valueOf(x)));
                sets.add(j.toString());
            }
            assertEquals(String.join(";", sets), d.itemSets(), d.where());
            rows++;
        }
        assertEquals(11, rows, "the g_X readout's draws: seeds 11 to 18 and held-out 100 to 102");
    }

    // ------------------------------------------------------------------ each rule fails when broken

    static final String REG = Registrations.S1 + "\nstudy: demo\nn: 8\nlists-per-round: 2\nexplored-item-sets: 0\nk: 1\ndraws-per-round: 2\n"
            + "reserved-range: generator=G derivation=D positions=1000-1099\nsession: producer\n\n## Section 2: audit role\nsession: auditor\n\n"
            + "## Section 3: scorer\nscorer-commit: abc1234\n\n## Round 1\nrun-record: docs/ledger/confirmations/r1/round-1.md\noutcome: c1 pass\nearlier-rounds: none\n";

    static int line = 1;

    static Draw draw(String position, String sets, String session, String use, String reg) {
        return new Draw(++line, "demo", "8", "G", "D", position, sets, session, use, reg);
    }

    static List<String> run(Path root, Draw... draws) throws IOException {
        return runWithItemSets(root, "item-sets: 4.5;0.7, 3.6\n", draws);
    }

    static List<String> runWithItemSets(Path root, String itemSetsLine, Draw... draws) throws IOException {
        Files.createDirectories(root.resolve("docs/ledger/confirmations/r1"));
        Files.writeString(root.resolve("docs/ledger/confirmations/r1/round-1.md"), "round: 1\nsession: auditor\ndraws: 1000, 1001\n" + itemSetsLine);
        return check(List.of(draws), Map.of("r1", Registrations.parse("r1", REG)), root);
    }

    @Test
    void studiesWithoutListsOmitItemSetsOrUseADash(@TempDir Path root) throws IOException {
        var reg = Registrations.parse("r1", REG.replace("n: 8\nlists-per-round: 2\nexplored-item-sets: 0\n", ""));
        Path record = Files.createDirectories(root.resolve("docs/ledger/confirmations/r1")).resolve("round-1.md");
        var draws = List.of(new Draw(2, "demo", "-", "G", "D", "1000", "-", "auditor", "confirmation", "r1"),
                            new Draw(3, "demo", "-", "G", "D", "1001", "-", "auditor", "confirmation", "r1"));
        for (String line : List.of("", "item-sets: -\n", "item-sets: 0.2, 3.4\n")) {
            Files.writeString(record, "round: 1\nsession: auditor\ndraws: 1000, 1001\n" + line);
            var problems = check(draws, Map.of("r1", reg), root);
            if (line.contains("0.2")) {
                assertTrue(problems.stream().anyMatch(p -> p.contains("item sets outside a list study")), problems.toString());
            } else {
                assertEquals(List.of(), problems);
            }
        }
    }

    @Test
    void aCleanVaultPasses(@TempDir Path root) throws IOException {
        assertEquals(List.of(), run(root, draw("1", "0.1;2.3;0.1", "producer", "exploration", ""), draw("1000", "4.5;0.7", "auditor", "confirmation", "r1"),
                draw("1001", "3.6", "auditor", "confirmation", "r1")));
    }

    @Test
    void eachConfirmationDrawMustHaveItsRecordedItemSets(@TempDir Path root) throws IOException {
        var problems = run(root, draw("1000", "4.5", "auditor", "confirmation", "r1"), draw("1001", "3.6;0.7", "auditor", "confirmation", "r1"));
        assertEquals(2, problems.stream().filter(p -> p.contains("its run record lists item sets")).count(), problems.toString());
    }

    @Test
    void aListRunRecordMustHaveOneItemSetGroupPerDraw(@TempDir Path root) throws IOException {
        for (String itemSetsLine : List.of("", "item-sets: 4.5;0.7\n", "item-sets: 4.5;0.7, 3.6, 1.2\n")) {
            var problems = runWithItemSets(root, itemSetsLine, draw("1000", "4.5;0.7", "auditor", "confirmation", "r1"),
                                           draw("1001", "3.6", "auditor", "confirmation", "r1"));
            assertTrue(problems.stream().anyMatch(p -> p.contains("one item-sets group per draw")), problems.toString());
        }
    }

    @Test
    void explorationInsideAReservedRangeFails(@TempDir Path root) throws IOException {
        assertTrue(run(root, draw("1000", "0.1", "producer", "exploration", "")).stream().anyMatch(p -> p.contains("inside the reserved range")));
    }

    @Test
    void aConfirmationOnAnItemSetExploredAboveItOrConfirmedBeforeFailsButExplorationBelowItDoesNot(@TempDir Path root) throws IOException {
        var p = run(root, draw("1", "0.1", "producer", "exploration", ""), draw("1000", "0.1", "auditor", "confirmation", "r1"),
                draw("1001", "0.1", "auditor", "confirmation", "r1"));
        assertTrue(p.stream().anyMatch(s -> s.contains("which exploration above it used")), p.toString());
        assertTrue(p.stream().anyMatch(s -> s.contains("which an earlier confirmation ran")), p.toString());
        var later = run(root, draw("1000", "4.5;0.7", "auditor", "confirmation", "r1"), draw("1001", "3.6", "auditor", "confirmation", "r1"),
                draw("2", "4.5", "producer", "exploration", ""));
        assertEquals(List.of(), later);
    }

    @Test
    void aConfirmationByAProducerOrUnknownSessionOrUnlikeItsRecordFails(@TempDir Path root) throws IOException {
        var p = run(root, draw("1", "0.1", "producer", "exploration", ""), draw("1000", "4.5", "producer", "confirmation", "r1"),
                draw("1001", "6.7", "unknown", "confirmation", "r1"));
        assertEquals(2, p.stream().filter(s -> s.contains("unknown or one that explored")).count(), p.toString());
        assertEquals(2, p.stream().filter(s -> s.contains("its run record names session auditor")).count(), p.toString());
    }

    @Test
    void aConfirmationNoRecordListsAndARecordedDrawWithNoRowFail(@TempDir Path root) throws IOException {
        var p = run(root, draw("1000", "4.5", "auditor", "confirmation", "r1"), draw("1050", "6.7", "auditor", "confirmation", "r1"));
        assertTrue(p.stream().anyMatch(s -> s.contains("no run record of r1 lists this draw")), p.toString());
        assertTrue(p.stream().anyMatch(s -> s.contains("r1 at 1001 has no confirmation row")), p.toString());
    }

    @Test
    void aDrawListedTwiceAConfirmationOutsideItsRangeAndAMissingRegistrationFail(@TempDir Path root) throws IOException {
        var p = run(root, draw("1000", "4.5", "auditor", "confirmation", "r1"), draw("1000", "6.7", "auditor", "confirmation", "r1"),
                draw("5", "1.2", "auditor", "confirmation", "r1"), draw("1050", "3.4", "auditor", "confirmation", "r9"));
        assertTrue(p.stream().anyMatch(s -> s.contains("listed twice")), p.toString());
        assertTrue(p.stream().anyMatch(s -> s.contains("outside the reserved range")), p.toString());
        assertTrue(p.stream().anyMatch(s -> s.contains("names no registration")), p.toString());
    }

    @Test
    void cellsSpelledToDodgeTheRulesFail(@TempDir Path root) throws IOException {
        var p = run(root, draw("1000", "", "auditor", "confirmation", "r1"), draw("1001", "3.0", "auditor", "confirmation", "r1"),
                draw("02", "0.1", "producer", "exploration", ""), draw("3", "0.9", "producer", "exploration", ""),
                new Draw(99, "demo", "08", "G", "D", "1002", "1.2", "producer", "exploration", ""), draw("4", "1.2", "producer", "exploration", "r1"));
        assertTrue(p.stream().anyMatch(s -> s.contains("item set \"\" is not integers")), p.toString());
        assertTrue(p.stream().anyMatch(s -> s.contains("strictly ascending")), p.toString());
        assertTrue(p.stream().anyMatch(s -> s.contains("position is not a non-negative integer")), p.toString());
        assertTrue(p.stream().anyMatch(s -> s.contains("outside 0 to n - 1")), p.toString());
        assertTrue(p.stream().anyMatch(s -> s.contains("n is not \"-\" or a positive integer")), p.toString());
        assertTrue(p.stream().anyMatch(s -> s.contains("use is exploration with no registration")), p.toString());
    }
}
