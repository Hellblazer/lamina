#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# lamina-n9v: run LaminartCapability (the capability harness) from the repository root, on a lab host:
#   lab-remote -c lab-m --wait 120 -- bash docs/laminart/capability/run.sh ARGS...
# ARGS are LaminartCapability's own: "SETTING MEASURES N SEED THREADS [OUTFILE]", "search N SEED THREADS OUT FIRST",
# or "evalspecs FILE THREADS SEED". "kit SETTING MEASURES SEED THREADS [OUTFILE [RULE [R]]]" runs the measures on the production kit circuit instead; RULE is kit (the 12-then-12 default) or sequential (RDR-101 Step 9: c1, c2a, c2b2, c2b3, appended look by look and resumed from a file with a matching header; R is C2b's V2 ratio for the header). Output goes to stdout; the compile noise goes to stderr.
set -euo pipefail
ROOT=$(pwd)
"$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile=target/cp.txt -Dmdep.includeScope=test >&2
CP="$ROOT/target/test-classes:$ROOT/target/classes:$(cat "$ROOT/target/cp.txt")"
if [ "${1:-}" = "kit" ]; then # the production kit circuit: kit SETTING MEASURES SEED THREADS [OUTFILE]
  shift
  java -cp "$CP" com.hellblazer.lamina.cortical.laminart.LaminartCapabilityKit "$@"
else
  java -cp "$CP" com.hellblazer.lamina.cortical.laminart.LaminartCapability "$@"
fi
