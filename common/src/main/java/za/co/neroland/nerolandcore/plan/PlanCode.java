package za.co.neroland.nerolandcore.plan;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;

/**
 * A {@link Plan} as packed bytes (for an item or a file) and as a text to share: {@code NP1-} and then the same bytes.
 * Either may come from anybody, so every size is checked while it is read, and a bad one gives a {@link PlanProblem}.
 * Plain Java. The format is saved in worlds and shared between players: a change needs a new version number, and old
 * ones stay readable.
 */
public final class PlanCode {

    public static final String PREFIX = "NP1-";
    /** The most characters a text code may have; it has to fit a packet to the server. */
    public static final int LONGEST_TEXT = 30_000;
    /** The most packed bytes, in a file. */
    public static final int LONGEST_FILE = 512 * 1024;

    private static final int VERSION = 1;
    private static final int MOST_BYTES = 1024 * 1024;

    private PlanCode() {
    }

    /** The text code of {@code plan}; null when it is too long to share as text ({@link #pack} still works). */
    public static String encode(Plan plan) {
        String code = PREFIX + Base64.getUrlEncoder().withoutPadding().encodeToString(pack(plan));
        return code.length() > LONGEST_TEXT ? null : code;
    }

    /** Reads a text code. Spaces and line breaks around and in it do not matter. */
    public static PlanResult decode(String code, PlanLimits limits) {
        if (code == null || code.length() > LONGEST_TEXT * 2) {
            return PlanResult.none(PlanProblem.NOT_A_CODE);
        }
        String text = code.replaceAll("\\s", "");
        if (!text.startsWith(PREFIX)) {
            return PlanResult.none(PlanProblem.NOT_A_CODE);
        }
        if (text.length() > LONGEST_TEXT) {
            return PlanResult.none(PlanProblem.TOO_LARGE);
        }
        try {
            return unpack(Base64.getUrlDecoder().decode(text.substring(PREFIX.length())), limits);
        } catch (IllegalArgumentException e) {
            return PlanResult.none(PlanProblem.DAMAGED);
        }
    }

    /** The packed bytes of {@code plan}, which has to pass {@link Plan#check} for {@link PlanLimits#LARGEST}. */
    public static byte[] pack(Plan plan) {
        PlanProblem problem = plan.check(PlanLimits.LARGEST);
        if (problem != null) {
            throw new IllegalArgumentException("not a valid plan: " + problem);
        }
        Deflater deflater = new Deflater(Deflater.BEST_COMPRESSION, true);
        try {
            deflater.setInput(write(plan));
            deflater.finish();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            while (!deflater.finished()) {
                out.write(buffer, 0, deflater.deflate(buffer));
            }
            return out.toByteArray();
        } finally {
            deflater.end();
        }
    }

    /** Reads what {@link #pack} wrote. */
    public static PlanResult unpack(byte[] packed, PlanLimits limits) {
        if (packed.length > LONGEST_FILE) {
            return PlanResult.none(PlanProblem.TOO_LARGE);
        }
        Inflater inflater = new Inflater(true);
        try {
            inflater.setInput(packed);
            byte[] out = new byte[8192];
            int length = 0;
            while (!inflater.finished()) {
                if (length == out.length) {
                    if (length >= MOST_BYTES) {
                        return PlanResult.none(PlanProblem.DAMAGED); // bigger than any plan
                    }
                    out = Arrays.copyOf(out, Math.min(MOST_BYTES, length * 2));
                }
                int got = inflater.inflate(out, length, out.length - length);
                if (got == 0 && !inflater.finished()) {
                    return PlanResult.none(PlanProblem.DAMAGED); // cut short
                }
                length += got;
            }
            return read(Arrays.copyOf(out, length), limits);
        } catch (DataFormatException e) {
            return PlanResult.none(PlanProblem.DAMAGED);
        } finally {
            inflater.end();
        }
    }

