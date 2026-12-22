# Resonance between list chunks and working memory: what each published loop needs as a whole

Research note, 2026-12-21. It follows RDR-103, whose loop between KG14's list chunks and LIST PARSE's working memory still recalls
lists and makes a cued chunk depend on the row read back into working memory, but does not raise a matched chunk and does not hand
over from one chunk to a longer one.

The earlier survey for RDR-103 chose parts from several papers. This note takes each published loop as a unit and asks what it needs,
jointly, to resonate, to end a resonance and to hand over. It then checks each requirement against KG14's field and the kit.

The sections up to "Results of the checks" come from reading the indexed papers and the repository, from hand calculation of equilibria,
and from a few scratch calculations named where they are used. They were written before any run and are kept as written, with a pointer
wherever a later run changed the statement. "Round 2" reports the runs and the second reading of the papers that followed, and "What
follows" is rewritten from them. Nothing in this note is graded for the results ledger. The first reading gives equation and figure
numbers without pages; round 2 gives pages where a reader reported them. Each statement about a paper is marked "inferred" where the
reading that produced it marked it so.

## Terms

GM00 is ARTWORD (Grossberg and Myers 2000). GK11 is cARTWORD (Grossberg and Kazerounian 2011). G08 is LIST PARSE (Grossberg and
Pearson 2008). KG14 is Kazerounian and Grossberg 2014. CG87 is the masking field paper (Cohen and Grossberg 1987).

A chunk is a cell that codes a list of items. It holds itself when its own recurrent excitation keeps it active with no bottom-up
input. The read-back is the signal from chunks down into working memory. A habituative gate is a transmitter that is used up by the
signal it multiplies and recovers slowly; z_J is the gate of chunk J and Z^X is the gate of an item on the bottom-up path. f1 is G08's
signal function on the read-back. g_X is lamina's calibrated gain on the bottom-up path. u+ is GM00's chunk output: activity above an
output threshold. A positive control is a condition known to produce the effect, run through the same scoring, to show the scoring
can see it. Vigilance is ART's threshold on the match between a top-down expectation and the input; a match below it triggers a reset.

## What RDR-103 built and measured

The loop joins KG14's chunk cells (eq 6, self-excitation `R D |J| f(c_J)`, printed with no gate) to LIST PARSE's working memory through
G08's read-back term (eq 3). It adds two habituative gate variables in the form of GM00 eq A5 and GK11 eqs 18 and 19, with KG14's
constants, acting in three places: z_J on the chunk's self-excitation and on its read-back, and Z^X on the bottom-up path.

The check of RDR-103's first gap (`docs/list-resonance/gap1/`) cued each of 35 chunks twice, on seeds 11 and 12: once with its own
read-back row and once with another chunk's row swapped in. It did not load working memory by presenting another list, and the chunk
is driven by the cue, not by presented items. The end levels below are means over each seed's cues.

| Arm | Cues where the chunk changes | End level, own row | End level, other row |
| --- | --- | --- | --- |
| Loop open | 0 of 35 | .96 | .96 |
| Loop closed, no gates | 35 of 35 (own higher in 32) | .96 | .94 |
| Loop closed, gates on | 35 of 35 (own higher in 35) | .23 | -.99 and -1.19 |

Per cue the spread is wide. On seed 11 with gates on, the other-row end level runs from -1.65 to .25, and the smallest difference
between own row and other row is 1.9e-4 on both seeds.

With the gates held open one at a time (seed 11 only, 17 cues), holding z_J at 1 returns the chunk to .956, and holding Z^X or the
read-back's gate at 1 leaves it at .232 or .233. So the fall from .96 to .23 is attributed to z_J on self-excitation by difference;
no arm isolates it. With gates on and the loop open the chunk ends at .229.

## Why the gated chunk sits near .23 and the loop does not raise it

The chunk. KG14 states that its networks do "not include top-down interactions from a higher processing level to a lower one" (section
8.6) and that embedding them in a resonant hierarchy like cARTWORD "remains to be carried out" (section 9). Its self-excitation is a
choice latch: past .2 it drives the chosen cell to its maximum and quenches the rest of the field. In the paper a chunk ends only by
the supervised reset or when the trial ends. Ungated, the chunk sits at .96 with .04 of headroom in its shunting term, so no input can
raise it much.

The gate on that latch. With z_J at its equilibrium, an isolated chunk of 2 to 6 items settles at .34 to .56 if its masking of itself
is left out (`docs/list-resonance/gap1/fixed-point.txt`). KG14's masking includes the chunk itself (`Kg14Selection.java:108`), at the
masking strength RDR-094 calibrated (`Kg14Params.java:43`). With that term the equilibrium is .21 to .25 for the sizes on the study
field, which holds lists of 1 to 5 items. A scratch simulation of the gated chunk alone gives .21, .23 and .25 for sizes 2, 3 and 5,
and the gated loop-open arm gives .210 to .248. No constant beyond RDR-094's calibration is needed, and the loop is not needed. The
gate recovers at .01, which leaves a stable low plateau: the gate lowers the chunk and does not end it. At .23 the chunk has headroom
of .77, so in the gated regime the latch no longer blocks a rise.

The read-back signal. G08's f1 has its half-maximum near 1e-6, so above about 1e-5 it is flat: a more active chunk reads back no more
strongly than a barely active one, and the signal has no gain in chunk activity. The read-back is multiplied by z_J
(`ResonantList.java:370`), which falls as the chunk rises, so the matched chunk reads back weakly (z_J near .05). In principle a
weakly positive bystander with a full gate would read back at nearly full weight. None was observed: KG14's losing chunks sit below
zero and f1 reads only positive activity, and holding the read-back's gate open moves the matched chunk from .232 to .233. So the
read-back's defect in the measured runs is its zero gain. This comes from combining G08's signal with GM00's gate; the code matches
the design. This paragraph describes the cued chunk in recall. While a list is being presented the read-back is not weak: round 2
found it changes which chunks ignite.

Calibration. The masking strength, the field's other calibrated gains and g_X were all calibrated with the gates off
(`Kg14Params.java:43`, `ResonantList.java:159-161`). Every scored run had Z^X on, and z_J on except in condition C1.

A reading of the code found no gate applied twice and no sign or rectification that differs from the RDR's text.

