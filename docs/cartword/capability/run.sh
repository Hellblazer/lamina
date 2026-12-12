#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# lamina-1eg: score the cARTWORD capability tests (CartwordCapability) from the repository root, on a lab host:
#   lab-remote -c lab-m --wait 120 --fetch docs/cartword/capability/out -- bash docs/cartword/capability/run.sh SETTINGS OUTFILE [THREADS]
# CW_MAIN names another class of the same package to run with the same arguments (default CartwordCapability); see run-d21.sh.
# SETTINGS is a comma list of D (the default reading), A (reading A), P (printed readings), or a departure name (at reading A or P); OUTFILE is a path under docs/cartword/capability/out.
set -euo pipefail
ROOT=$(pwd)
"$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile=target/cp.txt -Dmdep.includeScope=test >&2
CP="$ROOT/target/test-classes:$ROOT/target/classes:$(cat "$ROOT/target/cp.txt")"
java -cp "$CP" "${CW_MAIN:-com.hellblazer.lamina.cortical.cartword.CartwordCapability}" "$@"
