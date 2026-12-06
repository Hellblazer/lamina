# Transcription: Grossberg & Kazerounian (2011), cARTWORD model

Source: Grossberg, S. & Kazerounian, S. (2011), "Laminar cortical dynamics of conscious speech perception", J. Acoust. Soc. Am. 130(1), 440-460. Transcribed from page images cw-09 to cw-16 (journal pp. 448-455). Equations are written as printed. "[as printed]" marks a form I read as a typo or inconsistency. Items not given in the paper are marked "not stated". Figure-derived values are marked "figure-read".

## 1. Equations

Pages are journal pages.

**Eq. (1), p. 451.** C_m d/dt V(t) = -[V(t) - E_leak] gamma_leak - [V(t) - E_excit] gamma_excit(t) - [V(t) - E_inhib] gamma_inhib(t).
Text (p. 451): C_m is a constant membrane capacitance; E_excit, E_inhib, E_leak are excitatory, inhibitory and passive reversal potentials; gamma_leak is a constant leakage conductance; gamma_excit(t) and gamma_inhib(t) are total excitatory and inhibitory inputs.

**Eq. (2), p. 452.** V = (E_leak gamma_leak + E_excit gamma_excit + E_inhib gamma_inhib) / (gamma_leak + gamma_excit + gamma_inhib).

**Eq. (3), p. 452.** dx_i/dt = -A x_i + (B - x_i) P_i - (x_i + C) Q_i.
Text (p. 452): 0 is the passive equilibrium; B > 0 is the excitatory saturation point; -C <= 0 is the inhibitory saturation point; P_i is total excitatory input; Q_i is total inhibitory input. No formula for A, P_i or Q_i is given.

**Eq. (4), p. 452.** dF_i/dt = -0.1 F_i + (1 - F_i) { I_i + b E_i + [C_i^(I) - gamma_I]^+ + 3 G^(L) f1([Y_i - gamma_Y]^+) Z_i^(Y,F) } - 4 F_i { sum_{k != i} [C_k^(I) - gamma_I]^+ }.
Note: the sum over k != i is printed under the sum sign. The braces are as printed.

**Eq. (5), p. 452.** f1(w) = w^2 / (0.01^2 + w^2).

**Eq. (6), p. 452.** G^(L) = H{ sum_j max[ C_J^(L) - gamma_L, 0 ] }.
Text (p. 452): H(w) = 1 if w > 0 and 0 otherwise; gamma_L = 0.2. The sum index j is printed below the sum sign.

**Eq. (7), p. 452.** dZ_i^(Y,F)/dt = epsilon [1 - Z_i^(Y,F)] - Z_i^(Y,F) { lambda [Y_i - gamma_Y]^+ + mu ([Y_i - gamma_Y]^+)^2 }.

**Eq. (8), p. 453.** dE_i/dt = -0.1 E_i + (1 - E_i) [ e I_i + e F_i Z_i^(F,E) ] - e E_i [ sum_{k != i} (I_k + F_k) ].
Text (p. 453): the sum over k != i is the off-surround input; e = 0.05.

**Eq. (9), p. 453.** dZ_i^(F,E)/dt = epsilon [1 - Z_i^(F,E)] - Z_i^(F,E) { lambda [F_i - gamma_F]^+ + mu ([F_i - gamma_F]^+)^2 }.

**Eq. (10), p. 453.** dC_i^(I)/dt = -0.1 C_i^(I) + (1 - C_i^(I)) { 2 e E_i Z_i^(E,I) + Psi f2([C_i^(I) - gamma_I]^+) }.
Text (p. 453): Psi = 0.125 scales the self-excitatory feedback term.

**Eq. (11), p. 453.** dZ_i^(E,I)/dt = epsilon [1 - Z_i^(E,I)] - Z_i^(E,I) [ lambda E_i + mu (E_i)^2 ].
Note: no rectification is printed on E_i here. See section 6.

**Eq. (12), p. 453.** f2(w) = w^2 / (1^2 + w^2).

**Eq. (13), p. 454.** dY_i/dt = -0.1 Y_i + (1 - Y_i) [ 2 e C_i^(I) Z_i^(I,Y) + d X_i + eta H(Y_i) { f2([C_J^(L) - gamma_L]^+) M_ji } ].
Text (p. 454): d = 0.7; eta = 8 (p. 454, "scaling parameter eta = 8").

**Eq. (14), p. 454.** dZ_i^(I,Y)/dt = epsilon [1 - Z_i^(I,X)] - Z_i^(I,X) { lambda C_i^(I) + mu [C_i^(I)]^2 }.
Note: the left side is Z^(I,Y) but the right side is printed with Z^(I,X). [as printed]

