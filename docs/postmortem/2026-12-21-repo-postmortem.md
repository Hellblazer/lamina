# Postmortem of the lamina work, RDR-093 to RDR-106

Written 2026-12-21. Status: third draft, after two critiques and a second audit by a different model family; uncommitted. The first draft was rejected by its critic on seven counts; the corrections are listed near the end.

## Why this was written

A second investigation of RDR-103 found that conclusions the repo had recorded as results did not have the support the record implied. This document reports an audit of the whole repo for the same kinds of failure, says which results are affected, and proposes changes to process and tools.

## Terms

lamina builds models of cortical circuits from published papers. An RDR is a research-design-review document, one per decision; each passes a gate (a structured critique) before it is accepted and gets a post-mortem when it closes. The results ledger (`docs/ledger/ledger.tsv`) lists each claimed result with a grade from A (confirmed on fresh draws) to E (not supported); its `detectable` column is meant to say whether the test could have seen the effect. A registration fixes a claim's scoring rule and seeds before its confirmation run. The result-auditor is the agent that grades. T1, T2 and T3 are the session scratch store, the project memory store and the indexed paper store.

The papers and their ports: KG14 (Kazerounian and Grossberg 2014) is a masking field, in which cells called list chunks each code a list of items and compete; masking is the inhibition one chunk puts on another. LIST PARSE (Grossberg and Pearson 2008, also G08) is a working memory with list chunks and a read-back, a top-down signal from chunk to memory. cARTWORD (Grossberg and Kazerounian 2011) and ARTWORD (Grossberg and Myers 2000, also GM00) model speech, with resonance between chunks and items; ARTPHONE (1997) is ARTWORD's predecessor. LAMINART models visual cortex. A hand-over is one chunk yielding to another over time, for example a chunk for a prefix yielding to the chunk for the longer list that contains it. The kit is the shared code the ports are built from. RDR-103 built a loop joining a KG14 chunk field to LIST PARSE's working memory; its criterion (c) tested for hand-over, and its Gap 1 and Gap 3 were two of the problems it set out to close.

## How the audit was done, and its limits

Eight audit seats (agents) worked in parallel and read-only. Each cited evidence for every finding and marked it verified (the seat read the evidence for the failure itself), exposed (the same weak practice was used, so the result is unsupported, but it was not shown to be wrong) or clean (checked and sound). Their counts are their own and overlap. A critic then checked the first draft of this document against the seats' full reports and checked its heaviest claims directly against the repo; those are marked "repo-checked" below. A second pass confirmed the corrections and found six further errors, which are fixed here without a third review.

The audit has the weaknesses it reports on. The seats were given the suspected failure classes in their brief, and two items in that brief were later shown wrong or unsupported, so the seats were told the hypothesis. Several seats built on round-2 reports without re-verifying them. Every seat and the critic are the same model family as the agents that produced the work, and this document was written by the session that ran much of that work. No finding here has been confirmed by a rerun unless stated. Two checks by a different model family followed. A Codex call answered 24 questions about the repo without seeing this document, the brief or the round-2 notes; it agreed on the countable claims and corrected five (the slow-class count, the same-day acceptance count, the attention harness, the RDR-099 baseline and the calibration field sizes), which are fixed here. A Codex session that did read the audit reports reconciled them against an earlier independent critique of the repo and the raw records; it found no refutation of the main concerns and corrected the account of RDR-103's late lead. Neither check reran an experiment. Codex also reported three things no seat found: the README's cARTWORD run time does not follow from the cited benchmark, the LAMINART capability README still lists attention as met against a ledger grade of E, and RDR-103 attributes a settled recognition measure to RDR-102, which used first crossing.

## What is sound

Printed constants cited in line comments match the page. All 156 paper-citation lines in `src/main` were compared with page images by one reader, and every value equals the printed value; 147 citations are correct in full. Javadoc citations and the protocol constants in `src/test` were not audited.

