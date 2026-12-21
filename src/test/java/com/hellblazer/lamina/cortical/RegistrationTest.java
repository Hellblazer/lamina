// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-106 Phase 1 Step 1 (lamina-4z4.1): every registration under {@code docs/ledger/registrations/} keeps the rules of
 * {@link Registrations}, and each rule is shown to fail on a registration that breaks it, in a scratch git repository built by the test.
 */
class RegistrationTest {

    static final Path DIR = Path.of("docs/ledger/registrations");
    static final String SEED1 = "00112233445566778899aabbccddeeff", SEED2 = "ffeeddccbbaa99887766554433221100";

    @Test
    void everyRegistrationKeepsTheRules() throws IOException {
        Path root = Path.of("").toAbsolutePath();
        var problems = Registrations.checkDirectory(root, DIR);
        assertTrue(problems.isEmpty(), String.join("\n", problems));
    }

    @Test
    void crossFileCapCountsVoidRoundsAcrossCandidateAliases(@TempDir Path dir) throws IOException {
        var r = Repo.init(dir);
        String code = r.write("src/code.txt", "code\n").commit();
        String first = s1(code, 2, "1000-1015", "");
        String retry = first.replace("claim: c1", "claim: renamed").replace("recognizes more than half", "recognition exceeds 50%");
        String other = first.replace("result-1", "result-2").replace("more than half", "more than three quarters")
                            .replace("p <= 0.5", "p <= 0.75");
        String hashes1 = Registrations.sha256(SEED1), hashes2 = Registrations.sha256(SEED2);
        var drafts = new LinkedHashMap<String, String>();
        drafts.put(REG, first + s2("c1 approved", hashes1, hashes2));
        drafts.put(DIR.resolve("retry.md").toString(), retry + s2("renamed approved", hashes1, hashes2));
        drafts.put(DIR.resolve("other.md").toString(), other + s2("c1 approved", hashes1, hashes2));
        String third = DIR.resolve("third.md").toString();
        drafts.put(third, retry + s2("renamed approved", hashes1, hashes2));
        for (var draft : drafts.entrySet()) {
            r.write(draft.getKey(), draft.getValue());
        }
        r.commit();
        String scorer = r.write("src/scorer.txt", "scorer\n").commit();
        String voidRound = "## Round 1\noutcome: void: seed lost\nearlier-rounds: none\n";
        for (var draft : drafts.entrySet()) {
            String rounds = draft.getKey().equals(third) ? "" : voidRound;
            r.write(draft.getKey(), draft.getValue() + s3(scorer) + rounds);
        }
        r.write(DIR.resolve("TEMPLATE.md").toString(), first + voidRound);
        assertEquals(List.of(), Registrations.checkDirectory(dir, DIR));

        r.write(third, drafts.get(third) + s3(scorer) + voidRound);
        var problems = Registrations.checkDirectory(dir, DIR);
        assertEquals(List.of("claim result-1: 3 round sections across registrations, more than K = 2 ([r1, retry, third])"),
                     problems);
    }

    @Test
    void expandingKInARetryDoesNotStartANewBudget(@TempDir Path dir) throws IOException {
        var r = Repo.init(dir);
        String draft = s1("abc1234", 1, "1000-1015", "");
        String voidRound = "## Round 1\noutcome: void: range exhausted\nearlier-rounds: none\n";
        r.write(REG, draft).write("docs/ledger/registrations/retry.md", draft.replace("k: 1", "k: 2") + voidRound);
        assertEquals(List.of(), Registrations.checkClaimRegistrations(dir.resolve(DIR)), "an unused registration spent no rounds");

        r.write(REG, draft + voidRound);
        var problems = Registrations.checkClaimRegistrations(dir.resolve(DIR));
        assertTrue(problems.stream().anyMatch(p -> p.contains("claim result-1: different K values")), problems.toString());
        assertTrue(problems.stream().anyMatch(p -> p.contains("more than K = 1")), problems.toString());
    }

    @Test
    void aSpentRoundFixesAlphaAndQEvenWithTheSameK(@TempDir Path dir) throws IOException {
        var repo = Repo.init(dir);
        String original = s1("abc1234", 2, "1000-1015", "").replace("q: -", "q: 0.1");
        String retry = DIR.resolve("retry.md").toString();
        String spent = "## Round 1\noutcome: void: seed lost\nearlier-rounds: none\n";
        repo.write(REG, original + spent);

        repo.write(retry, original.replace("alpha: 0.05", "alpha: 0.10").replace("q: 0.1", "q: 0.2"));
        assertEquals(List.of(), Registrations.checkClaimRegistrations(dir.resolve(DIR)), "an unused draft spends no budget");
        repo.write(retry, Files.readString(dir.resolve(retry)) + spent);
        var problems = Registrations.checkClaimRegistrations(dir.resolve(DIR));
        assertTrue(problems.stream().anyMatch(p -> p.contains("claim result-1: different alpha values")), problems.toString());
        assertTrue(problems.stream().anyMatch(p -> p.contains("claim result-1: different q values")), problems.toString());

        repo.write(retry, original.replace("q: 0.1", "q: -") + spent);
        problems = Registrations.checkClaimRegistrations(dir.resolve(DIR));
        assertTrue(problems.stream().anyMatch(p -> p.contains("claim result-1: different q values")), problems.toString());

        repo.write(retry, original.replace("alpha: 0.05", "alpha: .050").replace("q: 0.1", "q: 1e-1") + spent);
        assertEquals(List.of(), Registrations.checkClaimRegistrations(dir.resolve(DIR)));
    }

    @Test
    void retriesCannotSplitOrReplaceMembersOfASpentByFamily(@TempDir Path dir) throws IOException {
        var repo = Repo.init(dir);
        String first = s1("abc1234", 2, "1000-1015", "").replace("q: -", "q: 0.1");
        String c1 = "claim: c1 | count | recognizes more than half | null p <= 0.5 | result-1\n";
        String c2 = "claim: c2 | count | a second candidate | null p <= 0.5 | result-2\n";
        String joint = first.replace(c1, c1 + c2);
        String spent = "## Round 1\noutcome: void: range exhausted\nearlier-rounds: none\n";
        String retry = DIR.resolve("retry.md").toString(), otherRetry = DIR.resolve("retry-other.md").toString();
        repo.write(REG, joint + spent).write(retry, first + spent).write(otherRetry, first.replace(c1, c2) + spent);
        var problems = Registrations.checkClaimRegistrations(dir.resolve(DIR));
        assertTrue(problems.stream().anyMatch(p -> p.contains("claim result-1: different BY families")), problems.toString());
        assertTrue(problems.stream().anyMatch(p -> p.contains("claim result-2: different BY families")), problems.toString());

        repo.write(otherRetry, joint);
        repo.write(retry, joint.replace("result-2", "result-3").replace("a second candidate", "a third candidate") + spent);
        problems = Registrations.checkClaimRegistrations(dir.resolve(DIR));
        assertTrue(problems.stream().anyMatch(p -> p.contains("claim result-1: different BY families")), problems.toString());

        repo.write(retry, joint.replace(c1 + c2, c2.replace("c2 |", "new2 |") + c1.replace("c1 |", "new1 |")) + spent);
        assertEquals(List.of(), Registrations.checkClaimRegistrations(dir.resolve(DIR)));
    }

    @Test
    void qIsADecisionLevelOrTheNoByMarker(@TempDir Path dir) throws IOException {
        var repo = Repo.init(dir);
        String draft = s1("abc1234", 2, "1000-1015", "");
        repo.write(REG, draft.replace("q: -", "q: 0.1"));
        assertEquals(List.of(), repo.text());
        for (String q : List.of("0", "1", "NaN", "disabled", "1e-400", "0.99999999999999999999")) {
            repo.write(REG, draft.replace("q: -", "q: " + q));
            var problems = repo.text();
            assertTrue(problems.stream().anyMatch(p -> p.contains(": q ")), problems.toString());
        }
    }

    @Test
    void newClaimLinesRequireUniqueValidLedgerIds(@TempDir Path dir) throws IOException {
        var r = Repo.init(dir);
        String draft = s1("abc1234", 2, "1000-1015", "");
        r.write(REG, draft.replace(" | result-1", ""));
        assertTrue(r.text().stream().anyMatch(p -> p.contains("<ledger row id>")));
        r.write(REG, draft.replace("result-1", "Result 1"));
        assertTrue(r.text().stream().anyMatch(p -> p.contains("<ledger row id>")));
        r.write(REG, draft.replace("configurations:", "claim: c2 | count | a second candidate | null p <= 0.5 | result-1\nconfigurations:"));
        assertTrue(r.text().stream().anyMatch(p -> p.contains("ledger row id result-1 is used twice")));
    }