**Eq. (15), p. 454.** dX_i/dt = -0.1 X_i + (1 - X_i) [ 2 e C_i^(I) Z_i^(I,X) + e Y_i ] - 1.25 X_i { sum_{k != i} [ 2 e C_k^(I) Z_k^(I,X) + e Y_k ] }.
Text (p. 454): e = 0.05 and 2e = 0.1 (the bottom-up auditory item input and feedback inputs).

**Eq. (16), p. 454.** dZ_i^(I,X)/dt = epsilon [1 - Z_i^(I,X)] - Z_i^(I,X) { lambda C_i^(I) + mu [C_i^(I)]^2 }.

**Eq. (17), p. 454-455.** 0.5 dC_J^(L)/dt = -0.1 C_J^(L) + [1 - C_J^(L)] { (70/|J|) X_i W_ij Z_i^(X,L) + |J| f2(C_J^(L) Z_j^(L)) } - [C_J^(L) + 1] x { sum_K g(C_K^(L)) |K| (1 + |K ∩ J|) / sum_K |K| (1 + |K ∩ J|) }.
Notes: the sum over i in the first term is not printed. The sum over K is printed under the sum signs. The first term is printed as 70/|J|, with |J| in the denominator.

**Eq. (18), p. 455.** dZ_i^(X,L)/dt = epsilon [1 - Z_i^(X,L)] - Z_i^(X,L) [ lambda X_i + mu (X_i)^2 ].

**Eq. (19), p. 455.** dZ_j^(L)/dt = epsilon (1 - Z_j^(L)) - Z_j^(L) { lambda C_J^(L) + mu [C_J^(L)]^2 }.
Text (p. 455): the inhibitory inputs to a list chunk C_J^(L) are shunted by [C_J^(L) + 1], keeping activity above -1.

**Eq. (20), p. 455.** g(w) = w^2 / (0.2^2 + w^2).

Equations (1) to (20) are all present. No equation numbers are missing.

## 2. Numerical constants

| Symbol | Value | Equation(s) | Page | Source |
|---|---|---|---|---|
| epsilon | 0.01 | 7, 9, 11, 14, 16, 18, 19 | 453 | text |
| lambda | 0.1 | 7, 9, 11, 14, 16, 18, 19 | 453 | text |
| mu | 3 | 7, 9, 11, 14, 16, 18, 19 | 453 | text |
| gamma_I | 0.5 | 4, 10 | 452 | text (output signal threshold) |
| gamma_Y | 0.5 | 4, 7 | 452 | text (output signal threshold) |
| gamma_L | 0.2 | 6, 13 | 452, 454 | text (gating threshold) |
| gamma_F | 0.65 | 9 | 453 | text |
| b | 0.2 | 4 | 452 | text |
| 0.1 (decay) | 0.1 | 4, 8, 10, 13, 15, 17 | 452-455 | printed |
| 3 | 3 | 4 (coefficient of G^(L) f1 Z term) | 452 | printed |
| 4 | 4 | 4 (coefficient of inhibitory sum) | 452 | printed |
| e | 0.05 | 8, 10, 13, 15 | 453-454 | text |
| 2e | 0.1 | 10, 13, 15 | 453-454 | text |
| Psi | 0.125 | 10 | 453 | text |
| d | 0.7 | 13 | 454 | text |
| eta | 8 | 13 | 454 | text |
| 1.25 | 1.25 | 15 (coefficient of off-surround) | 454 | printed |
| 0.5 (LHS factor) | 0.5 | 17 | 454 | printed |
| 70 | 70 | 17 | 454 | printed |
| 0.01 (in f1) | 0.01 | 5 (printed as 0.01^2) | 452 | printed |
| 1 (in f2) | 1 | 12 (printed as 1^2) | 453 | printed |
| 0.2 (in g) | 0.2 | 20 (printed as 0.2^2) | 455 | printed |
| W_ij (nonzero) | see section 4 | 17 | 455 | text |

Constants not given a value in the paper: A (eq. 3), B and C (eq. 3, only sign constraints), C_m, E_excit, E_inhib, E_leak, gamma_leak (eqs. 1 and 2). Their values are not stated.

## 3. Signal functions

