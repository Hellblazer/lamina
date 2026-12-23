# Segment 1 of 2 — Grossberg (1988), Nonlinear Neural Networks: Principles, Mechanisms, and Architectures (tumbler 1.12.367)

Read from the PDF page images at 130 dpi (`pageimg/1.12.367/`, PDF pages 1 to 23) and the segment text layer. Equation transcriptions come from the 130-dpi images, not the 200-dpi renders the brief asks for on equation pages; where a sign or subscript was hard to read at that resolution the entry says so. Printed page = PDF page + 16 (PDF p. 1 is printed p. 17).

## Scope

PDF pages 1 to 23, printed pages 17 to 39 (the article starts on printed p. 17; the reference list begins on printed p. 56, so no bibliography page is in this segment). Section 17 starts on printed p. 39 and its subsections A to Q (printed pp. 40 to 45) belong to segment 2.

Headings as printed, with printed pages:

- Title and abstract, p. 17. Table of contents, p. 18.
- 1 Introduction, p. 18
- 2 Interdisciplinary Studies During the Nineteenth Century: Helmholtz, Maxwell, and Mach, p. 19
- 3 The Schism between Physics and Psychology, p. 19
- 4 The Nonlinear, Nonlocal, and Nonstationary Phenomena of Mind and Brain, p. 19. A Color Theory, p. 19. B Top-Down Learning, Expectation, and Matching, p. 20
- 5 The Nature of an Enduring Synthesis, p. 20
- 6 Sources of Neural Network Research: Binary, Linear, Continuous-Nonlinear, p. 21. A Binary, p. 21. B Linear, p. 22. C Continuous-Nonlinear, p. 22
- 7 Nonlinear Feedback between Fast Distributed STM Processing and Slow Associative LTM Processing, p. 24
- 8 Principles, Mechanisms, and Architectures, p. 24
- 9 Content-Addressable Memory Storage: A General STM Model and Liapunov Method, p. 24. A Additive STM Equation, p. 25. B Brain-State-in-a-Box Model: S Sigma Exchange, p. 25. C The McCulloch-Pitts Model, p. 26. D The Boltzmann Machine, p. 26. E The Hartline-Ratliff-Miller Model, p. 27. F Shunting Cooperative-Competitive Feedback Network, p. 27. G Masking Field Model, p. 27. H Bidirectional Associative Memories, p. 29. I Volterra-Lotka, Gilpin-Ayala, and Eigen-Schuster Models, p. 29
- 10 Other Liapunov Methods, p. 30
- 11 Testing the Global Consistency of Decisions in Competitive Systems, p. 30
- 12 Stable Production Strategies for a Competitive Market, p. 32
- 13 Sensitive Variable-Load Parallel Processing by Shunting Cooperative-Competitive Networks: Automatic Gain Control and Total Activity Normalization, p. 33
- 14 Physiological Interpretation of Shunting Mechanisms as a Membrane Equation, p. 35
- 15 Sigmoid Feedback, Contrast Enhancement, and Short Term Memory Storage by Shunting Feedback Networks, p. 35. A Linear Signal, p. 36. B Slower-than-Linear Signal, p. 37. C Faster-than-Linear Signal, p. 37. D Sigmoid Signal, p. 37
- 16 Competitive Learning Models, p. 38
- 17 Stable Self-Organization of Pattern Recognition Codes, p. 39 (heading and introduction only in this segment)

The paper is a review with a theoretical synthesis. It surveys the author's own results and related continuous and binary network models and reports no new simulation. Sections 2 to 5 give a historical argument: the nineteenth-century physics and psychology of Helmholtz, Maxwell and Mach split apart, leaving theories of mind and brain without mathematics suited to their nonlinear, nonlocal and nonstationary data. Section 6 sorts neural network research into binary (McCulloch-Pitts 1943, Caianiello 1961, Rosenblatt 1962), linear (Widrow, Anderson, Kohonen) and continuous-nonlinear streams. Sections 7 to 12 state a general short-term memory (STM) equation, the Cohen-Grossberg model (eq. 13) with its Liapunov function (eq. 14), show that several published models are special cases, and give a Liapunov functional method for competitive systems. Sections 13 to 15 summarize shunting networks. Section 16 covers competitive learning. Section 17 begins the comparison of ART 1 with other learning models.

## Content by section

Section 1 (p. 18) sets the scope: a summary of unifying principles, mechanisms and mathematical methods for neural networks, with a historical preface.

Section 2 (p. 19) argues that Helmholtz, Maxwell and Mach each made contributions to both physics and psychobiology. It cites Boring 1950, Campbell and Garnett 1882, Glazebrook 1905, Koenigsberger 1906, Ratliff 1965. Mach's influence on Einstein and the Mach bands are mentioned. Einstein's 1933 letter to Queen Elizabeth of Belgium (cited as Nathan and Norden 1960, p. 567) is quoted.

Section 3 (p. 19) describes the schism: physicists came to believe no theory of behavior and brain existed; psychologists and neurobiologists stopped learning the mathematics. The section states that the most promising theories were the hardest to evaluate.

Section 4 (p. 19 to 20). A (p. 19): Helmholtz's color theory. The average color of a scene looks white (Beck 1972, Helmholtz 1962), so color needs long-range, nonlocal and nonlinear interactions that discount the illuminant. Cited modern work: Arend, Buehler and Lockhead 1971; Cornsweet 1970; Hurvich 1981; Land 1977; Mollon and Sharpe 1983; Cohen and Grossberg 1984; Grossberg 1987a, 1987b; Grossberg and Mingolla 1985a, 1985b; Grossberg and Todorovic (in press). B (p. 20): unconscious inference. Helmholtz's perzeption and vorstellung are recast as bottom-up input read out against learned top-down expectation, with cooperation and competition through matching giving a resonant percept (Figure 1). The section argues that learning expectations is a nonstationary process.

Section 5 (p. 20): the nineteenth-century mathematics (linear, local, stationary) could not support a sustained theory of mind and brain. Psychologists and neurobiologists built data bases in a century of controversy (quotes Hilgard and Bower 1975, p. 2). Theories were chosen by technology fashion (the metaphors listed: telegraph, hydraulics, digital computers, linear control, catastrophes, holograms, spin glasses).

