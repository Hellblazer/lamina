# Biased ART, segment 3 of 3 (PDF pp. 33-48)

## Scope

PDF pages 33 to 48 of the technical report "Biased ART: A neural architecture that shifts attention toward previously disregarded features following an incorrect prediction" (Technical Report CAS/CNS TR-2009-003; printed page numbers match PDF page numbers). The printed section headings on these pages, with their pages:

- 8.3 Circle-in-the-square example (p. 33)
- 8.4 Biased ARTMAP vs. fuzzy ARTMAP performance comparisons (p. 33)
- 9. Large-scale simulations of real-time learning (p. 38)
- 9.1 Boston remote sensing example (p. 38)
- 9.2 Movie genre example (p. 41)
- 9.2.1 Movie feature derivation (p. 42)
- 9.2.2 Genre prediction by fuzzy ARTMAP and biased ARTMAP (p. 42)
- 10. Discussion (p. 43)
- 10.1 Bias update does not disrupt orderly search (p. 43)
- 10.2 Biasing may produce Next Input Test failures (p. 44)
- 10.3 Multi-class predictions (p. 46)
- 11. Conclusions (p. 46)
- References (pp. 47-48)

Page 33 continues a discussion of the checkerboard that starts before this segment. Pages 33 to 46 are body text, two-dimensional and benchmark simulations, a discussion of three properties of the biasing dynamics, and the conclusions. Pages 34 to 36 and 39 are figures, and pages 47 and 48 are the reference list. Page 46 holds section 10.3 and the conclusions.

This part of the document reports the simulations that test biased ARTMAP against fuzzy ARTMAP. It has three groups. The first is six two-dimensional problem sets (stripes, checkerboard and circle-in-the-square, each sparse and dense), each run at three bias settings. The second is two benchmark problems at large scale: the Boston remote sensing image, and a movie genre prediction task built on the Netflix Prize ratings. The third is the discussion, which uses a five-point example to show that biased ARTMAP can fail the Next Input Test and argues that such failures do not hurt test performance. The authors' claim is that featural biasing should be the default in all ARTMAP systems.

## Content by section

**8.3 Circle-in-the-square example (p. 33).** Points inside a circle centred in the unit square are labelled blue and points outside are labelled red. The sparse training set has 100 points and the dense set has 1,000. The authors say biasing helps less here than in other examples because the problem does not favour elongated category boxes, and the category box overlap falls only slightly. Figure 12 (p. 36) shows the result.

**8.4 Biased ARTMAP vs. fuzzy ARTMAP performance comparisons (p. 33).** This paragraph states the main comparison, which Table 4 (p. 37) reports. Biased ARTMAP at its default setting (lambda = 10) or at its maximum (lambda tending to infinity) improves test accuracy over fuzzy ARTMAP (lambda = 0) in every case. Lambda tending to infinity dips slightly relative to lambda = 10 in nearly every case. The authors say that, apart from the convex circle problem, fuzzy ARTMAP boxes overlap test points about 50 percent more than biased ARTMAP boxes, and that node counts stay roughly constant across lambda. The paragraph then reports how often featural biasing occurs (|e| > 0) during training. The example given is biased ARTMAP at lambda = 10 on the sparse checkerboard: errors trigger biasing on 46 percent of the first 500 examples, and on 25 percent of the next 1,500 dense examples. The last paragraph on the page says that additional runs with 10 percent of red and blue training labels switched show similar patterns. Fuzzy ARTMAP then makes large overlapping boxes early in training, while biased ARTMAP creates point boxes, which the authors read as limiting the damage from noise or outliers. No table or figure is given for the noise runs, so the statement is qualitative.

**Figures 10 to 12 (pp. 34 to 36).** Each figure is one problem family with three bias settings. The authors plot predictions over a 250 by 250 grid of test points; light colours are correct predictions and dark colours are errors. Each panel carries the accuracy, node count and average overlap that Table 4 also lists.

**9. Large-scale simulations (p. 38).** The section announces two benchmarks, the Boston remote sensing image and a new movie genre task, and says they show the biasing improvement holds at scale as well as in two dimensions.

