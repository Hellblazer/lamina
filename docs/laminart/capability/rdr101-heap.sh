#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# lamina-82r.22: the heap of one K = 12 calibration circuit by lattice, from the repository root, on a lab host:
#   lab-remote -c lab-m -- bash docs/laminart/capability/rdr101-heap.sh [ROWSxCOLS ...] > lab-out/rdr101-heap.txt
set -euo pipefail
ROOT=$(pwd)
"$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile=target/cp.txt -Dmdep.includeScope=test >&2
CP="$ROOT/target/test-classes:$ROOT/target/classes:$(cat "$ROOT/target/cp.txt")"
java -Xmx12g -cp "$CP" com.hellblazer.lamina.cortical.laminart.Rdr101Heap "$@"