On the comparison that would show a resonance: GM00 shows it by setting its top-down gain to zero and keeping bottom-up input (its Fig
10 against Fig 11A), with gates on in both. lamina's record has .229 against .232, gates on, loop open against loop closed, on seed
11 and 17 cues. That pair is not GM00's contrast. "Loop open" in recall removes the feed from working memory to the chunk and keeps
the read-back on (`ResonantList.java:324`, `:520`), which is the opposite leg, and g_X is .021, so the leg that was cut is weak by
calibration. A difference of .003 says little about the loop's sign. The closer analogue already exists as a condition: the probe
grid's "read-back removed" (`ResonantListModes.java:306`) keeps presented bottom-up input and removes the top-down. It was scored for
transfers and its chunk and item levels were not compared with the full loop's.

## Each published loop as a whole

| Source | Chunk holds itself | What raises the match | What ends a resonance | Hand-over simulated |
| --- | --- | --- | --- | --- |
| GM00 ARTWORD | The text says no; the printed equations say yes, near .5 (see below) | The loop, through a thresholded top-down signal | One transmitter per chunk, on self-excitation and top-down output together | Yes: Figs 12, 13, 14 |
| GK11 cARTWORD | Depends on an open reading (OR-18): no at 1 to 4 items at the raw reading; .24 to .34 at reading A | Not stated; through the items, inferred | Habituative gates only; no reset | No; restoration only |
| G08 LIST PARSE | No (self term .001 J against decay .1) | Nothing shown; the read-back is off in Figs 6 to 9 | Nothing printed | No |
| KG14 | Yes, by design | No top-down path exists | Supervised reset or end of trial | No; a longer chunk wins only by getting there first |
| CG87 masking field | Yes; stores the choice with no reset or gate | Deferred to a later ART embedding | Deferred | No |
| LAMINART folded feedback | Not applicable | The paper: on-centre enhances "only slightly" | No gate, no reset | No |
| ART search cycle, SMART | Not applicable | Match with a top-down expectation | Orienting reset, with gates as the memory of what was reset | Category search, not list chunks |
| lisTELOS | No list chunks | Not applicable | Gate, fast decay, deletion of the winner's entry in working memory | No |

The last column means a hand-over from a chunk that has already been chosen. Round 2's reading adds that CG87 (Fig 12), KG14 (Figs 6
and 7) and GK11 (Fig 3) each show a longer chunk overtaking a shorter one, and in each the overtaking happens before the shorter chunk
has been chosen, or with no delay before the last item.

### GM00 ARTWORD

This is the only source read that simulates a hand-over between chunks. What it needs, with each item marked:

1. Read: a top-down signal with an output threshold on each chunk, so a chunk sends nothing until it is properly active. In section 6
   the threshold is graded by length, the longer chunk's being higher; the data fit of section 7 uses one value for all.
2. Read: one transmitter per chunk that gates both its self-excitation and its top-down output. The paper does not separate the two.
3. Read, with one caution: the transmitter is used up by activity above the output threshold, so a chunk waiting below threshold
   keeps its transmitter fresh. The subscript in the indexed text of eq A1 is damaged, but the prose that defines the threshold reads
   clearly, and eq A5 is glossed "suprathreshold signals".
4. Derived by one reading: resonance needs headroom in the chunk and positive incremental gain around the loop at the operating
   point. It does not need a chunk with no self-support.
5. Inferred: chunk activity is floored at zero, so the longer chunk is primed upward while the shorter one resonates.
6. Inferred: ungated non-specific inhibition from chunks onto items makes a chunk whose transmitter is depleted net inhibitory on its
   own items.
7. Inferred: a resonance lasts one to three items before its gate closes.

The text and the equations disagree on whether a chunk holds itself. The text describes chunks without top-down support as "brief
bursts" that "do not receive sufficient input to sustain their climbs"; that passage is about Fig 9, which has one item. Two
independent calculations from the printed eqs A2 and A5 at the section 6 constants find that an isolated gated chunk holds near .5,
and a scratch integration latched it at .49 with its transmitter at .02 for any input amplitude from .05 to .36. Per item, relative
to decay, GM00's self-excitation is 50 against KG14's 60, so KG14's strength is not the anomaly. The same scratch integration found no
setting that gives the hand-over window. Section 6's input amplitudes are not printed; they could explain the missing window but not
the latch.

The window for hand-over has two edges. Fig 12 samples silences of 60, 65, 70 and 75 ms: the shorter word wins at 60, the longer at
65 and 70, the shorter again at 75. The window is therefore 5 to 15 ms wide, and Fig 13 shows it moving with the duration of the
following consonant. The sources indexed give different figures for the window.

Against lamina. The read-back has no threshold and no gain (1 fails; GK11's threshold exists as a lever in `ResonantList.java:222`
and is off by default). One transmitter on both uses is as built (2 holds). Depletion reads rectified activity from zero, so a chunk
waiting at .1 loses about 80% of its transmitter (3 fails). The ungated chunk has no headroom; the gated chunk has headroom and a
loop gain of about zero (4 fails, on gain). KG14's losing chunks sit at -1.35 to -3.2, so nothing is primed upward (5 fails). There is
no non-specific inhibition from chunks onto items (6 absent). The gate closes in under half an item; its recovery relative to the
chunk's printed decay is 9 to 45 times slower than GM00's, a ratio that means less once GM00's printed chunk is seen not to decay
alone (7 fails).

GM00 also differs from the stack in its working memory: it runs a recency gradient and asserts that a primacy gradient gives similar
conclusions, where LIST PARSE stores primacy.

### GK11 cARTWORD

The laminar version. Its resonance is the lower loop between features and items. The chunk loop reads back into working memory through
eq 13, with gain 8, a step function of the item's activity and a signal of the chunk's level above .2, and it opens a gate on the
lower loop. The read-back is graded by the chunk's level above .2, so a falling chunk withdraws its own read-back; lamina's signal
would still be at full strength for a chunk at .23, before its gate. GK11's top-down carries no gate, where GM00's and lamina's do.
Whether its chunk holds itself turns on OR-18, an open reading of what depletes the chunk's gate.