    @Test
    void theLegacyCandidateSharesItsLedgerIdWithARetry(@TempDir Path dir) throws IOException {
        var r = Repo.init(dir);
        String legacyId = "r093-05-w2a-det";
        String legacy = Files.readString(DIR.resolve(legacyId + ".md"));
        var source = Registrations.parse(legacyId, legacy);
        r.write(DIR.resolve(legacyId + ".md").toString(), legacy);
        int retryRounds = source.k() - source.rounds() + 1;
        String retry = s1("abc1234", source.k(), "1000-1015", "").replace("result-1", "r093-05");
        r.write(REG, retry + IntStream.rangeClosed(1, retryRounds).mapToObj(RegistrationTest::round).collect(Collectors.joining()));
        var problems = Registrations.checkClaimRegistrations(dir.resolve(DIR));
        assertTrue(problems.stream().anyMatch(p -> p.contains("claim r093-05: " + (source.k() + 1)
                  + " round sections across registrations, more than K = " + source.k())), problems.toString());
    }

    @Test
    void identicalClaimsCannotChangeRegistrationKeys(@TempDir Path dir) throws IOException {
        var r = Repo.init(dir);
        String code = r.write("src/code.txt", "code\n").commit();
        String original = s1(code, 1, "1000-1015", "");
        r.write(REG, original).write(DIR.resolve("retry.md").toString(),
                                    original.replace("claim: c1", "claim: renamed").replace("result-1", "result-2")).commit();
        var problems = Registrations.checkDirectory(dir, DIR);
        assertEquals(1, problems.size(), problems.toString());
        assertTrue(problems.getFirst().contains("same claim in r1 and retry uses different ledger row ids: result-1 and result-2"));
    }

    @Test
    void historicalRegistrationsSurviveMissingStagedAndCommittedDeletions(@TempDir Path dir) throws IOException {
        var r = Repo.init(dir);
        String code = r.write("src/code.txt", "code\n").commit();
        String draft = s1(code, 1, "1000-1015", "");
        r.write(REG, draft).commit();
        assertEquals(List.of(), Registrations.checkDirectory(dir, DIR));

        Files.delete(dir.resolve(REG));
        assertTrue(Registrations.checkDirectory(dir, DIR).stream().anyMatch(p -> p.contains("historical registration is missing")));
        r.git().run("rm", "--cached", "--", REG);
        r.write(REG, draft);
        assertTrue(Registrations.checkDirectory(dir, DIR).stream().anyMatch(p -> p.contains("registration deletion is staged")));
        Files.delete(dir.resolve(REG));
        r.commit();
        assertTrue(Registrations.checkDirectory(dir, DIR).stream().anyMatch(p -> p.contains("historical registration is missing")));
    }

    @Test
    void theItemSetUniverseIsTheSumOfC2To5() {
        assertEquals(BigInteger.valueOf(56), Registrations.itemSetUniverse(6));
        assertEquals(BigInteger.valueOf(112), Registrations.itemSetUniverse(7));
        assertEquals(BigInteger.valueOf(210), Registrations.itemSetUniverse(8));
        assertEquals(BigInteger.valueOf(372), Registrations.itemSetUniverse(9));
    }

    @Test
    void aBareCarriageReturnCannotHideALateScorer(@TempDir Path dir) throws IOException {
        var r = Repo.init(dir);
        String code = r.write("src/code.txt", "code\n").commit();
        String t = s1(code, 1, "1000-1015", "") + s2("c1 approved", Registrations.sha256(SEED1));
        r.write(REG, t).commit();
        String scorer = r.write("src/scorer.txt", "scorer\n").commit();
        t += Registrations.S3 + "\n";
        r.write(REG, t).commit();
        r.write("results/data.tsv", "x\n").commit();
        t += "<!-- closed -->\r<!--\nscorer-commit: " + scorer + "\n<!-- closed -->\n" + round(1);
        r.write(REG, t).commit();
        assertEquals(scorer, Registrations.parse("r1", t).one(Registrations.S3, "scorer-commit"));
        assertTrue(r.check().stream().anyMatch(p -> p.contains(Registrations.S3) && p.contains("does not strictly precede")));
    }

    @Test
    void aCommentIntroducingTheRoundDoesNotRewriteTheScorer(@TempDir Path dir) throws IOException {
        var r = Repo.init(dir);
        String code = r.write("src/code.txt", "code\n").commit();
        String t = s1(code, 1, "1000-1015", "") + s2("c1 approved", Registrations.sha256(SEED1));
        r.write(REG, t).commit();
        String scorer = r.write("src/scorer.txt", "scorer\n").commit();
        t += s3(scorer).replace(scorer, scorer + "  ");
        r.write(REG, t).commit();
        r.write("results/data.tsv", "x\n").commit();
        String suffix = "<!-- note about\n## Round 1\n-->\n" + round(1);
        r.write(REG, t + suffix).write("docs/ledger/confirmations/r1/round-1.md",
                  record(1, SEED1, "auditor", code, scorer, firstDraws(SEED1, 2)))
                .write("docs/ledger/confirmations/r1/round-1-lab-remote.log", "ok\n").commit();
        assertEquals(List.of(), r.check());
        r.write(REG, t + "A new scoring condition.\n" + suffix);
        assertTrue(r.says("in its final text is not committed"));
    }

    @Test
    void resultDirectoriesUseCanonicalComponents(@TempDir Path dir) throws IOException {
        var repo = Repo.init(dir);
        String t = s1("a".repeat(40), 1, "1000-1015", "");
        for (String path : List.of("x/../results", "./results", "results/./other", "docs/ledgerx")) {
            var errors = repo.write(REG, t.replace("results-paths: results", "results-paths: " + path)).text();
            assertEquals(!path.equals("docs/ledgerx"), errors.stream().anyMatch(p -> p.contains("results path \"")), path);
        }
    }

    @Test
    void theUniverseCanExceedLongBeforeSubtractingExploredSets() {
        assertEquals(new BigInteger("83329166875000416645000"), Registrations.itemSetUniverse(100_000));
    }

    @Test
    void theSelectionOrderIsAPermutationFixedByTheSeed() {
        var a = Registrations.selectionOrder(SEED1, 1000, 1015);
        assertEquals(a, Registrations.selectionOrder(SEED1, 1000, 1015));
        assertEquals(16, a.stream().distinct().count());
        assertTrue(a.stream().allMatch(x -> x >= 1000 && x <= 1015));
        assertTrue(!a.equals(Registrations.selectionOrder(SEED2, 1000, 1015)), "seeds beginning with f parse as unsigned and give another order");
    }

    @Test
    void anOversizedOrInvertedRangeIsRejectedWithoutBuildingItsOrder(@TempDir Path dir) throws IOException {
        for (String positions : List.of("0-9223372036854775807", "0-2147483648", "0-1000000", "1015-1000", "0-9223372036854775808")) {
            var r = good(dir.resolve(positions)).repo();
            r.write(REG, r.body().replace("positions=1000-1015", "positions=" + positions));
            var problems = r.text();
            assertTrue(problems.stream().anyMatch(p -> p.contains("reserved range") || p.contains("reserved-range")), problems.toString());
        }
        assertThrows(IllegalArgumentException.class, () -> Registrations.selectionOrder(SEED1, 0, Long.MAX_VALUE));
        assertThrows(IllegalArgumentException.class, () -> Registrations.selectionOrder(SEED1, 1015, 1000));
        assertEquals(List.of(Long.MAX_VALUE), Registrations.selectionOrder(SEED1, Long.MAX_VALUE, Long.MAX_VALUE));
    }

    // ------------------------------------------------------------------ a scratch repository

    static String s1(String code, int k, String positions, String listStudy) {
        return "# Registration r1\n\n" + Registrations.S1 + "\nstudy: demo\nsession: producer\ncode-commit: " + code + "\nresults-paths: results\n"
                + "claim: c1 | count | recognizes more than half | null p <= 0.5 | result-1\nconfigurations: one\nalpha: 0.05\nq: -\nk: " + k
                + "\ndraws-per-round: 2\npower: 0.8 at p = 0.75, exact binomial\nreserved-range: generator=G derivation=D positions=" + positions + "\n" + listStudy + "\n";
    }

    static String s2(String approval, String... hashes) {
        var b = new StringBuilder(Registrations.S2 + "\nsession: auditor\napproval: " + approval + "\n");
        for (int i = 0; i < hashes.length; i++) {
            b.append("round-").append(i + 1).append("-hash: ").append(hashes[i]).append('\n');
        }
        return b.append('\n').toString();
    }

    static String s3(String scorer) {
        return Registrations.S3 + "\nscorer-commit: " + scorer + "\n\n";
    }

    static String round(int i) {
        return "## Round " + i + "\nrun-record: docs/ledger/confirmations/r1/round-" + i + ".md\noutcome: c1 pass\nearlier-rounds: none\n\n";
    }

    static String firstDraws(String seed, int n) {
        return Registrations.selectionOrder(seed, 1000, 1015).stream().limit(n).map(String::valueOf).collect(Collectors.joining(", "));
    }

