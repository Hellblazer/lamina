# Speech and language: family guide

## Scope

The family holds 32 records, from Grossberg 1987 (1.12.399) to two 2025 papers, Grossberg (1.12.321) and Dekker, Rasilo and de Boer (1.12.358). Thirteen records are models, six are model applications, two are reviews, ten are theory papers with no equations, and one, Grossberg and Stone 1986 (1.12.335), is classed as other. Grossberg is an author on 23 of them. The other nine are the DIVA production line (Guenther 2006, 1.89.32; Bohland, Bullock and Guenther 2010, 1.89.3; Guenther and Vladusich 2012, 1.89.37), the Carpenter group's vowel and ARTMAP work (Carpenter and Govindarajan 1993, 1.12.243; Carpenter and Govindarajan, 1.12.248; Carpenter and Wilson, 1.12.249), Hartley and Houghton 1996 (1.12.497), Magnuson 2015 (1.89.38) and Dekker et al. 2025 (1.12.358).

Catalog years run from 1987 to 2025. Carpenter and Govindarajan (1.12.248) and Carpenter and Wilson (1.12.249) carry no year on any page. The catalog gives 1993 for 1.12.243 and 1997 for 1.12.249, and the text of 1.12.249 does not confirm the 1997 year. The title list (papers.md) gives every paper by year, authors, title and tumbler, and this guide settles only the works it names.

The family covers serial order and short-term memory, list chunking, speech perception and word recognition, rate-invariant phonetic percepts, vowel normalization, speech production, and the reviews that restate these models. Most of its models are simulations of published phenomena (the Repp data, Miller and Liberman, Schwab et al., Peterson and Barney), and only one of its twelve reviews and theory papers (1.12.373) prints numbered equations.

## How the models developed

1. The serial-order base. Grossberg 1987 (1.12.399) derives serial-order behavior from embedding-field equations with short-term and long-term traces. It adds outstar factorization (pp. 18 to 21), avalanche and context-modulated avalanche (pp. 24 to 28), hierarchical chunking by instars and planning nodes (pp. 30 to 33), STM read-out with LTM order gradients (pp. 34 to 40), shunting competition with a quenching threshold (pp. 43 to 48), the LTM invariance principle (pp. 72 to 77) and a self-similar masking field (pp. 80 to 90). It uses earlier Grossberg and Carpenter and Grossberg work and gives no simulations of its own. Grossberg and Stone 1986 (1.12.335) applies the same resonance account to word recognition and lexical decision. Its list-level masking field gives longer sublists a prewired competitive STM advantage (p. 15), and its LTM learning law is Equation 1 (p. 9).

2. The auditory front end. Cohen and Grossberg 1997 (1.89.31) splits the peripheral speech signal into a sustained channel of coincidence detectors (p. 6) and a transient channel built from a fast excitatory cell inhibited by a slow interneuron (p. 7). The composite transient detector peaks at the onsets and offsets of stop bursts (p. 10). Schematic figures show the positive and negative transient pools responding to fricatives and to vowel onsets and offsets (pp. 11 to 15).

3. Rate-invariant phonetic perception. Grossberg, Boardman and Cohen 1997 (1.12.311) presents ARTPHONE. It has a shunting item working memory, a list chunk level, habituative transmitter gates (p. 11) and an automatic gain control driven by input density (pp. 10 to 11). It attributes the cluster boundary to mismatch reset (p. 17) and the geminate boundary to habituative collapse (p. 14), and it places the geminate-cluster gap near 150 ms (p. 15). The paper cites Boardman, Cohen and Grossberg 1993 as the earlier version of the model, and the collection does not hold that work.

4. A separate line of short-term memory for nonwords. Hartley and Houghton 1996 (1.12.497) builds a connectionist store that keeps syllable structure apart from phoneme content, with a sonority-based template (p. 8) and competitive queuing over syllables (p. 10). It builds on Burgess and Hitch (1992) and Houghton (1990) rather than on the Grossberg line, and its queuing read-out is credited to Burgess and Hitch 1992.

5. Applied vowel classification. Carpenter and Govindarajan 1993 (1.12.243) and the undated Carpenter and Govindarajan record (1.12.248) apply fuzzy ARTMAP, as defined in Carpenter et al. 1992, to speaker normalization of the Peterson and Barney vowels. The bark-based difference features reach 83.1 percent on the test set for fuzzy ARTMAP (p. 3 of 1.12.243; p. 4 of 1.12.248).

6. Word-level chunking. Grossberg and Myers 1999 (1.12.389, and a second record at 1.12.460) extends ARTPHONE to ARTWORD. It adds a list-chunk masking field of graded length (p. 61), resonant transfer across silences (p. 33), competitive teaming (p. 38) and habituative collapse (p. 16). An eight-parameter fit to the 44 silence-noise stimuli of Repp et al. (1978) accounts for 91 percent of the variance (p. 42 of 1.12.389; Sec. 7.3 of 1.12.460, with Fig. 15 on p. 47).

7. Phonetic transient and sustained working memories. Boardman, Grossberg, Myers and Cohen 1999 (1.12.585) presents PHONET. A transient working memory gain-controls the integration rate of a sustained working memory (pp. 10 to 11). The sustained-to-transient ratio, passed through a cumulative Gaussian, fits the Miller and Liberman (1979) and Schwab et al. (1981) data with a combined rho-squared of 0.9884 (Table 2, p. 16). A null model fits the Schwab data about as well and the Miller and Liberman data worse (p. 17).

8. Reviews that consolidate steps 3 to 7. Grossberg 1999 (1.12.365) restates ART as a theory of conscious resonance and gives the layer 6 to layer 4 circuit (p. 24). Grossberg 2000 (1.12.323) summarizes the variable-rate speech model (pp. 19 to 20), and Grossberg 2003 (1.12.356) summarizes ARTPHONE, ARTWORD, PHONET, SPINET and ARTSTREAM. The 2003 review states that one resonance scheme covers speech, word recognition and streaming, and it adds no new simulation.

