#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# RDR-095 Phase 4 speed (ART-q1c2.2.12): the LAMINART two-area step at the paper's lattices (Figs 1, 3, 4) and
# cARTWORD's role-kernel step in the same grant, so per-state-value cost compares on one host. Run from the
# repository root:
#   lab-remote -c lab-m --fetch target/laminart-step -- bash docs/laminart/bench/run-laminart-step.sh
set -euo pipefail
ROOT=$(pwd)
OUT="$ROOT/target/laminart-step"
mkdir -p "$OUT"
./mvnw -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile=cp.txt -Dmdep.includeScope=test
CP="target/test-classes:target/classes:$(cat cp.txt)"
java -cp "$CP" org.openjdk.jmh.Main 'LaminartStepBenchmark' -f 2 -rf json -rff "$OUT/laminart.json" > "$OUT/laminart.log" 2>&1
java -cp "$CP" org.openjdk.jmh.Main 'CartwordStepBenchmark.roleKernel' -f 2 -rf json -rff "$OUT/cartword.json" > "$OUT/cartword.log" 2>&1
uname -a > "$OUT/host.txt"; lscpu 2>/dev/null | grep 'Model name' >> "$OUT/host.txt" || true
java -version 2>> "$OUT/host.txt"
