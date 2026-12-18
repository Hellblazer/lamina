Codex's two regrade verdicts for r093-05-w2a-det round 1 (2026-12-18), as returned. The second run is the paired
grading; round-1-grade.md, "Limits of this regrade", says why there are two.

# Second run (thread 01a28699-6746-70b1-87b6-3e9fbd2d599c)

# Blind verdict — A

**r093-05 · r093-05-w2a-det · round 1**

All three RDR-106 item 8 conditions pass on the supplied documentary evidence. The grade applies to the registered default-reading result, with the numerical sensitivity qualification retained. Independent verification of session ownership remains unavailable.

## 1. Grade conditions

| Condition | Verdict | Evidence |
|---|---|---|
| 1. Registration passes the registration test | **PASS** | Registration, four exported versions, `registration-history/provenance.tsv`, coordinator’s strict-ancestry report, and matching round-1 commitment. |
| 2. Approved test in section 2 | **PASS** | Section 2 explicitly approves `w2a-det`. Section 1 specifies one candidate, distinct seeded trials, the stated null, sample size, power and error allocation. |
| 3. Passed confirmation with audit-role run record | **PASS** | `round-1.md`, `round-1-lab-remote.log`, `round-1.tsv` and `vault.tsv` agree. The named audit session differs from the registered producer. Actual session independence is unverified. |

### Registration history

I recomputed SHA-256 over each exported file and compared successive versions byte-for-byte.

| Version | Bytes | SHA-256 prefix | Newly appended section |
|---|---:|---|---|
| 1 | 1,212 | `766453101f90` | Producer |
| 2 | 1,473 | `5cb677ba512b` | Audit approval |
| 3 | 1,551 | `8d2458c97349` | Scorer |
| 4 | 1,671 | `17fe73da4e57` | Round 1 |

All four complete hashes match `provenance.tsv`. All three prefix comparisons pass. Version 4 is byte-identical to the supplied registration.

The coordinator reports that commits `ca50a32`, `134e4f6` and `17570dd` are strict ancestors of `3112c0f`, with no results-path files at the first three commits and the first result added at the fourth. This satisfies the supplied ancestry evidence. I could independently verify the snapshots, but could not independently establish the Git graph or completeness of the exported history.

The revealed 256-bit seed, hashed as its ASCII hexadecimal representation without a newline, produces exactly the section-2 commitment:

`0113e64a4c9ad337b7be75d60f4f68baaa1cee5fed90b2ea978e94c4441b8e3c`

Only round 1 is recorded, within \(K=2\). No round-2 seed is disclosed.

## 2. Independent statistical recomputation

The result TSV contains 100 passes in 100 trials. Under the registered null, the maximum upper-tail probability occurs at \(p=0.90\).

\[
P(X\ge100\mid n=100,p=0.90)
=0.90^{100}
=\mathbf{0.0000265613988875875}.
\]

This is below \(\alpha/K=0.05/2=0.025\). The ledger’s rounded \(2.7\times10^{-5}\) is correct.

I also checked the registered cutoff and power.

| Calculation | Recomputed |
|---|---:|
| Null tail at 95 passes | 0.05757689 |
| Null tail at 96 passes | 0.02371108 |
| Power at \(p=.97\) | 0.817855 |
| Power at \(p=.99\) | 0.996568 |

The registered threshold of 96 and rounded powers are correct. There is one registered candidate, so no subset-selection correction is required.

## 3. Draw and vault reconciliation

- The reserved interval 1,000,000–1,000,999 contains 1,000 positions, exceeding the required \(4\times2\times100=800\).
- All 100 confirmation positions are distinct and reserved. Their observed range is 1,000,017–1,000,987.
- The ordered position sequence agrees exactly across the run record, lab invocation, result TSV and confirmation vault entries.
- Every TSV word equals `position % 2`, giving 46 word-0 and 54 word-1 trials.
- The vault contains 400 distinct W2DET exploration positions, exactly 0–399, and 100 matching confirmation entries. There is no recorded overlap. The other 11 vault rows concern a different study.
- The confirmation registration, generator, derivation, session and nonapplicable item-set fields agree with the record.
- The lab log invokes `CartwordConfirm` with the recorded positions and output path, reports 100/100 and exits successfully.

