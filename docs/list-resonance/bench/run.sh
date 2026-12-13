#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# RDR-103 Phase 1 Step 3 (lamina-uii.1.3.3): the KG14 step cost before the chunk gate and after it, one host, one grant.
# BEFORE is the commit before Step 2 (the main sources are the printed field); AFTER is the working tree, which must
# hold the Step 2 commit and the benchmarks. The new Kg14StepBenchmark is copied into the BEFORE tree with the lines
# between its GATES markers deleted (the tree has no Kg14Gates), so both revisions run the same benchmark at both
# sizes: items 6 with lists to 4 (516 chunks) and with lists to 5 (1,236 chunks). AFTER also runs roleKernelGated
# (the gates on) and GateSetBenchmark (GateSet.update alone, Key Discovery 19). Run from the repository root:
#   lab-remote -c lab-m --fetch target/list-resonance/bench -- bash docs/list-resonance/bench/run.sh [BEFORE-sha]
set -euo pipefail
ROOT=$(pwd)
BEFORE=${1:-487e27c}
OUT="$ROOT/target/list-resonance/bench"
BENCH=src/test/java/com/hellblazer/lamina/cortical/kg14/Kg14StepBenchmark.java
mkdir -p "$OUT"

build() { # $1 = source dir
  (cd "$1" && "$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath \
     -Dmdep.outputFile=cp.txt -Dmdep.includeScope=test)
}

dir="$OUT/src-$BEFORE"; rm -rf "$dir"; mkdir -p "$dir"
git -C "$ROOT" archive "$BEFORE" | tar -x -C "$dir"
sed '/GATES-BEGIN/,/GATES-END/d' "$ROOT/$BENCH" > "$dir/$BENCH"
echo "build $BEFORE"; build "$dir"
echo "build tree"; build "$ROOT"

jmh() { # $1 = source dir, $2 = result file, rest = JMH args
  local d=$1 rf=$2; shift 2
  java -cp "$d/target/test-classes:$d/target/classes:$(cat "$d/cp.txt")" org.openjdk.jmh.Main \
    "$@" -rf json -rff "$rf"
}

STEP=(-p items=6 -p window=full -p batch=1,3 -p maxList=4,5 -f 2)
echo "bench before $BEFORE"
jmh "$dir" "$OUT/kg14-before-$BEFORE.json" 'Kg14StepBenchmark.roleKernel$' "${STEP[@]}" > "$OUT/kg14-before-$BEFORE.log" 2>&1
echo "bench after"
jmh "$ROOT" "$OUT/kg14-after.json" 'Kg14StepBenchmark.roleKernel(Gated)?$' "${STEP[@]}" > "$OUT/kg14-after.log" 2>&1
echo "bench GateSet"
jmh "$ROOT" "$OUT/gateset.json" 'GateSetBenchmark' -f 2 > "$OUT/gateset.log" 2>&1
git -C "$ROOT" rev-parse HEAD > "$OUT/revisions.txt"; echo "before $BEFORE" >> "$OUT/revisions.txt"
uname -a > "$OUT/host.txt"; lscpu 2>/dev/null | grep 'Model name' >> "$OUT/host.txt" || sysctl -n machdep.cpu.brand_string >> "$OUT/host.txt" || true
java -version 2>> "$OUT/host.txt"
echo done
