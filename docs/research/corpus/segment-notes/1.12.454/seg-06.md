# Grossberg & Pearson (2008), LIST PARSE, segment 6 of 6: PDF pages 91 to 103

## Scope

PDF pages 91 to 96 are the reference list (printed pages 89 to 94). PDF page 97 opens the Appendix (printed 95), which runs to PDF page 103 (printed 101). The Appendix gives the cell equations of the whole model: the membrane equation, simulation conventions, cognitive working memory (layers 4 and 6), list chunks (layer 2/3 masking field), the two learning laws, the motor working memory, the VITE trajectory generator, volition, and the variable-rate rehearsal controller. It states which constants are used in which task. It contains no results and no figures.

Section headings as printed:
- Bibliography, PDF pp. 91 to 96
- APPENDIX, p. 97
- A.1 Cell Membrane Equations, p. 97
- A.2 Simulation Conventions, p. 97 (continues to p. 98)
- A.3 Cognitive Working Memory Storage of Activity Gradients, p. 98
- A.4 List Chunks and Masking Field Networks, p. 98 (continues to p. 99)
- A.5 Bottom-up and Top-Down Cognitive Learning, p. 99 (continues to p. 100)
- A.6 Motor Working Memory, p. 100 (continues to p. 101)
- A.7 VITE Trajectory Generator, p. 101 (continues to p. 102)
- A.8 Motor Volition, p. 102
- A.9 Variable-Rate Rehearsal, p. 103

## Content by section

Bibliography (PDF pp. 91 to 96). Alphabetical reference list, Miller (1956) through Zhang and Simon (1985). It is bibliography throughout. The entries for Raizada and Grossberg (2001) and Raizada and Grossberg (2003) are the laminar-architecture citations the main text builds on. Other entries cited in the Appendix and printed on these pages: Bullock and Grossberg (1988a, 1991); Cisek et al. (1998); Gaudiano and Grossberg (1991); Grossberg (1968, 1973, 1978a, 1980); Grossberg and Myers (2000); Carpenter and Grossberg (1987); Cohen and Grossberg (1987); Hodgkin and Huxley (1952); Tan and Ward (2000); Hartley and Houghton (1996); Briggs and Callaway (2001); Callaway and Wiser (1996). Check any of these against the reference list before citing it. Page 96 holds the tail of the list (Sternberg through Zhang), printed on the page.

A.1 Cell Membrane Equations (p. 97). Each model cell has one voltage compartment with a shunting equation (eq. 1). Excitatory and inhibitory conductances are the total inputs from the architecture (Figures 2, 10, 14), and a constant leak conductance sets the resting potential. Reversal potentials are E_excit = 1, E_inhib = -1, E_leak = 0 unless a figure says otherwise. The equations were integrated with fourth-order Runge-Kutta in C++.

A.2 Simulation Conventions (pp. 97 to 98). Table 3 summarises the procedures; the table is not on these pages. Inputs to cognitive working memory are pulses of magnitude .1 lasting one simulation time unit, and one unit is 100 ms. Items arrive every 5 units (500 ms IOI) in serial recall and every 12.5 units (1.25 s IOI) in free recall. The recall cue in the ISR and IFR tasks comes one IOI after the last item. In delayed serial recall (Figure 8c) the delays are set with the same conversion. For the cognitive error simulations (Figures 6, 7, 8a, 9), zero-mean Gaussian noise with SD .015 is applied to all layer 6 activities Y_i five units after the recall cue, a stand-in for internal noise during read-out. No noise is applied in motor working memory. The output signal f5 applies a threshold of .165, which decides whether an item is omitted or recalled. For free recall, the Tan and Ward (2000, Figure 9b) re-analysis gave a load-dependent rehearsal probability. A potential rehearsal occurs halfway between presentations (6.25 units after the last onset). A rehearsal is chosen first. If one is chosen, the item is picked by adding uniform noise in [0, .2] to each item in a parallel selection stage that starts at the current Y_i, until one item exceeds .5. Rehearsal re-presents that item as an input of .1 for one unit. Delayed free recall (Figure 9g, dotted) allows no rehearsal during a 12.5 s post-list distracter. Continuous-distracter free recall (Figure 9g, dash-dot) allows no rehearsal during the ISIs or the post-list delay.

