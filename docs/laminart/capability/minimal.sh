#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# lamina-79q: LaminartMinimal (lever drop, C2b diagnosis) on the kit circuit, from the repository root, on a lab host:
#   lab-remote -c lab-m --wait 120 -- bash docs/laminart/capability/minimal.sh eval docs/laminart/capability/out/lever-drop.spec c4,c2a,c3 1 8 > out.txt 2>&1
#   lab-remote -c lab-m --wait 120 -- bash docs/laminart/capability/minimal.sh c2bdiag 'g11n125:wp=...' 24 1 8 > out.txt 2>&1   (also c2bscr)
# NOCOMPILE=1 skips the compile, to run two calls side by side after one compile. A spec line may end in |m1,m2 for its own measures.
set -euo pipefail
ROOT=$(pwd)
[ "${NOCOMPILE:-0}" = 1 ] || "$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile=target/cp.txt -Dmdep.includeScope=test >&2
CP="$ROOT/target/test-classes:$ROOT/target/classes:$(cat "$ROOT/target/cp.txt")"
java -cp "$CP" com.hellblazer.lamina.cortical.laminart.LaminartMinimal "$@"