9. Vowel normalization by cortical strip maps. Ames and Grossberg 2008 (1.12.372) proposes NormNet. An Anchor Map selects the lowest active frequency by on-center off-surround competition (p. 11), coincidence detection shifts Stream Map activity into the anchor strip (pp. 11 to 12), and a diagonal sum reads out the normalized spectrum (p. 13). It identifies 79.96 percent of held-out tokens on average (Table II, p. 21). The main configuration trains on 400 tokens drawn from the 1,520-token database, and the remaining tokens form the test set (p. 20). Without the normalization stage the classifier reaches 71.95 percent (pp. 25, 28).

10. The production line. Guenther 2006 (1.89.32) describes DIVA in words, with auditory error cells in the posterior superior temporal gyrus, particularly the left planum temporale (p. 6), and a cerebellar role in the feedforward system that the paper hypothesizes (p. 8). Bohland, Bullock and Guenther 2010 (1.89.3) adds GODIVA, with an IFS phonological queue (pp. 11 to 12), a pre-SMA frame queue (pp. 13 to 14) and a basal ganglia gate (pp. 14 to 15). It is the only production record in the family that prints equations (14 of them).

11. Chunking with a laminar cARTWORD. Grossberg and Kazerounian 2011 (1.12.302) builds a two-area laminar model. It has shunting feature and item cells (p. 13), a list-chunk gate (p. 13), an Item and Order working memory (p. 15), a masking field of list chunks (p. 15) and three feedback loops that produce resonance (p. 10). It restores a noise-replaced item, treats a silence as a break in the resonant wave, and compares itself with TRACE (p. 17).

12. Learning the masking field. Kazerounian and Grossberg 2014 (1.12.330) adds a learning rule to STORE 2 and the masking field. The adaptive filter learns unsupervised with balanced initial weights and slow learning (p. 15) or supervised with an algorithmic ART-style reset (pp. 11 to 12). Five items with sequences up to length four give 205 chunks, and the strict unsupervised condition learns each sequence to its own chunk (p. 16).

13. The dispute over TRACE. Magnuson 2015 (1.89.38) re-runs the 2011 "luxury" simulations with stimuli that replace stretches of the TRACE input with Gaussian noise or zeros, instead of inserting a noise phoneme or a true-silence phoneme, and reports that TRACE then shows greater early activation of a noise-replaced phoneme than of a silence-replaced one. Grossberg and Kazerounian 2016 (1.12.316) replies that Item-Order-Rank coding stores repeated items without time-specific units (p. 8), recreates two of Magnuson's TRACE figures (pp. 17, 18), and concludes that TRACE activates phonemes with no input (p. 20).

14. Theory syntheses from 2013 to 2025. Grossberg 2013 (1.12.373) states four general laws (Eqs. 1 to 4) and maps ART onto the speech models. Grossberg 2020 (1.12.325), 2021 (1.12.301 and 1.12.394), 2022 (1.12.403), 2023 (1.12.313) and 2025 (1.12.321) reuse the same few models, chiefly the Item-and-Order working memory and ART. None gives a new equation, parameter or simulation. Dekker et al. 2025 (1.12.358) applies ART1 to verb inflection classes and reaches an adjusted Rand index of 0.94 on Latin at vigilance 0.06 (p. 16).

## Mechanisms and where each is defined

