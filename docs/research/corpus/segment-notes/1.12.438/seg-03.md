# Stereopsis and 3D surface perception by spiking neurons in laminar cortical circuits (segment 3 of 3)

Tumbler 1.12.438. PDF pages 33 to 47. Every page was rendered (130 dpi; equation pages 34 to 43 at 200 dpi) and viewed. Pages 33 and 35 carry figures; 44 to 47 are bibliography.

## Scope

Pages 33 to 47. Printed headings with pages:

- Figure 24 and Figure 25 captions (p. 33; the simulations sit at the end of the preceding section, whose text is not in this segment)
- 4. Model Equations (p. 34)
- Integrate-and-fire neurons (p. 34)
- Figure 26 caption and LGN (p. 35)
- V1 Monocular Simple Cells (p. 36)
- V1 Layer 3B Binocular Simple Cells, with Table 1 (p. 37)
- V1 Layer 2/3 Complex Cells (p. 38)
- V2 Layer 4 Cells (p. 38)
- V2 Layer 2/3 Complex Cells, with Table 2 (p. 39 to 40)
- V2 Monocular Surface Filling-in (p. 41)
- Surface-to-Boundary Feedback Signals (p. 42)
- V4 surface (p. 43)
- References (p. 43 to 47)

This part gives the full set of model equations for a spiking stereo and surface model. The text cites Cao and Grossberg (2011) for the binocular matching equations and Cao and Grossberg (2005) only as a rate-based filling-in reference; it does not name the model it is a version of. The neuron is a conductance-based integrate-and-fire unit (eqs 1 to 6). The model runs through the stages LGN, V1 layer 4 monocular simple cells, V1 layer 3B binocular simple cells with disparity tuning, V1 layer 2/3 complex cells, V2 layer 4, V2 layer 2/3 bipole grouping with disparity filtering, V2 monocular surface filling-in with boundary gating, surface-to-boundary feedback, and a V4 binocular surface stage that gives the 3D percept w (eq 45). The two simulations on p. 33 show the layers for a binocular stimulus and a polarity-reversed da Vinci stimulus.

## Content by section

**Integrate-and-fire neurons (p. 34).** The membrane potential v obeys a shunting conductance equation with leak, excitatory and inhibitory reversal potentials (eq 1). The neuron resets to E_leak at threshold (eq 2). Eq 3 rewrites the equation with reset at zero. Eq 4 is a simplified additive form, said to have been used in some cases. A binary spike is a discretised Dirac delta (eq 5); an exponential-decay spike is eq 6. The text says the binary spike is the default unless stated otherwise, with threshold 0.2.

**LGN (p. 35 to 36).** ON and OFF cell potentials x^(L/R,+) and x^(L/R,-) are driven by the luminance I and by a 5 by 5 Gaussian off-surround (eqs 7, 8, 9). The text says LGN cells discount the illuminant and enhance scenic contrast. Fine-spike firing threshold 0.02.

**V1 monocular simple cells (p. 36 to 37).** Layer 4 cells are monocular and respond to one contrast polarity each (dark-light for +, light-dark for -). Each cell receives spiking LGN input through oriented 4 by 4 Gaussian kernels G^+ and G^- (eqs 10 to 13), with orientation k = 1, 2 and a shift s. Layer 4 then forms an on-centre off-surround network that sharpens monocular boundaries (eqs 14, 15, 16; W is a 3 by 3 kernel with 0.5 entries).

**V1 layer 3B binocular simple cells (p. 37 to 38).** Binocular cells at disparity d receive layer 4 input from the left and right eyes, shifted by s, minus inhibition from layer 3B interneurons (eq 17). Table 1 gives the allelotropic shift s for each disparity: -8 (very near), -4 (near), 0 (zero), +4 (far), +8 (very far). Inhibitory interneurons obey eqs 18 and 19, with a one-step delay. The text says these equations realise a "two-against-one" matching rule and cites Cao and Grossberg (2011) for the analysis, including the ratio constraint of Smallman and McKee (1995).

**V1 layer 2/3 complex cells (p. 38).** Binocular complex cells pool layer 3B simple cells of like orientation (eq 20). Monocular complex cells pool layer 4 simple cells (eq 21).

**V2 layer 4 (p. 38 to 39).** Monocular inputs have no depth, so they are added along both lines of sight. Eq 22 combines binocular complex-cell input, monocular input shifted by s, and surface feedback f with strength mu = 5. The text says V1 complex-cell outputs are first passed through the exponential spike of eq 6 with alpha = 500.

