#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# lamina-qio: the spikes on RDR-102's critical assumptions 7, 8, 10 and 11 (RecallSpike). From the repository root, under lab-remote, in the background:
#   lab-remote -c lab-m --wait 180 --fetch target/list-store-recall/<tag> -- bash docs/list-store-recall/spikes/run.sh <tag> suite6 8 > lab-out/<tag>.log 2>&1
#   lab-remote -c lab-m --wait 180 --fetch target/list-store-recall/<tag> -- bash docs/list-store-recall/spikes/run.sh <tag> field 8 7 11 12 13 14 15 16 17 18 > lab-out/<tag>.log 2>&1
# suite6 <threads>: assumptions 8, 7 and 10 on the six-item draws of seeds 11 to 18 (its first run reached the 7200 s cap of lab-run in assumption 10).
# suite6b <threads>: assumption 10 and a check that the cue forms act on c, the part suite6 did not finish.  field <threads> <n> <seed>...: assumption 11 at n items.
set -euo pipefail
ROOT=$(pwd)
TAG=$1
MODE=$2
THREADS=$3
shift 3
OUT="$ROOT/target/list-store-recall/$TAG"
mkdir -p "$OUT"
"$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile="$ROOT/target/list-store-recall-spike-cp.txt" -Dmdep.includeScope=test
CP="$ROOT/target/test-classes:$ROOT/target/classes:$(cat "$ROOT/target/list-store-recall-spike-cp.txt")"
{ echo "rev $(git -C "$ROOT" rev-parse --short HEAD 2>/dev/null || echo unknown)"; uname -a; nproc 2>/dev/null || true; java -version 2>&1; date +"start %F %T"; } > "$OUT/host.txt"
RUN="java -Xmx${HEAP:-8g} -XX:+UseParallelGC -cp $CP com.hellblazer.lamina.cortical.listparse.recallspike.RecallSpike"
case "$MODE" in
  suite6) $RUN suite6 "$OUT" "$THREADS" ;;
  suite6b) $RUN suite6b "$OUT" "$THREADS" ;;
  field) N=$1; shift; $RUN field "$OUT" "$N" "$THREADS" "$@" ;;
  *) echo "unknown mode $MODE"; exit 2 ;;
esac
date +"end %F %T" >> "$OUT/host.txt"
echo done
