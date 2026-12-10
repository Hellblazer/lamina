#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# lamina-63u: the fixed-point diagnostic (Kg14CapabilityFixedPoint). Run from the repository root; about 5.5 minutes on a laptop core:
#   bash docs/masking-field/rdr-099/capability/run-fixed-point.sh [seed] [alpha]
set -euo pipefail
ROOT=$(pwd)
SEED=${1:-5}
ALPHA=${2:-1.0}
OUT="$ROOT/target/rdr099-fixed-point"
mkdir -p "$OUT"
"$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile=cp.txt -Dmdep.includeScope=test
java -cp "$ROOT/target/test-classes:$ROOT/target/classes:$(cat "$ROOT/cp.txt")" \
  com.hellblazer.lamina.cortical.kg14.Kg14CapabilityFixedPoint "$OUT" "$SEED" "$ALPHA"
