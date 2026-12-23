# Segment 6 of 6, PDF pp. 86 to 102 (printed pp. 85 to 101): bibliography and Appendix A.1 to A.9

## Scope

PDF pages 86 to 95 (printed 85 to 94) are the reference list, alphabetical from Grossberg & Myers (2000) to Zhang & Simon (1985). Page 95 ends the list. PDF pages 96 to 102 (printed 95 to 101) are the APPENDIX, which gives the equations of the model: cell membrane dynamics (A.1), simulation conventions (A.2), cognitive working memory (A.3), list chunks and masking field (A.4), bottom-up and top-down learning (A.5), motor working memory (A.6), VITE trajectory generator (A.7), motor volition (A.8), and variable-rate rehearsal (A.9). The appendix states the differential equations and parameters used by the simulations reported in the main text. The page numbering printed on the page is one less than the PDF page number.

Headings as printed: "References" (PDF 86 to 95, no subsection heading); "APPENDIX" (PDF 96); "A.1 Cell Membrane Equations" (96); "A.2 Simulation Conventions" (96); "A.3 Cognitive Working Memory Storage of Activity Gradients" (97); "A.4 List Chunks and Masking Field Networks" (97); "A.5 Bottom-up and Top-Down Cognitive Learning" (98); "A.6 Motor Working Memory" (99); "A.7 VITE Trajectory Generator" (100); "A.8 Motor Volition" (100); "A.9 Variable-Rate Rehearsal" (102).

The appendix is the mathematical specification of LIST PARSE as used in the simulations. It says how each cell type obeys a shunting or leaky-integrator equation, how the simulations were driven (input pulses, timing, noise, rehearsal), and how the learning laws change the adaptive weights. Nothing here reports new data.

## Content by section

Bibliography (PDF 86 to 95). Alphabetical list of works cited in the paper, with Grossberg and colleagues first among the cited authors. Cited works that bear on the model are: Grossberg & Stone (1986a,b) on attention switching and word recall; Grossberg & Myers (2000) on the resonant dynamics of speech perception, which the masking field cites (A.4); Raizada & Grossberg (2001, 2003) on laminar V1/V2 circuits; Grossberg & Williamson (2001) and Grossberg & Seitz (2003) on laminar development; Carpenter & Grossberg (1987), not in these pages; Gaudiano & Grossberg (1991) for TPV learning (cited in A.7 at PDF 101, printed 100, and not in the list on these pages). Serial order and recall work is listed in bulk: Henson (1998b), Page & Norris (1998), Lewandowsky & Murdock (1989), Tan & Ward (2000), Howard & Kahana (2002), Hartley & Houghton (1996), Houghton & Hartley (1996), Lashley (1951), Ward (2002). Motor and prefrontal neurophysiology: Shima & Tanji (1998, 2000), Shima et al. (2007), Isoda & Tanji (2004), Miller, Erickson & Desimone (1996), Petrides (1991, 1995, 2000c), Ninokura et al. (2003, 2004), Rao, Rainer & Miller (1997). The list has a few entries without a year in the text layer or with a printed error (for example Grossberg, G. & Williamson, J. R., where the first initial is G. rather than S.; Ninokura, Mushiaske, misprint for Mushiake). These are reproduced as printed, not corrected. Bibliography pages 86 to 95 contain no equation, figure or parameter.

APPENDIX A.1 Cell Membrane Equations (PDF 96). Each model cell is a single voltage compartment with membrane potential V(t). The equation is a shunting membrane equation with an excitatory conductance, an inhibitory conductance, and a constant leakage conductance (eq. 1). Reversal potentials are E_excit = 1, E_inhib = -1, E_leak = 0 unless stated otherwise. The equations are integrated with fourth-order Runge-Kutta in C++. The authors cite Hodgkin & Huxley (1952) and Grossberg (1973) for the form.

