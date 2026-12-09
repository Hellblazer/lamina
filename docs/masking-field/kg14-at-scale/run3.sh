#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# lamina-377, third run: A at 3,609 chunks stratified by list length, seeds 5 and 6: every list of 1 to 3 items (585 a field)
# and 300 random 4-item lists.
#   lab-remote -c lab-m --host qwent --wait 480 --fetch docs/masking-field/kg14-at-scale/records-strata -- \
#     bash docs/masking-field/kg14-at-scale/run3.sh > <scratchpad>/at-scale3.log 2>&1
set -euo pipefail
ROOT=$(pwd)
OUT="$ROOT/docs/masking-field/kg14-at-scale/records-strata"
mkdir -p "$OUT"
"$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile="$ROOT/target/l377-cp.txt" -Dmdep.includeScope=test
CP="$ROOT/target/test-classes:$ROOT/target/classes:$(cat "$ROOT/target/l377-cp.txt")"
{ echo "rev $(git -C "$ROOT" rev-parse --short HEAD 2>/dev/null || echo unknown)"; uname -a; nproc 2>/dev/null || true; java -version 2>&1; date +"start %F %T"; } > "$OUT/host.txt"
java -Xmx12g -XX:+UseParallelGC -cp "$CP" com.hellblazer.lamina.cortical.kg14.Kg14AtScale strata "$OUT" "A" 9 5,6 300 2
date +"end %F %T" >> "$OUT/host.txt"
echo done