    static String record(int i, String seed, String session, String code, String scorer, String draws) {
        return "round: " + i + "\nsession: " + session + "\ncode-commit: " + code + "\nscorer-commit: " + scorer + "\nseed: " + seed + "\ndraws: " + draws
                + "\nitem-sets: -\noutcome: c1 pass, 16 of 20, p = 0.006\nlog: docs/ledger/confirmations/r1/round-" + i + "-lab-remote.log\n";
    }

    record Repo(Path root, Registrations.Git git) {
        static Repo init(Path dir) throws IOException {
            Files.createDirectories(dir);
            var r = new Repo(dir, new Registrations.Git(dir));
            r.git.run("init", "-q", "-b", "main");
            r.git.run("config", "user.email", "t@example.com");
            r.git.run("config", "user.name", "t");
            Files.createDirectories(dir.resolve(DIR));
            return r;
        }

        Repo write(String path, String text) throws IOException {
            Files.createDirectories(root.resolve(path).getParent());
            Files.writeString(root.resolve(path), text);
            return this;
        }

        String commit() throws IOException {
            git.run("add", "-A");
            git.run("-c", "commit.gpgsign=false", "-c", "core.hooksPath=/dev/null", "commit", "-q", "-m", "step");
            return git.run("rev-parse", "HEAD").strip();
        }

        String body() throws IOException {
            return Files.readString(root.resolve(REG));
        }

        List<String> check() throws IOException {
            return Registrations.check(root, root.resolve(REG), git);
        }

        boolean says(String fragment) throws IOException {
            return check().stream().anyMatch(p -> p.contains(fragment));
        }

        /** The rules without the git history ones, for a file that is not committed. */
        List<String> text() throws IOException {
            return Registrations.check(root, root.resolve(REG), null);
        }
    }

    static final String REG = "docs/ledger/registrations/r1.md";

    /** The code, section 1, section 2, the scorer, section 3, a result, then round 1 with its run record and log: each its own commit. */
    record Good(Repo repo, String code, String scorer) {}

    static Good good(Path dir, int k, String... hashes) throws IOException {
        var r = Repo.init(dir);
        String code = r.write("src/code.txt", "code\n").commit();
        String t = s1(code, k, "1000-1015", "");
        r.write(REG, t).commit();
        t += s2("c1 approved", hashes);
        r.write(REG, t).commit();
        String scorer = r.write("src/scorer.txt", "scorer\n").commit();
        t += s3(scorer);
        r.write(REG, t).commit();
        r.write("results/data.tsv", "x\n").commit();
        t += round(1);
        r.write(REG, t).write("docs/ledger/confirmations/r1/round-1.md", record(1, SEED1, "auditor", code, scorer, firstDraws(SEED1, 2)))
                .write("docs/ledger/confirmations/r1/round-1-lab-remote.log", "ok\n").commit();
        return new Good(r, code, scorer);
    }

    static Good good(Path dir) throws IOException {
        return good(dir, 2, Registrations.sha256(SEED1), Registrations.sha256(SEED2));
    }

    @Test
    void aRegistrationThatKeepsEveryRulePasses(@TempDir Path dir) throws IOException {
        assertEquals(List.of(), good(dir).repo().check());
    }

    @Test
    void committedCommentsArePartOfTheSectionsButDoNotDefineFieldsOrHeadings(@TempDir Path dir) throws IOException {
        var r = Repo.init(dir);
        String code = r.write("src/code.txt", "code\n").commit();
        String comment = "<!-- notes\nsession: ignored\n## ignored heading\n-->\n";
        String t = s1(code, 1, "1000-1007", "").replace("study: demo\n", "study: demo\n" + comment);
        r.write(REG, t).commit();
        t += s2("c1 approved", Registrations.sha256(SEED1)).replace("session: auditor\n", "session: auditor\n" + comment);
        r.write(REG, t).commit();
        String scorer = r.write("src/scorer.txt", "scorer\n").commit();
        r.write(REG, t + s3(scorer).replace(Registrations.S3 + "\n", Registrations.S3 + "\n" + comment)).commit();
        r.write("results/data.tsv", "x\n").commit();
        var parsed = Registrations.parse("r1", r.body());
        for (String section : List.of(Registrations.S1, Registrations.S2, Registrations.S3)) {
            assertTrue(parsed.texts().get(section).contains(comment), section);
        }
        assertEquals(List.of(), r.check());
    }

    @Test
    void sectionTextInsideACommentCannotProveItPredatesResults(@TempDir Path dir) throws IOException {
        var r = Repo.init(dir);
        String code = r.write("src/code.txt", "code\n").commit();
        String t = s1(code, 1, "1000-1007", "") + s2("c1 approved", Registrations.sha256(SEED1));
        r.write(REG, t).commit();
        String scorer = r.write("src/scorer.txt", "scorer\n").commit();
        t += "<!--\n" + s3(scorer) + "-->\n";
        r.write(REG, t).commit();
        r.write("results/data.tsv", "x\n").commit();
        r.write(REG, t + s3(scorer)).commit();
        assertTrue(r.says("\"## Section 3: scorer\" in its final text was committed in"), r.check().toString());
    }

    @Test
    void aSquashedResultWithTheSectionsInItsAncestryPasses(@TempDir Path dir) throws IOException {
        var r = Repo.init(dir);
        String code = r.write("src/code.txt", "code\n").commit();
        String t = s1(code, 1, "1000-1007", "") + s2("c1 approved", Registrations.sha256(SEED1));
        r.write(REG, t).commit();
        String scorer = r.write("src/scorer.txt", "scorer\n").commit();
        r.write(REG, t + s3(scorer)).commit();
        r.git().run("checkout", "-q", "-b", "study-results");
        r.write("results/data.tsv", "x\n").commit();
        r.write("results/data.tsv", "x\ny\n").commit();
        r.git().run("checkout", "-q", "main");
        r.git().run("merge", "-q", "--squash", "study-results");
        r.commit();
        assertEquals(List.of(), r.check());
    }

    @Test
    void theResultCanFollowEitherCopyOfSectionThree(@TempDir Path dir) throws IOException {
        var r = Repo.init(dir);
        String code = r.write("src/code.txt", "code\n").commit();
        String approved = s1(code, 1, "1000-1007", "") + s2("c1 approved", Registrations.sha256(SEED1));
        r.write(REG, approved).commit();
        String scorer = r.write("src/scorer.txt", "scorer\n").commit();
        String registered = approved + s3(scorer);
        r.write(REG, registered).write("main-note.txt", "main\n").commit();
        r.write("results/main.tsv", "main\n").commit();

        r.git().run("checkout", "-q", "-b", "side", scorer);
        r.write(REG, registered).commit();
        r.write("results/data.tsv", "x\n").commit();
        r.git().run("checkout", "-q", "main");
        r.git().run("-c", "commit.gpgsign=false", "-c", "core.hooksPath=/dev/null", "merge", "-q", "--no-edit", "side");
        assertEquals(List.of(), r.check());
    }

    @Test
    void identicalResultsOnBothBranchesStillExposeThePreScorerAddition(@TempDir Path dir) throws IOException {
        var r = Repo.init(dir);
        String code = r.write("src/code.txt", "code\n").commit();
        String approved = s1(code, 1, "1000-1015", "") + s2("c1 approved", Registrations.sha256(SEED1));
        String approval = r.write(REG, approved).commit();
        String scorer = r.write("src/scorer.txt", "scorer\n").commit();
        String finalText = approved + s3(scorer);
        r.write(REG, finalText).commit();
        r.write("results/data.tsv", "identical\n").commit();

        r.git().run("checkout", "-q", "-b", "early", approval);
        String early = r.write("results/data.tsv", "identical\n").commit();
        r.git().run("checkout", "-q", "main");
        r.git().run("-c", "commit.gpgsign=false", "-c", "core.hooksPath=/dev/null", "merge", "-q", "--no-edit", "early");
        r.write(REG, finalText + round(1)).write("docs/ledger/confirmations/r1/round-1.md",
                record(1, SEED1, "auditor", code, scorer, firstDraws(SEED1, 2)))
                .write("docs/ledger/confirmations/r1/round-1-lab-remote.log", "ok\n").commit();

        var problems = r.check();
        assertTrue(problems.stream().anyMatch(s -> s.contains(Registrations.S3) && s.contains("does not strictly precede " + early)),
                   problems.toString());
    }

    @Test
    void aSquashThatCombinesSectionThreeAndTheResultFails(@TempDir Path dir) throws IOException {
        var r = Repo.init(dir);
        String code = r.write("src/code.txt", "code\n").commit();
        String t = s1(code, 1, "1000-1007", "") + s2("c1 approved", Registrations.sha256(SEED1));
        r.write(REG, t).commit();
        String scorer = r.write("src/scorer.txt", "scorer\n").commit();
        r.git().run("checkout", "-q", "-b", "study-results");
        r.write(REG, t + s3(scorer)).commit();
        r.write("results/data.tsv", "x\n").commit();
        r.git().run("checkout", "-q", "main");
        r.git().run("merge", "-q", "--squash", "study-results");
        r.commit();
        assertTrue(r.says("does not strictly precede"), r.check().toString());
    }

