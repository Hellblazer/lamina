# Machine-learning application family

## Scope

The family holds 37 papers. Thirty-four carry a year, from Williamson 1995 (1.89.11) to three 2025 papers: Zangana, Mustafa and Omar 2025 (1.12.283), Zangana, Mohammed, Omar, Mustafa and Vitianingsih 2025 (1.12.288) and Kamran et al. 2025 (1.12.300). Three are undated: Carpenter and Govindarajan (1.12.248), Carpenter and Ravindran (1.12.257) and Carpenter, Gopal, Shock and Woodcock (1.12.270). Most of the family is an application of an ART or ARTMAP classifier to a task: speech, remote sensing, radar, faces, web prefetching, boiler control, radiotherapy QA. Eleven dated papers fall in 2000 to 2008 and sixteen in 2019 to 2025. Between them the family has one paper in 1997, one in 2011, two in 2013, and one each in 2016 and 2017, with none in 2009 or 2010.

The family is not a set of laminar circuit models. Four papers receive the port verdict not-a-model, and none receives a verdict of yes. Twenty-seven are partly portable and six are not portable (no). Three papers in the family are not ART at all: Spoerer et al. 2017 (1.12.519), a backpropagation-trained recurrent convolutional network; Kim et al. 2020 (1.12.525), a convolutional network with fGRU horizontal and top-down modules; and Boutin et al. 2021 (1.12.526), a sparse predictive-coding network. Ramsauer et al. 2021 (1.89.9) is a Hopfield network that the authors identify with transformer attention. Two papers, Doerig et al. 2019 (1.12.507) and Bornet et al. 2019 (1.12.536), use the Laminart grouping model as a crowding model.

## How the models developed

The sequence below follows the years in the records. Each step names what was added and where it is printed.

1. Williamson 1995 (1.89.11) replaces the hyperrectangle categories of fuzzy ARTMAP with separable Gaussians. Each category keeps a mean, a per-dimension variance and a count, and choice and match use a Gaussian discriminant with and without the log prior (p. 10). The paper compares the model with fuzzy ARTMAP on noisy two-dimensional tasks and reports fewer categories on those tasks (pp. 16, 17 and 25). Tan 1995 (1.12.268) is a two-module associative memory: two ART modules share one category field, so each node encodes a whole input pair, and resonance in both modules precedes learning (eqs. 3 to 11, p. 5). Its sonar results of 91.6 and 92.9 percent are means over 20 runs (p. 7).
2. Wang, Naghdy and Ogunbona 1997 (1.12.258) applies fuzzy ART to texture images. A Gabor wavelet extractor feeds the network whose input layer gains a frequency when, at the end of a block of 200 inputs, the error ratio reaches 92 percent (p. 5). Its added mechanisms are the Gabor filter bank (p. 4), the error node and reset wave (p. 4), and input-layer growth on the error ratio (p. 5).

3. Granger et al. 2000a (1.12.250) applies fuzzy ARTMAP in its MT- variant to radar emitters with four kinds of incomplete data. It adds the indicator vector for missing components (pp. 3 to 4), the coactivation test (pp. 4 to 5), the familiarity discrimination of ARTMAP-FD and the learning of unfamiliar classes during testing (pp. 5 to 6). Its MT- step, which raises vigilance after an incorrect prediction and lowers it by a small epsilon, is given in words only (p. 2). Granger et al. 2000b (1.12.347) builds a complete radar electronic support system around the same classifier, with nearest-neighbour Kalman tracking and per-track evidence fields (p. 24). It reports 99.56 percent on the 50 percent training split of the 52,192 pulses (p. 15) and a 96.9 percent hit rate with 12.9 percent false alarms on the full system (p. 26).

4. Carpenter and Milenova 2000 (1.12.259) is a review of ART and ARTMAP, with a short account of distributed ART and a case study of ARTMAP on a cardiac emergency-department database. It prints no equations, figures or tables. It discusses distributed ART and does not give its equations (see the port table). Campos and Carpenter 2001 (1.12.299) is not an ART paper. S-TREE grows a binary tree of weight vectors online for clustering and vector quantization, with one winner per level, and its sibling pairs tend to align with the first principal component of the parent's data (eq. 3, p. 3; S-TREE1 in Appendix A, pp. 19 to 20). Its image results put S-TREE2 near the generalized Lloyd algorithm at a small fraction of its training time (Table 5, p. 15).

5. Carpenter et al. 2004 (1.12.253) combines default ARTMAP with the default boundary and filling-in systems BCS and FCS for remote-sensing images (p. 3). Its two demonstrations are road-boundary completion (Figures 1 and 2, PDF pages 3 and 4) and a class hierarchy from inconsistent labels (Figure 4). Carpenter and Martens 2005 (1.12.245) adds a post-training rule procedure to a trained default ARTMAP: pairwise co-predictions, implication rules with a confidence value, equivalence between classes that imply each other, and level assignment by repeated removal of antecedents (pp. 4 to 5). Carpenter, Martens and Ogas 2005 (1.12.263) reuses that procedure and replaces the global N or G selection with a per-pixel cut at the largest drop in the net signal (p. 5). It runs four-strip cross-validation over 12 combinations with equivalence threshold 90 percent and minimum confidence 50 percent fixed in advance (pp. 4 and 6). Carpenter and Ravindran (1.12.257) extends the same procedure to fuse two labelling domains of the same pixels. The fused system trains on the union of the two label sets, and the fused Boston hierarchies are in Figures 7 and 8 (p. 6). Chelian and Carpenter 2005 (1.89.19) places a dimensionless shunting colour model in front of a default ARTMAP classifier, which it applies to car-colour recognition on orthophoto pixels (eqs. 1 and 2, p. 3; Table 2, p. 4). The double opponent II gain K has only a range, between 1 and E/epsilon (p. 4), so that cell is not fully determined by the page.

6. From 2006 to 2008 the family turns to analog-input and dynamic variants. Mahyabadi et al. 2006 (1.12.255) applies ART 2A to eigenface features (p. 5). Vieira and Lee 2007 (1.12.276) routes ART 2 categories to one recurrent network each, trained by an extended Kalman filter (PDF pp. 3, 9). Cano-Izquierdo et al. 2008 (1.12.261) turns the FasArt activation, RESET and weight learning into differential equations; with constant input and matched constants the model reduces to static FasArt (p. 3). Grossberg and Huang 2008 (1.12.329) applies Default ARTMAP 2 to scene classification, with a shunting gist stream and a texture stream of region statistics in front of it (pp. 7 to 9, 16). Yap et al. 2008 (1.89.13) adds the epsilon-insensitive loss and a GRNN-style output to a modified Gaussian ART module (p. 2). Vigdor and Lerner 2007 (1.89.12) replaces the hyperrectangles of fuzzy ARTMAP with multidimensional Gaussian categories, chosen by maximum posterior, and limits each category's hypervolume by a vigilance test, which match tracking lowers (eqs. 5 to 20, pp. 3 to 5). It is a classifier, not a neural circuit.

