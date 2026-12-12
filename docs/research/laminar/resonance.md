# Resonance, reset and transfer across the models

Resonance here means a state in which a bottom-up pattern and a top-down expectation agree and reinforce one another, so that the match is held and can be learned. Reset is the removal of an active state when the match fails. Transfer is the handing of control from an early winner to a later one when later input supports the later one. The models differ on all three, and the printed circuits show less of them than their prose claims. Where this file says a claim was demonstrated, the source is a figure or a measured run. Where it says proposed, the source is prose only.

Claim tags follow the synthesis README: printed, measured, inferred. T1 note ids are cited as they appear in scratch. Where a model was not checked in T3 for this file, the file says so.

## Summary

| Model | What resonates with what | How resonance is reached | Reset | Transfer | Timescale | Demonstrated or proposed |
| --- | --- | --- | --- | --- | --- | --- |
| ART (Grossberg's classic adaptive resonance) | Bottom-up input and a top-down learned template | Match above a vigilance threshold | Mismatch reset on vigilance failure | none | not checked here | Not checked in T3 for this file. The T1 notes do not give classic ART's equations. |
| ARTWORD (Grossberg and Myers 2000, via T1 30777f67) | Item chunks and a top-down chunk expectation | Chunk input above threshold, then top-down gate | Habituative collapse only; an arousal reset is proposed | Demonstrated: resonant transfer from a prefix chunk to a longer chunk (GM00 section 6.3, Fig 12) | Resonance builds over 100 to 200 ms (GM00 Fig 11A); gate Gamma sets the window | Transfer demonstrated; arousal reset proposed only (GM00 section 3) |
| ARTPHONE (Grossberg, Boardman and Cohen 1997, via T1 30777f67) | Phone chunks with a resonant boost | Resonance enables a category to win the competition | Later inputs suppress mismatching prior activations through the on-centre off-surround (GBC97) | Demonstrated only for one and two chunk cases | About 40 ms for a single phone boost (GBC97 Fig 10, measured by the figure); chunks integrate more slowly than items | Resonance demonstrated for one and two chunks; transfer is proposed |
| cARTWORD (`circuits/cartword.md`) | Item chunks, working memory and list chunks (upper area) | Gate G^(L) opens the feedback into layer 6 once a list chunk passes gamma_L = 0.2 | Habituative gates Z (eqs 18, 19) prevent perseveration (printed); no reset term is printed | None demonstrated; no transfer route in the print (84cef179) | Working memory and chunks slower than items (GK11 Sec III E, proposed; no number) | Resonance (chunk to item feedback) printed. Transfer and reset are not in the print |
| LIST PARSE (`circuits/list-parse.md`) | Working memory (layers 6 and 4) and list chunks (2/3) through the outstar read-back | The top-down sum f1(C_j) M_ji in eq 3 feeds layer 6; the list chunk, once above threshold, reads back its list | No reset in the cognitive circuit; the motor side has a reset R (eq 21) | Not in the print. The chunk that performs a list is held by the X-Y loop | The motor integrators A and B (eqs 19, 20) set the performance time | Read-back printed; its learned strength is not printed (a2 has no value) |
| KG14 field (`circuits/kg14.md`) | Working memory cells (x, y) and chunk cells c_j | Instar weights W_ij learned from the committed chunk (eq 12) | Supervised reset R_j (eq 11, printed as algorithmic) | Not demonstrated | Not printed; alpha = .001 is printed (Sec 7.2) | Learning search reset shown (masking-field record Fig 13: resets at 7, then 3, then 1); transfer not shown |
| SMART (`circuits/smart.md`) | Bottom-up thalamic and top-down cortical expectation, synchronised by gamma | Match between bottom-up and top-down activity that synchronises cells across areas | Mismatch-driven nonspecific burst from the nonspecific thalamus resets the cortex (printed, 2.7) | Not in the text | Gamma-band synchrony (printed in the paper's Methods) | Spiking; the match is printed at cell level (eqs 1 to 33). No rate equation for resonance |
| LAMINART attention (`circuits/laminart.md`) | Layer 6 top-down feedback and layer 2/3 grouping, binding a contour to an attended object | Attention term (att) added to layer 6 and layer 2/3 inputs (eq 15, printed); the layer 6 to layer 4 path | None printed | Not in the paper | Not printed | Attention runs measured in lamina's C3 test (`docs/laminart/README.md`); the capability bar, C2b included, is met at K = 2 |

## The mechanisms in more detail

### ART and the match

Classic ART's resonance is a match of bottom-up input to a learned top-down template above a vigilance threshold. The T1 notes here do not give its equations, and T3 was not searched for them in this file. The claim that a mismatch resets the search is the published one and is not checked in this synthesis. The ART Matching Rule appears in the 2021 canonical paper as one of the four processes that laminar cortex performs (`circuits/canonical-laminar-circuit.md`, Capability). Treat ART's own equations as unchecked here.

### ARTWORD: resonant transfer

ARTWORD is Grossberg and Myers 2000, and its resonance is the top-down gate of an item chunk. The chunk in the T1 note's claims is a prefix chunk (GRAY, for a shorter list) that a longer chunk (GREAT) can overtake.

Demonstrated (printed simulation, GM00 section 6.3, Fig 12, per T1 30777f67 claim 14): a /t/ after 60 ms of silence arrives too early and the GRAY chunk wins. At 65 to 70 ms GREAT wins, because GRAY's transmitter has depleted (eq A5). At 75 ms GRAY wins again. The paper states that "a slower integration rate Gamma will permit GREAT to resonate if longer delay intervenes." The window of reversibility is set by habituation and Gamma.

GM00 sets a higher top-down threshold for the longer chunk (gamma_GREAT 0.14 against gamma_GRAY 0.12) to block a cascade of resonances (T1 30777f67, claim 3).

Proposed only: a mismatch reset in which new input drives chunk activity to zero through an "arousal burst" (GM00 section 3). GM00's equations A1 to A5 contain no orienting term, and the simulations use habituative collapse only (T1 30777f67, claim 16).

### ARTPHONE: the boost

ARTPHONE is GBC97 (Grossberg, Boardman and Cohen 1997, variable-rate speech categorization). Its resonance is a boost to a phone category, timed by Fig 10 at about 40 ms for a single phone. The constraint that the chunk rate is slower than the item rate (delta less than alpha) is printed (T1 30777f67, claim 11). The claim that chunks win through resonance is marked proposed in the note (claim 10). It is demonstrated for one-chunk and two-chunk cases only.

### cARTWORD: the print has no transfer route

cARTWORD's only chunk-specific habituation is the self term Z^L (eq 19). The item gate Z^XL (eq 18) is shared by every chunk that reads the same item, so no top-down path from a chunk is gated per chunk (T1 84cef179, reading of ARTWORD's transfer: habituation "in the pathways that lead to and from" the first chunk, T3 ee571063 and 769f9fd6).

The probe in 84cef179 ran 36 conditions: three readings (D, A, P), four scalings of the Z^L constants (0.5, 1, 2, 4), and three final-item onsets (100, 130, 160 ms). In all 36 the word chunk never overtook a rival that led at the final onset, and the restored count was exactly 100 minus the rival-lead count. Running Z^L down removes the rival's self term, but the rival held itself through its own bottom-up support from the items it had restored by top-down. Its masking hysteresis (the word chunk is negative, so it masks nothing) kept the word chunk from climbing. By 400 ms the word chunk's bottom-up value exceeded the rival's, but the negative word chunk still could not rise (84cef179).

The probe's finding is measured. The reading that the print has no transfer route is inferred from the equations, and 84cef179 labels it as the print's property, not lamina's.

The coin flip bears on transfer. The random-noise tie is the printed circuit's own prediction (30777f67, 960fc9ad): the printed equations commit to a rival on the larger noise draw. It is also a miss against the paper (d98a3bfd, point 5), because the circuit commits 10 to 30 ms before the final item reaches the chunks, and the paper reports restoration under that noise. The stimulus is unambiguous. The theory's remedy is the transfer that ARTWORD shows, habituation in each chunk's own bottom-up and top-down pathways, and the print has no such route (84cef179). Bead lamina-uii holds the design.

### KG14: the learning reset

KG14 has a reset, but only in learning. The masking-field record (`docs/masking-field`) and the design note (T2 `lamina/design-list-store-recall`) record that resets fire during the search for a chunk: at a learning run, the search resets chunks 7, then 3, then 1, and then stops (the record's Fig 13 entry, per T1 30777f67's note on KG14). The reset is algorithmic in the print (eq 11, R_j, supervised; the paper's Sec 6.2.6 refers to ART for a dynamic version). Its dynamic form is not in the paper's text.

Not demonstrated: any transfer within KG14's perception runs. The commitment gate that the T2 design note relies on (one winning chunk per list) is lamina's construction, not a printed term, and the survey was right to say so.

### LIST PARSE: the read-back loop

LIST PARSE has no reset in its cognitive circuit. Its resonance is the X-Y loop: layer 4 excites layer 6 through e [Y]^+, and layer 6 excites layer 4 through b [X]^+ (eqs 2, 3). The read-back from a list chunk enters layer 6 as f1(C_j) M_ji. The T2 design note found that once a cue leaves, the cued chunk falls below the knee of f1 and the X-Y loop holds the list, so the read-back order is kept until V_m releases the gate (design note finding 6). The print is silent on chunk activity during recall.

The motor side has a reset: eq 21 gives dR/dt = -R + V_m + 10(B - A). It is printed and was not tested in this file.

### SMART: resonance without rates

SMART (Grossberg and Versace 2008) is a thalamocortical match model for visual categories. The paper's resonance is a bottom-up feature match against a top-down expectation, synchronised by gamma-band oscillations, and its mismatch reset is a nonspecific thalamic burst (printed, 2.7). Its equations are cell-level and spiking (eqs 1 to 33), with no layer-level rate equation. The T1 summary (2ac896d0) ranked SMART first as a list-chunk resonance model. The paper has no list content, and the survey did not rank it (agent B's report on the SMART file).

### LAMINART attention

LAMINART's attention is an added input, not a resonance. The attention term (att) enters the layer 6 and layer 2/3 inputs in eq 15 (printed). The layer 6 to layer 4 path is the modulatory or driving path already discussed in layer-roles.md. The 2021 paper treats the top-down on-centre as modulatory and argues that a suppressive top-down signal, as in the predictive-coding reading, is not what the on-centre does (`circuits/canonical-laminar-circuit.md`, Capability). lamina measures attention as test C3 (`docs/laminart/README.md`), not as a resonance time constant.

## Demonstrated against proposed

Demonstrated, in a printed simulation or a lamina measurement:

- Resonant transfer from a prefix chunk to a longer chunk in ARTWORD (GM00 Fig 12, printed).
- Resonance time of about 100 to 200 ms for a chunk in ARTWORD (GM00 Fig 11A, printed).
- Resonance boost of about 40 ms for one phone in ARTPHONE (GBC97 Fig 10, printed, read from the figure).
- Habituative gates prevent perseveration in cARTWORD (printed as a role; the paper states no other role).
- The cARTWORD coin flip under random noise, the rival held by its own support, and no transfer in 36 conditions (lamina measurement, 84cef179, and the audit passes in 960fc9ad and d98a3bfd). The event readout of lamina-d21 is the one in force.
- The KG14 learning-search reset (masking-field record, Fig 13).

Proposed in prose only, not shown in a printed simulation:

- An arousal reset that clears chunk activity on mismatch (GM00 section 3; no equation).
- Gated-dipole reset from nonspecific arousal in cARTWORD-like circuits (CMRB chapters and Grossberg 2021, cited in T1 30777f67 claim 17; not in GK11, GM00 or KG14's perception runs).
- A time scale for the cARTWORD resonance window (GK11 Sec III E, no number).
- The statement that the theory's own choice regime decides the coin flip under symmetric noise (T1 30777f67 claims 19, 20; the claim is derived, not simulated).

## Open questions for resonance

1. Whether a higher output threshold for chunks or an orienting reset reverses a choice made on noise before the final item arrives at 100 ms. The eq 19 gate was run: scaling its rates from 0.5 to 4 gave no transfer in 36 conditions (84cef179). The other two levers were not run (30777f67, "Open").
2. Whether per-chunk habituative gates on each chunk's own pathways, the mechanism of ARTWORD's transfer, give transfer in cARTWORD or on the KG14 field (lamina-uii).
3. Whether KG14 needs a transfer route at all. Its perception runs do not show one, and the list store and recall build (bar met, c484ad6) works without one, because the chunk is cued directly with working memory empty. The question matters for recognition from items, not for recall from the chunk.
4. Whether SMART's gamma-band synchrony is needed in lamina's rate kit, or whether a rate version of the match suffices. Not decided.
5. Classic ART's equations, and whether the vigilance match in ART is the same as ARTWORD's gate. Not checked here.