    @Test
    void aResultDirectoryIsMatchedLiterally(@TempDir Path dir) throws IOException {
        var r = Repo.init(dir);
        String code = r.write("src/code.txt", "code\n").write("reports-a/older.tsv", "old\n")
                .write("reports-[a]", "an older file, outside the result directory\n").commit();
        Files.delete(dir.resolve("reports-[a]"));
        String t = s1(code, 1, "1000-1015", "").replace("results-paths: results", "results-paths: reports-[a]")
                + s2("c1 approved", Registrations.sha256(SEED1));
        r.write(REG, t).commit();
        String scorer = r.write("src/scorer.txt", "scorer\n").commit();
        r.write(REG, t + s3(scorer)).commit();
        r.write("reports-[a]/data.tsv", "x\n").commit();
        r.write(REG, r.body() + round(1)).write("docs/ledger/confirmations/r1/round-1.md", record(1, SEED1, "auditor", code, scorer, firstDraws(SEED1, 2)))
                .write("docs/ledger/confirmations/r1/round-1-lab-remote.log", "ok\n").commit();
        assertEquals(List.of(), r.check());
    }

    @Test
    void aWildcardInAResultDirectoryDoesNotMatchOtherDirectories(@TempDir Path dir) throws IOException {
        assertMissingLiteralDirectory(dir, "res*");
    }

    @Test
    void pathspecMagicIsPartOfTheLiteralDirectoryName(@TempDir Path dir) throws IOException {
        assertMissingLiteralDirectory(dir, ":(icase)RESULTS");
    }

    private static void assertMissingLiteralDirectory(Path dir, String directory) throws IOException {
        var r = Repo.init(dir);
        String code = r.write("src/code.txt", "code\n").commit();
        String t = s1(code, 1, "1000-1015", "").replace("results-paths: results", "results-paths: " + directory)
                + s2("c1 approved", Registrations.sha256(SEED1));
        r.write(REG, t).commit();
        String scorer = r.write("src/scorer.txt", "scorer\n").commit();
        r.write(REG, t + s3(scorer)).commit();
        r.write("results/data.tsv", "x\n").commit();
        r.write(REG, r.body() + round(1)).write("docs/ledger/confirmations/r1/round-1.md", record(1, SEED1, "auditor", code, scorer, firstDraws(SEED1, 2)))
                .write("docs/ledger/confirmations/r1/round-1-lab-remote.log", "ok\n").commit();
        assertEquals(List.of("r1: a round has run but no file is committed under the results paths " + directory), r.check());
    }

    @Test
    void aResultsDirectoryThatAlreadyContainedFilesFailsClosed(@TempDir Path dir) throws IOException {
        var r = Repo.init(dir);
        String code = r.write("src/code.txt", "code\n").write("results/older.tsv", "old\n").commit();
        String t = s1(code, 1, "1000-1007", "") + s2("c1 approved", Registrations.sha256(SEED1));
        r.write(REG, t).commit();
        String scorer = r.write("src/scorer.txt", "scorer\n").commit();
        r.write(REG, t + s3(scorer)).commit();
        assertTrue(r.says("does not strictly precede"), r.check().toString());
    }

    @Test
    void aGitErrorFailsLoudlyInsteadOfSkippingTheBeforeCheck(@TempDir Path dir) throws IOException {
        Files.createDirectories(dir.resolve(DIR));
        Files.writeString(dir.resolve(REG), s1("abc1234", 1, "1000-1007", ""));
        assertThrows(IOException.class, () -> Registrations.check(dir, dir.resolve(REG), new Registrations.Git(dir)));
    }

    @Test
    void aGitLogFailureAfterTheShallowCheckPropagates(@TempDir Path dir) throws IOException {
        var r = Repo.init(dir);
        r.write(REG, s1("abc1234", 1, "1000-1007", ""));
        assertEquals(List.of(), r.text());
        assertFalse(r.git().shallow());
        var failure = assertThrows(IOException.class, r::check);
        assertTrue(failure.getMessage().contains(" log ") && failure.getMessage().contains(" failed ("), failure::getMessage);
    }

    @Test
    void aSectionAddedInTheSameCommitAsTheFirstResultIsNotBefore(@TempDir Path dir) throws IOException {
        var r = Repo.init(dir);
        String code = r.write("src/code.txt", "code\n").commit();
        String t = s1(code, 1, "1000-1007", "") + s2("c1 approved", Registrations.sha256(SEED1));
        r.write(REG, t).commit();
        String scorer = r.write("src/scorer.txt", "s\n").commit();
        r.write(REG, t + s3(scorer)).write("results/data.tsv", "x\n").commit();
        assertTrue(r.says("does not strictly precede"), r.check().toString());
    }

    @Test
    void aResultBeforeSectionThreeIsCommittedFails(@TempDir Path dir) throws IOException {
        var r = Repo.init(dir);
        String code = r.write("src/code.txt", "code\n").commit();
        r.write(REG, s1(code, 1, "1000-1007", "")).commit();
        r.write("results/data.tsv", "x\n").commit();
        assertTrue(r.says("is missing, but files under the results paths are committed"), r.check().toString());
    }

    @Test
    void aScorerLineAppendedAfterTheResultsDatesSectionThreeAfterThem(@TempDir Path dir) throws IOException {
        var r = Repo.init(dir);
        String code = r.write("src/code.txt", "code\n").commit();
        String t = s1(code, 1, "1000-1007", "") + s2("c1 approved", Registrations.sha256(SEED1)) + Registrations.S3 + "\n";
        r.write(REG, t).commit();
        r.write("results/data.tsv", "x\n").commit();
        String scorer = r.write("src/scorer.txt", "s\n").commit();
        r.write(REG, t + "scorer-commit: " + scorer + "\n").commit();
        assertTrue(r.says("\"## Section 3: scorer\" in its final text was committed in"), r.check().toString());
    }

    @Test
    void aResultAddedOnASideBranchCutBeforeTheRegistrationFails(@TempDir Path dir) throws IOException {
        var g = good(dir);
        var r = g.repo();
        String base = g.code();
        r.git().run("checkout", "-q", "-b", "side", base);
        r.write("results/early.tsv", "early\n").commit();
        r.git().run("checkout", "-q", "main");
        r.git().run("-c", "commit.gpgsign=false", "-c", "core.hooksPath=/dev/null", "merge", "-q", "--no-edit", "side");
        assertTrue(r.says("does not strictly precede"), r.check().toString());
    }

    @Test
    void aScorerCommitMadeBeforeTheApprovalFails(@TempDir Path dir) throws IOException {
        var r = Repo.init(dir);
        String code = r.write("src/code.txt", "code\n").commit();
        String scorer = r.write("src/scorer.txt", "s\n").commit();
        String t = s1(code, 1, "1000-1007", "");
        r.write(REG, t).commit();
        t += s2("c1 approved", Registrations.sha256(SEED1));
        r.write(REG, t).commit();
        r.write(REG, t + s3(scorer)).commit();
        assertTrue(r.says("was not written after the approval"), r.check().toString());
    }

    @Test
    void anAbbreviatedScorerCommitCannotBeTheApprovalCommit(@TempDir Path dir) throws IOException {
        var r = Repo.init(dir);
        String code = r.write("src/code.txt", "code\n").commit();
        String t = s1(code, 1, "1000-1007", "");
        r.write(REG, t).commit();
        t += s2("c1 approved", Registrations.sha256(SEED1));
        String approval = r.write(REG, t).commit();
        String abbreviated = approval.substring(0, 7);
        r.write(REG, t + s3(abbreviated)).commit();
        assertEquals(List.of("r1: the scorer commit " + abbreviated + " does not descend from section 2's commit "
                + approval + ": it was not written after the approval"), r.check());
    }

    @Test
    void anUnknownCommitPinFails(@TempDir Path dir) throws IOException {
        var r = Repo.init(dir);
        r.write("src/code.txt", "code\n").commit();
        r.write(REG, s1("deadbeef", 1, "1000-1007", "")).commit();
        assertTrue(r.says("code-commit deadbeef is not a commit"), r.check().toString());
    }

    @Test
    void anEditedEarlierSectionBreaksAppendOnly(@TempDir Path dir) throws IOException {
        var r = Repo.init(dir);
        String code = r.write("src/code.txt", "code\n").commit();
        String approved = s1(code, 1, "1000-1007", "") + s2("c1 approved", Registrations.sha256(SEED1));
        r.write(REG, approved).commit();
        String scorer = r.write("src/scorer.txt", "scorer\n").commit();
        String registered = approved + s3(scorer);
        String complete = r.write(REG, registered).commit();
        String truncated = r.write(REG, approved).commit();
        r.write(REG, registered).commit();
        r.write("results/data.tsv", "x\n").commit();
        assertEquals(List.of("r1: commit " + truncated + " does not begin with the previous version at " + complete
                + ": the file is append-only"), r.check());
        r.write(REG, registered.replace("alpha: 0.05", "alpha: 0.20"));
        assertTrue(r.says("the working tree does not begin with the committed version"), r.check().toString());
    }