7. From 2011 to 2016 the family moves to hardware and control. Martinez-Zarzuela et al. 2011 (1.12.265) ports fuzzy ARTMAP and SOON to a GPU (p. 4). Mokhtar and Howe 2013 (1.12.291) compares fuzzy ARTMAP and Gaussian ARTMAP as online boiler controllers (p. 7). Haque and Bhuiyan 2013 (1.89.20) applies a classifier it calls ART, with matching and resonance and learning only in the resonant state, to Gabor face features, and cites no Carpenter or Grossberg work. Gracia and Sudha 2016 (1.12.296) applies ART 2 to web access logs for prefetching (pp. 19 to 20). Tscherepanow 2011 (1.89.15) applies TopoART to on-line regression. A mask inhibits the input nodes of the variables to be predicted (eqs. 12 to 15, pp. 6 to 7), and its Table 1 mean squared error is the lowest of the four methods compared on three of five UCI sets (p. 9).

8. From 2017 to 2021 the family widens. Spoerer et al. 2017 (1.12.519) and Kim et al. 2020 (1.12.525) are not ART. Gavrilov and Alsova 2019 (1.12.252) keeps the name ART-2 for a threshold clustering forecaster with no match or reset step. Dabhade 2019 (1.12.260) adds a 40-filter Gabor bank in front of two ART modules joined by a map field (p. 1). Doerig et al. 2019 (1.12.507) and Bornet et al. 2019 (1.12.536) run the Laminart grouping model as a crowding model (Doerig at p. 16, Bornet at p. 12). Kim et al. 2021 (1.12.293) builds a graph on top of fuzzy ART for online active semi-supervised learning (pp. 4 to 7). Boutin et al. 2021 (1.12.526) adds a fixed feedback strength to a predictive-coding network (p. 8). Ramsauer et al. 2021 (1.89.9) gives the continuous Hopfield energy and its softmax update (p. 3). Lotter, Kreiman and Cox 2017 (1.12.533) is a non-ART predictive-coding network. Each layer passes only its rectified prediction errors up a convolutional LSTM stack (eqs. 1 to 5, pp. 3 to 4), and a linear readout of the representation decodes latent face parameters (pp. 5 and 6).

9. From 2022 to 2025 the family adds hierarchical and lifelong variants. Masuyama et al. 2022 (1.12.279) introduces CAEA and HCAEA with a correntropy-induced metric (p. 3) and a data-derived vigilance (claimed on pp. 13 and 14). Zhang, Jiang and Xu 2023 (1.12.277) adds a convolutional front end and back-propagated updates to ART II (p. 4). Wu et al. 2023 (1.12.294) uses EM-ART and SM-ART as the memory for vision-and-language navigation (SM-ART is described on pp. 8 to 9). Petrenko et al. 2024 (1.12.336) introduces symbolic tree ART (START), which clusters grammar-parsed rows with no feature encoding (p. 2). Petrenko 2024 (1.12.402), a dissertation, carries START forward as Paper I, adds a context-recognition component in Paper II and DeepART, a gradient-free local rule for fixed deep networks, in Paper III (PDF pp. 118 to 152). The 2025 papers are a review (1.12.283, pp. 95 to 96), a face-recognition pipeline (1.12.288, pp. 10 to 12) and Kamran et al. 2025 (1.12.300, pp. 14 to 17), a one-class feature extractor for radiotherapy plan checks.

## Mechanisms and where each is defined

The table lists mechanisms that recur across the family. Where the records name a defining source outside the family, the source is given. The page is the one the records give.

