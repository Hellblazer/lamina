# lamina

lamina is a modular Java implementation of Stephen Grossberg's laminar cortex. It builds the six-layered cortical circuit
once, as reusable parts (one class per layer role, typed pathway terms, cortical areas and the projections between them),
and assembles published circuits from those parts with each paper's parameters. The same layer classes run vision, working
memory and list learning. Source, build and usage are in the [repository](https://github.com/Hellblazer/lamina).

Every model integrates the published equations term by term. Since RDR-100 a circuit is judged on its printed equations and
on the paper's qualitative claims, not on whether it reproduces a figure. A departure from print is recorded where the code
departs, and print stays the default of every constructor.

## What it does

| Capability | Circuit | Verdict |
| --- | --- | --- |
| Groups dots into contours, completes a line across a gap, lets attention enhance a target | [LAMINART](laminart/README.md) | Met at two orientations, five levers off print |
| Fills brightness in up to a boundary and stops at it | [Filling-in](fillingin/README.md) on LAMINART's boundary | Met |
| Discounts the illuminant, anchors white, shows simultaneous contrast | [Lightness](lightness/README.md) | Partly met |
| Holds a list in working memory and recalls it in order | [LIST PARSE](list-parse/README.md) | Partly met |
| Picks the chunk for a list among thousands | [KG14 masking field](masking-field/README.md) | Partly met |
| Learns a chunk for each list from untrained weights | KG14 with ART search ([RDR-099](rdr/RDR-099-list-chunk-learning-from-naive-weights-on-the-kit.md)) | Met (205 lists) |
| Stores a list under its chunk and replays it from the chunk alone | [List store and recall](list-store-recall/README.md) | Met (300 of 300 lists) |
| Recognizes words and restores a phoneme masked by noise | [cARTWORD](cartword/README.md) | Partly met |

Laminar resonance between list chunks and working memory is the work in progress
([RDR-103](rdr/RDR-103-laminar-resonance-between-list-chunks-and-working-memory.md)).

## The circuits

![One cortical area: layers 6, 4 and 2/3 and the pathways between them](figures/laminar-column.svg)

![LAMINART assembled from the kit](figures/laminart-circuit.svg)

![LIST PARSE assembled from the kit](figures/listparse-circuit.svg)

![cARTWORD assembled from the kit](figures/cartword-circuit.svg)

Each circuit has a directory with the declared bar, the runs and a verdict. The design decisions are the RDRs in `rdr/`
(index in [rdr/README.md](rdr/README.md)). Run records (logs, tables, traces) are committed beside the documents that cite
them; on this site their links open the file in the repository.

## Capability scoreboard, 2026-12-12

Each verdict is the newest one in the circuit's own README. "Partly met" means some of the declared tests hold and some do not; the details below say which.

| Circuit (RDR) | Verdict | What it does and does not do | Next |
|---|---|---|---|
| cARTWORD (093) | Partly met | Learns and picks the word; fills in a phoneme masked by noise and lets later sound revise an earlier percept, but only with the one-fifth deterministic noise, which passes because the two rival chunks see bit-identical input; it is not the paper's noise. With the paper's random noise (one random feature at a time) those two need an engineered fix (an item signal with a threshold). Fails to hold a word across a long silence, and noise alone wrongly produces a word. | none |
| LIST PARSE (094) | Partly met | Recalls lists of up to four items in order, with the right error pattern and no repeats. Lists with a repeated item fail as printed and work only through an engineered front end. All five timing intervals of Figure 15 are within .5 units under the performance readout of lamina-0la. | none |
| List-chunk learning (099) | Met | Learns a chunk for every one of 205 lists, in the right order, from untrained weights, with a teacher. | lamina-0la |
| List store and recall (102) | Met | After KG14 has learned a chunk for each list (every ordered list of 1 to 5 of 6 items, 1,236 chunks) and an outstar has stored each list's row from its chunk into LIST PARSE layer 6, cueing one chunk cell with working memory empty replays that list in order: 300 of 300 lists exact (30 draws of 10 lists, Wilson [.959, 1.000]), the same under held noise; with the store zeroed, or an unlearned chunk cued, nothing is performed. The frozen field recognizes 269 of 300 lists. Layer 6 does not feed back to the chunks, and the outstar is taught with eq 3's top-down term left out: with the term on, replay falls to 0 of 80. | RDR-103, draft: close the loop from layer 6 to the chunks (lamina-uii) |
| LAMINART (095 to 098, 100) | Met at 2 orientations, five levers off print | Groups dots into lines, completes a line across a gap, lets attention enhance a target, and prefers a smooth contour (bend of 30 degrees) over a sharper one (60 degrees) on the redesigned contour stimulus c2b4. The first stimulus, c2b3, was not matched in drive or tuned at the plane spacing; the 6-orientation build had code defects. The 12-orientation version (RDR-101) is deferred: K = 2 meets the bar and twelve orientations are an extension nothing depends on. | none |
| KG14 masking field at scale | Partly met | With hand-set weights, picks the exact list chunk among 205. At 2,080 and 3,609 chunks (8 and 9 items) a chunk for a longer list steals the win on some list lengths, and no single value of the masking gain H is exact from 64 to 3,609 chunks; a size-normalized masking pool is exact there and is an engineered departure. With learned weights it confused item order at 6 and 7 items until the commitment fix (lamina-nao); after it, every list is exact at 516 and 1,099 chunks (cause below). | n = 8 and 9 learned runs are under way, on the learner before the commitment fix (lamina-8t0) |
| Filling-in | Met | Brightness stays inside a closed boundary (24 of 24 shapes), leaks through a gap, and matches the lightness model (121 of 138 patches within 0.10 of white, and the order of patches). The boundary is LAMINART's by default, with its setting and two gains engineered. The simpler boundary from the lightness contrast is an option and leaks out of 3 of 24 closed shapes. | none |
| Lightness | Partly met | Ignores the overall illumination level, anchors the lightest patch to white, and shows simultaneous contrast. Misses four anchoring effects, among them the effect of a black frame and a configuration effect, which comes out as no effect. | none |

### Details

#### cARTWORD (093)

Bar: Grossberg & Kazerounian 2011 Figs 3 to 7, then capability tests W1 to W4 (W1 word chunking, W2 restoration of a masked item, W3 backward effect, W4 stability), declared from the paper's text before scoring: [cartword/capability](cartword/capability/README.md)

Verdict: As printed: word chunking (W1), restoration (W2a) and the backward effect (W3) under the one-fifth deterministic noise, no restoration under silence (W2b), and boundedness (W4a) hold; restoration and the backward effect under the paper's random noise (one random feature at a time, each draw held for 0.0025 units so the intensity does not depend on the step) do not (31 of 50 and 0 of 25 pairs at the default, the print with OR-8's prose self term; 17 of 50 and 0 of 25 at reading A, the earlier default, which is a fit to the digitized figures). The deterministic noise passes only on exact symmetry between the two rival chunks: a relative bias of 1e-6 toward the rival's middle item loses 7 of 50 at A. With the D3 option (a thresholded item signal, which counts item activity only above a noise floor) the random-noise bar is met at reading A (150 of 150 trials, 125 of 125 pairs) and at reading P (the parameters exactly as printed; 149 of 150 trials and 149 of 150 pairs under random noise; counts as rerun on 2026-12-12 with the looks' alpha spent, 50 of 50 at the first look before). W2c (under silence the word chunk drives the resonance) is scored by its deterministic onset boundary against the paper's 100 ms: with fixed 50 ms items the word chunk wins for a final onset up to 124 ms at the default, 102 ms at reading A and 120 ms at P, so the claim holds at all three (the jittered pass proportions recorded earlier, 366 of 400 at the default and 9 of 50 at A, were the harness's own timing at those boundaries). Winning means leading while the final item resonates, which is also how W1, W2a and W3 are read since 2026-12-12; the counts do not change verdict (A's W2a-D is 331 of 350, W3-D 194 of 200 pairs). The random-noise failures are properties of the print: the winner flips at a 1e-5 to 1e-4 relative excess in the rival's noise input at every reading and at half the step, the paper's random noise differs by 6e-2, and the circuit commits by 90 to 110 ms before the final item has risen; the paper's figures hold the two chunks level to 125 to 135 ms with symmetric noise. W4b (noise alone makes no chunk) is outside the paper's claims and is a measurement, not a miss; W4c (zero input, zero activity) holds by construction and is a regression pin.

Departures: The default is the print with OR-8's prose self term (pulse amplitude 0.1, Z^L depleted by eq 19's raw C^L). Reading A, the default until 2026-12-12, is a fit to the digitized figures (163 gated quantities, selected on the same figures), selectable, and the digitized-figure tests run at it. D3, a thresholded item signal, is an option at reading A and P (theta, the threshold: 0.03 at A; 0.04 with half-saturation 0.005 at P, chosen on the calibration stream after the whole grid was seen). D1, an earlier item-signal departure, is not adopted. The default's one departure from the printed equations is OR-8's prose self term.