**9.1 Boston remote sensing example (pp. 38 to 40).** The Boston image is divided into four vertical strips. Strips 1 to 3 are used for training and strip 4 is used for testing, and each strip is rotated through the test role with a freshly trained network. There is no validation strip, because biased ARTMAP runs did not need one. The data are 29,003 ground-truth pixels in eight classes, each described by 41 features. The accuracy measure is the mean of per-class accuracies, so it does not reward large easy classes such as ocean. Table 5 (p. 40) gives the per-strip results. The text says that biased ARTMAP reduces the error rate from 8.0 to 4.4 percent on strip 1 and from 16.9 to 11.9 percent on strip 4. It also says node counts stay at 13, 14 or 15 across strips and settings. Table 5 has no node counts, so that statement is not checked against a table here.

**9.2 Movie genre example (pp. 41 to 42).** The Netflix Prize ratings matrix (100,480,507 ratings from 480,189 users on 17,770 movies, 0.01 percent populated) was augmented with a primary genre for each movie, taken from the Netflix site synopses. The authors call this crawling. Table 6 (p. 41) lists 21 genres, and says seven of them are infrequent and cover 980 movies. The task is to predict the primary genre from ratings-derived features, not to predict ratings.

**9.2.1 Movie feature derivation (p. 42).** The authors use an incremental singular value decomposition, described as a minor variant of Funk (2006), to factor the ratings matrix into user and movie matrices. Each movie gets a 64-dimensional feature vector. Omitting the infrequent genres leaves 16,840 movies in 14 genres (Table 7, p. 42).

**9.2.2 Genre prediction (pp. 42 to 43).** Each of the 64 components is scaled linearly to [0,1]. The data are split into 14,314 training movies and 2,526 test movies. Accuracy is again the mean of per-genre accuracies, and chance is 7.1 percent. After one epoch, fuzzy ARTMAP scores 39.6 percent and biased ARTMAP at lambda = 10 scores 44.4 percent. The authors say the errors are sensible, because many movies belong to several genres. As an example, 44 percent of the 288 Foreign-labelled movies are labelled Foreign by biased ARTMAP, with 12 percent each labelled Comedy or Drama and 6 percent labelled Classics. They say this points to multi-class prediction, which Section 10.3 takes up.

**10. Discussion (p. 43).** The section considers points of possible concern raised by the detailed dynamics of biased ART, in three subsections.

**10.1 Bias update does not disrupt orderly search (pp. 43 to 44).** The argument is that bias update starts only when the reset signal r switches to 1, and continues only while r stays at 1. If bias update could turn off reset, the system could cycle between rising vigilance and rising e_i. The authors show the derivative of the match ratio with respect to e_i is zero for Cases 1 and 2, and is non-positive for Case 3, so the ratio stays below rho as the bias terms increase. The text cites Section 5.8 for the case analysis, and Figure 7 for the resulting trajectory. The page closes with two bounds: e_i is always below M, and the length of the biased input is always positive.

**10.2 Biasing may produce Next Input Test failures (pp. 44 to 46).** Fuzzy ARTMAP passes the Next Input Test after match tracking, so a re-presented training input chooses the correct node without search. Biased ARTMAP can fail this test: during search the bias can make the biased input |Ã| fall by more than the biased match |x̃|, so the biased ratio |x̃|/|Ã| can end up at or above rho and above the unbiased ratio |x|/|A|, as the display on p. 44 states. The checkerboard example shows this on some inputs at the crossing of long thin perpendicular boxes. The five-point example (Table 8, p. 44; Figure 14, p. 45) shows the failure concretely. Input 5, at (0.9, 0.85) with class red, creates a point box with fuzzy ARTMAP. With biased ARTMAP, the box for input 5 is absorbed into box R1 after node 2 is reset, and a later re-presentation of input 5 chooses node 2 and predicts blue. The failure needs e2 above 4/11 and lambda at or above 2.26. The authors argue that the failure can help, because it treats a noisy point as an outlier, and that forcing every training point to pass the test would make test performance worse. Page 46 gives the alternative: resetting when either match ratio falls below rho. The authors reject it on the grounds that the simulations do not require it.

