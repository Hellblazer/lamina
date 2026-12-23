# Merge check for a long document's master note

A master note for a long document was merged from segment notes, each written by an agent that read about eighteen
pages and viewed every one. Adjudication of verifier findings showed that two thirds of the traceable errors in master
notes were introduced by the merge: page citations shifted (often by one page, or a printed folio given where the note
uses PDF page numbers), and hedged statements sharpened when condensed. The segment notes are the better record. Your
job is to bring the master note back into agreement with them and with the page.

You are given: the manifest (`note` is the master note, `pagetext` the page-marked text layer, `pdf` the PDF, read-only
and inside a DEVONthink database folder: never write, move, rename or delete anything there, `imgdir` the page images
named by PDF page number), the segment notes folder, and a list of segment numbers that is your share of the document.
Another agent may have handled earlier segments before you and another may handle later ones after you; edit only
statements that derive from your segments.

Do this, in order.

1. Read your segment notes in full, then the master note in full.
2. Page citations. For every statement in the master note that derives from your segments and carries a page citation
   (p. N, pp. N to M, PDF p. N, a section or figure located on a page), find the same statement in the segment note and
   compare the page. Where they differ, or where the segment note gives no page, look the passage up in `pagetext`
   (search for a distinctive phrase) and, for a figure, table or equation, look at the page image. Correct the master
   note to the PDF page number. If the master note mixes printed folios and PDF page numbers, state the offset once at
   the top of the note's Page views section and make every citation a PDF page.
3. Content. For every statement in the master note's Claims, Architecture, Equations, Parameters, Simulations,
   Predictions, Relations, Limits and Port assessment sections that derives from your segments, compare it with the
   segment note. Where the master note is stronger, more general or differently attributed than the segment note
   (a hedge dropped, "the authors propose" turned into "the model shows", a figure panel or citation year changed, an
   absence claim widened from "on these pages" to "anywhere in the document"), check the page and restore what the page
   supports. An absence claim for the whole document stands only if every segment note supports it; otherwise narrow it
   to what was checked.
4. Equation rows and parameter values from your segments: confirm each master row equals the segment row, symbol for
   symbol. Where they differ, the page image decides; correct whichever is wrong (the segment note too).
5. Do not shorten the master note, do not add material from outside the document, and do not rewrite statements that
   agree with the segment note.
6. Append to the master note, under a heading "## Merge check" (create it once; later agents add to it), one paragraph
   for your segments: how many page citations you compared and how many you corrected, how many statements you compared
   and how many you restored, how many equation rows and values you compared and how many you corrected, and a list of
   each correction as "old -> new (PDF p. N)".
7. Write the result file you were given as JSON: {"tumbler", "segments": [..], "citations_compared", "citations_corrected",
   "statements_compared", "statements_restored", "equation_rows_compared", "equation_rows_corrected",
   "values_compared", "values_corrected", "segment_notes_corrected"}.
