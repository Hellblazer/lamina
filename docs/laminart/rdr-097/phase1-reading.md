## Phase 1: reading (ART-paqy.9)

Sources. The three papers were read from the T3 knowledge store, collection `knowledge__art-papers__voyage-context-3__v1`. Full text came from `store_get` and was searched locally. No PDF was opened and no DEVONthink page image was read in this pass.

- Raizada & Grossberg (2001), "Context-Sensitive Binding by the Laminar Circuits of V1 and V2" (T3 doc f2620cec). Catalog 1.12.354.
- Grossberg & Raizada (2000), "Contrast-sensitive perceptual grouping and object-based attention in the laminar circuits of primary visual cortex" (T3 doc 44cba608). Catalog 1.12.422.
- Grossberg & Williamson (2001), "A Neural Model of how Horizontal and Interlaminar Connections of Visual Cortex Develop into Adult Circuits that Carry Out Perceptual Grouping and Learning" (T3 doc dde32d02). Catalog 1.12.304.

The indexed text is a MinerU extraction with no page breaks, so it cannot carry page numbers. Page numbers below are the ones recorded in T2 `dyad_rdr/096-research-13`, which were read from page images in an earlier pass; they are marked (T2). Equation numbers are the papers' own. Kernel values (H, W+, W-, H_V2, the two-dimensional T+ and T- shapes) are figures and carry no numbers in the extracted text.

### Line-by-line differences, Grossberg & Raizada (2000) against Raizada & Grossberg (2001)

Each value below was checked against the extracted text of both papers unless the status column says otherwise.

| Quantity | G&R 2000 | R&G 2001 | Status |
|---|---|---|---|
| V21, V1 layer 6 feedback (2000 eq 15-16; 2001 eq 14-15) | 1.5 | 1 | Differs. 2000: "δC=0.25, α=0.5, φ=2.0, T=0.2, V21=1.5". 2001: "δC=0.25, α=0.5, φ=2.0, Γ=0.2, V21=1". |
| V12^6, V1 to V2 layer 6 | 1 | 1 | Agrees. |
| V12^4, V1 to V2 layer 4 (2000 eq 23; 2001 eq 23) | 2 | 5 | Differs. 2000: "V12^6=1, V12^4=2". 2001: "V12^6=1, V12^4=5". |
| λ, layer 2/3 excitation of z (2000 eq 20; 2001 eq 20) | 2.5 | 1.5 | Differs. 2000: "δz=0.125, δs=2.5, λ=2.5, ψ=0.5". 2001: "δz=0.0125, δs=2.5, λ=1.5, ψ=0.5, a23excit=3, a23inhib=0.5". |
| δz, layer 2/3 rate | 0.125 | 0.0125 | Differs. T2 notes this is a rate, and converged readouts do not change with it. |
| δs, ψ | 2.5, 0.5 | 2.5, 0.5 | Agrees. |
| δm, η+, η- (layer 4) | δm=0.01875, η+=2.1, η-=1.5 ("Parameters for layer 4 were", 2000 paragraph after eq 19) | δm=0.01875, η+=2.1, η-=1.5 (2001 eq 19 paragraph) | Agrees. Both papers print the same three values. |
| Layer 4 output, eq 17-19 | linear in W+ m (no sigmoid) | f(x)=μx^n/(ν^n+x^n), μ=2, ν=1.1, n=6 (2001 eq 16-19) | Form differs. 2000 eq 17: "−(y+1) Σ W+ m", no f. 2001 says it added the sigmoid: "the version of the model presented here extends that of Grossberg and Raizada (2000) by considering the complex mixture of pre- and post-synaptic factors". |
| Attention in layer 6 (eq 14-15 in 2001) | no att term | att term added | Form differs. 2001 states the att term is for attentional simulations and is zero otherwise. |
| Attention into layer 2/3 directly (2001 eq 20-21) | not present | a23excit=3, a23inhib=0.5 | Form differs. 2001: "the present model extends that presented in Grossberg and Raizada (2000) by considering the possibility that attentional feedback might enter layer 2/3 directly". |
| V1 T+ and T- (layer 2/3 disynaptic) | T11+=0.9032, T21+=0.1384, T12+=0.1282, T22+=0.8443; T11-=0.2719, T21-=0.0428, T12-=0.0388, T22-=0.2506 | same eight values | Agrees. 2000 prints T12- as "T_{11}^{-}=0.0388", a misprint of the label. |
| V2 T+ relative to V1 T+ | 0.625 | 0.625 | Agrees (both papers print the same ratio). |
| Kernel citation year for the self-organized kernels | "Grossberg and Williamson (1998)" | "Grossberg and Williamson (2000)" | Citation difference only. The G&W paper in T3 is dated 2001. |
| Attention in the simulations (inputs and peaks) | Roelfsema: I=0.31, peak 0.4; Reynolds: I=0.36, peak 0.17; Polat: V2 on | Fig 1 low/high I=0.1/0.6; Fig 4 I=0.08, peak 0.02; Fig 5 I=0.3, peak 0.02; sd 1.5 | Different simulations. Recorded because P6 (attention strength) is not in this reading. |