Several ports were checked against page images. The LIST PARSE Fig 13 test has read the figure from a page image since 2026-12-05, records its scale (chunk activity near 1e-7), and asserts the transfer of chunks 2 to 5 in the default build. cARTWORD measured its time unit from its own traces. Checks in early December rendered pages and found three material transcription errors.

Some machine rules hold. Commit 598b185 downgraded six headline "Met" claims to "In sample" or "Partly met", defined "Met" as grade A only, and made the build fail otherwise. The registration test enforces that a rule's commit precedes its data, and the one registration made honours the reserved confirmation seeds. Gate findings are tracked to beads. RDR-105 withdrew a kit change at the gate before any code. The result-auditor graded RDR-103's negative D, correctly.

RDR-096 step 0 runs null, positive and power controls through one scorer. The lightness and filling-in gates run ablations that must fail. The junction between LAMINART and filling-in was declared open and probed. Two negatives had a rule declared before the runs and a control showing the readout could see success.

RDR-096, 104 and 105 have no verified failure in their headline results. Each has a lesser issue: RDR-104 loosened a tolerance at close and disclosed it, RDR-096 stated mechanisms from single runs and corrected them by erratum, and RDR-105 cites its fixes by blob ids.

The post-mortems are candid, and most changes made after data are disclosed somewhere in the record.

## What went wrong

### Sources were read as extracted text

None of the 25 research records written before RDR-103's spikes records a page view; all came from indexed text or other repo documents. One record says no sentence covers LIST PARSE's Figs 12 and 13. The index holds the paper's "resonant transfer" sentence and marks Fig 13 as an image not indexed as text, and the repo's own Fig 13 test already asserted that transfer. Round 2 looked at pages and reports that cARTWORD's Figs 3 and 6 show a one-item chunk replaced by the three-item chunk containing it, and that a "damaged subscript" in ARTWORD was a fault in the text layer. Those two are round-2 readings by one seat.

Seventeen motor constants carry the tag `engineering: printed value, page not in the indexed text`. This audit checked eleven against the page images and found each printed there. The page was not consulted when the tags were written, though an earlier extract records those pages as rendered.

The practice was instructed. The research agents' definitions say never to read PDFs from disk, and two memory rules say to use the index and trust it. The PDF tool also cannot open the paper store. The page checks that worked in early December were never made a required step.

### Terms were joined across papers without checking scale, units or conditions

No paper specifies the RDR-103 loop. KG14 itself says it has no top-down signal and that embedding the masking field in a resonant hierarchy "remains to be carried out"; RDR-103 does not record that. The ledger noted on 2026-12-16 that KG14 prints its gates on the bottom-up pathways while the build gates chunk self-excitation, and said the miss is the build's departure until shown otherwise.

The assembly seat counted 20 junctions between papers: 6 verified mismatched, 6 exposed, 8 clean. Of the six, five were verified by arithmetic or by reading the code, among them the masking constant's use outside its calibration conditions, whose effect is exposed; the time base was verified only as an undeclared mapping.

LIST PARSE's read-back signal is graded only between about 4.8e-7 and 2.1e-6. It is applied to KG14 chunk activity, which is near .01 for bystanders, .21 to .25 at the gated plateau and above .7 for winners, so it acts as a step. This entered in RDR-102. The store-and-recall README records it as "a step for any c the field produces" under a heading that attributes it to the print (repo-checked). The scale problem was fixed at the learning step and left at the read-back. RDR-103's Alternative 3 states the symptom and rejects a threshold to stay comparable with RDR-102.

KG14's item-gate constants were reused for the per-chunk gate. Computed from the constants for an isolated gate, it rests at .93 for item signals near .006 and at .045 to .006 for chunk levels of .25 to .7; a dynamic run gives .046 to .061. ARTWORD's thresholded form would give about .44 at .25. The RDR rescaled the signal for the per-item gate and not for this one.

