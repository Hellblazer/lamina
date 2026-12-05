// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

/**
 * Where a pathway reads: a buffer of the reading module's buffer table and the offset of the variable in
 * it. Per-cell sources are laid out {@code [cell][batch]} from the offset; scalar sources (a total, G) are
 * {@code [batch]}.
 */
public record Source(int buffer, int offset) {

    /** The module's own current state slab. */
    public static final int CUR = 0;
    /** The module's own scratch (phase-A reductions). */
    public static final int SCRATCH = 1;
    /** The other area's current state slab. */
    public static final int OTHER_CUR = 2; // engineering: buffer table index
    /** The other area's scratch. */
    public static final int OTHER_SCRATCH = 3; // engineering: buffer table index
    /** The external input, {@code [cell][batch]}. */
    public static final int INPUT = 4; // engineering: buffer table index
    /** Number of buffer-table entries. */
    public static final int TABLE_SIZE = 5; // engineering: buffer table index

    public Source {
        if (buffer < 0 || buffer >= TABLE_SIZE) {
            throw new IllegalArgumentException("buffer index " + buffer);
        }
        if (offset < 0) {
            throw new IllegalArgumentException("offset " + offset);
        }
    }

    public static Source cur(int offset) { return new Source(CUR, offset); }

    public static Source scratch(int offset) { return new Source(SCRATCH, offset); }

    public static Source otherCur(int offset) { return new Source(OTHER_CUR, offset); }

    public static Source otherScratch(int offset) { return new Source(OTHER_SCRATCH, offset); }

    public static Source input(int offset) { return new Source(INPUT, offset); }
}