The supplied `CartwordCapability.java` and `CartwordConfirm.java` support the registered stream derivation, deterministic noise, production setting D, LEAD readout, restoration and ordered-perception requirements. The scorer's rule includes rival silence and ordered perception, which make the operational success criterion stricter than the abbreviated claim.

Distinct stream positions support the registered sampling model. The packet cannot independently establish stochastic independence, absence of unrecorded exploration, or the precise selection algorithm mapping the revealed seed to the 100 positions.

## 4. Second-reading objection and paired bias

I recomputed all 600 rows of `docs/cartword/tie-check/tie-check.tsv`. Each of the four conditions covers exactly positions 0–149 with the expected word parity.

| Relative bias | Passes | Rate | Failed positions |
|---|---:|---:|---|
| 0 | 150/150 | 100% | None |
| +1e-7 | 149/150 | 99.33% | 45 |
| −1e-7 | 150/150 | 100% | None |
| +1e-6 | 147/150 | 98% | 42, 45, 137 |

**One paired winner-or-pass change out of 150.** At position 45, word 1, the negative bias yields a pass with winner 6 and margin 0.7640598. The positive bias yields a failure with winner −1 and margin NA. Both fields change on the same trial. There are zero observed switches between two qualifying rival winners.

The zero-bias minimum margin is 0.73270625 and median is 0.7575131, consistent with `RESULT.md`.

All three numerical expectations in `EXPECT.md` hold.

- **E1 passes** with 1 changed pair against a maximum of 5.
- **E2 passes** with 149 against a required count greater than 135.
- **E3 passes** with 147 against a required count below 150.

The second reading at `docs/ledger/README.md:320` raises a substantive concern. The paired evidence materially weakens its proposed explanation of widespread rounding-decided restoration. The observed pass rate survives the specified rounding-scale adverse perturbation, and the only changed trial loses its qualifying sample.

The evidence does establish individual sensitivity. It cannot rule out an earlier near-tie during commitment, identify rounding as the precise causal mechanism, or demonstrate robustness to altered summation order, batching or step size.

These are **exploratory sensitivity results** on already explored positions. They contribute no additional reserved confirmation draws. The earlier 43/50 result at \(10^{-6}\) concerns a different trial set and timing according to `RESULT.md`. Its underlying data are absent, so I cannot independently reconcile its magnitude with 147/150.

I do not sustain the second reading’s proposed E for the current scoped claim.

## 5. Claim wording

**Acceptable with the existing qualification.** The ledger specifies reading D, a success proportion above 90%, and separates exploration from reserved confirmation. Its numerical claim is supported.

“Restores the word” should be understood as the registered W2a operational criterion. The evidence does not establish general restoration across arithmetic implementations or noise models.

I would prefer the following wording for precision.

> At default reading D, deterministic middle-item noise meets the registered W2a restoration and ordered-perception criterion in more than 90% of trials, with 100/100 reserved trials passing under the pinned arithmetic.

The existing statement that the pass “rests on bit-identical arithmetic” is stronger than the paired diagnostic establishes. Sensitivity to asymmetry is supported. Necessity of bit-identical arithmetic is not established.

## 6. Numbered defects and grade consequences

