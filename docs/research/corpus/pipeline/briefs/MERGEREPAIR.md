# Merge repair for a long document's master note

A long document was read in segments of about eighteen pages; each segment note was written by an agent that viewed
every page, and each was later verified against the page images and corrected. The master note was merged from them
and the merge compressed: the master holds about half the segments' words and, in some documents, fewer equation and
parameter rows. The master has since been corrected twice against a cross-check by another model (its
"## Codex reconciliation" sections record what changed). Your job is to restore to the master what the segment notes
hold and the master lacks, without undoing any correction.

You are given: the manifest (`note` is the master note, `pagetext` the page-marked text layer, `pdf` the PDF, read-only
and inside a DEVONthink database folder: never write, move, rename or delete anything there, `imgdir` the page images
named by PDF page number), the segment notes folder `<corpus>/segnotes/<tumbler>/`, and a list of segment numbers that
is your share. Other agents handle the other segments before and after you, one at a time; add only material that
derives from your segments, and do not reorganise the note.

Do this, in order.

1. Run `python3 -I <corpus>/pipeline/gate.py <corpus> merge <tumbler>` and read its failures and facts.
2. Read the master note in full, including its reconciliation sections, then your segment notes in full, including any
   correction or verification section at the end of each: where a segment note's body and its own correction section
   differ, the correction is the segment's statement.
3. Equations and parameters. For every equation row and every parameter or constant in your segments, find it in the
   master. If it is missing, add the row in page order. If it is present and differs, look at the page image; the page
   decides, and you correct whichever is wrong (the segment note too). Never replace master text that a reconciliation
   section says it changed unless you have looked at the page image and it shows otherwise; say so in your log.
4. Content. For each of the master's sections (What this paper is, Claims, Phenomena and data, Architecture,
   Simulations, Predictions, Relations, Limits, Uncertain, Port assessment, Pages to view), compare with the same
   material in your segments. Add each statement, figure description, simulation protocol, data set, initial
   condition, method detail and cited relation the segments hold and the master lacks, in the master's section for it,
   with its PDF page. Keep the segment's hedges and attributions exactly; do not sharpen, generalise or summarise. If a
   required section is missing from the master (the gate names it), create it from the segments. Do not copy a
   statement the segment's own correction section withdrew.
5. Page views. Add to the master's Page views section the page_view lines of your segments that the master lacks, as
   the segment recorded them (image or text layer). Do not claim a page was viewed that no segment and no master line
   records; if the master claims a coverage wider than the lines support, narrow the claim to what the lines show.
6. Port assessment. If your additions change it (a constant that is printed after all, a method that is stated), correct
   the affected lines and say which page.
7. Named fixes, if your task message lists any: check each against the page image and correct the master.
8. Append one section `## Merge repair` (or add to it if an earlier agent started it): segments handled, counts of
   equation rows added, parameters added, statements added, page_view lines added, conflicts settled on the page
   (each as one line: what, page, which side was wrong), and anything you could not settle.
9. Run the gate again. If you are the last agent for the document (your task message says so) and the gate still
   fails, fix what it names if the segments or pages support the fix; otherwise report the remaining failure. Do not
   pad the note to reach a word count: if the segments' remaining words are repetition, headers or their own audit
   sections, say that in the result.

Add nothing from outside the document. Do not edit any file other than the master note, your segment notes (only as
step 3 allows) and your result file.

Result file (path in the task message), also returned: `{"tumbler", "segments": [ints], "eq_rows_added": int,
"parameters_added": int, "statements_added": int, "page_view_lines_added": int, "conflicts_on_page": int,
"master_wrong": int, "segment_wrong": int, "named_fixes_done": int, "gate_pass": bool, "gate_failures": [strings],
"words_before": int, "words_after": int, "notes": string}`.