A.2 Simulation Conventions (PDF 96 to 97). Table 3 summarises the procedures (Table 3 is in Section 5.7 of the main text, not on these pages; the table is at the main text line where "Table 3. Simulation procedures for serial and free recall tasks" appears). Inputs I_n are pulses of magnitude .1 lasting one time unit. One time unit is 100 ms. Items are presented every five units (500 ms IOI) in serial recall and every 12.5 units (1.25 s IOI) in free recall. The recall cue in ISR and IFR occurs one IOI after the last item onset. In delayed serial recall the retention intervals are converted at the same scale (Figure 8c). Gaussian noise with SD .015 is added to all cognitive working memory activities Y_i at five units after the recall cue, for the cognitive error simulations (Figures 6, 7, 8a, 9). No noise is applied in motor working memory. The output signals f5(Y_i) pass a threshold of .165. Free recall rehearsal: a re-analysis of Tan & Ward (2000, Figure 9b) showed that rehearsal probability falls with list position, so the model draws rehearsal at half-way points (6.25 units after each item onset) with a load-dependent chance. When a rehearsal occurs, the rehearsed item is chosen by adding uniform random activation (0 to .2) to each item in a parallel selection stage until one exceeds threshold .5. Rehearsal re-presents the chosen item as an input of .1 for one unit. In delayed free recall (Figure 9g, dotted curve) no rehearsal is allowed in a 12.5 s post-list distracter period. In continuous-distracter free recall (dash-dot curve, Figure 9g) rehearsal is not allowed at all.

A.3 Cognitive Working Memory Storage of Activity Gradients (PDF 97). A recurrent on-center off-surround shunting network with layer 4 (X_i) and layer 6 (Y_i) cells stores an activity gradient. Layer 4 receives bottom-up item inputs I_i and positive layer 6 output [Y_i]+ (eq. 2). Layer 6 receives I_i, top-down layer 4 feedback [X_i]+, and top-down feedback f1(C_j) from layer 2/3 weighted by adaptive weights M_ji (eq. 3). In the simulations the layer 2/3 term is dropped, because the sequences are novel (PDF 98 text). Parameter F is the volitional gain control V_c (Figures 2 and 11a). For human cognitive data e = .05, F = 1.25, b = .7; for monkey data e = .2, F = 15, b = 2.3. In the continuous-distracter simulation F is set to 2 during each 1.15 s distracter period.

A.4 List Chunks and Masking Field Networks (PDF 97 to 98). Sequences held in cognitive working memory are grouped into list chunk cells C_j in layer 2/3 by a masking field, which is a self-similar, multiple-scale recurrent on-center off-surround network (Cohen & Grossberg 1987; Grossberg 1978a; Grossberg & Myers 2000). Eq. (5) gives the list-chunk equation: decay, a normalised excitatory term from layer 4 through learned bottom-up weights W_ij and a self-excitatory term through f1(C_j), and an inhibitory term from other chunks weighted by shared-item counts K ^ J. The denominator normalises total inhibition to 1. Each possible sequence of items is one list chunk (the text says "for simplicity"). The equation as printed has a "-2[1 + C_j]" factor multiplying the normalised inhibition; the text explains only the normalisation.

A.5 Bottom-up and Top-Down Cognitive Learning (PDF 98 to 99). Layer 6-to-2/3 filter: self-normalising instar law for W_ij, gated by f2(C_j) (eq. 6). The weights start at .001 and all simulations use a1 = 1, d1 = 1, h1 = 2. Figure 12 uses a special connection pattern in which each C_j gets a different-sized subset of the items. Layer 2/3-to-6 expectations: outstar law for M_ji, gated by f2(C_j), starting at .001, a2 = 1 (eq. 8). Layer 5 interneurons are described as part of the feedback pathway (Figures 2, 11), known from visuo-cortical work (Briggs & Callaway 2001; Callaway & Wiser 1996), and left out of the Figure 12 simulation because they act as a relay from 2/3 to 6.

A.6 Motor Working Memory (PDF 99 to 100). Two-layer network: motor plan field F_i (eq. 9) stores motor plans as an activation gradient, and plan selection field S_i selects the most active plan and sends it to the trajectory generator. The motor plan field has self-excitation f3(F_i) boosted by GO G, attentional boost E_i from eye-movement signals, and bottom-up f5(Y_i) from cognitive working memory gated off by (1 - f4(G)). Inhibition of return is 100[S_i - .5]+ (eq. 9). Off-surround terms use f3(Q_k) and E_k and f5(Y_k). The signal functions are f3 (eq. 10), f4 (eq. 11) and f5 (eq. 12). The method is a self-normalising competitive-queuing architecture (Grossberg 1978a; Hartley & Houghton 1996). Eq. (13) is the time-averaged inhibitory interneuron Q_i, with d/dt Q_i = F_i - Q_i. The plan selection field (eq. 14) is winner-take-all, with excitation [R]+ F_i + [S_i - .5]+ and off-surround -20 S_i sum [S_k - .5]+. The winning cell feeds the trajectory generator and self-inhibits its bottom-up input F_i.

