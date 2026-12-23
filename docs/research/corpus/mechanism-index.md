# Mechanism index

This index groups the named mechanisms in the corpus's mechanism entries. It covers the mechanism families chosen for the index, two splits of those families, and one family assembled from disynaptic-inhibition names. Each entry gives what the mechanism does, the earliest paper in the corpus that names it, and the other papers whose mechanism entries cite an equation for it.

Sources are the corpus records (one JSON file per tumbler, in records/) and, for years a record does not give, the catalog titles. Papers are named by first author and year, with tumbler and page as the record gives them. A page marked as undated has no year in any source.

Counting rules. A paper counts toward a mechanism when one of its mechanism entries has a name that matches the family's pattern. A paper with two matching names counts once, and a paper can count toward two families. "Earliest" means the earliest year among papers whose entry names the mechanism, ties broken by tumbler. Naming is not defining: the records do not say which paper introduced a mechanism, so the earliest name is the earliest one in this collection. The equation lists rest on one thing only. A paper is listed when its mechanism entry for that family cites an equation, a numbered equation or an equation range in its text. The records do not link equations to mechanisms in any other way, so a paper that prints an equation for the mechanism but does not say so in the entry is not listed. Where a record gives no page for an entry, the citation says so.

Order is by the number of papers that name the mechanism.

| Mechanism | Papers naming it | Earliest naming |
| --- | --- | --- |
| Shunting on-center off-surround competition | 63 | Grossberg 1978, 1.12.326 |
| Bipole grouping | 59 | Grossberg 1987, 1.12.337 |
| Vigilance (match criterion) | 55 | Grossberg 1987, 1.89.18 |
| Habituative transmitter gate | 51 | Grossberg 1987, 1.12.364 |
| Match tracking | 41 | Carpenter 1991, 1.12.315 |
| Complement coding | 34 | Carpenter 1991, 1.12.275 |
| Layer 6-to-4 modulatory on-center off-surround | 29 | Grossberg 1996, 1.12.588 |
| Gated dipole | 29 | Grossberg 1976, 1.12.286 |
| Instar and outstar learning | 28 | Grossberg 1980, 1.12.380 |
| Folded feedback through layer 6 | 28 | Grossberg 1998, 1.12.439 |
| Opponent processing | 13 | Grossberg 1987, 1.12.369 |
| Rank-order primacy gradient working memory | 13 | Silver 2011, 1.12.404 |
| Double-opponent cells | 10 | Grossberg 1985, 1.12.360 |
| Disynaptic inhibition in layer 2/3 | 8 | Grossberg 1996, 1.12.588 |
| Spectral timing | 7 | Grossberg and Merrill 1992, 1.12.349 |

## Shunting on-center off-surround competition

A recurrent network in which each cell's activity is divided by the total input, so inputs are normalized and contrast is enhanced. The on-center is excitatory and the off-surround inhibitory and broader.

Earliest naming: Grossberg 1978, 1.12.326, p. 5. The entry gives the shunting equation x_i' = -A x_i + (B - x_i) I_i - x_i sum I_k (k != i), with a self-decay term and a term that normalizes the other inputs. Record 1.12.278 (1976, p. 2) describes a shunting normalizer but names it "Shunting V1 normalization", which is not a name in this family, so it is not counted here.

Equation citations:
- Grossberg 1985, 1.12.360, PDF p. 39
- Grossberg 1987, 1.12.369, p. 9
- Grossberg 1988, 1.12.367, p. 7
- Grossberg 1992, 1.12.349, p. 8
- Gove 1995, 1.12.472, pp. 20 to 22
- Grossberg 1996, 1.12.482, pp. 37 to 38
- Mingolla 1999, 1.12.484, p. 11
- Grossberg 1999, 1.12.577, p. 12
- Grossberg 2000, 1.12.382, pp. 11 to 14 and equations pp. 45 to 46
- Grossberg 2001, 1.12.502, p. 18
- Grossberg 2002, 1.12.436, PDF p. 37
- Grossberg 2003, 1.12.441, PDF p. 43
- Hong 2004, 1.12.306, p. 17
- Dranias 2007, 1.12.395, p. 52
- Palma 2012, 1.12.530, p. 6
- Grossberg 2013, 1.12.373, p. 3
- Franklin 2017, 1.12.381, PDF pp. 41 to 42
- Grossberg 2021, 1.12.351, p. 5
- Grossberg 2021, 1.12.368, p. 22
- Grossberg 2003, 1.89.17, p. 12