| # | Defect or limitation | Changes grade? |
|---|---|---|
| 1 | The run record names an audit session but supplies no transcript reference. Exploration sessions are recorded as `unknown`. Independent user initiation, ownership and separation cannot be authenticated. | **No on the supplied record.** Demonstrated role nonseparation would invalidate condition 3 and cap the grade at B. |
| 2 | Strict ancestry and first-result status depend on the coordinator’s Git observations. The exported versions establish content and prefix integrity independently. | **No.** Contrary ancestry evidence would invalidate condition 1. |
| 3 | The seed commitment matches, but the selection algorithm and contemporaneous seed custody are undocumented in this packet. | **No.** The prescribed commitment check passes. Selection provenance remains incomplete. |
| 4 | The log does not independently authenticate the executed source tree against both pinned commits or establish the effective runtime properties. | **No.** The recorded pins, invocation, scorer and results are consistent. |
| 5 | The supplied pinned capability source lacks the later tie harness’s `eps`, `firstLeaderWithFinal` and `firstLeadMargin` fields. The diagnostic’s instrumented implementation, control comparison and pre-data amendment timing cannot be fully audited from these files. | **No.** The exploratory TSV calculations remain independently checkable. |
| 6 | The arithmetic-dependence wording overstates what the paired diagnostic establishes. The older bias measurements cannot be independently reconstructed here. | **No** for the registered D result. A general numerical-robustness claim would be unsupported. |
| 7 | The ledger row does not explicitly enumerate configurations tried and written up as RDR-106 item 3 requests. The registration and result establish one of one. | **No.** Reporting omission outside the three item-8 gates. |

## 7. Least-trusted link and cheapest check

**Least-trusted link — audit-session independence.** The statistical result and draw reconciliation are strong. The documentary chain identifying who approved, selected and executed the confirmation is weaker.

The cheapest check is a coordinator-side read-only comparison of the original session identifiers and launch provenance for the producer, registration approver and confirmation operator, linked to the recorded lab invocation. This requires no experiment rerun. A documented seed-selection algorithm would separately allow deterministic verification of the ordered draw list.

## Disclosure

I saw no previous grader verdict. I saw the expressly disclosed second-reading E objection, the conditional grading interpretations in `EXPECT.md`, and the authors’ interpretation in `RESULT.md`. I treated those as arguments to evaluate independently.

I used only the supplied evidence, performed read-only recomputations, and neither reran experiments nor wrote files.

**Final blind grade: A. Conditions 1–3 PASS, PASS, PASS.** This is an evidence-grade recommendation to the coordinator, with the provenance limits above. It makes no ledger change.

# First run (thread 01a28696-b249-70b2-b57b-6d6704f193d2)

# Blind verdict — r093-05, round 1

**Grade B.** The registered numerical result is convincing, and the paired-bias evidence substantially answers the substantive objection. The supplied packet cannot establish every prerequisite for A under RDR-106 item 8.

I grade the evidence available in this packet. This is a recommendation to the coordinator, with no ledger change.

## 1. Grade conditions

| Condition | Verdict | Evidence |
|---|---|---|
| 1. Registration passes the registration test | **FAIL — insufficient evidence** | `docs/ledger/registrations/r093-05-w2a-det.md` has the required sections in order, one candidate, adequate reserve, two commitments and one round. The round-1 commitment matches. However, RDR-106 Phase 1 Step 1 also requires append-only history and strict commit precedence before results. Neither is verifiable from this snapshot. |
| 2. Approved test in section 2 | **PASS** | Section 2 explicitly approves `w2a-det`. The registered one-sided count test, null, sampling unit, round allocation and power are coherent with RDR-106 items 4 and 7. |
| 3. Passed confirmation with audit-role run record | **PASS — documentary evidence** | `docs/ledger/confirmations/r093-05-w2a-det/round-1.md`, its lab log, the result TSV and vault agree. The record names the audit role and contains the required fields. Independent session ownership remains unverified. |

Condition 1 fails **as an evidentiary requirement**. I found no affirmative evidence of retrospective registration or altered registration history. Item 8 nevertheless requires all three conditions for A.

## 2. Independent confirmation calculation

I counted the data rows in `docs/cartword/confirm-w2a-det/round-1.tsv`, excluding its summary.

- 100 distinct positions, 100 passes.
- Every word identifier equals the position modulo two.
- One registered configuration, \(K=2\), decision-level \(\alpha=0.05\), round-level \(\alpha/K=0.025\).

For the composite null \(p\leq0.90\), the largest upper-tail probability occurs at \(p=0.90\).