GK11 simulates restoration and never a hand-over. Its Fig 6 "overtake" is, by inference from the weights, a tie between two
equal-length rivals broken by the last item.

lamina's port showed no transfer in 36 conditions (`docs/cartword/capability/README.md:580-592`). That probe varied the reading, the
gate constants and the final onset in steps of 30 ms, with two rivals of equal length. Its margins worsened steadily with delay and
showed no sign of a window. The arrangement is not GM00's: there is no longer chunk containing the shorter one's items, no priming of
the newcomer's shared items by the incumbent's top-down, and the grid is coarser than a 5 to 15 ms window. So its null does not test
GM00's mechanism. The same record reads the print as having no route for transfer (line 589): cARTWORD's only habituation specific
to a chunk is on its self term, and no top-down path from a chunk is gated per chunk. The probe's scoring had no positive control when
this was written; round 2's R2 supplies one, and R4 runs a prefix and its superset, which still lacks the priming.

### G08 LIST PARSE and CG87

G08 prints the read-back (eq 3) as an additive drive with no modulatory factor and leaves it out of Figs 6 to 9. The kit runs this
loop (`ListParseKitCircuit`'s top-down option): chunks peak near 1e-7 and pick winners unrelated to the list
(`docs/masking-field/listparse-selectivity.md:352-368`). CG87 stores the chosen chunk "without additional learning, reset, or
habituative mechanism" and defers top-down and reset to a later ART embedding. Later statements of masking-field resonance that were
read are prose with no equations.

### LAMINART folded feedback, the ART search cycle and SMART

LAMINART's layer 6 to layer 4 loop, in which feedback reaches layer 4 through layer 6 as a modulatory on-centre with an off-surround,
would not supply a rise in the matched cell. Raizada and Grossberg 2003 say the on-centre can "enhance existing activity but only
slightly" while the off-surround "can select strongly against unattended stimuli". lamina's port measured something weaker still
(`docs/laminart/matching/README.md`). On a single bar the prime lowers the bar's layer 4 by 3.4% and raises its layer 2/3 by .3%
(line 54). With an unmatched bar 2.5 px below, the matched bar's layer 4 falls 4.7% and the unmatched bar's 2.1%, and layer 2/3
falls .4% on the matched bar and 1.3% on the unmatched one (lines 95 and 126). At that gain the prime lowers layer 4 on the bar it
matches. The loop prints no gate and no reset. A balanced on-centre on LIST PARSE's
layer 6 to 4 path would also remove the driving loop that stores the list (G08 eq 2).

In the ART search cycle the habituative gate and the orienting reset are one mechanism with competition (Grossberg 2013, section
13.3): a mismatch triggers the reset, and the gate is the memory that keeps the reset category from winning again. RDR-103 kept the
gate and rejected the reset (Alternative 4). Both drawbacks it named hold: no source read simulates a reset of a list chunk, and no
laminar vigilance constant is printed. But "habituative collapse only" describes GM00 alone. SMART puts its gates on the layer 6 to 4
paths and says they stay unbiased in the steady state; that they act when the non-specific thalamus sends a burst is inferred,
and SMART's thalamic equations and parameter tables were not found in the index.

An inference, read nowhere: the hand-over case resembles an ART mismatch, since a chunk for a three-item prefix accounts for three of
four stored items. `MatchReset` in `cortical.match` computes a match ratio, for learning. The ratio would not be .75 on LIST PARSE,
which stores a primacy gradient and not binary items.

### lisTELOS

It has no list chunks. It ends a selection by gates, fast decay and deletion of the winner's own entry in working memory. By
inference, the deletion applied to a chunk would erase the list a longer chunk needs.

## Where RDR-103's reading of its sources needs correcting

1. Key Discovery 8, already marked as assumed, says ARTWORD's transfer rests on the gate on each chunk's top-down output. GM00 has
   one transmitter for self-excitation and top-down output and credits it without separating them.
2. Key Discovery 6 treats GM00 Fig 12 as a pair. It is four panels with an opening and a closing edge.
3. Key Discovery 1 leaves out eq A1's non-specific inhibition term and its thresholds.
4. The per-chunk gate paragraph of the Technical Design says the gate signal `[c]+` is "as GM00's u_j+". GM00's u+ is activity above
   the output threshold.
5. Critical Assumption 4, already marked refuted, says GM00 also uses KG14's gate constants. That holds for section 6; the data fit
   uses a rate of .05.
6. `Kg14Gates.java:7` and `Kg14GatesTest.java:20` credit eq A5 to "Gorchetchnikov and Grossberg 2000". The paper is Grossberg and
   Myers 2000. `docs/research/stack-spec/specification.md:641` already flags this.
7. The cARTWORD transfer probe is cited as evidence about transfer. It does not test GM00's mechanism.
8. The study README's first-gap section says draining a self-held chunk is what the gate does in its source model. That is true of
   GK11 at its raw reading, by calculation. GM00's printed equations hold a gated chunk near .5.

## Open points

Whether GM00's appendix reproduces its own figures. The printed equations hold a chunk the text says should fall. The candidates are
the form of eqs A2, A3 and A5 (whether the self term sits inside the signal function, whether it carries the threshold, the decay
constant), the text of the preprint that is indexed, or the reading. The isolated equilibrium separates these without any input
amplitude. Until it is settled GM00 is evidence that the mechanism exists and not a parameter set to port.

Papers not read: Grossberg and Kazerounian 2016, which is indexed and postdates KG14; Cohen and Grossberg 1986, seen in fragments;
the 2006 LIST PARSE technical report; SMART's thalamic equations. Also not found: page numbers for any paper; KG14's printed gains;
the cARTWORD probe's code, which is no longer in the tree; any source that reconciles a modulatory layer 6 to 4 path with LIST PARSE's
storage loop; any equation for an orienting reset of a list chunk.

## What followed from the first reading

This section is kept as written before the runs. Its four checks were run, in "Results of the checks" and "Round 2". Its three routes
are replaced by "What follows" near the end of the note.

None of the papers read specifies a resonance between a KG14 chunk and working memory, and KG14 says in 2014 that it had not been
done. The 2016 paper should be read before that is stated more strongly.

Four checks are cheap and each decides something. They are listed cheapest first.

1. Compare chunk and item levels between "read-back removed" and the full loop on presented lists. This is GM00's own contrast on
   lamina's circuit, and it answers whether the loop raises anything.
2. Settle the forms of GM00's eqs A2, A3 and A5 by the isolated equilibrium, reading the published paper. A reading under which the
   chunk falls without top-down support and holds with it would make GM00 portable.
3. In the cARTWORD port, at the final onset cut the rival's top-down row and clamp the word chunk at zero or above, together. If the
   word chunk then wins, the transfer scoring has its positive control. Each cut alone then separates the two things that hold the
   incumbent.
4. In the cARTWORD port, run a prefix and its superset (1-2 and 1-2-3) over a fine delay grid. This is GM00's arrangement on a circuit
   the kit already has. It is a test, not a control. GK11 never simulates a hand-over; one reading here infers that its equations
   allow one, and the port's record reads the print as having no route for it. A null is a likely outcome and would agree with that
   record.

Three routes follow, and they differ in what they can claim.

Porting GM00 to the kit as its own circuit and reproducing its resonance and hand-over figures would give the only published
simulation of hand-over as a reference. It depends on check 2. If no reading of the equations reproduces, check 4 on GK11's equations
is the remaining candidate for a reference. GK11's eqs 13 to 20 taken whole are the laminar alternative: resonance is demonstrated
there, hand-over is not. If check 4 is also null, there is no published reference for hand-over that reproduces, and the second and
third routes would have to stand on their own declared criteria.

Changing KG14's chunk to meet the requirements above would mean a thresholded read-back with gain, depletion above threshold, a floor
or another path that lets a waiting chunk be primed, non-specific inhibition onto items, and gains recalibrated with the gates on.
The condition on the chunk itself is headroom and loop gain; a self term that cannot hold alone is GM00's prose and not what its
equations require. No paper prints the result, so it would be lamina's own model and should be compared against whichever reference
the checks produce.

Ending a chunk by a mismatch reset through `MatchReset`, with the gate as the memory of the reset, uses parts the kit has. No source
gives the equations for a list chunk. It shares a problem with the second route: with the incumbent reset, the challenger still sits
at -2 to -3, and in the RDR-103 probe with gates on no chunk was above .2 at readout in 16 of 17 pairs: the field went silent instead of handing
over. A reset can be tried on the
existing probe pairs, reporting the challenger's level.

## Results of the checks

Run on 2026-12-21, after the sections above were written. They are not ledger rounds. Raw output is in `lab-out/donor1` and
`lab-out/donor3`; the harnesses are `LoopRaise` under the kg14 tests and `CartwordTransferControl` under the cartword tests.

Check 1, the loop against the read-back removed, on presented lists (seeds 11 and 12, 10 lists each). No expectation was written
before the run; this note's reasoning pointed to no rise. Layer 6 is higher under the full loop in 20 of 20 lists (summed activity
2.16 and 2.09 against .97 and 1.15). The committed chunk at the end of presentation is higher under the loop in 11 of 20, and the
split is by list length. Of the 20 lists, 9 have 3 items, 8 have 4 or 5 and 3 have 2. For 3 items the loop gives .57 to .62 in 7 of 9 and goes negative in 2
(-.80 and -.92), where the read-back removed leaves the chunk near .008 in all 9. For 4 and 5 items the loop leaves the chunk
negative in all 8 (-.16 to -.69), where the read-back removed holds it at .19 to .86 in 6 of 8: the 6 on seed 12, while the 2 on seed
11 are negative in that arm too. For 2 items both arms give about .016. So the loop raises working memory everywhere, raises the committed chunk on
short lists and lowers it on longer ones. The winner's identity was not recorded, and the cause is not established; the flat read-back,
under which every barely positive chunk reads back at full weight, is a candidate. The statement above that the loop's gain is about
zero was derived for the cued chunk in recall and does not describe presented lists.

