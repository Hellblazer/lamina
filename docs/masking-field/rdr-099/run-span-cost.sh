#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# RDR-099 Phase 1 Step 5 (lamina-fs7.9): the cost of one seed's 440-pass span, measured on 2 passes of the production runner
# (Kg14SpanCost), which decides the seed contingency. Run from the repository root, in the background:
#   lab-remote -c lab-m --fetch target/rdr099-span -- bash docs/masking-field/rdr-099/run-span-cost.sh > lab-out/rdr099-span-cost.log 2>&1
set -euo pipefail
ROOT=$(pwd)
OUT="$ROOT/target/rdr099-span"
mkdir -p "$OUT"
"$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile=cp.txt -Dmdep.includeScope=test
REV=$(git -C "$ROOT" rev-parse --short HEAD 2>/dev/null || echo unknown)
DIRTY=$(git -C "$ROOT" status --porcelain 2>/dev/null | wc -l | tr -d ' ')
java -Drdr099.rev="$REV+$DIRTY-changed-paths" \
  -cp "$ROOT/target/test-classes:$ROOT/target/classes:$(cat "$ROOT/cp.txt")" \
  com.hellblazer.lamina.cortical.kg14.Kg14SpanCost "$OUT"
{ uname -a; lscpu 2>/dev/null | grep 'Model name' || sysctl -n machdep.cpu.brand_string 2>/dev/null || true; nproc 2>/dev/null || true; java -version 2>&1; } > "$OUT/host.txt"
rm -rf "$OUT/records-2pass" "$OUT/records-timing"
echo done
