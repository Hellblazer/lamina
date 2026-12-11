### base: the structured field (the lamina-8jf field), printed pool, no learning

| n, length | lists | exact | misses | miss rate, Wilson 95% | superset +1 | other | bar (Wilson lower of exact >= .95) |
|---|---|---|---|---|---|---|---|
| n 6, length 1 | 30 | 30 | 0 | 0.0000 [0.0000, 0.1135] | 0 | 0 | no miss, underpowered (all exact gives lower 0.886) |
| n 6, length 2 | 150 | 150 | 0 | 0.0000 [0.0000, 0.0250] | 0 | 0 | PASS |
| n 6, length 3 | 600 | 600 | 0 | 0.0000 [0.0000, 0.0064] | 0 | 0 | PASS |
| n 6, length 4 | 1800 | 1800 | 0 | 0.0000 [0.0000, 0.0021] | 0 | 0 | PASS |
| n 6, all scored lists | 2580 | 2580 | 0 | 0.0000 [0.0000, 0.0015] | 0 | 0 | PASS |
| n 7, length 1 | 35 | 35 | 0 | 0.0000 [0.0000, 0.0989] | 0 | 0 | no miss, underpowered (all exact gives lower 0.901) |
| n 7, length 2 | 210 | 210 | 0 | 0.0000 [0.0000, 0.0180] | 0 | 0 | PASS |
| n 7, length 3 | 1050 | 1050 | 0 | 0.0000 [0.0000, 0.0036] | 0 | 0 | PASS |
| n 7, length 4 | 2500 | 2500 | 0 | 0.0000 [0.0000, 0.0015] | 0 | 0 | PASS |
| n 7, all scored lists | 3795 | 3795 | 0 | 0.0000 [0.0000, 0.0010] | 0 | 0 | PASS |
| n 8, length 1 | 40 | 32 | 8 | 0.2000 [0.1050, 0.3476] | 8 | 0 | FAIL |
| n 8, length 2 | 280 | 280 | 0 | 0.0000 [0.0000, 0.0135] | 0 | 0 | PASS |
| n 8, length 3 | 1680 | 1008 | 672 | 0.4000 [0.3768, 0.4236] | 672 | 0 | FAIL |
| n 8, length 4 | 2500 | 2500 | 0 | 0.0000 [0.0000, 0.0015] | 0 | 0 | PASS |
| n 8, all scored lists | 4500 | 3820 | 680 | 0.1511 [0.1409, 0.1619] | 680 | 0 | FAIL |
| n 9, length 1 | 45 | 36 | 9 | 0.2000 [0.1090, 0.3382] | 9 | 0 | FAIL |
| n 9, length 2 | 360 | 360 | 0 | 0.0000 [0.0000, 0.0106] | 0 | 0 | PASS |
| n 9, length 3 | 2520 | 1512 | 1008 | 0.4000 [0.3810, 0.4193] | 1008 | 0 | FAIL |
| n 9, length 4 | 2500 | 2500 | 0 | 0.0000 [0.0000, 0.0015] | 0 | 0 | PASS |
| n 9, all scored lists | 5425 | 4408 | 1017 | 0.1875 [0.1773, 0.1981] | 1017 | 0 | FAIL |

Prefix lists 0 / 0 1 / 0 1 2 / 0 1 2 3 (continuity row), seeds as scored:

| n, length | lists | exact | misses | miss rate, Wilson 95% | superset +1 | other | bar (Wilson lower of exact >= .95) |
|---|---|---|---|---|---|---|---|
| n 6, prefixes | 20 | 20 | 0 | 0.0000 [0.0000, 0.1611] | 0 | 0 | no miss, underpowered (all exact gives lower 0.839) |
| n 7, prefixes | 20 | 20 | 0 | 0.0000 [0.0000, 0.1611] | 0 | 0 | no miss, underpowered (all exact gives lower 0.839) |
| n 8, prefixes | 20 | 17 | 3 | 0.1500 [0.0524, 0.3604] | 3 | 0 | FAIL |
| n 9, prefixes | 20 | 17 | 3 | 0.1500 [0.0524, 0.3604] | 3 | 0 | FAIL |
| n 6 to 9, all prefixes | 80 | 74 | 6 | 0.0750 [0.0348, 0.1541] | 6 | 0 | FAIL |