**10.3 Multi-class predictions (p. 46).** The authors propose evaluating secondary genre predictions as well as primary ones. They note that ARTMAP is designed for one-to-many and many-to-one maps, and cite Carpenter, Martens, and Ogas (2005) for rule-like relations among classes. No new data are given.

**11. Conclusions (p. 46).** The biasing step redistributes attention among features that are active in a top-down and bottom-up matched pattern when an error is detected. The authors say the step could be added to any system, and that the error signal could come from reinforcement learning as well. They claim biased ARTMAP corrects the distortion of memory caused by early attention to critical features, and conclude that featural biasing should be part of all ARTMAP systems by default.

**References (pp. 47 to 48).** Twenty-three entries, mostly ARTMAP and ART papers from the techlab.bu.edu archive, plus the Netflix Prize, Funk (2006), Grossberg (1999, 2003), Hurvich and Jameson (1957), Schiller (1982), Lisboa (2001), Parsons and Carpenter (2003), and Williamson (1996). Some of these are cited in the body of this segment and some are not, and the note does not claim a citation for those that do not appear in the body text here.

## Architecture and mechanisms

The network is the fuzzy ARTMAP architecture with one added step. The biased input is A-tilde and the biased match is x-tilde. The bias vector e (components e_i, i = 1 to 2M, one per component of the complement-coded input; full_text lines 215 and 348) is subtracted from the match on attended features. The biased category box is R-tilde_J and the biased input box is R-tilde, both defined in the full text (Figure 4b, around full_text lines 200 to 206). Match tracking raises vigilance rho until r switches to 1, which happens when rho passes the biased match ratio. The bias update then raises e_i for the attended features, as Section 5.7 defines them (full_text line 352). Biased ARTMAP uses the bias to direct attention to previously unattended features on the next search. The reset test itself uses the biased quantities: node J resets if rho times abs(A-tilde) minus abs(x-tilde) is greater than zero (full_text line 200). The Discussion treats this as the source of the Next Input Test failures (p. 44).

The circuit stages on these pages are not neural circuits in the laminar sense. They are the match field, the orienting subsystem with reset signal r, the category choice node J, and the bias variables. The authors do not model cell types on these pages.

## Equations

No equation on these pages carries a printed number. Each displayed expression is listed below in the order it appears. "abs(...)" is absolute value. The transcriptions come from the page images, and the text-layer rendering of these pages is garbled, so the image is the source. The variables are the ones printed in the body; their definitions are in the full text (see Forward and backward references).

