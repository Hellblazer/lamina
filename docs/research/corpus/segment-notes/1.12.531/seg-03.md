## Scope

Segment 3 of 3 covers PDF pages 39 to 57 of Potjans & Diesmann, "The Cell-Type Specific Cortical Microcircuit: Relating Structure and Activity in a Full-Scale Spiking Network Model". PDF pages 39 to 42 are the end of the reference list, printed pages 38 to 41. PDF pages 43 to 57 are the Supplemental Material, printed pages 42 to 56.

Section headings as printed, with printed page numbers: Supplemental Material (42); Connection probabilities (42); Derivation of Eq. (1) (42); Taylor-series expansion of Eq. (1) (42); Errors of experimental connection probabilities (42); Gaussian lateral connectivity model (43); Scaling factor (44); Consistent modification of target specificity: exact expression for redistribution of synapses (44); Selection of additional candidates for specific target type selection (46); Algorithmic compilation of integrated connectivity map (47); Gray-matter long-range inputs (47); Cell-type specific input structure (49); Wiring algorithm (50). Figure captions 13 to 20 and Tables 6 and 7 sit inside these sections.

This part of the document gives the supporting derivations for the connectivity map built in the main text. It derives the connection probability of K random synapses between two populations, the Gaussian lateral profile that reconciles anatomical and physiological sampling radii, the scaling factor used to compare the two data sets, the exact redistribution of synapses that sets target specificity, the step-by-step compilation of the integrated map, the estimate of external gray-matter inputs, the input hierarchy used for Figure 15, and the distributed wiring algorithm. It also reports four simulation checks (Figures 17 to 20) and gives the numerical connectivity values for the raw and modified data sets (Table 7).

## Content by section

Connection probabilities (printed 42 to 43, PDF 43 to 44). The section derives C(K), the probability that two neurons are connected by at least one of K synapses drawn independently with uniform probability, as one minus the probability of no connection. It then expands the expression in a Taylor series and keeps the linear term, so that C(K) is approximately K divided by (N_pre N_post). The approximation is stated as valid for small K over N_pre N_post. The printed text also gives the statistical error of the experimental connection probabilities: for physiological data the standard error is the binomial error sqrt(C_p(1-C_p)/Q), with delta C_p set to 0.01 for untested connections. The anatomical error is a lower bound taken from the neuron-count standard deviations of Beaulieu & Colonnier (1983).

Gaussian lateral connectivity model (printed 43, PDF 44). The anatomical and physiological mean connection probabilities are the integrals of a lateral profile C(r) over sampling radii r_a and r_p, giving equations (10) and (11). With identical C0 and sigma in both, the section solves for sigma (equation 5 in the main text, the limit r_a to infinity) and for C0 (equation 6). The physiological sampling radius for the raw data is 100 micrometres, from Thomson & Morris (2002). Changing the sampling radius from 50 to 150 micrometres changes both parameters by less than 8 percent.

Scaling factor (printed 44, PDF 45). The scaling factor zeta compares two connection-probability maps. Each map is first scaled so that its global mean equals the model connectivity C_m. The ratio of the larger to the smaller of the two estimates is then taken, restricted to zeta greater than 1, so that only agreement is measured and not which map gives the larger value. The section shows that the scaled and normalised forms give the same ratio.

Consistent modification of target specificity (printed 44, PDF 45). Redistributing synapses between excitatory and inhibitory targets while keeping the total K fixed is a non-linear problem, because connection probability is non-linear in synapse number. Equation (12) gives the exact condition for the fraction Delta of synapses that contact excitatory targets, for a desired target specificity T, given N_pre, N_post=e, N_post=i and K. The authors solve this numerically in practice.

Selection of additional candidates for specific target type selection (printed 46, PDF 47). This section argues for four projections to be treated as inhibition-specific candidates beyond the L2/3e to L4 projection: L2/3e to L4 (Thomson et al., 2002), L5e to L2/3 (Dantzker & Callaway, 2000; Thomson & Bannister, 1998; Thomson et al., 2002; Lefort et al., 2009; with the anatomical estimate of Binzegger et al., 2004 and Stepanyants et al., 2008 pointing the other way), L2/3e to L6 (Zarrinpar & Callaway, 2006) and L6e to L4 (McGuire et al., 1984, with support from White & Keller, 1987; Elhanany & White, 1990; Mercer et al., 2005; West et al., 2006; Briggs, 2010). The authors say the McGuire et al. (1984) evidence is thin, and the L6e to L4 projection rests on an indirect electron-microscopy assessment. The reference parametrization sets target specificity T = -0.8 for L2/3e to L4 and T = -0.4 for the other three candidates.

Algorithmic compilation of integrated connectivity map (printed 47, PDF 48). Five steps are listed: (i) inputs are the anatomical and physiological probabilities, the mean-map definitions, r_m (here 1 mm^2) and the amendment candidates; (ii) the connection matrices are scaled to a common lateral profile through sigma, C0 and C_m; (iii) synapses of the anatomical map are redistributed by solving equation (12) for Delta; (iv) the target specificity of the physiological map is corrected with the factor ((1-T)/(1+T)) raised to +1 or -1; (v) the integrated map is the mean of the corrected anatomical and physiological maps.

