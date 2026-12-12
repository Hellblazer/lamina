#!/usr/bin/env bash
# from the repository root: lab-remote -c lab-m --fetch docs/fillingin/cost-run.txt -- bash docs/fillingin/run-cost.sh docs/fillingin/cost-run.txt
set -euo pipefail
ROOT=$(pwd)
"$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile=target/cp.txt -Dmdep.includeScope=test >&2
CP="$ROOT/target/test-classes:$ROOT/target/classes:$(cat "$ROOT/target/cp.txt")"
java -Xmx${HEAP:-8g} -cp "$CP" com.hellblazer.lamina.cortical.fillingin.DefaultBoundaryCost | tee "${1:-/dev/null}"
