# SPDX-License-Identifier: AGPL-3.0-or-later
import sys; sys.path.insert(0,'.'); from sweep import err
for kw in ({'zldrive':'f2'},{'zldrive':'g'},{'zldrive':'self'},{'zlrate':.5},{'zlrate':.25},{'zlrate':2.}):
    print(f"{str(kw):20s}",err(**kw),flush=True)
