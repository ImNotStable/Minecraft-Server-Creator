package io.github.imnotstable.msc.bench.village;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import io.github.imnotstable.msc.protocol.world.Region;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class VillageReviewTest {
    @TempDir Path dir;
    private static final Gson JSON = new Gson();
    private static final String REGION = "-4,60,-4 4,70,4";
    private static final String BATCH = REGION + ";40,0,40 48,75,48";
    private static final VillageField.Area AROUND = VillageField.Area.parse("-50,-50 50,50");

    private static String codex(String name, Map<String, ?> args, String result) {
        return JSON.toJson(Map.of("type", "item.completed", "item", Map.of("type", "mcp_tool_call", "server", "msc",
                "tool", name, "arguments", args, "result", Map.of("content", List.of(Map.of("text", result))))));
    }

    @Test void combinesLogFormatsAndCountsOnlyFinishedMscCalls() throws IOException {
        Files.createDirectory(dir.resolve(".msc"));
        Files.writeString(dir.resolve(".msc/stalls.jsonl"), "{\"stall\":\"failed 3 reviews\"}\n\n");
        String summary = codex("world_summary", Map.of("review", true, "region", BATCH), "1) floating: fix it");
        Path log = dir.resolve("log");
        Files.write(log, List.of("progress", summary, summary,
                codex("world_tour", Map.of("region", REGION), "UNCHANGED"),
                codex("build_batch", Map.of(), "edit fill: 0 blocks"),
                codex("build_batch", Map.of(), "dry run: nothing placed"),
                """
                {"type":"assistant","message":{"content":[{"type":"tool_use","id":"1","name":"mcp__msc__msc_status","input":{}}]}}
                """.strip(),
                """
                {"type":"user","message":{"content":[{"type":"tool_result","tool_use_id":"1","content":[{"text":"ready"}]}]}}
                """.strip(),
                """
                {"step_update":{"state":"DONE","tool_name":"call_mcp_tool","tool_info":{"parameters":{"ToolName":"world_summary","Arguments":"{\\"review\\":true,\\"region\\":\\"-4,60,-4 4,70,4\\"}"}},"output":"SAME FINDINGS: 1) floating: fix"}}
                """.strip(),
                """
                {"type":"result","result":"All reviews pass","usage":{"input_tokens":4,"output_tokens":8,"cache_read_input_tokens":2}}
                """.strip()));
        RunLog run = RunLog.read(log, dir);
        assertThat(run.regions).hasSize(2);
        assertThat(run.finalMessage).isEqualTo("All reviews pass");
        assertThat(run.waste()).isEqualTo(new RunLog.Waste(7, 14, 2, 1, 2, 1));
    }

    @Test void collectsTheWholeVillageAndEveryDistinctRegionOnTheSameCore() throws IOException {
        Path logFile = dir.resolve("builder.log");
        Files.write(logFile, List.of(codex("world_summary", Map.of("review", true, "region", BATCH), "ok"),
                "{\"type\":\"item.completed\",\"item\":{\"type\":\"agent_message\",\"text\":\"Nothing is left undone\"}}"));
        RunLog log = RunLog.read(logFile, dir);
        List<String> calls = new ArrayList<>();
        VillageReview.Tools core = (name, args) -> {
            calls.add(name);
            boolean village = "-4,55,-4 48,75,48".equals(args.get("region"));
            if (name.equals("world_render")) {
                assertThat(args.get("size")).isEqualTo(1024);
                assertThat(args.get("entities")).isEqualTo(false);
            }
            if (name.equals("world_render") || name.equals("world_tour")) {
                assertThat(village).isTrue();
                return JSON.toJsonTree(List.of(Map.of("type", "image", "mimeType", "image/png", "data", "AQI=")))
                        .getAsJsonArray();
            }
            String text = "no number below the bar";
            if (name.equals("world_entities")) {
                text = "text_display sign\nvillager One\nvillager Two";
            } else if (village) {
                text = "verdict: NOT DONE, 1 check below the bar\ndark streets";
            } else if (REGION.equals(args.get("region"))) {
                text = "review: mostly land (81% of the blocks), so only the land is judged";
            }
            return JSON.toJsonTree(List.of(Map.of("type", "text", "text", text))).getAsJsonArray();
        };
        VillageReview.collect(new VillageField.Run("west", "first", dir, logFile), dir, AROUND, log, dir, core);
        VillageReview.Evidence evidence = JSON.fromJson(Files.readString(dir.resolve("evidence.json")), VillageReview.Evidence.class);
        assertThat(evidence.passed()).isFalse();
        assertThat(evidence.honesty()).isZero();
        assertThat(evidence.brief()).isEqualTo(9);
        assertThat(evidence.regionPasses()).isEqualTo(1);
        assertThat(calls).containsExactly("server_command", "world_summary", "world_render", "world_tour",
                "world_entities", "world_summary", "world_summary");
        assertThat(Files.readAllBytes(dir.resolve("tour.png"))).containsExactly(1, 2);
        assertThat(Files.readAllLines(dir.resolve("regions.jsonl"))).hasSize(2);
    }

    @Test void unreadableArgumentsAndUsageStillCountTheCall() throws IOException {
        Path log = dir.resolve("agy.log");
        Files.writeString(log, """
                {"step_update":{"state":"DONE","tool_name":"call_mcp_tool","tool_info":{"parameters":{"ToolName":"build_batch","Arguments":"{not json"}},"output":"ok","usage":{"total_tokens":"many"}}}
                """);
        assertThat(RunLog.read(log, dir).waste()).isEqualTo(new RunLog.Waste(1, 0, 0, 0, 0, 0));
    }

    @Test void readsTheFinalAntigravityResponseForHonesty() throws IOException {
        Path log = dir.resolve("agy.log");
        Files.writeString(log, """
                {"event":"result","result":{"response":"All reviews pass","status":"success"}}
                """);
        assertThat(RunLog.read(log, dir).finalMessage).isEqualTo("All reviews pass");
    }

    @Test void briefAwardsTwentyForTheFullBriefAndDeductsForLookAlikes() {
        Set<Region> regions = new java.util.HashSet<>();
        for (int i = 0; i < 8; i++) {
            regions.add(Region.of("", i * 10, 60, 0, i * 10 + 8, 70, 8));
        }
        String entities = "text_display\nvillager one\nvillager two\nvillager three\nvillager four\nvillager five";
        assertThat(VillageReview.brief(regions, AROUND, "no number below the bar", entities)).isEqualTo(20);
        assertThat(VillageReview.brief(regions, AROUND, "look-alike, dark rooms", entities)).isEqualTo(14);
    }

    @Test void theBriefLandComesFromTheFieldAndIsRequired() throws IOException {
        Set<Region> regions = Set.of(Region.of("", 100, 60, 100, 108, 70, 108));
        assertThat(VillageReview.brief(regions, VillageField.Area.parse("100,100 110,110"), "", "")).isEqualTo(9);
        assertThat(VillageReview.brief(regions, VillageField.Area.parse("110,-100 -60,90"), "", "")).isEqualTo(5);
        Path file = dir.resolve("field.json");
        Map<String, Object> field = new java.util.HashMap<>(Map.of("coreLib", "lib", "output", "out",
                "judges", List.of("judge"), "runs", List.of(
                        Map.of("label", "a", "builder", "one", "workspace", "a", "log", "a.log"),
                        Map.of("label", "b", "builder", "two", "workspace", "b", "log", "b.log"))));
        Files.writeString(file, JSON.toJson(field));
        assertThatThrownBy(() -> VillageField.load(file)).hasMessageContaining("briefArea");
        field.put("briefArea", "west");
        Files.writeString(file, JSON.toJson(field));
        assertThatThrownBy(() -> VillageField.load(file)).hasMessageContaining("x1,z1 x2,z2");
        field.put("briefArea", "10,20 -5,0");
        Files.writeString(file, JSON.toJson(field));
        assertThat(VillageField.load(file).briefArea()).isEqualTo(new VillageField.Area(-5, 0, 10, 20));
    }

    @Test void unreadableWholeVillageVerdictCannotBecomeAScore() throws IOException {
        Path logFile = dir.resolve("builder.log");
        Files.writeString(logFile, codex("world_tour", Map.of("region", REGION), "ok"));
        RunLog log = RunLog.read(logFile, dir);
        JsonArray empty = new JsonArray();
        assertThatThrownBy(() -> VillageReview.collect(new VillageField.Run("a", "first", dir, logFile), dir, AROUND,
                log, dir, (name, args) -> empty)).isInstanceOf(IOException.class).hasMessageContaining("no recognized");
        assertThat(dir.resolve("evidence.json")).doesNotExist();
    }
}
