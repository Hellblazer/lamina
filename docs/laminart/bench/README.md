# LAMINART benchmarks

JMH records of the RDR-095 kit changes and of the LAMINART step, with the scripts that made them. RDR-095's "Performance Expectations" reads them; `Kg14StepBenchmark`'s records across the kit changes are `kit-costs/kg14-*.json`. Each script writes to `target/<name>` under the repository root and is run through `lab-remote` with `--fetch`. The scripts also write `.log` files next to the JSON, and none is kept here.

## Scripts and records

- `run-laminart-step.sh`: `LaminartStepBenchmark` at the paper's lattices (Figs 1, 3 and 4) and `CartwordStepBenchmark.roleKernel` in the same grant, so the cost per state value compares on one host. Output in `laminart-step/`: `laminart.json` (three stimuli: `FIG1_LOW_FLANKERS`, `FIG3A`, `FIG4`), `cartword.json` (readings `A` and `printed`, batch 1 and 3) and `host.txt`. Host: qwent (WSL2), Ryzen AI MAX+ 395.
- `run-kit-costs.sh`: each kit change against the commit before it, `CartwordStepBenchmark` and `Kg14StepBenchmark` (the role-kernel step and the fused oracle, 5 and 9 items, full window), two forks each, then the working tree. Output in `kit-costs/`: `cart-<commit>.json` and `kg14-<commit>.json` for 12222d5, 54f0c29, 9b0dd4b, a8b6779, 4d2db0a and 26f4261, the same two files for `tree` (the working tree of the run), `staged.json` (`StagedStepBenchmark`, plain against staged, batch 1 and 3) and `host.txt`. Host: qwent (WSL2), Ryzen AI MAX+ 395. RDR-095 records this pass as not clean, and does not read the 9b0dd4b to a8b6779 pair in it, which ran on a loaded host.
- `run-kit-pairs.sh`: the second pass for K51 (099a1ca to 7150eb0, `CartwordStepBenchmark` only) and K56 alone (9b0dd4b to a8b6779, cARTWORD and KG14), each pair run A B A B in one grant, three forks a run. Output in `kit-pairs/`: `cart-<commit>-r1.json` and `-r2.json` for the four commits, `kg14-9b0dd4b-r*.json` and `kg14-a8b6779-r*.json`, and `host.txt`. Host: chas, Threadripper PRO 3975WX.
- `run-rdr101-step8.sh`: RDR-101 Step 8, step cost and heap at K = 2 and 12 (`LaminartStep8Bench`, modes `cells`, `scale` and `construct`) with the Euler guard on. It writes `target/rdr101-step8/` and nothing from it is kept here: the table in RDR-101 was measured by an earlier run of the benchmark with the guard off.

`kit-costs/host.txt` and `laminart-step/host.txt` are identical (the same qwent grant); `kit-pairs/host.txt` names chas.