Section 6 (p. 21 to 22). A Binary (p. 21): McCulloch and Pitts 1943 threshold logic (eq. 1); Caianiello 1961 binary STM with discrete delays and LTM that increase or decrease at constant rates (eq. 2); Rosenblatt 1962 perceptron-type STM (eq. 3); Mueller, Martin and Putzrath 1962 on analog circuits. Table 1 lists the sources by stream. B Linear (p. 22): linear systems and matrix theory; Widrow 1962 (Adeline); Anderson 1968 cross-correlation (eq. 4); Kohonen 1971, 1977, 1984 pseudoinverse and self-organizing maps. C Continuous-Nonlinear (p. 22 to 23): Hartline and Ratliff on Limulus, steady-state Hartline-Ratliff model (eq. 5) and its dynamical form (eq. 6), Ratliff, Hartline and Miller 1963; Hodgkin and Huxley 1952 for the membrane basis of shunting (not developed here); Grossberg 1964, 1967, 1968a, 1968b for adaptive behavior, with the additive STM equation (eq. 7), its LTM variants (eqs. 10, 11) and the shunting equation (eq. 9). Figure 2 (p. 23) shows STM traces x_i at populations v_i with signals gated by LTM traces z_ij.

Section 7 (p. 24): a two-process account. Fast cooperative-competitive STM feedback carries out matching of bottom-up data against top-down expectations; slower LTM learning tunes filters and encodes expectations (Figure 1). No new equation.

Section 8 (p. 24): general design principles were found by comparing data bases; specialized architectures are assembled from them. Brain regions are listed (cerebellum, hippocampus, retina, visual cortex, parietal, frontal, hypothalamus, septum, amygdala, reticular formation). No new equation.

Section 9 (p. 24 to 29). Defines the content-addressable memory (CAM) question as global analysis of equilibria under arbitrary initial data, input and parameters (p. 24). Introduces the general equation (eq. 13) with Liapunov function (eq. 14) and conditions (eqs. 15 to 17); Cohen and Grossberg 1983 is the source. Then:
- A (p. 25) additive model as special case (eqs. 19 to 24); the Liapunov function is Hopfield's (1984) and needs only nondecreasing f_i, not an inverse.
- B (p. 25 to 26) brain-state-in-a-box (BSB) of Anderson, Silverstein, Ritz and Jones 1977: discrete-time eq. 25, symmetric ramp signal (eq. 27), S-Sigma exchange (eqs. 28 to 33), Liapunov function (eq. 36, Golden 1986 derived it directly). The text calls the BSB model "categorical perception" in terms of contrast enhancement with corners of the box.
- C (p. 26) McCulloch-Pitts: eqs. 37 to 40, the continuous-time form of the discrete Liapunov function of Hopfield 1982.
- D (p. 26) Boltzmann machine (Ackley, Hinton and Sejnowski 1985): an additive model with logistic signal (eq. 41), regulated by simulated annealing (Geman 1983, 1984; Geman and Geman 1984; Kirkpatrick, Gelatt and Vecchi 1982, 1983).
- E (p. 27) Hartline-Ratliff-Miller model: exponential change of variables (eq. 42) gives eq. 43, which is additive after the change.
- F (p. 27) shunting cooperative-competitive network: eq. 44 with symmetric D_ij and monotone g_j (eqs. 45, 46), Y = X + C substitution (eq. 47) and the resulting general form (eqs. 48 to 51). The inclusion of thresholds in g_j is argued to handle subthreshold noise.
- G (p. 27 to 29) masking field (Grossberg 1978a; Cohen and Grossberg 1986, 1987). Eq. 52 is the STM equation of a masking field; the asymmetric inhibitory coefficient (eq. 53) is made symmetric (eqs. 55, 56) and the model is shown to be a special Cohen-Grossberg model (eqs. 57 to 61). Figure 3 shows the masking field with F_1 item field, F_2 masking field and LTM traces (Cohen and Grossberg 1987, p. 1868).
- H (p. 29) bidirectional associative memory (BAM): Kosko and Guest (in press), Kosko 1987. Top-down equation (eq. 63) is defined to make the augmented system (eqs. 62 and 63) additive with a symmetric (n+m) by (n+m) coefficient matrix.
- I (p. 29 to 30) Volterra-Lotka (eq. 64, from Lotka 1956), Gilpin-Ayala (eq. 65, Gilpin and Ayala 1973), Eigen-Schuster (eq. 66, Eigen and Schuster 1978). Table 2 (p. 29) orders the CAM models in decreasing generality: CG (1983) contains the additive (1967) and shunting (1973) classes; under additive are MP (1943), BSB (1977), BM (1985) and BAM (1987); under shunting is the masking field (1978, 1986). Text: "many scientists have not realized that models (31) and (33) are mathematically equivalent".

Section 10 (p. 30): other Liapunov functions: MacArthur 1970 (quadratic, local stability), Goh and Agnew 1977, Kilmer 1972, Takeuchi, Adachi and Tokumaru 1978. These are said to be too restrictive for CAM design.

Section 11 (p. 30 to 32): the competitive-system Liapunov functional. Competitive systems (eq. 67) with off-diagonal sign condition (eq. 68) are written as a_i(x_i) M_i(x) (eq. 69); M+ and M- (eqs. 70, 71); positive and negative ignition regions (eqs. 72, 73); R* (eq. 74); the positive ignition hypersurface S+ (eq. 75); the Liapunov functional L (eq. 76). Jump sets J_ij (eq. 78). Theorem 1 (eq. 80): if the integral of M+ is finite, the limit exists; Corollary 1 (jumps cease, limit exists); Corollary 2 (limit lies on S+). Eq. 81: the integral diverges, so infinitely many jumps and undamped oscillation (the text says so). The May-Leonard voting paradox (eq. 82, May and Leonard 1975) is analyzed: Grossberg 1978d shows a globally inconsistent decision scheme with jump cycle V1 to V2 to V3 to V1 and L = infinity for almost all trajectories. Eq. 83 gives the interaction matrix, which can be made arbitrarily close to symmetric while the trajectories still oscillate. The section then discusses adaptation-level systems (eq. 84, Cohen and Grossberg 1983), the additive and shunting special cases (eqs. 85, 86), and Hirsch 1982, 1985 cooperative systems (eqs. 88, 89). The Liapunov function B (eq. 87) completes the proof for eq. 84.

Section 12 (p. 32 to 33): a competitive market. Firms produce x_i at cost C_i(x_i) with multiplier A_i(x) and price P(x) (display on p. 32, unnumbered, and the competitive condition eq. 91). The adaptation-level convergence theorem gives a stable market price and firms that break even. The text states what the theorem does not say: it does not say which firm gets rich.

Section 13 (p. 33 to 35): the noise-saturation dilemma (p. 33). Shunting networks give automatic gain control and total activity normalization. Amit, Gutfreund and Sompolinsky 1987 found spurious memories in additive models. A feedforward on-center off-surround (Figure 4a) with the shunting equation (eq. 92) gives the steady state (eq. 93), the total activity normalization (eq. 96), a logarithmic form (eq. 97) and the shift property (eqs. 98, 99), supported by Werblin 1971 and Iverson and Pavel 1981. The text gives the Weber-Fechner rule I(A+I)^-1 and brightness constancy and contrast as two sides of one coin. Figure 4b shows a feedback on-center off-surround network.

