# Deep learning or transformer: family guide

## Scope

The family holds 22 dated records from the 318-paper corpus, dated 2017 to 2025, plus one undated preface (Preface, 1.12.282), 23 records in all. Two records (Grossberg 2020, 1.12.325 and 1.12.327) describe the same review. The model papers fall into four lines: recurrent convolutional object recognition, the capsule and grouping line, a recurrent contour and grouping line, and attention as associative retrieval. Several ART papers bring the adaptive resonance line into the family: Petrenko 2024 (1.12.402), Grossberg 2020 (1.12.325 and 1.12.327), Zhang et al. 2023 (1.12.277), Zangana et al. 2025 (1.12.288) and Grossberg 2025 (1.12.321). Most records also belong to one or more other families; the family assignment for each is in the records.

Verdicts across the 23 records: 14 partly (Lotter 2017, Sabour 2017, Linsley 2018, Kietzmann 2019, Kubilius 2019, Spoerer 2017, Kar 2019, Boutin 2021, Linsley 2020, Doerig 2019, Zhang 2023, Petrenko 2024, Millidge 2022, and Ramsauer 2021), 7 no (Zangana 2025, Grossberg 2025, Grossberg 2020 at 1.12.325 and 1.12.327, Bornet 2021, Doerig 2020, and Bornet 2019), and 2 not-a-model (van Bergen and Kriegeskorte 2020, and the Preface).

## How the models developed

The order below follows the years of the records, with the lines run in parallel where they share a source.

