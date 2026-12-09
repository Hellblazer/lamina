#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# RDR-099 Phase 0 Step 1 under the printed eq 12 sum (lamina-fs7.7, owner decision 2026-12-09), and a regression of the
# own-items reading. Both readings run here, on one numpy, so the two are compared like with like:
#   own     -> target/probe/own/     (must reproduce probe_eq12.out up to the numpy build: a regression of the refactor)
#   printed -> target/probe/printed/ (the new record; probe_eq12_printed.out is its summary)
# Run from the repository root:
#   lab-remote -c lab-m --fetch target/probe -- bash docs/masking-field/rdr-099/run-probe-readings.sh
set -euo pipefail
R=docs/masking-field/rdr-099
PY="uv run --no-project --with numpy --with scipy python3 -I"
for reading in own printed; do
  out=target/probe/$reading
  mkdir -p "$out"
  for seed in 5 6 7 8 9; do
    PROBE_SUM=$reading PROBE_OUT=$out $PY $R/probe_eq12.py trial0 $seed 8
  done
  PROBE_SUM=$reading PROBE_OUT=$out $PY $R/probe_eq12.py passes 5 2
  PROBE_SUM=$reading PROBE_OUT=$out $PY $R/probe_eq12.py summary "$out" > "$out/summary.out"
done
