### learn: resetfastwm trained at the field size, printed pool, frozen weights

| n, length | lists | exact | misses | miss rate, Wilson 95% | superset +1 | other | bar (Wilson lower of exact >= .95) |
|---|---|---|---|---|---|---|---|
| n 7, length 1 | 35 | 35 | 0 | 0.0000 [0.0000, 0.0989] | 0 | 0 | no miss, underpowered (all exact gives lower 0.901) |
| n 7, length 2 | 210 | 205 | 5 | 0.0238 [0.0102, 0.0545] | 0 | 5 | FAIL |
| n 7, length 3 | 1050 | 602 | 448 | 0.4267 [0.3971, 0.4568] | 55 | 393 | FAIL |
| n 7, length 4 | 2500 | 2057 | 443 | 0.1772 [0.1627, 0.1927] | 0 | 443 | FAIL |
| n 7, all scored lists | 3795 | 2899 | 896 | 0.2361 [0.2229, 0.2499] | 55 | 841 | FAIL |

Prefix lists 0 / 0 1 / 0 1 2 / 0 1 2 3 (continuity row), seeds as scored:

| n, length | lists | exact | misses | miss rate, Wilson 95% | superset +1 | other | bar (Wilson lower of exact >= .95) |
|---|---|---|---|---|---|---|---|
| n 7, prefixes | 20 | 15 | 5 | 0.2500 [0.1119, 0.4687] | 1 | 4 | FAIL |
| n 6 to 9, all prefixes | 20 | 15 | 5 | 0.2500 [0.1119, 0.4687] | 1 | 4 | FAIL |

Per draw, exact over lists by length (misses are not spread evenly over draws):

| n, seed | length 1 | length 2 | length 3 | length 4 |
|---|---|---|---|---|
| 7, seed 5 | 7/7 | 42/42 | 109/210 | 414/500 |
| 7, seed 6 | 7/7 | 40/42 | 119/210 | 403/500 |
| 7, seed 7 | 7/7 | 42/42 | 130/210 | 417/500 |
| 7, seed 8 | 7/7 | 41/42 | 126/210 | 417/500 |
| 7, seed 9 | 7/7 | 40/42 | 118/210 | 406/500 |

Miss classes, all scored lists (count): super1 55; super2plus 0; subset 0; same_set 831; other 10; no_pick 0; 

### reference learn-sn: the trained weights read through the pool held at 205 chunks, diagnostic

| n, length | lists | exact | misses | miss rate, Wilson 95% | superset +1 | other | bar (Wilson lower of exact >= .95) |
|---|---|---|---|---|---|---|---|
| n 7, length 1 | 35 | 35 | 0 | 0.0000 [0.0000, 0.0989] | 0 | 0 | no miss, underpowered (all exact gives lower 0.901) |
| n 7, length 2 | 210 | 205 | 5 | 0.0238 [0.0102, 0.0545] | 0 | 5 | FAIL |
| n 7, length 3 | 1050 | 604 | 446 | 0.4248 [0.3952, 0.4549] | 0 | 446 | FAIL |
| n 7, length 4 | 2500 | 2068 | 432 | 0.1728 [0.1585, 0.1881] | 0 | 432 | FAIL |
| n 7, all scored lists | 3795 | 2912 | 883 | 0.2327 [0.2195, 0.2464] | 0 | 883 | FAIL |

Prefix lists 0 / 0 1 / 0 1 2 / 0 1 2 3 (continuity row), seeds as scored:

| n, length | lists | exact | misses | miss rate, Wilson 95% | superset +1 | other | bar (Wilson lower of exact >= .95) |
|---|---|---|---|---|---|---|---|
| n 7, prefixes | 20 | 15 | 5 | 0.2500 [0.1119, 0.4687] | 0 | 5 | FAIL |
| n 6 to 9, all prefixes | 20 | 15 | 5 | 0.2500 [0.1119, 0.4687] | 0 | 5 | FAIL |

Per draw, exact over lists by length (misses are not spread evenly over draws):

| n, seed | length 1 | length 2 | length 3 | length 4 |
|---|---|---|---|---|
| 7, seed 5 | 7/7 | 42/42 | 110/210 | 418/500 |
| 7, seed 6 | 7/7 | 40/42 | 119/210 | 407/500 |
| 7, seed 7 | 7/7 | 42/42 | 130/210 | 418/500 |
| 7, seed 8 | 7/7 | 41/42 | 126/210 | 418/500 |
| 7, seed 9 | 7/7 | 40/42 | 119/210 | 407/500 |

Miss classes, all scored lists (count): super1 0; super2plus 0; subset 0; same_set 872; other 11; no_pick 0; 