A.7 VITE Trajectory Generator (PDF 100 to 101). Target position T_i (eq. 15) is driven by 100[S_i - .5]+ and decays at rate .5. Position difference D_i (eq. 16) is -D_i + [T_i]+ - P_i. Present position P_i (eq. 17) integrates [D_i]+ G. Outflow velocity is [D_i]+ G. The model is the Vector-Integration-To-Endpoint (VITE) model of Bullock & Grossberg (1988a, 1991) and Cisek et al. (1998). Gaudiano & Grossberg (1991) is cited for learning of the TPV.

A.8 Motor Volition (PDF 101). Volitional signal V_m is 0 during presentation and 1 during recall (the recall cue). GO signal G obeys dG/dt = -G + V_m (eq. 18). G modulates trajectory speed through P, closes the cognitive-to-motor read-out gate during rehearsal (eq. 9), and modulates the rate of plan selection.

A.9 Variable-Rate Rehearsal (PDF 102). Fast and slow rate estimators A and B are leaky integrators driven by G times the sum of [D_i]+ (eqs. 19, 20) with rates phi = 3 (fast) and theta = 1 (slow). B minus A approximates the phase of a bell-shaped velocity profile. Rehearsal signal R (eq. 21) is -R + V_m + 10(B - A). B - A is inhibitory early in a movement and excitatory near the end, so R opens the rehearsal gate in eq. (14) before the movement ends (anticipatory selection). Items were selected at about 500 ms each, matching the ISR presentation rate.

## Architecture and mechanisms

Cell types and mechanisms introduced or used on these pages (page = PDF):
- Shunting membrane cell, with excitatory, inhibitory and leak conductances (96, A.1).
- Layer 4 cell X_i, shunting on-center off-surround with volitional gain F (97, A.3).
- Layer 6 cell Y_i, passive decay with bottom-up input, top-down layer 4 feedback and weighted feedback from list chunks (97, A.3).
- Signal functions f1 (cubic sigmoid, layer 6 output of list chunks), f2 (cubic sigmoid, learning gate), f3, f4, f5 (threshold-linear output) (97 to 100).
- Layer 2/3 list-chunk cell C_j in a masking field with shared-input normalisation (98, A.4).
- Bottom-up instar filter W_ij from layer 4 to layer 2/3, and top-down outstar expectations M_ji from layer 2/3 to layer 6 (98 to 99, A.5). The loop: stored pattern activates C_j through W, C_j returns expectations through M.
- Layer 5 interneurons (feedback relay; not simulated) (99, A.5).
- Motor plan field F_i, competitive-queuing with GO gating and inhibition of return (99 to 100, A.6).
- Interneurons Q_i time-averaging F (100, A.6).
- Plan selection field S_i, winner-take-all, self-inhibiting after selection (100, A.6).
- Target position T, position difference D, present position P (VITE trajectory generator) (101, A.7).
- Volitional signal V_m, GO signal G (101, A.8).
- Fast and slow rate estimators A and B, rehearsal signal R (102, A.9).
- Attentional boost pulses E_k, two time steps before selection in the monkey copying task (100, A.6).
- Rehearsal re-presentation of a chosen item in free recall, chosen by a parallel selection stage (97 and 96, A.2).

## Equations

Labels as printed. Transcriptions read from the 200 dpi page images. "Variables" lists symbols the equation uses that are not already defined by an earlier row.

