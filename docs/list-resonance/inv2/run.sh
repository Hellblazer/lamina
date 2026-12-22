#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# Resonance investigation, round 2 (diagnostics outside any verdict). Run from the repository root under lab-remote, in the background:
#   lab-remote -c lab-m --fetch target/inv2/<tag> -- bash docs/list-resonance/inv2/run.sh <tag> <mode> > lab-out/inv2-<tag>.log 2>&1
# Modes:
#   r5   ResonantListHandover: positive controls and the 2x2x2 on the passed calibration pairs, G, delays 0 and 32
#   r3   per seed 11 to 18: GapOne (own row against another row), GateDrain (gates held open one at a time), LoopRaiseSplit (check 1b's three arms)
#   r3b  per seed (default 12 to 18): LoopRaiseArms, the read-back source and f1 scale arms, into arms-<seed>.tsv and course-<seed>.tsv
set -euo pipefail
ROOT=$(pwd)
TAG=$1
MODE=${2:?mode r5 or r3}
OUT="$ROOT/target/inv2/$TAG"
mkdir -p "$OUT"
"$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile="$ROOT/target/inv2-cp.txt" -Dmdep.includeScope=test
CP="$ROOT/target/test-classes:$ROOT/target/classes:$(cat "$ROOT/target/inv2-cp.txt")"
{ echo "rev $(git -C "$ROOT" rev-parse --short HEAD 2>/dev/null || echo unknown)"; uname -a; nproc 2>/dev/null || true; java -version 2>&1; date +"start %F %T"; } > "$OUT/host.txt"
case "$MODE" in
  r5) java -Xmx${HEAP:-8g} -XX:+UseParallelGC ${JOPTS:-} -cp "$CP" com.hellblazer.lamina.cortical.kg14.ResonantListHandover "$OUT" "${THREADS:-8}" "${DELAYS:-0,32}" ${R5SEEDS:-} | tee "$OUT/r5.out" ;;
  r3)
    export CP OUT
    printf '%s\n' ${SEEDS:-11 12 13 14 15 16 17 18} | xargs -P "${THREADS:-8}" -I{} bash -c '
      J="java -Xmx1500m -XX:+UseParallelGC -cp $CP"
      $J com.hellblazer.lamina.cortical.kg14.GapOne {} > "$OUT/gapone-{}.txt" 2>&1
      $J com.hellblazer.lamina.cortical.kg14.GateDrain {} > "$OUT/drain-{}.txt" 2>&1
      $J com.hellblazer.lamina.cortical.listparse.LoopRaiseSplit {} > "$OUT/split-{}.tsv" 2>&1' ;;
  r3b)
    export CP OUT
    printf '%s\n' ${SEEDS:-12 13 14 15 16 17 18} | xargs -P "${THREADS:-7}" -I{} bash -c '
      java -Xmx1500m -XX:+UseParallelGC -cp $CP com.hellblazer.lamina.cortical.listparse.LoopRaiseArms {} "$OUT" > "$OUT/arms-{}.log" 2>&1' ;;
  *) echo "unknown mode $MODE" >&2; exit 2 ;;
esac
date +"end %F %T" >> "$OUT/host.txt"
