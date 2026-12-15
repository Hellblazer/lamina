# LIST PARSE ([Grossberg and Pearson 2008](https://doi.org/10.1037/a0012618))

Status: equations printed in T3 (appendix A.1 to A.5 as eqs 1 to 8, and the motor equations 9 to 21, in the 2008 article's own numbering; the eq 14 tag is missing from the extraction). lamina: built (`cortical.listparse`).

## Papers

The main paper is Grossberg, S. and Pearson, L. R. (2008), "Laminar cortical dynamics of cognitive and motor working memory, sequence learning and performance: Toward a unified theory of how the cerebral cortex works", Psychological Review, doi [10.1037/a0012618](https://doi.org/10.1037/a0012618). The indexed copy has 303 chunks in the knowledge__art-papers collection.

Two technical reports are indexed under their own titles. "GrossbergPearson-TR-06-002" (indexed 2026-12-09, 238 chunks) is the 2006 report, [Grossberg and Pearson 2006](https://open.bu.edu/handle/2144/2044), technical report TR-06-002. Its eq 3, its signal function f1 and its Fig 12 connectivity text are in the indexed text. "GrossbergPearson-TR-08-002" shares its eq 5 passage and its LIST PARSE description with the 2008 article, so its text matches the article in the passages compared. The 2006 report numbers its equations one step higher from eq 4 on: its f1 is eq 6, its f2 is eq 8 and its outstar is eq 9, where [the 2008 article](https://doi.org/10.1037/a0012618) has eqs 4, 7 and 8. This file uses the article's numbering, which is the numbering lamina's code cites.

## Capability

The claims the paper makes, as lamina's records describe them. The model reproduces serial recall with a bowed serial position curve and transposition errors (Fig 5 and the error analysis), free recall with rehearsal and inhibition of return (Figs 6 to 9), learned working-memory gradients (Fig 12), a chunk-to-chunk transfer across six items (Fig 13), and motor timing across five intervals (Fig 15). These figure numbers come from the appendix's own references and from lamina's records. I did not re-read the figure captions.

Section 8 claims that the model is the only one to simulate both human cognitive and monkey neurophysiological data quantitatively. No fit statistics are printed for any fit, so that claim cannot be checked from the text.

lamina's record is [`docs/list-parse/README.md`](../../../list-parse/README.md) (verdict [538ed30](https://github.com/Hellblazer/lamina/commit/538ed30), 2026-12-10). On the kit, with the performance circuit `MotorParams.working()`, the record reports:

- Exact order up to four items (P1), and the shape of the errors (P2a). The serial position bow (P2b) is met as scored, but the record says it is not evidence of recency, because the stored gradient has primacy only.
- No perseveration on the held-out run (P3). The printed circuit orders the list and then perseverates. The performance circuit departs from the print in three engineered terms and in the rate decay. The study lists them.
- A repeated item (P4) is not met by the printed storage on plain input. It is met through the item-order-rank front end (lamina-gq5).
- All five Figure 15 intervals are within 0.5 units under the readout of lamina-0la.

The masking-field record ([`docs/masking-field/listparse-2008-port.md`](../../../masking-field/listparse-2008-port.md), 2026-12-05) covers Fig 13. The printed circuit passes winner order, the transfer timing, the ratio of winner to primed chunks, and the priming sign pattern. It fails winner height, which is 25 to 35 percent low, with a drive imbalance of about 3.5 times at the figure's window-1 state. Chunk 6's priming is negative and sits at a knife edge. The record disables the figure's gate and says the cause is unresolved. The learning terms (eqs 6 and 8) and the top-down term of eq 3 are inert at Fig 13's amplitudes, where the chunk activities are about 1e-7.

## Layer and pathway structure

The paper names its cells by layer. The cognitive working memory is layers 6 and 4 (A.3). The list chunks are layer 2/3 (A.4). Layer 5 interneurons are said to relay from layer 2/3 to layer 6 and are omitted from the simulations (A.5).

- Item input: I_i from the i-th item category.
- Layer 4, X_i: a shunting on-center off-surround cell. Excitation is I_i and e times the positive layer 6 signal [Y_i]^+. Inhibition is F X_i times the sum over the other channels (eq 2). F is the volitional gain control and e is the layer 6 to layer 4 gain.
- Layer 6, Y_i: a shunting cell. Excitation is I_i, b times [X_i]^+ (layer 4 to layer 6), and the top-down sum over list chunks of f1(C_j) M_ji (eq 3). The top-down term is read out through the outstar M.
- Layer 2/3, C_j: list chunks. A masking field: bottom-up input is 20/(10+J) times the positive X_i filtered by the adaptive weights W_ij; self-excitation is .001 J f1(C_j); inhibition is 2[1+C_j] times the normalised sum over the other chunks of f1(C_k) K(1+K∧J) (eq 5). Here J is the number of items a chunk receives, and K∧J is the number they share.
- Learning, layer 4 to layer 2/3: the instar W_ij, gated by f2(C_j) (eqs 6, 7).
- Learning, layer 2/3 to layer 6: the outstar M_ji, gated by f2(C_j) (eq 8). The paper omits the top-down term in its simulations because its sequences are novel (A.3).
- Motor working memory (eqs 9 to 21, journal numbering): a motor plan field F_i with a volitional gate G and a plan selection field S_i (eq 14); a trajectory stage T_i (eq 15); the stages D_i and P_i (eqs 16, 17); the volitional GO signal G (eq 18); two velocity integrators A and B (eqs 19, 20); and a reset R (eq 21). The paper's text gives these roles. I did not check the motor layer assignments against Figure 2.

The paper's competitive masking field uses f1 in its inhibition. KG14's masking field (`kg14.md`) uses g in the same place, and has self-excitation 30 |J| against this paper's .001 J. The two papers use different masking fields.

## Equations

All eqs 1 to 8 are printed in full in the indexed text. Eq 1 is the membrane equation with reversal potentials E_excit = 1, E_inhib = -1 and E_leak = 0 (A.1, except where otherwise stated); the text integrates it with a fourth-order Runge-Kutta method. Eqs 2 to 8 are as follows.

- Eq 2: dX_i/dt = -.1 X_i + (1 - X_i)(I_i + e[Y_i]^+) - F X_i sum over k≠i of (I_k + e[Y_k]^+).
- Eq 3: dY_i/dt = -.1 Y_i + (1 - Y_i)(I_i + b[X_i]^+ + sum over j of f1(C_j) M_ji).
- Eq 4: f1(C) = C^3 / ((.000001)^3 + C^3).
- Eq 5: dC_j/dt = -.1 C_j + (1 - C_j)[20/(10+J) sum over i of [X_i]^+ W_ij + .001 J f1(C_j)] - 2[1 + C_j] (sum over k of f1(C_k) K(1 + K∧J)) / (sum over k of K(1 + K∧J)).
- Eq 6: dW_ij/dt = a1 f2(C_j)[(1 - W_ij) d1 X_i - h1 W_ij sum over k≠i of X_k].
- Eq 7: f2(Z) = Z^3 / ((.00001)^3 + Z^3).
- Eq 8: dM_ji/dt = a2 f2(C_j)[Y_i - M_ji].

The motor equations, from the 2008 article (eq 9 onward): eq 9 is 2 dF_i/dt = -.1 F_i + (1 - F_i)[(1 + G) f3(F_i) + E_i + (1 - f4(G)) f5(Y_i)] - F_i[100[S_i - .5]^+ + (1 + G) sum over k≠i of f3(Q_k) + sum over k≠i of E_k + (1 - f4(G)) sum over k≠i of f5(Y_k)]. Eqs 10 to 12 are f3(Z) = Z^1.2 / (.8^1.2 + Z^1.2), f4(Z) = Z^2 / (.02^2 + Z^2) and f5(Z) = [Z - .165]^+. Eq 13 is dQ_i/dt = F_i - Q_i. Eq 15 is dT_i/dt = -.5 T_i + (1 - T_i)(100 [S_i - .5]^+). Eq 16 is dD_i/dt = -D_i + [T_i]^+ - P_i. Eq 17 is dP_i/dt = [D_i]^+ G. Eq 18 is dG/dt = -G + V_m. Eqs 19 and 20 are dA/dt = phi[-.1 A + G sum of [D_i]^+] and the same for B with theta. Eq 21 is dR/dt = -R + V_m + 10(B - A). Eq 14 (the plan selection field S_i) appears in the text without its tag; its form sits between eqs 13 and 15 and is not checked here.

Garbling and ambiguity in the printed text:

- Eq 4's f1 is singular at C = -1e-6, as printed. lamina rectifies [C]^+ for f1 and f2 (the port record, reading "forced").
- Eq 5's normalisation is printed as "I/(IO+J)" in the prose (an OCR of 10 + J); the equation gives 20/(10+J).
- Eq 5's masking sum includes k = j as printed. lamina keeps it (reading "as printed") and records that excluding it gives runaway winners.
- Eq 9 uses E_i without a definition in the extracted text.
- Eqs 19 and 20 carry phi and theta with no value in the extracted text.

Parameters, with the source of each value.

- Decay: .1 in eqs 2, 3, 5 and 19 to 20 (printed).
- Eq 2 gains: e = .05 and F = 1.25 for the human cognitive data; e = .2 and F = 15 for the monkey data (A.3, printed).
- Eq 3 gain: b = .7 for the human data and b = 2.3 for the monkey data (A.3). Table 3 prints b = .2 for serial recall. The table's extraction is flagged as suspect, and the appendix prose gives .7. lamina uses .7.
- Eq 4: the half-point 1e-6 (printed, as the cube of 1e-6).
- Eq 5: the normalizer 20/(10 + J); the self-excitation .001 J; the inhibition gain 2 (printed).
- Eq 6: a1 = 1, d1 = 1, h1 = 2 in all simulations (A.5, printed). The initial weights are .001 (A.5).
- Eq 7: half-point 1e-5 (printed).
- Eq 8: a2 = 1 is printed (Appendix A.5, p. 98; OR-5). The design note records that the printed rate cannot learn within any reasonable number of presentations at the printed gate (RDR-102's erratum corrects an earlier reading in which a2 was unprinted).
- Motor: 100 and .5 (eq 15), .8 and 1.2 (f3), .02 (f4), .165 (f5), 10 (eq 21). phi and theta have no value in the extracted text; lamina's `MotorParams` gives values I did not check.
- Time: one simulation unit is 100 ms (A.2). Input pulses have magnitude .1 and last one unit. Items are 5 units apart for the serial recall tasks (500 ms) and 12.5 units apart for free recall.

Section 2.9 says the human ISR and IFR data are fit with the same model parameters. Section 5.11 uses different b, e and F for the monkey data (b 2.3, e .2, F 15), so the claim holds within the human set only.

## Authors' code

None found. T3 holds no code for LIST PARSE. The lab software page is not archived, so the search for model code on the archived lab pages found nothing ([corpus gaps](../sources.md#corpus-gaps-still-open)).

## lamina status and records

Built in `cortical.listparse`. `ListParseKitCircuit` assembles eqs 2, 3 and 5 on the kit, with the instar (eq 6) and the outstar (eq 8) attached in the learning constructor. `ListParseParams` holds the constants, each with its page. `ListParseMotorCircuit` holds eqs 9 to 21, and `ListParsePerformanceCircuit` joins the cognitive and motor sides. `ListParseLearningProtocol` runs the A.2 serial protocol (Fig 13). `ListParseRankCircuit` is the item-order-rank front end for repeats. `ListStore` and `ListRecall` are lamina's store and recall ([RDR-102](../../../rdr/RDR-102-list-store-and-recall.md), draft); `ListStore` takes the outstar M from a committed chunk into layer 6, and it is the store and recall work in [`docs/list-store-recall`](../../../list-store-recall).

[RDR-094](../../../rdr/RDR-094-list-parse-on-the-laminar-kit-and-selectivity-at-scale.md) (closed) built LIST PARSE on the kit. [RDR-099](../../../rdr/RDR-099-list-chunk-learning-from-naive-weights-on-the-kit.md) (closed) covers list-chunk learning from naive weights.

The readings lamina chose where the print is silent ([`docs/masking-field/listparse-2008-port.md`](../../../masking-field/listparse-2008-port.md)): f1 and f2 act on [C]+; the eq 5 masking sum includes k = j, as printed; b = .7; the top-down term of eq 3 is on in one reading and off in another; and the chunk input may come from layer 6 (A.5 heading) instead of layer 4 (the print), an option that is off because it does not close the gaps.

The masking-field record and the design note ([design note](../../../list-store-recall/README.md#circuit)) agree that the printed outstar cannot learn at a2 = 1 within the number of presentations the protocol allows. The build (`ListStore`, [f459fc2](https://github.com/Hellblazer/lamina/commit/f459fc2)) replaces the integration with M at the gate-weighted time average of Y, eq 8's limit as a2 goes to 0 (not its endpoint at the printed a2 = 1; RDR-102's erratum), with the gate taken from KG14's commitment, and records both as engineered departures (D5 settled; [`docs/list-store-recall/README.md`](../../../list-store-recall/README.md)). Its bar is met: 300 of 300 lists replayed in exact order, Wilson [.959, 1.000], with both controls silent ([c484ad6](https://github.com/Hellblazer/lamina/commit/c484ad6)). In that run the chunk cell is LIST PARSE's eq 5 cell over the committed chunk's item set (departure 5). Under lamina-qio KG14's own chunk cell drives the eq 3 read-back instead; the recall after that edit was scored at 300 of 300 ([bbbf529](https://github.com/Hellblazer/lamina/commit/bbbf529), [docs/list-store-recall/README.md](../../../list-store-recall/README.md)).

## Open questions

1. The Fig 13 winner-height gap (25 to 35 percent low) is unresolved. The masking-field record says the paper's own simulation did something the appendix does not print. The record does not name what.
2. The value of a2 is printed (a2 = 1, Appendix A.5, p. 98). At the printed structure and a2 = 1, the [design note](../../../list-store-recall/README.md#circuit) measures about 1e6 to 3.5e6 presentations before M learns (for the G08 field, whose chunk activities are near 1e-7). The paper's own protocol of presentations is not printed, so its learning cannot be checked against this. lamina sets M to the time mean of Y, eq 8's limit as a2 goes to 0 (`ListStoreTest.theRowIsTheFixedPointOfEq9`); at a2 = 1 the endpoint of M differs from it, flatter in ratios, with the same item order (RDR-102 erratum, `ListStoreTest.theMeanAndTheEndpointOfListsOfTwoToFiveItems`).
3. The paper gives b = .7 in the appendix and b = .2 in Table 3. lamina chose .7 because it matches the final Y bars of Fig 12b (port record), and at b = .2 the list store's read-back replays 44 of 80 lists against 80 of 80 at .7 ([`docs/list-store-recall/README.md`](../../../list-store-recall/README.md)). That is a reading, not a settled value.
4. The chunk masking field differs in kind from KG14's (f1 against g, .001 J against 30 |J|). The two papers' masking fields are not interchangeable in lamina. The list store uses KG14's field for the chunks (D1), because the LIST PARSE field mixes overlapping lists and does not learn ([design note](../../../list-store-recall/README.md#before-the-study-the-levers), findings 2 to 4).
5. The 2006 report and the 2008 article give the same chunk text in the chunks I compared, but their equation numbers differ. I did not compare the whole text.
6. The motor side's layer assignments (plan field, selection, trajectory) are not checked against Figure 2.