| Label | What it defines | Equation from image | Variables | PDF page |
|---|---|---|---|---|
| (1) | Membrane potential V(t) of a model cell | C_m d/dt V(t) = -(V(t) - E_leak) gamma_leak - (V(t) - E_inhib) gamma_inhib(t) - (V(t) - E_excit) gamma_excit(t) | V membrane potential; C_m capacitance; gamma conductances; E reversal potentials | 96 |
| (2) | Layer 4 cell X_i | dX_i/dt = -.1 X_i + (1 - X_i)(I_i + e[Y_i]+) - F X_i sum_{k != i}(I_k + e[Y_k]+) | I_i item input; Y_i layer 6 output; e, F parameters | 97 |
| (3) | Layer 6 cell Y_i | dY_i/dt = -.1 Y_i + (1 - Y_i)(I_i + b[X_i]+ + sum_j f1(C_j) M_ji) | C_j list chunk; M_ji top-down weight; b parameter | 97 |
| (4) | Sigmoid f1 | f1(C_j) = C_j^3 / ((.000001)^3 + C_j^3) | C_j | 97 |
| (5) | List chunk C_j in masking field | dC_j/dt = -.1 C_j + (1 - C_j)[ (20/(10 + J)) sum_i [X_i]+ W_ij + .001 (J) f1(C_j) ] - 2[1 + C_j] (sum_k f1(C_k) K(1 + (K ^ J))) / (sum_k K(1 + (K ^ J))) | J, K input counts of C_j, C_k; K ^ J shared inputs; W_ij bottom-up weight | 98 |
| (6) | Bottom-up instar weight W_ij | dW_ij/dt = a1 f2(C_j) [ (1 - W_ij) d1 X_i - h1 W_ij sum_{k != i} X_k ] | a1, d1, h1 constants; f2 | 98 |
| (7) | Sigmoid f2 | f2(Z) = Z^3 / ((.00001)^3 + Z^3) | Z | 98 |
| (8) | Top-down outstar weight M_ji | dM_ji/dt = a2 f2(C_j) [Y_i - M_ji] | a2 constant | 99 |
| (9) | Motor plan field F_i | 2 dF_i/dt = -.1 F_i + (1 - F_i)[(1 + G) f3(F_i) + E_i + (1 - f4(G)) f5(Y_i)] - F_i [ 100 [S_i - .5]+ + (1 + G) sum_{k != i} f3(Q_k) + sum_{k != i} E_k + (1 - f4(G)) sum_{k != i} f5(Y_k) ] | G GO signal; E attentional boost; Q_k interneuron; S_i plan selection | 99 |
| (10) | Signal function f3 | f3(Z) = Z^1.2 / (.8^1.2 + Z^1.2) | Z | 99 |
| (11) | Signal function f4 | f4(Z) = Z^2 / (.02^2 + Z^2) | Z | 99 |
| (12) | Threshold function f5 | f5(Z) = [Z - .165]+ | Z | 99 |
| (13) | Time-averaged interneuron Q_i | dQ_i/dt = F_i - Q_i | F_i | 100 |
| (14) | Plan selection field S_i | dS_i/dt = -.1 S_i + (1 - S_i)([R]+ F_i + [S_i - .5]+) - 20 S_i sum_{k != i} [S_k - .5]+ | R rehearsal signal | 100 |
| (15) | Target position T_i | dT_i/dt = -.5 T_i + (1 - T_i)(100 [S_i - .5]+) | S_i | 101 |
| (16) | Position difference D_i | dD_i/dt = -D_i + [T_i]+ - P_i | T_i, P_i | 101 |
| (17) | Present position P_i | dP_i/dt = [D_i]+ G | D_i, G | 101 |
| (18) | GO signal G | dG/dt = -G + V_m | V_m volitional signal | 101 |
| (19) | Fast rate estimator A | dA/dt = phi [ -.1 A + G sum_i [D_i]+ ] | phi = 3 | 102 |
| (20) | Slow rate estimator B | dB/dt = theta [ -.1 B + G sum_i [D_i]+ ] | theta = 1 | 102 |
| (21) | Rehearsal signal R | dR/dt = -R + V_m + 10(B - A) | A, B | 102 |

Note on the printed text: the text of A.2 (PDF 96) says the output signals f5(Y_i) are "see Equation 13" and "in Equation (10)". In the equations as printed, f5 is defined by eq. (12) and it enters the motor field in eq. (9). The text references appear to be off by one or more and are reproduced here as printed.

## Parameters

Each row is a constant with a value on these pages. "Used in" names the equation or passage.

