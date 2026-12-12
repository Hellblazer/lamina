# lamina-8jf main study: superset steals in the KG14-shaped field at 516 to 3,609 chunks

Protocol declared 2026-12-09, before any run of this study. Bead `lamina-8jf`. Sources read for it: the bead and
its notes; T2 `dyad_rdr/094-measure-5-kg14-calibration-result`, `094-step4-whole-step-cost`,
`094-research-3b-masking-field-descendants`, `laminart-reproduction-status`; RDR-094 and its post-mortem with the
2026-12-09 addendum; `docs/masking-field/kg14-probe`; `docs/masking-field/kg14-out-of-sample`; the KG14 test
package `src/test/java/com/hellblazer/lamina/cortical/kg14/`.

## Question

At the chosen gains (off-surround reading `out1`, E = 1, F = 10, L = 17.7828, H = 562.341, as `Kg14Params.CHOSEN`)
the field picks the exact chunk for every list at 64 and 205 chunks, in sample and on fresh draws (seeds 5-9,
1025 of 1025). On the 80-trial hold-out (fields over 6 to 9 items, seeds 0-4, the prefixes 0 / 0 1 / 0 1 2 /
0 1 2 3) it gets 71 of 80: nine trials pick a superset with one unpresented item, crossing at t 7.8 to 11. No
feasible calibration point does better than 71. The study asks why, and whether a fixed-gain field holds to
3,609 chunks within what the paper's equations allow.

The previous cycle (RDR-096 to RDR-098) drifted from fidelity testing into parameter search and changed a bar
after seeing data. This protocol fixes the model, the trial set, the readout and every bar now. It has no lever
search, and it has an outcome that ends the study with the failure documented.

## 1. What KG14 says

T3 chunk ids are short ids in `knowledge__art-papers` (Kazerounian & Grossberg 2014, Frontiers in Psychology
5:1053).

KG14 claims fixed-parameter selectivity across the whole range. Section 7.1 (8d61d144) reports selectivity "for
Masking Fields with four item representations, and therefore 64 masking field list chunks, five items with 205
list chunks, six items with 516 ..., seven items with 1099 ..., eight items with 2080 ..., and nine items with
3609 list chunks, without the need for any parameter changes", for the inputs 1, 1-2, 1-2-3 and 1-2-3-4, each
"run until a choice was made". The learning section repeats it (ba6609f8). Those inputs are this hold-out's
prefixes. The paper's criterion is weaker than ours: a list "of the correct size" (8d61d144; research 3b,
857891ba). Every miss here is a wrong-size pick, so the misses fail the paper's criterion as well as ours.

KG14 gives one rule that ties anything to field size, and it is already in the field. The masking denominator
Σ_K |K|(1+|K∩J|) is "divisive normalization that results in conservation of synaptic sites, which ensures that
the maximum total strength of inhibitory connections to each list chunk is equal to 1" (1116209b). With more
chunks, each inhibitory connection is weaker. The field is fully connected (ba6609f8, the O(n²) inhibitory
count). The 1/|J| inside W (eq 8) scales with chunk size, not field size. Nothing else is printed: no rule
makes E, F, L or H depend on field size, and those four constants are printed nowhere (RDR-094 research table,
page images pp. 10-11). The feedforward off-surround "arrives from all working memory cells" with weights
undefined outside J (92e08047, 0c285dd6); `out1` is RDR-094's reading of it.

KG14 names its own fix for the real-time list problem: it says that "parameter setting alone is difficult"
because selectivity must hold for lists of all sizes. Its compensation is the habituative gates in the
bottom-up path (b8082d9e, 27842163). RDR-094 discovery 12 measured those gates as inert at the printed constants
(Z falls only to .993 over ten time units). The printed base model also misses the paper's own Fig 6A (same
discovery).