A.3 Cognitive Working Memory Storage of Activity Gradients (p. 98). A recurrent on-center off-surround shunting network of layer 4 (X) and layer 6 (Y) stores an activity gradient. Layer 4 (eq. 2) receives bottom-up input I_i and positive layer 6 output, and is inhibited by all other channels. Volitional gain F scales the inhibition. Layer 6 (eq. 3) has no competition, only decay and excitation from I_i, the positive layer 4 signal and layer 2/3 feedback through the long-term traces M_ji. Layer 2/3 feedback is set to zero in all simulated tasks (Figures 6 to 9) because the sequences are novel. The sigmoid f1 (eq. 4) is a cubic threshold near zero. Continuous-distracter free recall alternates F to 2 during the 1.15 s distracter periods after each item (1.25 s ISI minus a 100 ms presentation), which is taken to model attention switching to the distracter task.

A.4 List Chunks and Masking Field Networks (pp. 98 to 99). Layer 2/3 list chunks C_j form a masking field, a self-similar multi-scale on-center off-surround network (eq. 5). A chunk gets normalised excitation from the layer 4 items it is wired to (weights W_ij), plus self-excitation through f1 that grows with the number J of inputs. Competition is weighted by K and by the number of shared inputs K ∧ J, so larger chunks inhibit smaller neighbours more. Each sequence in working memory is represented by one list chunk. The printed text gives no formula for the normalisation beyond the equation itself; the equation is taken as printed.

A.5 Bottom-up and Top-Down Cognitive Learning (pp. 99 to 100). The bottom-up weight W_ij from layer 4 to chunk j is an instar law (eq. 6), gated by the chunk's activity through f2 (eq. 7). The top-down weight M_ji from chunk j to layer 6 is an outstar law (eq. 8). The two laws close a loop: a stored pattern activates a chunk through W, and the chunk sends the learned expectation back to layer 6 through M. In Figure 12 each chunk was wired to a different size subset of the items. Layer 5 interneurons are in the feedback pathway (Figures 2, 11) but are left out of the Figure 12 simulations, since layer 5 is taken to relay layer 2/3 to layer 6.

A.6 Motor Working Memory (pp. 100 to 101). A motor plan field F_i (eq. 9) stores plans as a gradient, gated by the GO signal G and driven by layer 6 output f5(Y_i), attention E_i and the inhibitory interneurons Q_k (eq. 13). The plan selection field S_i (eq. 14) is a winner-take-all stage, gated by the rehearsal signal R. The winner sends inhibition back to F_i, which stops perseveration (inhibition of return). The signal functions are f3 (eq. 10, a power-1.2 sigmoid), f4 (eq. 11, a Hill function in G) and f5 (eq. 12, a threshold at .165). The attentional pulses E_k are described as duration 1, magnitude .4, two time steps before selection in the monkey copying task, and are said to come from a parallel eye-movement system (FEF or SEF) that is not modelled. The text names the competitive-queuing architecture (Grossberg 1978a; Hartley and Houghton 1996).

A.7 VITE Trajectory Generator (pp. 101 to 102). Four fields follow the Vector-Integration-To-Endpoint model (Bullock and Grossberg 1988a, 1991; Cisek et al. 1998): target T (eq. 15), position difference D (eq. 16), outflow velocity [D]+G, and present position P (eq. 17). T is set by the winning plan. D is the rectified difference between T and P. P integrates [D]+ at a rate set by G. The text cites Gaudiano and Grossberg (1991) for the learning of target position vectors, which is not modelled here.

A.8 Motor Volition (p. 102). The volitional signal V_m is 0 during presentation and 1 during recall, as cued. The GO signal G is a leaky integrator of V_m (eq. 18). G scales trajectory speed in eq. 17, closes the read-out gate from cognitive memory to motor plan field during rehearsal, and sets the plan selection rate.

A.9 Variable-Rate Rehearsal (p. 103). Two performance-rate estimators A (fast, rate phi) and B (slow, rate theta) integrate the outflow velocity (eqs. 19 and 20). B - A signals the phase of the bell-shaped velocity profile. The rehearsal signal R (eq. 21) is driven by V_m and by 10(B - A). A positive R opens the rehearsal gate of eq. 14, so the next movement is selected before the current one ends. The text says the rates were chosen so that items are selected at about 500 ms, the same as the ISR presentation rate.

## Architecture and mechanisms

