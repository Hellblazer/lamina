# Post-Mortem: RDR-104 linear learning gate for the instar and outstar laws

## RDR Summary

The kit's learning laws, `InstarLaw` and `OutstarLaw`, refused a gate with Hill exponent n = 0, so no printed law whose
learning term is gated by a threshold-linear signal could run on the kit (kit gap G1 of the stack specification). The
RDR admitted n = 0: the gate is then the rectified activity itself, and `Kernels.hill`, which gives a wrong value at
n = 0, is never called. Every existing circuit had to stay bit-identical, and the cost was to be measured.

## Implementation Status

Implemented as kit record K61 in bc94d59 (bead lamina-3sc). The default build of the copied working tree on chas ran 2,334 tests with 0 failures;
every digest test kept its pinned value, including a new one for a LIST PARSE run with both laws attached, pinned on
fa78627 before the change. The KG14 step with eq 12 attached costs 14,681 ns/op before and 14,731 after in the mean
(+0.34%); both after runs exceed both before runs, and two runs per side cannot say whether that is a real cost. No
bar was set. No circuit uses the linear gate yet.

## What Diverged from the Plan

- The plan named three fidelity tests; the work has seven test methods (two added at close for saturation). The n = 0 hand-value test is written once per
  law, and an outstar test pins the hazard the javadoc states: an unrectified gate below threshold moves M away from Y.
- The plan described the instar test as "twice the gate halves the time". That holds only as the step goes to zero.
  The test asserts the exact explicit Euler closed form at two gate sizes instead, as gate round 2 advised, and the
  RDR's K61 text was amended to say so.
- The accepted K61 text held the closed-form tests to "the compensated pair's error". The tests use n float
  epsilons, about three orders looser, and the amended text says so (Revision History). The wrong-value control still
  misses by more than ten tolerances.
- At close, the MOTIVATOR eq 7 claim was marked inferred: the spec's P3 table files eq 7 as not hosted, and the
  outstar reading (k as the gated row, `S_j` as the target, item-major storage) is this RDR's, untested.
- `Kernels.hill` stays unchanged, as Alternative 1 decided; its javadoc now states that n = 0 returns
  `u / (h2 + u)`, not u. The RDR said no path reached it at n = 0; the close critique found `RankParams.sigmoidN`
  unvalidated, so the close added a guard there and a test pinning `hill(u, 0, h2)`.
- The benchmark ran under `lab-l` in the same grant as the default build, where the plan said `lab-m`. Both sides ran
  on one host in one grant, alternating, so the comparison is paired.
- The default build copied the working tree, which held another session's uncommitted `ResonantList` edit and untracked
  test classes. None of them is on a law's code path, and the benchmark's "before" side was a clean fa78627 archive. A second default build, of a `git archive` of bc94d59,
  ran 2,328 tests with 0 failures and 10 skipped, every digest test passing. The closing commit b377ab2 added the two
  saturation tests, the `Kernels.hill` n = 0 test and the `RankParams` guard; a default build of its `git archive` ran
  2,331 tests with 0 failures and 10 skipped, every digest test passing.

## What Was Learned

- The first javadoc said the linear gate "serves" pARTSCAN eq 22 and DIRECT. Both reviewers caught it: those laws also
  need a target computed by the circuit, and pARTSCAN waits on kit gap G12. A claim about which printed laws a kit
  change unlocks needs the RDR's own qualified list, not its gap title.
- The first wrong-value controls demanded a miss of 100 tolerances, with one instar tap starting .05 from its target;
  the closed form passed and the control failed. A control needs a start far enough from the target to have power,
  and its margin is a design choice to state, not a constant to copy.
- A tolerance of n float epsilons is about three orders above the compensated pair's actual error. It still detects
  small gate errors (a 1e-4 error in g moves the outstar closed form by about seven tolerances at step 50), but a
  test sampled only at small gates is blind to saturation: an independent review found that a gate capped at
  `min(u, 1)` passed all five K61 tests bit for bit, since every sampled u was at most .5. One exact case per law at
  u = 1.5 was added at close.
- A second model family (astra) caught what four Claude readers had not: the saturation mutant, the cost wording
  that called an unsettled +0.34% noise, and the digest description.

## Drift Classification

| Category | Count | Examples | Preventable? |
| --- | --- | --- | --- |
| Over-specified code | 1 | The "halves the time" test description, replaced by the Euler closed form | Yes: derive the discrete form before writing the test plan |
| Unvalidated assumption | 1 | MOTIVATOR eq 7 lumped with eq 6 as hosted, against the spec's own table | Yes: read each equation's row, not the pair |
| Missing failure mode | 1 | The tests sampled only u at most .5, so a saturating gate passed them | Yes: sample the gate above 1 when the claim is "no saturation" |
| Internal contradiction | 1 | Javadoc wording from Step 2 ("the printed laws of Gap 1") against Gap 1's own qualified list | Yes: copy from Consequences, which carried the qualification |

## Follow-ups

- No circuit uses the linear gate. The first one (MOTIVATOR eq 6, eq 7's update through `OutstarLaw`, or the navigation
  laws) gets its own RDR, which records its largest gate and the Euler bound for its law.
- The remaining kit gaps of epic lamina-vk5, starting with additive inhibition on a shunted cell, have no RDR yet.