Gray-matter long-range inputs (printed 47 to 49, PDF 48 to 50). External gray-matter connections are estimated as a fraction gamma_ext of all gray-matter connections, taken from the weighted and normalised number of bouton clusters outside a 1 mm^2 local volume in Binzegger et al. (2007). Clusters are counted by rank rho in {1, 2, 3}, with cluster weights omega_1 and omega_2 from the same paper's figures 4C and 4D and omega_3 = 1 - (omega_1 + omega_2). The resulting counts for each layer's excitatory population are given in Table 6 (printed 49). Rank 3 collapses all ranks above 2. Gray-matter inputs are shown to be highest in L2/3e and lowest in L6e. White-matter inputs dominate the total.

Cell-type specific input structure (printed 49 to 50, PDF 50 to 51). The authors define an input hierarchy on a graph with the eight populations as vertices (L2/3e, L2/3i, L4e, L4i, L5e, L5i, L6e, L6i). Edges are connections with probability above 0.04. First-order inputs to a vertex are its direct presynaptic partners. Second-order inputs are the strongest of the direct inputs to those partners. Second and higher-order inputs are excitatory or inhibitory according to the sign of the product of mean synaptic strengths along the path. Figure 15 shows these pathways for L2/3i, L4i, L5i and L6i.

Wiring algorithm (printed 50 to 51, PDF 51 to 52). The serial algorithm creates K synapses in O(K) time, drawing a presynaptic and a postsynaptic neuron for each. The distributed version (Figure 16B) divides postsynaptic neurons over M processes. The number of synapses on each process, K_M, is drawn from a multinomial distribution with a shared seed, so that each process creates only its local synapses in O(K/M) time. Each synapse is created by calling Connect(i, j, w_ij, d_ij), with weight and delay drawn from Gaussian distributions. Davis (1993) is cited for the multinomial sampling.

## Architecture and mechanisms

Populations: the model has eight populations, L2/3e, L2/3i, L4e, L4i, L5e, L5i, L6e and L6i. Each has a population size and an external input count. Thalamic inputs appear in Table 6 for L4e (93) and L6e (47) only. Other populations have no thalamic input on these pages.

Connection mechanism: for a pair of populations, K synapses form a connection with probability C(K) that is approximately K/(N_pre N_post) when K is small (PDF 43). This is the basis for the conversion of synapse counts into connection probabilities.

Lateral profile: a Gaussian lateral connectivity profile C(r) with peak C0 and width sigma, integrated over the two sampling radii (PDF 44, equations 10 and 11).
Peters' rule and target specificity: the anatomical map assigns synapses by Peters' rule, which gives excitatory targets a preference. The Figure 13 caption (PDF 46) gives the case of a preferential excitatory targeting with target specificity of at least T = +0.2. Target specificity is changed by moving synapses between excitatory and inhibitory targets while keeping K fixed (equation 12, Figure 13, PDF 46).

Inhibition-specific candidates: the four candidate projections are given target specificity values and corrected in the physiological map through the factor ((1-T)/(1+T))^(+/-1) (PDF 48, step iv).

Gray-matter external inputs: a fraction gamma_ext of gray-matter connections are external, estimated from bouton-cluster ranks and weights (PDF 48 to 50).

Input hierarchy: direct and indirect pathways, with the sign of each pathway given by the product of mean synaptic strengths (PDF 51, Figure 15).

Distributed connection routine: a multinomial draw of synapse numbers per process and a per-process postsynaptic subset, so only local synapses are created (PDF 51 to 52, Figure 16).

Noise and background: Poissonian background input can be replaced by constant currents equal to the mean input without losing asynchronous irregular firing (Figure 17, PDF 53). Layer-independent external inputs are tested in Figure 18 (PDF 53).

## Equations

Rows are the numbered equations (10), (11) and (12), and the displayed unnumbered equations on PDF 43 to 51 and 55. The text layer tags only three line-end labels, so the equation check is not a count-matching test here. The transcriptions come from the 200 dpi page images. Equations (5) and (6) are cited on PDF 44 and defined in the main text, not on these pages.