| Mechanism | First stated in the family | Later uses in the family |
| --- | --- | --- |
| Shunting on-center off-surround with quenching threshold | Grossberg 1987 (1.12.399), pp. 43 to 48 | Ames and Grossberg 2008 (1.12.372), p. 11; Boardman et al. 1999 (1.12.585), p. 11; Grossberg and Kazerounian 2011 (1.12.302), p. 13 |
| Outstar and instar learning | Grossberg 1987 (1.12.399), pp. 18 to 21 and 30 to 33 | Grossberg 1999 (1.12.365), p. 29 (instar); Grossberg 2013 (1.12.373), Eqs. 3 and 4; Kazerounian and Grossberg 2014 (1.12.330), p. 12 |
| Habituative transmitter gate (gated dipole) | Grossberg 1987 (1.12.399), Appendix A5 to A12, pp. 97 to 98 | Grossberg, Boardman and Cohen 1997 (1.12.311), p. 11; Grossberg and Myers 1999 (1.12.389), p. 62; Kazerounian and Grossberg 2014 (1.12.330), p. 10 |
| Self-similar masking field | Grossberg 1987 (1.12.399), pp. 80 to 90 | Kazerounian and Grossberg 2014 (1.12.330), p. 10; Grossberg and Kazerounian 2011 (1.12.302), p. 15; Grossberg 2021 (1.12.301), Fig. 14, p. 16. The original growth-rule papers are Cohen and Grossberg 1986 (1.12.303) and 1987 (1.12.322) |
| LTM invariance principle | Grossberg 1987 (1.12.399), pp. 72 to 77 | Grossberg 2021 (1.12.394), p. 39; Grossberg 2022 (1.12.403), Sections 3.6 and 3.8; Grossberg 2021 (1.12.301), Sec. 6.2 |
| Avalanche and context-modulated avalanche | Grossberg 1987 (1.12.399), pp. 24 to 28 | None recorded in the family |
| ART search, matching and orienting reset | Orienting subsystem in Grossberg 1987 (1.12.399), pp. 56 to 58, where the match rule is cited but not written; the first written match rule is Eq. 12 of Grossberg, Boardman and Cohen 1997 (1.12.311), p. 17, and Grossberg 1999 (1.12.365), p. 18, states the matching circuit in words | Grossberg 2013 (1.12.373), pp. 6 and 9; Grossberg and Kazerounian 2011 (1.12.302), p. 17; Grossberg 2021 (1.12.301), Sec. 3.8; Grossberg 2023 (1.12.313) |
| Mismatch reset in ARTPHONE | Grossberg, Boardman and Cohen 1997 (1.12.311), p. 17 | Grossberg and Myers 1999 (1.12.389), p. 14 |
| Habituative collapse as a reset | Grossberg, Boardman and Cohen 1997 (1.12.311), p. 14 | Grossberg and Myers 1999 (1.12.389), p. 48 |
| Resonant transfer and competitive teaming | Grossberg and Myers 1999 (1.12.389), pp. 33 and 38 | Grossberg and Myers 1999 (1.12.460), p. 20; Grossberg 2021 (1.12.394), p. 50 (resonant transfer in ARTWORD) |
| Item-and-order working memory | Grossberg 1987 (1.12.399) gives the STM read-out; the named Item-and-Order memory, STORE 2, is set out in Kazerounian and Grossberg 2014 (1.12.330), p. 9 | Grossberg and Kazerounian 2011 (1.12.302), p. 15; Grossberg and Kazerounian 2016 (1.12.316), p. 2; Grossberg 2021 (1.12.394), pp. 34 and 36 |
| Item-Order-Rank coding | Grossberg and Kazerounian 2016 (1.12.316), p. 8 | Grossberg 2021 (1.12.394), p. 54; Grossberg 2022 (1.12.403), Section 3.14; Grossberg 2021 (1.12.301), Sec. 6.1 |
| Competitive queuing read-out | Hartley and Houghton 1996 (1.12.497), p. 10, credited to Burgess and Hitch 1992 | Grossberg and Kazerounian 2011 (1.12.302), p. 6 |
| Automatic gain control and rate invariance | Grossberg, Boardman and Cohen 1997 (1.12.311), pp. 10 to 11 | Boardman et al. 1999 (1.12.585), p. 8; Grossberg 2003 (1.12.356), p. 13; Grossberg 2021 (1.12.394), pp. 64 to 65 |
| Sustained and transient channels | Cohen and Grossberg 1997 (1.89.31), pp. 6 to 7 | Boardman et al. 1999 (1.12.585), p. 11 |
| Layer 6 to layer 4 folded feedback | Grossberg 1999 (1.12.365), p. 24 | Grossberg 2013 (1.12.373), p. 15; Grossberg 2000 (1.12.323), p. 10; Grossberg and Kazerounian 2011 (1.12.302), layer labels in its state variables |
| Layer 5 to layer 6 horizontal closure | Grossberg 2021 (1.12.301), listed among its shared mechanisms (no section or figure located) | None recorded in the family |
| Anchor map and strip-map normalization | Ames and Grossberg 2008 (1.12.372), p. 11 | Grossberg 2021 (1.12.394), p. 17; Grossberg 2022 (1.12.403), Sections 4.4 and 4.5 |
| Gamma and beta oscillation with STDP | Grossberg 2013 (1.12.373), p. 19 | None recorded in the family |
| Spectral pitch resonance | Grossberg 2021 (1.12.394), p. 20 | Grossberg 2022 (1.12.403), Sections 1.3 and 1.4; Grossberg 2003 (1.12.356), p. 24 |
| VITE difference vector and VAM mismatch learning | Grossberg 2020 (1.12.325), pp. 18 and 19 | Grossberg 2021 (1.12.394), pp. 5 and 9; Grossberg 2000 (1.12.323), p. 11 |
| Speech sound map (DIVA) | Guenther 2006 (1.89.32), p. 2 | Bohland et al. 2010 (1.89.3), pp. 12 and 15 to 16; Guenther and Vladusich 2012 (1.89.37), p. 4 |
| Fuzzy ARTMAP with match tracking | Carpenter et al. 1992, not in the family (1.12.254 and 1.89.35 in the collection) | Carpenter and Govindarajan 1993 (1.12.243), p. 2, as the named classifier only, with no match rule printed; Ames and Grossberg 2008 (1.12.372), pp. 14 to 15 |
| Shared-feature inhibition for discrimination | Carpenter and Wilson (1.12.249), p. 4 | None recorded in the family |

## Port state

