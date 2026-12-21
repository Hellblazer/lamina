# The close rules

`RdrCloseTest` reads `docs/rdr/RDR-*.md`, `docs/rdr/post-mortem/*.md` and `docs/ledger/ledger.tsv` and fails the default build when an RDR is closed without its evidence. It checks the form a close must take and that the records it points at exist and are graded. It does not judge whether an outcome was read correctly; the result-auditor grades the ledger rows.

## What a closed RDR must have

An RDR is closed when its frontmatter status is `closed`. For each one:

1. A post-mortem file, `docs/rdr/post-mortem/NNN-<slug>.md`, with the RDR's number.
2. In the post-mortem, a Markdown table under a heading `Outcomes`, with these columns in this order: `claim`, `outcome`, `ledger row id`, `bead`. The outcome is one of `met`, `partly met`, `not met`, `negative`, `withdrawn`. The test parses the table; it does not look for phrases in prose.
3. A row whose outcome is `negative` or `not met` either says `not yet understood` in the ledger column and names a bead id (`lamina-...`) in the bead column, or cites in the ledger column one or more ledger row ids that all exist, at least one of them with evidence that its positive control passed. That means a `run_record` cell equal to `docs/ledger/confirmations/<registration cell>/round-<n>.md`, a tracked file; a tracked registration that is a closing registration and reserves the row's id; and in the record exactly one `positive-control` value, `passed`, no malformed line, a result line that reaches its expected count, and the count and n of the registration's `positive-control: ... expected=<count> of <n>`. A line inside an HTML comment, or beside a later `failed` line, does not count. The grade of the row does not count. A row whose outcome is `partly met` is held to the same rule when any ledger row it cites is graded D or E; a `partly met` row that cites no D or E row, or says `not yet understood`, is not. The test checks the form of the bead id. It cannot read the bead's state, because the bd database is not part of the build, so whether that bead is still open is for the reviewer. The positive control is the run record's `positive-control` line, written by the audit role for a closing registration (`docs/ledger/registrations/TEMPLATE.md`).
4. Every ledger row graded C, D or E has a non-empty `detectable` cell and a bead id in its `check` cell. The `check` column holds the cheapest check; no other column can carry a bead, so the bead id goes there beside the check's name. This rule covers every such row in the ledger, whatever RDR its id names (`r093-` belongs to RDR-093); rows with no RDR in their id (`lam-`, `vis-`, `readme-`) are listed under `unattributed`.
5. Every harness class the RDR or its post-mortem names, a class ending in `Harness`, `Study` or `Probe`, or a path under `src/test/`, is a tracked file (`git ls-files`). A path ending in a slash resolves if any tracked file lies under it; a path with `...` in it resolves by its two ends. A harness named in other words is not seen.
6. A gate record in the Revision History: a line `Gate round N — PASSED`, or the words `without a formal gate` as a named waiver. This rule also covers RDRs whose status is `accepted`.
7. A section `Criteria changed after acceptance` in the post-mortem. It is either the single sentence `None.` or a table with the columns `old wording`, `new wording`, `data seen before the change`, `outcome under old`, `outcome under new`, no cell empty. The test cannot see a criterion that was changed and left out of the table; it only requires that the question was answered.

A heading inside a code fence does not count. The headings are matched by their exact text at any level.

## Recorded violations

`known-violations.tsv` lists every violation that existed when the test was written, with columns `rdr`, `rule`, `detail` and `bead`. The bead is the work that closes it: `lamina-tj7.2` for the outcome tables and the criteria sections, `lamina-tj7.8` for ledger cells. The test passes when the violations found equal the recorded ones. It fails on a violation that is not recorded, and on a recorded one that no longer occurs, so the file shrinks as the backfill lands and is never edited to admit a new problem. A line comes out when its post-mortem or ledger row is fixed.

The file admits every close made before the test existed, RDR-103's close of 2026-12-21 among them: its 22 lines are recorded, so the test does not refuse that close today. The test holds a ceiling of 192 lines that is lowered as lines come out.

What the rules do not catch: a negative result whose row the author labels `met`, or `partly met` while citing no D or E row; a run record that says `positive-control: passed` for a control that was not run through the claim's scorer in its window, which the audit role checks when it approves the registration; a waiver phrase written by the author (RDR-100's acceptance passes rule 6); a criterion changed and left out of the table; a bead that is closed. These are open on lamina-tj7.2. Rule 3 examines no row today, because no closed RDR's post-mortem has an Outcomes table yet; it starts to bite as the backfill of lamina-tj7.2 adds them.

Do not invent an outcome for an old RDR to clear its line. A backfill row cites the ledger row or the record that supports the outcome, or it says `not yet understood` with a bead.