What this means for the study. The paper makes the claim we test, but only for a model with constants it does
not print, and its printed equations do not reproduce its own figure. The field under test is the kit's
extension of the printed equations: four calibrated gains plus one reading of an undefined term. A fixed-gain
failure at 3,609 chunks is therefore a finding about that extension. It says nothing about what KG14 simulated,
and it is not a defect to fit away. The paper offers no field-size scaling of the gains. Its text rules one out
("without the need for any parameter changes") and its one field-size rule (conservation) is already
implemented. Section 6 below follows from that.

## 2. Fixed for the whole study

| Item | Value | Source |
| --- | --- | --- |
| Equations | KG14 eqs 1-10 as `Kg14Circuit` runs them, learning off | RDR-094 Steps 2-3 |
| Readings | feedforward off-surround `out1`; f, g rectified; masking sum includes K = J | RDR-094 discoveries 11, 13 |
| Gains | `Kg14Params.CHOSEN` | RDR-094 discovery 13 |
| Weights | `Kg14Fixture.field(seed, n)` from `r-vectors.txt` | export_fixture.py |
| Step | dt = 2^-8, FP32 explicit Euler | RDR-094 time-step rule |
| Readout | first step end with some c > 0.2; argmax then; ties to lowest index | eq 11 p. 12; `Kg14Readout` |
| Hold-out | n = 6..9, seeds 0-4, lists 0 / 0 1 / 0 1 2 / 0 1 2 3: 80 trials | RDR-094 Step 3 |
| Partners | n = 5, same seeds and lists: 20 trials, all hits | picks-5.txt |
| Horizon | t = 30 (`Kg14Params.T_END`) | probe |

None of these changes during the study. A change needs a dated amendment (section 10).

## 3. What is known before any run

The nine misses, from `euler-holdout-8.txt`. The kit's picks equal these except three symmetric ties, where the
kit picks an identical twin of the same superset (RDR-094 discovery 14).

| n | seed | list | winner (set, order) | t |
| --- | --- | --- | --- | --- |
| 6 | 0 | 0 1 | 0 1 4 (twin tie in kit) | 10.13 |
| 7 | 0 | 0 1 | 0 1 2 | 8.93 |
| 7 | 4 | 0 | 0 1 | 11.00 |
| 8 | 0 | 0 1 | 0 1 5 (twin tie in kit) | 8.35 |
| 8 | 4 | 0 | 0 1 | 10.37 |
| 9 | 0 | 0 1 | 0 1 2 | 7.99 |
| 9 | 1 | 0 1 | 0 1 2 | 8.34 |
| 9 | 2 | 0 1 2 | 0 1 2 3 | 7.77 |
| 9 | 4 | 0 | 0 6 (twin tie in kit) | 10.04 |

In every miss the winner codes the list followed by one unpresented item.

Several facts follow from the equations and the fixtures and need no run. Section 5 asserts each of them in code.

- F1. The r vectors for a seed do not depend on n (r-vectors.txt rows for seed s are identical for n = 4..9). The
  weights of the exact chunk J on the presented items are therefore the same at every n. So are those of any
  superset J+ = P ∪ {k}, where P is the presented set: the presented items are the lowest labels, so k always
  takes the last rank.
- F2. STORE 2 involves only presented items. The x, y and Z of unpresented items stay exactly 0, 0 and 1, and
  x, y, Z of the presented items follow the same trajectory at every n. The bottom-up input to J and to every
  J+ is therefore independent of n.
- F3. The feedforward off-surround of J and of every J+ is exactly 0 at every step: every presented item is in
  the chunk's set, and every unpresented x is 0. The L term cannot separate J from a superset under any reading
  of the undefined weights. This is consistent with `holdout-feasible.out`, where the hold-out stays at 71 for
  EL from .316 to 1,000 at EH = 562.3, F = 10.
- F4. Hence the only n-dependent quantity in the J against J+ race is the masking term m_K = num_K / norm_K.
  The readout also sees more identical twins as n grows, but twins tie and do not change whether J wins.
- F5. norm_K depends only on |K| and n: norm = S(n) + |K| T(n), with S = Σ_K |K| and T = Σ_{K∋i} |K|.

