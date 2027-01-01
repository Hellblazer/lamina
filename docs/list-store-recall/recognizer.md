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

### Result, 2027-01-01

Passed. The rule put the level at .9753985: on the spare draws all 80 learned lists matched at 1.000000 and the highest never-learned one at .950797. Every list of both runs is in `recognizer-level.txt`.

| Draws 300 to 329 | Plain readout | `Recognizer` at .9753985 | Needed |
| --- | --- | --- | --- |
| Learned lists recognised | 265 of 300 | 299 of 300 | at least 283 |
| Never-learned lists taken for a learned one | not read | 0 of 300 | at most 15 |

The one miss (draw 303) is not the level's doing: a chunk that holds no list won, with a match of .999992, so the advantage of .0003 was not enough there.

On the recorded matches for lists with repeated letters, counts at the two levels:

| | Learned, .9425825 | Learned, .9753985 | Never-learned taken, .9425825 | Never-learned taken, .9753985 |
| --- | --- | --- | --- | --- |
| Clean | 119 of 120 | 119 of 120 | 0 of 100 | 0 of 100 |
| Half to 1.5 times the length | the same at both levels | | 0 | 0 |
| Pulse heights uneven by 10% | 433 of 600 | 275 of 600 | 12 of 500 | 4 of 500 |
| 20% | 213 of 600 | 128 of 600 | 34 of 500 | 22 of 500 |
| 30% | 148 of 600 | 103 of 600 | 42 of 500 | 31 of 500 |

So on even pulses the stricter level is better at no cost, and under uneven pulses it loses about a third of the lists still recognised at 10 percent. A swapped pair in a list of five costs the shape match .049, and uneven
pulses cost a learned list as much, so no single level does both.

`Recognizer.Params.CHOSEN` is now .9753985. Recognition at 10 percent uneven pulses is then 46 percent, a known limit, where repeats.md records 72 percent at the
old level. `RepeatRecallStudy` keeps the old level, so its recorded results stand.
