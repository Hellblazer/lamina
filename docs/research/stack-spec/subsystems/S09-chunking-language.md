# S09 chunking and language

Level 2 document for the modular cortical stack. Built from the paper extracts in `papers/` (nine S09 papers, each read whole by its extractor), the round 1 reader report (T3, collection art-architecture, `spec-r1-S09-chunking-language-2026-12-15`, parts 1 to 3), and lamina's source under `src/main/java/com/hellblazer/lamina/cortical/`. Locators are written as `[tumbler eq N, p.N]`, which names `papers/<tumbler>.md` and the equation or page inside it. Each extract's own section numbers are given where a claim is drawn from a section rather than an equation.

## 1. Scope

S09 covers how a sequence held in item-and-order working memory is grouped into list chunks, how one chunk is selected and learned, and the speech and auditory models that use the same grouping: phonemic restoration and the laminar speech layers (cARTWORD), rate-invariant ratio coding (PHONET), variable-rate categorization (ARTPHONE), word grouping with silence and fricative durations (ARTWORD), spectral pitch (SPINET), and auditory streaming (ARTSTREAM).

The boundary with neighbours is as follows. The item-and-order working memory that feeds the chunk field (STORE 2, KG14 eqs 2 to 5) belongs to S08; S09 reads its activity and nothing more. The match and reset rule that gates a committed chunk (KG14 eq 11; ARTPHONE eqs 12 to 14) belongs to S07, and S09 states only the printed chunk-level reset. The habituative gate and the instar law are S15 foundations; their printed forms are tabulated in section 4 because the chunk field and the speech layers use them. The placement of cARTWORD's populations in layers is cited here as printed and is S14's to judge.

## 2. Model lineage

Models in order of publication. The replacement column names the later model that carries the law forward, as the papers themselves say, or [inferred] where the held papers only imply it.

| Model | Tumbler | Year | What it adds | Carried forward by |
| --- | --- | --- | --- | --- |
| Masking field, first form | 1.12.303 | 1986 | Poisson random growth from item set to chunk (eq 1); self-similar growth with conservation of synaptic sites (eqs 12, 13); the masking field equation (eq 10) | Appendix form in 1.12.322 (ref 11 of that paper cites 1.12.303) |
| Masking fields, appendix form | 1.12.322 | 1987 | Mass-action appendix (A2 to A25); LTM adaptive sharpening (eq 2, Figs 9 to 13); structurally stabilized design (Figs 14 to 16, no analysis) | KG14 keeps the masking kernel and growth rule and changes the gains and the learning law (1.12.322 section 8) |
| PHONET | 1.12.585 | 1999 | Transient and sustained channels with a cross-channel gain g(T); ratio S/T through a probit (eqs 1 to 12); fits to two data sets | Supplies the rate-invariant input to ARTWORD (1.12.389 section 8). No later held model changes it. |
| ARTPHONE | 1.12.311 | 1997 | Item and list layers with habituative transmitters (eqs 4 to 6); input-density gain g(r) (eqs 2, 9 to 11); mismatch reset with arousal (eqs 12 to 14); fits to Repp (1980) | Gate form carried into ARTWORD and cARTWORD (1.12.389 section 8; 1.12.302 section 8) |
| ARTWORD (TR preprint of Psych Rev 2000) | 1.12.389 | 1999 (print 2000) | Multi-item list chunks of differing length; chunk normalization rho/phi_j and masking psi_kj (A2); top-down gate H(w) (A1); fricative and silence durations (A6 to A8); response map (eqs 5 to 8) | cARTWORD for the speech layers [inferred from 1.12.302 section 8, which builds on it]. Its list field is not carried by any other held model. |
| SPINET | 1.12.413 | 1995 | Gammatone bank, energy stage, on-centre off-surround, harmonic sieve h(m) (eqs 1 to 9) | Front end of ARTSTREAM (1.12.324 section 8) |
| ARTSTREAM | 1.12.324 | 2004 (catalog 2003) | Spectral and pitch stream layers replicated per stream, cross-stream competition, top-down harmonic sieve (eqs 7 to 21) | No later held model |
| KG14 | 1.12.330 | 2014 | Real-time learning of list chunks in the masking field; habituative item gates (eq 7); instar learning (eq 12); supervised reset (eq 11) | Predicted by its authors to embed in cARTWORD (1.12.330 section 9) |
| cARTWORD | 1.12.302 | 2011 | Two-area laminar model of phonemic restoration: feature and item chunks (lower), working memory and list chunks (upper), G^L gate (eq 6) | No later held model |

STORE 2 (Bradski, Carpenter and Grossberg 1994; catalog 1.12.271) is the working memory under KG14, cited by 1.12.330 and 1.12.389. It is not read here, and it belongs to S08.

## 3. Circuit

### 3.1 Chunk learning (KG14, with the 1986 and 1987 masking field)

The populations, in the order the signal passes them, are these. Input pulses I_i of duration alpha = 0.75 with interval beta = 0.75 [1.12.330 eq 1, p.9]. Working memory layer 1, x_i, driven by 0.01 I_i and the layer 2 feedback y_i, decaying at 0.7 x_i and shunted by the sum x of all x_k [eq 2, p.9]. Working memory layer 2, y_i, tracking x_i at rate 5 while no input is on [eq 3, p.10]. A habituative item gate Z_i on each x_i [eq 7, p.10]. The chunk c_j, which receives a gated bottom-up sum over its own item set, a self-excitation D |J| f(c_j), a shunted floor, and two inhibitory terms: a feedforward off-surround from items outside the chunk and a normalized off-surround from other chunks [eq 6, p.10]. Adaptive weights W_ij, set at start by eq 8 and learned by eq 12 [p.11, p.12]. A reset gate R_j on the chunk's inputs [eq 11, p.12].

The output is a chunk activity above 0.2, which selects that chunk and suppresses the others [eq 11, p.12; section 5.3, p.9]. KG14 prints no signal from the masking field back to the working memory [1.12.330 section 7]. The top-down path that KG14 invokes for the immediate memory span is described in words only [1.12.330 section 8.6 and 8.7].

### 3.2 Speech layers (cARTWORD)

Two areas, each in laminar layers [1.12.302 section 2].

| Population | Symbol | Layer | Driven by | Projects to |
| --- | --- | --- | --- | --- |
| Acoustic feature | F_i | 6 (Fig 1 label "5/6") | I_i; b E_i; rectified C^I; gated top-down from Y through G^L | E_i through Z^FE; the off-surround of eq 8 |
| Acoustic feature | E_i | 4 | e I_i; e F_i Z^FE_i | C^I_i through Z^EI |
| Item chunk | C^I_i | 2/3 | 2 E_i Z^EI_i; psi f2 of C^I | Y_i and X_i through Z^IY and Z^IX; F_i |
| Working memory | Y_i | 6 | 2e C^I Z^IY; d X_i; eta H(Y) f2 M_ji | F_i through the gated top-down path |
| Working memory | X_i | 4 | 2e C^I Z^IX; e Y_i | C^L through W_ij and Z^XL; Y_i |
| List chunk | C^L_J | 2/3 | bottom-up X through W (eq 17); self-excitation abs(J) f2 with gate Z^L; masking off-surround (eq 17) | Y_i through eta H(Y) f2 M_ji (eq 13); G^L |
| Gate | G^L | not a population: a Heaviside of summed rectified C^L (eq 6) | C^L | multiplies Y-to-F feedback |

Layer 5 appears in the Fig 1 label and in one phrase; no equation uses it [1.12.302 section 2, section 9]. Learning is absent: W_ij is set by hand and M_ji equals W_ij [1.12.302 section 2].

### 3.3 Rate-invariant ratio (PHONET)

Two working memories, a transient T_f and a sustained S_f, and a cross-channel gain. T_f is driven by the rate R_f and a tonic input, shunted, with a surround inhibition [1.12.585 eq 1]. S_f integrates the vowel gated by H(sigma_f) and scaled by g(T) [eq 4]. The ratio Gamma = S/T at vowel offset, through a probit, gives the response probability [eqs 10 to 12]. The closed form (eq 10) is what the fits use [1.12.585 section 10(b)].

