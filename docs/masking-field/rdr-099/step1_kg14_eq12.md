# RDR-099 Phase 0 Step 1 (lamina-fs7.1): KG14 eq 12 on the double probe

Design of record: `docs/rdr/RDR-099-list-chunk-learning-from-naive-weights-on-the-kit.md` (Phase 0 Step 1, "Pre-declared
criteria (KG14 target)", "Outcomes (KG14 target)"). This file records what the probe measured, the restated prediction,
the U0 median tolerance derived from probe data only, and the order the scorer applies. The RDR text is not yet amended;
every other criterion in it stands as written. Two changes to it, both owner-approved and pre-data, are listed under "Where this differs from the RDR": the
outcome order (owner-approved 2026-12-09) and the median tolerance (0.6%, sum rule, owner-approved 2026-12-09, replacing the RDR's 10%).
The RDR amendment that records them is lamina-fs7.14.

## Files

- `../kg14-probe/kg14.py`: extended with `learning_trial` (eq 12, the OR-1 to OR-4 trial loop, explicit Euler in
  double at dt 2^-8, the chosen gains, ff reading out1, rectified f) and `own_lists`. It imports no kit code.
- `probe_eq12.py`: the driver. `trial0 SEED`, `passes SEED N`, `check [DIR]`, `summary [DIR]`.
- `probe_trial0_seed{5..9}.json.gz`: learning off, all 205 lists from rest at W(0): winner and crossing time per list;
  gate integral of every chunk on every trial (`gamma[j][k]`, own-items sum); per-step |dW| and its ratio to half an
  FP32 ulp; the OR-3 difference counts; x at the end of every trial; the first-order increment each chunk gets from
  its own trial and from the other lists' trials; the targets T_j; the same lists on the converged field.
- `probe_2pass_seed5.json.gz`: 2 passes (410 trials) of eq 12 applied in double, W shared and updated every step: the
  winner and crossing time of every trial, the winner's gate integral, the N3 quantity, and W of all 205 chunks after
  each pass. This is control (b)'s reference for Phase 1 Step 5.
- `probe_eq12.out`: the printed record, `probe_eq12.py summary` in full (the check line, then each seed). Every number
  below comes from it except the OR-3 all-items ratio noted in the OR-3 bullet.

Cost: `probe_eq12.py trial0` for the five seeds took about 1 minute wall on 14 local cores (two passes over the 205
lists per seed: W(0) and the converged field; seed 5 adds a 10% field and one learning trial per chunk, 275 CPU
seconds). The 2 passes ran serially in about 2 minutes. The lists are numbered by the chunk that codes them
(`own_lists`: items by descending weight), which is `Field.sets` order, the kit's chunk order
(`Kg14Description` documents the same order).

## Checks

- Learning off, seed 5: 205 of 205 lists are won by their own chunk, and `kg14.simulate_euler` gives the same winner
  and the same crossing time on all 205 (difference 0). Seeds 6 to 9 are 205 of 205 at trial 0 as well.
- Spike cross-check, seed 5, input .01 (`spike_eq12_scale.out`): gamma of [0], [0,1], [2,0,1], [0,1,2,3], [3,1,4,2] is
  1.312e-05, 2.955e-05, 4.833e-05, 6.979e-05, 6.979e-05 against the spike's 1.31e-05, 2.96e-05, 4.83e-05, 6.98e-05,
  6.98e-05: equal to the digits the spike printed. The largest non-winner gate integral over the winner's is
  2.65e-04, 5.39e-04, 4.38e-04, 7.75e-04, 7.75e-04, at most .08%, as the spike found.
- One learning trial per chunk from W(0) (seed 5, learning on, double): 1 - d_j equals 1 - exp(-gamma_j) within
  5.0e-05 relative on all 200 multi-item chunks. That is control (f)'s quantity, in double.

## Trial-0 record

Seed 5 (the seeds differ in the fourth digit, below).

- gamma_j depends on the list length only (the winner's x and c do not depend on which items): 1-item 1.312e-05, 2-item
  2.955e-05, 3-item 4.833e-05, 4-item 6.979e-05. Seeds 5 to 9, all 205 chunks: 1.311e-05 to 6.983e-05. The 200
  multi-item chunks: 2.954e-05 to 6.983e-05. Crossing time 9.2 to 11.9 on seed 5, the latest per seed 11.5 to 12.3; no trial
  ends without a winner.
- nu_j (sum of the chunk's gate integrals over the 204 trials of one pass on which it is not the winner): 3.0e-08 to
  1.8e-07 on seed 5; 3.0e-08 to 2.1e-07 over seeds 5 to 9. nu_j / gamma_j: .10% to .26% on seed 5 (2-item .102%,
  3-item .155%, 4-item .258%); .10% to .34% over seeds.
- First-order movement the other lists' trials give a chunk, as a fraction of its own trial's: along the direction to T_j,
  -.07% to +.12% on seed 5, -.68% to +.17% over seeds; its norm, at most .32% on seed 5 and .68% over seeds (seed 7).
  Every net value is above -1, so no chunk is pulled backward overall and N2's 1e-6 rise cannot come from this effect.
- N3 quantity, largest non-winner gate integral over the winner's, per trial: at most .077% on seed 5 and .12% over
  seeds (seed 7), against the 1% bound. With the all-items sum in place of OR-3's own-items sum it is the same
  to the digits printed.
- Per-step |dW| against half an FP32 ulp at that weight: at most .099 on seed 5 and .20 over seeds (seed 8). The
  largest per-step |dW| is 1.5e-09 on seed 5, 2.7e-09 over seeds. Every step is below half an ulp, which is
  what control (d) needs: plain FP32 round-to-nearest drops every increment.
- OR-3 (own-items sum against all-items sum): on seed 5 the two differ on 21,280 steps with some gate open, in 200 of
  the 205 trials (the five singleton lists excepted); on seeds 6 to 9, 20,560 to 20,860. They never differ for the
  trial's winner: 0 steps on all 1,025 trials (5 seeds of 205). The winner's gate integral differs between the two sums
  by 3e-12 relative at most. The steps belong to non-winners (chunks with an item outside J active), which is the case
  the RDR says cannot happen to the exact winner; it does not. The RDR's OR-3 Critical Assumption is supported: 0 of
  1,025 winner trials differ; nu_j with the all-items sum over nu_j with the own-items sum is at most 1.0016 over the
  200 multi-item chunks and seeds (seed 5 1.00158, seeds 6 to 9 1.00094 to 1.00160); the N3 quantity is identical
  to the digits printed (the sensitivity line in `probe_eq12.out`). The nu ratio is not in the `.json.gz` files, so
  it is not in `probe_eq12.out`; it came from rerunning the five trial-0 passes with `gamma_all` kept for every chunk.
- 2 passes, seed 5 (eq 12 applied, double): own chunk wins 205 of 205 on both passes, no trial without a winner, N3
  quantity at most .077% over 410 trials, per-step ratio at most .099. After pass 1 the median of 1 - d_j is
  6.975e-05, after pass 2 1.395e-04. Against 1 - exp(-p gamma_j) the relative difference is at most 1.2e-03
  (median 5.8e-04) after either pass: that is the other lists' trials, within the .26% to .32% the tolerance
  below carries.

## Restated prediction

1 - d_j(end) = 1 - exp(-440 gamma_j) per multi-item chunk, with gamma_j from the probe's own-trial integral at
trial 0 (T_j from x at the end of that trial).

| chunks | gamma_j (seed 5) | predicted 1 - d_j(end) |
|--------|------------------|------------------------|
| 20 two-item | 2.955e-05 | .01292 |
| 60 three-item | 4.833e-05 | .02104 |
| 120 four-item | 6.979e-05 | .03024 |

The median of the 200 is a four-item chunk (ranks 100 and 101 of 200 fall among the 120 four-item chunks):
.030242 on seed 5, and .030253, .030258, .030248, .030254 on seeds 6 to 9. Spike 1 put it between .005 and .05;
it is .030. So E1 is predicted to hold (every d_j < 1), E1c (d_j <= .1) is predicted to fail for every
multi-item chunk, and the predicted outcome is U2, as the RDR says.

## The U0 median rule (tolerance 0.6%, owner-approved 2026-12-09, replacing the RDR's 10%)

Rule. For each full-span seed, M_kit is the median over the 200 multi-item chunks of the kit's exact end-of-span
1 - d_j (value hi - lo, target T_j from this file's trial-0 record), and M_pred is the median of 1 - exp(-440 gamma_j)
with that seed's gamma_j from `probe_trial0_seed<seed>.json.gz`. The median misses when

    | M_kit / M_pred - 1 |  >  t,

where t = 0.6% (sum rule below; owner-approved 2026-12-09, before any kit run).

The tolerance is the same for every seed. It comes from probe data only; no kit learning run was used.
The two ways to combine term 2 below give a largest seed value of .489% (max rule) or .545% (sum rule). The sum
rule is the sound one, and a declared value with margin is 0.6%: the largest seed value rounded up to the next
0.1 point, kept above it. The max rule's 0.5% was not adopted, since the sum rule's largest value is above it.

Derivation. Chunk j's prediction p_j = 1 - exp(-s_j), s_j = 440 gamma_j. Three things move the kit's exponent away
from s_j; each is a relative error a on s, and a relative error a on s moves p by a s / (e^s - 1) <= a.

1. Other lists' trials. Over one pass chunk j also receives gate integral nu_j on the 204 trials it does not win, and
   that pulls it toward other targets. The relative change to its progress is bounded by the larger of nu_j / gamma_j
   (at most .34%) and the norm of the other lists' first-order increment over the own increment (at most .68%;
   the second is larger because other targets sit at different distances from W than T_j does). Maximum over
   200 chunks and seeds 5 to 9: .68%. The norm is conservative: it counts the components of the other lists'
   increment that are perpendicular to the direction to T_j, which do not change d_j to first order. On seed 5 the
   four-item chunks have a signed component of -.063% along that direction against a norm of .317%.
2. gamma_j changing as W moves, and the crossing landing a step earlier or later. Measured: gamma_j with every
   chunk set to its own target (tau = 1, all seeds) and 10% of the way (seed 5) differs from gamma_j at W(0) by at
   most .065% (3.4e-04 to 5.6e-04 on seed 5). The price of the crossing moving one step is the last step's increment
   over gamma_j: .0815% on two-item chunks, .0804% on three-item, .0798% on four-item (seed 5). The two effects are
   separate: one is the field's weights moving, the other is where the trial stops. So they add, per chunk:
   term 2 = conv + last, at most .136% on seed 5 (.056% + .082%) and .145% on seed 6. Taking the larger of the two
   instead, max(conv, last), gives .082% at most. Both rules are printed by `tolerance(D, v, rule)` in
   `probe_eq12.py`; the sum rule is the one this file proposes.
3. The kit's own-trial rate against the probe's, bounded by control (f) at 1e-3 relative. It is added in full, since
   an error in the kit's per-trial rate repeats on every own trial and does not average out.

a_j = (1) + (2) + (3); its maximum over chunks is, on seed 5, .50% (max rule) or .55% (sum rule), and on seed 7 .87% under
both. The median of the 200 values p_j (1 + e_j), e_j = a_j s_j / (e^s_j - 1), and the median of p_j (1 - e_j), bound the
kit's median. The relative half-width of that interval around the median of p_j, the larger side, is the seed's
tolerance:

| seed | M_pred | tolerance, max rule | tolerance, sum rule | interval for the kit's median, sum rule |
|------|--------|---------------------|---------------------|-----------------------------------------|
| 5 | .030242 | .489% | .545% | .030077 to .030407 |
| 6 | .030253 | .452% | .470% | .030111 to .030396 |
| 7 | .030258 | .424% | .428% | .030128 to .030387 |
| 8 | .030248 | .464% | .500% | .030097 to .030399 |
| 9 | .030254 | .467% | .482% | .030108 to .030400 |

Under the max rule the largest is .489% and under the sum rule .545% (seed 5). The sum rule's value rounds up to
0.6% as the declared tolerance (owner-approved 2026-12-09). The code is `tolerance()` in `probe_eq12.py`; `summary` prints both rules.
Terms 1 and 2 are first order at W(0); W moves 3% of the way at most, and the 2-pass record agrees with the first-order
law to 1.2e-3 relative (above). The three predicted values (2-, 3-, 4-item) mean the median is the 4-item value;
the interval above accounts for that by taking the median of the perturbed values, not a bound on one chunk.

## Precedence the scorer applies (owner-approved 2026-12-09)

1. Controls (a) to (f). Any failure is U0, no outcome: fix the harness, never the model, and rerun.
2. The must-not criteria, in this order: U3s (E2 after checkpoint 0, or N1), U3e (N2), U3l (N3). A failure is the
   outcome U3 with its letter, and the record names the failing chunks and lists. The median is not compared first,
   so a physical miss is reported as U3 and not routed to "fix the harness".
3. The median rule above. A miss is U0 (harness fault, fix and rerun); a pass continues.
4. U1, U2, U4 in the RDR's definitions: U1 when E1 and E1c hold on every full-span seed and E2, N1, N2, N3 on every
   seed; U2 when E1 holds on every full-span seed and E1c fails; U4 when some multi-item chunk on a full-span seed
   ends with d_j >= 1.

The median rule runs only on full-span seeds. Seeds 6 to 9 at 40 passes (the contingency) are scored for E2, N1, N2
and N3 only.

## Where this differs from the RDR

Changes, owner-approved 2026-12-09 (2):

- Order of outcomes (owner-approved 2026-12-09). The RDR lists U0 first and folds the median into it; carry item 4 and
  the owner's approval put the must-not outcomes ahead of the median test. The RDR text is unchanged. fs7.14's wording
  amendment has to record the old and the new order (pre-data).
- Median tolerance (0.6%, owner-approved 2026-12-09; replaces the RDR's 10%). The RDR says a miss of more
  than 10% relative is U0 and that 10% "bounds" the other lists' trials and gamma_j drift. The measured bound on
  those effects is about 17 times smaller (.6% against 10%; the max rule's .5% would be 20 times). This tightens the
  test. Under the 10% a kit median anywhere in .0272 to .0333 passes; under 0.6% only .03006 to .03042 passes
  (seed 5). The amendment would record both.

Observations that change no criterion or threshold (3):

- The U2 text says the rate shortfall is for "439 own presentations", while the prediction and the span are 440 passes
  (440 own presentations). The 439 is 90,000/205 from discovery 3 (439.02); the span is 440. This file uses 440, as
  the prediction formula does. No threshold depends on the 439.
- T_j is defined differently in the two places. The RDR takes x at the start of the gate-open part of the trial; this
  file takes x at the end of the trial. They are equal, because x does not change after the last item is stored.
- The spike's per-step ratio of .05 to .10 is seed 5; the other seeds go to .20 (seed 8). Still below half an ulp
  by a factor of 2.5 or more, so control (d) is unaffected. The spike's ".08%" non-winner figure is likewise seed 5;
  seeds 6 to 9 reach .12%, far under the 1% N3 bound.
