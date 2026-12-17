# Second grading of r093-05, round 1 (Codex)

Written by scripts/codex-call (read-only Codex turn, session 01a285fa-cd7a-7072-8b22-b910a77dcc42) on 2026-12-17 from the brief that names only the committed records. Local absolute paths are shortened to repository paths.

grade: **B**

condition-1: **PASS.** The committed registration meets the checks in `Registrations.java`. Its four versions are append-only, the code and scorer pins resolve, and the reserved range holds 1,000 positions against a required 800. I checked the rules against the committed files without running Maven. [RegistrationTest.java:35](src/test/java/com/hellblazer/lamina/cortical/RegistrationTest.java:35), [registration:6](docs/ledger/registrations/r093-05-w2a-det.md:6)

condition-2: **PASS.** Git ancestry puts section 1 (`ca50a32`), approval and both hashes (`134e4f6`), scorer (`1eff30d`), and the scorer pin (`17570dd`) before the first committed confirmation data and run record (`3112c0f`). SHA-256 of the revealed round-1 seed matches `0113e64a…b8e3c`. Round 2 has a distinct, well-formed hash in the approval commit and no seed reveal in the round-1 records. [Registration:20](docs/ledger/registrations/r093-05-w2a-det.md:20), [run record:5](docs/ledger/confirmations/r093-05-w2a-det/round-1.md:5)

condition-3: **FAIL.** The numerical confirmation passed. I reproduced the shuffle and verified that its first 100 positions are unique, lie within `1000000–1000999`, and match the run record, lab command, result TSV, and vault in order. The vault’s 400 cARTWORD exploration rows cover positions `0–399`, and every one gives the session as `unknown`. The confirmation label matches section 2 and passes the vault’s literal string comparison, but the committed records do not establish that the runner was a separate session from the producer. [Run record:2](docs/ledger/confirmations/r093-05-w2a-det/round-1.md:2), [vault:13](docs/ledger/vault.tsv:13), [vault:413](docs/ledger/vault.tsv:413), [VaultTest.java:177](src/test/java/com/hellblazer/lamina/cortical/VaultTest.java:177)

p-value: **0.0000265613988875875**. The 100 data rows sum to 100 passes. At the boundary of the registered null \(p \le 0.90\), the exact one-sided binomial tail is \(0.90^{100}\), below \(0.05/2 = 0.025\). [Result TSV:2](docs/cartword/confirm-w2a-det/round-1.tsv:2), [registration:11](docs/ledger/registrations/r093-05-w2a-det.md:11)

claim-wording: The counts and threshold match. For precision, the row should say “At reading D, with the middle item replaced by deterministic one-fifth-amplitude noise, more than 90% of trials meet W2a: the word chunk leads while the final item resonates, the three items are perceived in order, and the rival’s distinct items are unperceived. Exploration passed 150/150 and the reserved round passed 100/100.” [Ledger:22](docs/ledger/ledger.tsv:22), [exploration result:3](docs/cartword/capability/out/verdicts-readout.tsv:3), [scorer:39](src/test/java/com/hellblazer/lamina/cortical/cartword/CartwordConfirm.java:39), [W2a predicate:485](src/test/java/com/hellblazer/lamina/cortical/cartword/CartwordCapability.java:485)

defects:

1. **Grade-changing.** The vault leaves every relevant exploration session `unknown`, and the run record supplies a descriptive session label without a verifiable session ID. The literal comparison therefore cannot establish the independence required for A. [Vault:13](docs/ledger/vault.tsv:13), [run record:2](docs/ledger/confirmations/r093-05-w2a-det/round-1.md:2)
2. **No additional grade change.** The log records the host, command, and outcome but omits the executed HEAD, tree status, architecture, and JVM version. The scorer was added after the registered model commit. The relevant committed model code matches across the pins, but the log cannot verify which tree the host executed. [Lab log:1](docs/ledger/confirmations/r093-05-w2a-det/round-1-lab-remote.log:1), [run record:3](docs/ledger/confirmations/r093-05-w2a-det/round-1.md:3)
3. **No grade change.** The registration’s prose omits the percept-order and rival-silence checks. Its pinned W2a reference fixes the scored predicate before the run, and the scorer implements it. [Registration:11](docs/ledger/registrations/r093-05-w2a-det.md:11), [scorer:46](src/test/java/com/hellblazer/lamina/cortical/cartword/CartwordConfirm.java:46)

least-trusted: The link from the recorded audit label to a genuinely separate session. The cheapest check is to recover the session IDs from the original exploration and lab-launch records and compare them, without rerunning the simulation.

Audit disclosure: The ledger grade cell stayed masked and the other grader’s file stayed unopened. An initial `git log` exposed the prior verdict in a commit subject before I reached mine.