Section 14 (p. 35): the shunting equation as a membrane equation (eq. 100), with excitatory, inhibitory and passive saturation points V+, V-, V^P and conductances g+, g-, g^P. The text gives the reduction of eq. 92 from eq. 100 (C = 1, V+ = B, V- = V^P = 0, g+ = I_i, g- = sum I_k, g^P = A). Symmetry breaking (V+ minus V^P is much larger than V^P minus V-) is said to give noise suppression with on-center off-surround anatomy.

Section 15 (p. 35 to 38). The feedback network (eq. 101) with inputs I_i and J_i and initial activity shut off at t = 0. Eq. 102 and 103 are the total-activity form. Table 3 (p. 36) gives four feedback signal classes and their g(w) and steady-state patterns (Figure table with graphs; the table is schematic, with the ends labelled AMPLIFIES NOISE, AMPLIFIES NOISE, QUENCHES NOISE, QUENCHES NOISE).
- A Linear (p. 36): f(w) = Cw gives constant g and a continuum of nondistorting CAM states; the total activity is B - AC^-1 if positive, so noise is amplified as much as signal (eqs. 104). The text says this challenges the BSB model.
- B Slower-than-linear (p. 37): compression; all initial differences are erased; noise amplified.
- C Faster-than-linear (p. 37): winner-take-all choice (Feldman and Ballard 1982; Platt and Hopfield 1986); total activity quantization; reduction to eq. 105 and root equation (eq. 106) with stability conditions (A > B g(0); m roots E1 to Em). The roots E1, E3, ... are unstable and E2, E4, ... are stable quantized normalized limits. A continuum of stable levels is possible if g(w) = A(B - w) on an interval.
- D Sigmoid (p. 37 to 38): quenching threshold (QT), a property proved in Grossberg 1973, pp. 355-359. With f(w) = C w g(w) (eq. 107), QT = x^(1)/(B - AC^-1) (eq. 108). Sigmoid signals give contrast enhancement with a tunable QT; an increase in QT quenches all but the largest activities, and a sudden decrease stores all recent inputs. Open problem: the QT of more general cooperative-competitive networks.

Section 16 (p. 38 to 39): competitive learning (normalized input through adaptive filter, winner-take-all, LTM update of the winning vector), a form of adaptive vector quantization (Gray 1984) with Bayesian properties (Duda and Hart 1973). Categorical perception models cited (Anderson et al. 1977; Elman, Diehl and Buchwald 1977; Hary and Massaro 1982; Miller and Liberman 1979; Pastore 1981; Sawusch and Nusbaum 1979; Sawusch, Nusbaum and Schwab 1980; Schwab, Sawusch and Nusbaum 1981; Studdert-Kennedy 1980). Development cited to Grossberg 1970b, 1972b, 1973; von der Malsburg 1973; Grossberg 1976a, 1976b; Amari and Takeuchi 1978; Bienenstock, Cooper and Munro 1982; Carpenter and Grossberg 1985, 1987a; Kohonen 1984 (self-organizing maps, stochastic extension of Grossberg 1976a). The section states that competitive learning becomes unstable in some input environments (Grossberg 1976a), which motivates ART (Grossberg 1976b). Open problems listed: how a network module self-organizes in vivo, and the mixed cooperative-competitive networks for visual segmentation (Grossberg 1987a, 1987b; Grossberg and Mingolla 1985a, 1985b, 1987).

Section 17 (p. 39, this segment only the introduction): distinguishes ART 1 (Carpenter and Grossberg 1987a) from other learning models along lettered axes A to Q (listed on the contents page, printed pp. 40 to 45, in segment 2). The predictions of ART (Grossberg 1976b, 1978a, 1978a/1980b, Halgren et al. 1980 on P300) are cited with experimental support (Kasamatsu and Pettigrew 1976; Pettigrew and Kasamatsu 1978; Singer 1982; Samuel, van Santen and Johnston 1982, 1983). Figure 5 (p. 39) is the ART 1 anatomy: F1 and F2 attentional subsystem with gain control, LTM traces, and an orienting subsystem reset wave.

## Architecture and mechanisms

- Shunting on-center off-surround cell network with membrane equation (eq. 100): excitatory and inhibitory saturation points, conductances, symmetric-breaking V+ >> V^P (p. 35).
- Additive STM with passive decay, positive feedback and negative feedback through LTM traces (eq. 7, p. 23).
- Shunting STM with two automatic gain control terms (eq. 9, p. 24); single-gain variant (eq. 12, p. 24).
- Passive-decay and gated-decay LTM equations (eqs. 10, 11, p. 23): Hebbian term f_i(x_i) h_j(x_j) balanced by memory decay.
- Caianiello discrete LTM and STM (eq. 2, p. 21); Rosenblatt perceptron STM (eq. 3, p. 21).
- Masking field: self-similar multi-scale on-center off-surround with asymmetric coefficients made symmetric by the change of variables (eqs. 52 to 61, pp. 28 to 29; Figure 3).
- Feedback sigmoid signal with quenching threshold (eq. 107, p. 38; Table 3).
- Competitive learning with winner-take-all and adaptive filter (p. 38).
- Hartline-Ratliff steady-state lateral inhibition (eq. 5, p. 22), dynamic form with exponential kernel (eq. 6, p. 22).
- Feedforward and feedback on-center off-surround anatomies (Figure 4a, b, p. 34).
- Top-down and bottom-up coupling of two additive fields to make a symmetric augmented system (eqs. 62, 63, p. 29).
- ART 1: F1 and F2 stages, top-down and bottom-up LTM, gain control, orienting subsystem reset (Figure 5, p. 39).

## Equations

Rows follow printed order. "p." gives the printed page; PDF page = printed - 16. Each row is transcribed from the 130-dpi image. Entries marked "unnumbered" are displayed equations the text cites by a number without a label in the image, or displays that carry no label. The duplicate label (34) on PDF p. 11 is printed twice in the source.

