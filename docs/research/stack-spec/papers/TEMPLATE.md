# <tumbler>: <first author> <year>, <short title>

Full reference: authors, year, title, venue, DOI if known. Catalog tumbler. Model name(s). How read: whole text from DEVONthink, plus the pages rendered from the PDF, listed by page number. Pages whose text was unreadable and why.

## 1. What the paper claims

Three to six sentences: the model, the data it explains, and the claim the authors make for it, in their terms, with locators.

## 2. Circuit

Areas, layers, cell populations and their variables, with the paper's own symbols. A table: population, symbol, area and layer, what drives it, what it projects to, equation number.

## 3. Equations

Every model equation, numbered as printed, transcribed in plain text or LaTeX. For each: what it computes, which term is driving, modulatory, gating, inhibitory or a learning law, and the kit term type it needs (shunting, rectified, gated, habituative gate, masking, off-surround, Hill, instar, outstar, other). Mark a transcription you could not check against the printed page.

## 4. Parameters

A table: symbol, printed value, where printed (equation, table, caption or page), and whether the paper calls it fitted, chosen or derived. Values the model needs that the paper does not print are listed as unprinted.

## 5. Simulation protocol

Inputs, durations, time step and integration method, initial conditions, and readouts, as printed.

## 6. Results and quantitative targets

Each reported result with its number, the figure or table, and the fit statistic if the paper gives one. Say which results are qualitative only.

## 7. Interfaces

Signals the circuit takes from or gives to other subsystems (S01 to S16, see ../README.md): source, target, signal, sign, type (driving, modulatory, gating, reset, learning signal), time scale, locator.

## 8. Lineage

What this paper changes from its predecessors and what later papers change in it, as the paper says. Cite predecessors by catalog tumbler when they are in the store.

## 9. Inconsistencies

Places where the paper contradicts itself (text against equation, equation against table, caption against text), garbled or missing values, and unprinted quantities a build would need.

## 10. Answers to the subsystem questions

One subsection per subsystem that asked about this paper, answering each question with a locator, or saying the paper does not answer it.

## 11. Relevance to lamina

Which lamina package or class implements any part of this paper (read the code), and whether its constants match the print. [inferred] where you judge rather than read.