**V2 layer 2/3 bipole cells (p. 39 to 41).** Bipole cells g at orientation k and disparity d are driven by layer 4 input v, by two collinear long-range branches H^1 and H^2 (eq 24, with the 11 by 11 elongated kernels of eqs 25 and 26), by di-synaptic inhibitory interneurons Q^1 and Q^2 (eqs 27 and 28), by a refractory term R (eq 29), and by line-of-sight disparity inhibition P (eq 30, with the coefficient matrix in Table 2). The text says the disparity filter is symmetric about the fixation plane and favours it, because the fixation plane inhibits the near and far planes more than they inhibit it (Table 2). The grouping mechanism is attributed to Grossberg and Mingolla (1985a, 1985b), Grossberg (1999a) and Grossberg and Raizada (2000).

**V2 monocular surface filling-in (p. 41 to 42).** ON and OFF surface cells F^(L/R,+) and F^(L/R,-) diffuse over the four nearest neighbours N_ij (eqs 31 to 33), with bottom-up LGN input x-hat (eqs 34, 35; the shift s enters with opposite signs for the two eyes). Boundary gating Psi (eq 36) habituates in response to the boundary spikes G-hat (eq 37). The text says a steady-state inverse of boundaries, as in Grossberg and Todorovic (1988), cannot be used here because the boundaries are discrete spikes. Eq 38 sums the bipole output over orientation.

**Surface-to-boundary feedback (p. 42 to 43).** Oriented filters of the filled-in activity give surface contour signals f (eqs 39, 40), summed into f-hat (eq 41). Eq 42 gives the slow exponential spike with alpha = 10.

**V4 surface (p. 43).** V4 ON and OFF cells sum the left and right LGN inputs (eq 43) and fill in with the same law as eqs 31 and 32 (eq 44). The 3D percept w_ijd is the time average of the ON minus OFF firing rate from t0 = 500 to T = 2000 (eq 45). The text says the network is run for 2000 iterations and that spikes are counted from the 500th.

**References (p. 43 to 47).** Bibliography. Page 43 is partly bibliography (from Abbott et al. 1997 to Cao and Grossberg 2011). Pages 44 to 47 are wholly bibliography.

## Architecture and mechanisms

- Spiking neuron: conductance-based integrate-and-fire (eq 1), reset at threshold (eq 2), binary spike (eq 5) or exponential-decay spike (eq 6), p. 34.
- LGN ON and OFF cells with on-centre and 5 by 5 Gaussian off-surround, p. 36.
- V1 layer 4 monocular simple cells, polarity-specific, oriented, with on-centre off-surround sharpening, p. 36 to 37.
- V1 layer 3B binocular simple cells with disparity tuning from left-right shift s and two-against-one matching with recurrent inhibitory interneurons, p. 37 to 38.
- V1 complex cells, binocular (from 3B) and monocular (from layer 4), p. 38.
- V2 layer 4 with binocular, monocular and surface-feedback inputs, p. 38 to 39.
- V2 layer 2/3 bipole cells with collinear excitation, di-synaptic inhibition, refractory period, and disparity filter P, p. 39 to 40.
- V2 thin-stripe surface cells (ON and OFF) with boundary-gated diffusion, habituating gate Psi, p. 41 to 42.
- Surface-to-boundary feedback through oriented filters, p. 42 to 43.
- V4 binocular surface cells with time-averaged ON minus OFF readout, p. 43.

## Equations

Every numbered equation on pp. 34 to 43. Transcription is from the 200 dpi images. A line is given as printed; "[ ]" marks a reading I could not settle from the image.

