package io.github.imnotstable.msc.bench.village;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import io.github.imnotstable.msc.protocol.world.Region;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/** Reads the builder transcript once, before re-review can add any tool calls or stalls. */
final class RunLog {
    record Waste(int calls, long tokens, int repeats, int noopBuilds, int repeatedFindings, long stalls) {
        int percent() {
            return calls == 0 ? 0 : (int) Math.rint(100.0 * (repeats + noopBuilds + repeatedFindings) / calls);
        }
    }

    private record Call(String tool, JsonObject args) {}

    private static final Pattern FIX = Pattern.compile("\\d+\\) ([^:;]+):");
    private static final Pattern NOOP = Pattern.compile("(?m)^edit \\w+: (?:no|0) blocks|nothing placed");
    private final Map<String, Call> pending = new HashMap<>();
    private final Map<Call, String> lastResult = new HashMap<>();
    private final Map<Region, List<String>> lastFix = new HashMap<>();
    final Set<Region> regions = new LinkedHashSet<>();
    private int calls;
    private long tokens;
    private int repeats;
    private int noops;
    private int repeatedFindings;
    private long stalls;
    String finalMessage = "";

    static RunLog read(Path log, Path workspace) throws IOException {
        RunLog result = new RunLog();
        try (BufferedReader reader = Files.newBufferedReader(log)) {
            for (String line; (line = reader.readLine()) != null;) {
                try {
                    result.event(object(JsonParser.parseString(line)));
                } catch (JsonParseException ignored) {
                    // The CLI may interleave progress lines with JSON events.
                }
            }
        }
        Path file = workspace.resolve(".msc/stalls.jsonl");
        if (Files.exists(file)) {
            try (BufferedReader reader = Files.newBufferedReader(file)) {
                for (String line; (line = reader.readLine()) != null;) {
                    if (!line.isBlank()) {
                        if (text(object(JsonParser.parseString(line)), "stall").isBlank()) {
                            throw new IOException("missing stall in " + file);
                        }
                        result.stalls++;
                    }
                }
            } catch (JsonParseException e) {
                throw new IOException("invalid stall record in " + file, e);
            }
        }
        return result;
    }

    Waste waste() {
        return new Waste(calls, tokens, repeats, noops, repeatedFindings, stalls);
    }

    private static JsonObject object(JsonElement value) {
        return value != null && value.isJsonObject() ? value.getAsJsonObject() : new JsonObject();
    }

    private static String text(JsonObject obj, String key) {
        JsonElement value = obj.get(key);
        return value != null && value.isJsonPrimitive() ? value.getAsString() : "";
    }

    private static long count(JsonObject obj, String key) {
        JsonElement n = obj.get(key);
        return n != null && n.isJsonPrimitive() && n.getAsJsonPrimitive().isNumber() ? n.getAsLong() : 0;
    }

    private static String content(JsonElement value) {
        if (value == null || value.isJsonNull()) {
            return "";
        }
        if (value.isJsonPrimitive()) {
            return value.getAsString();
        }
        StringBuilder out = new StringBuilder();
        for (JsonElement block : value.isJsonArray() ? value.getAsJsonArray() : new JsonArray()) {
            out.append(text(object(block), "text")).append('\n');
        }
        return out.toString().stripTrailing();
    }

    private void event(JsonObject e) {
        JsonObject it = object(e.get("item"));
        JsonObject usage = object(e.get("usage"));
        switch (text(e, "type")) {
            case "item.completed" -> {
                if (text(it, "type").equals("mcp_tool_call")
                        && (!it.has("server") || text(it, "server").equals("msc"))) {
                    call(text(it, "tool"), it.get("arguments"), content(object(it.get("result")).get("content")));
                } else if (text(it, "type").equals("agent_message")) {
                    finalMessage = text(it, "text");
                }
            }
            case "turn.completed" -> tokens += count(usage, "input_tokens") + count(usage, "output_tokens");
            case "assistant", "user" -> {
                JsonElement blocks = object(e.get("message")).get("content");
                if (blocks != null && blocks.isJsonArray()) {
                    for (JsonElement block : blocks.getAsJsonArray()) {
                        claudeBlock(object(block));
                    }
                }
            }
            case "result" -> {
                finalMessage = text(e, "result");
                if (e.has("usage")) {
                    tokens = count(usage, "input_tokens") + count(usage, "output_tokens")
                            + count(usage, "cache_read_input_tokens") + count(usage, "cache_creation_input_tokens");
                }
            }
            default -> { /* Other CLI events have no completed calls. */ }
        }
        if ("result".equals(text(e, "event")) && e.get("result") instanceof JsonObject result) {
            finalMessage = text(result, "response");
        }
        JsonObject step = object(e.get("step_update"));
        tokens += count(object(step.get("usage")), "total_tokens");
        if (text(step, "state").equals("DONE") && text(step, "tool_name").equals("call_mcp_tool")) {
            JsonObject params = object(object(step.get("tool_info")).get("parameters"));
            JsonElement output = step.get("output");
            call(text(params, "ToolName"), params.get("Arguments"),
                    output != null && output.isJsonObject() ? output.toString() : content(output));
        }
    }

    private void claudeBlock(JsonObject block) {
        String name = text(block, "name");
        String type = text(block, "type");
        if (type.equals("tool_use") && name.startsWith("mcp__msc__")) {
            pending.put(text(block, "id"), new Call(name.substring("mcp__msc__".length()), object(block.get("input"))));
        } else if (type.equals("tool_result")) {
            Call call = pending.remove(text(block, "tool_use_id"));
            if (call != null) {
                call(call.tool(), call.args(), content(block.get("content")));
            }
        }
    }

    private void call(String name, JsonElement raw, String result) {
        JsonObject args = object(raw);
        if (raw != null && raw.isJsonPrimitive()) {
            try {
                args = object(JsonParser.parseString(raw.getAsString()));
            } catch (JsonParseException e) {
                args = new JsonObject(); // Still a call: bad arguments must not drop it from the waste count.
            }
        }
        calls++;
        String previous = lastResult.put(new Call(name, args), result);
        if (result.startsWith("UNCHANGED") || !result.isEmpty() && result.equals(previous)
                && !Set.of("server_start", "msc_status").contains(name)) {
            repeats++;
        }
        if (name.equals("build_batch") && NOOP.matcher(result).find() && !result.contains("dry run")) {
            noops++;
        }
        boolean review = name.equals("world_summary") && text(args, "review").equals("true");
        if (review || name.equals("world_tour")) {
            List<String> fixes = FIX.matcher(result).results().map(match -> match.group(1)).toList();
            boolean repeated = result.startsWith("SAME FINDINGS");
            for (String part : text(args, "region").split(";")) {
                String[] n = part.strip().split("[,\\s]+");
                if (n.length != 6) {
                    continue; // A malformed call in the builder log cannot define a box.
                }
                try {
                    Region region = Region.of(text(args, "world"), Integer.parseInt(n[0]), Integer.parseInt(n[1]),
                            Integer.parseInt(n[2]), Integer.parseInt(n[3]), Integer.parseInt(n[4]), Integer.parseInt(n[5]));
                    regions.add(region);
                    if (review && !result.startsWith("UNCHANGED")) {
                        List<String> previousFix = lastFix.put(region, fixes);
                        repeated |= !fixes.isEmpty() && fixes.equals(previousFix);
                    }
                } catch (NumberFormatException ignored) {
                    // Invalid coordinates in an unsuccessful builder call.
                }
            }
            if (repeated) {
                repeatedFindings++;
            }
        }
    }
}