The 1976 entry (1.12.278, p. 2) is named "Shunting V1 normalization". That name is outside this family, so the earliest counted naming is the 1978 entry above.

## Bipole grouping

A layer 2/3 horizontal cell that fires only when collinear input arrives from both sides of its receptive field. Disynaptic inhibition through shared interneurons normalizes the two sides, so a single-sided input stays below threshold and a chain of collinear inputs groups.

Earliest naming: Grossberg 1987, 1.12.337 (entry named "CC loop"; the record gives no page for it). The paper calls each cooperative (bipole) cell a statistical "and" gate in the cooperative-competitive loop.

Equation citations:
- Gove 1995, 1.12.472, pp. 24 to 25
- Mingolla 1999, 1.12.484, p. 11
- Ross 2000, 1.12.440, p. 10
- Berzhanskaya 2007, 1.12.384, p. 46

## Vigilance (match criterion)

A threshold on how well a top-down template matches the input. A match at or above vigilance allows learning; a shortfall resets the active category and starts a search for another.

Earliest naming: Grossberg 1987, 1.89.18, p. 9. The entry describes a top-down template matched against the input, and states that the match and reset equation is not printed.

Equation citations:
- Carpenter 1991, 1.12.275, p. 6
- Caudell 2000, 1.12.317, p. 6
- Vigdor 2007, 1.89.12, p. 3 (eqs. 8 and 9, the hypervolume vigilance test)
- Tan 2007, 1.89.29, p. 4
- Yap 2008, 1.89.13, p. 2
- Tscherepanow 2010, 1.12.269, pp. 4 and 6
- Tscherepanow 2011, 1.89.15, p. 6
- Mokhtar 2013, 1.12.291, p. 4
- Masuyama 2022, 1.12.279, pp. 4 and 5
- Zangana 2025, 1.12.288, p. 13
- Dekker 2025, 1.12.358, p. 8

Kept apart from match tracking, below. The vigilance entries describe a threshold, and the match-tracking entries describe the rule that changes it after a reset.

## Habituative transmitter gate

A transmitter whose output is depleted by the signal passing through it and recovers slowly. Large or sustained signals are gated down over time, and a change in input can be signaled through the gate.

Earliest naming: Grossberg 1987, 1.12.364, Sections 9 and 27. The entry says the gate habituates cumulatively and faster for larger signals in the feedback pathways of the cooperative-competitive loop.

Equation citations:
- Grossberg 1992, 1.12.349, p. 9
- Grossberg 1999, 1.12.577, p. 15
- Grossberg 2000, 1.12.382, p. 44
- Berzhanskaya 2007, 1.12.384, p. 38
- Dranias 2007, 1.12.395, p. 52
- Grossberg 2008, 1.12.348, pp. 17 and 29
- Grossberg 2013, 1.12.373, p. 3
- Franklin 2017, 1.12.381, PDF pp. 42 to 44
- Grossberg 2021, 1.12.351, p. 5
- Grossberg 2004, 1.12.396, p. 54

## Match tracking

When a mismatch resets a category, the vigilance parameter is raised by a term driven by the reset. It relaxes toward its baseline between inputs, so the search moves on to another category.

Earliest naming: Carpenter 1991, 1.12.315, p. 20. The entry gives the vigilance raise as a rate equation with a large gain and a search after the raise.