1. Recurrent convolutional networks. Spoerer, McClure and Kriegeskorte 2017 (1.12.519) unrolls a convolutional network with shared weights over time, with lateral and top-down connections (pages 4 and 6), and tests it against feedforward networks of about matched parameter count on occluded and noisy digits. It extends Liang and Hu 2015 and Liao and Poggio 2016.
2. Recurrent convolutional networks for contours and grouping, first step. Linsley, Kim, Veerabadran, Windolf and Serre 2018 (1.12.532) turns the contextual circuit of Mely, Linsley and Serre 2018 into a trainable layer. It Euler-discretizes the continuous circuit (step eta over epsilon squared, page 3), adds GRU-style gates (page 4), and multiplies the hidden-state update by a learned per-timestep time gain (page 5).
3. Predictive coding in video. Lotter, Kreiman and Cox 2017 (1.12.533) has each layer predict its input and pass rectified positive and negative errors upward (pages 2 to 3), with convolutional LSTM units as the representation (pages 3 to 4). It is a sequence model, not a recurrent object recognizer, and it extends Lotter et al. 2015 and several video prediction papers.
4. Capsules. Sabour, Frosst and Hinton 2017 (1.12.535) introduces the squashing non-linearity (page 2), routing by agreement (page 3), and the margin loss (page 3), in a feedforward network. The reconstruction regularizer follows on page 4. Later work in this family (Doerig 2020 and Bornet 2021) reuses this routing as a model of grouping.
5. Brain-fit of recurrent networks. Kietzmann, Spoerer, Sorensen, Cichy, Hauk and Kriegeskorte 2019 (1.12.517) adds a BLT recurrent layer (page 21) and trains networks with representational distance learning, which it builds on McClure and Kriegeskorte 2016. It fits the MEG trajectories of three ventral regions and finds BLT closer than ramping feedforward networks (page 10).
6. Shallow recurrent networks. Kubilius, Schrimpf, Kar and colleagues 2019 (1.12.521) builds CORnet-S, with V2, V4 and IT each applying one block repeatedly to its own output (page 3), and scores it with Brain-Score (page 13, Table 1). Recurrence within blocks is the main predictor in the circuit variants (page 8).
7. Timing of object recognition. Kar, Kubilius, Schmidt, Issa and DiCarlo 2019 (1.12.523) measures IT object solution times and finds challenge images solved about 30 ms later than controls (page 6). It tests deeper feedforward networks against the regular-deep networks, with AlexNet as the example, and CORnet by pass, on the late IT phase (pages 11 to 12). This is the timing constraint the models in steps 5 and 6 have to meet.
8. Contour and illusion. Linsley, Kim, Ashok and Serre 2020 (1.12.522) places recurrent fGRU modules, which implement the suppression and facilitation circuit of Mely et al. 2018, into a VGG16 contour model (the fGRU on pages 4 to 5; the BSDS model on page 7, with Table S1 on page 16). Trained on BSDS500 it reproduces the repulsion and attraction of the orientation-tilt illusion (page 9). Boutin, Franciosini, Chavane, Ruffier and Perrinet 2021 (1.12.526) is a two-layer convolutional network that combines predictive coding between layers with sparse coding inside each layer, read as V1 and V2. Feedback from layer 2, scaled by kFB in Eq 4 (page 5), makes the layer-1 interaction maps more co-linear and raises end-zone activity (pages 12 and 14). Its inference is a soft-thresholded gradient step (Eq 5, page 6), and the fixed-point threshold that ends inference has no value on any content page (page 24).
9. Capsules as grouping. Doerig, Schmittwilken, Sayim, Manassi and Herzog 2020 (1.12.529) trains capsule networks on verniers and identical-shape groups, tests them on crowding, and reports uncrowding that feedforward and recurrent CNN controls do not reproduce (pages 5 to 7). Bornet, Doerig, Herzog, Francis and van der Burg 2021 (1.12.508) places a capsule model beside Laminart and Popart and finds that these three grouping models qualitatively reproduce the human genetic-algorithm results, while the four feedforward pooling models do not (page 9).
10. Review of the recurrence argument. van Bergen and Kriegeskorte 2020 (1.12.534) lists benefits of recurrence in prose (page 4 onward) and presents Figure 3 from Spoerer et al. 2020 on the accuracy and cost of a confidence-threshold recurrent network (page 5). It has no simulation of its own.
11. Attention as retrieval. Ramsauer et al. 2021 (1.89.9) gives the log-sum-exp energy and its update on page 3, with global convergence (page 3) and one-step retrieval (page 4), and identifies the update with transformer attention on page 5. Millidge et al. 2022 (1.89.8) places this update as one choice in a general similarity, separation and projection framework (page 3).
12. Adaptive resonance in deep networks. Petrenko 2024 (1.12.402) is a publication dissertation. Paper III introduces DeepART, a gradient-free local learning rule for fixed deep networks with a FuzzyARTMAP head (PDF 129 to 137), and reports it beats FuzzyARTMAP accuracy in all eight CNN cells of Table 7 (PDF 143 to 144). Papers I and II cover START and a drone context-recognition component. Zhang, Jiang and Xu 2023 (1.12.277) puts a convolutional front end in front of the ART II weight rules, adds back propagation to them, and reports a global average precision of 0.913 on MNIST with Omniglot characters added (Table 3, page 12). Its ten equations are printed (pages 4, 5 and 10), but the decision threshold and the constants a, b, c, e, m, n, beta and eta have no printed values (pages 4, 5 and 10). Zangana et al. 2025 (1.12.288) places a CNN feature stage before an ART module whose only equation is the vigilance inequality (page 13), and reports 96.2 percent accuracy on LFW against 93.5 percent for an unnamed CNN baseline (Table 4, page 11).
13. Review of explainable adaptive intelligence. Grossberg 2020 (1.12.325 and 1.12.327) argues that ART and its extensions can be explained through their short-term memory and long-term memory states, and lists 17 differences between back propagation and ART (page 5). It reports no simulation of its own. Grossberg 2025 (1.12.321) carries the same ART argument to language: it proposes ChatSOME, an architecture assembled from published Grossberg-school models, and it sets the ART matching rule against transformer attention. It gives no numbered equations or parameter values, and it reports no implementation or test of ChatSOME as a whole.
14. Preface. The undated Preface (1.12.282) states that conscious states are resonant states (PDF p. 4) and that ART learns without labeled data (PDF pp. 6 and 9). It specifies no circuit.

## Mechanisms and where each is defined

Each row names the first record in this family that defines the mechanism, with its page. For the Grossberg 2020 rows the mechanisms are summarized from earlier work, and the defining papers are not in the family.