| Label as printed | What it defines | Equation as printed (transcribed) | Variables | PDF page |
|---|---|---|---|---|
| (1) | McCulloch-Pitts threshold logic, binary STM | x_i(t+1) = sgn[ sum_j A_ij x_j(t) - B_i ]; sgn(w) = +1 if w>0, 0 if w=0, -1 if w<0 | x_i STM trace; A_ij connection; B_i threshold | 5 |
| (2) | Caianiello binary STM with delays | x_i(t+tau) = 1[ sum_j sum_k A_ij^(k) x_j(t - k tau) - B_i ]; 1(w)=1 if w>0, 0 if w<=0 | A_ij^(k) delayed weights; tau delay | 5 |
| (3) | Rosenblatt STM | d/dt x_i = -A_i x_i + sum_j phi(B_j + x_j) C_ij; phi(w)=1 if w>=theta, 0 if w<theta (first term sign read as minus from text layer; hard to see at 130 dpi) | x_i; B_j; C_ij; theta | 5 |
| (4) | Anderson spatial cross-correlation | phi_12(x,y) = sum_i sum_j f_1(i,j) f_2(i+x, j+y) | f_1, f_2 images; x,y shift | 6 |
| (5) | Hartline-Ratliff steady state | r_i = e_i - sum_j k_ij [ r_j - r_ij ]^+; [w]^+ = max(w,0) | r_i net response; e_i excitation; k_ij; r_ij threshold | 6 |
| (6) | Dynamic Hartline-Ratliff | r_i(t) = e_i(t) - sum_j k_ij [ (1/tau) integral_0^t e^(-(t-s)/tau) r_j(s) ds - r_ij ]^+ | tau time constant | 6 |
| (7) | Additive STM equation with LTM gating | d/dt x_i = -A_i x_i + sum_j f_j(x_j) B_ji z_ji^(+) - sum_j g_j(x_j) C_ji z_ji^(-) + I_i | f_j, g_j signals; B_ji, C_ji path strengths; z^(+), z^(-) LTM; I_i input | 7 |
| (8) | Additive model, lumped | d/dt x_i = -A_i x_i + sum_j f_j(x_j) z_ji + I_i | z_ji lumped LTM | 7 |
| (9) | Shunting STM, two gain control terms | d/dt x_i = -A_i x_i + (B_i - x_i)[ sum_j f_j(x_j) C_ji z_ji^(+) + I_i ] - (x_i + D_i)[ sum_j g_j(x_j) E_ji z_ji^(-) + J_i ] | B_i, D_i bounds; I_i, J_i excitatory, inhibitory inputs | 7 |
| (10) | Passive-decay LTM | d/dt z_ij = -F_ij z_ij + G_ij f_i(x_i) h_j(x_j) | F_ij decay rate; G_ij; f_i, h_j signals | 7 |
| (11) | Gated-decay LTM | d/dt z_ij = h_j(x_j) [ -F_ij z_ij + G_ij f_i(x_i) ] | gating by h_j | 7 |
| (12) | Wilson-Cowan modified shunting | d/dt x_i = -A_i x_i + (B_i - x_i) f_i( sum_j x_j C_ji ) | one gain-control term | 8 |
| (13) | Cohen-Grossberg general STM | d/dt x_i = a_i(x_i) [ b_i(x_i) - sum_j c_ij d_j(x_j) ] | a_i amplification; b_i self-signal; c_ij; d_j other-signal | 9 |
| (14) | Cohen-Grossberg Liapunov function | V = - sum_i integral^{x_i} b_i(xi_i) d_i'(xi_i) dxi_i + (1/2) sum_{j,k} c_jk d_j(x_j) d_k(x_k) | V Liapunov | 9 |
| (15) | Symmetry condition | c_ij = c_ji | | 9 |
| (16) | Positivity | a_i(x_i) >= 0 | | 9 |
| (17) | Monotonicity | d_j'(x_j) >= 0 | | 9 |
| (18) | Derivative of V | d/dt V = - sum_i a_i d_i' [ b_i - sum_j c_ij d_j ]^2 | | 9 |
| (19) | Additive model in circuit form | C_i dx_i/dt = -(1/R_i) x_i + sum_j f_j(x_j) z_ji + I_i | C_i capacitance; R_i resistance | 9 |
| (20) | Additive: amplification constant | a_i(x_i) = 1/C_i | constant | 9 |
| (21) | Additive: linear self-signal | b_i(x_i) = -(1/R_i) x_i + I_i | linear | 9 |
| (22) | Additive coefficient | c_ij = -T_ij | T_ij weight | 9 |
| (23) | Other-signal = signal function | d_j(x_j) = f_j(x_j) | | 9 |
| (24) | Additive Liapunov function (Hopfield 1984) | V = sum_i (1/R_i) integral^{x_i} xi_i f_i'(xi_i) dxi_i - sum_i I_i f_i(x_i) - (1/2) sum_{j,k} T_jk f_j(x_j) f_k(x_k) | | 9 |
| (25) | BSB discrete time | x_i(t+1) = S( x_i(t) + alpha sum_j A_ij x_j(t) ) | alpha scale | 9 |
| (26) | BSB symmetry | A_ij = A_ji | | 9 |
| (27) | Symmetric ramp signal | S(w) = F if w>=F; w if -F<w<F; -F if w<=-F | F saturation limit | 10 |
| (28) | BSB as signal of sum | x_i(t+1) = S( sum_j B_ij x_j(t) ) | | 10 |
| (29) | Coefficient B from A | B_ij = delta_ij + alpha A_ij (delta_ij Kronecker) | | 10 |
| (30) | Symmetry of B | B_ij = B_ji | | 10 |
| (31) | BSB continuous time | d/dt x_i = -x_i + S( sum_j B_ij x_j ) | | 10 |
| (32) | Exchange variables | y_i = sum_j B_ij x_j | y_i exchanged variable | 10 |
| (33) | Exchange form | d/dt y_i = -y_i + sum_j B_ij S(y_j) | additive with zero input | 10 |
| (34) | Liapunov for (33) by substitution into (13) | d/dt y_i = a_i(y_i) [ b_i(y_i) - sum_j c_ij d_j(y_j) ] | a_i = 1, b_i = -y_i, c_ij = -B_ij, d_j = S(y_j) | 10 |
| (34), second display | Shunting cooperative-competitive form in y (Section 9F, after eq 47; same label printed again) | d/dt y_i = a_i(y_i) [ b_i(y_i) - sum_j C_ij d_j(y_j) ] | a_i, b_i, d_j given by eqs 48, 49, 51; C_ij = D_ij (eq 50) | 11 |
| (35) | Liapunov in y | V = sum_i integral^{y_i} xi_i S'(xi_i) dxi_i - (1/2) sum_{j,k} B_jk S(y_j) S(y_k) | | 10 |
| (36) | Liapunov in x (Golden 1986) | V = -(alpha/2) sum_{j,k} A_jk x_j x_k | | 10 |
| (37) | McCulloch-Pitts M function | M(w) = sgn(w - B_i) | | 10 |
| (38) | MP as M of a sum | x_i(t+1) = M( sum_j A_ij x_j(t) ) | | 10 |
| (39) | MP continuous time | d/dt y_i = -y_i + sum_j A_ij M(y_j) | zero inputs; M' = 0 except at 0 | 10 |
| (40) | MP Liapunov (continuous Hopfield 1982) | V = -(1/2) sum_{j,k} A_jk M(y_j) M(y_k) | | 10 |
| (41) | Boltzmann logistic signal | f(w) = 1/(1 + e^(-w)) | | 11 |
| (42) | Exponential change of variables (HRM) | x_i(t) = integral_0^t e^(-(t-s)/tau) r_j(s) ds | | 11 |
| (43) | HRM transformed to additive form | d/dt x_i = -(1/tau) x_i - sum_j [ (1/tau) x_j - r_ij ]^+ k_ij + e_i | | 11 |
| (44) | Shunting cooperative-competitive network | d/dt x_i = -A_i x_i + (B_i - x_i)[ I_i + f_i(x_i) ] - (x_i + C_i)[ J_i + sum_j D_ij g_j(x_j) ] | x_i in [-C_i, B_i] | 11 |
| (45) | Symmetry of D | D_ij = D_ji >= 0 | | 11 |
| (46) | Monotone negative signal | g_j'(x_j) >= 0 | | 11 |
| (47) | Shift to nonnegative variable | y_i = x_i + C_i | y_i in [0, B_i + C_i] | 11 |
| (48) | Amplification in y | a_i(y_i) = y_i (nonconstant) | | 11 |
| (49) | Self-signal in y | b_i(y_i) = (1/x_i) [ A_i C_i - (A_i + J_i) x_i + (B_i + C_i - x_i)( I_i + f_i(x_i - C_i) ) ] | nonlinear | 11 |
| (50) | Symmetric coefficient | C_ij = D_ij | | 11 |
| (51) | Other-signal in y | d_j(y_j) = g_j(y_j - C_j) | g_j noninvertible | 11 |
| (52) | Masking field STM (J is a set of item indices, K ranges over subsets) | d/dt x_i^(J) = -A x_i^(J) + (B - x_i^(J)) [ sum_{j in J} E_j p_ji^(J) + D |J| f(x_i^(J)) ] - (x_i^(J) + C) [ sum_{m,K} g(x_m^(K)) |K|(1 + |K ∩ J|) ] / [ sum_{m,K} |K|(1 + |K ∩ J|) ] | |J| size of set; E_j, p_ji input and STM | 12 |
| (53) | Asymmetric inhibitory coefficient | |K|(1 + |K ∩ J|) / sum_{m,K} |K|(1 + |K ∩ J|) | | 12 |
| (54) | Masking field in Cohen-Grossberg form | d/dt y_i^(J) = a_i^(J)(y_i^(J)) [ b_i^(J)(y_i^(J)) - sum_{m,K} c_JK d^(K)(y_m^(K)) ] | | 12 |
| (55) | Symmetric coefficient | c_JK = c_KJ = 1 + |K ∩ J| | | 12 |
| (56) | Variable change | y_i^(J) = F_|J|^(-1) ( x_i^(J) + C ) | F_|J| defined in (57) | 12 |
| (57) | Normalizer | F_|J| = sum_{m,K} |K| (1 + |K ∩ J|) | | 12 |
| (58) | Amplification in masking field | a_i^(J)(y) = F_|J| y | | 12 |
| (59) | Self-signal, masking field | b_i^(J)(y) = (1/y) [ AC - A F_|J| y + ( (B+C)/F_|J| - y ) ( I_i^(J) + D |J| F_|J| f(F_|J| y - C) ) ] | | 12 |
| (60) | Input term | I_i^(J) = F_|J| sum_{j in J} E_j p_ji^(J) | | 13 |
| (61) | Other-signal, masking field | d^(K)(y) = |K| g(F_|K| y - C) | | 13 |
| (62) | Bottom-up additive field F1 to F2 | d/dt y_j = -A_j y_j + sum_k f_k(x_k) z_kj + I_j | z_kj symmetric coupling | 13 |
| (63) | Top-down field F2 to F1 defined to close loop | d/dt x_i = -B_i x_i + sum_l g_l(y_l) z_li + J_i | augmented system is additive with (n+m)x(n+m) symmetric matrix | 13 |
| (64) | Volterra-Lotka | d/dt x_i = A_i x_i (1 - sum_j B_ij x_j) | | 13 |
| (65) | Gilpin-Ayala | d/dt x_i = A_i x_i [ 1 - (x_i/B_i)^(theta_i) - sum_j C_ij (x_j/B_j) ] | theta_i exponent on x_i/B_i (confirmed at 200 dpi) | 13 |
| (66) | Eigen-Schuster | d/dt x_i = x_i ( A_i x_i^(p-1) - q sum_j A_j x_j^p ) | p, q parameters | 13 |
| (67) | Competitive system | d/dt x_i = f_i(x_1, ..., x_n) | | 14 |
| (68) | Competitive sign condition | d f_i / d x_j <= 0, i != j | | 14 |
| (69) | Amplification factored out | d/dt x_i = a_i(x_i) M_i(x) | a_i >= 0 | 14 |
| (70) | Largest rate | M+(x) = max{ M_i(x) : i = 1..n } | | 14 |
| (71) | Smallest rate | M-(x) = min{ M_i(x) : i = 1..n } | | 14 |
| (72) | Positive ignition region | R+ = { x : M+(x) >= 0 } | | 14 |
| (73) | Negative ignition region | R- = { x : M-(x) <= 0 } | | 14 |
| (74) | Intersection | R* = R+ ∩ R- | | 14 |
| (75) | Positive ignition hypersurface | S+ = { x : M+(x) = 0 } | | 14 |
| (76) | Liapunov functional | L(x_t) = integral_0^t M+(x(v)) dv | | 14 |
| (77) | Liapunov property (displayed without label in image; referred to as (77) in text) | d/dt L(x_t) = M+(x(t)) >= 0 | | 14 |
| (78) | Jump set | J_ij = { x in R* : M+(x) = M_i(x) = M_j(x) } | | 15 |
| (79) | Limit of L | lim_{t->inf} L(x_t) = integral_0^inf M+(x(v)) dv (possibly infinite) | | 15 |
| (80) | Theorem 1 hypothesis | integral_0^inf M+(x(v)) dv < inf (text: then x(inf) exists) | | 15 |
| (81) | Infinite jumps | integral_0^inf M+(x(v)) dv = inf | jump cycle, undamped oscillation | 15 |
| (82) | May-Leonard voting paradox | d/dt x1 = x1(1 - x1 - alpha x2 - beta x3); d/dt x2 = x2(1 - beta x1 - x2 - alpha x3); d/dt x3 = x3(1 - alpha x1 - beta x2 - x3) (three equations, one label) | beta > 1 > alpha; alpha + beta > 2 | 15 |
| (83) | Interaction matrix | [[1, alpha, beta], [beta, 1, alpha], [alpha, beta, 1]] | | 15 |
| (84) | Adaptation-level system | d/dt x_i = a_i(x) [ b_i(x_i) - c(x) ] | c(x) adaptation level | 16 |
| (85) | Additive network of adaptation-level type | d/dt x_i = -A_i x_i + sum_k f_k(x_k) B_ki + I_i | | 16 |
| (86) | Shunting network of adaptation-level type | d/dt x_i = -A_i x_i + (B_i - x_i)[ I_i + sum_k f_k(x_k) C_ki ] - (x_i + D_i)[ J_i + sum_k g_k(x_k) E_ki ] | | 16 |
| (87) | Liapunov function for adaptation level (completes proof) | B[x(t)] = max{ b_i(x(t)) : i = 1..n } | | 16 |
| (88) | Cooperative system (Hirsch) | d/dt x_i = f_i(x_1, ..., x_n) | | 16 |
| (89) | Cooperative sign condition | d f_i / d x_j >= 0, i != j | | 16 |
| (90) | Firm production dynamics (displayed, unnumbered in source; cited as the market system) | d/dt x_i = x_i A_i(x) [ P(x) - C_i(x_i) ] | A_i multiplier; P price; C_i cost | 17 |
| (91) | Competitive market condition | dP/dx_i < 0, i = 1, ..., n | | 17 |
| (92) | Shunting feedforward on-center off-surround | d/dt x_i = -A x_i + (B - x_i) I_i - x_i sum_{k != i} I_k | theta_i = I_i/I; I = sum I_k | 18 |
| (93) | Steady state | x_i = theta_i BI/(A + I) | theta_i reflectance | 18 |
| (94) | Total gain | d/dt x_i = -(A + I) x_i + B I_i | | 18 |
| (95) | Transient from zero | x_i(t) = theta_i (BI/(A+I)) (1 - e^(-(A+I) t)) | | 18 |
| (96) | Total activity | x = sum_k x_k = BI/(A + I) | normalization | 18 |
| (97) | Log coordinates | x_i(K_i, J_i) = B e^(K_i) / (A + e^(K_i) + J_i), K_i = ln I_i | | 19 |
| (98) | Shift property | x_i(K_i + S, J_i^(1)) = x_i(K_i, J_i^(2)) | | 19 |
| (99) | Shift amount | S = ln( (A + J_i^(1)) / (A + J_i^(2)) ) | | 19 |
| (100) | Membrane equation | C dV/dt = (V+ - V) g+ + (V- - V) g- + (V^P - V) g^P | V+ > V-; V+ > V^P >= V- | 19 |
| (101) | Shunting feedback network with inputs | d/dt x_i = -A x_i + (B - x_i) [ I_i + f(x_i) ] - x_i [ J_i + sum_{k != i} f(x_k) ] | f feedback signal; Figure 3b | 19 |
| (102) | Total-activity form, system I | d/dt X_i = B X_i sum_k X_k [ g(X_i x) - g(X_k x) ] | X_i relative activity; x total | 20 |
| (103) | Total-activity form, system II | d/dt x = x [ -A + (B - x) sum_k X_k g(X_k x) ] | | 20 |
| (104) | Linear-signal case | d/dt x = x [ -A + (B - x) C ] | with f(w) = Cw | 20 |
| (105) | Approximate large-time form | d/dt x ~ x [ -A + (B - x) g(x) ] | | 21 |
| (106) | Root equation for stored total | g(w) = A / (B - w) | roots independent of n | 21 |
| (107) | Sigmoid-type signal with g | f(w) = C w g(w) | C >= 0; g increasing on [0, x^(1)], g = 1 on [x^(1), B] | 22 |
| (108) | Quenching threshold | QT = x^(1) / (B - A C^(-1)) | | 22 |

