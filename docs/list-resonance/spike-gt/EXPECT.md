# Spike GT: RDR-103 Alternative 3's read-back threshold in the probe

Outside the verdict, descriptive (lamina-uii.1.5.7). Written before the run.

## What changes

GT is G with the probe's read-back signal f1([c_J − .2]⁺) in place of f1(c_J): only a chunk past KG14's selection threshold (eq 11)
reads its row back into layer 6, as GK11 eq 13 and GM00 threshold the read-back. G08's f1 and its gain stay, and GK11's f2 is not
taken. Store and recall keep f1(c_J), so the frozen field, the learned rows and the recall cue are G's. The lever is
`ResonantList.withReadBackThreshold`. It is off by default, and with it off every circuit is unchanged.

## Why

prefix1 found that under G, L's open layer-4 drive over the prefix is about twice NORB's. NORB is G with the read-back gate at 0, so that
extra drive is the read-back. With f1's half-point at 1e-6, every chunk with c > 0 reads its row back at nearly full strength. On the eight
15-unit prefixes, P passes .2 about 1.2 to 1.7 units before the final item's onset, and L is buried. The reading under test: read-back from
chunks below threshold drives the prefix items to near saturation, and that drive lets P ignite early.

## Pairs

The 15-unit prefixes 15/0, 15/3 and 15/4, where G buries L. The 10-unit prefixes 12/2 and 12/3, where both G and NORB give a first L lead
(G at 3.485 and 3.524, NORB at 8.849 and 8.895). Arms G, NORB and GT at delay 0, read with the suppress diagnostic's columns.

## Expectations

- X1. On 15/0, 15/3 and 15/4, under GT, P does not pass .2 before onset (tPignite NA), and L is not below 0 at onset (cL0 ≥ 0).
- X2. On the same three pairs, under GT, L takes the strict lead within 10 units of onset (takeL ≤ 10).
- X3. On 12/2 and 12/3, GT's takeL is later than G's, because G's earlier lead there came from read-back below threshold.

G and NORB must reproduce prefix1's rows for these pairs (same code path, threshold off).

The reading is wrong if X1 fails, that is, if P still ignites before onset under GT. X2 and X3 can each fail while the reading holds:
a threshold that stops the burial need not make L win, and it need not slow the short lists.