| Paper | Verdict | What blocks a port | Where the missing pieces are |
| --- | --- | --- | --- |
| Grossberg 1987 (1.12.399) | partly | General values for A, B, C, D, E, Gamma, epsilon and the appendix constants; closed form of h; match and reset in words only | Carpenter and Grossberg 1986a, b (absent from the collection); Cohen and Grossberg 1986a, b (1.12.303); Grossberg 1978e, A theory of human memory (not identified in the collection) |
| Grossberg and Stone 1986 (1.12.335) | no | Stage equations for choice, contrast enhancement, masking field and template matching are given in words only; alpha, the quenching threshold, lambda and d are unvalued; no integration method or step; the macrocircuit has direction but no signs, kernels or weights; the lexical decision analysis is qualitative | Grossberg 1978a; Cohen and Grossberg (in press); Carpenter and Grossberg 1985, which the paper cites for the stage equations, the masking field and the choice and matching properties |
| Carpenter and Govindarajan 1993 (1.12.243) | no | LT coefficients; LMS rate and stopping rule; fuzzy ARTMAP rules not in the paper | Carpenter et al. 1992 (1.12.254); Watrous 1993 and Widrow and Stearns 1985 (absent) |
| Hartley and Houghton 1996 (1.12.497) | partly | alpha, the function f, list duration, epsilon and the Appendix 2 learning rate are unprinted; results read by eye | Burgess and Hitch 1992 and Houghton 1990 (absent) |
| Grossberg, Boardman and Cohen 1997 (1.12.311) | partly | epsilon and pulse amplitude unprinted; step size unit; Eq. 12 is a norm ratio where the text says dot product (p. 16); Eq. 15 minimum (p. 17) | Gaudiano and Grossberg 1991 (absent); the orienting subsystem source is 1987 (1.89.21 or 1.89.25) |
| Cohen and Grossberg 1997 (1.89.31) | partly | delta, zeta, epsilon, threshold T, sampling period, e and f of A13 unprinted; cochlear filter coefficients | Delgutte 1988 unpublished cat data; Grossberg 1970 (absent) |
| Grossberg 1999 (1.12.365) | no | No rate or learning equations, parameter values or integration method; two inline conditions only (resonance inequality and reset condition, p. 30); ARTPHONE and ARTSTREAM given only in summary | ART equations in Grossberg 1976a, b and Carpenter and Grossberg 1987a (1.89.21); Gove et al. 1995 (1.12.472); ARTPHONE and ARTSTREAM sources |
| Grossberg and Myers 1999 (1.12.389) | partly | theta_1 to theta_8 unprinted and must be refitted; Section 6 input magnitude about 0.05 read from plots; eta for Sections 6.3, 6.4 and 7; integration method and step (neither named) | Grossberg, Boardman and Cohen 1997 (1.12.311); Boardman et al. 1999 (1.12.585); Repp et al. 1978 (absent) |
| Grossberg and Myers 1999 (1.12.460) | partly | integration step unprinted; theta values; input magnitudes; item naming conflict between Appendix B and Eqs. A6 to A8; Fig. 17 absent from extraction | PHONET and ARTPHONE equations; Repp et al. 1978 data |
| Boardman et al. 1999 (1.12.585) | partly | stimulus-to-unit map given only at the Schwab endpoints (p. 24); sign of Eq. 12 (p. 11); expansion point of Eq. 7; epsilon given only as small; alpha1 read differently per data set | Miller and Liberman 1979 and Schwab et al. 1981 data (absent) |
| Grossberg 2000 (1.12.323) | not-a-model | No equations, parameters or simulation protocol on any page | FACADE (Grossberg 1994); LAMINART (Grossberg 1999 and Grossberg and Raizada 2000, both cited by the paper); VITE (Bullock, Cisek and Grossberg 1998, cited by the paper; Bullock and Grossberg 1988, 1.12.363, is the nearest collection record); ART (Carpenter and Grossberg 1991) |
| Grossberg 2003 (1.12.356) | not-a-model | Review; no equations, parameter tables or simulation protocols | ARTPHONE, ARTWORD, PHONET, SPINET (Cohen, Grossberg and Wyse 1995, 1.12.413), masking field (Cohen and Grossberg 1986, 1987) |
| Ames and Grossberg 2008 (1.12.372) | partly | rho_a, rho_ab and alpha unprinted; no integration method or time step for Eqs. 4 and 5; F0 injection amount; grid size; edge handling of Eq. 8; exact classifier results not reproducible | Carpenter et al. 1992 (1.89.35) prints alpha only as a bound (alpha >= 0.001) and rho_ab only as a range (0 to 1), so those values are the port's choice; integrator and step chosen by the port |
| Bohland, Bullock and Guenther 2010 (1.89.3) | partly | No decay, bound, threshold or timing constant printed; Eq. 14 prints theta_k and theta_s; input time courses and Omega unspecified; motor loop has no equations; factor 10 unexplained | Values for the constants; time courses for u^p, u^f, alpha and Omega; learning rule for the IFS-to-SSM weights |
| Guenther 2006 (1.89.32) | not-a-model | No equations, gains, weights or time constants; no integration method | Guenther, Ghosh and Tourville 2005 or 2006 (absent) |
| Grossberg and Kazerounian 2011 (1.12.302) | partly | Integration method, step, initial state and time unit unprinted; input pulse height about 0.1 read from figures; noise sequence and seed; Eq. 14 index (Z^(I,X) against Z^(I,Y)); Eq. 17 self-excitation form | An integrator and time unit chosen by the port; the noise sequence |
| Guenther and Vladusich 2012 (1.89.37) | not-a-model | No equations, gains, time constants, learning rates or method | DIVA mathematics in Guenther, Ghosh and Tourville 2006 (absent) |
| Grossberg 2013 (1.12.373) | no | Constants A, B, D, G, H, K, L, M unvalued; vigilance rho set only at zero; f_k and g_k unspecified; no method | Raizada and Grossberg 2001 (1.12.354); Grossberg and Versace 2008 (1.12.348); Brown et al. 2004 (1.12.388); Grossberg and Pearson 2008 (1.12.454); Grossberg and Kazerounian 2011 (1.12.302) |
| Kazerounian and Grossberg 2014 (1.12.330) | partly | E, F, L and H in Eq. 6 have no values or fitting procedure, so Eq. 6 is incomplete; no method or step; input gain 0.01 in Eq. 2 and 0.1 in the text; J = 1 undefined | Values or a fitting procedure for E, F, L and H; an integrator |
| Magnuson 2015 (1.89.38) | not-a-model | TRACE equations and most constants absent; cARTWORD has no printed equations; revised feature definitions appear only as a heatmap | jTRACE (Strauss et al. 2007, absent); McClelland and Elman 1986 (absent); Grossberg and Kazerounian 2011 (1.12.302); a numeric 63-feature table |
| Grossberg and Kazerounian 2016 (1.12.316) | not-a-model | cARTWORD given only as a macrocircuit; Masking Field growth law in words; no constants; no method | Grossberg and Kazerounian 2011 (1.12.302); Kazerounian and Grossberg 2014 (1.12.330); Grossberg and Pearson 2008 (1.12.454); Silver et al. 2011 (1.12.404); Grossberg and Myers 1999 (1.12.389 or 1.12.460); a TRACE implementation with standard constants (absent) |
| Grossberg 2020 (1.12.325) | not-a-model | No numbered equations; VITE rate constants absent; VAM, DIRECT, DIVA and MOTIVATOR as block diagrams and prose | Carpenter and Grossberg 1987 (1.89.21); Carpenter et al. 1992 (1.89.35); Gaudiano and Grossberg 1991 and 1992 (absent); Bullock and Grossberg 1988 (1.12.363) |
| Grossberg 2021 (1.12.301) | not-a-model | Verbal review; no equations, constants or step size; figures give wiring only | Kernel weights and time constants from the FACADE papers, Grossberg 1994 and 1997; growth-rule constants from Cohen and Grossberg 1986 (1.12.303) and 1987 (1.12.322); layer 5-to-6 rule |
| Grossberg 2021 (1.12.394) | not-a-model | No numbered equations and no parameter table; the PHONET fit statistic (99.3 percent) is given in the running text, with no model curves printed | Grossberg 1978a, b (not identified in the collection); Grossberg and Pearson 2008 (1.12.454); Kazerounian and Grossberg 2014 (1.12.330); Boardman et al. 1999 (1.12.585); Silver et al. 2011 (1.12.404) |
| Grossberg 2022 (1.12.403) | not-a-model | Shunting membrane equations cited, not written; learned-weight laws, Masking Field growth rule, strip-map kernels and SpaN signal function unprinted; the stated numbers are the 400 ms interval, the Figure 15B gait levels and the 4 and 7 item spans | Grossberg 1973 (absent); Cohen and Grossberg 1986, 1987 (1.12.303, 1.12.322); Grossberg and Repin 2003 (1.12.346); Fiala et al. 1996 (1.12.409); Grossberg and Merrill (cited as 1996; 1.12.349 is the 1992 record); Bullock and Grossberg 1988 (1.12.363) |
| Grossberg 2023 (1.12.313) | not-a-model | Form of every adaptive weight and its learning law unprinted; What and Where activation equations, and the dynamics of the ITp, ITa and Map Field stages, absent; GO and rehearsal dynamics; unit counts; no parameter values | Grossberg 1988 (1.12.367); Grossberg and Todorovic 1988 (1.12.469); Hong and Grossberg 2004 (1.12.306); Grossberg and Hong 2006 (1.12.383); Fazl, Grossberg and Mingolla 2009 (1.12.392); Carpenter et al. 1992 (1.89.35); Dranias et al. 2008 (1.12.395); Chang, Grossberg and Cao 2014 (not in the collection) |
| Grossberg 2025 (1.12.321) | not-a-model | No numbered or displayed model equations on pp. 1 to 22; no parameter values; no connection signs or kernels for ChatSOME; no implementation or test of ChatSOME as a whole | Grossberg 2023 (1.12.313); Grossberg and Huang (1.12.329); Huang and Grossberg 2010 (absent from the collection); Grossberg and Pilly 2008 (1.12.332); Dranias et al. 2008 (1.12.395) |
| Dekker, Rasilo and de Boer 2025 (1.12.358) | partly | Initial weights of a new category; tie-breaking rule; seed beyond ten permutations; whether the ordered candidate list changes results | Carpenter and Grossberg 1987 (1.89.21); Brito da Silva et al. 2019 (1.12.391); Pellegrini 2020, Beniamine et al. 2021 and Blevins 2007 (absent); the authors' code |
| Carpenter and Govindarajan (1.12.248) | partly | LT matrix and offsets; LMS step, count and stopping rule; speaker split not named; rho-bar_a printed as 0.0 and never defined | Carpenter et al. 1992 (1.12.254); Widrow and Stearns 1985 (absent); the extrinsic report [3] |
| Carpenter and Wilson (1.12.249) | partly | Baseline vigilance, epsilon, M, L and N unprinted; phoneme-to-vector encoding absent; no clear-winner iteration limit; map-field learning in prose only | Carpenter et al. 1992 (1.12.254 and 1.89.35); Carpenter, Grossberg and Rosen 1991 (1.12.275), complement coding |

