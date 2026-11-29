package io.github.imnotstable.msc.bench.village;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.imnotstable.msc.bench.run.ChildProcesses;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/** Talks to the same local core distribution in each saved workspace using MCP over standard input/output. */
final class ReviewCore implements AutoCloseable {
    private static final Gson JSON = new Gson();
    private final Process process;
    private final BufferedWriter input;
    private final BufferedReader output;
    private int sequence;
    private boolean responsive = true;

    static ReviewCore start(Path lib, Path workspace) throws IOException {
        if (!Files.isDirectory(lib)) {
            throw new IOException("missing core library directory " + lib);
        }
        String executable = ProcessHandle.current().info().command().orElseThrow();
        ProcessBuilder builder = new ProcessBuilder(List.of(executable, "-cp", lib + java.io.File.separator + "*",
                "io.github.imnotstable.msc.core.Main")).directory(workspace.toFile())
                .redirectError(ProcessBuilder.Redirect.INHERIT);
        builder.environment().put("MSC_WORKSPACE", workspace.toString());
        return new ReviewCore(new ChildProcesses().start(builder));
    }

    ReviewCore(Process process) {
        this.process = process;
        input = process.outputWriter(StandardCharsets.UTF_8);
        output = process.inputReader(StandardCharsets.UTF_8);
    }

    /** False once a call timed out or broke the stream; further calls would only fail. */
    boolean responsive() {
        return responsive;
    }

    void initialize() throws IOException {
        request("initialize", Map.of("protocolVersion", "2025-06-18", "capabilities", Map.of(),
                "clientInfo", Map.of("name", "msc-bench", "version", "1")));
        send(Map.of("jsonrpc", "2.0", "method", "notifications/initialized"));
    }

    JsonArray call(String name, Map<String, ?> args) throws IOException {
        JsonObject result = request("tools/call", Map.of("name", name, "arguments", args));
        if (result.has("isError") && result.get("isError").getAsBoolean() || !result.has("content")
                || !result.get("content").isJsonArray()) {
            throw new IOException("review core failed " + name + ": " + result);
        }
        return result.getAsJsonArray("content");
    }

    private JsonObject request(String method, Map<String, ?> params) throws IOException {
        if (!responsive) {
            throw new IOException("review core stopped responding");
        }
        int id = ++sequence;
        FutureTask<JsonObject> exchange = new FutureTask<>(() -> {
            send(Map.of("jsonrpc", "2.0", "id", id, "method", method, "params", params));
            for (String line; (line = output.readLine()) != null;) {
                JsonObject message = JSON.fromJson(line, JsonObject.class);
                if (!message.has("id") || !message.get("id").equals(JSON.toJsonTree(id))) {
                    continue; // Notifications can arrive between request and reply.
                }
                JsonElement result = message.get("result");
                if (result == null || !result.isJsonObject()) {
                    throw new IOException("review core rejected " + method + ": " + message.get("error"));
                }
                return result.getAsJsonObject();
            }
            throw new IOException("review core closed its output during " + method);
        });
        Thread.startVirtualThread(exchange);
        try {
            return exchange.get(3, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            responsive = false;
            throw new IOException("interrupted while waiting for review core", e);
        } catch (TimeoutException | ExecutionException e) {
            responsive = false;
            throw new IOException("review core failed during " + method + ": " + e.getMessage(), e);
        }
    }

    private void send(Map<String, ?> message) throws IOException {
        input.write(JSON.toJson(message));
        input.newLine();
        input.flush();
    }

    @Override
    public void close() throws IOException {
        try {
            if (responsive) {
                input.close();
                if (process.waitFor(10, TimeUnit.SECONDS) && process.exitValue() != 0) {
                    throw new IOException("review core exited " + process.exitValue());
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("interrupted while closing review core", e);
        } finally {
            if (process.isAlive()) {
                ChildProcesses.killTree(process);
            }
            output.close();
        }
    }
}