    private static byte[] write(Plan plan) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DataOutputStream out = new DataOutputStream(bytes)) {
            out.writeByte(VERSION);
            out.writeUTF(plan.name());
            out.writeByte(plan.sizeX());
            out.writeByte(plan.sizeY());
            out.writeByte(plan.sizeZ());
            out.writeByte(plan.front());
            out.writeByte(plan.extra().size());
            for (Map.Entry<String, String> entry : new TreeMap<>(plan.extra()).entrySet()) {
                out.writeUTF(entry.getKey());
                out.writeUTF(entry.getValue());
            }
            out.writeShort(plan.blocks().size());
            for (String block : plan.blocks()) {
                out.writeUTF(block);
            }
            // The whole box, in runs of the same block: 0 is nothing, n is block n - 1.
            int kind = 0;
            int run = 0;
            int at = 0;
            for (Plan.Cell cell : plan.cells()) {
                int index = (cell.y() * plan.sizeZ() + cell.z()) * plan.sizeX() + cell.x();
                if (index > at) {
                    if (kind != 0) {
                        writeRun(out, kind, run);
                        run = 0;
                    }
                    kind = 0;
                    run += index - at;
                }
                if (cell.block() + 1 != kind) {
                    writeRun(out, kind, run);
                    kind = cell.block() + 1;
                    run = 0;
                }
                run++;
                at = index + 1;
            }
            writeRun(out, kind, run);
        } catch (IOException e) {
            throw new IllegalStateException(e); // writing to memory does not fail
        }
        return bytes.toByteArray();
    }

    private static void writeRun(DataOutputStream out, int kind, int run) throws IOException {
        if (run > 0) {
            writeNumber(out, kind);
            writeNumber(out, run);
        }
    }

    private static PlanResult read(byte[] bytes, PlanLimits limits) {
        try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(bytes))) {
            int version = in.readUnsignedByte();
            if (version != VERSION) {
                return PlanResult.none(version > VERSION ? PlanProblem.NEWER_VERSION : PlanProblem.DAMAGED);
            }
            String name = text(in, Plan.MAX_NAME * 4);
            int sizeX = in.readUnsignedByte();
            int sizeY = in.readUnsignedByte();
            int sizeZ = in.readUnsignedByte();
            if (!limits.fits(sizeX, sizeY, sizeZ)) {
                return PlanResult.none(PlanProblem.TOO_LARGE);
            }
            int front = in.readUnsignedByte();
            int extras = count(in.readUnsignedByte(), Plan.MAX_EXTRA);
            Map<String, String> extra = new TreeMap<>();
            for (int i = 0; i < extras; i++) {
                extra.put(text(in, Plan.MAX_EXTRA_KEY), text(in, Plan.MAX_EXTRA_VALUE));
            }
            int kinds = in.readUnsignedShort();
            if (kinds > Plan.MAX_KINDS) {
                return PlanResult.none(PlanProblem.TOO_MANY_KINDS);
            }
            List<String> blocks = new ArrayList<>(kinds);
            for (int i = 0; i < kinds; i++) {
                blocks.add(text(in, Plan.MAX_BLOCK_TEXT));
            }
            int volume = sizeX * sizeY * sizeZ;
            List<Plan.Cell> cells = new ArrayList<>();
            int at = 0;
            while (in.available() > 0) {
                int kind = count(readNumber(in), kinds);
                int run = count(readNumber(in), volume - at);
                if (kind > 0) {
                    if (cells.size() + run > limits.blocks()) {
                        return PlanResult.none(PlanProblem.TOO_MANY_BLOCKS);
                    }
                    for (int i = at; i < at + run; i++) {
                        cells.add(new Plan.Cell(i % sizeX, i / (sizeX * sizeZ), i / sizeX % sizeZ, kind - 1));
                    }
                }
                at += run;
            }
            Plan plan = new Plan(name, sizeX, sizeY, sizeZ, front, blocks, cells, extra);
            PlanProblem problem = plan.check(limits);
            return problem == null ? PlanResult.of(plan, 0) : PlanResult.none(problem);
        } catch (IOException e) {
            return PlanResult.none(PlanProblem.DAMAGED);
        }
    }

    private static void writeNumber(DataOutputStream out, int value) throws IOException {
        int rest = value;
        while (rest > 0x7F) {
            out.writeByte(rest & 0x7F | 0x80);
            rest >>>= 7;
        }
        out.writeByte(rest);
    }

    private static int readNumber(DataInputStream in) throws IOException {
        int value = 0;
        for (int shift = 0; shift < 21; shift += 7) {
            int part = in.readUnsignedByte();
            value |= (part & 0x7F) << shift;
            if (part < 0x80) {
                return value;
            }
        }
        throw new IOException("too large");
    }

    private static int count(int value, int most) throws IOException {
        if (value > most) {
            throw new IOException("too many");
        }
        return value;
    }

    private static String text(DataInputStream in, int most) throws IOException {
        String text = in.readUTF();
        if (text.length() > most) {
            throw new IOException("too long");
        }
        return text;
    }
}
