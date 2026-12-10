#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# lamina-n9v: the one confirmation of a setting: C1 to C4 on the FP64 copy at speed 1 (12 stimuli per test), then C1 to C4 on the
# kit circuit (12 stimuli, extended to 36 while a verdict straddles its bar). One compile, one lab-host queue wait:
#   lab-remote -c lab-m --wait 240 -- bash docs/laminart/capability/confirm.sh 'SETTING_SPEC' > out.txt 2>&1
set -euo pipefail
ROOT=$(pwd)
SPEC=$1
"$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile=target/cp.txt -Dmdep.includeScope=test >&2
CP="$ROOT/target/test-classes:$ROOT/target/classes:$(cat "$ROOT/target/cp.txt")"
echo "=== FP64 copy, speed 1 ==="
java -cp "$CP" com.hellblazer.lamina.cortical.laminart.LaminartCapability "$SPEC" c1,c2a,c2b,c3,c4 12 1 8
echo "=== kit circuit ==="
java -cp "$CP" com.hellblazer.lamina.cortical.laminart.LaminartCapabilityKit "$SPEC" c4,c2a,c3,c1,c2b 1 8