| Mechanism | First defined | Page |
| --- | --- | --- |
| Shared-weight recurrence unrolled over time | Spoerer 2017 (1.12.519) | 4 |
| Bottom-up, lateral and top-down connections | Spoerer 2017 (1.12.519) | 6 |
| Euler discretization of a continuous circuit, step eta over epsilon squared | Linsley 2018 (1.12.532) | 3 |
| Gain gate, mix gate and learned time gain | Linsley 2018 (1.12.532) | 4 to 5 |
| Shunting horizontal inhibition | Linsley 2018 (1.12.532) | 4 |
| Predictive error propagation with split rectified error units | Lotter 2017 (1.12.533) | 2 to 3 |
| Convolutional LSTM representation units | Lotter 2017 (1.12.533) | 3 to 4 |
| Squashing non-linearity | Sabour 2017 (1.12.535) | 2 |
| Routing by agreement | Sabour 2017 (1.12.535) | 3 |
| Margin loss | Sabour 2017 (1.12.535) | 3 |
| Ramping feedforward layer and BLT recurrent layer | Kietzmann 2019 (1.12.517) | 21 |
| Representational distance learning | Kietzmann 2019 (1.12.517) | 9 (Methods on 22) |
| Virtual cooling by dropout | Kietzmann 2019 (1.12.517) | 23 |
| Recurrent block reuse | Kubilius 2019 (1.12.521) | 3 |
| Object solution time | Kar 2019 (1.12.523) | 6 |
| Backward masking as disruption of recurrent input | Kar 2019 (1.12.523) | 12 |
| Two-stage suppression and facilitation circuit | Linsley 2020 (1.12.522) | 3 |
| Shunting suppression with additive facilitation | Linsley 2020 (1.12.522) | 4 |
| One primary capsule per shape | Doerig 2020 (1.12.529) | 11 |
| Log-sum-exp energy and update rule | Ramsauer 2021 (1.89.9) | 3 |
| Concave-convex convergence | Ramsauer 2021 (1.89.9) | 3 (derivation on 16) |
| Similarity, separation and projection stages | Millidge 2022 (1.89.8) | 3 |
| Energy as a Lyapunov function | Millidge 2022 (1.89.8) | 13 |
| Match, vigilance test and winner-take-all search | Petrenko 2024 (1.12.402) | PDF 37 to 38 |
| DeepART layer map and local learning rule | Petrenko 2024 (1.12.402) | PDF 130 to 132 |
| ART matching rule and match tracking | Grossberg 2020 (1.12.325) | 7, 12 |
| Shunting competition in F2 | Grossberg 2020 (1.12.325) | 6 |
| VITE difference vector and GO signal | Grossberg 2020 (1.12.325) | 18 |
| VAM mismatch learning | Grossberg 2020 (1.12.325) | 19 |

## Port state