Equation (34) also appears a second time, on PDF p. 11 (printed p. 27), in the shunting cooperative-competitive conversion of Section 9F (eqs 47 to 51), in the form d/dt y_i = a_i(y_i) [ b_i(y_i) - sum_j C_ij d_j(y_j) ]. It has its own row above. Equations (52) through (61) are the full masking field set. Equations (90) and (77) are unnumbered displays the text refers to by number.

Count of rows in this table: 111 (108 numbered labels, the second display carrying label (34), plus the unnumbered displays (77) and (90)).

## Parameters

No parameter on these pages is given a numeric value. The printed numbers are the 0 and 1 of the sgn and the eq. (41) logistic, the 1 and 2 of the May-Leonard constraints (eq. 82 and its text), and the 1/2 in the Liapunov functions (eqs. 14, 24, 36, 40); all other entries are constraints or symbols. Listed for the record:

| Symbol | Value or constraint | Units | Page | Where used |
|---|---|---|---|---|
| beta | beta > 1 > alpha (constraint) | none | PDF 15 | May-Leonard eq. 82 |
| alpha (May-Leonard) | alpha + beta > 2; both -> 1 gives symmetric limit | none | PDF 15 | eqs. 82, 83 |
| alpha (BSB) | scale in eq. 25; B_ij = delta_ij + alpha A_ij | none | PDF 9 to 10 | eqs. 25, 29, 36 |
| F | saturation limit of symmetric ramp; the ramp is written for -F < w < F, so F > 0 is implied | state units | PDF 10 | eq. 27 |
| D_ij | D_ij = D_ji >= 0 | none | PDF 11 | eq. 45 |
| g_j' | g_j'(x_j) >= 0 | none | PDF 11 | eq. 46 |
| C_i | typically nonnegative; x_i in [-C_i, B_i] | state units | PDF 11 | eqs. 44, 47 |
| C (eq. 100) | capacitance; C = 1 after rescaling time | F or time-scaled | PDF 19 | eq. 100 and reduction to eq. 92 |
| V+, V-, V^P | V+ > V- scaled; V+ > V^P >= V- | voltage | PDF 19 | eq. 100 |
| g+, g-, g^P | conductances; reduce to I_i, sum I_k, A | conductance | PDF 19 | eq. 100 |
| A (eq. 92 family) | decay rate; sign not stated on these pages | 1/time | PDF 18 | eqs. 92 to 96 |
| B (eq. 92 family) | excitable-site scale, upper bound of activity | state units | PDF 18 | eqs. 92 to 96 |
| theta_i | reflectance, sum of theta_k = 1 | none | PDF 18 | eq. 93 |
| tau (eq. 6, 42, 43) | time constant of kernel | time | PDF 6, 11 | eqs. 6, 42, 43 |
| R_i, T_ij | resistance and coefficient in additive form | ohm-type, none | PDF 9 | eqs. 19 to 24 |
| A (eq. 104 family) | A > B g(0) for quantized stable states | none | PDF 21 | eq. 106 hypothesis |
| C (eq. 107) | C >= 0 | none | PDF 22 | eq. 107 |
| x^(1) | upper end of increasing region of g | state units | PDF 22 | eqs. 107, 108 |
| theta (eq. 3) | threshold of phi, theta | state units | PDF 5 | eq. 3 |
| p, q (eq. 66) | Eigen-Schuster exponents | none | PDF 13 | eq. 66 |
| theta_i (eq. 65) | exponent on x_i/B_i in the Gilpin-Ayala term; value not given | none | PDF 13 | eq. 65 |