Stages and cell types on these pages, with the page where each is introduced or used:
- Shunting cell membrane (p. 97, eq. 1).
- Cognitive working memory, layer 4 cells X_i, on-center off-surround with volitional gain F (p. 98, eq. 2).
- Cognitive working memory, layer 6 cells Y_i, leaky integrators driven by I_i, X_i and list chunk feedback (p. 98, eq. 3).
- Sigmoid signal functions f1 (p. 98, eq. 4), f2 (p. 99, eq. 7), f3, f4, f5 (p. 100, eqs. 10 to 12).
- Layer 2/3 list chunk cells C_j, masking field (p. 99, eq. 5).
- Bottom-up instar weights W_ij, layer 4 to 2/3, gated by f2(C_j) (p. 99, eq. 6).
- Top-down outstar weights M_ji, layer 2/3 to 6, gated by f2(C_j) (p. 100, eq. 8).
- Layer 5 interneurons, in the feedback path but omitted from simulations (p. 100).
- Motor plan field F_i, competitive, inhibited by Q_k and by S_i (p. 100, eq. 9).
- Interneurons Q_i, time-averaging F_i (p. 101, eq. 13).
- Plan selection field S_i, winner-take-all with threshold .5 (p. 101, eq. 14).
- Target position T_i (p. 102, eq. 15), position difference D_i (p. 102, eq. 16), present position P_i (p. 102, eq. 17): the VITE generator.
- GO signal G (p. 102, eq. 18) and volitional signal V_m (p. 102).
- Performance rate cells A and B (p. 103, eqs. 19, 20), and rehearsal signal R (p. 103, eq. 21).
- Attentional boost pulses E_k (p. 101), a volitional and eye-movement input.
- Feedback from cognitive working memory layer 6 into motor plan field F_i through f5 (p. 101), gated off by 1 - f4(G) during execution.

## Equations

Equation rows on PDF pages 97 to 103. Transcribed from the page images at 200 dpi. Notation follows the page.

| Label | Defines | Equation | Variables | PDF p. |
|---|---|---|---|---|
| (1) | Membrane potential of a model cell | C_m dV/dt = -(V - E_leak) gamma_leak - (V - E_inhib) gamma_inhib(t) - (V - E_excit) gamma_excit(t) | V membrane potential; gamma conductances; E reversal potentials | 97 |
| (2) | Layer 4 activity X_i | dX_i/dt = -.1 X_i + (1 - X_i)(I_i + e[Y_i]+) - F X_i sum_{k≠i} (I_k + e[Y_k]+) | X_i layer 4; I_i input; Y_i layer 6; e, F constants | 98 |
| (3) | Layer 6 activity Y_i | dY_i/dt = -.1 Y_i + (1 - Y_i)(I_i + b[X_i]+ + sum_j f1(C_j) M_ji) | Y_i layer 6; b constant; M_ji top-down traces; C_j chunks | 98 |
| (4) | Sigmoid f1 | f1(C_j) = C_j^3 / ((.000001)^3 + C_j^3) | C_j chunk activity | 98 |
| (5) | Masking field for list chunks C_j | dC_j/dt = -.1 C_j + (1 - C_j)[ (20/(10 + J)) sum_i [X_i]+ W_ij + .001 (J) f1(C_j) ] - 2[1 + C_j] (sum_k f1(C_k) K (1 + (K∧J))) / (sum_k K (1 + (K∧J))) | C_j chunk; J, K input counts of chunks j, k; K∧J shared inputs; W_ij instar weights | 99 |
| (6) | Bottom-up instar weight W_ij | dW_ij/dt = a1 f2(C_j) [ (1 - W_ij) d1 X_i - h1 W_ij sum_{k≠i} X_k ] | W_ij; a1, d1, h1 constants | 99 |
| (7) | Sigmoid f2 | f2(Z) = Z^3 / ((.00001)^3 + Z^3) | Z activity | 99 |
| (8) | Top-down outstar weight M_ji | dM_ji/dt = a2 f2(C_j) [Y_i - M_ji] | M_ji; a2 constant | 100 |
| (9) | Motor plan field F_i | 2 dF_i/dt = -.1 F_i + (1 - F_i)[(1 + G) f3(F_i) + E_i + (1 - f4(G)) f5(Y_i)] - F_i [100 [S_i - .5]+ + (1 + G) sum_{k≠i} f3(Q_k) + sum_{k≠i} E_k + (1 - f4(G)) sum_{k≠i} f5(Y_k)] | F_i motor plan; G GO signal; S_i selection; Q_k interneurons; E attention | 100 |
| (10) | Sigmoid f3 | f3(Z) = Z^1.2 / (.8^1.2 + Z^1.2) | Z activity | 100 |
| (11) | Sigmoid f4 | f4(Z) = Z^2 / (.02^2 + Z^2) | Z activity | 100 |
| (12) | Threshold f5 | f5(Z) = [Z - .165]+ | Z activity | 100 |
| (13) | Interneuron Q_i time-averaging F_i | dQ_i/dt = F_i - Q_i | Q_i, F_i | 101 |
| (14) | Plan selection field S_i | dS_i/dt = -.1 S_i + (1 - S_i)([R]+ F_i + [S_i - .5]+) - 20 S_i sum_{k≠i} [S_k - .5]+ | S_i; R rehearsal; F_i motor plan | 101 |
| (15) | Target position T_i | dT_i/dt = -.5 T_i + (1 - T_i)(100 [S_i - .5]+) | T_i target; S_i plan selection | 102 |
| (16) | Position difference D_i | dD_i/dt = -D_i + [T_i]+ - P_i | D_i; T_i; P_i present position | 102 |
| (17) | Present position P_i | dP_i/dt = [D_i]+ G | P_i; G GO signal | 102 |
| (18) | GO signal G | dG/dt = -G + V_m | G; V_m volitional signal | 102 |
| (19) | Fast rate estimator A | dA/dt = phi [ -.1 A + G sum_i [D_i]+ ] | A; phi rate; G | 103 |
| (20) | Slow rate estimator B | dB/dt = theta [ -.1 B + G sum_i [D_i]+ ] | B; theta rate; G | 103 |
| (21) | Rehearsal signal R | dR/dt = -R + V_m + 10 (B - A) | R; V_m; A, B | 103 |