Per draw, exact over lists by length (misses are not spread evenly over draws):

| n, seed | length 1 | length 2 | length 3 | length 4 |
|---|---|---|---|---|
| 6, seed 5 | 6/6 | 30/30 | 120/120 | 360/360 |
| 6, seed 6 | 6/6 | 30/30 | 120/120 | 360/360 |
| 6, seed 7 | 6/6 | 30/30 | 120/120 | 360/360 |
| 6, seed 8 | 6/6 | 30/30 | 120/120 | 360/360 |
| 6, seed 9 | 6/6 | 30/30 | 120/120 | 360/360 |
| 7, seed 5 | 7/7 | 42/42 | 210/210 | 500/500 |
| 7, seed 6 | 7/7 | 42/42 | 210/210 | 500/500 |
| 7, seed 7 | 7/7 | 42/42 | 210/210 | 500/500 |
| 7, seed 8 | 7/7 | 42/42 | 210/210 | 500/500 |
| 7, seed 9 | 7/7 | 42/42 | 210/210 | 500/500 |
| 8, seed 5 | 8/8 | 56/56 | 336/336 | 500/500 |
| 8, seed 6 | 8/8 | 56/56 | 0/336 | 500/500 |
| 8, seed 7 | 8/8 | 56/56 | 336/336 | 500/500 |
| 8, seed 8 | 8/8 | 56/56 | 0/336 | 500/500 |
| 8, seed 9 | 0/8 | 56/56 | 336/336 | 500/500 |
| 9, seed 5 | 9/9 | 72/72 | 504/504 | 500/500 |
| 9, seed 6 | 9/9 | 72/72 | 0/504 | 500/500 |
| 9, seed 7 | 9/9 | 72/72 | 504/504 | 500/500 |
| 9, seed 8 | 9/9 | 72/72 | 0/504 | 500/500 |
| 9, seed 9 | 0/9 | 72/72 | 504/504 | 500/500 |

Miss classes, all scored lists (count): super1 1697; super2plus 0; subset 0; same_set 0; other 0; no_pick 0; 

### start: the calibrated start (KG14 eq 8, per chunk), printed pool, no learning

| n, length | lists | exact | misses | miss rate, Wilson 95% | superset +1 | other | bar (Wilson lower of exact >= .95) |
|---|---|---|---|---|---|---|---|
| n 6, length 1 | 30 | 16 | 14 | 0.4667 [0.3023, 0.6386] | 14 | 0 | FAIL |
| n 6, length 2 | 150 | 63 | 87 | 0.5800 [0.5000, 0.6560] | 13 | 74 | FAIL |
| n 6, length 3 | 600 | 86 | 514 | 0.8567 [0.8264, 0.8824] | 72 | 442 | FAIL |
| n 6, length 4 | 1800 | 88 | 1712 | 0.9511 [0.9402, 0.9601] | 0 | 1712 | FAIL |
| n 6, all scored lists | 2580 | 253 | 2327 | 0.9019 [0.8899, 0.9128] | 99 | 2228 | FAIL |
| n 7, length 1 | 35 | 14 | 21 | 0.6000 [0.4357, 0.7445] | 18 | 3 | FAIL |
| n 7, length 2 | 210 | 90 | 120 | 0.5714 [0.5038, 0.6365] | 33 | 87 | FAIL |
| n 7, length 3 | 1050 | 125 | 925 | 0.8810 [0.8600, 0.8992] | 330 | 595 | FAIL |
| n 7, length 4 | 2500 | 95 | 2405 | 0.9620 [0.9538, 0.9688] | 0 | 2405 | FAIL |
| n 7, all scored lists | 3795 | 324 | 3471 | 0.9146 [0.9053, 0.9231] | 381 | 3090 | FAIL |
| n 8, length 1 | 40 | 8 | 32 | 0.8000 [0.6524, 0.8950] | 24 | 8 | FAIL |
| n 8, length 2 | 280 | 98 | 182 | 0.6500 [0.5924, 0.7035] | 72 | 110 | FAIL |
| n 8, length 3 | 1680 | 145 | 1535 | 0.9137 [0.8993, 0.9262] | 837 | 698 | FAIL |
| n 8, length 4 | 2500 | 93 | 2407 | 0.9628 [0.9546, 0.9695] | 0 | 2407 | FAIL |
| n 8, all scored lists | 4500 | 344 | 4156 | 0.9236 [0.9154, 0.9310] | 933 | 3223 | FAIL |
| n 9, length 1 | 45 | 7 | 38 | 0.8444 [0.7122, 0.9225] | 30 | 8 | FAIL |
| n 9, length 2 | 360 | 122 | 238 | 0.6611 [0.6107, 0.7081] | 95 | 143 | FAIL |
| n 9, length 3 | 2520 | 154 | 2366 | 0.9389 [0.9289, 0.9476] | 1591 | 775 | FAIL |
| n 9, length 4 | 2500 | 105 | 2395 | 0.9580 [0.9494, 0.9652] | 0 | 2395 | FAIL |
| n 9, all scored lists | 5425 | 388 | 5037 | 0.9285 [0.9213, 0.9350] | 1716 | 3321 | FAIL |