Table 2 of the paper and Table 3 give orderings and signal classes, not parameter values.

## Figures and tables

- Table 1 (PDF 5, printed 21): sources of neural network research, three columns Binary (McCulloch-Pitts 1943, Caianiello 1961, Rosenblatt 1962), Linear (none listed), Continuous and Nonlinear (Hartline-Ratliff-Miller 1963, Grossberg 1967 and 1968, Sperling-Sondhi 1968, Wilson-Cowan 1972). Schematic, no data.
- Figure 1 (PDF 4, printed 20): bottom-up inputs and learned top-down expectations through cooperation-competition. Schematic.
- Figure 2 (PDF 7, printed 23): STM traces x_i and LTM traces z_ij in a pathway e_ij. Schematic.
- Table 2 (PDF 13, printed 29): CAM models in decreasing generality. Schematic classification.
- Figure 3 (PDF 12, printed 28): masking field interactions (a) and (b); reprinted from Cohen and Grossberg 1987, p. 1868. Schematic.
- Figure 4 (PDF 18, printed 34): (a) feedforward and (b) feedback on-center off-surround networks. Schematic.
- Table 3 (PDF 20, printed 36): feedback signal functions f(w), their g(w), normalized steady states X_i(inf) and total X(inf) with labels AMPLIFIES NOISE, AMPLIFIES NOISE, QUENCHES NOISE, QUENCHES NOISE. Schematic (qualitative graphs; no data).
- Figure 5 (PDF 23, printed 39): anatomy of ART 1, reprinted from Carpenter and Grossberg 1987a, p. 56. Schematic.