### 3.4 Item and list layers with rate gain (ARTPHONE)

Item activity w_j [eq 1] and list activity u_j [eq 3], each shunted, with gated bottom-up and top-down transmitters z_jw and z_ju [eqs 4 and 5], inactivated by h(x) = lambda x + mu x^2 [eq 6]. A global gain g(r) = chi + phi r^eta [eq 2] multiplies both rates, with r an input-density estimate [eqs 9 to 11]. A match and arousal stage [eqs 12 to 14] resets a chunk when the input does not match. There is no lateral term among u_j in eq 3 [1.12.311 section 9, item 6, and section 11].

### 3.5 Pitch and streams (SPINET and ARTSTREAM)

SPINET is a feedforward chain of seven stages: a gammatone bank of 512 channels, a short-term energy stage, a broad bandpass, an on-centre off-surround, rectification, a harmonic weighting h(m), and a harmonic sum giving P(p, n) [1.12.413 section 2]. ARTSTREAM takes that front end and builds per-stream spectral layers S_if [eq 7], pitch summation T_i [eq 17], and pitch layers P_ip [eq 18], with harmonic sieves between them [eqs 8, 19] and competition across streams [eqs 9, 20] [1.12.324 section 2].

### 3.6 Item and chunk fields (ARTWORD)

Item activity w_i [eq A1] and chunk activity u_j [eq A2], with the top-down path gated by H(w_i) and the chunk transmitter, the chunk masking psi_kj g(u_k) ungated, and transmitter depletion [eqs A4, A5] [1.12.389 section 3]. ARTWORD is not recommended as a build target (section 4.9).

## 4. Equations of record

Each stage below gives the printed equation of the model this stack should build from, with its locator, and a lineage table where the papers print different forms of one law. The recommendations are marked [inferred] where no held paper makes the choice.

### 4.1 Item working memory (stage A, S08's)

KG14 eqs 2 and 3 are the printed forms: dx_i/dt = (0.01 I_i + y_i - x_i x - 0.7 x_i) I [1.12.330 eq 2, p.9], and dy_i/dt = 5 (x_i - y_i) I^C [eq 3, p.10]. Eq 2 prints 0.01; the text at section 6.1.2 says 0.1 and calls the equation eq 1, and the extract takes the equation as the source [1.12.330 section 9, item 1]. cARTWORD's working memory is different: Y and X in layers 6 and 4, with eqs 13 and 15 [1.12.302 eq 13, eq 15, p.454]. [inferred] KG14's eqs 2 and 3 are the build target for the item working memory under the chunk field, and cARTWORD's eqs 13 and 15 for the speech layers.

### 4.2 Masking field, the chunk law (stage B)

Recommended: KG14 eq 6, with the signal functions of section 4.5, the reset of eq 11, and the initial weights of eq 8 [inferred]. KG14 is the only held paper that gives the chunk field with learning, a reset, and printed constants for a field of lists of one to four items. The 1987 form (A9, A25) prints the same masking kernel and normalizer, but at its printed constants (eps = 0 in Figs 3 to 7) it has no learning and no reset.

The lineage table below sets the forms side by side. Each row is a term of the equation; each column gives the printed form in one paper.

| Term | 1986 (1.12.303) | 1987 (1.12.322) | KG14 (1.12.330) | cARTWORD list (1.12.302) | ARTWORD (1.12.389) |
| --- | --- | --- | --- | --- | --- |
| Decay | -A x (eq 10) | -A x (eq 1, A9) | -A c (eq 6) | -0.1 C, inside a 0.5 time constant (eq 17) | -Gamma delta u (A2) |
| Excitatory bound | (B - x) (eq 10) | (B - x) (eq 1) | (1 - c) (eq 6) | [1 - C] (eq 17) | [1 - u] (A2) |
| Bottom-up | sum I_j p_ji z_ji, weights (1/abs(J))(1 - p) + r p (eq 4, eq 15) | same as 1986 (eq 1, A14) | B sum x_i Z_i W_ij, with R_j (eq 6) | (70 / abs(J)) sum X_i W_ij Z^XL_i (eq 17) | (rho / phi_j) sum tau w+ z_iw (A2) |
| Self-excitation | D abs(J) f(x) (eq 7, eq 11) | D abs(J) f(x) (eq 1, A10) | R D abs(J) f(c_j) (eq 6) | abs(J) f2(C Z^L_J) (eq 17) | phi_j f(u) z_ju (A2) |
| Inhibitory bound | (x + C) (eq 10) | (x + C) (eq 1) | E (c + F) (eq 6) | [C + 1] (eq 17) | none; the decay carries it |
| Off-surround, normalized | F_J G_K H_KJ sums (eqs 5, 8, 9, 14, 19) | F sum g |K|(1 + |K n J|) / sum |K|(1 + |K n J|) (eq 1) | H sum g |K|(1 + |K n J|) / sum |K|(1 + |K n J|) (eq 6, second term) | sum g |K|(1 + |K n J|) / sum |K|(1 + |K n J|) (eq 17) | sum psi_kj g(u_k), psi default abs(K)(abs(K n J) + 1) (A2) |
| Feedforward off-surround | none | none | L sum over k != i of x_k Z_k W_kj (eq 6, first term) | none | none |
| Signal f | [w]+^2 / (f0 + [w]+^2) (eq 20) | same (A22) | w^2 / (w^2 + F0^2) (eq 9) | f2 = w^2 / (1 + w^2) (eq 12) | (0.75 half-max) (A3) |
| Signal g | [w]+^2 / (g0 + [w]+^2) (eq 21) | same (A23) | w^2 / (w^2 + G0^2) (eq 10) | w^2 / (0.2^2 + w^2) (eq 20) | w^2 / (0.15^2 + w^2) (A3) |

Three points follow from the table. First, the normalized off-surround is the same kernel in all five papers, with the sum over K including J in 1986, 1987 and KG14. Second, the scalar in front of that kernel is F in 1986 and 1987 and H in KG14. Third, the scalars C and F have different roles across papers: in 1986 and 1987 C is the inhibitory saturation, while in KG14 F is the inhibitory floor and C does not appear [inferred mapping, and lamina reads it the same way in 1.12.322 section 11]. The symbol L is the learning gain in 1987 (eq 2) and the feedforward off-surround gain in KG14 (eq 6). The mapping from one paper's symbols to another's is [inferred] from the equations.

The recommended chunk form is KG14 eq 6 in full. The 1987 normalizer is the same as KG14's, so the normalized kernel carries over unchanged. The cARTWORD list layer (eq 17) is the speech model's own list field and is recommended for the speech layers only [inferred].

### 4.3 Learning law for the chunk weights

| Paper | Printed law | Locator |
| --- | --- | --- |
| 1986 | z_ji = 1, fixed; learning not studied | 1.12.303 section 4, p.14 |
| 1987 | dz_ji/dt = eps f(x_i) (-z_ji + L I_j) (eq 2, eq 4, A24); eq 5 replaces x_i with the Stage 3 population x^(3) | 1.12.322 eqs 2, 4, 5, A24 |
| KG14 | dW_ij/dt = alpha f(c_j) [(1 - W_ij) x_i - W_ij sum over k != i of x_k] (eq 12); equilibrium x_i / sum_k x_k (eq 13) | 1.12.330 eqs 12, 13 |
| cARTWORD | none; W fixed, M = W | 1.12.302 section 2, p.455 |
| ARTWORD | none; weights taken as stabilized in development | 1.12.389 section 9 |
| ART 2 (reference) | top-down LTM outstar-type (eq 16, eq 18); bottom-up LTM instar-type (eq 17, eq 19) | 1.89.25 section 3 table |

