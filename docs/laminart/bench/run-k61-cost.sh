#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# RDR-104 K61 (lamina-3sc): the default build on the working tree, then Kg14StepBenchmark's eq 12 arm (205 chunks,
# batch 1) and its no-law arm on the commit before K61 (fa78627) and on the working tree, one host, one grant,
# alternating before/after twice. Run from the repository root:
#   lab-remote -c lab-l --fetch target/k61-cost -- bash docs/laminart/bench/run-k61-cost.sh
set -euo pipefail
ROOT=$(pwd)
OUT="$ROOT/target/k61-cost"
"$ROOT/mvnw" -q clean install > /tmp/k61-build.log 2>&1 || { mkdir -p "$OUT"; cp /tmp/k61-build.log "$OUT/build.log"; echo "build FAILED"; exit 1; }
mkdir -p "$OUT"
cp /tmp/k61-build.log "$OUT/build.log"
cat target/surefire-reports/*.txt | grep -h 'Tests run' > "$OUT/tests.txt"
echo "build ok"

build() { (cd "$1" && "$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath \
  -Dmdep.outputFile=cp.txt -Dmdep.includeScope=test); }
BEFORE="$OUT/src-fa78627"; rm -rf "$BEFORE"; mkdir -p "$BEFORE"
git -C "$ROOT" archive fa78627 | tar -x -C "$BEFORE"
build "$BEFORE"; build "$ROOT"

jmh() { local dir=$1 rf=$2
  java -cp "$dir/target/test-classes:$dir/target/classes:$(cat "$dir/cp.txt")" org.openjdk.jmh.Main \
    'Kg14StepBenchmark.(roleKernel|roleKernelEq12)$' -p items=5 -p batch=1 -p maxList=4 -p window=full -f 2 \
    -rf json -rff "$rf" > "${rf%.json}.log" 2>&1; }
for r in 1 2; do
  echo "bench before $r"; jmh "$BEFORE" "$OUT/kg14-before-$r.json"
  echo "bench after $r";  jmh "$ROOT"   "$OUT/kg14-after-$r.json"
done
rm -rf "$BEFORE"
uname -a > "$OUT/host.txt"; lscpu 2>/dev/null | grep 'Model name' >> "$OUT/host.txt" || true
java -version 2>> "$OUT/host.txt"
echo done