Five figures and three tables on these pages (Table 1, Table 2, Table 3). No data figures.

## Simulations

The paper reports no new simulation on these pages. Two cited simulations are described by their authors and are reported in the text:
1. May and Leonard 1975, voting paradox model eq. 82 with parameters beta > 1 > alpha, alpha + beta > 2 (PDF 15). Reported result: trajectories oscillate. Grossberg 1978d proves the jump cycle V1 to V2 to V3 to V1 and L = infinity for almost all trajectories (PDF 15).
2. Ellias and Grossberg 1975 and Levine and Grossberg 1976: graded symmetric coefficient varying with |k - i| (PDF 16). Reported result: oscillation and pattern behavior by computer simulation, with no global proof before Cohen and Grossberg 1983. No protocol is given in these pages.

Simulations of masking fields (Cohen and Grossberg 1986, 1987) and of ART 1 (Carpenter and Grossberg 1987a) are cited in these pages but not described.

## Claims, predictions, limits

- The additive, BSB, McCulloch-Pitts, Boltzmann, Hartline-Ratliff-Miller, shunting, masking field, BAM, Volterra-Lotka, Gilpin-Ayala and Eigen-Schuster models are special cases of eq. 13 and admit the Liapunov function in eq. 14 (PDF 9 to 13). The author notes that models (31) and (33) are mathematically equivalent, which many scientists had not realized (PDF 14).
- Symmetric coefficients are sufficient for CAM but not necessary. Competitive systems without jump cycles can be asymmetric (PDF 15, eq. 83 discussion).
- The May-Leonard system can be made arbitrarily close to symmetric while still oscillating; the text says symmetry does not by itself exclude oscillation (PDF 15).
- Liapunov function (14) does not require competitiveness (PDF 16).
- Shunting networks solve the noise-saturation dilemma by automatic gain control and give total activity normalization (eq. 96) and Weber-law reflectance processing (eq. 93) (PDF 18 to 19).
- A linear feedback signal amplifies noise as strongly as signal (eq. 104). The BSB model's linear feedback at small activity is said to share this property (PDF 20).
- Sigmoid feedback gives a quenching threshold QT = x^(1)/(B - AC^-1) (eq. 108). The QT of general cooperative-competitive networks is an open problem (PDF 22).
- Limits stated by the author: no global theorem yet for mixed cooperative-competitive feedback networks (PDF 22); the mechanism of in vivo self-organization of a network module is an open problem (PDF 22); the paper is selective by necessity (PDF 5).
- The author states that calling the additive and McCulloch-Pitts models the Hopfield model is a historical error traceable to the physics-psychology schism (PDF 7).

## Relations

- Builds on and extends: Hodgkin and Huxley 1952 (membrane basis of shunting, not developed here); Hodgkin 1964; Hartline and Ratliff 1963 and Ratliff, Hartline and Miller 1963; McCulloch and Pitts 1943; Caianiello 1961; Rosenblatt 1962; Widrow 1962; Anderson 1968; Kohonen 1971, 1977, 1984; Grossberg 1964 to 1974 (additive and shunting STM, LTM); Cohen and Grossberg 1983 (eq. 13 and 14); Hopfield 1982 (discrete Liapunov) and Hopfield 1984 (additive model); Anderson, Silverstein, Ritz and Jones 1977 (BSB); Ackley, Hinton and Sejnowski 1985 (Boltzmann machine); Cohen and Grossberg 1986, 1987 (masking field); Kosko and Guest (in press), Kosko 1987 (BAM); Golden 1986 (derives eq. 36); Hirsch 1982, 1985 (cooperative systems); May and Leonard 1975; Grossberg 1978d (jump cycle); Carpenter and Grossberg 1987a (ART 1).
- Contrasts with: additive models (Section 9A) and Hopfield's use; BSB's hard saturation versus sigmoid soft saturation (PDF 10); back propagation and off-line models such as autoassociators (abstract, PDF 1; Section 17 introduction on PDF 23); Amit, Gutfreund and Sompolinsky 1987 (spurious memories in additive models, PDF 17); Feldman and Ballard 1982 and Platt and Hopfield 1986 (winner-take-all, cited as the choice property).
- Cites for competitive learning and categorical perception: Duda and Hart 1973; Gray 1984; Amari and Takeuchi 1978; Bienenstock, Cooper and Munro 1982; Carpenter and Grossberg 1985, 1987a; Rumelhart and Zipser 1985; Grossberg and Kuperstein 1986; Grossberg 1976a, 1976b.
- Cites for attention and prediction: Grossberg 1978a, 1980b; Halgren et al. 1980; Banquet and Grossberg (in press); Singer 1982.