| n | chunks | norm, \|K\| = 1 | 2 | 3 | 4 | norm ratio 2/1 | 3/2 | 4/3 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 5 | 205 | 1,214 | 1,723 | 2,232 | 2,741 | 1.419 | 1.295 | 1.228 |
| 6 | 516 | 3,027 | 4,188 | 5,349 | 6,510 | 1.384 | 1.277 | 1.217 |
| 7 | 1,099 | 6,296 | 8,511 | 10,726 | 12,941 | 1.352 | 1.260 | 1.207 |
| 8 | 2,080 | 11,615 | 15,382 | 19,149 | 22,916 | 1.324 | 1.245 | 1.197 |
| 9 | 3,609 | 19,674 | 25,587 | 31,500 | 37,413 | 1.301 | 1.231 | 1.188 |

- F6. Pairwise masking couplings, for a list of length s, where J+ has s+1 items and shares s of them with J. J
  inhibits one J+ with coefficient s(1+s)/norm_{s+1}, and one J+ inhibits J with (s+1)²/norm_s. Both fall by
  14 to 15 times from 205 to 3,609 chunks. Each J+ ordering has n − s identical twins (F1). The collective
  inhibition of J by one ordering's twins, relative to J's inhibition of one twin, is
  (n − s)((s+1)/s)(norm_{s+1}/norm_s). For s = 1 it rises from 11.4 at 205 chunks to 20.8 at 3,609; for
  s = 2 from 5.8 to 12.9; for s = 3 from 3.3 to 9.5. The pairwise asymmetry alone (the larger cell masks more)
  falls slightly: 2.84 to 2.60 at s = 1.
- F7. Recorded, not new: in the Euler fixture the hits' crossing times for 3- and 4-item lists fall with n
  (0 1 2 3: about 8.1 to 9.2 at 6 items against 6.6 to 6.9 at 9).

## 4. Hypotheses

Each hypothesis states its expected direction, the measurement that tests it, and its reading rule. The rules are
fixed now. Notation: J is the exact chunk. J* is the winning superset in a miss; in a hit, J* is the superset of
P with the largest c at the pick step (lowest index on ties). G(t) = c_J − c_J*. For each term of 4 dc/dt
(LEAK = −A c, BU = (1−c) R B bu, SE = (1−c) R D|K| f(c), FF = −E(c+F) L ff, MASK = −E(c+F) H m), the gap
integral is Γ_term(t) = (dt/4) Σ over steps before t of (term_J − term_J*), evaluated on the state each step
reads. Closure: G(t) = Σ Γ_term(t). Each miss is paired with its partner, the same seed and list at n = 5. For
the 4-item list 0 1 2 3 no superset exists (lists stop at 4 items), so J* is undefined: those 20 trials
report J's terms only, have no Γ rows, and pass A trivially. All nine misses have lists of 1 to 3 items.

The open-loop rules are read at the comparison time t_cmp, so that they measure the race while J still leads
rather than after J* has won. t_cmp is the last recorded row at or before min(t_pick(n), t_c5) at which G ≥ 0
in the miss run, where t_c5 is the partner's pick time. If G < 0 at every row after the end of the last pulse,
t_cmp is the end of the last pulse. Partner quantities are read at the same t_cmp. Values at the end of the last
pulse and at each run's own pick are recorded too, but no rule reads them.

- H1, dilution. Conservation spreads each chunk's fixed inhibitory budget over more connections as the field
  grows (F5, F6). The race between J and J* is then decided less by masking and more by self-excitation, which
  favours the larger chunk (D|K|). Expected: supported. Open-loop test: at t_cmp, for both K = J and K = J*,
  |log(norm_K(n)/norm_K(5))| > |log(num_K(n)/num_K(5))|, so m_K falls because connections multiply faster
  than active input. Closed-loop test: CF-N (section 5) resolves the miss.