| Mechanism | First defined or printed in the family | Recurs in |
| --- | --- | --- |
| Fuzzy ART choice, vigilance match and fast learning | Stated in Carpenter, Grossberg and Rosen 1991 (1.12.275), which is in the collection; first used in the family by Wang et al. 1997 (1.12.258, p. 3) | Granger et al. 2000b (1.12.347, pp. 12 to 13); Martinez-Zarzuela et al. 2011 (1.12.265, p. 4); Kim et al. 2021 (1.12.293, p. 4); Kamran et al. 2025 (1.12.300, through its base) |
| Complement coding | Granger et al. 2000a (1.12.250, p. 2); no record names its defining source | Carpenter et al. 2005 (1.12.263, p. 5); Grossberg and Huang 2008 (1.12.329, p. 20); Petrenko 2024 (1.12.402, PDF p. 130) |
| Map field and ARTMAP match tracking | Carpenter, Grossberg and Reynolds 1991 (1.12.315) for the ARTMAP map field | Dabhade 2019 (1.12.260, p. 5); Petrenko 2024 (1.12.402, Paper III) |
| MT- negative match tracking | Granger et al. 2000a (1.12.250, p. 2), citing Carpenter and Markuzon 1998, which is not in the collection | Granger et al. 2000b (1.12.347, p. 16) |
| Indicator vector for missing components | Granger et al. 2000a (1.12.250, p. 3) | Granger et al. 2000b (1.12.347, p. 18) |
| ARTMAP-FD familiarity discrimination and learning of unfamiliar classes | Granger et al. 2000a (1.12.250, pp. 5 to 6), citing Carpenter, Rubin and Streilein 1997, which is not in the collection | Granger et al. 2000b (1.12.347, pp. 20 to 21) |
| Separable Gaussian category and Gaussian discriminant | Williamson 1995 (1.89.11, p. 10) | Granger et al. 2000b (1.12.347, Table 5); Mokhtar and Howe 2013 (1.12.291); Yap et al. 2008 (1.89.13) |
| Default ARTMAP: winner-take-all training, distributed testing | Carpenter 2003, Default ARTMAP (1.89.24), which is in the collection and is described in the family's records only through their citations | Carpenter et al. 2004 (1.12.253); Carpenter and Martens 2005 (1.12.245); Carpenter, Martens and Ogas 2005 (1.12.263, p. 5); Grossberg and Huang 2008 (1.12.329, pp. 20 and 22, complement coding and distributed prediction only; no refit is printed); Carpenter and Ravindran (1.12.257, p. 3) |
| Per-pixel cut at the largest signal drop | Carpenter, Martens and Ogas 2005 (1.12.263, p. 5) as the per-pixel method; the distributed-code maximum-drop filter is in Carpenter and Martens 2005 (1.12.245, p. 3) | Carpenter and Ravindran (1.12.257, p. 4) |
| Implication rules, confidence, equivalence and level assignment | Carpenter and Martens 2005 (1.12.245, pp. 4 to 5) | Carpenter, Martens and Ogas 2005 (1.12.263, pp. 6 to 7); Carpenter and Ravindran (1.12.257, p. 4) |
| Boundary contour and filling-in (BCS and FCS) | Grossberg and Mingolla 1985 (1.12.360) for BCS, whose equations A1 to A8 and A10 to A19 are printed; for FCS in prose only, its diffusion equations deferred to Cohen and Grossberg (in press) | Carpenter et al. 2004 (1.12.253, p. 3) uses the systems without printing them; Doerig et al. 2019 (1.12.507, p. 16) and Bornet et al. 2019 (1.12.536, p. 5) use the Laminart grouping layers |
| Shunting ODE with on-centre off-surround | Printed in Grossberg and Huang 2008 (1.12.329, Eqs 2, 6 and 12, pp. 7 to 9); the shunting functions cited by Petrenko 2024 (1.12.402, PDF p. 136) come from Cohen and Grossberg 1983 (1.12.272), which is in the collection | Cano-Izquierdo et al. 2008 (1.12.261, p. 3), where the activation is a differential equation |
| ART 2 choice, resonance, reset and learning | Carpenter and Grossberg 1987 (1.89.25), which is in the collection and is the ART 2 source the family cites | Mahyabadi et al. 2006 (1.12.255, p. 4, fast-commit slow-recode); Vieira and Lee 2007 (1.12.276, PDF pp. 6 to 7); Gracia and Sudha 2016 (1.12.296, p. 19) |
| Input-layer growth on an error ratio | Wang et al. 1997 (1.12.258, p. 5) | Not recurring in the family |
| Dynamic RESET and dynamic weight learning | Cano-Izquierdo et al. 2008 (1.12.261, p. 3) | Same paper, noise tests in Figs. 4 and 5 (pp. 4 to 5) and weight-learning tests in Figs. 6 to 8 (pp. 5 to 6) |
| Gabor filter bank in front of an ART classifier | Wang et al. 1997 (1.12.258, p. 4) | Dabhade 2019 (1.12.260, p. 1); Haque and Bhuiyan 2013 (1.89.20, PDF pp. 2 to 3) |
| Softmax update identified with attention | Ramsauer et al. 2021 (1.89.9, p. 3) | Ramsauer et al. 2021 (1.89.9, p. 5) identifies it with transformer attention |
| Two-winner vigilance test | Masuyama et al. 2022 (1.12.279, p. 5) | Not recurring in the family |
| Distributed dual vigilance | Brito da Silva et al. 2019 and 2020, which are not in the collection under those titles; the 2019 survey 1.12.391 prints the rules in summary (Sections 2.1.13 and 2.3.6) | Petrenko et al. 2024 (1.12.336, p. 11); Petrenko 2024 (1.12.402, Paper II); Kamran et al. 2025 (1.12.300, p. 6) |
| Epsilon-insensitive loss | Yap et al. 2008 (1.89.13, p. 2), citing Chu, Keerthi and Ong 2004, which is not in the collection | Not recurring in the family |

## Port state

The verdict is the one each paper's record gives. Where a record gives blockers, the first blocker is given. The last column names where the missing pieces are, with the tumbler where the collection holds them.

