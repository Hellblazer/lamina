# Reconciling a second model's cross-check with the page

A different model (Codex) read this paper's extracted text and the note, and listed where it disagrees with the
note and what the note lacks. It read the text layer only, which is damaged in equations, and it read an earlier
version of the note. Its list is a set of leads. The page image decides each one.

Inputs, from the manifest file you are given: `note` (the note, which you may correct), `text`, `pagetext`, `pdf`
(read-only; inside a DEVONthink database folder: never write, move, rename or delete anything there), `imgdir`
(page images by PDF page number; render a missing page with
`pdftoppm -r 170 -f N -l N -png "<pdf>" "<imgdir>/rc"`). The cross-check is at `<corpus>/codex/<tumbler>.md`.

Do not read anything under results/, eq2/, adjudicate/, groundtruth/ or any verify folder.

Steps
1. Read the cross-check in full, then the note in full.
2. Every row the cross-check marks "disagree": find the statement in the note as it stands now, open the page
   image, and give one verdict:
   - note-wrong: the page supports the cross-check. Correct the note.
   - codex-wrong: the page supports the note. Say what misled the cross-check if you can tell (damaged text
     layer, a different equation, a misread).
   - already-fixed: the note no longer says what the cross-check objected to.
   - both-wrong: correct the note from the page.
   - cannot-tell: the page does not settle it. Say why.
3. Every omission the cross-check lists (Part 3, things in the paper that the note lacks): if it is a numbered
   equation, a model constant or its value, a simulation, or a stated integration method or step, look at the page
   and add it to the note in the right section with its page, unless the note already has it. Other omissions:
   count them and leave the note alone.
4. Everything the cross-check says is in the note and not in the paper: check the page. Remove or correct what the
   paper does not support; count what the paper does support.
5. Rows marked "cannot tell from text" that concern an equation or a value: check up to ten of them on the page,
   chosen from across the paper, and correct the note where it is wrong.
6. Append a section `## Codex reconciliation` to the note: the counts, and one line per correction (old to new,
   with the page). Do not copy the cross-check's text into the note.

Mark a correction "material" when it changes an equation, a value, a result or what the paper claims; a page
number or a figure number is not material.

Write your result as JSON at `<corpus>/results/recon-<tumbler>.json` with the fields you return.