Commits: 5327112, 915712a, e93615c; RDR-093 closed f99437c. Open beads: none.

#### LIST PARSE (094)

Bar: P1 to P4 of [list-parse/performance](list-parse/performance/README.md): exact order up to four items (P1), error shape (P2), no perseveration (no item performed more often than it was presented, P3), repeated items (P4); Figure 15 intervals (the times between successive selections, against the paper's Figure 15)

Verdict: At the default noise (the print's timing, since 2026-12-12: SD .015 once, five units after the recall cue) the printed model recalls every list of 2 to 7 items in exact order, with and without noise (1.000 [.998, 1.000] in all 12 cells of 2000 lists), with no perseveration; the P2 error profile (the shape of the errors at L = 5 to 7) is empty because there are no errors, which is a finding and not a failed test, and the model does not reproduce the serial-recall errors of Figure 15's study. P4 under it: the hand-coded and learned rank codes are both 1.000 at L = 4 and 5, noise 0 and .015, and the printed storage is 0.000. The held-noise run (an offset held from t = 0, the harness's own reading, kept as an option) gave these results, and they stay as labelled: held-out run, 2000 lists per cell (a cell is one list length, L, at one noise level): P1 (exact order) and P3 (no perseveration) hold; P2(a) (the errors are items displaced a place or two) holds; P2(b) (accuracy by position is bowed, higher at both ends) is met as scored and is not evidence of recency; P4 (a repeated item) is not met by the printed storage on plain input (0.000) and is met through the item-order-rank front end, which gives each item a cell for each of its positions (noise 0: 1.000 at L = 4 and 5; noise .015: .990 at L = 4, .885 at L = 5). Figure 15 (the five gaps between successive performances): all five intervals are within .5 units under the performance readout of lamina-0la; the held-out run's own readout, which counted a selection cell crossing .5, missed the first by .08. The printed circuit orders the list and then performs it again and again.

Departures: `working()` (the settings of the held-out run) departs from print in the f4 exponent (8; f4 is the rehearsal gate), an added inhibition of return (a selected item is held down so it is not selected again), the lateral threshold (.4) and lambda (1; the decay rate of the rate estimators, printed at .1); the noise is the print's timing by default and a fixed offset from t = 0 under the held reading; the rank front end is engineered and nothing in it adapts.

Commits: c3134cc, 538ed30, 22310bc, bd5d866. Open beads: none.

#### List-chunk learning (099)

Bar: Recognized (the exact pick) at least .99 with a Wilson 95% lower bound (a confidence bound) at least .95, order at least .99, noise at 20 and 30 percent within 3 and 5 points of the structured field: [masking-field/rdr-099/capability](masking-field/rdr-099/capability/README.md)

Verdict: Met on seeds 5, 6 and 7 (205 of 205 lists, order 1.000, noise level with the structured field), supervised (a teacher supplies each list's chunk identity during training). From the random start used first nothing met the bar (best 80 of 205). The scored span runs the RDR first planned were not run.

Departures: A teacher drives the printed identity reset; fast commit (rate alpha A = 1000), an item-set eligibility rule read from working memory, and the reset's constants are engineered. The learning rate is the printed .001: the ablation's finding that alpha 1.0 is needed was a confound and is corrected (lamina-j3c). The calibrated start is not needed once the eligibility rule is in.

Commits: f141f78, 68445cc, e7a2b8b, 4c1747b, b99fd8e. Open beads: lamina-0la.

#### List store and recall (102)

Bar: the circuit performs, in order, every list it has learned, from its chunk alone with working memory empty; lists of 2 to 5 items, no repeated item, overlapping item sets; 300 lists in 30 draws, Wilson lower bound at least .95 under the sequential rule: [list-store-recall](list-store-recall/README.md)

Verdict: Met. The rule stopped at block 3 with 300 of 300 lists exact, [.959, 1.000] at z 3.582, 30 of 30 draws all exact, held noise 300 of 300, no control performed (the zeroed store and the unlearned chunk), no unsettled draw; run 3 (store and recall in float) has draws identical to run 2 in every column. The frozen field recognizes 269 of 300 lists (lamina-kz3 is the learner's gap). The top-down check (eq 3's term on during the store, 80 lists) falsified RDR-102's critical assumption 9 at full f1: replay fell to 0 of 80, so the omission of the term is load-bearing there; the print's own gate and the first-pass rows were not run.

Departures: the outstar's gate is KG14's commitment and not f2(C_j), whose printed value needs 1e6 or more presentations; the row is set to eq 8's fixed point from one presentation; the cue is an external input added by operator splitting; the field is extended to lists of 5; presentations start from rest; layer 6 does not feed the chunks back (RDR-103).

Commits: 92ee7eb (run 2), 639fe00 (run 3, with the FP32 change 823144f). Open beads: lamina-uii (RDR-103).

#### LAMINART (095 to 098, 100)

Bar: Raizada & Grossberg 2001 figures (RDR-095 to 098), then capability tests C1 to C4 (C1 stable rest, C2a contour completion, C2b a path among distractors, C3 attention, C4 the Fig 1b and Fig 3e orderings) on one setting: [laminart/capability](laminart/capability/README.md)

Verdict: The kit holds the equations as transcribed (FP64 copy to 2.4e-5). The printed model does not reproduce Figs 4c and 5c, and the search for a difference ended inconclusive (096) and not found (097, 098). On `core5-cg4` (the setting with five levers moved off print) C1, C2a, C3 and C4 hold on the kit. C2b (a path bent 30 degrees should gain more than one bent 60 degrees) did not hold on its first stimulus, c2b3: gain(0), the contour gain at 0 degrees, was 0.0183 and 60 degrees gained more than 30. c2b3's elements were not matched in retinal drive and the 4 x 2 bar is not tuned at the plane spacing, so C2b was redesigned as c2b4 (12 x 1 bars at random sub-pixel phases, equal retinal drive, disjoint footprints). On c2b4 `core5-cg4` at two planes meets all three C2b contrasts by n = 24 under the sequential rule (gain(0) 0.0152, gain(30) - gain(60) 0.0016 [0.0005, 0.0027]); the 24 stimuli are independent random draws, so the interval is over stimuli and a second seed would only add more of them. C1 to C4 therefore hold on `core5-cg4` at two planes. The K = 6 run (lamina-jho) lost C2b and C1 to C4 on a build with three code defects (point-sampled oriented filters, a turned H, a 2/K factor on same-plane T and W), so it is no evidence that more planes fail. RDR-101 (twelve planes with cross-orientation controls) is deferred, with the close reason that K = 2 meets the capability bar at the paper's own orientation count and twelve orientations are an extension nothing depends on. Its Phase 1 is built and reviewed; with the corrected front end (lobes integrated against the lattice) and the footprint readout (an element's pixels plus their ring), the support diagnostic orders C0 > C30 > C60 in V1 and V2, with and without distractors (V2 with distractors C0 .3537, C30 .1100, C60 .0571, r .1498). C0, C30 and C60 are the grouping support an element receives from its neighbours along a path bent by 0, 30 and 60 degrees, measured before any run. Phase 2 calibration was not done.

Departures: `core5-cg4` moves five levers off print: W+ scale 0.5254, complex-cell gain 4, lambda 0.9897, V1 T+ scale 0.7801, Gamma 0.2582. Effects are small (attention raises the attended bar 0.2 percent in V1 and 1.8 percent in V2; at complex-cell gain 4 that is the third digit of a latched state, and at gain 1 the circuit is bistable and attention lifts weak bars). RDR-101 adds, at K = 12 only (twelve orientation planes): an elongated front-end filter with per-plane lattice lobe normalization, orientation competition and a fallback normalization in eq 20, eq 26's angular factors on h(d) with a per-plane collinear-line scale, and a 40-step Euler warm-up at dt 0.0125.

Commits: 93d3a06, 009cbf2, 4232e92, c7ff883, 14ce56d, cc4e5e9, d5fc112, ac7ee19, 47ee844, 38a5b80, 0f69d52 (RDR-101 accepted), 8e90fdb (RDR-101 deferred). Open beads: lamina-1qb (parked under RDR-100); lamina-82r (RDR-101) is deferred.

#### KG14 masking field at scale

Bar: Exact pick (the chunk the field picks is the one coding the presented list) on every list at 64, 205, 1,099 and 3,609 chunks (a chunk is a stored code for one ordered list); [masking-field/kg14-scale-learned](masking-field/kg14-scale-learned/README.md) for the learned arm (the field after training)

Verdict: Structured field with the printed pool (the masking normalizer as printed, not held at a fixed size): no miss at 205 chunks on 5 fresh draws (1025 of 1025 lists, but every list of a length in a draw has the same outcome, so this is 5 draws, not 1025 trials); at 516 to 3,609 chunks a one-longer superset (a chunk for the list plus one extra item) steals late (9 of 80 draws and lengths on the first hold-out; 71 of 80 are exact). Baseline, scored per draw (n is the number of items in the field): no miss in 5 draws at n = 6 and 7, which cannot reach the bar (5 of 5 gives a Wilson lower bound of .566); at n = 8 and 9 it misses at length 3 in 2 of 5 draws and at length 1 in 1 of 5. An earlier version of this row counted lists and read these as 40 and 20 percent of lists. The learned arm (the field after RDR-099's training) failed the bar at n = 6 and n = 7 before that fix; order confusion (the chunk for the same items in another order wins) replaces the steal. At n = 7, trained to pass 18 (a pass is one training round over every list; a host reboot ended the run before the 20-pass cap), 2,902 of 3,795 lists are exact, the same as at 6 passes, and the confused pairs hold near-identical templates (median cosine .9968). At n = 6 the cause is the commit rate: a chunk already tagged with a list's order is still fast-committing (commitment about .92 at tag time) and is rewritten in trials of other orders of its items; the fix is in (lamina-nao: the tag completes the commitment, and a chunk without a tag holds none) and the learned rerun after it is exact on every scored list: 2,580 of 2,580 at n = 6 and 3,795 of 3,795 at n = 7, all lists of the field exact, settled in 4 passes (n = 8 and 9 run on the learner before the fix). A size-normalized masking pool (the normalizer held at its 205-chunk value) has no miss in 2 draws at 3,609 chunks (seeds 5 and 6, 460 sampled lists each; two draws cannot support the bar) and none in 5 draws at 64 to 1,099 chunks. Under the printed model no gain set meets Fig 6A and selection together.

Departures: The four masking gains are printed nowhere; `CHOSEN` (the four gains, set by calibration) fails Fig 6A. The size-normalized pool is engineered (RDR-100) and is not the default.

Commits: e210759, f01e6ee, 9443e0a, e7d897e, 2d430d4, 486e91a. Open beads: lamina-8t0 (n = 8 and 9 learned runs started 2026-12-11 on the learner before the commitment fix).

#### Filling-in

Bar: F1 to F3 of [fillingin](fillingin/README.md): F1 stays inside a closed boundary, F2 leaks through a gap, F3 lightness against the lightness front end (port 1), with F3a the patch levels and F3b the order of patches

Verdict: The default boundary is LAMINART's, at `core5-cg4` (the LAMINART setting with five levers moved off print) with an input gain of 10, an output gain of 5.6 and a settle cap of t = 10000. With it F1 (24 of 24), F2 and F3b (17 of 17) hold, and F3a holds (patch lightness within 0.10 of white of port 1's: 121 of 138, Wilson [.812, .922]); at the earlier cap of t = 2500 F3a missed (105 of 138) on displays that had not settled. With the boundary from the lightness contrast, which is now the explicit option, F1 misses (21 of 24), and F2, F3a (127 of 138) and F3b hold. Cost: the LAMINART boundary takes 2 to 3 minutes for a 96 x 96 display and 10 minutes to over 2 hours for a 200 x 200 display (one thread, 8 cores), against under a second for the lightness-contrast boundary.

Departures: The default boundary is engineered: the LAMINART setting moves levers off print, and the input and output gains were set on held-out squares. The lightness-contrast boundary is engineered too. The integrators are engineered.

Commits: a15d929, 254d774, 3003f37; the change of default is lamina-zlz. Open beads: none.

#### Lightness

Bar: L1 to L4 of [lightness](lightness/README.md)

Verdict: Holds illumination invariance (L1), gradient discounting on the contrast channels (L2), Fig 7 as printed (L2b), BHLAW anchoring (L3; the lightest patch reads near white), the articulation rise (L3; the black patch darkens as patches are added), white-frame insulation (L3; a white frame darkens a black patch) and simultaneous contrast (L4). Four L3 claims (the anchoring and appearance claims) are not met: the lightest patch under articulation (0.781), black-frame insulation (0.096), configuration (the staircase black patch minus that of the same strips shuffled, 0.003, no effect), and the area effect at 0.9 (0.796). The articulation rise is 0.125 and 0.143 of white; the anchoring ablation no longer removes it.

Departures: Six departures (D1 to D6): the integrators, a tabulated permeability, a one-pass border-normalized mean, this build's reading of the garbled Table 1, and classes that are not kit layers. Chromatic stages are not built.

Commits: c80c21f, c262f25. Open beads: none.


## Directories

- `rdr/`: RDR-093 to RDR-103 (RDR-102 accepted, RDR-103 a draft) with `REGISTER.md` (how to write one), `TEMPLATE.md`, post-mortems and figures. Index in `rdr/README.md`.
- `cartword/`: cARTWORD reference artifacts (probe, digitized figures, transcription) and the capability record.
- `masking-field/`: KG14 and CG87 probes, the scale studies, the learned arm at scale, the RDR-099 records. Index in `masking-field/README.md`.
- `list-parse/`: the LIST PARSE performance study. Index in `list-parse/README.md`.
- `laminart/`: LAMINART audit, the RDR-096 to RDR-098 records, the capability record, benchmarks. Index in `laminart/README.md`.
- `list-store-recall/`: the RDR-102 study: KG14 chunks, an outstar into LIST PARSE layer 6 and replay of each list from its chunk, with the top-down check, the three runs and `run.sh`. Index in `list-store-recall/README.md`.
- `lightness/`: the retina-to-lightness front end and its capability results.
- `fillingin/`: boundary-gated surface filling-in and its capability results.
- `research/`: audits and sweeps that choose what to port next. Index in `research/README.md`.
- `figures/`: SVG circuit figures used by the repository README and the RDRs.

## Identifiers in the records

The records name beads (`lamina-xxx`) and T2 memory entries (written T2 `project/title`). Beads live in the Dolt store behind `bd` and T2 entries in Nexus memory; neither is in this repository, and no tracked file under `.beads/` holds the issues. They stay in the text as the trail to the reasoning and the ledgers behind a result. In `docs/`, about 190 tracked files name a bead and 21 cite a T2 key (64 citations); `src/`, `README.md` and `CLAUDE.md` carry them too.
