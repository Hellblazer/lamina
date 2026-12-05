// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.cartword;

/** Habituative transmitter constants shared by every cARTWORD gate (eqs 7, 9, 11, 14, 16, 18, 19). */
public record GateParams(float eps, float lambda, float mu) {

    public static GateParams published() {
        return new GateParams(
        0.01f, // eq 7 p. 453: epsilon (value in text), recovery rate
        0.1f, // eq 7 p. 453: lambda (value in text), linear depletion
        3f); // eq 7 p. 453: mu (value in text), quadratic depletion
    }
}