The masking constant was calibrated at no more than 205 chunks without the per-chunk gate and used at 1,236 chunks with it. The repo had measured that it depends on field size, and a size-normalized form exists in the code and was not used. The bottom-up gain was calibrated with gates and the masking form off and used with both on; a code reviewer noticed and it was filed as a minor documentation point. It is not minor: the gain study's own record shows 56 of 80 lists recognized in the circuit the gain was calibrated in and 0 of 80 at the same readout in the full gated loop. Of 17 calibrated constants, the seat marks 3 verified, 7 exposed and 7 clean. Nothing fails when a calibrated constant is used outside its conditions.

The time base was joined by declaration. LIST PARSE runs at 100 ms per unit, cARTWORD at 10 ms per unit (fitted), and KG14 states none. In the joined run items arrive every 5 units, 3.3 times KG14's calibration interval.

A resting level was quoted as general. The .21 to .25 plateau holds on the six-item study field; the same calculation gives .08 to .09 on the 205-chunk field and .13 to .14 on the 516-chunk field the paper's own list cap gives. The study field also includes lists of five, which the paper's field does not. The calculation behind it fits one constant to an ungated level and lists roots without their stability, and the RDR-103 post-mortem calls it an analytic fixed point. Round 2 found that points reported as held states in the cARTWORD port are mostly unstable.

No cross-paper junction goes through the kit's `Projection`; each is a hand-written coupling. The structure test's rule that one layer writes each state, and its rule that the shunting form appears only in the kernel, do not see these couplings (repo-checked). `ResonantList` writes KG14's chunk activity at two sites and LIST PARSE's layer 6 at a third, and `ListRecall` and `ListStore` did the same from RDR-102.

### Negative results were recorded without showing the test could see the effect

Of 18 negative results in the RDRs, 9 are verified unsupported, 7 exposed and 2 clean; 6 of the 9 lack a positive control, and the others fail on a changed criterion or a broken evidence chain. A wider inventory of 38 negative claims gives 8 verified, 20 exposed and 10 clean.

RDR-103's no-hand-over result read out 10 units after the final onset. In the eight pairs where the shorter chunk led at onset, the longer chunk first leads at 44 to 48 units; in six of the other nine it leads at 3.4 to 3.7 units, and three never lead. A first lead is not a sustained one: by 60 units the longer chunk had held its lead for five units in 2 of those 8 pairs. So the +10 readout could not see a late lead, and the records do not show that a later readout would have found a hand-over: the follow-up's own score says no interval qualified, and in one traced pair inhibition on the longer chunk is about 99 times its excitation. Its scorer's .2 floor sits beside the study field's gated plateau, and the floor was added by a gate round's own fix. A run on 2026-12-16 showed no chunk leading at +10 in 16 of 17 pairs, and the rule kept +10. Two critics raised it and both findings were answered with wording. RDR-103's control condition C0 is zero in all 136 rows by construction. Three controls its README specifies (reversed order, no unlearned rows, a source split) are absent from the second probe grid. That grid's zero successes per 40 drawn pairs counts the 23 pairs that failed the screen as zero yield, though they were never tested; 17 of 40 passed.

The cARTWORD transfer probe did not pose the paper's case. It was copied in from session scratch without a rerun and its code is not in the tree. The cARTWORD capability README cites the paper's Fig 3 as a prefix chunk replaced by its superset in one section and says the print has no route for transfer in another.

In RDR-099 the untrained structured field already scores 205 of 205, so the original bar could not register learning; the RDR says that bar was not met. The test was then posed on starts that do not recognize. From a random start plain learning reached 80 of 205; from a calibrated start, which itself recognizes 39, it reached 48; the supervised learner with an added eligibility rule reached 205 on three seeds, and an ablation showed that pass holds from the random start too. So the claim that stands is for the engineered learner, and the original question about the printed learning laws was left unscored. RDR-102's finding that read-back at full strength destroys replay was measured with the read-back signal at .999999 from the first step, against about .001 in the paper's regime.