| Label as printed | What it defines | Equation transcribed from the image | Variables | PDF page |
| --- | --- | --- | --- | --- |
| unnumbered (Derivation of Eq. (1)) | connection probability as one minus non-connection | C_{Npre,Npost}(K) = 1 - q_{Npre,Npost}(K) | C connection probability, q non-connection probability, K synapses | 43 |
| unnumbered | non-connection for K independent synapses | q_{Npre,Npost}(K) = prod_{i=1}^{K} q(1) = [q(1)]^K | q, K | 43 |
| unnumbered | non-connection by a single synapse | q(1) = 1 - C(1) = 1 - 1/(Npre Npost) | Npre, Npost population sizes | 43 |
| unnumbered | connection probability for K synapses | C_{Npre,Npost}(K) = 1 - (1 - 1/(Npre Npost))^K | K | 43 |
| unnumbered (Taylor-series expansion of Eq. (1)) | binomial series used for the linear approximation | (1 + x)^K = 1 + Kx + K(K-1)/2 x^2 + ... | x, K | 43 |
| unnumbered | linear approximation chain, with x = -1/(Npre Npost) | C(K) = 1 - (1+x)^K = 1 - (1+Kx) = -Kx = K/(Npre Npost) | K, Npre, Npost | 43 |
| (10) | anatomical mean connection probability over radius r_a | C_a = 2 pi C0 sigma^2 / (pi r_a^2) [1 - exp(-r_a^2/(2 sigma^2))] | C_a, C0 peak, sigma width, r_a anatomical sampling radius | 44 |
| (11) | physiological mean connection probability over radius r_p | C_p = 2 pi C0 sigma^2 / (pi r_p^2) [1 - exp(-r_p^2/(2 sigma^2))] | C_p, r_p physiological sampling radius | 44 |
| unnumbered (Gaussian lateral connectivity model) | integral definition of the mean over radius r_{a/p} | C_{a/p} = 1/(pi r_{a/p}^2) int_0^{r_{a/p}} int_0^{2pi} C(r) r dr dphi | C(r) lateral profile, r radial distance, phi angle | 44 |
| unnumbered | ratio equating the two maps with identical C0 and sigma | pi r_a^2 C_a / (1 - exp(-r_a^2/(2 sigma^2))) = pi r_p^2 C_p / (1 - exp(-r_p^2/(2 sigma^2))) | sigma solved numerically | 44 |
| unnumbered | exp term for r_a much larger than sigma | exp(-r_p^2/(2 sigma^2)) = 1 - pi r_p^2 C_p / (pi r_a^2 C_a) | r_a much greater than sigma | 44 |
| unnumbered | sigma from the physiological and anatomical means | sigma = r_p [-2 ln(1 - pi r_p^2 C_p / (pi r_a^2 C_a))]^(-1/2) | sigma, r_p, C_p, C_a | 44 |
| unnumbered | C0 from equation (10) | C0 = pi r_a^2 C_a / (2 pi sigma^2) [1 - exp(-r_a^2/(2 sigma^2))]^(-1) | C0, sigma | 44 |
| unnumbered (Scaling factor) | scaling ratio zeta for C'_{a/p} greater than 0 | zeta = max(C'_a, C'_p) / min(C'_a, C'_p) | C' scaled probabilities | 45 |
| unnumbered | normalised form of zeta | zeta = max(C_a C_m / C_bar_a, C_p C_m / C_bar_p) / min(C_a C_m / C_bar_a, C_p C_m / C_bar_p) = max(C_a/C_bar_a, C_p/C_bar_p) / min(C_a/C_bar_a, C_p/C_bar_p) | C_m model mean, C_bar global mean | 45 |
| (12) | exact target-specificity redistribution for Delta | 2T = (1 - 1/(N^post=i Npre))^((1-Delta)K) (1+T) - (1 - 1/(N^post=e Npre))^(Delta K) (1-T) | T target specificity, Delta fraction of synapses to excitatory targets, K synapses | 45 |
| (i)(a) | anatomical connection probability | C_a = 1 - (1 - 1/(Npre Npost))^K | C_a, K | 48 |
| (i)(b) | physiological connection probability from the data | C_p = sum_i R_i Q_i / (sum_j Q_j) | R_i, Q_i data counts | 48 |
| (ii)(a) | sigma from the compiled means | sigma = r_p [-2 ln(1 - C~_p / C~_a)]^(-1/2) | C~ values from the anatomical and physiological maps | 48 |
| (ii)(b) | C0 | C0 = C~_a / (2 pi sigma^2) | C0, sigma | 48 |
| (ii)(c) | mean of the model map over radius r_m | C_bar_m = 2 / r_m^2 C0 sigma^2 [1 - exp(-r_m^2/(2 sigma^2))] | r_m = 1 mm^2 model area | 48 |
| (ii)(d) | rescaling of each map | C_{a/p} <- C_{a/p} C_bar_m / C_bar_{a/p} | rescaled connection probability | 48 |
| (iii)(a) | Delta to solve by eq. (12) | solve eq. (12) for Delta | Delta | 48 |
| (iii)(b) | anatomical excitatory-target connection probability after redistribution | C_a^{post=e} <- 1 - (1 - 1/(Npre Npost))^(Delta K) (inhibitory analogously) | Delta K excitatory-target synapses | 48 |
| (iv)(a) | target-specificity correction of the physiological map | C_p^{post=i(e)} <- ((1-T)/(1+T))^(+(-)1) C_p^{post=e(i)} | T target specificity | 48 |
| (v) | integrated map | C_m = (1/2)(C_a + C_p) | C_m integrated probability | 48 |
| unnumbered (Gray-matter long-range inputs) | relative number of external gray-matter connections | gamma_ext = K^gm_ext / K^gm_total, with K^gm_total = K_local + K^gm_ext | K^gm_ext external, K_local local | 48 |
| unnumbered (Gray-matter, continued) | gamma_ext from bouton-cluster ranks | gamma_ext = sum_{rho=1}^{3} xi_rho omega_rho / Xi_total | xi_rho clusters of rank rho, omega_rho weights, Xi_total total clusters | 50 |
| unnumbered | external gray-matter inputs | K^gm_ext = K_local gamma_ext / (1 - gamma_ext) | K_local | 50 |
| unnumbered | expanded form of the gray-matter inputs | K^gm_ext = K_local sum_{rho=1}^{3} xi_rho omega_rho / (Xi_total - sum_{rho=1}^{3} xi_rho omega_rho) | as above | 50 |
| unnumbered (Cell-type specific input structure) | direct inputs to vertex w in the population graph | L_1(w) = {v | (v,w) in E} | E edges with C above 0.04 | 51 |
| unnumbered | second-order inputs to vertex w | L_2(w) = {v | exists v in V minus L_1(w), exists w' in L_1(w) with (v,w') in E, for all w'' in L_1(w) minus {w'}: C((v,w')) C((w',w)) > C((v,w'')) C((w'',w))} | V populations, E edges | 51 |
| unnumbered (Fig. 20 caption) | membrane potential synchrony as a function of recorded neuron count N | chi(N) = chi(infinity) + a/sqrt(N) + O(N) | chi synchrony, a > 0 constant | 55 |

The wiring routine on PDF 51 to 52 has inline expressions only (K = sum_m K_M[m] and O(K/M)), no displayed numbered equations.

## Parameters

Sampling radii: r_p = 100 micrometres for the raw physiological data (Thomson & Morris, 2002), PDF 44. Used in equations (10), (11) and the sigma solution. Changing it from 50 to 150 micrometres changes sigma and C0 by under 8 percent.

Statistical error: delta C_p = 0.01 for untested connections (sum of Q_j equal to zero), PDF 44. Used for the physiological error estimate.

Scaling restriction: zeta restricted to values above 1, PDF 45.

Target specificity amendments in the reference parametrization: T = -0.8 for L2/3e to L4; T = -0.4 for L5e to L2/3, L2/3e to L6 and L6e to L4, PDF 48. Used in step (iv) of the compilation.

Model area: r_m = 1 mm^2, PDF 48. Used in step (ii)(c) for C_bar_m.

Horizontal displacement for non-local bouton clusters: greater than 0.56 mm, PDF 48. Used to count external clusters.

Cluster rank: rho in {1, 2, 3}, with omega_3 = 1 - (omega_1 + omega_2), PDF 48.

Input-hierarchy edge threshold: connection probability C greater than 0.04, PDF 50.

Figure 13 example: N_pre = 10, N_post=e = 16, N_post=i = 4, K = 20. Target specificities T = +0.2, 0.0, -0.2, -0.5 in panels A to D, PDF 46. Excitatory and inhibitory synapse counts per panel: A K_e = 17, K_i = 3; B K_e = 16, K_i = 4; C K_e = 14, K_i = 6; D K_e = 11, K_i = 9.

Figure 16 wiring example: N_pre = N_post = 21, C = 0.357, K = 16, M = 5 processes, N_5^post[0] = 5 and 4 on the other processes, K_M = [3, 2, 4, 4, 3], PDF 52.

Figure 18 homogeneous external input: k_ext^hom = 2000 for excitatory and 1850 for inhibitory populations, PDF 53.

Figure 19 sweep: relative increase of the L4e to L2/3e synaptic strength from 1.0 to 2.0; the reference value is 2, PDF 54.

Table 6, PDF 50. Layer-specific external input properties, columns L2/3e, L4e, L5e, L6e:

| Quantity | L2/3e | L4e | L5e | L6e |
| --- | --- | --- | --- | --- |
| number of external clusters xi_1 | 1 | 2 | 1 | 0 |
| number of external clusters xi_2 | 2 | 1 | 0 | 1 |
| number of external clusters xi_3 | 9 | 1 | 1 | 2 |
| number of clusters Xi_total | 24 | 18 | 6 | 14 |
| cluster weight omega_1 | 0.65 | 0.75 | 0.55 | 0.75 |
| cluster weight omega_2 | 0.18 | 0.2 | 0.25 | 0.2 |
| cluster weight omega_3 | 0.17 | 0.05 | 0.2 | 0.05 |
| number of local connections k_local | 4512 | 3277 | 2721 | 2702 |
| number of gray-matter inputs k_ext^gm | 534 | 353 | 389 | 79 |
| number of thalamic inputs | 0 | 93 | 0 | 47 |
| number of white-matter inputs | 1072 | 1665 | 1609 | 2790 |
| total number of external inputs k_ext^total | 1606 | 2111 | 1997 | 2915 |

Summing the components gives 1606 (L2/3e), 2111 (L4e), 1998 (L5e) and 2916 (L6e). The printed totals are 1606, 2111, 1997 and 2915, so L5e and L6e differ from the component sums by one. Table 6 says the total is rounded for simulations.

Table 7, PDF 55 to 57. Numerical connectivity values. Columns: connection; C_p raw; C_p mod (physiological connection probability); K_a raw; K_a mod (anatomical synapses in billions); C~_a raw; C~_a mod (anatomical connection probability). A dash means not measured. Values in brackets are the estimates used by Haeusler & Maass (2007) for undetermined raw data.

| connection | C_p raw | C_p mod | K_a raw | K_a mod | C~_a raw | C~_a mod |
| --- | --- | --- | --- | --- | --- | --- |
| L2/3e to L2/3e | 0.223 | 0.122 | 73.6 | 73.6 | 0.172 | 0.172 |
| L2/3e to L2/3i | 0.212 | 0.416 | 10.3 | 10.3 | 0.086 | 0.086 |
| L2/3i to L2/3e | 0.182 | 0.413 | 16.7 | 20.3 | 0.139 | 0.169 |
| L2/3i to L2/3i | 0.4 | 0.4 | 2.9 | 3.4 | 0.086 | 0.101 |
| L4e to L4e | 0.174 | 0.122 | 23.5 | 23.5 | 0.05 | 0.05 |
| L4e to L4i | 0.19 | 0.282 | 3.5 | 3.5 | 0.029 | 0.029 |
| L4i to L4e | 0.095 | 0.304 | 10.8 | 18.0 | 0.09 | 0.15 |
| L4i to L4i | 0.5 | 0.5 | 1.9 | 2.9 | 0.065 | 0.098 |
| L5e to L5e | 0.092 | 0.122 | 3.1 | 3.1 | 0.13 | 0.13 |
| L5e to L5i | 0.096 | 0.109 | 0.42 | 0.42 | 0.081 | 0.081 |
| L5i to L5e | 0.123 | 0.194 | 0.42 | 4.0 | 0.082 | 0.781 |
| L5i to L5i | 0.6 | 0.6 | 0.07 | 0.47 | 0.062 | 0.414 |
| L6e to L6e | - | - | 15.7 | 15.7 | 0.075 | 0.075 |
| L6e to L6i | - | - | 1.4 | 1.4 | 0.032 | 0.032 |
| L6i to L6e | - | - | - | 11.4 | - | 0.269 |
| L6i to L6i | - | - | - | 1.5 | - | 0.173 |
| L2/3e to L4e | 0.0 | 0.0 | 9.2 | 9.2 | 0.02 | 0.02 |
| L2/3e to L4i | 0.163 | 0.163 | 0.95 | 0.95 | 0.008 | 0.008 |
| L2/3i to L4e | 0.0 | 0.0 | 1.8 | 1.8 | 0.014 | 0.014 |
| L2/3i to L4i | 0.0 | 0.0 | 0.22 | 0.22 | 0.007 | 0.007 |
| L2/3e to L5e | 0.58 | 0.180 | 12.3 | 12.3 | 0.123 | 0.123 |
| L2/3e to L5i | 0.0 | 0.0 | 1.5 | 1.5 | 0.067 | 0.067 |
| L2/3i to L5e | >0.0 (0.2) | >0.0 (0.2) | 0.84 | 0.84 | 0.03 | 0.03 |
| L2/3i to L5i | >0.0 (0.0) | >0.0 (0.0) | 0.08 | 0.08 | 0.013 | 0.013 |
| L2/3e to L6e | - | - | 9.2 | 9.2 | 0.031 | 0.031 |
| L2/3e to L6i | - | - | 0.26 | 0.26 | 0.004 | 0.004 |
| L2/3i to L6e | - | - | 0.66 | 0.66 | 0.008 | 0.008 |
| L2/3i to L6i | - | - | 0.02 | 0.02 | 0.001 | 0.001 |
| L4e to L2/3e | 0.147 | 0.112 | 18.4 | 18.4 | 0.041 | 0.041 |
| L4e to L2/3i | 0.098 | 0.098 | 2.6 | 2.6 | 0.02 | 0.02 |
| L4i to L2/3e | 0.327 | 0.327 | 0.96 | 0.96 | 0.008 | 0.008 |
| L4i to L2/3i | >0.0 (0.2) | >0.0 (0.2) | 0.17 | 0.17 | 0.005 | 0.005 |
| L4e to L5e | 0.0 | 0.14 | 3.7 | 3.7 | 0.035 | 0.035 |
| L4e to L5i | 0.0 | 0.0 | 0.42 | 0.42 | 0.018 | 0.018 |
| L4i to L5e | 0.0 | 0.0 | 0.36 | 0.36 | 0.014 | 0.014 |
| L4i to L5i | 0.0 | 0.0 | 0.03 | 0.03 | 0.005 | 0.005 |
| L4e to L6e | - | - | 7.8 | 7.8 | 0.025 | 0.025 |
| L4e to L6i | - | - | 0.26 | 0.26 | 0.004 | 0.004 |
| L4i to L6e | - | - | 1.6 | 1.6 | 0.02 | 0.02 |
| L4i to L6i | - | - | 0.01 | 0.01 | 0.001 | 0.001 |
| L5e to L2/3e | 0.034 | 0.014 | 8.9 | 8.9 | 0.089 | 0.089 |
| L5e to L2/3i | 0.0 | 0.0 | 1.3 | 1.3 | 0.045 | 0.045 |
| L5i to L2/3e | 0.0 | 0.0 | 0.0 | 0.0 | 0.0 | 0.0 |
| L5i to L2/3i | 0.0 | 0.0 | 0.0 | 0.0 | 0.0 | 0.0 |
| L5e to L4e | 0.0 | 0.0 | 1.7 | 1.7 | 0.016 | 0.016 |
| L5e to L4i | 0.0 | 0.0 | 0.21 | 0.21 | 0.008 | 0.008 |
| L5i to L4e | 0.0 | 0.0 | 0.18 | 0.18 | 0.001 | 0.001 |
| L5i to L4i | 0.0 | 0.0 | 0.0 | 0.0 | 0.0 | 0.0 |
| L5e to L6e | - | - | 4.8 | 4.8 | 0.068 | 0.068 |
| L5e to L6i | - | - | 0.47 | 0.47 | 0.033 | 0.033 |
| L5i to L6e | - | - | 0.36 | 0.36 | 0.024 | 0.024 |
| L5i to L6i | - | - | 0.03 | 0.03 | 0.01 | 0.01 |
| L6e to L2/3e | - | - | 2.7 | 2.7 | 0.009 | 0.009 |
| L6e to L2/3i | - | - | 0.42 | 0.42 | 0.005 | 0.005 |
| L6i to L2/3e | - | - | - | 0.0 | - | 0.0 |
| L6i to L2/3i | - | - | - | 0.0 | - | 0.0 |
| L6e to L4e | - | - | 37.2 | 37.2 | 0.12 | 0.12 |
| L6e to L4i | - | - | 5.7 | 5.7 | 0.072 | 0.072 |
| L6i to L4e | - | - | - | 0.0 | - | 0.0 |
| L6i to L4i | - | - | - | 0.0 | - | 0.0 |
| L6e to L5e | - | - | 1.7 | 1.7 | 0.024 | 0.024 |
| L6e to L5i | - | - | 0.16 | 0.16 | 0.01 | 0.01 |
| L6i to L5e | - | - | - | 0.0 | - | 0.0 |
| L6i to L5i | - | - | - | 0.0 | - | 0.0 |
| mean values | 0.145 | 0.139 | - | - | 0.046 | 0.079 |

Table 6 and Table 7 are transcribed from the page images and checked against the text layer. The image of Table 7 has the connection arrows as arrows, here written as "to".

## Figures and tables

Figure 13, PDF 46 (printed 45). Schematic of synapse redistribution at N_pre = 10, N_post=e = 16, N_post=i = 4, K = 20 for four target specificity values. Schematic, not data.

Figure 14, PDF 49 (printed 48). Relative convergence and divergence of the four connection types across L2/3, L4, L5 and L6. Derived from the integrated connectivity map and neuronal densities. Computed from the model connectivity, not a simulation.

Figure 15, PDF 51 (printed 50). Input hierarchy for L2/3i, L4i, L5i and L6i, with first-order (thick) and second-order (thin) excitation and inhibition. Schematic from the defined graph.

Figure 16, PDF 52 (printed 51). Serial and distributed wiring algorithm for N = 21 populations, C = 0.357, K = 16, M = 5. Schematic, not data.

Figure 17, PDF 53 (printed 52, upper panel). Raster plot and firing rates with constant input currents replacing Poisson background. Simulation.

Figure 18, PDF 53 (printed 52, lower panel). Raster plot and firing rates with homogeneous external input. Simulation.

Figure 19, PDF 54 (printed 53). Stationary firing rates of L2/3e, L4e, L5e and L6e against the relative L4e to L2/3e synaptic strength from 1.0 to 2.0. Simulation.

Figure 20, PDF 55 (printed 54). Membrane potential synchrony of excitatory (A) and inhibitory (B) populations against the number of recorded neurons, from 10 to 4000. Simulation analysis.

Table 6, PDF 50 (printed 49). Layer-specific external input properties for L2/3e, L4e, L5e and L6e. Model parameters from the bouton-cluster estimate.

Table 7, PDF 55 to 57 (printed 54 to 56). Numerical connectivity values, raw and modified, with anatomical synapse counts and connection probabilities. Data and derived values.

## Simulations

Figure 17 (PDF 53). Protocol: the Poissonian background noise of the reference parametrization is replaced by constant input currents to each population. Each current equals the mean input current evoked by the Poissonian background in the reference parametrization (Table 4 in the printed caption). Result: the raster shows slightly more synchrony than the Poisson simulation of Figure 7A. Firing rates are reported as the same as in Figure 7B. Read off the bar graph, the rates are roughly 0.5 Hz for L2/3e, 2.5 Hz for L2/3i, 3.7 Hz for L4e, 5.3 Hz for L4i, 7.4 Hz for L5e, 6.1 Hz for L5i, 1.5 Hz for L6e and 6.5 Hz for L6i. These are approximate bar readings, not tabulated values.

Figure 18 (PDF 53). Protocol: external inputs k_ext are replaced by a layer-independent homogeneous value, k_ext^hom = 2000 for excitatory and 1850 for inhibitory populations. Result: the order of firing rates is basically the same as with data-based inputs. L2/3e and L6e are lowest, L4e intermediate, L5e highest, and inhibitory rates exceed excitatory ones. L6e is essentially silent, which the authors attribute to the smaller excitatory input to that population, since the data-based estimate gives it 50 percent more input. Bar readings are approximate: about 1 Hz for L2/3e, about 3.9 Hz for L4e, about 4.9 Hz for L5e, and about 0 Hz for L6e.

Figure 19 (PDF 54). Protocol: relative increase of the L4e to L2/3e synaptic strength from 1.0 to 2.0 at other parameters fixed to the reference. Result: L2/3e fires a significant number of spikes only for an increase above 1.6. The other layers change only slightly. The reference increase of 2 matches the convergence ratio reported by Feldmeyer et al. (2006). Read off the plot, L2/3e rises from near 0 Hz to about 0.8 Hz at 2.0, L4e is near 5 Hz, L5e near 8 Hz, and L6e near 1.5 Hz.

Figure 20 (PDF 55). Protocol: membrane potential synchrony chi computed according to Golomb (2007) for populations in L2/3, L4, L5 and L6, as a function of the number of recorded traces. Result: chi falls steeply below about 100 neurons and levels off, with chi(infinity) about 0.1 for the layered model. The authors say the asynchronous activity is weakly synchronised, not perfectly asynchronous, as in mono-layer models (Brunel, 2000b). Excitatory synchrony is ordered L2/3e, L6e, L4e, L5e from largest to smallest. Inhibitory synchrony is highest in L5i and nearly equal in the other layers.

## Claims, predictions, limits

The authors claim that the integrated connectivity map consistently combines anatomical and physiological data once the sampling radii and target specificity are accounted for. They state that the recurrence and loop strengths of the two maps are statistically indistinguishable, with the minimal statistical errors given on PDF 44.

They claim that external noise is not needed for asynchronous irregular firing (Figure 17). They also report that the layer ordering of firing rates is basically the same when the layer-specific external inputs are replaced by a homogeneous value (Figure 18), so the ordering is set largely by the connectivity; the near-silence of L6e is attributed to its smaller excitatory input.

They claim that L2/3e fires significantly only when the L4e to L2/3e strength is increased above 1.6, and that their reference value of 2 is consistent with Feldmeyer et al. (2006) (Figure 19).

They state that the statistical errors are minimal estimates and do not account for systematic sampling bias, for errors in synapse number, or for errors due to limited reconstructions (PDF 44).

Limits stated by the authors on these pages: the L6e to L4 projection rests on few samples from an electron-microscopy study, with indirect identification of the postsynaptic cell (PDF 47). The L2/3e to L4 projection rests on one electrophysiological study (Thomson et al., 2002), and no paired-recording study reports the L5e to L2/3i connection (PDF 46 to 47). A refinement with separate L5A and L5B populations may resolve connectivity on a finer scale (PDF 47).

## Relations

The supplement builds on Beaulieu & Colonnier (1983, 1985) for neuron counts and synapse density. Peters & Payne (1993) is not cited in the supplement; the paper cites it on PDF p. 10 for the thalamic population. It uses Binzegger et al. (2004) for the single reconstructed L5e axon and Binzegger et al. (2007) for bouton-cluster counts, weights and rank. Stepanyants et al. (2008, 2009) give the anatomical L5 to L2/3 estimate and the 60 percent intactness figure. Thomson & Morris (2002) gives the 100 micrometre sampling radius. Thomson et al. (2002), Thomson & Bannister (1998) and Lefort et al. (2009) give the asymmetry in L2/3e to L5e and L5e to L2/3e connections. Dantzker & Callaway (2000) gives the photostimulation evidence for L5e to L2/3i. Zarrinpar & Callaway (2006) gives the L2/3 to L6 interneuron preference. McGuire et al. (1984) gives the L6 to L4 shaft preference, with White & Keller (1987) and Elhanany & White (1990) as support. Mercer et al. (2005) and West et al. (2006) give paired-recording confirmation. Feldmeyer et al. (2006) gives the L2/3 and L4 convergence used in Figure 19. Golomb (2007) gives the membrane synchrony measure in Figure 20. Brunel (2000b) is the mono-layer reference for weak synchrony. Haeusler & Maass (2007) supplies the bracketed values in Table 7. Davis (1993) gives the multinomial sampling. Nordlie et al. (2009) is the model-description standard. Briggs (2010) is cited for the statement that primarily cortico-thalamic cells project to L4 (PDF 48). Sussillo et al. (2007) appears only in the reference list in the full text and is not cited in the body.

## Forward and backward references

Equation (1), the connection probability C(K) as a function of synapse number, is referred to on PDF 45. The main text cites it as eq. (1), with the exact expression deferred to this Supplement; the derivation on PDF 43 is that expression.

Equations (5) and (6) are the r_a to infinity limits of the sigma and C0 solutions, per the printed text on PDF 44. The main text cites them where it determines the peak connection probability and lateral spread (full_text, the sentence beginning "The model parameters, peak connection probability and lateral spread"). Their own printed forms are not on these pages.

Table 2 (model description after Nordlie et al., 2009), Table 3 (parameter specification, connection probabilities) and Table 4 (amendment candidates for target specificity) are in the main text (full_text). Table 5 (experimental firing rates compared with the model) is in the main text. The supplement step (i)(d) says "Table 2" for amendment candidates, but the full text places the amendment table at Table 4 (see Uncertain in the result, not this note).

Figures 2, 4, 7A and 7B are main-text figures referred to from this part. The integrated map Cm (step v) is the connectivity used in the simulations of the main text, which later parts depend on.

The gray-matter counts in Table 6 feed the external inputs in the main text's Table 3 and Table 4 descriptions.

What later parts depend on from here: the integrated Cm and its target specificity values, the sigma and C0 values from equations (10) to (12), the Table 6 external input counts, and the Table 7 connectivity values, which feed the main-text simulations and their firing-rate comparison.

## Page log

page_view: PDF p. 39 — bibliography, printed 38: Lundqvist through Ren references, no equations
page_view: PDF p. 40 — bibliography, printed 39: Sakata through Thomson 2010 references, no equations
page_view: PDF p. 41 — bibliography, printed 40: Thomson 1998 through Wang references, no equations
page_view: PDF p. 42 — bibliography, printed 41: West through Zarrinpar references, no equations
page_view: PDF p. 43 — printed 42: Supplemental Material, derivation of Eq. (1) and the binomial expansion, displayed equations C(K), q(K), C(K) approximation
page_view: PDF p. 44 — printed 43: equations (10) and (11), sigma and C0 solutions, sampling radius discussion
page_view: PDF p. 45 — printed 44: scaling factor zeta, equation (12) for target specificity redistribution
page_view: PDF p. 46 — printed 45: Figure 13 schematic of synapse redistribution
page_view: PDF p. 47 — printed 46: selection of additional candidates for specific target type selection, text only
page_view: PDF p. 48 — printed 47: algorithmic compilation steps (i) to (v), start of gray-matter inputs
page_view: PDF p. 49 — printed 48: Figure 14 relative connectivity bars
page_view: PDF p. 50 — printed 49: gray-matter equations, Table 6 external input properties
page_view: PDF p. 51 — printed 50: Figure 15 input hierarchy, definitions of L1 and L2, wiring algorithm start
page_view: PDF p. 52 — printed 51: Figure 16 wiring algorithm schematic, distributed routine text
page_view: PDF p. 53 — printed 52: Figures 17 and 18, simulation rasters and firing-rate bars
page_view: PDF p. 54 — printed 53: Figure 19, firing rates against L4e to L2/3e synaptic strength
page_view: PDF p. 55 — printed 54: Figure 20 membrane potential synchrony, Table 7 start
page_view: PDF p. 56 — printed 55: Table 7 continued
page_view: PDF p. 57 — printed 56: Table 7 end, mean values row

## Segment check

Counted: numbered equations (10), (11) and (12); displayed unnumbered equations on PDF 43 to 45 (the derivation chain, the sigma and C0 solutions, the scaling factor, and the two-line ratio) and PDF 55 (the chi(N) formula in the Figure 20 caption); the displayed compilation and gray-matter equations on PDF 48 and 50; the L1 and L2 definitions on PDF 51. Figures 13 to 20 and Tables 6 and 7. Every one has a row. Nothing was missing.

Checked against page images (PDF 43, 44, 45, 46, 53, 54, 55): equations 10, 11, 12, the sigma and C0 solutions, the scaling-factor pair, the chi(N) formula, the derivation chain; Figure 13 synapse counts (17/3, 16/4, 14/6, 11/9); Figure 17 and 18 bar readings; Figure 19 curve readings; the 2000 and 1850 homogeneous inputs. Table 6 and the compilation steps on PDF 48 to 51 were checked against the text layer only.

Corrected:
- Peters' rule sentence: "target specificity above 0.2 for many projections, PDF 45 text" changed to the Figure 13 caption case of T = +0.2 (PDF 46). The page does not give a count of projections.
- Deleted "The profile is laterally uniform in the simulations." No segment page says it.
- Table 6 sums: "The rows sum to 1606, 2111, 1998 and 2916" changed to the component sums stated per column, with the printed totals 1606, 2111, 1997 and 2915.
