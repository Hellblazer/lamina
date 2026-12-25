#!/bin/sh
# SPDX-License-Identifier: AGPL-3.0-or-later
# run.sh [threads]: 100 draws of each kind and the fixture control, from the repository root
set -e
D=docs/masking-field/kg14-draws
./mvnw -q test-compile dependency:build-classpath -Dmdep.outputFile=target/cp.txt -Dmdep.includeScope=test
java -cp "target/test-classes:target/classes:$(cat target/cp.txt)" com.hellblazer.lamina.cortical.kg14.Kg14WeightDraws "$D" "${1:-8}" 100 100
python3 $D/summarize.py > $D/summary.txt
