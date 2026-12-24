---
title: "STORE working memory on the kit"
id: RDR-107
type: Feature
status: closed
closed_date: 2026-12-24
priority: high
author: Constantine
reviewed-by: self
created: 2026-12-23
accepted_date: 2026-12-23
related_issues: []
---

# RDR-107: STORE working memory on the kit

> Revise during planning; lock at implementation.
> If wrong, abandon code and iterate RDR.
> Prose: see REGISTER.md beside this template. Write for a smart reader who
> may not know the jargon; define terms on first use; simplified, never
> simplistic.

## Problem Statement

Bradski, Carpenter and Grossberg (1994) describe a family of working-memory networks that they call STORE, for sustained temporal order recurrent. A working memory of this kind holds a list of items as activity levels: the first item stored ends up with a different activity from the last, and the pattern of levels records the order. The paper is "STORE working memory networks for storage and recall of arbitrary temporal sequences", Biological Cybernetics 71, 469-480. Its STORE 1 and STORE 2 equations are a two-population circuit: one population (F1) holds the activities of the items while they are presented, and a second (F2) copies them between items. The paper proves that, under these equations, the pattern of earlier activities keeps its shape when new items arrive (invariance), that the total activity approaches a fixed bound (normalization), and that the shape of the pattern, primacy or bowing or recency, depends on two numbers, the input strength A and the decay B.

The kit (lamina's set of reusable circuit parts, under `src/main/java/com/hellblazer/lamina/cortical/`) has every part these equations need, but no assembly that builds them. The paper is not yet a circuit in lamina. Its models are listed as unported in the crosswalk (`docs/research/corpus/lamina-crosswalk.md`, tumbler 1.12.271), and the build order for published ports ranks it fourth (`docs/research/corpus/build-order.md`). The reason it is next is the one the build order gives: it is the sequence-storage half of the direction the project has set (published circuits first, one kit that stores and recalls sequences), and its main results are closed-form, so a fidelity test can assert them.

Two terms are used throughout. The "shunting" form is a population whose drive is scaled by the room left below a ceiling and whose inhibition is scaled by the cell's distance above a floor; the kit writes it as `Kernels.shuntRate`. The "additive" form, which the paper's equations use, has no scaling of its drive by the cell's own activity; the kit writes it as the same equation with its drive coefficient e set to 0 (kit record K51).

### Enumerated gaps to close

#### Gap 1: No STORE 1 working memory on the kit

The paper's STORE 1 (eqs 1 to 3) is the minimal circuit: an input gate, an F1 population that takes the input and reads F2, and an F2 population that copies F1 between items. No class in `cortical` builds it. Its F1 rate is additive in its drive (e = 0), which is not the default shunting form that most of the kit uses, so a reader who builds it on the shunting default gets a different model. What breaks today is the ability to run the paper's order code as a lamina circuit and check its equations against the printed results. What the fix delivers is a `cortical.store` assembly that runs the printed equations and passes the analytic checks in Gap 3.

#### Gap 2: No decay term and no bow rule in a kit circuit

STORE 2 (eq 7) adds a decay term -B x_i to the F1 equation and keeps the F2 equation. The decay sets how strongly the pattern bows: with B above 0, the first position whose total activity reaches 1 - B is the position at which the pattern turns from falling to rising (eq 23). Today nothing in the kit states that rule or tests it. The fix delivers STORE 2 as a parameter of the same assembly (B = 0 is STORE 1) and a test of the bow rule on the paper's own input-strength and decay grid.

#### Gap 3: No analytic fidelity targets for a working-memory order code

The paper's claims that matter to a builder are closed-form or near closed-form: the asymptote of the total activity (eq 6), the invariance of the ratios of earlier activities (eq 11), and the bow rule (eq 23). The kit has tests of other published circuits (`Kg14FieldHandTest`, `Kg14PrintedTargetsTest`, RDR-105's fidelity tests), but nothing that asserts these three. Without a declared target, a faithful build and an unfaithful one would look the same. The fix delivers the three targets, each with its tolerance and falsifier, declared in this RDR before any run.

## Relationship to Prior RDRs

Scan: I searched the RDR list by title for the words working memory, store, list, sequence, shunt and inhibition, and grepped `docs/rdr` for "STORE". RDR-105 was read in full. RDR-099, RDR-102, RDR-103 and RDR-094 were checked by their title and by the lines that mention STORE; they were not read in full.

| Prior RDR | Relationship | What it means for this one |
| --- | --- | --- |
| RDR-105 (additive inhibition on a shunted cell) | Precedent | Its Rule F1 folds an additive printed term into a signed drive and an equal shunted inhibition. STORE 1 does not need F1: its eq 2 is additive in its drive, and the kit's e = 0 form already writes it (`Shunt` javadoc, K51). Its fidelity pattern (build the printed cell on the unchanged kit, check against the analytic equilibrium at a stated tolerance) is the pattern used here. |
| RDR-094 (LIST PARSE on the kit) and RDR-095 (LAMINART on the kit) | Precedent | They established that a published circuit is assembled from `Layer4`, `Layer6` and `Layer23` and read from the kit's own `CorticalModule`, with no new kernel. |
| RDR-099 (list chunk learning) | Adjacent, read by title and STORE lines | It names KG14's item working memory "STORE 2" (its eqs 1 to 3). That is KG14's own label, not the paper's. This RDR keeps the paper's numbering and says so in the code. |
| RDR-102 (list store and recall) and RDR-103 (laminar resonance between list chunks and working memory) | Adjacent, read by title | RDR-103 states that KG14's x is the paper-shaped item activity (its eq 2, a `Layer4`) and y is its copy (its eq 3, a `Layer6`). This RDR builds the same two populations as the paper's STORE 1 and reuses the same role classes. The masking field and the chunk layer are outside its scope. |

## Context

### Background

The project direction is published circuits first, toward one kit that sees, stores and recalls sequences. The build order (`docs/research/corpus/build-order.md`, row 4) puts STORE next after the three rechecks of shipped circuits. The paper's equations were read from the page-checked note `docs/research/corpus/notes/1.12.271.md`, whose later audits overrode its earlier sections; the structured record is `docs/research/corpus/records/1.12.271.json`, and the port-distance result is `docs/research/corpus/ports/1.12.271.json`.