### Rules and criteria moved after the data

Changed criteria and after-the-fact explanations are the largest verified class in the RDR audit (22 rows). Of 57 study directories with their own rule file, 7 committed the rule before the data, 43 committed them together and 7 committed the data first. The seat lists 12 substantive criterion changes made after data. RDR-103's criterion (c) was revised three to five times depending on what is counted, two of them at the gate before acceptance. RDR-098's bar changed after the first data; it was closed by override and its reading was changed to "not found" 27 minutes later. Headline "Met" claims were written at RDR close on in-sample data and corrected 3 to 13 days later.

RDR-103's scored grid ran on the seeds used to set its calibrated gain and probe pairs. RDR-099 developed on seed 5 and confirmed on seeds 5 to 7. An RDR-103 design decision was marked verified from an open-loop spike for the closed loop, and corrected only in the post-mortem.

RDR-103 was drafted, spiked five times, gated three times and accepted in 4 hours 9 minutes. RDR-100 was accepted in 3 minutes. Eleven of the 14 RDRs were accepted the day they were created by their own frontmatter dates, and 13 of 14 by local commit dates.

### The record does not hold the evidence

Of 176 ledger rows, 162 have an empty evidence cell and all 176 have an empty `detectable` cell (repo-checked). There are no ledger rows for RDR-104 to 106 or for RDR-103's first criterion and Gap 1 check.

Evidence chains are broken for 13 of the 84 audited claims and absent for 6. RDR-099's manifests declare 42 and 463 record files and 2 and 23 are committed; the omission is disclosed, and the repo's verifier refuses both sets. Claims cite untracked logs, session scratch and T1 entries. RDR-105 cites its fixes by blob ids. RDR-094's agreement with the legacy classes cannot be rerun because they were deleted. Nine harnesses are untracked; these are round 2's in-progress files.

Sixty committed harnesses have a `main` and no test method, and nine more are untracked. Forty-three classes carry the slow tag and CI runs none of them (repo-checked). The harness for RDR-095's attention negative has one parameterized test, which asserts only that the runs converge and compares nothing with the paper. The LIST PARSE Fig 13 test has ten disabled cases holding the figure's magnitudes, ramp, ratios and the chunk 6 transfer. The KG14 Fig 8 gate was disabled at port, and no KG14 figure is asserted in the default build. None of the 73 Python scoring scripts has a test. One fidelity test derives its expected value from the implemented law.

### Corrections did not reach the places that state the claim

RDR-095 still states, unmarked, a transition that the ledger calls retracted; the RDR-096 erratum withdraws the mechanism statements in general and does not name it, and a promised erratum was not written. RDR-101 still uses a withdrawn result as evidence at one place while correcting it at another, and its deferral reason contradicts the ledger and the README. Two T2 records still say "spread closed". The RDR index shows RDR-102 to 106 as Draft or Accepted. A misattributed reference in `Kg14Gates.java` passed a code review, a critic and a test validator, and then appeared in the stack specification as a paper not held.

### Results passed between agents without a rerun

Results were relayed between sessions and agents and recorded before anyone reran them. Examples: a count pushed and corrected eight minutes later; a wrong premise in a brief carried into the seats that received it; a mail saying a bead was closed when the tracker had refused. The same happened in this audit and in round 2, where one seat's explanation was more than once relayed as a finding and refuted by the next run.

### Review came late, saw little, and could not block

Every RDR is marked `reviewed-by: self`. RDR-100 was accepted without a gate and its status was set by hand (repo-checked). All nine RDR-103 result reviews that were timed came after the result was committed. RDR-094 and RDR-103 closed after critique fixes with no confirmation run, and RDR-103's first close critique returned not-justified. The registration's record of who graded names the orchestrating session, so the separation of producer and grader rests on a label.

The gate's critic is briefed with the RDR and its T2 records and not the sources. The gate rules say a citation error is never a ship-blocker.