| Paper | Verdict | What blocks a port | Where the missing pieces are |
| --- | --- | --- | --- |
| Williamson 1995 (1.89.11) | partly | Slow-learning value, gamma selection rule, choice tie rule and the treatment of an uncommitted category are not printed | Carpenter et al. 1991 (1.12.315) and 1992 (1.12.254) for the full ARTMAP network; the 1993 slow-learning report is not checked here |
| Tan 1995 (1.12.268) | partly | Recall readout order beyond the x^a and x^b rules (pp. 5, 8); no printed procedure when no F2 node resonates; the step by which rho_a rises after a reset, since match tracking is given in words only | Carpenter and Grossberg 1987 (1.89.21 for ART 1, 1.89.25 for ART 2); Carpenter, Grossberg and Rosen 1991 (1.12.275) for fuzzy ART; Hecht-Nielsen 1987 and 1988 for the counterpropagation comparison, not checked against the collection |
| Wang et al. 1997 (1.12.258) | partly | alpha (Eq 3) has no value; the vigilance used in the runs (Eq 7) is not printed; the growth rule is ambiguous (Eq 16 against the threshold of 1.0); the symbol N in Eq 13 is not assigned | ART 1 base from Carpenter and Grossberg 1987 (1.89.21, dated 1987 in the collection); fuzzy ART rules at 1.12.275; Naghdy et al. 1996 (not in the collection) |
| Granger et al. 2000a (1.12.250) | partly | No circuit, so the model is a discrete classifier; alpha, M and the MT- epsilon are not printed; the MT- step is in words only; rescaling method; no numerical method | Carpenter and Markuzon 1998 (not in the collection); Carpenter, Rubin and Streilein 1997 (not in the collection); Carpenter et al. 1992 (1.12.254) |
| Carpenter and Milenova 2000 (1.12.259) | not-a-model | No dART equations, activation or signal function; no vigilance, learning-rate or threshold values | Carpenter 1997 on distributed learning (1.89.23, in the collection) |
| Granger et al. 2000b (1.12.347) | partly | Kalman noise values, state model and Where resolution sigma are not printed; the pulse data are not shared; Table 5 vigilance does not match Eq 2 | Williamson 1996, cited for the Gaussian rules, is not a separate record (the collection holds the 1995 report, 1.89.11); Granger et al. 1999b for the instance-counting value |
| Campos and Carpenter 2001 (1.12.299) | partly | Not a Grossberg circuit; the Type I pruning step 4.4.5 ("If Z = 0") has no printed case for the grandparent update (p. 20); alpha has no numeric value (p. 11) | A convention for the grandparent update; a value or schedule for alpha; a value of p for the Eq. (7) split test (p. 8), which the simulations do not use |
| Carpenter et al. 2004 (1.12.253) | not-a-model | BCS, FCS and ARTMAP equations, kernel constants, diffusion constants and step size are not printed; no numbers | Grossberg and Mingolla 1985 (1.12.360) for BCS, and for FCS in prose only; Carpenter, Grossberg and Reynolds 1991 (1.12.315) for ARTMAP; Parsons and Carpenter 2003 (not in the collection) for the map-production procedure |
| Carpenter and Martens 2005 (1.12.245) | partly | ARTMAP choice and learning laws are not printed; the net signal sigma_k has no closed form; the prose says to drop the class predicted by fewer pixels, while Step 3 removes every pair that includes the class with the larger count (p. 4); Step 3 uses >= e% where the prose says greater than e; the validation procedure for e and c is not given | Carpenter 2003, Default ARTMAP (1.89.24); Parsons and Carpenter 2003 (not in the collection) for the strip protocol |
| Carpenter, Martens and Ogas 2005 (1.12.263) | no | ARTMAP choice and learning equations and the fast-learning rate are not printed; no tie rule at the largest drop | Carpenter 2003 (1.89.24); Carpenter and Grossberg 1987 (1.89.25); Carpenter, Grossberg and Reynolds 1991 (1.12.315); Carpenter, Milenova and Noeske 1998 (not in the collection) |
| Chelian and Carpenter 2005 (1.89.19) | partly | K, the double opponent II gain, has only a range (p. 4); the passive decay rate B is not printed (p. 3), and eq. (2) drops it under a small-B assumption; no integrator or time step is named for eq. (1) (p. 3) | The default ARTMAP classifier, Carpenter 2003 (1.89.24); the MassGIS orthophoto pixels, which the paper describes but does not supply (p. 5) |
| Mahyabadi et al. 2006 (1.12.255) | partly | Vigilance, bias theta, eta after the first commit, PCA dimension, noise and illumination levels behind Table 1, cluster-to-subject mapping | Values have to come from another source; the ART 2 base is in 1.89.25 |
| Vieira and Lee 2007 (1.12.276) | partly | The phi function has no formula, slope or limits; Q(n) has no value and the EKF recursion has no Q term; the zero-counter branch of the ART 2 control flow is not given; trace preprocessing and the number of subnetworks per trace are not given | Carpenter and Grossberg 1987 (1.89.25) for the ART 2 control flow; a slope and limits for phi from a recurrent-network source, which the paper does not cite |
| Vigdor and Lerner 2007 (1.89.12) | partly | A classifier, not a circuit; the Experiment 3 variance schedule (p. 10) and the Experiment 5 densities (p. 13) are not given; delta is printed only as a constraint (p. 4) | Fuzzy ART and fuzzy ARTMAP rules from Carpenter et al. 1992 (1.12.254) and Carpenter, Grossberg and Rosen 1991 (1.12.275); Williamson 1996 for the Gaussian ARTMAP comparison, which the collection holds only as the 1995 report (1.89.11) |
| Cano-Izquierdo et al. 2008 (1.12.261) | partly | Membership function eta has no closed form (only the Fig. 1 triangle); epsilon, B_W, B_V and sigma* for Section 4 are not printed; the constant A is unidentified; A_R has two values; integration method and step size | A closed form for eta from FasArt (Cano et al. 1996, not in the collection); Matko, Karba and Zupancic 1992 for the motor constants (not in the collection) |
| Grossberg and Huang 2008 (1.12.329) | partly | Integrator, step size, time to steady state and initial conditions for Eqs 2, 6 and 12 are not printed; no random seed; Eq 27 has an undefined index b; Eq 19 sums over pi where the region is delta | The paper names no source for the integration scheme or step size |
| Yap et al. 2008 (1.89.13) | partly | Constant of proportionality in eq (4) is not printed; Table I gives rho_b = 0 for regression while the prose says rho_b equals rho_a; the rule for choosing rho_a, gamma_a and epsilon_a, which the paper does not say avoided the test set | Chu, Keerthi and Ong 2004 and Xu and Zhang 2004 (not in the collection); Specht 1991 (not in the collection); Williamson 1996 |
| Mokhtar and Howe 2013 (1.12.291) | partly | Alpha, beta and gamma have no values, only ranges or symbols; input dimension not stated; temperature scaling; setpoint encoding; the simulation model is not printed | The building simulation model named in the paper's highlights (p. 18), not in the paper |
| Haque and Bhuiyan 2013 (1.89.20) | no | Gabor kernel support, channel spreads and frequencies are missing; binarization algorithm is absent and the ten 3 by 3 fonts appear only in Fig. 4, not transcribed; no ART equations, vigilance or learning rate | ART 1 equations from the ART literature (1.89.21); Gabor design from Andrysiak and Choras 2005 and Daugman 1985 (not checked here) |
| Gracia and Sudha 2016 (1.12.296) | partly | Symbol t in the B:8 bottom-up factor is undefined; Step 10 has no stop condition; new-node initialization in words only; top-down sign and range; k in k-fold | A primary ART 2 source (1.89.25); the server log is not published |
| Spoerer et al. 2017 (1.12.519) | partly | A backpropagation-trained convolutional network, not a shunting circuit; initial weights, padding, top-down crop rule and T in Eq 11 are not printed | Krizhevsky et al. 2012 (local response normalization), Zeiler et al. 2010 and LeCun et al. 1998 (not in the collection) |
| Lotter, Kreiman and Cox 2017 (1.12.533) | partly | The ConvLSTM gate equations are not printed (p. 3), so the forward computation is not fixed | The ConvLSTM gate equations in Shi et al. 2015 and the LSTM base in Hochreiter and Schmidhuber 1997, not checked against the collection |
| Gavrilov and Alsova 2019 (1.12.252) | partly | No layers, gates, match, reset or vigilance; the predicted-value update is in pseudo-code whose loop placement conflicts with the text; no normalization formula; no selection rule for the radius R | The paper does not reproduce the published ART 2 circuit; Grossberg 1976 (1.12.278) and Carpenter and Grossberg 1991, the book (1.12.275 is a different paper, Carpenter, Grossberg and Rosen 1991) are named, not used for equations |
| Dabhade 2019 (1.12.260) | partly | Which Gabor output feeds the classifier and how it is scaled; n; alpha, beta, rho and rho_ab values; ART_b choice; Eq 4.3 printed as k = k | ARTMAP rules at Carpenter, Grossberg and Reynolds 1991 (1.12.315); the filter-bank parameters cite Kasar, Bhattacharyya and Kim 2016 (not in the collection) |
| Doerig et al. 2019 (1.12.507) | partly | LAMINART variant stages are in words only (p. 16); selection-signal standard deviation not printed; eight orientations used where some categories have more; template readout transform not specified | Cao and Grossberg 2005, held as the 2004 technical report 1.12.387, which prints V1 and V2 layer equations; Francis, Manassi and Herzog 2017 (1.12.576) for the layer equations |
| Bornet et al. 2019 (1.12.536) | no | Segmentation equations and parameters are not printed; the paper points to Francis et al. 2017 for more details and does not say that work gives them; selection-signal radius is not numeric; saliency Gaussian spread, threshold-to-match slope and intercept, and retina constants are missing | Francis, Manassi and Herzog 2017 (1.12.576) |
| Kim et al. 2020 (1.12.525) | partly | Batch-norm eta, initial recurrent state H[0] and initial batch-norm nu, loss function, input resolution, Adam beta and epsilon, Chronos gate biases, cABC warp constant, operator in the omega term | Linsley et al. 2018 (1.12.532, in the collection) for the fGRU unit; the rest is not in the collection |
| Kim et al. 2021 (1.12.293) | partly | BYOL and Parametric UMAP weights and the CNN architecture are not printed; LPART and A-SOINN update rules are not printed; argmax tie-break and update order are not printed | Kim et al. 2020 on LPART and Shen et al. 2011 on A-SOINN (not in the collection) |
| Boutin et al. 2021 (1.12.526) | partly | Fixed-point threshold T_fp is not valued (Table 1 prints T_stab); iteration count; l0 bound alpha_i; convolution padding; selection of 51 orientations; S1 pseudo-code | Sulam et al. 2017 and Beck and Teboulle 2009 (not in the collection); Rao and Ballard 1999 (1.12.574, in the collection) for the base model |
| Ramsauer et al. 2021 (1.89.9) | partly | DeepRC encoder beyond its one-dimensional convolution; UCI network sizes; d_r, d_k and d_v; drug-design input concatenation; baseline implementations | Demircigil et al. 2017 (not in the collection) for the storage proofs; the authors' PyTorch code is linked but not in the text |
| Masuyama et al. 2022 (1.12.279) | partly | Page 5 stops training the next layer at K = 2 while Algorithm 2 recurses at K >= 2; edge-age rule placement conflicts between page 5 and Algorithm 1; how Gamma is taken before lambda/2 points arrive | Liu, Pokharel and Principe 2007 (correntropy metric) and Henderson and Parmeter 2012 (kernel density), neither in the collection; Yamada et al. 2020 (HFTCA, not in the collection) |
| Zhang, Jiang and Xu 2023 (1.12.277) | partly | Channel counts, pooling and fully connected widths; constants a, b, c, e, m, n, beta, eta, M and N are named but not valued; transform functions f and g not formulated; decision thresholds | The paper names no source for these constants; the ART 2 base is in 1.89.25 |
| Wu et al. 2023 (1.12.294) | no | F2 decay rule and F3 episode law in words only (p. 7); EM-ART and SM-ART learning equations and values absent; node-landmark probability has no formula (Section 3.3); planner described only as "a planning algorithm" (Section 3.3.2) | Wang et al. 2012 (EM-ART, 1.89.5, in the collection); Hu et al. 2021 (SM-ART, not in the collection) |
| Petrenko et al. 2024 (1.12.336) | partly | No neurons, cells or differential equations; rho_lb and rho_ub not given; bodies of f_T, f_M, f_N, f_L and f_V not written; grammar only partly printed (Listing 1, p. 7) | Supplementary Table S1 for per-variant hyperparameters; Brito da Silva et al. 2019 and 2020 under the dual-vigilance titles, and Kasuba 1993 (not in the collection); Meuth 2007 (not in the collection) |
| Petrenko 2024 (1.12.402) | partly | START functions named but not written; CMT feature rows not printed; DDVFA match, reset and update rules not printed; c = 2.0 in Table 3 against a stated (0, 1) range; sign of the winner update conflicts between Eq III (9) and Algorithm 5 | Brito da Silva et al. 2020 (not in the collection) for DDVFA; Cohen and Grossberg 1983 (1.12.272) for the shunting functions; Kohonen 1990 for the SOM neighbourhood (not checked) |
| Martinez-Zarzuela et al. 2011 (1.12.265) | partly | No differential equations; alpha, beta, epsilon and O are not printed; the rotation operator is in words only; kernel steps are in images | Antón-Rodríguez et al. 2009 (SOON, not in the collection); Carpenter et al. 1992 (1.12.254) |
| Tscherepanow 2011 (1.89.15) | partly | alpha has no printed value (eq. 6, p. 5); rho_a, phi, tau and beta_sbm for the UCI runs are not printed, only the Fig. 1 values (p. 3); the grid-search optima are not given (p. 9) | Tscherepanow 2010 (TopoART, 1.12.269, in the collection); LibTopoART 0.20, the implementation the paper names (p. 3) |
| Zangana, Mustafa and Omar 2025 (1.12.283) | not-a-model | No circuit, equation or parameter value for any ART network; no protocol behind the headline accuracy and F1 | Carpenter and Grossberg 1998 is cited under that year; the collection has the 1987 ART papers and the Grossberg 2013 record (1.12.373) and the 2020 Grossberg review, held twice under one title (1.12.325 and 1.12.327) |
| Zangana et al. 2025 (1.12.288) | no | ART module given in prose and one inequality; vigilance not printed; CNN has no layer count or filter size; baseline unsourced | The ART variant is not named; the paper cites Grossberg 2013 (1.12.373) and Carpenter and Grossberg 1998 for ART itself, and the collection has no 1998 record |
| Kamran et al. 2025 (1.12.300) | partly | Eq (1) has no switch factor, so it updates every memory component; stopping rule for rounds with fewer than two epochs; dictionary size and encoder for beam features; OSVM kernel width; autoencoder settings | Brito da Silva et al. 2020 (not in the collection) for distributed dual vigilance; Coates and Ng 2012 for dictionary settings (not printed) |
| Carpenter and Govindarajan (1.12.248) | partly | Fuzzy ARTMAP matching, learning and reset equations are not in the paper; LT matrix, LMS step size, iteration count and stopping rule not printed; the speaker split is not named | Carpenter et al. 1992 (1.12.254); Widrow and Stearns 1985 for the LMS fit (not checked); the extrinsic results are in report [3], which is not part of this paper |
| Carpenter and Ravindran (1.12.257) | partly | Default ARTMAP choice, search and learning equations not printed; feature dimension M not given; post-processing distribution formula in words; voter aggregation not stated | Amis and Carpenter 2007 and Carpenter, Milenova and Noeske 1998 (not in the collection); Parsons and Carpenter 2003 (not in the collection); the 2009 Self-Supervised ARTMAP (1.12.375) is a different paper |
| Carpenter, Gopal, Shock and Woodcock (1.12.270) | not-a-model | No neural circuit, dynamics or numbered equations; ARTMAP match, reset, learning and category representation not printed; sigma_k has a name and no formula | Carpenter et al. 1992 (1.12.254, fuzzy ARTMAP); Carpenter et al. 1997 and 1999 on ARTMAP vegetation mapping (not in the title list); Lenney et al. 1996 (not in the collection) |