Note on eq. (9): the printed equation has a factor 2 on the left-hand side (2 dF_i/dt). The text layer drops it. The row above follows the image.

Note on eqs. (2) and (3): the text layer shows the layer 6 equation with the bracket around the feedback terms. The image has it as written above.

Cross-references inside the Appendix: the text in A.2 cites "Equation 13" for the output signal f5, and "Equation (10)" for the same signal. The signal is defined in eq. (12) on p. 100. The A.2 pointers are wrong as printed.

## Parameters

Every constant given a value on PDF pages 97 to 103. "Used in" names the equation or section.

1. E_excit = 1; reversal potential; eq. 1; p. 97.
2. E_inhib = -1; reversal potential; eq. 1; p. 97.
3. E_leak = 0; reversal potential; eq. 1; p. 97.
4. Input pulse magnitude .1, duration one time unit; cognitive input I_n; A.2; p. 97.
5. One simulation time unit = 100 ms; A.2; p. 97.
6. Serial recall IOI = 5 units (500 ms); A.2; p. 97.
7. Free recall IOI = 12.5 units (1.25 s); A.2; p. 97.
8. Recall cue at one IOI after last item; A.2; p. 97.
9. Gaussian noise SD = .015; applied to Y_i; A.2; p. 97.
10. Noise onset five units after recall cue; A.2; p. 97.
11. Output threshold .165 in f5; A.2 and eq. 12; p. 97 and p. 100.
12. Potential rehearsal at 6.25 units after last onset; A.2; p. 97.
13. Random activation added per selection step, uniform on [0, .2]; A.2; p. 97.
14. Rehearsal selection threshold .5; A.2; p. 98.
15. Rehearsal input magnitude .1, duration one time unit; A.2; p. 98.
16. Post-list distracter period 12.5 s (no rehearsal); A.2 and Figure 9g; p. 98.
17. Layer 4 excitation e = .05 (human); eq. 2; p. 98.
18. Volitional gain F = 1.25 (human); eq. 2; p. 98.
19. Layer 4 excitation e = .2 (monkey); eq. 2; p. 98.
20. Volitional gain F = 15 (monkey); eq. 2; p. 98.
21. F = 2 during distracter periods (continuous-distracter free recall); eq. 2; p. 98.
22. Distracter period 1.15 s (1.25 s ISI minus 100 ms item); A.3; p. 98.
23. Passive decay .1 (layers 4, 6; chunks; motor field; S_i; A and B); eqs. 2, 3, 5, 9, 14, 19, 20; pp. 98 to 103. Eq. 21 (R) has decay 1, not .1.
24. Layer 6 feedback b = .7 (human); eq. 3; p. 98.
25. Layer 6 feedback b = 2.3 (monkey); eq. 3; p. 98.
26. Sigmoid constant .000001 in f1; eq. 4; p. 98.
27. Eq. 5 normalisation constant 20 and offset 10; eq. 5; p. 99.
28. Eq. 5 self-excitation coefficient .001; eq. 5; p. 99.
29. Eq. 5 inhibition coefficient 2; eq. 5; p. 99.
30. Sigmoid constant .00001 in f2; eq. 7; p. 99.
31. a1 = 1 (instar learning rate); eq. 6; value p. 100.
32. d1 = 1 (instar excitation); eq. 6; value p. 100.
33. h1 = 2 (instar inhibition); eq. 6; value p. 100.
34. Initial bottom-up weight W = .001; eq. 6; p. 100.
35. a2 = 1 (outstar learning rate); eq. 8; p. 100.
36. Initial top-down weight M = .001; eq. 8; p. 100.
37. f3 exponent 1.2 and constant .8; eq. 10; p. 100.
38. f4 constant .02 (squared); eq. 11; p. 100.
39. Inhibitory feedback gain 100 on [S_i - .5]+; eq. 9; p. 100.
40. Attention pulse E_k: magnitude .4, duration one unit, two steps before selection (monkey copying); A.6; p. 101.
41. Winner-take-all inhibition gain 20; eq. 14; p. 101.
42. Target position decay .5 and gain 100; eq. 15; p. 102.
43. Rehearsal gain 10 on (B - A); eq. 21; p. 103.
44. Rate constants phi = 3 (fast) and theta = 1 (slow); eqs. 19, 20; p. 103.
45. Volitional signal V_m = 0 in presentation, 1 in recall; A.8; p. 102.