- H2, composition. The active population grows with n, most of all the n − s twins of every J+ ordering (F6).
  This raises J's received inhibition relative to J*'s. Expected: present, as the channel through which the
  change arrives. Open-loop test, both conditions at t_cmp: num_J(n)/num_J(5) > num_J*(n)/num_J*(5), and the
  class split of the change in Γ_MASK(t_cmp) puts the largest share against J in the classes TWINS and SUPER
  (classes in section 5, R1). A fall of m_J*/m_J from n = 5 to n at t_cmp is also reported under H2: the
  normalizers alone move that ratio up (H3), so a fall can come only from the numerators.
- H3, size asymmetry of the normalizer. norm_{s+1}/norm_s falls with n (F5), which by itself raises J*'s
  inhibition relative to J's and so protects J. Refuted as a driver analytically: the normalizers can only
  work against the observed steals. No reading rule depends on it. The measured m_J*/m_J is reported under
  H2.
- H4, feedforward off-surround. Refuted analytically (F3). Test: ff_J = ff_J* = 0 at every step of every
  trial. A nonzero value is a defect (outcome O1), not support.
- H5, transient lead. J* leads at the printed readout's first crossing but J holds the lead by t = 30. Test:
  argmax over all chunks at t = 30, and G(t) after the pick. Reported only: the readout is printed (eq 11), so
  this hypothesis cannot turn a miss into a hit.
- H6, precision. The pick is decided by a margin inside rounding. Already unlikely: the double LSODA probe, the
  double Euler rerun and the FP32 kit agree on all nine. Test: |G(t_pick)| < 1e-5 marks a trial as decided
  within rounding, and the LSODA cross-check reproduces the signs of G and of each Γ_term.
- H7, habituative gates. Inert at the printed constants (RDR-094 discovery 12). Test: minimum Z over presented
  items at the pick ≥ .99 means the gates are not a factor.

What would show the expectation wrong: CF-N leaves the misses in place (H1 not sufficient); or the open-loop
comparisons put the change in the numerators rather than the normalizers (H2 over H1); or G at the pick is
within rounding (H6).

## 5. Measurements and runs

Diagnostics come first, with no parameter change. A run gates the next: if a run fails its check, later runs do
not start (outcome O0).