Recommended: KG14 eq 12 for the chunk weights [inferred]. It has a printed rate (0.001 at section 7.2, p.15) and a printed equilibrium, and it is the law the lamina instar term implements. The 1987 law has no competitive term; its gate is the postsynaptic signal f(x_i) (eq 2, p.1867), and the paper calls it associative rather than Hebbian (p.1877).

### 4.4 Habituative transmitter gate (stage C)

All the held S09 papers use one gate form: dz/dt = eps (1 - z) - z (lambda s + mu s^2), with s the thresholded or raw signal. The constants differ by paper.

| Paper | Gate | Signal s | eps | lambda | mu | Locator |
| --- | --- | --- | --- | --- | --- | --- |
| KG14 | eq 7 | Z_i on item x_i | 0.01 | 0.1 | 3 | 1.12.330 eq 7, p.10 |
| cARTWORD | eqs 7, 9, 11, 14, 16, 18, 19 | Y, F, E, C^I, X, C^L, raw C^L in eq 19 | 0.01 | 0.1 (text "k") | 3 (text "l") | 1.12.302 section 4, p.452 |
| ARTPHONE | eqs 4 to 6 | w+ (eq 4), u (eq 5) | zeta = 0.11 (Fig 7), 0.1 (Fig 10) | 0.1 | 2.2 (Fig 7), 2 (Fig 10) | 1.12.311 eqs 4 to 6, Fig 7 and Fig 10 captions |
| ARTWORD | A4, A5 | thresholded signal | 0.01 (Sec 6), 0.05 (Sec 7) | 0.10 | 3.0 | 1.12.389 App B, p.62 |

The kit's `Kernels.habituativeRate` (`kernel/Kernels.java:46-48`) computes eps(1 - z) - z(lambda s + mu s^2), which is this form. KG14 eq 7 prints the linear term with the signal (lambda x_i), so the S15 report's constant-lambda reading of KG14 is wrong [1.12.330 section 10, S15 item]. ARTPHONE has no appendix and no eq A5; its gate is eqs 4 to 6 [1.12.311 section 9, item 7].

### 4.5 Signal functions (stage B, signal)

The signal functions are Hill forms of exponent 2 in every paper. They differ in how the half-maximum is written, and the table gives the printed number and the half-maximum it implies.

| Paper | Printed constant | Form | Half-maximum |
| --- | --- | --- | --- |
| 1986 | f0 = 1, g0 = 0.16 (Appendix, p.21) | [w]+^2 / (constant + [w]+^2) | f 1; g 0.4 |
| 1987 | f0 = 1, g0 = 16 (Appendix, p.1889) | same | f 1; g 4 |
| KG14 | F0 = 0.75, G0 = 1 (eqs 9, 10, p.11) | w^2 / (w^2 + F0^2) | f 0.75; g 1 |
| cARTWORD | f1: 0.01 squared (eq 5); f2: 1 squared (eq 12); g: 0.2 squared (eq 20) | w^2 / (c^2 + w^2) | f1 0.01; f2 1; g 0.2 |
| ARTWORD | f: 0.75 (A3); g: 0.15 (A3) | x^2 / (c^2 + x^2) | f 0.75; g 0.15 |
| ARTSTREAM | s: N_s = 10000 (eq 10); g: N_g = 0.01 (eq 13) | x^2 / (N + x^2) | s 100; g 0.1 (derived as the square roots of N) |

The 1986 and 1987 constants are the squared constant in the denominator, so g0 = 0.16 and g0 = 16 are half-maxima 0.4 and 4 respectively. The two papers print different g0 values and both are printed on the page cited. The KG14 constants are written as a half-maximum and squared in the code.

Recommended: KG14 eqs 9 and 10 for the chunk field, with F0 = 0.75 and G0 = 1 [inferred]. cARTWORD's values for the speech layers.

### 4.6 Reset and orienting

Three forms appear. KG14 eq 11 is algorithmic: a chunk above 0.2 that is committed to a different sequence is reset, and the printed branches leave c_j <= 0.2 with a commitment to J undefined [1.12.330 eq 11, p.12]. ARTPHONE eq 12 gives a Euclidean ratio of input and working memory, eq 13 gives arousal psi max(0, rho - m), and eq 14 subtracts arousal from the chunk [1.12.311 eqs 12 to 14, p.497]. ARTWORD gives mismatch reset in words only [1.12.389 section 3, pp.13 to 14]. The 1987 orienting subsystem (Fig 17, p.1886) is a diagram with no equation [1.12.322 section 2].

Recommended: KG14 eq 11 for the chunk reset, which is the printed chunk-level rule. ARTPHONE eqs 12 to 14 if an orienting variant is wanted [inferred]. Lamina's match code departs from eq 12 (section 8).

### 4.7 Rate-invariant ratio and input-density gain

PHONET eq 1 is the ODE for the transient channel, and eq 4 for the sustained channel. The gain g(T) of eq 5 is set equal to T in the simplified case, and the polynomial of eq 9 is used in the fits [1.12.585 eqs 4, 5, 9]. Eq 10 is the closed form the fits use [1.12.585 eq 10, section 10(b)]. ARTPHONE's gain g(r) = chi + phi r^eta (eq 2) is driven by an input-density estimate (eqs 9 to 11) and multiplies the rates of its item and list fields [1.12.311 eq 2].

Recommended: PHONET eq 10 for fitting and eq 1 for the ODE, with the Table 1 values in section 5 [inferred]. The ARTPHONE gain is the gain on rates for S11 timing and is recorded there.

### 4.8 Front ends and energy

The energy stage differs between SPINET and ARTSTREAM.

| Quantity | SPINET (1.12.413) | ARTSTREAM (1.12.324) |
| --- | --- | --- |
| Gammatone bandwidth | b = ERB / 0.982 (eq 3) | b = 1.02 ERB (eq 4) |
| Energy | Y = square root of an exponentially windowed power, decay beta = 8.637e-3 per sample, averaged over N = 80 samples (eq 4) | e_f(t) = (Delta t / W) sum over k of abs(g_f(t - k Delta t))^2 exp(-alpha Delta t k), with W = 5 ms and alpha = 0.995 (eq 6) |
| Broad bandpass | BB = s f exp(-s f), s = 0.001 (eq 5) | none |

Recommended: SPINET eqs 2 to 9 for the spectral pitch front end and ARTSTREAM eqs 7 to 9 and 17 to 20 for the stream layers [inferred]. The two front ends are not interchangeable, and a build takes one of them.

### 4.9 Top-down path

cARTWORD: the item-to-working-memory path is 2e C^I Z^IY (eq 13), and the list-to-working-memory path is eta H(Y) f2([C^L - gamma_L]+) M_ji (eq 13), modulatory and gated [1.12.302 eq 13, p.454]. ARTWORD: the top-down term eta H(w_i) sum over j of tau_ij u_j+ z_ju is in eq A1 [1.12.389 eq A1, p.58]. KG14 prints no top-down signal [1.12.330 section 7]. The 1987 F2 to F1 path is in Fig 17 only.

Recommended: cARTWORD eq 13 for the speech layers. The chunk field has no printed top-down path, so that gap is open (section 10). ARTWORD is not recommended as the build target because its chunk field is not carried by any other held model, and its normalization and masking are a different design from KG14's [inferred].

## 5. Parameters

### 5.1 Masking-field constants across the lineage

Every printed constant of the masking field, with its value and locator in each paper. The lamina column gives the value and the file line where it sits. Kg14Selection.PRINTED (`kg14/Kg14Selection.java:43`, record `Printed` at lines 105 to 110) holds no constant of its own. It returns a FactoredMasking with includeSelf = true and no normalizer override, so its D_J is the field's own sum. Its constants come from Kg14Params and from the Hill signal built in Kg14Circuit.

