package io.github.imnotstable.msc.bench;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class StatsCommandTest {

    @TempDir
    Path dir;

    @Test
    void printsTheMeasureTableWithLineNumbers() throws IOException {
        Path log = dir.resolve("tool-calls.jsonl");
        Files.writeString(log, """
                {"v":1,"tool":"build_batch","ok":true,"durationMs":100,"resultChars":500}
                {"v":1,"tool":"world_render","ok":true,"durationMs":300,"resultChars":9000}
                not json
                {"v":1,"tool":"build_batch","ok":false,"durationMs":50,"resultChars":20,"error":"bad block"}
                {"v":1,"tool":"world_summary","ok":true,"durationMs":10,"resultChars":4000}
                {"v":1,"tool":"pack","ok":false,"durationMs":5,"resultChars":1,"error":{"code":7}}
                """);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        int code = Main.stats(log, new PrintStream(bytes, true, StandardCharsets.UTF_8));
        String text = bytes.toString(StandardCharsets.UTF_8);
        assertThat(code).isEqualTo(Main.OK);
        assertThat(text).contains("Calls: 5, tool time 465 ms, result chars 13521, errors 2")
                .contains("- build_batch: 2 calls, 150 ms, 1 errors")
                .contains("- line 2 world_render: 9000")
                .contains("- line 5 world_summary: 4000")
                .contains("- line 4 build_batch: bad block")
                .contains("- line 6 pack: {\"code\":7}");
    }

    @Test
    void listsOnlyCallsCountedInTheHeadline() throws IOException {
        Path log = dir.resolve("tool-calls.jsonl");
        Files.writeString(log, """
                {"v":1,"tool":"rejected","ok":false,"durationMs":100,"resultChars":9000,"resultTokens":-1,"error":"invalid row"}
                {"v":1,"tool":"pack","ok":false,"durationMs":5,"resultChars":20,"error":{"code":7}}
                """);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        int code = Main.stats(log, new PrintStream(bytes, true, StandardCharsets.UTF_8));
        String text = bytes.toString(StandardCharsets.UTF_8);
        assertThat(code).isEqualTo(Main.OK);
        assertThat(text).contains("1 line could not be read as a tool call and is not counted")
                .contains("Calls: 1, tool time 5 ms, result chars 20, errors 1")
                .contains("- pack: 1 calls, 5 ms, 1 errors")
                .doesNotContain("rejected")
                .contains("Largest results (chars):%n- line 2 pack: 20%nErrors:%n- line 2 pack: {\"code\":7}%n".formatted());
    }
}