On 2026-12-16 the ledger listed RDR-103's negative as its second least-trusted result, named the early readout, the floor and the missing trace, and named the cheapest check. RDR-103 closed five days later with the row still graded D (repo-checked). At that commit a second ledger file, `current-grades.tsv`, grades the same row E for a reason that was already out of date, and the ledger's statement that no time course was traced conflicts with its own usage log. No bead was filed for the check. Gate findings become beads and ledger findings do not.

The checks on records test that a record exists and is well formed. The provenance check accepts `engineering:` followed by any text, and 240 of 414 tags are of that kind (repo-checked); it skips javadoc, names no paper, and cannot tell apart open-reading ids that collide across RDRs.

RDR-100 files any disagreement between print and figure as a finding, forbids further lever searches, and says closed RDRs are not re-scored. Nothing requires a units and amplitude check first. The KG14 Fig 6A miss it rests on is exposed: a linear-regime model in a scratch script puts the port 3.3 times above the figure at three times, so a time-constant or drive-scale error is plausible and untested. The size-ratio miss does not depend on this.

## What round 2 has and has not shown

Round 2 is the investigation that prompted this audit. Its harnesses and outputs are untracked and its results are reported by the sessions that ran them. They are listed here as leads, not findings.

The round-1 note judged that ARTWORD does not reproduce its figures, from integrations with rates read per millisecond. ARTPHONE was first tested in round 2: it fails at per-millisecond rates, its Fig 10 reproduces qualitatively at 10 to 20 ms per model time unit with two unprinted quantities fitted, and its other figures partly. ARTWORD's plots suggest about 10 ms per unit by one seat's derivation. A second, independent port of ARTWORD tried 1, 3 and 10 ms per unit on Figs 9 to 11 and found no setting that gives the printed time course; it reproduced the open and closed loop contrast only in a narrow band and did not reproduce the hand-over figure. A sweep of 672 settings of time unit, reading, weight and amplitude on that port then found none that gives the hand-over figure's two-edged window: at about 10 ms per unit the open-loop timing matches the plot, and an ignited chunk still latches under every reading. The indexed text of the 1999 report reads one weight as 1.2 where the preprint reads 12; the seat that read the page images records 12 in both. Neither paper's reproduction is established either way.

The session that owns the resonance runs reports that in the cARTWORD port, cutting either the incumbent's bottom-up input or its masking on the newcomer produces a hand-over in every trial at two of three onsets, and neither produces none. If that holds when committed and rerun, it is the first positive control for a hand-over scorer in the repo. It is on a different circuit from RDR-103's.

## Results that should not be relied on until rechecked

Three seats ranked weak claims. Two of them, the RDR-claims and experiments seats, put the same two claims first, and the brief had named both as examples, so that agreement is not independent. The negatives seat ranked only claims it marked exposed and leads with KG14 Fig 6A and LIST PARSE's perseveration. Below the top the lists differ. The merged list below takes each seat's top items in turn.