| Label as printed | What it defines | Equation transcribed from the image | Variables | PDF page |
|---|---|---|---|---|
| none (inline display) | Range of the bias parameter | 0 <= lambda <= infinity | lambda: bias parameter; 0 is fuzzy ARTMAP | 33 |
| none (inline display) | Featural biasing count in the simulation tables | abs(e) > 0 | e: bias vector | 33 |
| none (display) | Derivative zero for Cases 1 and 2 | d/de_i (abs(x-tilde) / abs(A-tilde)) = 0 | e_i: bias term; x-tilde: biased match; A-tilde: biased input | 43 |
| none (display) | Derivatives for Case 3 | d abs(x-tilde)/de_i = d abs(A-tilde)/de_i = -1 | as above | 43 |
| none (display) | Derivative of the biased match ratio for Case 3 | d/de_i (abs(x-tilde) / abs(A-tilde)) = -(abs(A-tilde) - abs(x-tilde)) / abs(A-tilde)^2 <= 0 | as above | 43 |
| none (display) | Bias update starts when vigilance passes the biased match ratio | rho > abs(x-tilde) / abs(A-tilde) | rho: vigilance | 43 |
| none (inline) | Bounds on e and on the biased input | abs(e) < M and abs(A-tilde) > 0 for all inputs A | M: half the input length in complement coding | 43 |
| none (display) | Next Input Test failure during search | abs(x-tilde) / abs(A-tilde) >= rho > abs(x) / abs(A) | x: unbiased match; A: input | 44 |
| none (display) | Bias level at which the five-point example fails | e2 = abs(R-tilde) > 4/11, i.e. lambda >= lambda-bar = 2.26 | e2: bias on feature 2; R-tilde: biased input box | 45 |
| none (display) | Both match ratios fall, bias offsets the match | abs(x-tilde)/abs(A-tilde) <= abs(x)/abs(A) < rho | as above | 45 |
| none (display) | Node J = 1 is not reset | abs(x-tilde)/abs(A-tilde) > abs(x)/abs(A) | J: category node | 45 |
| none (inline) | Node J = 1 after reset of node J = 2 | abs(x-tilde) = abs(x) and abs(R1-tilde + 5) = abs(R1 + 5) | R1: category box 1; 5: input 5 | 45 |
| none (inline) | Bias step that lets J = 1 survive | abs(A-tilde) < abs(A), so that abs(x-tilde)/abs(A-tilde) > abs(x)/abs(A) | | 45 |
| Figure 14a inset | Fuzzy ARTMAP box distances | abs(R1 + 5) = 1.1 > abs(R2 + 5) = 0.9 | R1, R2: category boxes | 45 |
| Figure 14b inset | Biased box distance condition | abs(R1-tilde + 5) - abs(R-tilde) <= abs(R2 + 5) (1 - abs(R-tilde)/2) | R-tilde: biased input box; "+" is the box-enclosure operator as printed | 45 |
| none (display) | Proposed reset rule, not adopted | reset if abs(x-tilde)/abs(A-tilde) < rho or abs(x)/abs(A) < rho | | 46 |

The box-enclosure operator, printed as a circled plus in the images, is written here as a plain plus. The bias-update onset row (p. 43) is embedded in a sentence in the body, and it is transcribed from the display in the image, not from the text layer.

## Parameters

| Symbol | Value | Units | PDF page | Where used |
|---|---|---|---|---|
| lambda (default) | 10 | none | 33, 37 | Biased ARTMAP default in all Table 4 and Table 5 runs |
| lambda (fuzzy) | 0 | none | 33, 37 | Fuzzy ARTMAP baseline, Tables 4 and 5 |
| lambda (maximum) | tends to infinity | none | 33, 37, 40 | Maximum bias, Tables 4 and 5 |
| lambda-bar | 2.26 | none | 45 | Five-point example: threshold for Next Input Test failure |
| e2 threshold | 4/11 | none | 45 | Five-point example, as printed "e2 = abs(R-tilde) > 4/11" |
| Sparse stripes training points | 200 | points | 37 | Table 4 |
| Dense stripes training points | 1,000 | points | 37 | Table 4 |
| Sparse checkerboard training points | 500 | points | 33, 37 | Table 4; text on p. 33 says the first 500 are sparse |
| Dense checkerboard training points | 2,000 | points | 37 | Table 4; text on p. 33 says the next 1,500 are dense |
| Sparse CIS training points | 100 | points | 33, 37 | Table 4 |
| Dense CIS training points | 1,000 | points | 33, 37 | Table 4 |
| Label noise rate | 10 | percent of training points | 33 | Noise runs, qualitative only |
| Test grid | 250 by 250 | points on unit square | 34 | Figures 10 to 12 |
| Boston features | 41 | per pixel | 38 | 6 TM bands at 30 m, 2 thermal bands at 60 m, 1 panchromatic band at 15 m, 32 derived bands |
| Boston labelled pixels | 29,003 | pixels | 38 | Eight classes |
| Boston image | 360 by 600 | pixels at 15 m | 39 | 5.4 by 9 km, Figure 13 caption |
| Netflix ratings | 100,480,507 | ratings | 41 | 480,189 users, 17,770 movies, 0.01 percent populated |
| Netflix primary genres | 21 | genres | 41 | Table 6; seven infrequent, 980 movies |
| Netflix SVD feature length | 64 | components | 42 | Each movie |
| Genre benchmark movies | 16,840 | movies | 42 | 14 genres (Table 7) |
| Genre training movies | 14,314 | movies | 42 | Training split |
| Genre test movies | 2,526 | movies | 42 | Test split |
| Chance genre accuracy | 7.1 | percent | 43 | Mean per-genre accuracy at random |
| Foreign-labelled movies | 288 | movies | 43 | Error pattern analysis |

