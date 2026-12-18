The first grading of r093-05-w2a-det round 1, as committed on 2026-12-17 in round-1-grade.md, superseded by the regrade
of 2026-12-18 in that file. The text is unchanged and indented, so its transcript lines are outside what
`scripts/audit-archive check` verifies; `scripts/audit-archive verify <sha>` still checks each.

    round: 1
    grader: result-auditor
    grading-record: T2 lamina/ledger-grade-r093-05-2026-12-17
    grade: A
    model: claude
    date: 2026-12-17
    grader-2: codex
    grade-2: B
    grading-record-2: docs/ledger/confirmations/r093-05-w2a-det/round-1-grade-codex.md
    grade-held: A
    transcript: dccc3e96eb76917781ef2ab642f8232f1626f5fea9676aeaaf11cc34113c6556 dolt:vvlnj4vv5mnibtrlu23mub49g92vgem2 result-auditor claude
    transcript: 77469a3e1d8f9e3c84b44e0e8bfe2676391f3a28c7c67a11adc3759323f2ec91 dolt:pqmbc2ehvnmt2uv2t19qaf51vqk8pf10 codex-call codex

    The three conditions of RDR-106 item 8 pass on the committed records: the registration passes what RegistrationTest checks
    (seed hash, selection order over 1000000-1000999, commit order, range size), section 2 approved w2a-det at 134e4f6 before any
    confirmation data, and round 1 (3112c0f) passed 100 of 100 with the audit role's run record (P = 0.9^100 = 2.656e-05 at
    alpha/K = 0.025). Defects that do not change the grade are in the grading record: the run record's code commit is copied
    text, the vault's producer-session check cannot fail while exploration rows say "unknown", and the run record's session
    field is a label, not the session name.

    ## Second grading and the grade held

    A second grader on another model (Codex, through scripts/codex-call) graded B. It reproduced the count, the p-value,
    the commit order and the seed hash, and failed condition 3 on the committed records alone: every exploration row of
    the study gives its session as unknown, and the run record names the audit session by a label, so VaultTest's
    separation check cannot fail and no committed record shows that the confirmation was run by a session other than the
    producer's. Its verdict is in round-1-grade-codex.md. It disclosed that an early git log showed a commit subject
    stating the first grade (audit:77469a3e1d8f#L8); it did not open the first grade file or the ledger cell before its own
    verdict, and its searches excluded both (audit:77469a3e1d8f#L70-L71). Its verdict is at audit:77469a3e1d8f#L85.

    The grade held is A, on this record of the audit session, made on 2026-12-17:
    - The session that ran round 1 is dyad-1c, nexus identity i594, started by the user as the RDR-106 audit role. It is
      not an agent dispatched by a producer.
    - i594 was created on 2026-12-17; the W2DET exploration rows (positions 0 to 399) were run on 2026-12-10 to 12-12,
      before that identity existed, so no exploration row can have been run by it.
    - Section 1's producer session is "lamina-grossberg: theory seat", a different session.

    Run records from 2026-12-17 on carry the audit role's identity and model (registrations/TEMPLATE.md), and exploration
    rows name their session (audit-role.md), so later rounds do not depend on a record of this kind.