\[
P_{0.90}(X\ge100)
=\binom{100}{100}0.9^{100}
=\boxed{0.00002656139888758754}.
\]

**The registered test passes.** The ledger's \(2.7\times10^{-5}\) is correctly rounded.

Independent checks of the registered design also agree.

| Calculation | Recomputed probability |
|---|---:|
| \(P_{.90}(X\ge95)\) | 0.05757689 |
| \(P_{.90}(X\ge96)\) | 0.02371108 |
| Power at \(p=.97\) | 0.81785481 |
| Power at \(p=.99\) | 0.99656768 |

Thus 96 is the correct minimum passing count. The registered power figures are correctly rounded. There is no reported candidate subset requiring BY adjustment.

### Reserve and vault reconciliation

The registered `CartwordCapability.seedFor` / `W2DET` reserve contains positions 1,000,000–1,000,999 inclusive. Its 1,000 positions exceed the required \(4Kn=800\).

I independently compared the ordered position lists.

| Record | Finding |
|---|---|
| Round-1 run record | 100 unique positions |
| Lab-remote command | Exact ordered match |
| Confirmation TSV | Exact ordered match |
| Vault confirmation rows | Exact ordered match |

The sampled minimum is 1,000,017 and maximum 1,000,987. All positions are reserved. The vault contains exactly 400 W2DET exploration positions, 0–399, with no overlap. All 100 confirmation entries carry the correct registration and audit-session label. Item-set exclusions are inapplicable.

SHA-256 over the revealed seed's literal hexadecimal text, without a newline, gives

`0113e64a4c9ad337b7be75d60f4f68baaa1cee5fed90b2ea978e94c4441b8e3c`

This exactly matches section 2. Round 2 remains unrevealed in the supplied records. The lab log reports the expected scorer, 100 passes and `exit=0`.

The commitment check establishes consistency between the disclosed seed and hash. The packet supplies no independently checkable selection procedure connecting that seed to the ordered positions.

## 3. Second reading and paired-bias evidence

I treated `docs/ledger/README.md:320` as a substantive objection and evaluated it against `docs/cartword/tie-check/EXPECT.md`, `RESULT.md`, the harness and the raw TSV.

The TSV contains 600 observations, with exactly one observation for each of the 150 positions at each bias.

| Bias | Recomputed passes | Rate | Failed positions |
|---|---:|---:|---|
| 0 | 150/150 | 100% | None |
| +1e-7, rival | 149/150 | 99.33% | 45 |
| −1e-7, own word | 150/150 | 100% | None |
| +1e-6, rival | 147/150 | 98% | 42, 45, 137 |

### Paired changes

Comparing the two \(10^{-7}\) signs by position gives:

- Winner changes, **1/150**.
- Pass changes, **1/150**.
- Winner-or-pass changes, **1/150**.
- Changes between two actual winning chunks, **0/150**.

Both changes occur at position 45, word 1. Under the favorable sign, chunk 6 leads with margin 0.7640598 and the trial passes. Under the adverse sign, the winner is `-1`, the margin is `NA`, and the trial fails. There is no qualifying sample.

The zero-bias minimum recorded margin is 0.73270625.

The numerical control and all three expectations hold.

| Expectation | Finding |
|---|---|
| E1, at most five affected pairs | PASS — 1 |
| E2, more than 135 adverse-sign passes | PASS — 149 |
| E3, fewer than 150 passes at +1e-6 | PASS — 147 |

The separate assertion that the control vector equals an independently evaluated `CartwordConfirm` vector on those same positions cannot be checked directly from the supplied outputs. The two Java files do show matching pass predicates.

### Effect on the objection

**I do not sustain the second reading's E assessment for the scoped count claim.** Its proposed paired test finds one sensitive trial and no switches between rival qualifying winners. The adverse rounding-sized perturbation leaves the observed pass rate well above 90%.

There are important limits.