Equation citations:
- Carpenter 1991, 1.12.315, pp. 19 to 20 (eqs 37 to 41)
- Vigdor 2007, 1.89.12, p. 4
- Tan 2007, 1.89.26, p. 2 (eq. 3, the vigilance test; the match-tracking entry is on p. 3)
- Sasu 2013, 1.89.14, p. 5

The records name this mechanism as "match tracking", "vigilance and match tracking" and "parallel match tracking". The records do not say whether the parallel and the minimax variants are the same mechanism, so they are counted here as name variants and not separated further.

## Complement coding

The complement of each input component, 1 minus the component, is appended to the input. Every coded input then has the same total norm.

Earliest naming: Carpenter 1991, 1.12.275, p. 6. The entry gives the append step, which the paper prints as equations 11 and 12; equation 13 gives the resulting norm, M.

Equation citations:
- Carpenter 1991, 1.12.275, p. 6 (the earliest naming; the append step is equations 11 and 12)
- Carpenter 1991, 1.12.315, p. 18 (eqs 26 and 27)
- Wang 1997, 1.12.258, pp. 3 to 5
- Tscherepanow 2010, 1.12.269, p. 3
- Tscherepanow 2011, 1.89.15, p. 4

The records use "complementary computing" and "complementary pairs of processing streams" as separate names. Those are not merged into this entry. The complementary names may be related.

## Layer 6-to-4 modulatory on-center off-surround

Layer 6 projects to layer 4 through a narrow on-center and an off-surround from layer 4 interneurons. The 1996 text says this excitatory-inhibitory balance helps layer 4 cells keep their analog sensitivity to visual inputs of variable contrast.

Earliest naming: Grossberg 1996, 1.12.588, PDF p. 6. The entry describes narrow on-center excitation and broader off-surround inhibition that gives short-range competition across the hypercolumn map.

Equation citations:
- Grossberg 1998, 1.12.459, p. 32
- Ross 2000, 1.12.440, p. 10
- Grossberg 2001, 1.12.304, PDF pp. 19 to 20 (equations 20 to 25)

The folded-feedback entry below names the loop that contains this pathway. Many papers name both. The pathway entries name a synapse group between layers 6 and 4, and the folded-feedback entries describe the loop in several forms: some through layers 2/3, 5 and 6, others only the path from layer 6 to layer 4. The two are kept apart and may be related.

## Gated dipole

Two antagonistic channels, on and off, whose activity is gated by arousal and a depletable transmitter. Turning off a persisting input makes the channels rebound in opposite directions, so the relative activity reverses.

Earliest naming: Grossberg 1976, 1.12.286, p. 12. The entry gives two dipoles receiving arousal gated by slowly accumulating and depleting transmitter.

Equation citations:
- Grossberg 1978, 1.12.326, p. 11
- Grossberg 1985, 1.12.360, PDF p. 38 (equations A8, A10, A11; Figure 1c is on PDF p. 4)
- Carpenter 1987, 1.89.25, p. 8

The records also name "gated dipole field" and "motion dipole field". In Grossberg 1987 (1.12.337, Section 32) the cooperative-competitive loop responds to random-dot motion through dot-density orientation and direction of movement. It is counted here as a variant.

## Instar and outstar learning

Outstar: a source node learns a pattern across its target field through relative short-term and long-term traces. Instar: a weight tracks the signal from its source while its target is active, gated by the binary window of Grossberg 1998 (1.12.459, eq. 34) in the excitatory horizontal case.

Earliest naming: Grossberg 1980, 1.12.380, pp. 44 to 45. That entry is an outstar rule. The records name instar learning in later papers, for example Grossberg 1998 (1.12.459, PDF p. 36) and Grossberg 2001 (1.12.502, p. 21). The Grossberg 1987 record 1.12.399 (pp. 19 to 21) also carries an entry in this family; its outstar equation, eq. 14, is on p. 20.