## What the family leans on

The works below are the ones the family most often needs for equations or values. Collection status is taken from the collection's catalog titles. Where the title list has no record, the entry says so.

| Work | In the collection | Needed by |
| --- | --- | --- |
| Carpenter and Grossberg 1987, ART 2 (1.89.25) | Yes | 1.12.255, 1.12.276, 1.12.277, 1.12.294, 1.12.296, 1.12.263 |
| Carpenter and Grossberg 1987, ART 1 (1.89.21) | Yes, dated 1987 | 1.12.258 (the family cites 1988) |
| Carpenter, Grossberg and Rosen 1991, fuzzy ART (1.12.275) | Yes | 1.12.258, 1.12.293, 1.12.277, 1.12.402, 1.12.347 |
| Carpenter, Grossberg and Reynolds 1991, ARTMAP (1.12.315) | Yes | 1.12.245, 1.12.260, 1.12.277, 1.12.253, 1.12.263 |
| Carpenter et al. 1992, fuzzy ARTMAP (1.12.254; also 1.89.35) | Yes, twice | 1.12.250, 1.12.277, 1.12.402, 1.12.248, 1.12.265, 1.12.270 |
| Carpenter 2003, Default ARTMAP (1.89.24) | Yes | 1.12.245, 1.12.253, 1.12.263, 1.12.257 |
| Carpenter 1997, distributed learning (1.89.23) | Yes | 1.12.259 (cited for dART); 1.12.347 cites Carpenter et al. 1997a and 1997b without tumbler |
| Grossberg 1976 (1.12.278) | Yes | 1.12.252, 1.12.300 |
| Cohen and Grossberg 1983 (1.12.272) | Yes | 1.12.402 |
| Grossberg and Mingolla 1985, BCS and FCS (1.12.360) | Yes; BCS equations printed, FCS in prose only | 1.12.253 |
| Francis, Manassi and Herzog 2017 (1.12.576) | Yes | 1.12.507, 1.12.536 |
| Linsley et al. 2018, horizontal GRU (1.12.532) | Yes | 1.12.525 |
| Rao and Ballard 1999 (1.12.574) | Yes | 1.12.526 |
| Wang et al. 2012, EM-ART (1.89.5) | Yes | 1.12.294 |
| Tan, Carpenter and Grossberg 2007 (1.89.29) | Yes | 1.12.294 |
| Carpenter and Markuzon 1998, ARTMAP-IC and MT- (no record) | No | 1.12.250, 1.12.259, 1.12.347 |
| Carpenter, Rubin and Streilein 1997, ARTMAP-FD threshold (no record) | No | 1.12.250, 1.12.347 |
| Carpenter, Milenova and Noeske 1998, distributed ARTMAP (no record) | No | 1.12.263, 1.12.329, 1.12.257 |
| Parsons and Carpenter 2003, strip protocol (no record) | No | 1.12.245, 1.12.263, 1.12.257 |
| Naghdy, Wang and Ogunbona 1996, Gabor extractor (no record) | No | 1.12.258 |
| Cao and Grossberg 2005, Laminart layers (1.12.387 is the 2004 technical report of their stereopsis model, catalog-dated 2005; it prints V1 and V2 layer equations, but whether it is the source the vision records cite is not checked) | Yes, as the technical report 1.12.387 | 1.12.507, 1.12.536 |
| Brito da Silva et al. 2019 and 2020, distributed dual-vigilance FuzzyART (no record; 1.12.318 is a 2020 iCVI-ARTMAP paper, 1.12.391 a 2019 survey) | No | 1.12.336, 1.12.402, 1.12.300 |
| Cano et al. 1996, FasArt (no record) | No | 1.12.261 |
| Matko, Karba and Zupancic 1992, motor constants (no record) | No | 1.12.261 |
| Demircigil et al. 2017 (no record) | No | 1.89.9 |
| Hu et al. 2021, SM-ART (no record) | No | 1.12.294 |
| Kim et al. 2020, LPART; Shen et al. 2011, A-SOINN (no record) | No | 1.12.293 |
| Yamada et al. 2020, HFTCA (no record) | No | 1.12.279 |
| Sulam et al. 2017; Beck and Teboulle 2009 (no record) | No | 1.12.526 |
| Krizhevsky et al. 2012; Zeiler et al. 2010; LeCun et al. 1998 (no record) | No | 1.12.519 |
| Kasuba 1993, simplified FuzzyARTMAP (no record) | No | 1.12.336, 1.12.402 |
| Meuth 2007, Gram-ART (no record) | No | 1.12.336 |
| Lenney et al. 1996 (no record) | No | 1.12.270 |

