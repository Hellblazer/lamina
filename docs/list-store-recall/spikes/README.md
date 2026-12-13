# Spikes on the unverified critical assumptions of RDR-102

One directory per assumption, each with its expectation and falsifier written before the run. Code: `RecallSpike`, `SpikeRecall` and `RecallSpikeTest` in `src/test/java/com/hellblazer/lamina/cortical/listparse/recallspike/`, the public face of the study's draw in `ListRecallSpikeBridge`. `run.sh` runs them under `lab-remote`.

| directory | assumption | verdict |
| --- | --- | --- |
| `a8-splitting/` | 8, eq 3's term by operator splitting | verified |
| `a7-cue-form/` | 7, the form of the cue's input | verified |
| `a10-carry-over/` | 10, rest between presentations | verified: rest is needed |
| `a11-field-n7/` | 11, a larger field, n = 7 | exact replay holds, settling does not (3 of 8 draws at the cap) |
| `a11-field-n8/` | 11, n = 8 | not completed |

Seeds 11 to 18, the calibration seeds. The lists of these runs are the ones `ListRecallStudy.lists` drew before bead lamina-lja hashed the list seed (commit 7ab218d); the code at that commit and after draws other lists for the same seeds, so a rerun of a spike on the current code is a new draw of lists, not a reproduction. The revisions in each `host.txt` are the commit the run was made on top of; the spike code was uncommitted at the time and is in the commit that records the run (assumption 8's).
