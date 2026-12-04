# dyad

The circuit-tool dyad research line (ART's RDR-092): a Fuzzy ART / ARTMAP circuit paired with a
tool that answers for it, and the experiments that ask what the pairing does. Code is ported from
the ART repository on demand, when an experiment needs it; nothing else comes across.

The kernel (`com.hellblazer.dyad.art`, `src/main`) is Fuzzy ART, ARTMAP with the 1991 and counting
(FAMR) map fields, the ARGMAX, SET and LIKELIHOOD primes, and match tracking (MT+) with a working
vigilance. It reproduces ART's float arithmetic exactly, in ART's operation order, so that an
experiment run here is byte-identical to the same run in ART. The harnesses
(`com.hellblazer.dyad.experiment`, `src/test`) are experiments 3 (overlap), 4 (likelihood prime,
box-growth probe) and 5 (teacher through match tracking).

## Build

Java 25 and Maven 3.9, no other dependencies.

    mvn test

runs the unit tests; every experiment test is skipped without `-Ddyad.experiment=true`.

## Experiments

Experiments are heavy; run them on a lab host, not a laptop. Each is a test method,
run with `-Ddyad.experiment=true` and, for 3 to 5, `-Ddyad.train=1000`. `-Ddyad.threads=N` sets the
parallelism. Output goes to `target/dyad-experiment-3`, `-4`, `-5` and `target/dyad-box-growth`.

    mvn test -Dtest=OverlapExperimentTest#matrix    -Ddyad.experiment=true -Ddyad.train=1000
    mvn test -Dtest=LikelihoodExperimentTest#matrix -Ddyad.experiment=true -Ddyad.train=1000
    mvn test -Dtest=BoxGrowthProbeTest#probe        -Ddyad.experiment=true -Ddyad.train=1000
    mvn test -Dtest=TeacherExperimentTest#signal    -Ddyad.experiment=true -Ddyad.train=1000

Experiments 4 and 5 check that experiment 3's `matrix.csv` is newer than the kernel classes they
watch, and (experiment 5) that its SHA-256 matches the committed hash: run experiment 3 first, on
the code under test.

## Reproduction reference

`reference/SHA256SUMS` lists the SHA-256 of every file experiments 3 and 4 write (matrices,
per-trial files, reports), from the port's first run on 2026-12-04. Every file but one equals ART's
output at commit 9f919b84 byte for byte; experiment 3's `overlap.md` differs in one line of prose,
which names the renamed helper class `GrainReadouts`. A kernel change that should not move the
experiments must leave these sums unchanged:

    cd target && find dyad-experiment-3 dyad-experiment-4 -type f | sort | xargs shasum -a 256 | diff - ../reference/SHA256SUMS

## Design record

`docs/rdr-092/` is RDR-092 and its experiment specifications and results as they stood in ART when
this repository began. New design records start here.

## License

AGPL-3.0-or-later. See `LICENSE`.
