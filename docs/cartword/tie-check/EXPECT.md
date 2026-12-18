# Tie check for r093-05: does a rounding-sized bias change the winner?

Written before any data (bead lamina-htl). The harness is built by i571 to the brief in T2 lamina/paired-bias-split-2026-12-17 and
reviewed before it runs.

## Question

The ledger's second reading of "cARTWORD: deterministic noise restores the word, 150 of 150" (docs/ledger/README.md:320) grades it E
as worded: a pass that a relative bias of 1e-6 removes may rest on a near-tie between the two word chunks, broken by rounding. Its
settling run is a paired bias of +1e-7 and -1e-7 at the default; different winners under the two signs mean a tie broken by rounding.
Registration r093-05-w2a-det confirmed 100 of 100 on fresh draws, but under the same arithmetic, so it does not answer this.

## Design

The W2a-det trials at the 150 exploration positions 0 to 149 of stream W2DET (never the reserved range 1000000 to 1000999), scored with
the registered rule (CartwordConfirm: restored and perceived in order at the readout, production setting). Each trial runs at four
values of eps, a relative excess of the deterministic noise input to one middle item: 0; +1e-7 on the rival word's middle item;
-1e-7, meaning 1e-7 on the word's own middle item; and +1e-6 on the rival's. 1e-7 is about the FP32 rounding of a single value (unit
roundoff 6e-8).

For each trial the winner is read at a fixed point: the first whole-ms sample at which the presented final item is above the percept
threshold and the largest chunk is above gamma_L. The harness records that chunk (the argmax) and the word's chunk minus the rival's
there, or -1 and NA when no such sample exists; nothing is substituted from the end of the run. The registered W2a pass is scored
unchanged beside it. A tie trial is one whose winner, so defined, differs between +1e-7 and -1e-7, or whose pass differs between them.

## Control

At eps 0 every trial passes, 150 of 150, as the exploration recorded, and the pass vector equals CartwordConfirm's on the same
positions. If not, nothing else is read.

## Expectations

- E1. At most 5 of the 150 trials are tie trials.
- E2. At +1e-7 (the sign against the word) more than 135 of 150 trials pass, that is, more than the registered 90 percent.
- E3. At +1e-6 the pass count falls below 150, as the recorded 1e-6 reading (43 of 50 on its own trial set) implies. This is a
  consistency check on the harness, not a test of the claim.

## What each outcome means for the grade

If E1 and E2 hold, the claim's pass is not a rounding artefact at the scale of rounding, and the second reading's E does not apply as
worded; the claim is still fragile at 1e-6, which the grade file must say. If E2 fails, the registered claim (more than 90 percent pass)
does not survive a rounding-sized bias, and the row cannot stay A. If E1 fails but E2 holds, the pass rate survives while individual
trials are ties; the graders decide what that does to the wording. The grade itself is set by the ledger-grade skill's two graders,
with README:320 and this result in both briefs, not by the session that ran the check.

## Limits

One step size (the production dt). The bias is applied to the deterministic noise only, on one item. The thresholds 5 and 135 are
conventions; 135 is the registration's own 90 percent.

## Amendment, 2026-12-17, before any data

The first version defined a tie trial by "the winning chunk at the readout". The readout is an existence test (at some whole ms the
word's chunk leads with the final item perceived), so it has no single winner. i571 proposed the first-qualifying-sample rule above
while building the harness; it is adopted before any trial has run, and a differing pass is added to the tie rule.