Printed differences in the circuit itself are the four values (V21, V12^4, λ, δz) and two form changes (the layer 4 sigmoid and the direct attention path), plus the attention term in layer 6. T2 096-research-13 also lists the 2000 eq 15 layer 6 form and the 2000 eq 20-21 forms; this pass confirmed the eq 15-21 forms in the extracted text but did not check every term of 2000 eq 20, 21 and 23 individually.

### T+ derivation, Grossberg & Williamson (2001)

Grossberg & Williamson do not print a formula or value for V2's T+. Their only T+ equation is the learning law, eq 35: "T+ hereby tracks the activity τΣ_pqR H F(z_pqR, Γ) of the target pyramidal cell's apical dendrites, which is derived from layer 2/3 horizontal excitatory connections." The equation itself is

    (1/δW) d/dt T+_rijk = s_ijr [ τ Σ_pqR H_pqRijk F(z_pqR, Γ) − T+_rijk ]   (eq 35)

At equilibrium T+ equals τ times the horizontal sum. The equation is gated by the presynaptic interneuron: "both types of inhibitory weights track their postsynaptic activities at a rate proportional to their presynaptic inhibitory interneuron signal, s_ijr". T+ and T- are single-pixel kernels: "These weights have only two spatial indices because they are short-range interactions whose spatial extent is limited to a single hypercolumn". The developmental parameter list gives "δW=1.0, C3=6.0, ... H_range=11 ... τ=1.5" (Parameters for the Developmental Equations). That is the only numeric τ in the paper's text.

The analyses are restricted to V1. The text says "Model analyses will be restricted to cortical area V1" and, for V2, "We therefore assume that similar developmental processes may be operative in both V1 and V2." Grossberg & Williamson print no V2 T+ value and no V2/V1 ratio.

The value the paper's own law implies for V2 is therefore not a single number. Under eq 35, T+ tracks τ times the H-weighted activity of the pyramidal cells it sits under. Its size depends on the activity of the network, so a value for V2 would come from running the network, not from the formula. The 0.625 ratio is printed in R&G 2000 and R&G 2001 without a derivation. The string "0.625" does not appear in the Grossberg & Williamson text. The paper's training grid is "N=30" ("During training, N=30"), and no V2 grid is stated.

### Boundary, V2 T+, and H_V2 in the printed text

Grid boundary. Not found in the indexed text of any of the three papers. A search for lattice, grid, padding, zero-padding, boundary condition, edges of, and ends of returned only conceptual hits (a "grid of dots" in the grouping discussion, and ends of a line in the attention discussion). The Fig 4 and Fig 5 captions in R&G 2001 say nothing about the grid. G&W give four reach figures, none of them a grid statement. H_range=11 is a parameter that "determines the spatial extent in which the growth of horizontal connections is possible", and eq 32 gives D<H_range/2, so H_range is a diameter. W_range=7 appears in eq 39 as D<W_range/2. The horizontal connections "grew to a length of nine iso-orientation columns". The Fig 6 caption gives "four hypercolumns away from the source cell, which is the maximal extent of model horizontal projections".