| Symbol | Role | 1986 (1.12.303) | 1987 (1.12.322) | KG14 (1.12.330) | lamina (file:line) |
| --- | --- | --- | --- | --- | --- |
| A | decay | 1 (p.21) | 1 (p.1889) | 0.5 (p.10, after eq 6) | 0.5 (Kg14Params.java:23) |
| time scale | | none printed | none printed | 4 (eq 6, p.10) | 4 (Kg14Params.java:25) |
| B | excitatory ceiling (1986, 1987); bottom-up gain (KG14) | 1 (p.21) | 1 (p.1889) | 3 (p.10, after eq 6) | 3 (Kg14Params.java:24) |
| C | inhibitory saturation (1986, 1987) | 1 (Figs 6 to 13); 0.125 (Figs 14 to 16) (p.21) | 1 (Figs 3, 4, 12); 0.125 (other figures) (pp.1889 to 1890) | not present | not present |
| D | self-excitation per item | 4 (p.21); D abs(J) = D abs(J) (eq 11) | 4 (p.1889) | 30 (p.11) | 30 (Kg14Params.java:26) |
| E | KG14 floor gain on (c + F); not a 1986 or 1987 symbol | none | none (eps in 1987 is the learning gain) | unprinted | 1 (Kg14Params.java:43, CHOSEN, engineered) |
| F | 1986, 1987: synaptic-site constant; KG14: inhibitory floor | 1088 (Figs 6 to 13); 8704 (Figs 14 to 16) (p.21) | 1088 (Figs 3, 4, 12); 8704 (other figures); text says "In all runs CF = 1088" (p.1889) | unprinted | 10 (Kg14Params.java:43, CHOSEN, engineered) |
| H | KG14 gain on the normalized off-surround; plays the role of 1987 F [inferred] | none | none | unprinted | 562.341 (Kg14Params.java:43, CHOSEN, engineered) |
| L | 1987: learning gain (eq 2); KG14: feedforward off-surround gain | none | 10 (p.1889) | unprinted | 17.7828 (Kg14Params.java:43, CHOSEN, engineered) |
| p | fluctuation coefficient | 1/(10 sqrt 3) (Eq A3, p.21) | 1/(10 sqrt 3) (p.1888) | 3/(10 sqrt 3) (p.11) | P = 3/(10 sqrt 3) (Kg14Params.java:32) |
| f0 | squared constant in f | 1 (p.21) | 1 (p.1889) | F0 = 0.75 (eq 9, p.11), so the squared constant is 0.5625 | F0 = 0.75 (Kg14Params.java:33); squared at Kg14Circuit.java:208 |
| g0 | squared constant in g | 0.16 (p.21), half-maximum 0.4 | 16 (p.1889), half-maximum 4 | G0 = 1 (eq 10, p.11) | G0 = 1 (Kg14Params.java:34); squared at Kg14Circuit.java:209 |
| signal exponent | | 2 (eq 20) | 2 (A22) | 2 (eqs 9, 10) | 2 (Kg14Params.java:35) |
| Poisson mean lambda | random growth | "approximately 4" (p.8) | none | none | none; no Poisson growth code (grep found none) |
| initial weights | eq 15 | beta = p sqrt((abs(J)+1)/(abs(J)-1)) (A3, p.21) | A14, A18 | eq 8 (p.11) | Kg14Description.java:109; singleton W = 1 at lines 106 to 107 |
| learning rate | none | eps: 0 (Figs 3 to 7), 1 (Figs 9, 10, 13b), 0.1 (Fig 11, 13c), 0.01 (Fig 13d; full-system run p.1878) | same, text eps = 0.01 vs Fig 11 caption 0.1 [section 10] | alpha = 0.001 (section 7.2, p.15) | LEARNING_RATE = 0.001 (Kg14Params.java:31) |
| selection threshold | | none printed | none printed | 0.2 (eq 11, p.12; section 5.3, p.9) | THRESHOLD = 0.2 (Kg14Params.java:36) |
| pulses | | none printed | none printed | alpha = beta = 0.75 (eq 1, p.9) | ALPHA, BETA = 0.75 (Kg14Params.java:18, 19) |
| bottom-up input | | item inputs I_j by figure (Appendix, p.21) | item inputs by figure (pp.1889 to 1890) | X_INPUT = 0.01 (eq 2, p.9) | X_INPUT = 0.01 (Kg14Params.java:20) |
| layer 1 decay | | | | 0.7 (eq 2, p.9) | X_DECAY = 0.7 (Kg14Params.java:21) |
| layer 2 rate | | | | 5 (eq 3, p.10) | Y_RATE = 5 (Kg14Params.java:22) |
| habituation eps, lambda, mu | | | | 0.01, 0.1, 3 (eq 7, p.10) | EPS, LAMBDA, MU (Kg14Params.java:28 to 30) |
| list length | | 1 to 4 sequences implied by K < lambda < K+1 (p.8) | | 4 (section 7.1) | MAX_LIST = 4 (Kg14Params.java:37); LIST_CAP = 5 engineering (line 39) |

The lamina column follows the KG14 column throughout. The four unprinted gains E, F, H and L are set to a calibration (RDR-094 discovery 13). No value of g0 or f0 in lamina is taken from 1986 or 1987. The 1986 and 1987 papers print the same partial-choice maxima under different figure labels, which section 10 records as open.

### 5.2 Recommended-model constants

KG14 (`1.12.330`): the values in 5.1, KG14 column. Printed: alpha and beta 0.75; eq 2 coefficient 0.01 and decay 0.7; eq 3 rate 5; A = 0.5; B = 3; time scale 4; D = 30; R = 1 without reset; eps = 0.01, lambda = 0.1, mu = 3; p = 3/(10 sqrt 3); F0 = 0.75; G0 = 1; signal exponent 2; threshold 0.2; alpha (learning) = 0.001; MAX_LIST 4. Unprinted: E, F, H and L.

cARTWORD (`1.12.302`): printed and extracted values, with locators.

| Symbol | Value | Locator |
| --- | --- | --- |
| epsilon | 0.01 | p.452 text; eqs 7, 9, 11, 14, 16, 18, 19 |
| lambda | 0.1 (text "k") | p.452 text |
| mu | 3 (text "l") | p.452 text |
| b | 0.2 | p.452; eq 4 |
| e | 0.05 | p.453; eqs 8, 13, 15 |
| 2e | 0.1 | p.454; eq 15 |
| top-down gain on F | 3 | eq 4 |
| off-surround gain on F | 4 | eq 4 |
| gamma_I | 0.5 | p.452 |
| gamma_Y | 0.5 | p.452 |
| gamma_F | 0.65 | p.453 |
| gamma_L | 0.2 | p.452 |
| psi | 0.125 | p.453; eq 10 |
| f1 half-saturation | 0.01 squared | eq 5, checked on render |
| f2 half-saturation | 1 squared | eq 12, checked on render |
| g half-saturation | 0.2 squared | eq 20, checked on render |
| d | 0.7 | p.454; eq 13 |
| eta | 8 | p.454; eq 13 ("scaling parameter") |
| off-surround gain on X | 1.25 | eq 15 |
| bottom-up gain of C^L | 70 (divided by abs(J)) | eq 17 |
| C^L time constant | 0.5 | eq 17 |
| decay | 0.1 | eqs 4, 8, 10, 13, 15, 17 |
| W_ii, singletons | 0.1 | p.455 |
| W_16, W_26, W_36 | 0.15, 0.1, 0.05 | p.455 |
| W_17, W_47, W_57 | 0.15, 0.1, 0.05 | p.455 |
| all other W | 0 | p.455 |
| M_ji | equal to W_ij | p.454 |
| pulse and gap | 50 ms | section IV.B to IV.D |
| input amplitude | not printed; 0.1 read from Fig 7 axis | render p.451 [figure-read] |
| A, B, C of eq 3 | A 0.1, B 1, C 0 (C 1 for C^L) | inferred from the layer equations [1.12.302 section 3] |

PHONET (`1.12.585`), Table 1, p.1492: maximum-likelihood fits, copied as printed.