| # | Symbol | Value | Units | PDF p. | Used in |
|---|---|---|---|---|---|
| 1 | E_excit | 1 | none | 96 | eq. 1 reversal potential |
| 2 | E_inhib | -1 | none | 96 | eq. 1 |
| 3 | E_leak | 0 | none | 96 | eq. 1 (unless stated otherwise) |
| 4 | simulation time unit | 100 | ms | 96 | A.2 scale |
| 5 | serial recall IOI | 5 | units (500 ms) | 96 | A.2 item presentation |
| 6 | free recall IOI | 12.5 | units (1.25 s) | 96 | A.2 item presentation |
| 7 | input pulse magnitude I_n | .1 | none | 96 | A.2, duration one unit |
| 8 | recall cue timing | one IOI after last item | units | 96 | A.2 |
| 9 | noise SD on Y_i | .015 | none | 96 | A.2, applied 5 units after recall cue |
| 10 | noise delay after recall cue | 5 | units | 96 | A.2 |
| 11 | output threshold on f5 | .165 | none | 96 | A.2, eq. 12 |
| 12 | rehearsal time after item onset | 6.25 | units | 96 | A.2, half-way between items |
| 13 | rehearsal selection increment | 0 to .2 uniform | none | 96 | A.2 |
| 14 | rehearsal selection threshold | .5 | none | 96 | A.2 |
| 15 | rehearsal re-presentation input | .1 for 1 unit | none | 96 | A.2 |
| 16 | delayed free recall distracter | 12.5 | s | 96 | A.2, no rehearsal |
| 17 | continuous-distracter period | 1.15 | s | 97 | A.3 (1.25 s ISI minus 100 ms) |
| 18 | e, human | .05 | none | 97 | eq. 2 |
| 19 | e, monkey | .2 | none | 97 | eq. 2 |
| 20 | F, human | 1.25 | none | 97 | eq. 2 (volitional gain V_c) |
| 21 | F, monkey | 15 | none | 97 | eq. 2 |
| 22 | F, continuous-distracter periods | 2 | none | 97 | A.3 |
| 23 | b, human | .7 | none | 97 | eq. 3 |
| 24 | b, monkey | 2.3 | none | 97 | eq. 3 |
| 25 | threshold of f1 | .000001 | none | 97 | eq. 4 |
| 26 | decay rate, layers 4, 6 and list chunks | .1 | none | 97 to 98 | eqs. 2, 3, 5 |
| 27 | masking field excitation constant | 20 | none | 98 | eq. 5 (20/(10 + J)) |
| 28 | masking field self-excitation constant | .001 | none | 98 | eq. 5 |
| 29 | masking field inhibition constant | 2 | none | 98 | eq. 5 |
| 30 | threshold of f2 | .00001 | none | 98 | eq. 7 |
| 31 | a1 | 1 | none | 98 | eq. 6 |
| 32 | d1 | 1 | none | 98 | eq. 6 |
| 33 | h1 | 2 | none | 98 | eq. 6 |
| 34 | initial W_ij | .001 | none | 98 | A.5 |
| 35 | a2 | 1 | none | 99 | eq. 8 |
| 36 | initial M_ji | .001 | none | 99 | A.5 |
| 37 | motor field decay and time constant | .1; 2 | none | 99 | eq. 9 (2 on the left side) |
| 38 | inhibition-of-return gain | 100 | none | 99 | eq. 9 |
| 39 | f3 exponent and half-saturation | 1.2; .8 | none | 99 | eq. 10 |
| 40 | f4 exponent and half-saturation | 2; .02 | none | 99 | eq. 11 (printed as .02 in image; text layer reads .022) |
| 41 | selection field decay | .1 | none | 100 | eq. 14 |
| 42 | selection field off-surround gain | 20 | none | 100 | eq. 14 |
| 43 | target position decay | .5 | none | 101 | eq. 15 |
| 44 | target position gain | 100 | none | 101 | eq. 15 |
| 45 | fast rate estimator rate phi | 3 | none | 102 | eq. 19 |
| 46 | slow rate estimator rate theta | 1 | none | 102 | eq. 20 |
| 47 | rehearsal signal gain on B - A | 10 | none | 102 | eq. 21 |
| 48 | attentional boost pulse | magnitude .4, duration 1 | none | 100 | A.6, E_k, two steps before selection |

Equations 9, 14, 15 and the other decay terms of 16 to 18 use unit or 0.1 decay as printed; these are included above where a number is printed. Reversal potentials and the Runge-Kutta order (fourth) are procedures, not parameters, and are noted in A.1 only.

Forty-eight parameters (rows) are tabled. The figure cited as "Table 3" in the text (procedures for serial and free recall) is in Section 5.7 of the main text, outside these pages.

## Figures and tables

