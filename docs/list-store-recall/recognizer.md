# Recognition on the trained field with no teacher

Bead lamina-kz3. After the learner has trained ten lists at n = 6, the field read with no teacher (`Kg14Readout`) often picks an unused chunk
over the one that learned the list. On the 30 draws of the recall bar (`run4/draws.tsv`, seeds 100 to 129) it recognised 250 of 300 lists.

`Recognizer` (`cortical.match`) reads the same field with the three additions tested on lists with repeated letters ([repeats.md](repeats.md)):
training's eligibility rule stays on, a chunk that holds a list gets a bottom-up advantage of .0003, and the winner must match working memory in
shape at .9425825 or more. Those two values were chosen on spare draws of that study and are not changed here. The advantage, the shape match
and its level are engineered, not printed. `Kg14Readout` and the circuits are unchanged.

## The rule, written before any run

The same 30 draws are trained again and read both ways. Each learned list is also shown with two neighbouring items exchanged, the last pair
whose exchange gives a list not taught in that draw. That is the hardest never-learned list; a list of one item has none.

The plain readout must give the recorded count in every draw, or the run is void. Pass, both needed:

- at least 283 of 300 learned lists recognised, the same share as the bar of repeats.md (113 of 120);
- at most 5 percent of the never-learned lists taken for a learned one.

Expected: pass on the first. The second is less sure for lists of five items, where an exchange of two neighbours changes the shape least; the highest
false match so far was .920 on such a list.

The study was tried first on the spare draw 200: 10 of 10 learned lists, and 3 of 10 never-learned ones taken, all three of five items at a match near .951. The
rule and the two values were left as written.

### Result, 2027-01-01

Failed on never-learned lists. Every list is in `recognizer.txt`, from `RecognizerStudy` in the commit that adds this page. The plain readout gives the recorded count in all 30 draws.

| | Plain readout | `Recognizer` | Needed |
| --- | --- | --- | --- |
| Learned lists recognised | 250 of 300 | 300 of 300 | at least 283 |
| Never-learned lists taken for a learned one | not read | 66 of 300 | at most 15 |

The bug itself is gone on these draws: no unused chunk beats the one that learned the list. The 66 are every never-learned list of five items, and none of the 234 shorter ones is taken. Their matches
are at most .950845, above the level of .9425825; the learned lists match at .999999 or more. So the level, chosen on lists of at most five cells with repeated letters, is too low for these lists, and a level anywhere in
that gap would separate all 600. That was seen after the run, so it is not a pass. A higher level would need its own choice on spare draws and its own run on draws not used here. It would also make recognition stricter
under uneven pulses, where repeats.md already records a limit.

## A stricter level

Written before any run. Only the vigilance changes; the advantage stays at .0003.

Choosing it, on eight spare draws (seeds 201 to 208), scored as above with the level off: of the levels halfway between neighbouring matches of winners that hold a list, the one with the most learned lists recognised
minus never-learned lists taken; on a tie, the one in the widest gap. This is the rule of repeats.md.

Then one run at that level on 30 draws not used in this page, seeds 300 to 329, with the same bar: at least 283 of 300 learned lists recognised, and at most 5 percent of the never-learned lists taken. The plain readout is
reported beside it; these draws have no recorded count to check it against.

The level is also applied to the matches already recorded for lists with repeated letters, clean (`repeats/match.txt`) and at other speeds and uneven pulses (`repeats/robust-pgs.txt`), to show what it costs there. That is a report, not part of the bar.

Expected: a level near .975 and a pass, since the gap on the first 30 draws was .951 to .999999. Under uneven pulses recognition should fall further below the limit repeats.md records.
