// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

import com.hellblazer.lamina.cortical.kernel.Signal;

/**
 * A habituative gate {@code dZ/dt = eps (1 - Z) - Z (lambda s + mu s^2)} with {@code s = signal(source_i)}.
 * Z lives in the slab of the module that reads the gated pathway, at {@code gate}; the layer that lists
 * this record updates it in its cell loop, the loop that holds s (for Z^XL, read only by the phase-A
 * bottom-up sum, that is the X loop).
 */
public record Habituated(float eps, float lambda, float mu, int gate, Source source, Signal signal) {}
