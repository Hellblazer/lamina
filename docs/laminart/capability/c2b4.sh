#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# lamina-88e, RDR-101 Step 4 (c2b4): the C2b measure on the c2b4 stimulus under the sequential rule, one invocation, from the repository root:
#   lab-remote -c lab-m -- bash docs/laminart/capability/c2b4.sh K THREADS R [OUTDIR]
# K is 2 (the print's planes, the comparison to c2b3's record) or 12 (RDR-101's circuit; AM from the calibration is appended as am=).
# R is C2b's V2 ratio (C30 - C60) / C0 for the go/no-go of look 1: E = R g0 against 0.488 s_hat. The output is OUTDIR/c2b4-core5-cg4-kK.txt
# (default docs/laminart/capability/out). Rerunning the same command resumes the file. The run takes -Xmx12g -Dlamina.cortical.rateCheck=true.
set -euo pipefail
K=${1:?K: 2 or 12}
T=${2:-8}
R=${3:?R: the ratio of the go/no-go}
OUT=${4:-docs/laminart/capability/out}
ROOT=$(pwd)
SPEC="core5-cg4:wp=0.5254,cg=4,lam=0.9897,tp1=0.7801,gam=0.2582,K=$K"
if [ "$K" = 12 ]; then SPEC="$SPEC,am=${AM:?AM: the calibrated A_m, in the environment}"; fi
"$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile=target/cp.txt -Dmdep.includeScope=test >&2
CP="$ROOT/target/test-classes:$ROOT/target/classes:$(cat "$ROOT/target/cp.txt")"
mkdir -p "$OUT"
java -Xmx12g -Dlamina.cortical.rateCheck=true -cp "$CP" com.hellblazer.lamina.cortical.laminart.LaminartCapabilityKit "$SPEC" c2b4 2001 "$T" "$OUT/c2b4-core5-cg4-k$K.txt" sequential "$R"