| Paper | Verdict | What blocks a port | Where the missing pieces are |
| --- | --- | --- | --- |
| Spoerer 2017 (1.12.519) | partly | Discrete backpropagation-trained convolution, not a shunting circuit; weight initialization, padding, feature counts, top-down upsampling and cropping details, value of T in Eq. 11 | Weight initialization and padding from the authors' code or a cited source; the stimulus generator code, whose address the Introduction prints. Krizhevsky et al. 2012 (cited for local response normalization) and Liao and Poggio 2016 (a related recurrent network) are not in the collection |
| Lotter 2017 (1.12.533) | partly | Convolutional LSTM gate equations not printed; p_max, ridge and SVM constants, epochs, batch size unprinted; Algorithm 1 step 16 omits a ReLU | Shi et al. 2015 for the gate equations, not in the collection; Hochreiter and Schmidhuber 1997 as the LSTM base; the project page at coxlab.github.io/prednet, which names no separate code release |
| Sabour 2017 (1.12.535) | partly | MNIST Adam step size, decay, batch size and initialization unprinted; total training length unstated; none-of-the-above routing has no procedure | Not in the paper, which names no external source for them |
| Linsley 2018 (1.12.532) | partly | Gate function sigma has no formula; eta_t has no value; kernel entries and biases unprinted; batch-norm epsilon missing; gradient through time not described | Trained weights and time gains must be learned; Mely et al. 2018 and Chronos scheme, not in the collection |
| Kietzmann 2019 (1.12.517) | partly | Batch size, dropout keep probabilities, initial weights, weight-norm scale, number of time steps in losses, RDL time sets | MEG data from Cichy et al. 2014 and the RDL61 image set, neither in the collection |
| Kubilius 2019 (1.12.521) | partly | Channel width of each area, skip connection placement, bottleneck pooling beyond stride 2, padding, trunk initialization; OST l2 value unclear | Brain-Score platform code, which the paper links to on GitHub |
| Kar 2019 (1.12.523) | partly | No recurrent circuit printed; regularization, PLS offset and weights, Levenberg-Marquardt settings unprinted; masking durations conflict (167 ms in the text, 134 ms in the Figure 5 legend and axis) | CORnet description from Kubilius et al. 2018 (not in the collection); the image set and behavioural and OST data at the kohitij-kar/image_metrics repository |
| Grossberg 2020 (1.12.325) | no | No circuit to rebuild; ART short-term and long-term memory equations, VITE rate equations and constants absent | Carpenter and Grossberg 1988 (the 1987 article, 1.89.21, is in the collection); Bullock and Grossberg 1988 and 1989; Gaudiano and Grossberg 1991 and 1992 |
| Grossberg 2020 (1.12.327) | no | Shunting equations, adaptive-weight laws, choice-rule constants and VITE constants unprinted | Carpenter and Grossberg 1988 (the 1987 article, 1.89.21, is in the collection); Bullock and Grossberg 1988 and 1989; Gaudiano and Grossberg 1991 and 1992; Bullock et al. 1993; Guenther 1995; Grossberg and Zajac 2017; Grossberg et al. 2004; Gnadt and Grossberg 2008 |
| Linsley 2020 (1.12.522) | partly | Time constants xi, eta, epsilon, tau, sigma are hand-tuned and not given; instance-norm constant eta unvalued; gate biases b_F and b_H have no values, and the Chronos initialization scheme is cited but not described; omega term operator (convolution or product) ambiguous; only the appendix says which fGRU (Section 3 or Appendix A) reproduces the figures | Learned mu, alpha, nu, omega and kernels come from training; VGG16 weights; Mely et al. 2018 constants (not in the collection) |
| Boutin 2021 (1.12.526) | partly | Fixed-point threshold T_fp has no value on any content page (Table 1 prints T_stab; the identity is an inference); inference iteration count, convolution padding and alpha_i unprinted; 51 orientations not stated as 64 minus 13 | Chicago Face Database and STL-10 splits; supplementary pseudo-code S1 Algo, named on page 24 and not printed |
| Doerig 2020 (1.12.529) | no | No dynamical equation; routing described in words and cited to Sabour et al. 2017; noise and contrast multiplier ranges not printed | Sabour et al. 2017 (margin constants); S1 Appendix Table A, not in the PDF |
| van Bergen and Kriegeskorte 2020 (1.12.534) | not-a-model | Review with no circuit; no recurrent model equations beyond two inline factorizations of p(x, z) (p. 10); no fitted parameter values | Spoerer et al. 2020 threshold values; Kalman 1960 (not in the collection) |
| Bornet 2021 (1.12.508) | no | No displayed equations on pages 1 to 11; no weights or layer sizes; Laminart, Popcode and Popart constants sit in appendices S2, S5 and S7, not in the PDF | Appendices S1 to S11; Francis et al. 2017 (1.12.576, in the collection) |
| Ramsauer 2021 (1.89.9) | partly | Chosen d_r, d_k, d_v and beta per dataset unprinted; DeepRC encoder beyond one convolution; UCI network size per dataset (Table A.3 gives the search grid, not the chosen values) | Authors' PyTorch code at github.com/ml-jku/hopfield-layers; Demircigil et al. 2017 and Brauchart et al. 2018 (not in the collection) |
| Millidge 2022 (1.89.8) | partly | Matrix orientation conflicts (p. 3 against p. 6); Manhattan derivatives unprinted; softmax sign conflicts; tau_h and hidden-unit step unprinted | A chosen orientation and sign convention; Krotov and Hopfield works (not in the collection) |
| Petrenko 2024 (1.12.402) | partly | START functions f_T, f_M, f_L, f_N, f_V not written as formulas (given in prose in Section 3.1); DDVFA match, reset and update rules not printed; winner update sign conflicts; epsilon and eta unprinted | Brito da Silva et al. 2020 (DDVFA, not in the collection); Cohen and Grossberg 1983 (1.12.272, in the collection); Zenodo code |
| Zhang 2023 (1.12.277) | partly | Constants a, b, c, e, m, n, beta and eta have no printed values; the decision threshold of the decision subsystem is not printed; CNN channel counts, pooling window and fully connected widths are unprinted; the base symbol of the expected influence factor in equation (9) is absent (page 5) | Values for the unvalued constants and the CNN details; the note names no other work that supplies them |
| Zangana 2025 (1.12.288) | no | Only the vigilance inequality (5) is printed for the ART module, with no choice, learning or weight-update equation; no vigilance value; CNN layer count and filter sizes unprinted | Grossberg 2013 and Carpenter and Grossberg 1998, which the paper cites for ART itself |
| Grossberg 2025 (1.12.321) | no | No numbered equations or parameter values; ChatSOME is stated in words, and its component models are simulated only in earlier articles | Grossberg 2023 for the short-utterance model; Grossberg and Huang 2009 (ARTSCENE); Huang and Grossberg 2010 (ARTSCENE Search); Grossberg and Pilly 2012, 2014 (GridPlaceMap) |
| Preface (1.12.282) | not-a-model | No circuit, equation or parameter value | Later chapters of the book, which the preface points to for the models |