Prefix lists 0 / 0 1 / 0 1 2 / 0 1 2 3 (continuity row), seeds as scored:

| n, length | lists | exact | misses | miss rate, Wilson 95% | superset +1 | other | bar (Wilson lower of exact >= .95) |
|---|---|---|---|---|---|---|---|
| n 6, prefixes | 20 | 8 | 12 | 0.6000 [0.3866, 0.7812] | 2 | 10 | FAIL |
| n 7, prefixes | 20 | 4 | 16 | 0.8000 [0.5840, 0.9193] | 5 | 11 | FAIL |
| n 8, prefixes | 20 | 1 | 19 | 0.9500 [0.7639, 0.9911] | 8 | 11 | FAIL |
| n 9, prefixes | 20 | 0 | 20 | 1.0000 [0.8389, 1.0000] | 9 | 11 | FAIL |
| n 6 to 9, all prefixes | 80 | 13 | 67 | 0.8375 [0.7416, 0.9025] | 24 | 43 | FAIL |

Per draw, exact over lists by length (misses are not spread evenly over draws):

| n, seed | length 1 | length 2 | length 3 | length 4 |
|---|---|---|---|---|
| 6, seed 5 | 3/6 | 14/30 | 12/120 | 14/360 |
| 6, seed 6 | 3/6 | 14/30 | 19/120 | 23/360 |
| 6, seed 7 | 3/6 | 10/30 | 20/120 | 16/360 |
| 6, seed 8 | 3/6 | 15/30 | 15/120 | 18/360 |
| 6, seed 9 | 4/6 | 10/30 | 20/120 | 17/360 |
| 7, seed 5 | 2/7 | 19/42 | 27/210 | 22/500 |
| 7, seed 6 | 3/7 | 14/42 | 30/210 | 18/500 |
| 7, seed 7 | 3/7 | 20/42 | 23/210 | 20/500 |
| 7, seed 8 | 3/7 | 20/42 | 24/210 | 18/500 |
| 7, seed 9 | 3/7 | 17/42 | 21/210 | 17/500 |
| 8, seed 5 | 2/8 | 21/56 | 38/336 | 26/500 |
| 8, seed 6 | 1/8 | 20/56 | 25/336 | 14/500 |
| 8, seed 7 | 0/8 | 21/56 | 32/336 | 20/500 |
| 8, seed 8 | 2/8 | 18/56 | 26/336 | 13/500 |
| 8, seed 9 | 3/8 | 18/56 | 24/336 | 20/500 |
| 9, seed 5 | 2/9 | 26/72 | 35/504 | 18/500 |
| 9, seed 6 | 1/9 | 23/72 | 33/504 | 27/500 |
| 9, seed 7 | 0/9 | 25/72 | 26/504 | 31/500 |
| 9, seed 8 | 2/9 | 23/72 | 26/504 | 15/500 |
| 9, seed 9 | 2/9 | 25/72 | 34/504 | 14/500 |

