# Social card

`social-card.png` (1280 x 640) is the repository's GitHub social preview. `make_card.py` draws it from committed run records, so the
card shows real output:

- top: LAMINART's V2 layer 2/3 boundary at the end of the filling-in run, displays 00 and 16 (`docs/fillingin/laminart-f3-boundary/`);
- bottom: the KG14 masking field choosing a list's chunk. Bright lines are the list's chunk (c_J), faint lines its strongest rival
  (c_S), for lists of 1 to 4 items at seed 0, on fields of 205 and 3,609 chunks (`docs/masking-field/kg14-scale-study/trace-cfn.tar.gz`).

Regenerate from the repository root with `python3 docs/figures/social-card/make_card.py`, then upload the PNG under the repository's
Settings, General, Social preview (GitHub has no API for it).
