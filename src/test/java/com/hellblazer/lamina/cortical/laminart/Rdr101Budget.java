// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

/**
 * The heap a calibration run lets its live circuits take (lamina-82r.22). A K = 12 circuit retains 1.1 to 1.3 MB per lattice cell
 * (703 MB on 12 x 52, 1,221 MB on 20 x 48, 4,880 MB on 40 x 96, {@link Rdr101Heap} on chas, -Xmx12g) and its constructor allocates
 * five to six times that in boxed lists of {@code LaminartLattice.orientedRows}. The first point run gave each of 8 threads whatever
 * circuits its task wanted (an eigenvalue holds three) and constructed them concurrently, about 20 circuits against 12 GB, and ended in
 * an OutOfMemoryError after 66 minutes. A task now asks for the bytes of the circuits it holds and waits until they fit; a circuit is
 * constructed one at a time ({@link #construct}), as RDR-101 Step 8 assumed; and a plan whose largest task cannot fit alone is refused
 * before it computes anything.
 *
 * <p>Nothing here changes a result: it decides only when a task starts.
 */
final class Rdr101Budget {

    /** Engineering: the share of the heap that live circuits and the one under construction may take; the rest is the collector's room. */
    static final double SHARE = 0.85;
    /** Retained bytes per lattice cell at K = 12, rounded up from the largest measured (1.27 MB on 20 x 48 and on 40 x 96); at K = 2 (26 MB on 20 x 48) rounded up from 0.03. */
    static final double BYTES_PER_CELL_K12 = 1.3e6, BYTES_PER_CELL_K2 = 0.04e6;

    private static final ReentrantLock BUILD = new ReentrantLock();

    private final long cap;
    private long held;
    /** The part of {@code held} that tasks hold and give back; the rest is reserved for good. */
    private long inFlight;
    private long peak;
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition freed = lock.newCondition();

    /**
     * @param maxHeap     the heap's limit in bytes
     * @param largestCell the retained bytes of the largest circuit the budget will see: one is under construction at any time and its
     *                    transient share (a second copy of its size, an upper bound for the 20 x 48 and 40 x 96 builds) is held back
     */
    Rdr101Budget(long maxHeap, long largestCell) {
        this.cap = (long) (SHARE * maxHeap) - largestCell;
    }

    /** Retained bytes of one circuit on {@code cells} lattice cells at {@code planes} orientations. */
    static long retained(int cells, int planes) {
        return (long) (cells * (planes == LaminartOrientations.TWELVE_ORIENTATIONS ? BYTES_PER_CELL_K12 : BYTES_PER_CELL_K2));
    }

    long cap() { return cap; }

    /** The most bytes held at once so far. */
    long peak() { lock.lock(); try { return peak; } finally { lock.unlock(); } }

    long held() { lock.lock(); try { return held; } finally { lock.unlock(); } }

    /** Holds {@code bytes} for good (a settled state the run keeps): throws at once, not waiting, when they do not fit beside what is held. */
    void reserve(long bytes) {
        lock.lock();
        try {
            if (held + bytes > cap) throw new IllegalStateException("the reserved circuits (" + (held + bytes) / 1_000_000 + " MB) do not fit the budget of " + cap / 1_000_000 + " MB");
            held += bytes;
            peak = Math.max(peak, held);
        } finally {
            lock.unlock();
        }
    }

    /** Whether a task of {@code bytes} can ever run: it needs the budget less what is reserved for good. */
    boolean fits(long bytes) {
        lock.lock();
        try { return held + bytes <= cap; } finally { lock.unlock(); }
    }

    /** Waits until {@code bytes} fit beside what is held, and holds them. A request that cannot fit even alone throws. */
    void acquire(long bytes) throws InterruptedException {
        lock.lockInterruptibly();
        try {
            long floor = held - inFlight;
            if (floor + bytes > cap) throw new IllegalStateException("a task of " + bytes / 1_000_000 + " MB cannot fit beside the " + floor / 1_000_000 + " MB reserved in a budget of " + cap / 1_000_000 + " MB");
            while (held + bytes > cap) freed.await();
            held += bytes;
            inFlight += bytes;
            peak = Math.max(peak, held);
        } finally {
            lock.unlock();
        }
    }

    void release(long bytes) {
        lock.lock();
        try {
            held -= bytes;
            inFlight -= bytes;
            freed.signalAll();
        } finally {
            lock.unlock();
        }
    }

    /** Builds one circuit at a time, JVM-wide: the constructor's transient lists of a second one in parallel are what the budget does not cover. */
    static <T> T construct(Supplier<T> build) {
        BUILD.lock();
        try {
            return build.get();
        } finally {
            BUILD.unlock();
        }
    }
}
