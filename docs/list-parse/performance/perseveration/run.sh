#!/bin/sh
# SPDX-License-Identifier: AGPL-3.0-or-later
# run.sh: every arm, step size and length, and the comparison with the record, from the repository root
set -e
D=docs/list-parse/performance/perseveration
./mvnw -q test-compile dependency:build-classpath -Dmdep.outputFile=target/cp.txt -Dmdep.includeScope=test
java -cp "target/test-classes:target/classes:$(cat target/cp.txt)" com.hellblazer.lamina.cortical.listparse.PrintedMotorProbe "$D"
python3 $D/summarize.py > $D/summary.txt
