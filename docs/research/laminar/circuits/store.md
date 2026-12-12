Status: equations printed in T3 (STORE 1, STORE 2 and STORE 3 equations 1 to 39 in the indexed text, with some extraction garbling noted below). lamina: built in part (the STORE 2 item equation, inside the KG14 item field and LIST PARSE); STORE 1, STORE 0 and STORE 3 not built.

## Papers

[Bradski, Carpenter and Grossberg 1994](https://doi.org/10.1007/bf00198465), "STORE working memory networks for storage and recall of arbitrary temporal sequences", Biological Cybernetics, doi [10.1007/bf00198465](https://doi.org/10.1007/bf00198465). Indexed in knowledge__art-papers (53 chunks, indexed 2026-10-26, text extracted by MinerU). The received and accepted dates in the text are 3 November 1992 and 2 May 1994. Its eq 24 (STORE 3 WTA) is in the indexed text.

Bradski et al. 2003 (IJCNN): not found in T3. A chunk-level search and two catalog title searches returned no match. The survey cites it; it is not checked here.

Bradski et al. 1992, the first STORE paper that the 1994 text cites for STORE 1, is not in T3 as a separate document.

Later papers name STORE in T3 chunks: [Grossberg and Pearson 2008](https://doi.org/10.1037/a0012618) (the LIST PARSE paper, which cites STORE for repeated items), [Kazerounian and Grossberg 2014](https://doi.org/10.3389/fpsyg.2014.01053) (the KG14 item field), and [Silver et al. 2011](https://doi.org/10.1016/j.neunet.2011.10.004) (which cites Bradski, Carpenter and Grossberg for the item-order-rank form). These citing chunks were seen in search output only. They were not read in full.

## Capability

STORE is a working memory for a sequence of events. Each new item enters the short-term memory (STM) pattern, and the pattern already stored keeps its relative sizes as later items arrive. The paper calls this the invariance principle. A normalization rule keeps the total STM activity near a fixed maximum. Together the two rules make the stored pattern a code for temporal order: the item with the largest activity is recalled first, then the next largest, and so on. The paper states that a primacy gradient (earlier items larger) gives veridical recall, that a bowed gradient (primacy for early items, recency for late ones) matches the serial position curves of human free recall, and that a recency gradient (later items larger) is also possible. The paper does not claim a laminar structure.

STORE 3 adds a way to store repeated items. A preprocessor of winner-take-all (WTA) nodes sends each repeat of an item to a different spatial channel, so that the two presentations of one item occupy two working memory nodes. The paper shows up to seven repeats per item in simulation (Fig. 8, Table 2 n = 7). The repeat handling is by channel, not by a rank count.

Section 9 of the paper says a STORE pattern can be the input to an ART categorizer, so that sequences map to categories and back. This is the use that later papers (KG14 and the chunk field) build on.

Measured: the paper's own figures are simulations of the printed equations. No measurement was made here.

## Layer and pathway structure

STORE 1 has two layers, both competitive or shunting, with a positive feedback loop between them. The paper's terms are as follows.

Layer F0 is the input field, a winner-take-all field that categorizes an item and gives the input I_i a value of 0 or 1 for each item i.

Layer F1 is the working memory layer. Its activities x_i are the short-term memory (STM) values. The paper calls it "a competitive system". Each x_i receives the input I_i and the feedback y_i from F2, and each x_i is inhibited by the total activity x.

Layer F2 holds a slower copy of F1, with activities y_i. It "tracks and stores the STM activity" of F1 while the input is off.

Pathways. The input pathway goes from I_i into x_i with gain A. The feedback pathway goes from y_i into x_i with gain 1. The off-surround goes from the total x into every x_i, and it is multiplicative with x_i (the shunting term). The copy pathway goes from x_i into y_i and is gated by I^c = 1 - I, so the copy runs only between inputs. The loop from F1 to F2 and back to F1 is the positive feedback that keeps the stored pattern. The paper calls this loop F1 to F2 to F1.

STORE 0 is the one-layer version. The loop through F2 is replaced by a direct self-feedback on x_i, so the store depends on the timing of the input. The paper states that this version is sensitive to the presentation interval, while STORE 1 is not.

STORE 2 keeps the two layers and adds a decay term -B x_i to F1. The decay moderates the steep primacy gradient of STORE 1.

STORE 3 adds the WTA preprocessor F0 (one field per repeat channel) and, in its position-gradient-shift (PGS) form, a shift register of activities A_sigma driven by the input duration (eqs 27 to 32).

The paper's terms map onto lamina's laminar roles as the KG14 javadoc does: the x field is Layer4 and the y copy is Layer6 ([src/main/java/com/hellblazer/lamina/cortical/kg14/Kg14Circuit.java](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/kg14/Kg14Circuit.java)). The paper does not use layer numbers.

## Equations

Source: the indexed text of [Bradski, Carpenter and Grossberg 1994](https://doi.org/10.1007/bf00198465), chunks in the knowledge__art-papers collection (store_get of the title, saved locally). Equation numbers are the paper's.

STORE 1 input (eq 1): I_i(t) = 1 if alpha_i - t_i < t < t_i, and 0 otherwise.

STORE 1 F1 (eq 2): dx_i/dt = (A I_i + y_i - x_i x) I, where x = sum_k x_k and I = sum_k I_k.

STORE 1 F2 (eq 3): dy_i/dt = (x_i - y_i) I^c, where I^c = 1 - I.

STORE 0 (eq 4): dx_i/dt = (A I_i + x_i - x_i x) I.

Partial sums (eqs 5 and 6): S_i = sum_{k=1..i} x_k(t_i) (eq 5); S-bar = 0.5 [1 + (1 + 4A)^{1/2}] (eq 6).

STORE 2 F1 (eq 7): dx_i/dt = (A I_i + y_i - x_i x - B x_i) I. The paper says eqs 1, 3 and 7 constitute STORE 2, and that it reduces to STORE 1 when B = 0.

STORE 2 derivations (eqs 8 to 11): the decay-only equation (eq 8), its steady state A/(x + B) (eq 9), the approximate change for prior items (eq 10), and the scaling x_k -> x_k(t_{i-1}) / (x + B) (eq 11), which the paper uses to show the invariance principle holds.

Bound (eq 12): x(t_i) + B = S_i + B < 1.

Total activity (eqs 13 and 14): dx/dt = (A + y - x^2 - B x) I (eq 13); dy/dt = (x - y) I^c (eq 14).

Steady-state recursion (eqs 15 to 17): A + S_{i-1} - S_i^2 - B S_i = 0 (eq 15), so S_i = 0.5 [-B + (B^2 + 4 (A + S_{i-1}))^{1/2}] (eq 16), with S_0 = 0 and S_1 < S_2 < ... < S_i (eq 17).

Gradient conditions (eqs 18 to 23): a primacy gradient holds while x_{i-1}(t_i) > x_i(t_i) (eq 18), with x_{i-1}(t_{i-1}) > A (eq 19); x_i(t_i) = A/(S_i + B) < A (eq 21); a recency gradient holds when x_{i-1}(t_i) < x_i(t_i) (eq 22); and the total activity bound S_j >= 1 - B (eq 23).

STORE 3 WTA preprocessor (eq 24): dw_j^sigma/dt = C ( -D w_j^sigma + (1 - w_j^sigma) [f(w_j^sigma) + r_j^sigma I_sigma] - w_j^sigma [sum_{k != j} f(w_k^sigma) + E y_j^sigma] ). The text defines f-bar(w) = F w^2 over a denominator that the extraction cuts off, so the form of f is not confirmed from T3.

STORE 3 F1 (eq 25): dx_j^sigma/dt = (A [w_j^sigma - T]^+ + y_j^sigma - x_j^sigma x - B x_j^sigma) I.

STORE 3 F2 (eq 26): dy_j^sigma/dt = (x_j^sigma - y_j^sigma) I^c.

PGS (eqs 27 to 31): input window (eq 27), an activity ramp Theta_sigma (eqs 28, 29), and rectified shifts phi_j^+(I_sigma) = [I_sigma - eta_+ j]^+ (eq 30) and phi_j^-(A_sigma) = [A_sigma - eta_- j]^+ (eq 31).

PGS WTA (eq 32): dw_j^sigma/dt = C [ -D w_j^sigma + (I_sigma - w_j^sigma)(f(w_j^sigma) + phi_j^+(I_sigma)) - w_j^sigma (sum_{k != j} f(w_k^sigma) + E phi_j^-(A_sigma)) ].

Alternative systems (eqs 33 to 39): a version with a form x_i (F + y_i + I_i) I (eq 33), a linear-in-y form F = A + B y - x (eq 34), G = A + B x - y (eq 37), and a version with a signal function f(y) = K - eps y (eqs 38, 39).

Printed set. The text numbers equations 1 to 39. Eqs 1 to 7, 13 to 17, 25, 26 and 27 to 31 are clean in the extraction. Eq 21 has a garbled tag ("\""'1"). Eq 24 and the f definition after it are partly duplicated in the extraction. The alternative systems (eqs 33 to 39) are only partly checked. The paper's Table 1 gives STORE 3 WTA parameters in words only, with no values.

## Parameters

Printed values, from the paper's Table 2 (STORE 3 PGS): A = 0.02 (small, for primacy); B = 0.7 (modulates the F1 gradient); C = 10; D = 0.01; E = 8; F = 40; T = 0.5; delta-t = 0.1 (input pulse); eta_+ = 0.05; eta_- = 0.1; n = 7 (maximum repeats per item); alpha = 25 (intra-input duration); beta = 25 (inter-input duration).

Printed qualitative thresholds for STORE 1 (text, eqs 1 to 3): a primacy gradient when A is small; bowing when 0 < A < 1; recency when A >= 1. The STORE 0 simulations in Fig. 3 use A = 1.3 (recency), 0.3 (bowing) and 0.04 (primacy).

Not in T3: numeric values for the STORE 1 and STORE 2 simulations beyond these, and any values for the WTA parameters of Table 1 (the paper gives them in words). The paper's time constants are given in relative units only.

Differences that matter for lamina. The KG14 item equation in lamina uses drive 0.01 I_i (where STORE uses A I_i) and decay 0.7 x_i (B = 0.7, as in Table 2). The drive value 0.01 is not the STORE 3 value A = 0.02, and the STORE paper does not print a KG14 value. The KG14 value is checked in the KG14 record, not here.

## Authors' code

The lab code mirror has no STORE model. Its directories (see its README) cover TELOS, the lightness model, lisTELOS, SMART and others, and none is STORE.

## lamina status and records

Built in part. The STORE 2 item equation (eq 7) is the item field of KG14. Kg14Circuit's javadoc (kg14/Kg14Circuit.java, lines 42 to 45) gives eq 2 of KG14 as dx_i/dt = (.01 I_i + y_i - x_i X - .7 x_i) I, with X the total of x. That is eq 7 with A = .01 and B = .7. The javadoc calls it "STORE 2". [RDR-094](../../../rdr/RDR-094-list-parse-on-the-laminar-kit-and-selectivity-at-scale.md) and [RDR-099](../../../rdr/RDR-099-list-chunk-learning-from-naive-weights-on-the-kit.md) use the same name ("KG14's item working memory is STORE 2, KG14 eqs 1 to 3", [RDR-099, line 150](../../../rdr/RDR-099-list-chunk-learning-from-naive-weights-on-the-kit.md#technical-environment)). The same RDR ([RDR-094](../../../rdr/RDR-094-list-parse-on-the-laminar-kit-and-selectivity-at-scale.md)) names the legacy class GatedItemWorkingMemory as the step-for-step oracle for STORE 2. The legacy class does not exist in src/main now ([RDR-099](../../../rdr/RDR-099-list-chunk-learning-from-naive-weights-on-the-kit.md) Phase 4 deleted it, per [listparse/ListParseParams.java](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/listparse/ListParseParams.java)).

The copy law is KG14's, not STORE 1994's. Kg14Circuit's eq 3 is dy/dt = 5 (x - y)(1 - I), and KG14 prints that rate: eq 3 of [Kazerounian and Grossberg 2014](https://doi.org/10.3389/fpsyg.2014.01053) reads dy_i/dt = 5(x_i - y_i) I^C with I^C = 1 - I (eq 3, indexed text). The javadoc cites KG14's eq 3 ([`Kg14Params.Y_RATE`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/kg14/Kg14Params.java#L22), "eq 3 p. 010"). STORE 1994's eq 3 has the same gate and no rate. The 5 is therefore printed, and the code is not departing from print.

LIST PARSE eq 3 is not a STORE copy, and no lamina record says it is. [Grossberg and Pearson 2008](https://doi.org/10.1037/a0012618) (the 2006 technical report, which has the same eq 3) print the layer 6 equation as dY_i/dt = -.1 Y_i + (1 - Y_i)(I_i + b [X_i]^+ + sum_j f1(C_j) M_ji), eq 3. That is a passive decay with a shunt, not a copy gated by I^c. ListParseParams gives eq 3 the gain b and the same decay constant (.1), which fits this law.

LIST PARSE eq 2 may trace to STORE eq 7 in structure: both have a decay on x, a term for the input, and an off-surround of the total. ListParseParams gives the constants of eq 2 as itemDecay, e, surround F. The printed eq 2 of [Grossberg and Pearson 2008](https://doi.org/10.1037/a0012618) was not read in this pass, so the trace is structural only and needs the printed form.

The item-order-rank front end is not from STORE. lamina's ListParseRankCircuit ([listparse/ListParseRankCircuit.java](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/listparse/ListParseRankCircuit.java), and [docs/list-parse/performance/README.md](../../../list-parse/performance/README.md) around lines 216 to 244) gives each (item, rank) a cell, with the rank from a count of onsets, and it cites [Grossberg and Repin 2003](https://doi.org/10.1016/s0893-6080(03)00193-x) (SpaN, A1 to A7) and [Silver et al. 2011](https://doi.org/10.1016/j.neunet.2011.10.004) (eq 12); the record of lamina-gq5 says so. STORE 1994 has no rank count. Its handling of repeats is the channel preprocessor of STORE 3.

## Open questions

Bradski et al. 2003 is not in T3. Its content, and whether it prints equations beyond those of STORE 1994, is unknown here.

The printed LIST PARSE eq 2 ([Grossberg and Pearson 2008](https://doi.org/10.1037/a0012618), Appendix A.3) was not read in this pass. The structural trace from STORE eq 7 cannot be confirmed until it is.

The STORE 3 WTA function f and the Table 1 values are not printed in a usable form in T3. Eq 24 needs the original PDF or the authors' code to settle f.

KG14's drive .01 is printed in its eq 2 ([Kazerounian and Grossberg 2014](https://doi.org/10.3389/fpsyg.2014.01053), eq 2; the chunk holding eq 2 is not located here). Its prose says 0.1, which lamina reads as a misprint ([`Kg14Params.X_INPUT`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/kg14/Kg14Params.java#L20)).