## What the family leans on

The earlier works most often needed for equations or values, with whether each is in the collection. Membership was checked against the title list by surname and title, which shows whether a title exists in the list and does not show whether the work was read.

Liao and Poggio 2016 is cited by Spoerer 2017 (extends), Kubilius 2019 (for ResNets as unrolled recurrent networks) and van Bergen and Kriegeskorte 2020 (for the same equivalence). It is not in the collection. Krizhevsky, Sutskever and Hinton 2012 is needed by Spoerer 2017 for the local response normalization method and by Kar 2019 and Bornet 2021; it is not in the collection. Mely, Linsley and Serre 2018 is the starting circuit for Linsley 2018 and Linsley 2020, and is not in the collection. Shi et al. 2015 (convolutional LSTM gate equations) is needed by Lotter 2017 and is not in the collection.

Sabour et al. 2017 (1.12.535) is in the collection and supplies the margin constants and routing algorithm to Doerig 2020 and Bornet 2021. Kubilius et al. 2018 (CORnet) is the source Kar 2019 names for the model's equations; the collection holds only Kubilius et al. 2019 (1.12.521), the Brain-Score paper. Majaj et al. 2015, Rajalingham et al. 2018, Cichy et al. 2014 and Kornblith et al. 2018 are not in the collection. Kar et al. 2019 (1.12.523) is in the collection and supplies the object solution time data that Kubilius 2019 uses.

Francis, Manassi and Herzog 2017 (1.12.576) is in the collection and gives the Laminart contour-formation rule that Bornet 2021 uses. Doerig et al. 2019 (1.12.507) is in the collection. Cohen and Grossberg 1983 (1.12.272) is in the collection and holds the shunting functions Petrenko 2024 cites for its stability argument. Carpenter and Grossberg 1987 (ART 1, 1.89.21) is in the collection; the 1988 article is not found. Bullock and Grossberg 1988 is in the collection (1.12.363). Carpenter, Grossberg, Markuzon, Reynolds and Rosen 1992 (Fuzzy ARTMAP, 1.12.254) is in the collection.

Bullock, Grossberg and Guenther 1993 (the DIRECT reaching model) is held as 1.89.2, a technical report whose catalog year is 1992. Its title, "A self-organizing neural model of motor equivalent reaching and tool use by a multijoint arm", matches the 1993 paper. Gaudiano and Grossberg 1991 and 1992 (VAM) and Guenther 1995 (DIVA) are not in the collection. Demircigil et al. 2017, Brauchart et al. 2018, Krotov and Hopfield 2016, 2018 and 2020, Kanerva 1988 and 1992, Hopfield 1982, Kalman 1960, Holland 1992, Van der Burg, Olivers and Cass 2017, Tang et al. 2017, Cho et al. 2014, Kohonen 1990, Shi et al. 2015 and Heck and Salem 2017 are not in the collection.

