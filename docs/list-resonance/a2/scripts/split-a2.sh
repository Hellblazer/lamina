#!/usr/bin/env bash
# RDR-103 criterion (a) arm a2, draws split by seed range. split-a2.sh <seed0:draws:threads>...  each range is its own JVM and directory.
set -euo pipefail
ROOT=$(pwd)
"$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile="$ROOT/target/list-resonance-cp.txt" -Dmdep.includeScope=test
CP="$ROOT/target/test-classes:$ROOT/target/classes:$(cat "$ROOT/target/list-resonance-cp.txt")"
pids=()
for r in "$@"; do
  IFS=: read -r seed0 draws threads <<< "$r"
  OUT="$ROOT/target/list-resonance/a2-split/s$seed0"; mkdir -p "$OUT"
  { echo "rev $(git -C "$ROOT" rev-parse --short HEAD)"; uname -a; nproc 2>/dev/null || true; java -version 2>&1; date +"start %F %T"; } >> "$OUT/host.txt"
  ( java -Xmx3g -XX:+UseParallelGC -Dresonance.gx=0.021125 -cp "$CP" com.hellblazer.lamina.cortical.kg14.ResonantListStudy bar a2 "$OUT" "$threads" "$draws" 1 "$seed0" > "$OUT/bar.out" 2> "$OUT/bar.err"; rc=$?; date +"end %F %T" >> "$OUT/host.txt"; exit $rc ) &
  pids+=($!)
done
rc=0; for p in "${pids[@]}"; do wait "$p" || rc=1; done
echo "done rc $rc"; exit $rc