Miss classes, all scored lists (count): super1 3129; super2plus 59; subset 0; same_set 11803; other 0; no_pick 0; 

### learn: resetfastwm trained at the field size, printed pool, frozen weights

| n, length | lists | exact | misses | miss rate, Wilson 95% | superset +1 | other | bar (Wilson lower of exact >= .95) |
|---|---|---|---|---|---|---|---|
| n 6, length 1 | 30 | 30 | 0 | 0.0000 [0.0000, 0.1135] | 0 | 0 | no miss, underpowered (all exact gives lower 0.886) |
| n 6, length 2 | 150 | 150 | 0 | 0.0000 [0.0000, 0.0250] | 0 | 0 | PASS |
| n 6, length 3 | 600 | 560 | 40 | 0.0667 [0.0493, 0.0895] | 0 | 40 | FAIL |
| n 6, length 4 | 1800 | 1751 | 49 | 0.0272 [0.0207, 0.0358] | 0 | 49 | PASS |
| n 6, all scored lists | 2580 | 2491 | 89 | 0.0345 [0.0281, 0.0423] | 0 | 89 | PASS |
| n 7, length 1 | 35 | 35 | 0 | 0.0000 [0.0000, 0.0989] | 0 | 0 | no miss, underpowered (all exact gives lower 0.901) |
| n 7, length 2 | 210 | 194 | 16 | 0.0762 [0.0474, 0.1202] | 0 | 16 | FAIL |
| n 7, length 3 | 1050 | 611 | 439 | 0.4181 [0.3886, 0.4482] | 61 | 378 | FAIL |
| n 7, length 4 | 2500 | 2073 | 427 | 0.1708 [0.1566, 0.1861] | 0 | 427 | FAIL |
| n 7, all scored lists | 3795 | 2913 | 882 | 0.2324 [0.2192, 0.2461] | 61 | 821 | FAIL |

Prefix lists 0 / 0 1 / 0 1 2 / 0 1 2 3 (continuity row), seeds as scored:

| n, length | lists | exact | misses | miss rate, Wilson 95% | superset +1 | other | bar (Wilson lower of exact >= .95) |
|---|---|---|---|---|---|---|---|
| n 6, prefixes | 20 | 20 | 0 | 0.0000 [0.0000, 0.1611] | 0 | 0 | no miss, underpowered (all exact gives lower 0.839) |
| n 7, prefixes | 20 | 16 | 4 | 0.2000 [0.0807, 0.4160] | 0 | 4 | FAIL |
| n 6 to 9, all prefixes | 40 | 36 | 4 | 0.1000 [0.0396, 0.2305] | 0 | 4 | FAIL |

Per draw, exact over lists by length (misses are not spread evenly over draws):

| n, seed | length 1 | length 2 | length 3 | length 4 |
|---|---|---|---|---|
| 6, seed 5 | 6/6 | 30/30 | 110/120 | 350/360 |
| 6, seed 6 | 6/6 | 30/30 | 111/120 | 350/360 |
| 6, seed 7 | 6/6 | 30/30 | 112/120 | 347/360 |
| 6, seed 8 | 6/6 | 30/30 | 113/120 | 354/360 |
| 6, seed 9 | 6/6 | 30/30 | 114/120 | 350/360 |
| 7, seed 5 | 7/7 | 41/42 | 112/210 | 415/500 |
| 7, seed 6 | 7/7 | 39/42 | 118/210 | 408/500 |
| 7, seed 7 | 7/7 | 38/42 | 130/210 | 419/500 |
| 7, seed 8 | 7/7 | 38/42 | 130/210 | 420/500 |
| 7, seed 9 | 7/7 | 38/42 | 121/210 | 411/500 |

Miss classes, all scored lists (count): super1 61; super2plus 0; subset 0; same_set 886; other 24; no_pick 0; 

### reference base-sn: the structured field read through the pool held at 205 chunks (CF-N), diagnostic

