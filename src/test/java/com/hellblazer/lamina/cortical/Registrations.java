// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Registration records of RDR-106 (lamina-4z4.1): one file per registered decision under {@code docs/ledger/registrations/}, its name without
 * {@code .md} the registration id. The file holds sections in a fixed order, each a {@code ## } heading followed by {@code key: value} lines:
 * {@code Section 1: producer}, {@code Section 2: audit role}, {@code Section 3: scorer}, then {@code Round 1} to {@code Round m}. {@link #check}
 * returns every rule a file breaks, the git-history rules included when a repository is given; the format is in
 * {@code docs/ledger/registrations/TEMPLATE.md}, and the run records it points to are under {@code docs/ledger/confirmations/<id>/}.
 *
 * <p>A closing registration (a {@code closes} line, or a claim of kind negative-seeded or negative-grid) also gives the eight lines of
 * {@link #CLOSING_KEYS} and its run records carry the positive control (lamina-tj7.1). One whose claims are all of the kinds in {@link #NO_DRAWS} has no
 * draws: its section 1 may write {@code -} for the keys of {@link #DRAW_KEYS}, its section 2 has no round hashes, and it runs once.
 */
final class Registrations {

    static final String S1 = "## Section 1: producer", S2 = "## Section 2: audit role", S3 = "## Section 3: scorer", RECORD = "## record";
    static final Set<String> KINDS = Set.of("count", "figure-match", "negative-seeded", "mechanism", "negative-grid", "deterministic");
    /** Kinds whose claims have no draws: a registration made of them only has no seeds, no selection and no confirmation rounds. */
    static final Set<String> NO_DRAWS = Set.of("negative-grid", "deterministic");
    /** Kinds that make a registration a closing registration, besides a {@code closes} line (lamina-tj7.1). */
    static final Set<String> CLOSING_KINDS = Set.of("negative-seeded", "negative-grid");
    /** The lines section 1 of a closing registration gives, each once and non-blank. */
    static final List<String> CLOSING_KEYS = List.of("closes", "readout", "onset-trace", "positive-control", "threshold", "calibration", "expected", "tuning-seeds");
    /** The keys a registration without draws may give as {@code -}. */
    static final List<String> DRAW_KEYS = List.of("alpha", "q", "k", "draws-per-round", "power", "reserved-range");
    /** Keys that may repeat; every other key is given once. */
    static final Set<String> REPEATABLE = Set.of("claim", "approval");
    static final Set<String> VOID = Set.of("void: seed lost", "void: range exhausted");
    static final Pattern ROUND = Pattern.compile("## Round (\\d+)"), FIELD = Pattern.compile("([a-z0-9-]+): (.*\\S.*)"),
            RANGE = Pattern.compile("generator=(\\S+) derivation=(\\S+) positions=(\\d+)-(\\d+)"), HEX = Pattern.compile("[0-9a-fA-F]{32,}");
    static final String ID = "[a-z0-9][a-z0-9-]*";
    private static final Pattern ROUND_HASH = Pattern.compile("round-(\\d+)-hash");
    private static final String NUMBER = "\\d+(?:\\.\\d+)?";
    private static final Pattern ONSET_TRACE = Pattern.compile("(\\S+) onset=(" + NUMBER + ")"),
            READOUT = Pattern.compile("(" + NUMBER + ")(?:-(" + NUMBER + "))?(?:\\s.*)?"),
            TUNING_SEEDS = Pattern.compile("\\d+(?:-\\d+)?(?:\\s*,\\s*\\d+(?:-\\d+)?)*"),
            CONTROL_RESULT = Pattern.compile("(\\d+) of (\\d+), expected (\\d+)"),
            CONTROL_BOUND = Pattern.compile(".*\\bexpected=(\\d+) of (\\d+)");

    // Fisher-Yates materializes the whole permutation, regardless of the number of draws.
    private static final int MAX_SELECTION_POSITIONS = 1_000_000;

    private Registrations() {}

    /** A reserved range: draws of one generator and derivation at positions {@code from} to {@code to}, both included. */
    record Range(String generator, String derivation, long from, long to) {
        long size() {
            return to - from + 1;
        }
    }

    /**
     * One parsed file: its {@code ## } headings in order, each section's keys with their values, each section's text (heading line included), and the lines
     * that look like a field but are not one, or repeat a key that is given once.
     */
    record Registration(String id, List<String> headings, Map<String, Map<String, List<String>>> sections, Map<String, String> texts, List<String> malformed) {
        String one(String section, String key) {
            var s = sections.get(section);
            return s == null || !s.containsKey(key) ? null : s.get(key).get(0);
        }

        List<String> all(String section, String key) {
            var s = sections.get(section);
            return s == null ? List.of() : s.getOrDefault(key, List.of());
        }

        String study() {
            return one(S1, "study");
        }

        Integer n() {
            String v = one(S1, "n");
            return v == null || !v.matches("[1-9]\\d*") ? null : intOrNull(v);
        }

        Integer k() {
            String v = one(S1, "k");
            return v == null || !v.matches("[1-9]\\d*") ? null : intOrNull(v);
        }

        Range range() {
            String v = one(S1, "reserved-range");
            if (v == null) {
                return null;
            }
            Matcher m = RANGE.matcher(v);
            if (!m.matches()) {
                return null;
            }
            try {
                return new Range(m.group(1), m.group(2), Long.parseLong(m.group(3)), Long.parseLong(m.group(4)));
            } catch (NumberFormatException e) {
                return null;
            }
        }

        int rounds() {
            return (int) headings.stream().filter(h -> ROUND.matcher(h).matches()).count();
        }

        /** The number of round sections that ran, that is, that are not void. */
        int ran() {
            int n = 0;
            for (int i = 1; i <= rounds(); i++) {
                String o = one("## Round " + i, "outcome");
                n += o != null && VOID.contains(o) ? 0 : 1;
            }
            return n;
        }

        /** The kind of each claim line of section 1, the second field; blank when a line has none. */
        List<String> claimKinds() {
            return all(S1, "claim").stream().map(c -> {
                String[] f = c.split("\\s*\\|\\s*", -1);
                return f.length > 1 ? f[1] : "";
            }).toList();
        }

        /** The kind of the claim reserved for this ledger row id, or null when the registration has none. */
        String kindOf(String ledgerRowId) {
            for (String claim : all(S1, "claim")) {
                String[] f = claim.split("\\s*\\|\\s*", -1);
                if (ledgerRowId.equals(claimKey(f)) && f.length > 1) {
                    return f[1];
                }
            }
            return null;
        }

        /** A closing registration decides whether an RDR closes on a negative: it has a {@code closes} line or a claim of a negative-seeded or negative-grid kind. */
        boolean closing() {
            return one(S1, "closes") != null || claimKinds().stream().anyMatch(CLOSING_KINDS::contains);
        }

        /** True when every claim is of a kind that has no draws: no seeds, no selection, at most one run. */
        boolean noDraws() {
            var kinds = claimKinds();
            return !kinds.isEmpty() && kinds.stream().allMatch(NO_DRAWS::contains);
        }

        /** True for a registration without draws whose section 1 gives this key as {@code -}. */
        boolean skipped(String key) {
            return DRAW_KEYS.contains(key) && noDraws() && "-".equals(one(S1, key));
        }

        /** The ids of the claims of section 1, the first field of each {@code claim} line. */
        List<String> claimIds() {
            return all(S1, "claim").stream().map(c -> c.split("\\s*\\|\\s*", 2)[0]).toList();
        }

        /** The durable ledger row id, independent of the candidate alias used in this file. */
        String claimKey(String[] fields) {
            if (fields.length == 5 && fields[4].matches(ID)) {
                return fields[4];
            }
            // RDR-106's MVV registers this row explicitly in its preamble. Its section 1 is append-only.
            if (fields.length == 4 && id.equals("r093-05-w2a-det") && fields[0].equals("w2a-det")) {
                return "r093-05";
            }
            return null;
        }

        /** The registered decision's family, independent of candidate aliases and their ordering. */
        Set<String> claimKeys() {
            var keys = new TreeSet<String>();
            for (String claim : all(S1, "claim")) {
                String key = claimKey(claim.split("\\s*\\|\\s*", -1));
                if (key != null) {
                    keys.add(key);
                }
            }
            return keys;
        }

        /** Complete non-void summary keyed by candidate alias. An empty map is never a valid decision. */
        Map<String, Boolean> outcomes(int round) {
            String outcome = one("## Round " + round, "outcome");
            if (outcome == null || VOID.contains(outcome)) return Map.of();
            var results = new TreeMap<String, Boolean>();
            for (String entry : outcome.split(",", -1)) {
                String[] fields = entry.strip().split("\\s+");
                if (fields.length != 2 || !(fields[1].equals("pass") || fields[1].equals("fail"))
                        || results.putIfAbsent(fields[0], fields[1].equals("pass")) != null) {
                    return Map.of();
                }
            }
            return results.keySet().equals(new HashSet<>(claimIds())) ? results : Map.of();
        }

        boolean reportsSubset() {
            return decisionLevel(one(S1, "q")) != null;
        }

        /** BY decisions report a subset. Without BY every bar must hold. Return durable keys, never aliases. */
        Set<String> passedKeys(int round) {
            var results = outcomes(round);
            if (results.isEmpty() || (!reportsSubset() && results.containsValue(false))) return Set.of();
            var keys = new TreeSet<String>();
            for (String claim : all(S1, "claim")) {
                String[] fields = claim.split("\\s*\\|\\s*", -1);
                String key = claimKey(fields);
                if (key != null && Boolean.TRUE.equals(results.get(fields[0]))) keys.add(key);
            }
            return keys;
        }
    }

    static Registration parse(String id, String raw) {
        String text = raw.replace("\r\n", "\n");
        var headings = new ArrayList<String>();
        var sections = new LinkedHashMap<String, Map<String, List<String>>>();
        var texts = new LinkedHashMap<String, String>();
        var malformed = new ArrayList<String>();
        Map<String, List<String>> cur = null;
        StringBuilder body = null;
        String heading = null;
        boolean comment = false;
        for (String line : text.split("\n", -1)) {
            if (comment || line.strip().startsWith("<!--")) {
                comment = !line.contains("-->");
                if (body != null) {
                    body.append(line).append('\n');
                }
                continue;
            }
            if (line.startsWith("##")) {
                if (heading != null) {
                    texts.put(heading, body.toString());
                }
                heading = line.strip();
                headings.add(heading);
                cur = new LinkedHashMap<>();
                sections.put(heading, cur);
                body = new StringBuilder(line).append('\n');
                continue;
            }
            if (body != null) {
                body.append(line).append('\n');
            }
            if (cur == null || line.isBlank()) {
                continue;
            }
            Matcher m = FIELD.matcher(line);
            if (!m.matches()) {
                if (line.matches("\\s*[A-Za-z0-9_-]+\\s*:.*")) {
                    malformed.add(heading + ": \"" + line + "\"");
                }
                continue;
            }
            var values = cur.computeIfAbsent(m.group(1), k -> new ArrayList<>());
            if (!values.isEmpty() && !REPEATABLE.contains(m.group(1))) {
                malformed.add(heading + ": " + m.group(1) + " given twice");
            }
            values.add(m.group(2).strip());
        }
        if (heading != null) {
            texts.put(heading, body.toString());
        }
        return new Registration(id, headings, sections, texts, malformed);
    }

    /** The number of item sets of a list study over {@code n} items: lists of 2 to 5 items (ListRecallStudy line 69), so the sum of C(n, 2..5). */
    static BigInteger itemSetUniverse(int n) {
        BigInteger sum = BigInteger.ZERO, combinations = BigInteger.ONE;
        for (int k = 1; k <= Math.min(n, 5); k++) {
            combinations = combinations.multiply(BigInteger.valueOf(n - k + 1L)).divide(BigInteger.valueOf(k));
            if (k >= 2) sum = sum.add(combinations);
        }
        return sum;
    }

    static String sha256(String text) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.US_ASCII)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * The selection function of a round (RDR-106 item 2): the reserved positions {@code from} to {@code to}, shuffled by Fisher-Yates (from the last
     * index down, swapping with {@code nextInt(i + 1)}) with a {@link SplittableRandom} seeded by the first 16 hex digits of the round's seed read as an
     * unsigned long. The audit role takes positions in this order, skipping those its rules skip, so a round's draws are a subsequence of it.
     */
    static List<Long> selectionOrder(String seed, long from, long to) {
        if (!selectionRangeSupported(from, to)) {
            throw new IllegalArgumentException("selection requires 1 to " + MAX_SELECTION_POSITIONS + " non-negative positions");
        }
        var rng = new SplittableRandom(Long.parseUnsignedLong(seed.substring(0, 16), 16));
        long[] p = new long[(int) (to - from + 1)];
        for (int i = 0; i < p.length; i++) {
            p[i] = from + i;
        }
        for (int i = p.length - 1; i > 0; i--) {
            int j = rng.nextInt(i + 1);
            long t = p[i];
            p[i] = p[j];
            p[j] = t;
        }
        var out = new ArrayList<Long>(p.length);
        for (long x : p) {
            out.add(x);
        }
        return out;
    }

    private static boolean selectionRangeSupported(long from, long to) {
        return from >= 0 && to >= from && to - from < MAX_SELECTION_POSITIONS;
    }

    private static Integer intOrNull(String digits) {
        try {
            return Integer.valueOf(digits);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** The positions of a run record's {@code draws} line, in order, or null when the line does not parse. */
    static List<Long> draws(String line) {
        if (line == null || !line.matches("\\d+(\\s*,\\s*\\d+)*")) {
            return null;
        }
        try {
            return Stream.of(line.split("\\s*,\\s*")).map(Long::valueOf).toList();
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** The parsed run record of round {@code i}, or null when the round is void or its record is missing. */
    static Registration record(Path root, Registration r, int i) throws IOException {
        String rec = r.one("## Round " + i, "run-record");
        if (rec == null || !Files.exists(root.resolve(rec))) {
            return null;
        }
        return parse("record", RECORD + "\n" + Files.readString(root.resolve(rec)));
    }

    /**
     * Every rule {@code file} breaks. {@code root} is the repository root the file's run records and results paths are relative to; {@code git} is
     * that root's repository for the history rules, or null to skip them.
     */
    static List<String> check(Path root, Path file, Git git) throws IOException {
        String id = file.getFileName().toString().replaceFirst("\\.md$", "");
        String text = Files.readString(file).replace("\r\n", "\n");
        var r = parse(id, text);
        var out = new ArrayList<String>();
        if (!id.matches(ID)) {
            out.add("the registration id is not lowercase letters, digits and dashes");
        }
        r.malformed().forEach(m -> out.add("malformed field in " + m));
        structure(r, out);
        section1(r, out);
        section2(r, out);
        section3(r, out);
        rounds(root, r, out);
        reveals(root, r, text, out);
        if (git != null) {
            history(git, root.relativize(file).toString(), r, text, out);
        }
        return out.stream().map(p -> id + ": " + p).toList();
    }

    static List<String> checkDirectory(Path root, Path dir) throws IOException {
        var git = new Git(root);
        var problems = new ArrayList<String>();
        if (git.shallow()) {
            return List.of("the clone is shallow, so registration history cannot be checked; fetch the full history");
        }
        for (String path : git.registrationAdditions(dir)) {
            if (!Files.isRegularFile(root.resolve(path))) {
                problems.add(path + ": historical registration is missing");
            }
        }
        for (String path : git.stagedRegistrationDeletions(dir)) {
            problems.add(path + ": registration deletion is staged");
        }
        Path registrations = root.resolve(dir);
        for (Path file : registrationFiles(registrations)) {
            problems.addAll(check(root, file, git));
        }
        problems.addAll(checkClaimRegistrations(registrations));
        return problems;
    }

    private static boolean isRegistrationFile(Path path) {
        String name = path.getFileName().toString();
        return name.endsWith(".md") && !name.equals("TEMPLATE.md");
    }

    static List<Path> registrationFiles(Path dir) throws IOException {
        if (Files.notExists(dir)) {
            return List.of();
        }
        try (var paths = Files.list(dir)) {
            return paths.filter(Registrations::isRegistrationFile).sorted().toList();
        }
    }

    private record ClaimText(String study, String kind, String statement, String nullEffect) {}
    private record ClaimLocation(String registration, String key) {}

    /** Each round, including a void, spends one slot at the original error levels and with the original BY family. */
    static List<String> checkClaimRegistrations(Path dir) throws IOException {
        var problems = new ArrayList<String>();
        var byText = new LinkedHashMap<ClaimText, ClaimLocation>();
        var byClaim = new TreeMap<String, List<Registration>>();
        for (Path file : registrationFiles(dir)) {
            String name = file.getFileName().toString();
            var r = parse(name.substring(0, name.length() - 3), Files.readString(file));
            for (String claim : r.all(S1, "claim")) {
                String[] fields = claim.split("\\s*\\|\\s*", -1);
                String key = r.claimKey(fields);
                if (key == null) {
                    continue;
                }
                var text = new ClaimText(r.study(), fields[1], fields[2], fields[3]);
                var earlier = byText.putIfAbsent(text, new ClaimLocation(r.id(), key));
                if (earlier != null && !key.equals(earlier.key())) {
                    problems.add("same claim in " + earlier.registration() + " and " + r.id()
                                 + " uses different ledger row ids: " + earlier.key() + " and " + key);
                }
            }
            if (r.rounds() > 0 && r.k() != null) {
                for (String key : r.claimKeys()) {
                    byClaim.computeIfAbsent(key, ignored -> new ArrayList<>()).add(r);
                }
            }
        }
        for (var claim : byClaim.entrySet()) {
            var attempted = claim.getValue();
            if (attempted.size() == 1) {
                continue;
            }
            String label = "claim " + claim.getKey() + ": ";
            var caps = attempted.stream().map(Registration::k).distinct().sorted().toList();
            if (caps.size() > 1) {
                problems.add(label + "different K values across registrations with rounds: " + caps);
            }
            long rounds = attempted.stream().mapToLong(Registration::rounds).sum();
            int cap = caps.getFirst();
            if (rounds > cap) {
                problems.add(label + rounds + " round sections across registrations, more than K = " + cap
                             + " (" + attempted.stream().map(Registration::id).toList() + ")");
            }
            for (String parameter : List.of("alpha", "q")) {
                var levels = attempted.stream().map(r -> r.one(S1, parameter)).map(Registrations::canonicalLevel).distinct().toList();
                if (levels.size() > 1) {
                    problems.add(label + "different " + parameter + " values across registrations with rounds: " + levels);
                }
            }
            var families = attempted.stream().filter(r -> decisionLevel(r.one(S1, "q")) != null)
                                    .map(Registration::claimKeys).distinct().toList();
            if (families.size() > 1) {
                problems.add(label + "different BY families across registrations with rounds: " + families);
            }
        }
        return problems;
    }

    private static java.math.BigDecimal decisionLevel(String text) {
        if (text == null) {
            return null;
        }
        try {
            var level = new java.math.BigDecimal(text);
            double executable = level.doubleValue();
            return executable > 0 && executable < 1 ? level : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String canonicalLevel(String text) {
        var level = decisionLevel(text);
        return level == null ? text : level.stripTrailingZeros().toString();
    }

    static void structure(Registration r, List<String> out) {
        var h = r.headings();
        String[] fixed = {S1, S2, S3};
        if (h.isEmpty()) {
            out.add("no section 1");
        }
        for (int i = 0; i < h.size(); i++) {
            String expected = i < 3 ? fixed[i] : "## Round " + (i - 2);
            if (!h.get(i).equals(expected)) {
                out.add("section " + (i + 1) + " is \"" + h.get(i) + "\", expected \"" + expected + "\"");
                return;
            }
        }
    }

    static void section1(Registration r, List<String> out) {
        if (!r.sections().containsKey(S1)) {
            return;
        }
        for (String key : List.of("study", "session", "code-commit", "results-paths", "configurations", "alpha", "q", "k", "draws-per-round", "power", "reserved-range")) {
            if (r.one(S1, key) == null) {
                out.add("section 1 has no " + key);
            }
        }
        for (String dir : resultsPaths(r)) {
            if (!validResultsPath(dir)) {
                out.add("results path \"" + dir + "\" is not a directory inside the repository outside docs/ledger");
            }
        }
        var claims = r.all(S1, "claim");
        if (claims.isEmpty()) {
            out.add("section 1 has no claim");
        }
        var ids = new HashSet<String>();
        var keys = new HashSet<String>();
        for (String c : claims) {
            String[] f = c.split("\\s*\\|\\s*", -1);
            String key = r.claimKey(f);
            if (key == null || !f[0].matches(ID) || !KINDS.contains(f[1]) || f[2].isBlank() || !f[3].startsWith("null ")) {
                out.add("claim \"" + c + "\" is not \"<id> | <kind> | <claim> | null <effect> | <ledger row id>\" with a kind in " + KINDS);
                continue;
            }
            if (!ids.add(f[0])) {
                out.add("claim id " + f[0] + " is used twice");
            }
            if (!keys.add(key)) {
                out.add("ledger row id " + key + " is used twice");
            }
        }
        for (String parameter : List.of("alpha", "q")) {
            String value = r.one(S1, parameter);
            boolean noBy = parameter.equals("q") && "-".equals(value);
            if (value != null && !noBy && !r.skipped(parameter) && decisionLevel(value) == null) {
                out.add(parameter + " " + value + " is not in (0, 1)");
            }
        }
        Integer k = r.k();
        String drawsText = r.one(S1, "draws-per-round");
        boolean validDraws = drawsText != null && drawsText.matches("[1-9]\\d*");
        if (r.one(S1, "k") != null && k == null && !r.skipped("k")) {
            out.add("k is not a positive integer: " + r.one(S1, "k"));
        }
        if (drawsText != null && !validDraws && !r.skipped("draws-per-round")) {
            out.add("draws-per-round is not a positive integer: " + drawsText);
        }
        Range range = r.range();
        if (r.one(S1, "reserved-range") != null && range == null && !r.skipped("reserved-range")) {
            out.add("reserved-range is not \"generator=<g> derivation=<d> positions=<from>-<to>\"");
        }
        if (range != null) {
            if (range.to() < range.from()) {
                out.add("reserved range ends before it starts");
            } else if (!selectionRangeSupported(range.from(), range.to())) {
                out.add("reserved range exceeds the selection limit of " + MAX_SELECTION_POSITIONS + " positions");
            } else if (k != null && validDraws) {
                BigInteger required = new BigInteger(drawsText).multiply(BigInteger.valueOf(4L * k));
                if (required.compareTo(BigInteger.valueOf(range.size())) > 0) {
                    out.add("reserved range holds " + range.size() + " draws, fewer than 4 x K x draws per round = " + required);
                }
            }
        }
        var listKeys = List.of("n", "lists-per-round", "explored-item-sets");
        long given = listKeys.stream().filter(key -> r.one(S1, key) != null).count();
        if (given > 0 && given < 3) {
            out.add("a list study gives all of n, lists-per-round and explored-item-sets; this one gives " + given);
        } else if (given == 3) {
            String lists = r.one(S1, "lists-per-round"), explored = r.one(S1, "explored-item-sets");
            if (r.n() == null || !lists.matches("[1-9]\\d*") || !explored.matches("\\d+")) {
                out.add("n, lists-per-round and explored-item-sets must be integers");
            } else if (k != null) {
                BigInteger left = itemSetUniverse(r.n()).subtract(new BigInteger(explored));
                BigInteger required = new BigInteger(lists).multiply(BigInteger.valueOf(4L * k));
                if (left.compareTo(required) < 0) {
                    out.add("n = " + r.n() + " leaves " + left + " unexplored item sets, fewer than 4 x K x lists per round = " + required);
                }
            }
        }
        if (r.noDraws()) {
            for (String key : DRAW_KEYS) {
                String value = r.one(S1, key);
                if (value != null && !value.equals("-")) {
                    out.add("a registration without draws gives " + key + " as -, not \"" + value + "\"");
                }
            }
        }
        closing(r, range, out);
    }

    /**
     * The lines of a closing registration (lamina-tj7.1): each of {@link #CLOSING_KEYS} once; the onset-trace as {@code <repository path> onset=<number>};
     * a readout that begins with a number or {@code <number>-<number>}, in model units, and starts after the onset; and tuning seeds that are
     * {@code none} or integers and ranges, none inside the reserved range. The git rules for the trace path are in {@link #history}.
     */
    static void closing(Registration r, Range range, List<String> out) {
        if (!r.closing()) {
            return;
        }
        for (String key : CLOSING_KEYS) {
            if (r.one(S1, key) == null) {
                out.add("section 1 has no " + key + ", which a closing registration gives");
            }
        }
        String control = r.one(S1, "positive-control");
        if (control != null) {
            Matcher m = CONTROL_BOUND.matcher(control);
            if (!m.matches()) {
                out.add("positive-control \"" + control + "\" does not end with expected=<count> of <n>");
            } else if (new BigInteger(m.group(1)).signum() == 0 || new BigInteger(m.group(1)).compareTo(new BigInteger(m.group(2))) > 0) {
                out.add("positive-control expects " + m.group(1) + " of " + m.group(2) + ": the count must be at least 1 and at most n");
            }
        }
        BigDecimal onset = null;
        String trace = r.one(S1, "onset-trace");
        if (trace != null) {
            Matcher m = ONSET_TRACE.matcher(trace);
            if (!m.matches() || !repositoryPath(m.group(1))) {
                out.add("onset-trace \"" + trace + "\" is not \"<repository path> onset=<number>\"");
            } else {
                onset = new BigDecimal(m.group(2));
            }
        }
        String readout = r.one(S1, "readout");
        if (readout != null) {
            Matcher m = READOUT.matcher(readout);
            if (!m.matches() || m.group(2) != null && new BigDecimal(m.group(2)).compareTo(new BigDecimal(m.group(1))) < 0) {
                out.add("readout \"" + readout + "\" does not begin with a number or <number>-<number> in model units, the second not below the first");
            } else if (onset != null && new BigDecimal(m.group(1)).compareTo(onset) <= 0) {
                out.add("readout starts at " + m.group(1) + ", not after the onset " + onset.toPlainString() + " of the onset-trace");
            }
        }
        String seeds = r.one(S1, "tuning-seeds");
        if (seeds != null && !seeds.equals("none")) {
            if (!TUNING_SEEDS.matcher(seeds).matches()) {
                out.add("tuning-seeds \"" + seeds + "\" is not none or a comma list of integers and ranges");
            } else if (range != null) {
                for (String item : seeds.split("\\s*,\\s*")) {
                    String[] ends = item.split("-");
                    var from = new BigInteger(ends[0]);
                    var to = new BigInteger(ends[ends.length - 1]);
                    if (to.compareTo(from) < 0) {
                        out.add("tuning seed range " + item + " ends before it starts");
                    } else if (from.compareTo(BigInteger.valueOf(range.to())) <= 0 && to.compareTo(BigInteger.valueOf(range.from())) >= 0) {
                        out.add("tuning seed " + item + " lies inside the reserved range " + range.from() + "-" + range.to());
                    }
                }
            }
        }
    }

    /** A repository-relative file path in canonical form: not absolute, no {@code .} or {@code ..} component, not inside {@code .git}. */
    private static boolean repositoryPath(String directory) {
        try {
            Path path = Path.of(directory);
            return path.equals(path.normalize()) && !directory.isBlank() && !path.isAbsolute() && !path.startsWith("..") && !path.startsWith(".git");
        } catch (InvalidPathException e) {
            return false;
        }
    }

    static void section2(Registration r, List<String> out) {
        if (!r.sections().containsKey(S2)) {
            return;
        }
        if (r.one(S2, "session") == null) {
            out.add("section 2 has no session");
        } else if (r.one(S2, "session").equals(r.one(S1, "session"))) {
            out.add("section 2 was written by the producer's session");
        }
        var approved = new HashSet<String>();
        var decided = new HashSet<String>();
        for (String a : r.all(S2, "approval")) {
            Matcher m = Pattern.compile("(" + ID + ") (approved|rejected: .+)").matcher(a);
            if (!m.matches()) {
                out.add("approval \"" + a + "\" is not \"<claim id> approved\" or \"<claim id> rejected: <why>\"");
                continue;
            }
            if (!r.claimIds().contains(m.group(1))) {
                out.add("approval names claim " + m.group(1) + ", which section 1 does not");
            }
            if (!decided.add(m.group(1))) {
                out.add("claim " + m.group(1) + " is decided twice");
            }
            if (m.group(2).equals("approved")) {
                approved.add(m.group(1));
            }
        }
        for (String c : r.claimIds()) {
            if (!decided.contains(c)) {
                out.add("section 2 does not decide claim " + c);
            } else if (!approved.contains(c) && r.rounds() > 0) {
                out.add("claim " + c + " was rejected, so no round may run under this registration");
            }
        }
        if (r.noDraws()) {
            for (String key : r.sections().get(S2).keySet()) {
                if (ROUND_HASH.matcher(key).matches()) {
                    out.add("section 2 has " + key + ", but a registration without draws has no selection seeds");
                }
            }
        }
        Integer k = r.k();
        if (k == null || r.noDraws()) {
            return; // Without draws there is nothing to hash; a numeric k there is reported by section 1.
        }
        var hashes = roundHashes(r, k, out);
        var seen = new HashSet<String>();
        long next = 1;
        for (var entry : hashes.entrySet()) {
            int round = entry.getKey();
            if (next < round) {
                missingRoundHashes(next, round - 1, out);
            }
            String hash = entry.getValue();
            if (!hash.matches("[0-9a-f]{64}")) {
                out.add("section 2 round-" + round + "-hash is missing or not 64 lowercase hex digits");
            } else if (!seen.add(hash)) {
                out.add("section 2 round-" + round + "-hash repeats an earlier round's hash");
            }
            next = (long) round + 1;
        }
        if (next <= k) {
            missingRoundHashes(next, k, out);
        }
    }

    private static void missingRoundHashes(long from, int to, List<String> out) {
        if (from == to) {
            out.add("section 2 round-" + from + "-hash is missing or not 64 lowercase hex digits");
        } else {
            out.add("section 2 round-" + from + "-hash through round-" + to + "-hash are missing");
        }
    }

    private static Map<Integer, String> roundHashes(Registration r, int k, List<String> out) {
        var hashes = new TreeMap<Integer, String>();
        for (String key : r.sections().get(S2).keySet()) {
            Matcher m = ROUND_HASH.matcher(key);
            if (!m.matches()) {
                continue;
            }
            String digits = m.group(1);
            Integer round = intOrNull(digits);
            if (round == null || round > k) {
                if (out != null) {
                    out.add("section 2 has a hash for round " + digits + ", beyond K = " + k);
                }
            } else if (round > 0 && digits.equals(round.toString())) {
                hashes.put(round, r.one(S2, key));
            }
        }
        return hashes;
    }

    static void section3(Registration r, List<String> out) {
        if (r.sections().containsKey(S3) && r.one(S3, "scorer-commit") == null) {
            out.add("section 3 has no scorer-commit");
        }
    }

    static void rounds(Path root, Registration r, List<String> out) throws IOException {
        if (r.noDraws()) {
            noDrawsRound(root, r, out);
            return;
        }
        Integer k = r.k();
        if (k == null) {
            return;
        }
        if (r.rounds() > k) {
            out.add(r.rounds() + " round sections, more than K = " + k);
        }
        if (r.rounds() > 0 && (!r.sections().containsKey(S3) || r.one(S3, "scorer-commit") == null)) {
            out.add("a round section before section 3 names the scorer");
        }
        var used = new HashSet<Long>();
        for (int i = 1; i <= r.rounds(); i++) {
            String round = "## Round " + i;
            String outcome = r.one(round, "outcome"), rec = r.one(round, "run-record");
            if (outcome == null || r.one(round, "earlier-rounds") == null) {
                out.add("round " + i + " has no outcome or no earlier-rounds line");
            }
            if (outcome != null && outcome.startsWith("void:")) {
                if (!VOID.contains(outcome)) {
                    out.add("round " + i + " outcome \"" + outcome + "\" is not one of " + VOID);
                }
                if (rec != null) {
                    out.add("round " + i + " is void but names a run record");
                }
                continue;
            }
            if (r.outcomes(i).isEmpty()) {
                out.add("round " + i + " needs one outcome per candidate, each <id> pass or <id> fail, separated by commas");
            }
            var record = runRecord(root, r, i, List.of("round", "session", "code-commit", "scorer-commit", "seed", "draws", "outcome", "log"), out);
            if (record == null) {
                continue;
            }
            String seed = record.one(RECORD, "seed");
            String hash = r.one(S2, "round-" + i + "-hash");
            if (seed == null || !seed.matches("[0-9a-f]{32,}")) {
                out.add("round " + i + " run record has no seed of at least 128 bits (32 lowercase hex digits)");
                continue;
            }
            if (hash == null || !sha256(seed).equals(hash)) {
                out.add("round " + i + " seed does not hash to round-" + i + "-hash");
            }
            var draws = draws(record.one(RECORD, "draws"));
            Range range = r.range();
            if (draws == null) {
                out.add("round " + i + " draws are not a comma-separated list of positions");
                continue;
            }
            if (range == null || !selectionRangeSupported(range.from(), range.to())) {
                continue; // Section 1 reports this range.
            }
            String per = r.one(S1, "draws-per-round");
            if (per != null && !String.valueOf(draws.size()).equals(per)) {
                out.add("round " + i + " took " + draws.size() + " draws, not the registered " + per);
            }
            var order = selectionOrder(seed, range.from(), range.to());
            if (r.n() == null && !draws.equals(order.subList(0, Math.min(draws.size(), order.size())))) {
                out.add("round " + i + " draws are not the first " + draws.size() + " positions of the selection order: a study without item sets skips nothing");
            }
            // The shuffle is a dense permutation of a bounded range. Invert it once for all draws.
            int[] rank = new int[order.size()];
            for (int j = 0; j < order.size(); j++) rank[(int) (order.get(j) - range.from())] = j;
            int at = -1;
            for (long d : draws) {
                int idx = d < range.from() || d > range.to() ? -1 : rank[(int) (d - range.from())];
                if (idx < 0) {
                    out.add("round " + i + " draw " + d + " is outside the reserved range");
                } else if (idx <= at) {
                    out.add("round " + i + " draw " + d + " is out of the selection order of its seed");
                } else {
                    at = idx;
                }
                if (!used.add(d)) {
                    out.add("round " + i + " draw " + d + " was used by an earlier round");
                }
            }
        }
    }

    /**
     * A registration without draws runs once: no round section, or one, whose outcome names each candidate and whose run record has no seed and no draws.
     * It may not carry a second round section.
     */
    static void noDrawsRound(Path root, Registration r, List<String> out) throws IOException {
        if (r.rounds() > 1) {
            out.add(r.rounds() + " round sections, but a registration without draws runs once");
        }
        if (r.rounds() == 0) {
            return;
        }
        if (r.one("## Round 1", "outcome") == null || r.one("## Round 1", "earlier-rounds") == null) {
            out.add("round 1 has no outcome or no earlier-rounds line");
        }
        if (r.outcomes(1).isEmpty()) {
            out.add("round 1 needs one outcome per candidate, each <id> pass or <id> fail, separated by commas");
        }
        if (!r.sections().containsKey(S3) || r.one(S3, "scorer-commit") == null) {
            out.add("a round section before section 3 names the scorer");
        }
        var record = runRecord(root, r, 1, List.of("round", "session", "code-commit", "scorer-commit", "outcome", "log"), out);
        if (record != null) {
            for (String key : List.of("seed", "draws")) {
                if (record.one(RECORD, key) != null) {
                    out.add("round 1 run record has a " + key + " line, but a registration without draws takes no draws");
                }
            }
        }
    }

    /**
     * The checks of the run record of round {@code i} that hold whether or not the round has draws: its path and file, the {@code keys}, the round number,
     * the audit role's session, the commits, the log, and for a closing registration the positive control. Returns the record, or null when there is no file.
     */
    private static Registration runRecord(Path root, Registration r, int i, List<String> keys, List<String> out) throws IOException {
        String rec = r.one("## Round " + i, "run-record");
        String expected = "docs/ledger/confirmations/" + r.id() + "/round-" + i + ".md";
        if (!expected.equals(rec) || !Files.exists(root.resolve(expected))) {
            out.add("round " + i + " has no run record at " + expected + ": " + rec);
            return null;
        }
        var record = record(root, r, i);
        for (String m : record.malformed()) {
            out.add("round " + i + " run record has a malformed field: " + m);
        }
        for (String key : keys) {
            if (record.one(RECORD, key) == null) {
                out.add("round " + i + " run record has no " + key);
            }
        }
        if (!String.valueOf(i).equals(record.one(RECORD, "round"))) {
            out.add("round " + i + " run record says round " + record.one(RECORD, "round"));
        }
        String session = record.one(RECORD, "session");
        if (session != null && (session.equals(r.one(S1, "session")) || !session.equals(r.one(S2, "session")))) {
            out.add("round " + i + " was not run by the audit role's session of section 2");
        }
        if (record.one(RECORD, "code-commit") != null && !record.one(RECORD, "code-commit").equals(r.one(S1, "code-commit"))) {
            out.add("round " + i + " ran code commit " + record.one(RECORD, "code-commit") + ", not section 1's");
        }
        if (record.one(RECORD, "scorer-commit") != null && !record.one(RECORD, "scorer-commit").equals(r.one(S3, "scorer-commit"))) {
            out.add("round " + i + " ran scorer commit " + record.one(RECORD, "scorer-commit") + ", not section 3's");
        }
        String log = record.one(RECORD, "log");
        if (log != null && (!log.startsWith("docs/ledger/confirmations/" + r.id() + "/") || !Files.exists(root.resolve(log)))) {
            out.add("round " + i + " log is not a committed file under docs/ledger/confirmations/" + r.id() + "/: " + log);
        }
        if (r.closing()) {
            positiveControl(r, record, i, out);
        }
        return record;
    }

    /**
     * The positive control of a closing registration's run record, bound to its registration: the expected count and n of the record equal the
     * {@code expected=<count> of <n>} that section 1's {@code positive-control} line ends with.
     */
    static void positiveControl(Registration registration, Registration record, int round, List<String> out) {
        positiveControl(record, round, out);
        String bound = registration.one(S1, "positive-control"), result = record.one(RECORD, "positive-control-result");
        Matcher b = bound == null ? null : CONTROL_BOUND.matcher(bound), m = result == null ? null : CONTROL_RESULT.matcher(result);
        if (b == null || !b.matches()) {
            out.add("round " + round + " has no registered bound: section 1's positive-control does not end with expected=<count> of <n>");
        } else if (m != null && m.matches()
                && (!new BigInteger(b.group(1)).equals(new BigInteger(m.group(3))) || !new BigInteger(b.group(2)).equals(new BigInteger(m.group(2))))) {
            out.add("round " + round + " positive-control-result \"" + result + "\" differs from the expected=" + b.group(1) + " of " + b.group(2)
                    + " that section 1 registered");
        }
    }

    /**
     * The positive control of a closing registration's run record: {@code positive-control-result: <count> of <n>, expected <count>} and
     * {@code positive-control: passed} or {@code failed}. The control passed when it reached the expected count, and the expected count is at least 1.
     */
    static void positiveControl(Registration record, int round, List<String> out) {
        String result = record.one(RECORD, "positive-control-result"), verdict = record.one(RECORD, "positive-control");
        Matcher m = result == null ? null : CONTROL_RESULT.matcher(result);
        boolean formed = m != null && m.matches();
        if (result == null) {
            out.add("round " + round + " run record has no positive-control-result");
        } else if (!formed) {
            out.add("round " + round + " positive-control-result \"" + result + "\" is not \"<count> of <n>, expected <count>\"");
        }
        boolean decided = "passed".equals(verdict) || "failed".equals(verdict);
        if (verdict == null) {
            out.add("round " + round + " run record has no positive-control line");
        } else if (!decided) {
            out.add("round " + round + " positive-control is \"" + verdict + "\", not passed or failed");
        }
        if (formed && decided) {
            var count = new BigInteger(m.group(1));
            var n = new BigInteger(m.group(2));
            var expected = new BigInteger(m.group(3));
            if (count.compareTo(n) > 0) {
                out.add("round " + round + " positive-control-result counts " + count + " of only " + n);
            }
            if (expected.signum() == 0) {
                out.add("round " + round + " positive control expects no event, so it cannot show the scorer sees one");
            }
            boolean reached = count.compareTo(expected) >= 0 && expected.signum() > 0;
            if (verdict.equals("passed") != reached) {
                out.add("round " + round + " positive-control says " + verdict + ", but the result is " + count + " of " + n + ", expected " + expected);
            }
        }
    }

    /** Every hex run of at least 32 digits, lowercased, and each of its substrings of 32 digits or more, for runs up to 256 digits. */
    static Set<String> hexCandidates(String text) {
        var out = new HashSet<String>();
        Matcher m = HEX.matcher(text);
        while (m.find()) {
            String run = m.group().toLowerCase();
            if (run.length() > 256) {
                out.add(run);
                continue;
            }
            for (int a = 0; a + 32 <= run.length(); a++) {
                for (int b = a + 32; b <= run.length(); b++) {
                    out.add(run.substring(a, b));
                }
            }
        }
        return out;
    }

    /**
     * No round's seed appears where it may not: in the registration itself, or in a file under {@code docs/ledger/confirmations/<id>/} whose name does not
     * begin with that round's {@code round-<k>} and a non-digit.
     */
    static void reveals(Path root, Registration r, String text, List<String> out) throws IOException {
        Integer k = r.k();
        if (k == null || !r.sections().containsKey(S2)) {
            return;
        }
        var hashes = new LinkedHashMap<String, Integer>();
        roundHashes(r, k, null).forEach((round, hash) -> hashes.put(hash, round));
        for (String c : hexCandidates(text)) {
            Integer j = hashes.get(sha256(c));
            if (j != null) {
                out.add("the registration reveals round " + j + "'s seed");
            }
        }
        Path dir = root.resolve("docs/ledger/confirmations").resolve(r.id());
        if (!Files.isDirectory(dir)) {
            return;
        }
        try (Stream<Path> files = Files.walk(dir)) {
            for (Path f : (Iterable<Path>) files.filter(Files::isRegularFile)::iterator) {
                String name = f.getFileName().toString();
                for (String c : hexCandidates(Files.readString(f, StandardCharsets.ISO_8859_1))) {
                    Integer j = hashes.get(sha256(c));
                    if (j != null && !name.matches("round-" + j + "\\D.*")) {
                        out.add(dir.relativize(f) + " reveals round " + j + "'s seed");
                    }
                }
            }
        }
    }

    private static List<String> resultsPaths(Registration r) {
        String paths = r.one(S1, "results-paths");
        return paths == null ? List.of() : List.of(paths.split("\\s*,\\s*", -1));
    }

    private static boolean validResultsPath(String directory) {
        try {
            Path path = Path.of(directory);
            Path ledger = Path.of("docs", "ledger");
            return path.equals(path.normalize()) && !directory.isBlank() && !path.toString().isEmpty() && !path.isAbsolute() && !path.startsWith("..")
                    && !path.startsWith(".git") && !path.startsWith(ledger) && !ledger.startsWith(path);
        } catch (InvalidPathException e) {
            return false;
        }
    }

    static void history(Git git, String path, Registration r, String text, List<String> out) throws IOException {
        if (git.shallow()) {
            out.add("the clone is shallow, so the before-check cannot run; fetch the full history (actions/checkout fetch-depth: 0)");
            return;
        }
        var versions = new LinkedHashMap<String, String>();
        var sections = new LinkedHashMap<String, Map<String, String>>();
        for (String c : git.versions(path)) {
            String version = git.show(c, path).replace("\r\n", "\n");
            for (var previous : versions.entrySet()) {
                if (!version.startsWith(previous.getValue()) && git.isAncestor(previous.getKey(), c)) {
                    out.add("commit " + c + " does not begin with the previous version at " + previous.getKey() + ": the file is append-only");
                }
            }
            versions.put(c, version);
            sections.put(c, parse(r.id(), version).texts());
        }
        if (versions.values().stream().anyMatch(v -> !text.startsWith(v))) {
            out.add("the working tree does not begin with the committed version: the file is append-only");
        }
        String code = r.one(S1, "code-commit");
        if (code != null && !git.isCommit(code)) {
            out.add("section 1 code-commit " + code + " is not a commit of this repository");
        }
        String scorer = r.one(S3, "scorer-commit");
        String scorerCommit = null;
        if (scorer != null) {
            if (!git.isCommit(scorer)) {
                out.add("section 3 scorer-commit " + scorer + " is not a commit of this repository");
            } else {
                scorerCommit = git.run("rev-parse", "--verify", scorer + "^{commit}").strip();
            }
        }
        var paths = resultsPaths(r);
        boolean checkable = !paths.isEmpty() && paths.stream().allMatch(Registrations::validResultsPath);
        var results = checkable ? git.adds(paths.stream().map(p -> Path.of(p).normalize() + "/").toList()) : List.<String>of();
        if (checkable && results.isEmpty() && r.ran() > 0) {
            out.add("a round has run but no file is committed under the results paths " + String.join(", ", paths));
        }
        for (String s : List.of(S1, S2, S3)) {
            String block = r.texts().get(s);
            if (block == null) {
                if (!results.isEmpty()) {
                    out.add("\"" + s + "\" is missing, but files under the results paths are committed (first " + results.get(0) + ")");
                }
                continue;
            }
            var containing = sections.entrySet().stream()
                    .filter(v -> sameSection(v.getValue().get(s), block, s.equals(S3) && r.rounds() > 0))
                    .map(Map.Entry::getKey).toList();
            if (containing.isEmpty()) {
                if (!results.isEmpty()) {
                    out.add("\"" + s + "\" in its final text is not committed, but files under the results paths are (first " + results.get(0) + ")");
                }
                continue;
            }
            for (String res : results) {
                if (!strictlyPrecededBy(git, res, containing)) {
                    out.add("\"" + s + "\" in its final text was committed in " + containing.get(0)
                            + ", which does not strictly precede " + res + ", a commit adding a result file");
                }
            }
            if (s.equals(S2) && scorerCommit != null && !strictlyPrecededBy(git, scorerCommit, containing)) {
                out.add("the scorer commit " + scorer + " does not descend from section 2's commit " + containing.get(0) + ": it was not written after the approval");
            }
        }
        onsetTrace(git, r, results, out);
    }

    /**
     * The onset trace of a closing registration is a tracked file whose working-tree copy equals HEAD, and every commit that touched it strictly
     * precedes every commit adding a file under the results paths, by the rule the sections follow. The onset time the registration states is not
     * compared with the trace's content: the audit role reads the trace for it (audit-role.md, step 1).
     */
    private static void onsetTrace(Git git, Registration r, List<String> results, List<String> out) throws IOException {
        String value = r.closing() ? r.one(S1, "onset-trace") : null;
        Matcher m = value == null ? null : ONSET_TRACE.matcher(value);
        if (m == null || !m.matches() || !repositoryPath(m.group(1))) {
            return; // The format rule reports it.
        }
        String trace = m.group(1);
        if (!git.tracked(trace)) {
            out.add("onset-trace " + trace + " is not a tracked file");
            return;
        }
        if (!git.sameAsHead(trace)) {
            out.add("onset-trace " + trace + " differs from HEAD: commit it before the run");
        }
        var touched = git.versions(trace);
        for (String res : results) {
            if (touched.isEmpty()) {
                out.add("onset-trace " + trace + " is not committed, so it does not precede " + res + ", a commit adding a result file");
            }
            for (String c : touched) {
                if (c.equals(res) || !git.isAncestor(c, res)) {
                    out.add("onset-trace " + trace + " was changed in " + c + ", which does not strictly precede " + res + ", a commit adding a result file");
                }
            }
        }
    }

    /** After results, a round can open with comment lines. Keep the committed scorer text intact. */
    private static boolean sameSection(String committed, String current, boolean beforeRound) {
        if (committed == null) return false;
        if (current.stripTrailing().equals(committed.stripTrailing())) return true;
        if (!beforeRound) return false;
        // Discard trailing empty lines, preserving horizontal space on the last scorer line.
        // As in parse(), only LF separates lines after CRLF normalization.
        String prefix = String.join("\n", committed.split("\n")) + "\n";
        if (!current.startsWith(prefix)) return false;
        boolean inComment = false;
        for (String line : current.substring(prefix.length()).split("\n")) {
            String trimmed = line.strip();
            if (trimmed.isEmpty()) continue;
            if (!inComment && !trimmed.startsWith("<!--")) return false;
            int end = trimmed.indexOf("-->");
            if (end >= 0 && end + 3 != trimmed.length()) return false;
            inComment = end < 0;
        }
        return !inComment;
    }

    private static boolean strictlyPrecededBy(Git git, String commit, List<String> candidates) throws IOException {
        for (String earlier : candidates) {
            if (!earlier.equals(commit) && git.isAncestor(earlier, commit)) {
                return true;
            }
        }
        return false;
    }

    /** The git operations the history rules need, run in one repository; a git error fails loudly. */
    record Git(Path root) {
        record Result(int code, String out, String err) {}

        Result exec(String... args) throws IOException {
            var cmd = new ArrayList<String>(List.of("git", "-C", root.toString()));
            cmd.addAll(List.of(args));
            var p = new ProcessBuilder(cmd).start();
            var err = new String[1];
            var t = Thread.ofVirtual().start(() -> {
                try {
                    err[0] = new String(p.getErrorStream().readAllBytes(), StandardCharsets.UTF_8);
                } catch (IOException e) {
                    err[0] = e.toString();
                }
            });
            String s = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            try {
                int code = p.waitFor();
                t.join();
                return new Result(code, s, err[0]);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IOException(e);
            }
        }

        String run(String... args) throws IOException {
            var r = exec(args);
            if (r.code() != 0) {
                throw new IOException("git " + String.join(" ", args) + " failed (" + r.code() + "): " + r.err());
            }
            return r.out();
        }

        boolean shallow() throws IOException {
            String s = run("rev-parse", "--is-shallow-repository").strip();
            if (!s.equals("true") && !s.equals("false")) {
                throw new IOException("git rev-parse --is-shallow-repository answered " + s);
            }
            return s.equals("true");
        }

        /** Registration paths introduced anywhere in HEAD's ancestry, including files later deleted. */
        List<String> registrationAdditions(Path dir) throws IOException {
            return registrationPaths(dir, run("log", "--full-history", "--no-renames", "--diff-filter=A",
                                              "--format=", "--name-only", "-z", "HEAD", "--", dir.toString()));
        }

        List<String> stagedRegistrationDeletions(Path dir) throws IOException {
            return registrationPaths(dir, run("diff", "--cached", "--no-renames", "--diff-filter=D",
                                              "--name-only", "-z", "HEAD", "--", dir.toString()));
        }

        private List<String> registrationPaths(Path dir, String output) {
            return Stream.of(output.split("\0")).filter(path -> !path.isEmpty()).map(Path::of)
                         .filter(path -> dir.equals(path.getParent()) && isRegistrationFile(path))
                         .map(Path::toString).distinct().sorted().toList();
        }

        /** The commits that changed {@code path}, oldest first, parents before children. */
        List<String> versions(String path) throws IOException {
            String s = run("--literal-pathspecs", "log", "--full-history", "--topo-order", "--reverse", "--format=%H", "HEAD", "--", path).strip();
            return s.isEmpty() ? List.of() : List.of(s.split("\n"));
        }

        String show(String commit, String path) throws IOException {
            return run("show", commit + ":" + path);
        }

        /** Every commit, merges included, that added a file under any of {@code paths}, oldest first. */
        List<String> adds(List<String> paths) throws IOException {
            var args = new ArrayList<String>(List.of("--literal-pathspecs", "log", "--topo-order", "--reverse", "--full-history",
                                                    "-m", "--no-renames", "--diff-filter=A", "--format=%H", "HEAD", "--"));
            args.addAll(paths);
            String s = run(args.toArray(String[]::new)).strip();
            return s.isEmpty() ? List.of() : Stream.of(s.split("\n")).distinct().toList();
        }

        /** Whether the working-tree copy of {@code path} equals its committed one, the index included. */
        boolean sameAsHead(String path) throws IOException {
            var r = exec("--literal-pathspecs", "diff", "--quiet", "HEAD", "--", path);
            if (r.code() > 1) {
                throw new IOException("git diff --quiet HEAD -- " + path + " failed (" + r.code() + "): " + r.err());
            }
            return r.code() == 0;
        }

        /** Whether {@code path} is a file in the index, matched literally. */
        boolean tracked(String path) throws IOException {
            return run("--literal-pathspecs", "ls-files", "--", path).lines().anyMatch(path::equals);
        }

        boolean isCommit(String c) throws IOException {
            return c.matches("[0-9a-f]{7,40}") && exec("cat-file", "-e", c + "^{commit}").code() == 0;
        }

        boolean isAncestor(String a, String b) throws IOException {
            var r = exec("merge-base", "--is-ancestor", a, b);
            if (r.code() > 1) {
                throw new IOException("git merge-base --is-ancestor " + a + " " + b + " failed: " + r.err());
            }
            return r.code() == 0;
        }
    }
}