The three to fetch before any port in the family are the distributed dual-vigilance FuzzyART rules (three records depend on them; 1.12.391 prints them in summary, with the constants given only as ranges), the Laminart layer equations of Cao and Grossberg 2005, held as the technical report 1.12.387 (two vision records depend on them; that report should be read first), and the ARTMAP-FD and MT- rules of Carpenter, Rubin and Streilein 1997 and Carpenter and Markuzon 1998 (two radar records depend on them).

## Corrections and disagreements

Within the papers, these are the disagreements found on reading them. Each names the page where the disagreement appears.

Mokhtar and Howe 2013 (1.12.291, p. 12) says switching rises with rho. Its Table 1 gives 0.1201 at rho 0.90, and the value 0.1714 is printed for rho 0.25, 0.50 and 0.75 without explanation.

Spoerer et al. 2017 (1.12.519, p. 11) says BLT is best across all tasks. Table 2 has BL at 0.77 against BLT at 0.80 on light debris, and Table 5 has BT ahead of BLT at SNR 1 and 0.5.

Yap et al. 2008 (1.89.13) is reported as better on seven of nine experiments. A check of the same tables counts six on test, with the seventh resting on the text alone.

Vieira and Lee 2007 (1.12.276) gives NMSE 0.4057 for Bc-Octext in Table 1 and 0.4077 in the text for the same run.