    @Test
    void aRoundWithNoResultFileFails(@TempDir Path dir) throws IOException {
        var r = Repo.init(dir);
        String code = r.write("src/code.txt", "code\n").commit();
        String t = s1(code, 2, "1000-1015", "") + s2("c1 approved", Registrations.sha256(SEED1), Registrations.sha256(SEED2));
        r.write(REG, t).commit();
        String scorer = r.write("src/scorer.txt", "s\n").commit();
        t += s3(scorer) + round(1);
        r.write(REG, t).write("docs/ledger/confirmations/r1/round-1.md", record(1, SEED1, "auditor", code, scorer, firstDraws(SEED1, 2)))
                .write("docs/ledger/confirmations/r1/round-1-lab-remote.log", "ok\n").commit();
        assertTrue(r.says("no file is committed under the results paths"), r.check().toString());
    }

    @Test
    void aBlankOrMalformedFieldIsReported(@TempDir Path dir) throws IOException {
        var r = Repo.init(dir);
        r.write(REG, s1("abc1234", 1, "1000-1007", "").replace("results-paths: results", "results-paths: ").replace("k: 1", "K: 1"));
        var p = r.text();
        assertTrue(p.stream().anyMatch(s -> s.contains("malformed field")), p.toString());
        assertTrue(p.stream().anyMatch(s -> s.contains("section 1 has no results-paths")), p.toString());
        assertTrue(p.stream().anyMatch(s -> s.contains("section 1 has no k")), p.toString());
    }

    @Test
    void aMisnamedSectionAndARepeatedKeyAreReported(@TempDir Path dir) throws IOException {
        var r = Repo.init(dir);
        r.write(REG, s1("abc1234", 1, "1000-1007", "alpha: 0.5") + "##Round 4\n");
        var p = r.text();
        assertTrue(p.stream().anyMatch(s -> s.contains("given twice")), p.toString());
        assertTrue(p.stream().anyMatch(s -> s.contains("expected \"## Section 2: audit role\"")), p.toString());
    }

    @Test
    void windowsLineEndingsParseLikeUnixOnes() {
        var r = Registrations.parse("x", s1("abc1234", 1, "1000-1007", "").replace("\n", "\r\n"));
        assertEquals("0.05", r.one(Registrations.S1, "alpha"));
        assertEquals(List.of(), r.malformed());
    }

    @Test
    void aRejectedOrUndecidedClaimCannotRunARound(@TempDir Path dir) throws IOException {
        var g = good(dir);
        var r = g.repo();
        r.write(REG, r.body().replace("approval: c1 approved", "approval: c1 rejected: not independent"));
        assertTrue(r.says("claim c1 was rejected"), r.check().toString());
        r.write(REG, r.body().replace("approval: c1 rejected: not independent", "approval: c9 approved"));
        assertTrue(r.says("section 2 does not decide claim c1"), r.check().toString());
    }

    @Test
    void aSeedThatDoesNotMatchItsRoundsHashFails(@TempDir Path dir) throws IOException {
        var r = good(dir, 1, Registrations.sha256(SEED2)).repo();
        assertTrue(r.says("does not hash to round-1-hash"), r.check().toString());
    }

    @Test
    void anyFileThatRevealsAnotherRoundsSeedFailsHoweverItIsSpelled(@TempDir Path dir) throws IOException {
        var r = good(dir).repo();
        r.write("docs/ledger/confirmations/r1/round-1-lab-remote.log", "next seed 0x" + SEED2.toUpperCase() + "_end\n");
        assertTrue(r.says("round-1-lab-remote.log reveals round 2's seed"), r.check().toString());
        r.write("docs/ledger/confirmations/r1/round-1-lab-remote.log", "ok\n");
        r.write(REG, r.body() + "note: seed_" + SEED2 + "\n");
        assertTrue(r.says("the registration reveals round 2's seed"), r.check().toString());
    }

    @Test
    void aShortSeedARepeatedHashAndTheProducersSessionFail(@TempDir Path dir) throws IOException {
        String shortSeed = "0011223344556677";
        var g = good(dir, 2, Registrations.sha256(shortSeed), Registrations.sha256(shortSeed));
        g.repo().write("docs/ledger/confirmations/r1/round-1.md", record(1, shortSeed, "producer", g.code(), g.scorer(), firstDraws(SEED1, 2)));
        var p = g.repo().check();
        assertTrue(p.stream().anyMatch(s -> s.contains("at least 128 bits")), p.toString());
        assertTrue(p.stream().anyMatch(s -> s.contains("repeats an earlier round's hash")), p.toString());
        assertTrue(p.stream().anyMatch(s -> s.contains("not run by the audit role's session")), p.toString());
    }

    @Test
    void drawsOutOfTheirSeedsOrderOrOtherPinsFail(@TempDir Path dir) throws IOException {
        var g = good(dir);
        var order = Registrations.selectionOrder(SEED1, 1000, 1015);
        g.repo().write("docs/ledger/confirmations/r1/round-1.md", record(1, SEED1, "auditor", g.scorer(), g.scorer(), order.get(1) + ", " + order.get(0)));
        var p = g.repo().check();
        assertTrue(p.stream().anyMatch(s -> s.contains("out of the selection order")), p.toString());
        assertTrue(p.stream().anyMatch(s -> s.contains("ran code commit")), p.toString());
    }

    @Test
    void drawsOnEitherSideOfTheReservedRangeFail(@TempDir Path dir) throws IOException {
        var g = good(dir);
        g.repo().write("docs/ledger/confirmations/r1/round-1.md", record(1, SEED1, "auditor", g.code(), g.scorer(), "999, 1016"));
        var problems = g.repo().check();
        for (long position : List.of(999L, 1016L)) {
            assertTrue(problems.stream().anyMatch(s -> s.contains("draw " + position + " is outside the reserved range")), problems.toString());
        }
    }

    @Test
    void moreRoundsThanKFail(@TempDir Path dir) throws IOException {
        var g = good(dir, 1, Registrations.sha256(SEED1));
        var r = g.repo();
        r.write(REG, r.body() + round(2)).write("docs/ledger/confirmations/r1/round-2.md", record(2, SEED2, "auditor", g.code(), g.scorer(), firstDraws(SEED2, 2)));
        assertTrue(r.says("more than K = 1"), r.check().toString());
    }

    @Test
    void outcomesMustNameEachCandidateExactlyOnce(@TempDir Path dir) throws IOException {
        var repo = good(dir).repo();
        String original = repo.body();
        for (String outcome : List.of("c1 pass, c1 fail", "c10 pass", "c1 pass, c2 fail", "c1 passed", "c1 pass,")) {
            repo.write(REG, original.replace("outcome: c1 pass", "outcome: " + outcome));
            assertTrue(Registrations.check(dir, dir.resolve(REG), null).stream().anyMatch(s -> s.contains("one outcome per candidate")), outcome);
        }
    }

    @Test
    void aVoidRoundNeedsNoRunRecordAndCountsTowardK(@TempDir Path dir) throws IOException {
        var g = good(dir, 1, Registrations.sha256(SEED1));
        var r = g.repo();
        String t = r.body().replace("outcome: c1 pass\n", "outcome: void: range exhausted\n")
                .replace("run-record: docs/ledger/confirmations/r1/round-1.md\n", "");
        r.write(REG, t);
        Files.delete(dir.resolve("docs/ledger/confirmations/r1/round-1.md"));
        var p = r.check().stream().filter(s -> !s.contains("append-only")).toList();
        assertEquals(List.of(), p);
        r.write(REG, t + round(2));
        assertTrue(r.says("more than K = 1"), r.check().toString());
    }

    @Test
    void aReservedRangeSmallerThanFourKDrawsFails(@TempDir Path dir) throws IOException {
        Repo.init(dir).write(REG, s1("abc1234", 2, "1000-1014", ""));
        assertTrue(Registrations.check(dir, dir.resolve(REG), null).stream().anyMatch(p -> p.contains("fewer than 4 x K x draws per round = 16")));
    }

