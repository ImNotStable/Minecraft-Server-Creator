package io.github.imnotstable.msc.core;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.imnotstable.msc.buildlogic.RepoFiles;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * A regex literal with a single backslash before b or s is a backspace or a space escape (since Java 15) to the Java
 * compiler, so it compiles and silently never matches what its author meant (#254, #260). A single-backslash dot or
 * word escape does not compile, so only b and s need a test. Runs in msc-core's repoChecks task over every module's
 * Java sources. Shortcut: only the first argument of a call, on a plain string literal (no text blocks), is read;
 * upgrade when a text-block regex ships.
 */
class RegexLiteralTest {
    /** Declared in msc-core/build.gradle.kts, which makes these files the repoChecks task's inputs too. */
    private static final String SET = "javaSources";
    /** The first string literal of a regex-taking call; group 1 is its source text. */
    private static final Pattern CALL = Pattern.compile(
            "(?:Pattern\\.compile|\\.matches|\\.replaceAll|\\.replaceFirst|\\.split)\\(\\s*\"((?:[^\"\\\\]|\\\\.)*)\"");
    /** A run of backslashes of odd length before b or s: the last one escapes the letter for Java. */
    private static final Pattern SINGLE = Pattern.compile("(?<!\\\\)(?:\\\\\\\\)*\\\\[bs]");

    @Test
    void noRegexLiteralHasASingleBackslashBOrS() throws IOException {
        List<String> hits = new ArrayList<>();
        for (String f : RepoFiles.list(SET)) {
            find(f, Files.readString(RepoFiles.path(SET, f))).forEach(hits::add);
        }
        assertThat(hits).as("regex literals with a single-backslash b or s, which Java reads as a backspace or a "
                + "space and never as the regex word boundary or whitespace class: double the backslash")
                .isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Pattern.compile(\"a\\b\")",
            "x.matches(\"\\s+\")",
            "x.replaceAll(\"a\\s\", \"\")",
            "x.replaceFirst(\"\\\\\\b\", \"\")",
            "x.split(\"\\b\")"})
    void flags(String code) {
        assertThat(find("A.java", "\n" + code)).hasSize(1).first().asString().startsWith("A.java:2:");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Pattern.compile(\"a\\\\b\")",
            "x.matches(\"\\\\s+\")",
            "x.split(\"\\\\\\\\s\")",
            "x.contains(\"\\b\")",
            "var s = \"\\s\""})
    void ignores(String code) {
        assertThat(find("A.java", code)).isEmpty();
    }

    /** {@code file:line: fix} for each regex literal with a single-backslash b or s. */
    static List<String> find(String file, String source) {
        List<String> out = new ArrayList<>();
        Matcher call = CALL.matcher(source);
        while (call.find()) {
            if (SINGLE.matcher(call.group(1)).find()) {
                int line = 1 + (int) source.substring(0, call.start(1)).chars().filter(c -> c == '\n').count();
                out.add(file + ":" + line + ": double the backslash before b or s in " + call.group(1));
            }
        }
        return out;
    }
}