Wang et al. 1997 (1.12.258, p. 7) prints different values at the same group counts for the feature-adaptive system in Table 2 and the wavelet/neural network system in Table 3 (0.92 against 0.93, and so on), and the text does not explain the difference.

Carpenter and Martens 2005 (1.12.245, pp. 4 to 5) says in its prose to drop the class predicted by fewer pixels. Step 3 removes the pair including the class with the larger count.

Masuyama et al. 2022 (1.12.279) disagrees with itself on two rules: the recursion stops at K = 2 on page 5 but Algorithm 2 recurses at K >= 2, and the edge-age rule applies in Cases II and III on page 5 but to every input after initialization in Algorithm 1 (page 6).

Ramsauer et al. 2021 (1.89.9) gives two storage-base examples that disagree: c at least 3.1546 with 1.3718 (Theorem A5, p. 49) and 3.1444 with 1.2585 (Corollary A1, p. 51).

Doerig et al. 2019 (1.12.507) excludes Deep Textures from the crowding claim on page 23 but marks it Yes for crowding in Figure 15 on page 21.

Kim et al. 2020 (1.12.525) gives 648 human participants (324 per challenge) in Section 5 and Appendix D, and Appendix D also gives 18 participants for the 600 images per challenge (pp. 22 to 23). The conflict is recorded here and not settled.

Kim et al. 2021 (1.12.293) says in its Section 6.1 that MPART is highest in every setting except the MLP. Its Table 12 shows A-SOINN higher at budgets 10 and 20 on Mouse. The same section says MPART with Random beats LPART, while Table 1 shows LPART higher on Mouse at 1/1000 and 1/500 and on Fashion MNIST at 1/500.

Zhang, Jiang and Xu 2023 (1.12.277, p. 12) claims fewer new classes than the earlier ART II variants only. PAN's mean of 4.67 new classes is above the 3.42 that the same paper prints for ResART.

Cano-Izquierdo et al. 2008 (1.12.261) gives A_R as 0.99 on page 3, as 0.05 in the text on page 8 and as 0.065 in the captions of Figures 20 and 21.

Boutin et al. 2021 (1.12.526) prints the threshold as T_fp in the text and T_stab in Table 1. The records take them to be one threshold by inference.

Petrenko 2024 (1.12.402, Paper III) prints a negative performance measure PM for both DeepART variants in Table 9, while its text calls the ratios generally positive. The winner-update sign conflicts between Eq III (9) and Algorithm 5 line 8.

Zangana et al. 2025 (1.12.288, p. 10) gives Yale at 94.8 percent in Table 1, while Section 2.6.1 says accuracy is above 95 percent on all sets. Its Eq (4) prints the F1 denominator as precision times recall, which equals the numerator, so the equation as printed is 2 for any inputs; the table values fit 2PR/(P+R).

Zangana, Mustafa and Omar 2025 (1.12.283, p. 95) reports 91 percent precision, and its Figure 1 reads near 0.95 when measured from the plot.

Gracia and Sudha 2016 (1.12.296, p. 13) cites Figure 5 for a silhouette claim. Figure 5 is a weight plot, so Figure 7 is probably meant, and on Figure 7 ART2 is not above k-means at every cluster count. Its Figure 11 gives ART1 a higher recall at 25 requests (about 0.84 against 0.80), against the text's claim that ART2 is higher on all three measures.

Carpenter and Milenova 2000 (1.12.259) claims in its abstract (p. 1) a quantitative match to Markram and Tsodyks. The body (p. 3) gives only the qualitative LTP and LTD-like behaviour. Its favourable comparison with logistic regression and decision trees (p. 6) is stated with no numbers.

Granger et al. 2000b (1.12.347) and Carpenter and Milenova 2000 (1.12.259) both cite Carpenter and Ross 1995 for ART-EMAP. The collection holds that work as 1.12.362, a technical report whose text is dated 1993 and whose catalog year is 1995.

The two Granger et al. 2000 papers, 1.12.250 and 1.12.347, are cited here as 2000a and 2000b. Default ARTMAP is 1.89.24; 1.12.244 is Carpenter's 2003 paper on distributed prediction.

## Open points

The papers and their catalog records do not settle these. Each is named where it arises.

Williamson 1995 (1.89.11) is a 1995 technical report. Granger et al. 2000b (1.12.347) cites Williamson 1996 for Gaussian ARTMAP, and Yap et al. 2008 (1.89.13, p. 2) describes that 1996 model as having a quadratic loss and match tracking. The 1996 citations name the same model, which the collection holds as 1.89.11, the 1995 technical report.

Carpenter and Govindarajan (1.12.248) and the 1993 Carpenter and Govindarajan paper (1.12.243) have similar titles. 1.12.248 cites a 1993 technical report by the same authors as its reference [3]. 1.12.243 cites the same authors' 1993 technical report as a separate item for its extrinsic results, so 1.12.243 is not that report; neither record shows the report itself.

Carpenter, Martens and Ogas 2004 is cited by Carpenter and Ravindran (1.12.257) and by Carpenter, Martens and Ogas 2005 (1.12.263). The only 2004 record with these authors is Carpenter et al. 2004 (1.12.253), whose author list differs; the match is not confirmed.

Carpenter, Gopal, Shock and Woodcock (1.12.270) has no year on any page. The running header gives TR-2001-010 and the catalog gives 2013. The body names only ARTMAP as the variant, but cites Fuzzy ARTMAP (Carpenter et al. 1992, ref. [22]) for committee voting, and no page states which variant was used.

Carpenter and Ravindran (1.12.257) has no year on any page; the catalog gives 2008. The title page gives the second author as Arun and the catalog as Anjana.

Carpenter and Govindarajan (1.12.248) has no year and no venue on any page.

Carpenter et al. 1992 is in the collection twice, as 1.12.254 and 1.89.35. The two records have different titles and venues (a July 1992 conference paper whose conference name is not printed, with an IJCNN 1992 DOI, for 1.12.254; IEEE Transactions on Neural Networks for 1.89.35) and the same five authors. This guide treats them as one paper; the records do not say they are the same work.

Zangana, Mustafa and Omar 2025 (1.12.283) cites Carpenter and Grossberg 1998 for the ART equations. The collection holds no record under that year.

The Grossberg and Mingolla question is settled by the records. Grossberg and Mingolla 1985 (1.12.360, Psychological Review) defines the BCS and describes the FCS in prose; the FCS diffusion equations are deferred to Cohen and Grossberg (in press). Grossberg and Mingolla 1985 (1.12.339, Perception and Psychophysics) defines the boundary contour system for textures and periodic scenes. Carpenter et al. 2004 (1.12.253) needs the first.

