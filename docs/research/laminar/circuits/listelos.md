Status: equations printed in T3 ([Silver et al. 2011](https://doi.org/10.1016/j.neunet.2011.10.004), numbered equations 1 to 48, most present, several garbled; the 2018 and 2021 Grossberg papers give the model in prose and figures); lamina: not built as a circuit, but one term (eq 12) is used inside listparse.

# lisTELOS ([Silver et al. 2011](https://doi.org/10.1016/j.neunet.2011.10.004), with Grossberg's later descriptions)

lisTELOS is the sequence-of-saccades model in which an item-order-rank (IOR) working memory stores a list of spatial targets, and a basal ganglia gate releases one saccade from the stored list at a time. The name is Grossberg's. Its parts are a list-storage model (the "LIST" in lisTELOS, from LIST PARSE, the list model lamina builds in `listparse`) and the TELOS gate (the frontal cortex and basal ganglia model in telos.md). The 2011 paper's title does not use the name. Its Discussion uses it once, to say that "the lisTELOS model goes beyond LIST PARSE" (extracted text, Discussion). Grossberg's 2012 book and his later papers use the name throughout.

## Papers

Silver, M. R., Grossberg, S., Bullock, D. H., Histed, M. H., and Miller, E. K. (2011), "A neural model of sequential movement planning and control of eye movements: Item-Order-Rank working memory and saccade selection by the supplementary eye fields", Neural Networks, doi [10.1016/j.neunet.2011.10.004](https://doi.org/10.1016/j.neunet.2011.10.004). T3 document in knowledge__art-papers__voyage-context-3__v1, extracted by mineru, 153 chunks. The survey's "[Silver et al. 2011](https://doi.org/10.1016/j.neunet.2011.10.004)" is correct, and the five authors match the catalog.

Grossberg, S. (2018), "Desirability, availability, credit assignment, category learning, and attention: cognitive-emotional and working memory dynamics of orbitofrontal, ventrolateral, and dorsolateral prefrontal cortices", Brain and Neuroscience Advances, doi [10.1177/2398212818772179](https://doi.org/10.1177/2398212818772179). The survey calls this a "2018 review". The T3 text is a model paper with simulations, and it uses lisTELOS for dorsolateral prefrontal working memory. The survey's label is wrong, and the correct label is "2018 model paper".

Grossberg, S. (2021), "Attention: Multiple types, brain resonances, psychological functions, and conscious states", Journal of Integrative Neuroscience. This is the review in which lisTELOS and TELOS are both summarized, with TELOS in its Fig. 41 caption.

The 2012 ART book chapter (Adaptive Resonance Theory: How a brain learns to consciously attend, learn, and recognize a changing world, Neural Networks 2012) gives lisTELOS a section and a figure, Figure 12.57 in the chapter on seeing, reaching, hearing and speaking. The chapter says lisTELOS "unifies and further develops concepts and mechanisms from two sources, the LIST PARSE and the TELOS models." That is the best prose statement of what lisTELOS is.

## Capability

[Silver et al.](https://doi.org/10.1016/j.neunet.2011.10.004) state the aim as how working memory stores multiple spatial positions to control eye-movement sequences, especially when the same item repeats at several list positions. The answer given is rank-selective working memory. A rank is the list position of an item (first, second, and so on). The model shows that rank information from posterior parietal cortex (PPC) supports rank-sensitive prefrontal (PFC) working memory, and that the supplementary eye field (SEF) selects which stored saccade to make (abstract, printed).

The paper reports simulations of tasks in its Results and compares them with monkey data. Printed claims: the model reproduces the effects of SEF microstimulation on the order of saccades ([Histed and Miller 2006](https://doi.org/10.1371/journal.pbio.0040134) and Yang et al. 2008, Sections 3.x); it reproduces the failure of memory-guided saccade sequences after SEF inactivation; and its saccade latencies have the rank order seen in the data. The model is a 9 by 9 visual grid, 81 positions (4.2). Saccades are triggered when the SC activity crosses a threshold of 0.3 (4.11).

The paper's own statement of the gate is that the basal ganglia (BG) release a saccade only when a frontal-parietal resonance develops that embodies a system consensus about the chosen saccade, and that this resonance was described in the TELOS model ([Silver et al.](https://doi.org/10.1016/j.neunet.2011.10.004) Introduction, printed).

## Layer and pathway structure

The paper's terms, from Sections 2 to 4 and the figure captions.

Input. A cue at one of 81 positions enters as I_i (eq 2). Inputs are in allocentric coordinates, and two coordinate maps convert between retinotopic and craniotopic frames (eqs 3 and 4, W^R and W^C).

PPC. Counting cells P_r^C, one population per rank, form the rank code (Table 1 lists three counting cells). PPC onset transients P^X, P^I, P^Y and P^L (eqs 5 to 11) respond to an item's appearance. The paper's Results name parietal area 7a as the first stage that a fixation cue excites, and lamina's list-parse README calls eqs 5 to 8 the "7a transient" cells. Eq 27 drives the frontal plan layer from P^L and from the SEF output.

PFC working memory. Cells M_ir (eq 12) hold one item at one rank, with interneurons M^Q (eq 16) and a gating constant mu (eq 13) that lets PPC input in only when the task uses working memory. Working memory is self-excitatory, with an offsurround, and does not store repeats within a rank.

SEF. An input layer S^X (eq 18, with the fast decay and the microstimulation term), a counting-related interneuron Z^A and S^I (eqs 19 and 20), second input cells S^Y and Z^D (eqs 21 to 23), and an output layer S^O (eq 24, with the threshold function f_8 in eq 25). The SEF output selects the saccade stored in working memory.

FEF. The plan layer F^P (eq 27) receives the LIP-named input P^L and the SEF output S^O, and the output layer F^O (eq 31) follows. The paper says that plan layer cells "try to excite output layer cells, but need a BG gate to open first" (Figure 3 caption). FEF interneurons F^I (eq 28) and postsaccadic cells F^X (eq 29, with eq 30) provide inhibition.

SC and gate. SC activity C_i (eq 32) is driven by PPC and FEF output and is inhibited by SNr activity, with the same form as TELOS eq 11 (threshold 0.3, factor 800 in the printed text; see telos.md).

Basal ganglia. The paper names three parallel BG loops (Figure 4 caption): a loop that controls the flow of information from PFC working memory cells, a loop (Figure 4B) that gates the flow between the FEF plan and output layers, and a third loop that the extraction does not identify. The direct pathway (medium spiny projection neurons, MSPNs in the paper) inhibits GPi and SNr to disinhibit targets. The indirect pathway inhibits GPe, which in turn inhibits GPi and SNr (Section 4, printed). Equations 33 to 38 read M^D (direct), M^I (indirect), W^F (a map that passes only position 41, the centre), M^G (GPe), M^N (SNr) and R (a slow variable driven by the SNr pause, eq 38). Equations 39 to 42 (B^D, B^I, B^G, B^N) and 43 (a thalamic-like T_i) and 44 to 48 (G^D, G^I, G^G, G^N) repeat the same striatal, GPe and SNr form for the other loops. The extraction does not say which loop each block serves, and I have assigned them only by position: the M block to the working-memory loop, the B and G blocks to the FEF and third loops, in an order I did not confirm.

## Equations

The T3 text prints equations 1 to 48 as tagged lines. Each is listed here by number with its function, from the extraction.

Eq 1: dx_i/dt = −A x_i + (B − x_i) I_i^E − x_i I_i^I, the shunting cell equation with passive decay A, saturation B, and excitatory and inhibitory inputs. The list-parse README names `Kernels.shuntRate` for the shunting equations of SpaN, which are of the same family. Eq 2: the cue input. Eq 3 and 4: the retinotopic-to-craniotopic maps. Eq 5 and 6: PPC transient P^X and P^I. Eq 7: f_1, a threshold square. Eq 8: P^Y. Eq 9 to 11: P^L with f_2 and f_3, Hill-type sigmoids. Eq 12: M_ir, working memory, with the rank input 2 mu W^P P^C f_5(P^Y) and the interneuron term. Eq 13: mu. Eq 14: W^P. Eq 15: f_5. Eq 16: M^Q. Eq 17: f_4. Eq 18: S^X. Eq 19: Z^A. Eq 20: S^I. Eq 21: f_7. Eq 22: S^Y. Eq 23: Z^D. Eq 24: S^O. Eq 25: f_8. Eq 26: a two-dimensional Gaussian kernel G_i for microstimulation. Eq 27: F^P plan layer. Eq 28: F^I. Eq 29: F^X postsaccadic. Eq 30: f_9. Eq 31: F^O output. Eq 32: C_i, SC. Eq 33 to 48: the BG blocks, with f_10 (Eq 45) a Hill sigmoid of power 10.

Equation 12 is the one the lamina README cites (see lamina status). Its printed term is 2 mu W_i^P P_r^C f_5(P_i^Y) into M_ir.

Garbling and gaps. The extraction is machine output and repeats several lines. Eqs 33 and 34 print the striatal input term as missing: "(1−M^D)50 − (M^D+0.58)" with no drive term, while Eq 39 for the analogous B^D has "3P^L + 20F^P" as its drive. The printed eq 33 may therefore have lost text in extraction, but this is inferred from the parallel form, not confirmed against the PDF. The extraction gives no separate tag for Eq 26, which is located by its place between Eq 25 and Eq 27. Eq 36 (GPe) has the same form as TELOS eq 31, without TELOS's factor of 30, and Eq 37 (SNr) has the same form and constants as TELOS eq 32 (100, 54 and 80). The equations are complete enough to reconstruct the model, but must be checked against the PDF before use.

## Parameters

The paper does not give a parameter table. Its constants are printed inline in the equations, such as 1/10 for the time scale of most cell equations, 0.3 for the saccade threshold (4.11), and 0.58 and 50 in the striatal equations. The parameters A and B of Eq 1 are described in the text as passive decay and saturation, and no numeric values for them were found in the extracted text (I searched for "parameter" and for the assignments). The Gaussian width of the microstimulation kernel, sigma = 3, is printed in the passage that introduces Eq 26. The gate variable mu (eq 13) is an indicator, 1 when the task uses working memory and 0 otherwise. Nothing else in the parameter set is recovered from T3.

## Authors' code

The lab code mirror has Silver's MATLAB code for the 2012 lisTELOS model, in its lisTELOS-silver-grossberg-bullock-2012 directory, from [github.com/matthewrsilver/lisTELOS](https://github.com/matthewrsilver/lisTELOS). It was added on 2026-12-12 and its equations were not read here. The mirror's other archives are [telos](http://ccsrv1.psych.indiana.edu/cclab/images/cclab_files/telos_gpl.tar.gz) and [hong-grossberg-2004-lightness](https://web.archive.org/web/20160403063041/http://simonhong.org/uploads/VisionModel.zip). The software sweep ([docs/research/oss-capability-sweep.md](../../../research/oss-capability-sweep.md)) lists TELOS and VisionModel as the lab's archives, and does not list a lisTELOS or IOR model.

## lamina status and records

Not built as a circuit. The lamina records that use lisTELOS are these.

[docs/list-parse/performance/README.md](../../../list-parse/performance/README.md) (the table at lines 229 to 238) records that the rank circuit in `ListParseRankCircuit` takes one printed term from lisTELOS eq 12, the product 2 mu W_i P_r f_5(P_i) into M_ir. The working memory itself is not lisTELOS's: it is LIST PARSE's eqs 2 and 3 with one cell per (item, rank). The counting cells are a fixed number map from SpaN ([Grossberg and Repin 2003](https://doi.org/10.1016/s0893-6080(03)00193-x)) rather than lisTELOS's counting cells, which the README says update "algorithmically" (Silver Section 4.5). The lisTELOS transient cells eqs 5 to 8 are not used. The source comments agree: [ListParseRankCircuit.java](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/listparse/ListParseRankCircuit.java#L46) (lines 46 and 52), [RankMap.java](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/listparse/RankMap.java#L12) (line 12) and [RankParams.java](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/listparse/RankParams.java#L10) (lines 10 and 30).

I checked the "algorithmically" claim against the Silver extraction only partly: the counting-cell passage (in the indexed text of [Silver et al. 2011](https://doi.org/10.1016/j.neunet.2011.10.004)) describes the population being "adjusted so that it reflects the rank order". The word is cut off in my view, so the README's quotation is not confirmed here.

The corpus audit ([docs/research/corpus-audit-2026-12-10.md](../../../research/corpus-audit-2026-12-10.md)) lists lisTELOS in the corpus. No RDR names lisTELOS (a search of [docs/rdr](../../../rdr) for "telos" finds nothing).

The survey ([docs/research/laminar/sources.md](../../../research/laminar/sources.md)) says lisTELOS is "not built". That is correct for the circuit, but it omits the eq 12 term in listparse. The survey's "[Grossberg 2018](https://doi.org/10.1177/2398212818772179) review" label is wrong, as noted above.

## Open questions

The B and G basal ganglia blocks (eqs 39 to 48) need the paper's text for Section 4.4 and Figure 4 to assign them to loops. The value of A and B in Eq 1 is not in T3. Whether the FEF plan-output loop in Eqs 27 to 31 is the same gate as TELOS's is answered in part by Silver's own statement that TELOS describes the BG consensus, but the equation-level match is not checked. The garbled striatal equation (Eq 33) needs the PDF. Whether lamina should build eqs 5 to 11 (the 7a transients, which lamina does not use) depends on whether the list rank code is needed beyond what the SpaN detector provides; that is a design question, not a fact in T3.
