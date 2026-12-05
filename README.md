# dyad

Research code for adaptive resonance theory (ART) and Stephen Grossberg's laminar cortical circuits, in
Java. Every model here is built by numerical integration of published equations, term by term, and is
tested against the paper's equations and figures rather than tuned to look right.

The repository holds two lines of work.

The laminar cortical kit (`com.hellblazer.dyad.cortical`, design record `docs/rdr/RDR-093`) builds the
six-layered cortical circuit once, as reusable parts: one class per layer role (layer 6, layer 4,
layers 2/3), typed pathway terms, cortical areas and the projections between them. Its first assembly is
cARTWORD, Grossberg and Kazerounian's model of conscious speech perception and phonemic restoration
([JASA 130(1), 440-460, 2011](https://doi.org/10.1121/1.3589258)). The same layer classes run both of
cARTWORD's cortical areas.

Ports of published working-memory and masking-field models (`com.hellblazer.dyad.dynamics`): the
Kazerounian and Grossberg (2014) item working memory and masking field, and the LIST PARSE circuit of
Grossberg and Pearson (2008). Their replication reports are in `docs/masking-field`, including where a
published figure does not follow from the printed equations.

## Build

Java 25 and Maven 3.9.

    mvn test

runs the unit, fidelity and figure tests.

## How the cARTWORD port is checked

`docs/cartword` holds the reference material the port is judged against. Nothing in it comes from the
port, and the paper itself is not included.

- `transcription.md`: the equations and constants transcribed from the page images.
- `probe/`: an independent double-precision implementation in Python, and its traces.
- `digitize/` and `data/`: the published figures digitized, with a reading uncertainty for each value.
- `probe/expected.tsv`: every target, with the verdict the reference predicts.
- `bench/`: JMH logs for the performance figures quoted in the design record.

The Java tests then check the port at four levels:

- Each equation term against an independent right-hand side, with deliberate errors that must be caught.
- The full circuit against the reference traces.
- A hand-fused implementation of the same step.
- Source scans: every number in the code cites its source, and the shunting equation has one owner.

## Provenance

This code was first written in a companion repository, ART, which is not public. Design records cite
ART commits and issue ids for provenance; those references are kept as written but cannot be followed
from here. Everything needed to build, test and check the models is in this repository.

## Design records

`docs/rdr` holds the design records (RDRs).

## License

AGPL-3.0-or-later. See `LICENSE`.
