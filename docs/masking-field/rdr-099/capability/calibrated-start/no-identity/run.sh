#!/bin/sh
# SPDX-License-Identifier: AGPL-3.0-or-later
# From the repository root: lab-remote -c lab-m --fetch docs/masking-field/rdr-099/capability/calibrated-start/no-identity/runs.tsv -- sh docs/masking-field/rdr-099/capability/calibrated-start/no-identity/run.sh
set -e
./mvnw -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile=target/cp.txt -Dmdep.includeScope=test
java -cp "target/test-classes:target/classes:$(cat target/cp.txt)" com.hellblazer.lamina.cortical.kg14.Kg14NoIdentity docs/masking-field/rdr-099/capability/calibrated-start/no-identity/runs.tsv 40 8 5 6 7