Total: 45 rows. Eq. 1 gamma terms and other unnamed symbols have no value on these pages. The membrane capacitance C_m is given no value.

## Figures and tables

No figures or tables are printed on PDF pages 91 to 103. Table 3 (simulation summary) is cited in A.2 and sits elsewhere in the paper. Figures cited from the Appendix, with their places in `full_text`: Figures 2, 10, 11, 14 (architecture); Figures 5 to 9 (simulated tasks); Figure 12 (chunk wiring); Figure 16 (velocity profile).

## Simulations

Two protocols are described on these pages. Neither reports a result here.

Protocol 1, cognitive serial and free recall (A.2, A.3). Inputs: .1 pulses at 500 ms (serial) or 1.25 s (free) IOIs. Recall cue one IOI after the last item. Parameter sets: human (e .05, F 1.25, b .7) or monkey (e .2, F 15, b 2.3). Noise SD .015 applied five units after the cue, on the error simulations. Reported results are in Figures 6 to 9, outside these pages.

Protocol 2, free recall with a rehearsal procedure (A.2, A.3). Rehearsal probability is load-dependent, as the Tan and Ward (2000) re-analysis found. Delayed free recall allows no rehearsal in the 12.5 s post-list delay. Continuous-distracter free recall allows none in the ISIs or the delay, and sets F to 2 during distracter periods. Reported results are in Figure 9, outside these pages.

## Claims, predictions, limits

Stated by the Appendix:
- The equations are integrated with RK4 in C++, at the 100 ms unit.
- Layer 6 (eq. 3) has decay and excitatory terms only, with no competition (A.3). The Appendix does not state a primacy consequence of this; that link is this note's reading.
- The sequences in all simulated tasks are novel, so layer 2/3 feedback is omitted (A.3).
- Layer 5 is omitted from Figure 12 because it is taken to relay layer 2/3 to layer 6 (A.5).
- The attention pulses E_k come from a parallel eye-movement system that is not modelled (A.6).
- The learning of target position vectors is not modelled; Gaudiano and Grossberg (1991) is cited for it (A.7).
- The rehearsal probability in the free recall simulations is load-dependent, from a re-analysis of the Tan and Ward (2000) data (A.2).

## Relations

Works the text says it builds on or uses, cited as printed:
- Hodgkin and Huxley (1952); Grossberg (1973) for the membrane and shunting equations (A.1).
- Carpenter and Grossberg (1987) for the instar gate (A.5).
- Grossberg (1968, 1980) for the outstar law (A.5).
- Cohen and Grossberg (1987); Grossberg (1978a); Grossberg and Myers (2000) for masking fields (A.4).
- Bullock and Grossberg (1988a, 1991); Cisek et al. (1998) for VITE (A.7).
- Gaudiano and Grossberg (1991) for learning target position vectors (A.7).
- Grossberg (1978a); Hartley and Houghton (1996) for competitive queuing (A.6).
- Briggs and Callaway (2001); Callaway and Wiser (1996) for layer 5 interneurons (A.5).
- Tan and Ward (2000) for the free recall data and the rehearsal analysis (A.2).
- Henson et al. (1996) for the parameter-fitting set (cited in the main text, not on these pages).
- Averbeck et al. (2002, 2003a) for the monkey copying data and the velocity profile, cited in the figure captions rather than in the Appendix text.

