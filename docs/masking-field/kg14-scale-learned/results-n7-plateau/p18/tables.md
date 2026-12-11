### learn: resetfastwm trained at the field size, printed pool, frozen weights

| n, length | lists | exact | misses | miss rate, Wilson 95% | superset +1 | other | bar (Wilson lower of exact >= .95) |
|---|---|---|---|---|---|---|---|
| n 7, length 1 | 35 | 35 | 0 | 0.0000 [0.0000, 0.0989] | 0 | 0 | no miss, underpowered (all exact gives lower 0.901) |
| n 7, length 2 | 210 | 204 | 6 | 0.0286 [0.0132, 0.0609] | 0 | 6 | FAIL |
| n 7, length 3 | 1050 | 603 | 447 | 0.4257 [0.3961, 0.4558] | 56 | 391 | FAIL |
| n 7, length 4 | 2500 | 2060 | 440 | 0.1760 [0.1616, 0.1914] | 0 | 440 | FAIL |
| n 7, all scored lists | 3795 | 2902 | 893 | 0.2353 [0.2221, 0.2491] | 56 | 837 | FAIL |

Prefix lists 0 / 0 1 / 0 1 2 / 0 1 2 3 (continuity row), seeds as scored:

| n, length | lists | exact | misses | miss rate, Wilson 95% | superset +1 | other | bar (Wilson lower of exact >= .95) |
|---|---|---|---|---|---|---|---|
| n 7, prefixes | 20 | 15 | 5 | 0.2500 [0.1119, 0.4687] | 1 | 4 | FAIL |
| n 6 to 9, all prefixes | 20 | 15 | 5 | 0.2500 [0.1119, 0.4687] | 1 | 4 | FAIL |

Per draw, exact over lists by length (misses are not spread evenly over draws):

| n, seed | length 1 | length 2 | length 3 | length 4 |
|---|---|---|---|---|
| 7, seed 5 | 7/7 | 42/42 | 109/210 | 415/500 |
| 7, seed 6 | 7/7 | 40/42 | 119/210 | 403/500 |
| 7, seed 7 | 7/7 | 42/42 | 130/210 | 418/500 |
| 7, seed 8 | 7/7 | 41/42 | 126/210 | 417/500 |
| 7, seed 9 | 7/7 | 39/42 | 119/210 | 407/500 |

Miss classes, all scored lists (count): super1 56; super2plus 0; subset 0; same_set 827; other 10; no_pick 0; 

### reference learn-sn: the trained weights read through the pool held at 205 chunks, diagnostic

| n, length | lists | exact | misses | miss rate, Wilson 95% | superset +1 | other | bar (Wilson lower of exact >= .95) |
|---|---|---|---|---|---|---|---|
| n 7, length 1 | 35 | 35 | 0 | 0.0000 [0.0000, 0.0989] | 0 | 0 | no miss, underpowered (all exact gives lower 0.901) |
| n 7, length 2 | 210 | 204 | 6 | 0.0286 [0.0132, 0.0609] | 0 | 6 | FAIL |
| n 7, length 3 | 1050 | 604 | 446 | 0.4248 [0.3952, 0.4549] | 0 | 446 | FAIL |
| n 7, length 4 | 2500 | 2071 | 429 | 0.1716 [0.1573, 0.1869] | 0 | 429 | FAIL |
| n 7, all scored lists | 3795 | 2914 | 881 | 0.2321 [0.2190, 0.2458] | 0 | 881 | FAIL |

Prefix lists 0 / 0 1 / 0 1 2 / 0 1 2 3 (continuity row), seeds as scored:

| n, length | lists | exact | misses | miss rate, Wilson 95% | superset +1 | other | bar (Wilson lower of exact >= .95) |
|---|---|---|---|---|---|---|---|
| n 7, prefixes | 20 | 15 | 5 | 0.2500 [0.1119, 0.4687] | 0 | 5 | FAIL |
| n 6 to 9, all prefixes | 20 | 15 | 5 | 0.2500 [0.1119, 0.4687] | 0 | 5 | FAIL |

Per draw, exact over lists by length (misses are not spread evenly over draws):

| n, seed | length 1 | length 2 | length 3 | length 4 |
|---|---|---|---|---|
| 7, seed 5 | 7/7 | 42/42 | 110/210 | 419/500 |
| 7, seed 6 | 7/7 | 40/42 | 119/210 | 407/500 |
| 7, seed 7 | 7/7 | 42/42 | 130/210 | 419/500 |
| 7, seed 8 | 7/7 | 41/42 | 126/210 | 418/500 |
| 7, seed 9 | 7/7 | 39/42 | 119/210 | 408/500 |

Miss classes, all scored lists (count): super1 0; super2plus 0; subset 0; same_set 871; other 10; no_pick 0; 