## What the family leans on

The works the family most often needs for equations or values are Cohen and Grossberg's masking-field papers, Grossberg 1978, Grossberg 1973, the ART equations, and the fuzzy ARTMAP paper.

Cohen and Grossberg 1986 (1.12.303) and 1987 (1.12.322) are in the collection. Grossberg 1987 (1.12.399), Grossberg, Boardman and Cohen 1997 (1.12.311), Grossberg and Myers 1999 (1.12.389), Kazerounian and Grossberg 2014 (1.12.330) and Grossberg and Kazerounian 2011 (1.12.302) each cite them for the masking field or its growth rule, and the 2021 papers 1.12.301 and 1.12.394 cite them again. This is the most-used source the family depends on, and it is present.

Grossberg 1978 is needed for the Item-and-Order memory and the LTM invariance principle (Grossberg 1987, 1.12.399; Kazerounian and Grossberg 2014, 1.12.330; Grossberg 2022, 1.12.403). The Grossberg 1978e cited for the Item-and-Order memory is titled A theory of human memory in the 1987 bibliography, and the collection does not identify it. The collection's 1978 Grossberg record is "Communication, memory, and development" (1.12.326), and the records do not confirm it as the cited work.

Grossberg 1973 is needed for the shunting equation (Grossberg and Kazerounian 2011, 1.12.302; Ames and Grossberg 2008, 1.12.372; Grossberg 2022, 1.12.403) and is not in the collection. Grossberg 2023 (1.12.313) cites Grossberg 1988 (1.12.367) for its shunting equations, and that record is in the collection.

The ART match and reset dynamics are cited to Carpenter and Grossberg 1986a, b, which Grossberg 1987 (1.12.399) cites without giving their equations; neither Carpenter and Grossberg record is in the collection. The 1987 ART 1 and ART 2 papers (1.89.21 and 1.89.25) are present, and 1.89.21 is the procedure that Dekker et al. 2025 (1.12.358) and Grossberg 2020 (1.12.325) take from.

Fuzzy ARTMAP is defined in Carpenter et al. 1992, which is present as 1.12.254 and 1.89.35. Carpenter and Govindarajan (1.12.243 and 1.12.248) use it as their classifier, Carpenter and Wilson (1.12.249) keep its learning unchanged, and Ames and Grossberg 2008 (1.12.372) cite it for match tracking.