The training-set sizes above are the "# train" column of Table 4 (p. 37). Tables 4 to 8 are transcribed in the Figures and tables section.

## Figures and tables

- Figure 10, p. 34: stripes simulations, sparse (200 training points) and dense (1,000), each at lambda = 0, 10 and infinity. Predictions on a 250 by 250 test grid, with the accuracy, nodes and overlap printed under each panel. Simulation output.
- Figure 11, p. 35: checkerboard simulations, sparse (500) and dense (2,000), each at three lambda values. Simulation output. Its numbers match Table 4.
- Figure 12, p. 36: circle-in-the-square simulations, sparse (100) and dense (1,000), each at three lambda values. Simulation output. Its numbers match Table 4.
- Figure 13, p. 39: the Boston testbed image, four vertical strips, Revere, Winthrop, Logan Airport and Boston Harbour. A remote sensing photograph used as data; the strip layout is the protocol.
- Figure 14, p. 45: five-point example test predictions. Panel (a) is fuzzy ARTMAP at lambda = 0 with three category nodes, panel (b) is biased ARTMAP at lambda at or above 2.26 with two nodes. Simulation output, with box geometry shown as schematic insets.
- Table 4, p. 37: two-dimensional comparisons of fuzzy ARTMAP (lambda = 0) and biased ARTMAP (lambda = 10 and tending to infinity). Columns: example, lambda, number of training points, number with |e| > 0, percent correct, average overlap, number of nodes. Data from simulation. Transcribed below.
- Table 5, p. 40: Boston remote sensing example, per-strip class accuracy for lambda = 0, 10 and infinity. Data from simulation.
- Table 6, p. 41: the 21 primary Netflix genres, with the seven infrequent genres in italics (!!Uncensored, NA, Faith&Spirituality, Gay&Lesbian, SpecialInterest, Sports&Fitness, Independent). Data, as a list.
- Table 7, p. 42: the 14 benchmark genres used in the genre task. Data, as a list.
- Table 8, p. 44: five-point example inputs and classes. Data, as a list.

Table 4 transcribed in full (lambda, number with |e| > 0, percent correct, overlap, nodes):

- Stripes sparse (200): lambda 0, 0, 89.0, 1.4, 12; lambda 10, 29, 94.3, 0.95, 12; lambda infinity, 32, 93.3, 0.91, 14.
- Stripes dense (1,000): lambda 0, 0, 96.8, 1.7, 13; lambda 10, 53, 98.4, 1.1, 14; lambda infinity, 54, 98.4, 1.1, 15.
- Checkerboard sparse (500): lambda 0, 0, 53.4, 4.1, 35; lambda 10, 230, 63.3, 3.2, 38; lambda infinity, 240, 60.7, 3.5, 50.
- Checkerboard dense (2,000): lambda 0, 0, 77.8, 6.4, 85; lambda 10, 611, 78.2, 4.1, 71; lambda infinity, 632, 81.4, 4.5, 84.
- CIS sparse (100): lambda 0, 0, 79.3, 1.2, 8; lambda 10, 26, 80.9, 1.2, 9; lambda infinity, 26, 79.9, 1.2, 8.
- CIS dense (1,000): lambda 0, 0, 93.9, 2.1, 13; lambda 10, 94, 94.6, 1.9, 17; lambda infinity, 105, 94.3, 2.1, 15.

Table 5 transcribed in full (class percent accuracy, test strip 1, 2, 3, 4):

- lambda 0: 92.0, 81.0, 90.6, 83.1
- lambda 10: 95.6, 85.2, 91.0, 88.1
- lambda infinity: 95.6, 85.2, 90.9, 87.3

