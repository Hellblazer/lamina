#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# lamina-uii.2. Run from the repository root under lab-remote. See sensitivity.md.
set -euo pipefail
mode=${1:?pilot, recall or transfer}
case "$mode" in pilot|recall|transfer) ;; *) echo "unknown mode $mode" >&2; exit 2 ;; esac
out="target/store-sensitivity/$mode"
mkdir -p "$out"
./mvnw -q -DskipTests test-compile dependency:build-classpath \
    -Dmdep.outputFile="$PWD/$out/cp.txt" -Dmdep.includeScope=test
cp_path="target/test-classes:target/classes:$(cat "$out/cp.txt")"
java -Xmx${HEAP:-6g} -XX:+UseParallelGC -cp "$cp_path" \
    com.hellblazer.lamina.cortical.kg14.StoreSensitivity "$mode" "${2:-4}" | tee "$out/rows.tsv"
