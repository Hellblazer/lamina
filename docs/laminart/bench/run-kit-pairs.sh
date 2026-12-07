#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# RDR-095 kit costs, paired rerun (ART-q1c2.2.13 critique): K51 (099a1ca -> 7150eb0, cARTWORD only; KG14 does not
# exist before K51) and K56 alone (9b0dd4b -> a8b6779, cARTWORD and KG14), each pair run A B A B in one grant, three
# forks a run, so each commit has six forks spread over the run and time drift falls on both sides. Run from the
# repository root:
#   lab-remote -c lab-m --fetch target/kit-pairs -- bash docs/laminart/bench/run-kit-pairs.sh
set -euo pipefail
ROOT=$(pwd)
OUT="$ROOT/target/kit-pairs"
mkdir -p "$OUT"
for c in 099a1ca 7150eb0 9b0dd4b a8b6779; do
  dir="$OUT/src-$c"; rm -rf "$dir"; mkdir -p "$dir"
  git -C "$ROOT" archive "$c" | tar -x -C "$dir"
  echo "build $c"
  (cd "$dir" && "$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath \
     -Dmdep.outputFile=cp.txt -Dmdep.includeScope=test)
done
jmh() { # $1 = commit, $2 = result file, rest = JMH args
  local dir="$OUT/src-$1" rf=$2; shift 2
  java -cp "$dir/target/test-classes:$dir/target/classes:$(cat "$dir/cp.txt")" org.openjdk.jmh.Main \
    "$@" -f 3 -rf json -rff "$rf" > "${rf%.json}.log" 2>&1
}
for round in 1 2; do
  for c in 099a1ca 7150eb0; do
    echo "k51 $c round $round"
    jmh "$c" "$OUT/cart-$c-r$round.json" 'CartwordStepBenchmark'
  done
  for c in 9b0dd4b a8b6779; do
    echo "k56 $c round $round"
    jmh "$c" "$OUT/cart-$c-r$round.json" 'CartwordStepBenchmark'
    jmh "$c" "$OUT/kg14-$c-r$round.json" 'Kg14StepBenchmark.(roleKernel|fusedComplement)' -p items=5,9 -p window=full
  done
done
uname -a > "$OUT/host.txt"; lscpu 2>/dev/null | grep 'Model name' >> "$OUT/host.txt" || true
java -version 2>> "$OUT/host.txt"
echo done