## Forward and backward references

Symbols used here and defined elsewhere:
- Table 3 (summary of simulation procedures) is cited in A.2. Not on these pages.
- Section 5.7 (parameter selection, noise, output threshold) and Section 5.8 (explicit rehearsal procedure for free recall) are cited in the main text, found in `full_text` at the lines that mention them (lines 687 and 751 of `/private/tmp/claude-501/-Users-hal-hildebrand-git-dyad/bd8b7142-99ce-493a-9bbf-799f22621b7a/scratchpad/corpus/text/1.12.454.md`). Those lines say the .165 threshold was fit to Tan and Ward (2000, Figure 8) and that the other constants (b, e, F, noise .015) were fit to Henson et al. (1996, Figure 6).
- Symbols C_j, W_ij, M_ji, X_i, Y_i, F_i, S_i, T_i, D_i, P_i, G, R, V_m, A, B are defined in this segment and used in the main text. The main text is outside this segment.
- The Appendix uses Y_i, F, e, b and the list chunks as they are defined in the main text (layers 4, 6, 2/3). Their defining equations are in the main text, not in this segment.
- The main text says the layer 2/3 chunk feedback is negligible for novel sequences, which is why eq. 3 omits it (A.3).

What later parts depend on from here: the simulations in Figures 6 to 16 use these equations and constants, so the constants in the parameter table are the ones any later results depend on.

## Page log

page_view: p. 91 (PDF) — bibliography, Miller (1956) to Niki (1974); printed p. 89
page_view: p. 92 (PDF) — bibliography, Ninokura (2003) to Petrides (1994b); printed p. 90
page_view: p. 93 (PDF) — bibliography, Petrides (1995) to Raizada and Grossberg (2001); printed p. 91
page_view: p. 94 (PDF) — bibliography, Raizada and Grossberg (2003) to Rolls (2005); printed p. 92
page_view: p. 95 (PDF) — bibliography, Rumelhart and McClelland (1982) to Sternberg (1978); printed p. 93
page_view: p. 96 (PDF) — bibliography tail, Sternberg (1978) to Zhang and Simon (1985); printed p. 94
page_view: p. 97 (PDF) — APPENDIX, A.1 membrane equation (1), A.2 conventions; printed p. 95
page_view: p. 98 (PDF) — A.2 end, A.3 equations (2) to (4), A.4 start; printed p. 96
page_view: p. 99 (PDF) — A.4 equations (5), A.5 equations (6), (7); printed p. 97
page_view: p. 100 (PDF) — A.5 eq. (8), A.6 equations (9) to (12); printed p. 98
page_view: p. 101 (PDF) — A.6 end, A.7 start, A.8 start; equations (13), (14); printed p. 99
page_view: p. 102 (PDF) — A.7 equations (15) to (17), A.8 equations (18); printed p. 100
page_view: p. 103 (PDF) — A.9 equations (19) to (21); printed p. 101

## Segment check

Counted: 21 numbered equations, (1) to (21), on PDF pages 97 to 103. Every one has a row. No parameter tables and no figures on these pages. Printed headings: APPENDIX and A.1 to A.9, all present. Page log: a line for each of PDF pages 91 to 103.

Checked against the page images: equations (1) to (21) (every term, sign, index and range), and parameters e = .05 and .2, F = 1.25 and 15, b = .7 and 2.3, the .165 threshold, the 1.2 and .8 exponents in eq. (10), and the 20/(10 + J) normalisation in eq. (5). The Figure 9g and Figure 12 references were checked against the sentences that cite them. The figures themselves are outside these pages and were not checked.

Corrected: the bibliography paragraph listed Averbeck et al. and Henson et al. (1996) as cited in the Appendix. Neither is cited on PDF pages 91 to 103, so both are removed from that list. Averbeck stays in the Relations list, where the note already places it in the figure captions.

Added: nothing. The note's equation rows, parameters and page log were already complete.
