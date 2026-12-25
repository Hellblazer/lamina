# Masking field: K&G 2014 Figs 6–8 do not follow from the printed equations

Date: 2026-12-05. Port under test: `MaskingField` at 82814eb (Eqs 6–10, 12
of Kazerounian & Grossberg 2014). An independent audit found the port matches
the printed equations term by term. E, F, L and H are printed nowhere, in this
paper or in the other masking-field papers in T3; the paper says only that the
field "was tuned". Only E·L, E·H and F are identifiable.

## Digitized targets

`data/ref.tsv` (set means, 15 sets × 9 panels) and `data/digitized.json`
(per chunk), read from the printed Figs 6–8, about ±1 px.

Correction note, 2026-12-25 (lamina-tj7.13): the 1-chunk values of Figs 6A, 7A and 8A in these files are 3 to 4 percent low. Measured again they are 14.24, 10.14 and 8.94 (× 10⁻⁴), so the size ratios below read 1 : 0.77 : 0.54 : 0.42. The growth between panels is unchanged, and so is the exclusion of τ = 4 ([kg14-units](kg14-units/README.md)). The files are left as they were.

In every A panel (Fig 6A t=1.4859, 7A t=1.1207, 8A t=1.0207), chunk activity
by size relative to the 1-chunk is 1 : 0.797 : 0.557 : 0.435, within-group
CV 4–5%. Growth between the A panels gives decay k = A/τ ≈ 0.27, so τ ≈ 1.85
at A = 0.5. That excludes both τ = 4 (the printed 4 dc/dt) and τ = 1.

## Finding 1: panel A is out of reach of the printed equations

At the A times only item 1 has been presented and c ~ 1e-3, so f, g ≈ 0 and
each chunk grows in proportion to its bottom-up drive B·x₁·W₁ⱼ. Eq 8 weights
sum to 1 per chunk, so the drive ratios are the weight ratios, ≈ 1/|J|
(0.50, 0.33, 0.25), whatever E, F, L, H are. A 12,288-point grid (E·L 0–1000,
F 0–10, E·H 0–1e6, τ 1 and 4, balanced and Eq 8 weights, four readings of the
feedforward-inhibition domain) confirmed it: the best maximum deviation from
the figure's ratios was 0.124, reached only where the shunt stalls growth.

## Finding 2: a fit exists only under unprinted readings, and does not generalize

These readings together reproduce the 4-item figures quantitatively:
- rectified f and g;
- masking summed over K ≠ J;
- τ ≈ 2;
- a size profile on the bottom-up weights matching panel A, which is close to
  (1−p_|J|)/|J| for |J| ≥ 2, with the 1-chunk about 30% low.

The best point (τ 2, F 0.015, E·L 1, weight CV 0.04, seed 1) matches the choice
times 10.57 / 9.2 / 9.3–9.4 against 10.96 / 9.27 / 9.53 only on E·H
20.4k–20.9k. Panel errors are 2–6%, except 6B at 39%.

That fit is not a parameter set:
- **Noise seed.** Seed 2 moves the ridge. Seeds 3, 4 and 6 have no correct
  region. With zero weight noise, permutations tie and nothing wins.
- **N = 1.** A 1-chunk never wins at any setting tried.
- **Held out, 5 items (205 chunks), not used for fitting.** At the fit point,
  N = 2 picks a 3-chunk. Over 6 seeds × 5 values of E·H, N = 2..4 are all
  correct in 10 of 30 settings. The paper says selectivity held with
  parameters unchanged from 4 to 9 items.

## Finding 3: the selectivity protocol used balanced weights

Section 7.2 of the paper says: "In the selectivity simulations in Section 7.1, the initial weights for the bottom-up filter were chosen in a balanced way to prevent random growth from biasing the competition." The selectivity claim of Section 7.1 (4 to 9 items, parameters unchanged) therefore used balanced weights. The port's selectivity runs above used the Eq 8 random weights, so the held-out 5-item check in Finding 2 does not follow the paper's protocol. Re-running the selectivity check with balanced weights is open.

## Status

The port stays faithful to the printed equations. `figure8_gate` stays
disabled; its reason now cites this note. Probe code and all outputs:
`dyad-reference/masking-field-fig6-8/`. T2: `ART_seminar /
masking-field-fig6-8-replication`.
