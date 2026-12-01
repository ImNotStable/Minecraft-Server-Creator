package io.github.imnotstable.msc.stdlib.world;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPInputStream;

/**
 * A Sponge schematic (versions 2 and 3, as {@code structure_save} writes) read without a platform: its size, a palette
 * index per cell and the block entity data as SNBT. Platform adapters turn the palette strings into their own blocks
 * (ADR 0150). Entities are not read. A .schem keeps no position: place it at the min corner of the region saved.
 *
 * @param states palette index of each cell, x fastest, then z, then y
 * @param palette block state strings such as {@code minecraft:chest[facing=north]}, by palette index
 * @param blockEntities block entities with their cell and data, {@code Pos} and {@code Id} left out of the data
 */
public record Schem(int width, int height, int length, int[] states, String[] palette, List<BlockEntity> blockEntities) {

    /** One block entity: its cell inside the schematic, its type id (may be empty) and its data as SNBT. */
    public record BlockEntity(int x, int y, int z, String id, String snbt) {}

    /** Largest NBT nesting read, as in Minecraft: a deeper file would overflow the stack. */
    private static final int MAX_DEPTH = 512;
    private static final int MAX_ARRAY_BYTES = 256 * 1024 * 1024;

    /** Reads {@code file}; a file that is not a Sponge schematic is an {@code IOException} naming what is wrong. */
    public static Schem read(Path file) throws IOException {
        Map<String, Object> root;
        try (InputStream in = new GZIPInputStream(Files.newInputStream(file))) {
            root = readNbt(in);
        } catch (IOException e) {
            throw new IOException(file.getFileName() + " is not a readable Sponge schematic: " + e.getMessage(), e);
        }
        // Version 3 nests everything under "Schematic"; version 2 is the root itself.
        if (root.get("Schematic") instanceof Map<?, ?> v3) {
            root = cast(v3);
        }
        int sx = number(root.get("Width")) & 0xFFFF;
        int sy = number(root.get("Height")) & 0xFFFF;
        int sz = number(root.get("Length")) & 0xFFFF;
        boolean v3 = root.get("Blocks") instanceof Map;
        Map<String, Object> blocks = v3 ? cast(root.get("Blocks")) : root;
        Map<String, Object> paletteTag = blocks.get("Palette") instanceof Map<?, ?> m ? cast(m) : Map.of();
        byte[] data = blocks.get(v3 ? "Data" : "BlockData") instanceof byte[] b ? b : new byte[0];
        long volume = (long) sx * sy * sz;
        // Every cell takes at least one byte of data, so this also caps what a broken header can make us allocate.
        if (volume == 0 || volume > data.length) {
            throw new IOException(file.getFileName() + " is not a Sponge schematic (size " + sx + "x" + sy + "x" + sz
                    + ", " + data.length + " bytes of block data)");
        }
        int max = -1;
        for (Object index : paletteTag.values()) {
            max = Math.max(max, number(index));
        }
        String[] palette = new String[max + 1];
        for (Map.Entry<String, Object> e : paletteTag.entrySet()) {
            int index = number(e.getValue());
            if (index < 0) {
                throw new IOException(file.getFileName() + ": palette entry " + e.getKey() + " = " + index);
            }
            palette[index] = e.getKey();
        }
        int[] states = new int[(int) volume];
        int pos = 0;
        for (int i = 0; i < states.length; i++) {
            int value = 0;
            int shift = 0;
            int b;
            do {
                if (pos >= data.length || shift > 28) {
                    throw new IOException(file.getFileName() + ": block data ends early or is broken at cell " + i);
                }
                b = data[pos++];
                value |= (b & 0x7F) << shift;
                shift += 7;
            } while ((b & 0x80) != 0);
            if (value >= palette.length || palette[value] == null) {
                throw new IOException(file.getFileName() + ": cell " + i + " uses palette index " + value
                        + ", which the palette lacks");
            }
            states[i] = value;
        }
        List<BlockEntity> entities = new ArrayList<>();
        if (blocks.get("BlockEntities") instanceof List<?> list) {
            for (Object o : list) {
                if (!(o instanceof Map<?, ?> m) || !(m.get("Pos") instanceof int[] p) || p.length != 3
                        || p[0] < 0 || p[0] >= sx || p[1] < 0 || p[1] >= sy || p[2] < 0 || p[2] >= sz) {
                    continue;
                }
                Map<String, Object> entry = cast(m);
                // Version 2 keeps the data beside Pos and Id, version 3 under Data.
                Map<String, Object> nbt = new LinkedHashMap<>(
                        entry.get("Data") instanceof Map<?, ?> d ? cast(d) : entry);
                nbt.remove("Pos");
                nbt.remove("Id");
                StringBuilder sb = new StringBuilder();
                snbt(nbt, sb);
                entities.add(new BlockEntity(p[0], p[1], p[2], entry.get("Id") instanceof String s ? s : "",
                        sb.toString()));
            }
        }
        return new Schem(sx, sy, sz, states, palette, entities);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> cast(Object o) {
        return (Map<String, Object>) o;
    }

    private static int number(Object o) {
        return o instanceof Number n ? n.intValue() : -1;
    }

    private static Map<String, Object> readNbt(InputStream stream) throws IOException {
        DataInputStream in = new DataInputStream(stream);
        if (in.readUnsignedByte() != 10) {
            throw new IOException("NBT root is not a compound");
        }
        in.readUTF();
        return cast(payload(in, 10, 0));
    }

    private static Object payload(DataInputStream in, int type, int depth) throws IOException {
        if (depth > MAX_DEPTH) {
            throw new IOException("NBT nests deeper than " + MAX_DEPTH);
        }
        switch (type) {
            case 1: return in.readByte();
            case 2: return in.readShort();
            case 3: return in.readInt();
            case 4: return in.readLong();
            case 5: return in.readFloat();
            case 6: return in.readDouble();
            case 7: {
                byte[] a = new byte[length(in.readInt(), 1)];
                in.readFully(a);
                return a;
            }
            case 8: return in.readUTF();
            case 9: {
                int elem = in.readUnsignedByte();
                int n = in.readInt();
                if (n < 0 || (n > 0 && elem == 0)) {
                    throw new IOException("NBT list of " + n + " tags of type " + elem);
                }
                List<Object> list = new ArrayList<>();
                for (int i = 0; i < n; i++) {
                    list.add(payload(in, elem, depth + 1));
                }
                return list;
            }
            case 10: {
                Map<String, Object> map = new LinkedHashMap<>();
                int t;
                while ((t = in.readUnsignedByte()) != 0) {
                    String name = in.readUTF();
                    map.put(name, payload(in, t, depth + 1));
                }
                return map;
            }
            case 11: {
                int[] a = new int[length(in.readInt(), 4)];
                for (int i = 0; i < a.length; i++) {
                    a[i] = in.readInt();
                }
                return a;
            }
            case 12: {
                long[] a = new long[length(in.readInt(), 8)];
                for (int i = 0; i < a.length; i++) {
                    a[i] = in.readLong();
                }
                return a;
            }
            default: throw new IOException("unknown NBT tag type " + type);
        }
    }

    /** An array length that a broken header cannot turn into a huge allocation. */
    private static int length(int n, int size) throws IOException {
        if (n < 0 || (long) n * size > MAX_ARRAY_BYTES) {
            throw new IOException("NBT array of " + n + " elements");
        }
        return n;
    }

    /** Writes {@code value} as SNBT with the type suffixes the {@code data merge} command needs. */
    private static void snbt(Object value, StringBuilder sb) {
        if (value instanceof Map<?, ?> m) {
            sb.append('{');
            boolean first = true;
            for (Map.Entry<?, ?> e : m.entrySet()) {
                if (!first) {
                    sb.append(',');
                }
                first = false;
                quote(String.valueOf(e.getKey()), sb);
                sb.append(':');
                snbt(e.getValue(), sb);
            }
            sb.append('}');
        } else if (value instanceof List<?> l) {
            sb.append('[');
            for (int i = 0; i < l.size(); i++) {
                if (i > 0) {
                    sb.append(',');
                }
                snbt(l.get(i), sb);
            }
            sb.append(']');
        } else if (value instanceof String s) {
            quote(s, sb);
        } else if (value instanceof Byte b) {
            sb.append(b).append('b');
        } else if (value instanceof Short s) {
            sb.append(s).append('s');
        } else if (value instanceof Long l) {
            sb.append(l).append('L');
        } else if (value instanceof Float f) {
            sb.append(f).append('f');
        } else if (value instanceof Double d) {
            sb.append(d).append('d');
        } else if (value instanceof byte[] a) {
            sb.append("[B;");
            for (int i = 0; i < a.length; i++) {
                sb.append(i > 0 ? "," : "").append(a[i]).append('b');
            }
            sb.append(']');
        } else if (value instanceof int[] a) {
            sb.append("[I;");
            for (int i = 0; i < a.length; i++) {
                sb.append(i > 0 ? "," : "").append(a[i]);
            }
            sb.append(']');
        } else if (value instanceof long[] a) {
            sb.append("[L;");
            for (int i = 0; i < a.length; i++) {
                sb.append(i > 0 ? "," : "").append(a[i]).append('L');
            }
            sb.append(']');
        } else {
            sb.append(value);
        }
    }

    private static void quote(String s, StringBuilder sb) {
        sb.append('"');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '"' || c == '\\') {
                sb.append('\\');
            }
            sb.append(c);
        }
        sb.append('"');
    }
}