    @Test
    void oversizedRoundCountsAndDrawsReportProblems(@TempDir Path dir) throws IOException {
        var r = Repo.init(dir);
        String draft = s1("abc1234", Integer.MAX_VALUE, "1000-1015", "")
                + s2("c1 approved", Registrations.sha256(SEED1), Registrations.sha256(SEED2))
                        .replace("round-2-hash:", "round-2147483648-hash:");
        r.write(REG, draft);
        var problems = r.text();
        assertTrue(problems.stream().anyMatch(p -> p.contains("fewer than 4 x K x draws per round = 17179869176")), problems.toString());
        assertTrue(problems.stream().anyMatch(p -> p.contains("round-2-hash through round-2147483647-hash are missing")), problems.toString());
        assertTrue(problems.stream().anyMatch(p -> p.contains("a hash for round 2147483648, beyond K = 2147483647")), problems.toString());

        r.write(REG, draft.replace("k: 2147483647", "k: 2147483648"));
        problems = r.text();
        assertTrue(problems.stream().anyMatch(p -> p.contains("k is not a positive integer: 2147483648")), problems.toString());

        r.write(REG, s1("abc1234", 1, "1000-1015", "").replace("draws-per-round: 2", "draws-per-round: 9223372036854775808"));
        problems = r.text();
        assertTrue(problems.stream().anyMatch(p -> p.contains("fewer than 4 x K x draws per round = 36893488147419103232")), problems.toString());
    }

    @Test
    void aRunRecordWithAnOversizedDrawReportsTheInvalidList(@TempDir Path dir) throws IOException {
        var g = good(dir);
        g.repo().write("docs/ledger/confirmations/r1/round-1.md",
                       record(1, SEED1, "auditor", g.code(), g.scorer(), "1000, 9223372036854775808"));
        var problems = g.repo().text();
        assertTrue(problems.stream().anyMatch(p -> p.contains("round 1 draws are not a comma-separated list of positions")), problems.toString());
    }

    @Test
    void aListStudyAtSixItemsCannotHoldARoundAndAtEightItemsCan(@TempDir Path dir) throws IOException {
        Repo.init(dir).write(REG, s1("abc1234", 1, "1000-1007", "n: 6\nlists-per-round: 10\nexplored-item-sets: 45"));
        var p = Registrations.check(dir, dir.resolve(REG), null);
        assertTrue(p.stream().anyMatch(s -> s.contains("leaves 11 unexplored item sets, fewer than 4 x K x lists per round = 40")), p.toString());
        Files.writeString(dir.resolve(REG), s1("abc1234", 1, "1000-1007", "n: 8\nlists-per-round: 50\nexplored-item-sets: 0"));
        assertEquals(List.of(), Registrations.check(dir, dir.resolve(REG), null));
        Files.writeString(dir.resolve(REG), s1("abc1234", 1, "1000-1007", "n: 8\nlists-per-round: 50"));
        assertTrue(Registrations.check(dir, dir.resolve(REG), null).stream().anyMatch(s -> s.contains("gives all of n, lists-per-round and explored-item-sets")));
    }

    @Test
    void anUnknownClaimKindAndAnAlphaOutsideZeroToOneFail(@TempDir Path dir) throws IOException {
        Repo.init(dir).write(REG, s1("abc1234", 1, "1000-1007", "").replace("| count |", "| vibe |").replace("alpha: 0.05", "alpha: 1.5"));
        var p = Registrations.check(dir, dir.resolve(REG), null);
        assertTrue(p.stream().anyMatch(s -> s.contains("is not \"<id> | <kind>")), p.toString());
        assertTrue(p.stream().anyMatch(s -> s.contains("is not in (0, 1)")), p.toString());
    }

    @Test
    void anEmptyResultsDirectoryEntryFailsValidation(@TempDir Path dir) throws IOException {
        var r = good(dir).repo();
        r.write(REG, r.body().replace("results-paths: results", "results-paths: results,"));
        assertTrue(r.says("results path \"\" is not a directory"), r.check().toString());
    }

    @Test
    void sectionThreeWithoutAScorerCommitFailsAndSoDoesARoundBeforeIt(@TempDir Path dir) throws IOException {
        var r = good(dir).repo();
        r.write(REG, r.body().replaceFirst("scorer-commit: [0-9a-f]+\n", ""));
        var p = r.text();
        assertTrue(p.stream().anyMatch(s -> s.contains("section 3 has no scorer-commit")), p.toString());
        assertTrue(p.stream().anyMatch(s -> s.contains("a round section before section 3 names the scorer")), p.toString());
    }

    @Test
    void anUnresolvedScorerPinFails(@TempDir Path dir) throws IOException {
        var g = good(dir);
        g.repo().write(REG, g.repo().body().replace("scorer-commit: " + g.scorer(), "scorer-commit: deadbeef"));
        assertTrue(g.repo().says("scorer-commit deadbeef is not a commit"), g.repo().check().toString());
    }

    @Test
    void resultsPathsOutsideTheRepositoryOrInsideTheLedgerFail(@TempDir Path dir) throws IOException {
        for (String bad : List.of("/abs", "../up", "docs/ledger/x", "docs/./ledger/x", "docs", ".git/refs")) {
            Repo.init(dir.resolve(String.valueOf(bad.hashCode()))).write(REG, s1("abc1234", 1, "1000-1007", "").replace("results-paths: results", "results-paths: " + bad));
            Path d = dir.resolve(String.valueOf(bad.hashCode()));
            assertTrue(Registrations.check(d, d.resolve(REG), null).stream().anyMatch(s -> s.contains("results path \"" + bad + "\"")), bad);
        }
    }

    @Test
    void aClaimDecidedTwiceOrAnApprovalOfAnUnknownClaimFails(@TempDir Path dir) throws IOException {
        Repo.init(dir).write(REG, s1("abc1234", 1, "1000-1007", "") + s2("c1 approved", Registrations.sha256(SEED1)) + "approval: c1 approved\napproval: c9 approved\n");
        var p = Registrations.check(dir, dir.resolve(REG), null);
        assertTrue(p.stream().anyMatch(s -> s.contains("claim c1 is decided twice")), p.toString());
        assertTrue(p.stream().anyMatch(s -> s.contains("approval names claim c9, which section 1 does not")), p.toString());
    }

    @Test
    void aStudyWithoutItemSetsTakesTheFirstPositionsOfTheOrder(@TempDir Path dir) throws IOException {
        var g = good(dir);
        var order = Registrations.selectionOrder(SEED1, 1000, 1015);
        g.repo().write("docs/ledger/confirmations/r1/round-1.md", record(1, SEED1, "auditor", g.code(), g.scorer(), order.get(0) + ", " + order.get(2)));
        assertTrue(g.repo().says("are not the first 2 positions of the selection order"), g.repo().check().toString());
    }

    @Test
    void aShallowCloneIsReported(@TempDir Path dir) throws IOException {
        var g = good(dir.resolve("src"));
        var clone = dir.resolve("clone");
        g.repo().git().run("clone", "-q", "--depth", "1", "file://" + g.repo().root(), clone.toString());
        assertTrue(Registrations.check(clone, clone.resolve(REG), new Registrations.Git(clone)).stream().anyMatch(s -> s.contains("the clone is shallow")));
    }

    @Test
    void missingOrSurplusRoundHashesFail(@TempDir Path dir) throws IOException {
        Repo.init(dir).write(REG, s1("abc1234", 1, "1000-1007", "") + s2("c1 approved", "abc", Registrations.sha256(SEED2)));
        var p = Registrations.check(dir, dir.resolve(REG), null);
        assertTrue(p.stream().anyMatch(s -> s.contains("round-1-hash is missing or not 64")), p.toString());
        assertTrue(p.stream().anyMatch(s -> s.contains("a hash for round 2, beyond K = 1")), p.toString());
    }

    // ------------------------------------------------------------------ closing registrations (lamina-tj7.1)

    static final String CLOSING = "closes: RDR-103 Gap 1, no hand-over from the prefix chunk to the list chunk\n"
            + "readout: 40-50\n"
            + "onset-trace: traces/onset.tsv onset=30\n"
            + "positive-control: arm B, loop closed, same scorer and window, expected=38 of 40\n"
            + "threshold: 0.2, resting level 0.04 measured at traces/rest.tsv under this run's conditions\n"
            + "calibration: floor 0.2, calibrated with gates on, this run inside those conditions\n"
            + "expected: no hand-over; a hand-over in any pair shows the claim wrong\n"
            + "tuning-seeds: 1-4, 9";
    static final String CONTROL = "positive-control-result: 38 of 40, expected 38\npositive-control: passed\n";

    /** Section 1 of a seeded negative that closes an RDR. */
    static String closing(String code, int k) {
        return s1(code, k, "1000-1015", CLOSING).replace("| count |", "| negative-seeded |");
    }

    /** Section 1 of a negative over a grid: no draws, so the keys of the draws are a dash. */
    static String noDraws(String code, String extras) {
        return "# Registration r1\n\n" + Registrations.S1 + "\nstudy: demo\nsession: producer\ncode-commit: " + code + "\nresults-paths: results\n"
                + "claim: c1 | negative-grid | no setting in the grid meets the figure | null at least one setting meets the figure | result-1\n"
                + "configurations: the grid of 12 gain pairs\nalpha: -\nq: -\nk: -\ndraws-per-round: -\npower: -\nreserved-range: -\n" + extras + "\n";
    }