| Symbol | Schwab alone (SSN) | Miller and Liberman alone (ML) | Combined | Equation |
| --- | --- | --- | --- | --- |
| alpha1 | .9411 | .8871 | .8899 | eq 11 |
| alpha2 | .0324 | .0611 | .0583 | eq 11 |
| mu | 0.3438 | 2.411 | 1.59 | eq 12 |
| a | 3.01 | 1.07 x 10^-6 | 4.60 | eq 1 |
| k_r | 0.0048 | 0.0360 | 0.0135 | eq 1 (R_f = k_r R) |
| k_e | 2.4 x 10^-14 | 1.2 x 10^-14 | 9.4 x 10^-12 | eq 2 |
| c k_e | 1.04 x 10^-6 | 4.7 x 10^-7 | 1.5 x 10^-7 | eq 8 product |
| b k_r | 4.55 x 10^-12 | 0.0026 | 0.006 | eq 8 product |
| b R_T | 1.001 | 0.8854 | 1.461 | eq 8 product |
| g1 | .0024 | .0055 | .0076 | eq 9 |
| g2 | 4.15 x 10^-5 | 7.714 x 10^-5 | 3.97 x 10^-5 | eq 9 |
| g3 | 3.85 x 10^-5 | -6.90 x 10^-5 | -6.71 x 10^-5 | eq 9 |
| g4 | 1.48 x 10^-6 | 6.01 x 10^-7 | 3.56 x 10^-7 | eq 9 |

PHONET goodness of fit, Table 2, p.1492: rho-squared 0.9950725 (Schwab), 0.992907 (ML), 0.988409 (combined). Null model, Table 3, p.1493: 0.992345, 0.970182, 0.966151.

ARTSTREAM (`1.12.324`), section 4, all chosen by the authors: pre-emphasis A = 0.95; sample step 0.125 ms; gammatone order 4; 60 filters, ERB-spaced, 100 to 2000 Hz; W = 5 ms; alpha = 0.995; spectral A, B, C = 1, 1, 1; D = 500; E = 450; F = 3; J = 1000; L = 5; M_h = 0.3; N = 0.01; N_s = 10000; N_g = 0.01; sigma_D = 0.2; sigma_E = 4; sigma_M = 0.2; sigma_N = 1; pitch-summation A = 100, B = 100; pitch A = 100, B = 1, C = 10; pitch E = 5000; pitch J = 300; pitch L = 2; sigma_H = 0.2; Gamma (printed T) = 0.005.

SPINET (`1.12.413`), section 4: sampling rate 16 kHz; 25 ms stimulus with 5 ms ramps; 512 channels, 50 Hz to 5 kHz; ERB coefficients 6.23 x 10^-6, 93.39 x 10^-3, 28.52 (eq 2); bandwidth divisor 0.982 (eq 3); beta = 8.637 x 10^-3; Delta = 1/16000 s; N = 80; s = 0.001 (eq 5); kappa_ex = 0.4; kappa_in = 0.6 (eq 7); M = 0.15 (eq 9); 200 pitch channels.

ARTPHONE (`1.12.311`), the gate and orienting constants and the Fig 7 set: alpha 0.5; beta 1; gamma 0.097; delta 0.28; kappa 100; chi 1; phi 5 x 10^-4; eta 6; tau 350 ms; upsilon 0.005; zeta 0.11; lambda 0.1; mu 2.2; sigma 0.06; theta 0.22 (Fig 7); a1 1.9, a2 1.25, s0 256 ms (eq 11); psi 20 and rho 0.9 (Fig 18); integration step 0.1, fourth-order Runge-Kutta (p.493); pulses 30 ms (p.493).

### 5.3 Unprinted quantities

KG14: E, F, H and L; the commitment update c^M_j; the singleton weight (eq 8 at |J| = 1); initial values of c_j and Z_i; the integration method and step.

cARTWORD: E_excit, E_inhib, E_leak, the conductance functions and C_m (eqs 1, 2); the integration step and method (p.449 gives neither); the noise generator and seed; initial activities and gates; the learning rate of W (not simulated).

PHONET: b, c and R_tonic separately (only the products are printed); epsilon (p.1486, "small"); the surround width and the detector count in F; the function h(R_g); the time step; the null-model coefficients n1 to n7 (Table 3 is read from the text dump only).

ARTPHONE: epsilon (eq 10); the input amplitude (drawn near 0.1 in Figs 10 to 13); kappa for Figs 10 to 15; time unit of the integration step; whether r carries across trials (the text implies it does).

SPINET: the pitch-channel range and spacing; the winner-take-all implementation; the gain of the rippled-noise stimuli; the amplitude m of eq 15; the unit of f and of each sigma.

ARTSTREAM: the frequency unit of f and of every sigma; the number of pitch units per stream and the pitch range; the range of k in the harmonic sums; the time step and integration method; the initial conditions; the input level scaling; the time unit of alpha in eq 6.

1986 and 1987 masking field: the integrator and step; the initial state; the seed of the random draws; the dynamics of Stages 1 to 3 in 1987 Fig 15 (no equation apart from eq 5); the change of variables that puts eq 1 in Cohen-Grossberg form (asserted, p.1867). Cohen and Grossberg 1983 prints the change of variables for the shunting network (1.12.272 eqs 28 to 32, p.819), not for the masking field; the masking-field reduction is given from the KG14 and LIST PARSE code in `papers/1.12.272.md` §11 and is [inferred].

## 6. Interfaces

Signals into and out of the subsystem. The source and target subsystem numbers follow the README. Where the held paper names no subsystem, the mapping is marked [inferred].

| Source | Target | Signal | Sign | Type | Time scale | Locator |
| --- | --- | --- | --- | --- | --- | --- |
| S08 item working memory [inferred from 1.12.330 eq 2] | chunk field c_j | x_i Z_i, the item activity through its gate | excitatory | driving | per item (0.75 pulses) | 1.12.330 eq 6, eq 7 |
| S09 chunk field | S08 item working memory | eta H(Y) f2 M_ji, the list read-out | excitatory | modulatory top-down | resonance | 1.12.302 eq 13 |
| S09 chunk field | S08 item working memory | u_j+ z_ju, gated by H(w_i) | excitatory | gating and top-down | ms | 1.12.389 eq A1 |
| S09 chunk field | S09 chunk field | D abs(J) f(c_j) self-excitation; g(c_k) off-surround | excitatory; inhibitory | within field | fast | 1.12.330 eq 6 |
| S07 matching and search | chunk c_j | R_j reset, multiplicative on bottom-up and self inputs | inhibitory (gating) | reset | event | 1.12.330 eq 11 |
| S07 matching and search | list node u_j | arousal a (eq 13) | inhibitory | reset | within chunk integration | 1.12.311 eqs 12 to 14 |
| S07 | S09 F2 | orienting reset wave | negative | reset | fast | 1.12.322 Fig 17 (no equation) |
| S14 laminar | S09 LTM traces | sampling signal f(x^(3)) | positive | learning signal | fast feedback, slow learning | 1.12.322 eq 5, Fig 15 |
| S10 basal ganglia [inferred] | G^L gate | gating of list feedback | excitatory | gating | resonance | 1.12.302 section 7, text only |
| S10 catecholamine [inferred] | learning transmitter | modulatory action on learning | modulatory | modulatory | slow | 1.12.322 p.1885 |
| S11 timing | ARTPHONE rate fields | g(r) on all rates | multiplicative | modulatory | window tau = 350 ms | 1.12.311 eqs 2, 9 to 11 |
| S11 timing | PHONET integration | g(T) on S's integration rate | multiplicative | modulatory | vowel-scale | 1.12.585 eqs 4, 5, 9 |
| S01 front end | PHONET transient channel | R_f = k_r R | excitatory | driving | fast (epsilon) | 1.12.585 eq 1 |
| S01 front end [inferred] | ARTWORD item field | I_i | excitatory | driving | per segment | 1.12.389 eq A1, A6 to A8 |
| S01 front end [inferred] | SPINET stage 2 | sampled sound | excitatory | driving | 62.5 microseconds | 1.12.413 section 7 |
| SPINET P(p, n) | ARTSTREAM pitch layer | pitch strength | positive | driving | 25 ms window | 1.12.413 section 7; 1.12.324 section 7 |
| ARTSTREAM spectral layer | f-T plane (S04 [inferred]) | specific excitation and nonspecific inhibition | both | feedback | not printed | 1.12.324 section 7 |
| S14 laminar | cARTWORD layer 6 to layer 4 | e F_i Z^FE_i, inside the layer 4 excitatory bracket | excitatory | driving | item | 1.12.302 eq 8 |

