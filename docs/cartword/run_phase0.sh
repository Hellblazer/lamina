#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# Reproduce RDR-093 Phase 0 artifacts. Needs poppler (pdftoppm), python3 with numpy and Pillow, and the paper:
#   Grossberg & Kazerounian (2011) JASA 130(1) 440-460, as PDF (pages 9-12 of the PDF = journal pp. 448-451).
# Usage: docs/cartword/run_phase0.sh <paper.pdf> <scratch dir>
set -euo pipefail
pdf=$1; work=$2; here=$(cd "$(dirname "$0")" && pwd)
mkdir -p "$work/hi"
pdftoppm -r 600 -f 9 -l 12 -png "$pdf" "$work/hi/cw"
python3 -I "$here/digitize/digitize.py" "$work/hi" "$here/data"
python3 -I "$here/digitize/events.py" "$here/data" > /dev/null
python3 -I "$here/digitize/fig4_gate.py" "$work/hi/cw-10.png" "$here/data/digitized_events.tsv"
python3 -I "$here/probe/fit_time_unit.py" "$here/data/digitized_events.tsv" | tee "$here/probe/time_unit_fit.tsv"
python3 -I "$here/probe/export.py" "$here/probe/out" > /dev/null
python3 -I "$here/probe/make_expected.py" "$here/data/digitized_events.tsv" "$here/probe/out/probe_events.tsv" \
  "$here/probe/expected.tsv" > /dev/null
# Digitized quantities expected.tsv does not list (make_ungated.py reads its paths relative to probe/)
(cd "$here/probe" && python3 -I make_ungated.py)
# The printed readings (amplitude 0.1, f2([C Z]+), Z^L depleted by C^L), closed-loop traces only: what the
# printed-reading test pins production to
python3 -I "$here/probe/export.py" "$here/probe/out/printed" printed > /dev/null
