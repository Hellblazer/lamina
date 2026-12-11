# RDR-101 R12 (lamina-82r.14): the z boundaries checked against gsDesign and rpact, with the spending function supplied explicitly.
#
# Spending (two-sided symmetric): alpha(t) = 2 - 2 Phi(1.95996 / sqrt(t)), looks at information fractions 8/36, 16/36, 24/36, 1.
# The fixture: z = 4.1577, 2.9412, 2.4288, 2.0170 (nominal two-sided p 3.2145e-5, 3.2693e-3, 1.5149e-2, 4.3692e-2).
#
# Run: Rscript gsdesign_check.R > gsdesign_check.out.txt      (needs the packages gsDesign and rpact)
#
# NOT YET RUN: the machine this step was built on has no R. The expected output is the fixture above to 1e-4.
library(gsDesign)
library(rpact)

tt <- c(8, 16, 24, 36) / 36
cum <- 2 - 2 * pnorm(1.95996 / sqrt(tt))   # cumulative two-sided spending; total 0.05 at t = 1

# gsDesign: test.type = 2 is the two-sided symmetric design; alpha is one-sided (0.025 each side); sfPoints takes the
# cumulative proportion of the total at each look.
g <- gsDesign(k = 4, test.type = 2, alpha = 0.025, timing = tt, sfu = sfPoints, sfupar = cum / cum[4])
cat("gsDesign upper bounds (z):", format(g$upper$bound, digits = 8), "\n")

# rpact: sided = 2 with alpha the two-sided level; asUser takes the cumulative alpha spent.
r <- getDesignGroupSequential(kMax = 4, sided = 2, alpha = 0.05, informationRates = tt,
                              typeOfDesign = "asUser", userAlphaSpending = cum)
cat("rpact critical values (z):", format(r$criticalValues, digits = 8), "\n")

fixture <- c(4.1577, 2.9412, 2.4288, 2.0170)
cat("largest |gsDesign - fixture|:", max(abs(g$upper$bound - fixture)), "\n")
cat("largest |rpact - fixture|:  ", max(abs(r$criticalValues - fixture)), "\n")
