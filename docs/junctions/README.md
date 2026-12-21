# Junctions between circuits

A junction is a place where one circuit's state feeds another circuit's term. The kit's `Projection` joins areas of one
paper. Every join between papers in main is a hand-written operator split inside a class (`ListRecall`, `ListStore`,
`ResonantList`, the `match` package, the `fillingin` boundaries), so the structure rules that scan one circuit's layers
(`CorticalStructureTest`) never see it. `JunctionStructureTest` scans for these joins and checks them against the two
data files in this directory. The postmortem of 2026-12-21 and bead lamina-tj7.4 are the reason it exists.

The test passes on today's tree because the files list today's tree, mismatches included. It fails on a new junction, a new
write, a new shunting form, and on a listed entry that the source no longer holds, so the files cannot rot. A row that
says `mismatched` is a record of a known problem and is not a fix.

## The three rules

1. Junction declaration. A class that reaches two or more circuit packages is a junction. The circuit packages are
   `cartword`, `listparse`, `kg14`, `laminart`, `lightness`, `fillingin` and `match`. The kit packages (`kernel`,
   `pathway`, `layer`, `module`, `learning`) do not count. A class's own package counts as one, so `ResonantList` in
   `listparse` that imports `kg14` is a junction. A reference counts when it is an import or a fully qualified name in
   code; a name in a comment or a string does not. Every junction class needs at least one row in `junctions.tsv`.
2. Writes outside a layer. In a junction class, an element write (`name[...] =`, `+=`, `-=`, `*=`, `/=`, `++`, `--`) into an
   array the class did not allocate is listed in `outside-writes.tsv`. The class allocated an array when the nearest
   declaration of the name before the write is `= new ...` or `= {...}`, or a bare declaration assigned later. Anything else
   is outside: an alias such as `float[] c = kg.upper().state()`, a method parameter, a loop variable over someone's rows, a
   member of another object (`trace.cued[b][s]`). Allocating a row (`rows[i] = new float[n]`) is not a write.
3. The shunting form with an array operand. `CorticalStructureTest` finds `(a - b) *` when both operands are plain names, so
   `(1f - c[at]) *` escapes it. This rule finds `(a - b) *`, `(a + b) *` and the same product with the parenthesis on the
   right (`* (a - b)`, `*= (a - b)`) when an operand is an array element, in every source except `kernel/Kernels.java`,
   which owns the form. A call such as `Math.abs(a - b[i]) *` is not the form. Each hit is listed in `outside-writes.tsv`
   with rule `shunt`, or removed.

Entries are matched by class and by the line's text with all whitespace removed and comments dropped, never by line number,
so edits elsewhere in a file do not disturb them. Two identical lines in one class are one entry with `count` 2; a
count that differs from the source fails.

## junctions.tsv

One row per coupling at a class. The same audit junction can have a row in two classes. Tab-separated, one header line.

| column | content |
| --- | --- |
| `id` | the audit's junction id (J1 to J20 of T2 `dyad/postmortem-assembly-1`), a letter suffix where the audit's row is split, `SL1` and `LB1` for joins the audit did not number, then `/` and the class's simple name, so ids are unique |
| `class` | package and class, as `listparse.ResonantList` |
| `upstream_state`, `upstream_paper` | the variable that leaves its circuit, and the paper it comes from |
| `downstream_term`, `downstream_paper` | the term or signal function that reads it, and its paper |
| `signal_band` | the downstream signal function with its half-point, or the band where it is graded, and where the upstream value falls against it |
| `range` | the range the upstream state takes, with the record that measured it, or `not measured`. A range that was computed from constants or an equation says `computed`. The cell must contain `measured` or `computed` |
| `time_base` | ms per unit of each side, or `none stated`. The cell must contain `ms per unit` or `none stated` |
| `status` | `matched`, `mismatched`, `switch-by-design` or `not checked` |
| `bead` | the bead that carries the open work, or `none`. A `mismatched` row names a bead |
| `anchor` | a short piece of the class's source that implements the coupling, compared with whitespace removed. When the class no longer holds it the row fails, so a row cannot outlive the code it describes |
| `source` | where the row's facts come from: a record, an audit entry, a file and line |

No row is `matched` today. `matched` says the audit or a measurement found the signal's graded band on the upstream's range, or the scale shared. It
does not say a run confirmed the downstream result. `not checked` says nothing was compared, and the later step of
lamina-tj7.4 (measuring each upstream state's operating range in a short run) is what fills those rows in. A
`switch-by-design` row has `reason:` in `signal_band` followed by the cited reason; without a reason the row fails.

Some audit junctions have no class row because the coupling is inside one circuit's package or in test code: J11 (the
instar and outstar laws inside each circuit), J16 (donor constants inside LAMINART), J17 and J18 (cARTWORD and rank
constants), J20 (RDR-103's delay grid, a test harness). They are outside what an import scan can see.

## outside-writes.tsv

| column | content |
| --- | --- |
| `rule` | `write` or `shunt` |
| `class` | package and class |
| `line` | the source line with whitespace removed and comments dropped |
| `count` | how many times that line occurs in the class |
| `state` | what is written, or what the form acts on |
| `reason` | why it is there |
| `bead` | the bead that introduced it, or `none` |

A line that is both a write and a shunting form has one row of each rule. `write` rows are only for junction classes;
`shunt` rows cover the whole tree.

Not built yet, and open on lamina-tj7.4: measuring each upstream state's range in a short run, failing when a signal's graded band misses that range, a time base per protocol (every row says `none stated` for at least one side and passes), and calibrated constants that carry their conditions. Until then a new junction passes once its author writes a row with any status, and a `measured:` claim is checked only for naming a tracked record.

The rows with `reason` text on KG14's chunk activity `c` or LIST PARSE's `Y` record a second writer besides the layer that
owns the state. Several bypass the kit's single-writer rule, which scans layers only (and instantiates `CartwordCircuit`
alone). They are listed, not changed: this directory records them and does not touch the kit.

## What the rules still let through

- A write made by a call rather than by an element assignment: `System.arraycopy` into a state array,
  `Arrays.fill(pc.input(), 0f)`, a setter such as `pc.setNoise(...)`.
- An alias assigned later from a call: a field or local declared `float[] x;` and set by `x = module.state()` counts as the
  class's own, because the scan reads the declaration, not the assignment. An alias declared with its call
  (`float[] x = module.state()`) is seen.
- A statement written over several lines is matched by the physical line that holds the target.
- A class in a kit package that imports two circuit packages is a junction too. A class that reaches a second circuit by
  reflection, or only through an interface another class hands it, is not seen.
- The rules look at structure. Whether a listed `matched` row is still true after the circuits change is not checked; the
  `anchor` only shows the coupling is still in the class.