## Corrections and disagreements

Within papers. Spoerer 2017 (1.12.519) says its BLT model is best across all tasks, but its Table 2 and Table 5 contradict that. Both tables report classification error, so lower is better: under light debris BL has 0.77% error against 0.80% for BLT (Table 2, page 8, confirmed on the page image), and at SNR 1 and 0.5 BT has lower error than BLT (Table 5). Kar 2019 (1.12.523) argues against Spoerer 2017 and Tang et al. 2017 as single-property accounts of recurrence (PDF p. 16).

Sabour 2017 (1.12.535) gives 8.2M parameters for CapsNet in Section 5 and 11.36M for the MultiMNIST model in Section 6.2, and the paper does not explain the difference. It gives 5.0% in Section 6.2 and 5.2% in Table 1 for MultiMNIST error. The Table 1 caption says accuracy where the values are error rates.

Ramsauer 2021 (1.89.9) prints two storage-base examples: c at 3.1546 and 1.3718 in Theorem A5 (p. 49), and 3.1444 and 1.2585 in Corollary A1 (p. 51). The records do not say which the stated claim uses.

Petrenko 2024 (1.12.402) has a winner-update sign conflict, Eq. III (9) with plus and Algorithm 5 line 8 with minus. It has a range conflict: the text confines features to (0, 1), while c = 2.0 in Table 3 gives output (0, 2). Its Table 9 gives negative PM values for both DeepART variants on every data set (PDF 150), and the conclusion does not discuss this.

Millidge 2022 (1.89.8) prints e^x in Section 4 and e^{-beta x} in Table 3 for the softmax. Its matrix orientation is N by I on page 3 and has no transpose on page 6.

Lotter 2017 (1.12.533) says PredNet beats DFN by 29% in MSE; Table 4 gives about 32%, and the text does not say where 29% comes from.

Linsley 2018 (1.12.532): the catalog gives 2018, the printed venue is NIPS 2018 and the arXiv stamp reads 2019. Eq. (12) labels G(1)[t] over mix-stage terms, and the text does not settle whether this is G(2) or whether the index is t or n.

Doerig 2020 (1.12.529) gives network counts of 43 (Figure 5 caption, p. 8) and 50 trained minus exclusions (Methods, p. 15). Line-flanker group sizes are 2, 4 or 6 in the Methods and 2, 4, 6 or 8 in the Figure 8 caption.

Kar 2019 (1.12.523) gives a mask duration of 167 ms in the text and 134 ms in the Figure 5 legend and bars. Figure 4B's axis reads late OST above 145 ms, while the text says above 150 ms.

Two records of one review. Grossberg 2020 at 1.12.325 and 1.12.327 have the same title, author and year, and both give kind review and port verdict no. They differ in family assignment (eight families against six) and in the page given for the surface-shroud resonance (page 15 in 1.12.325, page 16 in 1.12.327). The records do not settle which governs, and the two should be reconciled.

Human agreement. Linsley 2020 (1.12.522, page 6, Fig. 2a) gives F1 ODS on BSDS500 of 0.803 for humans, 0.806 for BDCN and 0.802 for the gamma-Net.

## Open points

Several points are not settled by the papers as read. The beta, d_r, d_k and d_v chosen for each experiment in Ramsauer 2021 are not printed; the paper gives search grids for beta and one d_k value (64, in a BERT-base example, p. 78). In Linsley 2018 the gate function sigma has no printed formula, and the time gain eta_t has no printed value. The Algorithm 1 ReLU in Lotter 2017 is a choice a port must make. The omega term in the candidate state of Linsley 2020 is a convolution or an elementwise product, and the text does not say. The meaning of the 8-channel and 16-channel 1x1 convolutions in Linsley 2020's Table S1 is not given. Whether Petrenko 2024's Eq. III (14) sqrt(n_i) scaling is intended is not explained. Whether the batch-normalized hGRU is behind the main Pathfinder results is not settled. The number of GLM control predictors in Kietzmann 2019 is 10 in the text, which names seven clusters; the Supplemental Figure 1 caption gives 11 categorical predictors plus Gist, real-world size and a constant. The FDR threshold for the Granger analysis is p < 0.05 in Methods and q < 0.05 in the Figure 2 caption. Whether the 64% and 73.9% classification figures in Kietzmann 2019 use the 92 experimental stimuli is not named. The Preface's title, byline and year are not printed; the title is uncertain. The routing iteration count for Doerig 2020 Experiment 1 is not printed. The two Ramsauer storage-base constants above are unresolved. The Figure 5 L0 readout at 5K in Lotter 2017 is read from the figure only and is approximate.

