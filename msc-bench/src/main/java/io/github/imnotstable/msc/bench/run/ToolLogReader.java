package io.github.imnotstable.msc.bench.run;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.imnotstable.msc.bench.JsonNumbers;
import io.github.imnotstable.msc.bench.Quoted;
import io.github.imnotstable.msc.bench.Text;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;

/**
 * Sums msc-core's tool log: JSON Lines, one object per finished MCP tool call, format version 1 (ADR 0004). The log
 * is read leniently ({@link Text#read}) and unknown fields are ignored. A line that cannot be read as a call (cut by a
 * crash mid-write, cut inside a character, a field of the wrong type such as {@code "tool":null}) is left out, and
 * the reader says so in one warning; nothing in the log can end a run.
 */
public final class ToolLogReader {

    public static final int FORMAT_VERSION = 1;

    private ToolLogReader() {
    }

    /** The calls in {@code log}; {@code warnings} gets at most one line, naming how many lines were left out. */
    public static ToolStats read(Path log, Consumer<String> warnings) {
        if (!Files.isRegularFile(log)) {
            return ToolStats.NONE;
        }
        try {
            return read(log, warnings, null);
        } catch (IOException e) {
            return ToolStats.NONE;
        }
    }

    /** The totals and the calls that contributed to them, in file order. */
    public record Summary(ToolStats stats, List<Call> calls) {
    }

    /** Reads the totals and details together for the {@code stats} command. */
    public static Summary readWithCalls(Path log, Consumer<String> warnings) throws IOException {
        List<Call> calls = new ArrayList<>();
        ToolStats stats = read(log, warnings, calls);
        return new Summary(stats, List.copyOf(calls));
    }

    private static ToolStats read(Path log, Consumer<String> warnings, List<Call> details) throws IOException {
        String text;
        try {
            text = Text.read(log);
        } catch (IOException e) {
            warnings.accept("warning: tool log " + Quoted.path(log.toString()) + " could not be read, its calls are not "
                    + "counted: " + Quoted.message(StepFailed.describe(e)));
            throw e;
        }
        Sum sum = new Sum();
        int skipped = 0;
        var lines = text.lines().iterator();
        for (int n = 1; lines.hasNext(); n++) {
            String line = lines.next();
            if (line.isBlank()) {
                continue;
            }
            try {
                sum.add(JsonParser.parseString(line).getAsJsonObject(), n, details);
            } catch (RuntimeException e) {
                skipped++;
            }
        }
        if (skipped > 0) {
            warnings.accept("warning: tool log " + Quoted.path(log.toString()) + ": " + skipped
                    + (skipped == 1 ? " line" : " lines") + " could not be read as a tool call and " + (skipped == 1 ? "is" : "are") + " not counted");
        }
        return sum.stats();
    }

    /** One call of the log with its 1-based line number; what {@code stats} lists by line. */
    public record Call(int line, String tool, boolean ok, long resultChars, long durationMs, String error) {
    }

    /** A string error as is, or any other JSON value as its JSON text. */
    private static String errorText(JsonElement e) {
        return e.isJsonPrimitive() && e.getAsJsonPrimitive().isString() ? e.getAsString() : e.toString();
    }

    /**
     * The running totals; {@link #add} reads every field and works out every new total before it counts any, so a bad
     * line counts nothing. A field or a total outside the range {@code results.jsonl} keeps it in ({@link ToolStats}'s
     * ranges, #602), such as {@code "durationMs": -5} or a decimal, makes the line one that cannot be read as a call.
     */
    private static final class Sum {
        private int calls;
        private int errors;
        private long tokens;
        private long images;
        private long chars;
        private long duration;
        private final Map<String, ToolStats.PerTool> perTool = new TreeMap<>();

        void add(JsonObject o, int line, List<Call> details) {
            if (o.has("v") && o.get("v").getAsInt() != FORMAT_VERSION) {
                return;
            }
            boolean failed = o.has("ok") && !o.get("ok").getAsBoolean();
            long resultChars = amount(o, "resultChars", 0);
            long textTokens = amount(o, "resultTokens", (resultChars + 3) / 4);
            long imageTokens = amount(o, "imageTokens", 0);
            long ms = amount(o, "durationMs", 0);
            String tool = o.has("tool") ? string(o.get("tool")) : "?";
            ToolStats.PerTool before = perTool.get(tool);
            ToolStats.PerTool call = new ToolStats.PerTool(1, failed ? 1 : 0, textTokens + imageTokens, ms);
            ToolStats.PerTool after = before == null ? call : before.plus(call);
            int newErrors = errors + (failed ? 1 : 0);
            long newChars = within(ToolStats.AMOUNT, chars + resultChars);
            long newTokens = within(ToolStats.AMOUNT, tokens + textTokens);
            long newImages = within(ToolStats.AMOUNT, images + imageTokens);
            long newDuration = within(ToolStats.AMOUNT, duration + ms);
            within(ToolStats.COUNT, calls + 1L);
            within(ToolStats.COUNT, newErrors);
            within(ToolStats.PerTool.CALLS, after.calls());
            within(ToolStats.AMOUNT, after.tokens());
            within(ToolStats.AMOUNT, after.durationMs());
            if (details != null) {
                String error = failed && o.has("error") ? errorText(o.get("error")) : "";
                details.add(new Call(line, tool, !failed, resultChars, ms, error));
            }
            calls++;
            errors = newErrors;
            chars = newChars;
            tokens = newTokens;
            images = newImages;
            duration = newDuration;
            perTool.put(tool, after);
        }

        /** The amount {@code key} holds, {@code absent} when the line has none; refused outside the kept range. */
        static long amount(JsonObject o, String key, long absent) {
            if (!o.has(key)) {
                return absent;
            }
            JsonElement e = o.get(key);
            if (!e.isJsonPrimitive() || !e.getAsJsonPrimitive().isNumber()) {
                throw new IllegalArgumentException(key + " is not a number: " + e);
            }
            BigDecimal value;
            try {
                value = e.getAsBigDecimal();
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException(key + " is not a number: " + e, ex);
            }
            if (!ToolStats.AMOUNT.holds(value)) {
                throw new IllegalArgumentException(key + ": " + e + " is not " + ToolStats.AMOUNT.text());
            }
            return value.longValueExact();
        }

        /** {@code total}, refused when {@code range} does not hold it. */
        private static long within(JsonNumbers.Range range, long total) {
            if (!range.holds(total)) {
                throw new IllegalArgumentException(total + " is not " + range.text());
            }
            return total;
        }

        ToolStats stats() {
            return new ToolStats(calls, errors, tokens, images, chars, duration, perTool);
        }

        /** A JSON string's value; anything else (null, a number) is no tool name and throws. */
        static String string(JsonElement e) {
            if (!e.isJsonPrimitive() || !e.getAsJsonPrimitive().isString()) {
                throw new IllegalArgumentException("tool is not a string: " + e);
            }
            return e.getAsString();
        }
    }
}