V2 T+. R&G 2001, in the self-organized kernels paragraph: "T+ in V2 was 0.625 times the value of T+ in V1." (p. 26 per RDR-097 line 107; the page is not recorded in T2 096-research-13). R&G 2000 has the same sentence in the same paragraph. The same two papers also print, after eq 23: "All other equations and parameters for V2 are exactly the same as for the corresponding layers of V1, except that the length of the V2 bipole kernel, H^V2, is greater than that of V1". Read literally, that second sentence sets V2 T+ equal to V1 T+, and the first sets it to 0.625 times V1. The text is internally inconsistent about V2 T+. Neither paper gives a second V2 value or a reason for the ratio. This reading does not rule on which sentence governs; that is for Phase 2.

H_V2. R&G 2001, after eq 23: "the length of the V2 bipole kernel, H^V2, is greater than that of V1, reflecting the fact that intrinsic horizontal connections have a longer range in V2 than in V1 (Amir et al., 1993)". The V2 kernels are "shown in Figure 8b", an image. R&G 2000 says the same in its parallel paragraph and shows the kernels in Fig 11b. Neither prints a numeric scale for H_V2 or a magnitude. Scope: the extracted text prints no numeric scale. T2 dyad_rdr/096-research-13 (e) records the 2000 paper's colour bars (G&R 2000 Figs 10-11) as 0 to 0.6 for H_V2 and 0 to 0.8 for H. T2 dyad_rdr/095-phase0 records the 2001 paper's (R&G 2001 Fig 8), fitted from tick-label positions, as H [0, 0.9005] and H_V2 [0, 0.6503]. These are colour-bar ranges of figures, not kernel scales.

G&W on T+ sensitivity, V1 developmental network (Fig 13, bottom): "If the T+ inhibitory kernel (see equation 26) is reduced by 30%, the unsupported cell remains subthreshold. If T+ is reduced by 50%, then the cell becomes suprathreshold, but stabilizes at a low firing rate, and so the bipole property is partially retained. If T+ is reduced by 60%, then the cell becomes more active, and the bipole property is completely lost." This is a V1 developmental test, not a V2 scale, and its equation number (26) is G&W's own.

### Per-setting support

Each row is a Phase 2 setting. "Inside the printed values" asks whether the setting lies within what the two papers print. "Text support" asks whether the text gives a reason for the setting. The reading decides nothing by itself.

| Setting | Inside the printed values? | Text support | Citation |
|---|---|---|---|
| V2 T+ scale 0.7 | No. Neither sentence prints 0.7. | Two sentences in tension. The "exactly the same" sentence after eq 23 gives equality, which is 1.0. The "0.625 times" sentence gives 0.625, which is not 0.7, 0.8, 0.9 or 1.0. Neither paper gives a reason to prefer one sentence over the other. | R&G 2001 after eq 23 and the self-organized kernels paragraph (p. 26 per the RDR text, not in T2); R&G 2000 same passages. |
| V2 T+ scale 0.8 | No. Neither sentence prints 0.8. | As the 0.7 row. G&W eq 35 gives no V2 value to select a scale. | As above; G&W eq 35. |
| V2 T+ scale 0.9 | No. Neither sentence prints 0.9. | As the 0.7 row. | As above. |
| V2 T+ scale 1.0 | Printed by one sentence and contradicted by the other. The "exactly the same" sentence gives equality (1.0); the "0.625 times" sentence gives 0.625. The text does not rule on which governs. | As the 0.7 row. The "exactly the same" sentence is the only printed text that gives equality, and it sits beside the 0.625 sentence. | As above. |
| H_V2 scale 0.9 | Cannot be decided from the extracted text, which prints no numeric scale. The figure's colour bar carries one (T2 095-phase0: H_V2 [0, 0.6503] against H [0, 0.9005], R&G 2001 Fig 8). | The text says only that H_V2 is longer range than H. Nothing supports a magnitude change. | R&G 2001 after eq 23, Fig 8b; R&G 2000 parallel paragraph, Fig 11b. |
| H_V2 scale 0.8 | As above. | As above. | As above. |
| H_V2 scale 0.7 | As above. | As above. | As above. |
| Reflecting grid boundary | Not stated. No boundary condition is printed in any of the three papers. | Not found in the indexed text. | Searched in all three papers; see the grid boundary note above. |
| V12^4 = 2 | Yes in G&R 2000 ("V12^4=2"). No in R&G 2001, which prints 5. | The 2000 paper prints 2 for its own circuit. The 2001 paper prints 5 and says "The simulations presented in this paper all used the same set of network parameters." It names no change to V12^4 (T2 096-research-13). | G&R 2000 forward projection paragraph (T2: p. 1430); R&G 2001 forward projection paragraph after eq 23 (T2: p. 25). |
| Symmetrised W | Not stated. The W kernels are figures. The 2001 text calls W+ "a linearly scaled version of a self-organized 6-to-4 inhibitory kernel", and, for the layer 4 kernel, "approximately Gaussian". | Mirror symmetry is not stated. The Fig 7 caption (2001) says the horizontally oriented kernels "are the same, but rotated by ninety degrees" as the vertical ones, which is a rotation statement and not a mirror statement. "even-symmetric" in both papers refers to simple-cell receptive fields. | R&G 2001 layer 4 paragraph (eq 17-19) and Fig 7 caption; R&G 2000 layer 4 paragraph and Fig 10 caption (its "approximately Gaussian" sentence; equation number not checked). |

