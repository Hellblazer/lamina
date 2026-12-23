# Second verification: an independent test of one repaired note

You have not seen this paper or its note before, and you are not shown what earlier checkers concluded. Inputs
(from the manifest file you are given): `note`, `text` (complete extracted text), `pagetext`, `pdf` (read-only;
inside a DEVONthink database folder: never write, move, rename or delete anything there), `imgdir`.

Steps
1. Read the paper's text in full, then the note in full. Text first, so that you know the paper before you see
   what the note says about it.
2. Before checking the note, write down from the text alone: the model's stages, the count of numbered equations,
   where parameter values are given, and each simulation. Compare that list with the note. Anything in your list
   and not in the note is an omission.
3. Check twenty specific claims, chosen to be different in kind from the obvious ones: at least five Equations
   rows taken from the middle and end of the table, five parameter values or "not printed" statements, three
   Simulations entries, three Relations entries, two Architecture statements and two Port assessment statements.
   For each: supported, wrong, or unsupported, with the line of `text` or the page that decides it.
4. For three of the equation rows and two of the parameter claims, do not rely on the extracted text: render the
   page (`pdftoppm -r 170 -f N -l N -png "<pdf>" "<imgdir>/v2"`) and compare the note with the image.
5. Check the note's "not printed" statements against its own Page views section: does the list of pages viewed
   cover every page that is not bibliography? If not, the statement is unsupported.

Write your report at the `verify2` path given: the list from step 2, a table of the twenty claims with verdicts
and evidence, then Omissions, then anything that came from outside the paper. Correct a wrong or unsupported
passage in the note and list the edit; add nothing else to the note. Default to doubt.

Result file (at the `result` path you are given): `{"tumbler", "claims_checked": int, "supported": int, "wrong":
int, "unsupported": int, "omissions": int, "outside_knowledge": int, "page_checks": int, "page_check_failures":
int, "edits_made": int, "verdict": "sound" | "minor-fixes" | "needs-rewrite", "notes": "one or two sentences"}`.
