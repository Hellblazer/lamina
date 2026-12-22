---
name: look-first
description: Use before writing a criterion, a scoring rule, a harness, a control or a review brief for any circuit behaviour, before recording a negative result, and before a long run whose outcome will be scored. Requires one observed trace of the behaviour first.
---

# Look first

A criterion is written about a behaviour that has been seen. Until one trace exists, there is nothing to score.

## Before any criterion, harness or control

1. Pick one small case: one list, one pair, one stimulus, one seed.
2. Record the time course of the state the claim is about, from the production class, at a resolution that shows
   the event: the cells, their gates, their inputs. Use a null-default observer on the production path; do not
   copy the integration loop.
3. Read it. Say in two or three sentences what happens and when. If the behaviour is absent, say which term holds
   it back, from the trace.
4. Commit the trace beside the document that will cite it.

Only then write the bar, and write it about what the trace showed: the time to read, the floor, the cells.

## Before recording a negative

A miss is presumed to be this project's code or protocol. It is recorded as "not yet understood" until:

- a trace shows the mechanism down to a term, and
- a control that changes only that term changes the outcome.

A control must be able to produce the event. An arm with no input, or a bound that cannot be exceeded, shows
nothing.

## Before a bar is scored

- The untrained or ablated circuit is run on the same bar first. If it passes, the bar is discarded.
- The data that chose a constant are not the data that score it.
- The bar is committed before the run. A bar changed after a result makes the new result a post-hoc reading; the
  result of record is the one under the first bar.

## Grades

The session that produced a result does not grade it. The `result-auditor` agent does, into
`docs/ledger/ledger.tsv`. A scoreboard row says "Met" only when its ledger rows are graded A; `LedgerTest` fails
the build otherwise.