    static final String GRID_CLOSING = CLOSING.replace("tuning-seeds: 1-4, 9", "tuning-seeds: none");

    /** Where the onset trace is committed: with the code, with the first result, after the round, never, or with the code and changed after the round. */
    enum TraceAt { WITH_CODE, WITH_RESULT, AFTER, NEVER, MODIFIED }

    static Good goodClosing(Path dir, String control, TraceAt at) throws IOException {
        var r = Repo.init(dir);
        r.write("src/code.txt", "code\n");
        if (at == TraceAt.WITH_CODE || at == TraceAt.MODIFIED) {
            r.write("traces/onset.tsv", "0\n");
        }
        String code = r.commit();
        String t = closing(code, 2);
        r.write(REG, t).commit();
        t += s2("c1 approved", Registrations.sha256(SEED1), Registrations.sha256(SEED2));
        r.write(REG, t).commit();
        String scorer = r.write("src/scorer.txt", "scorer\n").commit();
        t += s3(scorer);
        r.write(REG, t).commit();
        r.write("results/data.tsv", "x\n");
        if (at == TraceAt.WITH_RESULT) {
            r.write("traces/onset.tsv", "0\n");
        }
        r.commit();
        t += round(1);
        r.write(REG, t).write("docs/ledger/confirmations/r1/round-1.md", record(1, SEED1, "auditor", code, scorer, firstDraws(SEED1, 2)) + control)
                .write("docs/ledger/confirmations/r1/round-1-lab-remote.log", "ok\n").commit();
        if (at == TraceAt.AFTER) {
            r.write("traces/onset.tsv", "0\n").commit();
        }
        if (at == TraceAt.MODIFIED) {
            r.write("traces/onset.tsv", "0\n1\n").commit();
        }
        return new Good(r, code, scorer);
    }

    static Good goodNoDraws(Path dir, String control) throws IOException {
        var r = Repo.init(dir);
        String code = r.write("src/code.txt", "code\n").write("traces/onset.tsv", "0\n").commit();
        String t = noDraws(code, GRID_CLOSING);
        r.write(REG, t).commit();
        t += s2("c1 approved");
        r.write(REG, t).commit();
        String scorer = r.write("src/scorer.txt", "scorer\n").commit();
        t += s3(scorer);
        r.write(REG, t).commit();
        r.write("results/data.tsv", "x\n").commit();
        t += round(1);
        r.write(REG, t).write("docs/ledger/confirmations/r1/round-1.md", "round: 1\nsession: auditor\ncode-commit: " + code + "\nscorer-commit: " + scorer
                        + "\noutcome: c1 pass, 0 of 12 settings meet the figure\nlog: docs/ledger/confirmations/r1/round-1-lab-remote.log\n" + control)
                .write("docs/ledger/confirmations/r1/round-1-lab-remote.log", "ok\n").commit();
        return new Good(r, code, scorer);
    }

    private static List<String> textProblems(Path dir, String registration) throws IOException {
        return Repo.init(dir).write(REG, registration).text();
    }

    @Test
    void aClosingRegistrationOfEachShapePasses(@TempDir Path dir) throws IOException {
        var seeded = goodClosing(dir.resolve("seeded"), CONTROL, TraceAt.WITH_CODE).repo();
        assertEquals(List.of(), seeded.check());
        assertEquals(List.of(), seeded.text());
        var grid = goodNoDraws(dir.resolve("grid"), CONTROL).repo();
        assertEquals(List.of(), grid.check());
        assertEquals(List.of(), grid.text());
        // A control that failed is recorded, not refused: the result is then "scorer not validated".
        assertEquals(List.of(), goodClosing(dir.resolve("failed"), "positive-control-result: 30 of 40, expected 38\npositive-control: failed\n",
                                            TraceAt.WITH_CODE).repo().check());
    }

    @Test
    void aClosingRegistrationNeedsEachOfItsEightLines(@TempDir Path dir) throws IOException {
        String full = closing("abc1234", 1);
        assertEquals(List.of(), textProblems(dir.resolve("full"), full));
        var eight = List.of("closes", "readout", "onset-trace", "positive-control", "threshold", "calibration", "expected", "tuning-seeds");
        assertEquals(eight, Registrations.CLOSING_KEYS, "the registered list is the eight of the amendment");
        for (String key : eight) {
            var problems = textProblems(dir.resolve(key), full.replaceAll("(?m)^" + key + ": .*\n", ""));
            assertEquals(1, problems.size(), problems.toString());
            assertTrue(problems.get(0).contains("section 1 has no " + key), problems.toString());
        }
        var blank = textProblems(dir.resolve("blank"), full.replace("readout: 40-50", "readout: "));
        assertTrue(blank.stream().anyMatch(p -> p.contains("malformed field")) && blank.stream().anyMatch(p -> p.contains("section 1 has no readout")), blank.toString());
    }

    @Test
    void aClosesLineOrANegativeKindMakesARegistrationClosing(@TempDir Path dir) throws IOException {
        String plain = s1("abc1234", 1, "1000-1007", "");
        assertEquals(List.of(), textProblems(dir.resolve("plain"), plain));
        assertEquals(List.of(), textProblems(dir.resolve("deterministic"), noDraws("abc1234", "").replace("negative-grid", "deterministic")), "a claim of kind deterministic alone is not closing");
        assertEquals(7, textProblems(dir.resolve("closes"), s1("abc1234", 1, "1000-1007", "closes: RDR-1 gap 2")).size());
        for (String kind : List.of("negative-seeded", "negative-grid")) {
            var problems = textProblems(dir.resolve(kind), plain.replace("| count |", "| " + kind + " |"));
            assertEquals(8, problems.stream().filter(p -> p.contains("section 1 has no")).count(), problems.toString());
        }
    }

    @Test
    void theOnsetTraceIsARepositoryPathAndAnOnsetTime(@TempDir Path dir) throws IOException {
        String full = closing("abc1234", 1);
        assertEquals(List.of(), textProblems(dir.resolve("fraction"), full.replace("onset=30", "onset=30.5")));
        int n = 0;
        for (String bad : List.of("traces/onset.tsv", "traces/onset.tsv onset=abc", "/abs/x onset=3", "../x onset=3", "./x onset=3", "onset=3", "a b onset=3",
                                  "traces/onset.tsv onset=3 later", ".git/config onset=3")) {
            var problems = textProblems(dir.resolve("bad" + n++), full.replace("traces/onset.tsv onset=30", bad));
            assertTrue(problems.stream().anyMatch(p -> p.contains("onset-trace \"" + bad + "\" is not")), bad + ": " + problems);
        }
    }

    @Test
    void theReadoutIsANumberOrARangeThatStartsAfterTheOnset(@TempDir Path dir) throws IOException {
        String full = closing("abc1234", 1);
        int n = 0;
        for (String good : List.of("40", "40-50 model units", "30.5 model units", "31-31")) {
            assertEquals(List.of(), textProblems(dir.resolve("good" + n++), full.replace("readout: 40-50", "readout: " + good)), good);
        }
        for (String bad : List.of("soon", "-5", "40-", "50-40", "40,50", "after 40")) {
            var problems = textProblems(dir.resolve("bad" + n++), full.replace("readout: 40-50", "readout: " + bad));
            assertTrue(problems.stream().anyMatch(p -> p.contains("readout \"" + bad + "\" does not begin with a number")), bad + ": " + problems);
        }
        for (String early : List.of("30", "29.9", "5-100", "0")) {
            var problems = textProblems(dir.resolve("early" + n++), full.replace("readout: 40-50", "readout: " + early));
            assertTrue(problems.stream().anyMatch(p -> p.contains("not after the onset 30 of the onset-trace")), early + ": " + problems);
        }
    }

    @Test
    void tuningSeedsAreNoneOrIntegersOutsideTheReservedRange(@TempDir Path dir) throws IOException {
        String full = closing("abc1234", 1);
        int n = 0;
        for (String good : List.of("none", "1-4, 9", "999", "1016-1020", "1,2,3")) {
            assertEquals(List.of(), textProblems(dir.resolve("good" + n++), full.replace("tuning-seeds: 1-4, 9", "tuning-seeds: " + good)), good);
        }
        for (String bad : List.of("one", "1, ", "4-", "1;2", "none, 3", "-4")) {
            var problems = textProblems(dir.resolve("bad" + n++), full.replace("tuning-seeds: 1-4, 9", "tuning-seeds: " + bad));
            assertTrue(problems.stream().anyMatch(p -> p.contains("tuning-seeds \"" + bad.strip() + "\" is not none or a comma list")), bad + ": " + problems);
        }
        for (String inside : List.of("1000", "990-1000", "1015-1020", "5, 1010", "900-1100", "1015")) {
            var problems = textProblems(dir.resolve("in" + n++), full.replace("tuning-seeds: 1-4, 9", "tuning-seeds: " + inside));
            assertTrue(problems.stream().anyMatch(p -> p.contains("lies inside the reserved range 1000-1015")), inside + ": " + problems);
        }
        var reversed = textProblems(dir.resolve("reversed"), full.replace("tuning-seeds: 1-4, 9", "tuning-seeds: 5-3"));
        assertTrue(reversed.stream().anyMatch(p -> p.contains("ends before it starts")), reversed.toString());
    }