## Forward and backward references

- Eq. (13) and Liapunov function (14): defined in Section 9, used through Section 9I and Table 2, and generalized in Section 10 and 11 by the competitive Liapunov functional; eq. 84 (adaptation level, Section 11) is a generalization of eq. 13 stated to be "in some ways more general and in some ways less general".
- Eq. (92) of Section 13 is the special case of the membrane equation (100) (Section 14); both are used in Section 15 and the total-activity normalization is used in Section 15D.
- Eq. (101) of Section 15 is the feedback form of eq. 92; the signal function f(w) of Sections 15A to 15D is general: Table 3 classifies choices of f, and the BSB ramp (eq. 27) and the Boltzmann logistic (eq. 41) are earlier, separate examples, not its definition.
- Eq. (1) is the McCulloch-Pitts form; eq. (37) and (38) rewrite it in M form (Section 9C).
- The notation "Sigma Exchange" (S Sigma Exchange) for eq. 31 to 33 is introduced in Section 9B and used in 9C.
- Section 13 says that Sections 16 to 20 discuss some asymmetric associative networks (PDF 17). Those sections are in segment 2 (Section 17 onwards); the segment 1 text does not define their variables.
- Symbols used here and defined elsewhere in the paper: f_1 and f_2 (eq. 4) are image functions, not defined later in these pages; the masking field notation I_i^(J), F_|J|, p_ji^(J) is defined in eqs. 57 and 60; the full text (`full_text`) was not searched for these definitions by this segment, so their location outside these pages is not confirmed.
- Dependence on this segment, as stated in these pages: Section 13 says the normalization property (eq. 96) and shift property (eq. 98) set the stage for the classification of more complex networks, and that some asymmetric associative networks used in adaptive pattern recognition and sensory-motor control are discussed in Sections 16 to 20 (PDF 17). Section 17 says it builds on the properties of ART 1 (PDF 23). Which later equations use which of these results is not stated on these pages.

## Page log

page_view: p. 1 (PDF) — title page, abstract, table of contents first page, authors' funding note (printed 17).
page_view: p. 2 — table of contents continuation, quote from Mach 1914, start of Section 1 (printed 18).
page_view: p. 3 — Sections 1 to 4: schism, Helmholtz color theory, opening of Section 4 (printed 19).
page_view: p. 4 — Section 4B top-down learning, Figure 1, Section 5 (printed 20).
page_view: p. 5 — Section 6 start, Equations 1 to 4, Table 1 (printed 21).
page_view: p. 6 — Section 6B and 6C, Equations 4 to 6, Figure 2 region (printed 22).
page_view: p. 7 — Section 6C end, Equations 7 to 11, Figure 2 (printed 23).
page_view: p. 8 — Equation 12, Section 7, Section 8, Section 9 introduction (printed 24).
page_view: p. 9 — Equations 13 to 24, Section 9A, start of 9B (printed 25).
page_view: p. 10 — Equations 25 to 40, Section 9B, 9C (printed 26).
page_view: p. 11 — Equations 34 (second), 41 to 51, Section 9D to 9F (printed 27).
page_view: p. 12 — Equations 52 to 59, Figure 3, Section 9G (printed 28).
page_view: p. 13 — Equations 60 to 66, Section 9H and 9I, Table 2 (printed 29).
text layer only, image not viewed: p. 14 — Sections 10 and 11 start, Equations 67 to 77 (printed 30).
page_view: p. 15 — Section 11 continued, Equations 78 to 83 (printed 31).
text layer only, image not viewed: p. 16 — Section 11 end, Equations 84 to 89 (printed 32).
text layer only, image not viewed: p. 17 — Section 12 market, Equation 91, Section 13 start (printed 33).
page_view: p. 18 — Section 13, Equations 92 to 96, Figure 4 (printed 34).
page_view: p. 19 — Equations 97 to 101, Section 14 and Section 15 start (printed 35).
text layer only, image not viewed: p. 20 — Equations 102 to 104, Table 3 (printed 36).
text layer only, image not viewed: p. 21 — Section 15 D start, Equations 105 and 106, Section 15 end (printed 37).
page_view: p. 22 — Equations 107 and 108, Section 15 D, Section 16 (printed 38).
text layer only, image not viewed: p. 23 — Section 16 end, Section 17 introduction, Figure 5 (printed 39). No bibliography on these pages.

Bibliography pages: none. Reference list starts on printed p. 56 (outside this segment).

## Segment check

Independent check against the PDF page images at 200 dpi (PDF 4 to 13 and 15 and 18 viewed; PDF 14, 16, 17, 19 to 23 rendered but not viewed). Verifier pass (verseg 1.12.367-01): PDF 5, 11, 13, 19 and 22 viewed at 170 dpi, and the rows and tables on them checked against the images; PDF 14, 16, 17, 20, 21 and 23 remain text-layer only.

Counted: the displayed equations on PDF 4 to 13 are labels (1) to (66) with the repeated (34), plus unlabelled displays, and each has a row. The count of 108 numbered labels matches the page images for the range viewed. Equations (67) to (77) and (84) to (91) on PDF 14, 16 and 17, and (97) to (108) on PDF 19 to 22, were not compared line by line against the images.

Added: a row for the second display labelled (34) on PDF 11 (Section 9F, eq. 47 onward). Table now 111 rows.

Corrected:
- Note said the second (34) sits in the masking field conversion; the page shows it in the shunting cooperative-competitive conversion (Section 9F, eqs 47 to 51). Fixed in the text and the row.
- Eq. (65) exponent: note said "read from image; may be theta_i". The 200 dpi image shows theta_i as the exponent on x_i/B_i. Row and parameter table updated.
- Row count stated as 110 with "the repeated label (34) has no row"; now 111, with the second (34) having its own row.

Checked and correct (no change): eqs (1), (2), (4), (5), (6), (7), (9), (10), (11), (12), (13), (14), (15) to (18), (19) to (24), (25) to (36), (40), (41), (42), (43), (44) to (51), (52) to (61), (62), (63), (64), (65) form, (66), (82), (83), (92) to (96). Figure and table descriptions checked: Table 1, Table 2 (CAM ordering), Figure 2 (STM and LTM traces), Figure 3 (masking field, F1, F2, LTM hemidisks), Figure 4 (feedforward and feedback on-center off-surround). Eq. (3) sign of the first term is still hard to read at 200 dpi; left as hedged in its row.

Page log: lines for PDF 1 to 23 are all present; no page is missing. No page was added.

Not done: I did not read segment_text in full. I read its first 400 lines (PDF 1 to 6) and used the page images for the rest. The text layer for PDF 7 to 23 was not read end to end, so any claim in this note that rests on text alone is unchecked.