- Threshold-linear, written [w - gamma]^+ = max(w - gamma, 0). Printed on p. 452 (for C_i^(I), Y_i) and p. 453 (for F_i). [as printed]
- f1(w) = w^2 / (0.01^2 + w^2), eq. (5), p. 452. Sigmoidal, half-saturation constant 0.01 (as printed).
- f2(w) = w^2 / (1^2 + w^2), eq. (12), p. 453. Sigmoidal, half-saturation constant 1 (as printed).
- g(w) = w^2 / (0.2^2 + w^2), eq. (20), p. 455. Sigmoidal, half-saturation constant 0.2 (as printed).
- H(w) = 1 if w > 0, 0 otherwise. Heaviside, eq. (6) and eq. (13), p. 452 and 454.
- Exponents: f1, f2 and g use squared numerator and squared denominator terms, as printed.

## 4. Weight matrices and chunk definitions

Printed weights (p. 455, text): W_11 = 0.1, W_22 = 0.1, W_33 = 0.1, W_44 = 0.1, W_55 = 0.1, W_16 = 0.15, W_26 = 0.1, W_36 = 0.05, W_17 = 0.15, W_47 = 0.1, W_57 = 0.05. All other values are 0. The paper says these values give each chunk the same total bottom-up weight.

Chunk definitions (inferred, not printed in the equations):
- The paper says the weights are "normalized such that each chunk receives the same total bottom-up weight". The sums per chunk from the printed values: chunk 6 receives W_16 + W_26 + W_36 = 0.15 + 0.1 + 0.05 = 0.30, and chunk 7 receives W_17 + W_47 + W_57 = 0.15 + 0.1 + 0.05 = 0.30 (my arithmetic). Chunks 1 to 5 each receive one weight of 0.1, which is the 0.1 on the diagonal.
- Figure captions (p. 448 Fig. 3, p. 450 Fig. 5/6, p. 451 Fig. 7) name the list chunks: singleton chunks for "1", "2", "3", "4", "5" (one per item), chunk for "1-2-3" (yellow in figures), and chunk for "1-4-5" (black in figures). From these captions and the weight pattern, chunk 6 codes 1-2-3 and chunk 7 codes 1-4-5. This mapping is my reading. Not printed as an explicit table.
- |J| is the number of items in sequence J. |K| is the number of items in sequence K. |K ∩ J| is the number of items the two sequences share. Printed on p. 455.
- The |J| normalization of bottom-up input is the factor 1/|J| (p. 455 text).

## 5. Initial conditions, method, step, time unit, input

- Initial conditions: not stated in the text I read. Figure plots (pp. 448-451) show all traces starting at 0 at t = 0 (figure-read).
- Integration method: not stated.
- Step size: not stated. p. 449 says "at each time step of the numerical integration" for the noise simulation, without a value.
- Time unit: msec. Figure axes read "time (msec)" (figure-read, pp. 448-451). Text p. 449: "50 msec square pulses" and "50 msec" noise.
- Input amplitude: not stated in text. Figure INPUT axes read 0.1 (figure-read, pp. 448-451).
- Input timing: text (p. 449) says acoustic inputs are "modeled as a series of 50 msec square pulses". Specific onsets per figure, figure-read: Fig. 3 (p. 448) blue at 0-50, green at 50-100, red at 100-150 ms. Fig. 5 (p. 450) "1" at 0-50 ms, "3" at 100-150 ms, silence 50-100 ms. Fig. 6 and Fig. 7 (pp. 450-451) noise (or "5") at 50-100 ms; "3" or "5" at 100-150 ms.
- Noise (p. 449): "at each time step of the numerical integration, a randomly chosen acoustic feature was stimulated", equivalent to stimulating all features at 1/5 normal strength. Noise amplitude and random seed: not stated.
- Parameter values for the simulations other than those listed in section 2: not stated.

## 6. Ambiguities