    @Test
    void theOnsetTraceMustBeTrackedAndCommittedBeforeTheResults(@TempDir Path dir) throws IOException {
        assertEquals(List.of(), goodClosing(dir.resolve("early"), CONTROL, TraceAt.WITH_CODE).repo().check());
        var same = goodClosing(dir.resolve("same"), CONTROL, TraceAt.WITH_RESULT).repo().check();
        assertTrue(same.stream().anyMatch(p -> p.contains("onset-trace traces/onset.tsv was changed in") && p.contains("does not strictly precede")), same.toString());
        var after = goodClosing(dir.resolve("after"), CONTROL, TraceAt.AFTER).repo().check();
        assertTrue(after.stream().anyMatch(p -> p.contains("onset-trace traces/onset.tsv was changed in") && p.contains("does not strictly precede")), after.toString());
        var never = goodClosing(dir.resolve("never"), CONTROL, TraceAt.NEVER).repo().check();
        assertTrue(never.stream().anyMatch(p -> p.contains("onset-trace traces/onset.tsv is not a tracked file")), never.toString());
        // Every commit that touched the trace must precede the results, not only the one that added it.
        var changed = goodClosing(dir.resolve("changed"), CONTROL, TraceAt.MODIFIED).repo().check();
        assertTrue(changed.stream().anyMatch(p -> p.contains("onset-trace traces/onset.tsv was changed in") && p.contains("does not strictly precede")), changed.toString());
        // The working-tree copy must be the committed one.
        var dirty = goodClosing(dir.resolve("dirty"), CONTROL, TraceAt.WITH_CODE).repo();
        dirty.write("traces/onset.tsv", "0\nedited\n");
        assertTrue(dirty.says("onset-trace traces/onset.tsv differs from HEAD"), dirty.check().toString());
    }

    @Test
    void theRunRecordOfAClosingRegistrationCarriesThePositiveControl(@TempDir Path dir) throws IOException {
        record Case(String control, String fragment) {}
        int n = 0;
        for (var c : List.of(
                new Case("", "run record has no positive-control-result"),
                new Case("positive-control-result: 38 of 40, expected 38\n", "run record has no positive-control line"),
                new Case("positive-control-result: 38 of 40\npositive-control: passed\n", "positive-control-result \"38 of 40\" is not \"<count> of <n>, expected <count>\""),
                new Case("positive-control-result: 38 of 40, expected 38\npositive-control: ok\n", "positive-control is \"ok\", not passed or failed"),
                new Case("positive-control-result: 30 of 40, expected 38\npositive-control: passed\n", "positive-control says passed, but the result is 30 of 40, expected 38"),
                new Case("positive-control-result: 38 of 40, expected 38\npositive-control: failed\n", "positive-control says failed, but the result is 38 of 40, expected 38"),
                new Case("positive-control-result: 41 of 40, expected 38\npositive-control: passed\n", "counts 41 of only 40"),
                new Case("positive-control-result: 0 of 40, expected 0\npositive-control: passed\n", "expects no event"),
                new Case("positive-control-result: 38 of 50, expected 38\npositive-control: passed\n", "differs from the expected=38 of 40 that section 1 registered"),
                new Case("positive-control-result: 37 of 40, expected 37\npositive-control: passed\n", "differs from the expected=38 of 40 that section 1 registered"))) {
            var problems = goodClosing(dir.resolve("c" + n++), c.control(), TraceAt.WITH_CODE).repo().check();
            assertTrue(problems.stream().anyMatch(p -> p.contains(c.fragment())), c.fragment() + ": " + problems);
        }
        var grid = goodNoDraws(dir.resolve("grid"), "").repo().check();
        assertTrue(grid.stream().anyMatch(p -> p.contains("run record has no positive-control-result")), grid.toString());
    }

    @Test
    void theControlIsBoundInSectionOneToACountOutOfN(@TempDir Path dir) throws IOException {
        String full = closing("abc1234", 1);
        int n = 0;
        for (String bad : List.of("arm B, 38 of 40", "arm B, expected=38", "expected=38 of 40 and more", "expected 38 of 40")) {
            var problems = textProblems(dir.resolve("bad" + n++), full.replace("expected=38 of 40", bad));
            assertTrue(problems.stream().anyMatch(p -> p.contains("does not end with expected=<count> of <n>")), bad + ": " + problems);
        }
        for (String bad : List.of("expected=0 of 40", "expected=41 of 40")) {
            var problems = textProblems(dir.resolve("range" + n++), full.replace("expected=38 of 40", bad));
            assertTrue(problems.stream().anyMatch(p -> p.contains("the count must be at least 1 and at most n")), bad + ": " + problems);
        }
    }

    @Test
    void aRegistrationCannotEscapeTheSeedProtocolByCallingItsClaimsDeterministic(@TempDir Path dir) throws IOException {
        // The seeded registration of the amendment's review: k, hashes and a range present, kind deterministic, a run record whose seed does not hash,
        // and round 2's seed written into the registration.
        var r = Repo.init(dir.resolve("escape"));
        String body = closing("abc1234", 2).replace("| negative-seeded |", "| deterministic |") + "note: seed_" + SEED2 + "\n"
                + s2("c1 approved", Registrations.sha256(SEED1), Registrations.sha256(SEED2)) + s3("def5678") + round(1);
        r.write(REG, body).write("docs/ledger/confirmations/r1/round-1.md",
                record(1, "00".repeat(16), "auditor", "abc1234", "def5678", "1000, 1001") + CONTROL)
                .write("docs/ledger/confirmations/r1/round-1-lab-remote.log", "ok\n");
        var problems = r.text();
        for (String fragment : List.of("gives alpha as -", "gives k as -", "gives draws-per-round as -", "gives power as -", "gives reserved-range as -",
                                       "section 2 has round-1-hash, but a registration without draws", "section 2 has round-2-hash, but a registration without draws",
                                       "run record has a seed line", "run record has a draws line", "the registration reveals round 2's seed")) {
            assertTrue(problems.stream().anyMatch(p -> p.contains(fragment)), fragment + ": " + problems);
        }
        // A numeric k with no hashes: the missing hashes are not asked for, since a registration without draws has none; k itself is the fault.
        var bare = textProblems(dir.resolve("bare"), closing("abc1234", 2).replace("| negative-seeded |", "| deterministic |") + s2("c1 approved"));
        assertTrue(bare.stream().anyMatch(p -> p.contains("gives k as -")), bare.toString());
        assertTrue(bare.stream().noneMatch(p -> p.contains("-hash") && p.contains("missing")), bare.toString());
    }

    @Test
    void aRegistrationOfNegativeGridOrDeterministicClaimsHasNoDraws(@TempDir Path dir) throws IOException {
        String grid = noDraws("abc1234", GRID_CLOSING);
        assertEquals(List.of(), textProblems(dir.resolve("grid"), grid));
        assertEquals(List.of(), textProblems(dir.resolve("deterministic"), grid.replace("negative-grid", "deterministic")));
        assertEquals(List.of(), textProblems(dir.resolve("approved"), grid + s2("c1 approved")), "section 2 needs approvals and no round hashes");
        // The dashes are accepted only when every claim is of a kind without draws.
        var seeded = textProblems(dir.resolve("seeded"), grid.replace("negative-grid", "negative-seeded"));
        for (String fragment : List.of("alpha - is not in (0, 1)", "k is not a positive integer: -", "draws-per-round is not a positive integer: -", "reserved-range is not")) {
            assertTrue(seeded.stream().anyMatch(p -> p.contains(fragment)), fragment + ": " + seeded);
        }
        var mixed = textProblems(dir.resolve("mixed"), grid.replace("configurations:", "claim: c2 | count | a second claim | null p <= 0.5 | result-2\nconfigurations:"));
        assertTrue(mixed.stream().anyMatch(p -> p.contains("k is not a positive integer: -")), mixed.toString());
        // A key it leaves out is still missing.
        var absent = textProblems(dir.resolve("absent"), grid.replace("power: -\n", ""));
        assertTrue(absent.stream().anyMatch(p -> p.contains("section 1 has no power")), absent.toString());
        // It runs once: a second round section is refused.
        var twice = textProblems(dir.resolve("twice"), grid + s2("c1 approved") + s3("abc1234") + round(1) + round(2));
        assertTrue(twice.stream().anyMatch(p -> p.contains("2 round sections, but a registration without draws runs once")), twice.toString());
    }
}
