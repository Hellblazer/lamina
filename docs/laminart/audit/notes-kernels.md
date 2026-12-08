# LAMINART audit: kernels

Scope: every spatial kernel of the double-precision copy `LaminartEquations` (test side), its discretisation, centre
and orientation conventions, normalisation, boundary handling, and the CENTRE colour-bin reading. The question behind
the audit is whether RDR-097 is tuning parameters to make the paper match broken code. Sources: R&G 2001 (T3
f2620cec and its chunks 459bc2c4, be48ab2a, 40fc1d5c, a5ebef6d, b1b240cf), G&R 2000 (T3 069bc31e, 4da7642e), G&W 2001
(T3 cd2a82ef). Test: `src/test/java/com/hellblazer/lamina/cortical/laminart/LaminartAuditKernelsTest.java`.

## Answer to symptom 3

W as built is not mirror-symmetric. Every digitized W file differs from its up-down, left-right and point mirrors by
exactly one colour bin at the worst cell (W+ 0.009375, W- 0.0625), and the built taps of all eight W kernels (V1 and
V2, both r-k pairs, W+ and W-) differ from their row reflection by the same amounts. The reflection that maps grid
row 5 to row 6 is r -> 11 - r on the 12-row Fig 4 grid; on a kernel it is the tap offset da -> -da. The horizontal
plane's own kernel is the r1-k1 file turned a quarter, so its row asymmetry is the file's left-right asymmetry.

The asymmetry is in the kernel data, not in a convention. Every kernel file is odd-sized (13, 17, 21), so the centre
cell n/2 is exact; the offset sign is the same for every kernel; the 12-row grid and the Fig 4 stimulus, attention
raster and attention centre (row 5.5) are exactly row-symmetric; the zero-padding and reflecting boundaries are both
symmetric under r -> 11 - r. With symmetrised W the whole state of the copy (retina, LGN, m, z, s, x, y, C, hF, both
areas) stays row-symmetric to rounding: the largest gap is 1.4e-17 after one step and 7.6e-16 at t = 200, against
6.8e-4 at t = 200 with the printed W. No operation of the copy breaks the symmetry.

The W data are, however, not the cause of the large split. The symmetric state is unstable on Fig 4 and any seed
splits it, rounding included:

| Run (Fig 4, rest, attention on, fp64) | Stop | max \|row 5 - row 6\| V1 | V2 |
|---|---|---|---|
| p2-symw (symmetrised W) | converged by the 1e-7 rule at t = 3347 | 8.6e-10 | 1.7e-9 |
| p0-step4-unperturbed (same circuit, same start) | read at t = 40000, still moving (6.7e-4) | 0.144 | 0.119 |
| p0-step1-v21-0 (printed W, V1 not fed by V2) | converged | 0.0066 | 0.349 |