### P7: does the 2000 circuit differ enough to port?

The 2000 and 2001 papers print different forms and four different values, yet the 2001 paper describes the earlier model as differing in two respects only. In the 2001 paper: "In our previous paper (Grossberg & Raizada, 2000), we presented simulations of the earlier version of this model, which differed from the present one only in lacking the direct attentional connections into layer 2/3, and the layer 6 → 4 inhibitory signal function." It adds: "the exact quantitative behavior is not identical, due to the addition of the new circuitry." The four printed differences are V21 (1.5 against 1), V12^4 (2 against 5), λ (2.5 against 1.5) and δz (0.125 against 0.0125). The 2001 text names none of them as changed (T2 096-research-13). In the 2000 paper's V1-only runs the V21 term multiplies attention, not V2's output: "In attentional simulations where only the V1 part of the complete V1/V2 network is simulated, the corticocortical feedback term, x^V2, is replaced by a two-dimensional Gaussian spread of attentional signals" (G&R 2000). So V21 = 1.5 there scales the attention input as well. So the printed values conflict with the 2001 paper's own account of what changed. Either the 2000 values belong to a different model, or the word "only" is loose; the text does not settle which. The 2000 paper says "The full network with V2 as well as V1 was used only for the Polat simulations", and the Polat simulation is contrast-dependent grouping of Gabor patches. The 2001 Fig 1 crossover follows Kapadia et al. (1998). The text does not tie the 2000 V2 run to the 2001 Fig 1, and it does not report whether that V2 run ran away. The candidate-port sentence therefore stands only as a test of the four printed value differences: a port of the 2000 values answers whether they are the operative ones. It does not claim that the 2000 circuit is a different model that behaves better.

### Not covered by the indexed text

- Page numbers for any value beyond those in T2 096-research-13.
- Every kernel value. H, W+, W-, H_V2, and the two-dimensional T+ and T- shapes are figures.
- Whether the W kernels are symmetric, and where the digitized one-grey-level asymmetry comes from. The papers do not state it.
- The grid size and boundary used for Figs 1, 4 and 5. The papers state none.
- The 2000 paper's eq 23 form, which this pass did not check term by term.
- The LGN parameters of the 2001 appendix, which are not tabulated here.
- The meaning of the 2000 paper's attention inputs (Roelfsema I=0.31, peak 0.4; Reynolds I=0.36, peak 0.17) for P6. They are recorded above and not read against P6.
- Whether the 2000 paper's V2 run on the Polat simulation ran away. The text does not report it.