## 7. Results the subsystem must reproduce

Printed targets, as the papers give them. Only the counts and the printed fit statistics are numbers a build can test. The rest is qualitative and listed so that a build knows what it must show.

| Model | Result | Printed number | Measure | Locator |
| --- | --- | --- | --- | --- |
| KG14 | Chunks for field sizes 4, 5, 6, 7, 8, 9 items | 64, 205, 516, 1099, 2080, 3609 | count (checks by the formula sum k! C(n,k), k = 1 to 4) | 1.12.330 section 6, p.12 |
| KG14 | Chunks with one or two redundant copies (4 and 5 items) | 128, 192; 410, 615 | count | 1.12.330 section 6, pp.13 to 14 |
| KG14 | Unsupervised learning, weaker noise: sequences learned to a unique chunk | 122 to 135 of 205 (59 to 66%) | count | 1.12.330 section 6, p.15 |
| KG14 | Supervised resets learning 4-3-2-1, successive presentations | 7, 3, 1, 1, 1, 0 | count | 1.12.330 section 6, p.17, Fig 13 |
| KG14 | Learning convergence | weights reach ground truth; supervised faster | qualitative | 1.12.330 Figs 14, 11 captions |
| 1986 | One active item activates the nodes it feeds | 44 nodes (item {0}) | count | 1.12.303 section 6 R2, Fig 6 |
| 1986 | List {0, 1} activates 82 nodes, one {0,1} node stays active | 82 | count | 1.12.303 section 6 R3, Fig 9 |
| 1986 | Partial-choice maxima (Figs 14 to 16) | 0.163, 0.07, 0.007; 0.246, 0.04; 0.184, 0.004 | printed in text | 1.12.303 section 6 R5, p.13 |
| 1987 | Same items in another order select different nodes | none | qualitative | 1.12.322 section 6, Fig 4c, 4d |
| 1987 | Maximal STM, nodes with one, two, three pathways from {0} | 0.163; 0.07; 0.007 | printed in text | 1.12.322 section 6, p.1876 |
| 1987 | {0,1} node, pattern {0} then {1} | 0.246 (other nodes 0.04) | printed in text | 1.12.322 section 6, p.1876 |
| 1987 | {0,1,2} node | 0.184 (subfield {0} 0.004) | printed in text | 1.12.322 section 6, p.1876 |
| 1987 | LTM maxima, eight panels of Fig 11 | 1.025, 1.057, 1.123, 1.641, 3.038, 5.427, 7.814, 8.524 | printed in figure (panel order inferred) | 1.12.322 section 6, p.1881 |
| cARTWORD | Phonemic restoration: list chunk 1-2-3 wins after items 2 and 3 | none | qualitative | 1.12.302 section 6 R1 to R4, Figs 3, 5, 6, 7 |
| cARTWORD | Restored-percept peaks for items 1, 4, 5 (Fig 7) | about 205, 290, 395 ms | figure-read, approximate | 1.12.302 section 6 R4 |
| cARTWORD | jTRACE comparison | none | qualitative | 1.12.302 section 6 R5, Figs 8, 9 |
| PHONET | Fit to Schwab data alone | rho-squared 0.9950725; F(13,7) = 119; chi-squared 31 | fit statistic | 1.12.585 section 6, Table 2 |
| PHONET | Fit to ML alone | rho-squared 0.992907; F(13,51) = 548; chi-squared 82 | fit statistic | 1.12.585 section 6, Table 2 |
| PHONET | Fit to combined data | rho-squared 0.988409; F(13,72) = 472; chi-squared 213 | fit statistic | 1.12.585 section 6, Table 2 |
| PHONET | Null model comparison | Z = 0.65 (Schwab, not significant); Z = 4.174 (ML); Z = 2.96 (combined) | test statistic | 1.12.585 section 6, p.1493 |
| ARTPHONE | Repp curves, six conditions | mean probability error 14% | mean absolute error, no per-curve table | 1.12.311 section 6, p.495 |
| ARTPHONE | Boundary gap, single-cluster to single-geminate | about 150 ms in simulation and in data | compared, not fitted | 1.12.311 section 6, pp.486, 495 |
| ARTWORD | Single-word response probabilities | 91% of variance, 88 points, 8 fitted response parameters | fit statistic, global only | 1.12.389 section 6, p.40 |
| ARTWORD | Resonant transfer, competitive teaming | GREAT resonates near 350 ms, CHIP near 520 ms (Fig 14C) | qualitative | 1.12.389 section 6 |
| ARTSTREAM | Two inharmonic tones, two streams; tone-silence-tone; crossing glides; Steiger diamond | none | qualitative | 1.12.324 section 6 |
| SPINET | Mistuning effect up to about 3%, negligible at about 8% (data of Moore et al. 1985) | model curve not printed | qualitative | 1.12.413 section 6, p.866 |
| SPINET | Narrow noise bands at 500 Hz: one peak near 497 Hz (1/10 octave), two peaks near 470 and 540 Hz (2/5 octave) | strengths about 4.1, 1.8, 1.1 | axis read by eye | 1.12.413 section 6, Fig 10 |
| SPINET | Quasi-FM, n = 12 (f0 = 167 Hz) and n = 11 (f0 = 182 Hz) | peak at 167 Hz and dip at 333 Hz; peaks at 182 and 364 Hz | from captions | 1.12.413 section 6, Figs 16, 17 |

## 8. lamina status

Code in `src/main/java/com/hellblazer/lamina/cortical/`. Each row was read at the cited lines unless marked [extract], which means the extract read it and the claim was not re-checked here.

