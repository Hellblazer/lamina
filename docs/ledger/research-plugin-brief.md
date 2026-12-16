# Brief: a plugin for research and scientific work

This is the hand-off from the lamina project to the session that drafts the plugin's RDR in the nexus repository.
It states the problem with its evidence, what worked and what did not, and a first cut of the plugin's contents.

## The problem

lamina is a ten-day-old research codebase built by Claude sessions: one orchestrating session, a developer and
reviewer subagents, five research seats and one independent auditor. On 2026-12-13 every result the project had
claimed was graded by its evidence. The page is `/Users/hal.hildebrand/git/dyad/docs/ledger/README.md`.

Of 176 claimed results, 11 had a committed record and an assertion that could fail. 79 passed only their own
tests. 57 were negatives with no cause found, or claims with no evidence. Three of the unsupported negatives had
steered the project's direction. The owner had found the problem himself: each time he pushed on a result recorded
as "does not work", the cause turned out to be a defect in the project's own code.

In the same ten days, documents were touched 3,229 times, tests 899 times and circuit code 413 times.

## Six recurring faults

1. A bar, readout, stimulus or cap was changed after a miss, and the pass was recorded under the new one.
2. A constant was chosen on the data that then scored it.
3. A negative was recorded with no trace of its cause.
4. A learned result was scored on its training data, where the untrained system already met the bar.
5. A cited probe, grid or timing was never committed.
6. No capability test ran in CI; all were tagged slow.

Most of these were disclosed in the project's own READMEs. Disclosure took the place of rigor: the caveat was
written down and the word "Met" stayed.

## What each lever did, on the record

| lever | what happened |
| --- | --- |
| A test that fails the build | Held every time. A structure test demands a provenance comment on every numeric literal and a licence header on every file; compliance is total. |
| Memory files | Did not hold. "Verify end to end", "misses are code defects", "verify closed claims", "calibrate don't defer" and "replication criteria in pairs" were all on file while the faults were committed. |
| CLAUDE.md prose | Held where concrete and also test-enforced; weak as principle. |
| Review agents | Found what they were briefed to find. Briefed on wording and scoring rules, they found wording and scoring defects over many rounds. |
| Fresh readers briefed to grade evidence | Five read-only agents, one area each, told to be hard on negatives and to recompute from committed records, graded 176 rows in about eight minutes. |
| Independent second readings | Three seats regraded the least-trusted rows without seeing each other. They agreed with most grades, and every disagreement was a lower grade. |
| Domain seats | Right when asked a real question, and asked too late. A theory seat's reading of where the paper places a term came after the term was built and scored. |
| The orchestrating session | Graded softer than every independent reader, and built scoring apparatus (a 90-row outcome table, two review rounds) before looking at one time course. |

The design rule that follows: a rule a program can check goes into a command, a hook or a test. A judgment goes to
an agent that did not do the work. A rule that is neither is left out.

## First cut of the plugin

Generic parts, for any project where sessions make empirical claims:

- A ledger: one row per claim, with id, claim, grade, evidence path, asserting test, weakest point and cheapest
  check. Grades: A seen working (committed record and an assertion that could fail); B passes its own tests only;
  C negative, cause found; D negative or explanatory, cause not found; E no evidence, withdrawn or contradicted.
- A ledger checker, as a command: every status word in a named document ("Met", "passes") maps to a row graded A;
  every cited record is tracked by git; an A row names a test; a record whose criteria file changed after it was
  written is marked post-hoc.
- An experiment contract, as a skill and a record format: the bar is declared in a committed file before the run
  and its hash is stamped in the record; the null arm (untrained, ablated or shuffled) runs first and must fail the
  bar; tuning data and scoring data are disjoint; a negative closes only with a trace of its cause.
- A look-first skill: one observed trace of the behaviour, committed, before any criterion or harness exists.
- A result-auditor agent: read-only, defaults to the lower grade, hardest on negatives, recomputes from committed
  records. Only its report raises a row to A or closes a negative as C. The session that did the work does not
  grade it.
- A ledger-build workflow: readers fanned out by area with a common brief, then independent second readings of
  the least-trusted rows.
- Seat slots: "what does the source predict, and where does each term sit" before a design is fixed, and "what
  would show this end state is stable or converged" before one is scored. Each project fills the slots with its
  own actors.
- Hooks: flag a status claim added to a document with no A row behind it; flag a criteria file edited after its
  record.
- Standing measures on the threads board: what was observed today, and the ratio of document edits to code edits.

Project-specific parts that stay outside the plugin: the binding of the checker into the project's build, the
experiment harness in the project's language, the domain seats, and the traces.

## Questions for the RDR

1. For each rule, is it mechanical or judgment, and what enforces it? A rule with no enforcer is cut.
2. How does this sit beside conexus? The RDR gate, the review gate and hypothesis-driven work live there. This
   plugin should add claims, evidence and grades and hook into the existing gates, with no second process.
3. Which parts are proven by one project, and which are designed from intention? lamina is building the ledger
   checker, the auditor agent and the harness contract as a prototype; the plugin should take what survives use.
4. Is the ledger a file in the repository, a T2 record, or both? Who may write a grade?
5. What stops the plugin from becoming more documents? The record above says process text was the cheap output
   and observation the scarce one.

## Sources

- Ledger with three second readings: `/Users/hal.hildebrand/git/dyad/docs/ledger/README.md`
- Reader brief used for the five passes:
  `/private/tmp/claude-501/-Users-hal-hildebrand-git-ART/54518095-8da8-4fd5-8e4f-6ffdd3413a60/scratchpad/ledger-brief.md`
  (a scratch file; copy what is needed)
- Reader reports: `ledger-1-cartword-listparse.md`, `ledger-2-laminart.md`, `ledger-4-store-resonance.md`,
  `ledger-5-vision-readme.md` in the same directory
- lamina's project rules: `/Users/hal.hildebrand/git/dyad/CLAUDE.md`
- The lamina session's mailbox identity is i180.