1. Eq. (14), p. 454: left side is Z_i^(I,Y), right side is written with Z_i^(I,X). Eq. (13) uses Z_i^(I,Y). I read the left side as the intended name; the printed right side is as printed.
2. Eq. (11), p. 453, and eq. (16), p. 454: E_i and C_i^(I) appear without the [.]^+ rectification used in eqs. (7), (9), (14) and (19). Reading: as printed, no rectification.
3. Eq. (9), p. 453, uses [F_i - gamma_F]^+ but eq. (8) uses F_i unrectified in the shunted inputs. Reading: as printed.
4. Eq. (13), p. 454: the term "d X_i" is a product of the constant d = 0.7 and X_i (text: "dX_i, where d = 0.7"). It can be misread as a derivative. Reading: d X_i product.
5. Eq. (13), p. 454: M_ji uses index j, which is not summed; the sum over j or the index linking j to J is not printed. Reading: M_ji fixed per cell pair, as printed.
6. Eq. (17), p. 454-455: the first term has "X_i W_ij Z_i^(X,L)" with no printed sum over i, and the second term uses "f2(C_J Z_j)" with index j, while the cell is labelled J. The sum over K is printed below the sum sign. Reading: sums over i and j are implied; not printed.
7. Eq. (17), p. 454: the printed "0.5" on the LHS and the "70/|J|" factor are both as printed. The time-scale effect of 0.5 is not explained in the text.
8. Eq. (4), p. 452: the brace grouping of the excitatory sum "I_i + b E_i + [C_i^(I) - gamma_I]^+ + 3 G^(L) f1(...) Z_i^(Y,F)" is as printed. I read the brace to close after Z_i^(Y,F).
9. Eq. (3): A is not given a value. P_i and Q_i are not given formulas, only descriptions on p. 452.
10. Eq. (5) and (12) and (20): the constants are printed as "0.01^2", "1^2" and "0.2^2". I read them as squared constants (0.0001, 1, 0.04). As printed.
11. Chunk identity (section 4): chunk 6 = "1-2-3" and chunk 7 = "1-4-5" is inferred from the figure captions and weight pattern, not printed as a table.
12. Eq. (6), p. 452, and eq. (17), p. 455: the sum over j (eq. 6) is printed under the sum, but the index range is not stated.
13. Input amplitude 0.1 and onsets in section 5 are read from figure axes, not from text. Figure-read values may be off by the figure's pixel resolution.
14. Initial conditions, integration method, step size and noise amplitude are not stated anywhere in the pages transcribed (pp. 448-455).
15. The text (p. 452) says gamma_I = 0.5 and gamma_Y = 0.5 are output signal thresholds. Eq. (4) uses gamma_I for the C_i term and gamma_Y in f1. The two thresholds are read as printed.

## 7. Reconciliation against the probe and RDR-093 (written after the independent pass)

The independent transcription above was diffed term by term against the probe (`docs/cartword/probe/`)
and RDR-093's equation section. One disagreement; resolved against the page image.

| Site | Transcription | Probe / RDR | Page image (p. 453) | Resolution |
| --- | --- | --- | --- | --- |
| Eq 10, bottom-up drive | 2e E_i Z_i^(E,I) (and "2e" for eq 10 in section 2) | 2 E_i Z_i^(E,I) | Equation prints "2E_iZ_i^(E,I)"; the prose below repeats "bottom up excitatory input 2E_i" | 2 E_i, no e. Sections 1 and 2 above are left as the independent reader wrote them; this row governs. |

Every other equation, constant, signal function and weight agrees. The transcription's ambiguities map to
RDR-093's open readings: unprinted sums in eqs 13 and 17 (OR-9, OR-10); the eq 14 superscript (OR-12);
eq 17's sum over K printed without K ≠ J (OR-7, selected K ≠ J); eqs 8, 11 and 16 taking E, F and C^I
unrectified as printed (probe follows the print); initial state, method, step, amplitude and onsets not
stated (OR-1 to OR-4). Chunk identity (6 = "1-2-3", 7 = "1-4-5") is read from the captions in both.

Later check (2026-12-06, RDR-093 research 8): section 2's table listed γ_L under eqs 6, 13 and 17, but neither
eq 17 nor eq 19 prints γ_L; it appears in eqs 6 and 13 only. The table row is corrected to eqs 6 and 13, which
agrees with section 1's transcription of eq 17 and the 2026-12-05 page check in T2. Eq 17's self term was then
checked against the page images of the published PDF (pp. 454-455). The equation on p. 454 prints the self term
as |J| f2(C_J^(L) Z_j^(L)), as section 1 transcribes it. The prose on p. 455 writes |J| f2(C_J^(L)) Z_j^(L) twice,
in the description after eq 17 and in the paragraph that introduces eq 19. So the paper disagrees with itself;
OR-8 records both forms. The 2026-12-05 T2 page check
(`ART_seminar/cartword-2011-constants-page-check`) wrote f2(C_J) Z_J for the equation, and that misread the
equation's self term; section 1 was right. Ambiguity 2 above names eqs 14 and 19 among the equations that use
[.]^+; section 1 transcribes their drives as raw C^I and C^L (brackets only around the squared term), and RDR-093
follows section 1. Checked against the same page images (pp. 454-455, rendered from the published PDF): eq 14
prints λC^I + μ[C^I]² and eq 19 prints λC^L + μ[C^L]², with square brackets as grouping and no + superscript.
Section 1 is right; ambiguity 2 is wrong for eqs 14 and 19. The page images are not in this repository.
