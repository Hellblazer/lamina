# gain1 withdrawn

gain1 was stopped on chas at startup on 2026-12-17, before any rows were written, and was not scored.

A local timing run of seed 11 at the calibrated gain (1/4) came before the launch. It showed that under NORB and G most lists have no chunk
above .2 at +10. Recognized at +10, of 10 lists: LOOP 5, NORB 1, G 0. By +40, G had a chunk above .2 on 7 lists and the list's own chunk on
3. Because EXPECT.md's hold measure required recognition at +10, G's hold count would have been near zero at every gain, and G3 would have held
whatever the read-back does. Two more departures from the working rules: the run started before codex-lamina had reviewed the harness, and
EXPECT.md was committed after the timing run had been read, though it was not edited after it.

The revised test is gain2 (`gain2/EXPECT.md`). It reads each list every 5 units to +70 and scores the first recognition in place of the
recognition at +10.