Grossberg, Boardman and Cohen 1997 (1.12.311), Boardman et al. 1999 (1.12.585) and Grossberg and Pearson 2008 (1.12.454) are present and needed by the later papers for ARTPHONE, PHONET and LIST PARSE respectively. Grossberg and Pearson 2008 is the cited source for the LIST PARSE model in the 2022 chapter, and the 2013 review (1.12.373) cites it for the same LIST PARSE simulations on pages 14 and 32. It lies outside this family.

Works that the family needs and that are not in the collection, as the title list (papers.md) records them: Gaudiano and Grossberg 1991 and 1992 (VAM; the nonmonotonic habituation term); Grossberg 1968, 1969, 1970 and 1973; Carpenter and Grossberg 1986a, b and 1993; Burgess and Hitch 1992; Houghton 1990; Dell 1986 and 1988; McClelland and Elman 1986 and Strauss et al. 2007 (TRACE and jTRACE); Widrow and Stearns 1985 (LMS); Watrous 1993; Repp et al. 1978 and 1980; Miller and Liberman 1979; Schwab et al. 1981; Peterson and Barney 1952; Hillenbrand and Gayvert 1993; Delgutte 1988 (unpublished cat data); Guenther, Ghosh and Tourville 2005 or 2006 (DIVA mathematics); Pellegrini 2020, Beniamine et al. 2021 and Blevins 2007 (cell lists); Huang and Grossberg 2010 (ARTSCENE Search); and Chang, Grossberg and Cao 2014 (ARTSCAN Search).

Works the family needs that are in the collection but are not among the family's 32 records include Bullock and Grossberg 1988 (VITE, 1.12.363), Cohen, Grossberg and Wyse 1995 (SPINET, 1.12.413), Bradski, Carpenter and Grossberg 1994 (STORE, 1.12.271), Silver et al. 2011 (1.12.404), Gove, Grossberg and Mingolla 1995 (1.12.472), Raizada and Grossberg 2001 (LAMINART, 1.12.354), and Grossberg and Versace 2008 (SMART, 1.12.348).

## Corrections and disagreements

Grossberg, Boardman and Cohen 1997 (1.12.311) is recorded as correcting Boardman, Cohen and Grossberg 1993, which the collection does not hold. Boardman et al. 1999 (1.12.585, p. 19) rejects the extent-duration product criterion of Schwab et al. 1981, which is also absent.

Magnuson 2015 (1.89.38) comments on Grossberg and Kazerounian 2011 (1.12.302). Magnuson re-runs the 2011 noise and silence simulations with stimuli that replace stretches of the TRACE input, not inserted phonemes. Grossberg and Kazerounian 2016 (1.12.316) replies that TRACE activates phonemes that receive no input (p. 20). Magnuson 2015 prints two TRACE constants, the unit resting level (-0.10, p. 5) and the phoneme lateral inhibition (0.4 by default and 0.3 in one reduced check, p. 11), and no step size. Grossberg and Kazerounian 2016 gives no numeric TRACE dynamical constant. It prints only TRACE's architecture (a copy span of six slices with a copy every three) and the input cycle counts, so neither side's TRACE runs can be checked against the other's constants.

Grossberg and Kazerounian 2011 (1.12.302, p. 17) describes TRACE's silence as a built-in silence node. Grossberg and Myers 1999 (1.12.460, Section 8) says these models, TRACE among them, lack a real-time treatment of silence. The TRACE paper itself is not in the collection, so the comparison rests on these two summaries.

Grossberg and Myers 1999 (1.12.389 and 1.12.460) are two records of one title. They differ on the page of the 91 percent result (PDF p. 42 in 1.12.389, PDF p. 45 in 1.12.460) and on the page of the integration method (PDF p. 29 against PDF p. 33). 1.12.389 labels chunk 2 CHIP in Appendix B where its weights and figures make it GREAT, and Section 7 of 1.12.460 says items 5 to 7 follow Eqs. A6 to A8, which define items 4 to 6 (/t/, /tʃ/, /ʃ/). The catalog year of 1.12.389 is 2000 (open point), while the title list gives 1999 for both records. The two sources disagree and this guide does not settle it.

Carpenter and Govindarajan (1.12.243 and 1.12.248) report the same comparison on the same database, with the same 83.1 percent figure and the same extrinsic order (LT, CSi, LS, CS). They differ in title, and 1.12.243 gives the extrinsic order in its text, and 1.12.248 gives it in its abstract and refers the extrinsic results to report [3]. Whether they are one paper is not settled by the records.

Carpenter and Wilson (1.12.249) has no year on its pages. Its catalog year is 1997, which the family records as unconfirmed. The title list gives no year for the tumbler.

Guenther, Ghosh and Tourville is cited as 2005 in the DIVA record 1.89.32, whose own catalog year is 2006 (its text gives only "in press"). The 2012 theory paper (1.89.37) cites the same work as 2006.

Brown, Bullock and Grossberg is 1999 for 1.12.412 and 2003 for 1.12.388. Dranias et al. is 2007 (1.12.395). Grossberg and Merrill is 1992 (1.12.349). Grossberg and Schmajuk is 1987 in both records (1.12.369 and 1.12.370).

Grossberg 1999 (1.12.365, p. 18) draws the ART matching circuit. Grossberg 1987 (1.12.399, pp. 56 to 58) describes the orienting subsystem and the reset in words, and the mismatch reset used by ARTPHONE is set out in 1997 (1.12.311, p. 17). The 1999 review restates them.

The collection holds Pilly and Grossberg 2012 (1.12.357), on the coordinated learning of entorhinal grid cells and hippocampal place cells. No Pilly and Grossberg 2014 record is in the collection.