| Label | Defines | Equation | Variables | PDF page |
|---|---|---|---|---|
| (1) | Conductance-based membrane potential | tau dv/dt = (E_leak - v) g_leak + (E_excit - v) g_excit(t) + (E_inhib - v) g_inhib(t) | v membrane potential; tau capacitance constant; E reversal potentials; g leak, excit, inhib conductances | 34 |
| (2) | Reset rule | v = E_leak when v >= v_fire | v_fire firing threshold | 34 |
| (3) | Reset-zero form | tau dx/dt = -A x + g_excit (B - x) - g_inhib (C + x); x = 0 when x >= x_fire; x = v - E_leak, A = g_leak, B = E_excit - E_leak, C = E_leak - E_inhib, x_fire = v_fire - E_leak | x shifted potential | 34 |
| (4) | Additive simplification | tau dx/dt = -A x + g_excit - g_inhib; x = 0 when x >= x_fire | as (3) | 34 |
| (5) | Binary spike | delta(t) = 1/Dt for t_f <= t < t_f + Dt; 0 otherwise | t_f firing time; Dt time step (0.001 in simulation) | 34 |
| (6) | Exponential-decay spike | e(t) = alpha exp(-alpha (t - t_f)) | alpha decay rate (500 unless noted); t_f last firing time | 34 |
| (7) | LGN ON cell | tau dx^(L/R,+)_ij/dt = -x^(L/R,+)_ij + (1 - x^(L/R,+)_ij) I^(L/R)_ij - (1 + x^(L/R,+)_ij) sum_pq G_pqij I^(L/R)_pq | I luminance; G 5 by 5 off-surround kernel | 36 |
| (8) | LGN OFF cell | tau dx^(L/R,-)_ij/dt = -x^(L/R,-)_ij + (1 - x^(L/R,-)_ij) sum_pq G_pqij I^(L/R)_pq - (1 + x^(L/R,-)_ij) I^(L/R)_ij | as (7) | 36 |
| (9) | Gaussian off-surround kernel | G_pqij = N exp(-((p-i)^2 + (q-j)^2)/2) | N normalising constant (sum to 1) | 36 |
| (10) | V1 layer 4 polarity + cell | dr^(L/R,+)_ijk/dt = -alpha r^(L/R,+)_ijk + (1 - r^(L/R,+)_ijk) sum mu (G+_pqijk xhat^(L/R,+)_ij + G-_pqijk xhat^(L/R,-)_ij) - (1 + r^(L/R,+)_ijk) sum mu (G+_pqijk xhat^(L/R,-)_ij + G-_pqijk xhat^(L/R,+)_ij) | r membrane potential; xhat LGN spikes; k orientation; alpha 0.001; mu 0.1 | 36 |
| (11) | V1 layer 4 polarity - cell | dr^(L/R,-)_ijk/dt = -alpha r^(L/R,-)_ijk + (1 - r^(L/R,-)_ijk) sum mu (G+_pqijk xhat^(L/R,-)_ij + G-_pqijk xhat^(L/R,+)_ij) - (1 + r^(L/R,-)_ijk) sum mu (G+_pqijk xhat^(L/R,+)_ij + G-_pqijk xhat^(L/R,-)_ij) | as (10) with polarity swapped | 36 |
| (12) | Oriented kernel, + polarity | G+_ppqijk = N+ exp(-1/2 [ ((p-i) cos th + (q-j) sin th + s)^2 / sigma_s^2 + ((p-i) sin th - (q-j) cos th)^2 / sigma_l^2 ]) | th = k pi / 2; sigma_s 0.5; sigma_l 1; s = sigma_s / 2 | 36 |
| (13) | Oriented kernel, - polarity | G-_ppqijk = N- exp(-1/2 [ ((p-i) cos th + (q-j) sin th - s)^2 / sigma_s^2 + ((p-i) sin th - (q-j) cos th)^2 / sigma_l^2 ]) | as (12) with s negated | 36 |
| (14) | V1 layer 4 cell, + | ds^(L/R,+)_ijk/dt = -alpha s^(L/R,+)_ijk + (1 - s^(L/R,+)_ijk) eta rhat^(L/R,+)_ijk - (1 + s^(L/R,+)_ijk) eta sum_pqijk W_pqijk (rhat^(L/R,+)_pqk + rhat^(L/R,-)_pqk) | s membrane potential; eta 0.19; alpha 0.001 | 37 |
| (15) | V1 layer 4 cell, - | ds^(L/R,-)_ijk/dt = -alpha s^(L/R,-)_ijk + (1 - s^(L/R,-)_ijk) eta rhat^(L/R,-)_ijk - (1 + s^(L/R,-)_ijk) eta sum_pqijk W_pqijk (rhat^(L/R,+)_pqk + rhat^(L/R,-)_pqk) | as (14) | 37 |
| (16) | Lateral kernel, horizontal k | W_pqijk = [[0, 0.5, 0], [0, 0, 0], [0, 0.5, 0]] (3 by 3) | vertical from rotation | 37 |
| (17) | Layer 3B binocular simple cell | d/dt b^(+/-)_ijkd(t) = mu1 (shat^(L,+/-)_((i+s)jk)(t) + shat^(R,+/-)_((i-s)jk)(t)) - alpha (qhat^(L,+/-)_ijkd(t) + qhat^(R,+/-)_ijkd(t)) | mu1 0.3; alpha 0.49; d disparity; s shift (Table 1) | 37 |
| (18) | Layer 3B interneuron, left | d/dt q^(L,+/-)_ijkd(t) = mu2 shat^(L,+/-)_((i+s)jk)(t) - beta qhat^(L,-/+)_ijkd(t - eps) | mu2 0.3; beta 0.3; eps = Dt | 38 |
| (19) | Layer 3B interneuron, right | d/dt q^(R,+/-)_ijkd(t) = mu2 shat^(R,+/-)_((i-s)jk)(t) - beta qhat^(R,-/+)_ijkd(t - eps) | as (18) | 38 |
| (20) | V1 complex cell, binocular | d/dt c^B_ijkd = -alpha c^B_ijkd + (1 - c^B_ijkd)(bhat^+_ijkd + bhat^-_ijkd) | alpha 0.001 | 38 |
| (21) | V1 complex cell, monocular | d/dt c^(L/R)_ijk = -alpha c^(L/R)_ijk + (1 - c^(L/R)_ijk)(shat^(L/R,+)_ijk + shat^(L/R,-)_ijk) | alpha 0.001 | 38 |
| (22) | V2 layer 4 cell | d/dt v_ijkd = -alpha v_ijkd + (1 - v_ijkd)(gamma_b chat^B_ijkd + gamma_m (chat^L_((i+s)jk) + chat^R_((i-s)jk))) (1 + mu fhat_ijkd) | alpha 0.001; gamma_b 2; gamma_m 0.04; mu 5; fhat surface feedback | 38 |
| (23) | V2 layer 2/3 bipole cell | d/dt g_ijkd = -alpha g_ijkd + (1 - g_ijkd)(beta1 vhat_ijkd + beta2 (Hhat^1_ijkd + Hhat^2_ijkd)) - (1 + g_ijkd)(gamma1 (Qhat^1_ijkd + Qhat^2_ijkd) + gamma2 Rhat_ijkd + gamma3 Phat_ijkd) | alpha 0.001; beta1 0.3; beta2 0.21; gamma1 = beta2/2; gamma2 0.3; gamma3 0.1 | 39 |
| (24) | Collinear long-range input, branch m | Hhat^m_ijkd = sum_pq W^m_pqijk ghat_pqkd, m = 1, 2 | W^m from (25), (26) | 39 |
| (25) | Long-range kernel 1 | W^1_pqij1 = N^1 [ sign(i - p) exp(-((i-p)^2/sigma_p^2 + (j-q)^2/sigma_q^2)) ]+ | sigma_p 20; sigma_q 0.3; [ ]+ rectified | 39 |
| (26) | Long-range kernel 2 | W^2_pqij1 = N^2 [ sign(p - i) exp(-((i-p)^2/sigma_p^2 + (j-q)^2/sigma_q^2)) ]+ | as (25) | 39 |
| (27) | Di-synaptic inhibition 1 | d/dt Q^1_ijkd = beta_q Hhat^1_ijkd - gamma_q Qhat^2_ijkd | beta_q 0.21; gamma_q 0.21 | 40 |
| (28) | Di-synaptic inhibition 2 | d/dt Q^2_ijkd = beta_q Hhat^2_ijkd - gamma_q Qhat^1_ijkd | as (27) | 40 |
| (29) | Refractory term | d/dt R_ijkd = -alpha_R R_ijkd + beta_R ghat_ijkd | alpha_R 50; beta_R 0.11 | 40 |
| (30) | Line-of-sight disparity inhibition | Phat_ijkd = sum_{d' != d} M_dd' (ghat_((i+s'-s)jkd') + ghat_((i+s-s')jkd')) | M from Table 2; s, s' from Table 1 | 40 |
| (31) | ON surface cell | eps d/dt F^(L/R,+)_ijd = -alpha F^(L/R,+)_ijd + eta sum_{(p,q) in N_ij} (Fhat^(L/R,+)_pqd - Fhat^(L/R,+)_ijd) Psi_pqijd + mu xhat^(L/R,+)_ijd | eps << 1; alpha 2000; eta 0.5; mu 0.25 | 41 |
| (32) | OFF surface cell | eps d/dt F^(L/R,-)_ijd = -alpha F^(L/R,-)_ijd + eta sum_{(p,q) in N_ij} (Fhat^(L/R,-)_pqd - Fhat^(L/R,-)_ijd) Psi_pqijd + mu xhat^(L/R,-)_ijd | as (31) | 41 |
| (33) | Nearest-neighbour set | N_ij = {(i, j-1), (i-1, j), (i+1, j), (i, j+1)} | | 41 |
| (34) | LGN input to left surface | xhat^(L,+/-)_ijd = xhat^(L,+/-)_((i+s)j) | s shift (Table 1) | 41 |
| (35) | LGN input to right surface | xhat^(R,+/-)_ijd = xhat^(R,+/-)_((i-s)j) | as (34) | 41 |
| (36) | Boundary-gating habituation | d/dt Psi_pqijd = rho (1 - Psi_pqijd) - beta Ghat_pqijd Psi_pqijd | rho 1; beta 1000 | 42 |
| (37) | Summed nearby boundary spikes | Ghat_pqijd piecewise: g(i-0.5)(j-0.5)d + g(i-0.5)(j+0.5)d if p = i-1, q = j; g(i+0.5)(j-0.5)d + g(i+0.5)(j+0.5)d if p = i+1, q = j; g(i-0.5)(j-0.5)d + g(i+0.5)(j-0.5)d if p = i, q = j-1; g(i-0.5)(j+0.5)d + g(i+0.5)(j+0.5)d if p = i, q = j+1 | | 42 |
| (38) | Boundary sum over orientation | ghat_ijd = sum_k ghat_ijkd | | 42 |
| (39) | Surface contour filter, + | df^(L/R,+)_ijkd/dt = -alpha f^(L/R,+)_ijkd + (1 - f^(L/R,+)_ijkd) sum mu (G+_pqij Fhat^(L/R,+)_ijd + G-_pqij Fhat^(L/R,-)_ijd) - (1 + f^(L/R,+)_ijk) sum mu (G+_pqij Fhat^(L/R,-)_ijd + G-_pqij Fhat^(L/R,+)_ijd) | alpha 0.001; mu 0.1; kernels from (12), (13) | 42 |
| (40) | Surface contour filter, - | df^(L/R,-)_ijkd/dt = -alpha f^(L/R,-)_ijkd + (1 - f^(L/R,-)_ijkd) sum mu (G+_pqij Fhat^(L/R,-)_ijd + G-_pqij Fhat^(L/R,+)_ijd) - (1 + f^(L/R,-)_ijkd) sum mu (G+_pqij Fhat^(L/R,+)_ijd + G-_pqij Fhat^(L/R,-)_ijd) | as (39) | 42 |
| (41) | Summed surface feedback | fhat_ijkd = fhat^(L,+)_ijkd + fhat^(L,-)_ijkd + fhat^(R,+)_ijkd + fhat^(R,-)_ijkd | | 43 |
| (42) | Slow exponential spike | e(t) = exp(-alpha (t - t_f)) | alpha 10; maximum value 1 | 43 |
| (43) | Binocular V4 input | zhat^(+/-)_ijd = xhat^(L,+/-)_ijd + xhat^(R,+/-)_ijd | | 43 |
| (44) | V4 ON/OFF cell | eps d/dt w^(+/-)_ijd = -alpha w^(+/-)_ijd + eta sum_{(p,q) in N_ij} (what^(+/-)_pqd - what^(+/-)_ijd) Psi_pqijd + mu zhat^(+/-)_ijd | as (31) and (32) | 43 |
| (45) | 3D percept | w_ijd = integral from t0 to T of (what^+_ijd(t) - what^-_ijd(t)) dt | t0 = 500; T = 2000 | 43 |

Forty-five numbered equations. Equation (16) is a displayed matrix with its own number and is counted in the table.

## Parameters

Each constant given a value on these pages. "Derived" means the value follows from a printed relation and is not printed as a number. Table 2 is listed once.

| # | Symbol | Value | Units | Page | Used in |
|---|---|---|---|---|---|
| 1 | Dt | 0.001 | time | 34 | eq 5; eps = Dt in eq 18, 19 |
| 2 | alpha (spike) | 500 | 1/time | 34 | eq 6; V1 complex output in eq 22 (p. 39) |
| 3 | firing threshold (binary spike) | 0.2 | state | 34 | default spike threshold |
| 4 | tau | 0.1 | time | 36 | eq 7, 8 |
| 5 | x_fire (LGN) | 0.02 | state | 36 | fine spike detection, LGN |
| 6 | alpha (V1 layer 4) | 0.001 | 1/time | 36 | eq 10, 11 |
| 7 | mu (V1 layer 4) | 0.1 | | 36 | eq 10, 11 |
| 8 | sigma_s | 0.5 | | 37 | eq 12, 13 |
| 9 | sigma_l | 1 | | 37 | eq 12, 13 |
| 10 | s (positional shift, kernel) | sigma_s / 2 = 0.25 (derived) | | 37 | eq 12, 13 |
| 11 | alpha (layer 4 network) | 0.001 | 1/time | 37 | eq 14, 15 |
| 12 | eta (layer 4 network) | 0.19 | | 37 | eq 14, 15 |
| 13 | W weights, horizontal kernel | 0.5 (two entries) | | 37 | eq 16 |
| 14 | mu1 | 0.3 | | 37 | eq 17 |
| 15 | alpha (layer 3B) | 0.49 | 1/time | 37 | eq 17 |
| 16 | mu2 | 0.3 | | 38 | eq 18, 19 |
| 17 | beta (layer 3B interneurons) | 0.3 | | 38 | eq 18, 19 |
| 18 | alpha (layer 2/3 complex) | 0.001 | 1/time | 38 | eq 20, 21 |
| 19 | gamma_b | 2 | | 38 | eq 22 |
| 20 | gamma_m | 0.04 | | 38 | eq 22 |
| 21 | alpha (V2 layer 4) | 0.001 | 1/time | 38 | eq 22 |
| 22 | mu (surface feedback strength) | 5 | | 38 to 39 | eq 22 |
| 23 | beta1 | 0.3 | | 39 | eq 23 |
| 24 | beta2 | 0.21 | | 39 | eq 23 |
| 25 | gamma1 | beta2 / 2 = 0.105 (derived) | | 39 | eq 23 |
| 26 | gamma2 | 0.3 | | 39 | eq 23 |
| 27 | gamma3 | 0.1 | | 39 | eq 23 |
| 28 | alpha (V2 layer 2/3 bipole) | 0.001 | 1/time | 39 | eq 23 |
| 29 | sigma_p (long-range kernel) | 20 | | 40 | eq 25, 26 |
| 30 | sigma_q (long-range kernel) | 0.3 | | 40 | eq 25, 26 |
| 31 | firing threshold, Q cells | 0.1 | state | 40 | Q cells fire before bipole cells |
| 32 | beta_q | 0.21 | | 40 | eq 27, 28 |
| 33 | gamma_q | 0.21 | | 40 | eq 27, 28 |
| 34 | alpha_R | 50 | 1/time | 40 | eq 29 |
| 35 | beta_R | 0.11 | | 40 | eq 29 |
| 36 | M_dd' (line-of-sight inhibition) | Table 2, 20 off-diagonal values | | 40 | eq 30 |
| 37 | alpha (surface filling-in) | 2000 | 1/time | 41 | eq 31, 32, 44 |
| 38 | eta (diffusion) | 0.5 | | 41 | eq 31, 32, 44 |
| 39 | mu (bottom-up input) | 0.25 | | 41 | eq 31, 32, 44 |
| 40 | filling-in iterations per grouping iteration | 60 | count | 41 | simulation protocol |
| 41 | rho | 1 | 1/time | 42 | eq 36 |
| 42 | beta (gate inactivation) | 1000 | 1/time | 42 | eq 36 |
| 43 | mu (surface contour filter) | 0.1 | | 42 | eq 39, 40 |
| 44 | alpha (surface contour filter) | 0.001 | 1/time | 42 | eq 39, 40 |
| 45 | firing rate for fine spike detection | 0.1 | state | 42 | eq 39, 40 |
| 46 | alpha (slow spike) | 10 | 1/time | 43 | eq 42 |
| 47 | t0 | 500 | iteration | 43 | eq 45 |
| 48 | T | 2000 | iteration | 43 | eq 45; 2000 iterations per experiment |

The text on p. 36 also gives N (normalising constants for G and W kernels) with no value. The N symbols are not counted.

## Figures and tables

- Figure 24 (p. 33): simulation, a variation of Figure 23 (the preceding figure is not in this segment). Schematic of layer activity: input left (a black bar on grey) and input right (a white bar); panels for LGN, V1 monocular, V1 layer 3B, V2 layer 4, V2 layer 2/3 and V4 surfaces. The V4 panels are empty. In the V2 layer 2/3 and layer 3B rows, thin vertical boundary lines appear in the second and fourth panels; the middle panel of layer 2/3 shows short horizontal marks and the middle panel of layer 3B is empty. Simulation.
- Figure 25 (p. 33): simulation of the polarity-reversed da Vinci stereopsis stimulus studied by Nakayama and Shimojo (1990), as printed. Input left and right show a white bar, and a black bar on the right image. The V4 panels show grey surface patches, with a light thick bar in the near column and a dark thin bar in the far column. V2 layer 4 and layer 3B show boundary contours at the outer edges. Simulation.
- Figure 26 (p. 35): a) a spiking train; b) its exponential-decay representation with alpha = 500, eq 6. The caption gives no data source.
- Table 1 (p. 37): allelotropic shift s by disparity (-8, -4, 0, +4, +8). Schematic table of model parameters.
- Table 2 (p. 40): line-of-sight inhibition coefficients M_dd' over five disparity classes (V. near, near, zero, far, V. far). Parameter table.

Simulations are Figure 24 and Figure 25 (p. 33) and the Figure 26 illustration. The protocol is: time step Dt = 0.001 (p. 34); 2000 iterations per experiment with spikes counted from the 500th (p. 43, eq 45); 60 filling-in iterations per grouping iteration (p. 41). The text does not give the stimulus geometry or a numerical result; the figure panels are the only reported output. The percept w is the time-averaged ON minus OFF rate (eq 45).

## Claims, predictions, limits

Stated by the authors in these pages:

- Binocular simple cells with the matching equations 17 to 19 can give matching properties with analog behaviour (cited to Cao and Grossberg 2011, including the Smallman and McKee 1995 ratio constraint). This is cited, not shown here.
- The disparity filter (P, Table 2) favours the fixation plane and handles correspondence as part of grouping inhibition (p. 39 to 41).
- The authors say a steady-state inverse of boundaries (as in Grossberg and Todorovic 1988) cannot define the gating with discrete spikes, so they define the gate as a habituating process (p. 41 to 42).
- Exponential-decay spikes are used so that outputs are graded, "analog boundary strengths" (p. 39).
- The text does not state a quantitative fit to any psychophysical result on these pages; Figure 25 is described as a simulation of the Nakayama and Shimojo (1990) stimulus, and the text does not say the model reproduces their data.
- The firing-rate choice (0.1) and the thresholds are described as chosen for fine spike detection; no sensitivity analysis is given here.

Limits the text gives: "Except otherwise noticed" (binary spikes, p. 34; alpha = 500, p. 34); "in some cases" the additive equation (4) was used, with no cases named.

## Relations

Works the text says it builds on, extends or contrasts with, as printed:

- Cao and Grossberg (2005), laminar model of stereopsis and da Vinci stereopsis (p. 41); Cao and Grossberg (2011), laminar computation of stereo disparity by spiking neurons, submitted (p. 38, 43).
- Grossberg and Howe (2003); Fang and Grossberg (2009); Grossberg and Todorovic (1988); Cohen and Grossberg (1984); Grossberg and Kelly (1999); Grossberg and Howe (2003) for rate-based filling-in (p. 41).
- Grossberg and Mingolla (1985a, 1985b); Grossberg (1999a); Grossberg and Raizada (2000) for bipole grouping (p. 39).
- Smallman and McKee (1995), ratio constraint (p. 38).
- Nakayama and Shimojo (1990), da Vinci stereopsis (p. 33).
- Abbott et al. (1997); Francis et al. (1994); Grossberg (1968, 1969, 1980) for habituation (p. 42).

## Forward and backward references

- Eq 6 (spike) is defined on p. 34. It is used on p. 39 (V1 complex output with alpha = 500) and in eq 22.
- Table 1 (shift s) is defined on p. 37. It is used in eq 17, 30, 34 and 35 (p. 37 to 41).
- Eq 12 and 13 kernels (p. 36) are reused in eq 39 and 40 (p. 42).
- Eq 22 uses the surface feedback fhat, defined at eq 41 (p. 43). The p. 38 text says "to be defined later"; that is on p. 42 to 43.
- Eq 38 (summed boundary, p. 42) is used in eq 37. Eq 24 (p. 39) uses the oriented term ghat_pqkd, which eq 38 does not define.
- Eq 31 and 32 (filling-in) are reused in eq 44 (p. 43).
- The text on p. 40 cites "equations (27) and (38)" for a similarity to the recurrent inhibitory interneurons of eqs 18 and 19. Eq 38 is a sum over orientation on p. 42 and is not an inhibitory interneuron equation. The reference looks mis-numbered, probably for eqs 27 and 28. This is a printed inconsistency; I have not verified it against full_text.
- The text on p. 37 cites "Figure 3" for the allelotropic shift. Figure 3 is outside this segment; its location is in full_text, which I did not search.
- Symbols defined elsewhere (not in these pages): the binocular inputs and the figure 23 stimulus are earlier in the document. The text refers to them, and I have not checked the earlier pages.

What later parts depend on from here: nothing after p. 43 depends on these equations except the references (pp. 43 to 47).

## Page log

- page_view: p. 33 — Figures 24 and 25 (layer-activity simulations), page number 33.
- page_view: p. 34 — section 4 Model Equations; eq 1 to 6; Integrate-and-fire neurons; figure text; threshold 0.2.
- page_view: p. 35 — Figure 26 (spike train and exponential representation); LGN heading begins.
- page_view: p. 36 — LGN eq 7 to 9; V1 monocular simple cells eq 10 to 13.
- page_view: p. 37 — eq 14 to 16 (layer 4 network, W kernel); layer 3B eq 17; Table 1.
- page_view: p. 38 — layer 3B interneurons eq 18, 19; V1 complex cells eq 20, 21; V2 layer 4 eq 22.
- page_view: p. 39 — V2 layer 2/3 bipole eq 23; long-range kernels eq 24 to 26.
- page_view: p. 40 — eq 27 to 29 (inhibitory and refractory); Table 2; eq 30.
- page_view: p. 41 — V2 monocular surface filling-in; eq 31 to 35.
- page_view: p. 42 — gating eq 36; eq 37 to 38; surface-to-boundary eq 39, 40.
- page_view: p. 43 — eq 41, 42; V4 surface eq 43 to 45; start of References.
- page_view: p. 44 — references (Cao, Y., Grossberg, S., and Markowitz to Grossberg and Hong 2006), bibliography.
- page_view: p. 45 — references (Grossberg and Howe 2003 to Kapadia et al. 1995), bibliography.
- page_view: p. 46 — references (Kelly and Grossberg 2000 to Tausch 1953), bibliography.
- page_view: p. 47 — references (von der Heydt, Wilde, Yazdanbakhsh and Watanabe 2004), bibliography.

Bibliography pages: 43 (partly, from Abbott et al. 1997), 44, 45, 46, 47.

## Segment check

Counted: 45 numbered equations on pp. 34 to 43, all with rows (eqs 1 to 45). Pages 34, 37, 38 and 39 were checked against the 200 dpi page images. Pages 36 and 40 to 43 were counted from the text layer, and their equation numbers match the rows. Two parameter tables (Table 1, p. 37; Table 2, p. 40) and three figures (24, 25, 26; pp. 33 and 35) are present. No equation, table or figure row was missing, so nothing was added.

Checked against the page images, 25 items: eqs 1 to 6 (p. 34), eqs 14 to 16 (p. 37), eqs 17 to 19 (pp. 37 to 38), eqs 20 to 22 (p. 38), eqs 23 to 24 (p. 39), eq 25 and 26 kernel form (p. 39). Parameters: Dt 0.001, alpha 500, threshold 0.2, eta 0.19, alpha 0.001 (eqs 14, 15), W 0.5 entries, alpha 0.49 and mu1 0.3 (eq 17), mu2 0.3 and beta 0.3 (eqs 18, 19), gamma_b 2 and gamma_m 0.04, mu 5, beta1 0.3, beta2 0.21, gamma1 = beta2/2, gamma2 0.3, gamma3 0.1, Table 1 shifts. Figures: 24 (input left black bar, input right white bar, V4 panels empty), 25 (input right has a white and a black bar, V4 grey patches), 26 (alpha 500 decay). All matched the note. No corrections.

Page log: lines for pp. 33 to 47 are all present. Nothing added.

Open: the printed "(27) and (38)" cross-reference on p. 40 remains as noted above. Eqs 7 to 13 and 27 to 45 were not checked against the images in this pass beyond the text layer.
