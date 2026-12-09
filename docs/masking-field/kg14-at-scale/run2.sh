#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# lamina-377, second run, after the owner changed the design from every list to a random sample at 3,609 chunks
# (460 lists a field, seeds 5 and 6, candidates chosen and A; B dropped for its steals at 1,099). Also reruns B at 1,099
# chunks, seed 9, for the list-level record of its 7 steals (the first run's misses.tsv was not fetched).
#   lab-remote -c lab-m --host qwent --wait 480 --fetch docs/masking-field/kg14-at-scale/records-sampled -- \
#     bash docs/masking-field/kg14-at-scale/run2.sh > <scratchpad>/at-scale2.log 2>&1
set -euo pipefail
ROOT=$(pwd)
OUT="$ROOT/docs/masking-field/kg14-at-scale/records-sampled"
mkdir -p "$OUT"
"$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile="$ROOT/target/l377-cp.txt" -Dmdep.includeScope=test
CP="$ROOT/target/test-classes:$ROOT/target/classes:$(cat "$ROOT/target/l377-cp.txt")"
RUN="java -Xmx12g -XX:+UseParallelGC -cp $CP com.hellblazer.lamina.cortical.kg14.Kg14AtScale"
{ echo "rev $(git -C "$ROOT" rev-parse --short HEAD 2>/dev/null || echo unknown)"; uname -a; nproc 2>/dev/null || true; java -version 2>&1; date +"start %F %T"; } > "$OUT/host.txt"
$RUN scale "$OUT" "B" 7 9 1
$RUN sample "$OUT" "chosen;A" 9 5,6 460 4
date +"end %F %T" >> "$OUT/host.txt"
echo done