Table 8 transcribed in full (input, a, class): 1 (1,0) red; 2 (1,1) red; 3 (0.2,0.8) blue; 4 (1,0.9) blue; 5 (0.9,0.85) red.

## Simulations

Each simulation below is listed with its protocol, inputs and reported results. All results are as printed.

1. Two-dimensional stripes, sparse (200 training points) and dense (1,000), at lambda = 0, 10 and infinity (pp. 33 to 34, Table 4 and Figure 10). Protocol: the printed pages give the training-set sizes and the 250 by 250 test grid, and no epoch count for these runs. Reported: accuracy 89.0, 94.3, 93.3 (sparse); 96.8, 98.4, 98.4 (dense). Nodes 12, 12, 14 (sparse); 13, 14, 15 (dense).
2. Two-dimensional checkerboard, sparse (500) and dense (2,000), at three lambda values (pp. 33 and 35, Table 4 and Figure 11). Reported: accuracy 53.4, 63.3, 60.7 (sparse); 77.8, 78.2, 81.4 (dense). On p. 33 the authors call the checkerboard, with a chance input ordering, an exceptional case in which the default system does not reach near-optimal accuracy, with a relatively large error patch. The text does not say whether this applies to the sparse or the dense set. Lambda tending to infinity is below lambda = 10 on the sparse problem and above it on the dense one, so the statement "in nearly every case biased ARTMAP performance dips" holds for the sparse problem and not the dense one.
3. Two-dimensional circle-in-the-square, sparse (100) and dense (1,000), at three lambda values (pp. 33 and 36, Table 4 and Figure 12). Reported: accuracy 79.3, 80.9, 79.9 (sparse); 93.9, 94.6, 94.3 (dense). Nodes 8, 9, 8 (sparse); 13, 17, 15 (dense).
4. Label noise on the two-dimensional problems (p. 33). Red and blue labels are switched on 10 percent of randomly chosen training points. The authors report that fuzzy ARTMAP creates large overlapping boxes early and biased ARTMAP creates point boxes, and that biased ARTMAP predicts better. No table or number is given.
5. Boston remote sensing, train on three strips, test on the fourth, one epoch (pp. 38 to 40, Table 5). Inputs are 41 features per pixel, 29,003 labelled pixels, eight classes. Reported per-strip accuracy as in Table 5. The text gives the strip 1 and strip 4 error rates (8.0 to 4.4 and 16.9 to 11.9).
6. Netflix genre prediction, one epoch, 14,314 training and 2,526 test movies, 64 SVD components scaled to [0,1] (pp. 42 to 43). Reported: fuzzy ARTMAP 39.6 percent, biased ARTMAP at lambda = 10 44.4 percent, chance 7.1 percent. The lambda-infinity setting is not reported for this task.
7. Five-point example (pp. 44 to 45, Table 8, Figure 14). Inputs are given in Table 8. Reported: fuzzy ARTMAP commits three nodes and predicts all five training inputs correctly at test. Biased ARTMAP at lambda at or above 2.26 commits two nodes, predicts input 5 as blue at test, and produces more red predictions in the test region. The authors state the failure occurs when e2 > 4/11.

## Claims, predictions, limits

The authors claim, in the body text on these pages:

- Biased ARTMAP improves test accuracy over fuzzy ARTMAP in every two-dimensional case in Table 4, and on every Boston strip in Table 5 (pp. 33, 40).
- Fuzzy ARTMAP boxes overlap test points by about 50 percent more than biased ARTMAP boxes, except for the convex circle problem (p. 33).
- Biasing limits the damage from label noise and outliers (p. 33). This rests on the unreported noise runs.
- Bias update does not disrupt orderly search (p. 43). The argument is analytic; it covers the three cases in Section 5.8.
- The Next Input Test can fail under biasing, and this is not harmful to test performance (p. 44). Requiring a strict pass on every training point may worsen test performance (p. 46).
- Netflix errors are sensible, because many movies belong to several genres (p. 43). Multi-class prediction should be considered (p. 43, p. 46).
- Featural biasing should be incorporated by default in all ARTMAP systems (p. 46). The conclusion extends to reinforcement learning as a possible error source (p. 46), which the authors do not test.