| Component (file:line) | Cites | Matches print | Departures and engineered constants |
| --- | --- | --- | --- |
| `kg14/Kg14Params.java:16-50` | KG14 eqs 1 to 12 (comments give eq and page) | A, B, time scale 4, D, R, eps, lambda, mu, p = 3/(10 sqrt 3), F0, G0, exponent 2, threshold 0.2, alpha 0.001, MAX_LIST 4 all match the print | LIST_CAP = 5 (line 39), T_END = 30 (line 40), CHOSEN = (E 1, F 10, L 17.7828, H 562.341) (line 43), calibrated on RDR-094 discovery 13. The comment on line 31 reads "eq 12 p. 011"; eq 12 is on p.12 and the value is printed on p.15. |
| `kg14/Kg14Selection.java:43, 105-110` (PRINTED) | KG14 eq 6 and eq 10 (javadoc lines 15 to 16) | FactoredMasking with includeSelf = true and normalizer = the field's own sum, which is the printed D_J | None in PRINTED. SizeNormalized (lines 117 onwards) and SoftmaxPool are departures, recorded as such (RDR-100). |
| `kg14/Kg14Circuit.java:208-209, 212` | KG14 eqs 6, 9, 10 | f and g are Hill signals of exponent 2 with squared constants F0^2 and G0^2 (lines 208, 209); self term R D abs(J) (line 212) | Off-surround read as every item outside J with weight 1 (javadoc lines 60 to 65; the print leaves the excluded index free, see section 10). Gates off by default (`Kg14Gates.java:23`). Gated self term is a departure (javadoc lines 71 to 76). |
| `kg14/Kg14Description.java:106-109` | KG14 eq 8 | W = (1/s)(1 - p_s) + r p_s with p_s = P sqrt((s+1)/(s-1)) (line 109) | Singleton W = 1 (lines 106 to 107): the print is undefined at abs(J) = 1 (1.12.330 section 9, item 5). |
| `pathway/InstarLaw.java:10` | KG14 eq 12 (cited as p.11) | Form matches KG14 eq 12 and eq 13 equilibrium | Comment says p.11; eq 12 is on p.12. |
| `pathway/FactoredMasking.java:5` | "eq 17, p. 455" (no paper named) | Form matches the normalized kernel of 1986 and 1987 (eqs 9, 14, 19; A8, A13, A21) | The page 455 is cARTWORD's list-chunk page (1.12.302 eq 17). KG14 has no eq 17. Attribution needs correcting (section 9). |
| `cartword/CartwordCircuit.java`, `LowerParams.java`, `UpperParams.java` | cARTWORD eqs 4 to 20 | f1 half-saturation 1e-4 (0.01 squared), f2 1, g 0.04 (0.2 squared, UpperParams.java:67), gate and drive constants as in section 5.2 [extract] | PRINT default. Input amplitude 0.1 (`CartwordProtocol`), explicit Euler dt 0.0025, deterministic noise (OR-2, OR-4, OR-5, OR-6, OR-7, OR-8, OR-18 per the extract). |
| `cartword/Departures.java` | cARTWORD eq 17 item signal | D1: Hill item signal, half-saturation 0.04, gain 0.4 (line 34); D3: thresholded (line 48) | No D2 defined (grep found none). Engineered. |
| `kernel/Kernels.java:29` | 1987 eq 1 and KG14 eq 6 in shunt form | shuntRate = -decay x + (ceiling - e x) P - (x + floor) Q | No slot for an inhibitory coefficient E on Q, and none is needed: the KG14 E folds by Rule F3 (S15 §4.1), which multiplies each inhibitory coefficient by E and sets the floor to F (`Kg14Circuit.java:220-223`). CHOSEN has E = 1, and `Kg14KitTest.java:99` builds E = 2 and E = 0.5 [extract, 1.12.351 note; code read]. |
| `kernel/Kernels.java:46-48` | habituative gate, ARTPHONE eqs 4 to 6, KG14 eq 7 | habituativeRate = eps(1 - z) - z(lambda s + mu s^2) | none |
| `kernel/Kernels.java:60` | rectified | [x - gamma]+ | none |
| `kernel/Kernels.java:66-67` | Hill | u^n / (h2 + u^n) | none |
| `match/MatchReset.java:37, 47` and `match/MatchParams.java:6, 10` | cite "Boardman, Grossberg, Myers and Cohen 1997" eqs 13 and 14 | Eqs 13 and 14 match 1.12.311 eqs 13 and 14 (p.497) | Wrong author list (section 9). Orienting drive uses L1 norm (javadoc lines 23, 33), where ARTPHONE eq 12 is Euclidean. Time constant tauA engineered. |
| `match/MatchParams.java:47-50` | kg14() | psi = 1 | Fig 18 of ARTPHONE uses psi = 20 [1.12.311 section 4]; psi = 1 is engineered (lamina-63u). |
| `pathway/Masking.java`, `DenseMasking.java`, `FactoredMasking.java` | the masking kernel | normalized kernel of section 4.2 | Pool choice made by Kg14Selection. |
| `cartword/ChunkCode.java:47` | cARTWORD eq 17 p.455 | list weights 0.15, 0.1, 0.05 by position | matches (1.12.302 p.455) |

Not built. PHONET, ARTPHONE's chunk field, ARTWORD, SPINET and ARTSTREAM have no class in the main tree. A search for SPINET, ARTSTREAM, PHONET, ARTPHONE, Repp, gammatone and Poisson found none; the only hits for the ARTWORD string are "cARTWORD" (grep). ARTPHONE's gain g(r) (eqs 2, 9 to 11), its match in Euclidean form (eq 12), and the Repp protocol are absent. Poisson random growth (1986 eq 1) is absent. The 1987 structurally stabilized design (Fig 15) is absent. KG14's top-down path is absent because the print has none. No code cites 1.12.303 or 1.12.322 (grep for "Cohen" found only MatchReset.java:37, which cites the ARTPHONE paper).

## 9. Corrections and inconsistencies

Corrections to the round 1 report (spec-r1-S09 parts 1 to 3), in the order of the report.

1. Part 1, section 5, says the unsupervised set is "all 205 sequences of five items". The field has five items, and the 205 chunks are sequences of one to four items drawn from them: 5 + 20 + 60 + 120 = 205 [1.12.330 section 1 and section 7.1].
2. Part 1, section 3, eq 8, reads p_|J| as "p_J + 1/(J-1)" from a garbled dump. The rendered print is p_|J| = p sqrt((|J|+1)/(|J|-1)) [1.12.330 eq 8, rendered p.11]. Part 2, C3, is resolved by this.
3. Part 1, section 3, eq 11, gives two reset branches. The print has three cases, and the case c_j <= 0.2 with commitment to J is undefined [1.12.330 eq 11, p.12].
4. Part 2, C4, and part 3's correction both say the off-surround index is consistent. The print leaves the index of the feedforward off-surround free: i is bound only inside the bottom-up sum over i in J [1.12.330 section 9, item 3]. The "consistent" reading is an interpretation, and it is recorded here as one.
5. Part 2, C7, gives g0 = 16 for 1987 from "Section I, Parameters". The value is printed in the Appendix, p.1889 [1.12.322 section 4]. The 1986 value, g0 = 0.16, is printed on p.21 and checked on the render [1.12.303 eq 21 and section 4]. Part 1 had not read 1.12.303.
6. Part 1 reads 1.12.389 and 1.12.311 as abstract only or unread, and reads 1.12.324 and 1.12.413 from slices. All four are read whole in the extracts. 1.12.389 is the 1999 TR preprint of ARTWORD, not the 2000 journal text.
7. Part 1 lists 1.12.303 among the papers not read. It is read whole, and its equations and constants are printed on the render [1.12.303 section 3 and section 4].
8. Part 1, section 5, gives the Figure 11 presentation counts (77 at trial 16,000; 442 at trial 90,000). The counts at trials 32,000 and 54,000 in the same caption do not fit the protocol [1.12.330 section 9, item 9].

Corrections to the S15 and other reports that depend on S09 papers.

9. The S15 report cites ARTPHONE "eq A5" for the habituative gate. ARTPHONE has no appendix and no eq A5; its gate is eqs 4 to 6 [1.12.311 section 9, item 7].
10. The S15 report's reading of KG14 eq 7 as a constant lambda is wrong. The print is lambda x + mu x^2 [1.12.330 eq 7, p.10; section 10, S15 item].
11. The S15 report lists 1.12.373 as the 2012 book. The extract is the 2013 Neural Networks review, with no parameters [r2 notes; not re-read here].

