round: 1
grader: result-auditor
grading-record: T2 lamina/ledger-grade-r093-05-2026-12-17
grade: A
model: claude
date: 2026-12-17

The three conditions of RDR-106 item 8 pass on the committed records: the registration passes what RegistrationTest checks
(seed hash, selection order over 1000000-1000999, commit order, range size), section 2 approved w2a-det at 134e4f6 before any
confirmation data, and round 1 (3112c0f) passed 100 of 100 with the audit role's run record (P = 0.9^100 = 2.656e-05 at
alpha/K = 0.025). Defects that do not change the grade are in the grading record: the run record's code commit is copied
text, the vault's producer-session check cannot fail while exploration rows say "unknown", and the run record's session
field is a label, not the session name.