- These are exploration positions 0–149, already included in the vault's exploration range. They contribute no additional reserved confirmation draws.
- The diagnostic measures the first qualifying sample. It does not measure the earlier commitment margin or directly establish that floating-point rounding caused the affected trial.
- The perturbation covers one input asymmetry at one production step size. It does not establish invariance to changed summation order, batching, SIMD or other arithmetic changes.
- The earlier 43/50 and 2/50 figures cannot be independently reproduced from this packet. The new 147/150 at \(10^{-6}\) comes from a different reported trial design.

The evidence supports a high pass rate under the tested arithmetic and weakens the proposal that the overall result is a rounding-scale winner-selection artifact. It leaves broader numerical robustness open.

## 4. Claim wording

**Acceptable as a scoped operational claim, with a recommended qualification.**

The ledger identifies reading D, separates exploration from confirmation, reports the correct null and probability, and expressly warns about arithmetic sensitivity. The supplied `CartwordConfirm.java` scores `restored(...) && perceivedInOrder(...)`, consistent with the registered operational interpretation.

I would prefer the following wording.

> At default reading D with the tested production arithmetic, deterministic middle-item noise satisfies the W2a word-restoration and ordered-perception criterion in more than 90% of trials. All 100 reserved draws passed the registered one-sided test against \(p\le0.90\) (\(P=2.6561\times10^{-5}\)). All 150 exploratory trials also passed.

The evidence does not establish a general restoration mechanism or arithmetic-independent robustness. The ledger's weakest-link statement that the pass *rests on* bit-identical arithmetic is stronger causally than the supplied paired evidence establishes.

## 5. Numbered defects

| # | Defect or evidentiary gap | Changes grade? |
|---|---|---|
| 1 | Append-only registration history and strict registration-before-results ancestry are unverified. | **Yes.** Prevents A under item 8 on this packet. |
| 2 | The original run record has no transcript reference. Its session label differs from the registered producer label, but exploration sessions are recorded as `unknown`. Separate user initiation, actual operator identity, absence of producer delegation and seed secrecy cannot be independently established. | **Potentially.** The documentary record passes condition 3. Actual violation of item 7 would independently preclude A. |
| 3 | The seed-to-position selection algorithm and independent proof of seed generation are absent. | **No additional downgrade.** Commitment and position consistency pass. Random selection provenance remains conditional. |
| 4 | `configs_tried` and `configs_written` are blank in `ledger.tsv`, despite RDR-106 item 3 and the registration identifying one configuration. | **No.** Reporting defect. The supplied registration supports one tried and one reported registered configuration. |
| 5 | The packet omits the underlying `CartwordCapability` implementation, original capability evidence and independent test outputs. Consequently, the complete scorer semantics, historical bias counts and original exploration provenance cannot be independently reconstructed. | **No additional downgrade.** Limits methodological verification. |
| 6 | The bias diagnostic cannot identify an earlier commitment tie or demonstrate causal dependence on rounding. Its expectation chronology is also asserted rather than independently established here. | **No.** Limits the interpretation of the exploratory diagnostic. |

## 6. Least-trusted link and cheapest check

**Least-trusted link:** the independence and chronology of the confirmation process. The numerical calculation is straightforward and internally consistent. The documentary chain depends on role labels and historical facts unavailable in this packet.

The cheapest check for the decisive grade gap is an independently authenticated result of the RDR-106 registration-history test covering append-only versions and strict ancestry of sections 1–3 relative to the first result commit. For session ownership, obtain a contemporaneous audit-session launch and run attestation linking the named user-started session to this exact lab command and output. A documented deterministic seed-selection procedure would also permit independent reconciliation of the revealed seed with the selected positions.

No experiment rerun is needed for those checks.

## 7. Blindness disclosure

I saw the expressly disclosed E critique at README line 320 and its discussion in the tie-check documents. I treated it as an argument to evaluate. I saw **no earlier grading verdict for r093-05**, no other grader's decision and no grading file.

I used only the supplied evidence, performed read-only calculations, and did not inspect Git history, seek transcripts, rerun experiments or write files.

**Final recommendation: B, with the registered numerical confirmation passing and the substantive E objection substantially answered.** The remaining obstacle to A is independently establishing the required registration provenance.