Corrections to the extracts that S09 uses (this document's own level 1 files, corrected here).

12. `papers/1.12.322.md` section 11 says `FactoredMasking` comments cite "KG14 eq 17 (p. 455)". The comment reads "eq 17, p. 455" with no paper named. KG14 has no eq 17. The page points to cARTWORD eq 17 [`pathway/FactoredMasking.java:5`].
13. `papers/1.12.322.md` section 11 gives the growth rule at `Kg14Description.java:111`. It sits at line 109 [`kg14/Kg14Description.java:109`].
14. `papers/1.12.330.md` section 11 and the round 1 report give the instar comment as "p. 11". Eq 12 is on p.12 [`pathway/InstarLaw.java:10`].

Corrections in lamina source comments and citations.

15. `match/MatchReset.java:37, 47` and `match/MatchParams.java:6, 10` cite "Boardman, Grossberg, Myers and Cohen 1997". The paper that prints eqs 13 and 14 with that numbering is Grossberg, Boardman and Cohen 1997, JEP:HPP 23, 481 to 503 (1.12.311, eqs 13 and 14 on p.497). Boardman, Grossberg, Myers and Cohen is 1999, Perception and Psychophysics 61 (1.12.585), with no eqs 13 and 14 of that kind.
16. `match/MatchReset.java` javadoc, lines 23 to 24 region, cites ART 2 eq 20 for the L2 normalization of u. In 1.89.25 that normalization is eq 6 [1.89.25 section 3 table, row "Normalized middle"].
17. `cortical/pathway/FactoredMasking.java:5` attributes "eq 17, p. 455" to no paper. Its locator matches cARTWORD eq 17 [inferred].
18. `kg14/Kg14Params.java:31` comment "eq 12 p. 011" should read p.12 for the equation and p.15 for the value.

Catalog metadata.

19. 1.89.25 (ART 2) has catalog year 2003. The paper is 1987 [round 2 notes].
20. 1.12.413 (SPINET) has empty author and year in the catalog. The print is Cohen, Grossberg and Wyse 1995, JASA 98(2), 862 to 879 [1.12.413 title page].
21. 1.12.389 (ARTWORD) is catalogued at pages 737 to 767, and its DOI in the record gives 735. The TR text read here does not settle which is right [1.12.389 section 9].
22. 1.12.324 (ARTSTREAM) has catalog year 2003; the print year is 2004. Received and accepted dates are 2003 [1.12.324 header].

Two conflicts between extracts, recorded in place.

23. The 1986 and 1987 papers print the same partial-choice maxima (0.163, 0.07, 0.007, 0.246, 0.04, 0.184, 0.004). The 1986 paper attributes them to Figs 14 to 16 with C = 0.125 and F = 8704 [1.12.303 section 6, R5]. The 1987 paper attributes them to Figs 6a, 6d and 7b with the same C and F [1.12.322 section 6, p.1876]. See section 10.
24. The 1987 paper's Eq A25 writes |K| (1 + |K u J|) with a union. Eq 1 and A9 write the intersection. The render confirms the union on p.1889. Treat it as a typo [1.12.322 section 9, item 1].

## 10. Open items

Each item names the missing paper or the record that would settle it.

1. KG14 E, F, H and L are not printed in the text, the captions, or the Figure 6 image [1.12.330 section 4]. The KG14 supplement and the RDR-094 calibration record would settle them. Neither is held. The four values in `Kg14Params.CHOSEN` are a calibration, not a print.
2. KG14 eq 8 at abs(J) = 1 and the eq 11 branch for c_j <= 0.2 with commitment to J are not printed [1.12.330 section 9, items 5 and 6]. The authors' code would settle them. It is not held.
3. The KG14 feedforward off-surround, L sum over k != i, does not say which items are excluded [1.12.330 section 9, item 3]. Lamina takes every item outside J with weight 1 (`kg14/Kg14Circuit.java:60-65`). The supplement or the authors' code would settle the reading.
4. The 1986 and 1987 partial-choice maxima are attributed to different figures (section 9, item 23). Rendering 1.12.303 Figs 14 to 16 and 1.12.322 Figs 6 and 7 would show which panels they come from. Print page 1876, which carries the 1987 values, was not rendered [1.12.322 header, "How read"].
5. The 1987 full-system learning rate is eps = 0.01 in the text (p.1878) and 0.1 in the Fig 11 caption (p.1890). The F value is 1088 in the text and 8704 in most figure lists (p.1889). The run notes would settle which holds for the full system.
6. cARTWORD eq 17 places the self-excitation gate inside f2. The text at p.455 places it outside [1.12.302 section 9]. Lamina has both options. The intended form is not stated in the held papers.
7. cARTWORD eq 14 has Z^IX on the right-hand side of a Z^IY law. The code uses the gate's own state [1.12.302 section 9]. The authors' code would settle the typo.
8. cARTWORD's input amplitude is not printed. The 0.1 value is read from the Fig 7 axis, and lamina's reading A uses 0.05 fitted to digitized traces [1.12.302 section 4; `cartword/CartwordProtocol.java:36`]. The figures' digitized data are not held.
9. PHONET eq 3 omits R_tonic from its denominator. Eq 1 at equilibrium gives it [1.12.585 section 9, item 1]. The paper does not discuss this, and the closed form (eq 10) inherits the omission. The null-model coefficients (eq 13, Table 3) were not checked on the render (p.17 was not rendered). Rendering p.17 of 1.12.585 would settle the table.
10. PHONET's b, c and R_tonic are not separately identifiable from the printed products (Table 1 gives b spanning 9.5 x 10^-10 to 0.44 [1.12.585 section 4]). A build needs a stated choice of which to fix.
11. ARTPHONE eq 17 exponent is unreadable at render resolution [1.12.311 section 3]. The FLMP comparison is not part of ARTPHONE, so this does not block a build.
12. ARTWORD's journal text (Psych Rev 2000) is not held. The TR preprint's fitted response parameters theta_1 to theta_8 are not printed [1.12.389 section 4]. Grossberg and Myers 2000 (journal) would settle whether the values carry over.
13. SPINET eq 14 (root or reciprocal) and eq 15 (amplitude m) are unresolved [1.12.413 sections 3, 9]. A render of p.873 at higher resolution would settle eq 14.
14. ARTSTREAM eq 17 has no minus sign on the decay, unlike eqs 7 and 18, and eq 21 gives a neighbourhood reading that the prose contradicts [1.12.324 section 9]. The 1994 technical report (Govindarajan et al.) is not held.
15. The TRACE exchange is held: Magnuson 2015 (JASA 137:1481-1492, 1.89.38) replies to cARTWORD (1.12.302), and Grossberg and Kazerounian 2016 (JASA 139(4), proof copy, 1.12.316) replies to Magnuson. KG14's section 8.13 claim that TRACE duplicates nodes holds: Magnuson states that a phoneme detector is reduplicated every three time slices (p. 1481), and the 2016 reply gives the same (sec VII D, pp. 20 to 21) (`papers/1.89.38.md` §10; `papers/1.12.316.md` §10). The answer on repeated items is an argument, not a run: no cARTWORD simulation with a repeated phoneme is reported in 1.12.316 or 1.12.302. Answered; what stays open is the repeated-item case, which no held paper simulates. The 2016 Fig 4 caption cites Averbeck Fig 9(a); the panel reprinted is Averbeck 2002 Fig 2 (`papers/1.12.316.md` §9).
16. Stability of the masking field rests on Cohen and Grossberg 1983 (1.12.272), cited as ref 22 in 1.12.322. The 1983 paper is held and extracted: the Liapunov function is eq 21 (p.818) and the conditions are Theorem 1 (p.820). The paper predates the masking field. With the item activities, habituative gates, weights, reset gates, chunk gates and the `ResonantList` loop frozen, the KG14 chunk field (eq 6) and the LIST PARSE chunk field (eq 5) are Cohen-Grossberg systems: 1 + abs(K cap J) is symmetric, abs(K) goes into d_K and 1/N_J into a_J, and the positivity condition holds because A F > 0. g has a threshold, so the result is for almost every parameter set (Corollary 3), not every one [inferred from the code, `papers/1.12.272.md` §11]. This is the change of variables 1.12.322 asserts on p.1867. S15 owns the check (S15 sec 4.9).
17. The 1976 instar eq 6 (`dz/dt = (-z + Theta_i) x_2j`) is the ancestor of the instar law, and `InstarLaw` does not match it [r2 notes, 1.12.278]. The 1.12.278 extract is held and should be read by the S15 writer before the instar form is recorded as settled.
18. The item working memory of stage A rests on KG14 eqs 2 and 3 as printed. S08 owns the check. KG14 eq 2 is STORE 2 term for term, and its constants A = .01 and B = .7 are printed together in Bradski, Carpenter and Grossberg 1992 (1.12.256 Fig 5 caption, p. 5; sec 4, p. 6), which matches `Kg14Params` X_INPUT and X_DECAY; the 1994 paper does not print them together (`papers/1.12.256.md` §10, §11; `papers/1.12.271.md` §11). KG14's y rate 5 (eq 3) differs from the 1992 rate 1 (eq 2).
19. Repp et al. (1978), Miller and Liberman (1979), Schwab et al. (1981) and the Repp (1980) data are not held. The PHONET, ARTPHONE and ARTWORD fits are checked against the paper's own tables, not the data.