The Carpenter 1997 question is settled by the record of 1.89.23. Carpenter 1997 (1.89.23) is the Neural Networks paper on distributed learning, recognition and prediction, which is the dART source that Carpenter and Milenova 2000 (1.12.259) and Granger et al. 2000b (1.12.347) cite.

The original distributed dual-vigilance rules are not in the collection; the 2019 survey 1.12.391 summarises them (Sections 2.1.13 and 2.3.6). The collection holds a 2020 Brito da Silva record (1.12.318, iCVI-ARTMAP), a different model, and no record of the 2019 dual-vigilance fuzzy ART paper that 1.12.318 cites. Three family records depend on the rules.

## Bearing on lamina

The family touches several packages, though most of its papers are classifiers and do not bear on circuits.

Kernel. The shunting ODEs of Grossberg and Huang 2008 (1.12.329, Eqs 2, 6 and 12, pp. 7 to 9) fit the shunting rate and signal functions. The differential activation and RESET of Cano-Izquierdo et al. 2008 (1.12.261, p. 3) do not have a shunting form: Eqs 11 and 12 take a product and a normalised sum of input terms. The integrator and step size for both are not printed, so a port needs a numerical convention from outside the family. Petrenko 2024 (1.12.402) cites Cohen and Grossberg 1983 (1.12.272) for the shunting competitive system of its Eq III (18) and the stability it inherits; 1.12.272 is in the collection.

Pathway. The family's ART bottom-up and top-down weight rules, in Mahyabadi et al. 2006 (1.12.255) and Vieira and Lee 2007 (1.12.276), are the nearest discrete counterparts to the instar and outstar laws in pathway. Their forms differ, and this guide did not check them against the package.

Layer. The laminar role kernels would take the Laminart grouping stages that Doerig et al. 2019 (1.12.507, p. 16) describe in words only, and the Laminart grouping layers that Bornet et al. 2019 (1.12.536, p. 5) rely on. The Laminart network both papers build on is Cao and Grossberg 2005, which both cite for it. The collection holds 1.12.387, a 2004 technical report of that group's stereopsis model with V1 and V2 layer equations, which may be the source; this is not confirmed. Doerig's LAMINART stages are in words only. Kim et al. 2020 (1.12.525) adds horizontal and top-down connections, and Boutin et al. 2021 (1.12.526) adds a top-down prediction path. Both are convolutional or predictive-coding networks, not laminar in lamina's sense.

Cartword and listparse. The family has no direct contact with either package.

KG14. The family has no direct contact with kg14. The ART match and reset tests across the family are the closest relative of cortical.match, which lamina uses for the KG14 chunk field. The family gives several concrete match tests (fuzzy ART in 1.12.258 and 1.12.293, ART 2A in 1.12.255, the two-winner vigilance test of 1.12.279) that a match port could be checked against once the missing vigilance values are found.

LAMINART. Francis et al. 2017 (1.12.576) is the in-collection record of the segmentation model used by both vision papers. Bornet et al. 2019 (1.12.536) reproduces the inward-outward difference of Manassi et al. 2012 and the eccentricity interaction of Farzin et al. 2009 with that model. Bornet et al. report these results in Figures 9 to 14, and the bar heights are read by eye from the figures.

Lightness. The retina front end of Bornet et al. 2019 (1.12.536, p. 5) is a magnification and gain-control model, and the family gives no lightness equations. The lightness package is not touched.

Fillingin. Carpenter et al. 2004 (1.12.253, p. 3) runs FCS filling-in after road boundary completion (Figure 1), and describes it in prose only. Grossberg and Mingolla 1985 (1.12.360) describes boundary-gated featural filling-in in prose and Figure 3 and is in the collection; its diffusion equations are deferred to Cohen and Grossberg (in press), so the fillingin package has the fill described but not printed in that paper.

Learning. The family's learning laws are per-sample updates: fast commit and slow recode in 1.12.255, the Gaussian update of Williamson 1995 (1.89.11, PDF p. 12), the min-max update of fuzzy ART, and the extended Kalman filter of Vieira and Lee 2007 (1.12.276, PDF p. 9). These are the nearest material for a learning run of the kind the learning package records, but they are discrete, not ODE-based.

## Papers in the family, by year

1. Williamson 1995 (1.89.11)
2. Wang, Naghdy and Ogunbona 1997 (1.12.258)
3. Granger et al. 2000a (1.12.250)
4. Carpenter and Milenova 2000 (1.12.259)
5. Granger et al. 2000b (1.12.347)
6. Carpenter et al. 2004 (1.12.253)
7. Carpenter and Martens 2005 (1.12.245)
8. Carpenter, Martens and Ogas 2005 (1.12.263)
9. Mahyabadi, Soltanizadeh and Shokouhi 2006 (1.12.255)
10. Vieira and Lee 2007 (1.12.276)
11. Cano-Izquierdo et al. 2008 (1.12.261)
12. Grossberg and Huang 2008 (1.12.329)
13. Yap, Lim and Abidin 2008 (1.89.13)
14. Martinez-Zarzuela et al. 2011 (1.12.265)
15. Mokhtar and Howe 2013 (1.12.291)
16. Haque and Bhuiyan 2013 (1.89.20)
17. Gracia and Sudha 2016 (1.12.296)
18. Spoerer et al. 2017 (1.12.519)
19. Gavrilov and Alsova 2019 (1.12.252)
20. Dabhade 2019 (1.12.260)
21. Doerig et al. 2019 (1.12.507)
22. Bornet et al. 2019 (1.12.536)
23. Kim et al. 2020 (1.12.525)
24. Kim et al. 2021 (1.12.293)
25. Boutin et al. 2021 (1.12.526)
26. Ramsauer et al. 2021 (1.89.9)
27. Masuyama et al. 2022 (1.12.279)
28. Zhang, Jiang and Xu 2023 (1.12.277)
29. Wu et al. 2023 (1.12.294)
30. Petrenko et al. 2024 (1.12.336)
31. Petrenko 2024 (1.12.402)
32. Zangana, Mustafa and Omar 2025 (1.12.283)
33. Zangana et al. 2025 (1.12.288)
34. Kamran et al. 2025 (1.12.300)
35. Carpenter and Govindarajan, year not printed (1.12.248)
36. Carpenter and Ravindran, year not printed (1.12.257)
37. Carpenter, Gopal, Shock and Woodcock, year not printed (1.12.270)
