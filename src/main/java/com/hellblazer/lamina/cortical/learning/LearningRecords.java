// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.learning;

import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.Closeable;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * The record files of an RDR-099 learning run (lamina-fs7.7) and the manifest that declares them.
 *
 * <p>A run writes the manifest first, listing every record file it will write, then the files one by one. A reader that
 * finds a declared file missing, empty, truncated or of the wrong kind refuses the set ({@link #verify}): control (e)
 * of the RDR, "the scorer refuses to score while any declared record is missing".
 *
 * <p>A record file is gzip of big-endian {@link DataOutputStream} data: {@code int MAGIC, int kind}, the payload, then
 * {@code int TRAILER, int payloadBytes}. The payload layouts belong to the protocols that write them
 * ({@code Kg14LearningProtocol}, {@code ListParseLearningProtocol}); this class only frames them. The manifest is text:
 * the line {@code rdr099-records 1}, then {@code header <key> <value>} lines, then one {@code entry <kind> <index>
 * <file>} line per declared file, in the order the run writes them.
 */
public final class LearningRecords {

    public static final String MANIFEST = "manifest.txt";
    public static final String FORMAT = "rdr099-records 1";

    static final int MAGIC = 0x52444F39; // engineering: record file magic, ASCII RDO9
    static final int TRAILER = 0x454E4421; // engineering: record file trailer marker, ASCII END!
    static final int FRAME = 8; // engineering: bytes of the head (magic, kind) and of the tail (trailer, payload length)
    static final int BUFFER = 1 << 16; // engineering: output buffer, 64 KiB

    /** A KG14 pass file: the trials of one pass and the exact weights at its end. */
    public static final int KIND_KG14_PASS = 1;
    /** A KG14 checkpoint file: every list's pick from the frozen weights, and the exact weights. */
    public static final int KIND_KG14_CHECKPOINT = 2; // engineering: record kind
    /** A G08 block file: a block of presentations and the exact weights after each. */
    public static final int KIND_G08_BLOCK = 3; // engineering: record kind
    /** A G08 checkpoint file: the window winners of one frozen presentation, and the exact weights. */
    public static final int KIND_G08_CHECKPOINT = 4; // engineering: record kind

    private LearningRecords() {}

    /** One declared record file. */
    public record Entry(int kind, int index, String file) {}

    /** The manifest: run header values and the declared files in write order. */
    public record Manifest(Map<String, String> header, List<Entry> entries) {

        public Manifest {
            header = new LinkedHashMap<>(header);
            entries = List.copyOf(entries);
        }

        public String require(String key) {
            String v = header.get(key);
            if (v == null) {
                throw new IllegalArgumentException("the manifest has no header " + key);
            }
            return v;
        }
    }

    /** The declared records are not all present and whole. */
    public static final class IncompleteRecords extends IOException {
        private final List<String> problems;

        IncompleteRecords(List<String> problems) {
            super(problems.size() + " declared record(s) missing or damaged: " + String.join("; ", problems));
            this.problems = List.copyOf(problems);
        }

        public List<String> problems() { return problems; }
    }

    /** Write the manifest of a run into {@code dir}, creating it; call before the first record file. */
    public static void declare(Path dir, Map<String, String> header, List<Entry> entries) throws IOException {
        Files.createDirectories(dir);
        StringBuilder sb = new StringBuilder(FORMAT).append('\n');
        header.forEach((k, v) -> sb.append("header ").append(k).append(' ').append(v).append('\n'));
        for (Entry e : entries) {
            sb.append("entry ").append(e.kind()).append(' ').append(e.index()).append(' ').append(e.file()).append('\n');
        }
        Files.writeString(dir.resolve(MANIFEST), sb.toString(), StandardCharsets.UTF_8);
    }

    public static Manifest read(Path dir) throws IOException {
        List<String> lines = Files.readAllLines(dir.resolve(MANIFEST), StandardCharsets.UTF_8);
        if (lines.isEmpty() || !lines.get(0).equals(FORMAT)) {
            throw new IOException("not a " + FORMAT + " manifest: " + dir.resolve(MANIFEST));
        }
        Map<String, String> header = new LinkedHashMap<>();
        List<Entry> entries = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.startsWith("header ")) {
                String rest = line.substring("header ".length());
                int cut = rest.indexOf(' ');
                header.put(cut < 0 ? rest : rest.substring(0, cut), cut < 0 ? "" : rest.substring(cut + 1));
            } else if (line.startsWith("entry ")) {
                String[] f = line.split(" ", 4); // engineering: "entry", kind, index, file
                entries.add(new Entry(Integer.parseInt(f[1]), Integer.parseInt(f[2]), f[3])); // engineering: field positions
            } else if (!line.isBlank()) {
                throw new IOException("unreadable manifest line " + (i + 1) + ": " + line);
            }
        }
        return new Manifest(header, entries);
    }

    /**
     * Check every declared file: present, a whole gzip stream, the right kind and a trailer that matches the payload
     * length. Throws {@link IncompleteRecords} naming every file that fails; returns the manifest when all pass.
     */
    public static Manifest verify(Path dir) throws IOException {
        Manifest m = read(dir);
        List<String> problems = new ArrayList<>();
        for (Entry e : m.entries()) {
            Path f = dir.resolve(e.file());
            if (!Files.isRegularFile(f)) {
                problems.add(e.file() + " is missing");
                continue;
            }
            byte[] all;
            try (InputStream in = new GZIPInputStream(Files.newInputStream(f))) {
                all = in.readAllBytes();
            } catch (IOException x) {
                problems.add(e.file() + " is truncated or not gzip (" + x.getMessage() + ")");
                continue;
            }
            if (all.length < 2 * FRAME) { // engineering: head and tail both present
                problems.add(e.file() + " is shorter than its frame");
                continue;
            }
            DataInputStream head = new DataInputStream(new ByteArrayInputStream(all));
            DataInputStream tail = new DataInputStream(new ByteArrayInputStream(all, all.length - FRAME, FRAME));
            if (head.readInt() != MAGIC || head.readInt() != e.kind()) {
                problems.add(e.file() + " is not a record of kind " + e.kind());
            } else if (tail.readInt() != TRAILER || tail.readInt() != all.length - 2 * FRAME) { // engineering: head plus tail
                problems.add(e.file() + " has no matching trailer");
            }
        }
        if (!problems.isEmpty()) {
            throw new IncompleteRecords(problems);
        }
        return m;
    }

    /** A record file open for writing. Call {@link #finish} to seal it; a closed but unfinished file fails {@link #verify}. */
    public static final class Writer implements Closeable {
        private final DataOutputStream out;
        private boolean finished;

        private Writer(Path file, int kind) throws IOException {
            out = new DataOutputStream(new BufferedOutputStream(new GZIPOutputStream(Files.newOutputStream(file), BUFFER), BUFFER));
            out.writeInt(MAGIC);
            out.writeInt(kind);
        }

        /** The payload stream. */
        public DataOutputStream out() { return out; }

        /** Write the trailer and close. */
        public void finish() throws IOException {
            int payload = out.size() - FRAME;
            out.writeInt(TRAILER);
            out.writeInt(payload);
            out.close();
            finished = true;
        }

        @Override
        public void close() throws IOException {
            if (!finished) {
                out.close();
            }
        }
    }

    public static Writer create(Path file, int kind) throws IOException {
        return new Writer(file, kind);
    }

    /** A record file open for reading: the payload stream, then {@link #finish} to check the trailer. */
    public static final class Reader implements Closeable {
        private final Counting counting;
        private final DataInputStream in;

        private Reader(Path file, int kind) throws IOException {
            counting = new Counting(new GZIPInputStream(Files.newInputStream(file), BUFFER));
            in = new DataInputStream(counting);
            if (in.readInt() != MAGIC || in.readInt() != kind) {
                in.close();
                throw new IOException(file + " is not a record of kind " + kind);
            }
            counting.count = 0;
        }

        /** The payload stream. */
        public DataInputStream in() { return in; }

        /** Check that the payload read so far is the whole of it, per the trailer, and close. */
        public void finish() throws IOException {
            long read = counting.count;
            try {
                if (in.readInt() != TRAILER || in.readInt() != read) {
                    throw new IOException("the payload read does not match the trailer (" + read + " bytes read)");
                }
                if (in.read() >= 0) {
                    throw new IOException("bytes after the trailer");
                }
            } catch (EOFException x) {
                throw new IOException("the record ends before its trailer", x);
            } finally {
                in.close();
            }
        }

        @Override
        public void close() throws IOException {
            in.close();
        }
    }

    public static Reader open(Path file, int kind) throws IOException {
        return new Reader(file, kind);
    }

    private static final class Counting extends FilterInputStream {
        long count;

        Counting(InputStream in) { super(in); }

        @Override
        public int read() throws IOException {
            int b = super.read();
            if (b >= 0) {
                count++;
            }
            return b;
        }

        @Override
        public int read(byte[] b, int off, int len) throws IOException {
            int n = super.read(b, off, len);
            if (n > 0) {
                count += n;
            }
            return n;
        }
    }
}
