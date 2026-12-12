// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

/**
 * The right-hand side of a settled system as the integrator computes it, for the linearized eigenvalue of {@link Rdr101Spectrum}. A
 * field has a base state x0 (the settled one) and a rate f(x) of every integrated variable at any state near it. The Jacobian's action
 * on a direction v is the finite difference {@code (f(x0 + eps v) - f(x0)) / eps}: the direction lives in double, and the only
 * float arithmetic in it is one rate evaluation, so a component of v far below the state's rounding step still counts. (A trajectory
 * of float Euler steps loses it: a perturbation component below about ulp / (2 dt |mu|) never moves.)
 */
interface RateField {

    /** The number of integrated variables. */
    int size();

    /** The base state, a copy. */
    double[] base();

    /** The rate f(x) at {@code x}, a state near the base; x is rounded to the field's own precision first. Never changes the base. */
    double[] rate(double[] x);

    /** The state {@link #rate} actually evaluated at for its last call (x as the field holds it), a copy. */
    double[] applied();
}
