#!/usr/bin/env bash
# RDR-103 criterion (a) arm a2, one JVM and one directory per seed, so a finished draw is kept when the run is stopped.
# split-a2-each.sh <parallel> <seed>...   A seed with a verdict.txt is skipped.
# The first starts are staggered, since each JVM opens with the 3-thread control.
set -euo pipefail
export ROOT=$(pwd)
"$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile="$ROOT/target/list-resonance-cp.txt" -Dmdep.includeScope=test
export CP="$ROOT/target/test-classes:$ROOT/target/classes:$(cat "$ROOT/target/list-resonance-cp.txt")"
one() {
  i=$1 par=$2 seed=$3; OUT="$ROOT/target/list-resonance/a2-each/s$seed"
  [ -e "$OUT/verdict.txt" ] && { echo "seed $seed already done"; return 0; }
  [ "$i" -lt "$par" ] && sleep $((i / 2 * 170))
  mkdir -p "$OUT"
  { echo "rev $(git -C "$ROOT" rev-parse --short HEAD)"; uname -a; java -version 2>&1; date +"start %F %T"; } >> "$OUT/host.txt"
  rc=0
  java -Xmx2g -XX:+UseParallelGC -XX:ParallelGCThreads=2 -Dresonance.gx=0.021125 -cp "$CP" com.hellblazer.lamina.cortical.kg14.ResonantListStudy bar a2 "$OUT" 1 1 1 "$seed" > "$OUT/bar.out" 2> "$OUT/bar.err" || rc=$?
  date +"end %F %T" >> "$OUT/host.txt"
  echo "seed $seed rc $rc"
  return $rc
}
export -f one
par=$1; shift; i=0
for s in "$@"; do echo "$i $par $s"; i=$((i+1)); done | xargs -P "$par" -L 1 bash -c 'one "$@"' _
echo done
