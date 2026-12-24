# cARTWORD (Grossberg and Kazerounian 2011)

Status: equations printed in T3 (eqs 2 to 20 carry tags in the T3 text; eq 1, the membrane equation, is printed but has no tag in that extraction). lamina: built ([`cortical.cartword`](https://github.com/Hellblazer/lamina/tree/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/cartword); record in [docs/cartword](../../../cartword/README.md)).

## Papers and tumblers

The main paper is Grossberg, S. and Kazerounian, S. (2011), "Laminar cortical dynamics of conscious speech perception: a neural model of phonemic restoration using subsequent context in noise", Journal of the Acoustical Society of America (JASA) 130(1), 440-460, doi [10.1121/1.3589258](https://doi.org/10.1121/1.3589258). Catalog author and year are present. The full text I read is the indexed copy (117 chunks, collection knowledge__art-papers__voyage-context-3__v1). Two other chunks of the same paper (eq 4, and the list-chunk section) also come back from search.

The companion had a defect, since fixed ([`sources.md`](../sources.md#catalog-defects)): the companion's catalog entry was titled "Phonemic restoration: A subsequence cued resonance model", with no author and no year. Its file is a different paper: Grossberg, S. and Kazerounian, S. (2016), "Phoneme restoration and empirical coverage of Interactive Activation and Adaptive Resonance models of human speech processing", JASA, doi [10.1121/1.4946760](https://doi.org/10.1121/1.4946760), a reply to [Magnuson (2015)](https://doi.org/10.1121/1.4904543). The indexed copy has 127 chunks. I read its title block and abstract only. The survey described the companion as a subsequence-cue model; that description rests on the catalog title, and the text under the title does not support it.

## Capability

The paper's claims, as this file uses them. A list of items, such as 1-2-3 or 1-4-5, activates its own list chunk (a unit that codes one ordered sequence) over the single-item chunks and over a rival word that shares the first item. When the middle item is replaced by noise and the final item is present, the missing middle item is perceived. The paper says this restoration is "entirely due to the future context" that the final item supplies (Fig 7, the 1-4-5 presentation, as recorded in the [capability record](../../../cartword/capability/README.md); not re-read here). No restoration occurs under silence. Two words that share a prefix restore different middle items (the backward effect). The paper's Figs 6 and 7 use random per-step noise, as its Sec IV D1 states (as recorded in the [capability record](../../../cartword/capability/README.md); not re-read here). Its Fig 5 gives the final-onset boundary at about 100 ms.

lamina's capability record ([`docs/cartword/capability/README.md`](../../../cartword/capability/README.md), lamina-1eg, revised through lamina-d21 on 2026-12-12) scores three readings: D, the default since 2026-12-12 (the printed circuit with the prose form of the eq 17 self term and input amplitude 0.1); A, the default before that (a figure-fitted reading); and P, the literal print. At D the record reports:

- Word chunking (W1), restoration under the paper's deterministic one-fifth noise (W2a-D), the backward effect under deterministic noise (W3-D), no restoration under silence (W2b), and boundedness (W4a) hold. W2a-D and W3-D also hold at P, and at A they hold on 331 of 350 and 194 of 200 pairs.
- Restoration and the backward effect under the paper's random noise (W2a-R, W3-R) do not hold: 31 of 50 pairs at D, and 0 of 25 for the backward effect. The record calls these properties of the print. The winner flips when the rival's middle item gets 1e-5 to 1e-4 more noise, at every reading and at half the time step.
- The word chunk drives the resonance under silence (W2c), scored by the final-onset time up to which it still does: 124 ms at D, 102 ms at A, 120 ms at P, against the paper's 100 ms. An earlier pass proportion (366 of 400) came from the harness's own timing jitter, and the audits below replaced it.
- W4b (noise alone makes no chunk) is lamina's own check, outside the paper's claims. W4c is a regression pin that passes by construction.
- Digitized figures: at reading A, the probe's `expected.tsv` and `out/ungated.tsv` put all 163 digitized quantities within tolerance. At the printed readings, 34 of the 60 quantities in `expected.tsv` pass ([`docs/cartword/README.md`](../../../cartword/README.md)).

The T1 audit notes of 2026-12-12 bear on this record:

- The second audit ([capability record](../../../cartword/capability/README.md), lines 13, 301-302, 308-310) finds that the W2c pass proportion was the distribution function of the harness's jitter at the model's boundary. It finds the W2a and W3 readout reads the largest chunk at 600 ms, which is a measurement artifact: under an event readout, A goes from 28 to 48 of 100 restored, and D and P stay at 51. It calls W2a-R and W3-R properties of the print (flip threshold near 3e-5, confirmed by a double-precision probe), and says the paper's Figs 6 and 7 look like symmetric-noise runs, with the two chunk traces mirroring each other to about 5e-4.
- The independent second pass ([capability record](../../../cartword/capability/README.md), lines 169 and 277) gets the same readout result. It finds the README's mechanism wrong: the 20 "singleton winners" at A are rival singletons, not the final item's own. It finds the stimulus is not ambiguous by design, and that the circuit commits 10 to 30 ms before the final item reaches the chunks. It also finds the kit agrees term by term with eqs 4 to 20, and a batch of three random trials equals the same trials run singly, bit for bit.
- The transfer probe ([capability record, transfer section](../../../cartword/capability/README.md#transfer-probe-no-resonant-transfer-in-36-conditions)) finds no resonant transfer in 36 conditions: three readings, four scales of the rival's habituation gate Z^L (its eps, lambda and mu scaled by 0.5, 1, 2 and 4), and three final onsets. The rival chunk holds itself through its own bottom-up support, not through the self term that the gate runs down. It calls this a property of the print.

The random-noise coin flip is both things the notes call it. The printed equations under the stated per-step noise commit to one rival or the other on whichever has the larger noise at the onset, so the flip is a property of the print ([theory section](../resonance.md#what-holds-list-chunk-competition-open); [capability record](../../../cartword/capability/README.md)). The paper reports restoration under that noise, and the printed model does not give it, so it is also a miss against the paper's claim (the independent second pass, point 5). The stimulus is unambiguous: the final item decides the word, and the circuit has committed 10 to 30 ms before it arrives. The record says the same ([`docs/cartword/capability/README.md`](../../../cartword/capability/README.md), "W2a-R and W3-R as properties of the print"). Since lamina-d21 ([f5805b3](https://github.com/Hellblazer/lamina/commit/f5805b3)) W1, W2a and W3 read the event readout in the code ([`CartwordCapability`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/test/java/com/hellblazer/lamina/cortical/cartword/CartwordCapability.java)) and the capability README: the word's chunk is the largest and above gamma_L while the final item's percept is above 0.5. The 600 ms readout in the two audits is the earlier one. At reading A the 20 end-of-run singletons are all items of the rival word.

## Layer and pathway structure

The paper has two areas. The lower area is acoustic. The upper area holds working memory and list chunks. Each area has three cortical layers. [`CartwordCircuit`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/cartword/CartwordCircuit.java)'s javadoc maps them in the same way the paper's text describes them.

Lower area:

- Layer 6, F_i: acoustic feature cells, a shunting recurrent on-center off-surround network (eq 4). Its inputs are the acoustic input I_i, the layer 4 signal b E_i, positive feedback from the item chunks, and top-down feedback from Y, which the gate G^(L) opens.
- Layer 4, E_i: acoustic feature detectors, excited by I_i and by F_i through the habituative gate Z^(F,E) (eqs 8, 9). They drive the item chunks through Z^(E,I) (eqs 10, 11).
- Layer 2/3, C_i^(I): auditory item chunks, compressed item categories (eq 10). Their self-excitation runs through f2 (eq 10, with f2 of eq 12).

Upper area:

- Layer 6, Y_i: working memory cells. Excitation comes from the item chunks through the gate Z^(I,Y) (eqs 13, 14), from layer 4 as d X_i with d = 0.7, and from a top-down read-out of the list chunks, the outstar M_ji gated by H(Y_i) (eq 13).
- Layer 4, X_i: working memory cells, excited by the item chunks through Z^(I,X) (eqs 15, 16) and by Y_i (e Y_i). They inhibit one another in an off-surround (eq 15), which sets the primacy gradient.
- Layer 2/3, C_J^(L): list chunks, a masking field. A masking field is a recurrent on-center off-surround network whose cells respond selectively to sequences of different lengths. Bottom-up input comes from X_i through the printed weights W_ij, normalised by 1/|J| and gated by Z^(X,L) (eqs 17, 18). Self-excitation |J| f2 comes through Z^(L) (eqs 17, 19). Inhibition from the other chunks passes through g and is shunted by C + 1 (eqs 17, 20).

The gate G^(L) (eq 6) is a Heaviside on the summed list-chunk activity above threshold gamma_L. It opens the feedback from the list chunks into the lower layer 6 (F in eq 4).

The printed weights (text, p. 455) are 0.1 on the diagonal for items 1 to 5. Chunk 6 receives W_16 = 0.15, W_26 = 0.1 and W_36 = 0.05. Chunk 7 receives W_17 = 0.15, W_47 = 0.1 and W_57 = 0.05. The paper does not print a table that names chunks 6 and 7 as 1-2-3 and 1-4-5. The transcription reads the names from the figure captions and the weight pattern.

## Equations

Each equation's status, checked against the T3 text of the paper for eqs 13 to 20 this session. Eqs 2 to 12 are in the transcription ([`docs/cartword/transcription.md`](../../../cartword/transcription.md)) and the T3 tags run from 2 to 20.

- Eq 1: membrane equation with reversal potentials. Not tagged in T3; constants not given.
- Eq 2: steady-state voltage. Eq 3: shunting form dx/dt = -A x + (B - x) P - (x + C) Q, with no formulas given for A, P or Q.
- Eqs 4 to 7: F_i (layer 6 feature cells), G^(L) (the gate, eq 6), f1 (eq 5), Z^(Y,F) (eq 7).
- Eqs 8 to 12: E_i, Z^(F,E), C_i^(I), Z^(E,I), f2 (eq 12).
- Eqs 13 to 16: Y_i, Z^(I,Y), X_i, Z^(I,X).
- Eqs 17 to 20: C_J^(L), Z^(X,L), Z^(L), g.

Garbling and ambiguity in the printed text, each checked against T3:

- Eq 14: the left side is Z^(I,Y) and the right side is Z^(I,X). The T3 text prints the same mismatch. The transcription reads it as a typo for Z^(I,Y) on both sides.
- Eq 17: the sum over i in the bottom-up term is not printed. The self term is printed as |J| f2(C_J Z_j). The prose on p. 455 writes it as |J| f2(C_J) Z_j. The paper disagrees with itself. The printed form is reading P. The prose form is lamina's default (D).
- Eq 17 left side is printed as 0.5 dC/dt; the paper does not explain the factor.
- Eq 13: "d X_i" is the product of d = 0.7 and X_i, not a derivative.
- Eqs 13 and 17: the indices of M_ji and W_ij are not summed in print. Eq 6's sum over j has no range.
- Eqs 11 and 16: E_i and C_i enter without the rectifier [.]^+ that eqs 7 and 9 apply. Eqs 14 and 19 print raw C with square brackets only as grouping. The T3 text and the transcription agree on this.
- Eqs 5, 12 and 20: the constants print as 0.01^2, 1^2 and 0.2^2.

## Parameters

Values as printed in the paper, with the source of each.

- Habituative gates: epsilon 0.01, lambda 0.1, mu 3 (text, p. 453; every gate uses them).
- Thresholds: gamma_I 0.5 and gamma_Y 0.5 (text, p. 452); gamma_L 0.2 (text, pp. 452, 454); gamma_F 0.65 (text, eq 9).
- Eq 4: b 0.2 (text); the printed 3 and 4 coefficients.
- Passive decay of 0.1 in eqs 4, 8, 10, 13, 15 and 17 (printed). Eq 3 uses A, which has no value.
- Input and feedback: e 0.05 and 2e 0.1 (text, pp. 453 to 454); Psi 0.125 (eq 10, text); d 0.7 and eta 8 (eq 13, text).
- Eq 15: 1.25 (printed). Eq 17: 70 and the 0.5 on the left side (printed).
- Signal functions: f1 half-saturation 0.01, f2 half-saturation 1, g half-saturation 0.2 (printed).

Not given in the paper: A, B and C in eq 3 (sign constraints only); C_m, E_excit, E_inhib, E_leak and gamma_leak (eqs 1 and 2); initial conditions; integration method; step size ("at each time step", p. 449, with no value); noise amplitude and seed; the time unit (the figure axes read msec); and the input amplitude (the figure axes read 0.1).

lamina's readings fill the gaps. The time unit is 10 ms per unit (OR-1), chosen by lamina's probe, which fits the six percept events of Fig 3 with a mean absolute error of 0.60 ms. The Euler step is 0.0025 units (OR-4). The input amplitude is 0.1 at D, from the figure axes (OR-2), and 0.05 at A, which was fitted to the digitized figures.

## Literature check on the Z^L gate (2026-12-06)

The companion's body was read, not only its title block. Magnuson (2015, JASA 137(3):1481) does not reimplement cARTWORD. He runs TRACE in jTRACE (Strauss et al. 2007), says cARTWORD has only been implemented with small phoneme and lexical inventories, and asks Grossberg and Kazerounian to run a scaled-up cARTWORD. He gives no Z^L equation, rate constant or input amplitude for it. The 2016 reply (JASA, doi 10.1121/1.4946760) recreates TRACE Figs 4 and 12 and gives no cARTWORD equations, Z law, input amplitude or code. Grossberg, Boardman and Cohen (1997, T3 e520244e) write the gates as dz/dt = zeta(1 - z) - h(x) z with h = lambda x + mu x^2, Fig 10 values zeta 0.1, lambda 0.1, mu 2, RK4 step 0.1, and an input of "fixed amplitude and duration" with no number. Across the 2011 text, the 2014 Frontiers paper (whose list-chunk self term carries no habituative gate) and the 1997 paper, no source gives a Z^L that depletes about five times slower than eq 19 prints, or a drive of f2([C]+). The dissertation's full text is restricted. No code was found on GitHub, ModelDB or OSF.

## Authors' code

None found. T3 has no code for cARTWORD. The lab software page is not archived ([corpus-fill note](../sources.md#corpus-gaps-still-open)). The authors' TELOS and Hong and Grossberg mirrors in the local mirror are other models.

## lamina status and records

Built: [`cortical.cartword`](https://github.com/Hellblazer/lamina/tree/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/cartword). [`CartwordCircuit`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/cartword/CartwordCircuit.java) assembles eqs 4 to 20 from the kit's layers and pathways, with `Layer6`, `Layer4` and `Layer23` for the three layers of each area. [`CartwordProtocol`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/cartword/CartwordProtocol.java) runs the figure protocols. [`UpperParams`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/cartword/UpperParams.java), [`LowerParams`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/cartword/LowerParams.java) and [`GateParams`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/cartword/GateParams.java) hold the constants, and [`Departures`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/cartword/Departures.java) lists each departure from the print.

Records in [`docs/cartword`](../../../cartword/README.md): [`README.md`](../../../cartword/README.md) (the artifacts); [`transcription.md`](../../../cartword/transcription.md) (an independent transcription of eqs 1 to 20 from the page images, reconciled against the probe at eq 10); `probe/` (a double-precision probe); `digitize/` and `data/` (figure traces); `capability/` (the record above); and `rootcause/`.

[RDR-093](../../../rdr/RDR-093-laminar-cortical-module.md) is closed. It built cARTWORD on the kit. Its amendment of 2026-12-12 moved the default from A to D. [RDR-100](../../../rdr/RDR-100-printed-equations-as-the-spec.md) is accepted; it sets the printed equations as the spec and decision 3 says no default is fitted. The record's first reason for the move rested on a readout that the second audit replaced (the second audit, [capability record](../../../cartword/capability/README.md), point 3).

## Open questions

1. Whether any printed lever (the eq 19 gate, a higher output threshold for chunks, an orienting reset) or a departure removes the flip. The theory's own answer is resonant transfer through habituation in the pathways to and from each chunk (ARTWORD; RDR-103 built it per chunk on the top-down output and the self-excitation and per item on the bottom-up path; [theory section](../resonance.md#what-holds-list-chunk-competition-open) and the [transfer probe](../../../cartword/capability/README.md#transfer-probe-no-resonant-transfer-in-36-conditions)), which cARTWORD does not have. Bead lamina-uii holds that design.
2. The figures look like symmetric-noise runs (the second audit and the independent second pass, [capability record](../../../cartword/capability/README.md)), while the text says per-step random noise. T3 does not resolve the conflict.
3. Eq 17's self term: the print and the prose differ. The default uses the prose.
4. The paper prints no time unit and no input amplitude in text. lamina's 10 ms and its 0.05 at A are lamina's fits.
5. The companion's catalog entry: title and file disagreed, and author and year were blank. It is relabelled to the paper its file holds ([`sources.md`](../sources.md#catalog-defects)).

## Same-lab sources on the gate and the input amplitude

A literature pass in T3 (2026-12-06) read the lab's other models for the gate law, the input amplitude and the step. The sources and what each prints:

- ARTWORD (T3 f8122e46): gate dz/dt = eps(1 - z) - z(lambda w+ + mu w+^2), with eps .01 in Sec 6 and .05 in Sec 7, lambda .10, mu 3.0, threshold Gamma .7, adaptive RK2.
- GBC 1997 (T3 e520244e): dz/dt = zeta(1 - z) - h(x)z, zeta .1, lambda .1, mu 2 (Fig 10), RK4 with step 0.1.
- LIST PARSE 2008, Appendix A.2 (T3 3767adee): input pulse magnitude 0.1, one simulation unit equal to 100 ms, RK4.
- Frontiers 2014 (PMC4186345), eq 7: eps .01, lambda .1, mu 3, unit pulse, alpha = beta = 0.75, layer-1 gain 0.1; no integration method or step.

Not reached: the 2014 CogSci paper (timeouts), the dissertation (record restricted), Grossberg 2017 (not in T3), Boardman 1999 (no full text), and the Grossberg and Kazerounian reply (a proof with no cARTWORD equations; T3 b3e0825e holds the same text). No cARTWORD code was found on Google Scholar's cited-by list, GitHub, ModelDB or OSF.

No source fixes the Z^L law, the input amplitude or the step for cARTWORD. The gate form matches eq 19 and the values lambda .1 and mu 3 agree with the printed ones. eps differs between ARTWORD's two sections. eps sets recovery, not the depletion that the Z^L fit needs, so eps .05 does not by itself explain a fivefold slower depletion. Time units differ across the lab: milliseconds in ARTWORD and the 1997 paper, 100 ms per unit in LIST PARSE 2008. The LIST PARSE pulse of 0.1 is a candidate for cARTWORD's amplitude; lamina's reading uses 0.05 (see the readings above). It is a hypothesis, not a statement in any cARTWORD source.