KG14 (Kazerounian and Grossberg 2014) already builds the paper's STORE 1 and STORE 2 populations as its item working memory. Its X population is a `Layer4` with an additive shunt, and its Y population is a `Layer6` with the same shunt, both gated by the input total. It is built in `Kg14Circuit`, lines 188 to 199. That is the key fact for this RDR: the STORE circuit is the KG14 lower area without the Z gate, the weights and the chunk layer. The paper's equations are the ones KG14 cites for its own eqs 2 and 3, and the `Shunt` javadoc says the same.

### Technical Environment

The kit is one Java 25 library built with Maven through `./mvnw`. The shunting equation is `Kernels.shuntRate` (`kernel/Kernels.java`). Populations are role classes that implement `layer/Layer`: `Layer4`, `Layer6`, `Layer23`, and `EquilibriumLayer` for held populations. Each integrated role takes a `Shunt` record (decay, ceiling, floor, time scale, e), term lists for drive and inhibition, and a `RateGate` (kit record K5) that multiplies the whole rate by `bias + slope * total`. The module `CorticalModule` runs phase A (the scalar reductions, `Total`) and then phase B (each layer's explicit Euler step). A circuit steps its modules through `module/AreaPair`, which joins a lower and an upper module (`Kg14Circuit` lines 233 and 281). The default test run has the `RateCheck` guard on (RDR-105 cites `pom.xml` line 87; this draft did not re-read it).

## Research Findings

### Investigation

Source read in this draft, with the file and symbol each claim rests on:

- `kernel/Kernels.java`, `shuntRate`: the body is `-decay * x + (ceiling - e * x) * p - (x + floor) * q`. With e = 0 and ceiling 1 this is `P - (x + floor) Q` after the decay term.
- `layer/Shunt.java`, record `Shunt`: e must be 0 or 1 (the constructor throws otherwise). e = 0 is therefore a valid setting, not a new one.
- `pathway/RateGate.java`, record `RateGate(Source total, float bias, float slope)`: the gate is `bias + slope * total[offset + b]`, applied to the whole rate after the time scale. `RateGate.none` is factor 1.
- `pathway/Total.java`, record `Total(Term[] terms, int cells, int out)`: a phase-A reduction into scratch, one value per batch member. It is not itself a term.
- `pathway/OffSurround.java` and `pathway/Surround.java`: `Surround.eval` returns `coef * (total[totalOff + b] - own)`, where `own` is the sum of the listed terms at the cell. With an empty term list, `own` is 0 and the surround is `coef * total`, the full sum over every cell including the target.
- `layer/Layer4.java`, `layer/Layer6.java`, `layer/Layer23.java`: each takes a `RateGate` and a `Shunt`, and each computes `g * (Kernels.shuntRate(x, decay, ceiling, floor, e, p, q) / scale)`. Layer4 takes its inhibition as one `OffSurround` (`Surround`). Layer6 takes modulatory terms and an `OffSurround[]`. Layer23 takes a `Term[]` inhibition list.
- `kg14/Kg14Circuit.java`, lines 188 to 199: X is `new Layer4(xAt * B, n, new Shunt(Kg14Params.X_DECAY, 1f, 0f, 1f, 0f), drives {Linear(X_INPUT, input), Linear(1, y)}, new OffSurround(1f, scratch(S_XTOT * B), new Term[0]), ..., new RateGate(scratch(S_ITOT * B), 0f, 1f))`. Y is `new Layer6(yAt * B, n, new Shunt(Kg14Params.Y_RATE, 1f, 0f, 1f, 0f), {Linear(Y_RATE, x)}, ..., new RateGate(scratch(S_ITOT * B), 1f, -1f))`. The totals are at lines 200 to 203: `Total({Linear(1, input)}, n, S_ITOT)` and `Total({Linear(1, x)}, n, S_XTOT)`.
- `laminart/LaminartFrontEnd.java` line 254 and `laminart/LaminartCircuit.java` line 345, and the `listparse` and `cartword` circuits, all pass `RateGate.none` or a real gate to every integrated role.

Verified against source (not against the paper): every kit claim in Key Discoveries below.

Paper equations: eqs (1) to (4), (6), (7), (9), (11), (16) and (23) were viewed on the page (record below). Anything from pages 475 to 480 is from the page-checked note.

Page views. Journal pages 472 to 474 (PDF pages 4 to 6) were viewed on 2026-12-23, after the first draft, by reading the file in place (DEVONthink record 1F05B518-6F8C-4020-B511-40EE0FF79EDD). They confirm, as printed: eq (1) with the lower bound `alpha_i - t_i`; eqs (2), (3) and (4); the initial state `x_i(0) = y_i(0) = 0`; eq (6); eq (7); eqs (9), (11), (16) and (23); and the sentence that a typical STORE 1 simulation drew input durations between 10 and 40 with the times between input ends, t_i - t_(i-1), set to 50. Fig. 3a labels the STORE 0 bow "position 4" at A = 0.3 with alpha = beta = 0.75. Fig. 4 marks a bow position under each panel with an arrow, and with a digit on the A = 0.3 and A = 0.09 rows (Key Discovery 9). Pages 475 to 480 were not viewed; anything cited from them rests on the note.

#### Dependency Source Verification

| Dependency | Source Searched? | Key Findings |
| --- | --- | --- |
| `cortical.kernel.Kernels.shuntRate` | Yes | Form is `-decay x + (ceiling - e x) P - (x + floor) Q`; e in {0, 1} through `Shunt`. |
| `cortical.pathway.OffSurround` and `Surround` | Yes | Empty term list gives the full total as `coef * total`. |
| `cortical.pathway.RateGate` | Yes | Gate is `bias + slope * total`, applied to the whole rate; `none` is factor 1. |
| `cortical.layer.Layer4`, `Layer6` | Yes | Each takes `Shunt`, term lists, a surround or modulatory list, and a `RateGate`. |
| `cortical.module.CorticalModule`, `AreaPair` | Partly (usage in `Kg14Circuit` only) | Phase A computes totals, phase B steps layers; a circuit steps through `AreaPair.step(input, dt)`; signatures taken from the KG14 call site. |

### Key Discoveries

Each finding carries its evidence basis: Verified (source read in this draft, or a spike), Documented (the paper's equations as recorded in the note, page views earlier), or Assumed (needs validation before implementation).

1. Verified (source). The equation of STORE 1 F1, `dx_i/dt = (A I_i + y_i - x_i x) I`, is `shuntRate` with decay 0, ceiling 1, floor 0, e = 0, drive P = A I_i + y_i and inhibition Q = x (the full total). Substituting: `P - x_i Q = A I_i + y_i - x_i x`. Q must be the full sum over every cell including i. `OffSurround` with a non-empty term list excludes the target cell's own terms, so it would drop the x_i^2 term. An `OffSurround` with an empty term list does not exclude anything, and `Kg14Circuit` line 190 uses exactly that form. The assessment this RDR was given said Q must come from `Total`; the correct statement is that `Total` writes the sum and an empty-list `OffSurround` reads it.

2. Verified (source). STORE 1 F2, `dy_i/dt = (x_i - y_i) I^c` with `I^c = 1 - I`, is a `Layer6` with decay 1, ceiling 1, floor 0, e = 0, drive `Linear(1, x_i)`, no inhibition, and `RateGate(total I, bias 1, slope -1)`. This is the form at `Kg14Circuit` lines 194 to 196 with the drive coefficient set to 1 in place of `Y_RATE`.

3. Verified (source). The input gates are `RateGate` objects. `I = sum_k I_k` is a `Total` of `Linear(1, Source.input(0))`, and F1 uses `RateGate(total I, 0, 1)`, so x moves only while an input is on. F2 uses `RateGate(total I, 1, -1)`, so y moves only between inputs. The same objects appear in `Kg14Circuit` lines 190 and 196.

4. Verified (source). The assessment given to this draft said the input gates are `RateGate` (true) and that "a new Layer role is needed" because `Layer4`, `Layer6` and `Layer23` have "fixed gates" (false). All three take a `RateGate` and a `Shunt` with e. No role kernel change and no new role is needed for STORE 1 or STORE 2. The `Layer4` javadoc calls the role "on-centre drives and an off-surround" (a laminar name). KG14 uses the same class for its item layer, so the name is a label, not a constraint.

5. Verified (source). STORE 0 (eq 4), `dx_i/dt = (A I_i + x_i - x_i x) I`, is the same `Layer4` with drives `{Linear(A, input), Linear(1, x_i)}` and the full-sum surround. It is one configuration with no F2 population. page_view: Bradski, Carpenter and Grossberg 1994 p. 472

6. Verified (page view, pp. 472 and 473). The equations above are the paper's equations (2), (3) and (4), printed on page 472, and (7), printed on page 473. page_view: Bradski, Carpenter and Grossberg 1994 p. 472

7. Verified (page view, p. 473). The asymptote of the total activity at B = 0 is `S = 0.5 [1 + (1 + 4A)^(1/2)]` (eq 6). Values at the paper's Fig. 4 input strengths: A = 1.1 gives S = 1.6619; A = 0.3 gives S = 1.2416; A = 0.09 gives S = 1.0831; A = 0.01 gives S = 1.0099. These follow from eq 6 by arithmetic in this draft, which was checked in a shell calculation. page_view: Bradski, Carpenter and Grossberg 1994 p. 473

8. Verified (page view, p. 474). Eq 11 says the earlier activities scale by a common factor `1/(x + B)` as new items arrive, so their ratios are preserved. Eq 16 is the iteration `S_i = 0.5[-B + (B^2 + 4(A + S_(i-1)))^(1/2)]`, with S_0 = 0, which the paper calls approximate. At B = 0 its fixed point is eq 6. page_view: Bradski, Carpenter and Grossberg 1994 p. 474

9. Verified (page view, p. 474). The bow is at the first position j with `S_j >= 1 - B`, for 0 <= B < 1; with B >= 1 the pattern is recency (eq 23). Fig. 4 prints the bow position of each panel: the A = 1.1 row is labelled recency; A = 0.3 reads 3, 2, 2 at B = 0, 0.35, 0.7; A = 0.09 reads 5, 5, 3; the A = 0.01 row is labelled primacy. The eq (16) recursion, computed in this draft, gives J = 1 at A = 1.1; 3, 2, 1 at A = 0.3; 5, 5, 3 at A = 0.09; and no bow within 7 items at A = 0.01. The two agree on eleven panels. At A = 0.3, B = 0.7 the recursion gives S_1 = 0.3, exactly 1 - B, so eq (23) read with its printed `>=` gives 1 where the figure prints 2. That panel is a tie: with S_1 = 1 - B, eqs (9) and (11) give x_1(t_2) = x_2(t_2), and neither position is a stable prediction (Step 6). Under the A = 1.1 panels the arrow sits at position 1 and under the A = 0.01 panels at position 7, both without a digit. The digits were read from the page image; the bar heights are not printed. page_view: Bradski, Carpenter and Grossberg 1994 p. 474

10. Verified (page view, p. 473, Fig. 3a). STORE 0 with alpha = beta = 0.75 and A = 0.3 shows a bow at position 4. Fig. 3b on the same page prints two more at A = 0.3: position 7 at alpha = 0.3, beta = 1.2, and position 2 at alpha = 1.2, beta = 0.3. They are not targets here. page_view: Bradski, Carpenter and Grossberg 1994 p. 473

11. Verified (page view, p. 472). The eq (1) lower bound is printed as `alpha_i - t_i`; the prose on the same page gives the presentation interval as `(t_i - alpha_i, t_i)`. The printed bound is a typo (OR-1). page_view: Bradski, Carpenter and Grossberg 1994 p. 472

12. Verified (source). `Shunt` allows e only 0 or 1, so the paper's additive form and the shunting form are both expressible. The paper's STORE 1 is the e = 0 form. Building it with e = 1 would give a different model with a different equilibrium, and eq 6 would not hold. page_view: Bradski, Carpenter and Grossberg 1994 p. 473

### Critical Assumptions

- [x] The paper's STORE 1 and STORE 2 equations (2, 3, 7) are as printed on pages 472 and 473, with the eq (1) bound resolved as in OR-1; **Status**: Verified (page view 2026-12-23); **Method**: page view; page_view: Bradski, Carpenter and Grossberg 1994 p. 472
- [x] `Kernels.shuntRate` with e = 0 and an empty-list `OffSurround` gives `P - x_i * (full total)` in the reals and in float32; **Status**: Verified; **Method**: Source Search (read `Kernels.java`, `Surround.java`); the float check is Step 2 of the plan
- [x] `RateGate` on `Layer4` and `Layer6` gates the whole rate, so `I` and `1 - I` give the paper's input gates; **Status**: Verified; **Method**: Source Search (`RateGate.java`, `Layer4.java`, `Layer6.java`; KG14 call site)
- [x] A fidelity test can assert the eq 6, eq 11 and eq 23 targets with the tolerances stated in Validation within a run of practical length; **Status**: Verified; **Method**: Spike (`StoreFidelityTest` asserts eq 6 and eq 11 and scores the Fig. 4 bow positions, 11 panels and one tie; the eq 23 prediction is printed beside them, as Step 6 declared); page_view: Bradski, Carpenter and Grossberg 1994 p. 473 and p. 474 (findings 7 to 9)
- [x] The Fig. 4 input durations (OR-3) let F1 and F2 relax within each input and interval, which the paper requires for its analysis; **Status**: Verified; **Method**: Spike (the relaxation check in Step 3 passes at every grid point; results in `docs/store/README.md`); page_view: Bradski, Carpenter and Grossberg 1994 p. 474 (finding 9, Fig. 4)

**Method definitions**:

- **Source Search**: API verified against dependency source code (standard method for libraries)
- **Spike**: Behavior verified by running code against a live service (for opaque services only)
- **Docs Only**: Based on documentation reading alone (insufficient for load-bearing assumptions)

## Proposed Solution

### Approach

Build STORE 1 and STORE 2 as a new assembly, `com.hellblazer.lamina.cortical.store`, from the existing parts and no new kernel, term, signal or role class. The F1 population is a `Layer4` and the F2 population is a `Layer6`, each with the e = 0 shunt. This is the same assembly as KG14's lower area, cut down to the paper's equations. STORE 0 is one more `Layer4` configuration and is included as one configuration (Phase 2, Step 7). STORE 3 is out of scope (see Trade-offs).

The fidelity targets are the three in Validation. Each is declared here, before any run, with its tolerance and its falsifier. A run that misses a target is recorded as a finding and reported. The tolerance is not widened after a miss without a new RDR revision.

### Technical Design

The paper's equations, term by term, with the kit piece that implements each.

Equation (1), the input. `I_i(t) = 1` while the input i is on, else 0. The input is an external buffer read through `Source.input(0)` with the cell-by-batch layout. The schedule (which input is on when) is built by the harness, not by a kit term. The bound is resolved by OR-1.

Equation (2), F1 for a cell i (STORE 1 and STORE 2 with B = 0):

`dx_i/dt = (A I_i + y_i - x_i x) I`

Kit mapping: `Layer4` at offset of x, with `Shunt(decay = 0, ceiling = 1, floor = 0, timeScale = 1, e = 0)`; drives `{Linear(A, Source.input(0)), Linear(1, Source.cur(y))}`; surround `OffSurround(1, Source.scratch(S_X), new Term[0])`, which gives Q = x total; gate `RateGate(Source.scratch(S_I), bias 0, slope 1)`. Here `S_X` is the scratch slot of `Total({Linear(1, Source.cur(x))}, n, S_X)` and `S_I` the scratch slot of `Total({Linear(1, Source.input(0))}, n, S_I)`.

Equation (7), F1 with decay (STORE 2): `dx_i/dt = (A I_i + y_i - x_i x - B x_i) I`. Kit mapping: the same `Layer4` with `decay = B`. The shunt's decay term gives `-B x_i`, and the gate multiplies it by I. STORE 1 is B = 0.

Equation (3), F2: `dy_i/dt = (x_i - y_i) I^c`, `I^c = 1 - I`. Kit mapping: `Layer6` at offset of y, with `Shunt(decay = 1, ceiling = 1, floor = 0, timeScale = 1, e = 0)`; drive `{Linear(1, Source.cur(x))}`; no surround and no modulatory list; gate `RateGate(Source.scratch(S_I), bias 1, slope -1)`. The rate is `(1 - I) * (x - y)`.

Equation (4), STORE 0 F1: `dx_i/dt = (A I_i + x_i - x_i x) I`. Kit mapping: the `Layer4` of equation (2) with drive `Linear(1, Source.cur(x))` in place of `Linear(1, Source.cur(y))` and no F2 population.

Equation (5), total activity: `S_i = sum_{k<=i} x_k(t_i)`. Not a kit term. The harness reads the state at the end of each input from the module's current slab, as the `CorticalModule.read` method provides.

Equation (6), asymptote at B = 0: an analytic oracle, not a term.

Equations (8) to (23): analytic consequences of (2), (3) and (7). They are the oracles of Validation. Eq (16) is an approximate predictor and is used only as stated there.

Initial conditions `x_i(0) = y_i(0) = 0`: the slab starts at zero.

The assembly has one class per circuit (`StoreCircuit`, a constructor from a `StoreParams` record), following the shape of `Kg14Circuit`. It is stepped as `Kg14Circuit` is, through `AreaPair.step(input, dt)`: F1 and F2 are the layers of the lower module, and the upper module carries no STORE population. A module with no layers already exists in the tree (`laminart/LaminartCircuit.java` line 254, paired in an `AreaPair`), and `AreaPair` takes a `Projection`, which `Kg14Circuit` passes empty. No kit method is changed. It must not branch on the circuit inside a role kernel. Its parameters are a record `StoreParams` with the fields A, B, alpha, beta, the item count, dt and the run length, and a provenance comment on each constant under the source rules below.

#### Open readings

An open reading (OR-n) is a choice the paper's page does not settle. Each is fixed here, before any run.

- OR-1, the eq (1) bound. The page prints `alpha_i - t_i < t < t_i`; the prose on the same page gives the interval `(t_i - alpha_i, t_i)`. The input i is on for `t_i - alpha_i < t < t_i`.
- OR-2, the integration. The paper prints no method or step. The run is the kit's explicit Euler step at dt = 0.01, with a halving check to 0.005 (Step 3).
- OR-3, the input timing. Fig. 4 prints no durations. The rule is the paper's own condition (p. 472): F1 relaxes within each input and F2 within each interval. alpha = beta = 50 is chosen because the slowest grid point, A = 0.01 with B = 0, is 1.3 percent short of its steady state at 25 and about 1e-4 short at 50 (research record 3, an integration outside the kit). Step 3 tests the condition at every grid point.
- OR-4, the run lengths. 7 items for the Fig. 4 grid, as the figure shows; 30 items for the eq (6) asymptote, read over items 20 to 30.
- OR-5, the simulated bow position. J is the first j in 1 to 6 with x_j < x_(j+1), both read at the end of input j + 1, or none. Away from a tie, when J is not none, this is the position of the smallest stored activity, which is what the paper calls the bow. J of none is the primacy pattern, where the figure's arrow sits at position 7.

**Code guidance**:

- Specify interfaces (function signatures, input/output types, error contracts), not class implementations.
- Mark every external API call as Verified (source search) or Assumed. The `Layer4`, `Layer6`, `Shunt`, `RateGate`, `Total`, `OffSurround` and `CorticalModule` calls above are Verified against the source read in this draft. The `CorticalModule` constructor argument order is Verified only from its call site in `Kg14Circuit`; the Step 1 compile checks it.
- State each measured value once, in Research Findings, and cite it here.
- The numeric literals in `cortical.store` must each carry a provenance comment on their line: `// eq N p. NN` for a printed equation at its page, `// Fig N p. NN` for a figure label, `// Table N p. NN` for a table value, `// OR-n` for an open reading in this RDR, or `// engineering: <reason>`. Literals 0 and 1 need none. The test `CorticalStructureTest` checks this on every line of the new package.
- The package must not write the shunting form `(a - b) *` or `(a + b) *` outside `Kernels.shuntRate`. The assembly uses `Shunt` and the roles; it writes no rate formula.

Illustrative pattern (a binding, not an implementation):

```text
// F1 population of STORE 1: drive A I + y, inhibition = full total of x, gate I
new Layer4(xAt * B, n, new Shunt(decay, 1f, 0f, 1f, 0f),
           new Term[] {new Linear(A, Source.input(0)), new Linear(1f, Source.cur(yAt * B))},
           new OffSurround(1f, Source.scratch(sX * B), new Term[0]),
           new Habituated[0], new RateGate(Source.scratch(sI * B), 0f, 1f));
```

### Existing Infrastructure Audit

| Proposed Component | Existing Module | Decision |
| --- | --- | --- |
| F1 population, equations (2), (4), (7) | `cortical.layer.Layer4` with `Shunt` e = 0 | Reuse: KG14's X population is the same construction (`Kg14Circuit` 188 to 191). |
| F2 population, equation (3) | `cortical.layer.Layer6` with `Shunt` e = 0 | Reuse: KG14's Y population (`Kg14Circuit` 194 to 196). |
| Full-sum inhibition Q | `cortical.pathway.OffSurround` with empty terms, over a `Total` | Reuse: as `Kg14Circuit` 190 and 202. |
| Input gates I and 1 - I | `cortical.pathway.RateGate` over a `Total` of the input | Reuse: as `Kg14Circuit` 190 and 196. |
| Module and stepping | `cortical.module.CorticalModule`, stepped through `cortical.module.AreaPair` | Reuse, no change. |
| Shunting form and e | `cortical.kernel.Kernels.shuntRate`, `cortical.layer.Shunt` | Reuse, no change. |
| The assembly | none for STORE | New package `cortical.store` (the only new source). |
| A new role kernel for STORE F1 or F2 | none | Rejected. See Alternative 2. |

### Decision Rationale

The paper's F1 and F2 are the KG14 lower area without the chunk layer, so the kit already has every part and the reuse is exact, not approximate. A new role would duplicate `Layer4` and `Layer6` for no gain, and would add a kit surface that the cARTWORD and KG14 tests do not cover. Building the model as a plain solver class would skip the kit's stepping, its gates and its guards, and would not match the ODE fidelity rule in CLAUDE.md, which asks for the published equation to be the production step. The assembly is the cheapest way to make the printed equations the code.

## Alternatives Considered

### Alternative 1: A plain solver class outside CorticalModule, as cortical.lightness does

**Description**: Write the paper's two populations as a standalone integrator over arrays, with its own Euler loop, without `CorticalModule` or the role classes.

**Pros**:

- No dependence on the module's buffer table or on the role classes.
- The integrator can be written to the paper's own equations without the kit's term model.

**Cons**:

- It duplicates the shunting form and the gates, which the kit owns through `Kernels.shuntRate` and `RateGate`. The source rules forbid a second copy of the shunting form (RDR-093 survey failure 9).
- The guards (`RateCheck`) and the batch layout come for free only inside the module.
- The lightness solvers are plain because the lightness front end is not a `CorticalModule` layer; the STORE populations are layers in every respect, so the reason for a plain solver does not hold here.

**Reason for rejection**: It repeats the kit's equation outside the kit and gains nothing the module lacks. The lightness precedent does not apply, since the lightness circuit is not built from role layers and this one is.

### Alternative 2: A new Layer role for STORE F1 and F2

**Description**: Add a `StoreLayer` role kernel that implements `Layer` with the F1 and F2 equations, as the assessment given to this draft proposed.

**Pros**:

- The equations appear once, in the role, with the paper's names.
- No empty-list surround trick is needed for the full-sum inhibition.

**Cons**:

- The role would be a second implementation of `Layer4`'s step, with its own `RateGate` handling and its own cell loop. That is the drift RDR-093 was written to stop.
- It is a kernel change in the sense of CLAUDE.md ("Kit changes"), which would need a K record and a bit-identity measurement, for no change in the model.
- KG14 already runs the same equations through `Layer4` and `Layer6`, so a new role would give two ways to build one population.

**Reason for rejection**: Source reading shows `Layer4` and `Layer6` already take the e = 0 shunt and the input gate. The assessment's premise that these roles have fixed gates is false (Key Discovery 4).

### Alternative 3: Reuse Layer4 and Layer6 (chosen)

This is the approach in Proposed Solution. It was listed in the brief for this draft as a rejected alternative, with the reason that the roles do not fit. Source reading does not support that rejection: the roles fit, and KG14 uses them for these populations. The RDR therefore records reuse as the chosen approach and records the reason for the change of view here.

### Briefly Rejected

- **Shunting F1 (e = 1)**: a different model with a different equilibrium. Eq 6 does not hold for it, so the fidelity targets would test the wrong circuit.
- **Building STORE 3 now**: needs a threshold and a reset rule the paper does not print (Trade-offs).
- **Using `OffSurround` with the target's terms excluded for Q**: drops the x_i^2 term of eq (2) (Key Discovery 1).

## Trade-offs

### Consequences

- The kit does not change. No source under `src/main` changes except the new package `cortical.store`, so the existing circuits stay bit-identical and the cARTWORD bit-identity tests remain the check. No K record is expected. If implementation finds a kit change is needed, this RDR is revised first.
- The paper's two populations are a reading of KG14's lower area. A reader of `cortical.store` sees the paper's equations, and a reader of `cortical.kg14` sees KG14's. The two names collide: KG14 calls its item working memory "STORE 2" (RDR-099, RDR-103), and this RDR's STORE 2 is the paper's STORE 2, which is the decay form of the paper's STORE 1. The code comments and this RDR state which is meant.
- The bow targets are the positions Fig. 4 marks under eleven of its panels; the twelfth is tested as a tie (Step 6). The bar heights are not printed and are not a target.
- STORE 3 is out of scope. The paper's STORE 3 needs a WTA threshold T and random strengths r_j that are not printed (the note records T has no value on any page), a reset rule for the PGS integrator that is not printed, and an equation (26) whose sign of I^c is unresolved (the page prints -I, the other F2 equations use 1 - I). Its `f(w) = F w^2` is a signal kind the kit does not have. None of these is needed by STORE 1 or 2.
- ARTSTORE (the paper's link to ARTMAP) is out of scope. The paper gives no equations for it and reports no experiment.
- No link to KG14 or LIST PARSE in this RDR. The item store is the same construction as KG14's, but the cortical.store assembly does not read or change KG14's parameters, and the KG14 and LIST PARSE tests are not touched.

### Risks and Mitigations

- **Risk**: The Fig. 4 timing (alpha and beta, OR-3) is not printed. **Mitigation**: alpha and beta are chosen by the paper's relaxation condition (OR-3), which Step 3 tests at every grid point; the bow targets are ordinal positions the figure prints, and the one tie panel is tested as a tie (Step 6).
- **Risk**: e = 1 chosen for F1 by mistake, since the kit default is shunting. **Mitigation**: target 1 fails at e = 1, because eq 6 does not hold for it.
- **Risk**: Eq 16 and the bow rule are approximate, so the simulated bow can sit one position from the prediction near a threshold. **Mitigation**: the scored target is the position Fig. 4 marks on eleven panels, and the tie panel is tested as a tie; the eq (16) prediction is reported beside each.
- **Risk**: Kit name collision with KG14's "STORE 2". **Mitigation**: stated in Consequences and in the package's class comments.
- **Risk**: The `Layer4` javadoc calls the role "on-centre drives and an off-surround", and a reader may take the assembly for a laminar model. **Mitigation**: the assembly's class comment names the paper and the kit role it reuses, as KG14 does.

### Failure Modes

- Silent: a run that stops before F1 and F2 relax gives a pattern the paper's analysis does not describe, and the bow rule can still pass by chance. The relaxation check of Step 3 runs at every grid point and fails the run first.
- Silent: e = 1 gives a plausible-looking pattern with the wrong total. Target 1 catches it.
- Visible: the `RateCheck` guard throws on a non-finite rate, and when dt times a population's decay rate reaches 2. The dt halving check of Step 3 reads the profile at rest, and the rest points of an Euler step do not depend on dt, so it shows the stored pattern does not depend on the step; it is `RateCheck`, not that check, that refuses a step too large to be stable.
- Diagnosis: a failing target prints the cell (A, B), the item index, the simulated value and the predicted value. A mismatch is reproduced by rerunning that cell alone.

## Implementation Plan

### Prerequisites

- [x] The Critical Assumptions marked Unverified are checked in Phase 2 (the relaxation spike in Step 3, the oracles in Steps 4 to 6)
- [x] The Phase 1 compile confirms the `CorticalModule` constructor order
- [x] Each test class runs alone with `./mvnw test -Dtest=<Class>` on the laptop; the full build goes through `lab-remote`

### Minimum Viable Validation

Target 1 (eq 6) and target 2 (eq 11) run on 30 items with A = 1.1 and B = 0, through the production `AreaPair` stepping, with every target 2 ratio finite, together with one bow panel of Step 6: A = 0.3, B = 0, J = 3. Eq (6) and the invariance also hold for a circuit whose F2 does nothing (p. 473 prints eq 6 for STORE 0 too); the bow panel does not. If both pass, the assembly is the paper's STORE 1 on the kit. This proof is in Phase 2 and is not deferred.

### Phase 1: Code Implementation

Gate: the package compiles, the source rule test passes, and no file outside `cortical/store` changes.

#### Step 1: Role wiring and parameters

Add `cortical.store` with a `StoreParams` record (A, B, alpha, beta, item count, dt, run length) and a `StoreCircuit` class that builds the F1 `Layer4` and F2 `Layer6` of Technical Design, with the `Total` reductions and the `RateGate` objects. Each literal carries its provenance tag. Test: `StoreCircuitBuildTest`, which constructs the circuit at B = 0 and B = 0.35 and steps it once through `AreaPair`; the `CorticalStructureTest` source rules pass on the new package. The roles expose no `Shunt` or `RateGate` to read back, so the check that e is 0 and the gates are right is the targets, not a field read: target 1 fails at e = 1, and target 3 fails on a wrong F2 gate.

#### Step 2: Float check of the folded form

In a scratch class under the test tree, step one F1 cell with fixed input and compare `shuntRate` with e = 0 and the empty-list surround against the printed `A I + y - x * total` at float32 precision, for 1000 random states. Test: `StoreFormTest`, tolerance 1e-6 of |P| + |x * total|, both sides in float32. Falsifier: a difference above that tolerance, which would mean the folded form is not the printed one in float.

### Phase 2: Fidelity tests

Gate: Phase 1 green. Test class: `StoreFidelityTest`, which drives the production `StoreCircuit` and `CorticalModule` (not a copy of the equations). Each target is declared below, before any run.

#### Step 3: Relaxation and step-size checks

With alpha = beta = 50 (OR-3), run 7 items at each of the twelve (A, B) grid points of Step 6. Check that the largest rate magnitude at the end of each input and each interval, divided by the largest activity over F1 and F2 together at that time, is below 1e-3, and that the normalized profile is unchanged (to 1e-3) when dt halves from 0.01 to 0.005 (OR-2). Test: `StoreFidelityTest.relaxation`. Falsifier: the relative rate check fails at any grid point, or the profile moves more than 1e-3 under halving.

#### Step 4: Target 1, eq (6) asymptote

Run 30 items (OR-4) at each A in {1.1, 0.3, 0.09, 0.01}, B = 0, with alpha = beta = 50. Read S_i = total activity at the end of input i, for i from 20 to 30. Target: each S_i within 2 percent of the eq (6) value: 1.6619, 1.2416, 1.0831, 1.0099. Falsifier: any S_i outside the band. The 2 percent band is the declared tolerance; it is wide enough for the paper's approximation in eq (15) and narrow enough to separate A = 1.1 from A = 0.3. At A = 0.01 the band is ±0.02 and does not separate the target from 1; the falsifier for that row is therefore the eq 6 band only, and a pass there is weak evidence.

#### Step 5: Target 2, eq (11) invariance

From the Step 4 runs at A = 1.1, record x_k/x_(k+1) at the end of input i, for k < i - 1, and at the end of input i + 1, for i from 3 to 29. Target: the ratio changes by less than 1 percent relative between the two reads for every k. Falsifier: any ratio changing by 1 percent or more.

#### Step 6: Target 3, eq (23) bow rule on the Fig. 4 grid

Run 7 items at each (A, B) with A in {1.1, 0.3, 0.09, 0.01} and B in {0, 0.35, 0.7}, with alpha = beta = 50 (OR-3). The simulated J is the first j in 1 to 6 with x_j(t_(j+1)) < x_(j+1)(t_(j+1)), read at the end of input j + 1, or none (OR-5). Target on eleven panels: the simulated J equals the position Fig. 4 prints (Key Discovery 9): 1 for the three A = 1.1 panels; 3 and 2 for A = 0.3 at B = 0 and 0.35; 5, 5, 3 for A = 0.09; none for the three A = 0.01 panels. Falsifier: any of the eleven with a different J. The twelfth panel, A = 0.3 with B = 0.7, is a tie (Key Discovery 9) and is tested as one. Target there: |x_1 - x_2| / x_2 below 1e-4 at the end of input 2. Falsifier: a relative difference of 1e-4 or more. Its J is reported and not scored. The eq (16) prediction is reported beside each panel and is not scored.

#### Step 7: Check 4, STORE 0 bow at position 4 (optional, one configuration)

Build the `Layer4` of equation (4) alone with A = 0.3 and alpha = beta = 0.75 (Fig. 3a, p. 473). The test builds this one-layer module itself; `StoreCircuit` has no STORE 0 form. Target: the simulated J (OR-5 definition) is 4. Falsifier: any other J. This is an ordinal check on a figure label. It is run after Step 6 whatever Step 6 gives, and its result is reported either way.

### Phase 3: Documentation

#### Step 8: Docs page and README row

Add `docs/store/README.md` with the equations, the kit mapping of Technical Design, the OR list, and the three targets with their results. Add one row to the package table in `README.md` (after the row for `cortical.kg14`): `com.hellblazer.lamina.cortical.store`, the Bradski, Carpenter and Grossberg (1994) STORE 1 and STORE 2 assembly. Test: the default build, and a read check that the row names the package and the docs page. Falsifier: a broken link or a missing row.

### Phase 4: Operational Activation (not applicable)

No deployment, credentials or shared infrastructure.

### Day 2 Operations

| Resource | List | Info | Delete | Verify | Backup |
| --- | --- | --- | --- | --- | --- |
| None (no persistent resource is created) | N/A | N/A | N/A | N/A | N/A |

### New Dependencies

None.

## Test Plan

- **Scenario**: STORE 1 F1 folded form against the printed equation, in float32; **Verify**: relative error below 1e-6 over 1000 random states (`StoreFormTest`)
- **Scenario**: Gates are `I` on F1 and `1 - I` on F2, and e = 0 on both populations; **Verify**: the circuit constructs and steps (`StoreCircuitBuildTest`); target 1 fails on a wrong e and target 3 on a wrong F2 gate
- **Scenario**: Relaxation of F1 and F2 within each input and interval, and dt-halving stability; **Verify**: at all twelve grid points, max rate over max activity below 1e-3 at each boundary; profile moves below 1e-3 on halving (`StoreFidelityTest.relaxation`)
- **Scenario**: Asymptote of the total activity at B = 0; **Verify**: S_i for i in 20 to 30 within 2 percent of eq 6 at each A (`StoreFidelityTest`, target 1)
- **Scenario**: Invariance of earlier ratios; **Verify**: ratio change below 1 percent between two reads (target 2)
- **Scenario**: Bow position on the Fig. 4 grid; **Verify**: simulated J equals the position Fig. 4 prints on eleven panels; at A = 0.3, B = 0.7 the relative difference of x_1 and x_2 at the end of input 2 is below 1e-4 (target 3)
- **Scenario**: STORE 0 bow at position 4 at A = 0.3, alpha = beta = 0.75; **Verify**: J = 4 (optional check 4)
- **Scenario**: Existing circuits unchanged; **Verify**: cARTWORD bit-identity tests and the KG14 tests pass unchanged in the default build

## Validation

### Testing Strategy

1. **Scenario**: Build-level checks of the assembly (Step 1)
   **Expected**: the circuit constructs and steps through `AreaPair`; source rules pass.
2. **Scenario**: Float form check (Step 2)
   **Expected**: relative error below 1e-6 against the printed form.
3. **Scenario**: Relaxation and step size (Step 3)
   **Expected**: at all twelve grid points, max rate over max activity below 1e-3 at each boundary; profile moves below 1e-3 on halving dt.
4. **Scenario**: Target 1, eq (6) asymptote at A in {1.1, 0.3, 0.09, 0.01}, B = 0
   **Expected**: S_i within 2 percent of 1.6619, 1.2416, 1.0831, 1.0099 for i in 20 to 30. Falsifier: any value outside the band.
5. **Scenario**: Target 2, eq (11) invariance at A = 1.1
   **Expected**: earlier-ratio change below 1 percent between reads. Falsifier: 1 percent or more.
6. **Scenario**: Target 3, eq (23) bow rule on the Fig. 4 grid
   **Expected**: J_sim equals the Fig. 4 position on eleven panels (listed in Step 6), and the tie panel's relative difference is below 1e-4. Falsifier: any of the eleven differing, or the tie difference at 1e-4 or more.
7. **Scenario**: Optional STORE 0 check (Step 7)
   **Expected**: J = 4 at A = 0.3, alpha = beta = 0.75.
8. **Scenario**: Kit identity
   **Expected**: cARTWORD and KG14 tests pass unchanged; no K record needed.

Goal for done: items 1 to 3, 4, 5 and 6 pass, or a miss is recorded with its values and reported, and item 8 holds. Item 7 is reported either way.

### Performance Expectations

Not a performance target. A run of 7 items at alpha = beta = 50 and dt = 0.01 is about 70,000 steps on 14 state values per batch member, a small test. No timing is claimed here.

## Finalization Gate

> Complete each item with a written response before
> marking this RDR as **Accepted**. Written responses
> prevent rubber-stamping and produce a review record.

### Contradiction Check

The assessment given to this draft says Layer4, Layer6 and Layer23 have fixed gates and that a new role is needed. Source reading contradicts both (Key Discovery 4). The assessment also says Q must come from `Total`; it can come from an empty-list `OffSurround` over a `Total` (Key Discovery 1). This RDR follows the source. The brief listed reuse of Layer4 and Layer6 as a rejected alternative; the source shows it is the working approach, so the RDR records reuse as chosen (Alternative 3). No other contradiction between the research findings and the design was found.

### Assumption Verification

Three Critical Assumptions are Verified: the kit forms, the gates, and the paper's equations (page view of pages 472 to 474). Two are Unverified: the analytic oracles within the chosen run lengths (Spike, Steps 4 to 6) and the Fig. 4 durations (Spike, Step 3). Both were checked in Phase 2 and are now Verified.

#### API Verification

| API Call | Library | Verification |
| --- | --- | --- |
| `Kernels.shuntRate` (e = 0 form) | lamina kit | Source Search (`Kernels.java`) |
| `Shunt(decay, ceiling, floor, timeScale, e)` | lamina kit | Source Search (`Shunt.java`) |
| `RateGate(Source, bias, slope)` | lamina kit | Source Search (`RateGate.java`) |
| `OffSurround(coef, Source, Term[])` with empty terms | lamina kit | Source Search (`Surround.java`; `Kg14Circuit` line 190) |
| `Total(Term[], cells, out)` | lamina kit | Source Search (`Total.java`; `Kg14Circuit` lines 200 to 203) |
| `Layer4`, `Layer6` constructors | lamina kit | Source Search (`Layer4.java`, `Layer6.java`; KG14 call sites) |
| `CorticalModule` constructor order | lamina kit | Assumed from the KG14 call site; Step 1 compile checks it |

### Scope Verification

The Minimum Viable Validation (targets 1 and 2 at A = 1.1 on the production stepping) is in Phase 2, Steps 4 and 5, and runs during implementation. The Fig. 4 bow grid (Step 6) runs in the same phase. None of it is deferred. The optional STORE 0 check (Step 7) is in scope as one configuration and is reported either way.

### Cross-Cutting Concerns

- **Versioning**: N/A (no published interface changes; a new package only).
- **Build tool compatibility**: Maven through `./mvnw`; the full build goes through `lab-remote` per CLAUDE.md, a single test class runs locally.
- **Licensing**: The new source carries the SPDX header `AGPL-3.0-or-later`, as all source files do.
- **Deployment model**: N/A (library code).
- **IDE compatibility**: N/A (no IDE-specific artifact).
- **Incremental adoption**: The assembly is opt-in; no existing circuit imports it.
- **Secret/credential lifecycle**: N/A.
- **Memory management**: The circuit's slab is 14 values per batch member for the 7-item run, allocated once at construction as the module does; no streaming is needed.

### Proportionality

The RDR covers one assembly, three fidelity targets and one optional check. Two sections are longer than the work needs: the Key Discoveries list repeats some kit lines that also appear in Investigation. A trim of those repeats is proposed before locking. The Alternatives section is kept because Alternative 3 reverses the brief's premise.

## References

- Bradski, G., Carpenter, G. A., and Grossberg, S. (1994). STORE working memory networks for storage and recall of arbitrary temporal sequences. Biological Cybernetics 71, 469-480. Pages 472 to 474 viewed for this RDR; later pages as recorded in `docs/research/corpus/notes/1.12.271.md`.
- Kazerounian, K., and Grossberg, S. (2014). Real-time learning of predictive recognition categories that chunk sequences of items stored in working memory (KG14). Equations 2, 3, 6, 7 as implemented in `src/main/java/com/hellblazer/lamina/cortical/kg14/Kg14Circuit.java`.
- `docs/research/corpus/records/1.12.271.json`, `docs/research/corpus/ports/1.12.271.json`, `docs/research/corpus/build-order.md` (row 4).
- Source read: `src/main/java/com/hellblazer/lamina/cortical/kernel/Kernels.java`, `layer/Shunt.java`, `layer/Layer.java`, `layer/Layer4.java`, `layer/Layer6.java`, `layer/Layer23.java`, `layer/EquilibriumLayer.java`, `pathway/RateGate.java`, `pathway/Total.java`, `pathway/OffSurround.java`, `pathway/Surround.java`, `pathway/Linear.java`, `pathway/Source.java`, `module/CorticalModule.java`, `kg14/Kg14Circuit.java`.
- RDR-105 (additive inhibition on a shunted cell), RDR-099, RDR-102, RDR-103, RDR-094, RDR-095.

## Revision History

- 2026-12-23: Draft created. Equations from the page-checked note; kit claims verified against source; PDF pages not re-viewed (reader directory restriction).
- 2026-12-23: Gate round 1 — BLOCKED (1 Critical, 5 Significant, 1 ship-blocker(s)); blob `b73e273bff0f`; critique `dyad_rdr/107-gate-critique-2026-12-23-r1`.
- 2026-12-23: Round 1 findings fixed: the A = 0.3, B = 0.7 panel is tested as a tie; alpha = beta = 50 with the relaxation check at every grid point; open readings listed; stepping through `AreaPair` named; page-view statements brought up to date.
- 2026-12-23: Gate round 2 — PASSED (0 Critical, 0 Significant, 0 ship-blocker(s)); blob `b61e5c1d7d3a`; critique `dyad_rdr/107-gate-critique-2026-12-23-r2`.
- 2026-12-23: Accuracy corrections after the gate: Fig. 3b positions, the paper's 50 as t_i - t_(i-1), the tie panel in the risk lines, the bow panel added to the minimum validation, smaller wording.
- 2026-12-23: Failure Modes corrected after code review: the dt halving check does not detect a step that is too large.
- 2026-12-24: Implemented in three phases (`cortical.store`, `StoreFidelityTest`, `docs/store/README.md`). The two spike assumptions passed in Phase 2 and are marked Verified; prerequisites ticked.
