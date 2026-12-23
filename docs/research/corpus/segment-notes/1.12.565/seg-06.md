# 1.12.565 segment 6 of 6: PDF pages 96 to 109 (printed pages 672 to 685)

## Scope

PDF pages 96 to 109, printed pages 672 to 685 (offset 576). Printed headings in this range: no heading for the continuation of the Lemma 4 proof (printed 672 to 677); "Proof of the Theorem (Part B)" (printed 677, PDF 101); "Acknowledgment" and "Bibliography" (printed 684, PDF 108). Bibliography entries [1] to [3] are on printed 684 and [4] to [14] on printed 685, with "Received July, 1988" at the foot of 685.

This part finishes the proof of Lemma 4 (the estimates for integrals of the Green's function K0(μR) against a density Φ over a neighbourhood N_P of a point P on the boundary curve, and their s-derivatives), then proves Part B of the theorem by a bootstrap that shrinks the neighbourhood from γ4 to γ1. The proof writes the solution v of a boundary problem as a sum of a boundary-layer part and a remainder, and it bounds the remainder's derivative in s. The text ends with acknowledgments and the bibliography. Its conclusion "essentially proves Part A of the theorem" (printed 681) and the final expansions (printed 681, 684) give the asymptotic form of v and dv/ds for large μ.

## Content by section

Proof of Lemma 4, continued (printed 672 to 677). Equations (4.2) to (4.9) are stated for the bound of the integral over N_P of 𝓛^n K0(μR) σ^k Φ ds_Q, with the leading term Φ_P e^{−μr} and an absolute error depending on j (j = 1 for the first derivative regime, j = 2 for the second). (4.10) bounds the r→0 limit of an integral weighted by (s_Q − s_P), and (4.11) bounds the d^n/dR^n integral of K0 over ∂Ω − N_P. The proof first treats the special case of the upper half-plane with N_P the y-axis, Φ ≡ 1 (printed 673), where u(r) = (1/2μ)e^{−μr} is written in closed form. It then changes variables to η (printed 674) and derives three integral estimates (printed 675). The integrals over the complement of N_P are bounded using Lemma 2's separation R ≥ 2δ (printed 676).

Proof of the Theorem, Part B (printed 677 to 684). Green's formula for v(P) on the boundary is split into w1 (the K0 term with normal derivative ψ = ∂v/∂n), w2 (the normal-derivative-of-K0 term with v), and over N_P into v1 and v2 (printed 677 to 680). The norm |||v|||_{0,γ*} is defined on printed 680. Bootstrap on printed 680 to 681 with neighbourhoods γ4 ⊃ γ3 ⊃ γ2 ⊃ γ1 ⊃ γ, giving v(P) and then the derivative dv/ds on printed 681 to 684 (the derivative proof is at printed 681 to 684; the final bound for dv/ds is on printed 684).

Acknowledgment (printed 684): ARO grant DAAL03-86-K-0171 and NSF grants IST-85-12736 and IRI-8704467, credited to the first and second authors.

Bibliography (printed 684 to 685): fourteen entries, [1] Allard and Almgren (1976), [2] Abramowitz and Stegun (1965), [3] Buser (1980), [4] Blake and Zisserman (1985), [5] Freidlin (1985), [6] Geman and Geman (1984), [7] Grisvard (1985), [8] Gurtin (1985), [9] Kondratiev (1967), [10] Marroquin (1984), [11] McKean (1969), [12] Rice (1968), [13] Simon (1983), [14] Whittaker and Watson (1952). The body text on these pages cites none of them by number; it cites only Lemmas 1 to 4 and the Theorem.

## Architecture and mechanisms

No circuit or cell type. The mechanism is a boundary-layer representation of a Green's-function solution of −∇²u + μ²u = l on a domain Ω, On printed 673 the equation is written for the special case (upper half-plane, l the line potential of unit density along the y-axis); the general form with l along ∂Ω is set before this segment. K0 is the Bessel-type kernel of the Helmholtz operator (printed 673). Local coordinates on the boundary: s is arc length along γ, and the point P is given by (r, s_P) (printed 672 to 673, Lemma 4 setup). The map η = (s_Q − s_P)√((R² − r²)/σ²) (printed 674) changes variables on N_P so that the integrals reduce to one-dimensional Bessel moments. The bootstrap (printed 680 to 681) shrinks the neighbourhood γ4 to γ1 so that N_P lies in each successive set.

## Equations

Rows marked (numbered) are printed equation labels. Unnumbered rows are displayed in the proof. Only the rows below are transcribed; other unnumbered displays on printed 677 to 684 are not transcribed here.

| Label as printed | What it defines | Equation from image | Variables | PDF page |
|---|---|---|---|---|
| (4.2) (numbered) | Bound on (1/2π)∫_{N_P} 𝓛K0(μR) Φ ds_Q | (1/2π)∫ 𝓛K0(μR)Φ ds_Q ≈ Φ_P e^{−μr} / (2r√(1−κ_P r)), absolute error ≤ C^Φ_{1,γ}/√(μr) α1(μr)e^{−μr} if j=1; C^Φ_{2,γ}/μ α3(μr)e^{−μr} if j=2 | μ, r, κ_P, Φ, Φ_P, C^Φ_{j,γ}, α1, α3, N_P | 96 |
| (4.3) (numbered) | Bound on (1/2π)∫ 𝓛K0(μR)σ²Φ ds_Q | ≈ Φ_P e^{−μr} / (2μ(1−κ_P r)^{3/2}), error ≤ C^Φ_{1,γ}/μ² α1(μr)e^{−μr} (j=1); C^Φ_{2,γ}/μ³ α3(μr)e^{−μr} (j=2) | σ, μ, κ_P, r | 96 |
| (4.4) (numbered) | Bound on (1/2π)∫ 𝓛²K0(μR)Φ ds_Q | ≈ Φ_P(1+μr)e^{−μr} / (2r³√(1−κ_P r)), error ≤ C^Φ_{1,γ}/r² α1 e^{−μr} (j=1); C^Φ_{2,γ}/r α3 e^{−μr} (j=2) | 𝓛² | 96 |
| (4.5) (numbered) | Leading term for (1/2π)∫𝓛²K0(μR)σ²Φ ds_Q | ≈ (Φ_P/2r) e^{−μr}, error ≤ C^Φ_{1,γ}/√(μr) α1(μr)e^{−μr} (j=1) | | 96 |
| (4.6) (numbered) | Bound on |∫K0(μR)σ²Φ ds_Q| | ≤ C^Φ_{0,γ}/μ³ (1+μr) α0 e^{−μr}, j=0 | α0 | 96 |
| (4.7) (numbered) | Bound on |∫𝓛K0(μR)σ⁴Φ ds_Q| | ≤ C^Φ_{0,γ}/μ³ (1+μr) α0 e^{−μr}, j=0 | | 96 |
| (4.8) (numbered) | Bound on |∫𝓛²K0(μR)σ⁴Φ ds_Q| | ≤ C^Φ_{0,γ}/μ α0 e^{−μr}, j=0 | | 96 |
| (4.9) (numbered) | Bound on |∫𝓛^n K0(μR)σ^{2n+m}Φ ds_Q| at r=0, m,n ≥ 0, j=0 | ≤ C_n/μ^{m+1} C^Φ_{0,γ} | C_n | 96 |
| (4.10) (numbered) | Bound on the limit as r→0 of ∫𝓛^n K0(μR)σ^{2n+m−2}(s_Q − s_P)Φ ds_Q, j=1 | ≤ C'_n/μ^{m+1} C^Φ_{1,γ} | C'_n; the integrand has a pole 1/(y_Q − y_P) when m=r=0, so the integral is defined as a limit | 97 |
| (4.11) (numbered) | Bound on the normal derivative integral over ∂Ω − N_P, n ≥ 0, j=0, assuming δ ≤ ¼Λ_γ | |∫_{∂Ω−N_P} d^n/dR^n K0(μr)Φ ds_Q| ≤ C''_n μ^n / (μ|∂Ω|)^6 ‖Φ‖_{0,1,∂Ω} e^{−μr} | C''_n; ‖·‖_{0,1,∂Ω} | 97 |
| Special case, printed 673 | Potential of the line density in the half-plane | −∇²u + μ²u = l, u(r) = ∫K0(μR)dy/(2π) | u, l (unit density along the y-axis) | 97 |
| Special case, printed 673 | Closed form | u(r) = (1/2μ) e^{−μr}; (1/2π)∫_{−∞}^{∞} K0(μR)dy_Q = e^{−μr}/(2μ) | R = σ = |y_Q − y_P| | 97 |
| Change of variables, printed 674 | Definition of η | η = (s_Q − s_P)√((R² − r²)/σ²) | η, R, σ | 98 |
| Expansion, printed 674 | Relation of s_Q − s_P to η | s_Q − s_P = η + r k_γ O(η) + k_γ O(η²) | k_γ | 98 |
| Expansion, printed 674 | Relation of σ² to η | σ² = η² + r k_γ O(η²) + k_γ O(η³) | | 98 |
| Expansion, printed 674 | Jacobian | ds_Q/dη_Q = 1 + r k_γ O(1) + k_γ O(η) | | 98 |
| Integral (i), printed 675 | ∫_0^∞ K0(μR) η dη | = rK1(μr)/μ ≤ max(1, √(μr)) e^{−μr} O(1/μ²) | K1 | 99 |
| Integral (ii), printed 675 | ∫_0^∞ 𝓛K0(μR) η dη | = K0(μr) ≤ e^{−μr}/√(μr) O(1) | | 99 |
| Integral (iii), printed 675 | ∫_0^∞ 𝓛K0(μR) η³ dη | = 2rK1(μr)/μ ≤ max(1, √(μr)) e^{−μr} O(1/μ²) | | 99 |
| Expansion of Φ, j=1, printed 675 | Φ near P | Φ = Φ_P + C^Φ_{1,γ} O(η) | | 99 |
| Expansion of Φ, j=2, printed 675 | Φ near P | Φ = Φ_P + (dΦ/ds)|_P η + C^Φ_{2,γ}[rO(η) + O(η²)] | dΦ/ds | 99 |
| Green's formula, printed 677 | Boundary representation of v at P | v(P) = −(1/π)∫_{∂Ω_Q} K0(μR) ∂v/∂n_Q ds_Q + (1/π)∫_{∂Ω_Q} ∂K0(μR)/∂n_Q v(Q) ds_Q | v, n | 101 |
| w1, printed 677 | Normal-derivative term over ∂Ω − N_P | w1 = −(1/π)∫_{∂Ω−N_P} K0(μR) ψ ds_Q, with ψ = ∂v/∂n | ψ | 101 |
| w2, printed 677 | Kernel-derivative term over ∂Ω − N_P | w2 = (1/π)∫_{∂Ω−N_P} ∂K0(μR)/∂η_Q v(Q) ds_Q | | 101 |
| v1, printed 679 | Boundary-layer term over N_P | v1(P) = −(1/π)∫_{N_P} K0(μR)ψ(Q) ds_Q | | 103 |
| v2, printed 680 | Kernel-derivative term over N_P | v2 = (1/μ)∫_{N_P} ∂K0(μR)/∂n_Q v(Q) ds_Q = −(1/π)∫_{N_P} 𝓛K0(μR) R ∂R/∂n_Q v(Q) ds_Q | | 104 |
| Norm, printed 680 | Working norm on γ* | \|\|\|v\|\|\|_{0,γ*} = ‖∂v/∂n‖_{0,∞,γ*} + (k²_γ*/μ)‖v‖_{0,∞,∂Ω} + ‖∂v/∂n‖_{0,1,∂Ω}/(μ⁵|∂Ω|⁶) | | 104 |
| Part A conclusion, printed 681 | Form of v(P) on γ | v(P) = −(1 + κ_P/(2μ))ψ_P/μ + \|\|\|v\|\|\|_{2,γ*} O(1/μ³) | ψ_P | 105 |
| dv/ds, printed 684 | Derivative of v along γ | dv/ds(P) = −ψ'_P/μ + \|\|\|v\|\|\|_{2,γ*} O(1/μ²) | ψ'_P | 108 |

Equation rows in the table: 29 (10 numbered, 19 unnumbered displays).

## Parameters

No constant on these pages is given a numerical value. The following are constants or conditions, with where they appear.

| Symbol | Value or condition | Where used | Page |
|---|---|---|---|
| μ | large parameter; all bounds are O(1/μ^k) as μ→∞ | every estimate | 96 to 109 |
| r | fixed, with r < δ (Lemma 4 hypothesis, printed 672 region, Lemma 4 statement is before this segment) | all integrals in (4.2) to (4.10) | 96 |
| κ_P | curvature of ∂Ω at P (factor 1 − κ_P r) | (4.2) to (4.5), printed 674 | 96, 98 |
| δ | δ ≤ ¼Λ_γ (hypothesis of (4.11)); neighbourhoods γ_k use 4kδ, k = 1 to 4 | printed 677 | 97, 101 |
| Λ_γ | lower bound of the width scale on γ (min over P ∈ γ of Λ_P) | (4.11) | 97 |
| 1/4 ≤ η²/σ² ≤ 4 | from Lemma 2 | change of variables | 98 |
| 1/2 ≤ η/(s_Q − s_P) ≤ 2 | from Lemma 2 | change of variables | 98 |
| 1 ≤ |R/η| ≤ 2 when |η| ≥ 2δ | consequence of Lemma 2 | printed 674 | 98 |
| |∂R/∂s_P| ≤ 1 | from Lemma 1 | printed 677 | 101 |
| |∂R/∂n_Q| ≤ 1 | from Lemma 1 | printed 677 | 101 |
| R ≥ 2δ over ∂Ω − N_P | from Lemma 2 | printed 677 | 101 |
| ‖∂R/∂s_P ∂R/∂n_Q‖ ≤ 1 and ∂/∂s_P(∂R/∂n_Q) ≤ 1/R ≤ μ/2 | Lemma 2 | printed 677 | 101 |
| Φ ≡ 1 | special case only (upper half-plane, N_P the y-axis) | printed 673 | 97 |
| ∫ l dx = 1 | line potential of unit density along the y-axis | printed 673 | 97 |
| C_n, C'_n, C''_n | constants depending on n | (4.9) to (4.11) | 96, 97 |
| C^Φ_{j,γ}, C^Φ_{0,γ} | constants for the Φ-dependence, j = 0, 1, 2 | (4.2) to (4.10) | 96, 97 |
| C^Φ_{1,γ}, C^Φ_{2,γ} | constants in the expansion of Φ | printed 675 | 99 |
| α0, α1, α3 | functions of μr bounding the Bessel tails | (4.2) to (4.8) | 96 |
| k_γ, k_γ* | constants depending on the curvature of γ and γ* | printed 674, 680 | 98, 104 |
| β | constant of Lemma 2 (before this segment) | δ ≤ β/k_γ (Lemma 4 statement, before this segment) | 96 |

## Figures and tables

No figures on these pages. The only tables are the equation tables above and the bibliography. Figures: 0. Simulations: none.

## Simulations

None on these pages.

## Claims, predictions, limits

The authors state the estimates in Lemma 4 and the Part B result as proven. The proof of the Lemma 4 estimates says the other estimates "are obtained in the same way" (printed 677); those are not checked here. For the special case they state that estimates (4.1) through (4.8) hold with the error terms in the first five estimates equal to zero (printed 673). The integral in (4.10) is defined only as a limit when m = r = 0 (printed 673). They state the derivative bound dv/ds with error |||v|||_{2,γ*} O(1/μ²) (printed 684). They say the bootstrap works because the neighbourhood shrinks from γ4 to γ1 (printed 680).

## Relations

No other work is named as a predecessor, extension or contrast in the body text on these pages. The bibliography entries (above) are listed as printed.

## Forward and backward references

Lemma 1 (printed 674, 677): the geometric expansions for η and for ∂R/∂s_P, ∂R/∂n_Q; full statement before this segment (full_text, Lemma 1 is in the Appendix geometry section, not in pages 96 to 109).

Lemma 2 (printed 674, 676, 677): the separations 1/4 ≤ η²/σ² ≤ 4, 1/2 ≤ η/(s_Q − s_P) ≤ 2, R ≥ 2δ, and the constant β. Statement is before this segment (full_text line about "Lemma 2" in the Appendix, with β defined by it).

Lemma 3 (printed 673, 675, 677): estimates for (d^n/dz^n)K0(z) and L^nK0(z), used for (4.11) and for the integral estimates (i) to (iii). Lemma 3 is before this segment.

Lemma 4 (printed 672 onward): the statement of Lemma 4 begins before this segment (before printed 672; full_text line 3115). In full_text it is stated with hypotheses: γ a connected C^{2,1} curve in ∂Ω; j integer 0 to 2; δ ≤ β/k_γ; P = (r, s_P) with r < δ; N_P = {Q ∈ ∂Ω : σ < 4δ}; N_P ⊂ γ; Φ ∈ L1(∂Ω) with a regularity condition on γ that the text layer garbles.

The symbols 𝓛 = −(1/R)d/dR (printed 679) and σ = |y_Q − y_P| on N_P (printed 673) are defined in this segment; 𝓛 is used from printed 672 onward (forward reference from earlier pages to printed 679).

The Theorem's Parts A and B and the set γ* are defined before this segment; the sets γ1 to γ4 are defined on printed 677 (PDF 101), and the Theorem statement is not on pages 96 to 109. Part B's bootstrap depends on (4.11) and on the bound |||v|||_{0,γ*}.

What later parts depend on from here: the final expansions (printed 681, 684), which give v(P) and dv/ds(P) on γ in terms of ψ and ψ' and a remainder O(1/μ³) and O(1/μ²). These are not read beyond the end of the document.

## Page log

page_view: p. 96 — printed 672 (PDF 96). Equations (4.2) to (4.9) with absolute error terms, and the start of "If r = 0, then for m, n ≥ 0, j = 0".
page_view: p. 97 — printed 673. Equations (4.10) and (4.11), the start of the proof of Lemma 4, the special case u(r) = e^{−μr}/(2μ), and the integral identity.
page_view: p. 98 — printed 674. Change of variables to η, the expansions of s_Q − s_P and σ², the Jacobian, and the bounds 1/4 ≤ η²/σ² ≤ 4.
page_view: p. 99 — printed 675. Integral estimates (i) to (iii), the expansions of Φ for j = 1 and j = 2, and the start of the j = 2 case.
page_view: p. 100 — printed 676. Tail estimates over the complement of the η interval and the bound on the integral of K0 η; no numbered equations.
page_view: p. 101 — printed 677. Conclusion of the Lemma 4 proof; "Proof of the Theorem (Part B)"; definition of γ_k; Green's formula; w1 and w2 and their derivatives.
page_view: p. 102 — printed 678. Bounds of Lemma 2 on ∂R/∂s_P ∂R/∂n_Q; the divergent-integral method over N_P with the endpoint term.
page_view: p. 103 — printed 679. The function v1(P), the derivative ∂v1/∂s, and the definition 𝓛 = −(1/R)d/dR.
page_view: p. 104 — printed 680. Estimates of dv1/ds and v2; the norm |||v|||_{0,γ*}; start of the bootstrap.
page_view: p. 105 — printed 681. The bootstrap steps to γ1, the full v2 with u = v + ψ/μ, and the final bound for v(P) (Part A).
page_view: p. 106 — printed 682. The start of the estimate for dv2/ds, with the first integral decomposition.
page_view: p. 107 — printed 683. The remaining integral of dv2/ds and the bound by k_γ*|||v|||_{1,γ*}O(1/μ²).
page_view: p. 108 — printed 684. Completion of dv2/ds, the final dv/ds bound, Acknowledgment, and bibliography entries [1] to [3].
page_view: p. 109 — printed 685. Bibliography entries [4] to [14] and "Received July, 1988."

Bibliography pages: 108 and 109 (entries [1] to [3] on 108; [4] to [14] on 109).

Limits of this note: the text layer for these pages is mostly garbled (equations are not extracted), so every equation above is transcribed from the page image at 200 dpi. Unnumbered displays on printed 677 to 684 are only partly transcribed (see the Equations count). The subscript and superscript structure in some norms is approximate.

## Segment check

Counted on the page images (200 dpi, PDF pages 96 to 109). Numbered equations: (4.2) to (4.11), ten in all, each with a row. Parameter tables: none on these pages. Figures: none. Printed headings: "Proof of the Theorem (Part B)" (677), "Acknowledgment" and "Bibliography" (684). Bibliography: fourteen entries, [1] to [3] on 684 and [4] to [14] on 685; the entries on 684 match the note, and those on 685 match the text layer.

Corrected: the count line said 30 rows (10 numbered, 20 unnumbered). The table holds 29 rows (10 numbered, 19 unnumbered). The page log has a line for every page from 96 to 109.

Checked against the page image, no change needed: (4.2) to (4.9), including the j and r cases; (4.10) and (4.11); the special case u(r) = e^(-μr)/(2μ); the η and σ² expansions and the Jacobian; integrals (i) to (iii); the Φ expansions for j = 1 and j = 2; the Green's formula; w1 and w2; the norm |||v|||_{0,γ*}; the Part A result v(P) = -(1 + κ_P/(2μ))ψ_P/μ + |||v|||_{2,γ*} O(1/μ³); dv/ds = -ψ'_P/μ + |||v|||_{2,γ*} O(1/μ²). Parameters: 1/4 ≤ η²/σ² ≤ 4; 1/2 ≤ η/(s_Q - s_P) ≤ 2; γ_k uses 4kδ; δ ≤ ¼Λ_γ; 1/R ≤ μ/2. Figure and simulation statements: none on these pages.

Added, transcribed from the page image. No existing row was wrong, so none was edited.

| Printed | Display | PDF |
|---|---|---|
| 676 | Tail of the unit-density integral over J = (-∞, ∞) minus (η-, η+): abs(∫_J K0(μR) dη_Q) ≤ 4∫_{2δ}^∞ K0(μR) dR ≤ e^(-2μδ) O(1/μ) ≤ k_γ² e^(-μr) O(1/μ³), using abs(η±) ≥ 2δ (Lemma 2) | 100 |
| 676 | Tail of K0 η: the full-line integral is zero (η odd, K0 even), so abs(∫_J K0(μR) η dη) ≤ 2∫_{2δ}^∞ K0 η dη ≤ 2∫_{2δ}^∞ K0 R dR ≤ (μδ)^(1/2) e^(-2μδ) O(1/μ²) ≤ k_γ e^(-μr) O(1/μ³) | 100 |
| 676 | Tail of K0 times the absolute value of η: ∫_J K0 abs(η) dη ≤ 2∫_0^∞ K0 η dη ≤ max(1, √(μr)) e^(-μr) O(1/μ²); ∫_J K0 η² dη ≤ (1 + μr) e^(-μr) O(1/μ³), by the special case | 100 |
| 677 | abs(w1) = ‖ψ‖_{0,1,∂Ω} O(1/μ³) / (μ³|∂Ω|⁶), from (4.11) | 101 |
| 677 | dw1/ds = -(1/π) ∫_{∂Ω-N_P} d/dR K0(μR) (∂R/∂s_P) ψ ds_Q; abs(dw1/ds_P) = ‖ψ‖_{0,1,∂Ω} O(1/μ²) / (μ³|∂Ω|⁶), with abs(∂R/∂s_P) ≤ 1 | 101 |
| 677 | abs(w2) = ‖v‖_{0,1,∂Ω} O(1/μ²) / (μ³|∂Ω|⁶) = ‖v‖_{0,∞,∂Ω} O(1/μ³) / (μ|∂Ω|⁴) | 101 |
| 677 | dw2/ds = (1/π) ∫_{∂Ω-N_P} [d²/dR² K0(μR) (∂R/∂s_P)(∂R/∂n_Q) + d/dR K0(μR) ∂/∂s_P(∂R/∂n_Q)] v(Q) ds_Q | 101 |
| 678 | abs(dw2/ds) = ‖v‖_{0,∞,∂Ω} O(1/μ²) / (μ|∂Ω|⁴), with abs(∂R/∂s_P ∂R/∂n_Q) ≤ 1 and abs(∂/∂s_P ∂R/∂n_Q) ≤ 1/R ≤ μ/2 | 102 |
| 679 | v1(P) = ‖ψ‖_{0,∞,N_P} O(1/μ) = -ψ_P/μ + C^ψ_{1,γ*} O(1/μ²) = -ψ_P/μ + C^ψ_{2,γ*} O(1/μ³), from (4.1) | 103 |
| 679 | ∂v1/∂s = (1/π)[K0(μR*) ψ(Q)] from Q- to Q+ - (1/π) ∫ K0(μR*) (dψ/ds_Q) ds_Q + (1/2π) ∫ 𝓛K0(μR*) ∂_σ(R*)² ψ(Q) ds_Q, with R* = distance from P* to Q and 𝓛 = -(1/R) d/dR; ∂_σ(R*)² = [r O(σ²) + O(σ³)] k²_γ* | 103 |
| 680 | dv1/ds = C^ψ_{1,γ*} O(1/μ) = -(1/μ) ψ'_P + C^ψ_{2,γ*} O(1/μ²) | 104 |
| 680 | For P on γ3: v(P) = w1 + w2 + v1 + v2 = [‖ψ‖_{0,∞,γ*} + k_γ* ‖v‖_{0,∞,∂Ω} + ‖ψ‖_{0,1,∂Ω} / (μ⁵|∂Ω|⁶)] O(1/μ) | 104 |
| 680 | For P on γ1: v2(P) = k_γ* ‖v‖_{0,γ*} O(1/μ²), and v(P) = -ψ(P)/μ + ‖v‖_{1,γ*} O(1/μ²). On γ2 the page gives v2(P) = v(P) = ‖v‖_{0,γ*} O(1/μ) | 104 |
| 681 | v2(P) = -(κ_P/(2μ²)) ψ_P + ‖v‖_{2,γ*} O(1/μ³), for P on γ | 105 |
| 682 to 683 | dv2/ds = -(1/π) (d/ds) ∫_{N_P} 𝓛K0(μR) R (∂R/∂n_Q) (-ψ(Q)/μ + u(Q)) ds_Q, split into a ψ part bounded by k²_γ* ‖ψ‖_{0,∞,γ*} O(1/μ²) (by (4.3) and (4.6)), a ψ' part bounded by k_γ* ‖ψ'‖_{0,∞,γ*} O(1/μ²), and a u part bounded by k_γ* ‖v‖_{1,γ*} O(1/μ²) | 106, 107 |
| 684 | dv2/ds(P) = ‖v‖_{2,γ*} O(1/μ²) | 108 |

With the 29 rows above, the table now has 45 rows: ten numbered and 35 unnumbered displays. Not transcribed: the intermediate lines of the divergent-integral method on 678 (the note's description of it stands), and the interior steps of the dv2/ds expansion on 682 and 683 beyond the bounds listed above.

Page log, printed 676 (PDF 100): the page does contain displays, the four tail integrals in the rows above. "No numbered equations" stays true.