1. RDR-103 criterion (c), no hand-over; and its control C0.
2. cARTWORD, no resonant transfer in 36 conditions, which is also the premise of RDR-103's Gap 3.
3. KG14 Figs 6 to 8 do not reproduce at any gains: the record is a finite search (1,276 points screened, 462 taken forward, none meeting selection) and supports only "none in the searched grid". RDR-100's decision rests on the wider statement.
4. RDR-099, learns a chunk for each list.
5. RDR-098, "spread closed" and "the reproduction question is answered"; LAMINART figures not reproduced.
6. LAMINART capability bar met at K = 2; the attention negatives of RDR-095 and RDR-097.
7. LIST PARSE, the printed model recalls every list: the run behind it used the engineered motor, with four constants changed. That the printed motor perseverates is confirmed by its own record (300 of 300 lists); only the explanation of why is unsupported.
8. RDR-102, read-back at full strength destroys replay; its confidence bound computed per list and not per draw.
9. KG14 fails at 2,080 chunks and above, run without the balanced weights the paper says it used. The seats disagree here: one marks the fixed-gain result clean.
10. Lightness misses three or four anchoring effects (one interval's upper bound is .1007 against a .1 criterion), with its parameter table paired from garbled text; filling-in's boundary scale; KG14 and LIST PARSE learn too slowly; LIST PARSE's rate constant fitted at ten times the print.

The RDR-claims seat and the negatives seat each give a specific test for the items on their own lists. The LAMINART V2 runaway verdict is robust to the kernel-scale reading if the response is monotone.

## What a second audit by Codex added

After this document was checked, six blind Codex audits covered the same ground: RDR claims, negative results, experiments, assemblies, provenance and process. Codex was not shown this document or the seats' brief and was given no list of suspected failures. It could not see the papers. Six comparison seats then set each Codex report against ours and checked disagreements against the repo; they checked part of each report, and the rest is unchecked.

The two audits agree on most record facts. Where they disagreed on a verdict, Codex was more often right, and the usual reason was that our seat had accepted a record's description of itself where Codex opened the raw file. Our seats were wrong in calling these clean or absent: the RDR-104 digest pinning, an RDR-098 guard, the masking-field paper's "misprints" attribution, the cARTWORD random-noise result, the RDR-102 per-list confidence bound, the ordering of rule and data in RDR-096 and in one latency scorer, the claim that CI runs no figure test (the cARTWORD figure tests run), and the existence of a printed-motor LIST PARSE record. Codex was wrong on an RDR-095 margin, a seed range, one test's score and one ratio's rounding.

Findings Codex made that this document lacked, each confirmed against the repo by a comparison seat:

- RDR-094 describes the perfect serial recall as the printed LIST PARSE model's. The run used the engineered motor. Our provenance seat had this and the synthesis dropped it.
- In single precision the item transmitters in the RDR-103 store can stay at exactly 1 at the production step, so the gate does not deplete. The repo compensated the same loss for the outstar increments and not for this update.
- Exact replay is cued with the committed target chunk and bypasses the read-back gates for 15 units, so it does not show recognition followed by replay.
- RDR-098's post-mortem says no setting meets one attention criterion while its outcome file shows four that do, and it says both that every setting holds a stable state and that the same settings have no stability verdict.
- RDR-101's deferral says the working LAMINART setting meets all four capability criteria; the rescore file had already moved two of them to undecided.
- The project overview still says storage works only with top-down input left out, against the 300 of 300 closed-loop replay.
- Two ledger rows understate their own data, one ledger row says the figure tests are slow-tagged when they are not, and the lightness shortcut's gain has a limited reachable range that no record compares with its inputs.
- The LIST PARSE performance harness applies its cue 5 units late, and the provenance check misses literals written with underscores or in hex.

Codex findings not yet checked by anyone include RDR-093's 163 figure matches following tolerance changes and regenerated expectations, RDR-097 reading an unstable state as converged, and KG14's chosen gains missing the digitized activity scale by four orders of magnitude.

Codex infers causes this document did not name: a component's calibration treated as the assembled system's; an engineering workaround taken as evidence that the workaround is necessary; observation times fixed before the dynamics were understood; a small rate at the stopping time read as stability; and "Implemented" standing for four different outcomes. It also credits the repo with a habit of real correction and lists eight. It did not name text-only reading or self-review, neither of which it could see from the repo.

## Where the seats disagree

The fixed-gain KG14 result past 205 chunks is clean to one seat and unsupported to two. The cARTWORD probe's code is "never committed" to one seat and "deleted" to two. RDR-102's bar was declared 11 minutes before its first run, which one seat marks clean; another notes the RDR document was written in the commit that recorded the result. The one registration is clean to one seat and exposed to another, because the grader's identity rests on a label. Counts of the revisions to criterion (c) run from three to five, depending on whether gate-round changes are counted.

## Causes

Sources were read through a text index, and an absence in the index was treated as an absence in the paper.

Terms and constants were moved between models and conditions with no record of the range, unit or condition they were built for, and no check where they were joined.

A result could be recorded, positive or negative, without a rule fixed beforehand, and a negative without a control showing the test could see the effect.

Criteria could change after data without the outcome under the old criterion being stated.

A recorded number did not have to resolve to a committed run, and a correction did not have to reach every place that states the claim.

No check reads the evidence a claim rests on, and the one audit that did had no way to hold a close.

Under all of these, the producer reviewed and graded its own work: one session, one model family, `reviewed-by: self` throughout, critics briefed with the hypothesis and without the sources. The reproducibility literature reports that model graders prefer their own family's output, that models agree with a hypothesis they are handed, and that an auditor with the write-up alone does much worse than one with logs and code. The rate of work, with most RDRs accepted the day they were drafted, left no room for an independent check.

## Remediation

The repo has most of the needed practices in some form. The failures happened where a practice was not applied or does not reach. Instructions alone did not prevent them: the look-first skill, the integration skill and the expectations rule were all in place. So each proposal below is a check a machine can run, ordered by how early it would have caught the failures counted above. The seats rank them differently: the tools seat puts the close check first, the practice seat the page-image check.

### First

Every claim that closes or negates an RDR is registered before its run, using the registration path that exists. Required fields are the readout time and a committed trace showing when the event first appears; a positive control through the same scorer in the same window; the threshold and the resting level under the run's own conditions; the conditions the constants were calibrated under; the expected outcome; and the seeds, with tuning seeds excluded. The existing ancestry test already fails if the rule does not precede the data.

A close test over RDRs requires a structured outcome table in each post-mortem. Each negative in it must cite a ledger row graded C or better or be labelled not yet understood with an open bead. Each of the 85 rows graded C, D or E must have `detectable` filled and a bead for its cheapest check. Every named harness must be tracked. Every accepted RDR must have a gate record or a named waiver. Each criterion changed after acceptance must appear in a table giving the old and new wording, the data seen before the change, and the outcome under each. A ledger row graded D or E opens its bead when it is written.

A research record cannot be classified verified for a claim about a figure, a table, a typeset equation or an absence unless it has a page-view field naming the page image looked at. The gate's assumption audit treats such a claim without the field as high risk. A lint flags any record that cites a figure whose index entry says it is an image not indexed as text. The agent definitions and the two memory rules are reworded to match; that part is advice and ships with the check.

### What the first remediation commit built

Commit c845e52 built part of the three checks above, and less than this section describes. The limits are stated in `docs/rdr/close/README.md` and `docs/junctions/README.md`.

The close test (`RdrCloseTest`) checks the seven rules on every closed RDR. It records the 192 violations that existed when it was written, and RDR-103's 22 lines are among them, so it does not refuse the RDR-103 close; it would refuse a new close with the same gaps. It applies the negative rule only to rows the author labels negative or not met, so a negative written up as partly met passes, and RDR-103 closed as partly implemented. It accepts a waiver phrase written by the author as a gate record, so RDR-100's acceptance passes.

The junction test (`JunctionStructureTest`) requires a declared row for each of the 10 classes that join two circuits and lists writes into another circuit's state. It does not measure an operating range, compare a graded band with one, or require a time-base mapping. A new junction passes once its author writes a row with any status, so the RDR-102 read-back would have passed it with a row. No row is marked matched; 13 are marked mismatched.

The page-view test (`ResearchFindingTest`) reads the RDR files only. The three text-only readings this report names are in project memory and in the donor note, which it does not read. Registration of closing claims is not built.

### Next

A junction test finds any class that imports two circuit packages and requires a junction declaration for it. The operating range of each upstream state is measured in a short run, and the test fails when a signal function's graded band does not overlap it, unless the junction is declared a switch with a cited reason. Each protocol declares its time base and a join without a mapping fails. Calibrated constants carry their conditions as data, and construction outside them needs a named waiver. The structure test's two rules are extended to writes made outside a layer. Had the range measurement existed, this test would have failed on the read-back at its first commit in RDR-102; the part built so far would not have (see "What the first remediation commit built").

A figure registry lists each paper figure a port claims or disclaims. Any "does not reproduce" statement anywhere under `docs/` must cite a row, and a not-reproduced row needs a written derivation of the paper's time unit and input amplitude, runs at each candidate unit and at half the step, and a second implementation. RDR-100's rule against further searches and re-scoring applies only once a row meets this.

A source table gives each paper's edition and page convention. Provenance tags become keys that resolve in it and name what is cited: equation, table, figure or prose. A printed-constants table per paper is transcribed from page images and compared with the code in both directions. An engineering reason may not say "printed" or name a paper. Open-reading ids carry their RDR number. The scan covers javadoc and the constants in `src/test`. Page images are kept outside git by hash.

A derived number is labelled verified only when the record names a second run file that recomputes it, and a claimed held state is reported with its stability. Whether the second computation was blind cannot be checked by a machine.

An errata test fails when a claim the ledger marks retracted is stated unmarked in an RDR. The RDR index and the T2 close reason are regenerated at close.

Raw run output is stored by content hash outside git, as the audit archive does, so a recorded number resolves to a run. The record verifier runs on every committed manifest. Each Python scorer gets a synthetic-input test in CI. Each recorded result names the test that protects it.

A grader of a different model family is used for closes and for negatives, through the existing Codex call. The gate brief should give the critic sources, traces and code and withhold the hypothesis, and the gate should be able to block on a citation error; both are changes to the plugin that owns the gate, outside this repo.

A scheduled slow run on the lab hosts guards against rot. It would not have caught the failures above.

### Not proposed

Converting the kit to a model-description language, or a units library in the integration loop: a rate per millisecond and a rate per ten milliseconds have the same dimension, so neither would have caught the time-unit question. Full double extraction of every paper: the evidence, read at second hand, is that one reader plus a check against the page does about as well.

## Corrections to the first draft

The first draft reported the cARTWORD positive control as a finding that validated RDR-103's scorer; it is an uncommitted round-2 result on a different circuit. It said ARTWORD's time unit was established by two readings and that ARTPHONE reproduced most of its figures; neither is so. It listed LIST PARSE's 1e-7 scale as a claim that fell and described the Fig 13 test as lacking the chunk transfer, when the repo held both from a page image. It called commit 598b185 a rewording, when it is a correction backed by a build rule. It called three RDRs clean on every count. It presented computed gate levels and a field-specific plateau as general. It proposed rewording agent definitions as the remedy for text-only reading, which is advice. It omitted the largest verified class from its causes.

## Not covered

The audits did not read 33 of the 36 gate critiques, the sessions before 2026-12-14, RDR-101 in full, the LAMINART RDR-097, 098 and 101 records in depth, javadoc citations or `src/test` constants. No audit seat re-verified round 2's content. The list of weak claims says what is unsupported; it does not say which are wrong. The cost of each proposed check is estimated only roughly, in the tools seat's report.

## Sources

Seat reports are in T2 project `dyad`: `postmortem-rdr-claims-1` to `-4`, `postmortem-negatives-1` and `-2`, `postmortem-provenance-1` and `-2`, `postmortem-experiments-1` to `-3`, `postmortem-assembly-1` and `-2`, `postmortem-process-1` to `-3`, `postmortem-tools-1` to `-3`, `postmortem-practice-1` and `-2`, and the brief as `postmortem-brief`. Round-2 reports are `resonance-inv2-*` in the same project. The round-1 research note is `docs/research/laminar/resonance-donors.md`. The review of the hand-over probes is T2 `ART_seminar/lamina-chunk-handover-probes-carpenter-review`. The resonance session's run notes are outside the repo and uncommitted.