Limits the authors state: the circle-in-the-square problem gains least (p. 33). The checkerboard, with a chance input ordering, is called an exceptional case because the default setting does not reach near-optimal accuracy (p. 33). The secondary genre predictions are not measured, because the required data are not in the benchmark (p. 46).

## Relations

Works the text says the paper builds on or contrasts with, as cited on these pages:

- Fuzzy ARTMAP, Carpenter, Grossberg, Markuzon, Reynolds and Rosen (1992), the baseline. The body on pp. 33 to 46 names fuzzy ARTMAP without citing the 1992 paper; the entry is in the reference list (p. 47). Table 4 and Table 5 use lambda = 0 for it (pp. 33, 37, 40).
- ARTMAP match tracking and the Next Input Test, Carpenter, Grossberg and Reynolds (1991), cited in the full text (see Forward and backward references); the Next Input Test is named on p. 44.
- Default ARTMAP, Carpenter (2003), is in the reference list only. The conclusion on p. 46 says featural biasing should be default in all ARTMAP systems, without a citation to that paper.
- Canonical Boston procedure, Parsons and Carpenter (2003), cited for the four-strip protocol (p. 38).
- Boston image and rule-like class relations, Carpenter, Martens and Ogas (2005), cited for the Figure 13 image (p. 39) and the multi-class suggestion (p. 46).
- Netflix Prize, Bennet and Lanning (2007), cited for the dataset (p. 41).
- Funk (2006), cited as the technique the SVD preprocessing is a minor variant of (p. 42).
- Grossberg (1999, 2003) and Hurvich and Jameson (1957) appear in the reference list, not in the body text of these pages. The note does not attribute any claim on these pages to them.

## Forward and backward references

Symbols and equations used on these pages and defined elsewhere, located in full_text (line numbers refer to /private/tmp/claude-501/-Users-hal-hildebrand-git-dyad/bd8b7142-99ce-493a-9bbf-799f22621b7a/scratchpad/corpus/text/1.12.374.md):

- Vigilance rho and its baseline rho-bar, with match tracking: full_text lines 73 to 77 and 271 to 340 (Section 2 and Sections 5.4 to 5.6).
- The Next Input Test, cited on p. 44 as Section 2.2: full_text line 77.
- Biased ARTMAP geometry, A-tilde, x-tilde and R-tilde-J: full_text lines 200 to 206, with the Figure 4 caption at line 109.
- The bias vector e_i and the bias update equation: full_text lines 346 to 366 (Section 5.7).
- The three cases of the bias model solution, cited on p. 43 as Section 5.8: full_text lines 368 to 403.
- Figure 7 (the real-time biased trajectory), cited on p. 43: full_text lines 429 to 430 (Section 6.1).
- Figure 5f, the six-point example, cited on p. 33: full_text line 102.
- The Section 10.3 cross-reference from Section 9.2.2, p. 43: on these pages.

What later parts depend on from these pages: nothing. These pages end the body of the report; pages 47 and 48 are the reference list.

## Uncertain

- The Netflix caption (p. 41) says the seven infrequent genres account for 980 of the 17,770 movies. The benchmark (p. 42) omits 17,770 minus 16,840, which is 930 movies. The two figures do not agree in the printed text. The note reports both as printed.
- The reference list has 23 entries, not the 27 I first wrote. The count here is from the page images of pp. 47 and 48.
- The text on p. 40 says node counts are 13, 14 or 15 across the four Boston strips. Table 5 has no node column, so the count is not checkable on these pages.
- The equation on p. 43 that begins "bias update begins when the reset signal r switches to 1" is a sentence with embedded displays. The display for rho against the biased match ratio is clear in the image; the text layer is not. The transcription in the Equations table follows the image.
- The inset expressions in Figure 14 are small and partly obscured by the box outlines. The transcriptions of the inset inequalities are read from the image at 130 dpi, and the reading of the box-enclosure operator and the subscripts is not certain.
- The noise runs on p. 33 are described only in words. There is no table or figure to check them against.
- The Next Input Test claim on p. 44 (failures in the checkerboard at the intersection of long thin perpendicular boxes) is not illustrated on these pages.
- Figures 10 to 12 agree with Table 4 on every value checked. The statement on p. 33 that lambda tending to infinity "dips slightly" holds for the sparse checkerboard but not the dense one (81.4 against 78.2). See Simulations, item 2.