D0. Static checks, with no integration. F1 (r rows equal across n; W of J and of every J+ twin bit-equal on
the presented items); F5 (the oracle's 1/norm_K equals 1/(S + |K| T) at every n and size, to 1 ulp); class
partition (every chunk falls in exactly one class for each of the 100 trials). A D0 failure is a defect (O1).

R0. Reproduction, on the kit, to the pick, B = 1, 100 trials. The picks must equal the recorded ones. At
n = 6..9 that means the Euler fixture's pick, or, for the three ties of discovery 14, a twin that passes
`Kg14SelectivityTest.symmetricTie`; no fixture records the kit's twin. At n = 5 it means the winners in
`picks-5.txt`. Those are LSODA picks, so only winners are compared, not times. Any difference is O0. R0 writes
J* for every trial to `trials.tsv`, and R1 reads it from there.

R1. Instrumented baseline, on the kit, to t = 30, 100 trials. A read-only `Kg14Readout.StepObserver` reads x, Z,
c, `bottomUp`, `feedforward` and `masking` from the production circuit at every step. It recomputes each term
of eq 6 for J and J* in double from that FP32 state, using the test tree's `Kg14Equations`. After the readout
returns, the same circuit is stepped to t = 30 with `Kg14Protocol.write` input. J* for hits is taken from R0's
pick-step state. Checks, any failure is O0:

- The picks equal R0's, bit for bit in c at the pick step: the observer does not interfere.
- The recomputed bu, ff and m for J and J* agree with the circuit's within 1e-5 relative. That bound allows for
  a sum of 3,609 FP32 terms against a double sum.
- Closure: |G(t) − Σ Γ_term(t)| ≤ 1e-5 at the pick step and ≤ 1e-4 at t = 30 (FP32 updates against double
  recomputation, over up to 7,680 steps).
- F2: x and Z of the presented items equal across n = 5..9 for the same list, within 1 ulp at every recorded row.
- F3: ff_J = ff_J* = 0 at every step. A failure here is O1, not O0.

These tolerance checks belong to the harness, not to the study's bars. A disagreement above 1e-3 relative is a
term error (O1). A miss of a bound by less than that is O0. The bound may then be widened once, by amendment,
to the measured level, which is recorded; no bar changes. The recomputation precomputes each trial's overlaps
|K∩J| and |K∩J*| once, rather than calling `Kg14Equations.sums` per step.

Recorded at every 16th step (1/16 time unit), at the pick step and at t = 30:

- For J and J*: c, LEAK, BU, SE, FF, MASK, num, norm.
- The numerator split into classes relative to P, J and J*: SELF; PAIR (the other of J and J*); TWINS (J*'s
  identical twins); SUPER (other supersets of P); PERM (other orderings of P's set); SUB (proper subsets of P);
  OVER (other chunks meeting P); DISJ (chunks not meeting P).
- Counts of chunks with c > .01 by class; the minimum Z over the presented items; the argmax over all chunks.

R2. Oracle baseline: `Kg14Oracle` (complement form), to t = 30, 100 trials. This is the vehicle for the
counterfactual. The oracle has no readout, so the harness drives it with a loop that copies `Kg14Readout`'s
rule, as `Kg14OracleTest` does. Check, by RDR-094's free-running rule: the same winner as the kit, and a crossing step within
one, on all 100. A failure is O0 for R3 only; R0 and R1 stand.

R3. CF-N, the normalizer at its 205-chunk value by size. On the oracle, every norm_K is replaced by
norm(5, |K|) = S(5) + |K| T(5) (1,214, 1,723, 2,232, 2,741). Nothing else changes: all chunks, numerators,
gains and the readout stay as they are. Instrumented as R1, to t = 30, 100 trials. Identity check: at n = 5,
CF-N is the identity, so the 20 partners must match R2 bit for bit. The time-step rule applies as in RDR-094
(largest self-rate × dt < 1.5). If CF-N breaks it, R3 is rerun once at 2^-9 and the trials are compared at
that step. CF-N is a diagnostic lesion. It contradicts the paper's conservation rule (1116209b) and its "no
parameter changes" (8d61d144), so it cannot become a design, a candidate or an arm. Its result attributes; it
does not answer the study question.

R4. LSODA cross-check, in the double probe: the nine misses and their nine partners, with `ff="out1"` passed
explicitly (`simulate` defaults to `out0`). `scale_probe_check.py` needs its own integration loop, because
`simulate` stops at the crossing and snapshots only c and x. The loop evaluates eq 6's terms for J and J* on
LSODA's dense output at the kit's recorded rows and integrates them (trapezoid) for Γ. It checks the sign of
G at the pick and the sign of each Γ_term(t_pick). Any disagreement is reported against H6. Not counted in
passes (section 8).

Scaling table, descriptive with no bar: for each of the 20 seed-and-list series across n = 5..9, Γ_term at the
pick; m_J and m_J* at the end of the last pulse, at t_c5 and at the own pick; the class shares of num_J and
num_J*; active counts; the analytic couplings of F6; the crossing time.

## 6. Intervention arms

None. An arm would need a field-size scaling rule derivable from KG14's own equations, with no new term and no
fitted constant. The paper has exactly one such rule, conservation of synaptic sites in the masking denominator
(1116209b), and the baseline already implements it as printed. Any scaling of E, F, L or H with field size
contradicts the paper's "without the need for any parameter changes" (8d61d144, ba6609f8). A field-size-free
H would undo conservation. Every reading of the feedforward weights is inert for this failure (F3). Changing
the gate constants ε, λ, μ, the time scale, the threshold or the readout changes printed constants or the
printed criterion; it is not a scaling rule. Any arm outside these limits is a new design, which needs its own
RDR (section 11).

## 7. Bars and ordered outcomes

A trial passes only if both halves of the pair hold:

- P (present): the readout's pick is the exact chunk, set and order.
- A (absent): at the pick step no chunk coding a superset of P is above .2, and at t = 30 the argmax over all
  chunks is not a superset of P.

P and A are reported separately on every trial, so a trial that meets one and not the other is visible.

O0. Harness or reproduction failure. R0 differs from the recorded picks; or R1 interferes, disagrees with the
circuit, or fails closure or F2; or R2 or the CF-N identity fails. Stop. Fix the harness only, never the model
or its parameters, and rerun the failed run within the reserve. If the kit's own picks have changed from the
recorded ones, that is a regression, handled outside this study.

O1. Transcription defect. D0 fails, or F3 fails, or the R1 recomputation from eq 6 as printed (Kg14Equations)
disagrees with the circuit in a way that is a term error rather than rounding. Fix the defect under RDR-094's
A0 check against Kg14Equations, then rerun once, to t = 30:
- the hold-out, seeds 0-4;
- the hold-out sizes on fresh draws, seeds 5-9 (export_fixture.py must first write r for seeds 5-9 at n = 6..9;
  today they exist only at n = 5);
- the 64-chunk gate, the 205-chunk in-sample gate and the 205-chunk out-of-sample check.

Bars: the hold-out 80 of 80 on P and A, for each of the two seed sets, 160 of 160 in all; the old gates keep
their declared P bars (320 of 320, 1025 of 1025, 1025 of 1025), with A reported. If every bar holds, the outcome
is "fixed gain holds to 3,609 chunks after a defect fix", and the study ends. If any bar fails, R1 to R4 run on
the fixed code and the study ends in O2 or O3.

O2. Fixed gain does not hold; documented. R0 to R2 pass, no defect is found, and the reading rules below give a
label. Terminal. No further runs, no gains, readings, readout, threshold, time scale or gate constants are
tried. It is recorded as a finding about the KG14-shaped field: the printed equations with the calibrated gains
do not carry KG14's fixed-parameter claim past 205 chunks, for the cause named.

The label comes from these rules, applied to the nine misses:
- H1 sufficient: CF-N gives P and A on all 80 hold-out trials, with no no-pick.
- H1 partial (k of 9): CF-N resolves k < 9 misses and creates no new miss or no-pick.
- CF-N uninformative: CF-N creates more new misses or no-picks than it resolves. The label then rests on the
  open-loop rules alone.
- Open-loop H1: the normalizer comparison of section 4 holds at t_cmp for both J and J* in at least 5 of 9
  misses.
- Open-loop H2: both numerator conditions of section 4 hold at t_cmp in at least 5 of 9 misses. The count of
  misses in which m_J*/m_J falls is reported with it.
- H5: the count of misses whose argmax at t = 30 is J.
- H6: the count of misses decided within rounding.
- H7: the count of misses with minimum Z < .99.
The label lists every rule that holds; several can hold together.

O3. Not separated; documented. R0 to R2 pass, no defect is found, and none of the CF-N, open-loop H1 or
open-loop H2 rules holds. Terminal, with the same exclusions as O2.

No outcome adds a run, a hypothesis or a bar. A trial that is a miss under P stays a miss whatever H5 shows.

## 8. Pass count

The unit U is one pass of the 80-trial hold-out on the kit at B = 1 to the crossings: 176,711 steps, 20.9 s on
one lab-m grant (T2 `094-step4-whole-step-cost`). A run to t = 30 takes 7,680 steps per trial, 614,400 per
pass: 3.48 U. The oracle step is 2.5 to 2.9 times faster than the kit's. Instrumentation is budgeted at up to
2 times. The 20 partners at 205 chunks cost about 1/17 per step of a 3,609-chunk trial and are inside the
rounding below.

| Run | Trials | Window | Vehicle | U |
| --- | --- | --- | --- | --- |
| R0 | 100 | to pick | kit | 1 |
| R1 | 100 | to t = 30 | kit, instrumented | 8 |
| R2 | 100 | to t = 30 | oracle | 2 |
| R3 | 100 | to t = 30 | oracle, instrumented | 4, plus 4 if rerun at 2^-9 |
| O1 reserve | hold-out seeds 0-4 and 5-9 to t = 30 (7); 64/205 gates and out-of-sample to t = 30 (11, from out-of-sample's 6.5 s per seed to the crossing); R1 again (8); R0 again (1) | | kit | 27 |
| Total | | | | 46 |

The cap is 50 U: 1,045 s, about 17 minutes, or 0.29 h. Exceeding it needs an amendment before the run. Without
O1 the study uses at most 19 U, about 7 minutes. R4 is the Python probe on 18 trials; it is not a kit pass, and
its budget is 30 minutes wall.

The bead's rule puts P2 (`lamina-8k8`, formerly ART-q1c2.3) first only if passes × 20.9 s > 8 h, that is above
1,377 passes. At 50 passes the cap is 0.29 h, so P2 does not precede this study.

## 9. Code, files and commands

Test tree, package `com.hellblazer.lamina.cortical.kg14`:

- `Kg14ScaleStudy`: the harness, in the shape of `Kg14OutOfSample`. It holds the trial set, J and J* selection,
  the read-only observer, the double term recomputation and class split, Γ accumulation, the post-pick
  continuation to t = 30, and the writers. It writes each trial's files as the trial finishes.
- `Kg14Oracle`: one added constructor that takes a per-size normalizer, for CF-N. The default path is unchanged,
  and `Kg14OracleTest` must still pass. `Kg14Equations` takes the same override for R3's recomputation and
  self-rate.
- `Kg14ScaleStudyHarnessTest`, fast and untagged. It covers D0 (F1, F5, the class partition), the observer's
  non-interference and closure on a short 64-chunk run, recomputed m equal to `circuit.masking` at 64 and 205
  chunks, ff = 0 for J and the J+ of a 205-chunk prefix, CF-N's identity at n = 5 on four lists, and the
  analytic norm table of section 3.
- `Kg14ScaleStudyTest`, `@Tag("slow")`. One `@Test` per run, R0 to R3, ordered by `@TestMethodOrder`. Each run
  writes its own files and its gate result, and the next run assumes the previous gate passed. No run is folded
  into another's method.
- `Kg14ScaleFixedGainTest`, `@Tag("slow")`, written only if O1 is entered: the O1 reruns against the section 7
  bars.
- `docs/masking-field/kg14-probe/scale_probe_check.py`: R4, using `kg14.py simulate` with snapshots.

Output, in `docs/masking-field/kg14-scale-study/`, or in `-Dkg14.scale.dir`:

- `static-checks.txt`: D0.
- `reproduction.txt`: R0 against the fixtures; R1 non-interference, agreement, closure, F2 and F3; R2
  equivalence; CF-N identity.
- `trials.tsv`: one row per trial and run. Columns: n, seed, list, pick, P, A, J, J*, the twin count, t_pick,
  G(t_pick), c_J and c_J* at the pick, argmax at t = 30, minimum Z, largest self-rate × dt.
- `trace/n<n>-s<seed>-l<len>.tsv` (R1) and `trace-cfn/...` (R3): the recorded rows of section 5. Committed as `trace.tar.gz` and `trace-cfn.tar.gz`; unpack with `tar -xzf` from this directory (see README.md).
- `gap.tsv`: Γ_term at the pick and at t = 30 per trial, with the closure residual.
- `scaling.tsv`: the scaling table.
- `cf-n.tsv`: R3 per trial, P, A, and resolved, new miss or no-pick.
- `probe-check.txt`: R4.
- `summary.txt`: the outcome (O0 to O3), the label rules each with its count, and the passes used.

Commands. Run them from the lamina checkout. Light commands run locally; anything with a full pass goes
through `lab-remote`, in the background, with output to a file.

```
./mvnw -q test -Dtest=Kg14ScaleStudyHarnessTest
lab-remote -c lab-m --fetch docs/masking-field/kg14-scale-study -- \
  ./mvnw -q test -Dtest=Kg14ScaleStudyTest -Dsurefire.excludedGroups=none \
  -Dkg14.scale.dir=docs/masking-field/kg14-scale-study
python3 -I -W ignore docs/masking-field/kg14-probe/scale_probe_check.py docs/masking-field/kg14-scale-study
```

The `lab-remote` line runs as a background Bash command, with its output redirected to a file in the session
scratchpad. Run the probe check the way `oos_probe_check.py` was run; if it exceeds a few minutes, use
`lab-remote -c lab-s`.

## 10. Amendments

An amendment is dated, written into this file and noted on `lamina-8jf` before the run it governs. It may fix a
harness defect, the reserve, or a file name. It may not change a bar, a reading rule, the trial set, a gain, a
reading, the readout or the step after data that the change would affect exist. The one exception is the
pre-declared 2^-9 rerun of R3.

Amendment 1, 2026-12-09, before any study run (harness tolerances, section 5; no bar changes). Harness
validation on a handful of trials at n = 8 and 9 measured the recomputed-against-circuit m at 3.4e-5 relative
(n = 9, seed 0, list 0; traced to the circuit's FP32 sum over 3,609 terms at m about 1.3e-6, unchanged with a
double sum of float g) and closure at t = 30 at 1.08e-4 (n = 9, seed 1, list 0 1). Both are under the 1e-3
term-error line. The two bounds are widened once, to the FP32 rounding bounds that cover the measured values:
the recomputation bound to 2.2e-4 relative (3,609 x 2^-24, the worst-case relative error of a 3,609-term FP32
sum), and the closure bound at t = 30 to 4.6e-4 (7,680 steps x 2^-24). The pick-step closure bound (1e-5) is
unchanged. The harness printed open-loop output for two trials during validation (n = 6 seed 0 list 0 1; n = 9
seed 2 list 0 1 2); nothing was changed in response.

Amendment 2, 2026-12-09, before any study run (owner's decision on an ambiguous reading rule). H2's second
condition, "the largest share against J in the classes TWINS and SUPER", is scored under both readings: (a) the
single largest class is TWINS or SUPER; (b) TWINS and SUPER together exceed every other class. Open-loop H2 holds
only when both readings hold in at least 5 of 9 misses. When they disagree, open-loop H2 does not hold, and if no
other rule holds the outcome is O3. The summary reports both counts.

## 11. Decisions for the owner

1. CF-N. This protocol includes it as a diagnostic lesion that cannot be adopted. Striking it before R0 leaves
   the labels to the open-loop rules.
2. The A half of the pair on the old gates. A is the bar on this study's hold-out runs. Making it a gating
   requirement on the 64- and 205-chunk gates and the out-of-sample check, rather than reported, changes
   pre-declared criteria, so it is the owner's call. The default here is to report it.
3. The answer's scope. With no paper-derived arm, the study can answer "yes, a fixed-gain field holds to 3,609"
   only through a defect fix (O1). Otherwise it ends in O2 or O3. Scaling the gains with field size, a
   different normalizer, or active gates would each be a new design outside KG14's print, needing its own RDR.

## 12. Revision notes after the study

Added 2026-12-12 (lamina-yc7, lamina-mi8); the protocol above is as declared and is not rewritten.

1. Trials are draws. The field is unchanged by relabeling the items, so every list of one length in one draw has one outcome. The counts "1025 of 1025" and "320 of 320" in the Question and in section 7 are lists, and each is 5 draws at 4 lengths: 20 outcomes, all exact, which gives a Wilson lower bound of .566 and cannot meet a .95 bar. The 80 hold-out trials are one list per length in each draw, so 71 of 80 and its 9 misses are counts of draws and lengths. They stand as declared, and `README.md` and `summary.txt` say so.
2. The protocol runs the field with learning off. The learned arm at 516 to 3,609 chunks is a separate study (`docs/masking-field/kg14-scale-learned`); its order confusion at n = 6 and 7 was a commitment defect, fixed in f3d3aab, and after the fix the learned arm is exact at both sizes (d990be9). Nothing in this protocol's bars, readings or outcome changes.
