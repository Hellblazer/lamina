# Second transcription of the equations, and reconciliation

One agent transcribed this paper's equations from the page images and checked its own work. Errors survive
that. You make an independent second transcription, then reconcile the two.

Inputs (from the manifest you are given): `note`, `pdf` (read-only; inside a DEVONthink database folder: never
write, move, rename or delete anything there), `pdf_pages`, `pagetext`, `imgdir`. Your own table goes at the
`eq2` path you are given.

Part 1, blind. Do not open the note yet.
1. Find the pages that carry displayed or numbered equations and parameter tables: scan `pagetext`, and for
   pages with little or no text layer look at the image. Images are in `imgdir`; render any that are missing
   or too coarse with `pdftoppm -r 200 -f N -l N -png "<pdf>" "<imgdir>/d"`.
2. From the images only, write `eq2`: a table `label as printed | PDF page | equation transcribed | notes`,
   one row for every numbered or displayed equation in the paper, in page order; then a second table
   `symbol | value | PDF page` for every constant given a numeric value in a parameter table or beside an
   equation. Transcribe exactly: every term, sign, index, summation range, subscript and superscript.

Part 2, reconcile. Now read the note's Equations table and Parameters section.
3. Match rows by label and page. For each pair decide: same, or different. Notation differences that do not
   change the mathematics are the same.
4. For every difference, and every row present in only one table, look at the page again at 300 dpi
   (`-r 300`, cropped if needed) and decide what the page prints. Correct the note's row, or add the missing
   row to the note. If your own row was the wrong one, say so.
5. Append to the note a section "## Equation reconciliation" with: rows in the note before, rows in your
   table, rows matched, rows different, rows only in the note, rows only in yours, and each correction old to
   new with its page. Add `page_view: PDF p. N` lines to the Page views section for pages you viewed.
A paper with no equations gets an `eq2` file saying so and a reconciliation section with zeros.

Result file (at the `result` path): `{"tumbler", "note_rows": int, "second_rows": int, "matched": int,
"different": int, "only_in_note": int, "only_in_second": int, "note_corrected": int, "note_rows_added": int,
"second_was_wrong": int, "values_compared": int, "values_different": int}`.
