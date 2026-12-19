#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# RDR-099 K63 (lamina-dm9, lamina-zdj): the default build on the working tree, then JMH on the commit before the
# guards (89061a7) and on the working tree, one host, one grant, alternating before/after twice. The benchmarks run
# with the rate check off, as production does: Kg14StepBenchmark (no law and eq 12 attached, 205 chunks, batch 1),
# GateSetBenchmark and CartwordStepBenchmark's kit arm. One further pair runs Kg14StepBenchmark's eq 12 arm with
# -Dlamina.cortical.rateCheck=true, for the cost of the checks and the weight checkpoint. No benchmark steps the
# LIST PARSE layers. K63_SKIP_BUILD=1 runs the benchmarks alone. Run from the repository root:
#   lab-remote -c lab-l --fetch target/k63-cost -- bash docs/laminart/bench/run-k63-cost.sh
#   lab-remote --host hellmini -c lab-mac-m --fetch target/k63-cost -- env K63_SKIP_BUILD=1 bash docs/laminart/bench/run-k63-cost.sh
set -euo pipefail
ROOT=$(pwd)
OUT="$ROOT/target/k63-cost"
if [ "${K63_SKIP_BUILD:-0}" != 1 ]; then
  LOG=$(mktemp)
  "$ROOT/mvnw" -q clean install > "$LOG" 2>&1 || { mkdir -p "$OUT"; cp "$LOG" "$OUT/build.log"; echo "build FAILED"; exit 1; }
  mkdir -p "$OUT"; cp "$LOG" "$OUT/build.log"
  cat target/surefire-reports/*.txt | grep -h 'Tests run' > "$OUT/tests.txt"
  echo "build ok"
fi
mkdir -p "$OUT"

build() { (cd "$1" && "$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath \
  -Dmdep.outputFile=cp.txt -Dmdep.includeScope=test); }
BEFORE="$OUT/src-89061a7"; rm -rf "$BEFORE"; mkdir -p "$BEFORE"
git -C "$ROOT" archive 89061a7 | tar -x -C "$BEFORE"
build "$BEFORE"; build "$ROOT"

jmh() { local dir=$1 rf=$2; shift 2
  java -cp "$dir/target/test-classes:$dir/target/classes:$(cat "$dir/cp.txt")" org.openjdk.jmh.Main "$@" -f 2 \
    -rf json -rff "$rf" > "${rf%.json}.log" 2>&1; }
suite() { local dir=$1 tag=$2
  jmh "$dir" "$OUT/kg14-$tag.json" 'Kg14StepBenchmark.(roleKernel|roleKernelEq12)$' -p items=5 -p batch=1 -p maxList=4 -p window=full
  jmh "$dir" "$OUT/gateset-$tag.json" 'GateSetBenchmark.update$' -p batch=1
  jmh "$dir" "$OUT/cart-$tag.json" 'CartwordStepBenchmark.roleKernel$' -p batch=1 -p reading=printed; }
for r in 1 2; do
  echo "bench before $r"; suite "$BEFORE" "before-$r"
  echo "bench after $r";  suite "$ROOT"   "after-$r"
done
for t in before after; do
  dir=$ROOT; [ "$t" = before ] && dir=$BEFORE
  echo "bench checked $t"
  jmh "$dir" "$OUT/kg14-checked-$t.json" 'Kg14StepBenchmark.roleKernelEq12$' -p items=5 -p batch=1 -p maxList=4 -p window=full \
    -jvmArgsAppend -Dlamina.cortical.rateCheck=true
done
rm -rf "$BEFORE"
uname -a > "$OUT/host.txt"; { lscpu 2>/dev/null | grep 'Model name' || sysctl -n machdep.cpu.brand_string 2>/dev/null || true; } >> "$OUT/host.txt"
java -version 2>> "$OUT/host.txt"
echo done