| n, length | lists | exact | misses | miss rate, Wilson 95% | superset +1 | other | bar (Wilson lower of exact >= .95) |
|---|---|---|---|---|---|---|---|
| n 6, length 1 | 30 | 30 | 0 | 0.0000 [0.0000, 0.1135] | 0 | 0 | no miss, underpowered (all exact gives lower 0.886) |
| n 6, length 2 | 150 | 150 | 0 | 0.0000 [0.0000, 0.0250] | 0 | 0 | PASS |
| n 6, length 3 | 600 | 600 | 0 | 0.0000 [0.0000, 0.0064] | 0 | 0 | PASS |
| n 6, length 4 | 1800 | 1800 | 0 | 0.0000 [0.0000, 0.0021] | 0 | 0 | PASS |
| n 6, all scored lists | 2580 | 2580 | 0 | 0.0000 [0.0000, 0.0015] | 0 | 0 | PASS |
| n 7, length 1 | 35 | 35 | 0 | 0.0000 [0.0000, 0.0989] | 0 | 0 | no miss, underpowered (all exact gives lower 0.901) |
| n 7, length 2 | 210 | 210 | 0 | 0.0000 [0.0000, 0.0180] | 0 | 0 | PASS |
| n 7, length 3 | 1050 | 1050 | 0 | 0.0000 [0.0000, 0.0036] | 0 | 0 | PASS |
| n 7, length 4 | 2500 | 2500 | 0 | 0.0000 [0.0000, 0.0015] | 0 | 0 | PASS |
| n 7, all scored lists | 3795 | 3795 | 0 | 0.0000 [0.0000, 0.0010] | 0 | 0 | PASS |
| n 8, length 1 | 40 | 40 | 0 | 0.0000 [0.0000, 0.0876] | 0 | 0 | no miss, underpowered (all exact gives lower 0.912) |
| n 8, length 2 | 280 | 280 | 0 | 0.0000 [0.0000, 0.0135] | 0 | 0 | PASS |
| n 8, length 3 | 1680 | 1680 | 0 | 0.0000 [0.0000, 0.0023] | 0 | 0 | PASS |
| n 8, length 4 | 2500 | 2500 | 0 | 0.0000 [0.0000, 0.0015] | 0 | 0 | PASS |
| n 8, all scored lists | 4500 | 4500 | 0 | 0.0000 [0.0000, 0.0009] | 0 | 0 | PASS |
| n 9, length 1 | 45 | 45 | 0 | 0.0000 [0.0000, 0.0787] | 0 | 0 | no miss, underpowered (all exact gives lower 0.921) |
| n 9, length 2 | 360 | 360 | 0 | 0.0000 [0.0000, 0.0106] | 0 | 0 | PASS |
| n 9, length 3 | 2520 | 2520 | 0 | 0.0000 [0.0000, 0.0015] | 0 | 0 | PASS |
| n 9, length 4 | 2500 | 2500 | 0 | 0.0000 [0.0000, 0.0015] | 0 | 0 | PASS |
| n 9, all scored lists | 5425 | 5425 | 0 | 0.0000 [0.0000, 0.0007] | 0 | 0 | PASS |

Prefix lists 0 / 0 1 / 0 1 2 / 0 1 2 3 (continuity row), seeds as scored:

| n, length | lists | exact | misses | miss rate, Wilson 95% | superset +1 | other | bar (Wilson lower of exact >= .95) |
|---|---|---|---|---|---|---|---|
| n 6, prefixes | 20 | 20 | 0 | 0.0000 [0.0000, 0.1611] | 0 | 0 | no miss, underpowered (all exact gives lower 0.839) |
| n 7, prefixes | 20 | 20 | 0 | 0.0000 [0.0000, 0.1611] | 0 | 0 | no miss, underpowered (all exact gives lower 0.839) |
| n 8, prefixes | 20 | 20 | 0 | 0.0000 [0.0000, 0.1611] | 0 | 0 | no miss, underpowered (all exact gives lower 0.839) |
| n 9, prefixes | 20 | 20 | 0 | 0.0000 [0.0000, 0.1611] | 0 | 0 | no miss, underpowered (all exact gives lower 0.839) |
| n 6 to 9, all prefixes | 80 | 80 | 0 | 0.0000 [0.0000, 0.0458] | 0 | 0 | PASS |

Per draw, exact over lists by length (misses are not spread evenly over draws):