## Bearing on lamina

The family is mostly discrete-time, backpropagation-trained networks, so its direct bearing on lamina's packages is limited. It touches several.

The kernel package bears on the shunting form. Linsley 2018 (1.12.532, page 4) puts shunting horizontal inhibition beside a horizontal excitation term with linear and multiplicative parts (page 5), and Linsley 2020 (1.12.522, page 4) puts shunting suppression beside additive facilitation, so both are the kind of circuit the shunting rate in the kernel package would represent. Neither gives constants that lamina could reuse without the other sources.

The pathway package bears on gated and weighted terms. The gain and mix gates of Linsley 2018 (pages 4 to 5) and the sigmoid gates of Linsley 2020 (page 4) are gated pathway terms, and the softmax attention update of Ramsauer 2021 (1.89.9, page 3) is a weighted sum over stored patterns.

The layer package bears on recurrent block reuse. CORnet-S (Kubilius 2019, 1.12.521, page 3) passes the output of its V2, V4 and IT blocks back through the same block, repeated two, four and two times, which is a layer-level reuse pattern. The layer package's role kernels are not implemented by these models.

The laminart package bears on the grouping line. Bornet 2021 (1.12.508) includes a Laminart grouping model and reports that the Laminart model qualitatively reproduces the human genetic-algorithm results (page 9), and it takes the Laminart segmentation model, in which illusory contours form between aligned edges, from Francis et al. 2017 (1.12.576). Doerig 2020 (1.12.529) and the capsule models are a rival account of the same grouping data.

The match package bears on ART search. Petrenko 2024 (1.12.402, PDF 37 to 41) describes the ART match, vigilance test and dual-vigilance cascade, and Grossberg 2020 (1.12.325, pages 7 and 12) describes the matching rule and match tracking. Ramsauer 2021's update is also a retrieval rule, which the match package does not implement.

The learning package bears on local learning rules. DeepART (Petrenko 2024, PDF 129 to 137) is a gradient-free local rule for fixed deep networks, and the VAM mismatch learning in Grossberg 2020 (1.12.325, page 19) is a local teaching signal. Neither is in lamina.

No record in the family bears on the cartword, listparse, kg14, lightness or fillingin packages.

## Papers in the family, by year

2017: Spoerer, McClure and Kriegeskorte (1.12.519); Lotter, Kreiman and Cox (1.12.533); Sabour, Frosst and Hinton (1.12.535).
2018: Linsley, Kim, Veerabadran, Windolf and Serre (1.12.532).
2019: Doerig, Bornet, Rosenholtz, Francis, Clarke and Herzog (1.12.507); Kietzmann, Spoerer, Sorensen, Cichy, Hauk and Kriegeskorte (1.12.517); Kubilius, Schrimpf, Kar and colleagues (1.12.521); Kar, Kubilius, Schmidt, Issa and DiCarlo (1.12.523).
2020: Grossberg (1.12.325); Grossberg (1.12.327); Linsley, Kim, Ashok and Serre (1.12.522); Doerig, Schmittwilken, Sayim, Manassi and Herzog (1.12.529); van Bergen and Kriegeskorte (1.12.534).
2021: Boutin, Franciosini, Chavane, Ruffier and Perrinet (1.12.526); Bornet, Doerig, Herzog, Francis and van der Burg (1.12.508); Ramsauer et al. (1.89.9).
2022: Millidge, Salvatori, Song, Lukasiewicz and Bogacz (1.89.8).
2023: Zhang, Jiang and Xu (1.12.277).
2024: Petrenko (1.12.402).
2025: Zangana, Mohammed, Omar, Mustafa and Vitianingsih (1.12.288); Grossberg (1.12.321).
Undated: Preface (1.12.282).
