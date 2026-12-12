# Auditory streaming and speech (ARTSTREAM and the speech papers)

Status: equations printed in T3 for ARTSTREAM (21 numbered equations); not checked for the others. lamina: not built. These models are not laminar.

## Papers and tumblers

Grossberg, S., Govindarajan, K. K., Wyse, L. L., and Cohen, M. A. (2003). ARTSTREAM: a neural network model of auditory scene analysis and source segregation. Neural Networks, doi 10.1016/j.neunet.2003.10.002. Tumbler 1.12.324, 102 chunks.

Grossberg, S., Boardman, I., and Cohen, M. A. (1997). Neural dynamics of variable-rate speech categorization. Journal of Experimental Psychology: Human Perception and Performance 23, 481, doi 10.1037/0096-1523.23.2.481. Tumbler 1.12.311.

Grossberg, S. (2003). Resonant neural dynamics of speech perception. Journal of Phonetics, doi 10.1016/s0095-4470(03)00051-2. Tumbler 1.12.356, 67 chunks.

Ames, H., and Grossberg, S. (2008). Speaker normalization using cortical strip maps: A neural model for steady state vowel categorization. Journal of the Acoustical Society of America, doi 10.1121/1.2997478. Tumbler 1.12.372.

Grossberg, S. (2022). Brain dynamics of music. Frontiers in Systems Neuroscience 16:766239, doi 10.3389/fnsys.2022.766239. Tumbler 1.12.403.

## Capability

ARTSTREAM separates sound sources into streams. The abstract says streams form as spectral-pitch resonances, from feedback between frequency-specific spectral activity and a pitch representation, with pitch and spatial location as cues. Inhibition across spectral streams keeps a resonating frequency from appearing in other streams. Grossberg, Boardman and Cohen (1997) model variable-rate speech categorization, and argue that conscious speech is an emergent resonance; the paper's simulations address psychometric data on speaking rate. Grossberg (2003) argues that speech percepts come from resonant working memories, and its Section 7 treats temporal chunking in masking fields, the mechanism that lamina's list-chunk work also uses. Ames and Grossberg (2008) use cortical strip maps to normalize vowels across speakers, with the strip structure that ARTSTREAM also uses. Grossberg (2022) applies the same working-memory and list-chunk machinery to music; the T3 text reviews LIST PARSE in its working-memory section.

## Layer and pathway structure

None of these papers builds a laminar circuit in the sense of the layer roles 6, 4 and 2/3. The search snippets and the ARTSTREAM text checked here carry no layer labels. The shared structure is functional, not laminar: ARTSTREAM uses a spectral stream layer and a pitch stream layer, with inhibition across streams and a pitch summation layer (equations 8 and 9 in the T3 text). The strip maps of ARTSTREAM and of Ames and Grossberg are spatially organized competitive maps. Grossberg's 2021 laminar paper (canonical-laminar-circuit.md) names cARTWORD as the language instance of its circuit; its text has the auditory references in its citations and in its preprocessing sentence, and no ARTSTREAM section. The full texts of 1997, 2003, 2008 and 2022 were not read for layer names.

Shared with cARTWORD and LIST PARSE: the list-chunk and masking-field mechanism (Grossberg 2003, Section 7; Grossberg 2022, working-memory section), and the item-order-rank working memory that LIST PARSE builds (Grossberg 2022). The 2021 paper's Section 6 and its Figure 13 describe cARTWORD as ending in a LIST PARSE item-order-rank working memory, which is the connection to lamina's `cartword` and `listparse` builds.

## Equations

ARTSTREAM (2003): printed. The T3 text has tags 1 to 21 (some repeated). Equation 19 is the Gaussian excitation M_{f,kp} from the spectral layer near a harmonic k·p of pitch p, weighted by the harmonic weighting function h(k). Equations 8 and 9 are the pitch summation and the inhibition from it. The rest were not read in this pass.

The 1997, 2003 and 2008 papers: not checked. Grossberg (2022): no display equations in the T3 text; the inline math was not checked.

## Parameters

Not extracted for any of these papers.

## Authors' code

None found for these papers. The corpus-fill note (T1 scratch 7d83c93c) records no model source on the archived lab pages, and the local mirror (~/git/grossberg-lab-code) holds TELOS and Hong and Grossberg 2004 only, per the survey. Not checked further.

## lamina status and records

Not built. No file in `src/main/java` implements ARTSTREAM, a strip map or a speech model. The only auditory-speech code is `cortical/cartword` and `cortical/listparse`, which the survey and RDR-093 and RDR-094 cover.

One citation in lamina does not match the T3 record. `cortical/match/MatchParams.java` (line 6 and line 10) and `cortical/match/MatchReset.java` (lines 37 and 47) cite "Boardman et al. 1997" for equations 13 and 14 (the orienting and reset terms). The T3 record has Boardman, Grossberg, Myers and Cohen (1999, Perception and Psychophysics 61, 1477 to 1500, doi 10.3758/bf03213112), which Grossberg (2022) and Grossberg and Myers (2000) cite. The 1999 paper is cited in T3 but is not indexed as a document, so the equation numbers could not be checked. The code's year may be a mistake for 1999, or the code may cite a different 1997 paper. The code is `match/`, owned by the KG14 work (RDR-099), and is not edited by this synthesis. Bead lamina-cna holds the check.

## Open questions

Whether ARTSTREAM's spectral-pitch resonance is a laminar circuit at all. Nothing in the checked text places it in layers, and the survey marks it not laminar.

Whether the Boardman citation in `match/` refers to the 1999 paper, which would need the paper's equations 13 and 14 checked against the code.

The full texts of the 1997, 2003, 2008 and 2022 papers were not read for layer names or equations.
