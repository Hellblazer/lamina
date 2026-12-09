#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# lamina-377: the KG14 field at scale, the printed pool (chosen) beside size-normalized masking (A) and the softmax pool (B).
# Run from the repository root under lab-remote, in the background, with the records fetched back:
#   lab-remote -c lab-m --host qwent --wait 480 --fetch docs/masking-field/kg14-at-scale/records -- \
#     bash docs/masking-field/kg14-at-scale/run.sh > <scratchpad>/at-scale.log 2>&1
# Phases, in order: step cost (batch 1, alone on the grant), order and 20% noise at 205 chunks (seeds 5-9), every list of every
# field at 64, 205, 1,099 and 3,609 chunks (seeds 5-9, five fields at a time). Each record row is appended as its trial ends.
set -euo pipefail
ROOT=$(pwd)
OUT="$ROOT/docs/masking-field/kg14-at-scale/records"
mkdir -p "$OUT"
"$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile="$ROOT/target/l377-cp.txt" -Dmdep.includeScope=test
CP="$ROOT/target/test-classes:$ROOT/target/classes:$(cat "$ROOT/target/l377-cp.txt")"
RUN="java -Xmx12g -XX:+UseParallelGC -cp $CP com.hellblazer.lamina.cortical.kg14.Kg14AtScale"
CANDS="chosen;A;B"
SEEDS="5,6,7,8,9"
{ echo "rev $(git -C "$ROOT" rev-parse --short HEAD 2>/dev/null || echo unknown)"; uname -a; lscpu 2>/dev/null | grep 'Model name' || true; nproc 2>/dev/null || true; java -version 2>&1; } > "$OUT/host.txt"
date +"start cost %F %T" >> "$OUT/host.txt"
$RUN cost "$OUT" "$CANDS" 4,5,6,7,8,9
date +"start order-noise %F %T" >> "$OUT/host.txt"
$RUN ordernoise "$OUT" "$CANDS" "$SEEDS" 5
date +"start scale %F %T" >> "$OUT/host.txt"
$RUN scale "$OUT" "$CANDS" 4,5,7,9 "$SEEDS" 8
date +"end %F %T" >> "$OUT/host.txt"
echo done