Check 2, the form of GM00's equations. The 1999 report and the in-press preprint both print eq A2's self term as the signal times the
transmitter, with no threshold inside the signal, and deplete the transmitter by activity above threshold. The typeset article was
not read. Isolated equilibria at the section 6 constants, for 1 to 4 items: .33 to .54 as printed; .18 to .45 with depletion by raw
activity; .20 to .26 with the transmitter inside the signal; and with a threshold inside the signal the chunk is bistable, falling
back below about .15 to .17 and holding at .30 to .47 above it. That last reading is the only one that matches the prose. Simulating
Figs 10, 11A and 12 under these readings, at four bottom-up gains and input amplitudes from .06 to .36, reproduced none of them: loop
on and loop off differ by less than .03, and Fig 12 has no window, one word winning at every silence. On this evidence GM00 is not a
parameter set to port. A change made in typesetting is the one thing not ruled out.

Check 3, the positive control in the cARTWORD port. The expectation written before the run was that the word chunk wins with the
rival's top-down row cut and the word chunk clamped at zero or above. It did not: 0 of 28 to 43 rival-led trials per cell, across
three readings and onsets of 100, 130 and 160 ms, in all four conditions. With the cut, the rival's items still reach about .10 from
working memory and the rival ends at .51 to .58, as without it. What holds the rival is its bottom-up drive (.48 against the word
chunk's .42) and the masking on the word chunk (.54 against .09 on the rival); the clamp lifts the word chunk to zero and leaves the
masking. This contradicts the capability README's account that the rival is held by items it restored itself. The transfer scoring
still had no positive control at this point; round 2's R2 found one by cutting the rival's bottom-up feed.

Check 4 was not run in this pass. The cARTWORD chunk set is fixed at five singletons, 1-2-3 and 1-4-5, and a prefix chunk needs a code
change. Round 2's R4 ran it through a test harness.

What these change above. The first route has no support: GM00 does not reproduce from either text held. Two of GM00's inferred
requirements are weakened by check 3 on GK11's equations: a floor at zero did not let the newcomer rise, and removing the incumbent's
top-down did not lower the incumbent. In that circuit the hold is bottom-up drive and masking, which points at the masking between
chunks, and at what withdraws the incumbent's bottom-up support, as the terms a hand-over turns on. And lamina's loop is not inert on
presented lists: it changes which chunks rise, in a way that depends on list length and is not yet understood.

## Round 2

Run on 2026-12-21 after the sections above. A seat here is a separate working session with one role. The lab seat made the runs;
three research seats then read the papers again against the results. The tables, and the expectations written before each run, are in `docs/list-resonance/inv2/`. None of the
runs is a ledger round, and none was registered. Three sets of rows were recounted for this note from the raw output: R5 at a delay of
32, r5c at delays of 0 and 32, per pair, and r5k. Everything else is reported as the seat reported it. The page numbers and
figure readings below are the research seats', except KG14's Fig 7, which was viewed as a page image for the closing section.

P is a chunk for a prefix (say items 1 and 2) and L is the chunk for the longer list that contains it (items 1, 2 and 3). A hand-over
is L rising above the choice threshold of .2 after P has been chosen. The delay d is the time between the end of the prefix and the
onset of L's last item.

### GM00's figures do not reproduce

Two independent ports of the printed equations agree that no setting gives both edges of Fig 12's window. The second port swept 672
cells (four readings of the self term, a time scale, two values of one constant, and input amplitudes); check 2's sweep is the first
port's and is a separate count. In the second port every cell that ignites gives the longer word at every silence, the shorter word at every
silence, or a closing edge only, where the longer word wins from a silence of 0 up to an edge and the shorter word after it. The
ports disagree on one point. Check 2 found loop on and loop off within .03 everywhere. The second port found one narrow setting
(the thresholded self term, the constant psi12 at 1.2, item amplitude .019 to .021) where the loop makes a clear difference, and in
that band Fig 12 has an opening edge near 58 ms with no closing edge. The two indexed copies of the paper print psi12 differently, 1.2
in the technical report and 12 in the preprint. So what is not ruled out is that constant, a change made in typesetting, and the
integrator near a threshold .002 wide. The typeset article is still unread. Among the papers read, GM00 is the only one that shows a
hand-over after a silence.

### cARTWORD: the scoring can see a hand-over, and a prefix has no route to its superset

R2 is the positive control check 3 lacked. On rival-led trials at final onsets of 130 and 160 ms, cutting the rival's bottom-up row at
the final onset, or removing the rival's term from the masking on the word chunk, each alone makes the word chunk largest at the
horizon in 42 or 43 of 42 or 43 trials. With neither, it is 0. So the transfer scoring can see a hand-over, and either term alone
releases the hold. Two equal-length rivals sit at a winner-take-all point that the masking between them keeps stable.

R4 is check 4: a prefix chunk 1-2 against the printed 1-2-3, over delays of 0 to 200 ms in steps of 2.5 ms, at three readings. The
first run gave the prefix weights that sum to .25. GK11 normalises the bottom-up weights so that every chunk receives the same total
(eq 17, pp. 454 to 455), which makes a two-item chunk sum to .20, so the run was repeated at .12 and .08. The split between the two
items follows the print's position rule for longer chunks and is an assumption; the paper prints no two-item chunk. The repeat had no
expectations of its own. At the conserved weights 1-2 leads
when item 3 arrives at all 81 delays in every reading. 1-2-3 never leads, at onset or at the horizon, and peaks at .016 to .028.
When 1-2 loses the horizon, at delays past 110 to 150 ms, it loses to item 3's own singleton chunk. No delay shows a transfer to the
superset. This agrees with the capability record's reading that the print has no route for it. R4 does not reach GM00's case. There
the longer chunk is primed below a top-down threshold while the shorter one resonates, and GK11 has no top-down path gated per chunk;
here two 50 ms items complete the prefix before item 3 can arrive. So R4 tests a prefix and its superset on GK11's equations, on a
fine grid, and it is not a test of GM00's mechanism.

One departure of the port from print was noted in the second reading: the coded masking term leaves out the chunk's masking of
itself, which GK11 eq 17 (p. 454) includes. It is recorded in the port as open reading OR-7. R4 was not rerun with the term restored,
and the same reader notes that restoring it breaks GK11's Fig 3.

### lamina's loop while a list is presented

Check 1 found that the loop raises the committed chunk on three-item lists and lowers it on longer ones. R3 and r3b repeat it on
seeds 11 to 18 and split the read-back into parts. The count is lists whose committed chunk is above .2 at the end of presentation.

| List length | Lists | Read-back off | Full loop | Learned rows only | Committed chunk's row only |
| --- | --- | --- | --- | --- | --- |
| 2 | 18 | 0 | 0 | 0 | 0 |
| 3 | 26 | 0 | 21 | 21 | 0 |
| 4 | 19 | 17 | 0 | 0 | 2 |
| 5 | 17 | 7 | 0 | 0 | 0 |

The read-back of the learned chunks' rows alone reproduces the full loop on every length, so the effect is carried by the rows of
chunks that have learned, and the unlearned rows add little. Moving f1's half-maximum to KG14's scale (.1, .3 or .5) gives the
read-back-off column exactly: at that scale the read-back is about .002. Ten units after the end of presentation the full loop has no committed chunk above .2 on any length, and
with the read-back off two-item lists reach .2 in 14 of 18. The other arms are not tabulated at that time.

The lab seat's account is that read-back during presentation lifts the early items, a chunk for the first three items ignites before
item 4 arrives, and its masking keeps the four-item chunk from forming. A rescoring by one of the research seats does not support
that as the whole account. Of the 17 four-item lists that fail under the committed chunk's row alone, 7 have a true three-item
prefix crossing early, 2 have a four-item chunk holding an item that was not presented, and 8 have no early crosser. Under the full
loop, 6 of 19 early crossers hold an item that was not presented. The rescoring was not checked for this note. What stands on both
accounts is that the full-weight read-back during presentation changes which chunk ignites, and breaks lists of four and five items.

No published storage phase runs this read-back. G08 prints the term (eq 3) with no gate, leaves it out of its simulations (appendix
A.3), and at G08's chunk levels it is about 1e-3. GK11's read-back (eq 13, p. 454) is a signal of the chunk's level above .2 with
half-maximum 1 and gain 8. lamina's store loop applies the read-back at full weight on every step from the first
(`ResonantList.java:573-594`); the only factors on it are z_J and an optional second signal function, and the GK11 threshold lever
is off by default. The half-maximum arms above are not GK11's form, and no arm with GK11's form was run.

The cued check of RDR-103's first gap was repeated on eight seeds. With the gated loop, the chunk cued with its own row ends above the
same chunk cued with another's row in 131 of 131 cues, at .232 to .238. The same outputs show the loop adds at most .004 to the
matched chunk over the loop-open level of .229 to .236; the 131 of 131 comes from the other row's collapse to -.80 to -1.32. Holding
Z^X or the read-back's gate at 1 moves the matched chunk by less than .002. So the level near .23 is the equilibrium of the gated
self-excitation, as derived above, and the loop does not raise a matched chunk in recall.

### KG14's field hands over slowly and unreliably after a delay

R5 took 17 pairs of P and L on the six-item study field, presented the prefix, waited d, and presented L's last item. r5c added
controls. The first reading of R5, that P's masking of L is the whole hold-up, was withdrawn: its lead count scored a chunk as
leading when it beat the others by 1e-5, which counts an empty field as a hand-over.

At a delay of 32, with nothing changed, the medians over the 17 pairs are:

| Time after the last onset | L | P | Largest other chunk | Pairs with L above .2 |
| --- | --- | --- | --- | --- |
| 0 | -.212 | .229 | -.147 | 0 |
| +5 | -.136 | -.083 | -.095 | 0 |
| +10 | -.064 | -.253 | -.045 | 0 |
| +20 | -.006 | -.436 | -.005 | 0 |
| +40 | .094 | -1.770 | -.455 | 4 |
| +60 | .194 | -1.272 | -.314 | 8 |

Two things happen. During the delay P holds near .23 and masks L down to -.21. When the last item arrives, P falls: the item is not
in P's list, and eq 6's off-surround, driven by the items in working memory, is P's largest negative term in 17 of 17 pairs at +2
and at +5. P is below zero by +5. At +5, +10 and +20 no chunk is above zero in any pair; at +40 one is in every pair. The readouts are
at those times only, so the stretch with every chunk below zero lasts between about 15 and 35 units, three to seven inter-onset
intervals of 5. Above the choice threshold of .2 the field is slower still: some chunk is above .2 in 8 of 17 pairs at +40 and 13 at
+60. It is L in 4 and 8, and in 4 and 5 it is a chunk that is neither P nor L.

The controls say which of these matters.

| Change | Pairs with L above .2 at +5 | +10 | +20 | +40 | +60 |
| --- | --- | --- | --- | --- | --- |
| None | 0 | 0 | 0 | 4 | 8 |
| P's masking of L removed from the last onset on | 0 | 0 | 0 | 0 | 12 |
| P's masking of L removed during the delay only | 5 | 8 | 9 | 15 | 16 |
| L clamped at zero or above from the last onset on | 0 | 17 | 0 | 10 | 15 |
| Another chunk clamped the same way | 0 | 0 | 0 | 1 | 3 |

Removing P's masking once the last item has arrived does not bring L up sooner (0 of 17 at +40 against 4), because by then P is
falling anyway. Removing it during the delay does change the outcome, and the per-pair rows show how. In 8 of the 17 pairs L, freed
from P's masking, overtakes P during the silence: at the last onset L is at .135 to .228 and P at -.34 to -.52. L has then been
chosen on the prefix's items alone, before its last item, which is a wrong choice and not a hand-over. Seven of the 9 pairs above .2
at +20 are these. In the other 9 pairs P still holds at .21 to .27 and L starts near zero (-.08 to .005); of these L is above .2 in
2 at +20, 8 at +40 and 9 at +60, against 4 of 17 and 8 of 17 with nothing changed. So where P survives the delay, an L that starts
near zero takes over more often by +40, and in the rest the change removes the very competition that kept L from firing early. The
medians in the lab table (L .005, P .208 at onset) sit on the boundary between the two groups. The clamp is a control and not a term of any model. It puts L above .2 in 17 of 17 at +10, L then
falls back below .2 in every pair by +20, and the same clamp on another chunk makes that chunk the leader above .2 in 13 of 17. In an
empty field a clamp at zero picks whichever chunk it is placed on, so the clamp says nothing about L.

At a delay of 0 the 17 pairs fall into two groups, with nothing changed. In 8 pairs P has been chosen by the time the last item
arrives (.47 to .59, with L at -.66 to -1.09). In none of these is L above .2 at +5, +10, +20 or +40, and in 2 at +60. In the other
9 pairs P has not been chosen (P .017, L .008), which is the condition of KG14's own figures. In 6 of those 9 L is above .2 at +5.
It does not stay there: L is above .2 in 0 of the 6 at +10, 2 at +20, and 6 at +40. In the remaining 3 pairs a four-item chunk made
of L's items plus one item that was not presented takes the field and holds at .243. P is already below zero at +2 in 9 of 17 pairs
at this delay, and masking from other chunks is P's largest negative term in 7 of 17.

Cutting P's bottom-up input changes none of this. Setting P's self-excitation gate to zero does not help either: at a delay of 32 it
lowers the pairs with L above .2 from 4 to 2 at +40 and from 8 to 5 at +60 (R5's other cells).

### KG14's field at KG14's pace, with the read-back closed during the prefix

The last run (r5k) presents the prefix with an item every 1.5 units, KG14's interval, against lamina's 5, and holds the read-back
into layer 6 closed while the prefix is presented. The production probe fixes the interval at 5, so the run uses a test-side copy of
its loop that changes two things only: the interval and when the read-back opens. Pulse width, the working-memory constants and the
training are lamina's and were made at the 5-unit pace. The expectations were written before the run, and the counts below were
recounted here from the rows. The same 17 pairs are used. The read-back reopens at the end of the last prefix pulse, so before the
last item it is open for 4 units plus the delay at the 5-unit pace and for 0.5 plus the delay at the 1.5-unit pace (in the arm
closed until the last onset, not at all). Pairs with L leading and above .2, by units after the last item's onset:

| run | delay | P below .2 at onset | median P at onset | +5 | +10 | +20 | +40 | +60 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 1.5-unit pace, closed during the prefix | 0 | 17 | .002 | 0 | 0 | 0 | 11 | 12 |
| 5-unit pace, closed during the prefix | 0 | 17 | .008 | 6 | 4 | 6 | 13 | 13 |
| 5-unit pace, open (r5c) | 0 | 9 | .018 | 6 | 0 | 2 | 6 | 7 |
| 1.5-unit pace, closed during the prefix | 32 | 9 | .143 | 0 | 0 | 0 | 3 | 10 |
| 1.5-unit pace, closed until the last onset | 32 | 13 | .098 | 0 | 0 | 0 | 2 | 10 |
| 5-unit pace, closed during the prefix | 32 | 0 | .213 | 0 | 0 | 0 | 3 | 6 |
| 5-unit pace, open (r5c) | 32 | 0 | .229 | 0 | 0 | 0 | 4 | 8 |

The expectation written first was that at the faster pace with no delay the prefix would be unchosen at onset and L would then pass
.2 within 5 units in at least 9 pairs. The first half held in all 17 pairs. The second failed: 0 of 17 at +5, and none at +20, so L
crosses .2 somewhere between 20 and 40 units. At +1.5 nothing is selected (median L .003); the median is .006 at +5 and .10 at +20.
Both paces leave the prefix unchosen at onset, and at KG14's pace L still does not pass .2 early, so a chosen prefix is not needed
for the slow rise. The runs do not say what sets its time: where the prefix is stronger, at a delay of 32, L is later still (3 of
17 at +40 at both paces), and delay and choice change together there.

At the 1.5-unit pace two of the 17 pairs (15/0 and 13/0) fail the screen rerun at that pace, and a third (13/4) fails in the arm
closed until onset. The expectations said such pairs are scored apart. Without them the counts at a delay of 0 are 10 of 15 at +40
and 11 of 15 at +60; at a delay of 32, 3 and 10 of 15, and 2 and 9 of 14 in the arm closed until onset. Closing until onset also
lowered the prefix at onset from .143 to .098, where under .01 was expected.

Closing the read-back during the prefix changes the 5-unit pace with no delay at every readout after +5. The prefix is unchosen at
onset in all 17 pairs (largest .010), against 9 with it open, and L is above .2 at +10, +20, +40 and +60 in 4, 6, 13 and 13,
against 0, 2, 6 and 7. So the early choice of the prefix in the earlier rows was the loop's doing. At a delay of 32 the closed read-back changes little.

No winner above .2 holds an unpresented item at a delay of 0 in either closed run; one pair does at a delay of 32. The three such
winners at a delay of 0 with the read-back open are from the R5 rows, which carry the item sets; other outsiders above .2 in r5c
were not checked for unpresented items.

Two limits. The check that the copied loop equals the production probe was bit-identical in 3 of 3 runs on one pair; the check over
every pair was never collected, because the lab job that carried it was stopped before it ended. And the 1.5-unit run is KG14's interval on lamina's pulse
width and constants, which no figure uses, so it says how this field behaves at that pace and is not a reproduction of KG14's
protocol.

### What the papers say about these results

The coded chunk equation and masking match KG14's eqs 6 and 10 (pp. 10 and 11) term by term (`Kg14Circuit.java:220-227`,
`Kg14Selection.java:105-108`). The departures are that g is rectified, that four constants are calibrated, that the self term is
gated, and that the field is larger than any the paper simulates. So the failure to hand over is not a coding error in the masking.
Per unit of signal a longer chunk masks a shorter one about twice as hard as the reverse (1.95 for two items against three), but the
signal is quadratic in activity, so P at .23 masks L at about .095 while L's bottom-up input is about .02. That last comparison is
a derivation by one reader, who assumed an item level near .3 at L's last item and gave the ratio of 5 as anywhere from 2 to 15. It
is the least sure statement here.

The published overtakings (CG87 Fig 12, p. 1882; KG14 Figs 6 and 7, pp. 13 and 14; GK11 Fig 3, p. 448) all happen before the shorter
chunk has been chosen or with no delay. KG14 says of the longer list that its last item "must arrive sufficiently quickly". Among the
papers read, the only hand-over after a silence is GM00 Fig 12, which does not reproduce. KG14's supervised reset (eq 11) ends a
chosen chunk and leaves working memory alone, but a supervisor triggers it. No equation was found, in a text search of four papers,
that ends a chosen chunk because a longer one fits better and without erasing its items. The only defence found that reproduces
against a chunk with an extra, unpresented item is the 1/|J| normalisation of KG14's eq 8 (p. 11), which the code has.

lamina runs KG14's chunks on LIST PARSE's clock. LIST PARSE presents an item for 1 unit with an onset every 5
(`ListParseProtocol.java:17-19`). KG14 presents an item every 1.5 units, and its chunk time constant is 8. lamina's chunks therefore
get about 3.3 times as long per item as the paper's. In KG14's Fig 8 (p. 15) the leading three-item chunk is near .005 when item 4
arrives; the figure's time axis is hard to read and that number is unsure. On lamina's clock the prefix chunk had been chosen before
the last item in 8 of the 17 pairs at a delay of 0 and in all 17 at a delay of 32. Those cases ask KG14's field for something the
paper neither shows nor claims. The other 9 pairs at a delay of 0 are inside the paper's condition already. The read-back also moves
the choice earlier: in r3b's first seed a prefix-type chunk crosses .2 at 13.0 to 14.3 with the read-back on, before item 4's onset
at 15, and at 18.9 to 20.2 with it off.

### What round 2 changes above

1. The first route, porting GM00, has no support: neither port reproduces Fig 12's two-edged window, and the one constant the two
   copies of the paper print differently is the open candidate.
2. GK11's equations hand over between equal-length rivals when either hold is removed by hand, and have no route from a prefix to
   its superset on a fine grid of delays. The cARTWORD nulls still do not test GM00's mechanism, because GK11 has no per-chunk
   top-down that primes the longer chunk.
3. The requirement list drawn from GM00 was tested in part on KG14's field. A floor at zero does make a chunk rise when the field is
   empty, and it does so for any chunk, so it is not a priming mechanism. Removing the incumbent's masking after the last item does
   nothing; removing it during the silence lets the longer chunk fire early in half the pairs.
4. "The read-back's defect is its zero gain" describes recall only. During presentation the read-back is strong enough to change the
   winner, no paper runs it there, and it should be closed during presentation in any further test.
5. The second and third routes each assumed the challenger's depth is the problem, at -2 to -3. In r5c the challenger starts the
   last item at -.21 after a delay of 32 and at -.66 to -1.09 where the prefix was chosen with no delay. A second problem appears
   that neither route named: after the incumbent falls, every chunk is below zero for 15 to 35 units. A third is the chunk with an
   unpresented item, which takes 3 of the 9 pairs where the prefix had not been chosen.

## What follows

RDR-103's loop has a result of its own that does not wait on anything below. In recall it adds at most .004 to a matched chunk. During
presentation, at full weight, it changes which chunk ignites and breaks lists of four and five items. No paper read runs a read-back
of this form during presentation. That belongs on RDR-103's record as it stands.

Two questions were mixed in RDR-103's hand-over probe, and they have different standing.

The first is whether KG14's field, inside lamina's stack, shows what KG14 itself shows: a longer chunk overtaking a shorter one that
has not yet been chosen. The rows in hand answer part of it. At a delay of 0, in the 9 pairs where the prefix had not been chosen,
L passes .2 within 5 units in 6, does not hold it, and is back above .2 by +40; in the other 3 a chunk with an unpresented item wins.
Those rows have the read-back open and LIST PARSE's clock. r5k ran the same pairs with the read-back closed during the prefix, at
both paces. With the prefix unchosen at onset in all 17 pairs, L is above .2 at +5 in 6 at lamina's pace and in none at KG14's, and
at +40 in 13 and 11 (10 of the 15 that pass the screen at KG14's pace). No winner above .2 holds an unpresented item. So this field
does bring the longer chunk up over an unchosen prefix in most pairs. At KG14's pace it crosses .2 between 20 and 40 units after
the last item; at lamina's pace some pairs cross within 5 units and do not all hold. How that compares with KG14 is taken up below.

The second is hand-over after a chunk has been chosen. Among the papers read, no model that reproduces shows it. On KG14's field it
is slow and unreliable: with nothing changed L is above .2 at +60 in 2 of the 8 chosen pairs at a delay of 0 and in 8 of the 17 at a
delay of 32, and in none before +40. r5c gives the parts: the chosen chunk masks the longer one while it holds, the last item knocks
the chosen chunk down, and the field then sits below zero for 15 to 35 units before anything rises. Only the clamp and the wrong early choice bring L
up within 20 units in more than 2 pairs. Lifting the masking during the silence lets the longer chunk fire before its
last item in about half the pairs at a delay of 32, and in the other 9 raises the count at +40 from 4 of 9 to 8 of 9. Anything built for this case is lamina's own model, with criteria declared
in advance and no figure to match.

KG14's Figs 6, 7 and 8 (pp. 13 to 15) show the winning chunk chosen at 10.96, 9.27 and 9.53, for lists of two, three and four
items whose last items start near 1.5, 3 and 4.5. That is about 9.5, 6.3 and 5 units after the last onset, or three to six of
KG14's intervals. In Fig 7 the three-item chunk is at about .06 at 9.01 and at .6 at 9.27, after a two-item chunk that led at about
.003 and was never chosen. Fig 7 was viewed here as a page image; the snapshot times agree with lamina's digitisation in
`docs/masking-field/kg2014-fig6-8-replication.md`.

lamina's KG14 field has already been timed outside the stack. In `docs/masking-field/kg14-scale-learned/` the six-item field with
the calibrated gains, on KG14's timing and with the pick at the first chunk above .2, picks a median 7.6, 6.1 and 3.7 units after
the last onset for lists of two, three and four items (base arm, recomputed here from `results/trials-base-n6.tsv`; range for three
items 5.3 to 7.2). Two and three items fall inside the figures' 5 to 9.5; four items is picked sooner, at 3.7 against Fig 8's 5. None
is later than the figures. Those runs have the chunk self-gate off; the stack has it on, and the gated
field has not been timed alone. In the stack, at the same pace, L crosses between 20 and 40 units in the pairs where it crosses by +40, two to eight times the figures'
time. So the extra time does not come from the field's gains. It comes from the gate or from the stack around the field, and no run
here separates the two.

A separate record says KG14's Figs 6 to 8 do not follow from its printed equations: four gains are printed nowhere, and a re-fit
that held the printed time scale of 4 (the 4 in 4 dc/dt) (`docs/masking-field/kg14-gain-refit/`) found no setting that meets both Fig 6A and
selection. The replication record did try a constant near 2: with other unprinted readings it matched the four-item figures' choice
times and did not hold across seeds or list lengths. Both rest on finite grids. lamina runs the printed field with calibrated
gains, a rectified g and a gated self term.

What the evidence supports is to record the loop result and r5k against RDR-103 and to open no follow-on RDR on a donor's
mechanism. No paper read supplies one: the overtaking KG14 shows is before a choice, and lamina's field alone does it within the
figures' time. Inside the stack, with the read-back closed during the prefix, it does it by +40 in 10 of 15 screened pairs at KG14's pace and 13 of 17 at lamina's, and several
times more slowly where it crosses. The one comparison that would place the delay is the gated field timed alone on KG14's protocol; it is not run, and the
round is stopped.

Still unread or unsettled: the typeset GM00 article and the value of psi12; the typeset form of the signal function in CG86 and
CG87; GK11's parameter page (p. 455) and GM00's; why L rises at +5 and falls again at a delay of 0 at the 5-unit pace, and not at all at the 1.5-unit pace; what makes the chunk with an
unpresented item win, which the 1/|J| normalisation was meant to prevent; and the rescoring of r3b.

## Sources of this note

Six readings and one critique, stored in project memory `dyad` under titles that begin `resonance-donors-`: `artword-1` and `-2`,
`cartword-1` and `-2`, `laminar-art-1` and `-2`, `listparse-masking-1` and `-2`, `kit-1` and `-2`, `theory-1` and `-2`, and
`critique-1`, the critique of this note's first draft. The gate runs are in `docs/list-resonance/gap1/`.

Round 2: the lab tables and the expectations written before each run are in `docs/list-resonance/inv2/`. The readings are in project
memory `dyad` under `resonance-inv2-artword-repro-0` to `-4b` and `resonance-inv2-theory-grossberg-1` and `-2`, `-bullock-1` and `-2`,
and `-interp-1` to `-3`.
