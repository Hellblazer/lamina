#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# lamina-8t0 Phase A (Kg14ScaleLearned). Run from the repository root under lab-remote, in the background:
#   lab-remote -c lab-l --wait 120 --fetch target/kg14-scale-learned/<tag> -- bash docs/masking-field/kg14-scale-learned/run.sh <tag> <mode> <args...> > <log> 2>&1
# Modes: pilot <trials> <n,...> | pilot-train <n> <seed> | baseline [threads] | learn <n> <seed,...> | all <n,...> | report
# all: the untrained arms at n = 6 to 9 and the learned arm at each listed n (five draws each), in parallel, one build.
set -euo pipefail
ROOT=$(pwd)
TAG=$1; MODE=$2; shift 2
OUT="$ROOT/target/kg14-scale-learned/$TAG"
mkdir -p "$OUT"
"$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile="$ROOT/target/kg14-scale-learned-cp.txt" -Dmdep.includeScope=test
CP="$ROOT/target/test-classes:$ROOT/target/classes:$(cat "$ROOT/target/kg14-scale-learned-cp.txt")"
RUN="java -Xmx${HEAP:-12g} -XX:+UseParallelGC -cp $CP com.hellblazer.lamina.cortical.kg14.Kg14ScaleLearned"
{ echo "rev $(git -C "$ROOT" rev-parse --short HEAD 2>/dev/null || echo unknown)"; uname -a; lscpu 2>/dev/null | grep 'Model name' || true; nproc 2>/dev/null || true; java -version 2>&1; date +"start %F %T"; } > "$OUT/host-$MODE.txt"
case "$MODE" in
  pilot) $RUN pilot "$1" "$2" ;;
  pilot-train) $RUN pilot-train "$OUT" "$1" "$2" ;;
  baseline) $RUN baseline "$OUT" "${1:-8}" ;;
  learn) $RUN learn "$OUT" "$1" "$2" "${3:-100}" ;;
  all)
    pids=()
    $RUN baseline "$OUT" 8 > "$OUT/baseline.out" 2>&1 & pids+=($!)
    for n in ${1//,/ }; do $RUN learn "$OUT" "$n" 5,6,7,8,9 > "$OUT/learn-n$n.out" 2>&1 & pids+=($!); done
    rc=0
    for p in "${pids[@]}"; do wait "$p" || rc=$?; done
    $RUN report "$OUT" > "$OUT/report.out" 2>&1 || rc=$?
    [ "$rc" -eq 0 ] || { echo "a run failed, rc $rc"; exit "$rc"; } ;;
  report) $RUN report "$OUT" ;;
  *) echo "unknown mode $MODE"; exit 2 ;;
esac
date +"end %F %T" >> "$OUT/host-$MODE.txt"
echo done
