# Project Instructions for AI Agents

This file provides instructions and context for AI coding agents working on this project.

<!-- BEGIN BEADS INTEGRATION v:1 profile:minimal hash:6cd5cc61 -->
## Beads Issue Tracker

This project uses **bd (beads)** for issue tracking. Run `bd prime` to see full workflow context and commands.

### Quick Reference

```bash
bd ready              # Find available work
bd show <id>          # View issue details
bd update <id> --claim  # Claim work
bd close <id>         # Complete work
```

### Rules

- Use `bd` for ALL task tracking — do NOT use TodoWrite, TaskCreate, or markdown TODO lists
- Run `bd prime` for detailed command reference and session close protocol
- Use `bd remember` for persistent knowledge — do NOT use MEMORY.md files

**Architecture in one line:** issues live in a local Dolt DB; sync uses `refs/dolt/data` on your git remote; `.beads/issues.jsonl` is a passive export. See https://github.com/gastownhall/beads/blob/main/docs/SYNC_CONCEPTS.md for details and anti-patterns.

## Agent Context Profiles

The managed Beads block is task-tracking guidance, not permission to override repository, user, or orchestrator instructions.

- **Conservative (default)**: Use `bd` for task tracking. Do not run git commits, git pushes, or Dolt remote sync unless explicitly asked. At handoff, report changed files, validation, and suggested next commands.
- **Minimal**: Keep tool instruction files as pointers to `bd prime`; use the same conservative git policy unless active instructions say otherwise.
- **Team-maintainer**: Only when the repository explicitly opts in, agents may close beads, run quality gates, commit, and push as part of session close. A current "do not commit" or "do not push" instruction still wins.

## Session Completion

This protocol applies when ending a Beads implementation workflow. It is subordinate to explicit user, repository, and orchestrator instructions.

1. **File issues for remaining work** - Create beads for anything that needs follow-up
2. **Run quality gates** (if code changed) - Tests, linters, builds
3. **Update issue status** - Close finished work, update in-progress items
4. **Handle git/sync by active profile**:
   ```bash
   # Conservative/minimal/default: report status and proposed commands; wait for approval.
   git status

   # Team-maintainer opt-in only, unless current instructions forbid it:
   git pull --rebase
   git push
   git status
   ```
5. **Hand off** - Summarize changes, validation, issue status, and any blocked sync/commit/push step

**Critical rules:**
- Explicit user or orchestrator instructions override this Beads block.
- Do not commit or push without clear authority from the active profile or the current user request.
- If a required sync or push is blocked, stop and report the exact command and error.
<!-- END BEADS INTEGRATION -->


## Build & Test

Java 25, Maven through the wrapper.

```bash
./mvnw clean install                                   # build and the default test run (what CI runs)
./mvnw test -Dtest=<Class>                             # one test class
./mvnw test -Dsurefire.excludedGroups=none             # include the tests tagged slow
```

Long experiment runs are tagged `@Tag("slow")` and skipped by default through the
`surefire.excludedGroups` property. Override it with `-Dsurefire.excludedGroups=...`; never `-Dgroups`,
which replaces the pom's exclusions. The slow gates are outside CI, so every RDR that adds one names the
run that protects it.

A full build or a slow run on the laptop goes through `lab-remote`, started in the background with its
output redirected to a file. A single test class runs locally.

JMH benchmarks are test-classpath classes with a `main` (`CartwordStepBenchmark`,
`MaskingBenchmark`, `BottomUpBenchmark`, `Kg14StepBenchmark`). cARTWORD's logs are in `docs/cartword/bench/`;
the KG14 results are recorded in RDR-094 (discovery 15).

## Architecture Overview

lamina builds Grossberg's laminar cortical circuit once, as reusable parts, and assembles published
models from them. The README has the full picture and figures.

| Package | Contents |
| --- | --- |
| `cortical.kernel` | The shunting rate and the signal functions, pure static functions over floats. |
| `cortical.pathway` | Typed pathway terms: linear, rectified, gated, Hill, weighted sums, off-surrounds, masking, habituative gates, rate gates. |
| `cortical.layer` | `Layer6`, `Layer4` and `Layer23` role kernels, the `Shunt` constants and `RateCheck`. |
| `cortical.module` | `CorticalModule` (one state slab per area, ping-pong buffers) and the `Projection`s that join areas. |
| `cortical.cartword`, `cortical.listparse`, `cortical.kg14` | Assemblies of published circuits on the kit, with their parameters and protocols. |
| `dynamics` | Earlier hand-written ports (LIST PARSE, the Kazerounian and Grossberg 2014 working memory and masking field). They are the legacy subjects the kit ports are tested against, until the learning RDR moves them. |

A circuit is an assembly: role kernels given sets of terms, inside modules, joined by projections. Role
kernels never branch on a circuit; a paper's reading options are description data.

## Conventions & Patterns

### Numerical computing first

This is a numerical integration library. Where numerical constraints conflict with object-oriented design,
numerical wins in the integration loop: zero-copy over encapsulation, structure of arrays over object
models, one fused loop over one method per term, buffer reuse over immutability. Ordinary design applies
to configuration, descriptions, test infrastructure and module boundaries. The test for hot-path code:
does this add a copy, an allocation or a cache miss to the step? If so, it is a bug.

- State is FP32: `float[]`, `0.5f`, `(float) Math.sqrt(x)`. Simulated time is computed as `n * dt` in
  double.
- Each area's state is one `float[]` laid out [variable][cell][batch], batch innermost. A step writes
  `next = cur + dt * f(cur)` in the loop that computes f, with no derivative buffer and no allocation.
- Batch members are separate networks. Reductions are per member. A batch of different inputs must match
  the same runs made singly, exactly.
- No `synchronized`. Use `java.util.concurrent` locks or concurrent collections where sharing is real.

### ODE fidelity

Every model is a numerical integration of the published equations, term by term; no if-statement
approximations. A fidelity test drives the production class, says which equation each term implements,
and asserts a quantitative match to a paper figure or an analytical equilibrium. Agreement with legacy
code is not a figure match. Where the printed model does not reproduce its own figure, the class javadoc
and the RDR say so. Calibrated constants are marked as calibrated, with the rule that chose them.

### Kit changes

A change to a kernel, term or layer gets a K-numbered record in its RDR and must leave existing circuits
bit-identical; the cARTWORD tests check this. Its cost is measured with JMH against the step before the
change, and the RDR records the number.

### Skills and agents

- `ode-integration`: layers, terms, porting a paper, time steps, fidelity tests.
- `simd-patterns` and `gpu-memory`: before adding Vector API, native memory or GPU code. Neither exists
  in lamina yet, and adding GPU code is an RDR decision.
- `grossberg`, `bullock`, `interp`, `carpenter-review`: the research actors of ART's RDR-088 seminar,
  for questions the theory itself must answer, cited to T3.

### RDR process

Write an RDR when a future developer would ask why something was done: a new circuit on the kit, a kit
change, an algorithm or calibration choice. Bug fixes and small refactors do not need one. Check
`docs/rdr/` before significant work. Use the `/conexus:rdr-*` skills for every lifecycle step; never edit
an RDR's status by hand. Documents are plain prose: no bold lead-in bullets, no slogans, and no
attribution of decisions to people.

### Git

Routine work commits directly to `develop`. Stage files by path, never `git add -A`; `lab-out/` holds
`lab-remote` output and is not committed. No AI attribution in commit messages; reference the bead.
