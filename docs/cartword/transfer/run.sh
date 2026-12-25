#!/bin/sh
# SPDX-License-Identifier: AGPL-3.0-or-later
# run.sh <out>: the 36 conditions and their controls, from the repository root (about 40 seconds on 10 cores)
set -e
./mvnw -q test-compile dependency:build-classpath -Dmdep.outputFile=target/cp.txt -Dmdep.includeScope=test
java -cp "target/test-classes:target/classes:$(cat target/cp.txt)" com.hellblazer.lamina.cortical.cartword.CartwordTransferProbe "${1:?out}"