Within-paper equation conflicts that the family records: Grossberg, Boardman and Cohen 1997 prints Eq. 12 as a norm ratio where the text says normalized dot product (p. 16). Grossberg and Kazerounian 2011 gives Eq. 14 with Z^(I,X) against a Z^(I,Y) left side, and Eq. 17 self-excitation as f2(C_J Z_j) on p. 15 against |J| f2(C_J) Z_j on p. 16. Bohland et al. 2010 prints theta_k in one part of Eq. 14 and theta_s in another. Grossberg and Myers 1999 (1.12.460) and 1.12.389 give two forms of the chunk inhibition rule, |K|(|K intersect J|+1) and |K|(|K intersect J|). Kazerounian and Grossberg 2014 gives the input gain as 0.01 in Eq. 2 and 0.1 in the text.

Grossberg 2013 (1.12.373) places the LIST PARSE item-and-order memory in layer 4 and in layers 5 and 6 (Section 19; Fig. 13, p. 32). The caption and Section 19 say layers 4 and 6, while the labels in the figure itself put X at layer 4 and Y at layers 5 and 6.

## Open points

Grossberg 1987 (1.12.399) gives the relative pattern weight, theta_i = I_i [sum_k I_k], with no exponent on p. 21 and with exponent -1 on p. 26. The chapter does not say which it uses. No tag for Equations 15, 16, 35 and 43 appears in the extracted text, and pages 1 to 99 show no printed number for 35 or 43. The learned map on p. 69 is untagged. The chapter reports no simulations of its own, and p. 45 prints closed forms for the four signal functions of Figure 6.13.

Grossberg, Boardman and Cohen 1997 (1.12.311) has no printed value for epsilon or for the input pulse amplitude, and the unit of its step size 0.1 is not printed. The item threshold is gamma in the formula and alpha in the text (p. 10).

Grossberg and Myers 1999 (1.12.460) has a naming conflict between Appendix B and Eqs. A6 to A8 for items 4 to 8, so the duration rule for each item is not settled. For Figure 11A the text places the GRAY transmitter inflection at about 225 ms and the peak at about 100 ms after /ei/ offset, while the figure shows the GRAY transmitter falling from about 300 ms and the peak about 80 ms after offset. Both are kept.

Hartley and Houghton 1996 (1.12.497) gives the Treiman and Danis error rate as 57 percent in the data, against 46 percent in the simulation (pp. 13 to 15). The Fig. 8 r squared is 0.96 in the caption and 0.94 in the text.

Kazerounian and Grossberg 2014 (1.12.330, p. 16) gives the weak-condition range as 59 to 66 percent, or 122 to 135 of 205 sequences. 59 percent of 205 is 121, not the printed 122.

Bohland et al. 2010 (1.89.3) leaves open whether Figure 11 is run in zone 3 (figure and caption) or zone 4 (text), and whether sigma_f = 1.0 applies, since no equation prints sigma_f. The factor 10 in four equations is unexplained, and no learning rule for the IFS-to-SSM weights is given.

Grossberg 2025 (1.12.321) gives no connection signs or kernels for its ChatSOME stages, though its figure captions give signs for other stages. Grossberg 2023 (1.12.313) gives its synapse types (non-adaptive and adaptive excitatory) only in the Figure 11 caption, and names no inhibitory link. Grossberg 2025 attributes the 17 back-propagation problems to Grossberg 1988 without listing them.

Dekker et al. 2025 (1.12.358) prints the Latin vigilance range as 0.05 to 0.010 on p. 16, and gives a 0.02 to 0.06 range on pp. 24 and 29 that is not specific to Latin.
Carpenter and Wilson (1.12.249) has no year and no confirmed venue. The self-citation of Carpenter and Wilson (1997) reads "in preparation".

Carpenter and Govindarajan (1.12.248) gives rho-bar_a as 0.0 and never defines it. The mel coefficient's sign in equation (2) is not settled by the page image.

Grossberg 2021 (1.12.394) prints Figure 12.6 delays of 300, 100 and 30 ms in the text and 50 or 100 ms in the caption. Its Figure 12.49 caption cites Figure 12.68 for the Repp 1978 data, which is a mismatch figure.

On page 18 of Grossberg and Kazerounian 2016 (1.12.316), the noise-replaced /S/ trace in the medial panel of Figure 10 peaks near 0.12, above the 0.1 maximum given in the prose.

## Bearing on lamina

The family touches most of lamina's packages, some directly and some only through summaries.

The kernel package depends on the shunting on-center off-surround with quenching threshold, developed in Grossberg 1987 (1.12.399, pp. 43 to 48). The shunting membrane equation is cited but not printed in Grossberg 2022 (1.12.403), and its source, Grossberg 1973, is absent from the collection. The signal functions are the other kernel question. Grossberg 1987 compares four of them in Figure 6.13, and with their forms given in a, b and n (p. 45). The records do not say which of them amplify noise and which quench it. Grossberg 2013 (1.12.373) leaves f_k and g_k unspecified beyond their general form.

The pathway package depends on the habituative transmitter gate (Grossberg 1987, 1.12.399, pp. 97 to 98, A5 to A12; Grossberg, Boardman and Cohen 1997, 1.12.311, p. 11; Kazerounian and Grossberg 2014, 1.12.330), on outstar and instar learning (1.12.399, pp. 18 to 20 for outstar and pp. 50 to 51 for instar; Grossberg 1999, 1.12.365, p. 29), and on the LTM invariance principle (1.12.399, pp. 72 to 76). The nonmonotonic habituation term that 1.12.311 needs comes from Gaudiano and Grossberg 1991, which is absent.

The layer package has the most direct support in Grossberg and Kazerounian 2011 (1.12.302), whose state variables separate layer 6 features (F_i), layer 4 features (E_i) and layer 2/3 items (C_i^(I)), with working memory in layers 6 and 4 (Y_i and X_i). Its feedback is the folded layer 6 to 4 loop that Grossberg 1999 (1.12.365, p. 24) and Grossberg 2013 (1.12.373, p. 15) state. Grossberg 2021 (1.12.301) names a layer 5 to layer 6 horizontal closure, for which the family gives no rule.