None of the figures are on these pages. The appendix cites: Figure 2, 10, 14 (model architecture, A.1); Figures 5, 6, 7, 8a, 8b, 8c, 9, 9b, 9g (task and data, A.2 and A.3); Figure 11a (volitional gain, A.3); Figure 12 (list chunk simulation, A.5); Figure 16 (bell-shaped velocity curve, A.9). Figure 10 (monkey copying task, A.6). Table 3 (simulation procedures, A.2, main text Section 5.7). None of these is reproduced here, so no figure is counted from this segment. The pages contain no schematics or plots.

## Simulations

Five simulation procedures are described on these pages; none reports a result. (a) Cognitive error simulations (Figures 6, 7, 8a, 9): item inputs at 500 ms or 1.25 s IOI, recall cue one IOI after the last item, Gaussian noise SD .015 applied at 5 units after the cue, output threshold .165. (b) Delayed serial recall (Figure 8c): retention intervals converted at 100 ms per unit. (c) Free recall (Figure 9, Tan & Ward 2000 re-analysis): rehearsal at 6.25 units with load-dependent chance, selection by uniform increments of 0 to .2 to threshold .5; delayed variant (dotted, Figure 9g) with a 12.5 s distracter and no rehearsal; continuous-distracter variant (dash-dot, Figure 9g) with no rehearsal and F = 2 during distracter periods. (d) Chunk simulation (Figure 12): each C_j connected to a different-sized subset of the items, initial weights .001, a1 = d1 = 1, h1 = 2, a2 = 1, layer 5 omitted. (e) Monkey copying task (Figure 10): attentional boost pulses E_k of magnitude .4 and duration 1, two steps before item selection, with monkey parameters e = .2, F = 15, b = 2.3. Reported results are in the main text, not on these pages.

## Claims, predictions, limits

Stated by the authors on these pages:
- Layer 2/3 feedback is negligible in the simulations because all sequences are novel (A.3, PDF 97). The layer 2/3 term is therefore omitted from eq. (3) in the simulations.
- Each possible sequence of items is one list chunk, "for simplicity" (A.4, PDF 98).
- Biologically, layer 4 to layer 2/3 and layer 2/3 to 6 connections are widely distributed; the simulations use simplified connections (A.5, PDF 98 to 99).
- Layer 5 is omitted from the Figure 12 simulation because it acts as a relay (A.5, PDF 99).
- No noise is applied in motor working memory, so noise-dependent order errors come from cognitive working memory alone (A.2, PDF 96).
- The rehearsal rate was chosen so items are selected about every 500 ms (A.9, PDF 102).
- Eye-movement attentional boosts E_k "are assumed" and are not modelled as a separate system (A.6, PDF 100).

## Relations

The text cites these works as the basis of model parts: Hodgkin & Huxley (1952) and Grossberg (1973) for shunting membranes (A.1); Carpenter & Grossberg (1987) for the sigmoid learning gate (A.5, eq. 7); Grossberg (1968, 1980) for outstar learning (A.5); Cohen & Grossberg (1987), Grossberg (1978a) and Grossberg & Myers (2000) for the masking field (A.4); Grossberg (1978a) and Hartley & Houghton (1996) for competitive queuing (A.6); Grossberg (1973, 1980) for winner-take-all (A.6); Bullock & Grossberg (1988a, 1991) and Cisek et al. (1998) for VITE (A.7); Gaudiano & Grossberg (1991) for learning of TPV (A.7); Tan & Ward (2000) for the rehearsal re-analysis (A.2); Briggs & Callaway (2001) and Callaway & Wiser (1996) for layer 5 in visual cortex (A.5). The appendix names no work that the model replaces. The Tan & Ward (2000) data are re-analysed for the rehearsal rule.

## Forward and backward references

Symbols used on these pages and defined elsewhere (locations are in full_text, 1.12.398.md):
- Y_i and X_i and I_i (item inputs and cognitive working memory activities): defined in the main text describing the cognitive working memory. Their first use is in eq. (2) and (3), PDF 97.
- Table 3 and the simulation procedures: main text Section 5.7 (full_text lines near 771 and 782).
- Parameter e and F and the noise SD .015 are discussed in the main text near line 705, which refers to appendix eqs. (2) and (3) and to Table 3.
- Figures 2, 14 and 16 (architecture, velocity and acceleration estimates): main text near lines 654 and 686.
- Equation (17) is cited in the main text as "[D_i]+G in Appendix equation (17)" (full_text line near 654).
- The appendix text references "Equation 13" and "Equation (10)" for f5. These do not match the equations as printed (see the Equations section).

