#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# RDR-101 Phase 1 Step 8 (lamina-82r.11): step cost and heap at K = 2 and 12, one thread's cell table, the thread sweep, and
# construction under -Xmx2g. The runs take -Dlamina.cortical.rateCheck=true (the Euler guard), as every RDR-101 run does; the table in the RDR was
# measured with the guard off, so a rerun here costs a little more per step. Run from the repository root on chas or qwent, never hellmini:
#   lab-remote --host chas -c lab-m --fetch target/rdr101-step8 -- bash docs/laminart/bench/run-rdr101-step8.sh
set -euo pipefail
OUT="$(pwd)/target/rdr101-step8"
mkdir -p "$OUT"
./mvnw -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile=cp.txt -Dmdep.includeScope=test
CP="target/test-classes:target/classes:$(cat cp.txt)"
B=com.hellblazer.lamina.cortical.laminart.LaminartStep8Bench
{ uname -a; lscpu 2>/dev/null | grep -E 'Model name|^CPU\(s\)|Thread|Socket' || true; nproc; free -m 2>/dev/null || true; java -version 2>&1; } > "$OUT/host.txt"
java -Xmx12g -Dlamina.cortical.rateCheck=true -cp "$CP" $B cells > "$OUT/cells.md" 2>&1
java -Xmx12g -Dlamina.cortical.rateCheck=true -cp "$CP" $B scale > "$OUT/scale.md" 2>&1
java -Xmx2g -Dlamina.cortical.rateCheck=true -cp "$CP" $B construct > "$OUT/construct-2g.txt" 2>&1 || echo "construct under 2g failed" >> "$OUT/construct-2g.txt"
cat "$OUT"/*.md "$OUT/construct-2g.txt" "$OUT/host.txt"