p2-symw and p0-step4-unperturbed have identical circuit fingerprints (params, options, colPad 0, 12x51, dt 0.1,
peak 0.02); one stopped on the rate rule, the other ran on. The ledger's Phase 2 step 5 sentence "On Fig 4 the rows are exactly symmetric ..., so Fig 4's row asymmetry
comes from the W kernels" therefore does not hold: the 1e-7 rule stopped the run on a slow saddle, 1.7e-9 from
symmetric and leaving it. The Phase 0 step 4 open limit ("no step separates rounding seeding an unstable state from an
asymmetric operation of the copy's own") is closed by the dynamic test here: it is rounding seeding an unstable state.
With the printed W, V1 alone (V21 = 0) settles at a forced gap of 0.0066, which is what one bin of W asymmetry does to
a stable circuit; the 0.1 to 0.4 gaps come from the coupled V2 loop amplifying it.

The slow test (`theSymmetrisedRunLeavesTheRoundingFloorSlowly`, lab host, lab-m) follows the symmetrised-W run from
rest. The whole-state row gap starts at the rounding floor and grows smoothly, with no jump that an asymmetric
operation would make:

| t | 0.1 | 100 | 500 | 1000 | 2000 | 3000 | 3250 | 3500 | 4000 |
|---|---|---|---|---|---|---|---|---|---|
| row gap | 1.4e-17 | 3.2e-16 | 4.9e-14 | 5.0e-13 | 2.2e-11 | 1.6e-9 | 4.8e-9 | 1.4e-8 | 1.3e-7 |
| largest rate | 5.6e-2 | 1.1e-3 | 1.1e-2 | 1.8e-3 | 2.0e-4 | 2.3e-7 | 1.3e-7 | 7.0e-8 | 2.1e-8 |

From t = 1750 the gap triples every 250 time units (e-fold about 230) while the largest rate falls through 1e-7 near
t = 3300. The rate rule reads the slow approach to the saddle as convergence while the unstable mode is still small;
the unstable mode then takes the run to the split state that p0-step4-unperturbed shows at t = 40000.

## Per-kernel table

| Kernel | Paper | Code | Discretisation | Verdict |
|---|---|---|---|---|
| Retina / eq 7 Gaussian G(sigma1 = 1) | eqs 1-3, 7 (eq 3 prints (q - i)^2, eq 7 prints x_ijk inside sum_pq) | `LaminartEquations.java:266, 312-318`, used at 279, 402 | 9x9 taps, 1/(2 pi sigma^2) exp(-(a^2+b^2)/2 sigma^2), not renormalised; zero outside the grid; never reflected | Matches. (q - j) and x_pqk are the only sensible readings of the two misprints. Truncation at radius 4 drops about 1e-5 of the mass. Symmetric by construction. |
| Simple cells, DOOG D^(k) | eq 10: G(i - delta cos, j - delta sin) - G(i + delta cos, j + delta sin), delta = sigma2/2, sigma2 = 0.5, theta = pi(k-1)/K, k = 1..2K | `:268-274, 320-333` | 7x7 taps, analytic; [D]+ and [-D]+ kept separately; (i, j) read as (column, row) | Matches, sign included: positive lobe at source offset -delta(cos, sin). Theta 0 and pi are row-symmetric exactly; the row reflection maps k = 2 onto k = 4 exactly; [-D^k]+ = [D^(k+K)]+ exactly (test). The (column, row) reading is the only one under which k = 1's simple cell and k = 1's H kernel (drawn vertical) are collinear, as the Fig 8 caption requires. |
| Simple / complex cell pooling | eqs 8, 9, 11, 12 | `:525-542` | S_k = gamma [R + L - \|R - L\|]+, C_k = S_k + S_(k+K) | Matches. Because eq 12 pools k and k + K, the D sign convention cannot change C. |
| W+ (layer 6 -> 4 off-surround onto y), 4 kernels per area | eq 17-18, Fig 7a (vertical only; "horizontal ... the same, but rotated by ninety degrees") | `LaminartData.java:22-30, 63-77`; `LaminartEquations.java:188-198, 338-346, 550` | 13x13 gray(64) indices, CENTRE reading cmin + (i + 0.5) d, index 0 -> 0, cmin 0 cmax 0.6 (tick-pinned); k = 2 kernels are the r1-k1 and r2-k1 files turned 90 degrees counterclockwise; source offset (a - 6, b - 6) | Data asymmetric by one bin (see above). Index bookkeeping correct: wPlus[r][k], r source, k target; out[1][0] is the r2->k1 file, out[0][1] its quarter turn (r1->k2). Rotation sense (CCW vs CW) and source-vs-target display convention are not stated; each changes a kernel by at most one bin (CW vs CCW measured at exactly one bin). |
| W- (layer 4 inhibitory interneurons) | eq 19, Fig 7b | as W+, `:439` | as W+, cmax 4.0 | As W+. |
| W in V2 | after eq 23: "all other equations and parameters for V2 are exactly the same" | `:178-179` (V2 Area reads the same files) | same taps | Justified by the text. |
| H (V1 bipole) | eq 20-21, Fig 8a; cross-orientation "approximately zero" | `:181-182, 440` | 17x17, cmax 0.9005 (fitted), same-orientation only, k = 2 from its own file | Exactly symmetric in both axes; h-r2-k2 is exactly h-r1-k1 turned (test). Centre tap is the largest (self-excitation as drawn). Cross-orientation zero is the caption's reading. |
| H^V2 | after eq 23, Fig 8b | as H | 21x21, cmax 0.6503 (fitted) | As H. |
| T+, T- (single pixel) | printed values; G&W eq 26-35 term sum_r T+_rk s_ijr | `:44-46, 183-185, 444-445` | T[r][k], r source | Index order matches G&W's T_rk. |
| Attention Gaussian | sd 1.5, peak (pp. 25-26) | `:287-292`; centre `LaminartStimuli.java:16` (5.5, 5.5) | peak exp(-d^2 / 2 sd^2), unnormalised | Matches the Fig 4a raster: rows 2-9, columns 2-9, both centred on 5.5. |
| Boundary | not stated in any of the three papers (phase1-reading.md) | `conv` `:349-359` zero outside; `convReflect` `:371-392` | zero padding default; reflect switch | Both symmetric under r -> 11 - r. Unstated in the paper, so either is an interpretation. |

## Confirmed defects (ranked)

1. Ledger conclusion, not code: Phase 2 step 5 (docs/laminart/rdr-097/ledger.md, the step 5 bullet) reads p2-symw's
   R1 = R2 = 0.000 as "exactly symmetric" and concludes the row asymmetry comes from the W kernels. The same circuit
   from the same start splits to R2 0.119 by t = 40000 (p0-step4-unperturbed). The converged gap was 1.7e-9 and
   growing. Evidence: the two run records; `aRowSymmetricInputStaysRowSymmetricToRoundingWhenWIsSymmetric`;
   `theSymmetrisedRunLeavesTheRoundingFloorSlowly` (slow). Consequence: the 1e-7 convergence rule can stop a run on a
   slow saddle, so a "converged" symmetric state is not evidence of a stable symmetric state; any RDR-097 setting
   scored R1/R2 at a converged stop near zero needs the run continued or a perturbation test.

No defect was found in the kernel code itself: no offset-sign error, no centre shift, no even-size kernel, no
asymmetric boundary, no orientation-label swap.

## Suspected defects

None in the kernel builders. One risk to note: the W data's one-bin asymmetry is real data error or real learned
asymmetry, and the papers do not say which. It does not matter for the split (symmetrised W splits too), but it sets
the size and the sign of the forced gap (0.0066 in V1 alone), so which row wins on Fig 4 is decided by digitisation.

## Justified interpretations

- (i, j) of eq 10 as (column, row): forced by collinearity of k = 1's simple cell with k = 1's drawn H kernel.
- Eq 3's (q - i)^2 read as (q - j)^2, eq 7's x_ijk read as x_pqk: misprints with one sensible reading.
- CENTRE colour-bin reading, index 0 -> 0: the unbiased point of each bin; error d/2. The top index never reaches 63
  in any file, consistent with clim set by hand rather than auto-scaled to the data. RDR-096 keeps the verdict at
  CENTRE and reports FLOOR, CEILING, ZERO_AT_HALF and eight draws; G5(b) is reading-sensitive.
- k = 2 W kernels as the k = 1 files turned 90 degrees counterclockwise: the caption says "rotated by ninety degrees"
  without a sense; the two senses differ by one bin.
- Kernel element (a, b) weights the source at (row + a - c, col + b - c) (correlation): the figures do not say
  whether they show a target's receptive field or a source's projection; for H it makes no difference (exactly
  symmetric) and for W it is one bin.
- Cross-orientation H set to 0: the Fig 8 caption.
- Zero padding at the grid edge: no boundary is printed.

## Tests

`LaminartAuditKernelsTest` (fast, about 10 s locally): odd sizes; W files one bin from each mirror; W as built not
row-symmetric, symmetrised W exactly symmetric in both axes; H exactly symmetric and the horizontal files equal the
vertical ones turned; DOOG kernels map onto each other under the row reflection and eq 10's sign; whole-state row gap
of Fig 4 over 2000 steps, symmetrised against printed W. `theSymmetrisedRunLeavesTheRoundingFloorSlowly` is tagged
slow (Fig 4 to t = 4000, gap every 250 time units).
