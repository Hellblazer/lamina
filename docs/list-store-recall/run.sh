#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# lamina-qio, the list store and recall bar (ListRecallStudy). Run from the repository root under lab-remote, in the background:
#   lab-remote -c lab-m --fetch target/list-store-recall/<tag> -- bash docs/list-store-recall/run.sh <tag> [threads] > lab-out/list-store-recall-<tag>.log 2>&1
set -euo pipefail
ROOT=$(pwd)
TAG=$1
THREADS=${2:-8}
OUT="$ROOT/target/list-store-recall/$TAG"
mkdir -p "$OUT"
"$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile="$ROOT/target/list-store-recall-cp.txt" -Dmdep.includeScope=test
CP="$ROOT/target/test-classes:$ROOT/target/classes:$(cat "$ROOT/target/list-store-recall-cp.txt")"
{ echo "rev $(git -C "$ROOT" rev-parse --short HEAD 2>/dev/null || echo unknown)"; uname -a; nproc 2>/dev/null || true; java -version 2>&1; date +"start %F %T"; } > "$OUT/host.txt"
# bar <out> <items> <lists per draw> <draws per block> <blocks> <first seed> <threads>
java -Xmx"${HEAP:-8g}" -XX:+UseParallelGC -cp "$CP" com.hellblazer.lamina.cortical.kg14.ListRecallStudy bar "$OUT" 6 10 10 10 100 "$THREADS"
date +"end %F %T" >> "$OUT/host.txt"
echo done