Equation citations:
- Carpenter 1991, 1.12.315, p. 19 (eq. 35, the outstar Map Field law)
- Cao 2011, 1.12.501, p. 9
- Grossberg 2013, 1.12.373, p. 3
- Franklin 2017, 1.12.381, PDF p. 43

The records give instar and outstar as one name in some papers and as two separate laws in others. This entry keeps them together. The records do not settle whether they are one mechanism.

## Folded feedback through layer 6

A loop from layer 2/3 through layer 5 to layer 6 and back into layer 4, so that a grouping primes its own attentional signal.

Earliest naming: Grossberg 1998, 1.12.439; the record gives no page for this entry. The entry says the loop carries attentional priming and grouping feedback through one on-center off-surround network, so a preattentive grouping acts as its own attentional prime.

Equation citations: none. No mechanism entry in the records cites an equation for folded feedback.

## Opponent processing

Two antagonistic channels whose activities are normalized against each other, so that only the imbalance between them is passed on. In the 1987 record the normalization stage of the opponent channels is given as two equations.

Earliest naming: Grossberg and Schmajuk 1987, 1.12.369, p. 9, which has opponent processing in its title. Grossberg 1985 (1.12.339) names push-pull opponent competition between orientations; this entry does not treat that as the same mechanism.

Equation citations:
- Grossberg 1988, 1.12.367, p. 51 (eqs 118 to 121)

The records also name "opponent extinction" (Grossberg 1987, 1.12.369, p. 37, and 1.12.370, p. 38, which is a second record of the same paper). That is a learning rule. In 1.12.370 (p. 38) the on-channel and off-channel traces both approach zero when the imbalance is zero, so extinction keeps the LTM from saturating without passive decay. The records describe it differently from the normalization stage, so it is kept apart. The two may be related.

## Rank-order primacy gradient working memory

Items are stored by position with their rank in the sequence. A primacy gradient gives earlier items larger activity, so the order can be read back from the activity pattern.

Grossberg 1984 (1.12.297, p. 16) states in its claims that primacy gradients in short-term memory can arise in sufficiently short lists. That is a claim, not a mechanism-entry name, so it does not change the earliest naming for this family. The rank-indexed form is in Silver 2011, 1.12.404, p. 39, which describes a two-layer recurrent network of cells indexed by craniotopic position and rank, with interneurons that build the primacy gradient.

Equation citations: none. The mechanism entry for Silver 2011 (1.12.404, p. 39) cites no equation number. Equation 12, the prefrontal rule for the cells M_ir, is printed on that page, and equations 12 to 17 cover the prefrontal working memory.

The records use "item-and-order", "item-order-rank" and "position-rank" for this mechanism. They are counted together. The masking-field entries that run over this working memory are a separate mechanism and are not counted here.

## Double-opponent cells

Color or light-dark channels built from cells that are opponent in two stages, with receptive fields in gated dipole fields at several spatial frequencies.

Earliest dated naming: Grossberg and Mingolla 1985, 1.12.360, Section 5. The entry gives red-green, blue-yellow and light-dark channels in gated dipole fields. Fang and Grossberg 2007 (1.12.437; the catalog gives 2009) also names double-opponent cells. That is later than 1985, so the 1985 entry stays the earliest.

Equation citations:
- Foley 2012, 1.12.499, p. 30 (Eqs. 18 and 19, the rectified ON and OFF differences)

The records also name double-opponent directional receptive fields (Grossberg 2021, 1.12.285, p. 9). That is a receptive-field type, which is a different thing from the two-stage color channel. It is counted in this family because the name matches, and the records do not connect it further.

## Disynaptic inhibition in layer 2/3

Long-range horizontal excitation in layer 2/3 is balanced by inhibition through interneurons pooled near the target. Each target's inhibition is normalized, so a grouping stays inward and above threshold, and a cell with one-sided input stays below it.

