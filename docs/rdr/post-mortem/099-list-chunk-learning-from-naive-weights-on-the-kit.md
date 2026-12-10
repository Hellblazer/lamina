# Post-Mortem: RDR-099 list-chunk learning from naive weights on the kit

## RDR Summary

RDR-099 asked whether the kit's KG14-shaped masking field learns list chunks from naive weights under its printed instar (KG14 eq 12): every one of the 205 ordered lists of up to four of five items recognized by its own chunk, in order, robust to noise, as the hand-built structured field is. The planned span runs and scorer (Phases 2 and 3, U0-U4 and GL0-GL3) were deferred, and the question was re-posed as a capability bar (lamina-fs7.22): recognized at least .99 with Wilson lower bound at least .95, order at least .99, noise 20 and 30 percent within 3 and 5 points of the structured field, seed 5 first and further seeds only on a pass.

## Implementation Status

Implemented, supervised, with engineered departures. The record is the section "Outcome of the capability work" in the RDR and `docs/masking-field/rdr-099/capability/`, at lamina 780b26b and the commit that adds this file.

Learning meets the bar on seeds 5, 6 and 7 (205 of 205, order 1.000, noise level with the structured field) from KG14's printed calibrated start (eq 8), with the printed identity reset driven by a teacher, fast commit, and an item-set eligibility rule read from working memory (f141f78). From the uniform random start the RDR first used, nothing met the bar: best 80 of 205. Without the eligibility rule, nothing met it from the calibrated start either: best 120 of 205. The later ablation (e7a2b8b) showed the start does not matter once the rule is in: the random start with the rule passes on all three seeds. Alpha 1.0 and fast commit are needed.

U0-U4 and GL0-GL3 were not scored; fs7.12 to fs7.18 close unrun.

## What Diverged from the Plan

- The question changed from scored span runs to a capability bar, after the ceiling result.
- The start changed from U[0, 2m_j] to KG14 eq 8, after the random start left chunks too weak ever to win (a57a28b). This is a criterion change, recorded with outcomes under both starts. The ablation later showed it was not needed for the pass: the missing piece was the eligibility rule, not the start.
- The learner gained parts the print does not give: alpha 1.0 (1,000 times the printed rate), fast commit, the reset's input form and its orienting-node constants, exponent 8, horizon 300, the working-memory threshold, and the item-set rule. Each is listed in the RDR with its evidence; several rest on one observation or a short pilot.
- Twelve rounds ran before the pass. Six learning mechanisms failed from the random start; three arms failed from the calibrated start.

## What Was Learned

- The printed instar is sufficient. Its teacher-forced fixed point separates orders with a wide margin at the readout (6cd1987), even though raw template overlap between two orders of a set differs by about .01. That check took one short run and redirected the work; it should have come before the mechanism rounds.
- Capture is a binding failure, not a law failure. A larger chunk can learn a shorter list's exact template, and then the masking field's preference for larger chunks lets it win many lists. The reset search is what moves lists off their own item set (204 of 205 on their set for plain learning, 169 with the reset).
- The item set a chunk may learn is readable from working memory: the active items at the end of presentation give the teacher's set on all 205 lists, threshold-insensitive over two orders of magnitude.
- The literature search found KG14 names the failure (the noisy filter problem) and prints its supervised remedy; it should have run before the first mechanism round.

## Drift Classification

| Category | Count | Examples | Preventable? |
| --- | --- | --- | --- |
| Unvalidated assumption | 2 | That a uniform random start was a fair stand-in for naive weights; that search on overlap could separate orders whose templates overlap to .01 | Yes: read the print's start and run the fixed-point ceiling first |
| Missing failure mode | 1 | A larger chunk binding a shorter list under the reset | Yes: a per-chunk tag-versus-size table on the first reset run |
| Scope underestimation | 1 | Twelve rounds and seven engineered parts to a pass | Partly |
| Deferred critical constraint | 1 | U0-U4 and GL0-GL3 never scored | Recorded, not prevented |

## Follow-ups

- lamina-0la: unchecked assumptions in MatchReset (dt times iota, lambda, vigilance), double-precision exp on the passing path, trial-level allocation, and seed 5 as the design seed. The ablations ran (e7a2b8b); left untested are the printed alpha over many passes and the pass without the reset or the rule.
- Unsupervised learning (no teacher identity) is not shown: plain learning from the calibrated start stays at 48 of 205.
