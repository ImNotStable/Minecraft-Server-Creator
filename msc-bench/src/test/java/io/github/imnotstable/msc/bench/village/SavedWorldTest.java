package io.github.imnotstable.msc.bench.village;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.google.gson.Gson;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SavedWorldTest {
    @TempDir Path dir;

    private Path field() throws IOException {
        installFakeCore(Files.createDirectory(dir.resolve("pinned core")));
        Files.writeString(dir.resolve("builder.jsonl"), """
                {"type":"item.completed","item":{"type":"mcp_tool_call","tool":"world_tour","arguments":{"region":"0,60,0 4,70,4"}}}
                """);
        Files.createDirectory(dir.resolve("saved-a"));
        Files.createDirectory(dir.resolve("saved-b"));
        Path field = dir.resolve("field.json");
        Files.writeString(field, new Gson().toJson(Map.of("coreLib", "pinned core", "output", "result",
                "judges", List.of("other"), "briefArea", "0,0 10,10", "runs", List.of(
                        Map.of("label", "first", "builder", "one", "workspace", "saved-a", "log", "builder.jsonl"),
                        Map.of("label", "second", "builder", "two", "workspace", "saved-b", "log", "builder.jsonl")))));
        return field;
    }

    @Test void aFailedRunKeepsEveryFinishedReviewAndARetryReviewsOnlyTheRest() throws IOException {
        Path field = field();
        Path a = dir.resolve("saved-a");
        Path b = dir.resolve("saved-b");
        Files.writeString(b.resolve("fail"), "");
        assertThatThrownBy(() -> VillageBenchmark.run("review", field, System.out))
                .isInstanceOf(IOException.class).hasMessageContaining("world_summary");
        assertThat(dir.resolve("result/reviews/first/evidence.json")).exists();
        assertThat(dir.resolve("result/reviews/second")).doesNotExist();
        assertThat(a.resolve("started")).doesNotExist();
        Files.delete(a); // The retry must not touch the finished run, not even its workspace.
        Files.delete(b.resolve("fail"));
        VillageBenchmark.run("review", field, System.out);
        assertThat(dir.resolve("result/reviews/second/render.png")).exists();
        assertThat(b.resolve("started")).doesNotExist();
        try (var left = Files.list(dir.resolve("result"))) {
            assertThat(left.map(p -> p.getFileName().toString())).containsExactly("reviews");
        }
        VillageBenchmark.run("review", field, System.out); // Nothing left to do.
    }

    @Test void aCoreThatStopsAnsweringReportsItsOwnFailureNotTheStop() throws IOException {
        Path field = field();
        Files.writeString(dir.resolve("saved-a/die"), "");
        assertThatThrownBy(() -> VillageBenchmark.run("review", field, System.out))
                .hasMessageContaining("closed its output during tools/call")
                .hasMessageNotContaining("stopped responding")
                .satisfies(e -> assertThat(e.getSuppressed()).extracting(Throwable::getMessage)
                        .noneMatch(m -> m.contains("stopped responding")));
    }

    /** A tiny stdio core fixture, launched through the very same lib wildcard as a saved core distribution. */
    private void installFakeCore(Path lib) throws IOException {
        Path src = dir.resolve("Main.java");
        Files.writeString(src, """
                package io.github.imnotstable.msc.core;
                import java.nio.file.*;
                import java.io.*;
                import java.util.regex.*;
                public class Main {
                    public static void main(String[] unused) throws Exception {
                        var in = new BufferedReader(new InputStreamReader(System.in));
                        var id = Pattern.compile("id[^0-9]+([0-9]+)");
                        boolean ready = false;
                        boolean started = false;
                        for (String line; (line = in.readLine()) != null;) {
                            if (line.contains("notifications/initialized")) { ready = true; continue; }
                            var match = id.matcher(line);
                            if (!match.find()) { throw new AssertionError(line); }
                            String result = "{}";
                            if (line.contains("tools/call")) {
                                if (!ready) { throw new AssertionError("missing handshake"); }
                                if (line.contains("server_start")) {
                                    started = true;
                                    Files.writeString(Path.of(System.getenv("MSC_WORKSPACE"), "started"), "");
                                }
                                if (!started) { throw new AssertionError("not started"); }
                                if (line.contains("server_stop")) { started = false; }
                                result = "{\\"content\\":[{\\"type\\":\\"text\\",\\"text\\":\\"no number below the bar\\"}]}";
                                if (line.contains("world_summary") && Files.exists(Path.of("die"))) { System.exit(0); }
                                if (line.contains("world_summary") && Files.exists(Path.of("fail"))) {
                                    result = "{\\"isError\\":true,\\"content\\":[]}";
                                }
                                if (line.contains("world_tour") || line.contains("world_render")) {
                                    result = "{\\"content\\":[{\\"type\\":\\"image\\",\\"mimeType\\":\\"image/png\\",\\"data\\":\\"AQI=\\"}]}";
                                }
                            }
                            System.out.println("{\\"jsonrpc\\":\\"2.0\\",\\"id\\":" + match.group(1) + ",\\"result\\":" + result + "}");
                        }
                        if (started) { throw new AssertionError("server_stop missing"); }
                    }
                }
                """);
        assertThat(ToolProvider.getSystemJavaCompiler().run(null, null, null, "-d", dir.toString(), src.toString()))
                .isZero();
        String name = "io/github/imnotstable/msc/core/Main.class";
        try (var jar = new JarOutputStream(Files.newOutputStream(lib.resolve("fixture.jar")))) {
            jar.putNextEntry(new JarEntry(name));
            Files.copy(dir.resolve(name), jar);
            jar.closeEntry();
        }
    }
}
