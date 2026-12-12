#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# lamina-uii, the RDR-103 spikes. Run from the repository root under lab-remote, in the background:
#   lab-remote -c lab-m --fetch target/list-resonance/<tag> -- bash docs/list-resonance/spikes/run.sh <tag> <threads> <a|b|c|d|e> > lab-out/list-resonance-<tag>.log 2>&1
# Calibration seeds 11 to 18 only; the spike mains refuse any other seed.
set -euo pipefail
ROOT=$(pwd)
TAG=$1
THREADS=${2:-8}
MODE=${3:?mode a, b, c, d or e}
OUT="$ROOT/target/list-resonance/$TAG"
mkdir -p "$OUT"
"$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile="$ROOT/target/list-resonance-cp.txt" -Dmdep.includeScope=test
CP="$ROOT/target/test-classes:$ROOT/target/classes:$(cat "$ROOT/target/list-resonance-cp.txt")"
{ echo "rev $(git -C "$ROOT" rev-parse --short HEAD 2>/dev/null || echo unknown)"; uname -a; nproc 2>/dev/null || true; java -version 2>&1; date +"start %F %T"; } > "$OUT/host.txt"
J="java -Xmx${HEAP:-8g} -XX:+UseParallelGC -cp $CP"
SEEDS="11 12 13 14 15 16 17 18"
case "$MODE" in
  a) $J com.hellblazer.lamina.cortical.listparse.spike.GateRecallSpike "$OUT" "$THREADS" $SEEDS | tee "$OUT/gate.out" ;;
  b) $J com.hellblazer.lamina.cortical.listparse.spike.ModulatoryStoreSpike "$OUT" "$THREADS" $SEEDS | tee "$OUT/modulatory.out" ;;
  c) $J com.hellblazer.lamina.cortical.kg14.spike.TransferSpike "$OUT" "$THREADS" $SEEDS | tee "$OUT/transfer.out" ;;
  d) $J com.hellblazer.lamina.cortical.listparse.spike.XAmplitudeSpike "$OUT" "$THREADS" $SEEDS | tee "$OUT/xamplitude.out" ;;
  e) $J com.hellblazer.lamina.cortical.listparse.spike.GateLoadHoldSpike "$OUT" "$THREADS" $SEEDS | tee "$OUT/loadhold.out" ;;
  *) echo "unknown mode $MODE"; exit 2 ;;
esac
date +"end %F %T" >> "$OUT/host.txt"
echo done
