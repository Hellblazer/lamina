#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# RDR-095 kit costs (ART-q1c2.2.13): JMH on each kit change against the commit before it, one host, one grant.
# K50 12222d5 -> 54f0c29, K56 9b0dd4b -> a8b6779, K57 4d2db0a -> 26f4261, then the working tree, and K57's
# same-circuit cost (StagedStepBenchmark) on the working tree. The parents are test or docs commits whose main
# sources equal the commit before the change. Run from the repository root:
#   lab-remote -c lab-m --fetch target/kit-costs -- bash docs/laminart/bench/run-kit-costs.sh
set -euo pipefail
ROOT=$(pwd)
OUT="$ROOT/target/kit-costs"
mkdir -p "$OUT"
COMMITS=(12222d5 54f0c29 9b0dd4b a8b6779 4d2db0a 26f4261 tree)

build() { # $1 = source dir
  (cd "$1" && "$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath \
     -Dmdep.outputFile=cp.txt -Dmdep.includeScope=test)
}

for c in "${COMMITS[@]}"; do
  if [ "$c" = tree ]; then dir="$ROOT"; else
    dir="$OUT/src-$c"; rm -rf "$dir"; mkdir -p "$dir"
    git -C "$ROOT" archive "$c" | tar -x -C "$dir"
  fi
  echo "build $c"; build "$dir"
done

jmh() { # $1 = source dir, $2 = result file, rest = JMH args
  local dir=$1 rf=$2; shift 2
  java -cp "$dir/target/test-classes:$dir/target/classes:$(cat "$dir/cp.txt")" org.openjdk.jmh.Main \
    "$@" -rf json -rff "$rf"
}

for c in "${COMMITS[@]}"; do
  if [ "$c" = tree ]; then dir="$ROOT"; else dir="$OUT/src-$c"; fi
  echo "bench $c"
  jmh "$dir" "$OUT/cart-$c.json" 'CartwordStepBenchmark' -f 2 > "$OUT/cart-$c.log" 2>&1
  jmh "$dir" "$OUT/kg14-$c.json" 'Kg14StepBenchmark.(roleKernel|fusedComplement)' \
      -p items=5,9 -p window=full -f 2 > "$OUT/kg14-$c.log" 2>&1
done
echo "bench staged"
jmh "$ROOT" "$OUT/staged.json" 'StagedStepBenchmark' > "$OUT/staged.log" 2>&1
uname -a > "$OUT/host.txt"; lscpu 2>/dev/null | grep 'Model name' >> "$OUT/host.txt" || sysctl -n machdep.cpu.brand_string >> "$OUT/host.txt" || true
java -version 2>> "$OUT/host.txt"
echo done