What later parts depend on from here: the main text relies on these equations for the simulated behaviour in its Sections 4 to 5 and for the rehearsal-timing account of Section 4.4.3 (velocity and acceleration estimates, full_text near line 688). The appendix provides the parameter values for the error simulations discussed around full_text line 705.

## Page log

page_view: p. 86 — references, Grossberg to Hanes (bibliography, no equation or parameter)
page_view: p. 87 — references, Hartley to Hulme 1997 (start) (bibliography)
page_view: p. 88 — references, Hulme 2004 to Kermadi & Joseph 1995 (bibliography)
page_view: p. 89 — references, Kermadi 1993 to Middleton 1997 (bibliography)
page_view: p. 90 — references, Miller 1956 to Niki 1974 (bibliography)
page_view: p. 91 — references, Ninokura 2003 to Petrides 1994b (bibliography)
page_view: p. 92 — references, Petrides 1995 to Raizada 2001 (bibliography)
page_view: p. 93 — references, Raizada 2003 to Rolls 2005 (bibliography)
page_view: p. 94 — references, Rumelhart 1982 to Sternberg 1978 (start) (bibliography)
page_view: p. 95 — references, Sternberg (cont.) to Zhang & Simon 1985 (bibliography; printed page 94; list ends)
page_view: p. 96 — APPENDIX, A.1 eq. (1), A.2 simulation conventions (200 dpi)
page_view: p. 97 — A.2 cont., A.3 eqs. (2) to (4), A.4 start (200 dpi)
page_view: p. 98 — A.4 eq. (5), A.5 eqs. (6) and (7) (200 dpi)
page_view: p. 99 — A.5 eq. (8), A.6 eqs. (9) to (12) (200 dpi)
page_view: p. 100 — A.6 eqs. (13) and (14), A.7 start (200 dpi)
page_view: p. 101 — A.7 eqs. (15) to (17), A.8 eq. (18) (200 dpi)
page_view: p. 102 — A.9 eqs. (19) to (21) (200 dpi)

Note on the page log: PDF pages 86 to 95 were viewed at 130 dpi as images and read against the text layer. They contain only references.

## Segment check

Counted on the pages: 21 numbered equations (1) to (21), all on PDF pages 96 to 102. The note has 21 equation rows. No equation was missing. Parameters: 48 rows in the note, each traceable to the appendix text; the values checked against the page images are .02 for f4 (eq. 11, printed as .02 in the image), 1.2 and .8 for f3, decay .5 and gain 100 for eq. 15, phi = 3 and theta = 1, noise SD .015, threshold .165. Figures: none on pages 86 to 102. Figure and table references are described in the note's Figures section (Figures 10, 12 and 16 named in the appendix text; Table 3 is outside the segment). Printed section headings A.1 to A.9 all appear in the note with the right pages.

Equation rows checked against the image, every term, sign, index and bound: (1) to (21), all 21 match. No change.

Added: nothing. No equation, parameter, figure or heading was missing from the note.

Corrected (page log, references pages). The per-page ranges for PDF pages 87 to 95 were shifted by one page. Old to new:
- p. 87: "Hartley to Kermadi" to "Hartley to Hulme 1997 (start)"
- p. 88: "Kermadi to Middleton" to "Hulme 2004 to Kermadi & Joseph 1995"
- p. 89: "Miller to Niki" to "Kermadi 1993 to Middleton 1997"
- p. 90: "Ninokura to Petrides" to "Miller 1956 to Niki 1974"
- p. 91: "Petrides to Raizada" to "Ninokura 2003 to Petrides 1994b"
- p. 92: "Raizada to Rolls" to "Petrides 1995 to Raizada 2001"
- p. 93: "Rumelhart to Sternberg" to "Raizada 2003 to Rolls 2005"
- p. 94: "Sternberg to Zhang" to "Rumelhart 1982 to Sternberg 1978 (start)"
- p. 95: "Tzeng to Zhang" region to "Sternberg (cont.) to Zhang & Simon 1985"

Page log: every page from 86 to 102 has a line. The appendix page lines (96 to 102) were checked against the images and are correct.

Not verified in this check: the 130 dpi page-view claim for pages 86 to 95 (those pages were not re-rendered here; the text layer shows the reference list starts at PDF 86 and ends at PDF 95), and the full_text line numbers in the Forward and backward references section, which point outside this segment.
