#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# lamina-d21: the records of the 2026-12-12 cARTWORD audit, from the repository root, on a lab host:
#   lab-remote -c lab-m --wait 120 --fetch docs/cartword/capability/out -- bash docs/cartword/capability/run-d21.sh [THREADS]
# out/w2c-boundary.tsv      W2c as the deterministic onset boundary against the paper's 100 ms
# out/readout-rescore.tsv   W1, W2a and W3 under the end-of-run readout and the lead readout (and W2a with the percept order), D, A and P
# out/verdicts-readout.tsv  all scored tests at D, A and P under the harness as it is since lamina-d21 (no W2c row)
# out/noise-eps.tsv, noise-hold.tsv, fig67-mirror.tsv, noise-growth.tsv, noise-winners.tsv   W2a-R and W3-R as properties of the print
# out/noise-eps-fp64.tsv is run apart: python3 docs/cartword/capability/noise_eps_fp64.py (numpy)
set -euo pipefail
THREADS=${1:-8}
OUT=docs/cartword/capability/out
ROOT=$(pwd)
"$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile=target/cp.txt -Dmdep.includeScope=test >&2
CP="$ROOT/target/test-classes:$ROOT/target/classes:$(cat "$ROOT/target/cp.txt")"
P=com.hellblazer.lamina.cortical.cartword
java -cp "$CP" $P.CartwordOnsetBoundary $OUT/w2c-boundary.tsv
java -cp "$CP" $P.CartwordCapabilityReadout D,A,P $OUT/readout-rescore.tsv "$THREADS"
java -cp "$CP" $P.CartwordCapability D,A,P $OUT/verdicts-readout.tsv "$THREADS"
java -cp "$CP" $P.CartwordNoiseAsymmetry $OUT eps hold mirror growth winners