The cartword package is the family's central port. Grossberg and Kazerounian 2011 (1.12.302) has 20 numbered equations and is partly portable. Its blockers are an integration method and step (not stated), a time unit mapping dimensionless rates to milliseconds, an input pulse height of about 0.1 read from figures, a noise sequence and seed, the Eq. 14 index and the Eq. 17 form. Grossberg and Kazerounian 2016 (1.12.316) and Magnuson 2015 (1.89.38) both simulate TRACE rather than cARTWORD on the phoneme restoration question, and neither prints a model equation.

The listparse package has no equations in this family. LIST PARSE is summarized in Grossberg 2013 (1.12.373, Fig. 13), Grossberg 2021 (1.12.301, Sec. 6.1) and Grossberg 2021 (1.12.394, p. 41), and the 2013 review lists Grossberg and Pearson 2008 (1.12.454) among the predecessors its equations need. That record lies outside the family and should be read as the primary source for listparse.

The kg14 package appears to correspond to Kazerounian and Grossberg 2014 (1.12.330), since its authors and year match the KG14 name used in lamina. That record's port state is partly. Equation 6 prints E, F, L and H with no values or fitting procedure. The integration method and step are not stated. The input gain conflicts (0.01 in Eq. 2 against 0.1 in the text), and J = 1 is undefined in the p_|J| formula and in Eq. 8 for single items. The reported learning uses repeated presentation, though randomized presentation was also learnable (p. 9). Its inputs are unit pulses to item cells, not acoustic input (Sec. 6.1.1).

The laminart package is relevant through Grossberg 1999 (1.12.365, p. 24), Grossberg 2000 (1.12.323, Fig. 5 and folded feedback p. 10), Grossberg 2013 (1.12.373, p. 15) and Grossberg 2021 (1.12.301, Secs. 4.3, 4.4 and 5.3). The LAMINART parameters are in Raizada and Grossberg 2001 (1.12.354), which the collection holds, and Grossberg 2013 cites it among the works it uses.

The lightness and fillingin packages are touched only by summaries. Grossberg 2000 (1.12.323) summarizes FACADE, Grossberg 2021 (1.12.301) reviews FACADE and 3D LAMINART, and Grossberg 1999 (1.12.365, Fig. 11, p. 23) summarizes the brightness model of Gove, Grossberg and Mingolla 1995 (1.12.472). Grossberg 2013 (1.12.373, p. 14) gives bipole grouping and surface filling-in in words. No record in the family gives the lightness or filling-in equations. Grossberg 1988 (1.12.367), Grossberg and Todorovic 1988 (1.12.469), Hong and Grossberg 2004 (1.12.306) and Grossberg and Hong 2006 (1.12.383) are cited by Grossberg 2023 (1.12.313) for the shunting equation, and all four are in the collection.

The match package draws on the ART match and orienting reset (Grossberg 2013, 1.12.373, pp. 6 and 9; Grossberg and Kazerounian 2011, 1.12.302, p. 17; Grossberg 2021, 1.12.301, Sec. 3.8), on the mismatch reset of Grossberg, Boardman and Cohen 1997 (1.12.311, p. 17, whose orienting match needs the norm-or-dot-product resolution above), and on the fuzzy ARTMAP match tracking of Carpenter et al. 1992 (1.12.254 and 1.89.35). The ART 1 template is in Carpenter and Grossberg 1987 (1.89.21), which is in the collection, while 1986a and 1986b are not.

The learning package draws on the instar and outstar laws (Grossberg 1987, 1.12.399; the instar law in Grossberg 1999, 1.12.365, p. 29), on competitive instar learning with an algorithmic ART-style reset (Kazerounian and Grossberg 2014, 1.12.330, p. 12), on balanced initial weights and a small learning rate (1.12.330, pp. 11 and 15), and on match and mismatch learning (Grossberg 2000, 1.12.323, p. 9; the VAM mismatch learning of Grossberg 2020, 1.12.325, p. 19). Dekker et al. 2025 (1.12.358) sets its learning rate L to 2 and says the rate should exceed 1, citing Brito da Silva et al. 2019 (1.12.391).

## Papers in the family, by year

1986 Grossberg and Stone (1.12.335)
1987 Grossberg (1.12.399)
1993 Carpenter and Govindarajan (1.12.243)
1996 Hartley and Houghton (1.12.497)
1997 Grossberg, Boardman and Cohen (1.12.311)
1997 Cohen and Grossberg (1.89.31)
1999 Grossberg (1.12.365)
1999 Grossberg and Myers (1.12.389)
1999 Grossberg and Myers (1.12.460)
1999 Boardman, Grossberg, Myers and Cohen (1.12.585)
2000 Grossberg (1.12.323)
2003 Grossberg (1.12.356)
2006 Guenther (1.89.32)
2008 Ames and Grossberg (1.12.372)
2010 Bohland, Bullock and Guenther (1.89.3)
2011 Grossberg and Kazerounian (1.12.302)
2012 Guenther and Vladusich (1.89.37)
2013 Grossberg (1.12.373)
2014 Kazerounian and Grossberg (1.12.330)
2015 Magnuson (1.89.38)
2016 Grossberg and Kazerounian (1.12.316)
2020 Grossberg (1.12.325)
2021 Grossberg (1.12.301)
2021 Grossberg (1.12.394)
2022 Grossberg (1.12.403)
2023 Grossberg (1.12.313)
2025 Grossberg (1.12.321)
2025 Dekker, Rasilo and de Boer (1.12.358)
Undated Carpenter and Govindarajan (1.12.248)
Undated Carpenter and Wilson (1.12.249)
