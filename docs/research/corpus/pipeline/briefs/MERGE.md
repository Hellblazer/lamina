# Long-document brief: build the master note from the segment notes

A long document was read in segments. You assemble its master note. Inputs (given): `note` (the existing
whole-document note; when it exists its content is kept; when it does not, you write the note from the segments), the segment notes in `segdir` (seg-01.md ...),
`text`, `pdf` (read-only; inside a DEVONthink database folder: never write there), `imgdir`.

Steps
1. Read the existing note and every segment note in full.
2. Rewrite `note` in the standard format (READER.md in the same folder as this brief) with these changes:
   - What this paper is: add a table of contents, the printed section headings with PDF page ranges.
   - Equations: the union of all segment tables and the existing table, one row per equation, ordered by
     page. Where two rows for the same equation differ, render the page at 200 dpi, look, and keep what the
     page prints.
   - Parameters, Simulations, Architecture, Phenomena, Claims, Relations: the union, organised by the
     document's own sections, with pages. Do not compress: a 100-page document's note should be several
     times longer than a 20-page paper's.
   - Port assessment: restated for the whole document from the merged tables: each constant with its value
     and page or "not printed on any page (all pages viewed)", the numerical method, and what a port would
     have to guess.
   - Page views: merge the page logs; state the pages not viewed, if any.
   - Keep the existing note's audit sections at the end.
3. Add a section "## Segments" listing each segment note's file name, page range and one line on its content.
4. Check that every page from 1 to the last appears in a page log. List any that do not.
Add nothing from outside the document.

Result file (at the `result` path): `{"tumbler", "segments_merged": int, "equation_rows": int, "parameters":
int, "conflicts_resolved_on_page": int, "pages_without_view": [ints], "words": int}`.