| n, seed | length 1 | length 2 | length 3 | length 4 |
|---|---|---|---|---|
| 6, seed 5 | 6/6 | 30/30 | 120/120 | 360/360 |
| 6, seed 6 | 6/6 | 30/30 | 120/120 | 360/360 |
| 6, seed 7 | 6/6 | 30/30 | 120/120 | 360/360 |
| 6, seed 8 | 6/6 | 30/30 | 120/120 | 360/360 |
| 6, seed 9 | 6/6 | 30/30 | 120/120 | 360/360 |
| 7, seed 5 | 7/7 | 42/42 | 210/210 | 500/500 |
| 7, seed 6 | 7/7 | 42/42 | 210/210 | 500/500 |
| 7, seed 7 | 7/7 | 42/42 | 210/210 | 500/500 |
| 7, seed 8 | 7/7 | 42/42 | 210/210 | 500/500 |
| 7, seed 9 | 7/7 | 42/42 | 210/210 | 500/500 |
| 8, seed 5 | 8/8 | 56/56 | 336/336 | 500/500 |
| 8, seed 6 | 8/8 | 56/56 | 336/336 | 500/500 |
| 8, seed 7 | 8/8 | 56/56 | 336/336 | 500/500 |
| 8, seed 8 | 8/8 | 56/56 | 336/336 | 500/500 |
| 8, seed 9 | 8/8 | 56/56 | 336/336 | 500/500 |
| 9, seed 5 | 9/9 | 72/72 | 504/504 | 500/500 |
| 9, seed 6 | 9/9 | 72/72 | 504/504 | 500/500 |
| 9, seed 7 | 9/9 | 72/72 | 504/504 | 500/500 |
| 9, seed 8 | 9/9 | 72/72 | 504/504 | 500/500 |
| 9, seed 9 | 9/9 | 72/72 | 504/504 | 500/500 |

Miss classes, all scored lists (count): super1 0; super2plus 0; subset 0; same_set 0; other 0; no_pick 0; 

### reference learn-sn: the trained weights read through the pool held at 205 chunks, diagnostic

| n, length | lists | exact | misses | miss rate, Wilson 95% | superset +1 | other | bar (Wilson lower of exact >= .95) |
|---|---|---|---|---|---|---|---|
| n 6, length 1 | 30 | 30 | 0 | 0.0000 [0.0000, 0.1135] | 0 | 0 | no miss, underpowered (all exact gives lower 0.886) |
| n 6, length 2 | 150 | 150 | 0 | 0.0000 [0.0000, 0.0250] | 0 | 0 | PASS |
| n 6, length 3 | 600 | 561 | 39 | 0.0650 [0.0479, 0.0876] | 0 | 39 | FAIL |
| n 6, length 4 | 1800 | 1760 | 40 | 0.0222 [0.0164, 0.0301] | 0 | 40 | PASS |
| n 6, all scored lists | 2580 | 2501 | 79 | 0.0306 [0.0246, 0.0380] | 0 | 79 | PASS |
| n 7, length 1 | 35 | 35 | 0 | 0.0000 [0.0000, 0.0989] | 0 | 0 | no miss, underpowered (all exact gives lower 0.901) |
| n 7, length 2 | 210 | 194 | 16 | 0.0762 [0.0474, 0.1202] | 0 | 16 | FAIL |
| n 7, length 3 | 1050 | 612 | 438 | 0.4171 [0.3877, 0.4472] | 0 | 438 | FAIL |
| n 7, length 4 | 2500 | 2101 | 399 | 0.1596 [0.1458, 0.1745] | 0 | 399 | FAIL |
| n 7, all scored lists | 3795 | 2942 | 853 | 0.2248 [0.2118, 0.2383] | 0 | 853 | FAIL |

Prefix lists 0 / 0 1 / 0 1 2 / 0 1 2 3 (continuity row), seeds as scored:

| n, length | lists | exact | misses | miss rate, Wilson 95% | superset +1 | other | bar (Wilson lower of exact >= .95) |
|---|---|---|---|---|---|---|---|
| n 6, prefixes | 20 | 20 | 0 | 0.0000 [0.0000, 0.1611] | 0 | 0 | no miss, underpowered (all exact gives lower 0.839) |
| n 7, prefixes | 20 | 16 | 4 | 0.2000 [0.0807, 0.4160] | 0 | 4 | FAIL |
| n 6 to 9, all prefixes | 40 | 36 | 4 | 0.1000 [0.0396, 0.2305] | 0 | 4 | FAIL |

Per draw, exact over lists by length (misses are not spread evenly over draws):

| n, seed | length 1 | length 2 | length 3 | length 4 |
|---|---|---|---|---|
| 6, seed 5 | 6/6 | 30/30 | 111/120 | 351/360 |
| 6, seed 6 | 6/6 | 30/30 | 111/120 | 354/360 |
| 6, seed 7 | 6/6 | 30/30 | 112/120 | 349/360 |
| 6, seed 8 | 6/6 | 30/30 | 113/120 | 355/360 |
| 6, seed 9 | 6/6 | 30/30 | 114/120 | 351/360 |
| 7, seed 5 | 7/7 | 41/42 | 113/210 | 422/500 |
| 7, seed 6 | 7/7 | 39/42 | 118/210 | 417/500 |
| 7, seed 7 | 7/7 | 38/42 | 130/210 | 421/500 |
| 7, seed 8 | 7/7 | 38/42 | 130/210 | 426/500 |
| 7, seed 9 | 7/7 | 38/42 | 121/210 | 415/500 |

Miss classes, all scored lists (count): super1 0; super2plus 0; subset 0; same_set 909; other 23; no_pick 0; 

### continuity base-c: the lamina-8jf hold-out's own draws (seeds 0 to 4), four prefix lists


Prefix lists 0 / 0 1 / 0 1 2 / 0 1 2 3 (continuity row), seeds as scored:

| n, length | lists | exact | misses | miss rate, Wilson 95% | superset +1 | other | bar (Wilson lower of exact >= .95) |
|---|---|---|---|---|---|---|---|
| n 6, prefixes | 20 | 19 | 1 | 0.0500 [0.0089, 0.2361] | 1 | 0 | FAIL |
| n 7, prefixes | 20 | 18 | 2 | 0.1000 [0.0279, 0.3010] | 2 | 0 | FAIL |
| n 8, prefixes | 20 | 18 | 2 | 0.1000 [0.0279, 0.3010] | 2 | 0 | FAIL |
| n 9, prefixes | 20 | 16 | 4 | 0.2000 [0.0807, 0.4160] | 4 | 0 | FAIL |
| n 6 to 9, all prefixes | 80 | 71 | 9 | 0.1125 [0.0603, 0.2002] | 9 | 0 | FAIL |

Miss classes, all scored lists (count): super1 0; super2plus 0; subset 0; same_set 0; other 0; no_pick 0; 

### continuity base-sn-c: the same under the pool held at 205 chunks


Prefix lists 0 / 0 1 / 0 1 2 / 0 1 2 3 (continuity row), seeds as scored:

| n, length | lists | exact | misses | miss rate, Wilson 95% | superset +1 | other | bar (Wilson lower of exact >= .95) |
|---|---|---|---|---|---|---|---|
| n 6, prefixes | 20 | 20 | 0 | 0.0000 [0.0000, 0.1611] | 0 | 0 | no miss, underpowered (all exact gives lower 0.839) |
| n 7, prefixes | 20 | 20 | 0 | 0.0000 [0.0000, 0.1611] | 0 | 0 | no miss, underpowered (all exact gives lower 0.839) |
| n 8, prefixes | 20 | 20 | 0 | 0.0000 [0.0000, 0.1611] | 0 | 0 | no miss, underpowered (all exact gives lower 0.839) |
| n 9, prefixes | 20 | 20 | 0 | 0.0000 [0.0000, 0.1611] | 0 | 0 | no miss, underpowered (all exact gives lower 0.839) |
| n 6 to 9, all prefixes | 80 | 80 | 0 | 0.0000 [0.0000, 0.0458] | 0 | 0 | PASS |

Miss classes, all scored lists (count): super1 0; super2plus 0; subset 0; same_set 0; other 0; no_pick 0; 

