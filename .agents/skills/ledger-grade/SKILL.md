---
name: ledger-grade
description: Use when grading or regrading a Lamina results-ledger claim, or when LedgerTest reports missing grade or transcript evidence. Preserve independent blind gradings and archive evidence privately.
---

# Grade a Lamina ledger claim in Codex

Read [the shared ledger-grade workflow](../../../.claude/skills/ledger-grade/SKILL.md)
and the relevant sections of [the audit-role brief](../../../docs/ledger/audit-role.md).
The shared workflow defines the evidence, two blind grades, archive, and record.
The instructions below identify which parts apply to this Codex session.

- **Independent grader.** Follow the supplied brief and read the committed
  evidence it names. Recompute the result. Keep earlier grade cells, grade
  records, verdict-bearing commit subjects, and other graders' outputs out
  of context until your own verdict is written. Return that verdict to the
  coordinator. The coordinator handles archiving and ledger edits.
- **Coordinator.** The producer and the confirmation operator are ineligible
  to grade. Use the Claude result-auditor and a fresh Codex grader with the
  same brief and independent contexts. The shared workflow names the
  Claude-side dispatch and `scripts/codex-call` for the Codex grader.
  When dispatching to Claude from Codex, use the established Lamina handoff
  to arrange the result-auditor. If either grader is unavailable, report
  which independent verdict is missing.
- **Producer or confirmation operator.** Hand off the evidence to an eligible
  coordinator. If a grader requests clarification, provide the committed
  evidence without revealing another grader's verdict.

Use `scripts/audit-archive` for private transcripts and cite archived
line ranges with `audit:` URIs. Archive, publish, and update the ledger
only within the scope the user has authorized. Opening this skill or loading
the ledger hook supplies context for the workflow.
