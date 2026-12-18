round: 1
grader: result-auditor
grading-record: the section "Regrade verdict" of this file
grade: B
model: claude
date: 2026-12-18
grading-session: bd8b7142-99ce-493a-9bbf-799f22621b7a
identity: i180
grader-2: codex
grade-2: A
grading-record-2: docs/ledger/confirmations/r093-05-w2a-det/round-1-regrade-codex.md
grading-session-2: 01a28699-6746-70b1-87b6-3e9fbd2d599c
identity-2: i571
grade-held: B
transcript: 53d40bc1443681e1f419acb6ecb7ebf382751b2c3f3f340f25812ba82164467f dolt:gulbg4lcd0gcqi216h8ddjss6r5tsa3t result-auditor claude
transcript: 29ec5f109fb54dbcffa02d7fbe6f94b85d020b6b5a1e134748134c07498b4cdd dolt:amu0m08somump0b5v2agtssrgghs90ch codex-call gpt-6.3-astra

This file records the regrade of round 1 on 2026-12-18, made after the paired-bias check of docs/cartword/tie-check/
answered the second reading at docs/ledger/README.md:320. The first grading of 2026-12-17 is kept unchanged in round-1-first-grading.md,
with Codex's verdict of that day in round-1-grade-codex.md.

## Regrade verdict

The result-auditor graded B (audit:53d40bc14436#L117). Every number recomputes from the committed records. The binomial
tail is 0.9^100 = 2.656e-05 against alpha/K = 0.025. The run record, the result file and the vault name the same 100
positions, all in 1000000-1000999, none explored. The seed matches the round-1 hash. The four exported versions of the
registration are byte prefixes of one another in section order.

Conditions 1 and 2 of RDR-106 item 8 pass. Condition 3 passes on the files and is unverified on who ran the round. The
grader took the lower of A and B for two reasons:

1. Role separation rests on a label. The run record's session line is a description, and all 400 W2DET exploration rows
   in the vault have session "unknown", so the vault's session comparison cannot fail.
2. Nothing pins the code that ran. The lab log shows no git HEAD, and lab-remote also ships uncommitted changes, so the
   run is not tied to f0352e0 and 1eff30d by evidence.

The grader stated that a committed record tying the run to a session distinct from the producer and the explorer,
with the git HEAD of the lab-remote copy, would make the grade A.

Defects that do not change the grade: the seed-to-draws selection is not reproducible from the packet; the order of
the scorer commit and the section-2 hash commit was not checkable there; the weakest cell's "1e-6 gives 43 of 50"
and the tie check's 147 of 150 at 1e-6 use different bias definitions and trials and the cell does not say so;
configs_tried and configs_written are empty; the test sources were not in the packet; and "restores the word" is
broader than the confirmed scope, which is exactly symmetric deterministic noise at reading D.

On the second reading: from tie-check.tsv the pass counts are 150 (eps 0), 149 (+1e-7), 150 (-1e-7) and 147 (+1e-6) of
150, with one paired change between +1e-7 and -1e-7, at position 45. The pass rate survives a bias of rounding size,
so the E of the second reading does not apply as worded. The tie check is exploration on explored positions with a
later harness, and it is no part of the confirmation. The result still needs near-exact symmetry.

## Grade held

The graders disagree. The result-auditor graded B. Codex graded A on the same evidence, with all three conditions
passing on the documents and session independence noted as unverified (round-1-regrade-codex.md). Both name the
audit session's independence as the least-trusted link. The row holds B, the result-auditor's grade: the two gaps it
names are in the committed record, and the rule for a doubt between A and B is the lower grade.

## Limits of this regrade

- The two graders did not read identical packets. The file docs/cartword/tie-check/EXPECT.md says at line 42 that
  under one outcome the row could not keep the grade it then held, which names that grade. Both Codex runs read the
  clause. It was replaced by a marked redaction in the result-auditor's packet. The other 19 files are identical.
- Codex graded twice, each in a fresh isolated thread. The first run had no registration history in its packet and
  graded B, failing condition 1 for lack of evidence (thread 01a28696-b249-70b2-b57b-6d6704f193d2, event log
  archived with SHA-256 6d68cc6aa0b136a22c4e14932efcfed7a3b827b6ba399e50e8e8221c2b9f67d2; its rollout was not kept, so the brief and tool inputs are not in that record). The coordinator added
  the exported history and one paragraph to the brief and ran it again. That rerun was decided after the coordinator
  had seen the first verdict. The second run is the paired grading (rollout 29ec5f109fb5).
- The result-auditor ran as a subagent of the coordinating session, so its transcript carries that session's id.
  The transcript shows 23 commands, all inside the packet, and no read of a grade file, the ledger's grade cell,
  git history, T2 or T3. A hook put T2 titles into its context; it reported two critique titles and opened none.
- The coordinating session (i180) wrote the tie-check expectations and ran the tie check. It did not produce the
  claim or run the confirmation round.
