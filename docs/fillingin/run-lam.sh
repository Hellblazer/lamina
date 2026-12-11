#!/usr/bin/env bash
# from the repository root: lab-remote -c lab-l --wait 120 --fetch docs/fillingin/laminart-run-score12.txt -- env HEAP=14g bash docs/fillingin/run-lam.sh score12 10 5.6 16 docs/fillingin/laminart-run-score12.txt
set -euo pipefail
ROOT=$(pwd)
"$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile=target/cp.txt -Dmdep.includeScope=test >&2
CP="$ROOT/target/test-classes:$ROOT/target/classes:$(cat "$ROOT/target/cp.txt")"
java -Xmx${HEAP:-12g} ${JAVA_OPTS:-} -cp "$CP" com.hellblazer.lamina.cortical.fillingin.FillingInLaminartCapability "$@"