## Page log

page_view: PDF p. 33 — body text: checkerboard conclusion, 8.3 circle-in-the-square, 8.4 comparison and noise-run paragraphs; no figure; inline lambda and |e| expressions only
page_view: PDF p. 34 — Figure 10, stripes simulation panels (sparse and dense, lambda = 0, 10, infinity), accuracy, nodes and overlap under each
page_view: PDF p. 35 — Figure 11, checkerboard simulation panels (sparse and dense)
page_view: PDF p. 36 — Figure 12, circle-in-the-square simulation panels (sparse and dense)
page_view: PDF p. 37 — Table 4, two-dimensional comparisons, transcribed in full in the Figures and tables section
page_view: PDF p. 38 — section 9 and 9.1 text: Boston testbed protocol, 41 features, eight classes, class-averaged accuracy measure
page_view: PDF p. 39 — Figure 13, Boston image with the four vertical strips and caption
page_view: PDF p. 40 — section 9.1 results text and Table 5, Boston per-strip accuracy
page_view: PDF p. 41 — section 9.2 Netflix text and Table 6, 21 primary genres with seven in italics
page_view: PDF p. 42 — section 9.2.1 SVD feature derivation, Table 7 (14 benchmark genres), start of 9.2.2
page_view: PDF p. 43 — section 9.2.2 results (39.6 and 44.4 percent), section 10 and 10.1 with the bias-update display equations
page_view: PDF p. 44 — section 10.2 Next Input Test text, the five-point Table 8, the Next Input Test display
page_view: PDF p. 45 — Figure 14, five-point example panels (a) and (b) with insets, and the 4/11 and 2.26 threshold text
page_view: PDF p. 46 — end of 10.2 (reset alternative), 10.3 multi-class predictions, section 11 conclusions
page_view: PDF p. 47 — bibliography (References, first page of the list), no body content
page_view: PDF p. 48 — bibliography (continuation of the list); bibliography, confirmed by the reference format

## Segment check

Counted: displayed equations on pp. 33, 43, 44, 45 and 46 (the pages that carry them): 12 display rows and inline expressions on those pages. Figure 14 insets (pp. 45), Table 4 (p. 37), Table 5 (p. 40), Tables 6, 7 and 8 (pp. 41, 42, 44), and the printed section headings 8.3 to 11 and References (pp. 33 to 48) were checked against the page images. Pages 34 to 36, 38, 39, 47 and 48 were not viewed in this check; the note's Figures 10 to 13 and the bibliography entries rest on the first pass.

Added: nothing. Every displayed equation, table and heading that the check reached already had a row or entry.

Corrected: nothing. The following were checked against the image and agree with the note: the bias-update onset, the derivative chain and the Case 3 result (p. 43); the Next Input Test display (p. 44); the 4/11 threshold, the 2.26 lambda bar, the Figure 14 inset inequalities and the node-J conditions (p. 45); the reset alternative (p. 46); Table 4 (all 18 rows, p. 37); Table 5 (p. 40), including 8.0 to 4.4 and 16.9 to 11.9; the 46 percent and 25 percent biasing figures (p. 33); Table 6 seven italic genres and 21 genres, 980 movies (p. 41); Table 7 14 genres and 16,840 movies, the 14,314 and 2,526 split (p. 42); Table 8 inputs (p. 44); the 39.6 and 44.4 percent results and the 288 Foreign movies, 44, 12, 12 and 6 percent (p. 43).

Still open: the 980 and 16,840 discrepancy (17,770 minus 16,840 is 930) remains as the note's Uncertain entry. The printed text does not resolve it.
