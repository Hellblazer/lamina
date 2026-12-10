#!/usr/bin/env bash
set -euo pipefail
GAINS=${GAINS:-"2 3 4"}
ROOT=$(pwd)
"$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile=target/cp.txt -Dmdep.includeScope=test >&2
CP="$ROOT/target/test-classes:$ROOT/target/classes:$(cat "$ROOT/target/cp.txt")"
M=com.hellblazer.lamina.cortical.fillingin.LaminartBoundaryProbe
for g in $GAINS; do
  java -cp "$CP" $M $g 4 9000 9001 9002 9003 > target/probe-$g.txt 2>&1 &
done
wait
for g in $GAINS; do echo "=== input gain $g"; cat target/probe-$g.txt; done
