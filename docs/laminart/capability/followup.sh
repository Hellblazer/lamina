#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# lamina-n9v: the FP64 samples the first confirmation left short (C1 offset and decay at n 12, C2a extended to 24), C3 and C4 on the print, then the
# laminart tests and CorticalStructureTest:
#   lab-remote -c lab-m --wait 240 -- bash docs/laminart/capability/followup.sh 'SETTING_SPEC' > out.txt 2>&1
set -euo pipefail
ROOT=$(pwd)
SPEC=$1
"$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile=target/cp.txt -Dmdep.includeScope=test >&2
CP="$ROOT/target/test-classes:$ROOT/target/classes:$(cat "$ROOT/target/cp.txt")"
java -cp "$CP" com.hellblazer.lamina.cortical.laminart.LaminartCapability "$SPEC" c1od 12 1 8
java -cp "$CP" com.hellblazer.lamina.cortical.laminart.LaminartCapability "$SPEC" c2a 24 1 8
echo "=== print, for comparison ==="
java -cp "$CP" com.hellblazer.lamina.cortical.laminart.LaminartCapability print c3,c4 12 1 8
echo "=== tests ==="
"$ROOT/mvnw" test -Dtest='com.hellblazer.lamina.cortical.laminart.*Test,CorticalStructureTest' 2>&1 | grep -E "Tests run:|ERROR|FAIL|BUILD" | tail -40