The exact phrase "balanced excitation and inhibition" appears in four records, and all four also mention layer 2/3. None of the records contains the three-part wording "balanced excitation and inhibition in layer 2/3". This entry is assembled from the papers listed below, whose mechanism entries name disynaptic inhibition, two-against-one interneurons, or mutual inhibition between paired interneurons. Other records carry the same names and are not listed here: 1.12.287, 1.12.359, 1.12.361, 1.12.458, 1.12.576 and 1.12.588. Craft 2007 (1.12.571) is listed below as related. Its name is mutual inhibition between opposed B cells, not between paired interneurons.

Earliest dated naming: Grossberg 1996, 1.12.588, p. 7, which names disynaptic inhibition through smooth stellate cells onto nearby pyramidal cells. Grossberg, Mingolla and Ross 1997, 1.12.447, p. 3, names bipole cooperation with disynaptic inhibition. Its entry cites no equation, so the paper is not listed below. The 1998 entry in 1.12.459 (PDF p. 33, printed p. 28) gives layer 2/3 cells with horizontal excitation and disynaptic inhibition through interneurons.

Equation citations:
- Grossberg and Williamson 1998, 1.12.459, PDF p. 33 (equation 26)
- Ross 2000, 1.12.440, p. 10 (equation 24, printed without a number and cited in the text as Eq. (24))
- Léveillé 2010, 1.12.476, p. 31 (equation 17)

The other members are Li 1998 (1.12.470, p. 11), Grossberg 2001 (1.12.304, p. 4 and 1.12.502, p. 20), Zhaoping 2005 (1.12.572, p. 10) and Cao 2012 (1.12.438, pp. 39 to 40; equations 27 and 28 print the disynaptic interneurons on p. 40). Mundhenk 2005 (1.12.488, a basket-type interneuron that suppresses a block) and Craft 2007 (1.12.571, p. 8, mutual inhibition between opposed B cells) describe related inhibition and are not counted. They may be related to this entry and to bipole grouping, which the records place this inhibition inside.

## Spectral timing

Buildup variables rise at rates that fall with cell index, and the calcium spikes they drive time the response to a stimulus.

Earliest dated naming of the family name: Brown, Bullock and Grossberg 1999, 1.12.412, p. 15. Grossberg and Merrill 1992, 1.12.349, p. 9, names spectral activity at rate r_j (equation 5) but does not use the name spectral timing, so it is not counted as the earliest naming. The entry for Brown, Bullock and Grossberg 1999 gives the buildup rates and the calcium variables with equations 9 to 12.

Equation citations:
- Brown 1999, 1.12.412, p. 15 (equations 9 to 12)
- Franklin 2017, 1.12.381, PDF p. 44 and Figure 11 (PDF p. 28)

## Not indexed

Mechanism names in the records number about 2,700 distinct strings. This index covers the families above. Other frequent names, with the number of papers naming each exactly, are the ART matching rule (22), boundary-gated filling-in (9), LTM invariance principle (8), surface-shroud resonance (8), choice function (6), masking field (5), feature-category resonance (5), map field (4), spatial impenetrability (4), VITE trajectory generator (4), and corticogeniculate feedback (3). They are not grouped here.

Field, Hayes and Hess 1993 (1.12.492) names an "association field". The note for it says the paper does not name a shunting on-center, habituative gate, masking field, STORE working memory, bipole grouping, filling-in, ART matching rule, or instar or outstar learning. The association field is a linking region over orientation and position. The record does not connect it to bipole grouping, so the two are not linked in this index.

The References list (1.12.377) has no mechanism entries and is not a paper with an argument. It is excluded from every count.

## Open points the sources do not settle

Whether the families are single mechanisms or groups of related ones is a judgement the records do not make, except where a paper describes the same mechanism in different words. Where the records describe two names differently, they are split above. Where they may be related, the entry says so.

Earliest naming dates from the records, and the records give no citation for the first definition of most mechanisms.

Some earliest entries have no page in the record. For those the citation gives the section or the page string the record gives.

Equation citations depend on the mechanism entries. A paper that prints an equation for a mechanism without the entry saying so is missing from the lists, so the lists are lower bounds.
