#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# RDR-099 kit record K60 (lamina-fs7.6): JMH on the learning-law stage against the step before it, and the precision figures.
# A = 4ec61b2 (the step before K60), B = the working tree. Each pair runs A B A B in one grant, three forks a run, so
# time drift falls on both sides. The law's own cost (eq 12 attached, 205 chunks, batch 1) runs on B only, beside the
# frozen step of the same fork set. Run from the repository root:
#   lab-remote -c lab-m --fetch target/k60 -- bash docs/masking-field/rdr-099/run-k60.sh
set -euo pipefail
ROOT=$(pwd)
OUT="$ROOT/target/k60"
A=4ec61b2
mkdir -p "$OUT"
dirA="$OUT/src-$A"; rm -rf "$dirA"; mkdir -p "$dirA"
git -C "$ROOT" archive "$A" | tar -x -C "$dirA"
build() { # $1 = source dir
  (cd "$1" && "$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath \
     -Dmdep.outputFile=cp.txt -Dmdep.includeScope=test)
}
echo "build A"; build "$dirA"
echo "build B"; build "$ROOT"
jmh() { # $1 = source dir, $2 = result file, rest = JMH args
  local dir=$1 rf=$2; shift 2
  java -cp "$dir/target/test-classes:$dir/target/classes:$(cat "$dir/cp.txt")" org.openjdk.jmh.Main \
    "$@" -rf json -rff "$rf" > "${rf%.json}.log" 2>&1
}
for round in 1 2; do
  for side in A B; do
    if [ "$side" = A ]; then dir="$dirA"; else dir="$ROOT"; fi
    echo "round $round $side cartword"
    jmh "$dir" "$OUT/cart-$side-r$round.json" 'CartwordStepBenchmark' -f 3
    echo "round $round $side kg14 frozen"
    jmh "$dir" "$OUT/kg14-$side-r$round.json" 'Kg14StepBenchmark.roleKernel' -p items=5,9 -p window=full -f 3
    echo "round $round $side staged"
    jmh "$dir" "$OUT/staged-$side-r$round.json" 'StagedStepBenchmark' -f 3
  done
  echo "round $round B eq 12"
  jmh "$ROOT" "$OUT/kg14-law-B-r$round.json" 'Kg14StepBenchmark.(roleKernel|roleKernelEq12)' -p items=5 -p batch=1 -p window=full -f 3
done
echo "precision"
java -cp "$ROOT/target/test-classes:$ROOT/target/classes:$(cat "$ROOT/cp.txt")" \
  com.hellblazer.lamina.cortical.pathway.LawPrecisionFigures > "$OUT/precision.out"
uname -a > "$OUT/host.txt"; lscpu 2>/dev/null | grep 'Model name' >> "$OUT/host.txt" || sysctl -n machdep.cpu.brand_string >> "$OUT/host.txt" || true
java -version 2>> "$OUT/host.txt"
echo done
